package com.example.fixmystreet.ui.notifications

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.fixmystreet.R
import com.example.fixmystreet.domain.models.AppNotification
import com.example.fixmystreet.domain.models.NotificationType
import com.example.fixmystreet.domain.models.ReportStatus
import com.example.fixmystreet.ui.theme.BlueAccent
import com.example.fixmystreet.ui.theme.StatusInProgress
import com.example.fixmystreet.ui.theme.StatusReported
import com.example.fixmystreet.ui.theme.StatusResolved
import android.content.Context
import androidx.compose.ui.platform.LocalContext

/** Message affiché pour cette notification. */
/** Message de la notification, utilisable aussi hors de Compose (barre d'état). */
fun AppNotification.messageText(context: Context): String = when (type) {
    NotificationType.ESTIMATE_CHANGED -> context.getString(
        R.string.notif_estimate_changed,
        reportTitle,
        estimate?.minDays ?: 0,
        estimate?.maxDays ?: 0
    )
    NotificationType.STATUS_CHANGED -> context.getString(status.messageRes(), reportTitle)
}

@Composable
fun AppNotification.messageText(): String = messageText(LocalContext.current)

/** Icône de la notification. */
fun AppNotification.icon(): ImageVector = when {
    type == NotificationType.ESTIMATE_CHANGED -> Icons.Filled.Schedule
    status == ReportStatus.RESOLVED ||
            status == ReportStatus.TAKEN_IN_CHARGE -> Icons.Filled.CheckCircle
    status == ReportStatus.IN_PROGRESS -> Icons.Filled.Schedule
    else -> Icons.Filled.Info
}

/** Couleur de l'icône, tirée de la palette des statuts. */
fun AppNotification.accentColor(): Color = when {
    type == NotificationType.ESTIMATE_CHANGED -> StatusInProgress
    status == ReportStatus.RESOLVED -> StatusResolved
    status == ReportStatus.TAKEN_IN_CHARGE -> BlueAccent
    status == ReportStatus.IN_PROGRESS -> StatusInProgress
    else -> StatusReported
}

@StringRes
private fun ReportStatus?.messageRes(): Int = when (this) {
    ReportStatus.TAKEN_IN_CHARGE -> R.string.notif_status_taken_in_charge
    ReportStatus.IN_PROGRESS -> R.string.notif_status_in_progress
    ReportStatus.RESOLVED -> R.string.notif_status_resolved
    ReportStatus.REPORTED, null -> R.string.notif_status_reported
}
