package com.example.fixmystreet.ui.admin.state_holder

import com.example.fixmystreet.domain.models.AdminReportStats
import com.example.fixmystreet.domain.models.Report
import com.example.fixmystreet.domain.models.ReportStatus

data class AdminReportsUiState(
    val isLoading: Boolean = true,
    val reports: List<Report> = emptyList(),
    val selectedStatus: ReportStatus? = null,
    val stats: AdminReportStats? = null,
    val canLoadMore: Boolean = false,
    val errorMessageRes: Int? = null
)