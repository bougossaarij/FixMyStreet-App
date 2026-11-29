package com.example.fixmystreet.ui.report_details.state_holder

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fixmystreet.common.Resource
import com.example.fixmystreet.domain.use_cases.reports.GetStatusTimelineUseCase
import com.example.fixmystreet.domain.use_cases.reports.ObserveReportUseCase
import com.example.fixmystreet.ui.create_report.toReportMessageRes
import com.example.fixmystreet.ui.navigation.REPORT_ID_ARG
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ReportTrackingViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val observeReport: ObserveReportUseCase,
    private val getStatusTimeline: GetStatusTimelineUseCase
) : ViewModel() {

    private val reportId: String = savedStateHandle.get<String>(REPORT_ID_ARG).orEmpty()
    private val retryCount = MutableStateFlow(0)

    val uiState: StateFlow<ReportTrackingUiState> = retryCount
        .flatMapLatest { observeReport(reportId) }
        .map { resource ->
            when (resource) {
                Resource.Loading -> ReportTrackingUiState(isLoading = true)
                is Resource.Error -> ReportTrackingUiState(
                    isLoading = false,
                    errorMessageRes = resource.throwable.toReportMessageRes()
                )
                is Resource.Success -> ReportTrackingUiState(
                    isLoading = false,
                    report = resource.data,
                    steps = getStatusTimeline(resource.data)
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ReportTrackingUiState()
        )

    fun onRetryClick() {
        retryCount.update { it + 1 }
    }
}