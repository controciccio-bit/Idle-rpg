package com.example.data.model

import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.roundToLong
import kotlin.random.Random

data class CompanionDef(
    val id: String,
    val name: String,
    val role: String,
    val lore: String,
    val unlockCost: Long,
    val baseDps: Long,
    val growthFactor: Double = 1.15
)

data class TalentDef(
    val id: String,
    val name: String,
    val description: String,
    val baseShardCost: Long,
    val maxLevel: Long,
    val bonusPerLevelPct: Long
)

data class QuestDef(
    val id: String,
    val title: String,
    val description: String,
    val target: Long,
    val gemReward: Long,
    val progressExtractor: (PlayerProfile) -> Long
)

data class EnemyTemplate(
    val name: String,
    val subtitle: String,
    val maxHp: Long,
    val goldReward: Long,
    val isBoss: Boolean,
    val chapterName: String
)

data class ComputedStats(
    val tapDamage: Long,
    val partyDps: Long,
    val critChancePct: Double,
    val critMultiplier: Double,
    val goldMultiplier: Double,
    val bossDamageMultiplier: Double,
    val totalPower: Long,
    val prestigeShardsEarned: Long
)

object RpgGameCatalog {

    val companions = listOf(
        CompanionDef(
            id = "kaelen",
            name = "Kaelen",
            role = "Spadaccino Errante",
            lore = "Primo alleato giurato, colpisce senza sosta con acciaio runico.",
            unlockCost = 15L,
            baseDps = 6L,
            growthFactor = 1.14
        ),
        CompanionDef(
            id = "lyra",
            name = "Lyra",
            role = "Arcanista Stellare",
            lore = "Canali d'energia astrale travolgono i nemici ad ogni secondo.",
            unlockCost = 140L,
            baseDps = 38L,
            growthFactor = 1.15
        ),
        CompanionDef(
            id = "vorn",
            name = "Vorn",
            role = "Spaccapietre",
            lore = "Un gigante armato di maglio capace di frantumare le corazze dei boss.",
            unlockCost = 950L,
            baseDps = 220L,
            growthFactor = 1.16
        ),
        CompanionDef(
            id = "sera",
            name = "Sera",
            role = "Lama Crepuscolare",
            lore = "Assassina letale che individua i punti deboli dei guardiani.",
            unlockCost = 6800L,
            baseDps = 1350L,
            growthFactor = 1.17
        ),
        CompanionDef(
            id = "aurelius",
            name = "Aurelius",
            role = "Arcangelo Solare",
            lore = "Invoca la luce della Cittadella per annientare l'Abisso.",
            unlockCost = 48000L,
            baseDps = 8400L,
            growthFactor = 1.18
        )
    )

    val talents = listOf(
        TalentDef(
            id = "astral_might",
            name = "Furia Astrale",
            description = "+25% Danno Tocco per livello",
            baseShardCost = 2L,
            maxLevel = 50L,
            bonusPerLevelPct = 25L
        ),
        TalentDef(
            id = "eternal_echo",
            name = "Eco della Squadra",
            description = "+25% DPS di tutti i compagni per livello",
            baseShardCost = 2L,
            maxLevel = 50L,
            bonusPerLevelPct = 25L
        ),
        TalentDef(
            id = "midas_gaze",
            name = "Sguardo di Mida",
            description = "+20% Oro da mostri e boss per livello",
            baseShardCost = 3L,
            maxLevel = 40L,
            bonusPerLevelPct = 20L
        ),
        TalentDef(
            id = "titan_slayer",
            name = "Cacciatore di Titani",
            description = "+30% Danno contro i Boss per livello",
            baseShardCost = 3L,
            maxLevel = 40L,
            bonusPerLevelPct = 30L
        )
    )

    val quests = listOf(
        QuestDef(
            id = "slay_25",
            title = "Battesimo del Ferro",
            description = "Sconfiggi 25 mostri nell'arena",
            target = 25L,
            gemReward = 25L,
            progressExtractor = { it.monstersSlain }
        ),
        QuestDef(
            id = "taps_100",
            title = "Colpi Incessanti",
            description = "Esegui 100 attacchi rapidi (Tap)",
            target = 100L,
            gemReward = 20L,
            progressExtractor = { it.totalTaps }
        ),
        QuestDef(
            id = "stage_10",
            title = "Guardiano della Foresta",
            description = "Raggiungi lo Stage 10",
            target = 10L,
            gemReward = 40L,
            progressExtractor = { it.maxStage }
        ),
        QuestDef(
            id = "boss_5",
            title = "Ammazza-Titani",
            description = "Sconfiggi 5 Boss di capitolo",
            target = 5L,
            gemReward = 50L,
            progressExtractor = { it.bossesSlain }
        ),
        QuestDef(
            id = "forge_5",
            title = "Fabbro Leggendario",
            description = "Forgia 5 reliquie nella Forgia",
            target = 5L,
            gemReward = 45L,
            progressExtractor = { it.itemsForged }
        ),
        QuestDef(
            id = "slay_250",
            title = "Flagello delle Rovine",
            description = "Sconfiggi 250 mostri totali",
            target = 250L,
            gemReward = 75L,
            progressExtractor = { it.monstersSlain }
        ),
        QuestDef(
            id = "stage_30",
            title = "Conquistatore Astrale",
            description = "Raggiungi lo Stage 30",
            target = 30L,
            gemReward = 120L,
            progressExtractor = { it.maxStage }
        ),
        QuestDef(
            id = "prestige_1",
            title = "Prima Ascensione",
            description = "Completa 1 Rinascita Astrale",
            target = 1L,
            gemReward = 150L,
            progressExtractor = { it.prestigeCount }
        )
    )

    private val chapters = listOf(
        "Foresta dei Sussurri",
        "Rovine d'Ossidiana",
        "Cittadella del Fuoco",
        "Abisso Astrale"
    )

    private val normalMobs = listOf(
        "Lupo d'Ombra" to "Predatore del crepuscolo",
        "Spettro Runico" to "Eco di antiche battaglie",
        "Golem di Pietra" to "Sentinella muschiosa",
        "Cultista Cremisi" to "Servitore dell'eclissi",
        "Viverna Minore" to "Flagello alato",
        "Cavaliere Infranto" to "Armatura animata"
    )

    private val bossNames = listOf(
        "Malakor, Drago d'Ossidiana",
        "Vaelgor, Signora delle Ceneri",
        "Xylaroth, Divoratore di Stelle",
        "Ignis Rex, Colosso Infernale"
    )

    fun enemyForStage(stage: Long): EnemyTemplate {
        val safeStage = stage.coerceAtLeast(1L)
        val chapterIndex = (((safeStage - 1L) / 10L) % chapters.size).toInt()
        val chapterName = chapters[chapterIndex]
        val isBoss = safeStage % 5L == 0L
        val baseHp = 35.0 * 1.36.pow((safeStage - 1).toDouble())
        val finalHp = if (isBoss) (baseHp * 4.2).roundToLong() else baseHp.roundToLong()
        val baseGold = (8.0 * 1.24.pow((safeStage - 1).toDouble()))
        val goldReward = if (isBoss) (baseGold * 5.0).roundToLong() else baseGold.roundToLong()

        return if (isBoss) {
            val bossIndex = (((safeStage / 5L) - 1L) % bossNames.size).toInt().coerceAtLeast(0)
            EnemyTemplate(
                name = bossNames[bossIndex],
                subtitle = "Boss Guardiano • Stage $safeStage",
                maxHp = finalHp.coerceAtLeast(100L),
                goldReward = goldReward.coerceAtLeast(25L),
                isBoss = true,
                chapterName = chapterName
            )
        } else {
            val mobIndex = ((safeStage - 1L) % normalMobs.size).toInt()
            val (name, sub) = normalMobs[mobIndex]
            EnemyTemplate(
                name = name,
                subtitle = sub,
                maxHp = finalHp.coerceAtLeast(25L),
                goldReward = goldReward.coerceAtLeast(6L),
                isBoss = false,
                chapterName = chapterName
            )
        }
    }

    fun tapUpgradeCost(level: Long): Long =
        ceil(12.0 * 1.28.pow((level - 1L).coerceAtLeast(0L).toDouble())).toLong()

    fun critUpgradeCost(level: Long): Long =
        ceil(35.0 * 1.35.pow(level.coerceAtLeast(0L).toDouble())).toLong()

    fun goldUpgradeCost(level: Long): Long =
        ceil(30.0 * 1.32.pow(level.coerceAtLeast(0L).toDouble())).toLong()

    fun companionUpgradeCost(def: CompanionDef, currentLevel: Long): Long {
        if (currentLevel <= 0L) return def.unlockCost
        return ceil(def.unlockCost * def.growthFactor.pow(currentLevel.toDouble())).toLong()
    }

    fun companionMultiUpgradeCost(def: CompanionDef, currentLevel: Long, levelsToAdd: Int): Long {
        var total = 0L
        for (i in 0 until levelsToAdd) {
            total += companionUpgradeCost(def, currentLevel + i)
        }
        return total
    }

    fun companionMilestoneMultiplier(level: Long): Double {
        var mult = 1.0
        if (level >= 10L) mult *= 2.0
        if (level >= 25L) mult *= 2.0
        if (level >= 50L) mult *= 2.5
        if (level >= 100L) mult *= 3.0
        return mult
    }

    fun companionDps(def: CompanionDef, level: Long): Double {
        if (level <= 0L) return 0.0
        return def.baseDps * level * companionMilestoneMultiplier(level)
    }

    fun talentCost(def: TalentDef, currentLevel: Long): Long =
        def.baseShardCost + (currentLevel * 2L)

    fun equipmentUpgradeCost(item: EquipmentItem): Long {
        val rarityFactor = when (Rarity.fromRaw(item.rarity)) {
            Rarity.COMMON -> 1.0
            Rarity.RARE -> 1.8
            Rarity.EPIC -> 3.0
            Rarity.LEGENDARY -> 5.0
        }
        return ceil(45.0 * rarityFactor * 1.35.pow((item.upgradeLevel - 1L).coerceAtLeast(0L).toDouble())).toLong()
    }

    fun forgeGoldCost(maxStage: Long): Long =
        ceil(120.0 * 1.18.pow((maxStage - 1L).coerceAtLeast(0L).toDouble())).toLong()

    fun computeStats(profile: PlayerProfile, equipment: List<EquipmentItem>): ComputedStats {
        val heroClass = HeroClass.fromRaw(profile.heroClass)
        val equippedItems = equipment.filter { it.equipped }

        val equipAtk = equippedItems.sumOf { it.atkBonus }
        val equipDpsPct = equippedItems.sumOf { it.dpsMultiplierPct }
        val equipCritPct = equippedItems.sumOf { it.critBonusPct }
        val equipGoldPct = equippedItems.sumOf { it.goldBonusPct }

        val shardMultiplier = 1.0 + (profile.astralShards * 0.25)
        val astralMightLv = profile.talents["astral_might"] ?: 0L
        val eternalEchoLv = profile.talents["eternal_echo"] ?: 0L
        val midasLv = profile.talents["midas_gaze"] ?: 0L
        val titanLv = profile.talents["titan_slayer"] ?: 0L

        val baseTap = (8.0 + (profile.tapDamageLevel - 1L) * 5.0 * 1.12.pow(((profile.tapDamageLevel - 1L) / 5L).toDouble())) + equipAtk
        val tapDamage = (baseTap * heroClass.tapBonusMultiplier * shardMultiplier * (1.0 + astralMightLv * 0.25)).roundToLong().coerceAtLeast(1L)

        val rawPartyDps = companions.sumOf { def ->
            val lv = profile.companions[def.id] ?: 0L
            companionDps(def, lv)
        }
        val partyDps = (rawPartyDps * heroClass.dpsBonusMultiplier * shardMultiplier * (1.0 + equipDpsPct / 100.0) * (1.0 + eternalEchoLv * 0.25))
            .roundToLong()
            .coerceAtLeast(1L)

        val critChancePct = (5.0 + profile.critChanceLevel * 1.5 + heroClass.critBonusPct + equipCritPct).coerceAtMost(75.0)
        val critMultiplier = 2.25
        val goldMultiplier = (1.0 + profile.goldBonusLevel * 0.15 + equipGoldPct / 100.0 + midasLv * 0.20) * heroClass.goldBonusMultiplier
        val bossDamageMultiplier = 1.0 + titanLv * 0.30

        val totalPower = tapDamage * 2L + partyDps * 3L + (profile.maxStage * 25L)
        val prestigeShardsEarned = if (profile.stage >= 15L) {
            floor((profile.stage - 10L) / 3.0).toLong().coerceAtLeast(1L)
        } else {
            0L
        }

        return ComputedStats(
            tapDamage = tapDamage,
            partyDps = partyDps,
            critChancePct = critChancePct,
            critMultiplier = critMultiplier,
            goldMultiplier = goldMultiplier,
            bossDamageMultiplier = bossDamageMultiplier,
            totalPower = totalPower,
            prestigeShardsEarned = prestigeShardsEarned
        )
    }

    fun rollEquipment(userId: String, maxStage: Long, mythicForge: Boolean): EquipmentItem {
        val roll = Random.nextInt(100)
        val rarity = if (mythicForge) {
            when {
                roll < 25 -> Rarity.LEGENDARY
                roll < 70 -> Rarity.EPIC
                else -> Rarity.RARE
            }
        } else {
            when {
                roll < 4 -> Rarity.LEGENDARY
                roll < 18 -> Rarity.EPIC
                roll < 52 -> Rarity.RARE
                else -> Rarity.COMMON
            }
        }

        val slot = EquipSlot.entries.random()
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
        val itemName = "$baseName ${prefixes.random()}"
        val stageScale = (1.0 + maxStage * 0.35) * rarity.statScale

        val atkBonus = when (slot) {
            EquipSlot.WEAPON -> (12.0 * stageScale).roundToLong()
            EquipSlot.RING -> (6.0 * stageScale).roundToLong()
            else -> (3.0 * stageScale).roundToLong()
        }
        val dpsPct = when (slot) {
            EquipSlot.ARMOR -> (8.0 * rarity.statScale + maxStage * 0.5).roundToLong()
            EquipSlot.AMULET -> (10.0 * rarity.statScale + maxStage * 0.5).roundToLong()
            else -> (4.0 * rarity.statScale).roundToLong()
        }
        val critPct = if (slot == EquipSlot.RING || slot == EquipSlot.WEAPON) {
            (1.0 + rarity.ordinal * 2.0).roundToLong()
        } else 0L
        val goldPct = if (slot == EquipSlot.AMULET || slot == EquipSlot.ARMOR) {
            (5.0 + rarity.ordinal * 6.0).roundToLong()
        } else 0L

        return EquipmentItem(
            userId = userId,
            name = itemName,
            slot = slot.name,
            rarity = rarity.name,
            upgradeLevel = 1L,
            atkBonus = atkBonus.coerceAtLeast(1L),
            dpsMultiplierPct = dpsPct.coerceAtLeast(1L),
            critBonusPct = critPct,
            goldBonusPct = goldPct,
            equipped = false
        )
    }

    fun formatCompactNumber(value: Long): String {
        val abs = kotlin.math.abs(value)
        return when {
            abs >= 1_000_000_000_000L -> String.format("%.2fT", value / 1_000_000_000_000.0)
            abs >= 1_000_000_000L -> String.format("%.2fB", value / 1_000_000_000.0)
            abs >= 1_000_000L -> String.format("%.2fM", value / 1_000_000.0)
            abs >= 1_000L -> String.format("%.1fK", value / 1_000.0)
            else -> value.toString()
        }
    }
}
