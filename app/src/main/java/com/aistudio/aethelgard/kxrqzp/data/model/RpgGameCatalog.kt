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
    val solarSlashMultiplier: Double = 15.0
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

object RpgGameCatalog {

    const val MAX_TAP_LEVEL = 5_000L
    const val MAX_CRIT_LEVEL = 40L
    const val MAX_GOLD_LEVEL = 2_500L
    const val MAX_COMPANION_LEVEL = 2_500L
    const val MAX_EQUIPMENT_LEVEL = 999L
    const val MAX_STAGE_CAP = 10_000L
    const val EMPOWER_GEM_COST = 15L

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
            unlockCost = 15.0,
            baseDps = 6.0,
            growthFactor = 1.09,
            roleRes = R.string.comp_kaelen_role,
            loreRes = R.string.comp_kaelen_lore
        ),
        CompanionDef(
            id = "lyra",
            name = "Lyra",
            role = "Arcanista Stellare",
            lore = "Canali d'energia astrale travolgono i nemici ad ogni secondo.",
            unlockCost = 95.0,
            baseDps = 34.0,
            growthFactor = 1.095,
            roleRes = R.string.comp_lyra_role,
            loreRes = R.string.comp_lyra_lore
        ),
        CompanionDef(
            id = "vorn",
            name = "Vorn",
            role = "Spaccapietre",
            lore = "Un gigante armato di maglio capace di frantumare le corazze dei boss.",
            unlockCost = 620.0,
            baseDps = 200.0,
            growthFactor = 1.10,
            roleRes = R.string.comp_vorn_role,
            loreRes = R.string.comp_vorn_lore
        ),
        CompanionDef(
            id = "sera",
            name = "Sera",
            role = "Lama Crepuscolare",
            lore = "Assassina letale che individua i punti deboli dei guardiani.",
            unlockCost = 3900.0,
            baseDps = 1250.0,
            growthFactor = 1.105,
            roleRes = R.string.comp_sera_role,
            loreRes = R.string.comp_sera_lore
        ),
        CompanionDef(
            id = "aurelius",
            name = "Aurelius",
            role = "Arcangelo Solare",
            lore = "Invoca la luce della Cittadella per annientare l'Abisso.",
            unlockCost = 24000.0,
            baseDps = 7800.0,
            growthFactor = 1.11,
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

    fun enemyForStage(stage: Long, prestigeCount: Long = 0L): EnemyTemplate {
        val safeStage = stage.coerceAtLeast(1L)
        val biome = biomeForStage(safeStage)
        val cycle = ((safeStage - 1L) / (25L * biomes.size)) + 1L
        val chapterLabel = if (cycle > 1L) "${biome.name} • Ciclo $cycle" else biome.name
        val isBoss = safeStage % 5L == 0L
        val modifier = if (isBoss) bossModifierForStage(safeStage, prestigeCount) else BossModifier.NONE

        // Balanced growth: 1.138^stage stays finite in Double well past Stage 1000 (~1.4e57 at stage 1000!)
        val baseHp = SafeMath.sanitize(35.0 * 1.138.pow((safeStage - 1L).toDouble()), min = 25.0)
        val baseGold = SafeMath.sanitize(10.0 * 1.132.pow((safeStage - 1L).toDouble()), min = 6.0)

        val finalHp = if (isBoss) {
            SafeMath.sanitize(baseHp * 3.6 * modifier.hpMultiplier, min = 100.0)
        } else {
            baseHp
        }
        val goldReward = if (isBoss) {
            SafeMath.sanitize(baseGold * 4.5 * modifier.goldBonusMultiplier, min = 25.0)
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
        return SafeMath.sanitize(ceil(12.0 * 1.09.pow(safeLv)), min = 12.0)
    }

    fun critUpgradeCost(level: Long): Double {
        val safeLv = level.coerceAtLeast(0L).toDouble()
        return SafeMath.sanitize(ceil(35.0 * 1.24.pow(safeLv)), min = 35.0)
    }

    fun goldUpgradeCost(level: Long): Double {
        val safeLv = level.coerceAtLeast(0L).toDouble()
        return SafeMath.sanitize(ceil(30.0 * 1.15.pow(safeLv)), min = 30.0)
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
     * Continuous milestone scaling every 25 levels so DPS stays competitive past stage 200 and 1000.
     */
    fun companionMilestoneMultiplier(level: Long): Double {
        if (level <= 0L) return 1.0
        var mult = 1.0
        if (level >= 10L) mult *= 2.0
        val tiers25 = (level / 25L).coerceAtMost(80L)
        if (tiers25 > 0L) {
            mult *= 2.60.pow(tiers25.toDouble())
        }
        return SafeMath.sanitize(mult, min = 1.0)
    }

    fun companionDps(def: CompanionDef, level: Long): Double {
        if (level <= 0L) return 0.0
        return SafeMath.sanitize(def.baseDps * level * companionMilestoneMultiplier(level), min = 0.0)
    }

    fun heroTapMilestoneMultiplier(level: Long): Double {
        val tiers25 = ((level - 1L).coerceAtLeast(0L) / 25L).coerceAtMost(80L)
        return if (tiers25 > 0L) SafeMath.sanitize(2.40.pow(tiers25.toDouble()), min = 1.0) else 1.0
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

    fun equipmentUpgradeCost(item: EquipmentItem): Double {
        val rarityFactor = when (Rarity.fromRaw(item.rarity)) {
            Rarity.COMMON -> 1.0
            Rarity.RARE -> 1.8
            Rarity.EPIC -> 3.0
            Rarity.LEGENDARY -> 5.0
        }
        val safeLv = (item.upgradeLevel - 1L).coerceAtLeast(0L).toDouble()
        return SafeMath.sanitize(ceil(45.0 * rarityFactor * 1.18.pow(safeLv)), min = 45.0)
    }

    fun nextUpgradedEquipment(item: EquipmentItem): EquipmentItem {
        val nextLv = (item.upgradeLevel + 1L).coerceAtMost(MAX_EQUIPMENT_LEVEL)
        return item.copy(
            upgradeLevel = nextLv,
            atkBonus = SafeMath.sanitize(maxOf(item.atkBonus * 1.24, item.atkBonus + 3.0), min = 1.0),
            dpsMultiplierPct = SafeMath.sanitize(maxOf(item.dpsMultiplierPct * 1.18, item.dpsMultiplierPct + 2.0), min = 1.0)
        )
    }

    fun nextEmpoweredEquipment(item: EquipmentItem): EquipmentItem {
        val nextLv = (item.upgradeLevel + 2L).coerceAtMost(MAX_EQUIPMENT_LEVEL)
        val slot = EquipSlot.fromRaw(item.slot)
        val nextCrit = if (item.critBonusPct > 0L || slot == EquipSlot.WEAPON || slot == EquipSlot.RING) {
            (item.critBonusPct + 1L).coerceAtMost(500L)
        } else {
            item.critBonusPct
        }
        val nextGold = if (item.goldBonusPct > 0L || slot == EquipSlot.ARMOR || slot == EquipSlot.AMULET) {
            (item.goldBonusPct + 4L).coerceAtMost(10_000L)
        } else {
            item.goldBonusPct
        }
        return item.copy(
            upgradeLevel = nextLv,
            atkBonus = SafeMath.sanitize(maxOf(item.atkBonus * 1.38, item.atkBonus + 8.0), min = 1.0),
            dpsMultiplierPct = SafeMath.sanitize(maxOf(item.dpsMultiplierPct * 1.28, item.dpsMultiplierPct + 6.0), min = 1.0),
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
        val base = SafeMath.sanitize(ceil(120.0 * 1.13.pow(safeStage)), min = 120.0)
        val eventScale = if (weeklyEvent == WeeklyEventType.MASTER_FORGE) 0.80 else 1.0
        val masteryDiscount = MasteryCatalog.forgeCostDiscountScale(talents)
        return SafeMath.sanitize(ceil(base * eventScale * masteryDiscount), min = 80.0)
    }

    fun computePrestigeShards(
        stage: Long,
        weeklyEvent: WeeklyEventType? = null,
        talents: Map<String, Long> = emptyMap()
    ): Double {
        if (stage < 15L) return 0.0
        val raw = floor(1.5 * ((stage - 5L).coerceAtLeast(10L) / 10.0).pow(1.65))
        val base = SafeMath.sanitize(raw, min = 1.0)
        val eventScale = if (weeklyEvent == WeeklyEventType.ASTRAL_RIFT) 1.30 else 1.0
        val masteryScale = MasteryCatalog.prestigeGainMultiplier(talents)
        return SafeMath.sanitize(ceil(base * eventScale * masteryScale), min = 1.0)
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
            item.upgradeLevel.coerceAtLeast(1L) * 2.0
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

        val equipAtk = SafeMath.sanitize(equippedItems.sumOf { SafeMath.sanitize(it.atkBonus) * relicAmp })
        val equipDpsPct = SafeMath.sanitize(equippedItems.sumOf { SafeMath.sanitize(it.dpsMultiplierPct) * relicAmp })
        val equipCritPct = equippedItems.sumOf { it.critBonusPct }.toDouble() * relicAmp
        val equipGoldPct = equippedItems.sumOf { it.goldBonusPct }.toDouble() * relicAmp

        // Option (a): Both possessed & invested Astral Shards amplify hero damage (+35% per shard)
        val shardMultiplier = MasteryCatalog.shardDamageMultiplier(profile)
        val traits = companionTraits(profile)

        val rawPartyDps = companions.sumOf { def ->
            val lv = (profile.companions[def.id] ?: 0L).coerceIn(0L, MAX_COMPANION_LEVEL)
            companionDps(def, lv)
        }
        val partyDps = SafeMath.sanitize(
            rawPartyDps *
                heroClass.dpsBonusMultiplier *
                shardMultiplier *
                (1.0 + equipDpsPct / 100.0) *
                MasteryCatalog.partyDpsMultiplier(profile.talents) *
                (1.0 + traits.globalPartyDpsBonusFraction),
            min = 1.0
        )

        val tapLv = profile.tapDamageLevel.coerceIn(1L, MAX_TAP_LEVEL)
        val partyToTapFraction = traits.partyToTapFraction + MasteryCatalog.partyToTapFraction(profile.talents)
        val baseTap = (8.0 + (tapLv - 1L) * 5.0) * heroTapMilestoneMultiplier(tapLv) + equipAtk
        val scaledBaseTap = SafeMath.sanitize(
            baseTap * heroClass.tapBonusMultiplier * shardMultiplier * MasteryCatalog.tapMultiplier(profile.talents),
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
                traits.critChanceBonusPct,
            min = 5.0,
            max = critCap
        )

        val baseCritMult = (2.25 + MasteryCatalog.critDamageAdditive(profile.talents) + traits.critDamageAdditive)
        val critMultiplier = SafeMath.sanitize(
            if (weeklyEvent == WeeklyEventType.BLOOD_MOON) baseCritMult * 1.25 else baseCritMult,
            min = 2.0
        )

        val goldEventMult = if (weeklyEvent == WeeklyEventType.GOLD_TIDE) 1.50 else 1.0
        val goldMultiplier = SafeMath.sanitize(
            (
                1.0 +
                    profile.goldBonusLevel.coerceIn(0L, MAX_GOLD_LEVEL) * 0.15 +
                    equipGoldPct / 100.0 +
                    traits.goldBonusFraction
                ) * heroClass.goldBonusMultiplier *
                goldEventMult *
                MasteryCatalog.goldMultiplier(profile.talents),
            min = 1.0
        )

        val bossDamageMultiplier = SafeMath.sanitize(
            MasteryCatalog.bossDamageMultiplier(profile.talents) * (1.0 + traits.bossDamageBonusFraction),
            min = 1.0
        )
        val companionBossMult = SafeMath.sanitize(
            MasteryCatalog.companionBossDamageMultiplier(profile.talents),
            min = 1.0
        )
        val skillCooldownScale = (MasteryCatalog.skillCooldownScale(profile.talents) * (1.0 - traits.skillCooldownReductionFraction))
            .coerceIn(0.65, 1.0)

        val totalPower = SafeMath.sanitize(
            tapDamage * 2.0 + partyDps * 3.0 + profile.maxStage * 25.0,
            min = 1.0
        )
        val prestigeShardsEarned = computePrestigeShards(profile.stage, weeklyEvent, profile.talents)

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
            solarSlashMultiplier = MasteryCatalog.solarSlashMultiplier(profile.talents)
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
        talents: Map<String, Long> = emptyMap()
    ): EquipmentItem {
        val probs = forgeRarityProbabilities(mythicForge, masterForgeEvent, talents)
        val legCut = probs[Rarity.LEGENDARY] ?: 0
        val epicCut = legCut + (probs[Rarity.EPIC] ?: 0)
        val rareCut = epicCut + (probs[Rarity.RARE] ?: 0)
        val roll = Random.nextInt(100)
        val rarity = when {
            roll < legCut -> Rarity.LEGENDARY
            roll < epicCut -> Rarity.EPIC
            roll < rareCut -> Rarity.RARE
            else -> Rarity.COMMON
        }

        val slot = EquipSlot.entries.random()
        val itemName = if (useEnglish) {
            val prefixesEn = when (rarity) {
                Rarity.COMMON -> listOf("Worn", "Iron", "Ancient")
                Rarity.RARE -> listOf("Runic", "Silver", "Enchanted")
                Rarity.EPIC -> listOf("Obsidian", "Crimson", "Sovereign")
                Rarity.LEGENDARY -> listOf("Astral", "Eternal", "Sun-Dragon")
            }
            val baseEn = when (slot) {
                EquipSlot.WEAPON -> listOf("Blade", "Claymore", "Lance", "Axe").random()
                EquipSlot.ARMOR -> listOf("Cuirass", "Plate", "Cloak", "Aegis").random()
                EquipSlot.AMULET -> listOf("Amulet", "Talisman", "Pendant", "Sigil").random()
                EquipSlot.RING -> listOf("Ring", "Band", "Signet", "Loop").random()
            }
            "${prefixesEn.random()} $baseEn"
        } else {
            val prefixes = when (rarity) {
                Rarity.COMMON -> listOf("Logora", "Di Ferro", "Antica")
                Rarity.RARE -> listOf("Runica", "D'Argento", "Incantata")
                Rarity.EPIC -> listOf("D'Ossidiana", "Cremisi", "Sovrana")
                Rarity.LEGENDARY -> listOf("Astrale", "Eterna", "Del Drago Solare")
            }
            val baseName = when (slot) {
                EquipSlot.WEAPON -> listOf("Lama", "Spadone", "Lancia", "Ascia").random()
                EquipSlot.ARMOR -> listOf("Corazza", "Piastra", "Mantello", "Egida").random()
                EquipSlot.AMULET -> listOf("Amuleto", "Talismano", "Ciondolo", "Sigillo").random()
                EquipSlot.RING -> listOf("Anello", "Fede", "Cerchio", "Vera").random()
            }
            "$baseName ${prefixes.random()}"
        }
        val stageScale = SafeMath.sanitize((1.0 + maxStage * 0.45) * 1.04.pow(maxStage.coerceAtMost(2000L).toDouble()) * rarity.statScale, min = 1.0)

        val atkBonus = when (slot) {
            EquipSlot.WEAPON -> SafeMath.sanitize(12.0 * stageScale, min = 1.0)
            EquipSlot.RING -> SafeMath.sanitize(6.0 * stageScale, min = 1.0)
            else -> SafeMath.sanitize(3.0 * stageScale, min = 1.0)
        }
        val dpsPct = when (slot) {
            EquipSlot.ARMOR -> SafeMath.sanitize(8.0 * rarity.statScale + maxStage * 1.2, min = 1.0)
            EquipSlot.AMULET -> SafeMath.sanitize(10.0 * rarity.statScale + maxStage * 1.5, min = 1.0)
            else -> SafeMath.sanitize(4.0 * rarity.statScale + maxStage * 0.4, min = 1.0)
        }
        val critPct = if (slot == EquipSlot.RING || slot == EquipSlot.WEAPON) {
            (1L + rarity.ordinal * 2L)
        } else 0L
        val goldPct = if (slot == EquipSlot.AMULET || slot == EquipSlot.ARMOR) {
            (5L + rarity.ordinal * 6L)
        } else 0L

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
            equipped = false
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
