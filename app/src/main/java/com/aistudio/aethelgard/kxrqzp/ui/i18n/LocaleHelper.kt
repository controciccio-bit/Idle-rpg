package com.aistudio.aethelgard.kxrqzp.ui.i18n

import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import android.content.res.Resources
import android.os.LocaleList
import com.aistudio.aethelgard.kxrqzp.R
import java.util.Locale

enum class AppLanguage(val tag: String) {
    AUTO(""),
    IT("it"),
    EN("en");

    companion object {
        fun fromRaw(raw: String?): AppLanguage =
            entries.firstOrNull {
                it.name.equals(raw, ignoreCase = true) ||
                    (it.tag.isNotEmpty() && it.tag.equals(raw, ignoreCase = true))
            } ?: AUTO
    }
}

object LocaleHelper {

    fun systemLocale(): Locale {
        return runCatching {
            val locales = Resources.getSystem().configuration.locales
            if (!locales.isEmpty) locales[0] else Locale.getDefault()
        }.getOrElse { Locale.getDefault() }
    }

    fun resolveLocale(language: AppLanguage, system: Locale = systemLocale()): Locale {
        return when (language) {
            AppLanguage.IT -> Locale.ITALIAN
            AppLanguage.EN -> Locale.ENGLISH
            AppLanguage.AUTO -> {
                if (system.language.equals("it", ignoreCase = true)) Locale.ITALIAN else Locale.ENGLISH
            }
        }
    }

    fun localizedContext(base: Context, language: AppLanguage): Context {
        return runCatching {
            val locale = resolveLocale(language)
            val config = Configuration(base.resources.configuration)
            config.setLocale(locale)
            config.setLocales(LocaleList(locale))
            val resContext = base.createConfigurationContext(config)
            object : ContextWrapper(base) {
                override fun getResources(): Resources = resContext.resources
            }
        }.getOrElse { base }
    }

    fun formatCountdown(context: Context, millis: Long): String {
        val totalSec = (millis / 1000L).coerceAtLeast(0L)
        val days = totalSec / 86_400L
        val hours = (totalSec % 86_400L) / 3_600L
        val minutes = (totalSec % 3_600L) / 60L
        val seconds = totalSec % 60L
        return if (days > 0L) {
            runCatching {
                context.getString(R.string.countdown_days_hours_mins, days, hours, minutes)
            }.getOrElse { "${days}d ${hours}h ${minutes}m" }
        } else {
            String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
        }
    }
}
