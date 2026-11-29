package com.example.fixmystreet.data.data_sources.local.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.fixmystreet.data.data_sources.remote.dto.NotificationDto
import com.example.fixmystreet.domain.models.AppNotification
import com.example.fixmystreet.domain.models.NotificationType
import com.example.fixmystreet.domain.models.ReportStatus
import com.example.fixmystreet.domain.models.ResolutionEstimate

@Entity(
    tableName = "notifications",
    indices = [Index(value = ["userId", "createdAt"])]
)
data class NotificationEntity(
    @PrimaryKey val id: String,
    /** Plusieurs comptes peuvent se succéder sur le même téléphone : chaque ligne a son propriétaire. */
    val userId: String,
    val type: String,
    val reportId: String,
    val reportTitle: String,
    val status: String?,
    val minDays: Int?,
    val maxDays: Int?,
    val createdAt: Long,
    val isRead: Boolean
)

fun NotificationDto.toEntity(userId: String): NotificationEntity = NotificationEntity(
    id = id,
    userId = userId,
    type = type,
    reportId = reportId,
    reportTitle = reportTitle,
    status = status,
    minDays = minDays,
    maxDays = maxDays,
    createdAt = createdAt,
    isRead = read
)

fun NotificationEntity.toDomain(): AppNotification = AppNotification(
    id = id,
    type = NotificationType.entries.firstOrNull { it.name == type }
        ?: NotificationType.STATUS_CHANGED,
    reportId = reportId,
    reportTitle = reportTitle,
    status = status?.let { value -> ReportStatus.entries.firstOrNull { it.name == value } },
    estimate = if (minDays != null && maxDays != null) {
        ResolutionEstimate(minDays = minDays, maxDays = maxDays)
    } else {
        null
    },
    createdAt = createdAt,
    isRead = isRead
)