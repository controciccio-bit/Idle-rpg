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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aistudio.aethelgard.kxrqzp.data.model.GeneratedMission
import com.aistudio.aethelgard.kxrqzp.data.model.HeroClass
import com.aistudio.aethelgard.kxrqzp.data.model.PvpLeague
import com.aistudio.aethelgard.kxrqzp.data.model.QuestDef
import com.aistudio.aethelgard.kxrqzp.data.model.RpgGameCatalog
import com.aistudio.aethelgard.kxrqzp.data.model.StreakMilestone
import com.aistudio.aethelgard.kxrqzp.data.model.TalentDef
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
    openMissionsSignal: Long = 0L,
    onPerformPrestige: () -> Unit,
    onUpgradeTalent: (TalentDef) -> Unit,
    onClaimQuest: (QuestDef) -> Unit,
    onClaimGeneratedMission: (GeneratedMission) -> Unit,
    onClaimDailyAllClear: () -> Unit,
    onClaimStreakMilestone: (StreakMilestone) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSubTab by remember { mutableIntStateOf(0) }
    var showPrestigeConfirm by remember { mutableStateOf(false) }
    var ascensionReward by remember { mutableStateOf<Pair<Double, Double>?>(null) }
    val profile = data.profile

    LaunchedEffect(openMissionsSignal) {
        if (openMissionsSignal > 0L) {
            selectedSubTab = 0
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
                    Text("Conferma Rinascita Astrale", color = BrightGold)
                }
            },
            text = {
                Text(
                    "Riporterai Stage, Oro e Compagni allo Stage 1, ma guadagnerai ${RpgGameCatalog.formatCompactNumber(data.stats.prestigeShardsEarned)} Frammenti Astrali permanenti (+${RpgGameCatalog.formatCompactNumber(data.stats.prestigeShardsEarned * 35.0)}% DPS/Tocco). Equipaggiamento, Gemme e Talenti restano intatti!",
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
                    Text("Ascendi Ora", style = MaterialTheme.typography.labelLarge)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPrestigeConfirm = false }) {
                    Text("Annulla", color = TextSecondary)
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
                listOf("Missioni", "Imprese", "Ascensione", "Classifica").forEachIndexed { index, label ->
                    val showReadyDot = index == 0 && data.claimableMissionCount > 0
                    FilterChip(
                        selected = selectedSubTab == index,
                        onClick = { selectedSubTab = index },
                        label = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = label,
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
                            .height(48.dp)
                            .testTag("realm_subtab_$index")
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            when (selectedSubTab) {
                0 -> DailyWeeklyMissionsList(
                    data = data,
                    onClaimMission = onClaimGeneratedMission,
                    onClaimDailyAllClear = onClaimDailyAllClear,
                    onClaimStreakMilestone = onClaimStreakMilestone
                )
                1 -> QuestsList(
                    data = data,
                    onClaimQuest = onClaimQuest
                )
                2 -> PrestigeAndTalentsList(
                    data = data,
                    onRequestPrestige = { showPrestigeConfirm = true },
                    onUpgradeTalent = onUpgradeTalent
                )
                else -> LeaderboardList(
                    data = data,
                    currentUserId = currentUserId
                )
            }
        }

        ascensionReward?.let { (gained, totalAfter) ->
            AscensionCinematicOverlay(
                shardsGained = gained,
                totalShardsAfter = totalAfter,
                reduceEffects = reduceEffects,
                onDismiss = { ascensionReward = null }
            )
        }
    }
}

@Composable
private fun PrestigeAndTalentsList(
    data: RpgDashboardData,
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
                                contentDescription = activeHeroClass.displayName,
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
                                text = "Rinascita Astrale (Ascensioni: ${profile.prestigeCount})",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary
                            )
                        }
                    }
                    Text(
                        text = "Bonus attivo attuale: +${RpgGameCatalog.formatCompactNumber(profile.astralShards * 35.0)}% a tutto il Danno (${RpgGameCatalog.formatCompactNumber(profile.astralShards)} Frammenti Astrali)",
                        style = MaterialTheme.typography.bodyLarge,
                        color = BrightGold
                    )
                    Text(
                        text = if (canPrestige) {
                            "Pronto! Ascendendo ora otterrai +${RpgGameCatalog.formatCompactNumber(data.stats.prestigeShardsEarned)} Frammenti Astrali."
                        } else {
                            "Raggiungi almeno lo Stage 15 per sbloccare la Rinascita Astrale (attuale: Stage ${profile.stage})."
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
                            .height(52.dp)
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
                                "Ascendi (+${RpgGameCatalog.formatCompactNumber(data.stats.prestigeShardsEarned)} Frammenti)"
                            } else {
                                "Sbloccato allo Stage 15"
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
                    text = "Talenti Astrali",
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
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "${talent.name} (Lv.$lv/${talent.maxLevel})",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = talent.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Text(
                            text = "Bonus attivo: +${lv * talent.bonusPerLevelPct}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = AmethystEpic
                        )
                    }

                    GothicButton(
                        onClick = { onUpgradeTalent(talent) },
                        enabled = canAfford,
                        containerColor = AmethystEpic,
                        contentColor = TextPrimary,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .height(48.dp)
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
                            text = if (isMax) "MAX" else RpgGameCatalog.formatCompactNumber(cost),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuestsList(
    data: RpgDashboardData,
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
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = quest.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = quest.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        GothicProgressBar(
                            progress = progressFraction,
                            color = if (isClaimed || isReady) EmeraldReady else BurnishedGold,
                            height = 8.dp
                        )
                        Text(
                            text = "${RpgGameCatalog.formatCompactNumber(current)} / ${RpgGameCatalog.formatCompactNumber(quest.target)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }

                    GothicButton(
                        onClick = { onClaimQuest(quest) },
                        enabled = isReady,
                        containerColor = EmeraldReady,
                        contentColor = ObsidianVoid,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("claim_quest_${quest.id}")
                    ) {
                        if (isClaimed) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Riscattata",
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
            }
        }
    }
}

@Composable
private fun LeaderboardList(
    data: RpgDashboardData,
    currentUserId: String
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
                            text = "Hall of Fame (Stage)",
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
                        .height(48.dp)
                        .testTag("leaderboard_mode_stage")
                )
                FilterChip(
                    selected = showPvpRanking,
                    onClick = { showPvpRanking = true },
                    label = {
                        Text(
                            text = "Arena PvP (Leghe)",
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
                        .height(48.dp)
                        .testTag("leaderboard_mode_pvp")
                )
            }
        }

        if (sortedEntries.isEmpty()) {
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
                            text = if (showPvpRanking) {
                                "La classifica dell'Arena si sta popolando..."
                            } else {
                                "La Hall of Fame si sta popolando..."
                            },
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
                val league = PvpLeague.fromPoints(entry.arenaPoints)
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
                                contentDescription = "${entry.heroName} — ${heroClass.displayName}",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isSelf) "${entry.heroName} (Tu)" else entry.heroName,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isSelf) BrightGold else TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (showPvpRanking) {
                                    "${heroClass.displayName} • ${entry.pvpWins}V / ${entry.pvpLosses}S"
                                } else {
                                    "${heroClass.displayName} • Ascensioni: ${entry.prestigeCount}"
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
                                            contentDescription = league.displayName,
                                            tint = leagueColor,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Text(
                                            text = league.displayName,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = leagueColor
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${entry.arenaPoints} pt",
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
                                    text = "Potenza ${RpgGameCatalog.formatCompactNumber(entry.totalPower)}",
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
