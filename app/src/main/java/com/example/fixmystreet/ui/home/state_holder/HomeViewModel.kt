package com.example.fixmystreet.ui.home.state_holder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fixmystreet.domain.models.ReportStatus
import com.example.fixmystreet.domain.models.ResolutionEstimate
import com.example.fixmystreet.domain.use_cases.authentication.ObserveCurrentUserUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class HomeViewModel @Inject constructor(
    observeCurrentUser: ObserveCurrentUserUseCase
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = observeCurrentUser()
        .map { user ->
            HomeSampleData.toUiState(
                firstName = user?.fullName?.trim()?.substringBefore(' ').orEmpty()
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HomeSampleData.toUiState(firstName = "")
        )
}

/**
 * DONNÉES D'EXEMPLE PROVISOIRES.
 * Les signalements n'existent pas encore côté Data. Ce bloc sera supprimé et remplacé
 * par les vrais use cases (ObserveReportsUseCase) quand ReportRepositoryImpl sera écrit.
 */
private object HomeSampleData {

    fun toUiState(firstName: String) = HomeUiState(
        firstName = firstName,
        stats = HomeStats(total = 12, resolved = 8, inProgress = 4),
        nearbyReports = listOf(
            NearbyReportItem(
                id = "sample-1",
                title = "Nid-de-poule dangereux",
                placeName = "Centre-ville",
                distanceMeters = 250,
                status = ReportStatus.REPORTED,
                ageInDays = 10,
                supportersCount = 27,
                estimatedResolution = ResolutionEstimate(minDays = 3, maxDays = 5),
                photoUrl = null
            )
        ),
        unreadNotificationsCount = 2
    )
}