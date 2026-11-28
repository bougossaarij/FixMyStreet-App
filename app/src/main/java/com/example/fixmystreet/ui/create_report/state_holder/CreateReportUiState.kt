package com.example.fixmystreet.ui.create_report.state_holder

import androidx.annotation.StringRes
import com.example.fixmystreet.domain.models.ReportCategory
import com.example.fixmystreet.domain.models.ReportLocation
import com.example.fixmystreet.domain.models.NearbyReport
import com.example.fixmystreet.ui.create_report.ReportPhotoSource

data class CreateReportUiState(
    val title: String = "",
    val description: String = "",
    val category: ReportCategory? = null,
    val photoUri: String? = null,
    val photoSource: ReportPhotoSource? = null,
    val location: ReportLocation? = null,
    val isLocating: Boolean = false,
    val similarReports: List<NearbyReport> = emptyList(),
    val isSubmitting: Boolean = false,
    @StringRes val errorMessageRes: Int? = null,
    val isSubmitted: Boolean = false
)