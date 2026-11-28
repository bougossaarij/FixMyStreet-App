package com.example.fixmystreet.domain.use_cases.reports

import com.example.fixmystreet.domain.models.Report
import com.example.fixmystreet.domain.models.ReportStats
import com.example.fixmystreet.domain.models.ReportStatus
import javax.inject.Inject

class GetUserReportStatsUseCase @Inject constructor() {

    /** « En cours » = tous les signalements de l'utilisateur qui ne sont pas encore résolus. */
    operator fun invoke(reports: List<Report>, userId: String?): ReportStats {
        if (userId == null) return ReportStats(total = 0, resolved = 0, inProgress = 0)

        val userReports = reports.filter { report -> report.authorId == userId }
        val resolved = userReports.count { report -> report.status == ReportStatus.RESOLVED }

        return ReportStats(
            total = userReports.size,
            resolved = resolved,
            inProgress = userReports.size - resolved
        )
    }
}