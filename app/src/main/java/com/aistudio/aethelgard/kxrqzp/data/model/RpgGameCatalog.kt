package com.aistudio.aethelgard.kxrqzp.data.model

import androidx.annotation.StringRes
import com.aistudio.aethelgard.kxrqzp.R
import java.util.Locale
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.pow
import kotlin.random.Random

data class CompanionDef(
    val id: String,
    val name: String,
    val role: String,
    val lore: String,
    val unlockCost: Double,
    val baseDps: Double,
    val growthFactor: Double = 1.095,
    @StringRes val roleRes: Int = 0,
    @StringRes val loreRes: Int = 0
)

data class TalentDef(
    val id: String,
    val name: String,
    val description: String,
    val baseShardCost: Double,
    val maxLevel: Long,
    val bonusPerLevelPct: Long,
    @StringRes val nameRes: Int = 0,
    @StringRes val descRes: Int = 0
)

data class QuestDef(
    val id: String,
    val title: String,
    val description: String,
    val target: Long,
    val gemReward: Long,
    @StringRes val titleRes: Int = 0,
    @StringRes val descRes: Int = 0,
    val progressExtractor: (PlayerProfile) -> Long
)

data class ObjectiveDef(
    val id: String,
    val title: String,
    val target: Long,
    val goldReward: Double,
    val gemReward: Long,
    @StringRes val titleRes: Int = 0,
    val milestoneStageArg: Long? = null,
    val progressExtractor: (PlayerProfile) -> Long
)

data class BiomeDef(
    val id: String,
    val name: String,
    val accentHex: Long,
    val secondaryHex: Long,
    val tintHex: Long,
    val tintAlpha: Float,
    val enemyPool: List<Pair<String, String>>,
    val bossNames: List<String>,
    @StringRes val nameRes: Int = 0,
    val enemyPoolRes: List<Pair<Int, Int>> = emptyList(),
    val bossNameRes: List<Int> = emptyList()
)

data class EnemyTemplate(
    val name: String,
    val subtitle: String,
    val maxHp: Double,
    val goldReward: Double,
    val isBoss: Boolean,
    val chapterName: String,
    val biome: BiomeDef,
    val bossModifier: BossModifier = BossModifier.NONE,
    @StringRes val nameRes: Int = 0,
    @StringRes val subtitleRes: Int = 0,
    val stage: Long = 1L,
    val cycle: Long = 1L
)

data class ComputedStats(
    val tapDamage: Double,
    val partyDps: Double,
    val critChancePct: Double,
    val critMultiplier: Double,
    val goldMultiplier: Double,
    val bossDamageMultiplier: Double,
    val totalPower: Double,
    val prestigeShardsEarned: Double,
    val companionBossDamageMultiplier: Double = 1.0,
    val critGoldFraction: Double = 0.0,
    val skillCooldownScale: Double = 1.0,
    val solarSlashMultiplier: Double = 15.0,
    val executeDamageBonusFraction: Double = 0.0,
    val bossGoldBonusFraction: Double = 0.0,
    val extraBossTimerSec: Float = 0f,
    val setAndAffixBonuses: GearSetAndAffixBonuses = GearSetAndAffixBonuses(),
    val blessingBonuses: BlessingBonuses = BlessingBonuses(),
    val formationBonuses: FormationBonuses = FormationBonuses()
)

data class CompanionTraitBonuses(
    val partyToTapFraction: Double = 0.0,
    val critDamageAdditive: Double = 0.0,
    val skillCooldownReductionFraction: Double = 0.0,
    val bossDamageBonusFraction: Double = 0.0,
    val critChanceBonusPct: Double = 0.0,
    val goldBonusFraction: Double = 0.0,
    val globalPartyDpsBonusFraction: Double = 0.0
)

data class StatUpgradePreview(
    val currentLabel: String,
    val nextLabel: String,
    val powerBefore: Double,
    val powerAfter: Double,
    val nextMilestoneLevel: Long? = null
) {
    val netPowerDelta: Double get() = SafeMath.sanitize(powerAfter - powerBefore, min = 0.0)
}

data class EquipmentMigrationResult(
    val migratedItems: List<EquipmentItem>,
    val changedItems: List<EquipmentItem>,
    val itemsAdjusted: Int,
    val maxOldLevel: Long,
    val maxNewLevel: Long,
    val gemsGranted: Long,
    val shardsGranted: Double,
    val floorShardsGranted: Double = 0.0
)

data class StageRescaleResult(
    val wasRescaled: Boolean,
    val stageBefore: Long,
    val stageAfter: Long,
    val killTimeBeforeSec: Double,
    val killTimeAfterSec: Double,
    val gemsGranted: Long,
    val shardsGranted: Double,
    val updatedProfile: PlayerProfile
)

data class PacingAuditResult(
    val stage: Long,
    val normalEnemyHp: Double,
    val adequateDps: Double,
    val estimatedKillTimeSec: Double,
    val isTargetPaced: Boolean,
    val isPlayable: Boolean,
    val warningMessage: String? = null
)

data class BulkPurchaseQuote(
    val levelsToBuy: Int,
    val targetLevel: Long,
    val totalCost: Double,
    val cappedByMax: Boolean,
    val partialAffordability: Boolean,
    val isMaxMode: Boolean,
    val singleNextCost: Double,
    val isExpensive: Boolean
) {
    val canAfford: Boolean get() = levelsToBuy > 0
}

data class EquipBestChange(
    val slot: EquipSlot,
    val previousItem: EquipmentItem?,
    val newItem: EquipmentItem
)

data class EquipBestPlan(
    val normalizedEquipment: List<EquipmentItem>,
    val changes: List<EquipBestChange>,
    val itemsToEquip: List<EquipmentItem>,
    val itemsToUnequip: List<EquipmentItem>
)

object RpgGameCatalog {

    const val MAX_TAP_LEVEL = 5_000L
    const val MAX_CRIT_LEVEL = 40L
    const val MAX_GOLD_LEVEL = 2_500L
    const val MAX_COMPANION_LEVEL = 2_500L
    const val MAX_EQUIPMENT_LEVEL = 25L
    const val MAX_STAGE_CAP = 10_000L
    const val EMPOWER_GEM_COST = 25L
    const val CURRENT_ECONOMY_VERSION = 3

    // 5 Rotating gothic biomes changing every 25 stages
    val biomes: List<BiomeDef> = listOf(
        BiomeDef(
            id = "whisper_forest",
            name = "Foresta dei Sussurri",
            accentHex = 0xFFD4A037,
            secondaryHex = 0xFF10B981,
            tintHex = 0xFF064E3B,
            tintAlpha = 0.24f,
            enemyPool = listOf(
                "Lupo d'Ombra" to "Predatore del crepuscolo",
                "Spettro Muschioso" to "Eco della selva antica",
                "Cavaliere Infranto" to "Custode perduto"
            ),
            bossNames = listOf("Malakor, Drago d'Ossidiana", "Sylvaris, Re delle Radici"),
            nameRes = R.string.biome_whisper_forest,
            enemyPoolRes = listOf(
                R.string.enemy_whisper_1_name to R.string.enemy_whisper_1_sub,
                R.string.enemy_whisper_2_name to R.string.enemy_whisper_2_sub,
                R.string.enemy_whisper_3_name to R.string.enemy_whisper_3_sub
            ),
            bossNameRes = listOf(R.string.boss_whisper_1, R.string.boss_whisper_2)
        ),
        BiomeDef(
            id = "obsidian_ruins",
            name = "Rovine d'Ossidiana",
            accentHex = 0xFF38BDF8,
            secondaryHex = 0xFF6366F1,
            tintHex = 0xFF0C4A6E,
            tintAlpha = 0.28f,
            enemyPool = listOf(
                "Golem di Pietra" to "Sentinella runica",
                "Spettro Runico" to "Eco di antiche battaglie",
                "Guardiano d'Ossidiana" to "Armatura incantata"
            ),
            bossNames = listOf("Khorvath, Colosso Runico", "Vaelgor, Signora delle Ceneri"),
            nameRes = R.string.biome_obsidian_ruins,
            enemyPoolRes = listOf(
                R.string.enemy_obsidian_1_name to R.string.enemy_obsidian_1_sub,
                R.string.enemy_obsidian_2_name to R.string.enemy_obsidian_2_sub,
                R.string.enemy_obsidian_3_name to R.string.enemy_obsidian_3_sub
            ),
            bossNameRes = listOf(R.string.boss_obsidian_1, R.string.boss_obsidian_2)
        ),
        BiomeDef(
            id = "fire_citadel",
            name = "Cittadella del Fuoco",
            accentHex = 0xFFEF4444,
            secondaryHex = 0xFFF59E0B,
            tintHex = 0xFF7F1D1D,
            tintAlpha = 0.28f,
            enemyPool = listOf(
                "Cultista Cremisi" to "Servitore dell'eclissi",
                "Viverna Minore" to "Flagello alato di brace",
                "Golem di Magma" to "Cuore incandescente"
            ),
            bossNames = listOf("Ignis Rex, Colosso Infernale", "Pyraxis, Fenice Corrotta"),
            nameRes = R.string.biome_fire_citadel,
            enemyPoolRes = listOf(
                R.string.enemy_fire_1_name to R.string.enemy_fire_1_sub,
                R.string.enemy_fire_2_name to R.string.enemy_fire_2_sub,
                R.string.enemy_fire_3_name to R.string.enemy_fire_3_sub
            ),
            bossNameRes = listOf(R.string.boss_fire_1, R.string.boss_fire_2)
        ),
        BiomeDef(
            id = "frost_crypt",
            name = "Cripta del Gelo",
            accentHex = 0xFF7DD3FC,
            secondaryHex = 0xFFE2E8F0,
            tintHex = 0xFF1E3A5F,
            tintAlpha = 0.30f,
            enemyPool = listOf(
                "Banshee Glaciale" to "Urlo dell'inverno eterno",
                "Lupo Artico" to "Cacciatore d'ossa",
                "Sentinella di Brina" to "Scudo cristallino"
            ),
            bossNames = listOf("Glacior, Tiranno di Cristallo", "Vespera, Dama del Gelo"),
            nameRes = R.string.biome_frost_crypt,
            enemyPoolRes = listOf(
                R.string.enemy_frost_1_name to R.string.enemy_frost_1_sub,
                R.string.enemy_frost_2_name to R.string.enemy_frost_2_sub,
                R.string.enemy_frost_3_name to R.string.enemy_frost_3_sub
            ),
            bossNameRes = listOf(R.string.boss_frost_1, R.string.boss_frost_2)
        ),
        BiomeDef(
            id = "astral_abyss",
            name = "Abisso Astrale",
            accentHex = 0xFFC084FC,
            secondaryHex = 0xFFFBBF24,
            tintHex = 0xFF4C1D95,
            tintAlpha = 0.28f,
            enemyPool = listOf(
                "Divoratore di Luce" to "Parassita del vuoto",
                "Oracolo Infranto" to "Mente senza tempo",
                "Araldo Stellare" to "Campione dell'abisso"
            ),
            bossNames = listOf("Xylaroth, Divoratore di Stelle", "Aetheron, Sovrano del Vuoto"),
            nameRes = R.string.biome_astral_abyss,
            enemyPoolRes = listOf(
                R.string.enemy_abyss_1_name to R.string.enemy_abyss_1_sub,
                R.string.enemy_abyss_2_name to R.string.enemy_abyss_2_sub,
                R.string.enemy_abyss_3_name to R.string.enemy_abyss_3_sub
            ),
            bossNameRes = listOf(R.string.boss_abyss_1, R.string.boss_abyss_2)
        )
    )

    val companions = listOf(
        CompanionDef(
            id = "kaelen",
            name = "Kaelen",
            role = "Spadaccino Errante",
            lore = "Primo alleato giurato, colpisce senza sosta con acciaio runico.",
            unlockCost = 20.0,
            baseDps = 5.0,
            growthFactor = 1.125,
            roleRes = R.string.comp_kaelen_role,
            loreRes = R.string.comp_kaelen_lore
        ),
        CompanionDef(
            id = "lyra",
            name = "Lyra",
            role = "Arcanista Stellare",
            lore = "Canali d'energia astrale travolgono i nemici ad ogni secondo.",
            unlockCost = 180.0,
            baseDps = 28.0,
            growthFactor = 1.130,
            roleRes = R.string.comp_lyra_role,
            loreRes = R.string.comp_lyra_lore
        ),
        CompanionDef(
            id = "vorn",
            name = "Vorn",
            role = "Spaccapietre",
            lore = "Un gigante armato di maglio capace di frantumare le corazze dei boss.",
            unlockCost = 1_600.0,
            baseDps = 160.0,
            growthFactor = 1.135,
            roleRes = R.string.comp_vorn_role,
            loreRes = R.string.comp_vorn_lore
        ),
        CompanionDef(
            id = "sera",
            name = "Sera",
            role = "Lama Crepuscolare",
            lore = "Assassina letale che individua i punti deboli dei guardiani.",
            unlockCost = 14_000.0,
            baseDps = 920.0,
            growthFactor = 1.140,
            roleRes = R.string.comp_sera_role,
            loreRes = R.string.comp_sera_lore
        ),
        CompanionDef(
            id = "aurelius",
            name = "Aurelius",
            role = "Arcangelo Solare",
            lore = "Invoca la luce della Cittadella per annientare l'Abisso.",
            unlockCost = 120_000.0,
            baseDps = 5_400.0,
            growthFactor = 1.145,
            roleRes = R.string.comp_aurelius_role,
            loreRes = R.string.comp_aurelius_lore
        )
    )

    val talents = listOf(
        TalentDef(
            id = "astral_might",
            name = "Furia Astrale",
            description = "+30% Danno Tocco per livello",
            baseShardCost = 2.0,
            maxLevel = 60L,
            bonusPerLevelPct = 30L,
            nameRes = R.string.talent_astral_might_name,
            descRes = R.string.talent_astral_might_desc
        ),
        TalentDef(
            id = "eternal_echo",
            name = "Eco della Squadra",
            description = "+30% DPS di tutti i compagni per livello",
            baseShardCost = 2.0,
            maxLevel = 60L,
            bonusPerLevelPct = 30L,
            nameRes = R.string.talent_eternal_echo_name,
            descRes = R.string.talent_eternal_echo_desc
        ),
        TalentDef(
            id = "midas_gaze",
            name = "Sguardo di Mida",
            description = "+25% Oro da mostri e boss per livello",
            baseShardCost = 3.0,
            maxLevel = 50L,
            bonusPerLevelPct = 25L,
            nameRes = R.string.talent_midas_gaze_name,
            descRes = R.string.talent_midas_gaze_desc
        ),
        TalentDef(
            id = "titan_slayer",
            name = "Cacciatore di Titani",
            description = "+35% Danno contro i Boss per livello",
            baseShardCost = 3.0,
            maxLevel = 50L,
            bonusPerLevelPct = 35L,
            nameRes = R.string.talent_titan_slayer_name,
            descRes = R.string.talent_titan_slayer_desc
        )
    )

    val quests = listOf(
        QuestDef(
            id = "slay_25",
            title = "Battesimo del Ferro",
            description = "Sconfiggi 25 mostri nell'arena",
            target = 25L,
            gemReward = 25L,
            titleRes = R.string.quest_slay_25_title,
            descRes = R.string.quest_slay_25_desc,
            progressExtractor = { it.monstersSlain }
        ),
        QuestDef(
            id = "taps_100",
            title = "Colpi Incessanti",
            description = "Esegui 100 attacchi rapidi (Tap)",
            target = 100L,
            gemReward = 20L,
            titleRes = R.string.quest_taps_100_title,
            descRes = R.string.quest_taps_100_desc,
            progressExtractor = { it.totalTaps }
        ),
        QuestDef(
            id = "stage_10",
            title = "Guardiano della Foresta",
            description = "Raggiungi lo Stage 10",
            target = 10L,
            gemReward = 40L,
            titleRes = R.string.quest_stage_10_title,
            descRes = R.string.quest_stage_10_desc,
            progressExtractor = { it.maxStage }
        ),
        QuestDef(
            id = "boss_5",
            title = "Ammazza-Titani",
            description = "Sconfiggi 5 Boss di capitolo",
            target = 5L,
            gemReward = 50L,
            titleRes = R.string.quest_boss_5_title,
            descRes = R.string.quest_boss_5_desc,
            progressExtractor = { it.bossesSlain }
        ),
        QuestDef(
            id = "forge_5",
            title = "Fabbro Leggendario",
            description = "Forgia 5 reliquie nella Forgia",
            target = 5L,
            gemReward = 45L,
            titleRes = R.string.quest_forge_5_title,
            descRes = R.string.quest_forge_5_desc,
            progressExtractor = { it.itemsForged }
        ),
        QuestDef(
            id = "slay_250",
            title = "Flagello delle Rovine",
            description = "Sconfiggi 250 mostri totali",
            target = 250L,
            gemReward = 75L,
            titleRes = R.string.quest_slay_250_title,
            descRes = R.string.quest_slay_250_desc,
            progressExtractor = { it.monstersSlain }
        ),
        QuestDef(
            id = "stage_30",
            title = "Conquistatore Astrale",
            description = "Raggiungi lo Stage 30",
            target = 30L,
            gemReward = 120L,
            titleRes = R.string.quest_stage_30_title,
            descRes = R.string.quest_stage_30_desc,
            progressExtractor = { it.maxStage }
        ),
        QuestDef(
            id = "prestige_1",
            title = "Prima Ascensione",
            description = "Completa 1 Rinascita Astrale",
            target = 1L,
            gemReward = 150L,
            titleRes = R.string.quest_prestige_1_title,
            descRes = R.string.quest_prestige_1_desc,
            progressExtractor = { it.prestigeCount }
        )
    )

    val objectives: List<ObjectiveDef> = listOf(
        ObjectiveDef("obj_taps_5", "Esegui 5 attacchi nell'arena", 5L, 30.0, 0L, R.string.obj_taps_5) { it.totalTaps },
        ObjectiveDef("obj_tap_lv2", "Potenzia Lama Solare al Lv.2", 2L, 45.0, 5L, R.string.obj_tap_lv2) { it.tapDamageLevel },
        ObjectiveDef("obj_kaelen_lv3", "Porta Kaelen almeno al Lv.3", 3L, 70.0, 5L, R.string.obj_kaelen_lv3) { it.companions["kaelen"] ?: 0L },
        ObjectiveDef("obj_boss_1", "Sconfiggi il boss allo Stage 5", 1L, 120.0, 15L, R.string.obj_boss_1) { it.bossesSlain },
        ObjectiveDef("obj_forge_1", "Forgia la prima reliquia", 1L, 150.0, 20L, R.string.obj_forge_1) { it.itemsForged },
        ObjectiveDef("obj_daily_1", "Completa una missione giornaliera", 1L, 200.0, 18L, R.string.obj_daily_1) { it.missionState.streakDays.toLong() },
        ObjectiveDef("obj_pvp_1", "Combatti nell'Arena dei Campioni", 1L, 220.0, 20L, R.string.obj_pvp_1) { it.pvpState.wins + it.pvpState.losses },
        ObjectiveDef("obj_lyra", "Sblocca Lyra (Arcanista)", 1L, 250.0, 15L, R.string.obj_lyra) { (it.companions["lyra"] ?: 0L).coerceAtMost(1L) },
        ObjectiveDef("obj_stage_10", "Raggiungi lo Stage 10", 10L, 450.0, 25L, R.string.obj_stage_10) { it.maxStage },
        ObjectiveDef("obj_stage_15", "Raggiungi lo Stage 15 (Ascensione)", 15L, 900.0, 30L, R.string.obj_stage_15) { it.maxStage },
        ObjectiveDef("obj_prestige_1", "Completa la Prima Ascensione", 1L, 500.0, 50L, R.string.obj_prestige_1) { it.prestigeCount },
        ObjectiveDef("obj_stage_25", "Entra nelle Rovine d'Ossidiana (Stage 26)", 26L, 5_000.0, 40L, R.string.obj_stage_25) { it.maxStage },
        ObjectiveDef("obj_stage_50", "Raggiungi lo Stage 50", 50L, 45_000.0, 75L, R.string.obj_stage_50) { it.maxStage },
        ObjectiveDef("obj_stage_100", "Raggiungi lo Stage 100", 100L, 1_500_000.0, 120L, R.string.obj_stage_100) { it.maxStage },
        ObjectiveDef("obj_stage_200", "Raggiungi lo Stage 200", 200L, 1e12, 200L, R.string.obj_stage_200) { it.maxStage }
    )

    fun currentObjective(profile: PlayerProfile, claimedObjectiveIds: Set<String>): ObjectiveDef {
        val nextFixed = objectives.firstOrNull { it.id !in claimedObjectiveIds }
        if (nextFixed != null) return nextFixed
        // Procedural milestone objective after all fixed objectives, capped cleanly at MAX_STAGE_CAP (10,000)
        val rawMilestone = ((profile.maxStage / 50L) + 1L) * 50L
        val nextMilestone = rawMilestone.coerceAtMost(MAX_STAGE_CAP)
        return ObjectiveDef(
            id = "obj_milestone_$nextMilestone",
            title = "Raggiungi lo Stage $nextMilestone",
            target = nextMilestone,
            goldReward = SafeMath.sanitize(enemyForStage(nextMilestone).goldReward * 8.0, min = 1000.0),
            gemReward = 100L,
            titleRes = R.string.obj_reach_stage_fmt,
            milestoneStageArg = nextMilestone,
            progressExtractor = { it.maxStage }
        )
    }

    fun biomeForStage(stage: Long): BiomeDef {
        val safeStage = stage.coerceAtLeast(1L)
        val idx = (((safeStage - 1L) / 25L) % biomes.size).toInt()
        return biomes[idx]
    }

    fun bossModifierForStage(stage: Long, prestigeCount: Long = 0L): BossModifier {
        val safeStage = stage.coerceAtLeast(1L)
        if (safeStage % 5L != 0L) return BossModifier.NONE
        // Keep the very first boss approachable for new players
        if (safeStage == 5L && prestigeCount == 0L) return BossModifier.NONE
        val pool = listOf(
            BossModifier.ARMORED,
            BossModifier.FRENZIED,
            BossModifier.REGENERATING,
            BossModifier.SHIELDED
        )
        val seed = kotlin.math.abs((safeStage / 5L) * 31L + prestigeCount * 17L)
        return pool[(seed % pool.size).toInt()]
    }

    fun normalEnemyHpForStage(stage: Long): Double {
        val safeStage = stage.coerceAtLeast(1L)
        val effectiveStageExp = (safeStage - 1L).coerceAtMost(3_900L).toDouble()
        val extraStages = (safeStage - 3_901L).coerceAtLeast(0L).toDouble()
        return SafeMath.sanitize(
            380.0 * 1.153.pow(effectiveStageExp) * 1.015.pow(extraStages),
            min = 250.0
        )
    }

    fun enemyForStage(stage: Long, prestigeCount: Long = 0L): EnemyTemplate {
        val safeStage = stage.coerceAtLeast(1L)
        val biome = biomeForStage(safeStage)
        val cycle = ((safeStage - 1L) / (25L * biomes.size)) + 1L
        val chapterLabel = if (cycle > 1L) "${biome.name} • Ciclo $cycle" else biome.name
        val isBoss = safeStage % 5L == 0L
        val modifier = if (isBoss) bossModifierForStage(safeStage, prestigeCount) else BossModifier.NONE

        // Fase 0 balanced pacing: Enemy HP (1.153^s) grows ahead of Enemy Gold (1.140^s),
        // targeting 3–8s normal kills and 20–45s boss kills (with skills) across all stages.
        val effectiveStageExp = (safeStage - 1L).coerceAtMost(3_900L).toDouble()
        val extraStages = (safeStage - 3_901L).coerceAtLeast(0L).toDouble()
        val baseHp = normalEnemyHpForStage(safeStage)
        val baseGold = SafeMath.sanitize(
            18.0 * 1.140.pow(effectiveStageExp) * 1.010.pow(extraStages),
            min = 12.0
        )

        val finalHp = if (isBoss) {
            SafeMath.sanitize(baseHp * 7.8 * modifier.hpMultiplier, min = 1_500.0)
        } else {
            baseHp
        }
        val goldReward = if (isBoss) {
            SafeMath.sanitize(baseGold * 6.0 * modifier.goldBonusMultiplier, min = 50.0)
        } else {
            baseGold
        }

        return if (isBoss) {
            val bossIdx = (((safeStage / 5L) - 1L) % biome.bossNames.size).toInt().coerceAtLeast(0)
            EnemyTemplate(
                name = biome.bossNames[bossIdx],
                subtitle = if (modifier == BossModifier.NONE) {
                    "Boss Guardiano • Stage $safeStage"
                } else {
                    "Boss ${modifier.displayName} • Stage $safeStage"
                },
                maxHp = finalHp,
                goldReward = goldReward,
                isBoss = true,
                chapterName = chapterLabel,
                biome = biome,
                bossModifier = modifier,
                nameRes = biome.bossNameRes.getOrElse(bossIdx) { 0 },
                subtitleRes = 0,
                stage = safeStage,
                cycle = cycle
            )
        } else {
            val mobIdx = ((safeStage - 1L) % biome.enemyPool.size).toInt()
            val (name, sub) = biome.enemyPool[mobIdx]
            val (nameRes, subRes) = biome.enemyPoolRes.getOrElse(mobIdx) { 0 to 0 }
            EnemyTemplate(
                name = name,
                subtitle = sub,
                maxHp = finalHp,
                goldReward = goldReward,
                isBoss = false,
                chapterName = chapterLabel,
                biome = biome,
                bossModifier = BossModifier.NONE,
                nameRes = nameRes,
                subtitleRes = subRes,
                stage = safeStage,
                cycle = cycle
            )
        }
    }

    fun tapUpgradeCost(level: Long): Double {
        val safeLv = (level - 1L).coerceAtLeast(0L).toDouble()
        return SafeMath.sanitize(ceil(16.0 * 1.145.pow(safeLv)), min = 16.0)
    }

    fun critUpgradeCost(level: Long): Double {
        val safeLv = level.coerceAtLeast(0L).toDouble()
        return SafeMath.sanitize(ceil(45.0 * 1.28.pow(safeLv)), min = 45.0)
    }

    fun goldUpgradeCost(level: Long): Double {
        val safeLv = level.coerceAtLeast(0L).toDouble()
        return SafeMath.sanitize(ceil(40.0 * 1.18.pow(safeLv)), min = 40.0)
    }

    fun companionUpgradeCost(def: CompanionDef, currentLevel: Long): Double {
        if (currentLevel <= 0L) return def.unlockCost
        val safeLv = currentLevel.toDouble()
        return SafeMath.sanitize(ceil(def.unlockCost * def.growthFactor.pow(safeLv)), min = def.unlockCost)
    }

    fun companionMultiUpgradeCost(def: CompanionDef, currentLevel: Long, levelsToAdd: Int): Double {
        var total = 0.0
        for (i in 0 until levelsToAdd) {
            total += companionUpgradeCost(def, currentLevel + i)
        }
        return SafeMath.sanitize(total, min = 0.0)
    }

    /**
     * Controlled milestone scaling every 25 levels: cost grows ~1.13^25 (~21x) while
     * DPS milestone grants 1.65x so progression remains paced and favors Ascension.
     */
    fun companionMilestoneMultiplier(level: Long): Double {
        if (level <= 0L) return 1.0
        var mult = 1.0
        if (level >= 10L) mult *= 1.40
        val tiers25 = (level / 25L).coerceAtMost(80L)
        if (tiers25 > 0L) {
            mult *= 1.65.pow(tiers25.toDouble())
        }
        return SafeMath.sanitize(mult, min = 1.0)
    }

    fun companionDps(def: CompanionDef, level: Long): Double {
        if (level <= 0L) return 0.0
        return SafeMath.sanitize(def.baseDps * level * companionMilestoneMultiplier(level), min = 0.0)
    }

    fun heroTapMilestoneMultiplier(level: Long): Double {
        val tiers25 = ((level - 1L).coerceAtLeast(0L) / 25L).coerceAtMost(80L)
        return if (tiers25 > 0L) SafeMath.sanitize(1.55.pow(tiers25.toDouble()), min = 1.0) else 1.0
    }

    fun nextHeroTapMilestone(level: Long): Long =
        (((level.coerceAtLeast(1L) - 1L) / 25L) + 1L) * 25L + 1L

    fun nextCompanionMilestone(level: Long): Long? {
        if (level >= MAX_COMPANION_LEVEL) return null
        if (level < 10L) return 10L
        val next25 = ((level / 25L) + 1L) * 25L
        return next25.coerceAtMost(MAX_COMPANION_LEVEL)
    }

    fun companionTraits(profile: PlayerProfile): CompanionTraitBonuses {
        val kaelenLv = (profile.companions["kaelen"] ?: 0L).coerceAtLeast(0L)
        val lyraLv = (profile.companions["lyra"] ?: 0L).coerceAtLeast(0L)
        val vornLv = (profile.companions["vorn"] ?: 0L).coerceAtLeast(0L)
        val seraLv = (profile.companions["sera"] ?: 0L).coerceAtLeast(0L)
        val aureliusLv = (profile.companions["aurelius"] ?: 0L).coerceAtLeast(0L)

        val kaelenTiers = (kaelenLv / 25L).coerceAtMost(8L)
        val lyraTiers = (lyraLv / 25L).coerceAtMost(8L)
        val lyraCdTiers = (lyraLv / 50L).coerceAtMost(6L)
        val vornTiers = (vornLv / 25L).coerceAtMost(8L)
        val seraTiers = (seraLv / 25L).coerceAtMost(12L)
        val aureliusTiers = (aureliusLv / 25L).coerceAtMost(10L)

        return CompanionTraitBonuses(
            partyToTapFraction = kaelenTiers * 0.01,
            critDamageAdditive = lyraTiers * 0.10,
            skillCooldownReductionFraction = lyraCdTiers * 0.02,
            bossDamageBonusFraction = vornTiers * 0.08,
            critChanceBonusPct = seraTiers * 0.5,
            goldBonusFraction = seraTiers * 0.08,
            globalPartyDpsBonusFraction = aureliusTiers * 0.05
        )
    }

    fun companionTraitText(id: String, level: Long, useEnglish: Boolean): String {
        val tiers25 = (level.coerceAtLeast(0L) / 25L)
        return when (id) {
            "kaelen" -> {
                val pct = (tiers25.coerceAtMost(8L) * 1L)
                if (useEnglish) "+$pct% Squad DPS -> Tap (every 25 Lv.)"
                else "+$pct% DPS Squadra -> Tocco (ogni 25 Lv.)"
            }
            "lyra" -> {
                val critPct = (tiers25.coerceAtMost(8L) * 10L)
                val cdPct = ((level.coerceAtLeast(0L) / 50L).coerceAtMost(6L) * 2L)
                if (useEnglish) "+$critPct% Crit Dmg • -$cdPct% Skill CD"
                else "+$critPct% Danno Crit • -$cdPct% Ricarica"
            }
            "vorn" -> {
                val bossPct = (tiers25.coerceAtMost(8L) * 8L)
                if (useEnglish) "+$bossPct% Boss Damage (every 25 Lv.)"
                else "+$bossPct% Danno ai Boss (ogni 25 Lv.)"
            }
            "sera" -> {
                val critPct = tiers25.coerceAtMost(12L) * 0.5
                val goldPct = tiers25.coerceAtMost(12L) * 8L
                if (useEnglish) "+${String.format(Locale.US, "%.1f", critPct)}% Crit • +$goldPct% Gold"
                else "+${String.format(Locale.US, "%.1f", critPct)}% Crit • +$goldPct% Oro"
            }
            "aurelius" -> {
                val auraPct = (tiers25.coerceAtMost(10L) * 5L)
                if (useEnglish) "+$auraPct% Global Squad DPS Aura"
                else "+$auraPct% Aura DPS Squadra Globale"
            }
            else -> ""
        }
    }

    fun talentCost(def: TalentDef, currentLevel: Long): Double =
        SafeMath.sanitize(def.baseShardCost + currentLevel * 2.0, min = def.baseShardCost)

    fun maxUpgradeLevelFor(item: EquipmentItem): Long =
        Rarity.fromRaw(item.rarity).maxUpgradeLevel

    fun isItemAtMaxLevel(item: EquipmentItem): Boolean =
        item.upgradeLevel >= maxUpgradeLevelFor(item)

    fun additiveLevelMultiplier(rarity: Rarity, level: Long): Double =
        1.0 + (level.coerceAtLeast(1L) - 1L).toDouble() * rarity.upgradeBonusPctPerLevel

    fun recoveredBaseStats(item: EquipmentItem): Pair<Double, Double> {
        val rarity = Rarity.fromRaw(item.rarity)
        val clampedLv = item.upgradeLevel.coerceIn(1L, rarity.maxUpgradeLevel)
        val curMult = additiveLevelMultiplier(rarity, clampedLv).coerceAtLeast(1.0)
        val baseAtk = SafeMath.sanitize(item.atkBonus / curMult, min = 1.0)
        val baseDps = SafeMath.sanitize(item.dpsMultiplierPct / curMult, min = 1.0)
        return baseAtk to baseDps
    }

    fun empowerGemCost(item: EquipmentItem): Long {
        val rarity = Rarity.fromRaw(item.rarity)
        val safeLv = item.upgradeLevel.coerceIn(1L, rarity.maxUpgradeLevel)
        val base = 20L + rarity.ordinal * 15L
        val step = 25L + rarity.ordinal * 20L
        return base + (safeLv - 1L) * step
    }

    fun equipmentAtkStageScale(maxStage: Long, rarity: Rarity): Double {
        val s = (maxStage.coerceAtLeast(1L) - 1L).coerceAtMost(2500L).toDouble()
        return SafeMath.sanitize(1.116.pow(s) * rarity.statScale, min = 1.0)
    }

    fun equipmentDpsStageScale(maxStage: Long, rarity: Rarity): Double {
        val s = (maxStage.coerceAtLeast(1L) - 1L).coerceAtMost(2500L).toDouble()
        return SafeMath.sanitize(1.044.pow(s) * rarity.statScale, min = 1.0)
    }

    fun canonicalEquipmentBaseStats(slot: EquipSlot, rarity: Rarity, maxStage: Long): Pair<Double, Double> {
        val atkScale = equipmentAtkStageScale(maxStage, rarity)
        val dpsScale = equipmentDpsStageScale(maxStage, rarity)
        val atk = when (slot) {
            EquipSlot.WEAPON -> SafeMath.sanitize(4.5 * atkScale, min = 1.0)
            EquipSlot.RING -> SafeMath.sanitize(2.25 * atkScale, min = 1.0)
            else -> SafeMath.sanitize(1.1 * atkScale, min = 1.0)
        }
        val dps = when (slot) {
            EquipSlot.ARMOR -> SafeMath.sanitize(5.0 * dpsScale, min = 1.0)
            EquipSlot.AMULET -> SafeMath.sanitize(6.5 * dpsScale, min = 1.0)
            else -> SafeMath.sanitize(2.5 * dpsScale, min = 1.0)
        }
        return atk to dps
    }

    fun equipmentUpgradeCost(item: EquipmentItem): Double {
        val rarity = Rarity.fromRaw(item.rarity)
        val slot = EquipSlot.fromRaw(item.slot)
        val rarityFactor = when (rarity) {
            Rarity.COMMON -> 1.0
            Rarity.RARE -> 2.2
            Rarity.EPIC -> 4.2
            Rarity.LEGENDARY -> 9.0
        }
        val (baseAtk, baseDps) = recoveredBaseStats(item)
        val atkFactor = when (slot) {
            EquipSlot.WEAPON -> baseAtk / (4.5 * rarity.statScale)
            EquipSlot.RING -> baseAtk / (2.25 * rarity.statScale)
            else -> baseAtk / (1.1 * rarity.statScale)
        }.coerceIn(1.0, 1e80)
        val dpsFactor = when (slot) {
            EquipSlot.ARMOR -> baseDps / (5.0 * rarity.statScale)
            EquipSlot.AMULET -> baseDps / (6.5 * rarity.statScale)
            else -> baseDps / (2.5 * rarity.statScale)
        }.coerceIn(1.0, 1e45)
        val slotStageFactor = maxOf(atkFactor, dpsFactor.pow(2.55)).coerceIn(1.0, 1e80)
        val tierScale = SafeMath.sanitize(slotStageFactor.pow(1.26), min = 1.0, max = 1e90)
        val safeLv = (item.upgradeLevel - 1L).coerceAtLeast(0L).coerceAtMost(rarity.maxUpgradeLevel).toDouble()
        return SafeMath.sanitize(ceil(75.0 * rarityFactor * tierScale * 2.92.pow(safeLv)), min = 75.0)
    }

    fun nextUpgradedEquipment(item: EquipmentItem): EquipmentItem {
        val rarity = Rarity.fromRaw(item.rarity)
        val maxLv = rarity.maxUpgradeLevel
        if (item.upgradeLevel >= maxLv) return item
        val nextLv = (item.upgradeLevel + 1L).coerceAtMost(maxLv)
        val (baseAtk, baseDps) = recoveredBaseStats(item)
        val nextMult = additiveLevelMultiplier(rarity, nextLv)
        return item.copy(
            upgradeLevel = nextLv,
            atkBonus = SafeMath.sanitize(baseAtk * nextMult, min = 1.0),
            dpsMultiplierPct = SafeMath.sanitize(baseDps * nextMult, min = 1.0)
        )
    }

    fun nextEmpoweredEquipment(item: EquipmentItem): EquipmentItem {
        val rarity = Rarity.fromRaw(item.rarity)
        val maxLv = rarity.maxUpgradeLevel
        if (item.upgradeLevel >= maxLv) return item
        val nextLv = (item.upgradeLevel + 1L).coerceAtMost(maxLv)
        val (baseAtk, baseDps) = recoveredBaseStats(item)
        val nextMult = additiveLevelMultiplier(rarity, nextLv)
        val slot = EquipSlot.fromRaw(item.slot)
        val grantMilestoneBonus = nextLv % 3L == 0L || nextLv == maxLv
        val nextCrit = if (grantMilestoneBonus && (item.critBonusPct > 0L || slot == EquipSlot.WEAPON || slot == EquipSlot.RING)) {
            (item.critBonusPct + 1L).coerceAtMost(35L)
        } else {
            item.critBonusPct
        }
        val nextGold = if (grantMilestoneBonus && (item.goldBonusPct > 0L || slot == EquipSlot.ARMOR || slot == EquipSlot.AMULET)) {
            (item.goldBonusPct + 2L).coerceAtMost(80L)
        } else {
            item.goldBonusPct
        }
        return item.copy(
            upgradeLevel = nextLv,
            atkBonus = SafeMath.sanitize(baseAtk * nextMult, min = 1.0),
            dpsMultiplierPct = SafeMath.sanitize(baseDps * nextMult, min = 1.0),
            critBonusPct = nextCrit,
            goldBonusPct = nextGold
        )
    }

    fun forgeGoldCost(
        maxStage: Long,
        weeklyEvent: WeeklyEventType? = null,
        talents: Map<String, Long> = emptyMap()
    ): Double {
        val safeStage = (maxStage - 1L).coerceAtLeast(0L).toDouble()
        val base = SafeMath.sanitize(ceil(160.0 * 1.140.pow(safeStage)), min = 160.0)
        val eventScale = if (weeklyEvent == WeeklyEventType.MASTER_FORGE) 0.80 else 1.0
        val masteryDiscount = MasteryCatalog.forgeCostDiscountScale(talents)
        return SafeMath.sanitize(ceil(base * eventScale * masteryDiscount), min = 100.0)
    }

    fun computePrestigeShards(
        stage: Long,
        weeklyEvent: WeeklyEventType? = null,
        talents: Map<String, Long> = emptyMap()
    ): Double {
        if (stage < 15L) return 0.0
        val raw = floor(1.2 * ((stage - 5L).coerceAtLeast(10L) / 10.0).pow(1.45))
        val base = SafeMath.sanitize(raw, min = 1.0)
        val eventScale = if (weeklyEvent == WeeklyEventType.ASTRAL_RIFT) 1.30 else 1.0
        val masteryScale = MasteryCatalog.prestigeGainMultiplier(talents)
        return SafeMath.sanitize(ceil(base * eventScale * masteryScale), min = 1.0)
    }

    /**
     * Lossless/fair one-time equipment migration to the rebalanced rarity-cap additive economy (v3):
     * - Clamps any legacy item above its rarity cap (Common 10, Rare 15, Epic 20, Legendary 25).
     * - Normalizes exponential legacy stat bloat into the canonical additive curve for maxStage.
     * - On legacy/v2 catch-up (forceLegacyCheck = true), lifts equipped relics that were crushed
     *   below the fair v3 stage baseline (e.g. old 1.028^s) back to playable power for maxStage.
     * - Compensates excess levels / trimmed bloat with Gems and Astral Shards.
     */
    fun migrateEquipmentEconomy(
        equipment: List<EquipmentItem>,
        maxStage: Long,
        forceLegacyCheck: Boolean = false
    ): EquipmentMigrationResult {
        if (equipment.isEmpty()) {
            return EquipmentMigrationResult(
                migratedItems = emptyList(),
                changedItems = emptyList(),
                itemsAdjusted = 0,
                maxOldLevel = 1L,
                maxNewLevel = 1L,
                gemsGranted = 0L,
                shardsGranted = 0.0
            )
        }
        val safeStage = maxStage.coerceAtLeast(1L)
        var adjustedCount = 0
        var maxOldLv = 1L
        var maxNewLv = 1L
        var totalGems = 0L
        var totalShards = 0.0
        val changedItems = mutableListOf<EquipmentItem>()

        val migrated = equipment.map { item ->
            val rarity = Rarity.fromRaw(item.rarity)
            val slot = EquipSlot.fromRaw(item.slot)
            val cap = rarity.maxUpgradeLevel

            val (canonicalAtkLv1, canonicalDpsLv1) = canonicalEquipmentBaseStats(slot, rarity, safeStage)
            val (catchUpAtkLv1, catchUpDpsLv1) = canonicalEquipmentBaseStats(
                slot,
                rarity,
                (safeStage * 0.90).toLong().coerceAtLeast(1L)
            )

            val capMult = additiveLevelMultiplier(rarity, cap)
            val atkCeiling = maxOf(500.0, canonicalAtkLv1 * capMult * 2.5)
            val dpsCeiling = maxOf(150.0, canonicalDpsLv1 * capMult * 2.5)

            val oldLv = item.upgradeLevel.coerceAtLeast(1L)
            val newLv = oldLv.coerceIn(1L, cap)
            val targetMult = additiveLevelMultiplier(rarity, newLv)

            val exceedsCap = oldLv > cap
            val exceedsPowerCeiling = item.atkBonus > atkCeiling || item.dpsMultiplierPct > dpsCeiling
            val crushedBelowV3Baseline = forceLegacyCheck &&
                safeStage >= 15L &&
                item.equipped &&
                (item.atkBonus < catchUpAtkLv1 * targetMult * 0.85 ||
                    item.dpsMultiplierPct < catchUpDpsLv1 * targetMult * 0.85)

            if (!exceedsCap && !exceedsPowerCeiling && !crushedBelowV3Baseline) {
                item
            } else {
                val excessLevels = (oldLv - cap).coerceAtLeast(0L)
                val (minStarterAtk, minStarterDps) = canonicalEquipmentBaseStats(slot, rarity, 1L)

                val newAtk = when {
                    exceedsCap || exceedsPowerCeiling ->
                        canonicalAtkLv1 * targetMult
                    crushedBelowV3Baseline ->
                        maxOf(item.atkBonus, catchUpAtkLv1 * targetMult)
                    else ->
                        item.atkBonus.coerceAtLeast(minStarterAtk * targetMult)
                }
                val newDps = when {
                    exceedsCap || exceedsPowerCeiling ->
                        canonicalDpsLv1 * targetMult
                    crushedBelowV3Baseline ->
                        maxOf(item.dpsMultiplierPct, catchUpDpsLv1 * targetMult)
                    else ->
                        item.dpsMultiplierPct.coerceAtLeast(minStarterDps * targetMult)
                }
                val critCap = (1L + rarity.ordinal * 2L + (newLv / 3L) + 2L).coerceAtMost(35L)
                val goldCap = (5L + rarity.ordinal * 6L + (newLv / 3L) * 2L + 4L).coerceAtMost(80L)

                val updatedItem = item.copy(
                    upgradeLevel = newLv,
                    atkBonus = SafeMath.sanitize(newAtk, min = 1.0),
                    dpsMultiplierPct = SafeMath.sanitize(newDps, min = 1.0),
                    critBonusPct = item.critBonusPct.coerceIn(0L, critCap),
                    goldBonusPct = item.goldBonusPct.coerceIn(0L, goldCap)
                )

                val itemGems = when {
                    excessLevels > 0L -> (excessLevels * (1L + rarity.ordinal)).coerceIn(10L, 500L)
                    crushedBelowV3Baseline -> 0L
                    else -> 15L
                }
                val itemShards = when {
                    excessLevels > 0L -> 1.0 + floor(excessLevels / 25.0)
                    crushedBelowV3Baseline -> 0.0
                    else -> 1.0
                }

                adjustedCount++
                maxOldLv = maxOf(maxOldLv, oldLv)
                maxNewLv = maxOf(maxNewLv, newLv)
                totalGems = (totalGems + itemGems).coerceAtMost(2_000L)
                totalShards = (totalShards + itemShards).coerceAtMost(250.0)
                changedItems.add(updatedItem)
                updatedItem
            }
        }

        return EquipmentMigrationResult(
            migratedItems = migrated,
            changedItems = changedItems,
            itemsAdjusted = adjustedCount,
            maxOldLevel = maxOldLv,
            maxNewLevel = maxNewLv,
            gemsGranted = totalGems,
            shardsGranted = totalShards
        )
    }

    /**
     * One-time v3 power-floor safeguard: ensures a migrated existing player at maxStage >= 20
     * can defeat normal enemies at their reached stage within ~6.5s without restarting or grinding.
     * Formula: extraShards = ceil(currentEffectiveShards * (neededMult - 1.0)), capped at 150 shards.
     */
    fun computeV3PowerFloorShardCompensation(
        profile: PlayerProfile,
        equipment: List<EquipmentItem>,
        weeklyEvent: WeeklyEventType? = null,
        targetNormalTtkSec: Double = 6.5,
        tapsPerSec: Double = 4.0
    ): Double {
        if (profile.maxStage < 20L) return 0.0
        val stats = computeStats(profile, equipment, weeklyEvent)
        val enemy = enemyForStage(profile.maxStage, profile.prestigeCount)
        val critChance = (stats.critChancePct / 100.0).coerceIn(0.0, 1.0)
        val effectiveDps = (stats.partyDps + stats.tapDamage * tapsPerSec * (1.0 + critChance * (stats.critMultiplier - 1.0)))
            .coerceAtLeast(1.0)
        val curTtk = enemy.maxHp / effectiveDps
        if (curTtk <= targetNormalTtkSec) return 0.0

        val neededMult = (curTtk / targetNormalTtkSec).coerceAtLeast(1.0)
        val currentShardMult = MasteryCatalog.shardDamageMultiplier(profile).coerceAtLeast(1.0)
        // Each uninvested/lifetime shard adds +0.35 to shardMultiplier (1.0 + totalShards * 0.35)
        val extraShardsRaw = ceil((currentShardMult * (neededMult - 1.0)) / 0.35)
        return SafeMath.sanitize(extraShardsRaw, min = 0.0, max = 150.0)
    }

    fun calculateEffectiveCombatDps(
        tapDamage: Double,
        partyDps: Double,
        critChancePct: Double = 0.0,
        critMultiplier: Double = 1.0,
        tapsPerSec: Double = 2.0
    ): Double {
        val safeCritChance = (critChancePct / 100.0).coerceIn(0.0, 1.0)
        val safeCritMult = critMultiplier.coerceAtLeast(1.0)
        val critFactor = 1.0 + safeCritChance * (safeCritMult - 1.0)
        val effectiveTapDps = tapDamage.coerceAtLeast(0.0) * tapsPerSec.coerceAtLeast(0.0) * critFactor
        return SafeMath.sanitize(partyDps.coerceAtLeast(0.0) + effectiveTapDps, min = 1.0)
    }

    fun calculateEffectiveCombatDps(stats: ComputedStats, tapsPerSec: Double = 2.0): Double =
        calculateEffectiveCombatDps(
            tapDamage = stats.tapDamage,
            partyDps = stats.partyDps,
            critChancePct = stats.critChancePct,
            critMultiplier = stats.critMultiplier,
            tapsPerSec = tapsPerSec
        )

    fun estimateNormalEnemyKillTime(
        stage: Long,
        effectiveDps: Double
    ): Double {
        val enemyHp = normalEnemyHpForStage(stage)
        val safeDps = effectiveDps.coerceAtLeast(1.0)
        return SafeMath.sanitize(enemyHp / safeDps, min = 0.001)
    }

    fun findHighestPlayableStage(
        currentStage: Long,
        effectiveDps: Double,
        minTtkSec: Double = 3.0,
        maxTtkSec: Double = 8.0
    ): Long {
        val safeDps = effectiveDps.coerceAtLeast(1.0)
        val maxSafeStage = currentStage.coerceAtLeast(1L)

        val targetHp = maxTtkSec * safeDps
        val ln1153 = kotlin.math.ln(1.153)
        val rawStage = if (targetHp > 380.0) {
            floor(1.0 + kotlin.math.ln(targetHp / 380.0) / ln1153).toLong()
        } else {
            1L
        }
        val approxStage = rawStage.coerceIn(1L, maxSafeStage)

        var candidate = approxStage
        while (candidate < maxSafeStage && estimateNormalEnemyKillTime(candidate + 1L, safeDps) <= maxTtkSec) {
            candidate++
        }
        while (candidate > 1L && estimateNormalEnemyKillTime(candidate, safeDps) > maxTtkSec) {
            candidate--
        }
        return candidate.coerceIn(1L, maxSafeStage)
    }

    fun checkAndRescaleBlockedProfile(
        profile: PlayerProfile,
        stats: ComputedStats
    ): StageRescaleResult {
        val effectiveDps = calculateEffectiveCombatDps(stats)
        val currentTtk = estimateNormalEnemyKillTime(profile.stage, effectiveDps)

        if (currentTtk <= 60.0) {
            return StageRescaleResult(
                wasRescaled = false,
                stageBefore = profile.stage,
                stageAfter = profile.stage,
                killTimeBeforeSec = currentTtk,
                killTimeAfterSec = currentTtk,
                gemsGranted = 0L,
                shardsGranted = 0.0,
                updatedProfile = profile
            )
        }

        val targetStage = findHighestPlayableStage(profile.stage, effectiveDps)
        val newTtk = estimateNormalEnemyKillTime(targetStage, effectiveDps)
        val lostStages = (profile.stage - targetStage).coerceAtLeast(0L)

        val gemsGranted = lostStages * 1L
        val shardsGranted = lostStages * 2.0

        val rescaledProfile = profile.copy(
            stage = targetStage,
            maxStage = targetStage,
            gems = (profile.gems + gemsGranted).coerceIn(0L, 100_000_000L),
            astralShards = SafeMath.sanitize(profile.astralShards + shardsGranted)
        )

        return StageRescaleResult(
            wasRescaled = true,
            stageBefore = profile.stage,
            stageAfter = targetStage,
            killTimeBeforeSec = currentTtk,
            killTimeAfterSec = newTtk,
            gemsGranted = gemsGranted,
            shardsGranted = shardsGranted,
            updatedProfile = rescaledProfile
        )
    }

    fun checkAndRescaleBlockedProfile(
        profile: PlayerProfile,
        equipment: List<EquipmentItem>,
        weeklyEvent: WeeklyEventType? = null
    ): StageRescaleResult {
        val stats = computeStats(profile, equipment, weeklyEvent)
        return checkAndRescaleBlockedProfile(profile, stats)
    }

    fun auditStagePacing(
        stage: Long,
        adequateDps: Double,
        minTargetSec: Double = 3.0,
        maxTargetSec: Double = 8.0,
        maxAllowedSec: Double = 60.0
    ): PacingAuditResult {
        val safeStage = stage.coerceAtLeast(1L)
        val hp = normalEnemyHpForStage(safeStage)
        val ttk = estimateNormalEnemyKillTime(safeStage, adequateDps)
        val isTarget = ttk in minTargetSec..maxTargetSec
        val isPlayable = ttk <= maxAllowedSec
        val warning = when {
            ttk > maxAllowedSec -> "CRITICO: Stage $safeStage TTK ${formatCompactNumber(ttk)}s supera il blocco di ${maxAllowedSec}s."
            ttk > maxTargetSec -> "ATTENZIONE: Stage $safeStage TTK ${formatCompactNumber(ttk)}s supera il target di ${maxTargetSec}s."
            ttk < minTargetSec -> "INFORMATIVO: Stage $safeStage TTK ${formatCompactNumber(ttk)}s inferiore al minimo di ${minTargetSec}s."
            else -> null
        }
        return PacingAuditResult(
            stage = safeStage,
            normalEnemyHp = hp,
            adequateDps = adequateDps,
            estimatedKillTimeSec = ttk,
            isTargetPaced = isTarget,
            isPlayable = isPlayable,
            warningMessage = warning
        )
    }

    fun auditReachableStagesPacing(
        sampleStages: List<Long>,
        dpsEstimator: (Long) -> Double
    ): List<PacingAuditResult> {
        return sampleStages.map { s -> auditStagePacing(s, dpsEstimator(s)) }
    }

    const val MAX_INVENTORY_SIZE = 60

    fun canForgeIntoInventory(currentSize: Int, maxSize: Int = MAX_INVENTORY_SIZE): Boolean =
        currentSize < maxSize

    /**
     * Deterministic rating used for sorting, selecting the weakest unequipped item,
     * and keeping the strongest relic when normalizing duplicate equipped slots.
     */
    fun equipmentPowerScore(item: EquipmentItem): Double {
        val rarityOrdinal = Rarity.fromRaw(item.rarity).ordinal.toDouble()
        val score = SafeMath.sanitize(item.atkBonus) * 2.0 +
            SafeMath.sanitize(item.dpsMultiplierPct) * 3.5 +
            item.critBonusPct.coerceAtLeast(0L) * 12.0 +
            item.goldBonusPct.coerceAtLeast(0L) * 4.0 +
            rarityOrdinal * 5.0 +
            item.upgradeLevel.coerceAtLeast(1L) * 2.0 +
            (if (item.setId.isNotBlank()) 10.0 else 0.0) +
            (if (item.affixId.isNotBlank()) SafeMath.sanitize(item.affixValue, min = 0.0, max = 30.0) * 1.5 else 0.0)
        return SafeMath.sanitize(score, min = 0.0)
    }

    private val strongestItemComparator: Comparator<EquipmentItem> =
        compareByDescending<EquipmentItem> { equipmentPowerScore(it) }
            .thenByDescending { Rarity.fromRaw(it.rarity).ordinal }
            .thenByDescending { it.upgradeLevel }
            .thenBy { it.id }

    /**
     * Returns at most one equipped item per EquipSlot, choosing the strongest one
     * if corrupted data ever contains multiple equipped items for the same slot.
     */
    fun effectiveEquippedBySlot(equipment: List<EquipmentItem>): Map<EquipSlot, EquipmentItem> {
        return equipment
            .filter { it.equipped }
            .groupBy { EquipSlot.fromRaw(it.slot) }
            .mapValues { (_, itemsInSlot) ->
                itemsInSlot.sortedWith(strongestItemComparator).first()
            }
    }

    /**
     * Normalizes an inventory list so at most one item per slot has equipped = true.
     * Returns the normalized list alongside the duplicate items that must be unequipped on Firestore.
     */
    fun normalizeEquippedPerSlot(equipment: List<EquipmentItem>): Pair<List<EquipmentItem>, List<EquipmentItem>> {
        val winners = effectiveEquippedBySlot(equipment)
        val winnerKeys = winners.values.map { it.id to EquipSlot.fromRaw(it.slot) }.toSet()
        val unequippedDuplicates = mutableListOf<EquipmentItem>()
        val winnerIdBySlot = mutableMapOf<EquipSlot, String>()
        val blankWinnerSeenForSlot = mutableSetOf<EquipSlot>()

        val normalized = equipment.map { item ->
            if (!item.equipped) {
                item
            } else {
                val slot = EquipSlot.fromRaw(item.slot)
                val winner = winners[slot]
                val isWinner = if (winner != null && winner.id.isNotBlank()) {
                    item.id == winner.id && winnerIdBySlot.putIfAbsent(slot, item.id) == null
                } else {
                    winner != null && item == winner && blankWinnerSeenForSlot.add(slot)
                }
                if (isWinner && (item.id to slot) in winnerKeys) {
                    item
                } else {
                    unequippedDuplicates.add(item.copy(equipped = false))
                    item.copy(equipped = false)
                }
            }
        }
        return normalized to unequippedDuplicates
    }

    /**
     * Produces the updated local list when equipping targetItem, guaranteeing strictly
     * one equipped item in targetItem's slot (and preserving single-slot invariant across all slots).
     */
    fun applyEquipLocally(previousEquipment: List<EquipmentItem>, targetItem: EquipmentItem): List<EquipmentItem> {
        val targetSlot = EquipSlot.fromRaw(targetItem.slot)
        val updated = previousEquipment.map { existing ->
            val slot = EquipSlot.fromRaw(existing.slot)
            when {
                existing.id == targetItem.id -> existing.copy(equipped = true)
                slot == targetSlot && existing.equipped -> existing.copy(equipped = false)
                else -> existing
            }
        }
        return normalizeEquippedPerSlot(updated).first
    }

    fun weakestUnequippedItem(equipment: List<EquipmentItem>): EquipmentItem? {
        return equipment
            .filter { !it.equipped }
            .minWithOrNull(
                compareBy<EquipmentItem> { equipmentPowerScore(it) }
                    .thenBy { Rarity.fromRaw(it.rarity).ordinal }
                    .thenBy { it.upgradeLevel }
                    .thenBy { it.id }
            )
    }

    fun commonUnequippedItems(equipment: List<EquipmentItem>): List<EquipmentItem> {
        return equipment.filter { !it.equipped && Rarity.fromRaw(it.rarity) == Rarity.COMMON }
    }

    fun totalSalvageGems(items: List<EquipmentItem>): Long {
        return items.sumOf { Rarity.fromRaw(it.rarity).gemSalvage }
    }

    fun computeStats(
        profile: PlayerProfile,
        equipment: List<EquipmentItem>,
        weeklyEvent: WeeklyEventType? = null
    ): ComputedStats {
        if (MasteryCatalog.hasLegacyTalents(profile.talents)) {
            return computeLegacyStatsForMigration(profile, equipment, weeklyEvent)
        }

        val heroClass = HeroClass.fromRaw(profile.heroClass)
        val equippedItems = effectiveEquippedBySlot(equipment).values
        val relicAmp = MasteryCatalog.relicAmplificationMultiplier(profile.talents)
        val setBonuses = GearSetCatalog.computeBonuses(equippedItems)
        val blessingBonuses = BlessingCatalog.computeBonuses(profile.blessingRanks)
        val formationBonuses = FormationCatalog.computeBonuses(
            companions = profile.companions,
            formation = profile.companionFormation,
            backBlessingBonus = blessingBonuses.backRowBonusFraction
        )

        val equipAtk = SafeMath.sanitize(equippedItems.sumOf { SafeMath.sanitize(it.atkBonus) * relicAmp })
        val equipDpsPct = SafeMath.sanitize(equippedItems.sumOf { SafeMath.sanitize(it.dpsMultiplierPct) * relicAmp })
        val equipCritPct = equippedItems.sumOf { it.critBonusPct }.toDouble() * relicAmp
        val equipGoldPct = equippedItems.sumOf { it.goldBonusPct }.toDouble() * relicAmp

        // Option (a): Both possessed & invested Astral Shards amplify hero damage (+35% per shard)
        val shardMultiplier = MasteryCatalog.shardDamageMultiplier(profile)
        val traits = companionTraits(profile)

        val rawPartyDps = companions.sumOf { def ->
            val lv = (profile.companions[def.id] ?: 0L).coerceIn(0L, MAX_COMPANION_LEVEL)
            val rowMult = if (lv > 0L) {
                FormationCatalog.companionDpsRowMultiplier(
                    companionId = def.id,
                    formation = profile.companionFormation,
                    frontBlessingBonus = blessingBonuses.frontRowBonusFraction
                )
            } else {
                1.0
            }
            companionDps(def, lv) * rowMult
        }
        val partyDps = SafeMath.sanitize(
            rawPartyDps *
                heroClass.dpsBonusMultiplier *
                shardMultiplier *
                (1.0 + equipDpsPct / 100.0) *
                MasteryCatalog.partyDpsMultiplier(profile.talents) *
                (1.0 + traits.globalPartyDpsBonusFraction) *
                (1.0 + setBonuses.partyDpsBonusFraction + blessingBonuses.partyDpsBonusFraction + formationBonuses.partyDpsBonusFraction),
            min = 1.0
        )

        val tapLv = profile.tapDamageLevel.coerceIn(1L, MAX_TAP_LEVEL)
        val partyToTapFraction = traits.partyToTapFraction + MasteryCatalog.partyToTapFraction(profile.talents)
        val baseTap = (8.0 + (tapLv - 1L) * 5.0) * heroTapMilestoneMultiplier(tapLv) + equipAtk
        val scaledBaseTap = SafeMath.sanitize(
            baseTap *
                heroClass.tapBonusMultiplier *
                shardMultiplier *
                MasteryCatalog.tapMultiplier(profile.talents) *
                (1.0 + setBonuses.tapBonusFraction + blessingBonuses.tapBonusFraction),
            min = 1.0
        )
        val tapDamage = SafeMath.sanitize(scaledBaseTap + partyDps * partyToTapFraction, min = 1.0)

        val bloodMoonCritBonus = if (weeklyEvent == WeeklyEventType.BLOOD_MOON) 6.0 else 0.0
        val critCap = (
            (if (weeklyEvent == WeeklyEventType.BLOOD_MOON) 81.0 else 75.0) +
                MasteryCatalog.critChanceAdditivePct(profile.talents) +
                traits.critChanceBonusPct
            ).coerceAtMost(95.0)

        val critChancePct = SafeMath.sanitize(
            5.0 +
                profile.critChanceLevel.coerceIn(0L, MAX_CRIT_LEVEL) * 1.5 +
                heroClass.critBonusPct +
                equipCritPct +
                bloodMoonCritBonus +
                MasteryCatalog.critChanceAdditivePct(profile.talents) +
                traits.critChanceBonusPct +
                setBonuses.critChanceBonusPct +
                blessingBonuses.critChanceBonusPct +
                formationBonuses.critChanceBonusPct,
            min = 5.0,
            max = critCap
        )

        val baseCritMult = (
            2.25 +
                MasteryCatalog.critDamageAdditive(profile.talents) +
                traits.critDamageAdditive +
                setBonuses.critMultAdditive +
                formationBonuses.critMultAdditive
            )
        val critMultiplier = SafeMath.sanitize(
            if (weeklyEvent == WeeklyEventType.BLOOD_MOON) baseCritMult * 1.25 else baseCritMult,
            min = 2.0
        )

        val goldEventMult = if (weeklyEvent == WeeklyEventType.GOLD_TIDE) 1.50 else 1.0
        val goldMultiplier = SafeMath.sanitize(
            (
                1.0 +
                    profile.goldBonusLevel.coerceIn(0L, MAX_GOLD_LEVEL) * 0.10 +
                    equipGoldPct / 100.0 +
                    traits.goldBonusFraction +
                    setBonuses.goldBonusFraction +
                    blessingBonuses.goldBonusFraction +
                    formationBonuses.goldBonusFraction
                ) * heroClass.goldBonusMultiplier *
                goldEventMult *
                MasteryCatalog.goldMultiplier(profile.talents),
            min = 1.0
        )

        val bossDamageMultiplier = SafeMath.sanitize(
            MasteryCatalog.bossDamageMultiplier(profile.talents) *
                (1.0 + traits.bossDamageBonusFraction + setBonuses.bossDamageBonusFraction + blessingBonuses.bossDamageBonusFraction + formationBonuses.bossDamageBonusFraction),
            min = 1.0
        )
        val companionBossMult = SafeMath.sanitize(
            MasteryCatalog.companionBossDamageMultiplier(profile.talents),
            min = 1.0
        )
        val extraCdRed = (setBonuses.cooldownReductionFraction + blessingBonuses.cooldownReductionFraction + formationBonuses.cooldownReductionFraction)
            .coerceIn(0.0, 0.30)
        val skillCooldownScale = (MasteryCatalog.skillCooldownScale(profile.talents) * (1.0 - traits.skillCooldownReductionFraction) * (1.0 - extraCdRed))
            .coerceIn(0.55, 1.0)

        val totalPower = SafeMath.sanitize(
            tapDamage * 2.0 + partyDps * 3.0 + profile.maxStage * 25.0,
            min = 1.0
        )
        val baseShards = computePrestigeShards(profile.stage, weeklyEvent, profile.talents)
        val prestigeShardsEarned = SafeMath.sanitize(baseShards * (1.0 + blessingBonuses.shardBonusFraction), min = 0.0)

        return ComputedStats(
            tapDamage = tapDamage,
            partyDps = partyDps,
            critChancePct = critChancePct,
            critMultiplier = critMultiplier,
            goldMultiplier = goldMultiplier,
            bossDamageMultiplier = bossDamageMultiplier,
            totalPower = totalPower,
            prestigeShardsEarned = prestigeShardsEarned,
            companionBossDamageMultiplier = companionBossMult,
            critGoldFraction = MasteryCatalog.critGoldFraction(profile.talents),
            skillCooldownScale = skillCooldownScale,
            solarSlashMultiplier = MasteryCatalog.solarSlashMultiplier(profile.talents),
            executeDamageBonusFraction = (setBonuses.executeDamageBonusFraction + blessingBonuses.executeBonusFraction).coerceAtMost(0.90),
            bossGoldBonusFraction = blessingBonuses.bossGoldBonusFraction,
            extraBossTimerSec = (blessingBonuses.extraBossTimerSec + formationBonuses.extraBossTimerSec).coerceAtMost(8.5f),
            setAndAffixBonuses = setBonuses,
            blessingBonuses = blessingBonuses,
            formationBonuses = formationBonuses
        )
    }

    /**
     * Exact legacy computation used exclusively during lossless migration verification
     * so we can mathematically guarantee newTotalPower >= oldTotalPower.
     */
    fun computeLegacyStatsForMigration(
        profile: PlayerProfile,
        equipment: List<EquipmentItem>,
        weeklyEvent: WeeklyEventType? = null
    ): ComputedStats {
        val heroClass = HeroClass.fromRaw(profile.heroClass)
        val equippedItems = effectiveEquippedBySlot(equipment).values
        val equipAtk = SafeMath.sanitize(equippedItems.sumOf { SafeMath.sanitize(it.atkBonus) })
        val equipDpsPct = SafeMath.sanitize(equippedItems.sumOf { SafeMath.sanitize(it.dpsMultiplierPct) })
        val equipCritPct = equippedItems.sumOf { it.critBonusPct }.toDouble()
        val equipGoldPct = equippedItems.sumOf { it.goldBonusPct }.toDouble()

        val shardBonus = SafeMath.sanitize(profile.astralShards) * 0.35
        val shardMultiplier = SafeMath.sanitize(1.0 + shardBonus, min = 1.0)
        val astralMightLv = (profile.talents["astral_might"] ?: 0L).coerceAtLeast(0L)
        val eternalEchoLv = (profile.talents["eternal_echo"] ?: 0L).coerceAtLeast(0L)
        val midasLv = (profile.talents["midas_gaze"] ?: 0L).coerceAtLeast(0L)
        val titanLv = (profile.talents["titan_slayer"] ?: 0L).coerceAtLeast(0L)

        val tapLv = profile.tapDamageLevel.coerceAtLeast(1L)
        val baseTap = (8.0 + (tapLv - 1L) * 5.0) * heroTapMilestoneMultiplier(tapLv) + equipAtk
        val tapDamage = SafeMath.sanitize(
            baseTap * heroClass.tapBonusMultiplier * shardMultiplier * (1.0 + astralMightLv * 0.30),
            min = 1.0
        )
        val rawPartyDps = companions.sumOf { def ->
            val lv = (profile.companions[def.id] ?: 0L).coerceAtLeast(0L)
            companionDps(def, lv)
        }
        val partyDps = SafeMath.sanitize(
            rawPartyDps * heroClass.dpsBonusMultiplier * shardMultiplier * (1.0 + equipDpsPct / 100.0) * (1.0 + eternalEchoLv * 0.30),
            min = 1.0
        )
        val critChancePct = SafeMath.sanitize(
            5.0 + profile.critChanceLevel * 1.5 + heroClass.critBonusPct + equipCritPct,
            min = 5.0,
            max = 75.0
        )
        val goldMultiplier = SafeMath.sanitize(
            (1.0 + profile.goldBonusLevel * 0.15 + equipGoldPct / 100.0 + midasLv * 0.25) * heroClass.goldBonusMultiplier,
            min = 1.0
        )
        val bossDamageMultiplier = SafeMath.sanitize(1.0 + titanLv * 0.35, min = 1.0)
        val totalPower = SafeMath.sanitize(tapDamage * 2.0 + partyDps * 3.0 + profile.maxStage * 25.0, min = 1.0)
        return ComputedStats(
            tapDamage = tapDamage,
            partyDps = partyDps,
            critChancePct = critChancePct,
            critMultiplier = 2.25,
            goldMultiplier = goldMultiplier,
            bossDamageMultiplier = bossDamageMultiplier,
            totalPower = totalPower,
            prestigeShardsEarned = computePrestigeShards(profile.stage, weeklyEvent)
        )
    }

    fun previewTapUpgrade(
        profile: PlayerProfile,
        equipment: List<EquipmentItem>,
        weeklyEvent: WeeklyEventType? = null
    ): StatUpgradePreview {
        val before = computeStats(profile, equipment, weeklyEvent)
        if (profile.tapDamageLevel >= MAX_TAP_LEVEL) {
            return StatUpgradePreview(
                currentLabel = formatCompactNumber(before.tapDamage),
                nextLabel = formatCompactNumber(before.tapDamage),
                powerBefore = before.totalPower,
                powerAfter = before.totalPower,
                nextMilestoneLevel = null
            )
        }
        val after = computeStats(profile.copy(tapDamageLevel = profile.tapDamageLevel + 1L), equipment, weeklyEvent)
        return StatUpgradePreview(
            currentLabel = formatCompactNumber(before.tapDamage),
            nextLabel = formatCompactNumber(after.tapDamage),
            powerBefore = before.totalPower,
            powerAfter = after.totalPower,
            nextMilestoneLevel = nextHeroTapMilestone(profile.tapDamageLevel)
        )
    }

    fun previewCritUpgrade(
        profile: PlayerProfile,
        equipment: List<EquipmentItem>,
        weeklyEvent: WeeklyEventType? = null
    ): StatUpgradePreview {
        val before = computeStats(profile, equipment, weeklyEvent)
        if (profile.critChanceLevel >= MAX_CRIT_LEVEL) {
            return StatUpgradePreview(
                currentLabel = "${String.format(Locale.US, "%.1f", before.critChancePct)}%",
                nextLabel = "${String.format(Locale.US, "%.1f", before.critChancePct)}%",
                powerBefore = before.totalPower,
                powerAfter = before.totalPower
            )
        }
        val after = computeStats(profile.copy(critChanceLevel = profile.critChanceLevel + 1L), equipment, weeklyEvent)
        return StatUpgradePreview(
            currentLabel = "${String.format(Locale.US, "%.1f", before.critChancePct)}%",
            nextLabel = "${String.format(Locale.US, "%.1f", after.critChancePct)}%",
            powerBefore = before.totalPower,
            powerAfter = after.totalPower
        )
    }

    fun previewGoldUpgrade(
        profile: PlayerProfile,
        equipment: List<EquipmentItem>,
        weeklyEvent: WeeklyEventType? = null
    ): StatUpgradePreview {
        val before = computeStats(profile, equipment, weeklyEvent)
        if (profile.goldBonusLevel >= MAX_GOLD_LEVEL) {
            return StatUpgradePreview(
                currentLabel = "${String.format(Locale.US, "%.2f", before.goldMultiplier)}x",
                nextLabel = "${String.format(Locale.US, "%.2f", before.goldMultiplier)}x",
                powerBefore = before.totalPower,
                powerAfter = before.totalPower
            )
        }
        val after = computeStats(profile.copy(goldBonusLevel = profile.goldBonusLevel + 1L), equipment, weeklyEvent)
        return StatUpgradePreview(
            currentLabel = "${String.format(Locale.US, "%.2f", before.goldMultiplier)}x",
            nextLabel = "${String.format(Locale.US, "%.2f", after.goldMultiplier)}x",
            powerBefore = before.totalPower,
            powerAfter = after.totalPower
        )
    }

    fun previewEquipmentUpgrade(
        profile: PlayerProfile,
        equipment: List<EquipmentItem>,
        item: EquipmentItem,
        weeklyEvent: WeeklyEventType? = null
    ): StatUpgradePreview {
        val rarity = Rarity.fromRaw(item.rarity)
        val maxLv = rarity.maxUpgradeLevel
        val beforeStats = computeStats(profile, equipment, weeklyEvent)
        if (item.upgradeLevel >= maxLv) {
            return StatUpgradePreview(
                currentLabel = "Lv.${item.upgradeLevel}/$maxLv",
                nextLabel = "Lv.$maxLv/$maxLv",
                powerBefore = beforeStats.totalPower,
                powerAfter = beforeStats.totalPower
            )
        }
        val upgraded = nextUpgradedEquipment(item)
        val simulatedEquip = if (item.equipped) {
            equipment.map { if (it.id == item.id) upgraded else it }
        } else {
            equipment
        }
        val afterStats = computeStats(profile, simulatedEquip, weeklyEvent)
        val unequippedScoreDelta = if (item.equipped) {
            afterStats.totalPower
        } else {
            beforeStats.totalPower + (equipmentPowerScore(upgraded) - equipmentPowerScore(item)).coerceAtLeast(0.0)
        }
        return StatUpgradePreview(
            currentLabel = "Lv.${item.upgradeLevel}/$maxLv",
            nextLabel = "Lv.${upgraded.upgradeLevel}/$maxLv",
            powerBefore = beforeStats.totalPower,
            powerAfter = unequippedScoreDelta
        )
    }

    fun previewCompanionUpgrade(
        profile: PlayerProfile,
        equipment: List<EquipmentItem>,
        def: CompanionDef,
        levelsToAdd: Int = 1,
        weeklyEvent: WeeklyEventType? = null
    ): StatUpgradePreview {
        val currentLv = (profile.companions[def.id] ?: 0L).coerceIn(0L, MAX_COMPANION_LEVEL)
        val beforeStats = computeStats(profile, equipment, weeklyEvent)
        val curDps = companionDps(def, currentLv)
        if (currentLv >= MAX_COMPANION_LEVEL) {
            return StatUpgradePreview(
                currentLabel = "${formatCompactNumber(curDps)}/s",
                nextLabel = "${formatCompactNumber(curDps)}/s",
                powerBefore = beforeStats.totalPower,
                powerAfter = beforeStats.totalPower,
                nextMilestoneLevel = null
            )
        }
        val clampedNextLv = (currentLv + levelsToAdd).coerceAtMost(MAX_COMPANION_LEVEL)
        val nextMap = profile.companions.toMutableMap().apply { put(def.id, clampedNextLv) }
        val afterStats = computeStats(profile.copy(companions = nextMap), equipment, weeklyEvent)
        val nextDps = companionDps(def, clampedNextLv)
        return StatUpgradePreview(
            currentLabel = "${formatCompactNumber(curDps)}/s",
            nextLabel = "${formatCompactNumber(nextDps)}/s",
            powerBefore = beforeStats.totalPower,
            powerAfter = afterStats.totalPower,
            nextMilestoneLevel = nextCompanionMilestone(currentLv)
        )
    }

    private fun computeBulkQuote(
        currentLevel: Long,
        maxLevel: Long,
        availableGold: Double,
        requestedLevels: Int?,
        costAtLevel: (Long) -> Double
    ): BulkPurchaseQuote {
        val safeGold = SafeMath.sanitize(availableGold, min = 0.0)
        val safeCur = currentLevel.coerceIn(0L, maxLevel)
        val isMaxMode = requestedLevels == null
        val remainingToCap = (maxLevel - safeCur).coerceAtLeast(0L)
        if (remainingToCap <= 0L) {
            return BulkPurchaseQuote(
                levelsToBuy = 0,
                targetLevel = safeCur,
                totalCost = 0.0,
                cappedByMax = true,
                partialAffordability = false,
                isMaxMode = isMaxMode,
                singleNextCost = 0.0,
                isExpensive = false
            )
        }
        val singleNext = SafeMath.sanitize(costAtLevel(safeCur), min = 0.0)
        val desiredCount = if (requestedLevels == null) {
            remainingToCap.coerceAtMost(2_500L).toInt()
        } else {
            requestedLevels.coerceAtLeast(1).toLong().coerceAtMost(remainingToCap).toInt()
        }
        val cappedByMax = requestedLevels != null && requestedLevels.toLong() >= remainingToCap

        var total = 0.0
        var bought = 0
        for (i in 0 until desiredCount) {
            val stepCost = SafeMath.sanitize(costAtLevel(safeCur + i), min = 0.0)
            if (!stepCost.isFinite() || stepCost <= 0.0) break
            val nextTotal = total + stepCost
            if (!nextTotal.isFinite()) break
            if (nextTotal <= safeGold + 1e-6) {
                total = nextTotal
                bought++
            } else {
                break
            }
        }
        val partialAffordability = bought > 0 && bought < desiredCount && !isMaxMode
        val isExpensive = isMaxMode && bought > 0 && (
            total >= 1_000.0 ||
                (safeGold > 0.0 && bought >= 2 && total >= safeGold * 0.50)
            )
        val finalTarget = (safeCur + bought).coerceAtMost(maxLevel)
        return BulkPurchaseQuote(
            levelsToBuy = bought,
            targetLevel = finalTarget,
            totalCost = SafeMath.sanitize(total, min = 0.0),
            cappedByMax = cappedByMax || (isMaxMode && finalTarget >= maxLevel),
            partialAffordability = partialAffordability,
            isMaxMode = isMaxMode,
            singleNextCost = singleNext,
            isExpensive = isExpensive
        )
    }

    fun quoteHeroTapPurchase(
        currentLevel: Long,
        availableGold: Double,
        requestedLevels: Int?
    ): BulkPurchaseQuote = computeBulkQuote(
        currentLevel = currentLevel.coerceAtLeast(1L),
        maxLevel = MAX_TAP_LEVEL,
        availableGold = availableGold,
        requestedLevels = requestedLevels,
        costAtLevel = { lv -> tapUpgradeCost(lv) }
    )

    fun quoteHeroCritPurchase(
        currentLevel: Long,
        availableGold: Double,
        requestedLevels: Int?
    ): BulkPurchaseQuote = computeBulkQuote(
        currentLevel = currentLevel.coerceAtLeast(0L),
        maxLevel = MAX_CRIT_LEVEL,
        availableGold = availableGold,
        requestedLevels = requestedLevels,
        costAtLevel = { lv -> critUpgradeCost(lv) }
    )

    fun quoteHeroGoldPurchase(
        currentLevel: Long,
        availableGold: Double,
        requestedLevels: Int?
    ): BulkPurchaseQuote = computeBulkQuote(
        currentLevel = currentLevel.coerceAtLeast(0L),
        maxLevel = MAX_GOLD_LEVEL,
        availableGold = availableGold,
        requestedLevels = requestedLevels,
        costAtLevel = { lv -> goldUpgradeCost(lv) }
    )

    fun quoteCompanionPurchase(
        def: CompanionDef,
        currentLevel: Long,
        availableGold: Double,
        requestedLevels: Int?
    ): BulkPurchaseQuote = computeBulkQuote(
        currentLevel = currentLevel.coerceAtLeast(0L),
        maxLevel = MAX_COMPANION_LEVEL,
        availableGold = availableGold,
        requestedLevels = requestedLevels,
        costAtLevel = { lv -> companionUpgradeCost(def, lv) }
    )

    fun applyEquipmentMultiUpgrade(item: EquipmentItem, levelsToAdd: Int): EquipmentItem {
        if (levelsToAdd <= 0) return item
        val rarity = Rarity.fromRaw(item.rarity)
        val maxLv = rarity.maxUpgradeLevel
        if (item.upgradeLevel >= maxLv) return item
        val nextLv = (item.upgradeLevel + levelsToAdd).coerceAtMost(maxLv)
        val (baseAtk, baseDps) = recoveredBaseStats(item)
        val nextMult = additiveLevelMultiplier(rarity, nextLv)
        return item.copy(
            upgradeLevel = nextLv,
            atkBonus = SafeMath.sanitize(baseAtk * nextMult, min = 1.0),
            dpsMultiplierPct = SafeMath.sanitize(baseDps * nextMult, min = 1.0)
        )
    }

    fun quoteEquipmentUpgrade(
        item: EquipmentItem,
        availableGold: Double,
        requestedLevels: Int?
    ): BulkPurchaseQuote {
        val rarity = Rarity.fromRaw(item.rarity)
        val maxLv = rarity.maxUpgradeLevel
        val startLv = item.upgradeLevel.coerceIn(1L, maxLv)
        return computeBulkQuote(
            currentLevel = startLv,
            maxLevel = maxLv,
            availableGold = availableGold,
            requestedLevels = requestedLevels,
            costAtLevel = { lv ->
                equipmentUpgradeCost(applyEquipmentMultiUpgrade(item, (lv - startLv).toInt().coerceAtLeast(0)))
            }
        )
    }

    fun previewTapMultiUpgrade(
        profile: PlayerProfile,
        equipment: List<EquipmentItem>,
        levelsToAdd: Int,
        weeklyEvent: WeeklyEventType? = null
    ): StatUpgradePreview {
        val safeAdd = levelsToAdd.coerceAtLeast(0)
        val before = computeStats(profile, equipment, weeklyEvent)
        val targetLv = (profile.tapDamageLevel + safeAdd).coerceAtMost(MAX_TAP_LEVEL)
        val after = computeStats(profile.copy(tapDamageLevel = targetLv), equipment, weeklyEvent)
        return StatUpgradePreview(
            currentLabel = formatCompactNumber(before.tapDamage),
            nextLabel = formatCompactNumber(after.tapDamage),
            powerBefore = before.totalPower,
            powerAfter = after.totalPower,
            nextMilestoneLevel = nextHeroTapMilestone(profile.tapDamageLevel)
        )
    }

    fun previewCritMultiUpgrade(
        profile: PlayerProfile,
        equipment: List<EquipmentItem>,
        levelsToAdd: Int,
        weeklyEvent: WeeklyEventType? = null
    ): StatUpgradePreview {
        val safeAdd = levelsToAdd.coerceAtLeast(0)
        val before = computeStats(profile, equipment, weeklyEvent)
        val targetLv = (profile.critChanceLevel + safeAdd).coerceAtMost(MAX_CRIT_LEVEL)
        val after = computeStats(profile.copy(critChanceLevel = targetLv), equipment, weeklyEvent)
        return StatUpgradePreview(
            currentLabel = "${String.format(Locale.US, "%.1f", before.critChancePct)}%",
            nextLabel = "${String.format(Locale.US, "%.1f", after.critChancePct)}%",
            powerBefore = before.totalPower,
            powerAfter = after.totalPower
        )
    }

    fun previewGoldMultiUpgrade(
        profile: PlayerProfile,
        equipment: List<EquipmentItem>,
        levelsToAdd: Int,
        weeklyEvent: WeeklyEventType? = null
    ): StatUpgradePreview {
        val safeAdd = levelsToAdd.coerceAtLeast(0)
        val before = computeStats(profile, equipment, weeklyEvent)
        val targetLv = (profile.goldBonusLevel + safeAdd).coerceAtMost(MAX_GOLD_LEVEL)
        val after = computeStats(profile.copy(goldBonusLevel = targetLv), equipment, weeklyEvent)
        return StatUpgradePreview(
            currentLabel = "${String.format(Locale.US, "%.2f", before.goldMultiplier)}x",
            nextLabel = "${String.format(Locale.US, "%.2f", after.goldMultiplier)}x",
            powerBefore = before.totalPower,
            powerAfter = after.totalPower
        )
    }

    fun previewEquipmentMultiUpgrade(
        profile: PlayerProfile,
        equipment: List<EquipmentItem>,
        item: EquipmentItem,
        levelsToAdd: Int,
        weeklyEvent: WeeklyEventType? = null
    ): StatUpgradePreview {
        val rarity = Rarity.fromRaw(item.rarity)
        val maxLv = rarity.maxUpgradeLevel
        val beforeStats = computeStats(profile, equipment, weeklyEvent)
        if (levelsToAdd <= 0 || item.upgradeLevel >= maxLv) {
            return StatUpgradePreview(
                currentLabel = "Lv.${item.upgradeLevel}/$maxLv",
                nextLabel = "Lv.${item.upgradeLevel.coerceAtMost(maxLv)}/$maxLv",
                powerBefore = beforeStats.totalPower,
                powerAfter = beforeStats.totalPower
            )
        }
        val upgraded = applyEquipmentMultiUpgrade(item, levelsToAdd)
        val simulatedEquip = if (item.equipped) {
            equipment.map { if (it.id == item.id) upgraded else it }
        } else {
            equipment
        }
        val afterStats = computeStats(profile, simulatedEquip, weeklyEvent)
        val effectivePowerAfter = if (item.equipped) {
            afterStats.totalPower
        } else {
            beforeStats.totalPower + (equipmentPowerScore(upgraded) - equipmentPowerScore(item)).coerceAtLeast(0.0)
        }
        return StatUpgradePreview(
            currentLabel = "Lv.${item.upgradeLevel}/$maxLv",
            nextLabel = "Lv.${upgraded.upgradeLevel}/$maxLv",
            powerBefore = beforeStats.totalPower,
            powerAfter = effectivePowerAfter
        )
    }

    fun computeEquipBestPlan(equipment: List<EquipmentItem>): EquipBestPlan {
        if (equipment.isEmpty()) {
            return EquipBestPlan(emptyList(), emptyList(), emptyList(), emptyList())
        }
        val currentEquippedBySlot = effectiveEquippedBySlot(equipment)
        val bestBySlot = equipment
            .groupBy { EquipSlot.fromRaw(it.slot) }
            .mapValues { (_, itemsInSlot) ->
                itemsInSlot.sortedWith(strongestItemComparator).first()
            }
        val winnerIds = bestBySlot.values.map { it.id }.toSet()

        val changes = mutableListOf<EquipBestChange>()
        val toEquip = mutableListOf<EquipmentItem>()
        val toUnequip = mutableListOf<EquipmentItem>()

        for (slot in EquipSlot.entries) {
            val best = bestBySlot[slot] ?: continue
            val current = currentEquippedBySlot[slot]
            if (current == null || current.id != best.id) {
                changes.add(EquipBestChange(slot = slot, previousItem = current, newItem = best))
            }
        }

        val updated = equipment.map { item ->
            val shouldEquip = item.id in winnerIds && bestBySlot[EquipSlot.fromRaw(item.slot)]?.id == item.id
            when {
                shouldEquip && !item.equipped -> {
                    val eq = item.copy(equipped = true)
                    toEquip.add(eq)
                    eq
                }
                !shouldEquip && item.equipped -> {
                    val un = item.copy(equipped = false)
                    toUnequip.add(un)
                    un
                }
                else -> item
            }
        }
        val normalized = normalizeEquippedPerSlot(updated).first
        return EquipBestPlan(
            normalizedEquipment = normalized,
            changes = changes,
            itemsToEquip = toEquip,
            itemsToUnequip = toUnequip
        )
    }

    fun previewPostPrestigeStats(
        profile: PlayerProfile,
        equipment: List<EquipmentItem>,
        shardsGained: Double,
        weeklyEvent: WeeklyEventType? = null
    ): ComputedStats {
        val simulated = profile.copy(
            stage = 1L,
            gold = 50.0,
            tapDamageLevel = 1L,
            critChanceLevel = 0L,
            goldBonusLevel = 0L,
            companions = mapOf("kaelen" to 1L),
            astralShards = SafeMath.sanitize(profile.astralShards + shardsGained.coerceAtLeast(0.0), min = 0.0),
            prestigeCount = profile.prestigeCount + 1L
        )
        return computeStats(simulated, equipment, weeklyEvent)
    }

    fun forgeRarityProbabilities(
        mythicForge: Boolean,
        masterForgeEvent: Boolean = false,
        talents: Map<String, Long> = emptyMap()
    ): Map<Rarity, Int> {
        val astralBonus = MasteryCatalog.forgeHighRarityBonusPct(talents)
        return if (mythicForge) {
            val leg = ((if (masterForgeEvent) 35 else 25) + astralBonus).coerceAtMost(50)
            val epic = ((if (masterForgeEvent) 48 else 45) + astralBonus).coerceAtMost(60)
            val rare = (100 - leg - epic).coerceAtLeast(5)
            mapOf(
                Rarity.COMMON to 0,
                Rarity.RARE to rare,
                Rarity.EPIC to epic,
                Rarity.LEGENDARY to leg
            )
        } else {
            val leg = ((if (masterForgeEvent) 8 else 4) + astralBonus).coerceAtMost(20)
            val epic = ((if (masterForgeEvent) 22 else 14) + astralBonus).coerceAtMost(40)
            val rare = if (masterForgeEvent) 38 else 34
            val common = (100 - leg - epic - rare).coerceAtLeast(10)
            mapOf(
                Rarity.COMMON to common,
                Rarity.RARE to rare,
                Rarity.EPIC to epic,
                Rarity.LEGENDARY to leg
            )
        }
    }

    fun rollEquipment(
        userId: String,
        maxStage: Long,
        mythicForge: Boolean,
        useEnglish: Boolean = false,
        masterForgeEvent: Boolean = false,
        talents: Map<String, Long> = emptyMap(),
        random: Random = Random.Default
    ): EquipmentItem {
        val probs = forgeRarityProbabilities(mythicForge, masterForgeEvent, talents)
        val legCut = probs[Rarity.LEGENDARY] ?: 0
        val epicCut = legCut + (probs[Rarity.EPIC] ?: 0)
        val rareCut = epicCut + (probs[Rarity.RARE] ?: 0)
        val roll = random.nextInt(100)
        val rarity = when {
            roll < legCut -> Rarity.LEGENDARY
            roll < epicCut -> Rarity.EPIC
            roll < rareCut -> Rarity.RARE
            else -> Rarity.COMMON
        }

        val slot = EquipSlot.entries.random(random)
        val itemName = if (useEnglish) {
            val prefixesEn = when (rarity) {
                Rarity.COMMON -> listOf("Worn", "Iron", "Ancient")
                Rarity.RARE -> listOf("Runic", "Silver", "Enchanted")
                Rarity.EPIC -> listOf("Obsidian", "Crimson", "Sovereign")
                Rarity.LEGENDARY -> listOf("Astral", "Eternal", "Sun-Dragon")
            }
            val baseEn = when (slot) {
                EquipSlot.WEAPON -> listOf("Blade", "Claymore", "Lance", "Axe").random(random)
                EquipSlot.ARMOR -> listOf("Cuirass", "Plate", "Cloak", "Aegis").random(random)
                EquipSlot.AMULET -> listOf("Amulet", "Talisman", "Pendant", "Sigil").random(random)
                EquipSlot.RING -> listOf("Ring", "Band", "Signet", "Loop").random(random)
            }
            "${prefixesEn.random(random)} $baseEn"
        } else {
            val prefixes = when (rarity) {
                Rarity.COMMON -> listOf("Logora", "Di Ferro", "Antica")
                Rarity.RARE -> listOf("Runica", "D'Argento", "Incantata")
                Rarity.EPIC -> listOf("D'Ossidiana", "Cremisi", "Sovrana")
                Rarity.LEGENDARY -> listOf("Astrale", "Eterna", "Del Drago Solare")
            }
            val baseName = when (slot) {
                EquipSlot.WEAPON -> listOf("Lama", "Spadone", "Lancia", "Ascia").random(random)
                EquipSlot.ARMOR -> listOf("Corazza", "Piastra", "Mantello", "Egida").random(random)
                EquipSlot.AMULET -> listOf("Amuleto", "Talismano", "Ciondolo", "Sigillo").random(random)
                EquipSlot.RING -> listOf("Anello", "Fede", "Cerchio", "Vera").random(random)
            }
            "$baseName ${prefixes.random(random)}"
        }
        val (atkBonus, dpsPct) = canonicalEquipmentBaseStats(slot, rarity, maxStage)
        val critPct = if (slot == EquipSlot.RING || slot == EquipSlot.WEAPON) {
            (1L + rarity.ordinal * 2L)
        } else 0L
        val goldPct = if (slot == EquipSlot.AMULET || slot == EquipSlot.ARMOR) {
            (5L + rarity.ordinal * 6L)
        } else 0L

        val (setId, affixId, affixValue) = GearSetCatalog.rollSetAndAffix(rarity, random)
        return EquipmentItem(
            userId = userId,
            name = itemName,
            slot = slot.name,
            rarity = rarity.name,
            upgradeLevel = 1L,
            atkBonus = atkBonus,
            dpsMultiplierPct = dpsPct,
            critBonusPct = critPct,
            goldBonusPct = goldPct,
            equipped = false,
            setId = setId,
            affixId = affixId,
            affixValue = affixValue
        )
    }

    private val suffixes = listOf(
        1e33 to "Dc",
        1e30 to "No",
        1e27 to "Oc",
        1e24 to "Sp",
        1e21 to "Sx",
        1e18 to "Qi",
        1e15 to "Qa",
        1e12 to "T",
        1e9 to "B",
        1e6 to "M",
        1e3 to "K"
    )

    fun formatCompactNumber(value: Double): String {
        if (value.isNaN()) return "0"
        if (value.isInfinite()) return if (value > 0) "∞" else "0"
        val sign = if (value < 0) "-" else ""
        val absVal = abs(value)
        if (absVal < 1_000.0) {
            return "$sign${absVal.toLong()}"
        }
        if (absVal >= 1e36) {
            return sign + String.format(Locale.US, "%.2e", absVal)
        }
        for ((threshold, suffix) in suffixes) {
            if (absVal >= threshold) {
                val scaled = absVal / threshold
                val decimals = if (threshold == 1e3 && scaled < 100.0) 1 else 2
                return sign + String.format(Locale.US, "%.${decimals}f%s", scaled, suffix)
            }
        }
        return "$sign${absVal.toLong()}"
    }

    fun formatCompactNumber(value: Long): String = formatCompactNumber(value.toDouble())
}
