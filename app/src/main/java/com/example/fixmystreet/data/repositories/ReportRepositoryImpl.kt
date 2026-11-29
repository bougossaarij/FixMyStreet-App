package com.example.fixmystreet.data.repositories

import com.example.fixmystreet.common.Resource
import com.example.fixmystreet.data.data_sources.local.ImageCompressor
import com.example.fixmystreet.data.data_sources.local.PendingReportLocalDataSource
import com.example.fixmystreet.data.data_sources.local.ReportLocalDataSource
import com.example.fixmystreet.data.data_sources.local.entities.PendingReportEntity
import com.example.fixmystreet.data.data_sources.local.entities.ReportEntity
import com.example.fixmystreet.data.data_sources.local.entities.toDomain
import com.example.fixmystreet.data.data_sources.local.entities.toEntity
import com.example.fixmystreet.data.data_sources.local.entities.toPendingEntity
import com.example.fixmystreet.data.data_sources.remote.dto.ReportDto
import com.example.fixmystreet.data.data_sources.remote.dto.toDomain
import com.example.fixmystreet.data.data_sources.remote.reports.DeleteOutcome
import com.example.fixmystreet.data.data_sources.remote.reports.ReportRemoteDataSource
import com.example.fixmystreet.data.data_sources.remote.reports.SupportOutcome
import com.example.fixmystreet.data.repositories.models.ReportException
import com.example.fixmystreet.data.sync.ReportSyncScheduler
import com.example.fixmystreet.domain.models.AdminReportStats
import com.example.fixmystreet.domain.models.NewReport
import com.example.fixmystreet.domain.models.Report
import com.example.fixmystreet.domain.models.ReportCategory
import com.example.fixmystreet.domain.models.ReportStatus
import com.example.fixmystreet.domain.models.ResolutionEstimate
import com.google.firebase.firestore.FirebaseFirestoreException
import java.io.IOException
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch

class ReportRepositoryImpl @Inject constructor(
    private val remoteDataSource: ReportRemoteDataSource,
    private val localDataSource: ReportLocalDataSource,
    private val pendingLocalDataSource: PendingReportLocalDataSource,
    private val syncScheduler: ReportSyncScheduler,
    private val imageCompressor: ImageCompressor
) : ReportRepository {

    /**
     * Le signalement est d'abord enregistré dans Room (boîte d'envoi), puis envoyé à Firestore
     * par WorkManager dès qu'une connexion est disponible.
     */
    override suspend fun createReport(newReport: NewReport): Resource<Report> =
        try {
            val photoBase64 = imageCompressor.compressToBase64(newReport.photoUri)
            val pending = newReport.toPendingEntity(
                id = remoteDataSource.newReportId(),
                photoBase64 = photoBase64,
                createdAt = System.currentTimeMillis()
            )
            pendingLocalDataSource.save(pending)
            syncScheduler.scheduleSend()
            Resource.Success(pending.toDomain())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resource.Error(throwable = e.toReportException())
        }

    override fun observeReports(): Flow<Resource<List<Report>>> = channelFlow {
        val syncState = MutableStateFlow<SyncState>(SyncState.Syncing)

        launch {
            remoteDataSource.observeReports()
                .catch { error -> syncState.value = SyncState.Failed(error) }
                .collect { dtos ->
                    localDataSource.saveReports(dtos.map { it.toEntity() })
                    syncState.value = SyncState.Synced
                }
        }

        combine<List<ReportEntity>, List<PendingReportEntity>, SyncState, Resource<List<Report>>>(
            localDataSource.observeReports(),
            pendingLocalDataSource.observeAll(),
            syncState
        ) { entities, pending, sync ->
            val synced = entities.map { it.toDomain() }
            val syncedIds = synced.map { it.id }.toSet()
            // Une fois synchronisé, l'identifiant existe des deux côtés : on garde la version réelle
            val queued = pending.filter { it.id !in syncedIds }.map { it.toDomain() }
            val all = (queued + synced).sortedByDescending { it.createdAt }

            when {
                all.isNotEmpty() -> Resource.Success(all)
                sync is SyncState.Failed ->
                    Resource.Error(throwable = sync.error.toReportException())
                sync is SyncState.Syncing -> Resource.Loading
                else -> Resource.Success(emptyList())
            }
        }.collect { resource -> send(resource) }
    }

    override fun observeReport(reportId: String): Flow<Resource<Report>> = channelFlow {
        val syncState = MutableStateFlow<SyncState>(SyncState.Syncing)

        launch {
            remoteDataSource.observeReport(reportId)
                .catch { error -> syncState.value = SyncState.Failed(error) }
                .collect { dto ->
                    if (dto != null) {
                        localDataSource.saveReports(listOf(dto.toEntity()))
                        syncState.value = SyncState.Synced
                    } else {
                        syncState.value = SyncState.NotFound
                    }
                }
        }

        combine<ReportEntity?, PendingReportEntity?, SyncState, Resource<Report>>(
            localDataSource.observeReport(reportId),
            pendingLocalDataSource.observe(reportId),
            syncState
        ) { entity, pending, sync ->
            when {
                pending != null -> Resource.Success(pending.toDomain())
                entity != null -> Resource.Success(entity.toDomain())
                sync is SyncState.Failed ->
                    Resource.Error(throwable = sync.error.toReportException())
                sync is SyncState.NotFound -> Resource.Error(throwable = ReportException.NotFound)
                else -> Resource.Loading
            }
        }.collect { resource -> send(resource) }
    }

    override suspend fun supportReport(reportId: String, userId: String): Resource<Unit> =
        try {
            when (remoteDataSource.supportReport(reportId, userId)) {
                SupportOutcome.SUPPORTED -> Resource.Success(Unit)
                SupportOutcome.ALREADY_SUPPORTED ->
                    Resource.Error(throwable = ReportException.AlreadySupported)
                SupportOutcome.REPORT_NOT_FOUND, SupportOutcome.REPORT_NOT_OPEN ->
                    Resource.Error(throwable = ReportException.NotFound)
            }
        } catch (e: TimeoutCancellationException) {
            Resource.Error(throwable = ReportException.NetworkError)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resource.Error(throwable = e.toReportException())
        }

    override suspend fun deleteReport(reportId: String, userId: String): Resource<Unit> {
        return try {
            val pending = pendingLocalDataSource.getAll().find { it.id == reportId }
            if (pending != null) {
                if (pending.authorId == userId) {
                    pendingLocalDataSource.delete(reportId)
                    return Resource.Success(Unit)
                } else {
                    return Resource.Error(throwable = ReportException.PermissionDenied)
                }
            }

            when (remoteDataSource.deleteReport(reportId, userId)) {
                DeleteOutcome.DELETED -> {
                    localDataSource.deleteReport(reportId)
                    Resource.Success(Unit)
                }
                DeleteOutcome.REPORT_NOT_FOUND -> Resource.Error(throwable = ReportException.NotFound)
                DeleteOutcome.NOT_AUTHOR -> Resource.Error(throwable = ReportException.PermissionDenied)
                DeleteOutcome.HAS_SUPPORTERS -> Resource.Error(throwable = ReportException.CannotDeleteWithSupporters)
                DeleteOutcome.INVALID_STATUS -> Resource.Error(throwable = ReportException.InvalidStatusForDeletion)
            }
        } catch (e: TimeoutCancellationException) {
            Resource.Error(throwable = ReportException.NetworkError)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resource.Error(throwable = e.toReportException())
        }
    }

    override fun observeHasSupported(reportId: String, userId: String): Flow<Boolean> =
        remoteDataSource.observeHasSupported(reportId, userId)
            .catch { emit(false) }

    override suspend fun findReportsInLatitudeBand(
        category: ReportCategory,
        minLatitude: Double,
        maxLatitude: Double
    ): Resource<List<Report>> =
        try {
            val reports = remoteDataSource
                .findReportsInLatitudeBand(category.name, minLatitude, maxLatitude)
                .map { it.toDomain() }
            Resource.Success(reports)
        } catch (e: TimeoutCancellationException) {
            Resource.Error(throwable = ReportException.NetworkError)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resource.Error(throwable = e.toReportException())
        }

    override suspend fun updateReportStatus(
        reportId: String,
        status: ReportStatus,
        note: String?,
        actorId: String
    ): Resource<Unit> =
        try {
            remoteDataSource.updateStatus(reportId, status.name, note, actorId)
            Resource.Success(Unit)
        } catch (e: TimeoutCancellationException) {
            Resource.Error(throwable = ReportException.NetworkError)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resource.Error(throwable = e.toReportException())
        }

    override suspend fun updateResolutionEstimate(
        reportId: String,
        estimate: ResolutionEstimate,
        actorId: String
    ): Resource<Unit> =
        try {
            remoteDataSource.updateResolutionEstimate(
                reportId = reportId,
                minDays = estimate.minDays,
                maxDays = estimate.maxDays,
                actorId = actorId
            )
            Resource.Success(Unit)
        } catch (e: TimeoutCancellationException) {
            Resource.Error(throwable = ReportException.NetworkError)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resource.Error(throwable = e.toReportException())
        }

    override suspend fun getAdminReportStats(): Resource<AdminReportStats> =
        try {
            coroutineScope {
                val total = async { remoteDataSource.countReports() }
                val reported = async { remoteDataSource.countReports(ReportStatus.REPORTED.name) }
                val takenInCharge =
                    async { remoteDataSource.countReports(ReportStatus.TAKEN_IN_CHARGE.name) }
                val inProgress =
                    async { remoteDataSource.countReports(ReportStatus.IN_PROGRESS.name) }
                val resolved = async { remoteDataSource.countReports(ReportStatus.RESOLVED.name) }

                Resource.Success(
                    AdminReportStats(
                        total = total.await().toInt(),
                        reported = reported.await().toInt(),
                        takenInCharge = takenInCharge.await().toInt(),
                        inProgress = inProgress.await().toInt(),
                        resolved = resolved.await().toInt()
                    )
                )
            }
        } catch (e: TimeoutCancellationException) {
            Resource.Error(throwable = ReportException.NetworkError)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resource.Error(throwable = e.toReportException())
        }

    override fun observeAdminReports(
        status: ReportStatus?,
        limit: Int
    ): Flow<Resource<List<Report>>> =
        remoteDataSource.observeReportsPage(status?.name, limit.toLong())
            .map<List<ReportDto>, Resource<List<Report>>> { dtos ->
                Resource.Success(dtos.map { it.toDomain() })
            }
            .onStart { emit(Resource.Loading) }
            .catch { error -> emit(Resource.Error(throwable = error.toReportException())) }

    private fun Throwable.toReportException(): ReportException = when (this) {
        is ReportException -> this
        is FirebaseFirestoreException -> when (code) {
            FirebaseFirestoreException.Code.PERMISSION_DENIED -> ReportException.PermissionDenied
            FirebaseFirestoreException.Code.UNAVAILABLE,
            FirebaseFirestoreException.Code.DEADLINE_EXCEEDED -> ReportException.NetworkError
            FirebaseFirestoreException.Code.NOT_FOUND -> ReportException.NotFound
            else -> ReportException.Unknown
        }
        is IOException -> ReportException.ImageProcessingFailed
        else -> ReportException.Unknown
    }
}

/** État de la synchronisation avec Firestore, pour choisir quoi afficher quand Room est vide. */
private sealed interface SyncState {
    data object Syncing : SyncState
    data object Synced : SyncState
    data object NotFound : SyncState
    data class Failed(val error: Throwable) : SyncState
}
