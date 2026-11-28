package com.example.fixmystreet.ui.create_report.state_holder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fixmystreet.R
import com.example.fixmystreet.common.Resource
import com.example.fixmystreet.common.constants.ReportConstants
import com.example.fixmystreet.domain.models.ReportCategory
import com.example.fixmystreet.domain.use_cases.reports.CreateReportUseCase
import com.example.fixmystreet.domain.use_cases.reports.GetCurrentLocationUseCase
import com.example.fixmystreet.ui.create_report.ReportPhotoSource
import com.example.fixmystreet.ui.create_report.toLocationMessageRes
import com.example.fixmystreet.ui.create_report.toReportMessageRes
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.example.fixmystreet.data.data_sources.local.PhotoLocationExtractor
import com.example.fixmystreet.domain.models.ReportLocation

@HiltViewModel
class CreateReportViewModel @Inject constructor(
    private val createReportUseCase: CreateReportUseCase,
    private val getCurrentLocationUseCase: GetCurrentLocationUseCase ,
    private val photoLocationExtractor: PhotoLocationExtractor
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateReportUiState())
    val uiState: StateFlow<CreateReportUiState> = _uiState.asStateFlow()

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
    }

    fun onPhotoSelected(
        photoUri: String,
        source: ReportPhotoSource
    ) {
        _uiState.update {
            it.copy(
                photoUri = photoUri,
                photoSource = source,
                errorMessageRes = null
            )
        }
    }

    fun onGalleryPhotoSelected(photoUri: String) {
        onPhotoSelected(photoUri, ReportPhotoSource.GALLERY)

        viewModelScope.launch {
            val coordinates = photoLocationExtractor.extractLocation(photoUri)

            if (coordinates != null) {
                val location = ReportLocation(
                    latitude = coordinates.first,
                    longitude = coordinates.second
                )

                _uiState.update {
                    it.copy(
                        location = location,
                        errorMessageRes = null
                    )
                }
            } else {
                _uiState.update {
                    it.copy(location = null)
                }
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
                is Resource.Success -> _uiState.update {
                    it.copy(isLocating = false, location = result.data)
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
        if (_uiState.value.isSubmitting) return

        _uiState.update {
            it.copy(isSubmitting = true, errorMessageRes = null)
        }

        val state = _uiState.value

        viewModelScope.launch {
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

                Resource.Loading -> _uiState.update {
                    it.copy(isSubmitting = false)
                }
            }
        }
    }
}