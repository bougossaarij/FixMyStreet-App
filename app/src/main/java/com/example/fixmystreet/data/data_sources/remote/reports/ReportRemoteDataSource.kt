package com.example.fixmystreet.data.data_sources.remote.reports

import com.example.fixmystreet.data.data_sources.remote.dto.ReportDto
import com.example.fixmystreet.data.data_sources.remote.dto.toDto
import com.example.fixmystreet.domain.models.NewReport
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import javax.inject.Inject
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout

class ReportRemoteDataSource @Inject constructor(
    private val firestore: FirebaseFirestore
) {

    private val reportsCollection
        get() = firestore.collection(COLLECTION_REPORTS)

    suspend fun createReport(newReport: NewReport, photoBase64: String): ReportDto {
        val document = reportsCollection.document()
        val dto = newReport.toDto(
            id = document.id,
            photoBase64 = photoBase64,
            createdAt = System.currentTimeMillis()
        )
        withTimeout(WRITE_TIMEOUT_MS) { document.set(dto).await() }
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

    private fun DocumentSnapshot.toReportDto(): ReportDto? =
        toObject(ReportDto::class.java)?.copy(id = id)

    private companion object {
        const val COLLECTION_REPORTS = "reports"
        const val FIELD_CREATED_AT = "createdAt"
        const val MAX_REPORTS_IN_LIST = 30L
        const val WRITE_TIMEOUT_MS = 20_000L
    }
}