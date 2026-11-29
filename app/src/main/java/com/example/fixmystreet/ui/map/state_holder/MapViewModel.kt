package com.example.fixmystreet.ui.map.state_holder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fixmystreet.R
import com.example.fixmystreet.common.Resource
import com.example.fixmystreet.domain.models.Report
import com.example.fixmystreet.domain.models.ReportCategory
import com.example.fixmystreet.domain.models.ReportFilter
import com.example.fixmystreet.domain.models.ReportLocation
import com.example.fixmystreet.domain.use_cases.reports.FilterReportsUseCase
import com.example.fixmystreet.domain.use_cases.reports.GetCurrentLocationUseCase
import com.example.fixmystreet.domain.use_cases.reports.ObserveReportsUseCase
import com.example.fixmystreet.ui.create_report.toLocationMessageRes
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
class MapViewModel @Inject constructor(
    private val observeReports: ObserveReportsUseCase,
    private val filterReports: FilterReportsUseCase,
    private val getCurrentLocation: GetCurrentLocationUseCase
) : ViewModel() {

    private val controls = MutableStateFlow(MapControls())
    private val locationState = MutableStateFlow(LocationState())
    private val retryCount = MutableStateFlow(0)

    val uiState: StateFlow<MapUiState> = combine(
        retryCount.flatMapLatest { observeReports() },
        controls,
        locationState
    ) { resource, currentControls, location ->
        buildState(resource, currentControls, location)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MapUiState()
    )

    fun onCategorySelected(category: ReportCategory?) {
        controls.update { it.copy(category = category) }
    }

    fun onMarkerClick(reportId: String) {
        controls.update { it.copy(selectedReportId = reportId) }
    }

    fun onMapClick() {
        controls.update { it.copy(selectedReportId = null) }
    }

    fun onRetryClick() {
        retryCount.update { it + 1 }
    }

    /** À appeler une fois la permission de localisation accordée. */
    fun onLocateClick() {
        if (locationState.value.isLocating) return

        viewModelScope.launch {
            locationState.update { it.copy(isLocating = true, messageRes = null) }
            when (val result = getCurrentLocation()) {
                is Resource.Success -> locationState.update {
                    it.copy(
                        isLocating = false,
                        location = result.data,
                        recenterRequest = it.recenterRequest + 1
                    )
                }
                is Resource.Error -> locationState.update {
                    it.copy(
                        isLocating = false,
                        messageRes = result.throwable.toLocationMessageRes()
                    )
                }
                Resource.Loading -> Unit
            }
        }
    }

    fun onLocationPermissionDenied() {
        locationState.update { it.copy(messageRes = R.string.error_location_permission) }
    }

    private fun buildState(
        resource: Resource<List<Report>>,
        currentControls: MapControls,
        location: LocationState
    ): MapUiState {
        val base = MapUiState(
            selectedCategory = currentControls.category,
            userLocation = location.location,
            isLocating = location.isLocating,
            recenterRequest = location.recenterRequest,
            locationMessageRes = location.messageRes
        )

        return when (resource) {
            Resource.Loading -> base.copy(isLoading = true)
            is Resource.Error -> base.copy(
                isLoading = false,
                errorMessageRes = resource.throwable.toReportMessageRes()
            )
            is Resource.Success -> {
                val reports = filterReports(
                    reports = resource.data,
                    filter = ReportFilter(category = currentControls.category)
                )
                base.copy(
                    isLoading = false,
                    reports = reports,
                    // Un marqueur filtré disparaît : sa carte se ferme avec lui
                    selectedReport = reports.firstOrNull { it.id == currentControls.selectedReportId }
                )
            }
        }
    }

    private data class MapControls(
        val category: ReportCategory? = null,
        val selectedReportId: String? = null
    )

    private data class LocationState(
        val location: ReportLocation? = null,
        val isLocating: Boolean = false,
        val recenterRequest: Int = 0,
        val messageRes: Int? = null
    )
}