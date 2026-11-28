package com.example.fixmystreet.ui.report_list.state_holder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fixmystreet.common.Resource
import com.example.fixmystreet.common.utils.GeoUtils
import com.example.fixmystreet.domain.models.NearbyReport
import com.example.fixmystreet.domain.models.Report
import com.example.fixmystreet.domain.models.ReportCategory
import com.example.fixmystreet.domain.models.ReportLocation
import com.example.fixmystreet.domain.models.ReportStatus
import com.example.fixmystreet.domain.models.User
import com.example.fixmystreet.domain.use_cases.authentication.ObserveCurrentUserUseCase
import com.example.fixmystreet.domain.use_cases.reports.GetCurrentLocationUseCase
import com.example.fixmystreet.domain.use_cases.reports.GetNearbyReportsUseCase
import com.example.fixmystreet.domain.use_cases.reports.ObserveReportsUseCase
import com.example.fixmystreet.ui.create_report.toReportMessageRes
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.math.roundToInt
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
class ReportListViewModel @Inject constructor(
    private val observeReports: ObserveReportsUseCase,
    observeCurrentUser: ObserveCurrentUserUseCase,
    private val getCurrentLocation: GetCurrentLocationUseCase,
    private val getNearbyReports: GetNearbyReportsUseCase
) : ViewModel() {

    private val controls = MutableStateFlow(ListControls())
    private val retryCount = MutableStateFlow(0)
    private val userLocation = MutableStateFlow<ReportLocation?>(null)

    init {
        fetchLocation()
    }

    private fun fetchLocation() {
        viewModelScope.launch {
            val result = getCurrentLocation()
            if (result is Resource.Success) {
                userLocation.value = result.data
            }
        }
    }

    val uiState: StateFlow<ReportListUiState> = combine(
        retryCount.flatMapLatest { observeReports() },
        observeCurrentUser(),
        userLocation,
        controls
    ) { resource, user, location, currentControls ->
        buildState(resource, user, location, currentControls)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ReportListUiState()
    )

    fun setOnlyMine(onlyMine: Boolean) {
        controls.update { it.copy(onlyMine = onlyMine) }
    }

    fun onQueryChange(query: String) {
        controls.update { it.copy(query = query) }
    }

    fun onCategorySelected(category: ReportCategory?) {
        controls.update { it.copy(category = category) }
    }

    fun onStatusSelected(status: ReportStatus?) {
        controls.update { it.copy(status = status) }
    }

    fun onRetryClick() {
        retryCount.update { it + 1 }
    }

    private fun buildState(
        resource: Resource<List<Report>>,
        user: User?,
        location: ReportLocation?,
        currentControls: ListControls
    ): ReportListUiState {
        val base = ReportListUiState(
            query = currentControls.query,
            selectedCategory = currentControls.category,
            selectedStatus = currentControls.status,
            onlyMine = currentControls.onlyMine
        )

        return when (resource) {
            Resource.Loading -> base.copy(isLoading = true)
            is Resource.Error -> base.copy(
                isLoading = false,
                errorMessageRes = resource.throwable.toReportMessageRes()
            )
            is Resource.Success -> {
                val allReports = resource.data
                val filteredReports = if (currentControls.onlyMine) {
                    val myReports = allReports.filter { report -> report.authorId == user?.id }
                    val query = currentControls.query.trim()
                    myReports
                        .filter { report ->
                            (currentControls.category == null || report.category == currentControls.category) &&
                                    (currentControls.status == null || report.status == currentControls.status) &&
                                    (query.isEmpty() || report.matches(query))
                        }
                        .sortedByDescending { it.createdAt }
                        .map { report ->
                            val distance = if (location != null) {
                                GeoUtils.distanceMeters(
                                    latitude1 = location.latitude,
                                    longitude1 = location.longitude,
                                    latitude2 = report.location.latitude,
                                    longitude2 = report.location.longitude
                                ).roundToInt()
                            } else null
                            NearbyReport(report = report, distanceMeters = distance)
                        }
                } else {
                    val nearby = getNearbyReports(
                        reports = allReports,
                        userLocation = location,
                        userId = user?.id,
                        limit = Int.MAX_VALUE
                    )
                    val query = currentControls.query.trim()
                    nearby.filter { item ->
                        val report = item.report
                        (currentControls.category == null || report.category == currentControls.category) &&
                                (currentControls.status == null || report.status == currentControls.status) &&
                                (query.isEmpty() || report.matches(query))
                    }
                }

                base.copy(
                    isLoading = false,
                    reports = filteredReports
                )
            }
        }
    }

    private fun Report.matches(query: String): Boolean =
        title.contains(query, ignoreCase = true) ||
                description.contains(query, ignoreCase = true) ||
                location.address?.contains(query, ignoreCase = true) == true

    private data class ListControls(
        val query: String = "",
        val category: ReportCategory? = null,
        val status: ReportStatus? = null,
        val onlyMine: Boolean = false
    )
}
