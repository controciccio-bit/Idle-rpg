package com.aistudio.aethelgard.kxrqzp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aistudio.aethelgard.kxrqzp.R
import com.aistudio.aethelgard.kxrqzp.data.model.GeneratedMission
import com.aistudio.aethelgard.kxrqzp.data.model.MasteryCatalog
import com.aistudio.aethelgard.kxrqzp.data.model.MissionCatalog
import com.aistudio.aethelgard.kxrqzp.data.model.MissionEngine
import com.aistudio.aethelgard.kxrqzp.data.model.MissionState
import com.aistudio.aethelgard.kxrqzp.data.model.RpgGameCatalog
import com.aistudio.aethelgard.kxrqzp.data.model.StreakMilestone
import com.aistudio.aethelgard.kxrqzp.ui.i18n.LocaleHelper
import com.aistudio.aethelgard.kxrqzp.ui.theme.AmethystEpic
import com.aistudio.aethelgard.kxrqzp.ui.theme.AntiqueBrass
import com.aistudio.aethelgard.kxrqzp.ui.theme.ArcaneCyan
import com.aistudio.aethelgard.kxrqzp.ui.theme.BrightGold
import com.aistudio.aethelgard.kxrqzp.ui.theme.BurnishedGold
import com.aistudio.aethelgard.kxrqzp.ui.theme.EmeraldReady
import com.aistudio.aethelgard.kxrqzp.ui.theme.GothicButton
import com.aistudio.aethelgard.kxrqzp.ui.theme.GothicIcons
import com.aistudio.aethelgard.kxrqzp.ui.theme.GothicPanel
import com.aistudio.aethelgard.kxrqzp.ui.theme.GothicProgressBar
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianBorder
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianElevated
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianVoid
import com.aistudio.aethelgard.kxrqzp.ui.theme.TextPrimary
import com.aistudio.aethelgard.kxrqzp.ui.theme.TextSecondary
import com.aistudio.aethelgard.kxrqzp.ui.viewmodel.RpgDashboardData

@Composable
fun DailyWeeklyMissionsList(
    data: RpgDashboardData,
    leftHandedMode: Boolean = false,
    onClaimMission: (GeneratedMission) -> Unit,
    onClaimDailyAllClear: () -> Unit,
    onClaimStreakMilestone: (StreakMilestone) -> Unit,
    onClaimAllMissions: () -> Unit = {}
) {
    val context = LocalContext.current
    val state = data.profile.missionState
    val allClearReady = MissionEngine.isDailyAllClearReady(state, data.dailyMissions)
    val allClearClaimed = state.dailyAllClearClaimedKey >= state.dailyKey
    val heraldGoldMult = MasteryCatalog.missionGoldMultiplier(data.profile.talents)
    val heraldGemMult = MasteryCatalog.missionGemMultiplier(data.profile.talents)
    val (bonusGold, bonusGems, bonusShards) = MissionEngine.dailyAllClearReward(
        state.dailyAnchorStage,
        state.dailyAnchorPrestige,
        rewardGoldMult = heraldGoldMult,
        rewardGemMult = heraldGemMult
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (data.claimableMissionCount > 0) {
            item(key = "claim_all_missions_bar") {
                GothicButton(
                    onClick = onClaimAllMissions,
                    containerColor = EmeraldReady,
                    contentColor = ObsidianVoid,
                    modifier = Modifier
                        .widthIn(max = 840.dp)
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("claim_all_missions_button")
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = stringResource(R.string.claim_all_button, data.claimableMissionCount),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
        // Streak Counter & 3/7/14/30-day Milestones Card
        item {
            GothicPanel(
                accentColor = BrightGold,
                cornerRadius = 18.dp,
                borderWidth = 1.4.dp,
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(GothicIcons.CrimsonFlame, contentDescription = null, tint = BrightGold, modifier = Modifier.size(22.dp))
                            Column {
                                val dayUnit = stringResource(
                                    if (state.streakDays == 1) R.string.missions_day_singular else R.string.missions_day_plural
                                )
                                Text(
                                    text = stringResource(R.string.missions_streak_title, state.streakDays, dayUnit),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = BrightGold
                                )
                                Text(
                                    text = stringResource(R.string.missions_streak_sub),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                                if (heraldGoldMult > 1.0) {
                                    Text(
                                        text = stringResource(
                                            R.string.missions_herald_bonus_fmt,
                                            ((heraldGoldMult - 1.0) * 100.0).toInt(),
                                            ((heraldGemMult - 1.0) * 100.0).toInt()
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ArcaneCyan
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MissionCatalog.streakMilestones.forEach { milestone ->
                            val reached = state.streakDays >= milestone.days
                            val claimed = milestone.days in state.claimedStreakMilestones
                            val ready = reached && !claimed
                            val chipColor = when {
                                claimed -> EmeraldReady
                                ready -> BrightGold
                                else -> ObsidianBorder
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (ready) BurnishedGold.copy(alpha = 0.22f) else ObsidianElevated,
                                border = BorderStroke(1.dp, chipColor),
                                onClick = { if (ready) onClaimStreakMilestone(milestone) },
                                enabled = ready,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 52.dp)
                                    .testTag("streak_milestone_${milestone.days}")
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = stringResource(R.string.missions_streak_chip_day, milestone.days),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (ready || claimed) chipColor else TextPrimary
                                    )
                                    Text(
                                        text = if (claimed) stringResource(R.string.common_claimed) else stringResource(R.string.missions_streak_chip_gem, milestone.gemReward),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (ready) BrightGold else TextSecondary,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Daily section header + reset countdown
        item {
            SectionHeaderRow(
                title = stringResource(R.string.missions_daily_header),
                countdown = stringResource(R.string.missions_reset_in, LocaleHelper.formatCountdown(context, data.dailyResetInMs)),
                accent = BurnishedGold
            )
        }

        items(data.dailyMissions, key = { it.instanceKey }) { mission ->
            GeneratedMissionCard(
                mission = mission,
                state = state,
                accent = BurnishedGold,
                leftHandedMode = leftHandedMode,
                onClaim = { onClaimMission(mission) }
            )
        }

        // Daily All-Clear Bonus Chest
        item {
            GothicPanel(
                accentColor = if (allClearReady) EmeraldReady else AntiqueBrass,
                showFiligree = allClearReady,
                borderWidth = if (allClearReady) 1.6.dp else 1.dp,
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val claimBtn: @Composable () -> Unit = {
                        GothicButton(
                            onClick = onClaimDailyAllClear,
                            enabled = allClearReady,
                            containerColor = EmeraldReady,
                            contentColor = ObsidianVoid,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("claim_daily_all_clear_button")
                        ) {
                            if (allClearClaimed) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = stringResource(R.string.cd_claimed_f), tint = EmeraldReady, modifier = Modifier.size(18.dp))
                            } else {
                                Text(stringResource(R.string.common_claim), style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                    if (leftHandedMode) claimBtn() else Icon(
                        imageVector = GothicIcons.CrownHall,
                        contentDescription = null,
                        tint = if (allClearReady) EmeraldReady else BrightGold,
                        modifier = Modifier.size(28.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.missions_all_clear_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = if (allClearReady) EmeraldReady else MaterialTheme.colorScheme.onSurface
                        )
                        val goldLabel = stringResource(R.string.currency_gold)
                        val gemsLabel = stringResource(R.string.currency_gems)
                        val shardsShort = stringResource(R.string.currency_shards_short)
                        Text(
                            text = "+${RpgGameCatalog.formatCompactNumber(bonusGold)} $goldLabel • +$bonusGems $gemsLabel" +
                                if (bonusShards > 0.0) " • +${RpgGameCatalog.formatCompactNumber(bonusShards)} $shardsShort" else "",
                            style = MaterialTheme.typography.labelSmall,
                            color = BurnishedGold
                        )
                    }
                    if (leftHandedMode) Icon(
                        imageVector = GothicIcons.CrownHall,
                        contentDescription = null,
                        tint = if (allClearReady) EmeraldReady else BrightGold,
                        modifier = Modifier.size(28.dp)
                    ) else claimBtn()
                }
            }
        }

        // Weekly section header + reset countdown
        item {
            Spacer(modifier = Modifier.height(6.dp))
            SectionHeaderRow(
                title = stringResource(R.string.missions_weekly_header),
                countdown = stringResource(R.string.missions_monday_in, LocaleHelper.formatCountdown(context, data.weeklyResetInMs)),
                accent = AmethystEpic
            )
        }

        items(data.weeklyMissions, key = { it.instanceKey }) { mission ->
            GeneratedMissionCard(
                mission = mission,
                state = state,
                accent = AmethystEpic,
                leftHandedMode = leftHandedMode,
                onClaim = { onClaimMission(mission) }
            )
        }
    }
}

@Composable
private fun SectionHeaderRow(
    title: String,
    countdown: String,
    accent: Color
) {
    Row(
        modifier = Modifier
            .widthIn(max = 840.dp)
            .fillMaxWidth()
            .padding(top = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = accent
        )
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = ObsidianElevated,
            border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
        ) {
            Text(
                text = countdown,
                style = MaterialTheme.typography.labelSmall,
                color = TextPrimary,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun GeneratedMissionCard(
    mission: GeneratedMission,
    state: MissionState,
    accent: Color,
    leftHandedMode: Boolean,
    onClaim: () -> Unit
) {
    val current = MissionEngine.progressFor(state, mission)
    val claimed = MissionEngine.isMissionClaimed(state, mission)
    val ready = MissionEngine.isMissionReady(state, mission)
    val frac = (current / mission.target.coerceAtLeast(1.0)).toFloat().coerceIn(0f, 1f)

    GothicPanel(
        accentColor = when {
            ready -> EmeraldReady
            claimed -> AntiqueBrass.copy(alpha = 0.4f)
            else -> accent.copy(alpha = 0.65f)
        },
        showFiligree = ready,
        cornerRadius = 16.dp,
        borderWidth = if (ready) 1.5.dp else 1.dp,
        modifier = Modifier
            .widthIn(max = 840.dp)
            .fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val claimBtn: @Composable () -> Unit = {
                GothicButton(
                    onClick = onClaim,
                    enabled = ready,
                    containerColor = EmeraldReady,
                    contentColor = ObsidianVoid,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("claim_gen_mission_${mission.instanceKey}")
                ) {
                    if (claimed) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = stringResource(R.string.cd_claimed_f), tint = EmeraldReady, modifier = Modifier.size(18.dp))
                    } else {
                        Text(
                            text = stringResource(if (ready) R.string.common_claim else R.string.common_in_progress),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
            if (leftHandedMode) claimBtn()
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                val missionTitle = if (mission.titleRes != 0) stringResource(mission.titleRes) else mission.title
                val missionDesc = if (mission.descriptionPatternRes != 0) {
                    stringResource(mission.descriptionPatternRes, mission.targetLabel)
                } else {
                    mission.description
                }
                Text(
                    text = missionTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = missionDesc,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                GothicProgressBar(
                    progress = frac,
                    color = if (claimed || ready) EmeraldReady else accent,
                    height = 8.dp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${RpgGameCatalog.formatCompactNumber(current)} / ${RpgGameCatalog.formatCompactNumber(mission.target)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val goldLabel = stringResource(R.string.currency_gold)
                    val gemsLabel = stringResource(R.string.currency_gems)
                    val shardsShort = stringResource(R.string.currency_shards_short)
                    Text(
                        text = "+${RpgGameCatalog.formatCompactNumber(mission.goldReward)} $goldLabel • +${mission.gemReward} $gemsLabel" +
                            if (mission.shardReward > 0.0) " • +${RpgGameCatalog.formatCompactNumber(mission.shardReward)} $shardsShort" else "",
                        style = MaterialTheme.typography.labelSmall,
                        color = ArcaneCyan,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (!leftHandedMode) claimBtn()
        }
    }
}
