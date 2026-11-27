package com.example.fixmystreet.ui.components

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.example.fixmystreet.R
import com.example.fixmystreet.domain.models.ReportStatus
import com.example.fixmystreet.ui.theme.BlueAccent
import com.example.fixmystreet.ui.theme.StatusInProgress
import com.example.fixmystreet.ui.theme.StatusReported
import com.example.fixmystreet.ui.theme.StatusResolved

@StringRes
fun ReportStatus.labelRes(): Int = when (this) {
    ReportStatus.REPORTED -> R.string.status_reported
    ReportStatus.RECEIVED -> R.string.status_received
    ReportStatus.CONFIRMED -> R.string.status_confirmed
    ReportStatus.SCHEDULED -> R.string.status_scheduled
    ReportStatus.IN_PROGRESS -> R.string.status_in_progress
    ReportStatus.RESOLVED -> R.string.status_resolved
}

fun ReportStatus.badgeColor(): Color = when (this) {
    ReportStatus.REPORTED -> StatusReported
    ReportStatus.RECEIVED, ReportStatus.CONFIRMED -> BlueAccent
    ReportStatus.SCHEDULED, ReportStatus.IN_PROGRESS -> StatusInProgress
    ReportStatus.RESOLVED -> StatusResolved
}
