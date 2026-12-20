package com.aistudio.aethelgard.kxrqzp.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.aistudio.aethelgard.kxrqzp.data.local.GameSettings
import com.aistudio.aethelgard.kxrqzp.data.model.PlayerProfile

object ReturnNotificationScheduler {

    private const val ALARM_REQUEST_CODE = 4401

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            runCatching {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            }.getOrDefault(false)
        } else {
            true
        }
    }

    fun scheduleNextReturnNotification(
        context: Context,
        profile: PlayerProfile?,
        settings: GameSettings,
        nowEpochMs: Long = System.currentTimeMillis()
    ) {
        runCatching {
            if (!settings.notificationsEnabled || profile == null || !hasNotificationPermission(context)) {
                cancelScheduled(context)
                return
            }
            val candidate = NotificationPolicy.selectNextNotification(
                profile = profile,
                lastSentEpochMs = settings.lastNotificationSentEpochMs,
                nowEpochMs = nowEpochMs
            ) ?: return

            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            val pendingIntent = buildPendingIntent(context, candidate.type)
            alarmManager.cancel(pendingIntent)
            alarmManager.set(
                AlarmManager.RTC_WAKEUP,
                candidate.triggerAtEpochMs,
                pendingIntent
            )
        }
    }

    fun cancelScheduled(context: Context) {
        runCatching {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            val intent = Intent(context, ReturnNotificationReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                ALARM_REQUEST_CODE,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pendingIntent != null) {
                alarmManager.cancel(pendingIntent)
                pendingIntent.cancel()
            }
        }
    }

    private fun buildPendingIntent(
        context: Context,
        type: ReturnNotificationType
    ): PendingIntent {
        val intent = Intent(context, ReturnNotificationReceiver::class.java).apply {
            putExtra(ReturnNotificationReceiver.EXTRA_NOTIFICATION_TYPE, type.name)
        }
        return PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
