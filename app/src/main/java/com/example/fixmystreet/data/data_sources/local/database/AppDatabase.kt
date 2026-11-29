package com.example.fixmystreet.data.data_sources.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.fixmystreet.data.data_sources.local.dao.NotificationDao
import com.example.fixmystreet.data.data_sources.local.dao.PendingReportDao
import com.example.fixmystreet.data.data_sources.local.dao.ReportDao
import com.example.fixmystreet.data.data_sources.local.entities.NotificationEntity
import com.example.fixmystreet.data.data_sources.local.entities.NotifiedNotificationEntity
import com.example.fixmystreet.data.data_sources.local.entities.PendingReportEntity
import com.example.fixmystreet.data.data_sources.local.entities.ReportEntity

@Database(
    entities = [
        ReportEntity::class,
        PendingReportEntity::class,
        NotificationEntity::class,
        NotifiedNotificationEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun reportDao(): ReportDao

    abstract fun pendingReportDao(): PendingReportDao

    abstract fun notificationDao(): NotificationDao
}