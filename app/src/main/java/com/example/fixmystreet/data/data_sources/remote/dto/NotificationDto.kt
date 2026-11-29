package com.example.fixmystreet.data.data_sources.remote.dto

/** Toutes les propriétés ont une valeur par défaut : Firestore en a besoin pour lire un document. */
data class NotificationDto(
    val id: String = "",
    val type: String = "",
    val reportId: String = "",
    val reportTitle: String = "",
    val status: String? = null,
    val minDays: Int? = null,
    val maxDays: Int? = null,
    val createdAt: Long = 0L,
    /** Nommé « read » et non « isRead » : Firestore renomme les champs Kotlin en « isXxx ». */
    val read: Boolean = false
)