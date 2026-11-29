package com.example.fixmystreet.ui.notifications

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.ui.graphics.toArgb
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.fixmystreet.MainActivity
import com.example.fixmystreet.R
import com.example.fixmystreet.common.constants.NotificationConstants
import com.example.fixmystreet.data.sync.NotificationPresenter
import com.example.fixmystreet.domain.models.AppNotification
import com.example.fixmystreet.ui.theme.VioletPrimary
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SystemNotificationPresenter @Inject constructor(
    @ApplicationContext private val context: Context
) : NotificationPresenter {

    @SuppressLint("MissingPermission")
    override fun show(notifications: List<AppNotification>): Boolean {
        if (!canPostNotifications()) return false

        ensureChannel()
        val manager = NotificationManagerCompat.from(context)
        notifications.forEach { notification ->
            manager.notify(notification.id.hashCode(), build(notification))
        }
        return true
    }

    private fun canPostNotifications(): Boolean {
        val hasPermission = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
        return hasPermission && NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    /** Le canal est obligatoire depuis Android 8 ; le recréer est sans effet s'il existe déjà. */
    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        val channel = NotificationChannel(
            NotificationConstants.CHANNEL_ID,
            context.getString(R.string.notif_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = context.getString(R.string.notif_channel_description)
        }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    private fun build(notification: AppNotification) = NotificationCompat.Builder(
        context,
        NotificationConstants.CHANNEL_ID
    )
        .setSmallIcon(R.drawable.ic_notification)
        .setColor(VioletPrimary.toArgb())
        .setContentTitle(context.getString(R.string.app_name))
        .setContentText(notification.messageText(context))
        .setStyle(NotificationCompat.BigTextStyle().bigText(notification.messageText(context)))
        .setContentIntent(openReportIntent(notification))
        .setAutoCancel(true)
        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        .build()

    /** Toucher la notification ouvre l'app sur le signalement concerné. */
    private fun openReportIntent(notification: AppNotification): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            putExtra(NotificationConstants.EXTRA_REPORT_ID, notification.reportId)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        return PendingIntent.getActivity(
            context,
            notification.id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}