package com.aistudio.aethelgard.kxrqzp

import com.aistudio.aethelgard.kxrqzp.data.model.EquipSlot
import com.aistudio.aethelgard.kxrqzp.data.model.EquipmentItem
import com.aistudio.aethelgard.kxrqzp.data.model.HeroClass
import com.aistudio.aethelgard.kxrqzp.data.model.MasteryCatalog
import com.aistudio.aethelgard.kxrqzp.data.model.MissionEngine
import com.aistudio.aethelgard.kxrqzp.data.model.PlayerProfile
import com.aistudio.aethelgard.kxrqzp.data.model.Rarity
import com.aistudio.aethelgard.kxrqzp.data.model.RpgGameCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MasteryAndAuditTest {

    @Test
    fun `option A guarantee spending astral shards in mastery never decreases hero power`() {
        var profile = PlayerProfile(
            userId = "mastery_tester",
            heroName = "Kael",
            heroClass = HeroClass.VANGUARD.name,
            stage = 45L,
            maxStage = 45L,
            tapDamageLevel = 30L,
            astralShards = 500.0,
            companions = mapOf("kaelen" to 20L, "lyra" to 10L)
        )
        val equip = listOf(
            EquipmentItem(
                id = "w1",
                userId = "mastery_tester",
                name = "Lama Runica",
                slot = EquipSlot.WEAPON.name,
                rarity = Rarity.EPIC.name,
                atkBonus = 180.0,
                dpsMultiplierPct = 40.0,
                equipped = true
            )
        )

        val damageNodes = listOf("war_fury", "war_midas_crit", "war_cap_executioner")
        for (nodeId in damageNodes) {
            while (true) {
                val preview = MasteryCatalog.previewUpgrade(profile, equip, nodeId)!!
                if (!preview.canUpgrade) break
                val before = RpgGameCatalog.computeStats(profile, equip)
                val upgraded = MasteryCatalog.applyUpgrade(profile, nodeId)
                assertNotNull("Expected upgrade for $nodeId", upgraded)
                val after = RpgGameCatalog.computeStats(upgraded!!, equip)
                assertTrue(
                    "Option A violation on $nodeId: afterPower=${after.totalPower} < beforePower=${before.totalPower}",
                    after.totalPower >= before.totalPower
                )
                profile = upgraded
            }
        }
    }

    @Test
    fun `respec refunds 100 percent invested shards and preserves effective shards`() {
        var profile = PlayerProfile(
            userId = "respec_tester",
            astralShards = 150.0,
            companions = mapOf("kaelen" to 15L)
        )
        profile = MasteryCatalog.applyUpgrade(profile, "cmd_vanguard")!!
        profile = MasteryCatalog.applyUpgrade(profile, "cmd_vanguard")!!
        profile = MasteryCatalog.applyUpgrade(profile, "cmd_battle_ward")!!

        val invested = MasteryCatalog.investedShards(profile.talents)
        assertEquals(12.0, invested, 0.001)
        assertEquals(138.0, profile.astralShards, 0.001)
        assertEquals(150.0, MasteryCatalog.effectiveShards(profile), 0.001)

        val respeced = MasteryCatalog.respec(profile)
        assertEquals(150.0, respeced.astralShards, 0.001)
        assertEquals(0.0, MasteryCatalog.investedShards(respeced.talents), 0.001)
        assertEquals(150.0, MasteryCatalog.effectiveShards(respeced), 0.001)
        assertTrue(respeced.talents.isEmpty())
    }

    @Test
    fun `prereq gates and capstone mutual exclusion are enforced`() {
        var profile = PlayerProfile(astralShards = 500.0)
        // Tier 2 locked before Tier 1 reaches Lv.2
        assertNull(MasteryCatalog.applyUpgrade(profile, "war_midas_crit"))
        profile = MasteryCatalog.applyUpgrade(profile, "war_fury")!!
        assertNull(MasteryCatalog.applyUpgrade(profile, "war_midas_crit"))
        profile = MasteryCatalog.applyUpgrade(profile, "war_fury")!!
        // Now Tier 2 unlocks
        profile = MasteryCatalog.applyUpgrade(profile, "war_midas_crit")!!
        assertNull(MasteryCatalog.applyUpgrade(profile, "war_cap_executioner"))
        profile = MasteryCatalog.applyUpgrade(profile, "war_midas_crit")!!
        // Now Capstone unlocks
        profile = MasteryCatalog.applyUpgrade(profile, "war_cap_executioner")!!
        assertEquals("war_cap_executioner", MasteryCatalog.activeCapstoneId(profile.talents))

        // Unlock Command branch up to Tier 2 Lv.2 — Capstone remains blocked due to mutual exclusion
        profile = MasteryCatalog.applyUpgrade(profile, "cmd_vanguard")!!
        profile = MasteryCatalog.applyUpgrade(profile, "cmd_vanguard")!!
        profile = MasteryCatalog.applyUpgrade(profile, "cmd_battle_ward")!!
        profile = MasteryCatalog.applyUpgrade(profile, "cmd_battle_ward")!!
        assertNull(MasteryCatalog.applyUpgrade(profile, "cmd_cap_archon"))

        // After 100% respec, player can switch to Archon capstone
        val respeced = MasteryCatalog.respec(profile)
        var switched = MasteryCatalog.applyUpgrade(respeced, "cmd_vanguard")!!
        switched = MasteryCatalog.applyUpgrade(switched, "cmd_vanguard")!!
        switched = MasteryCatalog.applyUpgrade(switched, "cmd_battle_ward")!!
        switched = MasteryCatalog.applyUpgrade(switched, "cmd_battle_ward")!!
        switched = MasteryCatalog.applyUpgrade(switched, "cmd_cap_archon")!!
        assertEquals("cmd_cap_archon", MasteryCatalog.activeCapstoneId(switched.talents))
    }

    @Test
    fun `lossless legacy talent migration preserves or increases total power`() {
        val equip = listOf(
            EquipmentItem(
                id = "e1",
                name = "Corazza",
                slot = EquipSlot.ARMOR.name,
                rarity = Rarity.LEGENDARY.name,
                atkBonus = 150.0,
                dpsMultiplierPct = 80.0,
                equipped = true
            )
        )
        val legacySaves = listOf(
            PlayerProfile(
                astralShards = 8.0,
                tapDamageLevel = 15L,
                companions = mapOf("kaelen" to 12L),
                talents = mapOf("astral_might" to 3L)
            ),
            PlayerProfile(
                astralShards = 40.0,
                stage = 65L,
                maxStage = 65L,
                tapDamageLevel = 45L,
                companions = mapOf("kaelen" to 30L, "lyra" to 15L),
                talents = mapOf(
                    "astral_might" to 6L,
                    "eternal_echo" to 5L,
                    "midas_gaze" to 4L,
                    "titan_slayer" to 3L
                )
            ),
            PlayerProfile(
                astralShards = 300.0,
                stage = 180L,
                maxStage = 180L,
                tapDamageLevel = 120L,
                companions = mapOf("kaelen" to 60L, "vorn" to 45L, "aurelius" to 25L),
                talents = mapOf(
                    "astral_might" to 10L,
                    "eternal_echo" to 10L,
                    "midas_gaze" to 8L,
                    "titan_slayer" to 8L
                )
            )
        )

        legacySaves.forEachIndexed { idx, oldProfile ->
            val oldStats = RpgGameCatalog.computeLegacyStatsForMigration(oldProfile, equip)
            val (migrated, changed) = MasteryCatalog.migrateLegacyTalents(oldProfile, equip)
            assertTrue("Expected migration change for save #$idx", changed)
            assertFalse("Legacy keys must be removed #$idx", MasteryCatalog.hasLegacyTalents(migrated.talents))
            assertTrue("firestore.rules talents map size limit <= 10", migrated.talents.size <= 10)
            val newStats = RpgGameCatalog.computeStats(migrated, equip)
            assertTrue(
                "Lossless migration violation #$idx: newPower=${newStats.totalPower} < oldPower=${oldStats.totalPower}",
                newStats.totalPower >= oldStats.totalPower
            )
        }
    }

    @Test
    fun `audit caps empower mechanics and declared forge probabilities stay consistent`() {
        val maxedProfile = PlayerProfile(
            tapDamageLevel = RpgGameCatalog.MAX_TAP_LEVEL,
            critChanceLevel = RpgGameCatalog.MAX_CRIT_LEVEL,
            goldBonusLevel = RpgGameCatalog.MAX_GOLD_LEVEL,
            companions = mapOf("kaelen" to RpgGameCatalog.MAX_COMPANION_LEVEL)
        )
        val tapPreview = RpgGameCatalog.previewTapUpgrade(maxedProfile, emptyList())
        assertEquals(tapPreview.powerBefore, tapPreview.powerAfter, 0.001)
        assertNull(tapPreview.nextMilestoneLevel)

        val item = EquipmentItem(
            id = "emp1",
            slot = EquipSlot.WEAPON.name,
            rarity = Rarity.RARE.name,
            upgradeLevel = RpgGameCatalog.MAX_EQUIPMENT_LEVEL - 1L,
            atkBonus = 100.0,
            dpsMultiplierPct = 20.0
        )
        val empowered = RpgGameCatalog.nextEmpoweredEquipment(item)
        assertEquals(RpgGameCatalog.MAX_EQUIPMENT_LEVEL, empowered.upgradeLevel)
        assertTrue(empowered.atkBonus > item.atkBonus)
        assertTrue(empowered.critBonusPct > item.critBonusPct)

        // Forge probabilities always sum to exactly 100%
        val configs = listOf(
            Triple(false, false, emptyMap<String, Long>()),
            Triple(false, true, mapOf("for_cap_astral_lord" to 1L)),
            Triple(true, false, emptyMap()),
            Triple(true, true, mapOf("for_cap_astral_lord" to 1L))
        )
        for ((mythic, event, talents) in configs) {
            val probs = RpgGameCatalog.forgeRarityProbabilities(mythic, event, talents)
            assertEquals("Odds must sum to 100%", 100, probs.values.sum())
        }

        // Herald Mastery boosts Daily All-Clear Gold & Gems
        val (baseGold, baseGems, _) = MissionEngine.dailyAllClearReward(50L, 2L)
        val (boostGold, boostGems, _) = MissionEngine.dailyAllClearReward(50L, 2L, rewardGoldMult = 1.5, rewardGemMult = 1.3)
        assertTrue(boostGold > baseGold)
        assertTrue(boostGems > baseGems)
    }
}
