package com.example.fixmystreet.ui.authentication.register.state_holder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fixmystreet.R
import com.example.fixmystreet.common.Resource
import com.example.fixmystreet.domain.use_cases.authentication.RegisterUseCase
import com.example.fixmystreet.ui.authentication.toAuthMessageRes
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val registerUseCase: RegisterUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onFullNameChange(fullName: String) {
        _uiState.update { it.copy(fullName = fullName, errorMessageRes = null, infoMessageRes = null) }
    }

    fun onEmailChange(email: String) {
        _uiState.update { it.copy(email = email, errorMessageRes = null, infoMessageRes = null) }
    }

    fun onPasswordChange(password: String) {
        _uiState.update { it.copy(password = password, errorMessageRes = null, infoMessageRes = null) }
    }

    fun onConfirmPasswordChange(confirmPassword: String) {
        _uiState.update {
            it.copy(confirmPassword = confirmPassword, errorMessageRes = null, infoMessageRes = null)
        }
    }

    fun onRegisterClick() {
        val state = _uiState.value
        if (state.isLoading) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessageRes = null, infoMessageRes = null) }
            val result = registerUseCase(
                fullName = state.fullName,
                email = state.email,
                password = state.password,
                confirmPassword = state.confirmPassword
            )
            when (result) {
                is Resource.Success -> _uiState.update {
                    it.copy(isLoading = false, isRegisterSuccessful = true)
                }
                is Resource.Error -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessageRes = result.throwable.toAuthMessageRes()
                    )
                }
                Resource.Loading -> Unit
            }
        }
    }

    fun onGoogleSignUpClick() {
        _uiState.update {
            it.copy(errorMessageRes = null, infoMessageRes = R.string.auth_google_soon)
        }
    }
}
