package com.example.fixmystreet.data.repositories

import com.example.fixmystreet.common.Resource
import com.example.fixmystreet.data.data_sources.local.ImageCompressor
import com.example.fixmystreet.data.data_sources.remote.dto.ReportDto
import com.example.fixmystreet.data.data_sources.remote.dto.toDomain
import com.example.fixmystreet.data.data_sources.remote.reports.ReportRemoteDataSource
import com.example.fixmystreet.data.data_sources.remote.reports.SupportOutcome
import com.example.fixmystreet.data.repositories.models.ReportException
import com.example.fixmystreet.domain.models.NewReport
import com.example.fixmystreet.domain.models.Report
import com.example.fixmystreet.domain.models.ReportCategory
import com.google.firebase.firestore.FirebaseFirestoreException
import java.io.IOException
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart

class ReportRepositoryImpl @Inject constructor(
    private val remoteDataSource: ReportRemoteDataSource,
    private val imageCompressor: ImageCompressor
) : ReportRepository {

    override suspend fun createReport(newReport: NewReport): Resource<Report> =
        try {
            val photoBase64 = imageCompressor.compressToBase64(newReport.photoUri)
            val savedReport = remoteDataSource.createReport(newReport, photoBase64)
            Resource.Success(savedReport.toDomain())
        } catch (e: TimeoutCancellationException) {
            Resource.Error(throwable = ReportException.NetworkError)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resource.Error(throwable = e.toReportException())
        }

    override fun observeReports(): Flow<Resource<List<Report>>> =
        remoteDataSource.observeReports()
            .map<List<ReportDto>, Resource<List<Report>>> { dtos ->
                Resource.Success(dtos.map { it.toDomain() })
            }
            .onStart { emit(Resource.Loading) }
            .catch { error -> emit(Resource.Error(throwable = error.toReportException())) }

    override fun observeReport(reportId: String): Flow<Resource<Report>> =
        remoteDataSource.observeReport(reportId)
            .map<ReportDto?, Resource<Report>> { dto ->
                if (dto == null) {
                    Resource.Error(throwable = ReportException.NotFound)
                } else {
                    Resource.Success(dto.toDomain())
                }
            }
            .onStart { emit(Resource.Loading) }
            .catch { error -> emit(Resource.Error(throwable = error.toReportException())) }
    override suspend fun supportReport(reportId: String, userId: String): Resource<Unit> =
        try {
            when (remoteDataSource.supportReport(reportId, userId)) {
                SupportOutcome.SUPPORTED -> Resource.Success(Unit)
                SupportOutcome.ALREADY_SUPPORTED ->
                    Resource.Error(throwable = ReportException.AlreadySupported)
                SupportOutcome.REPORT_NOT_FOUND ->
                    Resource.Error(throwable = ReportException.NotFound)
            }
        } catch (e: TimeoutCancellationException) {
            Resource.Error(throwable = ReportException.NetworkError)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resource.Error(throwable = e.toReportException())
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