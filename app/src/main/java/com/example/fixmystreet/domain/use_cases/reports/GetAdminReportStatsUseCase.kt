package com.example.fixmystreet.domain.use_cases.reports

import com.example.fixmystreet.common.Resource
import com.example.fixmystreet.data.repositories.ReportRepository
import com.example.fixmystreet.domain.models.AdminReportStats
import javax.inject.Inject

class GetAdminReportStatsUseCase @Inject constructor(
    private val reportRepository: ReportRepository
) {
    suspend operator fun invoke(): Resource<AdminReportStats> =
        reportRepository.getAdminReportStats()
}