package com.example.fixmystreet.ui.report_details.state_holder

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fixmystreet.common.Resource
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
class ReportDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val observeReport: ObserveReportUseCase
) : ViewModel() {

    private val reportId: String = savedStateHandle.get<String>(REPORT_ID_ARG).orEmpty()
    private val retryCount = MutableStateFlow(0)

    val uiState: StateFlow<ReportDetailsUiState> = retryCount
        .flatMapLatest { observeReport(reportId) }
        .map { resource ->
            when (resource) {
                Resource.Loading -> ReportDetailsUiState(isLoading = true)
                is Resource.Error -> ReportDetailsUiState(
                    isLoading = false,
                    errorMessageRes = resource.throwable.toReportMessageRes()
                )
                is Resource.Success -> ReportDetailsUiState(
                    isLoading = false,
                    report = resource.data
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ReportDetailsUiState()
        )

    fun onRetryClick() {
        retryCount.update { it + 1 }
    }
}