package com.example.fixmystreet.data.repositories.models

sealed class AuthException : Exception() {
    data object EmptyName : AuthException()
    data object InvalidEmail : AuthException()
    data object EmptyPassword : AuthException()
    data object WeakPassword : AuthException()
    data object PasswordMismatch : AuthException()
    data object InvalidCredentials : AuthException()
    data object EmailAlreadyInUse : AuthException()
    data object NetworkError : AuthException()
    data object Unknown : AuthException()
}