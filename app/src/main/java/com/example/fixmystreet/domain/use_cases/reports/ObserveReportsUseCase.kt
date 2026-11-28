package com.example.fixmystreet.domain.use_cases.reports

import com.example.fixmystreet.common.Resource
import com.example.fixmystreet.data.repositories.ReportRepository
import com.example.fixmystreet.domain.models.Report
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveReportsUseCase @Inject constructor(
    private val reportRepository: ReportRepository
) {
    operator fun invoke(): Flow<Resource<List<Report>>> = reportRepository.observeReports()
}