package com.example.fixmystreet.domain.models

data class StatusHistoryEntry(
    val status: ReportStatus,
    val timestamp: Long,
    val note: String? = null
)