package com.example.fixmystreet.ui.notifications.state_holder

import androidx.annotation.StringRes
import com.example.fixmystreet.domain.models.AppNotification

data class NotificationsUiState(
    val isLoading: Boolean = true,
    val notifications: List<AppNotification> = emptyList(),
    @StringRes val errorMessageRes: Int? = null
) {
    val hasUnread: Boolean
        get() = notifications.any { notification -> !notification.isRead }
}