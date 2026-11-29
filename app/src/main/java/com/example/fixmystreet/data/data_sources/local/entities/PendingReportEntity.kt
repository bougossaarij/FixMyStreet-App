package com.example.fixmystreet.data.data_sources.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.fixmystreet.data.data_sources.remote.dto.ReportDto
import com.example.fixmystreet.data.data_sources.remote.dto.StatusHistoryEntryDto
import com.example.fixmystreet.domain.models.NewReport
import com.example.fixmystreet.domain.models.Report
import com.example.fixmystreet.domain.models.ReportCategory
import com.example.fixmystreet.domain.models.ReportLocation
import com.example.fixmystreet.domain.models.ReportStatus
import com.example.fixmystreet.domain.models.StatusHistoryEntry

/** Un signalement créé sur l'appareil et pas encore envoyé à Firestore. */
@Entity(tableName = "pending_reports")
data class PendingReportEntity(
    @PrimaryKey val id: String,
    val authorId: String,
    val title: String,
    val description: String,
    val category: String,
    val latitude: Double,
    val longitude: Double,
    val address: String?,
    val photoBase64: String,
    val createdAt: Long,
    val attempts: Int = 0
)

fun NewReport.toPendingEntity(id: String, photoBase64: String, createdAt: Long) =
    PendingReportEntity(
        id = id,
        authorId = authorId,
        title = title,
        description = description,
        category = category.name,
        latitude = location.latitude,
        longitude = location.longitude,
        address = location.address,
        photoBase64 = photoBase64,
        createdAt = createdAt
    )

/** Le document tel qu'il sera enregistré dans Firestore. */
fun PendingReportEntity.toDto(): ReportDto = ReportDto(
    id = id,
    authorId = authorId,
    title = title,
    description = description,
    category = category,
    status = ReportStatus.REPORTED.name,
    latitude = latitude,
    longitude = longitude,
    address = address,
    photoBase64 = photoBase64,
    createdAt = createdAt,
    supportersCount = 1,
    statusHistory = listOf(
        StatusHistoryEntryDto(status = ReportStatus.REPORTED.name, timestamp = createdAt)
    )
)

/** Le signalement tel qu'il s'affiche dans l'app en attendant son envoi. */
fun PendingReportEntity.toDomain(): Report = Report(
    id = id,
    authorId = authorId,
    title = title,
    description = description,
    category = ReportCategory.entries.firstOrNull { it.name == category } ?: ReportCategory.OTHER,
    status = ReportStatus.REPORTED,
    location = ReportLocation(latitude = latitude, longitude = longitude, address = address),
    photoBase64 = photoBase64,
    createdAt = createdAt,
    supportersCount = 1,
    statusHistory = listOf(StatusHistoryEntry(ReportStatus.REPORTED, createdAt)),
    isPendingSync = true
)