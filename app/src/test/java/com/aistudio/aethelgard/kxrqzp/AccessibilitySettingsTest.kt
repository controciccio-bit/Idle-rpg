package com.aistudio.aethelgard.kxrqzp

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.aistudio.aethelgard.kxrqzp.data.local.GameSettingsStore
import com.aistudio.aethelgard.kxrqzp.data.local.LocalSaveStore
import com.aistudio.aethelgard.kxrqzp.data.local.TextSizePreference
import com.aistudio.aethelgard.kxrqzp.ui.theme.AppTypography
import com.aistudio.aethelgard.kxrqzp.ui.theme.scaledTypography
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AccessibilitySettingsTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `accessibility preferences persist across GameSettingsStore instances`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = GameSettingsStore(context)

        store.setTextSize(TextSizePreference.LARGE)
        store.setLeftHandedMode(true)
        store.setReduceFlashes(true)
        store.setHighContrast(true)

        val reloaded = GameSettingsStore(context).settings.value
        assertEquals(TextSizePreference.LARGE, reloaded.textSize)
        assertTrue(reloaded.leftHandedMode)
        assertTrue(reloaded.reduceFlashes)
        assertTrue(reloaded.highContrast)

        // Reset back to defaults and verify
        store.setTextSize(TextSizePreference.SMALL)
        store.setLeftHandedMode(false)
        store.setReduceFlashes(false)
        store.setHighContrast(false)

        val reset = GameSettingsStore(context).settings.value
        assertEquals(TextSizePreference.SMALL, reset.textSize)
        assertFalse(reset.leftHandedMode)
        assertFalse(reset.reduceFlashes)
        assertFalse(reset.highContrast)
    }

    @Test
    fun `scaledTypography scales font sizes cleanly for small normal and large`() {
        assertEquals(0.90f, TextSizePreference.SMALL.scale, 0.001f)
        assertEquals(1.00f, TextSizePreference.NORMAL.scale, 0.001f)
        assertEquals(1.18f, TextSizePreference.LARGE.scale, 0.001f)

        val baseBody = AppTypography.bodyMedium.fontSize.value
        val large = scaledTypography(TextSizePreference.LARGE.scale)
        val small = scaledTypography(TextSizePreference.SMALL.scale)

        assertEquals(baseBody * 1.18f, large.bodyMedium.fontSize.value, 0.05f)
        assertEquals(baseBody * 0.90f, small.bodyMedium.fontSize.value, 0.05f)
    }

    @Test
    fun `settings gear opens settings page and switches language with live preview without restart`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("aethelgard_settings", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .putBoolean("analytics_consent_prompted", true)
            .commit()
        LocalSaveStore(context).clear(LocalSaveStore.GUEST_USER_ID)

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            AppContent(forceFirebaseAvailable = false)
        }
        repeat(4) { composeRule.mainClock.advanceTimeBy(150L) }

        // Gear icon in top bar must be visible and open Settings screen
        composeRule.onNodeWithTag("settings_button").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_button").performClick()
        repeat(4) { composeRule.mainClock.advanceTimeBy(150L) }

        composeRule.onNodeWithTag("settings_screen").assertIsDisplayed()

        // Switch immediately to English and assert live preview updates without restart
        composeRule.onNodeWithTag("language_option_en").performClick()
        repeat(4) { composeRule.mainClock.advanceTimeBy(150L) }
        composeRule.onNodeWithText("Instant preview").assertIsDisplayed()

        // Switch immediately to Italian and assert live preview updates without restart
        composeRule.onNodeWithTag("language_option_it").performClick()
        repeat(4) { composeRule.mainClock.advanceTimeBy(150L) }
        composeRule.onNodeWithText("Anteprima immediata").assertIsDisplayed()
    }
}
