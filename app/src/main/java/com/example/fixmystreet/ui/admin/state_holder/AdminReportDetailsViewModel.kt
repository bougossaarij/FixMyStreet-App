package com.example.fixmystreet.ui.admin.state_holder

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fixmystreet.R
import com.example.fixmystreet.common.Resource
import com.example.fixmystreet.common.constants.ReportConstants
import com.example.fixmystreet.domain.models.Report
import com.example.fixmystreet.domain.models.ReportStatus
import com.example.fixmystreet.domain.use_cases.reports.ObserveReportUseCase
import com.example.fixmystreet.domain.use_cases.reports.UpdateReportStatusUseCase
import com.example.fixmystreet.domain.use_cases.reports.UpdateResolutionEstimateUseCase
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
class AdminReportDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val observeReport: ObserveReportUseCase,
    private val updateReportStatus: UpdateReportStatusUseCase,
    private val updateResolutionEstimate: UpdateResolutionEstimateUseCase
) : ViewModel() {

    private val reportId: String = savedStateHandle.get<String>(REPORT_ID_ARG).orEmpty()
    private val retryCount = MutableStateFlow(0)

    private val draft = MutableStateFlow(Draft())
    private val actions = MutableStateFlow(ActionsState())

    val uiState: StateFlow<AdminReportDetailsUiState> = combine(
        retryCount.flatMapLatest { observeReport(reportId) },
        draft,
        actions
    ) { resource, currentDraft, currentActions ->
        buildState(resource, currentDraft, currentActions)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AdminReportDetailsUiState()
    )

    fun onRetryClick() {
        retryCount.update { it + 1 }
    }

    fun onStatusSelected(status: ReportStatus) {
        draft.update { it.copy(status = status) }
        actions.update { it.copy(isSaved = false, saveErrorRes = null) }
    }

    fun onMinDaysChange(value: String) {
        draft.update { it.copy(minDaysText = value) }
        actions.update { it.copy(isSaved = false, saveErrorRes = null) }
    }

    fun onMaxDaysChange(value: String) {
        draft.update { it.copy(maxDaysText = value) }
        actions.update { it.copy(isSaved = false, saveErrorRes = null) }
    }

    fun onNoteChange(note: String) {
        draft.update { it.copy(note = note.take(ReportConstants.MAX_STATUS_NOTE_LENGTH)) }
    }

    fun onSaveClick() {
        val state = uiState.value
        val report = state.report ?: return
        if (state.isSaving || !state.hasChanges) return

        val currentMin = report.estimatedResolution?.minDays
        val currentMax = report.estimatedResolution?.maxDays

        val statusToSave = state.selectedStatus?.takeIf { it != report.status }
        val minToSave = state.minDaysText.toIntOrNull()
        val maxToSave = state.maxDaysText.toIntOrNull()

        val isEstimateChanged = minToSave != currentMin || maxToSave != currentMax

        viewModelScope.launch {
            actions.update { it.copy(isSaving = true, isSaved = false, saveErrorRes = null) }

            var errorRes: Int? = null

            if (statusToSave != null) {
                val result = updateReportStatus(report, statusToSave, draft.value.note)
                errorRes = (result as? Resource.Error)?.throwable?.toReportMessageRes()
            }
            if (errorRes == null && isEstimateChanged) {
                if (minToSave == null || maxToSave == null) {
                    errorRes = R.string.error_report_invalid_estimate
                } else {
                    val result = updateResolutionEstimate(reportId, minToSave, maxToSave)
                    errorRes = (result as? Resource.Error)?.throwable?.toReportMessageRes()
                }
            }

            if (errorRes == null) {
                draft.value = Draft()
            }
            actions.update {
                it.copy(isSaving = false, isSaved = errorRes == null, saveErrorRes = errorRes)
            }
        }
    }

    private fun buildState(
        resource: Resource<Report>,
        currentDraft: Draft,
        currentActions: ActionsState
    ): AdminReportDetailsUiState = when (resource) {
        Resource.Loading -> AdminReportDetailsUiState(isLoading = true)

        is Resource.Error -> AdminReportDetailsUiState(
            isLoading = false,
            errorMessageRes = resource.throwable.toReportMessageRes()
        )

        is Resource.Success -> {
            val report = resource.data
            val currentMin = report.estimatedResolution?.minDays?.toString().orEmpty()
            val currentMax = report.estimatedResolution?.maxDays?.toString().orEmpty()

            val selectedStatus = currentDraft.status ?: report.status
            val minDaysText = currentDraft.minDaysText ?: currentMin
            val maxDaysText = currentDraft.maxDaysText ?: currentMax

            val isStatusChanged = selectedStatus != report.status
            val parsedMin = minDaysText.toIntOrNull()
            val parsedMax = maxDaysText.toIntOrNull()
            val currentMinInt = currentMin.toIntOrNull()
            val currentMaxInt = currentMax.toIntOrNull()

            val isEstimateChanged = parsedMin != currentMinInt || parsedMax != currentMaxInt

            AdminReportDetailsUiState(
                isLoading = false,
                report = report,
                selectedStatus = selectedStatus,
                minDaysText = minDaysText,
                maxDaysText = maxDaysText,
                note = currentDraft.note,
                isStatusChanged = isStatusChanged,
                hasChanges = isStatusChanged || isEstimateChanged,
                isSaving = currentActions.isSaving,
                saveErrorRes = currentActions.saveErrorRes,
                isSaved = currentActions.isSaved
            )
        }
    }

    private data class Draft(
        val status: ReportStatus? = null,
        val minDaysText: String? = null,
        val maxDaysText: String? = null,
        val note: String = ""
    )

    private data class ActionsState(
        val isSaving: Boolean = false,
        val saveErrorRes: Int? = null,
        val isSaved: Boolean = false
    )
}
