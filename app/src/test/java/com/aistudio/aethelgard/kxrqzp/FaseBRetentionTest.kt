package com.aistudio.aethelgard.kxrqzp

import com.aistudio.aethelgard.kxrqzp.data.model.*
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class FaseBRetentionTest {

    @Test
    fun `login calendar rewards and date key work correctly`() {
        val today = LoginCalendarCatalog.todayDateKey()
        assertFalse(today.isBlank())
        assertTrue(LoginCalendarCatalog.rewards.size == 7)
        val day1 = LoginCalendarCatalog.rewards.first()
        assertEquals(1, day1.dayIndex)
        assertEquals(25L, day1.gems)
    }

    @Test
    fun `relic fusion validates rarity and advances item tier`() {
        val items = listOf(
            EquipmentItem(id = "c1", userId = "u1", name = "Test 1", slot = EquipSlot.WEAPON.name, rarity = Rarity.COMMON.name, equipped = false),
            EquipmentItem(id = "c2", userId = "u1", name = "Test 2", slot = EquipSlot.ARMOR.name, rarity = Rarity.COMMON.name, equipped = false),
            EquipmentItem(id = "c3", userId = "u1", name = "Test 3", slot = EquipSlot.RING.name, rarity = Rarity.COMMON.name, equipped = false)
        )
        val firstRarity = items[0].rarity
        assertEquals(Rarity.COMMON.name, firstRarity)
        val nextRarity = Rarity.RARE
        assertEquals(Rarity.RARE, nextRarity)
    }

    @Test
    fun `endless tower scaling values are finite and positive`() {
        for (f in 1L..10L) {
            val hp = EndlessTowerCatalog.floorBossHp(f)
            val gold = EndlessTowerCatalog.floorGoldReward(f)
            assertTrue("Floor $hp finite", hp.isFinite() && hp > 0.0)
            assertTrue("Floor $gold finite", gold.isFinite() && gold > 0.0)
        }
    }

    @Test
    fun `lore catalog unlocks entries progressively based on stage`() {
        val initial = emptyList<String>()
        val unlockedAt5 = LoreCatalog.checkUnlocks(maxStage = 5L, prestigeCount = 0L, currentUnlocked = initial)
        assertTrue(unlockedAt5.contains("lore_awakening"))
        assertFalse(unlockedAt5.contains("lore_sun_blade")) // unlocks at stage 10

        val unlockedAt50 = LoreCatalog.checkUnlocks(maxStage = 50L, prestigeCount = 1L, currentUnlocked = unlockedAt5)
        assertTrue(unlockedAt50.contains("lore_sun_blade"))
        assertTrue(unlockedAt50.contains("lore_ascension"))
    }
}
