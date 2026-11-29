package com.example.fixmystreet.di
import com.example.fixmystreet.data.data_sources.local.dao.PendingReportDao
import android.content.Context
import androidx.room.Room
import com.example.fixmystreet.data.data_sources.local.dao.ReportDao
import com.example.fixmystreet.data.data_sources.local.database.AppDatabase
import com.example.fixmystreet.data.data_sources.local.dao.NotificationDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "fixmystreet.db")
            // La base n'est qu'un cache de Firestore : en cas de changement de version,
            // on la reconstruit plutôt que de la migrer.
            .fallbackToDestructiveMigration(true)
            .build()

    @Provides
    fun provideReportDao(database: AppDatabase): ReportDao = database.reportDao()
    @Provides
    fun providePendingReportDao(database: AppDatabase): PendingReportDao =
        database.pendingReportDao()
    @Provides
    fun provideNotificationDao(database: AppDatabase): NotificationDao =
        database.notificationDao()
}