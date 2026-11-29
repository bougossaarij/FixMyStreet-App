package com.example.fixmystreet.data.data_sources.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Identifiant d'une notification déjà affichée dans la barre d'état. */
@Entity(tableName = "notified_notifications")
data class NotifiedNotificationEntity(
    @PrimaryKey val id: String
)