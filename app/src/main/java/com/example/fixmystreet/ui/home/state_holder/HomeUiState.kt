package com.example.fixmystreet.ui.home.state_holder

import androidx.annotation.StringRes
import com.example.fixmystreet.domain.models.NearbyReport
import com.example.fixmystreet.domain.models.ReportStats

data class HomeUiState(
    val firstName: String = "",
    val stats: ReportStats = ReportStats(total = 0, resolved = 0, inProgress = 0),
    val nearbyReports: List<NearbyReport> = emptyList(),
    val isLoading: Boolean = true,
    @StringRes val errorMessageRes: Int? = null,
    val unreadNotificationsCount: Int = 0
)
