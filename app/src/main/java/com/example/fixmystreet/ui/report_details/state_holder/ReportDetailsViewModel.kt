package com.example.fixmystreet.ui.report_details.state_holder

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fixmystreet.common.Resource
import com.example.fixmystreet.domain.models.Report
import com.example.fixmystreet.domain.models.User
import com.example.fixmystreet.domain.use_cases.authentication.ObserveCurrentUserUseCase
import com.example.fixmystreet.domain.use_cases.reports.DeleteReportUseCase
import com.example.fixmystreet.domain.use_cases.reports.ObserveHasSupportedUseCase
import com.example.fixmystreet.domain.use_cases.reports.ObserveReportUseCase
import com.example.fixmystreet.domain.use_cases.reports.SupportReportUseCase
import com.example.fixmystreet.ui.create_report.toReportMessageRes
import com.example.fixmystreet.ui.navigation.REPORT_ID_ARG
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
class ReportDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val observeReport: ObserveReportUseCase,
    observeCurrentUser: ObserveCurrentUserUseCase,
    observeHasSupported: ObserveHasSupportedUseCase,
    private val supportReport: SupportReportUseCase,
    private val deleteReport: DeleteReportUseCase
) : ViewModel() {

    private val reportId: String = savedStateHandle.get<String>(REPORT_ID_ARG).orEmpty()
    private val retryCount = MutableStateFlow(0)
    private val actions = MutableStateFlow(ActionsState())

    val uiState: StateFlow<ReportDetailsUiState> = combine(
        retryCount.flatMapLatest { observeReport(reportId) },
        observeCurrentUser(),
        observeHasSupported(reportId),
        actions
    ) { resource, user, hasSupported, currentActions ->
        buildState(resource, user, hasSupported, currentActions)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ReportDetailsUiState()
    )

    fun onRetryClick() {
        retryCount.update { it + 1 }
    }

    fun onSupportClick() {
        val report = uiState.value.report ?: return
        if (actions.value.isSupporting) return

        viewModelScope.launch {
            actions.update { it.copy(isSupporting = true, supportErrorRes = null) }
            val result = supportReport(report)
            actions.update {
                it.copy(
                    isSupporting = false,
                    supportErrorRes = (result as? Resource.Error)?.throwable?.toReportMessageRes()
                )
            }
        }
    }

    fun onDeleteClick() {
        actions.update { it.copy(showDeleteConfirmation = true, deleteErrorRes = null) }
    }

    fun onDeleteDismiss() {
        actions.update { it.copy(showDeleteConfirmation = false) }
    }

    fun onDeleteConfirm() {
        val report = uiState.value.report ?: return
        if (actions.value.isDeleting) return

        viewModelScope.launch {
            actions.update {
                it.copy(
                    isDeleting = true,
                    showDeleteConfirmation = false,
                    deleteErrorRes = null
                )
            }
            val result = deleteReport(report.id)
            actions.update {
                it.copy(
                    isDeleting = false,
                    isDeleted = result is Resource.Success,
                    deleteErrorRes = (result as? Resource.Error)?.throwable?.toReportMessageRes()
                )
            }
        }
    }

    private fun buildState(
        resource: Resource<Report>,
        user: User?,
        hasSupported: Boolean,
        currentActions: ActionsState
    ): ReportDetailsUiState = when (resource) {
        Resource.Loading -> ReportDetailsUiState(isLoading = true)
        is Resource.Error -> ReportDetailsUiState(
            isLoading = false,
            errorMessageRes = resource.throwable.toReportMessageRes()
        )
        is Resource.Success -> ReportDetailsUiState(
            isLoading = false,
            report = resource.data,
            isOwnReport = user != null && resource.data.authorId == user.id,
            hasSupported = hasSupported,
            isSupporting = currentActions.isSupporting,
            supportErrorRes = currentActions.supportErrorRes,
            showDeleteConfirmation = currentActions.showDeleteConfirmation,
            isDeleting = currentActions.isDeleting,
            deleteErrorRes = currentActions.deleteErrorRes,
            isDeleted = currentActions.isDeleted
        )
    }

    private data class ActionsState(
        val isSupporting: Boolean = false,
        val supportErrorRes: Int? = null,
        val showDeleteConfirmation: Boolean = false,
        val isDeleting: Boolean = false,
        val deleteErrorRes: Int? = null,
        val isDeleted: Boolean = false
    )
}
