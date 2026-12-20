package com.aistudio.aethelgard.kxrqzp.data.model

import androidx.annotation.StringRes
import com.aistudio.aethelgard.kxrqzp.R
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor

enum class PvpLeague(
    val displayName: String,
    val minPoints: Long,
    val colorHex: Long,
    val seasonGemReward: Long,
    val seasonShardReward: Double,
    val seasonGoldMult: Double,
    @StringRes val nameRes: Int
) {
    BRONZE("Bronzo", 0L, 0xFFD97706, 25L, 0.0, 12.0, R.string.league_bronze),
    SILVER("Argento", 250L, 0xFFCBD5E1, 60L, 1.0, 24.0, R.string.league_silver),
    GOLD("Oro", 600L, 0xFFFFCA3A, 110L, 3.0, 40.0, R.string.league_gold),
    PLATINUM("Platino", 1000L, 0xFF47C2F5, 175L, 6.0, 65.0, R.string.league_platinum),
    DIAMOND("Diamante", 1500L, 0xFFC084FC, 260L, 12.0, 100.0, R.string.league_diamond),
    LEGEND("Leggenda", 2100L, 0xFFEA4760, 400L, 25.0, 160.0, R.string.league_legend);

    companion object {
        fun fromPoints(points: Long): PvpLeague {
            val safe = points.coerceAtLeast(0L)
            return entries.lastOrNull { safe >= it.minPoints } ?: BRONZE
        }

        fun fromRaw(raw: String?): PvpLeague =
            entries.firstOrNull { it.name == raw } ?: BRONZE

        fun nextLeague(current: PvpLeague): PvpLeague? {
            val idx = entries.indexOf(current)
            return if (idx in 0 until entries.lastIndex) entries[idx + 1] else null
        }
    }
}

enum class PvpDifficultyTier(
    val label: String,
    val winPoints: Long,
    val lossPoints: Long,
    val rewardMultiplier: Double,
    val gemReward: Long,
    val accentHex: Long,
    @StringRes val labelRes: Int
) {
    EASY("Accessibile", 18L, -14L, 0.85, 6L, 0xFF1CB885, R.string.pvp_tier_easy),
    EVEN("Equilibrato", 28L, -10L, 1.0, 10L, 0xFF47C2F5, R.string.pvp_tier_even),
    HARD("Sfida Epica", 44L, -6L, 1.45, 16L, 0xFFEA4760, R.string.pvp_tier_hard)
}

data class PvpOpponent(
    val id: String,
    val heroName: String,
    val heroClass: HeroClass,
    val level: Long,
    val maxStage: Long,
    val prestigeCount: Long,
    val totalPower: Double,
    val maxHp: Double,
    val dps: Double,
    val skillBurstDamage: Double,
    val equippedSummary: String,
    val companionSummary: String,
    val arenaPoints: Long,
    val tier: PvpDifficultyTier,
    val isSynthetic: Boolean
) {
    val league: PvpLeague get() = PvpLeague.fromPoints(arenaPoints)
}

data class PvpState(
    val arenaPoints: Long = 100L,
    val wins: Long = 0L,
    val losses: Long = 0L,
    val seasonKey: Int = 0, // YYYYMM
    val battlesUsed: Int = 0,
    val lastChargeResetAtMs: Long = 0L,
    val pendingSeasonRewardPoints: Long = 0L,
    val pendingSeasonRewardKey: Int = 0,
    val lastClaimedSeasonKey: Int = 0,
    val highestSeenEpochMs: Long = 0L
) {
    val league: PvpLeague get() = PvpLeague.fromPoints(arenaPoints)

    fun toFirestoreMap(): Map<String, Any> = mapOf(
        "arenaPoints" to arenaPoints.coerceIn(0L, 50_000L),
        "wins" to wins.coerceIn(0L, 1_000_000L),
        "losses" to losses.coerceIn(0L, 1_000_000L),
        "seasonKey" to seasonKey.coerceAtLeast(0).toLong(),
        "battlesUsed" to battlesUsed.coerceIn(0, PvpRules.MAX_CHARGES).toLong(),
        "lastChargeResetAtMs" to lastChargeResetAtMs.coerceIn(0L, 4_102_444_800_000L),
        "pendingSeasonRewardPoints" to pendingSeasonRewardPoints.coerceIn(0L, 50_000L),
        "pendingSeasonRewardKey" to pendingSeasonRewardKey.coerceAtLeast(0).toLong(),
        "lastClaimedSeasonKey" to lastClaimedSeasonKey.coerceAtLeast(0).toLong(),
        "highestSeenEpochMs" to highestSeenEpochMs.coerceIn(0L, 4_102_444_800_000L)
    )

    companion object {
        fun fromMap(data: Map<String, Any?>?): PvpState {
            if (data == null) return PvpState()
            return PvpState(
                arenaPoints = SafeMath.toSafeLong(data["arenaPoints"], 100L, 0L).coerceAtMost(50_000L),
                wins = SafeMath.toSafeLong(data["wins"], 0L, 0L).coerceAtMost(1_000_000L),
                losses = SafeMath.toSafeLong(data["losses"], 0L, 0L).coerceAtMost(1_000_000L),
                seasonKey = SafeMath.toSafeLong(data["seasonKey"], 0L, 0L).toInt(),
                battlesUsed = SafeMath.toSafeLong(data["battlesUsed"], 0L, 0L).toInt().coerceIn(0, PvpRules.MAX_CHARGES),
                lastChargeResetAtMs = SafeMath.toSafeLong(data["lastChargeResetAtMs"], 0L, 0L),
                pendingSeasonRewardPoints = SafeMath.toSafeLong(data["pendingSeasonRewardPoints"], 0L, 0L).coerceAtMost(50_000L),
                pendingSeasonRewardKey = SafeMath.toSafeLong(data["pendingSeasonRewardKey"], 0L, 0L).toInt(),
                lastClaimedSeasonKey = SafeMath.toSafeLong(data["lastClaimedSeasonKey"], 0L, 0L).toInt(),
                highestSeenEpochMs = SafeMath.toSafeLong(data["highestSeenEpochMs"], 0L, 0L)
            )
        }

        fun merge(local: PvpState, remote: PvpState): PvpState {
            val useLocalPrimary = local.highestSeenEpochMs >= remote.highestSeenEpochMs
            val primary = if (useLocalPrimary) local else remote
            val seasonMax = maxOf(local.seasonKey, remote.seasonKey)
            return PvpState(
                arenaPoints = if (local.seasonKey == remote.seasonKey) primary.arenaPoints else if (local.seasonKey > remote.seasonKey) local.arenaPoints else remote.arenaPoints,
                wins = maxOf(local.wins, remote.wins),
                losses = maxOf(local.losses, remote.losses),
                seasonKey = seasonMax,
                battlesUsed = primary.battlesUsed,
                lastChargeResetAtMs = maxOf(local.lastChargeResetAtMs, remote.lastChargeResetAtMs),
                pendingSeasonRewardPoints = maxOf(local.pendingSeasonRewardPoints, remote.pendingSeasonRewardPoints),
                pendingSeasonRewardKey = maxOf(local.pendingSeasonRewardKey, remote.pendingSeasonRewardKey),
                lastClaimedSeasonKey = maxOf(local.lastClaimedSeasonKey, remote.lastClaimedSeasonKey),
                highestSeenEpochMs = maxOf(local.highestSeenEpochMs, remote.highestSeenEpochMs)
            )
        }
    }
}

object PvpRules {
    const val MAX_CHARGES = 5
    const val CHARGE_RECHARGE_MS = 2L * 60L * 60L * 1000L // 1 free charge every 2 hours
    const val MATCH_DURATION_SEC = 60f

    fun currentSeasonKey(epochMs: Long, timeZone: TimeZone = TimeZone.getDefault()): Int {
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = epochMs }
        return cal.get(Calendar.YEAR) * 100 + (cal.get(Calendar.MONTH) + 1)
    }

    fun maxPlausibleArenaPoints(maxStage: Long, prestigeCount: Long): Long {
        return (500L + maxStage * 25L + prestigeCount * 200L).coerceAtMost(50_000L)
    }

    fun playerBattleMaxHp(stats: ComputedStats, maxStage: Long, hpMultiplier: Double = 1.0): Double {
        // Scaled so battles feel exciting and last 12–45 seconds against matched opponents
        return SafeMath.sanitize((stats.totalPower * 5.8 + maxStage * 120.0) * SafeMath.sanitize(hpMultiplier, min = 1.0), min = 320.0)
    }

    fun computeAvailableCharges(state: PvpState, nowEpochMs: Long): Pair<Int, Long> {
        val safeNow = maxOf(nowEpochMs, state.highestSeenEpochMs)
        if (state.battlesUsed <= 0) return MAX_CHARGES to 0L
        if (state.lastChargeResetAtMs <= 0L) {
            return (MAX_CHARGES - state.battlesUsed).coerceIn(0, MAX_CHARGES) to CHARGE_RECHARGE_MS
        }
        val elapsed = (safeNow - state.lastChargeResetAtMs).coerceAtLeast(0L)
        val regenerated = (elapsed / CHARGE_RECHARGE_MS).toInt()
        val remainingUsed = (state.battlesUsed - regenerated).coerceIn(0, MAX_CHARGES)
        val available = (MAX_CHARGES - remainingUsed).coerceIn(0, MAX_CHARGES)
        val nextInMs = if (remainingUsed <= 0) 0L else CHARGE_RECHARGE_MS - (elapsed % CHARGE_RECHARGE_MS)
        return available to nextInMs
    }

    fun syncState(
        state: PvpState,
        nowEpochMs: Long,
        timeZone: TimeZone = TimeZone.getDefault()
    ): PvpState {
        val safeNow = maxOf(nowEpochMs, state.highestSeenEpochMs)
        val season = currentSeasonKey(safeNow, timeZone)
        var next = state.copy(highestSeenEpochMs = safeNow)

        // Recharge elapsed battle charges
        if (next.battlesUsed > 0 && next.lastChargeResetAtMs > 0L) {
            val elapsed = (safeNow - next.lastChargeResetAtMs).coerceAtLeast(0L)
            val regenerated = (elapsed / CHARGE_RECHARGE_MS).toInt()
            if (regenerated > 0) {
                val newUsed = (next.battlesUsed - regenerated).coerceAtLeast(0)
                val newAnchor = if (newUsed == 0) 0L else next.lastChargeResetAtMs + regenerated * CHARGE_RECHARGE_MS
                next = next.copy(battlesUsed = newUsed, lastChargeResetAtMs = newAnchor)
            }
        } else if (next.battlesUsed > 0 && next.lastChargeResetAtMs <= 0L) {
            next = next.copy(lastChargeResetAtMs = safeNow)
        }

        // Monthly season rollover with soft reset
        if (next.seasonKey == 0) {
            next = next.copy(seasonKey = season)
        } else if (season > next.seasonKey) {
            val prevSeason = next.seasonKey
            val prevPoints = next.arenaPoints
            val softResetPoints = floor((prevPoints - 200L).coerceAtLeast(0L) * 0.5).toLong().coerceAtLeast(100L)
            next = next.copy(
                seasonKey = season,
                arenaPoints = softResetPoints,
                pendingSeasonRewardPoints = if (prevSeason > next.lastClaimedSeasonKey) prevPoints else next.pendingSeasonRewardPoints,
                pendingSeasonRewardKey = if (prevSeason > next.lastClaimedSeasonKey) prevSeason else next.pendingSeasonRewardKey
            )
        }

        return next
    }

    fun consumeCharge(state: PvpState, nowEpochMs: Long): PvpState? {
        val synced = syncState(state, nowEpochMs)
        val (available, _) = computeAvailableCharges(synced, nowEpochMs)
        if (available <= 0) return null
        val anchor = if (synced.battlesUsed == 0 || synced.lastChargeResetAtMs <= 0L) {
            synced.highestSeenEpochMs
        } else {
            synced.lastChargeResetAtMs
        }
        return synced.copy(
            battlesUsed = (synced.battlesUsed + 1).coerceAtMost(MAX_CHARGES),
            lastChargeResetAtMs = anchor
        )
    }

    fun applyBattleResult(
        state: PvpState,
        opponent: PvpOpponent,
        victory: Boolean,
        maxStage: Long,
        prestigeCount: Long
    ): Triple<PvpState, Long, Double> {
        val deltaPoints = if (victory) opponent.tier.winPoints else opponent.tier.lossPoints
        val maxPts = maxPlausibleArenaPoints(maxStage, prestigeCount)
        val newPoints = (state.arenaPoints + deltaPoints).coerceIn(0L, maxPts)
        val goldReward = if (victory) {
            val baseGold = RpgGameCatalog.enemyForStage(maxStage.coerceAtLeast(1L), prestigeCount).goldReward
            SafeMath.sanitize(baseGold * 5.5 * opponent.tier.rewardMultiplier, min = 40.0)
        } else {
            val baseGold = RpgGameCatalog.enemyForStage(maxStage.coerceAtLeast(1L), prestigeCount).goldReward
            SafeMath.sanitize(baseGold * 1.2, min = 10.0)
        }
        val next = state.copy(
            arenaPoints = newPoints,
            wins = if (victory) state.wins + 1L else state.wins,
            losses = if (!victory) state.losses + 1L else state.losses
        )
        return Triple(next, deltaPoints, goldReward)
    }

    fun hasSeasonReward(state: PvpState): Boolean =
        state.pendingSeasonRewardKey > 0 && state.pendingSeasonRewardKey > state.lastClaimedSeasonKey

    fun seasonRewardForPoints(points: Long, maxStage: Long, prestigeCount: Long): Triple<Double, Long, Double> {
        val league = PvpLeague.fromPoints(points)
        val baseGold = RpgGameCatalog.enemyForStage(maxStage.coerceAtLeast(1L), prestigeCount).goldReward
        val gold = SafeMath.sanitize(baseGold * league.seasonGoldMult, min = 120.0)
        val shards = if (league.seasonShardReward > 0.0) {
            SafeMath.sanitize(ceil(league.seasonShardReward + prestigeCount * 0.25), min = 1.0)
        } else 0.0
        return Triple(gold, league.seasonGemReward, shards)
    }
}

object PvpMatchmaker {

    private val syntheticNames = listOf(
        "Valerius", "Morgana", "Thornak", "Isolde", "Draven",
        "Celestia", "Ragnor", "Selene", "Kaelor", "Vesperia",
        "Alistair", "Nymeria", "Gideon", "Elara", "Mordred",
        "Seraphina", "Darius", "Freya", "Torvin", "Lyanna"
    )

    private val syntheticGear = listOf(
        "Lama Runica • Corazza d'Ossidiana",
        "Spadone Cremisi • Egida Astrale",
        "Lancia Solare • Piastra d'Argento",
        "Ascia Furente • Mantello d'Ombra",
        "Sigillo Antico • Anello del Drago"
    )

    private val syntheticGearEn = listOf(
        "Runic Blade • Obsidian Cuirass",
        "Crimson Claymore • Astral Aegis",
        "Solar Lance • Silver Plate",
        "Furious Axe • Shadow Cloak",
        "Ancient Sigil • Dragon Ring"
    )

    private val syntheticSquads = listOf(
        "Kaelen, Lyra",
        "Kaelen, Vorn",
        "Lyra, Sera",
        "Kaelen, Lyra, Vorn",
        "Sera, Aurelius"
    )

    /**
     * Picks 3 distinct opponents around the player's power (Easy, Even, Hard).
     * Prefers real ghosts from Firestore leaderboard; synthesizes credible AI ghosts for any missing bracket
     * so PvP always works even with few players or offline.
     */
    fun buildOpponents(
        selfUserId: String,
        playerPower: Double,
        playerMaxStage: Long,
        playerPrestige: Long,
        playerArenaPoints: Long,
        leaderboard: List<LeaderboardEntry>,
        refreshSeed: Long = 0L,
        useEnglish: Boolean = false
    ): List<PvpOpponent> {
        val safePower = playerPower.coerceAtLeast(80.0)
        val realCandidates = leaderboard
            .filter { it.userId.isNotBlank() && it.userId != selfUserId && it.totalPower > 0.0 }
            .distinctBy { it.userId }

        val usedRealIds = mutableSetOf<String>()

        fun pickForTier(
            tier: PvpDifficultyTier,
            minRatio: Double,
            maxRatio: Double,
            targetRatio: Double,
            slotIdx: Int
        ): PvpOpponent {
            val match = realCandidates
                .filter { it.userId !in usedRealIds }
                .filter {
                    val ratio = it.totalPower / safePower
                    ratio in minRatio..maxRatio
                }
                .minByOrNull { abs((it.totalPower / safePower) - targetRatio) }

            return if (match != null) {
                usedRealIds.add(match.userId)
                fromLeaderboardEntry(match, tier, safePower, useEnglish = useEnglish)
            } else {
                generateSyntheticOpponent(
                    tier = tier,
                    targetPower = safePower * targetRatio,
                    playerMaxStage = playerMaxStage,
                    playerPrestige = playerPrestige,
                    playerArenaPoints = playerArenaPoints,
                    seed = refreshSeed * 97L + slotIdx * 31L + playerMaxStage * 13L,
                    useEnglish = useEnglish
                )
            }
        }

        return listOf(
            pickForTier(PvpDifficultyTier.EASY, minRatio = 0.55, maxRatio = 0.91, targetRatio = 0.80, slotIdx = 1),
            pickForTier(PvpDifficultyTier.EVEN, minRatio = 0.91, maxRatio = 1.14, targetRatio = 1.02, slotIdx = 2),
            pickForTier(PvpDifficultyTier.HARD, minRatio = 1.14, maxRatio = 1.85, targetRatio = 1.32, slotIdx = 3)
        )
    }

    private fun fromLeaderboardEntry(
        entry: LeaderboardEntry,
        tier: PvpDifficultyTier,
        fallbackPower: Double,
        useEnglish: Boolean = false
    ): PvpOpponent {
        val power = entry.totalPower.coerceAtLeast(fallbackPower * 0.6)
        val ghostMaxHp = SafeMath.sanitize(power * 5.8 + entry.maxStage * 120.0, min = 300.0)
        val ghostDps = SafeMath.sanitize(
            if (entry.partyDps > 0.0 || entry.tapDamage > 0.0) {
                entry.partyDps * 0.65 + entry.tapDamage * 0.85
            } else {
                power * 0.165
            },
            min = 12.0
        )
        return PvpOpponent(
            id = entry.userId,
            heroName = entry.heroName.ifBlank { if (useEnglish) "Champion" else "Campione" },
            heroClass = HeroClass.fromRaw(entry.heroClass),
            level = entry.level.coerceAtLeast(1L),
            maxStage = entry.maxStage.coerceAtLeast(1L),
            prestigeCount = entry.prestigeCount.coerceAtLeast(0L),
            totalPower = power,
            maxHp = ghostMaxHp,
            dps = ghostDps,
            skillBurstDamage = SafeMath.sanitize(ghostDps * 3.0, min = 35.0),
            equippedSummary = entry.equippedSummary.ifBlank { if (useEnglish) "Battle Gear" else "Equipaggiamento da Battaglia" },
            companionSummary = entry.companionSummary.ifBlank { if (useEnglish) "Elite Squad" else "Squadra d'Élite" },
            arenaPoints = entry.arenaPoints.coerceAtLeast(100L),
            tier = tier,
            isSynthetic = false
        )
    }

    fun generateSyntheticOpponent(
        tier: PvpDifficultyTier,
        targetPower: Double,
        playerMaxStage: Long,
        playerPrestige: Long,
        playerArenaPoints: Long,
        seed: Long,
        useEnglish: Boolean = false
    ): PvpOpponent {
        val h = abs(seed * 6364136223846793005L + 1442695040888963407L)
        val name = syntheticNames[(h % syntheticNames.size).toInt()]
        val heroClass = HeroClass.entries[((h / 7) % HeroClass.entries.size).toInt()]
        val gearPool = if (useEnglish) syntheticGearEn else syntheticGear
        val gear = gearPool[((h / 13) % gearPool.size).toInt()]
        val squad = syntheticSquads[((h / 19) % syntheticSquads.size).toInt()]
        val stageOffset = when (tier) {
            PvpDifficultyTier.EASY -> -2L
            PvpDifficultyTier.EVEN -> 0L
            PvpDifficultyTier.HARD -> 3L
        }
        val ghostStage = (playerMaxStage + stageOffset).coerceAtLeast(1L)
        val safePower = SafeMath.sanitize(targetPower, min = 65.0)
        val ghostMaxHp = SafeMath.sanitize(safePower * 5.8 + ghostStage * 120.0, min = 280.0)
        val ghostDps = SafeMath.sanitize(safePower * 0.165, min = 10.0)
        val pointsOffset = when (tier) {
            PvpDifficultyTier.EASY -> -60L
            PvpDifficultyTier.EVEN -> 10L
            PvpDifficultyTier.HARD -> 120L
        }
        val ghostPoints = (playerArenaPoints + pointsOffset).coerceAtLeast(40L)

        return PvpOpponent(
            id = "ai_${tier.name.lowercase()}_${abs(seed)}",
            heroName = name,
            heroClass = heroClass,
            level = (ghostStage * 2L + 1L).coerceAtLeast(1L),
            maxStage = ghostStage,
            prestigeCount = playerPrestige.coerceAtLeast(0L),
            totalPower = safePower,
            maxHp = ghostMaxHp,
            dps = ghostDps,
            skillBurstDamage = SafeMath.sanitize(ghostDps * 2.8, min = 30.0),
            equippedSummary = gear,
            companionSummary = squad,
            arenaPoints = ghostPoints,
            tier = tier,
            isSynthetic = true
        )
    }
}
