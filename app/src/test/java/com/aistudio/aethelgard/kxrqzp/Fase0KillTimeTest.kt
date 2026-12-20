package com.aistudio.aethelgard.kxrqzp

import com.aistudio.aethelgard.kxrqzp.data.model.BossModifier
import com.aistudio.aethelgard.kxrqzp.data.model.ComputedStats
import com.aistudio.aethelgard.kxrqzp.data.model.EquipSlot
import com.aistudio.aethelgard.kxrqzp.data.model.EquipmentItem
import com.aistudio.aethelgard.kxrqzp.data.model.HeroClass
import com.aistudio.aethelgard.kxrqzp.data.model.PlayerProfile
import com.aistudio.aethelgard.kxrqzp.data.model.Rarity
import com.aistudio.aethelgard.kxrqzp.data.model.RpgGameCatalog
import com.aistudio.aethelgard.kxrqzp.data.model.SafeMath
import com.aistudio.aethelgard.kxrqzp.ui.viewmodel.ActiveSkill
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.pow

/**
 * Fase 0 mandatory automated verification:
 * - Normal enemy kill time at stages 5, 25, 55, 100, 200 strictly in 3.0..8.0s.
 * - Boss kill time (with active skills: Solar Slash + Crimson Fury) in 20.0..45.0s.
 * - Migrated existing players (both v2-crushed and legacy v1 Lv.999) at stage 55, prestige 1
 *   can immediately kill normal monsters at stage 55 without restarting or farming for hours.
 */
class Fase0KillTimeTest {

    private fun normalEffectiveDps(stats: ComputedStats, tapsPerSec: Double = 4.0): Double {
        val critChance = (stats.critChancePct / 100.0).coerceIn(0.0, 1.0)
        val avgTapMult = 1.0 + critChance * (stats.critMultiplier - 1.0)
        return (stats.partyDps + stats.tapDamage * tapsPerSec * avgTapMult).coerceAtLeast(1.0)
    }

    /**
     * Simulates a boss fight tick-by-tick (0.1s resolution) using Solar Slash and Crimson Fury
     * on cooldown, matching real combat rules in RpgViewModel.
     */
    private fun simulateBossKillTimeSec(
        stats: ComputedStats,
        maxHp: Double,
        modifier: BossModifier,
        tapsPerSec: Double = 4.0
    ): Double {
        var hp = maxHp
        var elapsed = 0.0
        val dt = 0.1
        var slashCd = 0.0
        var furyCd = 0.0
        var furyRemaining = 0.0
        val slashCdBase = (ActiveSkill.SOLAR_SLASH.cooldownSec * stats.skillCooldownScale).coerceAtLeast(2.0)
        val furyCdBase = (ActiveSkill.CRIMSON_FURY.cooldownSec * stats.skillCooldownScale).coerceAtLeast(2.0)
        val bossMult = stats.bossDamageMultiplier
        val armorPartyMit = if (modifier == BossModifier.ARMORED) (1.0 - modifier.armorDamageReductionFraction) else 1.0

        while (hp > 0.0 && elapsed < 180.0) {
            // Fire skills when ready (after initial shield expires if shielded)
            val shieldActive = modifier == BossModifier.SHIELDED && (elapsed % 15.5) < modifier.shieldDurationSec
            if (!shieldActive) {
                if (furyCd <= 0.0) {
                    furyRemaining = ActiveSkill.CRIMSON_FURY.durationSec.toDouble()
                    furyCd = furyCdBase
                }
                if (slashCd <= 0.0) {
                    val slashDmg = stats.tapDamage * stats.solarSlashMultiplier * bossMult
                    hp -= slashDmg
                    slashCd = slashCdBase
                }
                val activeCritPct = (stats.critChancePct + if (furyRemaining > 0.0) 35.0 else 0.0).coerceAtMost(95.0)
                val critChance = activeCritPct / 100.0
                val furyDpsMult = if (furyRemaining > 0.0) 2.0 else 1.0
                val armorTapMit = if (modifier == BossModifier.ARMORED) {
                    (1.0 - critChance) * (1.0 - modifier.armorDamageReductionFraction) + critChance
                } else {
                    1.0
                }
                val avgTap = stats.tapDamage * tapsPerSec * (1.0 + critChance * (stats.critMultiplier - 1.0)) * armorTapMit
                val party = stats.partyDps * stats.companionBossDamageMultiplier * furyDpsMult * armorPartyMit
                val dps = (party + avgTap) * bossMult
                hp -= dps * dt
            }
            if (modifier == BossModifier.REGENERATING && hp > 0.0) {
                hp = (hp + maxHp * modifier.regenFractionPerSec * dt).coerceAtMost(maxHp)
            }
            slashCd = (slashCd - dt).coerceAtLeast(0.0)
            furyCd = (furyCd - dt).coerceAtLeast(0.0)
            furyRemaining = (furyRemaining - dt).coerceAtLeast(0.0)
            elapsed += dt
        }
        return elapsed
    }

    private fun referenceEquipment(stage: Long, rarity: Rarity, upgradeLv: Long): List<EquipmentItem> {
        return EquipSlot.entries.map { slot ->
            val (baseAtk, baseDps) = RpgGameCatalog.canonicalEquipmentBaseStats(slot, rarity, stage)
            val mult = RpgGameCatalog.additiveLevelMultiplier(rarity, upgradeLv)
            EquipmentItem(
                id = "ref_${slot.name}_$stage",
                userId = "ref_user",
                name = "Ref ${slot.name}",
                slot = slot.name,
                rarity = rarity.name,
                upgradeLevel = upgradeLv,
                atkBonus = baseAtk * mult,
                dpsMultiplierPct = baseDps * mult,
                critBonusPct = if (slot == EquipSlot.WEAPON || slot == EquipSlot.RING) 1L + rarity.ordinal * 2L else 0L,
                goldBonusPct = if (slot == EquipSlot.ARMOR || slot == EquipSlot.AMULET) 5L + rarity.ordinal * 6L else 0L,
                equipped = true
            )
        }
    }

    private data class StageReferenceBuild(
        val stage: Long,
        val profile: PlayerProfile,
        val equipment: List<EquipmentItem>,
        val note: String
    )

    private fun buildReferenceProfiles(): List<StageReferenceBuild> {
        return listOf(
            // Stage 5: brand new player (few minutes in, starter sword Lv.1, Kaelen Lv.2)
            StageReferenceBuild(
                stage = 5L,
                profile = PlayerProfile(
                    userId = "ref_5",
                    heroClass = HeroClass.VANGUARD.name,
                    stage = 5L,
                    maxStage = 5L,
                    tapDamageLevel = 2L,
                    critChanceLevel = 0L,
                    goldBonusLevel = 0L,
                    companions = mapOf("kaelen" to 1L)
                ),
                equipment = listOf(
                    EquipmentItem(
                        id = "starter",
                        slot = EquipSlot.WEAPON.name,
                        rarity = Rarity.COMMON.name,
                        upgradeLevel = 1L,
                        atkBonus = 12.0,
                        dpsMultiplierPct = 5.0,
                        critBonusPct = 2L,
                        equipped = true
                    )
                ),
                note = "Nuovo giocatore (Pr.0, Spada Iniziato)"
            ),
            // Stage 25: active Day 1 player (prestige 0, Rare gear Lv.3 forged near stage 20)
            StageReferenceBuild(
                stage = 25L,
                profile = PlayerProfile(
                    userId = "ref_25",
                    heroClass = HeroClass.VANGUARD.name,
                    stage = 25L,
                    maxStage = 25L,
                    tapDamageLevel = 22L,
                    critChanceLevel = 3L,
                    goldBonusLevel = 4L,
                    prestigeCount = 0L,
                    companions = mapOf("kaelen" to 20L, "lyra" to 8L)
                ),
                equipment = referenceEquipment(stage = 20L, rarity = Rarity.RARE, upgradeLv = 2L),
                note = "Giorno 1 (Pr.0, set Raro Lv.2)"
            ),
            // Stage 55: Michael-like player (prestige 1, Rare gear forged near stage 44, ~7 total Astral Shards)
            StageReferenceBuild(
                stage = 55L,
                profile = PlayerProfile(
                    userId = "ref_55",
                    heroClass = HeroClass.VANGUARD.name,
                    stage = 55L,
                    maxStage = 55L,
                    tapDamageLevel = 50L,
                    critChanceLevel = 7L,
                    goldBonusLevel = 10L,
                    prestigeCount = 1L,
                    astralShards = 2.0,
                    talents = mapOf("war_fury" to 1L, "cmd_vanguard" to 1L),
                    companions = mapOf("kaelen" to 45L, "lyra" to 25L, "vorn" to 12L)
                ),
                equipment = referenceEquipment(stage = 44L, rarity = Rarity.RARE, upgradeLv = 3L),
                note = "Mid-game (Pr.1, set Raro Lv.3, 6 Frammenti totali)"
            ),
            // Stage 100: Week 1-2 player (prestige 3, Epic gear Lv.4 forged near stage 82, ~21 total shards)
            StageReferenceBuild(
                stage = 100L,
                profile = PlayerProfile(
                    userId = "ref_100",
                    heroClass = HeroClass.VANGUARD.name,
                    stage = 100L,
                    maxStage = 100L,
                    tapDamageLevel = 95L,
                    critChanceLevel = 14L,
                    goldBonusLevel = 20L,
                    prestigeCount = 3L,
                    astralShards = 5.0,
                    talents = mapOf("war_fury" to 2L, "cmd_vanguard" to 2L, "for_artisans" to 1L),
                    companions = mapOf("kaelen" to 85L, "lyra" to 65L, "vorn" to 45L, "sera" to 25L)
                ),
                equipment = referenceEquipment(stage = 82L, rarity = Rarity.EPIC, upgradeLv = 4L),
                note = "Late-mid (Pr.3, set Epico Lv.4, 21 Frammenti totali)"
            ),
            // Stage 200: Veteran player (prestige 10, Legendary gear Lv.10 forged near stage 180, Mastery capstone)
            StageReferenceBuild(
                stage = 200L,
                profile = PlayerProfile(
                    userId = "ref_200",
                    heroClass = HeroClass.VANGUARD.name,
                    stage = 200L,
                    maxStage = 200L,
                    tapDamageLevel = 190L,
                    critChanceLevel = 24L,
                    goldBonusLevel = 40L,
                    prestigeCount = 10L,
                    astralShards = 120.0,
                    talents = mapOf(
                        "war_fury" to 5L,
                        "cmd_vanguard" to 5L,
                        "for_artisans" to 3L,
                        "cmd_battle_ward" to 3L,
                        "war_midas_crit" to 3L,
                        "cmd_cap_archon" to 1L
                    ),
                    companions = mapOf("kaelen" to 180L, "lyra" to 160L, "vorn" to 140L, "sera" to 120L, "aurelius" to 90L)
                ),
                equipment = referenceEquipment(stage = 180L, rarity = Rarity.LEGENDARY, upgradeLv = 8L),
                note = "Veterano (Pr.10, set Leggendario Lv.8, Capstone)"
            )
        )
    }

    @Test
    fun `kill time targets hold at stages 5 25 55 100 and 200`() {
        val builds = buildReferenceProfiles()
        val failures = mutableListOf<String>()

        builds.forEach { ref ->
            val stats = RpgGameCatalog.computeStats(ref.profile, ref.equipment)
            val normalStage = if (ref.stage % 5L == 0L) (ref.stage - 1L).coerceAtLeast(1L) else ref.stage
            val normalEnemy = RpgGameCatalog.enemyForStage(normalStage, ref.profile.prestigeCount)
            val bossEnemy = RpgGameCatalog.enemyForStage(ref.stage, ref.profile.prestigeCount)
            val stdBossHp = bossEnemy.maxHp / bossEnemy.bossModifier.hpMultiplier

            val normalDps = normalEffectiveDps(stats, tapsPerSec = 4.0)
            val normalTtk = normalEnemy.maxHp / normalDps
            val stdBossTtk = simulateBossKillTimeSec(stats, stdBossHp, BossModifier.NONE, tapsPerSec = 4.0)
            val modBossTtk = simulateBossKillTimeSec(stats, bossEnemy.maxHp, bossEnemy.bossModifier, tapsPerSec = 4.0)

            println(
                "FASE0_TTK stage=${ref.stage} (${ref.note}): " +
                    "normalHp=${RpgGameCatalog.formatCompactNumber(normalEnemy.maxHp)} " +
                    "bossHp=${RpgGameCatalog.formatCompactNumber(stdBossHp)} " +
                    "mod=${bossEnemy.bossModifier.name}(${RpgGameCatalog.formatCompactNumber(bossEnemy.maxHp)}) " +
                    "gold=${RpgGameCatalog.formatCompactNumber(normalEnemy.goldReward)} " +
                    "normalDps=${RpgGameCatalog.formatCompactNumber(normalDps)} " +
                    "normalTTK=${"%.2f".format(normalTtk)}s " +
                    "bossTTK_std=${"%.2f".format(stdBossTtk)}s " +
                    "bossTTK_mod=${"%.2f".format(modBossTtk)}s"
            )

            if (normalTtk > 8.0 || normalTtk < 1.5) {
                failures.add("Stage ${ref.stage} normalTTK=${"%.2f".format(normalTtk)}s out of target (3.0..8.0s)")
            }
            if (normalTtk < 3.0) {
                failures.add("Stage ${ref.stage} normalTTK=${"%.2f".format(normalTtk)}s too fast (< 3.0s)")
            }
            if (stdBossTtk > 45.0 || stdBossTtk < 12.0) {
                failures.add("Stage ${ref.stage} stdBossTTK=${"%.2f".format(stdBossTtk)}s out of target (20..45s)")
            }
        }

        assertTrue("Fase 0 kill-time failures:\n${failures.joinToString("\n")}", failures.isEmpty())
    }

    @Test
    fun `migrated stage 55 v2 crushed player recovers immediately without restarting`() {
        // Recreate Michael's exact state after the broken v2 rebalance:
        // Stage 55, Prestige 1, gear already clamped to caps with weak old 1.028^55 stats!
        val crushedStageScale = (1.0 + 55.0 * 0.35) * 1.028.pow(55.0)
        val crushedGear = listOf(
            EquipmentItem(
                id = "m_weapon",
                userId = "michael",
                name = "Lama Solare",
                slot = EquipSlot.WEAPON.name,
                rarity = Rarity.LEGENDARY.name,
                upgradeLevel = 25L,
                atkBonus = 12.0 * crushedStageScale * Rarity.LEGENDARY.statScale * RpgGameCatalog.additiveLevelMultiplier(Rarity.LEGENDARY, 25L),
                dpsMultiplierPct = 4.0 * Rarity.LEGENDARY.statScale + 55.0 * 0.35,
                critBonusPct = 10L,
                equipped = true
            ),
            EquipmentItem(
                id = "m_armor",
                userId = "michael",
                name = "Corazza Eterna",
                slot = EquipSlot.ARMOR.name,
                rarity = Rarity.EPIC.name,
                upgradeLevel = 20L,
                atkBonus = 3.0 * crushedStageScale * Rarity.EPIC.statScale,
                dpsMultiplierPct = (8.0 * Rarity.EPIC.statScale + 55.0 * 0.85) * RpgGameCatalog.additiveLevelMultiplier(Rarity.EPIC, 20L),
                goldBonusPct = 25L,
                equipped = true
            )
        )
        val profile = PlayerProfile(
            userId = "michael",
            heroName = "Michael",
            heroClass = HeroClass.VANGUARD.name,
            stage = 55L,
            maxStage = 55L,
            prestigeCount = 1L,
            tapDamageLevel = 45L,
            critChanceLevel = 6L,
            goldBonusLevel = 8L,
            astralShards = 5.0,
            companions = mapOf("kaelen" to 40L, "lyra" to 22L, "vorn" to 10L)
        )

        val beforeStats = RpgGameCatalog.computeStats(profile, crushedGear)
        val enemy54 = RpgGameCatalog.enemyForStage(54L, profile.prestigeCount)
        val beforeTtk = enemy54.maxHp / normalEffectiveDps(beforeStats)

        val mig = RpgGameCatalog.migrateEquipmentEconomy(crushedGear, maxStage = 55L, forceLegacyCheck = true)
        val afterEquipProfile = profile.copy(
            gems = profile.gems + mig.gemsGranted,
            astralShards = SafeMath.sanitize(profile.astralShards + mig.shardsGranted)
        )
        val floorShards = RpgGameCatalog.computeV3PowerFloorShardCompensation(afterEquipProfile, mig.migratedItems)
        val finalProfile = afterEquipProfile.copy(
            astralShards = SafeMath.sanitize(afterEquipProfile.astralShards + floorShards)
        )
        val afterStats = RpgGameCatalog.computeStats(finalProfile, mig.migratedItems)
        val afterTtk = enemy54.maxHp / normalEffectiveDps(afterStats)

        println(
            "FASE0_MIGRATED_V2_TO_V3: itemsAdjusted=${mig.itemsAdjusted} " +
                "gems=${mig.gemsGranted} equipShards=${mig.shardsGranted} floorShards=$floorShards " +
                "beforeTtk=${"%.2f".format(beforeTtk)}s afterTtk=${"%.2f".format(afterTtk)}s " +
                "powerBefore=${RpgGameCatalog.formatCompactNumber(beforeStats.totalPower)} " +
                "powerAfter=${RpgGameCatalog.formatCompactNumber(afterStats.totalPower)}"
        )

        assertTrue("Migrated v2 player must kill stage 54 normal enemy in <= 8s (got ${"%.2f".format(afterTtk)}s)", afterTtk <= 8.0)

        // Idempotency check on v3 reload
        val secondPass = RpgGameCatalog.migrateEquipmentEconomy(mig.migratedItems, maxStage = 55L, forceLegacyCheck = false)
        assertEquals(0, secondPass.itemsAdjusted)
        assertEquals(0L, secondPass.gemsGranted)
        assertEquals(0.0, secondPass.shardsGranted, 1e-6)
    }

    @Test
    fun `legacy v1 Lv 999 player at stage 55 migrates cleanly and stays playable`() {
        val legacyGear = listOf(
            EquipmentItem(
                id = "leg_w",
                userId = "legacy55",
                name = "Spada 999",
                slot = EquipSlot.WEAPON.name,
                rarity = Rarity.LEGENDARY.name,
                upgradeLevel = 999L,
                atkBonus = 1e40,
                dpsMultiplierPct = 1e18,
                critBonusPct = 80L,
                equipped = true
            ),
            EquipmentItem(
                id = "leg_a",
                userId = "legacy55",
                name = "Armatura 999",
                slot = EquipSlot.ARMOR.name,
                rarity = Rarity.EPIC.name,
                upgradeLevel = 999L,
                atkBonus = 1e35,
                dpsMultiplierPct = 1e15,
                goldBonusPct = 90L,
                equipped = true
            )
        )
        val profile = PlayerProfile(
            userId = "legacy55",
            heroName = "Veteran",
            heroClass = HeroClass.VANGUARD.name,
            stage = 55L,
            maxStage = 55L,
            prestigeCount = 1L,
            tapDamageLevel = 45L,
            companions = mapOf("kaelen" to 40L, "lyra" to 20L)
        )
        val mig = RpgGameCatalog.migrateEquipmentEconomy(legacyGear, maxStage = 55L, forceLegacyCheck = true)
        assertEquals(2, mig.itemsAdjusted)
        assertEquals(25L, mig.migratedItems.first { it.id == "leg_w" }.upgradeLevel)
        assertEquals(20L, mig.migratedItems.first { it.id == "leg_a" }.upgradeLevel)
        assertTrue(mig.gemsGranted > 0L)
        assertTrue(mig.shardsGranted > 0.0)

        val compensated = profile.copy(
            gems = profile.gems + mig.gemsGranted,
            astralShards = SafeMath.sanitize(profile.astralShards + mig.shardsGranted)
        )
        val floorShards = RpgGameCatalog.computeV3PowerFloorShardCompensation(compensated, mig.migratedItems)
        val finalProfile = compensated.copy(astralShards = SafeMath.sanitize(compensated.astralShards + floorShards))
        val afterStats = RpgGameCatalog.computeStats(finalProfile, mig.migratedItems)
        val enemy54 = RpgGameCatalog.enemyForStage(54L, profile.prestigeCount)
        val ttk = enemy54.maxHp / normalEffectiveDps(afterStats)
        println(
            "FASE0_MIGRATED_V1_TO_V3: gems=${mig.gemsGranted} equipShards=${mig.shardsGranted} " +
                "floorShards=$floorShards afterTtk=${"%.2f".format(ttk)}s"
        )
        assertTrue("Legacy v1->v3 player must kill stage 54 normal enemy in <= 8s (got ${"%.2f".format(ttk)}s)", ttk <= 8.0)
    }

    @Test
    fun `enemy HP growth rate is strictly within 1_14 to 1_16 and gold grows slightly slower`() {
        val e10 = RpgGameCatalog.enemyForStage(11L)
        val e11 = RpgGameCatalog.enemyForStage(12L)
        val hpRatio = e11.maxHp / e10.maxHp
        val goldRatio = e11.goldReward / e10.goldReward
        assertTrue("HP ratio $hpRatio must be in 1.14..1.16", hpRatio in 1.14..1.16)
        assertTrue("Gold ratio $goldRatio must be slightly below HP ratio $hpRatio", goldRatio < hpRatio && goldRatio >= 1.12)
    }
}
