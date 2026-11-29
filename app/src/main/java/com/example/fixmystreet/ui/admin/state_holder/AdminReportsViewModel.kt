package com.example.fixmystreet.ui.admin.state_holder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fixmystreet.common.Resource
import com.example.fixmystreet.domain.models.AdminReportStats
import com.example.fixmystreet.domain.models.Report
import com.example.fixmystreet.domain.models.ReportStatus
import com.example.fixmystreet.domain.use_cases.reports.GetAdminReportStatsUseCase
import com.example.fixmystreet.domain.use_cases.reports.ObserveAdminReportsUseCase
import com.example.fixmystreet.ui.create_report.toReportMessageRes
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.scan
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class AdminReportsViewModel @Inject constructor(
    private val observeAdminReports: ObserveAdminReportsUseCase,
    private val getAdminReportStats: GetAdminReportStatsUseCase
) : ViewModel() {

    private val controls = MutableStateFlow(ListControls())
    private val retryCount = MutableStateFlow(0)
    private val stats = MutableStateFlow<AdminReportStats?>(null)

    /**
     * « scan » garde l'état précédent : pendant « Charger plus », la liste déjà
     * affichée reste visible au lieu de disparaître le temps du chargement.
     */
    private val listState: Flow<AdminReportsUiState> =
        combine(controls, retryCount) { currentControls, _ -> currentControls }
            .flatMapLatest { currentControls ->
                observeAdminReports(currentControls.status, currentControls.limit)
                    .map { resource -> currentControls to resource }
            }
            .scan(AdminReportsUiState()) { previous, (currentControls, resource) ->
                reduce(previous, currentControls, resource)
            }

    val uiState: StateFlow<AdminReportsUiState> = combine(listState, stats) { list, currentStats ->
        list.copy(stats = currentStats)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AdminReportsUiState()
    )

    fun onStatusSelected(status: ReportStatus?) {
        // Nouveau filtre : on repart de la première page
        controls.value = ListControls(status = status)
    }

    fun onLoadMoreClick() {
        controls.update { it.copy(limit = it.limit + PAGE_SIZE) }
    }

    fun onRetryClick() {
        retryCount.update { it + 1 }
        refreshStats()
    }

    /** Les statistiques sont comptées côté Firestore : on les recompte quand l'écran revient au premier plan. */
    fun refreshStats() {
        viewModelScope.launch {
            val result = getAdminReportStats()
            if (result is Resource.Success) {
                stats.value = result.data
            }
        }
    }

    private fun reduce(
        previous: AdminReportsUiState,
        currentControls: ListControls,
        resource: Resource<List<Report>>
    ): AdminReportsUiState = when (resource) {
        Resource.Loading -> previous.copy(
            isLoading = true,
            selectedStatus = currentControls.status,
            // Si le filtre a changé, les anciennes cartes ne correspondent plus
            reports = if (previous.selectedStatus == currentControls.status) {
                previous.reports
            } else {
                emptyList()
            },
            errorMessageRes = null
        )

        is Resource.Error -> previous.copy(
            isLoading = false,
            selectedStatus = currentControls.status,
            errorMessageRes = resource.throwable.toReportMessageRes()
        )

        is Resource.Success -> previous.copy(
            isLoading = false,
            selectedStatus = currentControls.status,
            reports = resource.data,
            // S'il y a autant de cartes que demandé, il en reste peut-être d'autres
            canLoadMore = resource.data.size >= currentControls.limit,
            errorMessageRes = null
        )
    }

    private data class ListControls(
        val status: ReportStatus? = null,
        val limit: Int = PAGE_SIZE
    )

    private companion object {
        const val PAGE_SIZE = 20
    }
}