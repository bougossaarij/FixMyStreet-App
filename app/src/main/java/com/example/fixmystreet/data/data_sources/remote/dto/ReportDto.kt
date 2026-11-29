package com.example.fixmystreet.data.data_sources.remote.dto

import com.example.fixmystreet.domain.models.NewReport
import com.example.fixmystreet.domain.models.Report
import com.example.fixmystreet.domain.models.ReportCategory
import com.example.fixmystreet.domain.models.ReportLocation
import com.example.fixmystreet.domain.models.ReportStatus
import com.example.fixmystreet.domain.models.ResolutionEstimate
import com.example.fixmystreet.domain.models.StatusHistoryEntry

/** Toutes les propriétés ont une valeur par défaut : Firestore en a besoin pour lire un document. */
data class StatusHistoryEntryDto(
    val status: String = "",
    val timestamp: Long = 0L,
    val note: String? = null
)

data class ReportDto(
    val id: String = "",
    val authorId: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "",
    val status: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val address: String? = null,
    val photoBase64: String = "",
    val createdAt: Long = 0L,
    val supportersCount: Int = 0,
    val estimatedMinDays: Int? = null,
    val estimatedMaxDays: Int? = null,
    val statusHistory: List<StatusHistoryEntryDto> = emptyList()
)

fun ReportDto.toDomain(): Report = Report(
    id = id,
    authorId = authorId,
    title = title,
    description = description,
    category = ReportCategory.entries.firstOrNull { it.name == category } ?: ReportCategory.OTHER,
    status = parseReportStatus(status),
    location = ReportLocation(latitude = latitude, longitude = longitude, address = address),
    photoBase64 = photoBase64,
    createdAt = createdAt,
    supportersCount = supportersCount,
    estimatedResolution = if (estimatedMinDays != null && estimatedMaxDays != null) {
        ResolutionEstimate(minDays = estimatedMinDays, maxDays = estimatedMaxDays)
    } else {
        null
    },
    statusHistory = statusHistory.map { it.toDomain() }
)

fun StatusHistoryEntryDto.toDomain(): StatusHistoryEntry = StatusHistoryEntry(
    status = parseReportStatus(status),
    timestamp = timestamp,
    note = note
)

private fun parseReportStatus(statusStr: String?): ReportStatus =
    when (statusStr) {
        "RECEIVED", "CONFIRMED", "SCHEDULED", "TAKEN_IN_CHARGE" -> ReportStatus.TAKEN_IN_CHARGE
        "IN_PROGRESS" -> ReportStatus.IN_PROGRESS
        "RESOLVED" -> ReportStatus.RESOLVED
        else -> ReportStatus.REPORTED
    }

/** Construit le document à enregistrer : statut « Signalé », et l'auteur compte pour 1 citoyen. */
fun NewReport.toDto(id: String, photoBase64: String, createdAt: Long): ReportDto = ReportDto(
    id = id,
    authorId = authorId,
    title = title,
    description = description,
    category = category.name,
    status = ReportStatus.REPORTED.name,
    latitude = location.latitude,
    longitude = location.longitude,
    address = location.address,
    photoBase64 = photoBase64,
    createdAt = createdAt,
    supportersCount = 1,
    statusHistory = listOf(
        StatusHistoryEntryDto(status = ReportStatus.REPORTED.name, timestamp = createdAt)
    )
)
