package com.example.fixmystreet.domain.use_cases.reports

import com.example.fixmystreet.domain.models.Report
import com.example.fixmystreet.domain.models.ReportFilter
import javax.inject.Inject

class FilterReportsUseCase @Inject constructor() {

    operator fun invoke(reports: List<Report>, filter: ReportFilter): List<Report> {
        val query = filter.query.trim()

        return reports.filter { report ->
            (filter.category == null || report.category == filter.category) &&
                    (filter.status == null || report.status == filter.status) &&
                    (filter.authorId == null || report.authorId == filter.authorId) &&
                    (query.isEmpty() || report.matches(query))
        }
    }

    private fun Report.matches(query: String): Boolean =
        title.contains(query, ignoreCase = true) ||
                description.contains(query, ignoreCase = true) ||
                location.address?.contains(query, ignoreCase = true) == true
}