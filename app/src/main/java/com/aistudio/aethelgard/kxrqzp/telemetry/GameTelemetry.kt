package com.aistudio.aethelgard.kxrqzp.telemetry

import android.content.Context
import android.os.Bundle
import com.aistudio.aethelgard.kxrqzp.BuildConfig
import com.aistudio.aethelgard.kxrqzp.data.local.GameSettingsStore
import com.google.firebase.FirebaseApp
import com.google.firebase.analytics.FirebaseAnalytics

object TelemetryEvents {
    const val FIRST_LAUNCH = "first_launch"
    const val TUTORIAL_COMPLETED = "tutorial_completed"
    const val TUTORIAL_SKIPPED = "tutorial_skipped"
    const val FIRST_BOSS_DEFEATED = "first_boss_defeated"
    const val FIRST_FORGE = "first_forge"
    const val FIRST_ASCENSION = "first_ascension"
    const val FIRST_MISSION_COMPLETED = "first_mission_completed"
    const val FIRST_PVP_BATTLE = "first_pvp_battle"
    const val GOOGLE_ACCOUNT_LINKED = "google_account_linked"
    const val RETURN_AFTER_24H = "return_after_24h"
}

object TelemetryPolicy {
    const val DAY_24H_MS = 24L * 3600L * 1000L

    fun shouldEnableAnalytics(consentGranted: Boolean): Boolean = consentGranted

    /**
     * Crashlytics is strictly disabled in debug builds and whenever user telemetry consent is not granted.
     */
    fun shouldEnableCrashlytics(isDebugBuild: Boolean, consentGranted: Boolean): Boolean {
        return !isDebugBuild && consentGranted
    }

    fun isReturnAfter24h(firstLaunchEpochMs: Long, nowEpochMs: Long): Boolean {
        if (firstLaunchEpochMs <= 0L || nowEpochMs <= firstLaunchEpochMs) return false
        return (nowEpochMs - firstLaunchEpochMs) >= DAY_24H_MS
    }
}

class GameTelemetry(
    private val context: Context,
    private val settingsStore: GameSettingsStore,
    private val isDebugBuild: Boolean = BuildConfig.DEBUG,
    private val firebaseAvailable: Boolean = runCatching {
        FirebaseApp.getApps(context.applicationContext).isNotEmpty()
    }.getOrDefault(false)
) {
    private val appContext = context.applicationContext
    private var analyticsEverEnabledInSession = false

    private fun isFirebaseReady(): Boolean {
        if (!firebaseAvailable) return false
        return try {
            FirebaseApp.getApps(appContext).isNotEmpty()
        } catch (_: Throwable) {
            false
        }
    }

    fun applyConsentState(consentGranted: Boolean) {
        val analyticsEnabled = TelemetryPolicy.shouldEnableAnalytics(consentGranted)
        // Crashlytics SDK is disabled in this build (no Crashlytics Gradle plugin configured);
        // keep evaluating policy cleanly as a no-op so telemetry never blocks startup.
        @Suppress("UNUSED_VARIABLE")
        val crashlyticsEnabled = TelemetryPolicy.shouldEnableCrashlytics(isDebugBuild, consentGranted)

        // Manifest already defaults firebase_analytics_collection_enabled=false; only wake up
        // FirebaseAnalytics when Firebase is initialized and consent is enabled (or revoking an active session).
        if (isFirebaseReady() && (analyticsEnabled || analyticsEverEnabledInSession)) {
            try {
                FirebaseAnalytics.getInstance(appContext).setAnalyticsCollectionEnabled(analyticsEnabled)
                if (analyticsEnabled) {
                    analyticsEverEnabledInSession = true
                }
            } catch (_: Throwable) {
                // Ignore Play Services / Measurement initialization issues gracefully
            }
        }

        if (analyticsEnabled) {
            flushPendingMilestoneEventsIfNeeded()
        }
    }

    fun flushPendingMilestoneEventsIfNeeded() {
        val now = System.currentTimeMillis()
        val firstLaunchMs = settingsStore.getOrInitFirstLaunchEpochMs(now)
        logOnce(TelemetryEvents.FIRST_LAUNCH)
        if (TelemetryPolicy.isReturnAfter24h(firstLaunchMs, now)) {
            logOnce(TelemetryEvents.RETURN_AFTER_24H)
        }
    }

    fun logTutorialFinished(skipped: Boolean) {
        val eventName = if (skipped) TelemetryEvents.TUTORIAL_SKIPPED else TelemetryEvents.TUTORIAL_COMPLETED
        if (settingsStore.hasRecordedEvent(TelemetryEvents.TUTORIAL_COMPLETED) ||
            settingsStore.hasRecordedEvent(TelemetryEvents.TUTORIAL_SKIPPED)
        ) {
            return
        }
        logOnce(eventName)
    }

    fun logFirstBossDefeated(stage: Long) {
        val params = Bundle().apply { putLong("stage", stage) }
        logOnce(TelemetryEvents.FIRST_BOSS_DEFEATED, params)
    }

    fun logFirstForge(rarity: String) {
        val params = Bundle().apply { putString("rarity", rarity) }
        logOnce(TelemetryEvents.FIRST_FORGE, params)
    }

    fun logFirstAscension(shardsEarned: Double) {
        val params = Bundle().apply { putDouble("shards_earned", shardsEarned) }
        logOnce(TelemetryEvents.FIRST_ASCENSION, params)
    }

    fun logFirstMissionCompleted(period: String) {
        val params = Bundle().apply { putString("period", period) }
        logOnce(TelemetryEvents.FIRST_MISSION_COMPLETED, params)
    }

    fun logFirstPvpBattle(victory: Boolean) {
        val params = Bundle().apply { putBoolean("victory", victory) }
        logOnce(TelemetryEvents.FIRST_PVP_BATTLE, params)
    }

    fun logGoogleAccountLinked(hadConflict: Boolean) {
        val params = Bundle().apply { putBoolean("had_conflict", hadConflict) }
        logOnce(TelemetryEvents.GOOGLE_ACCOUNT_LINKED, params)
    }

    fun checkReturnAfter24h(nowEpochMs: Long = System.currentTimeMillis()) {
        val firstLaunchMs = settingsStore.getOrInitFirstLaunchEpochMs(nowEpochMs)
        if (TelemetryPolicy.isReturnAfter24h(firstLaunchMs, nowEpochMs)) {
            logOnce(TelemetryEvents.RETURN_AFTER_24H)
        }
    }

    private fun logOnce(eventName: String, params: Bundle? = null) {
        if (!settingsStore.settings.value.analyticsConsentGranted) return
        if (!settingsStore.markEventRecordedOnce(eventName)) return
        if (!isFirebaseReady()) return
        try {
            FirebaseAnalytics.getInstance(appContext).logEvent(eventName, params)
        } catch (_: Throwable) {
            // Never crash on telemetry event logging
        }
    }
}
