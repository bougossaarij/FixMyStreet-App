package com.example.fixmystreet.domain.models

data class AdminReportStats(
    val total: Int,
    val reported: Int,
    val takenInCharge: Int,
    val inProgress: Int,
    val resolved: Int
)