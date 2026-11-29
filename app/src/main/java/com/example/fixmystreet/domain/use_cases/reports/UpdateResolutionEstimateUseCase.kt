package com.example.fixmystreet.domain.use_cases.reports

import com.example.fixmystreet.common.Resource
import com.example.fixmystreet.common.constants.ReportConstants
import com.example.fixmystreet.data.repositories.AuthRepository
import com.example.fixmystreet.data.repositories.ReportRepository
import com.example.fixmystreet.data.repositories.models.ReportException
import com.example.fixmystreet.domain.models.ResolutionEstimate
import javax.inject.Inject
import kotlinx.coroutines.flow.first

class UpdateResolutionEstimateUseCase @Inject constructor(
    private val reportRepository: ReportRepository,
    private val authRepository: AuthRepository,
    private val observeIsAdmin: ObserveIsAdminUseCase
) {
    suspend operator fun invoke(reportId: String, minDays: Int, maxDays: Int): Resource<Unit> {
        val actor = authRepository.currentUser.first()
            ?: return Resource.Error(throwable = ReportException.NotAuthenticated)

        if (!observeIsAdmin().first()) {
            return Resource.Error(throwable = ReportException.NotAdmin)
        }

        val isValid = minDays >= 1 &&
                maxDays >= minDays &&
                maxDays <= ReportConstants.MAX_ESTIMATE_DAYS
        if (!isValid) {
            return Resource.Error(throwable = ReportException.InvalidEstimate)
        }

        return reportRepository.updateResolutionEstimate(
            reportId = reportId,
            estimate = ResolutionEstimate(minDays = minDays, maxDays = maxDays),
            actorId = actor.id
        )
    }
}