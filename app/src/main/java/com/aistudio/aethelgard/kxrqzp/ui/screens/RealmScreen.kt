package com.aistudio.aethelgard.kxrqzp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.aistudio.aethelgard.kxrqzp.data.model.HeroClass
import com.aistudio.aethelgard.kxrqzp.data.model.QuestDef
import com.aistudio.aethelgard.kxrqzp.data.model.RpgGameCatalog
import com.aistudio.aethelgard.kxrqzp.data.model.TalentDef
import com.aistudio.aethelgard.kxrqzp.ui.theme.AmethystEpic
import com.aistudio.aethelgard.kxrqzp.ui.theme.ArcaneCyan
import com.aistudio.aethelgard.kxrqzp.ui.theme.BrightGold
import com.aistudio.aethelgard.kxrqzp.ui.theme.BurnishedGold
import com.aistudio.aethelgard.kxrqzp.ui.theme.EmeraldReady
import com.aistudio.aethelgard.kxrqzp.ui.theme.GothicArtwork
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianBorder
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianCard
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianElevated
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianSurface
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianVoid
import com.aistudio.aethelgard.kxrqzp.ui.theme.TextPrimary
import com.aistudio.aethelgard.kxrqzp.ui.theme.TextSecondary
import com.aistudio.aethelgard.kxrqzp.ui.viewmodel.RpgDashboardData

@Composable
fun RealmScreen(
    data: RpgDashboardData,
    currentUserId: String,
    onPerformPrestige: () -> Unit,
    onUpgradeTalent: (TalentDef) -> Unit,
    onClaimQuest: (QuestDef) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSubTab by remember { mutableIntStateOf(0) }
    var showPrestigeConfirm by remember { mutableStateOf(false) }
    val profile = data.profile

    if (showPrestigeConfirm) {
        AlertDialog(
            onDismissRequest = { showPrestigeConfirm = false },
            containerColor = ObsidianCard,
            title = {
                Text("Conferma Rinascita Astrale", color = BrightGold)
            },
            text = {
                Text(
                    "Riporterai Stage, Oro e Compagni allo Stage 1, ma guadagnerai ${RpgGameCatalog.formatCompactNumber(data.stats.prestigeShardsEarned)} Frammenti Astrali permanenti (+${RpgGameCatalog.formatCompactNumber(data.stats.prestigeShardsEarned * 35.0)}% DPS/Tocco). Equipaggiamento, Gemme e Talenti restano intatti!",
                    color = TextPrimary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showPrestigeConfirm = false
                        onPerformPrestige()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AmethystEpic, contentColor = TextPrimary),
                    modifier = Modifier.testTag("confirm_prestige_button")
                ) {
                    Text("Ascendi Ora")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPrestigeConfirm = false }) {
                    Text("Annulla", color = TextSecondary)
                }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Ascensione", "Missioni", "Classifica").forEachIndexed { index, label ->
                FilterChip(
                    selected = selectedSubTab == index,
                    onClick = { selectedSubTab = index },
                    label = { Text(label, style = MaterialTheme.typography.labelLarge) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = BurnishedGold,
                        selectedLabelColor = ObsidianVoid
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("realm_subtab_$index")
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        when (selectedSubTab) {
            0 -> PrestigeAndTalentsList(
                data = data,
                onRequestPrestige = { showPrestigeConfirm = true },
                onUpgradeTalent = onUpgradeTalent
            )
            1 -> QuestsList(
                data = data,
                onClaimQuest = onClaimQuest
            )
            else -> LeaderboardList(
                data = data,
                currentUserId = currentUserId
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
            Card(
                colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                border = BorderStroke(1.5.dp, AmethystEpic.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(20.dp),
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
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = AmethystEpic)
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
                        text = if (canPrestige) "Pronto! Ascendendo ora otterrai +${RpgGameCatalog.formatCompactNumber(data.stats.prestigeShardsEarned)} Frammenti Astrali."
                        else "Raggiungi almeno lo Stage 15 per sbloccare la Rinascita Astrale (attuale: Stage ${profile.stage}).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )

                    Button(
                        onClick = onRequestPrestige,
                        enabled = canPrestige,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AmethystEpic,
                            contentColor = TextPrimary,
                            disabledContainerColor = ObsidianElevated,
                            disabledContentColor = TextSecondary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("prestige_button")
                    ) {
                        Text(
                            text = if (canPrestige) "Ascendi (+${RpgGameCatalog.formatCompactNumber(data.stats.prestigeShardsEarned)} Frammenti)"
                            else "Sbloccato allo Stage 15",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "Talenti Astrali",
                style = MaterialTheme.typography.titleLarge,
                color = ArcaneCyan,
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxWidth()
            )
        }

        items(RpgGameCatalog.talents, key = { it.id }) { talent ->
            val lv = profile.talents[talent.id] ?: 0L
            val cost = RpgGameCatalog.talentCost(talent, lv)
            val isMax = lv >= talent.maxLevel
            val canAfford = !isMax && profile.astralShards >= cost

            Card(
                colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                border = BorderStroke(1.dp, ObsidianBorder),
                shape = RoundedCornerShape(16.dp),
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
                    Column(modifier = Modifier.weight(1f)) {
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

                    Button(
                        onClick = { onUpgradeTalent(talent) },
                        enabled = canAfford,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AmethystEpic,
                            contentColor = TextPrimary,
                            disabledContainerColor = ObsidianElevated,
                            disabledContentColor = TextSecondary
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("upgrade_talent_${talent.id}")
                    ) {
                        Text(
                            text = if (isMax) "MAX" else "${RpgGameCatalog.formatCompactNumber(cost)} Fram.",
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

            Card(
                colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                border = BorderStroke(1.dp, if (isReady) EmeraldReady else ObsidianBorder),
                shape = RoundedCornerShape(16.dp),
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
                        LinearProgressIndicator(
                            progress = { progressFraction },
                            color = if (isClaimed || isReady) EmeraldReady else BurnishedGold,
                            trackColor = ObsidianSurface,
                            strokeCap = StrokeCap.Round,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50))
                        )
                        Text(
                            text = "${RpgGameCatalog.formatCompactNumber(current)} / ${RpgGameCatalog.formatCompactNumber(quest.target)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }

                    Button(
                        onClick = { onClaimQuest(quest) },
                        enabled = isReady,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldReady,
                            contentColor = ObsidianVoid,
                            disabledContainerColor = ObsidianElevated,
                            disabledContentColor = TextSecondary
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("claim_quest_${quest.id}")
                    ) {
                        if (isClaimed) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = "Riscattata", tint = EmeraldReady, modifier = Modifier.size(18.dp))
                        } else {
                            Text("+${quest.gemReward} Gemme", style = MaterialTheme.typography.labelMedium)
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
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (data.leaderboard.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                    border = BorderStroke(1.dp, ObsidianBorder),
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
                        Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = BurnishedGold, modifier = Modifier.size(36.dp))
                        Text(
                            text = "La Hall of Fame si sta popolando...",
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextSecondary
                        )
                    }
                }
            }
        } else {
            itemsIndexed(data.leaderboard, key = { _, e -> e.userId }) { index, entry ->
                val isSelf = entry.userId == currentUserId
                val rankColor = when (index) {
                    0 -> BrightGold
                    1 -> Color(0xFFE2E8F0)
                    2 -> Color(0xFFD97706)
                    else -> TextSecondary
                }
                val heroClass = HeroClass.fromRaw(entry.heroClass)

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelf) ObsidianElevated else ObsidianCard
                    ),
                    border = BorderStroke(
                        width = if (isSelf) 1.5.dp else 1.dp,
                        color = if (isSelf) BurnishedGold else ObsidianBorder
                    ),
                    shape = RoundedCornerShape(16.dp),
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
                                color = if (isSelf) BrightGold else TextPrimary
                            )
                            Text(
                                text = "${heroClass.displayName} • Ascensioni: ${entry.prestigeCount}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Filled.Star, contentDescription = null, tint = BurnishedGold, modifier = Modifier.size(14.dp))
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
