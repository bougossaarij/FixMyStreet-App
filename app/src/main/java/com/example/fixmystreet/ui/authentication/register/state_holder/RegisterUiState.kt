package com.example.fixmystreet.ui.authentication.register.state_holder

import androidx.annotation.StringRes

data class RegisterUiState(
    val fullName: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    @param:StringRes val errorMessageRes: Int? = null,
    @param:StringRes val infoMessageRes: Int? = null,
    val isRegisterSuccessful: Boolean = false
)
