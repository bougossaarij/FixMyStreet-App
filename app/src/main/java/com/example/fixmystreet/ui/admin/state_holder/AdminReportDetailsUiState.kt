package com.example.fixmystreet.ui.admin.state_holder

import com.example.fixmystreet.domain.models.Report
import com.example.fixmystreet.domain.models.ReportStatus

data class AdminReportDetailsUiState(
    val isLoading: Boolean = true,
    val report: Report? = null,
    val errorMessageRes: Int? = null,
    val selectedStatus: ReportStatus? = null,
    val minDaysText: String = "",
    val maxDaysText: String = "",
    val note: String = "",
    val isStatusChanged: Boolean = false,
    val hasChanges: Boolean = false,
    val isSaving: Boolean = false,
    val saveErrorRes: Int? = null,
    val isSaved: Boolean = false
)
