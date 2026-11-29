package com.example.fixmystreet.domain.models

data class Report(
    val id: String,
    val authorId: String,
    val title: String,
    val description: String,
    val category: ReportCategory,
    val status: ReportStatus,
    val location: ReportLocation,
    val photoBase64: String,
    val createdAt: Long,
    val supportersCount: Int,
    val estimatedResolution: ResolutionEstimate? = null,
    val statusHistory: List<StatusHistoryEntry> = emptyList(),
    /** Vrai tant que le signalement n'a pas encore été envoyé à Firestore. */
    val isPendingSync: Boolean = false
)