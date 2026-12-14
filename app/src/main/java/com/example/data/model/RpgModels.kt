package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class HeroClass(
    val displayName: String,
    val title: String,
    val perkDescription: String,
    val tapBonusMultiplier: Double,
    val dpsBonusMultiplier: Double,
    val critBonusPct: Double,
    val goldBonusMultiplier: Double
) {
    VANGUARD(
        displayName = "Avanguardia",
        title = "Cavaliere della Lama Solare",
        perkDescription = "+20% Danno Tocco e +10% DPS Squadra",
        tapBonusMultiplier = 1.20,
        dpsBonusMultiplier = 1.10,
        critBonusPct = 2.0,
        goldBonusMultiplier = 1.0
    ),
    ARCANIST(
        displayName = "Arcanista",
        title = "Tessitore delle Stelle",
        perkDescription = "+30% DPS Squadra Astrale",
        tapBonusMultiplier = 1.0,
        dpsBonusMultiplier = 1.30,
        critBonusPct = 3.0,
        goldBonusMultiplier = 1.0
    ),
    BERSERKER(
        displayName = "Berserker",
        title = "Furia d'Ossidiana",
        perkDescription = "+35% Danno Tocco e +6% Prob. Critica",
        tapBonusMultiplier = 1.35,
        dpsBonusMultiplier = 1.0,
        critBonusPct = 6.0,
        goldBonusMultiplier = 1.0
    ),
    SHADOW(
        displayName = "Ombra",
        title = "Cacciatore del Crepuscolo",
        perkDescription = "+8% Prob. Critica e +20% Oro",
        tapBonusMultiplier = 1.10,
        dpsBonusMultiplier = 1.05,
        critBonusPct = 8.0,
        goldBonusMultiplier = 1.20
    ),
    PALADIN(
        displayName = "Paladino",
        title = "Custode dell'Alba",
        perkDescription = "+15% DPS, +15% Oro e +15% Tocco",
        tapBonusMultiplier = 1.15,
        dpsBonusMultiplier = 1.15,
        critBonusPct = 3.0,
        goldBonusMultiplier = 1.15
    );

    companion object {
        fun fromRaw(raw: String?): HeroClass =
            entries.firstOrNull { it.name == raw } ?: VANGUARD
    }
}

enum class EquipSlot(val displayName: String) {
    WEAPON("Arma"),
    ARMOR("Armatura"),
    AMULET("Amuleto"),
    RING("Anello");

    companion object {
        fun fromRaw(raw: String?): EquipSlot =
            entries.firstOrNull { it.name == raw } ?: WEAPON
    }
}

enum class Rarity(val displayName: String, val statScale: Double, val gemSalvage: Long) {
    COMMON("Comune", 1.0, 4L),
    RARE("Raro", 1.8, 10L),
    EPIC("Epico", 3.2, 22L),
    LEGENDARY("Leggendario", 6.0, 50L);

    companion object {
        fun fromRaw(raw: String?): Rarity =
            entries.firstOrNull { it.name == raw } ?: COMMON
    }
}

@Keep
@IgnoreExtraProperties
data class PlayerProfile(
    val userId: String = "",
    val heroName: String = "Viandante",
    val heroClass: String = HeroClass.VANGUARD.name,
    val level: Long = 1L,
    val stage: Long = 1L,
    val maxStage: Long = 1L,
    val gold: Long = 0L,
    val gems: Long = 50L,
    val astralShards: Long = 0L,
    val prestigeCount: Long = 0L,
    val tapDamageLevel: Long = 1L,
    val critChanceLevel: Long = 0L,
    val goldBonusLevel: Long = 0L,
    val monstersSlain: Long = 0L,
    val bossesSlain: Long = 0L,
    val totalTaps: Long = 0L,
    val itemsForged: Long = 0L,
    val companions: Map<String, Long> = mapOf("kaelen" to 1L),
    val talents: Map<String, Long> = emptyMap(),
    val claimedQuestIds: List<String> = emptyList(),
    val lastActiveEpochMs: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class EquipmentItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val slot: String = EquipSlot.WEAPON.name,
    val rarity: String = Rarity.COMMON.name,
    val upgradeLevel: Long = 1L,
    val atkBonus: Long = 0L,
    val dpsMultiplierPct: Long = 0L,
    val critBonusPct: Long = 0L,
    val goldBonusPct: Long = 0L,
    val equipped: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val heroName: String = "",
    val heroClass: String = HeroClass.VANGUARD.name,
    val maxStage: Long = 1L,
    val totalPower: Long = 10L,
    val prestigeCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
