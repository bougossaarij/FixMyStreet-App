package com.example.fixmystreet.ui.report_list.state_holder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fixmystreet.common.Resource
import com.example.fixmystreet.domain.models.Report
import com.example.fixmystreet.domain.models.ReportCategory
import com.example.fixmystreet.domain.models.ReportFilter
import com.example.fixmystreet.domain.models.ReportStatus
import com.example.fixmystreet.domain.models.User
import com.example.fixmystreet.domain.use_cases.authentication.ObserveCurrentUserUseCase
import com.example.fixmystreet.domain.use_cases.reports.FilterReportsUseCase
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

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ReportListViewModel @Inject constructor(
    private val observeReports: ObserveReportsUseCase,
    observeCurrentUser: ObserveCurrentUserUseCase,
    private val filterReports: FilterReportsUseCase
) : ViewModel() {

    private val controls = MutableStateFlow(ListControls())
    private val retryCount = MutableStateFlow(0)

    val uiState: StateFlow<ReportListUiState> = combine(
        retryCount.flatMapLatest { observeReports() },
        observeCurrentUser(),
        controls
    ) { resource, user, currentControls ->
        buildState(resource, user, currentControls)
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
            is Resource.Success -> base.copy(
                isLoading = false,
                reports = filterReports(
                    reports = resource.data,
                    filter = ReportFilter(
                        query = currentControls.query,
                        category = currentControls.category,
                        status = currentControls.status,
                        // Sans utilisateur connecté, "Mes signalements" reste vide
                        authorId = if (currentControls.onlyMine) user?.id.orEmpty() else null
                    )
                )
            )
        }
    }

    private data class ListControls(
        val query: String = "",
        val category: ReportCategory? = null,
        val status: ReportStatus? = null,
        val onlyMine: Boolean = false
    )
}