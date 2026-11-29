package com.example.fixmystreet.ui.report_details.state_holder

import androidx.annotation.StringRes
import com.example.fixmystreet.domain.models.Report

data class ReportDetailsUiState(
    val isLoading: Boolean = true,
    val report: Report? = null,
    @StringRes val errorMessageRes: Int? = null,
    val isOwnReport: Boolean = false,
    val hasSupported: Boolean = false,
    val isSupporting: Boolean = false,
    @StringRes val supportErrorRes: Int? = null,
    val showDeleteConfirmation: Boolean = false,
    val isDeleting: Boolean = false,
    @StringRes val deleteErrorRes: Int? = null,
    val isDeleted: Boolean = false
)
