package com.example.fixmystreet.domain.use_cases.reports

import com.example.fixmystreet.common.Resource
import com.example.fixmystreet.common.constants.ReportConstants
import com.example.fixmystreet.data.repositories.AuthRepository
import com.example.fixmystreet.data.repositories.ReportRepository
import com.example.fixmystreet.data.repositories.models.ReportException
import com.example.fixmystreet.domain.models.Report
import com.example.fixmystreet.domain.models.ReportStatus
import javax.inject.Inject
import kotlinx.coroutines.flow.first

class UpdateReportStatusUseCase @Inject constructor(
    private val reportRepository: ReportRepository,
    private val authRepository: AuthRepository,
    private val observeIsAdmin: ObserveIsAdminUseCase
) {
    suspend operator fun invoke(
        report: Report,
        newStatus: ReportStatus,
        note: String
    ): Resource<Unit> {
        val actor = authRepository.currentUser.first()
            ?: return Resource.Error(throwable = ReportException.NotAuthenticated)

        if (!observeIsAdmin().first()) {
            return Resource.Error(throwable = ReportException.NotAdmin)
        }
        if (newStatus == report.status) {
            return Resource.Error(throwable = ReportException.StatusUnchanged)
        }

        val cleanNote = note.trim()
            .take(ReportConstants.MAX_STATUS_NOTE_LENGTH)
            .ifEmpty { null }

        return reportRepository.updateReportStatus(report.id, newStatus, cleanNote, actor.id)
    }
}