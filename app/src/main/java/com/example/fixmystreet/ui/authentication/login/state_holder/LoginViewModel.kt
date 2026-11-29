package com.example.fixmystreet.ui.authentication.login.state_holder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fixmystreet.common.Resource
import com.example.fixmystreet.domain.use_cases.authentication.LoginUseCase
import com.example.fixmystreet.ui.authentication.toAuthMessageRes
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(email: String) {
        _uiState.update {
            it.copy(email = email, errorMessageRes = null)
        }
    }

    fun onPasswordChange(password: String) {
        _uiState.update {
            it.copy(password = password, errorMessageRes = null)
        }
    }

    fun onLoginClick() {
        val state = _uiState.value
        if (state.isLoading) return

        viewModelScope.launch {
            startLoading()
            when (val result = loginUseCase(state.email, state.password)) {
                is Resource.Success -> _uiState.update {
                    it.copy(isLoading = false, isLoginSuccessful = true)
                }
                is Resource.Error -> showError(result.throwable)
                Resource.Loading -> Unit
            }
        }
    }

    private fun startLoading() {
        _uiState.update {
            it.copy(isLoading = true, errorMessageRes = null)
        }
    }

    private fun showError(throwable: Throwable?) {
        _uiState.update {
            it.copy(isLoading = false, errorMessageRes = throwable.toAuthMessageRes())
        }
    }
}
