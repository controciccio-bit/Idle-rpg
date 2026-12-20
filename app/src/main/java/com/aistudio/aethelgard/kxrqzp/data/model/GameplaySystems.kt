package com.aistudio.aethelgard.kxrqzp.data.model

import androidx.annotation.StringRes
import com.aistudio.aethelgard.kxrqzp.R
import kotlin.math.abs
import kotlin.random.Random

/**
 * Six distinct enemy behaviors providing readable mechanics & counterplay on both normal mobs and bosses.
 */
enum class EnemyBehavior(
    @StringRes val nameRes: Int,
    @StringRes val descRes: Int,
    val badgeColorHex: Long,
    val armorReductionFraction: Double = 0.0,
    val regenFractionPerSec: Double = 0.0,
    val goldMultiplier: Double = 1.0,
    val normalShieldDurationSec: Float = 0f,
    val cursedCritBonusAdditive: Double = 0.0
) {
    NORMAL(
        nameRes = R.string.behavior_normal_name,
        descRes = R.string.behavior_normal_desc,
        badgeColorHex = 0xFF94A3B8
    ),
    ARMORED(
        nameRes = R.string.behavior_armored_name,
        descRes = R.string.behavior_armored_desc,
        badgeColorHex = 0xFF64748B,
        armorReductionFraction = 0.20,
        goldMultiplier = 1.08
    ),
    SWIFT(
        nameRes = R.string.behavior_swift_name,
        descRes = R.string.behavior_swift_desc,
        badgeColorHex = 0xFFF59E0B,
        goldMultiplier = 1.12
    ),
    REGENERATING(
        nameRes = R.string.behavior_regenerating_name,
        descRes = R.string.behavior_regenerating_desc,
        badgeColorHex = 0xFF10B981,
        regenFractionPerSec = 0.008,
        goldMultiplier = 1.10
    ),
    SHIELDED(
        nameRes = R.string.behavior_shielded_name,
        descRes = R.string.behavior_shielded_desc,
        badgeColorHex = 0xFF38BDF8,
        normalShieldDurationSec = 1.8f,
        goldMultiplier = 1.12
    ),
    CURSED(
        nameRes = R.string.behavior_cursed_name,
        descRes = R.string.behavior_cursed_desc,
        badgeColorHex = 0xFFC084FC,
        goldMultiplier = 1.15,
        cursedCritBonusAdditive = 0.25
    );

    companion object {
        fun forEncounter(stage: Long, isBoss: Boolean, bossModifier: BossModifier): EnemyBehavior {
            if (isBoss) {
                return when (bossModifier) {
                    BossModifier.ARMORED -> ARMORED
                    BossModifier.REGENERATING -> REGENERATING
                    BossModifier.SHIELDED -> SHIELDED
                    BossModifier.FRENZIED -> SWIFT
                    BossModifier.NONE -> if ((stage / 5L) % 2L == 0L) CURSED else NORMAL
                }
            }
            val safe = stage.coerceAtLeast(1L)
            if (safe <= 2L) return NORMAL
            return when ((safe % 6L).toInt()) {
                0 -> CURSED
                1 -> NORMAL
                2 -> SWIFT
                3 -> ARMORED
                4 -> REGENERATING
                else -> SHIELDED
            }
        }
    }
}

/**
 * Three-phase boss encounter pacing:
 * - Phase 1 (100%–65%): Standard stance
 * - Phase 2 (65%–30%): Reinforced (+10% non-crit defense)
 * - Phase 3 (<30%): Exposed/Enraged (+25% crit damage taken, urgent finish)
 */
enum class BossPhase(
    val index: Int,
    @StringRes val labelRes: Int,
    @StringRes val telegraphRes: Int,
    val badgeColorHex: Long,
    val extraArmorFraction: Double,
    val critDamageTakenMultiplier: Double,
    val telegraphCooldownScale: Float
) {
    PHASE_1(
        index = 1,
        labelRes = R.string.boss_phase_1_label,
        telegraphRes = R.string.boss_phase_1_telegraph,
        badgeColorHex = 0xFFD4A037,
        extraArmorFraction = 0.0,
        critDamageTakenMultiplier = 1.0,
        telegraphCooldownScale = 1.0f
    ),
    PHASE_2(
        index = 2,
        labelRes = R.string.boss_phase_2_label,
        telegraphRes = R.string.boss_phase_2_telegraph,
        badgeColorHex = 0xFFF59E0B,
        extraArmorFraction = 0.10,
        critDamageTakenMultiplier = 1.05,
        telegraphCooldownScale = 0.85f
    ),
    PHASE_3(
        index = 3,
        labelRes = R.string.boss_phase_3_label,
        telegraphRes = R.string.boss_phase_3_telegraph,
        badgeColorHex = 0xFFEF4444,
        extraArmorFraction = 0.0,
        critDamageTakenMultiplier = 1.25,
        telegraphCooldownScale = 0.72f
    );

    companion object {
        fun forHpFraction(hpFraction: Double): BossPhase {
            val clamped = hpFraction.coerceIn(0.0, 1.0)
            return when {
                clamped > 0.65 -> PHASE_1
                clamped > 0.30 -> PHASE_2
                else -> PHASE_3
            }
        }
    }
}

/**
 * Four bounded equipment sets granting 2-piece and 4-piece bonuses.
 */
enum class GearSet(
    @StringRes val nameRes: Int,
    @StringRes val twoPieceDescRes: Int,
    @StringRes val fourPieceDescRes: Int,
    val accentHex: Long,
    val twoPieceTapPct: Double = 0.0,
    val twoPieceDpsPct: Double = 0.0,
    val twoPieceCritPct: Double = 0.0,
    val twoPieceGoldPct: Double = 0.0,
    val fourPieceBossPct: Double = 0.0,
    val fourPieceCooldownReduction: Double = 0.0,
    val fourPieceCritMultAdd: Double = 0.0,
    val fourPieceGoldPct: Double = 0.0
) {
    SOLAR_VANGUARD(
        nameRes = R.string.set_solar_name,
        twoPieceDescRes = R.string.set_solar_2pc,
        fourPieceDescRes = R.string.set_solar_4pc,
        accentHex = 0xFFF59E0B,
        twoPieceTapPct = 0.12,
        fourPieceBossPct = 0.20
    ),
    ARCANE_ECHO(
        nameRes = R.string.set_arcane_name,
        twoPieceDescRes = R.string.set_arcane_2pc,
        fourPieceDescRes = R.string.set_arcane_4pc,
        accentHex = 0xFF38BDF8,
        twoPieceDpsPct = 0.14,
        fourPieceCooldownReduction = 0.10
    ),
    BLOOD_REAVER(
        nameRes = R.string.set_blood_name,
        twoPieceDescRes = R.string.set_blood_2pc,
        fourPieceDescRes = R.string.set_blood_4pc,
        accentHex = 0xFFEF4444,
        twoPieceCritPct = 4.0,
        fourPieceCritMultAdd = 0.35
    ),
    GOLDEN_SENTINEL(
        nameRes = R.string.set_golden_name,
        twoPieceDescRes = R.string.set_golden_2pc,
        fourPieceDescRes = R.string.set_golden_4pc,
        accentHex = 0xFF10B981,
        twoPieceGoldPct = 0.15,
        fourPieceBossPct = 0.10,
        fourPieceGoldPct = 0.10
    );

    companion object {
        fun fromRaw(raw: String?): GearSet? {
            if (raw.isNullOrBlank()) return null
            return entries.firstOrNull { it.name == raw }
        }
    }
}

/**
 * Epic/Legendary item affixes rolled with declared probabilities.
 */
enum class ItemAffix(
    @StringRes val nameRes: Int,
    @StringRes val descFmtRes: Int,
    val weightPct: Int,
    val minValue: Double,
    val maxValue: Double,
    val accentHex: Long
) {
    BOSS_SLAYER(
        nameRes = R.string.affix_boss_slayer_name,
        descFmtRes = R.string.affix_boss_slayer_fmt,
        weightPct = 20,
        minValue = 8.0,
        maxValue = 14.0,
        accentHex = 0xFFEF4444
    ),
    EXECUTE_EDGE(
        nameRes = R.string.affix_execute_edge_name,
        descFmtRes = R.string.affix_execute_edge_fmt,
        weightPct = 15,
        minValue = 12.0,
        maxValue = 22.0,
        accentHex = 0xFFC084FC
    ),
    CRIT_OVERLOAD(
        nameRes = R.string.affix_crit_overload_name,
        descFmtRes = R.string.affix_crit_overload_fmt,
        weightPct = 20,
        minValue = 12.0, // stored as % (e.g. 12 => +0.12x)
        maxValue = 25.0,
        accentHex = 0xFFF59E0B
    ),
    HASTE_CAST(
        nameRes = R.string.affix_haste_cast_name,
        descFmtRes = R.string.affix_haste_cast_fmt,
        weightPct = 15,
        minValue = 4.0,
        maxValue = 7.0,
        accentHex = 0xFF38BDF8
    ),
    GOLD_SIPHON(
        nameRes = R.string.affix_gold_siphon_name,
        descFmtRes = R.string.affix_gold_siphon_fmt,
        weightPct = 15,
        minValue = 8.0,
        maxValue = 16.0,
        accentHex = 0xFF10B981
    ),
    SQUAD_COMMAND(
        nameRes = R.string.affix_squad_command_name,
        descFmtRes = R.string.affix_squad_command_fmt,
        weightPct = 15,
        minValue = 8.0,
        maxValue = 15.0,
        accentHex = 0xFFD4A037
    );

    companion object {
        fun fromRaw(raw: String?): ItemAffix? {
            if (raw.isNullOrBlank()) return null
            return entries.firstOrNull { it.name == raw }
        }
    }
}

data class ActiveSetSummary(
    val set: GearSet,
    val equippedCount: Int
) {
    val twoPieceActive: Boolean get() = equippedCount >= 2
    val fourPieceActive: Boolean get() = equippedCount >= 4
}

data class GearSetAndAffixBonuses(
    val tapBonusFraction: Double = 0.0,
    val partyDpsBonusFraction: Double = 0.0,
    val critChanceBonusPct: Double = 0.0,
    val critMultAdditive: Double = 0.0,
    val goldBonusFraction: Double = 0.0,
    val bossDamageBonusFraction: Double = 0.0,
    val executeDamageBonusFraction: Double = 0.0,
    val cooldownReductionFraction: Double = 0.0,
    val activeSets: List<ActiveSetSummary> = emptyList()
)

object GearSetCatalog {
    fun setRollChancePct(rarity: Rarity): Int = when (rarity) {
        Rarity.COMMON -> 0
        Rarity.RARE -> 25
        Rarity.EPIC -> 55
        Rarity.LEGENDARY -> 90
    }

    fun affixRollChancePct(rarity: Rarity): Int = when (rarity) {
        Rarity.COMMON -> 0
        Rarity.RARE -> 0
        Rarity.EPIC -> 45
        Rarity.LEGENDARY -> 100
    }

    fun rollSetAndAffix(rarity: Rarity, random: Random = Random.Default): Triple<String, String, Double> {
        val setChance = setRollChancePct(rarity)
        val setId = if (setChance > 0 && random.nextInt(100) < setChance) {
            GearSet.entries[random.nextInt(GearSet.entries.size)].name
        } else {
            ""
        }

        val affixChance = affixRollChancePct(rarity)
        if (affixChance <= 0 || random.nextInt(100) >= affixChance) {
            return Triple(setId, "", 0.0)
        }

        val totalWeight = ItemAffix.entries.sumOf { it.weightPct }
        var roll = random.nextInt(totalWeight)
        var picked = ItemAffix.entries.first()
        for (affix in ItemAffix.entries) {
            roll -= affix.weightPct
            if (roll < 0) {
                picked = affix
                break
            }
        }
        val t = if (rarity == Rarity.LEGENDARY) 0.45 + random.nextDouble() * 0.55 else random.nextDouble() * 0.70
        val value = (picked.minValue + (picked.maxValue - picked.minValue) * t)
            .let { kotlin.math.round(it * 10.0) / 10.0 }
            .coerceIn(picked.minValue, picked.maxValue)
        return Triple(setId, picked.name, value)
    }

    fun computeBonuses(equippedItems: Collection<EquipmentItem>): GearSetAndAffixBonuses {
        val counts = mutableMapOf<GearSet, Int>()
        var tapAdd = 0.0
        var dpsAdd = 0.0
        var critAdd = 0.0
        var critMultAdd = 0.0
        var goldAdd = 0.0
        var bossAdd = 0.0
        var executeAdd = 0.0
        var cdRed = 0.0

        for (item in equippedItems) {
            GearSet.fromRaw(item.setId)?.let { set ->
                counts[set] = (counts[set] ?: 0) + 1
            }
            val affix = ItemAffix.fromRaw(item.affixId)
            val valSafe = SafeMath.sanitize(item.affixValue, min = 0.0, max = 30.0)
            if (affix != null && valSafe > 0.0) {
                when (affix) {
                    ItemAffix.BOSS_SLAYER -> bossAdd += valSafe / 100.0
                    ItemAffix.EXECUTE_EDGE -> executeAdd += valSafe / 100.0
                    ItemAffix.CRIT_OVERLOAD -> critMultAdd += valSafe / 100.0
                    ItemAffix.HASTE_CAST -> cdRed += valSafe / 100.0
                    ItemAffix.GOLD_SIPHON -> goldAdd += valSafe / 100.0
                    ItemAffix.SQUAD_COMMAND -> dpsAdd += valSafe / 100.0
                }
            }
        }

        val summaries = counts.entries
            .map { (set, count) -> ActiveSetSummary(set, count) }
            .sortedByDescending { it.equippedCount }

        for (summary in summaries) {
            val s = summary.set
            if (summary.twoPieceActive) {
                tapAdd += s.twoPieceTapPct
                dpsAdd += s.twoPieceDpsPct
                critAdd += s.twoPieceCritPct
                goldAdd += s.twoPieceGoldPct
            }
            if (summary.fourPieceActive) {
                bossAdd += s.fourPieceBossPct
                cdRed += s.fourPieceCooldownReduction
                critMultAdd += s.fourPieceCritMultAdd
                goldAdd += s.fourPieceGoldPct
            }
        }

        return GearSetAndAffixBonuses(
            tapBonusFraction = tapAdd.coerceAtMost(0.40),
            partyDpsBonusFraction = dpsAdd.coerceAtMost(0.65),
            critChanceBonusPct = critAdd.coerceAtMost(12.0),
            critMultAdditive = critMultAdd.coerceAtMost(1.0),
            goldBonusFraction = goldAdd.coerceAtMost(0.75),
            bossDamageBonusFraction = bossAdd.coerceAtMost(0.65),
            executeDamageBonusFraction = executeAdd.coerceAtMost(0.60),
            cooldownReductionFraction = cdRed.coerceAtMost(0.25),
            activeSets = summaries
        )
    }
}

/**
 * Ascension Blessings: 12 distinct capped blessings (max rank 3 each), drafted 1-of-3 after Ascension.
 */
enum class BlessingCategory(@StringRes val labelRes: Int, val accentHex: Long) {
    OFFENSE(R.string.blessing_cat_offense, 0xFFEF4444),
    SQUAD(R.string.blessing_cat_squad, 0xFF38BDF8),
    ECONOMY(R.string.blessing_cat_economy, 0xFF10B981),
    TACTICAL(R.string.blessing_cat_tactical, 0xFFD4A037)
}

data class AscensionBlessingDef(
    val id: String,
    val category: BlessingCategory,
    val maxRank: Long = 3L,
    @StringRes val nameRes: Int,
    @StringRes val descRes: Int,
    val valuePerRank: Double
)

data class BlessingBonuses(
    val tapBonusFraction: Double = 0.0,
    val executeBonusFraction: Double = 0.0,
    val critChanceBonusPct: Double = 0.0,
    val partyDpsBonusFraction: Double = 0.0,
    val frontRowBonusFraction: Double = 0.0,
    val backRowBonusFraction: Double = 0.0,
    val goldBonusFraction: Double = 0.0,
    val bossGoldBonusFraction: Double = 0.0,
    val shardBonusFraction: Double = 0.0,
    val bossDamageBonusFraction: Double = 0.0,
    val cooldownReductionFraction: Double = 0.0,
    val extraBossTimerSec: Float = 0f
)

object BlessingCatalog {
    const val MAX_RANK_DEFAULT = 3L

    val all: List<AscensionBlessingDef> = listOf(
        AscensionBlessingDef("sunforged_edge", BlessingCategory.OFFENSE, MAX_RANK_DEFAULT, R.string.blessing_sunforged_name, R.string.blessing_sunforged_desc, 8.0),
        AscensionBlessingDef("executioners_oath", BlessingCategory.OFFENSE, MAX_RANK_DEFAULT, R.string.blessing_execute_name, R.string.blessing_execute_desc, 10.0),
        AscensionBlessingDef("sharp_insight", BlessingCategory.OFFENSE, MAX_RANK_DEFAULT, R.string.blessing_insight_name, R.string.blessing_insight_desc, 2.0),
        AscensionBlessingDef("vanguard_banner", BlessingCategory.SQUAD, MAX_RANK_DEFAULT, R.string.blessing_banner_name, R.string.blessing_banner_desc, 8.0),
        AscensionBlessingDef("iron_phalanx", BlessingCategory.SQUAD, MAX_RANK_DEFAULT, R.string.blessing_phalanx_name, R.string.blessing_phalanx_desc, 6.0),
        AscensionBlessingDef("starlight_chorus", BlessingCategory.SQUAD, MAX_RANK_DEFAULT, R.string.blessing_chorus_name, R.string.blessing_chorus_desc, 6.0),
        AscensionBlessingDef("merchants_favor", BlessingCategory.ECONOMY, MAX_RANK_DEFAULT, R.string.blessing_merchant_name, R.string.blessing_merchant_desc, 10.0),
        AscensionBlessingDef("prospectors_luck", BlessingCategory.ECONOMY, MAX_RANK_DEFAULT, R.string.blessing_prospector_name, R.string.blessing_prospector_desc, 5.0),
        AscensionBlessingDef("astral_tithe", BlessingCategory.ECONOMY, MAX_RANK_DEFAULT, R.string.blessing_tithe_name, R.string.blessing_tithe_desc, 4.0),
        AscensionBlessingDef("titan_breaker", BlessingCategory.TACTICAL, MAX_RANK_DEFAULT, R.string.blessing_titan_name, R.string.blessing_titan_desc, 8.0),
        AscensionBlessingDef("chrono_pulse", BlessingCategory.TACTICAL, MAX_RANK_DEFAULT, R.string.blessing_chrono_name, R.string.blessing_chrono_desc, 3.0),
        AscensionBlessingDef("aegis_grace", BlessingCategory.TACTICAL, MAX_RANK_DEFAULT, R.string.blessing_aegis_name, R.string.blessing_aegis_desc, 1.5)
    )

    private val byId = all.associateBy { it.id }

    fun findById(id: String): AscensionBlessingDef? = byId[id]

    fun totalRanks(ranks: Map<String, Long>): Long =
        ranks.entries.sumOf { (id, v) ->
            val maxR = byId[id]?.maxRank ?: 0L
            v.coerceIn(0L, maxR)
        }

    fun isValidId(id: String): Boolean = byId.containsKey(id)

    fun rollDraftOptions(currentRanks: Map<String, Long>, seed: Long = System.nanoTime()): List<String> {
        val available = all.filter { def -> (currentRanks[def.id] ?: 0L) < def.maxRank }
        if (available.isEmpty()) return emptyList()
        val rng = Random(seed)
        return available.shuffled(rng).take(3).map { it.id }
    }

    fun computeBonuses(ranks: Map<String, Long>): BlessingBonuses {
        fun rank(id: String): Long {
            val def = byId[id] ?: return 0L
            return (ranks[id] ?: 0L).coerceIn(0L, def.maxRank)
        }
        return BlessingBonuses(
            tapBonusFraction = rank("sunforged_edge") * 0.08,
            executeBonusFraction = rank("executioners_oath") * 0.10,
            critChanceBonusPct = rank("sharp_insight") * 2.0,
            partyDpsBonusFraction = rank("vanguard_banner") * 0.08,
            frontRowBonusFraction = rank("iron_phalanx") * 0.06,
            backRowBonusFraction = rank("starlight_chorus") * 0.06,
            goldBonusFraction = rank("merchants_favor") * 0.10,
            bossGoldBonusFraction = rank("prospectors_luck") * 0.05,
            shardBonusFraction = rank("astral_tithe") * 0.04,
            bossDamageBonusFraction = rank("titan_breaker") * 0.08,
            cooldownReductionFraction = rank("chrono_pulse") * 0.03,
            extraBossTimerSec = (rank("aegis_grace") * 1.5).toFloat()
        )
    }
}

/**
 * Companion Formation: Front Row (offensive/boss break) vs Back Row (gold/crit/cooldown aura) + 5 pair synergies.
 */
enum class CompanionRow(@StringRes val labelRes: Int, val accentHex: Long) {
    FRONT(R.string.formation_front, 0xFFEF4444),
    BACK(R.string.formation_back, 0xFF38BDF8);

    companion object {
        fun fromRaw(raw: String?, companionId: String = ""): CompanionRow {
            return entries.firstOrNull { it.name == raw } ?: defaultFor(companionId)
        }

        fun defaultFor(companionId: String): CompanionRow = when (companionId) {
            "kaelen", "vorn" -> FRONT
            else -> BACK
        }
    }
}

data class CompanionSynergyDef(
    val id: String,
    val firstId: String,
    val secondId: String,
    @StringRes val nameRes: Int,
    @StringRes val descRes: Int,
    val bossDamageBonus: Double = 0.0,
    val partyDpsBonus: Double = 0.0,
    val critChanceBonusPct: Double = 0.0,
    val extraBossTimerSec: Float = 0f,
    val cooldownReduction: Double = 0.0
)

data class FormationBonuses(
    val frontCount: Int = 0,
    val backCount: Int = 0,
    val bossDamageBonusFraction: Double = 0.0,
    val partyDpsBonusFraction: Double = 0.0,
    val goldBonusFraction: Double = 0.0,
    val critChanceBonusPct: Double = 0.0,
    val critMultAdditive: Double = 0.0,
    val cooldownReductionFraction: Double = 0.0,
    val extraBossTimerSec: Float = 0f,
    val activeSynergies: List<CompanionSynergyDef> = emptyList()
)

object FormationCatalog {
    val synergies: List<CompanionSynergyDef> = listOf(
        CompanionSynergyDef(
            id = "wall_and_blade",
            firstId = "kaelen",
            secondId = "vorn",
            nameRes = R.string.synergy_wall_blade_name,
            descRes = R.string.synergy_wall_blade_desc,
            bossDamageBonus = 0.08
        ),
        CompanionSynergyDef(
            id = "starlight_dawn",
            firstId = "lyra",
            secondId = "aurelius",
            nameRes = R.string.synergy_starlight_name,
            descRes = R.string.synergy_starlight_desc,
            partyDpsBonus = 0.10
        ),
        CompanionSynergyDef(
            id = "twilight_duel",
            firstId = "sera",
            secondId = "kaelen",
            nameRes = R.string.synergy_twilight_name,
            descRes = R.string.synergy_twilight_desc,
            critChanceBonusPct = 3.0
        ),
        CompanionSynergyDef(
            id = "solar_bastion",
            firstId = "vorn",
            secondId = "aurelius",
            nameRes = R.string.synergy_bastion_name,
            descRes = R.string.synergy_bastion_desc,
            extraBossTimerSec = 2.0f
        ),
        CompanionSynergyDef(
            id = "arcane_assassin",
            firstId = "lyra",
            secondId = "sera",
            nameRes = R.string.synergy_arcane_assassin_name,
            descRes = R.string.synergy_arcane_assassin_desc,
            cooldownReduction = 0.05
        )
    )

    fun rowOf(companionId: String, formation: Map<String, String>): CompanionRow {
        return CompanionRow.fromRaw(formation[companionId], companionId)
    }

    fun companionDpsRowMultiplier(companionId: String, formation: Map<String, String>, frontBlessingBonus: Double = 0.0): Double {
        return if (rowOf(companionId, formation) == CompanionRow.FRONT) {
            1.12 * (1.0 + frontBlessingBonus)
        } else {
            1.0
        }
    }

    fun computeBonuses(
        companions: Map<String, Long>,
        formation: Map<String, String>,
        backBlessingBonus: Double = 0.0
    ): FormationBonuses {
        val unlockedIds = RpgGameCatalog.companions
            .filter { (companions[it.id] ?: 0L) > 0L }
            .map { it.id }
            .toSet()

        var frontCount = 0
        var backCount = 0
        for (id in unlockedIds) {
            if (rowOf(id, formation) == CompanionRow.FRONT) frontCount++ else backCount++
        }

        val cappedFront = frontCount.coerceAtMost(3)
        val cappedBack = backCount.coerceAtMost(3)
        val backScale = 1.0 + backBlessingBonus

        var bossAdd = cappedFront * 0.04
        var dpsAdd = 0.0
        val goldAdd = cappedBack * 0.06 * backScale
        var critAdd = 0.0
        val critMultAdd = cappedBack * 0.08 * backScale
        var cdRed = cappedBack * 0.03 * backScale
        var extraTimer = 0f

        val activeSynergies = synergies.filter { syn ->
            syn.firstId in unlockedIds && syn.secondId in unlockedIds
        }
        for (syn in activeSynergies) {
            bossAdd += syn.bossDamageBonus
            dpsAdd += syn.partyDpsBonus
            critAdd += syn.critChanceBonusPct
            extraTimer += syn.extraBossTimerSec
            cdRed += syn.cooldownReduction
        }

        return FormationBonuses(
            frontCount = frontCount,
            backCount = backCount,
            bossDamageBonusFraction = bossAdd.coerceAtMost(0.30),
            partyDpsBonusFraction = dpsAdd.coerceAtMost(0.25),
            goldBonusFraction = goldAdd.coerceAtMost(0.28),
            critChanceBonusPct = critAdd.coerceAtMost(6.0),
            critMultAdditive = critMultAdd.coerceAtMost(0.35),
            cooldownReductionFraction = cdRed.coerceAtMost(0.18),
            extraBossTimerSec = extraTimer.coerceAtMost(4.0f),
            activeSynergies = activeSynergies
        )
    }
}

/**
 * Normalizes a player's equipped skill loadout to strictly 3 unique unlocked skill names.
 */
object SkillLoadoutRules {
    val DEFAULT_SKILL_IDS = listOf("SOLAR_SLASH", "CRIMSON_FURY", "GOLD_RAIN")

    private val UNLOCK_STAGE_BY_ID = mapOf(
        "SOLAR_SLASH" to 1L,
        "CRIMSON_FURY" to 1L,
        "GOLD_RAIN" to 1L,
        "AEGIS_WARD" to 10L,
        "RALLY_HYMN" to 20L,
        "SOUL_EXECUTE" to 35L,
        "CHRONO_FROST" to 50L
    )

    fun unlockStageFor(skillId: String): Long = UNLOCK_STAGE_BY_ID[skillId] ?: 1L

    fun isUnlocked(skillId: String, maxStage: Long, prestigeCount: Long): Boolean {
        if (prestigeCount >= 1L) return true
        return maxStage >= unlockStageFor(skillId)
    }

    fun normalize(raw: List<String>, maxStage: Long, prestigeCount: Long): List<String> {
        val valid = raw
            .filter { UNLOCK_STAGE_BY_ID.containsKey(it) && isUnlocked(it, maxStage, prestigeCount) }
            .distinct()
            .take(3)
            .toMutableList()
        for (fallback in DEFAULT_SKILL_IDS) {
            if (valid.size >= 3) break
            if (fallback !in valid) valid.add(fallback)
        }
        return valid.take(3)
    }

    fun equipInSlot(
        current: List<String>,
        slotIndex: Int,
        skillId: String,
        maxStage: Long,
        prestigeCount: Long
    ): List<String> {
        if (!UNLOCK_STAGE_BY_ID.containsKey(skillId)) return normalize(current, maxStage, prestigeCount)
        if (!isUnlocked(skillId, maxStage, prestigeCount)) return normalize(current, maxStage, prestigeCount)
        val normalized = normalize(current, maxStage, prestigeCount).toMutableList()
        val safeIdx = slotIndex.coerceIn(0, 2)
        val existingIdx = normalized.indexOf(skillId)
        if (existingIdx == safeIdx) return normalized
        if (existingIdx >= 0) {
            val prev = normalized[safeIdx]
            normalized[safeIdx] = skillId
            normalized[existingIdx] = prev
        } else {
            normalized[safeIdx] = skillId
        }
        return normalized
    }

    /** Computes deterministic PvP burst multiplier for Soul Execute. */
    fun executeMultiplier(hpFraction: Double, isPvp: Boolean, extraExecuteBonus: Double = 0.0): Double {
        val base = if (isPvp) {
            if (hpFraction < 0.35) 20.0 else 10.0
        } else {
            if (hpFraction < 0.35) 28.0 else 14.0
        }
        return base * (1.0 + extraExecuteBonus.coerceIn(0.0, 1.0))
    }

    /** Small deterministic seed helper for blessing draft testing. */
    fun stableDraftSeed(userId: String, prestigeCount: Long, maxStage: Long): Long {
        return abs(userId.hashCode().toLong() * 31L + prestigeCount * 1009L + maxStage * 37L)
    }
}
