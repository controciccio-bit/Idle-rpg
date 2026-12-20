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

enum class BuyQuantity(val fixedLevels: Int?, val badgeLabel: String) {
    X1(1, "×1"),
    X10(10, "×10"),
    MAX(null, "Max");

    companion object {
        fun fromRaw(raw: String?): BuyQuantity =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: X1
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
    val highContrast: Boolean = false,
    val buyQuantity: BuyQuantity = BuyQuantity.X1
)

class GameSettingsStore(context: Context) {

    private val prefs: SharedPreferences? = runCatching {
        (context.applicationContext ?: context).getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }.getOrNull()

    private val _settings = MutableStateFlow(readSettings())
    val settings: StateFlow<GameSettings> = _settings.asStateFlow()

    private fun safeBoolean(key: String, default: Boolean): Boolean {
        val p = prefs ?: return default
        return try {
            p.getBoolean(key, default)
        } catch (_: ClassCastException) {
            when (val raw = runCatching { p.all[key] }.getOrNull()) {
                is Boolean -> raw
                is String -> raw.toBooleanStrictOrNull() ?: default
                is Number -> raw.toInt() != 0
                else -> default
            }
        } catch (_: Exception) {
            default
        }
    }

    private fun safeLong(key: String, default: Long): Long {
        val p = prefs ?: return default
        return try {
            p.getLong(key, default)
        } catch (_: ClassCastException) {
            when (val raw = runCatching { p.all[key] }.getOrNull()) {
                is Number -> raw.toLong()
                is String -> raw.toLongOrNull() ?: default
                else -> default
            }
        } catch (_: Exception) {
            default
        }
    }

    private fun safeString(key: String, default: String): String {
        val p = prefs ?: return default
        return try {
            p.getString(key, default) ?: default
        } catch (_: ClassCastException) {
            runCatching { p.all[key]?.toString() }.getOrNull() ?: default
        } catch (_: Exception) {
            default
        }
    }

    private fun safeStringSet(key: String): Set<String> {
        val p = prefs ?: return emptySet()
        return try {
            p.getStringSet(key, emptySet())?.toSet() ?: emptySet()
        } catch (_: ClassCastException) {
            (runCatching { p.all[key] }.getOrNull() as? Collection<*>)
                ?.mapNotNull { it?.toString() }
                ?.toSet()
                ?: emptySet()
        } catch (_: Exception) {
            emptySet()
        }
    }

    private fun readSettings(): GameSettings = runCatching {
        GameSettings(
            soundEnabled = safeBoolean(KEY_SOUND, true),
            hapticsEnabled = safeBoolean(KEY_HAPTICS, true),
            reduceEffects = safeBoolean(KEY_REDUCE_EFFECTS, false),
            batterySaver = safeBoolean(KEY_BATTERY_SAVER, false),
            notificationsEnabled = safeBoolean(KEY_NOTIFICATIONS_ENABLED, true),
            notificationPermissionPrompted = safeBoolean(KEY_NOTIF_PERMISSION_PROMPTED, false),
            lastNotificationSentEpochMs = safeLong(KEY_LAST_NOTIF_SENT_MS, 0L).coerceAtLeast(0L),
            analyticsConsentGranted = safeBoolean(KEY_ANALYTICS_CONSENT, false),
            analyticsConsentPrompted = safeBoolean(KEY_ANALYTICS_PROMPTED, false),
            language = AppLanguage.fromRaw(safeString(KEY_LANGUAGE, AppLanguage.AUTO.name)),
            textSize = TextSizePreference.fromRaw(safeString(KEY_TEXT_SIZE, TextSizePreference.NORMAL.name)),
            leftHandedMode = safeBoolean(KEY_LEFT_HANDED, false),
            reduceFlashes = safeBoolean(KEY_REDUCE_FLASHES, false),
            highContrast = safeBoolean(KEY_HIGH_CONTRAST, false),
            buyQuantity = BuyQuantity.fromRaw(safeString(KEY_BUY_QUANTITY, BuyQuantity.X1.name))
        )
    }.getOrDefault(GameSettings())

    fun setSoundEnabled(enabled: Boolean) {
        prefs?.edit()?.putBoolean(KEY_SOUND, enabled)?.apply()
        _settings.value = _settings.value.copy(soundEnabled = enabled)
    }

    fun setHapticsEnabled(enabled: Boolean) {
        prefs?.edit()?.putBoolean(KEY_HAPTICS, enabled)?.apply()
        _settings.value = _settings.value.copy(hapticsEnabled = enabled)
    }

    fun setReduceEffects(enabled: Boolean) {
        prefs?.edit()?.putBoolean(KEY_REDUCE_EFFECTS, enabled)?.apply()
        _settings.value = _settings.value.copy(reduceEffects = enabled)
    }

    fun setBatterySaver(enabled: Boolean) {
        prefs?.edit()?.putBoolean(KEY_BATTERY_SAVER, enabled)?.apply()
        _settings.value = _settings.value.copy(batterySaver = enabled)
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        prefs?.edit()?.putBoolean(KEY_NOTIFICATIONS_ENABLED, enabled)?.apply()
        _settings.value = _settings.value.copy(notificationsEnabled = enabled)
    }

    fun setNotificationPermissionPrompted(prompted: Boolean) {
        prefs?.edit()?.putBoolean(KEY_NOTIF_PERMISSION_PROMPTED, prompted)?.apply()
        _settings.value = _settings.value.copy(notificationPermissionPrompted = prompted)
    }

    fun recordNotificationSent(epochMs: Long) {
        prefs?.edit()?.putLong(KEY_LAST_NOTIF_SENT_MS, epochMs)?.apply()
        _settings.value = _settings.value.copy(lastNotificationSentEpochMs = epochMs)
    }

    fun setAnalyticsConsent(granted: Boolean, prompted: Boolean = true) {
        prefs?.edit()
            ?.putBoolean(KEY_ANALYTICS_CONSENT, granted)
            ?.putBoolean(KEY_ANALYTICS_PROMPTED, prompted)
            ?.apply()
        _settings.value = _settings.value.copy(
            analyticsConsentGranted = granted,
            analyticsConsentPrompted = prompted
        )
    }

    fun setLanguage(language: AppLanguage) {
        prefs?.edit()?.putString(KEY_LANGUAGE, language.name)?.apply()
        _settings.value = _settings.value.copy(language = language)
    }

    fun setTextSize(textSize: TextSizePreference) {
        prefs?.edit()?.putString(KEY_TEXT_SIZE, textSize.name)?.apply()
        _settings.value = _settings.value.copy(textSize = textSize)
    }

    fun setLeftHandedMode(enabled: Boolean) {
        prefs?.edit()?.putBoolean(KEY_LEFT_HANDED, enabled)?.apply()
        _settings.value = _settings.value.copy(leftHandedMode = enabled)
    }

    fun setReduceFlashes(enabled: Boolean) {
        prefs?.edit()?.putBoolean(KEY_REDUCE_FLASHES, enabled)?.apply()
        _settings.value = _settings.value.copy(reduceFlashes = enabled)
    }

    fun setHighContrast(enabled: Boolean) {
        prefs?.edit()?.putBoolean(KEY_HIGH_CONTRAST, enabled)?.apply()
        _settings.value = _settings.value.copy(highContrast = enabled)
    }

    fun setBuyQuantity(quantity: BuyQuantity) {
        prefs?.edit()?.putString(KEY_BUY_QUANTITY, quantity.name)?.apply()
        _settings.value = _settings.value.copy(buyQuantity = quantity)
    }

    fun getOrInitFirstLaunchEpochMs(nowMs: Long = System.currentTimeMillis()): Long {
        val existing = safeLong(KEY_FIRST_LAUNCH_MS, 0L)
        if (existing > 0L) return existing
        prefs?.edit()?.putLong(KEY_FIRST_LAUNCH_MS, nowMs)?.apply()
        return nowMs
    }

    fun hasRecordedEvent(eventKey: String): Boolean {
        val set = safeStringSet(KEY_RECORDED_EVENTS)
        return eventKey in set
    }

    fun markEventRecordedOnce(eventKey: String): Boolean {
        val current = safeStringSet(KEY_RECORDED_EVENTS).toMutableSet()
        if (!current.add(eventKey)) return false
        prefs?.edit()?.putStringSet(KEY_RECORDED_EVENTS, current)?.apply()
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
        const val KEY_BUY_QUANTITY = "buy_quantity_preference"
        const val KEY_FIRST_LAUNCH_MS = "first_launch_epoch_ms"
        const val KEY_RECORDED_EVENTS = "recorded_telemetry_events"
    }
}
