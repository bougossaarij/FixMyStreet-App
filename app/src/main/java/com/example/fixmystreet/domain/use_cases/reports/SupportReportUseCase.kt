package com.example.fixmystreet.domain.use_cases.reports

import com.example.fixmystreet.common.Resource
import com.example.fixmystreet.data.repositories.AuthRepository
import com.example.fixmystreet.data.repositories.ReportRepository
import com.example.fixmystreet.data.repositories.models.ReportException
import com.example.fixmystreet.domain.models.Report
import javax.inject.Inject
import kotlinx.coroutines.flow.first

class SupportReportUseCase @Inject constructor(
    private val reportRepository: ReportRepository,
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(report: Report): Resource<Unit> {
        val user = authRepository.currentUser.first()
            ?: return Resource.Error(throwable = ReportException.NotAuthenticated)

        if (report.authorId == user.id) {
            return Resource.Error(throwable = ReportException.CannotSupportOwnReport)
        }
        return reportRepository.supportReport(report.id, user.id)
    }
}