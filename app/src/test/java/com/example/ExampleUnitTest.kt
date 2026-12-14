package com.example

import com.example.data.model.EquipSlot
import com.example.data.model.EquipmentItem
import com.example.data.model.HeroClass
import com.example.data.model.PlayerProfile
import com.example.data.model.Rarity
import com.example.data.model.RpgGameCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun `boss spawns every 5 stages with higher hp and reward`() {
        val mob = RpgGameCatalog.enemyForStage(4L)
        val boss = RpgGameCatalog.enemyForStage(5L)
        assertFalse(mob.isBoss)
        assertTrue(boss.isBoss)
        assertTrue(boss.maxHp > mob.maxHp * 2)
        assertTrue(boss.goldReward > mob.goldReward * 2)
    }

    @Test
    fun `computeStats reflects hero class, companions, equipment, and astral shards`() {
        val baseProfile = PlayerProfile(
            userId = "u1",
            heroClass = HeroClass.VANGUARD.name,
            stage = 20L,
            maxStage = 20L,
            tapDamageLevel = 5L,
            astralShards = 4L,
            companions = mapOf("kaelen" to 10L)
        )
        val weapon = EquipmentItem(
            id = "w1",
            userId = "u1",
            name = "Spada Solare",
            slot = EquipSlot.WEAPON.name,
            rarity = Rarity.EPIC.name,
            atkBonus = 50L,
            dpsMultiplierPct = 20L,
            critBonusPct = 5L,
            equipped = true
        )

        val stats = RpgGameCatalog.computeStats(baseProfile, listOf(weapon))
        assertTrue(stats.tapDamage > 50L)
        assertTrue(stats.partyDps > 100L)
        assertEquals(3L, stats.prestigeShardsEarned)
    }
}
