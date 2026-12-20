package com.aistudio.aethelgard.kxrqzp.data.model

import androidx.annotation.StringRes
import com.aistudio.aethelgard.kxrqzp.R
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.roundToLong

enum class AchievementCategory(@StringRes val labelRes: Int) {
    COMBAT(R.string.ach_cat_combat),
    FORGE(R.string.ach_cat_forge),
    ASCENSION(R.string.ach_cat_ascension),
    MISSIONS(R.string.ach_cat_missions),
    PVP(R.string.ach_cat_pvp),
    BIOMES(R.string.ach_cat_biomes)
}

data class AchievementDef(
    val id: String,
    val category: AchievementCategory,
    @StringRes val titleRes: Int,
    @StringRes val descRes: Int,
    val target: Long,
    val gemReward: Long,
    val shardReward: Double = 0.0,
    val progressExtractor: (PlayerProfile) -> Long
)

object AchievementCatalog {
    const val MAX_CLAIMED_CAP = 60

    // 42 permanent achievements (7 per category across 6 categories)
    val achievements: List<AchievementDef> = listOf(
        // --- 1. COMBAT (7) ---
        AchievementDef(
            id = "ach_c_taps_100",
            category = AchievementCategory.COMBAT,
            titleRes = R.string.ach_c_taps_100_t,
            descRes = R.string.ach_c_taps_100_d,
            target = 100L,
            gemReward = 15L
        ) { it.totalTaps },
        AchievementDef(
            id = "ach_c_taps_1000",
            category = AchievementCategory.COMBAT,
            titleRes = R.string.ach_c_taps_1000_t,
            descRes = R.string.ach_c_taps_1000_d,
            target = 1_000L,
            gemReward = 35L
        ) { it.totalTaps },
        AchievementDef(
            id = "ach_c_taps_5000",
            category = AchievementCategory.COMBAT,
            titleRes = R.string.ach_c_taps_5000_t,
            descRes = R.string.ach_c_taps_5000_d,
            target = 5_000L,
            gemReward = 75L,
            shardReward = 1.0
        ) { it.totalTaps },
        AchievementDef(
            id = "ach_c_slay_50",
            category = AchievementCategory.COMBAT,
            titleRes = R.string.ach_c_slay_50_t,
            descRes = R.string.ach_c_slay_50_d,
            target = 50L,
            gemReward = 20L
        ) { it.monstersSlain },
        AchievementDef(
            id = "ach_c_slay_500",
            category = AchievementCategory.COMBAT,
            titleRes = R.string.ach_c_slay_500_t,
            descRes = R.string.ach_c_slay_500_d,
            target = 500L,
            gemReward = 50L
        ) { it.monstersSlain },
        AchievementDef(
            id = "ach_c_slay_2500",
            category = AchievementCategory.COMBAT,
            titleRes = R.string.ach_c_slay_2500_t,
            descRes = R.string.ach_c_slay_2500_d,
            target = 2_500L,
            gemReward = 110L,
            shardReward = 2.0
        ) { it.monstersSlain },
        AchievementDef(
            id = "ach_c_boss_25",
            category = AchievementCategory.COMBAT,
            titleRes = R.string.ach_c_boss_25_t,
            descRes = R.string.ach_c_boss_25_d,
            target = 25L,
            gemReward = 80L,
            shardReward = 2.0
        ) { it.bossesSlain },

        // --- 2. FORGE (7) ---
        AchievementDef(
            id = "ach_f_forge_1",
            category = AchievementCategory.FORGE,
            titleRes = R.string.ach_f_forge_1_t,
            descRes = R.string.ach_f_forge_1_d,
            target = 1L,
            gemReward = 15L
        ) { it.itemsForged },
        AchievementDef(
            id = "ach_f_forge_10",
            category = AchievementCategory.FORGE,
            titleRes = R.string.ach_f_forge_10_t,
            descRes = R.string.ach_f_forge_10_d,
            target = 10L,
            gemReward = 35L
        ) { it.itemsForged },
        AchievementDef(
            id = "ach_f_forge_30",
            category = AchievementCategory.FORGE,
            titleRes = R.string.ach_f_forge_30_t,
            descRes = R.string.ach_f_forge_30_d,
            target = 30L,
            gemReward = 70L,
            shardReward = 1.0
        ) { it.itemsForged },
        AchievementDef(
            id = "ach_f_forge_100",
            category = AchievementCategory.FORGE,
            titleRes = R.string.ach_f_forge_100_t,
            descRes = R.string.ach_f_forge_100_d,
            target = 100L,
            gemReward = 140L,
            shardReward = 3.0
        ) { it.itemsForged },
        AchievementDef(
            id = "ach_f_tap_lv25",
            category = AchievementCategory.FORGE,
            titleRes = R.string.ach_f_tap_lv25_t,
            descRes = R.string.ach_f_tap_lv25_d,
            target = 25L,
            gemReward = 45L
        ) { it.tapDamageLevel },
        AchievementDef(
            id = "ach_f_crit_lv10",
            category = AchievementCategory.FORGE,
            titleRes = R.string.ach_f_crit_lv10_t,
            descRes = R.string.ach_f_crit_lv10_d,
            target = 10L,
            gemReward = 55L
        ) { it.critChanceLevel },
        AchievementDef(
            id = "ach_f_gold_lv20",
            category = AchievementCategory.FORGE,
            titleRes = R.string.ach_f_gold_lv20_t,
            descRes = R.string.ach_f_gold_lv20_d,
            target = 20L,
            gemReward = 55L
        ) { it.goldBonusLevel },

        // --- 3. ASCENSION (7) ---
        AchievementDef(
            id = "ach_a_prestige_1",
            category = AchievementCategory.ASCENSION,
            titleRes = R.string.ach_a_prestige_1_t,
            descRes = R.string.ach_a_prestige_1_d,
            target = 1L,
            gemReward = 60L,
            shardReward = 1.0
        ) { it.prestigeCount },
        AchievementDef(
            id = "ach_a_prestige_3",
            category = AchievementCategory.ASCENSION,
            titleRes = R.string.ach_a_prestige_3_t,
            descRes = R.string.ach_a_prestige_3_d,
            target = 3L,
            gemReward = 110L,
            shardReward = 3.0
        ) { it.prestigeCount },
        AchievementDef(
            id = "ach_a_prestige_7",
            category = AchievementCategory.ASCENSION,
            titleRes = R.string.ach_a_prestige_7_t,
            descRes = R.string.ach_a_prestige_7_d,
            target = 7L,
            gemReward = 180L,
            shardReward = 6.0
        ) { it.prestigeCount },
        AchievementDef(
            id = "ach_a_prestige_15",
            category = AchievementCategory.ASCENSION,
            titleRes = R.string.ach_a_prestige_15_t,
            descRes = R.string.ach_a_prestige_15_d,
            target = 15L,
            gemReward = 300L,
            shardReward = 12.0
        ) { it.prestigeCount },
        AchievementDef(
            id = "ach_a_shards_10",
            category = AchievementCategory.ASCENSION,
            titleRes = R.string.ach_a_shards_10_t,
            descRes = R.string.ach_a_shards_10_d,
            target = 10L,
            gemReward = 50L
        ) { SafeMath.sanitize(it.astralShards).toLong() },
        AchievementDef(
            id = "ach_a_shards_100",
            category = AchievementCategory.ASCENSION,
            titleRes = R.string.ach_a_shards_100_t,
            descRes = R.string.ach_a_shards_100_d,
            target = 100L,
            gemReward = 140L,
            shardReward = 4.0
        ) { SafeMath.sanitize(it.astralShards).toLong() },
        AchievementDef(
            id = "ach_a_talents_15",
            category = AchievementCategory.ASCENSION,
            titleRes = R.string.ach_a_talents_15_t,
            descRes = R.string.ach_a_talents_15_d,
            target = 15L,
            gemReward = 90L,
            shardReward = 3.0
        ) { it.talents.values.sum() },

        // --- 4. MISSIONS (7) ---
        AchievementDef(
            id = "ach_m_quests_3",
            category = AchievementCategory.MISSIONS,
            titleRes = R.string.ach_m_quests_3_t,
            descRes = R.string.ach_m_quests_3_d,
            target = 3L,
            gemReward = 30L
        ) { it.claimedQuestIds.size.toLong() },
        AchievementDef(
            id = "ach_m_quests_8",
            category = AchievementCategory.MISSIONS,
            titleRes = R.string.ach_m_quests_8_t,
            descRes = R.string.ach_m_quests_8_d,
            target = 8L,
            gemReward = 90L,
            shardReward = 2.0
        ) { it.claimedQuestIds.size.toLong() },
        AchievementDef(
            id = "ach_m_streak_3",
            category = AchievementCategory.MISSIONS,
            titleRes = R.string.ach_m_streak_3_t,
            descRes = R.string.ach_m_streak_3_d,
            target = 3L,
            gemReward = 40L
        ) { it.missionState.streakDays.toLong() },
        AchievementDef(
            id = "ach_m_streak_7",
            category = AchievementCategory.MISSIONS,
            titleRes = R.string.ach_m_streak_7_t,
            descRes = R.string.ach_m_streak_7_d,
            target = 7L,
            gemReward = 90L,
            shardReward = 2.0
        ) { it.missionState.streakDays.toLong() },
        AchievementDef(
            id = "ach_m_streak_14",
            category = AchievementCategory.MISSIONS,
            titleRes = R.string.ach_m_streak_14_t,
            descRes = R.string.ach_m_streak_14_d,
            target = 14L,
            gemReward = 180L,
            shardReward = 5.0
        ) { it.missionState.streakDays.toLong() },
        AchievementDef(
            id = "ach_m_daily_clear",
            category = AchievementCategory.MISSIONS,
            titleRes = R.string.ach_m_daily_clear_t,
            descRes = R.string.ach_m_daily_clear_d,
            target = 1L,
            gemReward = 35L
        ) { if (it.missionState.dailyAllClearClaimedKey > 0) 1L else 0L },
        AchievementDef(
            id = "ach_m_squad_5",
            category = AchievementCategory.MISSIONS,
            titleRes = R.string.ach_m_squad_5_t,
            descRes = R.string.ach_m_squad_5_d,
            target = 5L,
            gemReward = 75L,
            shardReward = 1.0
        ) { it.companions.count { entry -> entry.value > 0L }.toLong() },

        // --- 5. PVP (7) ---
        AchievementDef(
            id = "ach_p_duels_1",
            category = AchievementCategory.PVP,
            titleRes = R.string.ach_p_duels_1_t,
            descRes = R.string.ach_p_duels_1_d,
            target = 1L,
            gemReward = 25L
        ) { it.pvpState.wins + it.pvpState.losses },
        AchievementDef(
            id = "ach_p_duels_25",
            category = AchievementCategory.PVP,
            titleRes = R.string.ach_p_duels_25_t,
            descRes = R.string.ach_p_duels_25_d,
            target = 25L,
            gemReward = 65L,
            shardReward = 1.0
        ) { it.pvpState.wins + it.pvpState.losses },
        AchievementDef(
            id = "ach_p_wins_5",
            category = AchievementCategory.PVP,
            titleRes = R.string.ach_p_wins_5_t,
            descRes = R.string.ach_p_wins_5_d,
            target = 5L,
            gemReward = 40L
        ) { it.pvpState.wins },
        AchievementDef(
            id = "ach_p_wins_20",
            category = AchievementCategory.PVP,
            titleRes = R.string.ach_p_wins_20_t,
            descRes = R.string.ach_p_wins_20_d,
            target = 20L,
            gemReward = 95L,
            shardReward = 2.0
        ) { it.pvpState.wins },
        AchievementDef(
            id = "ach_p_wins_50",
            category = AchievementCategory.PVP,
            titleRes = R.string.ach_p_wins_50_t,
            descRes = R.string.ach_p_wins_50_d,
            target = 50L,
            gemReward = 180L,
            shardReward = 5.0
        ) { it.pvpState.wins },
        AchievementDef(
            id = "ach_p_league_gold",
            category = AchievementCategory.PVP,
            titleRes = R.string.ach_p_league_gold_t,
            descRes = R.string.ach_p_league_gold_d,
            target = 600L,
            gemReward = 85L,
            shardReward = 2.0
        ) { it.pvpState.arenaPoints },
        AchievementDef(
            id = "ach_p_league_diamond",
            category = AchievementCategory.PVP,
            titleRes = R.string.ach_p_league_diamond_t,
            descRes = R.string.ach_p_league_diamond_d,
            target = 1_500L,
            gemReward = 175L,
            shardReward = 5.0
        ) { it.pvpState.arenaPoints },

        // --- 6. BIOMES (7) ---
        AchievementDef(
            id = "ach_b_whisper_boss",
            category = AchievementCategory.BIOMES,
            titleRes = R.string.ach_b_whisper_boss_t,
            descRes = R.string.ach_b_whisper_boss_d,
            target = 5L,
            gemReward = 30L
        ) { it.maxStage },
        AchievementDef(
            id = "ach_b_obsidian",
            category = AchievementCategory.BIOMES,
            titleRes = R.string.ach_b_obsidian_t,
            descRes = R.string.ach_b_obsidian_d,
            target = 26L,
            gemReward = 50L
        ) { it.maxStage },
        AchievementDef(
            id = "ach_b_fire",
            category = AchievementCategory.BIOMES,
            titleRes = R.string.ach_b_fire_t,
            descRes = R.string.ach_b_fire_d,
            target = 51L,
            gemReward = 80L,
            shardReward = 1.0
        ) { it.maxStage },
        AchievementDef(
            id = "ach_b_frost",
            category = AchievementCategory.BIOMES,
            titleRes = R.string.ach_b_frost_t,
            descRes = R.string.ach_b_frost_d,
            target = 76L,
            gemReward = 120L,
            shardReward = 2.0
        ) { it.maxStage },
        AchievementDef(
            id = "ach_b_abyss",
            category = AchievementCategory.BIOMES,
            titleRes = R.string.ach_b_abyss_t,
            descRes = R.string.ach_b_abyss_d,
            target = 101L,
            gemReward = 170L,
            shardReward = 4.0
        ) { it.maxStage },
        AchievementDef(
            id = "ach_b_cycle2",
            category = AchievementCategory.BIOMES,
            titleRes = R.string.ach_b_cycle2_t,
            descRes = R.string.ach_b_cycle2_d,
            target = 126L,
            gemReward = 240L,
            shardReward = 6.0
        ) { it.maxStage },
        AchievementDef(
            id = "ach_b_cycle3",
            category = AchievementCategory.BIOMES,
            titleRes = R.string.ach_b_cycle3_t,
            descRes = R.string.ach_b_cycle3_d,
            target = 251L,
            gemReward = 380L,
            shardReward = 12.0
        ) { it.maxStage }
    )

    fun isReady(profile: PlayerProfile, def: AchievementDef): Boolean =
        def.id !in profile.claimedAchievementIds && def.progressExtractor(profile) >= def.target

    fun claimableCount(profile: PlayerProfile): Int =
        achievements.count { isReady(profile, it) }
}

enum class WeeklyEventType(
    @StringRes val nameRes: Int,
    @StringRes val descRes: Int,
    val accentHex: Long
) {
    GOLD_TIDE(
        nameRes = R.string.weekly_event_gold_tide_name,
        descRes = R.string.weekly_event_gold_tide_desc,
        accentHex = 0xFFFFCA3A
    ),
    BLOOD_MOON(
        nameRes = R.string.weekly_event_blood_moon_name,
        descRes = R.string.weekly_event_blood_moon_desc,
        accentHex = 0xFFEA4760
    ),
    MASTER_FORGE(
        nameRes = R.string.weekly_event_master_forge_name,
        descRes = R.string.weekly_event_master_forge_desc,
        accentHex = 0xFF47C2F5
    ),
    ASTRAL_RIFT(
        nameRes = R.string.weekly_event_astral_rift_name,
        descRes = R.string.weekly_event_astral_rift_desc,
        accentHex = 0xFFC084FC
    ),
    ARENA_FURY(
        nameRes = R.string.weekly_event_arena_fury_name,
        descRes = R.string.weekly_event_arena_fury_desc,
        accentHex = 0xFF1CB885
    )
}

data class ActiveWeeklyEvent(
    val type: WeeklyEventType = WeeklyEventType.GOLD_TIDE,
    val weeklyKey: Int = 0,
    val remainingMs: Long = 0L
)

object WeeklyEventEngine {
    private const val DAY_MS = 86_400_000.0

    fun sequentialWeekIndex(epochMs: Long, timeZone: TimeZone = TimeZone.getDefault()): Long {
        val currentMonday = Calendar.getInstance(timeZone).apply {
            firstDayOfWeek = Calendar.MONDAY
            timeInMillis = epochMs
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        }
        val anchorMonday = Calendar.getInstance(timeZone).apply {
            clear()
            set(1970, Calendar.JANUARY, 5, 12, 0, 0)
        }
        val daysBetween = ((currentMonday.timeInMillis - anchorMonday.timeInMillis) / DAY_MS).roundToLong()
        return daysBetween / 7L
    }

    fun activeEventForEpoch(
        epochMs: Long,
        timeZone: TimeZone = TimeZone.getDefault()
    ): ActiveWeeklyEvent {
        val weekKey = MissionEngine.localWeeklyKey(epochMs, timeZone)
        val seqIdx = sequentialWeekIndex(epochMs, timeZone)
        val types = WeeklyEventType.entries
        val slot = Math.floorMod(seqIdx, types.size.toLong()).toInt()
        val remaining = MissionEngine.millisUntilNextWeeklyReset(epochMs, timeZone)
        return ActiveWeeklyEvent(
            type = types[slot],
            weeklyKey = weekKey,
            remainingMs = remaining
        )
    }
}
