package com.aistudio.aethelgard.kxrqzp.ui.viewmodel

import com.aistudio.aethelgard.kxrqzp.data.model.ComputedStats
import com.aistudio.aethelgard.kxrqzp.data.model.EnemyTemplate
import com.aistudio.aethelgard.kxrqzp.data.model.EquipmentItem
import com.aistudio.aethelgard.kxrqzp.data.model.LeaderboardEntry
import com.aistudio.aethelgard.kxrqzp.data.model.ObjectiveDef
import com.aistudio.aethelgard.kxrqzp.data.model.PlayerProfile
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
    val cooldownSec: Int
) {
    SOLAR_SLASH("Fendente Solare", "Infligge 15x Danno Tocco immediato", 0, 12),
    CRIMSON_FURY("Furia Cremisi", "+35% Prob. Critica e 2x DPS per 10s", 10, 25),
    GOLD_RAIN("Pioggia d'Oro", "+150% Oro ottenuto per 15s", 15, 35)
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
    val monstersDefeated: Long
)

data class ObjectiveSnapshot(
    val objective: ObjectiveDef,
    val current: Long,
    val isReady: Boolean
)

data class CombatState(
    val enemy: EnemyTemplate = RpgGameCatalog.enemyForStage(1L),
    val currentHp: Double = 35.0,
    val bossTimerRemainingSec: Float = 30f,
    val bossTimerMaxSec: Float = 30f,
    val bossShieldRemainingSec: Float = 0f,
    val isFarmingMode: Boolean = false,
    val hitPulseToken: Long = 0L,
    val heavyHitToken: Long = 0L,
    val enemySlainToken: Long = 0L,
    val lastSlashAngleDeg: Float = 35f,
    val comboCount: Int = 0,
    val lastComboAtMs: Long = 0L,
    val bossTelegraphActive: Boolean = false,
    val bossTelegraphProgress: Float = 0f,
    val bossTelegraphCooldownSec: Float = 6f,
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
    val currentObjective: ObjectiveSnapshot? = null
)
