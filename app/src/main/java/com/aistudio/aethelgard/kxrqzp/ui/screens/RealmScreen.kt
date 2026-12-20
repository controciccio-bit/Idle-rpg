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
import com.aistudio.aethelgard.kxrqzp.R
import com.aistudio.aethelgard.kxrqzp.data.model.AchievementDef
import com.aistudio.aethelgard.kxrqzp.data.model.GeneratedMission
import com.aistudio.aethelgard.kxrqzp.data.model.HeroClass
import com.aistudio.aethelgard.kxrqzp.data.model.PvpLeague
import com.aistudio.aethelgard.kxrqzp.data.model.QuestDef
import com.aistudio.aethelgard.kxrqzp.data.model.RpgGameCatalog
import com.aistudio.aethelgard.kxrqzp.data.model.StreakMilestone
import com.aistudio.aethelgard.kxrqzp.data.model.TalentDef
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
    onUpgradeTalent: (TalentDef) -> Unit,
    onClaimQuest: (QuestDef) -> Unit,
    onClaimGeneratedMission: (GeneratedMission) -> Unit,
    onClaimDailyAllClear: () -> Unit,
    onClaimStreakMilestone: (StreakMilestone) -> Unit,
    onClaimAchievement: (AchievementDef) -> Unit = {},
    onRequestLinkGoogle: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedSubTab by remember { mutableIntStateOf(0) }
    var showPrestigeConfirm by remember { mutableStateOf(false) }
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
                Text(
                    stringResource(
                        R.string.prestige_confirm_body,
                        RpgGameCatalog.formatCompactNumber(data.stats.prestigeShardsEarned),
                        RpgGameCatalog.formatCompactNumber(data.stats.prestigeShardsEarned * 35.0)
                    ),
                    color = TextPrimary
                )
            },
            confirmButton = {
                GothicButton(
                    onClick = {
                        val gained = data.stats.prestigeShardsEarned
                        val totalAfter = profile.astralShards + gained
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
                    onClaimStreakMilestone = onClaimStreakMilestone
                )
                1 -> QuestsList(
                    data = data,
                    leftHandedMode = leftHandedMode,
                    onClaimQuest = onClaimQuest
                )
                2 -> PrestigeAndTalentsList(
                    data = data,
                    leftHandedMode = leftHandedMode,
                    onRequestPrestige = { showPrestigeConfirm = true },
                    onUpgradeTalent = onUpgradeTalent
                )
                3 -> CollectionList(
                    data = data,
                    leftHandedMode = leftHandedMode,
                    onClaimAchievement = onClaimAchievement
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
private fun PrestigeAndTalentsList(
    data: RpgDashboardData,
    leftHandedMode: Boolean,
    onRequestPrestige: () -> Unit,
    onUpgradeTalent: (TalentDef) -> Unit
) {
    val profile = data.profile
    val canPrestige = data.stats.prestigeShardsEarned > 0.0

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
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
                            RpgGameCatalog.formatCompactNumber(profile.astralShards * 35.0),
                            RpgGameCatalog.formatCompactNumber(profile.astralShards)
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

        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxWidth()
            ) {
                Icon(
                    imageVector = GothicIcons.AstralShard,
                    contentDescription = null,
                    tint = ArcaneCyan,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = stringResource(R.string.talents_section_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = ArcaneCyan
                )
            }
        }

        items(RpgGameCatalog.talents, key = { it.id }) { talent ->
            val lv = profile.talents[talent.id] ?: 0L
            val cost = RpgGameCatalog.talentCost(talent, lv)
            val isMax = lv >= talent.maxLevel
            val canAfford = !isMax && profile.astralShards >= cost
            val talentName = if (talent.nameRes != 0) stringResource(talent.nameRes) else talent.name
            val talentDesc = if (talent.descRes != 0) stringResource(talent.descRes) else talent.description

            GothicPanel(
                accentColor = if (canAfford) AmethystEpic else AntiqueBrass.copy(alpha = 0.55f),
                showFiligree = canAfford,
                cornerRadius = 16.dp,
                borderWidth = if (canAfford) 1.3.dp else 1.dp,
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
                            onClick = { onUpgradeTalent(talent) },
                            enabled = canAfford,
                            containerColor = AmethystEpic,
                            contentColor = TextPrimary,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("upgrade_talent_${talent.id}")
                        ) {
                            if (!isMax) {
                                Icon(
                                    imageVector = GothicIcons.AstralShard,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.size(4.dp))
                            }
                            Text(
                                text = if (isMax) stringResource(R.string.common_max) else RpgGameCatalog.formatCompactNumber(cost),
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                    if (leftHandedMode) upgradeBtn()
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "$talentName (Lv.$lv/${talent.maxLevel})",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = talentDesc,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = stringResource(R.string.talent_bonus_active, lv * talent.bonusPerLevelPct),
                            style = MaterialTheme.typography.labelMedium,
                            color = AmethystEpic
                        )
                    }
                    if (!leftHandedMode) upgradeBtn()
                }
            }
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
