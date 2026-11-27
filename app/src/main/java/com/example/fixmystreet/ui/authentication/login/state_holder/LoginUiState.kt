package com.example.fixmystreet.ui.authentication.login.state_holder

import androidx.annotation.StringRes

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    @param:StringRes val errorMessageRes: Int? = null,
    @param:StringRes val infoMessageRes: Int? = null,
    val isLoginSuccessful: Boolean = false
)
