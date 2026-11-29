package com.example.fixmystreet.ui.report_details.state_holder

import androidx.annotation.StringRes
import com.example.fixmystreet.domain.models.Report
import com.example.fixmystreet.domain.models.TimelineStep

data class ReportTrackingUiState(
    val isLoading: Boolean = true,
    val report: Report? = null,
    val steps: List<TimelineStep> = emptyList(),
    @StringRes val errorMessageRes: Int? = null
)