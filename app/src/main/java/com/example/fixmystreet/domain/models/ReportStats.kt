package com.example.fixmystreet.domain.models

data class ReportStats(
    val total: Int,
    val resolved: Int,
    val inProgress: Int
)