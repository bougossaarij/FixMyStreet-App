package com.example.fixmystreet.domain.use_cases.reports

import com.example.fixmystreet.common.Resource
import com.example.fixmystreet.data.repositories.ReportRepository
import com.example.fixmystreet.domain.models.Report
import com.example.fixmystreet.domain.models.ReportStatus
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveAdminReportsUseCase @Inject constructor(
    private val reportRepository: ReportRepository
) {
    operator fun invoke(status: ReportStatus?, limit: Int): Flow<Resource<List<Report>>> =
        reportRepository.observeAdminReports(status, limit)
}