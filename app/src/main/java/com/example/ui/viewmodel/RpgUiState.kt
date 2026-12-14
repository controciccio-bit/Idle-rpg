package com.example.ui.viewmodel

import com.example.data.model.ComputedStats
import com.example.data.model.EnemyTemplate
import com.example.data.model.EquipmentItem
import com.example.data.model.LeaderboardEntry
import com.example.data.model.PlayerProfile
import com.example.data.model.RpgGameCatalog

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

data class FloatingDamage(
    val id: Long,
    val amount: Long,
    val isCrit: Boolean,
    val offsetXFraction: Float,
    val offsetYFraction: Float,
    val createdAtMs: Long,
    val customLabel: String? = null
)

data class OfflineEarningsReport(
    val elapsedMinutes: Long,
    val goldEarned: Long,
    val monstersDefeated: Long
)

data class CombatState(
    val enemy: EnemyTemplate = RpgGameCatalog.enemyForStage(1L),
    val currentHp: Long = 35L,
    val bossTimerRemainingSec: Float = 30f,
    val bossTimerMaxSec: Float = 30f,
    val isFarmingMode: Boolean = false,
    val hitPulseToken: Long = 0L,
    val enemySlainToken: Long = 0L,
    val lastSlashAngleDeg: Float = 35f,
    val comboCount: Int = 0,
    val lastComboAtMs: Long = 0L,
    val bossTelegraphActive: Boolean = false,
    val bossTelegraphProgress: Float = 0f,
    val bossTelegraphCooldownSec: Float = 6f,
    val floatingDamages: List<FloatingDamage> = emptyList(),
    val skillRemainingSec: Map<ActiveSkill, Float> = emptyMap(),
    val skillCooldownSec: Map<ActiveSkill, Float> = emptyMap()
) {
    val comboMultiplier: Float
        get() = (1f + (comboCount.coerceAtMost(24) * 0.05f))
}

data class RpgDashboardData(
    val profile: PlayerProfile,
    val stats: ComputedStats,
    val equipment: List<EquipmentItem>,
    val leaderboard: List<LeaderboardEntry>
)
