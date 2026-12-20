package com.aistudio.aethelgard.kxrqzp.data.model

import androidx.annotation.StringRes
import com.aistudio.aethelgard.kxrqzp.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.pow

data class LoginRewardDay(
    val dayIndex: Int,
    @StringRes val titleRes: Int,
    val gems: Long,
    val astralShards: Double,
    val gold: Double,
    val rewardRarity: Rarity?
)

object LoginCalendarCatalog {
    val rewards: List<LoginRewardDay> = listOf(
        LoginRewardDay(1, R.string.login_day_1, gems = 25L, astralShards = 0.0, gold = 25000.0, rewardRarity = null),
        LoginRewardDay(2, R.string.login_day_2, gems = 0L, astralShards = 15.0, gold = 50000.0, rewardRarity = null),
        LoginRewardDay(3, R.string.login_day_3, gems = 40L, astralShards = 0.0, gold = 100000.0, rewardRarity = null),
        LoginRewardDay(4, R.string.login_day_4, gems = 20L, astralShards = 10.0, gold = 150000.0, rewardRarity = Rarity.RARE),
        LoginRewardDay(5, R.string.login_day_5, gems = 60L, astralShards = 25.0, gold = 300000.0, rewardRarity = null),
        LoginRewardDay(6, R.string.login_day_6, gems = 30L, astralShards = 20.0, gold = 500000.0, rewardRarity = Rarity.EPIC),
        LoginRewardDay(7, R.string.login_day_7, gems = 100L, astralShards = 50.0, gold = 1000000.0, rewardRarity = Rarity.LEGENDARY)
    )

    fun todayDateKey(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date())
    }
}

data class LoreEntryDef(
    val id: String,
    val unlockStage: Long,
    val unlockPrestige: Long,
    @StringRes val titleRes: Int,
    @StringRes val bodyRes: Int
)

object LoreCatalog {
    val entries: List<LoreEntryDef> = listOf(
        LoreEntryDef("lore_awakening", 1L, 0L, R.string.lore_awakening_title, R.string.lore_awakening_body),
        LoreEntryDef("lore_sun_blade", 10L, 0L, R.string.lore_sun_blade_title, R.string.lore_sun_blade_body),
        LoreEntryDef("lore_astral_rift", 25L, 0L, R.string.lore_astral_rift_title, R.string.lore_astral_rift_body),
        LoreEntryDef("lore_companions", 40L, 0L, R.string.lore_companions_title, R.string.lore_companions_body),
        LoreEntryDef("lore_ascension", 50L, 1L, R.string.lore_ascension_title, R.string.lore_ascension_body),
        LoreEntryDef("lore_titan_fall", 75L, 1L, R.string.lore_titan_fall_title, R.string.lore_titan_fall_body),
        LoreEntryDef("lore_chrono_frost", 100L, 2L, R.string.lore_chrono_frost_title, R.string.lore_chrono_frost_body),
        LoreEntryDef("lore_golden_spire", 150L, 3L, R.string.lore_golden_spire_title, R.string.lore_golden_spire_body)
    )

    fun checkUnlocks(maxStage: Long, prestigeCount: Long, currentUnlocked: List<String>): List<String> {
        val unlocked = currentUnlocked.toMutableSet()
        for (entry in entries) {
            if (maxStage >= entry.unlockStage && prestigeCount >= entry.unlockPrestige) {
                unlocked.add(entry.id)
            }
        }
        return unlocked.toList()
    }
}

object EndlessTowerCatalog {
    const val MAX_FLOOR = 50L

    fun floorBossHp(floor: Long): Double {
        val f = floor.coerceIn(1L, MAX_FLOOR).toDouble()
        return SafeMath.sanitize(1200.0 * 1.18.pow(f - 1.0), min = 1200.0)
    }

    fun floorGoldReward(floor: Long): Double {
        val f = floor.coerceIn(1L, MAX_FLOOR).toDouble()
        return SafeMath.sanitize(350.0 * 1.15.pow(f - 1.0), min = 350.0)
    }

    fun floorGemReward(floor: Long): Long {
        return if (floor % 5L == 0L) (floor / 5L * 15L).coerceAtMost(250L) else 5L
    }

    fun floorShardReward(floor: Long): Double {
        return if (floor % 10L == 0L) (floor / 10L * 10.0).coerceAtMost(100.0) else 2.0
    }
}
