package com.example.fixmystreet.ui.authentication

import androidx.annotation.StringRes
import com.example.fixmystreet.R
import com.example.fixmystreet.data.repositories.models.AuthException

@StringRes
fun Throwable?.toAuthMessageRes(): Int = when (this) {
    AuthException.EmptyName -> R.string.error_empty_name
    AuthException.InvalidEmail -> R.string.error_invalid_email
    AuthException.EmptyPassword -> R.string.error_empty_password
    AuthException.WeakPassword -> R.string.error_weak_password
    AuthException.PasswordMismatch -> R.string.error_password_mismatch
    AuthException.InvalidCredentials -> R.string.error_invalid_credentials
    AuthException.EmailAlreadyInUse -> R.string.error_email_in_use
    AuthException.NetworkError -> R.string.error_network
    else -> R.string.error_unknown
}