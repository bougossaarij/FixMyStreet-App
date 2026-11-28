package com.example.fixmystreet.ui.report_list.state_holder

import androidx.annotation.StringRes
import com.example.fixmystreet.domain.models.NearbyReport
import com.example.fixmystreet.domain.models.ReportCategory
import com.example.fixmystreet.domain.models.ReportStatus

data class ReportListUiState(
    val isLoading: Boolean = true,
    val reports: List<NearbyReport> = emptyList(),
    @StringRes val errorMessageRes: Int? = null,
    val query: String = "",
    val selectedCategory: ReportCategory? = null,
    val selectedStatus: ReportStatus? = null,
    val onlyMine: Boolean = false
)
