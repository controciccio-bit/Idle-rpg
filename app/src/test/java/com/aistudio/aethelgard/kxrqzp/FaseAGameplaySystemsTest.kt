package com.aistudio.aethelgard.kxrqzp

import com.aistudio.aethelgard.kxrqzp.data.local.LocalSaveSnapshot
import com.aistudio.aethelgard.kxrqzp.data.local.LocalSaveStore
import com.aistudio.aethelgard.kxrqzp.data.model.BlessingCatalog
import com.aistudio.aethelgard.kxrqzp.data.model.BossModifier
import com.aistudio.aethelgard.kxrqzp.data.model.BossPhase
import com.aistudio.aethelgard.kxrqzp.data.model.CompanionRow
import com.aistudio.aethelgard.kxrqzp.data.model.EnemyBehavior
import com.aistudio.aethelgard.kxrqzp.data.model.EquipSlot
import com.aistudio.aethelgard.kxrqzp.data.model.EquipmentItem
import com.aistudio.aethelgard.kxrqzp.data.model.FormationCatalog
import com.aistudio.aethelgard.kxrqzp.data.model.GearSet
import com.aistudio.aethelgard.kxrqzp.data.model.GearSetCatalog
import com.aistudio.aethelgard.kxrqzp.data.model.ItemAffix
import com.aistudio.aethelgard.kxrqzp.data.model.PlayerProfile
import com.aistudio.aethelgard.kxrqzp.data.model.Rarity
import com.aistudio.aethelgard.kxrqzp.data.model.RpgGameCatalog
import com.aistudio.aethelgard.kxrqzp.data.model.SkillLoadoutRules
import com.aistudio.aethelgard.kxrqzp.ui.viewmodel.ActiveSkill
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.random.Random

@RunWith(RobolectricTestRunner::class)
class FaseAGameplaySystemsTest {

    @Test
    fun activeSkills_unlocksAndThreeSlotLoadoutRules() {
        assertEquals(7, ActiveSkill.entries.size)
        // Legacy 3 skills always unlocked from stage 1
        assertTrue(SkillLoadoutRules.isUnlocked("SOLAR_SLASH", maxStage = 1L, prestigeCount = 0L))
        assertTrue(SkillLoadoutRules.isUnlocked("CRIMSON_FURY", maxStage = 1L, prestigeCount = 0L))
        assertTrue(SkillLoadoutRules.isUnlocked("GOLD_RAIN", maxStage = 1L, prestigeCount = 0L))

        // Progressive unlocks
        assertFalse(SkillLoadoutRules.isUnlocked("AEGIS_WARD", maxStage = 9L, prestigeCount = 0L))
        assertTrue(SkillLoadoutRules.isUnlocked("AEGIS_WARD", maxStage = 10L, prestigeCount = 0L))
        assertTrue(SkillLoadoutRules.isUnlocked("RALLY_HYMN", maxStage = 20L, prestigeCount = 0L))
        assertTrue(SkillLoadoutRules.isUnlocked("SOUL_EXECUTE", maxStage = 35L, prestigeCount = 0L))
        assertTrue(SkillLoadoutRules.isUnlocked("CHRONO_FROST", maxStage = 50L, prestigeCount = 0L))

        // Prestige 1 unlocks all skills
        assertTrue(SkillLoadoutRules.isUnlocked("CHRONO_FROST", maxStage = 1L, prestigeCount = 1L))

        // Equipping enforces 3 unique slots & swaps if already equipped
        val swapped = SkillLoadoutRules.equipInSlot(
            current = listOf("SOLAR_SLASH", "CRIMSON_FURY", "GOLD_RAIN"),
            slotIndex = 0,
            skillId = "GOLD_RAIN",
            maxStage = 50L,
            prestigeCount = 0L
        )
        assertEquals(listOf("GOLD_RAIN", "CRIMSON_FURY", "SOLAR_SLASH"), swapped)
        assertEquals(3, swapped.distinct().size)

        // Cannot equip locked skill
        val lockedAttempt = SkillLoadoutRules.equipInSlot(
            current = listOf("SOLAR_SLASH", "CRIMSON_FURY", "GOLD_RAIN"),
            slotIndex = 2,
            skillId = "CHRONO_FROST",
            maxStage = 5L,
            prestigeCount = 0L
        )
        assertEquals(listOf("SOLAR_SLASH", "CRIMSON_FURY", "GOLD_RAIN"), lockedAttempt)

        // Execute multiplier spikes below 35% HP in both PvE and PvP
        assertEquals(14.0, SkillLoadoutRules.executeMultiplier(0.50, isPvp = false), 0.001)
        assertEquals(28.0, SkillLoadoutRules.executeMultiplier(0.30, isPvp = false), 0.001)
        assertEquals(10.0, SkillLoadoutRules.executeMultiplier(0.60, isPvp = true), 0.001)
        assertEquals(20.0, SkillLoadoutRules.executeMultiplier(0.20, isPvp = true), 0.001)
    }

    @Test
    fun enemyBehaviorsAndBossPhases_coverAllStates() {
        val observed = (1L..12L).map { stage ->
            EnemyBehavior.forEncounter(stage, isBoss = false, bossModifier = BossModifier.NONE)
        }.toSet()
        assertEquals(EnemyBehavior.entries.toSet(), observed)

        assertEquals(BossPhase.PHASE_1, BossPhase.forHpFraction(1.0))
        assertEquals(BossPhase.PHASE_1, BossPhase.forHpFraction(0.66))
        assertEquals(BossPhase.PHASE_2, BossPhase.forHpFraction(0.65))
        assertEquals(BossPhase.PHASE_2, BossPhase.forHpFraction(0.31))
        assertEquals(BossPhase.PHASE_3, BossPhase.forHpFraction(0.30))
        assertEquals(BossPhase.PHASE_3, BossPhase.forHpFraction(0.05))
        assertTrue(BossPhase.PHASE_3.critDamageTakenMultiplier > BossPhase.PHASE_1.critDamageTakenMultiplier)
    }

    @Test
    fun gearSetsAndDeclaredAffixProbabilities_areBoundedAndAccurate() {
        assertEquals(4, GearSet.entries.size)
        assertEquals(100, ItemAffix.entries.sumOf { it.weightPct })

        val rng = Random(42L)
        val rolls = 2000

        // Common & Rare never roll affixes
        repeat(400) {
            val (_, cAffix, cVal) = GearSetCatalog.rollSetAndAffix(Rarity.COMMON, rng)
            assertEquals("", cAffix)
            assertEquals(0.0, cVal, 0.0)
            val (_, rAffix, _) = GearSetCatalog.rollSetAndAffix(Rarity.RARE, rng)
            assertEquals("", rAffix)
        }

        // Epic rolls ~45% affixes, Legendary rolls 100% affixes
        var epicAffixCount = 0
        repeat(rolls) {
            val (_, affix, _) = GearSetCatalog.rollSetAndAffix(Rarity.EPIC, rng)
            if (affix.isNotEmpty()) epicAffixCount++
        }
        val epicPct = epicAffixCount * 100.0 / rolls
        assertTrue("Expected Epic affix rate near 45%, got $epicPct%", epicPct in 38.0..52.0)

        var legAffixCount = 0
        repeat(400) {
            val (_, affix, value) = GearSetCatalog.rollSetAndAffix(Rarity.LEGENDARY, rng)
            if (affix.isNotEmpty()) {
                legAffixCount++
                assertTrue(value > 0.0 && value <= 30.0)
            }
        }
        assertEquals(400, legAffixCount)

        // 2pc & 4pc set bonus activation
        val solarSetItems = EquipSlot.entries.mapIndexed { idx, slot ->
            EquipmentItem(
                id = "item_$idx",
                slot = slot.name,
                rarity = Rarity.EPIC.name,
                equipped = true,
                setId = GearSet.SOLAR_VANGUARD.name
            )
        }
        val twoPc = GearSetCatalog.computeBonuses(solarSetItems.take(2))
        assertEquals(0.12, twoPc.tapBonusFraction, 0.001)
        assertEquals(0.0, twoPc.bossDamageBonusFraction, 0.001)

        val fourPc = GearSetCatalog.computeBonuses(solarSetItems)
        assertEquals(0.12, fourPc.tapBonusFraction, 0.001)
        assertEquals(0.20, fourPc.bossDamageBonusFraction, 0.001)
    }

    @Test
    fun ascensionBlessings_twelveCatalogDraftAndCappedRanks() {
        assertEquals(12, BlessingCatalog.all.size)
        val draft = BlessingCatalog.rollDraftOptions(emptyMap(), seed = 1234L)
        assertEquals(3, draft.size)
        assertEquals(3, draft.distinct().size)

        // Maxed blessings never appear in draft
        val almostAllMax = BlessingCatalog.all.drop(2).associate { it.id to it.maxRank }
        val filteredDraft = BlessingCatalog.rollDraftOptions(almostAllMax, seed = 99L)
        assertEquals(2, filteredDraft.size)
        assertTrue(filteredDraft.all { (almostAllMax[it] ?: 0L) < 3L })

        // Ranks are clamped to maxRank = 3
        val overCapped = mapOf("sunforged_edge" to 99L, "aegis_grace" to 10L)
        val bonuses = BlessingCatalog.computeBonuses(overCapped)
        assertEquals(0.24, bonuses.tapBonusFraction, 0.001)
        assertEquals(4.5f, bonuses.extraBossTimerSec, 0.001f)
    }

    @Test
    fun companionFormation_rowBonusesAndPairSynergies() {
        val companions = mapOf("kaelen" to 10L, "vorn" to 5L, "lyra" to 8L, "sera" to 4L)
        val formation = mapOf(
            "kaelen" to CompanionRow.FRONT.name,
            "vorn" to CompanionRow.FRONT.name,
            "lyra" to CompanionRow.BACK.name,
            "sera" to CompanionRow.BACK.name
        )
        val fb = FormationCatalog.computeBonuses(companions, formation)
        assertEquals(2, fb.frontCount)
        assertEquals(2, fb.backCount)
        // Expected active pairs: kaelen+vorn, sera+kaelen, lyra+sera = 3
        assertEquals(3, fb.activeSynergies.size)
        assertTrue(fb.bossDamageBonusFraction >= 0.16) // 2*0.04 + 0.08
        assertTrue(fb.goldBonusFraction >= 0.12) // 2*0.06
        assertTrue(fb.critChanceBonusPct >= 3.0) // sera+kaelen
        assertTrue(fb.cooldownReductionFraction >= 0.11) // 2*0.03 + 0.05
    }

    @Test
    fun localSaveStore_v3LegacyJsonLoadsCleanlyWithFaseADefaults() {
        val legacyJson = """
            {
              "schemaVersion": 3,
              "economyVersion": 3,
              "profile": {
                "userId": "legacy_user",
                "heroName": "Aldric",
                "heroClass": "VANGUARD",
                "level": 10,
                "stage": 25,
                "maxStage": 25,
                "gold": 50000.0,
                "gems": 120,
                "astralShards": 5.0,
                "prestigeCount": 1,
                "tapDamageLevel": 15,
                "critChanceLevel": 4,
                "goldBonusLevel": 5,
                "companions": {"kaelen": 12, "lyra": 4},
                "talents": {},
                "claimedQuestIds": []
              },
              "equipment": [
                {
                  "id": "eq1",
                  "userId": "legacy_user",
                  "name": "Spada Vecchia",
                  "slot": "WEAPON",
                  "rarity": "RARE",
                  "upgradeLevel": 5,
                  "atkBonus": 120.0,
                  "dpsMultiplierPct": 30.0,
                  "critBonusPct": 3,
                  "goldBonusPct": 0,
                  "equipped": true
                }
              ]
            }
        """.trimIndent()

        val loaded = LocalSaveStore.fromJsonString(legacyJson, fallbackUserId = "legacy_user")
        assertTrue(loaded != null)
        val snap = loaded!!
        assertEquals(SkillLoadoutRules.DEFAULT_SKILL_IDS, snap.profile.equippedSkills)
        assertTrue(snap.profile.blessingRanks.isEmpty())
        assertTrue(snap.profile.companionFormation.isEmpty())
        assertEquals("", snap.equipment.first().setId)
        assertEquals("", snap.equipment.first().affixId)

        // Round-trip v4 serialization preserves all Fase A fields
        val enrichedProfile = snap.profile.copy(
            equippedSkills = listOf("SOUL_EXECUTE", "AEGIS_WARD", "CHRONO_FROST"),
            companionFormation = mapOf("kaelen" to "FRONT", "lyra" to "BACK"),
            blessingRanks = mapOf("sunforged_edge" to 2L),
            pendingBlessingDraft = listOf("titan_breaker", "chrono_pulse", "aegis_grace")
        )
        val enrichedItem = snap.equipment.first().copy(
            setId = GearSet.SOLAR_VANGUARD.name,
            affixId = ItemAffix.BOSS_SLAYER.name,
            affixValue = 11.5
        )
        val v4Json = LocalSaveStore.toJsonString(LocalSaveSnapshot(profile = enrichedProfile, equipment = listOf(enrichedItem)))
        val reloaded = LocalSaveStore.fromJsonString(v4Json)!!
        assertEquals(listOf("SOUL_EXECUTE", "AEGIS_WARD", "CHRONO_FROST"), reloaded.profile.equippedSkills)
        assertEquals("FRONT", reloaded.profile.companionFormation["kaelen"])
        assertEquals(2L, reloaded.profile.blessingRanks["sunforged_edge"])
        assertEquals(3, reloaded.profile.pendingBlessingDraft.size)
        assertEquals(GearSet.SOLAR_VANGUARD.name, reloaded.equipment.first().setId)
        assertEquals(ItemAffix.BOSS_SLAYER.name, reloaded.equipment.first().affixId)
        assertEquals(11.5, reloaded.equipment.first().affixValue, 0.001)
    }

    @Test
    fun computeStats_integratesFaseABonusesWithoutExplosion() {
        val baseProfile = PlayerProfile(
            userId = "test",
            stage = 40L,
            maxStage = 40L,
            companions = mapOf("kaelen" to 15L, "vorn" to 10L)
        )
        val baseStats = RpgGameCatalog.computeStats(baseProfile, emptyList())
        val boostedProfile = baseProfile.copy(
            blessingRanks = mapOf("sunforged_edge" to 2L, "titan_breaker" to 2L, "chrono_pulse" to 2L),
            companionFormation = mapOf("kaelen" to "FRONT", "vorn" to "FRONT")
        )
        val boostedEquip = listOf(
            EquipmentItem("e1", slot = "WEAPON", rarity = "EPIC", equipped = true, atkBonus = 100.0, setId = GearSet.SOLAR_VANGUARD.name, affixId = ItemAffix.BOSS_SLAYER.name, affixValue = 10.0),
            EquipmentItem("e2", slot = "ARMOR", rarity = "EPIC", equipped = true, dpsMultiplierPct = 20.0, setId = GearSet.SOLAR_VANGUARD.name)
        )
        val baseWithSameEquip = RpgGameCatalog.computeStats(baseProfile, boostedEquip.map { it.copy(setId = "", affixId = "", affixValue = 0.0) })
        val boostedStats = RpgGameCatalog.computeStats(boostedProfile, boostedEquip)

        assertTrue(boostedStats.tapDamage > baseWithSameEquip.tapDamage)
        assertTrue(boostedStats.bossDamageMultiplier > baseWithSameEquip.bossDamageMultiplier)
        assertTrue(boostedStats.skillCooldownScale < baseStats.skillCooldownScale)
        // Strictly bounded — no runaway exponential growth
        assertTrue(boostedStats.tapDamage < baseWithSameEquip.tapDamage * 2.0)
        assertTrue(boostedStats.bossDamageMultiplier < 2.2)
    }
}
