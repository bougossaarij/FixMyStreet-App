package com.example.fixmystreet.data.data_sources.local.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.fixmystreet.data.data_sources.remote.dto.ReportDto
import com.example.fixmystreet.data.data_sources.remote.dto.StatusHistoryEntryDto
import com.example.fixmystreet.data.data_sources.remote.dto.toDomain
import com.example.fixmystreet.domain.models.Report
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

@Entity(
    tableName = "reports",
    indices = [Index(value = ["createdAt"])]
)
data class ReportEntity(
    @PrimaryKey val id: String,
    val authorId: String,
    val title: String,
    val description: String,
    val category: String,
    val status: String,
    val latitude: Double,
    val longitude: Double,
    val address: String?,
    val photoBase64: String,
    val createdAt: Long,
    val supportersCount: Int,
    val estimatedMinDays: Int?,
    val estimatedMaxDays: Int?,
    /** L'historique des statuts est stocké sous forme de texte JSON dans une seule colonne. */
    val statusHistoryJson: String
)

fun ReportDto.toEntity(): ReportEntity = ReportEntity(
    id = id,
    authorId = authorId,
    title = title,
    description = description,
    category = category,
    status = status,
    latitude = latitude,
    longitude = longitude,
    address = address,
    photoBase64 = photoBase64,
    createdAt = createdAt,
    supportersCount = supportersCount,
    estimatedMinDays = estimatedMinDays,
    estimatedMaxDays = estimatedMaxDays,
    statusHistoryJson = statusHistory.toJson()
)

fun ReportEntity.toDomain(): Report = ReportDto(
    id = id,
    authorId = authorId,
    title = title,
    description = description,
    category = category,
    status = status,
    latitude = latitude,
    longitude = longitude,
    address = address,
    photoBase64 = photoBase64,
    createdAt = createdAt,
    supportersCount = supportersCount,
    estimatedMinDays = estimatedMinDays,
    estimatedMaxDays = estimatedMaxDays,
    statusHistory = statusHistoryJson.toHistoryEntries()
).toDomain()

private fun List<StatusHistoryEntryDto>.toJson(): String {
    val array = JSONArray()
    forEach { entry ->
        array.put(
            JSONObject()
                .put("status", entry.status)
                .put("timestamp", entry.timestamp)
                .put("note", entry.note ?: JSONObject.NULL)
        )
    }
    return array.toString()
}

private fun String.toHistoryEntries(): List<StatusHistoryEntryDto> =
    try {
        val array = JSONArray(this)
        (0 until array.length()).map { index ->
            val item = array.getJSONObject(index)
            StatusHistoryEntryDto(
                status = item.optString("status"),
                timestamp = item.optLong("timestamp"),
                note = if (item.isNull("note")) null else item.getString("note")
            )
        }
    } catch (e: JSONException) {
        emptyList()
    }