package com.example.fixmystreet.ui.home.state_holder

import com.example.fixmystreet.domain.models.ReportStatus
import com.example.fixmystreet.domain.models.ResolutionEstimate

data class HomeStats(
    val total: Int,
    val resolved: Int,
    val inProgress: Int
)

data class NearbyReportItem(
    val id: String,
    val title: String,
    val placeName: String,
    val distanceMeters: Int,
    val status: ReportStatus,
    val ageInDays: Int,
    val supportersCount: Int,
    val estimatedResolution: ResolutionEstimate?,
    val photoUrl: String?
)

data class HomeUiState(
    val firstName: String = "",
    val stats: HomeStats = HomeStats(total = 0, resolved = 0, inProgress = 0),
    val nearbyReports: List<NearbyReportItem> = emptyList(),
    val unreadNotificationsCount: Int = 0
)