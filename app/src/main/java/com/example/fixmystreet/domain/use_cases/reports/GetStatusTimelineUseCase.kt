package com.example.fixmystreet.domain.use_cases.reports

import com.example.fixmystreet.domain.models.Report
import com.example.fixmystreet.domain.models.ReportStatus
import com.example.fixmystreet.domain.models.TimelineStep
import com.example.fixmystreet.domain.models.TimelineStepState
import javax.inject.Inject

class GetStatusTimelineUseCase @Inject constructor() {

    /** Construit les quatre étapes du suivi, dans l'ordre, avec leur état et leur date. */
    operator fun invoke(report: Report): List<TimelineStep> {
        val currentIndex = ReportStatus.entries.indexOf(report.status)

        return ReportStatus.entries.mapIndexed { index, status ->
            val entry = report.statusHistory.lastOrNull { it.status == status }
            val timestamp = entry?.timestamp
                ?: if (status == ReportStatus.REPORTED) report.createdAt else null

            val state = if (index <= currentIndex) {
                TimelineStepState.DONE
            } else {
                TimelineStepState.PENDING
            }

            TimelineStep(status = status, state = state, timestamp = timestamp, note = entry?.note)
        }
    }
}
