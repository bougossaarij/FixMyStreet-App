package com.example.fixmystreet.data.data_sources.remote.reports

import com.example.fixmystreet.data.data_sources.remote.dto.ReportDto
import com.example.fixmystreet.domain.models.ReportStatus
import com.google.firebase.firestore.AggregateSource
import com.example.fixmystreet.data.data_sources.remote.FirestoreCollections
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.WriteBatch
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.Source
import javax.inject.Inject
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout

/** Résultat d'une tentative de soutien. */
enum class SupportOutcome {
    SUPPORTED,
    ALREADY_SUPPORTED,
    REPORT_NOT_FOUND,
    REPORT_NOT_OPEN
}

enum class DeleteOutcome {
    DELETED,
    REPORT_NOT_FOUND,
    NOT_AUTHOR,
    HAS_SUPPORTERS,
    INVALID_STATUS
}

class ReportRemoteDataSource @Inject constructor(
    private val firestore: FirebaseFirestore
) {

    private val reportsCollection
        get() = firestore.collection(COLLECTION_REPORTS)

    /** Identifiant d'un futur signalement, généré sur l'appareil (sans réseau). */
    fun newReportId(): String = reportsCollection.document().id

    /** Interroge le serveur (pas le cache) : échoue s'il n'y a pas de connexion. */
    suspend fun reportExists(reportId: String): Boolean =
        withTimeout(QUERY_TIMEOUT_MS) {
            reportsCollection.document(reportId).get(Source.SERVER).await().exists()
        }

    /** Crée le signalement et le soutien de son auteur dans une seule opération. */
    suspend fun createReport(report: ReportDto) {
        val document = reportsCollection.document(report.id)
        val batch = firestore.batch()
        batch.set(document, report)
        batch.set(
            document.collection(COLLECTION_SUPPORTERS).document(report.authorId),
            mapOf(FIELD_CREATED_AT to report.createdAt)
        )
        withTimeout(WRITE_TIMEOUT_MS) { batch.commit().await() }
    }

    fun observeReports(): Flow<List<ReportDto>> = callbackFlow {
        val registration = reportsCollection
            .orderBy(FIELD_CREATED_AT, Query.Direction.DESCENDING)
            .limit(MAX_REPORTS_IN_LIST)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val reports = snapshot?.documents?.mapNotNull { it.toReportDto() }.orEmpty()
                trySend(reports)
            }
        awaitClose { registration.remove() }
    }

    fun observeReport(reportId: String): Flow<ReportDto?> = callbackFlow {
        val registration = reportsCollection.document(reportId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                trySend(snapshot?.toReportDto())
            }
        awaitClose { registration.remove() }
    }

    /**
     * Ajoute le soutien de l'utilisateur et augmente le compteur, dans une transaction :
     * les deux écritures réussissent ensemble ou pas du tout.
     */
    suspend fun supportReport(reportId: String, userId: String): SupportOutcome {
        val reportRef = reportsCollection.document(reportId)
        val supporterRef = reportRef.collection(COLLECTION_SUPPORTERS).document(userId)

        return withTimeout(WRITE_TIMEOUT_MS) {
            firestore.runTransaction { transaction ->

                val reportSnapshot = transaction.get(reportRef)

                if (!reportSnapshot.exists()) {
                    return@runTransaction SupportOutcome.REPORT_NOT_FOUND
                }

                if (reportSnapshot.getString(FIELD_STATUS) == "IN_PROGRESS" ||
                    reportSnapshot.getString(FIELD_STATUS) == "RESOLVED"
                ) {
                    return@runTransaction SupportOutcome.REPORT_NOT_OPEN
                }

                if (transaction.get(supporterRef).exists()) {
                    return@runTransaction SupportOutcome.ALREADY_SUPPORTED
                }

                transaction.set(
                    supporterRef,
                    mapOf(FIELD_CREATED_AT to System.currentTimeMillis())
                )

                transaction.update(
                    reportRef,
                    FIELD_SUPPORTERS_COUNT,
                    FieldValue.increment(1)
                )

                SupportOutcome.SUPPORTED
            }.await()
        }
    }

    /** Supprime un signalement (si REPORTED et sans autres soutiens). */
    suspend fun deleteReport(reportId: String, userId: String): DeleteOutcome {
        val reportRef = reportsCollection.document(reportId)
        val supportersRef = reportRef.collection(COLLECTION_SUPPORTERS)

        return withTimeout(WRITE_TIMEOUT_MS) {
            val snapshot = reportRef.get(Source.SERVER).await()
            if (!snapshot.exists()) {
                return@withTimeout DeleteOutcome.REPORT_NOT_FOUND
            }
            val authorId = snapshot.getString("authorId")
            if (authorId != userId) {
                return@withTimeout DeleteOutcome.NOT_AUTHOR
            }
            val status = snapshot.getString(FIELD_STATUS)
            if (status != ReportStatus.REPORTED.name) {
                return@withTimeout DeleteOutcome.INVALID_STATUS
            }

            val supportersDocs = supportersRef.get(Source.SERVER).await().documents
            val hasOtherSupporters = supportersDocs.any { it.id != userId }
            if (hasOtherSupporters) {
                return@withTimeout DeleteOutcome.HAS_SUPPORTERS
            }

            val batch = firestore.batch()
            supportersDocs.forEach { batch.delete(it.reference) }
            batch.delete(reportRef)
            batch.commit().await()

            DeleteOutcome.DELETED
        }
    }

    fun observeHasSupported(reportId: String, userId: String): Flow<Boolean> = callbackFlow {
        val registration = reportsCollection.document(reportId)
            .collection(COLLECTION_SUPPORTERS)
            .document(userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                trySend(snapshot?.exists() == true)
            }
        awaitClose { registration.remove() }
    }

    /** Signalements d'une catégorie dont la latitude est dans la bande donnée. */
    suspend fun findReportsInLatitudeBand(
        category: String,
        minLatitude: Double,
        maxLatitude: Double
    ): List<ReportDto> {
        val snapshot = withTimeout(QUERY_TIMEOUT_MS) {
            reportsCollection
                .whereEqualTo(FIELD_CATEGORY, category)
                .whereGreaterThanOrEqualTo(FIELD_LATITUDE, minLatitude)
                .whereLessThanOrEqualTo(FIELD_LATITUDE, maxLatitude)
                .limit(MAX_SIMILAR_QUERY)
                .get()
                .await()
        }
        return snapshot.documents.mapNotNull { it.toReportDto() }
    }

    /**
     * Change le statut, ajoute une entrée à l'historique et crée la notification de chaque
     * destinataire, dans un seul lot : tout réussit ou rien. Réservé aux administrateurs.
     */
    suspend fun updateStatus(reportId: String, status: String, note: String?, actorId: String) {
        val reportRef = reportsCollection.document(reportId)
        val report = fetchReportFromServer(reportRef)
        val recipients = findNotificationRecipients(reportRef, report, actorId)
        val now = System.currentTimeMillis()

        val historyEntry = mapOf(
            "status" to status,
            "timestamp" to now,
            "note" to note
        )

        val batch = firestore.batch()
        batch.update(
            reportRef,
            mapOf(
                FIELD_STATUS to status,
                FIELD_STATUS_HISTORY to FieldValue.arrayUnion(historyEntry)
            )
        )
        addNotifications(
            batch = batch,
            recipients = recipients,
            data = notificationData(
                type = NOTIFICATION_STATUS_CHANGED,
                reportId = reportId,
                reportTitle = report.getString("title").orEmpty(),
                status = status,
                minDays = null,
                maxDays = null,
                createdAt = now
            )
        )
        withTimeout(WRITE_TIMEOUT_MS) { batch.commit().await() }
    }

    suspend fun updateResolutionEstimate(
        reportId: String,
        minDays: Int,
        maxDays: Int,
        actorId: String
    ) {
        val reportRef = reportsCollection.document(reportId)
        val report = fetchReportFromServer(reportRef)
        val recipients = findNotificationRecipients(reportRef, report, actorId)

        val batch = firestore.batch()
        batch.update(
            reportRef,
            mapOf(
                FIELD_ESTIMATED_MIN_DAYS to minDays,
                FIELD_ESTIMATED_MAX_DAYS to maxDays
            )
        )
        addNotifications(
            batch = batch,
            recipients = recipients,
            data = notificationData(
                type = NOTIFICATION_ESTIMATE_CHANGED,
                reportId = reportId,
                reportTitle = report.getString("title").orEmpty(),
                status = null,
                minDays = minDays,
                maxDays = maxDays,
                createdAt = System.currentTimeMillis()
            )
        )
        withTimeout(WRITE_TIMEOUT_MS) { batch.commit().await() }
    }

    /** Lit le signalement sur le serveur (pas le cache) : une action d'administration exige du réseau. */
    private suspend fun fetchReportFromServer(reportRef: DocumentReference): DocumentSnapshot {
        val snapshot = withTimeout(QUERY_TIMEOUT_MS) { reportRef.get(Source.SERVER).await() }
        check(snapshot.exists()) { "Signalement introuvable" }
        return snapshot
    }

    /** L'auteur et tous les soutiens du signalement, sauf l'administrateur qui agit. */
    private suspend fun findNotificationRecipients(
        reportRef: DocumentReference,
        report: DocumentSnapshot,
        actorId: String
    ): List<String> {
        val supporters = withTimeout(QUERY_TIMEOUT_MS) {
            reportRef.collection(COLLECTION_SUPPORTERS).get(Source.SERVER).await()
        }
        return (supporters.documents.map { it.id } + listOfNotNull(report.getString("authorId")))
            .distinct()
            .filter { userId -> userId != actorId }
            .take(MAX_NOTIFICATION_RECIPIENTS)
    }

    private fun addNotifications(
        batch: WriteBatch,
        recipients: List<String>,
        data: Map<String, Any?>
    ) {
        recipients.forEach { userId ->
            val notificationRef = firestore.collection(FirestoreCollections.USERS)
                .document(userId)
                .collection(FirestoreCollections.NOTIFICATIONS)
                .document()
            batch.set(notificationRef, data)
        }
    }

    private fun notificationData(
        type: String,
        reportId: String,
        reportTitle: String,
        status: String?,
        minDays: Int?,
        maxDays: Int?,
        createdAt: Long
    ): Map<String, Any?> = mapOf(
        "type" to type,
        "reportId" to reportId,
        "reportTitle" to reportTitle,
        "status" to status,
        "minDays" to minDays,
        "maxDays" to maxDays,
        "createdAt" to createdAt,
        "read" to false
    )

    /** Signalements les plus récents (tous, ou d'un seul statut), jusqu'à la limite demandée. */
    fun observeReportsPage(status: String?, limit: Long): Flow<List<ReportDto>> = callbackFlow {
        val baseQuery: Query = if (status == null) {
            reportsCollection
        } else {
            reportsCollection.whereEqualTo(FIELD_STATUS, status)
        }
        val registration = baseQuery
            .orderBy(FIELD_CREATED_AT, Query.Direction.DESCENDING)
            .limit(limit)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val reports = snapshot?.documents?.mapNotNull { it.toReportDto() }.orEmpty()
                trySend(reports)
            }
        awaitClose { registration.remove() }
    }

    /** Nombre de signalements (tous, ou d'un seul statut), compté côté Firestore. */
    suspend fun countReports(status: String? = null): Long {
        val query = if (status == null) {
            reportsCollection
        } else {
            reportsCollection.whereEqualTo(FIELD_STATUS, status)
        }
        val snapshot = withTimeout(QUERY_TIMEOUT_MS) {
            query.count().get(AggregateSource.SERVER).await()
        }
        return snapshot.count
    }

    private fun DocumentSnapshot.toReportDto(): ReportDto? =
        toObject(ReportDto::class.java)?.copy(id = id)

    private companion object {
        const val COLLECTION_REPORTS = "reports"
        const val COLLECTION_SUPPORTERS = "supporters"
        const val FIELD_CREATED_AT = "createdAt"
        const val FIELD_SUPPORTERS_COUNT = "supportersCount"
        const val MAX_REPORTS_IN_LIST = 30L
        const val WRITE_TIMEOUT_MS = 20_000L
        const val FIELD_CATEGORY = "category"
        const val FIELD_LATITUDE = "latitude"
        const val MAX_SIMILAR_QUERY = 20L
        const val QUERY_TIMEOUT_MS = 15_000L
        const val FIELD_STATUS = "status"
        const val FIELD_STATUS_HISTORY = "statusHistory"
        const val FIELD_ESTIMATED_MIN_DAYS = "estimatedMinDays"
        const val FIELD_ESTIMATED_MAX_DAYS = "estimatedMaxDays"
        const val NOTIFICATION_STATUS_CHANGED = "STATUS_CHANGED"
        const val NOTIFICATION_ESTIMATE_CHANGED = "ESTIMATE_CHANGED"
        const val MAX_NOTIFICATION_RECIPIENTS = 400

    }
}
