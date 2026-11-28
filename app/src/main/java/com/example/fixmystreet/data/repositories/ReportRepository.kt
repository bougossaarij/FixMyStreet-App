package com.example.fixmystreet.data.repositories

import com.example.fixmystreet.common.Resource
import com.example.fixmystreet.domain.models.NewReport
import com.example.fixmystreet.domain.models.Report
import kotlinx.coroutines.flow.Flow

interface ReportRepository {

    suspend fun createReport(newReport: NewReport): Resource<Report>

    fun observeReports(): Flow<Resource<List<Report>>>

    fun observeReport(reportId: String): Flow<Resource<Report>>
}