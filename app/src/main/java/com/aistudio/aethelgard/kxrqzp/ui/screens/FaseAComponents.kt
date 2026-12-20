package com.aistudio.aethelgard.kxrqzp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.aethelgard.kxrqzp.R
import com.aistudio.aethelgard.kxrqzp.data.model.ActiveSetSummary
import com.aistudio.aethelgard.kxrqzp.data.model.BlessingCatalog
import com.aistudio.aethelgard.kxrqzp.data.model.BossPhase
import com.aistudio.aethelgard.kxrqzp.data.model.CompanionRow
import com.aistudio.aethelgard.kxrqzp.data.model.EnemyBehavior
import com.aistudio.aethelgard.kxrqzp.data.model.EquipmentItem
import com.aistudio.aethelgard.kxrqzp.data.model.FormationCatalog
import com.aistudio.aethelgard.kxrqzp.data.model.GearSet
import com.aistudio.aethelgard.kxrqzp.data.model.ItemAffix
import com.aistudio.aethelgard.kxrqzp.data.model.PlayerProfile
import com.aistudio.aethelgard.kxrqzp.data.model.RpgGameCatalog
import com.aistudio.aethelgard.kxrqzp.data.model.SkillLoadoutRules
import com.aistudio.aethelgard.kxrqzp.ui.theme.GothicButton
import com.aistudio.aethelgard.kxrqzp.ui.theme.GothicIcons
import com.aistudio.aethelgard.kxrqzp.ui.theme.GothicPanel
import com.aistudio.aethelgard.kxrqzp.ui.theme.AmethystEpic
import com.aistudio.aethelgard.kxrqzp.ui.theme.ArcaneCyan
import com.aistudio.aethelgard.kxrqzp.ui.theme.BrightGold
import com.aistudio.aethelgard.kxrqzp.ui.theme.BurnishedGold
import com.aistudio.aethelgard.kxrqzp.ui.theme.CrimsonBoss
import com.aistudio.aethelgard.kxrqzp.ui.theme.EmeraldReady
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianCard
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianElevated
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianSurface
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianVoid
import com.aistudio.aethelgard.kxrqzp.ui.theme.TextPrimary
import com.aistudio.aethelgard.kxrqzp.ui.theme.TextSecondary
import com.aistudio.aethelgard.kxrqzp.ui.viewmodel.ActiveSkill

fun skillIconFor(skill: ActiveSkill): ImageVector = when (skill) {
    ActiveSkill.SOLAR_SLASH -> GothicIcons.SolarBlade
    ActiveSkill.CRIMSON_FURY -> GothicIcons.CrimsonFlame
    ActiveSkill.GOLD_RAIN -> GothicIcons.GoldCoin
    ActiveSkill.AEGIS_WARD -> Icons.Filled.Shield
    ActiveSkill.RALLY_HYMN -> Icons.Filled.Star
    ActiveSkill.SOUL_EXECUTE -> Icons.Filled.Bolt
    ActiveSkill.CHRONO_FROST -> Icons.Filled.AcUnit
}

fun skillColorFor(skill: ActiveSkill): Color = when (skill) {
    ActiveSkill.SOLAR_SLASH -> BurnishedGold
    ActiveSkill.CRIMSON_FURY -> CrimsonBoss
    ActiveSkill.GOLD_RAIN -> EmeraldReady
    ActiveSkill.AEGIS_WARD -> ArcaneCyan
    ActiveSkill.RALLY_HYMN -> BrightGold
    ActiveSkill.SOUL_EXECUTE -> AmethystEpic
    ActiveSkill.CHRONO_FROST -> Color(0xFF60A5FA)
}

@Composable
fun EnemyBehaviorChip(
    behavior: EnemyBehavior,
    modifier: Modifier = Modifier
) {
    val accent = Color(behavior.badgeColorHex)
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = accent.copy(alpha = 0.20f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.8f)),
        modifier = modifier
    ) {
        Text(
            text = stringResource(behavior.nameRes),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = accent,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun BossPhaseChip(
    phase: BossPhase,
    modifier: Modifier = Modifier
) {
    val accent = Color(phase.badgeColorHex)
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = accent.copy(alpha = 0.24f),
        border = BorderStroke(1.dp, accent),
        modifier = modifier
    ) {
        Text(
            text = stringResource(phase.labelRes),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = accent,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun BossPhaseBannerCard(
    phase: BossPhase,
    modifier: Modifier = Modifier
) {
    val accent = Color(phase.badgeColorHex)
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = ObsidianVoid.copy(alpha = 0.92f),
        border = BorderStroke(1.5.dp, accent),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            Text(
                text = stringResource(phase.telegraphRes),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SkillLoadoutDialog(
    profile: PlayerProfile,
    onEquipSkillInSlot: (slotIndex: Int, skill: ActiveSkill) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedSlot by remember { mutableIntStateOf(0) }
    val equippedIds = remember(profile.equippedSkills, profile.maxStage, profile.prestigeCount) {
        SkillLoadoutRules.normalize(profile.equippedSkills, profile.maxStage, profile.prestigeCount)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCard,
        shape = RoundedCornerShape(20.dp),
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.skill_loadout_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = BrightGold
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_skill_loadout_button")
                ) {
                    Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.common_cancel), tint = TextSecondary)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    (0..2).forEach { idx ->
                        val activeSkill = ActiveSkill.fromRaw(equippedIds.getOrNull(idx))
                        val isSelected = selectedSlot == idx
                        val accent = skillColorFor(activeSkill)
                        Surface(
                            onClick = { selectedSlot = idx },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) accent.copy(alpha = 0.24f) else ObsidianSurface,
                            border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, if (isSelected) accent else accent.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 52.dp)
                                .testTag("skill_slot_tab_$idx")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = stringResource(R.string.skill_loadout_slot_fmt, idx + 1),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                                Text(
                                    text = stringResource(activeSkill.titleRes),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                ActiveSkill.entries.forEach { skill ->
                    val unlocked = SkillLoadoutRules.isUnlocked(skill.name, profile.maxStage, profile.prestigeCount)
                    val isEquipped = skill.name in equippedIds
                    val accent = skillColorFor(skill)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isEquipped) accent.copy(alpha = 0.14f) else ObsidianElevated,
                        border = BorderStroke(1.dp, if (unlocked) accent.copy(alpha = 0.55f) else TextSecondary.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = accent.copy(alpha = if (unlocked) 0.22f else 0.08f),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (unlocked) skillIconFor(skill) else Icons.Filled.Lock,
                                        contentDescription = stringResource(skill.titleRes),
                                        tint = if (unlocked) accent else TextSecondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = stringResource(skill.titleRes),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (unlocked) TextPrimary else TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = stringResource(R.string.skill_loadout_cd_fmt, skill.cooldownSec),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = accent
                                    )
                                }
                                Text(
                                    text = stringResource(skill.descRes),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                Text(
                                    text = stringResource(skill.pvpDescRes),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ArcaneCyan.copy(alpha = 0.9f)
                                )
                                if (!unlocked) {
                                    Text(
                                        text = stringResource(R.string.skill_loadout_unlock_fmt, skill.unlockStage),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CrimsonBoss
                                    )
                                }
                            }
                            if (unlocked) {
                                GothicButton(
                                    onClick = { onEquipSkillInSlot(selectedSlot, skill) },
                                    containerColor = if (isEquipped) ObsidianSurface else accent,
                                    contentColor = if (isEquipped) TextPrimary else ObsidianVoid,
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("equip_skill_${skill.name.lowercase()}")
                                ) {
                                    Text(
                                        text = stringResource(
                                            if (isEquipped) R.string.skill_loadout_equipped else R.string.skill_loadout_select
                                        ),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                            } else {
                                Text(
                                    text = stringResource(R.string.skill_loadout_locked),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.common_great), color = BrightGold)
            }
        }
    )
}

@Composable
fun ForgeSetAndAffixOddsPanel(
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = ObsidianSurface,
        border = BorderStroke(1.dp, ArcaneCyan.copy(alpha = 0.38f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = stringResource(R.string.forge_sets_affixes_odds_title),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = ArcaneCyan
            )
            Text(
                text = stringResource(R.string.forge_set_odds_line),
                style = MaterialTheme.typography.labelSmall,
                color = TextPrimary
            )
            Text(
                text = stringResource(R.string.forge_affix_odds_line),
                style = MaterialTheme.typography.labelSmall,
                color = TextPrimary
            )
            Text(
                text = stringResource(R.string.forge_affix_weights_line),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
fun ActiveSetsSummaryPanel(
    activeSets: List<ActiveSetSummary>,
    modifier: Modifier = Modifier
) {
    if (activeSets.isEmpty()) return
    GothicPanel(
        accentColor = BurnishedGold.copy(alpha = 0.7f),
        backgroundColor = ObsidianCard.copy(alpha = 0.92f),
        cornerRadius = 14.dp,
        showFiligree = false,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = stringResource(R.string.forge_active_sets_title),
                style = MaterialTheme.typography.labelLarge,
                color = BrightGold
            )
            activeSets.forEach { summary ->
                val accent = Color(summary.set.accentHex)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ObsidianElevated, RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = stringResource(R.string.forge_set_count_fmt, stringResource(summary.set.nameRes), summary.equippedCount),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = accent
                    )
                    Text(
                        text = stringResource(summary.set.twoPieceDescRes),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (summary.twoPieceActive) EmeraldReady else TextSecondary
                    )
                    Text(
                        text = stringResource(summary.set.fourPieceDescRes),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (summary.fourPieceActive) EmeraldReady else TextSecondary
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ItemSetAffixBadges(
    item: EquipmentItem,
    modifier: Modifier = Modifier
) {
    val gearSet = GearSet.fromRaw(item.setId)
    val affix = ItemAffix.fromRaw(item.affixId)
    if (gearSet == null && affix == null) return
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        gearSet?.let { s ->
            val accent = Color(s.accentHex)
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = accent.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.7f))
            ) {
                Text(
                    text = stringResource(s.nameRes),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                    color = accent,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
        affix?.let { a ->
            val accent = Color(a.accentHex)
            val formattedVal = if (a == ItemAffix.CRIT_OVERLOAD) item.affixValue / 100.0 else item.affixValue
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = accent.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.7f))
            ) {
                Text(
                    text = stringResource(a.descFmtRes, formattedVal),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = accent,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CompanionFormationPanel(
    profile: PlayerProfile,
    onSetRow: (companionId: String, row: CompanionRow) -> Unit,
    modifier: Modifier = Modifier
) {
    val unlocked = remember(profile.companions) {
        RpgGameCatalog.companions.filter { (profile.companions[it.id] ?: 0L) > 0L }
    }
    val formationBonuses = remember(profile.companions, profile.companionFormation) {
        FormationCatalog.computeBonuses(profile.companions, profile.companionFormation)
    }
    GothicPanel(
        accentColor = ArcaneCyan.copy(alpha = 0.75f),
        backgroundColor = ObsidianCard.copy(alpha = 0.94f),
        cornerRadius = 16.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.formation_title),
                style = MaterialTheme.typography.titleMedium,
                color = ArcaneCyan
            )
            Text(
                text = stringResource(R.string.formation_front_hint),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            Text(
                text = stringResource(R.string.formation_back_hint),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )

            unlocked.forEach { comp ->
                val currentRow = FormationCatalog.rowOf(comp.id, profile.companionFormation)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ObsidianElevated, RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = comp.name,
                        style = MaterialTheme.typography.labelLarge,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    CompanionRow.entries.forEach { row ->
                        val selected = currentRow == row
                        val accent = Color(row.accentHex)
                        Surface(
                            onClick = { onSetRow(comp.id, row) },
                            shape = RoundedCornerShape(8.dp),
                            color = if (selected) accent.copy(alpha = 0.25f) else ObsidianSurface,
                            border = BorderStroke(1.dp, if (selected) accent else TextSecondary.copy(alpha = 0.3f)),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("formation_${comp.id}_${row.name.lowercase()}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 10.dp)
                            ) {
                                Text(
                                    text = stringResource(row.labelRes),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (selected) accent else TextSecondary
                                )
                            }
                        }
                    }
                }
            }

            Text(
                text = stringResource(R.string.formation_synergies_title),
                style = MaterialTheme.typography.labelLarge,
                color = BrightGold
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FormationCatalog.synergies.forEach { syn ->
                    val active = syn in formationBonuses.activeSynergies
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (active) EmeraldReady.copy(alpha = 0.18f) else ObsidianSurface,
                        border = BorderStroke(1.dp, if (active) EmeraldReady else TextSecondary.copy(alpha = 0.25f))
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)) {
                            Text(
                                text = stringResource(syn.nameRes),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (active) EmeraldReady else TextSecondary
                            )
                            Text(
                                text = stringResource(syn.descRes),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = if (active) TextPrimary else TextSecondary.copy(alpha = 0.75f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AscensionBlessingDraftDialog(
    optionIds: List<String>,
    currentRanks: Map<String, Long>,
    onChoose: (String) -> Unit
) {
    val options = remember(optionIds) {
        optionIds.mapNotNull { BlessingCatalog.findById(it) }
    }
    if (options.isEmpty()) return

    AlertDialog(
        onDismissRequest = {},
        containerColor = ObsidianCard,
        shape = RoundedCornerShape(20.dp),
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(R.string.blessing_draft_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = BrightGold
                )
                Text(
                    text = stringResource(R.string.blessing_draft_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                options.forEach { def ->
                    val rank = currentRanks[def.id] ?: 0L
                    val catColor = Color(def.category.accentHex)
                    Surface(
                        onClick = { onChoose(def.id) },
                        shape = RoundedCornerShape(14.dp),
                        color = ObsidianElevated,
                        border = BorderStroke(1.2.dp, catColor.copy(alpha = 0.75f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 64.dp)
                            .testTag("choose_blessing_${def.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(def.category.labelRes).uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = catColor
                                )
                                Text(
                                    text = stringResource(R.string.blessing_rank_fmt, rank + 1L, def.maxRank),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BrightGold
                                )
                            }
                            Text(
                                text = stringResource(def.nameRes),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            Text(
                                text = stringResource(def.descRes),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {}
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ActiveBlessingsSummaryPanel(
    ranks: Map<String, Long>,
    modifier: Modifier = Modifier
) {
    val active = remember(ranks) {
        BlessingCatalog.all.mapNotNull { def ->
            val r = (ranks[def.id] ?: 0L).coerceIn(0L, def.maxRank)
            if (r > 0L) def to r else null
        }
    }
    if (active.isEmpty()) return
    GothicPanel(
        accentColor = AmethystEpic.copy(alpha = 0.75f),
        backgroundColor = ObsidianCard.copy(alpha = 0.92f),
        cornerRadius = 14.dp,
        showFiligree = false,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = stringResource(R.string.blessing_active_title),
                style = MaterialTheme.typography.labelLarge,
                color = BrightGold
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                active.forEach { (def, rank) ->
                    val catColor = Color(def.category.accentHex)
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = catColor.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, catColor.copy(alpha = 0.65f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(def.nameRes),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = catColor
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "$rank/${def.maxRank}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}
