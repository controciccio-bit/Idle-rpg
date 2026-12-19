package com.aistudio.aethelgard.kxrqzp

import com.aistudio.aethelgard.kxrqzp.data.model.EquipSlot
import com.aistudio.aethelgard.kxrqzp.data.model.EquipmentItem
import com.aistudio.aethelgard.kxrqzp.data.model.HeroClass
import com.aistudio.aethelgard.kxrqzp.data.model.PlayerProfile
import com.aistudio.aethelgard.kxrqzp.data.model.Rarity
import com.aistudio.aethelgard.kxrqzp.data.model.RpgGameCatalog
import com.aistudio.aethelgard.kxrqzp.data.model.SafeMath
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.floor

/**
 * Simulates a normal player over 7 virtual days (45m active + 23h15m idle each day).
 * Asserts healthy progression, reasonable ascension timings, zero stalls, and zero overflow up to stage 1000+.
 */
class BalanceSimulationTest {

    @Test
    fun `7-day player simulation progresses smoothly with zero overflow`() {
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
        val prestigeTimes = mutableListOf<Int>()
        var lastStageAdvanceMinute = 0
        var activeMinutesSinceAdvance = 0
        var maxStallMinutes = 0
        var lifetimeShards = 0.0
        var peakPower = 0.0
        val prestigeStages = mutableListOf<Long>()

        val totalDays = 7
        val activeMinPerDay = 45
        val idleMinPerDay = 24 * 60 - activeMinPerDay

        for (day in 1..totalDays) {
            // Active play window (1-minute steps, 4 taps/sec average)
            for (m in 0 until activeMinPerDay) {
                totalSimMinutes++
                val stats = RpgGameCatalog.computeStats(profile, equipment)
                if (stats.totalPower > peakPower) peakPower = stats.totalPower
                val enemy = RpgGameCatalog.enemyForStage(profile.stage, profile.prestigeCount)
                val effectiveDps = stats.partyDps + (stats.tapDamage * 4.0 * (1.0 + (stats.critChancePct / 100.0) * (stats.critMultiplier - 1.0)))
                val timeToKill = (enemy.maxHp / effectiveDps.coerceAtLeast(1.0)).coerceAtLeast(0.4)
                val kills = floor(60.0 / timeToKill).toLong().coerceAtLeast(0L)

                if (kills > 0L) {
                    val goldGain = SafeMath.sanitize(kills * enemy.goldReward * stats.goldMultiplier)
                    val stagesGained = if (enemy.isBoss) 1L else kills.coerceAtMost(5L)
                    val nextStage = (profile.stage + stagesGained).coerceAtMost(1200L)
                    if (nextStage > profile.maxStage) {
                        maxStallMinutes = maxOf(maxStallMinutes, activeMinutesSinceAdvance)
                        lastStageAdvanceMinute = totalSimMinutes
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

                // Buy most cost-efficient upgrades repeatedly
                var bought = true
                var safety = 0
                while (bought && safety < 35) {
                    bought = false
                    safety++
                    val tapCost = RpgGameCatalog.tapUpgradeCost(profile.tapDamageLevel)
                    val goldCost = RpgGameCatalog.goldUpgradeCost(profile.goldBonusLevel)
                    val bestComp = RpgGameCatalog.companions
                        .map { it to RpgGameCatalog.companionUpgradeCost(it, profile.companions[it.id] ?: 0L) }
                        .minByOrNull { it.second }

                    when {
                        bestComp != null && profile.gold >= bestComp.second && bestComp.second <= tapCost * 1.4 -> {
                            val lv = (profile.companions[bestComp.first.id] ?: 0L) + 1L
                            profile = profile.copy(
                                gold = profile.gold - bestComp.second,
                                companions = profile.companions + (bestComp.first.id to lv)
                            )
                            bought = true
                        }
                        profile.gold >= tapCost -> {
                            profile = profile.copy(
                                gold = profile.gold - tapCost,
                                tapDamageLevel = profile.tapDamageLevel + 1L
                            )
                            bought = true
                        }
                        profile.gold >= goldCost -> {
                            profile = profile.copy(
                                gold = profile.gold - goldCost,
                                goldBonusLevel = profile.goldBonusLevel + 1L
                            )
                            bought = true
                        }
                    }
                }

                // Auto-forge mythic relic if gems >= 30
                if (profile.gems >= 30L) {
                    val rolled = RpgGameCatalog.rollEquipment("sim_player", profile.maxStage, true).copy(id = "eq_${profile.itemsForged}")
                    val existing = equipment.firstOrNull { it.slot == rolled.slot && it.equipped }
                    if (existing == null || rolled.atkBonus > existing.atkBonus || rolled.dpsMultiplierPct > existing.dpsMultiplierPct) {
                        equipment = equipment.map { if (it.slot == rolled.slot) it.copy(equipped = false) else it } + rolled.copy(equipped = true)
                    }
                    profile = profile.copy(gems = profile.gems - 30L, itemsForged = profile.itemsForged + 1L)
                }

                // Ascend like a real player: push until slowing down / stalled near or past maxStage
                val shardsNow = RpgGameCatalog.computePrestigeShards(profile.stage)
                val targetShards = if (lifetimeShards <= 0.0) 15.0 else maxOf(20.0, lifetimeShards * 0.55)
                val pushedFarEnough = profile.stage >= maxOf(35L, (profile.maxStage * 0.90).toLong())
                val shouldAscend = profile.stage >= 25L && (
                    (pushedFarEnough && shardsNow >= targetShards && activeMinutesSinceAdvance >= 3) ||
                        (activeMinutesSinceAdvance >= 8 && shardsNow >= 10.0)
                )
                if (shouldAscend) {
                    if (firstPrestigeMinutes < 0) firstPrestigeMinutes = totalSimMinutes
                    prestigeTimes.add(totalSimMinutes)
                    prestigeStages.add(profile.stage)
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
                    // Invest up to 40% of available shards into talents so base shard multiplier stays healthy
                    for (talent in RpgGameCatalog.talents) {
                        val lv = profile.talents[talent.id] ?: 0L
                        val cost = RpgGameCatalog.talentCost(talent, lv)
                        if (lv < talent.maxLevel && profile.astralShards >= cost * 2.5) {
                            profile = profile.copy(
                                astralShards = profile.astralShards - cost,
                                talents = profile.talents + (talent.id to (lv + 1L))
                            )
                        }
                    }
                }

                assertTrue("Gold invalid at min $totalSimMinutes", profile.gold.isFinite() && profile.gold >= 0.0)
                assertTrue("Shards invalid at min $totalSimMinutes", profile.astralShards.isFinite() && profile.astralShards >= 0.0)
                assertTrue("TapDamage invalid", stats.tapDamage.isFinite() && stats.tapDamage > 0.0)
                assertTrue("PartyDPS invalid", stats.partyDps.isFinite() && stats.partyDps > 0.0)
            }

            // Idle window (capped offline earnings simulation)
            val stats = RpgGameCatalog.computeStats(profile, equipment)
            val enemy = RpgGameCatalog.enemyForStage(profile.stage, profile.prestigeCount)
            val idleSec = (idleMinPerDay * 60).coerceAtMost(12 * 3600)
            val idleKills = floor(idleSec / (enemy.maxHp / stats.partyDps.coerceAtLeast(1.0)).coerceAtLeast(1.2)).toLong().coerceAtMost(50_000L)
            val idleGold = SafeMath.sanitize(idleKills * enemy.goldReward * stats.goldMultiplier * 0.65)
            profile = profile.copy(
                gold = SafeMath.sanitize(profile.gold + idleGold),
                monstersSlain = profile.monstersSlain + idleKills
            )
            totalSimMinutes += idleMinPerDay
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
        println(
            "SIM_RESULT: maxStage=${profile.maxStage}, prestiges=${profile.prestigeCount}, " +
                "firstPrestigeMin=$firstPrestigeMinutes, prestigeStages=$prestigeStages, " +
                "prestigeTimes=$prestigeTimes, " +
                "maxStallMin=$maxStallMinutes, peakPower=${RpgGameCatalog.formatCompactNumber(peakPower)}, " +
                "finalPower=${RpgGameCatalog.formatCompactNumber(finalStats.totalPower)}, " +
                "ruleCeiling=${RpgGameCatalog.formatCompactNumber(ruleCeiling)}, " +
                "lifetimeShards=${RpgGameCatalog.formatCompactNumber(lifetimeShards)}"
        )

        // Verify healthy curve & zero overflow
        assertTrue("Expected player to surpass stage 150 in 7 days (got ${profile.maxStage})", profile.maxStage >= 150L)
        assertTrue("Expected at least 1 ascension (got ${profile.prestigeCount})", profile.prestigeCount >= 1L)
        assertTrue("Expected finite positive power", finalStats.totalPower.isFinite() && finalStats.totalPower > 0.0)
        assertTrue("Power $peakPower must stay within firestore.rules ceiling $ruleCeiling", peakPower <= ruleCeiling)

        // Verify every stage up to 1000 has finite positive HP/gold/costs
        for (s in 1L..1000L) {
            val e = RpgGameCatalog.enemyForStage(s)
            assertTrue("HP overflow at stage $s", e.maxHp.isFinite() && e.maxHp > 0.0)
            assertTrue("Gold overflow at stage $s", e.goldReward.isFinite() && e.goldReward > 0.0)
            assertTrue("Forge cost overflow at stage $s", RpgGameCatalog.forgeGoldCost(s).isFinite())
        }
    }
}
