package com.example.fixmystreet.data.data_sources.remote.reports

import com.example.fixmystreet.data.data_sources.remote.dto.ReportDto
import com.example.fixmystreet.data.data_sources.remote.dto.toDto
import com.example.fixmystreet.domain.models.NewReport
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import javax.inject.Inject
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import com.google.firebase.firestore.AggregateSource

/** Résultat d'une tentative de soutien. */
enum class SupportOutcome {
    SUPPORTED,
    ALREADY_SUPPORTED,
    REPORT_NOT_FOUND
}

class ReportRemoteDataSource @Inject constructor(
    private val firestore: FirebaseFirestore
) {

    private val reportsCollection
        get() = firestore.collection(COLLECTION_REPORTS)

    /** Crée le signalement et le soutien de son auteur dans une seule opération. */
    suspend fun createReport(newReport: NewReport, photoBase64: String): ReportDto {
        val document = reportsCollection.document()
        val createdAt = System.currentTimeMillis()
        val dto = newReport.toDto(
            id = document.id,
            photoBase64 = photoBase64,
            createdAt = createdAt
        )

        val batch = firestore.batch()
        batch.set(document, dto)
        batch.set(
            document.collection(COLLECTION_SUPPORTERS).document(newReport.authorId),
            mapOf(FIELD_CREATED_AT to createdAt)
        )
        withTimeout(WRITE_TIMEOUT_MS) { batch.commit().await() }
        return dto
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
                if (!transaction.get(reportRef).exists()) {
                    return@runTransaction SupportOutcome.REPORT_NOT_FOUND
                }
                if (transaction.get(supporterRef).exists()) {
                    return@runTransaction SupportOutcome.ALREADY_SUPPORTED
                }
                transaction.set(supporterRef, mapOf(FIELD_CREATED_AT to System.currentTimeMillis()))
                transaction.update(reportRef, FIELD_SUPPORTERS_COUNT, FieldValue.increment(1))
                SupportOutcome.SUPPORTED
            }.await()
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
    /** Change le statut et ajoute une entrée à l'historique (réservé aux administrateurs). */
    suspend fun updateStatus(reportId: String, status: String, note: String?) {
        val historyEntry = mapOf(
            "status" to status,
            "timestamp" to System.currentTimeMillis(),
            "note" to note
        )
        withTimeout(WRITE_TIMEOUT_MS) {
            reportsCollection.document(reportId)
                .update(
                    mapOf(
                        FIELD_STATUS to status,
                        FIELD_STATUS_HISTORY to FieldValue.arrayUnion(historyEntry)
                    )
                )
                .await()
        }
    }

    suspend fun updateResolutionEstimate(reportId: String, minDays: Int, maxDays: Int) {
        withTimeout(WRITE_TIMEOUT_MS) {
            reportsCollection.document(reportId)
                .update(
                    mapOf(
                        FIELD_ESTIMATED_MIN_DAYS to minDays,
                        FIELD_ESTIMATED_MAX_DAYS to maxDays
                    )
                )
                .await()
        }
    }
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
    }
}