package com.aistudio.aethelgard.kxrqzp.ui.viewmodel

import androidx.annotation.StringRes
import com.aistudio.aethelgard.kxrqzp.R
import com.aistudio.aethelgard.kxrqzp.data.model.ActiveWeeklyEvent
import com.aistudio.aethelgard.kxrqzp.data.model.BossPhase
import com.aistudio.aethelgard.kxrqzp.data.model.ComputedStats
import com.aistudio.aethelgard.kxrqzp.data.model.EnemyBehavior
import com.aistudio.aethelgard.kxrqzp.data.model.EnemyTemplate
import com.aistudio.aethelgard.kxrqzp.data.model.EquipBestChange
import com.aistudio.aethelgard.kxrqzp.data.model.EquipmentItem
import com.aistudio.aethelgard.kxrqzp.data.model.GeneratedMission
import com.aistudio.aethelgard.kxrqzp.data.model.LeaderboardEntry
import com.aistudio.aethelgard.kxrqzp.data.model.ObjectiveDef
import com.aistudio.aethelgard.kxrqzp.data.model.PlayerProfile
import com.aistudio.aethelgard.kxrqzp.data.model.PvpOpponent
import com.aistudio.aethelgard.kxrqzp.data.model.PvpRules
import com.aistudio.aethelgard.kxrqzp.data.model.RpgGameCatalog
import com.aistudio.aethelgard.kxrqzp.data.model.SyncStatus
import com.aistudio.aethelgard.kxrqzp.data.model.TutorialStep
import com.aistudio.aethelgard.kxrqzp.ui.feedback.SfxType

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class ActiveSkill(
    val title: String,
    val description: String,
    val durationSec: Int,
    val cooldownSec: Int,
    val unlockStage: Long,
    @StringRes val titleRes: Int,
    @StringRes val descRes: Int,
    @StringRes val pvpDescRes: Int
) {
    SOLAR_SLASH("Fendente Solare", "Infligge 15x Danno Tocco immediato", 0, 12, 1L, R.string.skill_solar_slash_title, R.string.skill_solar_slash_desc, R.string.skill_pvp_solar_desc),
    CRIMSON_FURY("Furia Cremisi", "+35% Prob. Critica e 2x DPS per 10s", 10, 25, 1L, R.string.skill_crimson_fury_title, R.string.skill_crimson_fury_desc, R.string.skill_pvp_crimson_desc),
    GOLD_RAIN("Pioggia d'Oro", "+150% Oro ottenuto per 15s", 15, 35, 1L, R.string.skill_gold_rain_title, R.string.skill_gold_rain_desc, R.string.skill_pvp_gold_desc),
    AEGIS_WARD("Egida Solare", "Blocca frenesia e dimezza rigenerazione/corazza per 8s", 8, 28, 10L, R.string.skill_aegis_ward_title, R.string.skill_aegis_ward_desc, R.string.skill_pvp_aegis_desc),
    RALLY_HYMN("Inno di Guerra", "+65% DPS compagni per 10s e -3s ricariche", 10, 30, 20L, R.string.skill_rally_hymn_title, R.string.skill_rally_hymn_desc, R.string.skill_pvp_rally_desc),
    SOUL_EXECUTE("Esecuzione dell'Anima", "14x Tocco (28x se HP nemico < 35%)", 0, 22, 35L, R.string.skill_soul_execute_title, R.string.skill_soul_execute_desc, R.string.skill_pvp_execute_desc),
    CHRONO_FROST("Gelo Temporale", "Rallenta timer boss e ricarica scudi del 50% per 8s", 8, 32, 50L, R.string.skill_chrono_frost_title, R.string.skill_chrono_frost_desc, R.string.skill_pvp_chrono_desc);

    companion object {
        fun fromRaw(raw: String?): ActiveSkill =
            entries.firstOrNull { it.name == raw } ?: SOLAR_SLASH
    }
}

data class FeedbackEvent(
    val sfx: SfxType,
    val haptic: Boolean = false,
    val heavyHaptic: Boolean = false,
    val hitStop: Boolean = false
)

data class FloatingDamage(
    val id: Long,
    val amount: Double,
    val isCrit: Boolean,
    val offsetXFraction: Float,
    val offsetYFraction: Float,
    val createdAtMs: Long,
    val customLabel: String? = null
)

data class OfflineEarningsReport(
    val elapsedMinutes: Long,
    val goldEarned: Double,
    val monstersDefeated: Long,
    val stage: Long = 1L,
    val itemsFoundNames: List<String> = emptyList()
)

data class EquipmentMigrationReport(
    val itemsAdjusted: Int,
    val maxOldLevel: Long,
    val maxNewLevel: Long,
    val gemsGranted: Long,
    val shardsGranted: Double,
    val powerBefore: Double,
    val powerAfter: Double
)

data class StageRescaleReport(
    val stageBefore: Long,
    val stageAfter: Long,
    val killTimeBeforeSec: Double,
    val killTimeAfterSec: Double,
    val gemsGranted: Long,
    val shardsGranted: Double,
    val powerBefore: Double,
    val powerAfter: Double
)

data class EquipBestReport(
    val changes: List<EquipBestChange>
)

data class ClaimAllReport(
    val missionsClaimed: Int,
    val achievementsClaimed: Int,
    val goldGained: Double,
    val gemsGained: Long,
    val shardsGained: Double
)

data class ObjectiveSnapshot(
    val objective: ObjectiveDef,
    val current: Long,
    val isReady: Boolean
)

data class PvpBattleOutcome(
    val opponent: PvpOpponent,
    val victory: Boolean,
    val reason: String,
    val deltaPoints: Long,
    val newArenaPoints: Long,
    val goldEarned: Double,
    val gemsEarned: Long,
    val playerHpPct: Float,
    val opponentHpPct: Float
)

data class PvpBattleState(
    val isActive: Boolean = false,
    val opponent: PvpOpponent? = null,
    val playerMaxHp: Double = 320.0,
    val playerHp: Double = 320.0,
    val opponentMaxHp: Double = 320.0,
    val opponentHp: Double = 320.0,
    val timeRemainingSec: Float = PvpRules.MATCH_DURATION_SEC,
    val ghostSkillCooldownSec: Float = 8f,
    val ghostTelegraphActive: Boolean = false,
    val playerShieldRemainingSec: Float = 0f,
    val enemySlowRemainingSec: Float = 0f,
    val hitPulseToken: Long = 0L,
    val heavyHitToken: Long = 0L,
    val lastSlashAngleDeg: Float = 35f,
    val floatingDamages: List<FloatingDamage> = emptyList(),
    val skillRemainingSec: Map<ActiveSkill, Float> = emptyMap(),
    val skillCooldownSec: Map<ActiveSkill, Float> = emptyMap(),
    val lastOutcome: PvpBattleOutcome? = null
)

data class CombatState(
    val enemy: EnemyTemplate = RpgGameCatalog.enemyForStage(1L),
    val currentHp: Double = 35.0,
    val bossTimerRemainingSec: Float = 30f,
    val bossTimerMaxSec: Float = 30f,
    val bossShieldRemainingSec: Float = 0f,
    val bossShieldCooldownSec: Float = 0f,
    val isFarmingMode: Boolean = false,
    val lastBossDefeatStage: Long? = null,
    val hitPulseToken: Long = 0L,
    val heavyHitToken: Long = 0L,
    val enemySlainToken: Long = 0L,
    val lastSlashAngleDeg: Float = 35f,
    val comboCount: Int = 0,
    val lastComboAtMs: Long = 0L,
    val bossTelegraphActive: Boolean = false,
    val bossTelegraphProgress: Float = 0f,
    val bossTelegraphCooldownSec: Float = 6f,
    val enemyBehavior: EnemyBehavior = EnemyBehavior.NORMAL,
    val bossPhase: BossPhase = BossPhase.PHASE_1,
    val phaseBanner: BossPhase? = null,
    val phaseBannerUntilMs: Long = 0L,
    val floatingDamages: List<FloatingDamage> = emptyList(),
    val skillRemainingSec: Map<ActiveSkill, Float> = emptyMap(),
    val skillCooldownSec: Map<ActiveSkill, Float> = emptyMap(),
    val dailyGoldEventRemainingSec: Long = 0L,
    val dailyGoldEventAvailableToday: Boolean = true
) {
    val comboMultiplier: Float
        get() = (1f + (comboCount.coerceAtMost(24) * 0.05f))
}

data class RpgDashboardData(
    val profile: PlayerProfile,
    val stats: ComputedStats,
    val equipment: List<EquipmentItem>,
    val leaderboard: List<LeaderboardEntry>,
    val syncStatus: SyncStatus = SyncStatus.LOCAL_PENDING,
    val activeTutorialStep: TutorialStep? = null,
    val tutorialTapCount: Int = 0,
    val currentObjective: ObjectiveSnapshot? = null,
    val dailyMissions: List<GeneratedMission> = emptyList(),
    val weeklyMissions: List<GeneratedMission> = emptyList(),
    val dailyResetInMs: Long = 0L,
    val weeklyResetInMs: Long = 0L,
    val claimableMissionCount: Int = 0,
    val claimableAchievementCount: Int = 0,
    val activeWeeklyEvent: ActiveWeeklyEvent = ActiveWeeklyEvent(),
    val pvpOpponents: List<PvpOpponent> = emptyList(),
    val pvpChargesAvailable: Int = PvpRules.MAX_CHARGES,
    val pvpNextChargeInMs: Long = 0L,
    val pvpSeasonRewardReady: Boolean = false,
    val isGuest: Boolean = false,
    val shouldPromptGoogleLink: Boolean = false
)
