package com.aistudio.aethelgard.kxrqzp.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.aistudio.aethelgard.kxrqzp.MainActivity
import com.aistudio.aethelgard.kxrqzp.R
import com.aistudio.aethelgard.kxrqzp.data.local.GameSettingsStore
import com.aistudio.aethelgard.kxrqzp.ui.i18n.LocaleHelper

class ReturnNotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        runCatching {
            val typeName = intent.getStringExtra(EXTRA_NOTIFICATION_TYPE) ?: return
            val type = ReturnNotificationType.entries.firstOrNull { it.name == typeName } ?: return

            val settingsStore = GameSettingsStore(context)
            val settings = settingsStore.settings.value
            if (!settings.notificationsEnabled) return

            val now = System.currentTimeMillis()
            if (!NotificationPolicy.canSendNotificationOnDay(settings.lastNotificationSentEpochMs, now)) {
                return
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val granted = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
                if (!granted) return
            }

            val localizedCtx = LocaleHelper.localizedContext(context, settings.language)
            ensureChannel(localizedCtx)

            val (title, body) = when (type) {
                ReturnNotificationType.DAILY_MISSIONS_READY ->
                    localizedCtx.getString(R.string.notif_daily_title) to localizedCtx.getString(R.string.notif_daily_body)
                ReturnNotificationType.OFFLINE_CHEST_FULL ->
                    localizedCtx.getString(R.string.notif_chest_title) to localizedCtx.getString(R.string.notif_chest_body)
                ReturnNotificationType.PVP_CHARGES_FULL ->
                    localizedCtx.getString(R.string.notif_pvp_title) to localizedCtx.getString(R.string.notif_pvp_body)
                ReturnNotificationType.WEEKLY_EVENT_STARTED ->
                    localizedCtx.getString(R.string.notif_weekly_title) to localizedCtx.getString(R.string.notif_weekly_body)
            }

            val tapIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(EXTRA_TARGET_ROUTE, type.targetRoute)
                putExtra(EXTRA_OPEN_MISSIONS, type.opensMissionsTab)
            }
            val tapPendingIntent = PendingIntent.getActivity(
                context,
                type.notificationId,
                tapIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .setContentIntent(tapPendingIntent)
                .build()

            NotificationManagerCompat.from(context).notify(type.notificationId, notification)
            settingsStore.recordNotificationSent(now)
        }
    }

    companion object {
        const val CHANNEL_ID = "aethelgard_return_reminders"
        const val EXTRA_NOTIFICATION_TYPE = "extra_notification_type"
        const val EXTRA_TARGET_ROUTE = "extra_target_route"
        const val EXTRA_OPEN_MISSIONS = "extra_open_missions"

        fun ensureChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
                val existing = manager.getNotificationChannel(CHANNEL_ID)
                if (existing == null) {
                    val channel = NotificationChannel(
                        CHANNEL_ID,
                        context.getString(R.string.notif_channel_name),
                        NotificationManager.IMPORTANCE_DEFAULT
                    ).apply {
                        description = context.getString(R.string.notif_channel_desc)
                    }
                    manager.createNotificationChannel(channel)
                }
            }
        }
    }
}
