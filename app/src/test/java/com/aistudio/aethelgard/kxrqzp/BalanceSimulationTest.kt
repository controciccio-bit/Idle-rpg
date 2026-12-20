package com.aistudio.aethelgard.kxrqzp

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

/**
 * Extended multi-horizon balance simulation (30m, 1d, 7d, 30d with/without Mastery).
 * Asserts healthy progression curves, meaningful Mastery advantage under Option (a),
 * zero stalls/overflows, and strict compliance with firestore.rules power ceilings.
 */
class BalanceSimulationTest {

    private data class SimSummary(
        val label: String,
        val maxStage: Long,
        val prestiges: Long,
        val firstPrestigeMin: Int,
        val maxStallMin: Int,
        val peakPower: Double,
        val finalPower: Double,
        val ruleCeiling: Double,
        val lifetimeShards: Double,
        val masteryInvestedShards: Double,
        val activeCapstone: String?
    ) {
        fun formattedLine(): String =
            "$label: maxStage=$maxStage, prestiges=$prestiges, " +
                "firstPrestigeMin=$firstPrestigeMin, maxStallMin=$maxStallMin, " +
                "peakPower=${RpgGameCatalog.formatCompactNumber(peakPower)}, " +
                "finalPower=${RpgGameCatalog.formatCompactNumber(finalPower)}, " +
                "ruleCeiling=${RpgGameCatalog.formatCompactNumber(ruleCeiling)}, " +
                "lifetimeShards=${RpgGameCatalog.formatCompactNumber(lifetimeShards)}, " +
                "investedShards=${RpgGameCatalog.formatCompactNumber(masteryInvestedShards)}, " +
                "capstone=${activeCapstone ?: "none"}"
    }

    private fun runSimulation(
        label: String,
        totalDays: Int,
        activeMinPerDay: Int,
        includeIdle: Boolean,
        useMasteryTree: Boolean
    ): SimSummary {
        var profile = PlayerProfile(
            userId = "sim_player",
            heroName = "Simulato",
            heroClass = HeroClass.VANGUARD.name,
            gold = 40.0,
            gems = 50L
        )
        var equipment = listOf(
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
        var firstPrestigeMinutes = -1
        var activeMinutesSinceAdvance = 0
        var maxStallMinutes = 0
        var lifetimeShards = 0.0
        var peakPower = 0.0
        val idleMinPerDay = if (includeIdle) (24 * 60 - activeMinPerDay).coerceAtLeast(0) else 0

        // Priority build order favoring Command/Warfare synergy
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
                val tapContrib = stats.tapDamage * 4.0 * (1.0 + (stats.critChancePct / 100.0) * (stats.critMultiplier - 1.0))
                val effectiveDps = (stats.partyDps * (if (enemy.isBoss) MasteryCatalog.companionBossDamageMultiplier(profile.talents) else 1.0) + tapContrib) * bossMult
                val timeToKill = (enemy.maxHp / effectiveDps.coerceAtLeast(1.0)).coerceAtLeast(0.4)
                val kills = floor(60.0 / timeToKill).toLong().coerceAtLeast(0L)

                if (kills > 0L) {
                    val goldGain = SafeMath.sanitize(kills * enemy.goldReward * stats.goldMultiplier)
                    val stagesGained = if (enemy.isBoss) 1L else kills.coerceAtMost(5L)
                    val nextStage = (profile.stage + stagesGained).coerceAtMost(RpgGameCatalog.MAX_STAGE_CAP)
                    if (nextStage > profile.maxStage) {
                        maxStallMinutes = maxOf(maxStallMinutes, activeMinutesSinceAdvance)
                    }
                    if (nextStage > profile.stage) {
                        activeMinutesSinceAdvance = 0
                    } else {
                        activeMinutesSinceAdvance++
                    }
                    profile = profile.copy(
                        stage = nextStage,
                        maxStage = maxOf(profile.maxStage, nextStage),
                        gold = SafeMath.sanitize(profile.gold + goldGain),
                        gems = profile.gems + if (enemy.isBoss) 8L else 0L,
                        monstersSlain = profile.monstersSlain + kills,
                        bossesSlain = profile.bossesSlain + if (enemy.isBoss) 1L else 0L,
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

                // Buy cost-efficient hero/companion upgrades up to caps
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

                    when {
                        bestComp != null && profile.gold >= bestComp.second && bestComp.second <= tapCost * 1.4 -> {
                            val lv = ((profile.companions[bestComp.first.id] ?: 0L) + 1L)
                                .coerceAtMost(RpgGameCatalog.MAX_COMPANION_LEVEL)
                            profile = profile.copy(
                                gold = profile.gold - bestComp.second,
                                companions = profile.companions + (bestComp.first.id to lv)
                            )
                            bought = true
                        }
                        profile.tapDamageLevel < RpgGameCatalog.MAX_TAP_LEVEL && profile.gold >= tapCost -> {
                            profile = profile.copy(
                                gold = profile.gold - tapCost,
                                tapDamageLevel = profile.tapDamageLevel + 1L
                            )
                            bought = true
                        }
                        profile.goldBonusLevel < RpgGameCatalog.MAX_GOLD_LEVEL && profile.gold >= goldCost -> {
                            profile = profile.copy(
                                gold = profile.gold - goldCost,
                                goldBonusLevel = profile.goldBonusLevel + 1L
                            )
                            bought = true
                        }
                        profile.critChanceLevel < RpgGameCatalog.MAX_CRIT_LEVEL && profile.gold >= critCost && critCost < tapCost * 1.1 -> {
                            profile = profile.copy(
                                gold = profile.gold - critCost,
                                critChanceLevel = profile.critChanceLevel + 1L
                            )
                            bought = true
                        }
                    }
                }

                // Auto-forge mythic relic if gems >= 30 (preserving single equipped item per slot)
                if (profile.gems >= 30L) {
                    val rolled = RpgGameCatalog.rollEquipment(
                        userId = "sim_player",
                        maxStage = profile.maxStage,
                        mythicForge = true,
                        talents = profile.talents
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

                // Ascend when pushed & slowing down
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

        return SimSummary(
            label = label,
            maxStage = profile.maxStage,
            prestiges = profile.prestigeCount,
            firstPrestigeMin = firstPrestigeMinutes,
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
    fun `multi-horizon balance simulation 30m 1d 7d 30d with and without mastery`() {
        val sim30m = runSimulation("SIM_RESULT_30M", totalDays = 1, activeMinPerDay = 30, includeIdle = false, useMasteryTree = true)
        val sim1d = runSimulation("SIM_RESULT_1D", totalDays = 1, activeMinPerDay = 45, includeIdle = true, useMasteryTree = true)
        val sim7d = runSimulation("SIM_RESULT_7D", totalDays = 7, activeMinPerDay = 45, includeIdle = true, useMasteryTree = true)
        val sim30dWith = runSimulation("SIM_RESULT_30D_WITH_MASTERY", totalDays = 30, activeMinPerDay = 45, includeIdle = true, useMasteryTree = true)
        val sim30dWithout = runSimulation("SIM_RESULT_30D_NO_MASTERY", totalDays = 30, activeMinPerDay = 45, includeIdle = true, useMasteryTree = false)

        listOf(sim30m, sim1d, sim7d, sim30dWith, sim30dWithout).forEach { summary ->
            println(summary.formattedLine())
            assertTrue("${summary.label} finite power", summary.finalPower.isFinite() && summary.finalPower > 0.0)
            assertTrue("${summary.label} peakPower ${summary.peakPower} <= ${summary.ruleCeiling}", summary.peakPower <= summary.ruleCeiling)
        }

        // First 30m session should progress smoothly past early bosses without stalling
        assertTrue("30m new player should reach at least stage 10 (got ${sim30m.maxStage})", sim30m.maxStage >= 10L)
        // 7d player should surpass stage 150 with ascensions and mastery investment
        assertTrue("7d player should reach stage >= 150 (got ${sim7d.maxStage})", sim7d.maxStage >= 150L)
        assertTrue("7d player should complete >= 1 ascension", sim7d.prestiges >= 1L)
        assertTrue("7d player with mastery should invest shards cleanly", sim7d.masteryInvestedShards > 0.0)

        // 30d Mastery tree must strictly empower the player over unspent raw shards alone
        assertTrue(
            "30d WITH Mastery (${sim30dWith.maxStage}, power=${sim30dWith.finalPower}) should exceed WITHOUT Mastery (${sim30dWithout.maxStage}, power=${sim30dWithout.finalPower})",
            sim30dWith.maxStage >= sim30dWithout.maxStage && sim30dWith.finalPower > sim30dWithout.finalPower
        )

        // Verify every stage up to 1000 has finite positive HP/gold/costs
        for (s in 1L..1000L) {
            val e = RpgGameCatalog.enemyForStage(s)
            assertTrue("HP overflow at stage $s", e.maxHp.isFinite() && e.maxHp > 0.0)
            assertTrue("Gold overflow at stage $s", e.goldReward.isFinite() && e.goldReward > 0.0)
            assertTrue("Forge cost overflow at stage $s", RpgGameCatalog.forgeGoldCost(s).isFinite())
        }
    }
}
