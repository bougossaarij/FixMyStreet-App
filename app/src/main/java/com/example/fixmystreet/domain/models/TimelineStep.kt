package com.example.fixmystreet.domain.models

enum class TimelineStepState {
    DONE,
    CURRENT,
    PENDING
}

data class TimelineStep(
    val status: ReportStatus,
    val state: TimelineStepState,
    val timestamp: Long?,
    val note: String?
)