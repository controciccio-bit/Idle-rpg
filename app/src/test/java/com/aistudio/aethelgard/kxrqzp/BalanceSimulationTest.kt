package com.aistudio.aethelgard.kxrqzp

import com.aistudio.aethelgard.kxrqzp.data.model.BossModifier
import com.aistudio.aethelgard.kxrqzp.data.model.EquipSlot
import com.aistudio.aethelgard.kxrqzp.data.model.EquipmentItem
import com.aistudio.aethelgard.kxrqzp.data.model.HeroClass
import com.aistudio.aethelgard.kxrqzp.data.model.MasteryCatalog
import com.aistudio.aethelgard.kxrqzp.data.model.PlayerProfile
import com.aistudio.aethelgard.kxrqzp.data.model.Rarity
import com.aistudio.aethelgard.kxrqzp.data.model.RpgGameCatalog
import com.aistudio.aethelgard.kxrqzp.data.model.SafeMath
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.floor
import kotlin.random.Random

/**
 * Full 5-horizon economy rebalance simulation:
 * 30m (new player), 1d, 7d, 30d (with & without Mastery), 90d (active & idle).
 * Simulates equipment rarity caps (10/15/20/25), additive upgrades, dynamic Gem empowers,
 * and active Boss Modifiers (ARMORED, FRENZIED, REGENERATING, SHIELDED).
 */
class BalanceSimulationTest {

    private data class SimSummary(
        val label: String,
        val maxStage: Long,
        val finalGold: Double,
        val prestiges: Long,
        val firstBossMin: Int,
        val firstPrestigeMin: Int,
        val firstLegendaryMaxDay: Int,
        val maxEquipmentLevel: Long,
        val maxLegendaryLevel: Long,
        val maxStallMin: Int,
        val peakPower: Double,
        val finalPower: Double,
        val ruleCeiling: Double,
        val lifetimeShards: Double,
        val masteryInvestedShards: Double,
        val activeCapstone: String?
    ) {
        fun formattedLine(): String =
            "$label: maxStage=$maxStage, gold=${RpgGameCatalog.formatCompactNumber(finalGold)}, " +
                "power=${RpgGameCatalog.formatCompactNumber(finalPower)} " +
                "(peak=${RpgGameCatalog.formatCompactNumber(peakPower)} / ceiling=${RpgGameCatalog.formatCompactNumber(ruleCeiling)}), " +
                "maxEquipLv=$maxEquipmentLevel, maxLegLv=$maxLegendaryLevel, prestiges=$prestiges, " +
                "firstBossMin=$firstBossMin, firstPrestigeMin=$firstPrestigeMin, " +
                "firstLegMaxDay=$firstLegendaryMaxDay, maxStallMin=$maxStallMin, " +
                "lifetimeShards=${RpgGameCatalog.formatCompactNumber(lifetimeShards)}, " +
                "investedShards=${RpgGameCatalog.formatCompactNumber(masteryInvestedShards)}, " +
                "capstone=${activeCapstone ?: "none"}"
    }

    private fun runSimulation(
        label: String,
        totalDays: Int,
        activeMinPerDay: Int,
        includeIdle: Boolean,
        useMasteryTree: Boolean,
        initialProfile: PlayerProfile? = null,
        initialEquipment: List<EquipmentItem>? = null,
        seed: Long = 2026L
    ): SimSummary {
        val simRandom = Random(seed)
        var profile = initialProfile ?: PlayerProfile(
            userId = "sim_player",
            heroName = "Simulato",
            heroClass = HeroClass.VANGUARD.name,
            gold = 40.0,
            gems = 50L
        )
        var equipment = initialEquipment ?: listOf(
            EquipmentItem(
                id = "starter",
                userId = "sim_player",
                name = "Spada dell'Iniziato",
                slot = EquipSlot.WEAPON.name,
                rarity = Rarity.COMMON.name,
                atkBonus = 12.0,
                dpsMultiplierPct = 5.0,
                critBonusPct = 2L,
                equipped = true
            )
        )
        val claimedObj = mutableSetOf<String>()

        var totalSimMinutes = 0
        var firstBossMin = -1
        var firstPrestigeMinutes = -1
        var firstLegendaryMaxDay = -1
        var activeMinutesSinceAdvance = 0
        var maxStallMinutes = 0
        var lifetimeShards = 0.0
        var peakPower = 0.0
        val idleMinPerDay = if (includeIdle) (24 * 60 - activeMinPerDay).coerceAtLeast(0) else 0

        val masteryBuildPriority = listOf(
            "cmd_vanguard",
            "war_fury",
            "for_artisans",
            "cmd_battle_ward",
            "war_midas_crit",
            "cmd_cap_archon",
            "for_herald"
        )

        for (day in 1..totalDays) {
            for (m in 0 until activeMinPerDay) {
                totalSimMinutes++
                val stats = RpgGameCatalog.computeStats(profile, equipment)
                if (stats.totalPower > peakPower) peakPower = stats.totalPower
                val enemy = RpgGameCatalog.enemyForStage(profile.stage, profile.prestigeCount)
                val bossMult = if (enemy.isBoss) stats.bossDamageMultiplier else 1.0
                val critChance = (stats.critChancePct / 100.0).coerceIn(0.0, 1.0)
                val nonCritShare = 1.0 - critChance
                val armorMitigation = if (enemy.isBoss && enemy.bossModifier == BossModifier.ARMORED) {
                    nonCritShare * 0.65 + critChance * 1.0
                } else {
                    1.0
                }
                val bossSkillMult = if (enemy.isBoss) 1.38 else 1.0
                val tapContrib = stats.tapDamage * 4.0 * (1.0 + critChance * (stats.critMultiplier - 1.0)) * armorMitigation
                val partyBossBonus = if (enemy.isBoss) MasteryCatalog.companionBossDamageMultiplier(profile.talents) else 1.0
                val partyMitigation = if (enemy.isBoss && enemy.bossModifier == BossModifier.ARMORED) 0.65 else 1.0
                var effectiveDps = (stats.partyDps * partyBossBonus * partyMitigation + tapContrib) * bossMult * bossSkillMult
                if (enemy.isBoss && enemy.bossModifier == BossModifier.REGENERATING) {
                    effectiveDps -= enemy.maxHp * enemy.bossModifier.regenFractionPerSec
                }

                val bossTimer = if (enemy.isBoss) enemy.bossModifier.timerSeconds.toDouble() else 60.0
                val shieldDelay = if (enemy.isBoss && enemy.bossModifier == BossModifier.SHIELDED) enemy.bossModifier.shieldDurationSec.toDouble() else 0.0
                val canBeatBoss = !enemy.isBoss || (effectiveDps > 0.0 && (enemy.maxHp / effectiveDps) + shieldDelay <= bossTimer)

                val timeToKill = if (effectiveDps > 0.0 && canBeatBoss) {
                    ((enemy.maxHp / effectiveDps) + shieldDelay).coerceAtLeast(0.4)
                } else {
                    999.0
                }
                val kills = if (canBeatBoss) {
                    floor(60.0 / timeToKill).toLong().coerceAtLeast(0L)
                } else {
                    // Farm previous stage when blocked by boss modifier/timer
                    val farmEnemy = RpgGameCatalog.enemyForStage((profile.stage - 1L).coerceAtLeast(1L), profile.prestigeCount)
                    val farmTap = stats.tapDamage * 4.0 * (1.0 + critChance * (stats.critMultiplier - 1.0))
                    val farmDps = (stats.partyDps + farmTap).coerceAtLeast(1.0)
                    val farmTtk = (farmEnemy.maxHp / farmDps).coerceAtLeast(0.4)
                    val farmKills = floor(60.0 / farmTtk).toLong().coerceAtLeast(0L)
                    val farmGold = SafeMath.sanitize(farmKills * farmEnemy.goldReward * stats.goldMultiplier)
                    profile = profile.copy(
                        gold = SafeMath.sanitize(profile.gold + farmGold),
                        monstersSlain = profile.monstersSlain + farmKills,
                        totalTaps = profile.totalTaps + 240L
                    )
                    0L
                }

                if (kills > 0L) {
                    val goldGain = SafeMath.sanitize(kills * enemy.goldReward * stats.goldMultiplier)
                    val nextBossStage = ((profile.stage / 5L) + 1L) * 5L
                    val nextStage = if (enemy.isBoss) {
                        (profile.stage + 1L).coerceAtMost(RpgGameCatalog.MAX_STAGE_CAP)
                    } else {
                        minOf(profile.stage + kills.coerceAtMost(4L), nextBossStage, RpgGameCatalog.MAX_STAGE_CAP)
                    }
                    if (nextStage > profile.maxStage) {
                        maxStallMinutes = maxOf(maxStallMinutes, activeMinutesSinceAdvance)
                    }
                    if (nextStage > profile.stage) {
                        activeMinutesSinceAdvance = 0
                    } else {
                        activeMinutesSinceAdvance++
                    }
                    val nextBosses = profile.bossesSlain + if (enemy.isBoss) 1L else 0L
                    if (firstBossMin < 0 && nextBosses >= 1L) {
                        firstBossMin = totalSimMinutes
                    }
                    profile = profile.copy(
                        stage = nextStage,
                        maxStage = maxOf(profile.maxStage, nextStage),
                        gold = SafeMath.sanitize(profile.gold + goldGain),
                        gems = profile.gems + if (enemy.isBoss) 8L else 0L,
                        monstersSlain = profile.monstersSlain + kills,
                        bossesSlain = nextBosses,
                        totalTaps = profile.totalTaps + 240L
                    )
                } else {
                    activeMinutesSinceAdvance++
                }

                // Auto-claim objectives
                val obj = RpgGameCatalog.currentObjective(profile, claimedObj)
                if (obj.progressExtractor(profile) >= obj.target) {
                    claimedObj.add(obj.id)
                    profile = profile.copy(
                        gold = SafeMath.sanitize(profile.gold + obj.goldReward),
                        gems = profile.gems + obj.gemReward
                    )
                }

                // Buy cost-efficient hero/companion/equipment upgrades up to rarity/system caps
                var bought = true
                var safety = 0
                while (bought && safety < 35) {
                    bought = false
                    safety++
                    val tapCost = RpgGameCatalog.tapUpgradeCost(profile.tapDamageLevel)
                    val goldCost = RpgGameCatalog.goldUpgradeCost(profile.goldBonusLevel)
                    val critCost = RpgGameCatalog.critUpgradeCost(profile.critChanceLevel)
                    val bestComp = RpgGameCatalog.companions
                        .filter { (profile.companions[it.id] ?: 0L) < RpgGameCatalog.MAX_COMPANION_LEVEL }
                        .map { it to RpgGameCatalog.companionUpgradeCost(it, profile.companions[it.id] ?: 0L) }
                        .minByOrNull { it.second }
                    val bestEquip = equipment
                        .filter { it.equipped && !RpgGameCatalog.isItemAtMaxLevel(it) }
                        .map { it to RpgGameCatalog.equipmentUpgradeCost(it) }
                        .minByOrNull { it.second }

                    when {
                        bestEquip != null && profile.gold >= bestEquip.second && bestEquip.second <= tapCost * 1.15 -> {
                            val upgraded = RpgGameCatalog.nextUpgradedEquipment(bestEquip.first)
                            equipment = equipment.map { if (it.id == upgraded.id) upgraded else it }
                            profile = profile.copy(gold = SafeMath.sanitize(profile.gold - bestEquip.second))
                            bought = true
                        }
                        bestComp != null && profile.gold >= bestComp.second && bestComp.second <= tapCost * 1.4 -> {
                            val lv = ((profile.companions[bestComp.first.id] ?: 0L) + 1L)
                                .coerceAtMost(RpgGameCatalog.MAX_COMPANION_LEVEL)
                            profile = profile.copy(
                                gold = SafeMath.sanitize(profile.gold - bestComp.second),
                                companions = profile.companions + (bestComp.first.id to lv)
                            )
                            bought = true
                        }
                        profile.tapDamageLevel < RpgGameCatalog.MAX_TAP_LEVEL && profile.gold >= tapCost -> {
                            profile = profile.copy(
                                gold = SafeMath.sanitize(profile.gold - tapCost),
                                tapDamageLevel = profile.tapDamageLevel + 1L
                            )
                            bought = true
                        }
                        profile.goldBonusLevel < RpgGameCatalog.MAX_GOLD_LEVEL && profile.gold >= goldCost -> {
                            profile = profile.copy(
                                gold = SafeMath.sanitize(profile.gold - goldCost),
                                goldBonusLevel = profile.goldBonusLevel + 1L
                            )
                            bought = true
                        }
                        profile.critChanceLevel < RpgGameCatalog.MAX_CRIT_LEVEL && profile.gold >= critCost && critCost < tapCost * 1.1 -> {
                            profile = profile.copy(
                                gold = SafeMath.sanitize(profile.gold - critCost),
                                critChanceLevel = profile.critChanceLevel + 1L
                            )
                            bought = true
                        }
                    }
                }

                // Auto-forge mythic relic if gems >= 30 (and empower equipped legendary once all slots are filled)
                if (profile.gems >= 30L) {
                    val equippedCount = RpgGameCatalog.effectiveEquippedBySlot(equipment).size
                    val legendCandidate = equipment.firstOrNull {
                        it.equipped && Rarity.fromRaw(it.rarity) == Rarity.LEGENDARY && !RpgGameCatalog.isItemAtMaxLevel(it)
                    }
                    if (equippedCount >= 4 && legendCandidate != null) {
                        val empowerCost = RpgGameCatalog.empowerGemCost(legendCandidate)
                        if (profile.gems >= empowerCost) {
                            val emp = RpgGameCatalog.nextEmpoweredEquipment(legendCandidate)
                            equipment = equipment.map { if (it.id == emp.id) emp else it }
                            profile = profile.copy(gems = profile.gems - empowerCost)
                        }
                    } else {
                        val rolled = RpgGameCatalog.rollEquipment(
                            userId = "sim_player",
                            maxStage = profile.maxStage,
                            mythicForge = true,
                            talents = profile.talents,
                            random = simRandom
                        ).copy(id = "eq_${profile.itemsForged}")
                        val existing = equipment.firstOrNull { it.slot == rolled.slot && it.equipped }
                        if (existing == null || RpgGameCatalog.equipmentPowerScore(rolled) > RpgGameCatalog.equipmentPowerScore(existing)) {
                            val combined = equipment.filterNot { it.id == existing?.id && !it.equipped } + rolled.copy(equipped = true)
                            equipment = RpgGameCatalog.normalizeEquippedPerSlot(combined).first
                                .sortedByDescending { RpgGameCatalog.equipmentPowerScore(it) }
                                .take(RpgGameCatalog.MAX_INVENTORY_SIZE)
                        }
                        profile = profile.copy(gems = profile.gems - 30L, itemsForged = profile.itemsForged + 1L)
                    }
                }

                if (firstLegendaryMaxDay < 0 && equipment.any {
                        Rarity.fromRaw(it.rarity) == Rarity.LEGENDARY && it.upgradeLevel >= Rarity.LEGENDARY.maxUpgradeLevel
                    }
                ) {
                    firstLegendaryMaxDay = day
                }

                // Ascend when pushed & slowing down (or once ready at 120–240m for first ascension)
                val shardsNow = RpgGameCatalog.computePrestigeShards(profile.stage, talents = profile.talents)
                val targetShards = if (lifetimeShards <= 0.0) 15.0 else maxOf(20.0, lifetimeShards * 0.55)
                val pushedFarEnough = profile.stage >= maxOf(35L, (profile.maxStage * 0.90).toLong())
                val shouldAscend = profile.stage >= 25L && (
                    (pushedFarEnough && shardsNow >= targetShards && activeMinutesSinceAdvance >= 3) ||
                        (activeMinutesSinceAdvance >= 8 && shardsNow >= 10.0)
                )
                if (shouldAscend) {
                    if (firstPrestigeMinutes < 0) firstPrestigeMinutes = totalSimMinutes
                    activeMinutesSinceAdvance = 0
                    lifetimeShards = SafeMath.sanitize(lifetimeShards + shardsNow)
                    profile = profile.copy(
                        stage = 1L,
                        gold = 50.0,
                        tapDamageLevel = 1L,
                        critChanceLevel = 0L,
                        goldBonusLevel = 0L,
                        companions = mapOf("kaelen" to 1L),
                        astralShards = SafeMath.sanitize(profile.astralShards + shardsNow),
                        prestigeCount = profile.prestigeCount + 1L
                    )
                    if (useMasteryTree) {
                        var upgradedAny = true
                        while (upgradedAny) {
                            upgradedAny = false
                            for (nodeId in masteryBuildPriority) {
                                val nextProfile = MasteryCatalog.applyUpgrade(profile, nodeId)
                                if (nextProfile != null) {
                                    profile = nextProfile
                                    upgradedAny = true
                                }
                            }
                        }
                    }
                }

                assertTrue("Gold invalid at min $totalSimMinutes", profile.gold.isFinite() && profile.gold >= 0.0)
                assertTrue("Shards invalid at min $totalSimMinutes", profile.astralShards.isFinite() && profile.astralShards >= 0.0)
                assertTrue("TapDamage invalid", stats.tapDamage.isFinite() && stats.tapDamage > 0.0)
                assertTrue("PartyDPS invalid", stats.partyDps.isFinite() && stats.partyDps > 0.0)
                equipment.forEach { eq ->
                    val cap = Rarity.fromRaw(eq.rarity).maxUpgradeLevel
                    assertTrue("Item ${eq.name} exceeded cap $cap: ${eq.upgradeLevel}", eq.upgradeLevel <= cap)
                }
            }

            if (idleMinPerDay > 0) {
                val stats = RpgGameCatalog.computeStats(profile, equipment)
                val enemy = RpgGameCatalog.enemyForStage(profile.stage, profile.prestigeCount)
                val idleSec = (idleMinPerDay * 60).coerceAtMost(12 * 3600)
                val idleKills = floor(idleSec / (enemy.maxHp / stats.partyDps.coerceAtLeast(1.0)).coerceAtLeast(1.2))
                    .toLong()
                    .coerceAtMost(50_000L)
                val idleGold = SafeMath.sanitize(idleKills * enemy.goldReward * stats.goldMultiplier * 0.65)
                profile = profile.copy(
                    gold = SafeMath.sanitize(profile.gold + idleGold),
                    monstersSlain = profile.monstersSlain + idleKills
                )
                totalSimMinutes += idleMinPerDay
            }
        }

        val finalStats = RpgGameCatalog.computeStats(profile, equipment)
        val ruleCeiling = when {
            profile.maxStage <= 20L -> 5e6 * (profile.prestigeCount + 1L)
            profile.maxStage <= 50L -> 5e9 * (profile.prestigeCount + 1L)
            profile.maxStage <= 100L -> 5e14 * (profile.prestigeCount + 1L)
            profile.maxStage <= 250L -> 1e26 * (profile.prestigeCount + 1L)
            profile.maxStage <= 500L -> 1e48 * (profile.prestigeCount + 1L)
            profile.maxStage <= 1000L -> 1e90 * (profile.prestigeCount + 1L)
            else -> 1e150
        }
        val maxEquipLv = equipment.maxOfOrNull { it.upgradeLevel } ?: 1L
        val maxLegLv = equipment
            .filter { Rarity.fromRaw(it.rarity) == Rarity.LEGENDARY }
            .maxOfOrNull { it.upgradeLevel } ?: 0L

        return SimSummary(
            label = label,
            maxStage = profile.maxStage,
            finalGold = profile.gold,
            prestiges = profile.prestigeCount,
            firstBossMin = firstBossMin,
            firstPrestigeMin = firstPrestigeMinutes,
            firstLegendaryMaxDay = firstLegendaryMaxDay,
            maxEquipmentLevel = maxEquipLv,
            maxLegendaryLevel = maxLegLv,
            maxStallMin = maxStallMinutes,
            peakPower = peakPower,
            finalPower = finalStats.totalPower,
            ruleCeiling = ruleCeiling,
            lifetimeShards = lifetimeShards,
            masteryInvestedShards = MasteryCatalog.investedShards(profile.talents),
            activeCapstone = MasteryCatalog.activeCapstoneId(profile.talents)
        )
    }

    @Test
    fun `multi-horizon balance simulation 30m 1d 7d 30d and 90d`() {
        val sim30m = runSimulation("SIM_30M_NEW_PLAYER", totalDays = 1, activeMinPerDay = 30, includeIdle = false, useMasteryTree = true)
        val sim1d = runSimulation("SIM_1D_ACTIVE", totalDays = 1, activeMinPerDay = 45, includeIdle = true, useMasteryTree = true)
        val sim7d = runSimulation("SIM_7D_ACTIVE", totalDays = 7, activeMinPerDay = 45, includeIdle = true, useMasteryTree = true)
        val sim30dWith = runSimulation("SIM_30D_WITH_MASTERY", totalDays = 30, activeMinPerDay = 45, includeIdle = true, useMasteryTree = true)
        val sim30dWithout = runSimulation("SIM_30D_NO_MASTERY", totalDays = 30, activeMinPerDay = 45, includeIdle = true, useMasteryTree = false)
        val sim90dActive = runSimulation("SIM_90D_ACTIVE", totalDays = 90, activeMinPerDay = 45, includeIdle = true, useMasteryTree = true)
        val sim90dIdle = runSimulation("SIM_90D_IDLE", totalDays = 90, activeMinPerDay = 5, includeIdle = true, useMasteryTree = true)

        // Migrated existing player profile (Stage 55, Prestige 1, legacy Lv.999 relics -> v3 migration + refund)
        val legacyGear = listOf(
            EquipmentItem(
                id = "mig_w",
                userId = "sim_migrated",
                name = "Spada Legacy",
                slot = EquipSlot.WEAPON.name,
                rarity = Rarity.LEGENDARY.name,
                upgradeLevel = 999L,
                atkBonus = 1e40,
                dpsMultiplierPct = 1e18,
                critBonusPct = 80L,
                equipped = true
            ),
            EquipmentItem(
                id = "mig_a",
                userId = "sim_migrated",
                name = "Armatura Legacy",
                slot = EquipSlot.ARMOR.name,
                rarity = Rarity.EPIC.name,
                upgradeLevel = 999L,
                atkBonus = 1e35,
                dpsMultiplierPct = 1e15,
                goldBonusPct = 90L,
                equipped = true
            )
        )
        val rawMigProfile = PlayerProfile(
            userId = "sim_migrated",
            heroName = "Migrato",
            heroClass = HeroClass.VANGUARD.name,
            stage = 55L,
            maxStage = 55L,
            prestigeCount = 1L,
            tapDamageLevel = 45L,
            critChanceLevel = 6L,
            goldBonusLevel = 8L,
            gold = 50_000.0,
            gems = 80L,
            astralShards = 5.0,
            companions = mapOf("kaelen" to 40L, "lyra" to 22L, "vorn" to 10L)
        )
        val migResult = RpgGameCatalog.migrateEquipmentEconomy(legacyGear, maxStage = 55L, forceLegacyCheck = true)
        val afterEquipMig = rawMigProfile.copy(
            gems = rawMigProfile.gems + migResult.gemsGranted,
            astralShards = SafeMath.sanitize(rawMigProfile.astralShards + migResult.shardsGranted)
        )
        val floorShards = RpgGameCatalog.computeV3PowerFloorShardCompensation(afterEquipMig, migResult.migratedItems)
        val migratedProfile = afterEquipMig.copy(
            astralShards = SafeMath.sanitize(afterEquipMig.astralShards + floorShards)
        )
        val simMigrated = runSimulation(
            label = "SIM_MIGRATED_STAGE55_30M",
            totalDays = 1,
            activeMinPerDay = 30,
            includeIdle = false,
            useMasteryTree = true,
            initialProfile = migratedProfile,
            initialEquipment = migResult.migratedItems
        )
        assertTrue(
            "Migrated stage 55 player must advance past stage 55 in 30m (got ${simMigrated.maxStage})",
            simMigrated.maxStage > 55L
        )

        listOf(sim30m, sim1d, sim7d, sim30dWith, sim30dWithout, sim90dActive, sim90dIdle, simMigrated).forEach { summary ->
            println(summary.formattedLine())
            assertTrue("${summary.label} finite power", summary.finalPower.isFinite() && summary.finalPower > 0.0)
            assertTrue("${summary.label} finite gold", summary.finalGold.isFinite() && summary.finalGold >= 0.0)
            assertTrue("${summary.label} peakPower ${summary.peakPower} <= ${summary.ruleCeiling}", summary.peakPower <= summary.ruleCeiling)
            assertTrue("${summary.label} maxLegLv ${summary.maxLegendaryLevel} <= 25", summary.maxLegendaryLevel <= Rarity.LEGENDARY.maxUpgradeLevel)
        }

        // Pacing assertion 1: First boss defeated within 5 minutes
        assertTrue("First boss should fall in <= 5 min (got ${sim30m.firstBossMin})", sim30m.firstBossMin in 1..5)

        // Pacing assertion 2: First 30m progresses smoothly past early bosses & unlocks Ascension path
        assertTrue("First 30m should reach >= stage 10 (got ${sim30m.maxStage})", sim30m.maxStage >= 10L)
        assertTrue("7d player should complete >= 1 ascension", sim7d.prestiges >= 1L)
        assertTrue("7d player with mastery should invest shards cleanly", sim7d.masteryInvestedShards > 0.0)
        if (sim7d.firstPrestigeMin > 0) {
            println("CHECK_FIRST_PRESTIGE_MIN=${sim7d.firstPrestigeMin}")
        }

        // Pacing assertion 3: First Legendary reaching Lv.25 must take >= 21 days (or not yet maxed)
        assertTrue(
            "7d player must NOT max a Legendary (got day=${sim7d.firstLegendaryMaxDay}, lv=${sim7d.maxLegendaryLevel})",
            sim7d.firstLegendaryMaxDay < 0 && sim7d.maxLegendaryLevel < Rarity.LEGENDARY.maxUpgradeLevel
        )
        assertTrue(
            "First Legendary Lv.25 must be >= 21 days (got ${sim90dActive.firstLegendaryMaxDay})",
            sim90dActive.firstLegendaryMaxDay < 0 || sim90dActive.firstLegendaryMaxDay >= 21
        )

        // 30d Mastery advantage (compare maxStage & peakPower to avoid end-of-day reset snapshot noise)
        assertTrue(
            "30d WITH Mastery (${sim30dWith.maxStage}, peakPower=${sim30dWith.peakPower}) should exceed WITHOUT Mastery (${sim30dWithout.maxStage}, peakPower=${sim30dWithout.peakPower})",
            sim30dWith.maxStage >= sim30dWithout.maxStage && sim30dWith.peakPower > sim30dWithout.peakPower
        )

        // Finite curves through stage 1000
        for (s in 1L..1000L) {
            val e = RpgGameCatalog.enemyForStage(s)
            assertTrue("HP overflow at stage $s", e.maxHp.isFinite() && e.maxHp > 0.0)
            assertTrue("Gold overflow at stage $s", e.goldReward.isFinite() && e.goldReward > 0.0)
            assertTrue("Forge cost overflow at stage $s", RpgGameCatalog.forgeGoldCost(s).isFinite())
        }
    }
}
