package com.aistudio.aethelgard.kxrqzp

import com.aistudio.aethelgard.kxrqzp.data.model.BossModifier
import com.aistudio.aethelgard.kxrqzp.data.model.EquipSlot
import com.aistudio.aethelgard.kxrqzp.data.model.EquipmentItem
import com.aistudio.aethelgard.kxrqzp.data.model.HeroClass
import com.aistudio.aethelgard.kxrqzp.data.model.PlayerProfile
import com.aistudio.aethelgard.kxrqzp.data.model.Rarity
import com.aistudio.aethelgard.kxrqzp.data.model.RpgGameCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun `boss spawns every 5 stages with higher hp and reward`() {
        val mob = RpgGameCatalog.enemyForStage(4L)
        val boss = RpgGameCatalog.enemyForStage(5L)
        assertFalse(mob.isBoss)
        assertTrue(boss.isBoss)
        assertTrue(boss.maxHp > mob.maxHp * 2.0)
        assertTrue(boss.goldReward > mob.goldReward * 2.0)
    }

    @Test
    fun `computeStats reflects hero class, companions, equipment, and astral shards`() {
        val baseProfile = PlayerProfile(
            userId = "u1",
            heroClass = HeroClass.VANGUARD.name,
            stage = 20L,
            maxStage = 20L,
            tapDamageLevel = 5L,
            astralShards = 4.0,
            companions = mapOf("kaelen" to 10L)
        )
        val weapon = EquipmentItem(
            id = "w1",
            userId = "u1",
            name = "Spada Solare",
            slot = EquipSlot.WEAPON.name,
            rarity = Rarity.EPIC.name,
            atkBonus = 50.0,
            dpsMultiplierPct = 20.0,
            critBonusPct = 5L,
            equipped = true
        )

        val stats = RpgGameCatalog.computeStats(baseProfile, listOf(weapon))
        assertTrue(stats.tapDamage > 50.0)
        assertTrue(stats.partyDps > 100.0)
        assertTrue(stats.prestigeShardsEarned >= 2.0)
    }

    @Test
    fun `stage 200 and stage 1000 never overflow or produce NaN`() {
        val enemy200 = RpgGameCatalog.enemyForStage(200L)
        val enemy1000 = RpgGameCatalog.enemyForStage(1000L)
        assertTrue(enemy200.maxHp.isFinite() && enemy200.maxHp > 0.0)
        assertTrue(enemy200.goldReward.isFinite() && enemy200.goldReward > 0.0)
        assertTrue(enemy1000.maxHp.isFinite() && enemy1000.maxHp > enemy200.maxHp)
        assertTrue(enemy1000.goldReward.isFinite() && enemy1000.goldReward > enemy200.goldReward)
    }

    @Test
    fun `compact number formatter supports K M B T Qa Qi and scientific`() {
        assertEquals("950", RpgGameCatalog.formatCompactNumber(950.0))
        assertEquals("1.5K", RpgGameCatalog.formatCompactNumber(1_500.0))
        assertEquals("2.35M", RpgGameCatalog.formatCompactNumber(2_350_000.0))
        assertEquals("4.50B", RpgGameCatalog.formatCompactNumber(4_500_000_000.0))
        assertEquals("1.20T", RpgGameCatalog.formatCompactNumber(1_200_000_000_000.0))
        assertEquals("3.40Qa", RpgGameCatalog.formatCompactNumber(3.4e15))
        assertEquals("7.80Qi", RpgGameCatalog.formatCompactNumber(7.8e18))
        assertTrue(RpgGameCatalog.formatCompactNumber(1.23e42).contains("e"))
        assertEquals("0", RpgGameCatalog.formatCompactNumber(Double.NaN))
    }

    @Test
    fun `legacy integer save migrates cleanly into Double PlayerProfile`() {
        val legacyMap = mapOf<String, Any?>(
            "userId" to "legacy_u1",
            "heroName" to "Vecchio Eroe",
            "heroClass" to "PALADIN",
            "level" to 12,
            "stage" to 35,
            "maxStage" to 40,
            "gold" to 123456L,
            "gems" to 80,
            "astralShards" to 15L,
            "prestigeCount" to 2L,
            "tapDamageLevel" to 18L,
            "companions" to mapOf("kaelen" to 15, "lyra" to 8L),
            "claimedQuestIds" to listOf("slay_25")
        )
        val migrated = PlayerProfile.fromMap(legacyMap)
        assertEquals("legacy_u1", migrated.userId)
        assertEquals(123456.0, migrated.gold, 0.001)
        assertEquals(15.0, migrated.astralShards, 0.001)
        assertEquals(40L, migrated.maxStage)
        assertEquals(15L, migrated.companions["kaelen"])
        assertEquals(8L, migrated.companions["lyra"])
    }

    @Test
    fun `biomes rotate every 25 stages and bosses receive modifiers`() {
        val b1 = RpgGameCatalog.biomeForStage(1L)
        val b2 = RpgGameCatalog.biomeForStage(26L)
        val b3 = RpgGameCatalog.biomeForStage(51L)
        val b4 = RpgGameCatalog.biomeForStage(76L)
        val b5 = RpgGameCatalog.biomeForStage(101L)
        val b1Repeat = RpgGameCatalog.biomeForStage(126L)

        assertEquals(5, setOf(b1.id, b2.id, b3.id, b4.id, b5.id).size)
        assertEquals(b1.id, b1Repeat.id)

        assertEquals(BossModifier.NONE, RpgGameCatalog.bossModifierForStage(5L, 0L))
        assertNotEquals(BossModifier.NONE, RpgGameCatalog.bossModifierForStage(10L, 0L))
    }
}
