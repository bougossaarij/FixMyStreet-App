package com.example.fixmystreet.ui.notifications

import androidx.annotation.StringRes
import com.example.fixmystreet.R
import com.example.fixmystreet.data.repositories.models.NotificationException

@StringRes
fun Throwable?.toNotificationMessageRes(): Int = when (this) {
    NotificationException.PermissionDenied -> R.string.error_report_permission_denied
    NotificationException.NetworkError -> R.string.error_network
    else -> R.string.error_unknown
}