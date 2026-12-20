package com.aistudio.aethelgard.kxrqzp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.OutlinedButton
import androidx.compose.ui.text.font.FontWeight
import com.aistudio.aethelgard.kxrqzp.R
import com.aistudio.aethelgard.kxrqzp.data.model.AchievementDef
import com.aistudio.aethelgard.kxrqzp.data.model.GeneratedMission
import com.aistudio.aethelgard.kxrqzp.data.model.HeroClass
import com.aistudio.aethelgard.kxrqzp.data.model.MasteryBranch
import com.aistudio.aethelgard.kxrqzp.data.model.MasteryCatalog
import com.aistudio.aethelgard.kxrqzp.data.model.MasteryNodeDef
import com.aistudio.aethelgard.kxrqzp.data.model.PvpLeague
import com.aistudio.aethelgard.kxrqzp.data.model.QuestDef
import com.aistudio.aethelgard.kxrqzp.data.model.RpgGameCatalog
import com.aistudio.aethelgard.kxrqzp.data.model.StreakMilestone
import com.aistudio.aethelgard.kxrqzp.data.model.WeeklyEventType
import com.aistudio.aethelgard.kxrqzp.ui.theme.AmethystEpic
import com.aistudio.aethelgard.kxrqzp.ui.theme.AntiqueBrass
import com.aistudio.aethelgard.kxrqzp.ui.theme.ArcaneCyan
import com.aistudio.aethelgard.kxrqzp.ui.theme.BrightGold
import com.aistudio.aethelgard.kxrqzp.ui.theme.BurnishedGold
import com.aistudio.aethelgard.kxrqzp.ui.theme.EmeraldReady
import com.aistudio.aethelgard.kxrqzp.ui.theme.GothicArtwork
import com.aistudio.aethelgard.kxrqzp.ui.theme.GothicButton
import com.aistudio.aethelgard.kxrqzp.ui.theme.GothicIcons
import com.aistudio.aethelgard.kxrqzp.ui.theme.GothicPanel
import com.aistudio.aethelgard.kxrqzp.ui.theme.GothicProgressBar
import com.aistudio.aethelgard.kxrqzp.ui.theme.MedalBronze
import com.aistudio.aethelgard.kxrqzp.ui.theme.MedalSilver
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianBorder
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianCard
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianElevated
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianVoid
import com.aistudio.aethelgard.kxrqzp.ui.theme.TextPrimary
import com.aistudio.aethelgard.kxrqzp.ui.theme.TextSecondary
import com.aistudio.aethelgard.kxrqzp.ui.viewmodel.RpgDashboardData

@Composable
fun RealmScreen(
    data: RpgDashboardData,
    currentUserId: String,
    reduceEffects: Boolean,
    reduceFlashes: Boolean = false,
    leftHandedMode: Boolean = false,
    openMissionsSignal: Long = 0L,
    onPerformPrestige: () -> Unit,
    onUpgradeMasteryNode: (String) -> Unit,
    onRespecMasteries: () -> Unit = {},
    onClaimQuest: (QuestDef) -> Unit,
    onClaimGeneratedMission: (GeneratedMission) -> Unit,
    onClaimDailyAllClear: () -> Unit,
    onClaimStreakMilestone: (StreakMilestone) -> Unit,
    onClaimAchievement: (AchievementDef) -> Unit = {},
    onClaimAllMissions: () -> Unit = {},
    onClaimAllAchievements: () -> Unit = {},
    onRequestLinkGoogle: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedSubTab by remember { mutableIntStateOf(0) }
    var showPrestigeConfirm by remember { mutableStateOf(false) }
    var showRespecConfirm by remember { mutableStateOf(false) }
    var ascensionReward by remember { mutableStateOf<Pair<Double, Double>?>(null) }
    val profile = data.profile

    var promptedLeaderboardGuest by remember { mutableStateOf(false) }

    LaunchedEffect(openMissionsSignal) {
        if (openMissionsSignal > 0L) {
            selectedSubTab = 0
        }
    }

    LaunchedEffect(selectedSubTab, data.isGuest) {
        if (selectedSubTab == 4 && data.isGuest && !promptedLeaderboardGuest) {
            promptedLeaderboardGuest = true
            onRequestLinkGoogle()
        }
    }

    if (showPrestigeConfirm) {
        AlertDialog(
            onDismissRequest = { showPrestigeConfirm = false },
            containerColor = ObsidianCard,
            titleContentColor = BrightGold,
            textContentColor = TextPrimary,
            shape = RoundedCornerShape(20.dp),
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = GothicIcons.AstralShard,
                        contentDescription = null,
                        tint = AmethystEpic,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(stringResource(R.string.prestige_confirm_title), color = BrightGold)
                }
            },
            text = {
                val effectiveBefore = MasteryCatalog.effectiveShards(profile)
                val gained = data.stats.prestigeShardsEarned
                val effectiveAfter = effectiveBefore + gained
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        stringResource(
                            R.string.prestige_confirm_body,
                            RpgGameCatalog.formatCompactNumber(gained),
                            RpgGameCatalog.formatCompactNumber(gained * 35.0)
                        ),
                        color = TextPrimary
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ObsidianElevated,
                        border = BorderStroke(1.dp, AmethystEpic.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val postResetStats = RpgGameCatalog.previewPostPrestigeStats(
                            profile = profile,
                            equipment = data.equipment,
                            shardsGained = gained,
                            weeklyEvent = data.activeWeeklyEvent.type
                        )
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = stringResource(
                                    R.string.prestige_confirm_preview_fmt,
                                    RpgGameCatalog.formatCompactNumber(effectiveBefore * 35.0),
                                    RpgGameCatalog.formatCompactNumber(effectiveAfter * 35.0)
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldReady
                            )
                            Text(
                                text = stringResource(
                                    R.string.prestige_post_reset_power_fmt,
                                    RpgGameCatalog.formatCompactNumber(postResetStats.totalPower)
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = BrightGold
                            )
                            Text(
                                text = stringResource(R.string.prestige_reset_keeps_line),
                                style = MaterialTheme.typography.labelSmall,
                                color = ArcaneCyan
                            )
                            Text(
                                text = stringResource(R.string.prestige_reset_clears_line),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            },
            confirmButton = {
                GothicButton(
                    onClick = {
                        val gained = data.stats.prestigeShardsEarned
                        val totalAfter = MasteryCatalog.effectiveShards(profile) + gained
                        showPrestigeConfirm = false
                        if (gained > 0.0) {
                            ascensionReward = gained to totalAfter
                        }
                        onPerformPrestige()
                    },
                    containerColor = AmethystEpic,
                    contentColor = TextPrimary,
                    modifier = Modifier.testTag("confirm_prestige_button")
                ) {
                    Icon(
                        imageVector = GothicIcons.AstralShard,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(stringResource(R.string.prestige_confirm_button), style = MaterialTheme.typography.labelLarge)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPrestigeConfirm = false }) {
                    Text(stringResource(R.string.common_cancel), color = TextSecondary)
                }
            }
        )
    }

    if (showRespecConfirm) {
        val invested = MasteryCatalog.investedShards(profile.talents)
        AlertDialog(
            onDismissRequest = { showRespecConfirm = false },
            containerColor = ObsidianCard,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(stringResource(R.string.mastery_respec_confirm_title), color = BrightGold)
            },
            text = {
                Text(
                    text = stringResource(
                        R.string.mastery_respec_confirm_body,
                        RpgGameCatalog.formatCompactNumber(invested)
                    ),
                    color = TextPrimary
                )
            },
            confirmButton = {
                GothicButton(
                    onClick = {
                        showRespecConfirm = false
                        onRespecMasteries()
                    },
                    containerColor = BurnishedGold,
                    contentColor = ObsidianVoid,
                    modifier = Modifier.testTag("confirm_respec_button")
                ) {
                    Text(stringResource(R.string.mastery_respec_confirm_btn), style = MaterialTheme.typography.labelLarge)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRespecConfirm = false }) {
                    Text(stringResource(R.string.common_cancel), color = TextSecondary)
                }
            }
        )
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    R.string.realm_tab_missions,
                    R.string.realm_tab_quests,
                    R.string.realm_tab_ascension,
                    R.string.realm_tab_collection,
                    R.string.realm_tab_leaderboard
                ).forEachIndexed { index, labelRes ->
                    val showReadyDot = (index == 0 && data.claimableMissionCount > 0) ||
                        (index == 3 && data.claimableAchievementCount > 0)
                    FilterChip(
                        selected = selectedSubTab == index,
                        onClick = { selectedSubTab = index },
                        label = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = stringResource(labelRes),
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (showReadyDot) {
                                    Surface(
                                        shape = CircleShape,
                                        color = if (selectedSubTab == index) ObsidianVoid else EmeraldReady,
                                        modifier = Modifier.size(8.dp)
                                    ) {}
                                }
                            }
                        },
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selectedSubTab == index,
                            borderColor = if (showReadyDot) EmeraldReady else ObsidianBorder,
                            selectedBorderColor = BrightGold
                        ),
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = ObsidianCard,
                            labelColor = TextSecondary,
                            selectedContainerColor = BurnishedGold,
                            selectedLabelColor = ObsidianVoid
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("realm_subtab_$index")
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            when (selectedSubTab) {
                0 -> DailyWeeklyMissionsList(
                    data = data,
                    leftHandedMode = leftHandedMode,
                    onClaimMission = onClaimGeneratedMission,
                    onClaimDailyAllClear = onClaimDailyAllClear,
                    onClaimStreakMilestone = onClaimStreakMilestone,
                    onClaimAllMissions = onClaimAllMissions
                )
                1 -> QuestsList(
                    data = data,
                    leftHandedMode = leftHandedMode,
                    onClaimQuest = onClaimQuest
                )
                2 -> PrestigeAndMasteriesList(
                    data = data,
                    leftHandedMode = leftHandedMode,
                    onRequestPrestige = { showPrestigeConfirm = true },
                    onUpgradeMasteryNode = onUpgradeMasteryNode,
                    onRequestRespec = { showRespecConfirm = true }
                )
                3 -> CollectionList(
                    data = data,
                    leftHandedMode = leftHandedMode,
                    onClaimAchievement = onClaimAchievement,
                    onClaimAllAchievements = onClaimAllAchievements
                )
                else -> LeaderboardList(
                    data = data,
                    currentUserId = currentUserId,
                    onRequestLinkGoogle = onRequestLinkGoogle
                )
            }
        }

        ascensionReward?.let { (gained, totalAfter) ->
            AscensionCinematicOverlay(
                shardsGained = gained,
                totalShardsAfter = totalAfter,
                reduceEffects = reduceEffects,
                reduceFlashes = reduceFlashes,
                onDismiss = { ascensionReward = null }
            )
        }
    }
}

@Composable
private fun PrestigeAndMasteriesList(
    data: RpgDashboardData,
    leftHandedMode: Boolean,
    onRequestPrestige: () -> Unit,
    onUpgradeMasteryNode: (String) -> Unit,
    onRequestRespec: () -> Unit
) {
    val profile = data.profile
    val canPrestige = data.stats.prestigeShardsEarned > 0.0
    val heldShards = profile.astralShards
    val investedShards = MasteryCatalog.investedShards(profile.talents)
    val effectiveShards = MasteryCatalog.effectiveShards(profile)
    val activeCapstoneId = MasteryCatalog.activeCapstoneId(profile.talents)
    val activeCapstoneNode = activeCapstoneId?.let { MasteryCatalog.nodeById(it) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (profile.blessingRanks.isNotEmpty()) {
            item {
                ActiveBlessingsSummaryPanel(
                    ranks = profile.blessingRanks,
                    modifier = Modifier.widthIn(max = 840.dp)
                )
            }
        }
        // Ascension Card + Ascension Advisor
        item {
            GothicPanel(
                accentColor = AmethystEpic,
                cornerRadius = 20.dp,
                borderWidth = 1.5.dp,
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val activeHeroClass = HeroClass.fromRaw(profile.heroClass)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(
                                topStart = 18.dp,
                                topEnd = 18.dp,
                                bottomStart = 10.dp,
                                bottomEnd = 10.dp
                            ),
                            color = ObsidianVoid,
                            border = BorderStroke(1.5.dp, AmethystEpic),
                            modifier = Modifier.size(52.dp)
                        ) {
                            Image(
                                painter = painterResource(id = GothicArtwork.heroDrawable(activeHeroClass)),
                                contentDescription = stringResource(activeHeroClass.nameRes),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = GothicIcons.AstralShard,
                                contentDescription = null,
                                tint = AmethystEpic,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = stringResource(R.string.prestige_card_title, profile.prestigeCount),
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary
                            )
                        }
                    }
                    Text(
                        text = stringResource(
                            R.string.prestige_card_bonus,
                            RpgGameCatalog.formatCompactNumber(effectiveShards * 35.0),
                            RpgGameCatalog.formatCompactNumber(effectiveShards)
                        ),
                        style = MaterialTheme.typography.bodyLarge,
                        color = BrightGold
                    )
                    if (data.activeWeeklyEvent.type == WeeklyEventType.ASTRAL_RIFT) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = AmethystEpic.copy(alpha = 0.20f),
                            border = BorderStroke(1.dp, AmethystEpic),
                            modifier = Modifier.testTag("prestige_event_bonus_badge")
                        ) {
                            Text(
                                text = stringResource(R.string.prestige_event_bonus_badge),
                                style = MaterialTheme.typography.labelMedium,
                                color = AmethystEpic,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Text(
                        text = if (canPrestige) {
                            stringResource(
                                R.string.prestige_card_ready,
                                RpgGameCatalog.formatCompactNumber(data.stats.prestigeShardsEarned)
                            )
                        } else {
                            stringResource(R.string.prestige_card_locked, profile.stage)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )

                    // Ascension Advisor card
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ObsidianElevated,
                        border = BorderStroke(1.dp, ObsidianBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ascension_advisor_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.prestige_advisor_title),
                                style = MaterialTheme.typography.labelLarge,
                                color = ArcaneCyan
                            )
                            val advisorAdvice = when {
                                profile.stage < 15L -> stringResource(R.string.prestige_advisor_push15)
                                effectiveShards <= 0.0 -> stringResource(
                                    R.string.prestige_advisor_first_good,
                                    RpgGameCatalog.formatCompactNumber(data.stats.prestigeShardsEarned)
                                )
                                data.stats.prestigeShardsEarned >= effectiveShards * 0.25 -> stringResource(
                                    R.string.prestige_advisor_sweet_spot,
                                    RpgGameCatalog.formatCompactNumber((data.stats.prestigeShardsEarned / effectiveShards) * 100.0)
                                )
                                else -> stringResource(
                                    R.string.prestige_advisor_wait_more,
                                    RpgGameCatalog.formatCompactNumber(effectiveShards * 0.25)
                                )
                            }
                            val postResetPower = RpgGameCatalog.previewPostPrestigeStats(
                                profile = profile,
                                equipment = data.equipment,
                                shardsGained = data.stats.prestigeShardsEarned,
                                weeklyEvent = data.activeWeeklyEvent.type
                            ).totalPower
                            Text(
                                text = advisorAdvice,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (canPrestige && (effectiveShards <= 0.0 || data.stats.prestigeShardsEarned >= effectiveShards * 0.25)) EmeraldReady else TextSecondary
                            )
                            Text(
                                text = stringResource(
                                    R.string.prestige_post_reset_power_fmt,
                                    RpgGameCatalog.formatCompactNumber(postResetPower)
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = BrightGold
                            )
                            Text(
                                text = "${stringResource(R.string.prestige_reset_keeps_line)} • ${stringResource(R.string.prestige_reset_clears_line)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }

                    GothicButton(
                        onClick = onRequestPrestige,
                        enabled = canPrestige,
                        containerColor = AmethystEpic,
                        contentColor = TextPrimary,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("prestige_button")
                    ) {
                        Icon(
                            imageVector = GothicIcons.AstralShard,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = if (canPrestige) {
                                stringResource(
                                    R.string.prestige_btn_ready,
                                    RpgGameCatalog.formatCompactNumber(data.stats.prestigeShardsEarned)
                                )
                            } else {
                                stringResource(R.string.prestige_btn_locked)
                            },
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }
        }

        // Mastery Tree Summary & 100% Respec Header
        item {
            GothicPanel(
                accentColor = ArcaneCyan,
                cornerRadius = 18.dp,
                borderWidth = 1.4.dp,
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxWidth()
                    .testTag("mastery_summary_card")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = GothicIcons.AstralShard,
                                contentDescription = null,
                                tint = ArcaneCyan,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = stringResource(R.string.masteries_tree_title),
                                style = MaterialTheme.typography.titleLarge,
                                color = ArcaneCyan
                            )
                        }
                        OutlinedButton(
                            onClick = onRequestRespec,
                            enabled = investedShards > 0.0,
                            border = BorderStroke(
                                1.dp,
                                if (investedShards > 0.0) BurnishedGold else ObsidianBorder
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("respec_masteries_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = null,
                                tint = if (investedShards > 0.0) BurnishedGold else TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.size(4.dp))
                            Text(
                                text = stringResource(R.string.mastery_respec_btn),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (investedShards > 0.0) BurnishedGold else TextSecondary
                            )
                        }
                    }

                    Text(
                        text = stringResource(
                            R.string.mastery_shards_pool_fmt,
                            RpgGameCatalog.formatCompactNumber(heldShards),
                            RpgGameCatalog.formatCompactNumber(investedShards),
                            RpgGameCatalog.formatCompactNumber(effectiveShards)
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = BrightGold
                    )
                    Text(
                        text = stringResource(R.string.mastery_option_a_rule),
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldReady
                    )
                    if (activeCapstoneNode != null) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(activeCapstoneNode.branch.accentHex).copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, Color(activeCapstoneNode.branch.accentHex))
                        ) {
                            Text(
                                text = stringResource(
                                    R.string.mastery_active_capstone_fmt,
                                    stringResource(activeCapstoneNode.nameRes)
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(activeCapstoneNode.branch.accentHex),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        // 3 Mastery Branches
        MasteryBranch.entries.forEach { branch ->
            val branchAccent = Color(branch.accentHex)
            val branchNodes = MasteryCatalog.nodesForBranch(branch)

            item(key = "branch_header_${branch.name}") {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = branchAccent.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, branchAccent.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .widthIn(max = 840.dp)
                        .fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                        Text(
                            text = stringResource(branch.titleRes),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = branchAccent
                        )
                        Text(
                            text = stringResource(branch.subtitleRes),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            items(branchNodes, key = { it.id }) { node ->
                val preview = MasteryCatalog.previewUpgrade(
                    profile = profile,
                    equipment = data.equipment,
                    nodeId = node.id,
                    weeklyEvent = data.activeWeeklyEvent.type
                )
                MasteryNodeCard(
                    node = node,
                    branchAccent = branchAccent,
                    preview = preview,
                    leftHandedMode = leftHandedMode,
                    onUpgrade = { onUpgradeMasteryNode(node.id) }
                )
            }
        }
    }
}

@Composable
private fun MasteryNodeCard(
    node: MasteryNodeDef,
    branchAccent: Color,
    preview: com.aistudio.aethelgard.kxrqzp.data.model.MasteryUpgradePreview?,
    leftHandedMode: Boolean,
    onUpgrade: () -> Unit
) {
    val rank = preview?.currentRank ?: 0L
    val isMax = preview?.isMaxRank == true
    val isLockedPrereq = preview?.isLockedByPrereq == true
    val isLockedExclusion = preview?.isLockedByCapstoneExclusion == true
    val canUpgrade = preview?.canUpgrade == true
    val cost = preview?.shardCost ?: 0.0
    val netDelta = preview?.netPowerDelta ?: 0.0

    val prereqName = node.prereqNodeId?.let { id ->
        MasteryCatalog.nodeById(id)?.let { stringResource(it.nameRes) }
    }
    val tierBadgeLabel = when {
        node.isCapstone -> stringResource(R.string.mastery_tier_capstone)
        node.tier == 2 -> stringResource(R.string.mastery_tier_specialization)
        else -> stringResource(R.string.mastery_tier_foundation)
    }

    GothicPanel(
        accentColor = when {
            isMax -> EmeraldReady
            canUpgrade -> branchAccent
            isLockedPrereq || isLockedExclusion -> ObsidianBorder
            else -> branchAccent.copy(alpha = 0.55f)
        },
        showFiligree = node.isCapstone || canUpgrade,
        cornerRadius = 16.dp,
        borderWidth = if (node.isCapstone || canUpgrade) 1.4.dp else 1.dp,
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
            val upgradeBtn: @Composable () -> Unit = {
                GothicButton(
                    onClick = onUpgrade,
                    enabled = canUpgrade,
                    containerColor = if (isMax) EmeraldReady else branchAccent,
                    contentColor = ObsidianVoid,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("upgrade_mastery_${node.id}")
                ) {
                    when {
                        isMax -> Text(stringResource(R.string.common_max), style = MaterialTheme.typography.labelMedium)
                        isLockedPrereq || isLockedExclusion -> Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = stringResource(R.string.heroes_locked),
                            modifier = Modifier.size(16.dp)
                        )
                        else -> {
                            Icon(
                                imageVector = GothicIcons.AstralShard,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.size(4.dp))
                            Text(
                                text = RpgGameCatalog.formatCompactNumber(cost),
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }

            if (leftHandedMode) upgradeBtn()

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = branchAccent.copy(alpha = 0.16f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            if (node.isCapstone) {
                                Icon(
                                    imageVector = Icons.Filled.Stars,
                                    contentDescription = null,
                                    tint = branchAccent,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                            Text(
                                text = tierBadgeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = branchAccent
                            )
                        }
                    }
                    Text(
                        text = "Lv.$rank/${node.maxRank}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isMax) EmeraldReady else BrightGold
                    )
                }

                Text(
                    text = stringResource(node.nameRes),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(node.descRes),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                val currentArg = node.currentEffectArg(rank)
                val effectLine = if (isMax) {
                    stringResource(R.string.mastery_effect_max_fmt, currentArg)
                } else {
                    stringResource(
                        R.string.mastery_effect_preview_fmt,
                        currentArg,
                        node.nextEffectArg(rank)
                    )
                }
                Text(
                    text = effectLine,
                    style = MaterialTheme.typography.labelMedium,
                    color = ArcaneCyan
                )

                if (isLockedPrereq && prereqName != null) {
                    Text(
                        text = stringResource(R.string.mastery_locked_prereq_fmt, prereqName, node.prereqMinRank),
                        style = MaterialTheme.typography.labelSmall,
                        color = BurnishedGold
                    )
                } else if (isLockedExclusion) {
                    Text(
                        text = stringResource(R.string.mastery_locked_capstone_exclusion),
                        style = MaterialTheme.typography.labelSmall,
                        color = BurnishedGold
                    )
                } else if (!isMax && netDelta > 0.0) {
                    Text(
                        text = stringResource(
                            R.string.preview_power_delta_pos,
                            RpgGameCatalog.formatCompactNumber(netDelta)
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldReady
                    )
                }
            }

            if (!leftHandedMode) upgradeBtn()
        }
    }
}

@Composable
private fun QuestsList(
    data: RpgDashboardData,
    leftHandedMode: Boolean,
    onClaimQuest: (QuestDef) -> Unit
) {
    val profile = data.profile

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        items(RpgGameCatalog.quests, key = { it.id }) { quest ->
            val current = quest.progressExtractor(profile).coerceAtMost(quest.target)
            val isClaimed = quest.id in profile.claimedQuestIds
            val isReady = !isClaimed && current >= quest.target
            val progressFraction = (current.toFloat() / quest.target.toFloat()).coerceIn(0f, 1f)

            GothicPanel(
                accentColor = when {
                    isReady -> EmeraldReady
                    isClaimed -> AntiqueBrass.copy(alpha = 0.45f)
                    else -> AntiqueBrass.copy(alpha = 0.65f)
                },
                showFiligree = isReady,
                cornerRadius = 16.dp,
                borderWidth = if (isReady) 1.5.dp else 1.dp,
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
                            onClick = { onClaimQuest(quest) },
                            enabled = isReady,
                            containerColor = EmeraldReady,
                            contentColor = ObsidianVoid,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("claim_quest_${quest.id}")
                        ) {
                            if (isClaimed) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = stringResource(R.string.cd_claimed),
                                    tint = EmeraldReady,
                                    modifier = Modifier.size(18.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = GothicIcons.AstralGem,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.size(4.dp))
                                Text("+${quest.gemReward}", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                    if (leftHandedMode) claimBtn()
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val questTitle = if (quest.titleRes != 0) stringResource(quest.titleRes) else quest.title
                        val questDesc = if (quest.descRes != 0) stringResource(quest.descRes) else quest.description
                        Text(
                            text = questTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = questDesc,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        GothicProgressBar(
                            progress = progressFraction,
                            color = if (isClaimed || isReady) EmeraldReady else BurnishedGold,
                            height = 8.dp
                        )
                        Text(
                            text = "${RpgGameCatalog.formatCompactNumber(current)} / ${RpgGameCatalog.formatCompactNumber(quest.target)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (!leftHandedMode) claimBtn()
                }
            }
        }
    }
}

@Composable
private fun LeaderboardList(
    data: RpgDashboardData,
    currentUserId: String,
    onRequestLinkGoogle: () -> Unit
) {
    var showPvpRanking by remember { mutableStateOf(false) }
    val sortedEntries = remember(data.leaderboard, showPvpRanking) {
        if (showPvpRanking) {
            data.leaderboard.sortedWith(
                compareByDescending<com.aistudio.aethelgard.kxrqzp.data.model.LeaderboardEntry> { it.arenaPoints }
                    .thenByDescending { it.pvpWins }
                    .thenByDescending { it.maxStage }
            )
        } else {
            data.leaderboard
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Row(
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = !showPvpRanking,
                    onClick = { showPvpRanking = false },
                    label = {
                        Text(
                            text = stringResource(R.string.leaderboard_stage_tab),
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = !showPvpRanking,
                        borderColor = ObsidianBorder,
                        selectedBorderColor = BrightGold
                    ),
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = ObsidianCard,
                        labelColor = TextSecondary,
                        selectedContainerColor = BurnishedGold,
                        selectedLabelColor = ObsidianVoid
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("leaderboard_mode_stage")
                )
                FilterChip(
                    selected = showPvpRanking,
                    onClick = { showPvpRanking = true },
                    label = {
                        Text(
                            text = stringResource(R.string.leaderboard_pvp_tab),
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = showPvpRanking,
                        borderColor = ObsidianBorder,
                        selectedBorderColor = ArcaneCyan
                    ),
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = ObsidianCard,
                        labelColor = TextSecondary,
                        selectedContainerColor = ArcaneCyan,
                        selectedLabelColor = ObsidianVoid
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("leaderboard_mode_pvp")
                )
            }
        }

        if (data.isGuest) {
            item {
                GothicPanel(
                    accentColor = ArcaneCyan,
                    borderWidth = 1.5.dp,
                    modifier = Modifier
                        .widthIn(max = 840.dp)
                        .fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = GothicIcons.CrownHall,
                            contentDescription = null,
                            tint = BrightGold,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = stringResource(R.string.leaderboard_guest_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = BrightGold
                        )
                        Text(
                            text = stringResource(R.string.leaderboard_guest_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        GothicButton(
                            onClick = onRequestLinkGoogle,
                            containerColor = BurnishedGold,
                            contentColor = ObsidianVoid,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("leaderboard_link_google_button")
                        ) {
                            Text(stringResource(R.string.settings_link_google), style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        } else if (sortedEntries.isEmpty()) {
            item {
                GothicPanel(
                    accentColor = if (showPvpRanking) ArcaneCyan else AntiqueBrass,
                    modifier = Modifier
                        .widthIn(max = 840.dp)
                        .fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (showPvpRanking) GothicIcons.ShieldGlyph else GothicIcons.CrownHall,
                            contentDescription = null,
                            tint = if (showPvpRanking) ArcaneCyan else BurnishedGold,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = stringResource(
                                if (showPvpRanking) R.string.leaderboard_empty_pvp else R.string.leaderboard_empty_stage
                            ),
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextSecondary
                        )
                    }
                }
            }
        } else {
            itemsIndexed(sortedEntries, key = { _, e -> "${if (showPvpRanking) "pvp" else "stage"}_${e.userId}" }) { index, entry ->
                val isSelf = entry.userId == currentUserId
                val rankColor = when (index) {
                    0 -> BrightGold
                    1 -> MedalSilver
                    2 -> MedalBronze
                    else -> TextSecondary
                }
                val heroClass = HeroClass.fromRaw(entry.heroClass)
                val className = stringResource(heroClass.nameRes)
                val league = PvpLeague.fromPoints(entry.arenaPoints)
                val leagueName = stringResource(league.nameRes)
                val leagueColor = Color(league.colorHex)

                GothicPanel(
                    accentColor = when {
                        isSelf -> BurnishedGold
                        index < 3 -> rankColor
                        showPvpRanking -> leagueColor.copy(alpha = 0.7f)
                        else -> AntiqueBrass.copy(alpha = 0.5f)
                    },
                    backgroundColor = if (isSelf) ObsidianElevated else ObsidianCard,
                    showFiligree = isSelf || index < 3,
                    borderWidth = if (isSelf || index == 0) 1.5.dp else 1.dp,
                    cornerRadius = 16.dp,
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
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = rankColor.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, rankColor.copy(alpha = 0.55f)),
                            modifier = Modifier.size(38.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "#${index + 1}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = rankColor
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(
                                topStart = 14.dp,
                                topEnd = 14.dp,
                                bottomStart = 8.dp,
                                bottomEnd = 8.dp
                            ),
                            color = ObsidianVoid,
                            border = BorderStroke(
                                1.5.dp,
                                if (index < 3) rankColor else GothicArtwork.heroAccentColor(heroClass)
                            ),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Image(
                                painter = painterResource(id = GothicArtwork.heroDrawable(heroClass)),
                                contentDescription = "${entry.heroName} — $className",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isSelf) stringResource(R.string.leaderboard_you_suffix, entry.heroName) else entry.heroName,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isSelf) BrightGold else TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (showPvpRanking) {
                                    stringResource(R.string.leaderboard_pvp_record, className, entry.pvpWins, entry.pvpLosses)
                                } else {
                                    stringResource(R.string.leaderboard_ascensions_line, className, entry.prestigeCount)
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            if (showPvpRanking) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = leagueColor.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, leagueColor.copy(alpha = 0.6f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = GothicIcons.ShieldGlyph,
                                            contentDescription = leagueName,
                                            tint = leagueColor,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Text(
                                            text = leagueName,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = leagueColor
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = stringResource(R.string.leaderboard_pts_fmt, entry.arenaPoints),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = BrightGold
                                )
                            } else {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = GothicIcons.CrownHall,
                                        contentDescription = null,
                                        tint = BurnishedGold,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Stage ${entry.maxStage}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = BurnishedGold
                                    )
                                }
                                Text(
                                    text = stringResource(
                                        R.string.leaderboard_power_fmt,
                                        RpgGameCatalog.formatCompactNumber(entry.totalPower)
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ArcaneCyan
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
