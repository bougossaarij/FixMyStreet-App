package com.example.fixmystreet.data.repositories

import com.example.fixmystreet.common.Resource
import com.example.fixmystreet.domain.models.NewReport
import com.example.fixmystreet.domain.models.Report
import com.example.fixmystreet.domain.models.ReportCategory
import kotlinx.coroutines.flow.Flow

interface ReportRepository {

    suspend fun createReport(newReport: NewReport): Resource<Report>

    fun observeReports(): Flow<Resource<List<Report>>>

    fun observeReport(reportId: String): Flow<Resource<Report>>
    suspend fun supportReport(reportId: String, userId: String): Resource<Unit>

    fun observeHasSupported(reportId: String, userId: String): Flow<Boolean>
    suspend fun findReportsInLatitudeBand(
        category: ReportCategory,
        minLatitude: Double,
        maxLatitude: Double
    ): Resource<List<Report>>
}