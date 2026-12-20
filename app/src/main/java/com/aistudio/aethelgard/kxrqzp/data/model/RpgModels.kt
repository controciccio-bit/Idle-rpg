package com.aistudio.aethelgard.kxrqzp.data.model

import androidx.annotation.Keep
import androidx.annotation.StringRes
import com.aistudio.aethelgard.kxrqzp.R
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
    val goldBonusMultiplier: Double,
    @StringRes val nameRes: Int,
    @StringRes val titleRes: Int,
    @StringRes val perkRes: Int
) {
    VANGUARD(
        displayName = "Avanguardia",
        title = "Cavaliere della Lama Solare",
        perkDescription = "+20% Danno Tocco e +10% DPS Squadra",
        tapBonusMultiplier = 1.20,
        dpsBonusMultiplier = 1.10,
        critBonusPct = 2.0,
        goldBonusMultiplier = 1.0,
        nameRes = R.string.class_vanguard_name,
        titleRes = R.string.class_vanguard_title,
        perkRes = R.string.class_vanguard_perk
    ),
    ARCANIST(
        displayName = "Arcanista",
        title = "Tessitore delle Stelle",
        perkDescription = "+30% DPS Squadra Astrale",
        tapBonusMultiplier = 1.0,
        dpsBonusMultiplier = 1.30,
        critBonusPct = 3.0,
        goldBonusMultiplier = 1.0,
        nameRes = R.string.class_arcanist_name,
        titleRes = R.string.class_arcanist_title,
        perkRes = R.string.class_arcanist_perk
    ),
    BERSERKER(
        displayName = "Berserker",
        title = "Furia d'Ossidiana",
        perkDescription = "+35% Danno Tocco e +6% Prob. Critica",
        tapBonusMultiplier = 1.35,
        dpsBonusMultiplier = 1.0,
        critBonusPct = 6.0,
        goldBonusMultiplier = 1.0,
        nameRes = R.string.class_berserker_name,
        titleRes = R.string.class_berserker_title,
        perkRes = R.string.class_berserker_perk
    ),
    SHADOW(
        displayName = "Ombra",
        title = "Cacciatore del Crepuscolo",
        perkDescription = "+8% Prob. Critica e +20% Oro",
        tapBonusMultiplier = 1.10,
        dpsBonusMultiplier = 1.05,
        critBonusPct = 8.0,
        goldBonusMultiplier = 1.20,
        nameRes = R.string.class_shadow_name,
        titleRes = R.string.class_shadow_title,
        perkRes = R.string.class_shadow_perk
    ),
    PALADIN(
        displayName = "Paladino",
        title = "Custode dell'Alba",
        perkDescription = "+15% DPS, +15% Oro e +15% Tocco",
        tapBonusMultiplier = 1.15,
        dpsBonusMultiplier = 1.15,
        critBonusPct = 3.0,
        goldBonusMultiplier = 1.15,
        nameRes = R.string.class_paladin_name,
        titleRes = R.string.class_paladin_title,
        perkRes = R.string.class_paladin_perk
    );

    companion object {
        fun fromRaw(raw: String?): HeroClass =
            entries.firstOrNull { it.name == raw } ?: VANGUARD
    }
}

enum class EquipSlot(
    val displayName: String,
    @StringRes val nameRes: Int
) {
    WEAPON("Arma", R.string.slot_weapon),
    ARMOR("Armatura", R.string.slot_armor),
    AMULET("Amuleto", R.string.slot_amulet),
    RING("Anello", R.string.slot_ring);

    companion object {
        fun fromRaw(raw: String?): EquipSlot =
            entries.firstOrNull { it.name == raw } ?: WEAPON
    }
}

enum class Rarity(
    val displayName: String,
    val statScale: Double,
    val gemSalvage: Long,
    val maxUpgradeLevel: Long,
    val upgradeBonusPctPerLevel: Double,
    @StringRes val nameRes: Int
) {
    COMMON("Comune", 1.0, 4L, 10L, 0.12, R.string.rarity_common),
    RARE("Raro", 1.7, 10L, 15L, 0.14, R.string.rarity_rare),
    EPIC("Epico", 2.9, 22L, 20L, 0.16, R.string.rarity_epic),
    LEGENDARY("Leggendario", 5.0, 50L, 25L, 0.18, R.string.rarity_legendary);

    companion object {
        fun fromRaw(raw: String?): Rarity =
            entries.firstOrNull { it.name == raw } ?: COMMON
    }
}

enum class BossModifier(
    val displayName: String,
    val description: String,
    val hpMultiplier: Double,
    val timerSeconds: Float,
    val goldBonusMultiplier: Double,
    val bonusGems: Long,
    val regenFractionPerSec: Double,
    val shieldDurationSec: Float,
    val armorDamageReductionFraction: Double,
    val badgeColorHex: Long,
    @StringRes val nameRes: Int,
    @StringRes val descRes: Int
) {
    NONE(
        displayName = "Guardiano",
        description = "Nessun modificatore speciale",
        hpMultiplier = 1.0,
        timerSeconds = 45f,
        goldBonusMultiplier = 1.0,
        bonusGems = 0L,
        regenFractionPerSec = 0.0,
        shieldDurationSec = 0f,
        armorDamageReductionFraction = 0.0,
        badgeColorHex = 0xFFD4A037,
        nameRes = R.string.mod_none_name,
        descRes = R.string.mod_none_desc
    ),
    ARMORED(
        displayName = "Corazzato",
        description = "+45% Vita • -35% Danno non critico • +35% Oro",
        hpMultiplier = 1.45,
        timerSeconds = 45f,
        goldBonusMultiplier = 1.35,
        bonusGems = 3L,
        regenFractionPerSec = 0.0,
        shieldDurationSec = 0f,
        armorDamageReductionFraction = 0.35,
        badgeColorHex = 0xFF94A3B8,
        nameRes = R.string.mod_armored_name,
        descRes = R.string.mod_armored_desc
    ),
    FRENZIED(
        displayName = "Frenetico",
        description = "Timer 26s • Cura +6% se non parato • +80% Oro",
        hpMultiplier = 1.10,
        timerSeconds = 26f,
        goldBonusMultiplier = 1.80,
        bonusGems = 6L,
        regenFractionPerSec = 0.0,
        shieldDurationSec = 0f,
        armorDamageReductionFraction = 0.0,
        badgeColorHex = 0xFFEF4444,
        nameRes = R.string.mod_frenzied_name,
        descRes = R.string.mod_frenzied_desc
    ),
    REGENERATING(
        displayName = "Rigenerante",
        description = "Rigenera 1.2% vita/s • +50% Oro",
        hpMultiplier = 1.10,
        timerSeconds = 45f,
        goldBonusMultiplier = 1.50,
        bonusGems = 4L,
        regenFractionPerSec = 0.012,
        shieldDurationSec = 0f,
        armorDamageReductionFraction = 0.0,
        badgeColorHex = 0xFF10B981,
        nameRes = R.string.mod_regenerating_name,
        descRes = R.string.mod_regenerating_desc
    ),
    SHIELDED(
        displayName = "Scudato",
        description = "Immune 4.5s iniziali + ricarica scudo • +60% Oro",
        hpMultiplier = 1.05,
        timerSeconds = 45f,
        goldBonusMultiplier = 1.60,
        bonusGems = 5L,
        regenFractionPerSec = 0.0,
        shieldDurationSec = 4.5f,
        armorDamageReductionFraction = 0.0,
        badgeColorHex = 0xFF38BDF8,
        nameRes = R.string.mod_shielded_name,
        descRes = R.string.mod_shielded_desc
    );

    companion object {
        fun fromRaw(raw: String?): BossModifier =
            entries.firstOrNull { it.name == raw } ?: NONE
    }
}

enum class TutorialStep(
    val index: Int,
    val title: String,
    val instruction: String,
    @StringRes val titleRes: Int,
    @StringRes val instructionRes: Int
) {
    TAP_ATTACK(1, "Attacca!", "Tocca o scorri nell'arena per colpire il nemico (3 colpi).", R.string.tut_tap_title, R.string.tut_tap_desc),
    UPGRADE_HERO(2, "Potenzia l'Eroe", "Apri Eroi e porta Lama Solare almeno al Lv.2.", R.string.tut_hero_title, R.string.tut_hero_desc),
    DEFEAT_BOSS(3, "Primo Boss", "Avanza fino allo Stage 5 e sconfiggi il Boss.", R.string.tut_boss_title, R.string.tut_boss_desc),
    OPEN_FORGE(4, "Forgia una Reliquia", "Apri la Forgia e crea la tua prima reliquia.", R.string.tut_forge_title, R.string.tut_forge_desc),
    CLAIM_DAILY_MISSION(5, "Missioni del Giorno", "Apri Regno > Missioni e completa una missione giornaliera.", R.string.tut_mission_title, R.string.tut_mission_desc),
    TRY_PVP_DUEL(6, "Arena dei Campioni", "Apri PvP e sfida il tuo primo avversario fantasma.", R.string.tut_pvp_title, R.string.tut_pvp_desc);

    companion object {
        const val TOTAL_STEPS = 6
    }
}

enum class SyncStatus(
    val label: String,
    @StringRes val labelRes: Int
) {
    SYNCED("Sincronizzato", R.string.sync_synced),
    SYNCING("Sincronizzazione...", R.string.sync_syncing),
    LOCAL_PENDING("Salvato in locale", R.string.sync_local_pending),
    GUEST("Modalità Ospite", R.string.sync_guest),
    OFFLINE("Modalità offline", R.string.sync_offline),
    ERROR("Errore sync", R.string.sync_error)
}

object SafeMath {
    const val MAX_SAFE_DOUBLE = 1e300

    fun sanitize(value: Double, min: Double = 0.0, max: Double = MAX_SAFE_DOUBLE, fallback: Double = min): Double {
        if (value.isNaN() || value.isInfinite()) {
            return if (value == Double.POSITIVE_INFINITY) max else fallback
        }
        return value.coerceIn(min, max)
    }

    fun toSafeDouble(raw: Any?, default: Double = 0.0, min: Double = 0.0): Double {
        val parsed = when (raw) {
            is Number -> raw.toDouble()
            is String -> raw.toDoubleOrNull() ?: default
            else -> default
        }
        return sanitize(parsed, min = min, fallback = default)
    }

    fun toSafeLong(raw: Any?, default: Long = 0L, min: Long = 0L): Long {
        val parsed = when (raw) {
            is Number -> {
                val d = raw.toDouble()
                if (d.isNaN() || d.isInfinite()) default else d.toLong()
            }
            is String -> raw.toLongOrNull() ?: raw.toDoubleOrNull()?.toLong() ?: default
            else -> default
        }
        return parsed.coerceAtLeast(min)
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
    val gold: Double = 0.0,
    val gems: Long = 50L,
    val astralShards: Double = 0.0,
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
    val claimedAchievementIds: List<String> = emptyList(),
    val lastActiveEpochMs: Long = 0L,
    val missionState: MissionState = MissionState(),
    val pvpState: PvpState = PvpState(),
    val equippedSkills: List<String> = SkillLoadoutRules.DEFAULT_SKILL_IDS,
    val companionFormation: Map<String, String> = emptyMap(),
    val blessingRanks: Map<String, Long> = emptyMap(),
    val pendingBlessingDraft: List<String> = emptyList(),
    val lastLoginDateKey: String = "",
    val loginStreakCount: Long = 0L,
    val lastClaimedLoginDay: Long = 0L,
    val forgePityCounter: Long = 0L,
    val endlessTowerFloor: Long = 0L,
    val unlockedLoreIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    companion object {
        /**
         * Backward-compatible parser handling legacy integer saves (Long/Int)
         * and newer Double values safely without throwing on type mismatches.
         */
        @Suppress("UNCHECKED_CAST")
        fun fromMap(data: Map<String, Any?>, fallbackUserId: String = ""): PlayerProfile {
            val rawCompanions = (data["companions"] as? Map<*, *>)?.entries
                ?.mapNotNull { (k, v) ->
                    val key = k as? String ?: return@mapNotNull null
                    key to SafeMath.toSafeLong(v, default = 0L, min = 0L)
                }?.toMap() ?: mapOf("kaelen" to 1L)

            val rawTalents = (data["talents"] as? Map<*, *>)?.entries
                ?.mapNotNull { (k, v) ->
                    val key = k as? String ?: return@mapNotNull null
                    key to SafeMath.toSafeLong(v, default = 0L, min = 0L)
                }?.toMap() ?: emptyMap()

            val rawQuests = (data["claimedQuestIds"] as? List<*>)
                ?.filterIsInstance<String>()
                ?.take(50)
                ?: emptyList()

            val rawAchievements = (data["claimedAchievementIds"] as? List<*>)
                ?.filterIsInstance<String>()
                ?.distinct()
                ?.take(AchievementCatalog.MAX_CLAIMED_CAP)
                ?: emptyList()

            val rawLore = (data["unlockedLoreIds"] as? List<*>)
                ?.filterIsInstance<String>()
                ?.distinct()
                ?.take(50)
                ?: emptyList()

            val rawMissionMap = data["missionState"] as? Map<String, Any?>
            val rawPvpMap = data["pvpState"] as? Map<String, Any?>
            val maxStageSafe = SafeMath.toSafeLong(data["maxStage"], default = 1L, min = 1L)
            val prestigeSafe = SafeMath.toSafeLong(data["prestigeCount"], default = 0L, min = 0L)

            val rawEquippedSkills = (data["equippedSkills"] as? List<*>)
                ?.filterIsInstance<String>()
                ?.take(3)
                ?: SkillLoadoutRules.DEFAULT_SKILL_IDS
            val normalizedSkills = SkillLoadoutRules.normalize(rawEquippedSkills, maxStageSafe, prestigeSafe)

            val rawFormation = (data["companionFormation"] as? Map<*, *>)?.entries
                ?.mapNotNull { (k, v) ->
                    val key = k as? String ?: return@mapNotNull null
                    val rowStr = v as? String ?: return@mapNotNull null
                    key to CompanionRow.fromRaw(rowStr, key).name
                }?.toMap() ?: emptyMap()

            val rawBlessings = (data["blessingRanks"] as? Map<*, *>)?.entries
                ?.mapNotNull { (k, v) ->
                    val key = k as? String ?: return@mapNotNull null
                    val def = BlessingCatalog.findById(key) ?: return@mapNotNull null
                    key to SafeMath.toSafeLong(v, default = 0L, min = 0L).coerceAtMost(def.maxRank)
                }?.toMap() ?: emptyMap()

            val rawDraft = (data["pendingBlessingDraft"] as? List<*>)
                ?.filterIsInstance<String>()
                ?.filter { BlessingCatalog.isValidId(it) }
                ?.distinct()
                ?.take(3)
                ?: emptyList()

            return PlayerProfile(
                userId = (data["userId"] as? String).orEmpty().ifBlank { fallbackUserId },
                heroName = (data["heroName"] as? String)?.trim()?.take(30)?.ifBlank { "Viandante" } ?: "Viandante",
                heroClass = HeroClass.fromRaw(data["heroClass"] as? String).name,
                level = SafeMath.toSafeLong(data["level"], default = 1L, min = 1L),
                stage = SafeMath.toSafeLong(data["stage"], default = 1L, min = 1L),
                maxStage = maxStageSafe,
                gold = SafeMath.toSafeDouble(data["gold"], default = 0.0, min = 0.0),
                gems = SafeMath.toSafeLong(data["gems"], default = 50L, min = 0L),
                astralShards = SafeMath.toSafeDouble(data["astralShards"], default = 0.0, min = 0.0),
                prestigeCount = prestigeSafe,
                tapDamageLevel = SafeMath.toSafeLong(data["tapDamageLevel"], default = 1L, min = 1L),
                critChanceLevel = SafeMath.toSafeLong(data["critChanceLevel"], default = 0L, min = 0L),
                goldBonusLevel = SafeMath.toSafeLong(data["goldBonusLevel"], default = 0L, min = 0L),
                monstersSlain = SafeMath.toSafeLong(data["monstersSlain"], default = 0L, min = 0L),
                bossesSlain = SafeMath.toSafeLong(data["bossesSlain"], default = 0L, min = 0L),
                totalTaps = SafeMath.toSafeLong(data["totalTaps"], default = 0L, min = 0L),
                itemsForged = SafeMath.toSafeLong(data["itemsForged"], default = 0L, min = 0L),
                companions = rawCompanions.ifEmpty { mapOf("kaelen" to 1L) },
                talents = rawTalents,
                claimedQuestIds = rawQuests,
                claimedAchievementIds = rawAchievements,
                lastActiveEpochMs = SafeMath.toSafeLong(data["lastActiveEpochMs"], default = 0L, min = 0L),
                missionState = MissionState.fromMap(rawMissionMap),
                pvpState = PvpState.fromMap(rawPvpMap),
                equippedSkills = normalizedSkills,
                companionFormation = rawFormation,
                blessingRanks = rawBlessings,
                pendingBlessingDraft = rawDraft,
                lastLoginDateKey = (data["lastLoginDateKey"] as? String).orEmpty(),
                loginStreakCount = SafeMath.toSafeLong(data["loginStreakCount"], default = 0L, min = 0L),
                lastClaimedLoginDay = SafeMath.toSafeLong(data["lastClaimedLoginDay"], default = 0L, min = 0L),
                forgePityCounter = SafeMath.toSafeLong(data["forgePityCounter"], default = 0L, min = 0L),
                endlessTowerFloor = SafeMath.toSafeLong(data["endlessTowerFloor"], default = 0L, min = 0L),
                unlockedLoreIds = rawLore,
                createdAt = data["createdAt"] as? Timestamp,
                updatedAt = data["updatedAt"] as? Timestamp
            )
        }
    }
}

@Keep
@IgnoreExtraProperties
data class EquipmentItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val slot: String = EquipSlot.WEAPON.name,
    val rarity: String = Rarity.COMMON.name,
    val upgradeLevel: Long = 1L,
    val atkBonus: Double = 0.0,
    val dpsMultiplierPct: Double = 0.0,
    val critBonusPct: Long = 0L,
    val goldBonusPct: Long = 0L,
    val equipped: Boolean = false,
    val setId: String = "",
    val affixId: String = "",
    val affixValue: Double = 0.0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    companion object {
        fun fromMap(id: String, data: Map<String, Any?>, fallbackUserId: String = ""): EquipmentItem {
            val rawSet = (data["setId"] as? String).orEmpty()
            val cleanSet = GearSet.fromRaw(rawSet)?.name.orEmpty()
            val rawAffix = (data["affixId"] as? String).orEmpty()
            val cleanAffix = ItemAffix.fromRaw(rawAffix)?.name.orEmpty()
            val cleanAffixValue = if (cleanAffix.isNotEmpty()) {
                SafeMath.toSafeDouble(data["affixValue"], default = 0.0, min = 0.0).coerceAtMost(30.0)
            } else {
                0.0
            }
            return EquipmentItem(
                id = id,
                userId = (data["userId"] as? String).orEmpty().ifBlank { fallbackUserId },
                name = (data["name"] as? String)?.trim()?.take(60)?.ifBlank { "Reliquia Antica" } ?: "Reliquia Antica",
                slot = EquipSlot.fromRaw(data["slot"] as? String).name,
                rarity = Rarity.fromRaw(data["rarity"] as? String).name,
                upgradeLevel = SafeMath.toSafeLong(data["upgradeLevel"], default = 1L, min = 1L).coerceAtMost(999L),
                atkBonus = SafeMath.toSafeDouble(data["atkBonus"], default = 0.0, min = 0.0),
                dpsMultiplierPct = SafeMath.toSafeDouble(data["dpsMultiplierPct"], default = 0.0, min = 0.0),
                critBonusPct = SafeMath.toSafeLong(data["critBonusPct"], default = 0L, min = 0L),
                goldBonusPct = SafeMath.toSafeLong(data["goldBonusPct"], default = 0L, min = 0L),
                equipped = data["equipped"] as? Boolean ?: false,
                setId = cleanSet,
                affixId = cleanAffix,
                affixValue = cleanAffixValue,
                createdAt = data["createdAt"] as? Timestamp,
                updatedAt = data["updatedAt"] as? Timestamp
            )
        }
    }
}

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val heroName: String = "",
    val heroClass: String = HeroClass.VANGUARD.name,
    val maxStage: Long = 1L,
    val totalPower: Double = 10.0,
    val prestigeCount: Long = 0L,
    val level: Long = 1L,
    val tapDamage: Double = 10.0,
    val partyDps: Double = 6.0,
    val critChancePct: Double = 5.0,
    val equippedSummary: String = "",
    val companionSummary: String = "",
    val arenaPoints: Long = 100L,
    val pvpWins: Long = 0L,
    val pvpLosses: Long = 0L,
    val pvpSeasonKey: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    companion object {
        fun fromMap(id: String, data: Map<String, Any?>): LeaderboardEntry {
            return LeaderboardEntry(
                id = id,
                userId = (data["userId"] as? String).orEmpty(),
                heroName = (data["heroName"] as? String)?.trim()?.take(30)?.ifBlank { "Eroe" } ?: "Eroe",
                heroClass = HeroClass.fromRaw(data["heroClass"] as? String).name,
                maxStage = SafeMath.toSafeLong(data["maxStage"], default = 1L, min = 1L),
                totalPower = SafeMath.toSafeDouble(data["totalPower"], default = 10.0, min = 0.0),
                prestigeCount = SafeMath.toSafeLong(data["prestigeCount"], default = 0L, min = 0L),
                level = SafeMath.toSafeLong(data["level"], default = 1L, min = 1L),
                tapDamage = SafeMath.toSafeDouble(data["tapDamage"], default = 0.0, min = 0.0),
                partyDps = SafeMath.toSafeDouble(data["partyDps"], default = 0.0, min = 0.0),
                critChancePct = SafeMath.toSafeDouble(data["critChancePct"], default = 5.0, min = 0.0).coerceAtMost(95.0),
                equippedSummary = (data["equippedSummary"] as? String)?.trim()?.take(120).orEmpty(),
                companionSummary = (data["companionSummary"] as? String)?.trim()?.take(120).orEmpty(),
                arenaPoints = SafeMath.toSafeLong(data["arenaPoints"], default = 100L, min = 0L).coerceAtMost(50_000L),
                pvpWins = SafeMath.toSafeLong(data["pvpWins"], default = 0L, min = 0L),
                pvpLosses = SafeMath.toSafeLong(data["pvpLosses"], default = 0L, min = 0L),
                pvpSeasonKey = SafeMath.toSafeLong(data["pvpSeasonKey"], default = 0L, min = 0L).toInt(),
                createdAt = data["createdAt"] as? Timestamp,
                updatedAt = data["updatedAt"] as? Timestamp
            )
        }
    }
}
