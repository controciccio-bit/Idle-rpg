package com.aistudio.aethelgard.kxrqzp.data.model

import androidx.annotation.StringRes
import com.aistudio.aethelgard.kxrqzp.R
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.ceil
import kotlin.math.pow

enum class MissionPeriod(
    val code: String,
    val label: String,
    @StringRes val labelRes: Int
) {
    DAILY("D", "Giornaliera", R.string.mission_period_daily),
    WEEKLY("W", "Settimanale", R.string.mission_period_weekly)
}

enum class MissionMetric {
    SLAY_ENEMIES,
    SLAY_BOSSES,
    SLAY_MOD_BOSSES,
    REACH_STAGE,
    FORGE_ITEMS,
    UPGRADE_HERO,
    UPGRADE_COMPANIONS,
    EARN_GOLD,
    CRIT_TAPS,
    ACTIVE_TAPS,
    USE_SKILLS,
    COMPLETE_OBJECTIVES,
    WIN_PVP,
    PLAY_PVP,
    ASCEND,
    ACTIVATE_GOLD_HOUR
}

data class MissionTemplate(
    val id: String,
    val title: String,
    val descriptionPattern: String, // %s replaced with formatted target
    val metric: MissionMetric,
    val allowDaily: Boolean,
    val allowWeekly: Boolean,
    val dailyBaseTarget: Double,
    val weeklyBaseTarget: Double,
    val stageScaleFactor: Double = 0.0,
    val prestigeScaleFactor: Double = 0.0,
    val gemRewardBase: Long = 10L,
    val goldRewardEnemyMult: Double = 6.0,
    val shardRewardBase: Double = 0.0,
    val isGoldTarget: Boolean = false,
    val isStageTarget: Boolean = false,
    val minStageRequired: Long = 1L,
    @StringRes val titleRes: Int = 0,
    @StringRes val descriptionPatternRes: Int = 0
)

data class GeneratedMission(
    val instanceKey: String, // e.g. "D_20261219_slay_enemies"
    val templateId: String,
    val period: MissionPeriod,
    val title: String,
    val description: String,
    val metric: MissionMetric,
    val target: Double,
    val goldReward: Double,
    val gemReward: Long,
    val shardReward: Double,
    val isGoldTarget: Boolean = false,
    val isStageTarget: Boolean = false,
    @StringRes val titleRes: Int = 0,
    @StringRes val descriptionPatternRes: Int = 0,
    val targetLabel: String = ""
)

data class StreakMilestone(
    val days: Int,
    val gemReward: Long,
    val shardReward: Double,
    val goldEnemyMult: Double
)

data class MissionState(
    val dailyKey: Int = 0, // YYYYMMDD local
    val weeklyKey: Int = 0, // YYYYWW local ISO-Monday
    val dailyAnchorStage: Long = 1L,
    val dailyAnchorPrestige: Long = 0L,
    val weeklyAnchorStage: Long = 1L,
    val weeklyAnchorPrestige: Long = 0L,
    val dailyProgress: Map<String, Double> = emptyMap(),
    val weeklyProgress: Map<String, Double> = emptyMap(),
    val claimedKeys: Set<String> = emptySet(),
    val dailyAllClearClaimedKey: Int = 0,
    val streakDays: Int = 0,
    val lastStreakDayKey: Int = 0,
    val claimedStreakMilestones: Set<Int> = emptySet(),
    val highestSeenEpochMs: Long = 0L
) {
    fun toFirestoreMap(): Map<String, Any> {
        val dailyMap = dailyProgress.entries.take(10).associate { it.key to SafeMath.sanitize(it.value) }
        val weeklyMap = weeklyProgress.entries.take(10).associate { it.key to SafeMath.sanitize(it.value) }
        return mapOf(
            "dailyKey" to dailyKey.toLong(),
            "weeklyKey" to weeklyKey.toLong(),
            "dailyAnchorStage" to dailyAnchorStage.coerceIn(1L, 10_000L),
            "dailyAnchorPrestige" to dailyAnchorPrestige.coerceIn(0L, 5_000L),
            "weeklyAnchorStage" to weeklyAnchorStage.coerceIn(1L, 10_000L),
            "weeklyAnchorPrestige" to weeklyAnchorPrestige.coerceIn(0L, 5_000L),
            "dailyProgress" to dailyMap,
            "weeklyProgress" to weeklyMap,
            "claimedKeys" to claimedKeys.toList().takeLast(60),
            "dailyAllClearClaimedKey" to dailyAllClearClaimedKey.toLong(),
            "streakDays" to streakDays.coerceIn(0, 10_000).toLong(),
            "lastStreakDayKey" to lastStreakDayKey.toLong(),
            "claimedStreakMilestones" to claimedStreakMilestones.map { it.toLong() }.take(10),
            "highestSeenEpochMs" to highestSeenEpochMs.coerceIn(0L, 4_102_444_800_000L)
        )
    }

    companion object {
        fun fromMap(data: Map<String, Any?>?): MissionState {
            if (data == null) return MissionState()
            val dailyProg = (data["dailyProgress"] as? Map<*, *>)?.entries
                ?.mapNotNull { (k, v) ->
                    val key = k as? String ?: return@mapNotNull null
                    key to SafeMath.toSafeDouble(v, default = 0.0, min = 0.0)
                }?.toMap() ?: emptyMap()

            val weeklyProg = (data["weeklyProgress"] as? Map<*, *>)?.entries
                ?.mapNotNull { (k, v) ->
                    val key = k as? String ?: return@mapNotNull null
                    key to SafeMath.toSafeDouble(v, default = 0.0, min = 0.0)
                }?.toMap() ?: emptyMap()

            val claimed = (data["claimedKeys"] as? List<*>)
                ?.filterIsInstance<String>()
                ?.toSet() ?: emptySet()

            val milestones = (data["claimedStreakMilestones"] as? List<*>)
                ?.mapNotNull { (it as? Number)?.toInt() }
                ?.toSet() ?: emptySet()

            return MissionState(
                dailyKey = SafeMath.toSafeLong(data["dailyKey"], 0L, 0L).toInt(),
                weeklyKey = SafeMath.toSafeLong(data["weeklyKey"], 0L, 0L).toInt(),
                dailyAnchorStage = SafeMath.toSafeLong(data["dailyAnchorStage"], 1L, 1L),
                dailyAnchorPrestige = SafeMath.toSafeLong(data["dailyAnchorPrestige"], 0L, 0L),
                weeklyAnchorStage = SafeMath.toSafeLong(data["weeklyAnchorStage"], 1L, 1L),
                weeklyAnchorPrestige = SafeMath.toSafeLong(data["weeklyAnchorPrestige"], 0L, 0L),
                dailyProgress = dailyProg,
                weeklyProgress = weeklyProg,
                claimedKeys = claimed,
                dailyAllClearClaimedKey = SafeMath.toSafeLong(data["dailyAllClearClaimedKey"], 0L, 0L).toInt(),
                streakDays = SafeMath.toSafeLong(data["streakDays"], 0L, 0L).toInt(),
                lastStreakDayKey = SafeMath.toSafeLong(data["lastStreakDayKey"], 0L, 0L).toInt(),
                claimedStreakMilestones = milestones,
                highestSeenEpochMs = SafeMath.toSafeLong(data["highestSeenEpochMs"], 0L, 0L)
            )
        }

        fun merge(local: MissionState, remote: MissionState): MissionState {
            val useLocalDaily = local.dailyKey >= remote.dailyKey
            val useLocalWeekly = local.weeklyKey >= remote.weeklyKey

            val mergedDailyProg = if (local.dailyKey == remote.dailyKey) {
                (local.dailyProgress.keys + remote.dailyProgress.keys).associateWith { k ->
                    maxOf(local.dailyProgress[k] ?: 0.0, remote.dailyProgress[k] ?: 0.0)
                }
            } else if (useLocalDaily) local.dailyProgress else remote.dailyProgress

            val mergedWeeklyProg = if (local.weeklyKey == remote.weeklyKey) {
                (local.weeklyProgress.keys + remote.weeklyProgress.keys).associateWith { k ->
                    maxOf(local.weeklyProgress[k] ?: 0.0, remote.weeklyProgress[k] ?: 0.0)
                }
            } else if (useLocalWeekly) local.weeklyProgress else remote.weeklyProgress

            val primaryStreak = if (local.lastStreakDayKey >= remote.lastStreakDayKey) local else remote
            val maxStreakMilestones = local.claimedStreakMilestones + remote.claimedStreakMilestones

            return MissionState(
                dailyKey = maxOf(local.dailyKey, remote.dailyKey),
                weeklyKey = maxOf(local.weeklyKey, remote.weeklyKey),
                dailyAnchorStage = if (useLocalDaily) local.dailyAnchorStage else remote.dailyAnchorStage,
                dailyAnchorPrestige = if (useLocalDaily) local.dailyAnchorPrestige else remote.dailyAnchorPrestige,
                weeklyAnchorStage = if (useLocalWeekly) local.weeklyAnchorStage else remote.weeklyAnchorStage,
                weeklyAnchorPrestige = if (useLocalWeekly) local.weeklyAnchorPrestige else remote.weeklyAnchorPrestige,
                dailyProgress = mergedDailyProg,
                weeklyProgress = mergedWeeklyProg,
                claimedKeys = (local.claimedKeys + remote.claimedKeys).toList().takeLast(60).toSet(),
                dailyAllClearClaimedKey = maxOf(local.dailyAllClearClaimedKey, remote.dailyAllClearClaimedKey),
                streakDays = maxOf(primaryStreak.streakDays, if (local.lastStreakDayKey == remote.lastStreakDayKey) maxOf(local.streakDays, remote.streakDays) else 0),
                lastStreakDayKey = maxOf(local.lastStreakDayKey, remote.lastStreakDayKey),
                claimedStreakMilestones = maxStreakMilestones,
                highestSeenEpochMs = maxOf(local.highestSeenEpochMs, remote.highestSeenEpochMs)
            )
        }
    }
}

object MissionCatalog {

    val streakMilestones: List<StreakMilestone> = listOf(
        StreakMilestone(days = 3, gemReward = 35L, shardReward = 0.0, goldEnemyMult = 12.0),
        StreakMilestone(days = 7, gemReward = 90L, shardReward = 2.0, goldEnemyMult = 24.0),
        StreakMilestone(days = 14, gemReward = 180L, shardReward = 6.0, goldEnemyMult = 45.0),
        StreakMilestone(days = 30, gemReward = 400L, shardReward = 18.0, goldEnemyMult = 90.0)
    )

    // 22 varied mission templates covering combat, progression, crafting, skills, streaks & PvP
    val templates: List<MissionTemplate> = listOf(
        MissionTemplate(
            id = "slay_enemies",
            title = "Guardia delle Rovine",
            descriptionPattern = "Sconfiggi %s nemici nell'arena",
            metric = MissionMetric.SLAY_ENEMIES,
            allowDaily = true, allowWeekly = true,
            dailyBaseTarget = 18.0, weeklyBaseTarget = 140.0,
            stageScaleFactor = 0.25, prestigeScaleFactor = 4.0,
            gemRewardBase = 12L, goldRewardEnemyMult = 7.0,
            titleRes = R.string.m_slay_enemies_title, descriptionPatternRes = R.string.m_slay_enemies_desc
        ),
        MissionTemplate(
            id = "slay_bosses",
            title = "Caccia ai Guardiani",
            descriptionPattern = "Sconfiggi %s Boss di capitolo",
            metric = MissionMetric.SLAY_BOSSES,
            allowDaily = true, allowWeekly = true,
            dailyBaseTarget = 2.0, weeklyBaseTarget = 12.0,
            stageScaleFactor = 0.04, prestigeScaleFactor = 0.5,
            gemRewardBase = 18L, goldRewardEnemyMult = 10.0, shardRewardBase = 1.0,
            titleRes = R.string.m_slay_bosses_title, descriptionPatternRes = R.string.m_slay_bosses_desc
        ),
        MissionTemplate(
            id = "slay_mod_bosses",
            title = "Sfida d'Élite",
            descriptionPattern = "Sconfiggi %s Boss con modificatore speciale",
            metric = MissionMetric.SLAY_MOD_BOSSES,
            allowDaily = false, allowWeekly = true,
            dailyBaseTarget = 1.0, weeklyBaseTarget = 6.0,
            stageScaleFactor = 0.02, prestigeScaleFactor = 0.4,
            gemRewardBase = 24L, goldRewardEnemyMult = 12.0, shardRewardBase = 2.0,
            minStageRequired = 6L,
            titleRes = R.string.m_slay_mod_bosses_title, descriptionPatternRes = R.string.m_slay_mod_bosses_desc
        ),
        MissionTemplate(
            id = "reach_stage",
            title = "Avanzata Imperiosa",
            descriptionPattern = "Raggiungi almeno lo Stage %s",
            metric = MissionMetric.REACH_STAGE,
            allowDaily = true, allowWeekly = true,
            dailyBaseTarget = 4.0, weeklyBaseTarget = 15.0,
            stageScaleFactor = 0.0, prestigeScaleFactor = 2.0,
            gemRewardBase = 16L, goldRewardEnemyMult = 9.0,
            isStageTarget = true,
            titleRes = R.string.m_reach_stage_title, descriptionPatternRes = R.string.m_reach_stage_desc
        ),
        MissionTemplate(
            id = "forge_items",
            title = "Martello della Forgia",
            descriptionPattern = "Forgia %s reliquie nella Forgia",
            metric = MissionMetric.FORGE_ITEMS,
            allowDaily = true, allowWeekly = true,
            dailyBaseTarget = 1.0, weeklyBaseTarget = 5.0,
            stageScaleFactor = 0.02, prestigeScaleFactor = 0.3,
            gemRewardBase = 15L, goldRewardEnemyMult = 8.0,
            titleRes = R.string.m_forge_items_title, descriptionPatternRes = R.string.m_forge_items_desc
        ),
        MissionTemplate(
            id = "upgrade_hero",
            title = "Addestramento dell'Eroe",
            descriptionPattern = "Potenzia le maestrie dell'Eroe %s volte",
            metric = MissionMetric.UPGRADE_HERO,
            allowDaily = true, allowWeekly = true,
            dailyBaseTarget = 5.0, weeklyBaseTarget = 35.0,
            stageScaleFactor = 0.08, prestigeScaleFactor = 2.0,
            gemRewardBase = 12L, goldRewardEnemyMult = 6.5,
            titleRes = R.string.m_upgrade_hero_title, descriptionPatternRes = R.string.m_upgrade_hero_desc
        ),
        MissionTemplate(
            id = "upgrade_companions",
            title = "Vincolo della Squadra",
            descriptionPattern = "Potenzia o sblocca compagni %s volte",
            metric = MissionMetric.UPGRADE_COMPANIONS,
            allowDaily = true, allowWeekly = true,
            dailyBaseTarget = 4.0, weeklyBaseTarget = 30.0,
            stageScaleFactor = 0.06, prestigeScaleFactor = 1.5,
            gemRewardBase = 12L, goldRewardEnemyMult = 6.5,
            titleRes = R.string.m_upgrade_companions_title, descriptionPatternRes = R.string.m_upgrade_companions_desc
        ),
        MissionTemplate(
            id = "earn_gold",
            title = "Tributo d'Oro",
            descriptionPattern = "Accumula %s Oro dai combattimenti",
            metric = MissionMetric.EARN_GOLD,
            allowDaily = true, allowWeekly = true,
            dailyBaseTarget = 12.0, weeklyBaseTarget = 95.0, // multiplier of enemy gold
            gemRewardBase = 14L, goldRewardEnemyMult = 8.0,
            isGoldTarget = true,
            titleRes = R.string.m_earn_gold_title, descriptionPatternRes = R.string.m_earn_gold_desc
        ),
        MissionTemplate(
            id = "crit_taps",
            title = "Precisione Letale",
            descriptionPattern = "Metti a segno %s colpi critici",
            metric = MissionMetric.CRIT_TAPS,
            allowDaily = true, allowWeekly = true,
            dailyBaseTarget = 12.0, weeklyBaseTarget = 90.0,
            stageScaleFactor = 0.12, prestigeScaleFactor = 2.0,
            gemRewardBase = 14L, goldRewardEnemyMult = 7.5,
            titleRes = R.string.m_crit_taps_title, descriptionPatternRes = R.string.m_crit_taps_desc
        ),
        MissionTemplate(
            id = "active_taps",
            title = "Pioggia di Fendenti",
            descriptionPattern = "Esegui %s attacchi manuali nell'arena",
            metric = MissionMetric.ACTIVE_TAPS,
            allowDaily = true, allowWeekly = true,
            dailyBaseTarget = 45.0, weeklyBaseTarget = 320.0,
            stageScaleFactor = 0.35, prestigeScaleFactor = 5.0,
            gemRewardBase = 10L, goldRewardEnemyMult = 6.0,
            titleRes = R.string.m_active_taps_title, descriptionPatternRes = R.string.m_active_taps_desc
        ),
        MissionTemplate(
            id = "use_skills",
            title = "Arte Arcana",
            descriptionPattern = "Attiva %s abilità in combattimento",
            metric = MissionMetric.USE_SKILLS,
            allowDaily = true, allowWeekly = true,
            dailyBaseTarget = 4.0, weeklyBaseTarget = 28.0,
            stageScaleFactor = 0.03, prestigeScaleFactor = 1.0,
            gemRewardBase = 13L, goldRewardEnemyMult = 7.0,
            titleRes = R.string.m_use_skills_title, descriptionPatternRes = R.string.m_use_skills_desc
        ),
        MissionTemplate(
            id = "complete_objectives",
            title = "Dovere del Campione",
            descriptionPattern = "Completa %s obiettivi di battaglia",
            metric = MissionMetric.COMPLETE_OBJECTIVES,
            allowDaily = true, allowWeekly = true,
            dailyBaseTarget = 1.0, weeklyBaseTarget = 4.0,
            gemRewardBase = 16L, goldRewardEnemyMult = 8.5,
            titleRes = R.string.m_complete_objectives_title, descriptionPatternRes = R.string.m_complete_objectives_desc
        ),
        MissionTemplate(
            id = "win_pvp",
            title = "Gloria nell'Arena",
            descriptionPattern = "Vinci %s duelli nell'Arena PvP",
            metric = MissionMetric.WIN_PVP,
            allowDaily = true, allowWeekly = true,
            dailyBaseTarget = 1.0, weeklyBaseTarget = 6.0,
            stageScaleFactor = 0.0, prestigeScaleFactor = 0.4,
            gemRewardBase = 20L, goldRewardEnemyMult = 9.0, shardRewardBase = 1.0,
            titleRes = R.string.m_win_pvp_title, descriptionPatternRes = R.string.m_win_pvp_desc
        ),
        MissionTemplate(
            id = "play_pvp",
            title = "Sfida dei Campioni",
            descriptionPattern = "Affronta %s battaglie nell'Arena PvP",
            metric = MissionMetric.PLAY_PVP,
            allowDaily = true, allowWeekly = true,
            dailyBaseTarget = 2.0, weeklyBaseTarget = 10.0,
            gemRewardBase = 14L, goldRewardEnemyMult = 7.5,
            titleRes = R.string.m_play_pvp_title, descriptionPatternRes = R.string.m_play_pvp_desc
        ),
        MissionTemplate(
            id = "ascend_ritual",
            title = "Rinascita Astrale",
            descriptionPattern = "Completa %s Ascensione",
            metric = MissionMetric.ASCEND,
            allowDaily = false, allowWeekly = true,
            dailyBaseTarget = 1.0, weeklyBaseTarget = 1.0,
            gemRewardBase = 35L, goldRewardEnemyMult = 15.0, shardRewardBase = 4.0,
            minStageRequired = 15L,
            titleRes = R.string.m_ascend_ritual_title, descriptionPatternRes = R.string.m_ascend_ritual_desc
        ),
        MissionTemplate(
            id = "gold_hour_ritual",
            title = "Benedizione Solare",
            descriptionPattern = "Attiva l'Ora d'Oro %s volte",
            metric = MissionMetric.ACTIVATE_GOLD_HOUR,
            allowDaily = true, allowWeekly = true,
            dailyBaseTarget = 1.0, weeklyBaseTarget = 3.0,
            gemRewardBase = 10L, goldRewardEnemyMult = 6.0,
            titleRes = R.string.m_gold_hour_ritual_title, descriptionPatternRes = R.string.m_gold_hour_ritual_desc
        ),
        MissionTemplate(
            id = "slay_swarm",
            title = "Tempesta d'Acciaio",
            descriptionPattern = "Annienta %s creature in battaglia",
            metric = MissionMetric.SLAY_ENEMIES,
            allowDaily = true, allowWeekly = true,
            dailyBaseTarget = 26.0, weeklyBaseTarget = 200.0,
            stageScaleFactor = 0.30, prestigeScaleFactor = 5.0,
            gemRewardBase = 15L, goldRewardEnemyMult = 8.5,
            titleRes = R.string.m_slay_swarm_title, descriptionPatternRes = R.string.m_slay_swarm_desc
        ),
        MissionTemplate(
            id = "crit_master",
            title = "Lama del Destino",
            descriptionPattern = "Infliggi %s colpi critici perfetti",
            metric = MissionMetric.CRIT_TAPS,
            allowDaily = false, allowWeekly = true,
            dailyBaseTarget = 20.0, weeklyBaseTarget = 150.0,
            stageScaleFactor = 0.18, prestigeScaleFactor = 3.0,
            gemRewardBase = 22L, goldRewardEnemyMult = 11.0, shardRewardBase = 1.0,
            titleRes = R.string.m_crit_master_title, descriptionPatternRes = R.string.m_crit_master_desc
        ),
        MissionTemplate(
            id = "pvp_dominator",
            title = "Flagello dei Duellanti",
            descriptionPattern = "Conquista %s vittorie nell'Arena PvP",
            metric = MissionMetric.WIN_PVP,
            allowDaily = false, allowWeekly = true,
            dailyBaseTarget = 2.0, weeklyBaseTarget = 9.0,
            gemRewardBase = 30L, goldRewardEnemyMult = 14.0, shardRewardBase = 3.0,
            titleRes = R.string.m_pvp_dominator_title, descriptionPatternRes = R.string.m_pvp_dominator_desc
        ),
        MissionTemplate(
            id = "forge_masterwork",
            title = "Capolavoro Runico",
            descriptionPattern = "Forgia %s nuove reliquie per l'esercito",
            metric = MissionMetric.FORGE_ITEMS,
            allowDaily = false, allowWeekly = true,
            dailyBaseTarget = 2.0, weeklyBaseTarget = 8.0,
            stageScaleFactor = 0.03, prestigeScaleFactor = 0.5,
            gemRewardBase = 25L, goldRewardEnemyMult = 12.0, shardRewardBase = 2.0,
            titleRes = R.string.m_forge_masterwork_title, descriptionPatternRes = R.string.m_forge_masterwork_desc
        ),
        MissionTemplate(
            id = "skill_barrage",
            title = "Risonanza Astrale",
            descriptionPattern = "Scatena %s abilità eroiche",
            metric = MissionMetric.USE_SKILLS,
            allowDaily = false, allowWeekly = true,
            dailyBaseTarget = 6.0, weeklyBaseTarget = 42.0,
            stageScaleFactor = 0.04, prestigeScaleFactor = 1.5,
            gemRewardBase = 18L, goldRewardEnemyMult = 9.0, shardRewardBase = 1.0,
            titleRes = R.string.m_skill_barrage_title, descriptionPatternRes = R.string.m_skill_barrage_desc
        ),
        MissionTemplate(
            id = "hero_squad_synergy",
            title = "Sinergia della Cittadella",
            descriptionPattern = "Rafforza i tuoi compagni %s volte",
            metric = MissionMetric.UPGRADE_COMPANIONS,
            allowDaily = false, allowWeekly = true,
            dailyBaseTarget = 8.0, weeklyBaseTarget = 55.0,
            stageScaleFactor = 0.09, prestigeScaleFactor = 2.0,
            gemRewardBase = 20L, goldRewardEnemyMult = 10.0, shardRewardBase = 1.0,
            titleRes = R.string.m_hero_squad_synergy_title, descriptionPatternRes = R.string.m_hero_squad_synergy_desc
        )
    )
}

/**
 * Pure deterministic PRNG (SplitMix64) so identical date/week seeds always yield
 * the exact same missions across all devices with zero server calls.
 */
private class DeterministicRng(private var state: Long) {
    fun nextLong(): Long {
        state += -0x61c8864680b583ebL
        var z = state
        z = (z xor (z ushr 30)) * -0x40a7b892e31b1a47L
        z = (z xor (z ushr 27)) * -0x6b2fb644ecceee15L
        return z xor (z ushr 31)
    }

    fun nextInt(bound: Int): Int {
        if (bound <= 1) return 0
        return ((nextLong() ushr 1) % bound.toLong()).toInt()
    }
}

object MissionEngine {

    fun localDailyKey(epochMs: Long, timeZone: TimeZone = TimeZone.getDefault()): Int {
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = epochMs }
        return cal.get(Calendar.YEAR) * 10_000 +
            (cal.get(Calendar.MONTH) + 1) * 100 +
            cal.get(Calendar.DAY_OF_MONTH)
    }

    /**
     * Monday-based ISO week key formatted as YYYYWW (e.g. 202651).
     */
    fun localWeeklyKey(epochMs: Long, timeZone: TimeZone = TimeZone.getDefault()): Int {
        val cal = Calendar.getInstance(timeZone).apply {
            firstDayOfWeek = Calendar.MONDAY
            minimalDaysInFirstWeek = 4
            timeInMillis = epochMs
        }
        val week = cal.get(Calendar.WEEK_OF_YEAR)
        val month = cal.get(Calendar.MONTH)
        var year = cal.get(Calendar.YEAR)
        if (month == Calendar.JANUARY && week >= 52) {
            year -= 1
        } else if (month == Calendar.DECEMBER && week == 1) {
            year += 1
        }
        return year * 100 + week
    }

    fun millisUntilNextDailyReset(epochMs: Long, timeZone: TimeZone = TimeZone.getDefault()): Long {
        val cal = Calendar.getInstance(timeZone).apply {
            timeInMillis = epochMs
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.DAY_OF_MONTH, 1)
        }
        return (cal.timeInMillis - epochMs).coerceAtLeast(0L)
    }

    fun millisUntilNextWeeklyReset(epochMs: Long, timeZone: TimeZone = TimeZone.getDefault()): Long {
        val cal = Calendar.getInstance(timeZone).apply {
            firstDayOfWeek = Calendar.MONDAY
            timeInMillis = epochMs
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val dow = cal.get(Calendar.DAY_OF_WEEK)
        val daysUntilMonday = when (dow) {
            Calendar.MONDAY -> 7
            Calendar.TUESDAY -> 6
            Calendar.WEDNESDAY -> 5
            Calendar.THURSDAY -> 4
            Calendar.FRIDAY -> 3
            Calendar.SATURDAY -> 2
            Calendar.SUNDAY -> 1
            else -> 7
        }
        cal.add(Calendar.DAY_OF_MONTH, daysUntilMonday)
        return (cal.timeInMillis - epochMs).coerceAtLeast(0L)
    }

    fun isConsecutiveDay(previousDayKey: Int, currentDayKey: Int, timeZone: TimeZone = TimeZone.getDefault()): Boolean {
        if (previousDayKey <= 0 || currentDayKey <= previousDayKey) return false
        val prev = Calendar.getInstance(timeZone).apply {
            clear()
            set(previousDayKey / 10_000, ((previousDayKey / 100) % 100) - 1, previousDayKey % 100, 12, 0, 0)
        }
        prev.add(Calendar.DAY_OF_MONTH, 1)
        val expectedNext = prev.get(Calendar.YEAR) * 10_000 +
            (prev.get(Calendar.MONTH) + 1) * 100 +
            prev.get(Calendar.DAY_OF_MONTH)
        return expectedNext == currentDayKey
    }

    /**
     * Checks date/week rollover with anti-clock-manipulation monotonic guards.
     * Rolling the clock backwards never resets or regenerates already seen periods.
     */
    fun syncPeriods(
        state: MissionState,
        profile: PlayerProfile,
        nowEpochMs: Long,
        timeZone: TimeZone = TimeZone.getDefault()
    ): MissionState {
        val safeNow = maxOf(nowEpochMs, state.highestSeenEpochMs)
        val todayKey = localDailyKey(safeNow, timeZone)
        val weekKey = localWeeklyKey(safeNow, timeZone)

        var updated = state.copy(highestSeenEpochMs = safeNow)

        if (todayKey > updated.dailyKey) {
            // Preserve streak only if yesterday (or today) had a completed mission
            val keepStreak = updated.lastStreakDayKey == todayKey ||
                isConsecutiveDay(updated.lastStreakDayKey, todayKey, timeZone)
            updated = updated.copy(
                dailyKey = todayKey,
                dailyAnchorStage = profile.maxStage.coerceAtLeast(1L),
                dailyAnchorPrestige = profile.prestigeCount.coerceAtLeast(0L),
                dailyProgress = mapOf("reach_stage" to profile.maxStage.coerceAtLeast(1L).toDouble()),
                streakDays = if (keepStreak) updated.streakDays else 0,
                claimedStreakMilestones = if (keepStreak) updated.claimedStreakMilestones else emptySet()
            )
        }

        if (weekKey > updated.weeklyKey) {
            updated = updated.copy(
                weeklyKey = weekKey,
                weeklyAnchorStage = profile.maxStage.coerceAtLeast(1L),
                weeklyAnchorPrestige = profile.prestigeCount.coerceAtLeast(0L),
                weeklyProgress = mapOf("reach_stage" to profile.maxStage.coerceAtLeast(1L).toDouble())
            )
        }

        return updated
    }

    fun generatePeriodMissions(
        period: MissionPeriod,
        periodKey: Int,
        anchorStage: Long,
        anchorPrestige: Long,
        rewardGoldMult: Double = 1.0,
        rewardGemMult: Double = 1.0
    ): List<GeneratedMission> {
        val safeStage = anchorStage.coerceAtLeast(1L)
        val safePrestige = anchorPrestige.coerceAtLeast(0L)
        val seed = (if (period == MissionPeriod.DAILY) 0x51A7BEEFL else 0x2C9F73E1L) xor
            (periodKey.toLong() * 0x9E3779B9L)
        val rng = DeterministicRng(seed)

        val eligible = MissionCatalog.templates.filter { tpl ->
            (if (period == MissionPeriod.DAILY) tpl.allowDaily else tpl.allowWeekly) &&
                safeStage >= tpl.minStageRequired
        }.toMutableList()

        // Ensure deterministic order across platforms before shuffling
        eligible.sortBy { it.id }

        // Pick 3 distinct metrics so the player never gets two identical tasks in the same period
        val chosen = mutableListOf<MissionTemplate>()
        val usedMetrics = mutableSetOf<MissionMetric>()
        while (chosen.size < 3 && eligible.isNotEmpty()) {
            val idx = rng.nextInt(eligible.size)
            val candidate = eligible.removeAt(idx)
            if (candidate.metric !in usedMetrics) {
                chosen.add(candidate)
                usedMetrics.add(candidate.metric)
            }
        }

        // If minStage filtering made it tight, allow fallback from remaining templates
        if (chosen.size < 3) {
            val fallback = MissionCatalog.templates
                .filter { (if (period == MissionPeriod.DAILY) it.allowDaily else it.allowWeekly) && it.metric !in usedMetrics }
                .sortedBy { it.id }
            for (tpl in fallback) {
                if (chosen.size >= 3) break
                chosen.add(tpl)
                usedMetrics.add(tpl.metric)
            }
        }

        val enemyGold = RpgGameCatalog.enemyForStage(safeStage, safePrestige).goldReward.coerceAtLeast(10.0)
        val periodRewardScale = if (period == MissionPeriod.WEEKLY) 2.2 else 1.0
        val progressionGemBonus = (safeStage / 25L).coerceAtMost(35L) + (safePrestige * 2L).coerceAtMost(25L)
        val safeGoldMult = SafeMath.sanitize(rewardGoldMult, min = 1.0)
        val safeGemMult = SafeMath.sanitize(rewardGemMult, min = 1.0)

        return chosen.map { tpl ->
            val target = computeScaledTarget(tpl, period, safeStage, safePrestige, enemyGold)
            val targetLabel = if (tpl.isGoldTarget) {
                RpgGameCatalog.formatCompactNumber(target)
            } else {
                RpgGameCatalog.formatCompactNumber(target.toLong())
            }
            val goldReward = SafeMath.sanitize(enemyGold * tpl.goldRewardEnemyMult * 0.72 * periodRewardScale * safeGoldMult, min = 24.0)
            val gemReward = ceil((tpl.gemRewardBase * periodRewardScale + progressionGemBonus) * safeGemMult).toLong().coerceAtLeast(10L)
            val shardReward = if (tpl.shardRewardBase > 0.0) {
                SafeMath.sanitize(
                    ceil(tpl.shardRewardBase * (if (period == MissionPeriod.WEEKLY) 1.5 else 1.0) + safePrestige * 0.25),
                    min = 1.0
                )
            } else if (period == MissionPeriod.WEEKLY && safeStage >= 15L) {
                1.0
            } else 0.0

            GeneratedMission(
                instanceKey = "${period.code}_${periodKey}_${tpl.id}",
                templateId = tpl.id,
                period = period,
                title = tpl.title,
                description = String.format(tpl.descriptionPattern, targetLabel),
                metric = tpl.metric,
                target = target,
                goldReward = goldReward,
                gemReward = gemReward,
                shardReward = shardReward,
                isGoldTarget = tpl.isGoldTarget,
                isStageTarget = tpl.isStageTarget,
                titleRes = tpl.titleRes,
                descriptionPatternRes = tpl.descriptionPatternRes,
                targetLabel = targetLabel
            )
        }
    }

    private fun computeScaledTarget(
        tpl: MissionTemplate,
        period: MissionPeriod,
        anchorStage: Long,
        anchorPrestige: Long,
        enemyGold: Double
    ): Double {
        val base = if (period == MissionPeriod.DAILY) tpl.dailyBaseTarget else tpl.weeklyBaseTarget
        return when {
            tpl.isStageTarget -> {
                val delta = ceil(base + (anchorPrestige * tpl.prestigeScaleFactor).coerceAtMost(10.0)).toLong()
                (anchorStage + delta.coerceAtLeast(2L)).toDouble()
            }
            tpl.isGoldTarget -> {
                SafeMath.sanitize(ceil(enemyGold * base * (1.0 + anchorPrestige * 0.15)), min = 150.0)
            }
            else -> {
                val raw = base + anchorStage * tpl.stageScaleFactor + anchorPrestige * tpl.prestigeScaleFactor
                val maxCap = when (tpl.metric) {
                    MissionMetric.WIN_PVP -> if (period == MissionPeriod.DAILY) 3.0 else 15.0
                    MissionMetric.PLAY_PVP -> if (period == MissionPeriod.DAILY) 4.0 else 20.0
                    MissionMetric.ASCEND -> 2.0
                    MissionMetric.ACTIVATE_GOLD_HOUR -> if (period == MissionPeriod.DAILY) 1.0 else 5.0
                    else -> 5000.0
                }
                ceil(raw).coerceIn(1.0, maxCap)
            }
        }
    }

    fun recordProgress(
        state: MissionState,
        metric: MissionMetric,
        delta: Double = 1.0,
        absoluteValue: Double? = null
    ): MissionState {
        if (delta <= 0.0 && absoluteValue == null) return state
        val dailyTplIds = MissionCatalog.templates.filter { it.metric == metric && it.allowDaily }.map { it.id }
        val weeklyTplIds = MissionCatalog.templates.filter { it.metric == metric && it.allowWeekly }.map { it.id }

        val nextDaily = state.dailyProgress.toMutableMap()
        dailyTplIds.forEach { id ->
            val current = nextDaily[id] ?: 0.0
            nextDaily[id] = if (absoluteValue != null) {
                maxOf(current, SafeMath.sanitize(absoluteValue))
            } else {
                SafeMath.sanitize(current + delta)
            }
        }

        val nextWeekly = state.weeklyProgress.toMutableMap()
        weeklyTplIds.forEach { id ->
            val current = nextWeekly[id] ?: 0.0
            nextWeekly[id] = if (absoluteValue != null) {
                maxOf(current, SafeMath.sanitize(absoluteValue))
            } else {
                SafeMath.sanitize(current + delta)
            }
        }

        return state.copy(dailyProgress = nextDaily, weeklyProgress = nextWeekly)
    }

    fun progressFor(state: MissionState, mission: GeneratedMission): Double {
        val map = if (mission.period == MissionPeriod.DAILY) state.dailyProgress else state.weeklyProgress
        return (map[mission.templateId] ?: 0.0).coerceIn(0.0, mission.target)
    }

    fun isMissionClaimed(state: MissionState, mission: GeneratedMission): Boolean =
        mission.instanceKey in state.claimedKeys

    fun isMissionReady(state: MissionState, mission: GeneratedMission): Boolean =
        !isMissionClaimed(state, mission) && progressFor(state, mission) >= mission.target

    fun claimMission(
        state: MissionState,
        mission: GeneratedMission,
        nowEpochMs: Long,
        timeZone: TimeZone = TimeZone.getDefault()
    ): MissionState? {
        if (!isMissionReady(state, mission)) return null
        val safeNow = maxOf(nowEpochMs, state.highestSeenEpochMs)
        val todayKey = localDailyKey(safeNow, timeZone)

        var nextStreak = state.streakDays
        var nextLastStreakDay = state.lastStreakDayKey
        var nextMilestones = state.claimedStreakMilestones
        if (todayKey > state.lastStreakDayKey) {
            if (isConsecutiveDay(state.lastStreakDayKey, todayKey, timeZone)) {
                nextStreak += 1
            } else {
                nextStreak = 1
                nextMilestones = emptySet()
            }
            nextLastStreakDay = todayKey
        } else if (nextStreak <= 0) {
            nextStreak = 1
            nextLastStreakDay = todayKey
        }

        val updatedKeys = (state.claimedKeys + mission.instanceKey).toList().takeLast(60).toSet()
        return state.copy(
            claimedKeys = updatedKeys,
            streakDays = nextStreak,
            lastStreakDayKey = nextLastStreakDay,
            claimedStreakMilestones = nextMilestones,
            highestSeenEpochMs = safeNow
        )
    }

    fun dailyAllClearReward(
        anchorStage: Long,
        anchorPrestige: Long,
        rewardGoldMult: Double = 1.0,
        rewardGemMult: Double = 1.0
    ): Triple<Double, Long, Double> {
        val enemyGold = RpgGameCatalog.enemyForStage(anchorStage, anchorPrestige).goldReward.coerceAtLeast(10.0)
        val gold = SafeMath.sanitize(enemyGold * 12.0 * SafeMath.sanitize(rewardGoldMult, min = 1.0), min = 80.0)
        val gems = ceil((25L + (anchorStage / 20L).coerceAtMost(35L)) * SafeMath.sanitize(rewardGemMult, min = 1.0)).toLong().coerceAtLeast(25L)
        val shards = if (anchorStage >= 15L || anchorPrestige > 0L) (1.0 + anchorPrestige * 0.25) else 0.0
        return Triple(gold, gems, SafeMath.sanitize(ceil(shards)))
    }

    fun isDailyAllClearReady(state: MissionState, dailyMissions: List<GeneratedMission>): Boolean =
        dailyMissions.isNotEmpty() &&
            state.dailyAllClearClaimedKey < state.dailyKey &&
            dailyMissions.all { isMissionClaimed(state, it) }

    fun claimDailyAllClear(state: MissionState, dailyMissions: List<GeneratedMission>): MissionState? {
        if (!isDailyAllClearReady(state, dailyMissions)) return null
        return state.copy(dailyAllClearClaimedKey = state.dailyKey)
    }

    fun readyStreakMilestone(state: MissionState): StreakMilestone? =
        MissionCatalog.streakMilestones.firstOrNull {
            state.streakDays >= it.days && it.days !in state.claimedStreakMilestones
        }

    fun streakRewardGold(milestone: StreakMilestone, anchorStage: Long, anchorPrestige: Long): Double {
        val enemyGold = RpgGameCatalog.enemyForStage(anchorStage, anchorPrestige).goldReward.coerceAtLeast(10.0)
        return SafeMath.sanitize(enemyGold * milestone.goldEnemyMult, min = 150.0)
    }

    fun formatCountdown(millis: Long): String {
        val totalSec = (millis / 1000L).coerceAtLeast(0L)
        val days = totalSec / 86_400L
        val hours = (totalSec % 86_400L) / 3_600L
        val minutes = (totalSec % 3_600L) / 60L
        val seconds = totalSec % 60L
        return if (days > 0L) {
            "${days}g ${hours}h ${minutes}m"
        } else {
            String.format("%02d:%02d:%02d", hours, minutes, seconds)
        }
    }
}
