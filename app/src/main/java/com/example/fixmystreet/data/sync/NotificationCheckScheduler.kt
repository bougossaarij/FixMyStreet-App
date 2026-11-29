package com.example.fixmystreet.data.sync

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject

class NotificationCheckScheduler @Inject constructor(
    @ApplicationContext private val context: Context
) {

    /** Programme la vérification périodique (15 minutes est l'intervalle minimum d'Android). */
    fun schedulePeriodicCheck() {
        val request = PeriodicWorkRequestBuilder<NotificationCheckWorker>(
            PERIOD_MINUTES,
            TimeUnit.MINUTES
        )
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            UNIQUE_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    private companion object {
        const val UNIQUE_WORK_NAME = "check_notifications"
        const val PERIOD_MINUTES = 15L
    }
}