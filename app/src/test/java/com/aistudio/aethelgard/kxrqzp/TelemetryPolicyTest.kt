package com.aistudio.aethelgard.kxrqzp

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.aistudio.aethelgard.kxrqzp.data.local.GameSettingsStore
import com.aistudio.aethelgard.kxrqzp.telemetry.TelemetryEvents
import com.aistudio.aethelgard.kxrqzp.telemetry.TelemetryPolicy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class TelemetryPolicyTest {

    @Test
    fun crashlyticsEnabledOnlyInReleaseWithConsent() {
        assertFalse(TelemetryPolicy.shouldEnableCrashlytics(isDebugBuild = true, consentGranted = false))
        assertFalse(TelemetryPolicy.shouldEnableCrashlytics(isDebugBuild = true, consentGranted = true))
        assertFalse(TelemetryPolicy.shouldEnableCrashlytics(isDebugBuild = false, consentGranted = false))
        assertTrue(TelemetryPolicy.shouldEnableCrashlytics(isDebugBuild = false, consentGranted = true))
    }

    @Test
    fun analyticsFollowsConsent() {
        assertFalse(TelemetryPolicy.shouldEnableAnalytics(consentGranted = false))
        assertTrue(TelemetryPolicy.shouldEnableAnalytics(consentGranted = true))
    }

    @Test
    fun returnAfter24hRequiresElapsedDay() {
        val t0 = 1_700_000_000_000L
        assertFalse(TelemetryPolicy.isReturnAfter24h(0L, t0))
        assertFalse(TelemetryPolicy.isReturnAfter24h(t0, t0 + 1_000L))
        assertFalse(TelemetryPolicy.isReturnAfter24h(t0, t0 + TelemetryPolicy.DAY_24H_MS - 1L))
        assertTrue(TelemetryPolicy.isReturnAfter24h(t0, t0 + TelemetryPolicy.DAY_24H_MS))
        assertTrue(TelemetryPolicy.isReturnAfter24h(t0, t0 + TelemetryPolicy.DAY_24H_MS + 60_000L))
    }

    @Test
    fun consentDefaultsAndRecordedEventsAreOneShotPersisted() {
        val context: Context = ApplicationProvider.getApplicationContext()
        val store = GameSettingsStore(context)

        assertFalse(store.settings.value.analyticsConsentGranted)
        assertFalse(store.settings.value.analyticsConsentPrompted)

        store.setAnalyticsConsent(granted = true, prompted = true)
        assertTrue(store.settings.value.analyticsConsentGranted)
        assertTrue(store.settings.value.analyticsConsentPrompted)

        assertTrue(store.markEventRecordedOnce(TelemetryEvents.FIRST_LAUNCH))
        assertFalse(store.markEventRecordedOnce(TelemetryEvents.FIRST_LAUNCH))
        assertTrue(store.hasRecordedEvent(TelemetryEvents.FIRST_LAUNCH))

        val firstLaunch = store.getOrInitFirstLaunchEpochMs(123456789L)
        assertEquals(123456789L, firstLaunch)
        assertEquals(123456789L, store.getOrInitFirstLaunchEpochMs(999999999L))
    }
}
