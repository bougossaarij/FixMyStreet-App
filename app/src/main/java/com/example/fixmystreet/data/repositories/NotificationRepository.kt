package com.example.fixmystreet.data.repositories

import com.example.fixmystreet.common.Resource
import com.example.fixmystreet.domain.models.AppNotification
import kotlinx.coroutines.flow.Flow

interface NotificationRepository {

    fun observeNotifications(userId: String): Flow<Resource<List<AppNotification>>>

    suspend fun markAsRead(userId: String, notificationId: String): Resource<Unit>

    suspend fun markAllAsRead(userId: String): Resource<Unit>
    /** Récupère les dernières notifications sur le serveur et les enregistre dans Room. */
    suspend fun refreshNotifications(userId: String): Resource<Unit>

    /** Notifications non lues qui n'ont pas encore été affichées dans la barre d'état. */
    suspend fun getUnnotified(userId: String): List<AppNotification>

    suspend fun markNotified(notificationIds: List<String>)
}