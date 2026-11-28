package com.example.fixmystreet.domain.models

data class ReportLocation(
    val latitude: Double,
    val longitude: Double,
    val address: String? = null
)