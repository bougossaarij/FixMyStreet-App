package com.example.fixmystreet.data.repositories.models

sealed class LocationException : Exception() {
    data object PermissionDenied : LocationException()
    data object Unavailable : LocationException()
    data object Unknown : LocationException()
}