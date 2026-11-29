package com.example.fixmystreet.data.data_sources.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.example.fixmystreet.data.data_sources.local.entities.NotificationEntity
import com.example.fixmystreet.data.data_sources.local.entities.NotifiedNotificationEntity
import kotlinx.coroutines.flow.Flow

@Dao
abstract class NotificationDao {

    @Query(
        "SELECT * FROM notifications WHERE userId = :userId " +
                "ORDER BY createdAt DESC LIMIT :limit"
    )
    abstract fun observeLatest(userId: String, limit: Int): Flow<List<NotificationEntity>>

    @Upsert
    abstract suspend fun upsertAll(notifications: List<NotificationEntity>)

    @Query("SELECT id FROM notifications WHERE userId = :userId AND isRead = 0")
    abstract suspend fun getUnreadIds(userId: String): List<String>

    @Query("UPDATE notifications SET isRead = 1 WHERE userId = :userId AND id IN (:ids)")
    abstract suspend fun markRead(userId: String, ids: List<String>)

    @Query("UPDATE notifications SET isRead = 1 WHERE userId = :userId")
    abstract suspend fun markAllRead(userId: String)

    /** Ne garde que les [keep] notifications les plus récentes de cet utilisateur. */
    @Query(
        "DELETE FROM notifications WHERE userId = :userId AND id NOT IN " +
                "(SELECT id FROM notifications WHERE userId = :userId " +
                "ORDER BY createdAt DESC LIMIT :keep)"
    )
    abstract suspend fun pruneOldest(userId: String, keep: Int)

    @Transaction
    open suspend fun upsertAndPrune(
        userId: String,
        notifications: List<NotificationEntity>,
        keep: Int
    ) {
        upsertAll(notifications)
        pruneOldest(userId, keep)
    }
    /** Notifications non lues de cet utilisateur qui n'ont pas encore été affichées dans la barre d'état. */
    @Query(
        "SELECT * FROM notifications WHERE userId = :userId AND isRead = 0 " +
                "AND id NOT IN (SELECT id FROM notified_notifications) ORDER BY createdAt ASC"
    )
    abstract suspend fun getUnnotified(userId: String): List<NotificationEntity>

    @Upsert
    abstract suspend fun markNotified(entries: List<NotifiedNotificationEntity>)
}