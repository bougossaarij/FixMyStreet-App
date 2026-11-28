package com.example.fixmystreet.ui.home.state_holder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fixmystreet.common.Resource
import com.example.fixmystreet.domain.models.Report
import com.example.fixmystreet.domain.models.ReportLocation
import com.example.fixmystreet.domain.models.User
import com.example.fixmystreet.domain.use_cases.authentication.ObserveCurrentUserUseCase
import com.example.fixmystreet.domain.use_cases.reports.GetCurrentLocationUseCase
import com.example.fixmystreet.domain.use_cases.reports.GetNearbyReportsUseCase
import com.example.fixmystreet.domain.use_cases.reports.GetUserReportStatsUseCase
import com.example.fixmystreet.domain.use_cases.reports.ObserveReportsUseCase
import com.example.fixmystreet.ui.create_report.toReportMessageRes
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    observeCurrentUser: ObserveCurrentUserUseCase,
    private val observeReports: ObserveReportsUseCase,
    private val getCurrentLocation: GetCurrentLocationUseCase,
    private val getUserReportStats: GetUserReportStatsUseCase,
    private val getNearbyReports: GetNearbyReportsUseCase
) : ViewModel() {

    private val userLocation = MutableStateFlow<ReportLocation?>(null)
    private val retryCount = MutableStateFlow(0)

    init {
        refreshLocation()
    }

    val uiState: StateFlow<HomeUiState> = combine(
        observeCurrentUser(),
        retryCount.flatMapLatest { observeReports() },
        userLocation
    ) { user, reportsResource, location ->
        buildState(user, reportsResource, location)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState()
    )

    fun onRetryClick() {
        retryCount.update { it + 1 }
    }

    /**
     * Essaie d'obtenir la position une fois. Sans permission ou sans signal, on ignore
     * l'erreur : l'accueil affiche alors les signalements les plus récents.
     */
    private fun refreshLocation() {
        viewModelScope.launch {
            val result = getCurrentLocation()
            if (result is Resource.Success) userLocation.value = result.data
        }
    }

    private fun buildState(
        user: User?,
        reportsResource: Resource<List<Report>>,
        location: ReportLocation?
    ): HomeUiState {
        val firstName = user?.fullName?.trim()?.substringBefore(' ').orEmpty()

        return when (reportsResource) {
            Resource.Loading -> HomeUiState(firstName = firstName, isLoading = true)
            is Resource.Error -> HomeUiState(
                firstName = firstName,
                isLoading = false,
                errorMessageRes = reportsResource.throwable.toReportMessageRes()
            )
            is Resource.Success -> HomeUiState(
                firstName = firstName,
                isLoading = false,
                stats = getUserReportStats(reportsResource.data, user?.id),
                nearbyReports = getNearbyReports(reportsResource.data, location, userId = user?.id, limit = 3)
            )
        }
    }
}
