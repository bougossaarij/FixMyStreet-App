package com.example.fixmystreet.data.data_sources.local

import com.example.fixmystreet.data.data_sources.local.dao.NotificationDao
import com.example.fixmystreet.data.data_sources.local.entities.NotificationEntity
import com.example.fixmystreet.data.data_sources.local.entities.NotifiedNotificationEntity
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class NotificationLocalDataSource @Inject constructor(
    private val notificationDao: NotificationDao
) {

    fun observe(userId: String): Flow<List<NotificationEntity>> =
        notificationDao.observeLatest(userId, MAX_CACHED_NOTIFICATIONS)

    suspend fun save(userId: String, notifications: List<NotificationEntity>) {
        notificationDao.upsertAndPrune(userId, notifications, MAX_CACHED_NOTIFICATIONS)
    }

    suspend fun getUnreadIds(userId: String): List<String> = notificationDao.getUnreadIds(userId)

    suspend fun markRead(userId: String, ids: List<String>) = notificationDao.markRead(userId, ids)

    suspend fun markAllRead(userId: String) = notificationDao.markAllRead(userId)
    suspend fun getUnnotified(userId: String): List<NotificationEntity> =
        notificationDao.getUnnotified(userId)

    suspend fun markNotified(notificationIds: List<String>) =
        notificationDao.markNotified(notificationIds.map { NotifiedNotificationEntity(it) })
    private companion object {
        const val MAX_CACHED_NOTIFICATIONS = 100
    }
}