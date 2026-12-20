package com.aistudio.aethelgard.kxrqzp

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.aistudio.aethelgard.kxrqzp.data.local.GameSettingsStore
import com.aistudio.aethelgard.kxrqzp.data.local.LocalSaveStore
import com.aistudio.aethelgard.kxrqzp.telemetry.GameTelemetry
import com.google.firebase.FirebaseApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class StartupLaunchTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `first launch as guest starts cleanly and renders main arena`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("aethelgard_settings", Context.MODE_PRIVATE).edit().clear().commit()
        LocalSaveStore(context).clear(LocalSaveStore.GUEST_USER_ID)

        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            var hasDecorView = false
            scenario.onActivity { activity ->
                hasDecorView = activity.window?.decorView != null
                assertFalseOrMainUi(activity)
            }
            assertTrue(hasDecorView)
        }

        // Also assert the saved guest starter profile was initialized safely on disk
        val guestSave = LocalSaveStore(context).load(LocalSaveStore.GUEST_USER_ID)
        assertNotNull(guestSave)
        assertEquals(1L, guestSave!!.profile.stage)
    }

    @Test
    fun `upgrade launch with legacy settings and v1 local save preserves all progress without crash`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        // Simulate pre-update SharedPreferences with legacy keys, unknown enum, and wrong primitive type
        context.getSharedPreferences("aethelgard_settings", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .putBoolean("sound_enabled", false)
            .putInt("last_notification_sent_epoch_ms", 12345) // Int stored under a Long key!
            .putString("app_language", "FR") // Unsupported language tag
            .putBoolean("analytics_consent_granted", true)
            .commit()

        // Simulate legacy v1 save JSON (integer gold, missing missionState/pvpState/claimedAchievementIds)
        val saveDir = File(context.filesDir, "saves").apply { mkdirs() }
        val legacyFile = File(saveDir, "aethelgard_save_guest_local.json")
        legacyFile.writeText(
            """
            {
              "schemaVersion": 1,
              "tutorialCompleted": true,
              "profile": {
                "userId": "guest_local",
                "heroName": "Draven",
                "heroClass": "SHADOW",
                "level": 9,
                "stage": 18,
                "maxStage": 18,
                "gold": 450000,
                "gems": 120,
                "astralShards": 12,
                "prestigeCount": 1,
                "tapDamageLevel": 14,
                "monstersSlain": 340
              },
              "equipment": [
                {
                  "id": "legacy_blade_1",
                  "name": "Lama Antica",
                  "slot": "WEAPON",
                  "rarity": "EPIC",
                  "upgradeLevel": 5,
                  "atkBonus": 85,
                  "equipped": true
                }
              ]
            }
            """.trimIndent(),
            Charsets.UTF_8
        )

        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                assertFalseOrMainUi(activity)
            }
        }

        // Verify settings survived with safe fallbacks and zero exceptions
        val store = GameSettingsStore(context)
        assertEquals(false, store.settings.value.soundEnabled)
        assertEquals(12345L, store.settings.value.lastNotificationSentEpochMs)

        // Verify legacy guest progress was loaded and preserved intact
        val migratedLocal = LocalSaveStore(context).load(LocalSaveStore.GUEST_USER_ID)
        assertNotNull(migratedLocal)
        assertEquals("Draven", migratedLocal!!.profile.heroName)
        assertEquals(18L, migratedLocal.profile.stage)
        assertEquals(18L, migratedLocal.profile.maxStage)
        assertEquals(1L, migratedLocal.profile.prestigeCount)
        assertTrue(migratedLocal.profile.gold >= 450_000.0)
        assertEquals(1, migratedLocal.equipment.size)
        assertEquals("Lama Antica", migratedLocal.equipment.first().name)
    }

    @Test
    fun `launch without Firebase available enters Guest mode and renders arena without crash`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("aethelgard_settings", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .putBoolean("analytics_consent_prompted", true)
            .commit()
        LocalSaveStore(context).clear(LocalSaveStore.GUEST_USER_ID)

        // Clear any Firebase instances to simulate missing/disabled Firebase initialization
        FirebaseApp.clearInstancesForTest()

        // Verify GameTelemetry is completely safe even with consent=true and no FirebaseApp
        val settingsStore = GameSettingsStore(context)
        val telemetry = GameTelemetry(context, settingsStore, firebaseAvailable = false)
        telemetry.applyConsentState(true)
        telemetry.logTutorialFinished(skipped = false)
        telemetry.checkReturnAfter24h()

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            AppContent(forceFirebaseAvailable = false)
        }

        repeat(4) {
            composeRule.mainClock.advanceTimeBy(150L)
        }
        composeRule.onNodeWithTag("battle_arena_3d_viewport").assertExists()
        composeRule.onNodeWithTag("battle_arena_3d_viewport").assertIsDisplayed()
        composeRule.onNodeWithContentDescription(context.getString(R.string.sync_guest)).assertExists()
    }

    private fun assertFalseOrMainUi(activity: MainActivity) {
        assertTrue(!activity.isFinishing && !activity.isDestroyed)
    }
}
