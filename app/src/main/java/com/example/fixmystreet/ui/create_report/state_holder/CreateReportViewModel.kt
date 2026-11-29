package com.example.fixmystreet.ui.create_report.state_holder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fixmystreet.R
import com.example.fixmystreet.common.Resource
import com.example.fixmystreet.common.constants.ReportConstants
import com.example.fixmystreet.data.data_sources.local.PhotoLocationExtractor
import com.example.fixmystreet.data.repositories.LocationRepository
import com.example.fixmystreet.domain.models.ReportCategory
import com.example.fixmystreet.domain.models.ReportLocation
import com.example.fixmystreet.domain.use_cases.reports.CreateReportUseCase
import com.example.fixmystreet.domain.use_cases.reports.FindSimilarReportsUseCase
import com.example.fixmystreet.domain.use_cases.reports.GetCurrentLocationUseCase
import com.example.fixmystreet.ui.create_report.toLocationMessageRes
import com.example.fixmystreet.ui.create_report.toReportMessageRes
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class CreateReportViewModel @Inject constructor(
    private val createReportUseCase: CreateReportUseCase,
    private val getCurrentLocationUseCase: GetCurrentLocationUseCase,
    private val findSimilarReports: FindSimilarReportsUseCase,
    private val photoLocationExtractor: PhotoLocationExtractor,
    private val locationRepository: LocationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateReportUiState())
    val uiState: StateFlow<CreateReportUiState> = _uiState.asStateFlow()

    private var similarJob: Job? = null

    fun onTitleChange(title: String) {
        _uiState.update {
            it.copy(title = title.take(ReportConstants.MAX_TITLE_LENGTH), errorMessageRes = null)
        }
    }

    fun onDescriptionChange(description: String) {
        _uiState.update {
            it.copy(
                description = description.take(ReportConstants.MAX_DESCRIPTION_LENGTH),
                errorMessageRes = null
            )
        }
    }

    fun onCategorySelected(category: ReportCategory) {
        _uiState.update { it.copy(category = category, errorMessageRes = null) }
        checkSimilarReports()
    }

    fun onPhotoSelected(photoUri: String) {
        _uiState.update { it.copy(photoUri = photoUri, errorMessageRes = null) }

        viewModelScope.launch {
            val coords = photoLocationExtractor.extractLocation(photoUri)
            if (coords != null) {
                val (lat, lon) = coords
                val address = locationRepository.getAddress(lat, lon)
                _uiState.update {
                    it.copy(
                        location = ReportLocation(
                            latitude = lat,
                            longitude = lon,
                            address = address
                        )
                    )
                }
                checkSimilarReports()
            } else {
                // Si la photo n'a pas de métadonnées GPS, on réinitialise la localisation pour éviter de garder celle d'une photo précédente
                _uiState.update { it.copy(location = null, similarReports = emptyList()) }
            }
        }
    }

    /** À appeler une fois la permission de localisation accordée. */
    fun onLocateClick() {
        val state = _uiState.value
        if (state.isLocating || state.isSubmitting) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLocating = true, errorMessageRes = null) }
            when (val result = getCurrentLocationUseCase()) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isLocating = false, location = result.data) }
                    checkSimilarReports()
                }
                is Resource.Error -> _uiState.update {
                    it.copy(
                        isLocating = false,
                        errorMessageRes = result.throwable.toLocationMessageRes()
                    )
                }
                Resource.Loading -> Unit
            }
        }
    }

    fun onLocationPermissionDenied() {
        _uiState.update { it.copy(errorMessageRes = R.string.error_location_permission) }
    }

    fun onSubmitClick() {
        val state = _uiState.value
        if (state.isSubmitting) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessageRes = null) }
            val result = createReportUseCase(
                title = state.title,
                description = state.description,
                category = state.category,
                location = state.location,
                photoUri = state.photoUri
            )
            when (result) {
                is Resource.Success -> _uiState.update {
                    it.copy(isSubmitting = false, isSubmitted = true)
                }
                is Resource.Error -> _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessageRes = result.throwable.toReportMessageRes()
                    )
                }
                Resource.Loading -> Unit
            }
        }
    }

    /**
     * Cherche les signalements similaires dès qu'on connaît la catégorie ET la position.
     * Une erreur est ignorée : cette aide ne doit jamais empêcher de créer un signalement.
     */
    private fun checkSimilarReports() {
        val state = _uiState.value
        val category = state.category
        val location = state.location

        similarJob?.cancel()
        if (category == null || location == null) {
            _uiState.update { it.copy(similarReports = emptyList()) }
            return
        }

        similarJob = viewModelScope.launch {
            val result = findSimilarReports(category, location)
            _uiState.update {
                it.copy(similarReports = if (result is Resource.Success) result.data else emptyList())
            }
        }
    }
}
