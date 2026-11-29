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
    ReportStatus.TAKEN_IN_CHARGE -> R.string.status_taken_in_charge
    ReportStatus.IN_PROGRESS -> R.string.status_in_progress
    ReportStatus.RESOLVED -> R.string.status_resolved
}

fun ReportStatus.badgeColor(): Color = when (this) {
    ReportStatus.REPORTED -> StatusReported
    ReportStatus.TAKEN_IN_CHARGE -> BlueAccent
    ReportStatus.IN_PROGRESS -> StatusInProgress
    ReportStatus.RESOLVED -> StatusResolved
}

@StringRes
fun ReportStatus.timelineLabelRes(): Int = when (this) {
    ReportStatus.REPORTED -> R.string.timeline_reported
    ReportStatus.TAKEN_IN_CHARGE -> R.string.timeline_taken_in_charge
    ReportStatus.IN_PROGRESS -> R.string.timeline_in_progress
    ReportStatus.RESOLVED -> R.string.timeline_resolved
}
// Updated to 4 statuses
