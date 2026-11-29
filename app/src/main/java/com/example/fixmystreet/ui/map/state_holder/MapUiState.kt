package com.example.fixmystreet.ui.map.state_holder

import androidx.annotation.StringRes
import com.example.fixmystreet.domain.models.Report
import com.example.fixmystreet.domain.models.ReportCategory
import com.example.fixmystreet.domain.models.ReportLocation

data class MapUiState(
    val isLoading: Boolean = true,
    val reports: List<Report> = emptyList(),
    val selectedReport: Report? = null,
    val selectedCategory: ReportCategory? = null,
    val userLocation: ReportLocation? = null,
    val isLocating: Boolean = false,
    /** Augmente à chaque position obtenue : l'écran recentre alors la carte. */
    val recenterRequest: Int = 0,
    @StringRes val errorMessageRes: Int? = null,
    @StringRes val locationMessageRes: Int? = null
)