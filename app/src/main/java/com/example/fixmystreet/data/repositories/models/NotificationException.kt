package com.example.fixmystreet.data.repositories.models

sealed class NotificationException : Exception() {
    data object NotAuthenticated : NotificationException()
    data object PermissionDenied : NotificationException()
    data object NetworkError : NotificationException()
    data object Unknown : NotificationException()
}