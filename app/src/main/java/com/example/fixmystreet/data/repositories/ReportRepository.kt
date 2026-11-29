package com.example.fixmystreet.data.repositories

import com.example.fixmystreet.common.Resource
import com.example.fixmystreet.domain.models.NewReport
import com.example.fixmystreet.domain.models.Report
import com.example.fixmystreet.domain.models.ReportCategory
import com.example.fixmystreet.domain.models.ReportStatus
import com.example.fixmystreet.domain.models.ResolutionEstimate
import kotlinx.coroutines.flow.Flow
import com.example.fixmystreet.domain.models.AdminReportStats

interface ReportRepository {

    suspend fun createReport(newReport: NewReport): Resource<Report>

    fun observeReports(): Flow<Resource<List<Report>>>

    fun observeReport(reportId: String): Flow<Resource<Report>>
    suspend fun supportReport(reportId: String, userId: String): Resource<Unit>
    suspend fun deleteReport(reportId: String, userId: String): Resource<Unit>
    fun observeHasSupported(reportId: String, userId: String): Flow<Boolean>
    suspend fun findReportsInLatitudeBand(
        category: ReportCategory,
        minLatitude: Double,
        maxLatitude: Double
    ): Resource<List<Report>>
    suspend fun updateReportStatus(
        reportId: String,
        status: ReportStatus,
        note: String?,
        actorId: String
    ): Resource<Unit>

    suspend fun updateResolutionEstimate(
        reportId: String,
        estimate: ResolutionEstimate,
        actorId: String
    ): Resource<Unit>
    suspend fun getAdminReportStats(): Resource<AdminReportStats>
    fun observeAdminReports(status: ReportStatus?, limit: Int): Flow<Resource<List<Report>>>
}