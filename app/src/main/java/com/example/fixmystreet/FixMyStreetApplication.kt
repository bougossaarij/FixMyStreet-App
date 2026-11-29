package com.example.fixmystreet

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.example.fixmystreet.data.sync.NotificationCheckScheduler
import com.example.fixmystreet.data.sync.ReportSyncScheduler
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class FixMyStreetApplication : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var syncScheduler: ReportSyncScheduler

    @Inject
    lateinit var notificationCheckScheduler: NotificationCheckScheduler

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        // Envoie les signalements restés en attente lors d'une session précédente
        syncScheduler.scheduleSend()
        // Vérifie régulièrement les nouvelles notifications, même app fermée
        notificationCheckScheduler.schedulePeriodicCheck()
    }
}