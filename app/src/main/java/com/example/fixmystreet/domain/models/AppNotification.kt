package com.example.fixmystreet.domain.models

enum class NotificationType {
    STATUS_CHANGED,
    ESTIMATE_CHANGED
}

data class AppNotification(
    val id: String,
    val type: NotificationType,
    val reportId: String,
    val reportTitle: String,
    /** Nouveau statut, pour une notification de type STATUS_CHANGED. */
    val status: ReportStatus?,
    /** Nouvelle durée estimée, pour une notification de type ESTIMATE_CHANGED. */
    val estimate: ResolutionEstimate?,
    val createdAt: Long,
    val isRead: Boolean
)