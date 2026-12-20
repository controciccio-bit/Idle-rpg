package com.aistudio.aethelgard.kxrqzp.data.model

import androidx.annotation.StringRes
import com.aistudio.aethelgard.kxrqzp.R
import kotlin.math.ceil

enum class MasteryBranch(
    @StringRes val titleRes: Int,
    @StringRes val subtitleRes: Int,
    val accentHex: Long
) {
    WARFARE(
        titleRes = R.string.mastery_branch_warfare_title,
        subtitleRes = R.string.mastery_branch_warfare_sub,
        accentHex = 0xFFEA4760
    ),
    COMMAND(
        titleRes = R.string.mastery_branch_command_title,
        subtitleRes = R.string.mastery_branch_command_sub,
        accentHex = 0xFF47C2F5
    ),
    FORTUNE(
        titleRes = R.string.mastery_branch_fortune_title,
        subtitleRes = R.string.mastery_branch_fortune_sub,
        accentHex = 0xFFFFCA3A
    )
}

data class MasteryNodeDef(
    val id: String,
    val branch: MasteryBranch,
    val tier: Int, // 1 = Base, 2 = Specialization, 3 = Capstone
    val maxRank: Long,
    val rankCosts: List<Double>,
    val prereqNodeId: String? = null,
    val prereqMinRank: Long = 0L,
    val isCapstone: Boolean = false,
    @StringRes val nameRes: Int,
    @StringRes val descRes: Int,
    val currentEffectArg: (Long) -> String,
    val nextEffectArg: (Long) -> String
) {
    fun costForNextRank(currentRank: Long): Double? {
        val idx = currentRank.toInt()
        if (currentRank < 0L || currentRank >= maxRank || idx !in rankCosts.indices) return null
        return rankCosts[idx]
    }

    fun cumulativeCost(rank: Long): Double {
        val safe = rank.coerceIn(0L, maxRank).toInt()
        var sum = 0.0
        for (i in 0 until safe) {
            sum += rankCosts.getOrElse(i) { 0.0 }
        }
        return sum
    }
}

data class MasteryUpgradePreview(
    val node: MasteryNodeDef,
    val currentRank: Long,
    val nextRank: Long,
    val shardCost: Double,
    val isMaxRank: Boolean,
    val isLockedByPrereq: Boolean,
    val isLockedByCapstoneExclusion: Boolean,
    val canAfford: Boolean,
    val canUpgrade: Boolean,
    val powerBefore: Double,
    val powerAfter: Double
) {
    val netPowerDelta: Double get() = SafeMath.sanitize(powerAfter - powerBefore, min = 0.0)
}

object MasteryCatalog {

    val legacyTalentIds: Set<String> = setOf(
        "astral_might",
        "eternal_echo",
        "midas_gaze",
        "titan_slayer"
    )

    val nodes: List<MasteryNodeDef> = listOf(
        // --- BRANCH 1: WARFARE (Tap, Crit, Executioner) ---
        MasteryNodeDef(
            id = "war_fury",
            branch = MasteryBranch.WARFARE,
            tier = 1,
            maxRank = 5L,
            rankCosts = listOf(2.0, 5.0, 10.0, 18.0, 30.0),
            nameRes = R.string.mastery_war_fury_name,
            descRes = R.string.mastery_war_fury_desc,
            currentEffectArg = { r -> "+${r * 25}% Tap, +${r * 15}% Crit" },
            nextEffectArg = { r -> "+${(r + 1) * 25}% Tap, +${(r + 1) * 15}% Crit" }
        ),
        MasteryNodeDef(
            id = "war_midas_crit",
            branch = MasteryBranch.WARFARE,
            tier = 2,
            maxRank = 4L,
            rankCosts = listOf(5.0, 12.0, 22.0, 36.0),
            prereqNodeId = "war_fury",
            prereqMinRank = 2L,
            nameRes = R.string.mastery_war_midas_crit_name,
            descRes = R.string.mastery_war_midas_crit_desc,
            currentEffectArg = { r -> "+${r * 2}% Crit, ${String.format(java.util.Locale.US, "%.1f", r * 1.5)}% Oro Crit" },
            nextEffectArg = { r -> "+${(r + 1) * 2}% Crit, ${String.format(java.util.Locale.US, "%.1f", (r + 1) * 1.5)}% Oro Crit" }
        ),
        MasteryNodeDef(
            id = "war_cap_executioner",
            branch = MasteryBranch.WARFARE,
            tier = 3,
            maxRank = 1L,
            rankCosts = listOf(35.0),
            prereqNodeId = "war_midas_crit",
            prereqMinRank = 2L,
            isCapstone = true,
            nameRes = R.string.mastery_war_cap_name,
            descRes = R.string.mastery_war_cap_desc,
            currentEffectArg = { r -> if (r > 0L) "Lama x2.2 • +60% Boss • +40% Tap" else "0%" },
            nextEffectArg = { "Lama x2.2 • +60% Boss • +40% Tap" }
        ),

        // --- BRANCH 2: COMMAND (Squad DPS, Boss/PvP Ward, Archon) ---
        MasteryNodeDef(
            id = "cmd_vanguard",
            branch = MasteryBranch.COMMAND,
            tier = 1,
            maxRank = 5L,
            rankCosts = listOf(2.0, 5.0, 10.0, 18.0, 30.0),
            nameRes = R.string.mastery_cmd_vanguard_name,
            descRes = R.string.mastery_cmd_vanguard_desc,
            currentEffectArg = { r -> "+${r * 30}% DPS" },
            nextEffectArg = { r -> "+${(r + 1) * 30}% DPS" }
        ),
        MasteryNodeDef(
            id = "cmd_battle_ward",
            branch = MasteryBranch.COMMAND,
            tier = 2,
            maxRank = 4L,
            rankCosts = listOf(5.0, 12.0, 22.0, 36.0),
            prereqNodeId = "cmd_vanguard",
            prereqMinRank = 2L,
            nameRes = R.string.mastery_cmd_ward_name,
            descRes = R.string.mastery_cmd_ward_desc,
            currentEffectArg = { r -> "+${r * 25}% Boss DPS • ${String.format(java.util.Locale.US, "%.1f", r * 1.5)}s PvP" },
            nextEffectArg = { r -> "+${(r + 1) * 25}% Boss DPS • ${String.format(java.util.Locale.US, "%.1f", (r + 1) * 1.5)}s PvP" }
        ),
        MasteryNodeDef(
            id = "cmd_cap_archon",
            branch = MasteryBranch.COMMAND,
            tier = 3,
            maxRank = 1L,
            rankCosts = listOf(35.0),
            prereqNodeId = "cmd_battle_ward",
            prereqMinRank = 2L,
            isCapstone = true,
            nameRes = R.string.mastery_cmd_cap_name,
            descRes = R.string.mastery_cmd_cap_desc,
            currentEffectArg = { r -> if (r > 0L) "-20% CD • +8% DPS->Tap • +20% HP PvP" else "0%" },
            nextEffectArg = { "-20% CD • +8% DPS->Tap • +20% HP PvP" }
        ),

        // --- BRANCH 3: FORTUNE (Gold, Forge, Missions, Astral Lord) ---
        MasteryNodeDef(
            id = "for_artisans",
            branch = MasteryBranch.FORTUNE,
            tier = 1,
            maxRank = 5L,
            rankCosts = listOf(2.0, 5.0, 10.0, 18.0, 30.0),
            nameRes = R.string.mastery_for_artisans_name,
            descRes = R.string.mastery_for_artisans_desc,
            currentEffectArg = { r -> "+${r * 25}% Oro • -${r * 5}% Forgia" },
            nextEffectArg = { r -> "+${(r + 1) * 25}% Oro • -${(r + 1) * 5}% Forgia" }
        ),
        MasteryNodeDef(
            id = "for_herald",
            branch = MasteryBranch.FORTUNE,
            tier = 2,
            maxRank = 4L,
            rankCosts = listOf(5.0, 12.0, 22.0, 36.0),
            prereqNodeId = "for_artisans",
            prereqMinRank = 2L,
            nameRes = R.string.mastery_for_herald_name,
            descRes = R.string.mastery_for_herald_desc,
            currentEffectArg = { r -> "+${r * 25}% Oro Miss. • +${r * 15}% Gemme Miss." },
            nextEffectArg = { r -> "+${(r + 1) * 25}% Oro Miss. • +${(r + 1) * 15}% Gemme Miss." }
        ),
        MasteryNodeDef(
            id = "for_cap_astral_lord",
            branch = MasteryBranch.FORTUNE,
            tier = 3,
            maxRank = 1L,
            rankCosts = listOf(35.0),
            prereqNodeId = "for_herald",
            prereqMinRank = 2L,
            isCapstone = true,
            nameRes = R.string.mastery_for_cap_name,
            descRes = R.string.mastery_for_cap_desc,
            currentEffectArg = { r -> if (r > 0L) "+35% Framm. • +40% Reliquie • +2% Leg." else "0%" },
            nextEffectArg = { "+35% Framm. • +40% Reliquie • +2% Leg." }
        )
    )

    private val nodesById: Map<String, MasteryNodeDef> = nodes.associateBy { it.id }

    fun nodeById(id: String): MasteryNodeDef? = nodesById[id]

    fun nodesForBranch(branch: MasteryBranch): List<MasteryNodeDef> =
        nodes.filter { it.branch == branch }.sortedBy { it.tier }

    fun hasLegacyTalents(talents: Map<String, Long>): Boolean =
        talents.keys.any { it in legacyTalentIds }

    fun rankOf(talents: Map<String, Long>, nodeId: String): Long {
        val node = nodesById[nodeId] ?: return 0L
        return (talents[nodeId] ?: 0L).coerceIn(0L, node.maxRank)
    }

    fun activeCapstoneId(talents: Map<String, Long>): String? =
        nodes.firstOrNull { it.isCapstone && rankOf(talents, it.id) > 0L }?.id

    fun totalMasteryRanks(talents: Map<String, Long>): Long =
        nodes.sumOf { rankOf(talents, it.id) }

    /**
     * Sum of astral shards invested into the active mastery tree.
     */
    fun investedShards(talents: Map<String, Long>): Double {
        var total = 0.0
        for (node in nodes) {
            val r = rankOf(talents, node.id)
            if (r > 0L) total += node.cumulativeCost(r)
        }
        return SafeMath.sanitize(total, min = 0.0)
    }

    /**
     * Option (a): Both held and invested Astral Shards empower the hero's global damage (+35% per shard),
     * so spending shards into Mastery nodes NEVER makes the hero weaker.
     */
    fun effectiveShards(profile: PlayerProfile): Double =
        SafeMath.sanitize(SafeMath.sanitize(profile.astralShards) + investedShards(profile.talents), min = 0.0)

    fun shardDamageMultiplier(profile: PlayerProfile): Double =
        SafeMath.sanitize(1.0 + effectiveShards(profile) * 0.35, min = 1.0)

    // --- Quantitative Effect Extractors ---

    fun tapMultiplier(talents: Map<String, Long>): Double {
        val r1 = rankOf(talents, "war_fury")
        val cap = rankOf(talents, "war_cap_executioner")
        return SafeMath.sanitize(1.0 + r1 * 0.25 + cap * 0.40, min = 1.0)
    }

    fun critDamageAdditive(talents: Map<String, Long>): Double =
        rankOf(talents, "war_fury") * 0.15

    fun critChanceAdditivePct(talents: Map<String, Long>): Double =
        rankOf(talents, "war_midas_crit") * 2.0

    fun critGoldFraction(talents: Map<String, Long>): Double =
        rankOf(talents, "war_midas_crit") * 0.015

    fun partyDpsMultiplier(talents: Map<String, Long>): Double =
        SafeMath.sanitize(1.0 + rankOf(talents, "cmd_vanguard") * 0.30, min = 1.0)

    fun companionBossDamageMultiplier(talents: Map<String, Long>): Double =
        SafeMath.sanitize(1.0 + rankOf(talents, "cmd_battle_ward") * 0.25, min = 1.0)

    fun pvpStartingShieldSec(talents: Map<String, Long>): Float =
        (rankOf(talents, "cmd_battle_ward") * 1.5f).coerceIn(0f, 6f)

    fun pvpMaxHpBonusScale(talents: Map<String, Long>): Double =
        if (rankOf(talents, "cmd_cap_archon") > 0L) 1.20 else 1.0

    fun skillCooldownScale(talents: Map<String, Long>): Double =
        if (rankOf(talents, "cmd_cap_archon") > 0L) 0.80 else 1.0

    fun solarSlashMultiplier(talents: Map<String, Long>): Double =
        if (rankOf(talents, "war_cap_executioner") > 0L) 33.0 else 15.0

    fun partyToTapFraction(talents: Map<String, Long>): Double =
        if (rankOf(talents, "cmd_cap_archon") > 0L) 0.08 else 0.0

    fun bossDamageMultiplier(talents: Map<String, Long>): Double {
        val cap = rankOf(talents, "war_cap_executioner")
        return if (cap > 0L) 1.60 else 1.0
    }

    fun goldMultiplier(talents: Map<String, Long>): Double =
        SafeMath.sanitize(1.0 + rankOf(talents, "for_artisans") * 0.25, min = 1.0)

    fun forgeCostDiscountScale(talents: Map<String, Long>): Double =
        (1.0 - rankOf(talents, "for_artisans") * 0.05).coerceIn(0.75, 1.0)

    fun missionGoldMultiplier(talents: Map<String, Long>): Double =
        SafeMath.sanitize(1.0 + rankOf(talents, "for_herald") * 0.25, min = 1.0)

    fun missionGemMultiplier(talents: Map<String, Long>): Double =
        SafeMath.sanitize(1.0 + rankOf(talents, "for_herald") * 0.15, min = 1.0)

    fun prestigeGainMultiplier(talents: Map<String, Long>): Double =
        if (rankOf(talents, "for_cap_astral_lord") > 0L) 1.35 else 1.0

    fun relicAmplificationMultiplier(talents: Map<String, Long>): Double =
        if (rankOf(talents, "for_cap_astral_lord") > 0L) 1.40 else 1.0

    fun forgeHighRarityBonusPct(talents: Map<String, Long>): Int =
        if (rankOf(talents, "for_cap_astral_lord") > 0L) 2 else 0

    // --- Validation & Mutation Helpers ---

    fun isPrereqMet(talents: Map<String, Long>, node: MasteryNodeDef): Boolean {
        val reqId = node.prereqNodeId ?: return true
        return rankOf(talents, reqId) >= node.prereqMinRank
    }

    fun isBlockedByCapstoneExclusion(talents: Map<String, Long>, node: MasteryNodeDef): Boolean {
        if (!node.isCapstone) return false
        val existingCap = activeCapstoneId(talents) ?: return false
        return existingCap != node.id
    }

    fun previewUpgrade(
        profile: PlayerProfile,
        equipment: List<EquipmentItem>,
        nodeId: String,
        weeklyEvent: WeeklyEventType? = null
    ): MasteryUpgradePreview? {
        val node = nodesById[nodeId] ?: return null
        val currentRank = rankOf(profile.talents, nodeId)
        val isMax = currentRank >= node.maxRank
        val nextRank = (currentRank + 1L).coerceAtMost(node.maxRank)
        val cost = node.costForNextRank(currentRank) ?: 0.0
        val lockedByPrereq = !isPrereqMet(profile.talents, node)
        val lockedByExclusion = isBlockedByCapstoneExclusion(profile.talents, node)
        val canAfford = !isMax && profile.astralShards >= cost
        val canUpgrade = !isMax && !lockedByPrereq && !lockedByExclusion && canAfford

        val beforePower = RpgGameCatalog.computeStats(profile, equipment, weeklyEvent).totalPower
        val afterPower = if (isMax || lockedByPrereq || lockedByExclusion) {
            beforePower
        } else {
            val nextTalents = profile.talents.toMutableMap().apply { put(nodeId, nextRank) }
            val simulated = profile.copy(
                astralShards = SafeMath.sanitize(profile.astralShards - cost, min = 0.0),
                talents = nextTalents
            )
            RpgGameCatalog.computeStats(simulated, equipment, weeklyEvent).totalPower
        }

        return MasteryUpgradePreview(
            node = node,
            currentRank = currentRank,
            nextRank = nextRank,
            shardCost = cost,
            isMaxRank = isMax,
            isLockedByPrereq = lockedByPrereq,
            isLockedByCapstoneExclusion = lockedByExclusion,
            canAfford = canAfford,
            canUpgrade = canUpgrade,
            powerBefore = beforePower,
            powerAfter = afterPower
        )
    }

    fun applyUpgrade(profile: PlayerProfile, nodeId: String): PlayerProfile? {
        val node = nodesById[nodeId] ?: return null
        val currentRank = rankOf(profile.talents, nodeId)
        if (currentRank >= node.maxRank) return null
        if (!isPrereqMet(profile.talents, node)) return null
        if (isBlockedByCapstoneExclusion(profile.talents, node)) return null
        val cost = node.costForNextRank(currentRank) ?: return null
        if (profile.astralShards < cost) return null

        val nextTalents = profile.talents.toMutableMap()
        nextTalents[nodeId] = currentRank + 1L
        return profile.copy(
            astralShards = SafeMath.sanitize(profile.astralShards - cost, min = 0.0),
            talents = nextTalents
        )
    }

    /**
     * 100% shard refund Respec: refunds every invested shard back into profile.astralShards
     * and clears profile.talents cleanly (preserving total effective shards).
     */
    fun respec(profile: PlayerProfile): PlayerProfile {
        val refund = investedShards(profile.talents)
        return profile.copy(
            astralShards = SafeMath.sanitize(profile.astralShards + refund, min = 0.0),
            talents = emptyMap()
        )
    }

    private fun legacyTalentInvestedCost(baseCost: Double, rank: Long): Double {
        if (rank <= 0L) return 0.0
        var sum = 0.0
        for (lv in 0 until rank.toInt()) {
            sum += baseCost + lv * 2.0
        }
        return sum
    }

    /**
     * Lossless automatic migration from the old 4-talent linear map
     * (`astral_might`, `eternal_echo`, `midas_gaze`, `titan_slayer`)
     * into the new 9-node Mastery Tree, guaranteeing `newTotalPower >= oldTotalPower`.
     */
    fun migrateLegacyTalents(
        profile: PlayerProfile,
        equipment: List<EquipmentItem> = emptyList(),
        weeklyEvent: WeeklyEventType? = null
    ): Pair<PlayerProfile, Boolean> {
        if (!hasLegacyTalents(profile.talents)) {
            // Still sanitize unknown keys so talents map never exceeds firestore.rules size 10
            val cleaned = profile.talents.filterKeys { it in nodesById }
            return if (cleaned.size != profile.talents.size) {
                profile.copy(talents = cleaned) to true
            } else {
                profile to false
            }
        }

        val oldStats = RpgGameCatalog.computeLegacyStatsForMigration(profile, equipment, weeklyEvent)

        val oldAstralMight = (profile.talents["astral_might"] ?: 0L).coerceAtLeast(0L)
        val oldEternalEcho = (profile.talents["eternal_echo"] ?: 0L).coerceAtLeast(0L)
        val oldMidasGaze = (profile.talents["midas_gaze"] ?: 0L).coerceAtLeast(0L)
        val oldTitanSlayer = (profile.talents["titan_slayer"] ?: 0L).coerceAtLeast(0L)

        val refundedShards =
            legacyTalentInvestedCost(2.0, oldAstralMight) +
                legacyTalentInvestedCost(2.0, oldEternalEcho) +
                legacyTalentInvestedCost(3.0, oldMidasGaze) +
                legacyTalentInvestedCost(3.0, oldTitanSlayer)

        var working = profile.copy(
            astralShards = SafeMath.sanitize(profile.astralShards + refundedShards, min = 0.0),
            talents = emptyMap()
        )

        // Distribute proportionally matching player's legacy build priorities
        val totalLegacyRanks = oldAstralMight + oldEternalEcho + oldMidasGaze + oldTitanSlayer
        if (totalLegacyRanks > 0L) {
            fun allocateToNode(nodeId: String, desiredRanks: Long) {
                repeat(desiredRanks.toInt().coerceAtLeast(0)) {
                    val upgraded = applyUpgrade(working, nodeId)
                    if (upgraded != null) working = upgraded else return
                }
            }

            if (oldAstralMight > 0L) {
                allocateToNode("war_fury", ((oldAstralMight + 1L) / 2L).coerceIn(1L, 5L))
                if (oldAstralMight >= 4L) {
                    allocateToNode("war_midas_crit", ((oldAstralMight - 2L) / 2L).coerceIn(1L, 4L))
                }
            }
            if (oldEternalEcho > 0L) {
                allocateToNode("cmd_vanguard", ((oldEternalEcho + 1L) / 2L).coerceIn(1L, 5L))
                if (oldEternalEcho >= 4L) {
                    allocateToNode("cmd_battle_ward", ((oldEternalEcho - 2L) / 2L).coerceIn(1L, 4L))
                }
            }
            if (oldMidasGaze > 0L) {
                allocateToNode("for_artisans", ((oldMidasGaze + 1L) / 2L).coerceIn(1L, 5L))
                if (oldMidasGaze >= 4L) {
                    allocateToNode("for_herald", ((oldMidasGaze - 2L) / 2L).coerceIn(1L, 4L))
                }
            }
            if (oldTitanSlayer > 0L) {
                if (rankOf(working.talents, "cmd_vanguard") >= 2L) {
                    allocateToNode("cmd_battle_ward", 1L)
                } else {
                    allocateToNode("war_fury", 2L)
                    allocateToNode("war_midas_crit", 2L)
                }
            }
            // Pick single capstone matching highest legacy focus if affordable and unlocked
            val topLegacyFocus = maxOf(
                Triple("war_cap_executioner", oldAstralMight + oldTitanSlayer, 1),
                Triple("cmd_cap_archon", oldEternalEcho, 2),
                Triple("for_cap_astral_lord", oldMidasGaze, 3),
                compareBy { it.second }
            )
            applyUpgrade(working, topLegacyFocus.first)?.let { working = it }
        }

        // Guarantee monotonic power: oldTotalPower <= newTotalPower
        val newStats = RpgGameCatalog.computeStats(working, equipment, weeklyEvent)
        if (newStats.totalPower < oldStats.totalPower && oldStats.totalPower > 0.0) {
            val tapDeficit = (oldStats.tapDamage - newStats.tapDamage).coerceAtLeast(0.0)
            val dpsDeficit = (oldStats.partyDps - newStats.partyDps).coerceAtLeast(0.0)
            val powerRatio = (oldStats.totalPower / newStats.totalPower.coerceAtLeast(1.0)).coerceAtLeast(1.0)
            val currentEffShards = effectiveShards(working)
            val neededMultRatio = maxOf(powerRatio, if (dpsDeficit > 0 || tapDeficit > 0) powerRatio * 1.05 else 1.0)
            val extraShards = ceil(((1.0 + currentEffShards * 0.35) * (neededMultRatio - 1.0)) / 0.35).coerceAtLeast(1.0)
            working = working.copy(
                astralShards = SafeMath.sanitize(working.astralShards + extraShards, min = 0.0)
            )
        }

        return working to true
    }
}
