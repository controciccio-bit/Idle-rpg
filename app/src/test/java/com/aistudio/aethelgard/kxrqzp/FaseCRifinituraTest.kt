package com.aistudio.aethelgard.kxrqzp

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.aistudio.aethelgard.kxrqzp.data.local.GameSettingsStore
import com.aistudio.aethelgard.kxrqzp.data.local.LocalSaveSnapshot
import com.aistudio.aethelgard.kxrqzp.data.local.LocalSaveStore
import com.aistudio.aethelgard.kxrqzp.data.local.TextSizePreference
import com.aistudio.aethelgard.kxrqzp.data.model.EquipSlot
import com.aistudio.aethelgard.kxrqzp.data.model.EquipmentItem
import com.aistudio.aethelgard.kxrqzp.data.model.HeroClass
import com.aistudio.aethelgard.kxrqzp.data.model.PlayerProfile
import com.aistudio.aethelgard.kxrqzp.data.model.Rarity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class FaseCRifinituraTest {

    @Test
    fun `save export and import preserves profile and equipment integrity`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val tempDir = File(context.cacheDir, "test_backup_${System.nanoTime()}")
        tempDir.mkdirs()
        val store = LocalSaveStore(tempDir)

        val profile = PlayerProfile(
            userId = "backup_user",
            heroName = "Campione",
            heroClass = HeroClass.PALADIN.name,
            stage = 42L,
            maxStage = 55L,
            gold = 150000.0,
            gems = 300L,
            astralShards = 12.0,
            prestigeCount = 2L,
            endlessTowerFloor = 14L,
            unlockedLoreIds = listOf("lore_awakening", "lore_sun_blade")
        )
        val gear = listOf(
            EquipmentItem(
                id = "bg_1",
                userId = "backup_user",
                name = "Scudo Benedetto",
                slot = EquipSlot.ARMOR.name,
                rarity = Rarity.EPIC.name,
                upgradeLevel = 18L,
                atkBonus = 40.0,
                dpsMultiplierPct = 25.0,
                equipped = true
            )
        )
        val snapshot = LocalSaveSnapshot(profile = profile, equipment = gear)
        store.save(snapshot)

        val exportedJson = store.exportSnapshotJson("backup_user")
        assertNotNull(exportedJson)
        assertTrue(exportedJson!!.contains("Campione"))
        assertTrue(exportedJson.contains("Scudo Benedetto"))

        // Import into a new user ID
        val imported = store.importSnapshotJson(exportedJson, "restored_user")
        assertTrue(imported)

        val loaded = store.load("restored_user")
        assertNotNull(loaded)
        assertEquals("restored_user", loaded!!.profile.userId)
        assertEquals("Campione", loaded.profile.heroName)
        assertEquals(42L, loaded.profile.stage)
        assertEquals(55L, loaded.profile.maxStage)
        assertEquals(14L, loaded.profile.endlessTowerFloor)
        assertEquals(1, loaded.equipment.size)
        assertEquals("Scudo Benedetto", loaded.equipment.first().name)
        assertEquals(18L, loaded.equipment.first().upgradeLevel)

        tempDir.deleteRecursively()
    }

    @Test
    fun `settings store battery saver and accessibility preferences persist correctly`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val settingsStore = GameSettingsStore(context)

        settingsStore.setBatterySaver(true)
        assertTrue(settingsStore.settings.value.batterySaver)

        settingsStore.setReduceEffects(true)
        assertTrue(settingsStore.settings.value.reduceEffects)

        settingsStore.setHighContrast(true)
        assertTrue(settingsStore.settings.value.highContrast)

        settingsStore.setLeftHandedMode(true)
        assertTrue(settingsStore.settings.value.leftHandedMode)

        settingsStore.setReduceFlashes(true)
        assertTrue(settingsStore.settings.value.reduceFlashes)

        settingsStore.setTextSize(TextSizePreference.LARGE)
        assertEquals(TextSizePreference.LARGE, settingsStore.settings.value.textSize)

        // Reset toggles cleanly
        settingsStore.setBatterySaver(false)
        assertFalse(settingsStore.settings.value.batterySaver)
    }
}
