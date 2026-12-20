package com.aistudio.aethelgard.kxrqzp.data.local

import android.content.Context
import android.content.SharedPreferences
import com.aistudio.aethelgard.kxrqzp.ui.i18n.AppLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class TextSizePreference(val scale: Float) {
    SMALL(0.90f),
    NORMAL(1.00f),
    LARGE(1.18f);

    companion object {
        fun fromRaw(raw: String?): TextSizePreference =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: NORMAL
    }
}

data class GameSettings(
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val reduceEffects: Boolean = false,
    val batterySaver: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val notificationPermissionPrompted: Boolean = false,
    val lastNotificationSentEpochMs: Long = 0L,
    val analyticsConsentGranted: Boolean = false,
    val analyticsConsentPrompted: Boolean = false,
    val language: AppLanguage = AppLanguage.AUTO,
    val textSize: TextSizePreference = TextSizePreference.NORMAL,
    val leftHandedMode: Boolean = false,
    val reduceFlashes: Boolean = false,
    val highContrast: Boolean = false
)

class GameSettingsStore(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(readSettings())
    val settings: StateFlow<GameSettings> = _settings.asStateFlow()

    private fun readSettings(): GameSettings = GameSettings(
        soundEnabled = prefs.getBoolean(KEY_SOUND, true),
        hapticsEnabled = prefs.getBoolean(KEY_HAPTICS, true),
        reduceEffects = prefs.getBoolean(KEY_REDUCE_EFFECTS, false),
        batterySaver = prefs.getBoolean(KEY_BATTERY_SAVER, false),
        notificationsEnabled = prefs.getBoolean(KEY_NOTIFICATIONS_ENABLED, true),
        notificationPermissionPrompted = prefs.getBoolean(KEY_NOTIF_PERMISSION_PROMPTED, false),
        lastNotificationSentEpochMs = prefs.getLong(KEY_LAST_NOTIF_SENT_MS, 0L),
        analyticsConsentGranted = prefs.getBoolean(KEY_ANALYTICS_CONSENT, false),
        analyticsConsentPrompted = prefs.getBoolean(KEY_ANALYTICS_PROMPTED, false),
        language = AppLanguage.fromRaw(prefs.getString(KEY_LANGUAGE, AppLanguage.AUTO.name)),
        textSize = TextSizePreference.fromRaw(prefs.getString(KEY_TEXT_SIZE, TextSizePreference.NORMAL.name)),
        leftHandedMode = prefs.getBoolean(KEY_LEFT_HANDED, false),
        reduceFlashes = prefs.getBoolean(KEY_REDUCE_FLASHES, false),
        highContrast = prefs.getBoolean(KEY_HIGH_CONTRAST, false)
    )

    fun setSoundEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SOUND, enabled).apply()
        _settings.value = _settings.value.copy(soundEnabled = enabled)
    }

    fun setHapticsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_HAPTICS, enabled).apply()
        _settings.value = _settings.value.copy(hapticsEnabled = enabled)
    }

    fun setReduceEffects(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_REDUCE_EFFECTS, enabled).apply()
        _settings.value = _settings.value.copy(reduceEffects = enabled)
    }

    fun setBatterySaver(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_BATTERY_SAVER, enabled).apply()
        _settings.value = _settings.value.copy(batterySaver = enabled)
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_NOTIFICATIONS_ENABLED, enabled).apply()
        _settings.value = _settings.value.copy(notificationsEnabled = enabled)
    }

    fun setNotificationPermissionPrompted(prompted: Boolean) {
        prefs.edit().putBoolean(KEY_NOTIF_PERMISSION_PROMPTED, prompted).apply()
        _settings.value = _settings.value.copy(notificationPermissionPrompted = prompted)
    }

    fun recordNotificationSent(epochMs: Long) {
        prefs.edit().putLong(KEY_LAST_NOTIF_SENT_MS, epochMs).apply()
        _settings.value = _settings.value.copy(lastNotificationSentEpochMs = epochMs)
    }

    fun setAnalyticsConsent(granted: Boolean, prompted: Boolean = true) {
        prefs.edit()
            .putBoolean(KEY_ANALYTICS_CONSENT, granted)
            .putBoolean(KEY_ANALYTICS_PROMPTED, prompted)
            .apply()
        _settings.value = _settings.value.copy(
            analyticsConsentGranted = granted,
            analyticsConsentPrompted = prompted
        )
    }

    fun setLanguage(language: AppLanguage) {
        prefs.edit().putString(KEY_LANGUAGE, language.name).apply()
        _settings.value = _settings.value.copy(language = language)
    }

    fun setTextSize(textSize: TextSizePreference) {
        prefs.edit().putString(KEY_TEXT_SIZE, textSize.name).apply()
        _settings.value = _settings.value.copy(textSize = textSize)
    }

    fun setLeftHandedMode(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_LEFT_HANDED, enabled).apply()
        _settings.value = _settings.value.copy(leftHandedMode = enabled)
    }

    fun setReduceFlashes(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_REDUCE_FLASHES, enabled).apply()
        _settings.value = _settings.value.copy(reduceFlashes = enabled)
    }

    fun setHighContrast(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_HIGH_CONTRAST, enabled).apply()
        _settings.value = _settings.value.copy(highContrast = enabled)
    }

    fun getOrInitFirstLaunchEpochMs(nowMs: Long = System.currentTimeMillis()): Long {
        val existing = prefs.getLong(KEY_FIRST_LAUNCH_MS, 0L)
        if (existing > 0L) return existing
        prefs.edit().putLong(KEY_FIRST_LAUNCH_MS, nowMs).apply()
        return nowMs
    }

    fun hasRecordedEvent(eventKey: String): Boolean {
        val set = prefs.getStringSet(KEY_RECORDED_EVENTS, emptySet()) ?: emptySet()
        return eventKey in set
    }

    fun markEventRecordedOnce(eventKey: String): Boolean {
        val current = (prefs.getStringSet(KEY_RECORDED_EVENTS, emptySet()) ?: emptySet()).toMutableSet()
        if (!current.add(eventKey)) return false
        prefs.edit().putStringSet(KEY_RECORDED_EVENTS, current).apply()
        return true
    }

    private companion object {
        const val PREFS_NAME = "aethelgard_settings"
        const val KEY_SOUND = "sound_enabled"
        const val KEY_HAPTICS = "haptics_enabled"
        const val KEY_REDUCE_EFFECTS = "reduce_effects"
        const val KEY_BATTERY_SAVER = "battery_saver"
        const val KEY_NOTIFICATIONS_ENABLED = "notifications_enabled"
        const val KEY_NOTIF_PERMISSION_PROMPTED = "notification_permission_prompted"
        const val KEY_LAST_NOTIF_SENT_MS = "last_notification_sent_epoch_ms"
        const val KEY_ANALYTICS_CONSENT = "analytics_consent_granted"
        const val KEY_ANALYTICS_PROMPTED = "analytics_consent_prompted"
        const val KEY_LANGUAGE = "app_language"
        const val KEY_TEXT_SIZE = "text_size_preference"
        const val KEY_LEFT_HANDED = "left_handed_mode"
        const val KEY_REDUCE_FLASHES = "reduce_flashes"
        const val KEY_HIGH_CONTRAST = "high_contrast_mode"
        const val KEY_FIRST_LAUNCH_MS = "first_launch_epoch_ms"
        const val KEY_RECORDED_EVENTS = "recorded_telemetry_events"
    }
}
