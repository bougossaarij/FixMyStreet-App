package com.example.fixmystreet.data.sync

import com.example.fixmystreet.data.data_sources.local.PendingReportLocalDataSource
import com.example.fixmystreet.data.data_sources.local.entities.PendingReportEntity
import com.example.fixmystreet.data.data_sources.local.entities.toDto
import com.example.fixmystreet.data.data_sources.remote.reports.ReportRemoteDataSource
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.TimeoutCancellationException

class PendingReportSyncer @Inject constructor(
    private val pendingLocalDataSource: PendingReportLocalDataSource,
    private val remoteDataSource: ReportRemoteDataSource
) {

    /** Envoie les signalements en attente. Renvoie true si tous ont été traités. */
    suspend fun syncAll(): Boolean {
        var allProcessed = true
        pendingLocalDataSource.getAll().forEach { pending ->
            if (!send(pending)) allProcessed = false
        }
        return allProcessed
    }

    private suspend fun send(pending: PendingReportEntity): Boolean =
        try {
            // Un envoi précédent a pu réussir sans que la suppression locale aboutisse
            if (!remoteDataSource.reportExists(pending.id)) {
                remoteDataSource.createReport(pending.toDto())
            }
            pendingLocalDataSource.delete(pending.id)
            true
        } catch (e: TimeoutCancellationException) {
            handleFailure(pending)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFailure(pending)
        }

    /** Renvoie false pour une nouvelle tentative, true si on abandonne ce signalement. */
    private suspend fun handleFailure(pending: PendingReportEntity): Boolean {
        if (pending.attempts + 1 >= MAX_ATTEMPTS) {
            pendingLocalDataSource.delete(pending.id)
            return true
        }
        pendingLocalDataSource.recordFailedAttempt(pending.id)
        return false
    }

    private companion object {
        const val MAX_ATTEMPTS = 10
    }
}