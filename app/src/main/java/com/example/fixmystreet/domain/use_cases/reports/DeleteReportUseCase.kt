package com.example.fixmystreet.domain.use_cases.reports

import com.example.fixmystreet.common.Resource
import com.example.fixmystreet.data.repositories.AuthRepository
import com.example.fixmystreet.data.repositories.ReportRepository
import com.example.fixmystreet.data.repositories.models.ReportException
import javax.inject.Inject
import kotlinx.coroutines.flow.first

class DeleteReportUseCase @Inject constructor(
    private val reportRepository: ReportRepository,
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(reportId: String): Resource<Unit> {
        val user = authRepository.currentUser.first()
            ?: return Resource.Error(throwable = ReportException.NotAuthenticated)

        return reportRepository.deleteReport(reportId, user.id)
    }
}
