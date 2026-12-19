package com.aistudio.aethelgard.kxrqzp.data.local

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class GameSettings(
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val reduceEffects: Boolean = false,
    val batterySaver: Boolean = false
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
        batterySaver = prefs.getBoolean(KEY_BATTERY_SAVER, false)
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

    private companion object {
        const val PREFS_NAME = "aethelgard_settings"
        const val KEY_SOUND = "sound_enabled"
        const val KEY_HAPTICS = "haptics_enabled"
        const val KEY_REDUCE_EFFECTS = "reduce_effects"
        const val KEY_BATTERY_SAVER = "battery_saver"
    }
}
