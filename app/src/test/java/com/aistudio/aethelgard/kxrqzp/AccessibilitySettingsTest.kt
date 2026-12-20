package com.aistudio.aethelgard.kxrqzp

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.aistudio.aethelgard.kxrqzp.data.local.GameSettingsStore
import com.aistudio.aethelgard.kxrqzp.data.local.TextSizePreference
import com.aistudio.aethelgard.kxrqzp.ui.theme.AppTypography
import com.aistudio.aethelgard.kxrqzp.ui.theme.scaledTypography
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AccessibilitySettingsTest {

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
}
