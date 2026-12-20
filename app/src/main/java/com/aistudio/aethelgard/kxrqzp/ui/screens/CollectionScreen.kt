package com.aistudio.aethelgard.kxrqzp.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aistudio.aethelgard.kxrqzp.R
import com.aistudio.aethelgard.kxrqzp.data.model.AchievementCatalog
import com.aistudio.aethelgard.kxrqzp.data.model.AchievementCategory
import com.aistudio.aethelgard.kxrqzp.data.model.AchievementDef
import com.aistudio.aethelgard.kxrqzp.data.model.RpgGameCatalog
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
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianCard
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianVoid
import com.aistudio.aethelgard.kxrqzp.ui.theme.TextSecondary
import com.aistudio.aethelgard.kxrqzp.ui.viewmodel.RpgDashboardData

@Composable
fun CollectionList(
    data: RpgDashboardData,
    leftHandedMode: Boolean,
    onClaimAchievement: (AchievementDef) -> Unit,
    onClaimAllAchievements: () -> Unit = {}
) {
    val profile = data.profile
    var selectedCategory by remember { mutableStateOf<AchievementCategory?>(null) }

    val totalCount = AchievementCatalog.achievements.size
    val unlockedCount = profile.claimedAchievementIds.count { id ->
        AchievementCatalog.achievements.any { it.id == id }
    }
    val readyCount = data.claimableAchievementCount

    val filtered = remember(selectedCategory, profile) {
        val base = if (selectedCategory == null) {
            AchievementCatalog.achievements
        } else {
            AchievementCatalog.achievements.filter { it.category == selectedCategory }
        }
        base.sortedWith(
            compareByDescending<AchievementDef> { AchievementCatalog.isReady(profile, it) }
                .thenBy { it.id in profile.claimedAchievementIds }
                .thenBy { it.category.ordinal }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            GothicPanel(
                accentColor = if (readyCount > 0) EmeraldReady else BrightGold,
                showFiligree = true,
                cornerRadius = 18.dp,
                borderWidth = 1.4.dp,
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxWidth()
                    .testTag("collection_summary_card")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.EmojiEvents,
                                contentDescription = null,
                                tint = BrightGold,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = stringResource(R.string.collection_summary_header),
                                style = MaterialTheme.typography.titleMedium,
                                color = BrightGold
                            )
                        }
                        Text(
                            text = stringResource(R.string.collection_unlocked_fmt, unlockedCount, totalCount),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    GothicProgressBar(
                        progress = if (totalCount > 0) unlockedCount.toFloat() / totalCount.toFloat() else 0f,
                        color = if (readyCount > 0) EmeraldReady else BrightGold,
                        height = 8.dp
                    )
                    if (readyCount > 0) {
                        Text(
                            text = stringResource(R.string.collection_claim_ready_fmt, readyCount),
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldReady
                        )
                        GothicButton(
                            onClick = onClaimAllAchievements,
                            containerColor = EmeraldReady,
                            contentColor = ObsidianVoid,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("claim_all_achievements_button")
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(
                                text = stringResource(R.string.claim_all_button, readyCount),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { selectedCategory = null },
                    label = {
                        Text(
                            text = stringResource(R.string.collection_filter_all),
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1
                        )
                    },
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selectedCategory == null,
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
                        .heightIn(min = 48.dp)
                        .testTag("collection_filter_all")
                )

                AchievementCategory.entries.forEach { category ->
                    val isSelected = selectedCategory == category
                    val hasReadyInCategory = AchievementCatalog.achievements.any {
                        it.category == category && AchievementCatalog.isReady(profile, it)
                    }
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedCategory = category },
                        label = {
                            Text(
                                text = stringResource(category.labelRes),
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = if (hasReadyInCategory) EmeraldReady else ObsidianBorder,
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
                            .testTag("collection_filter_${category.name.lowercase()}")
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { achievement ->
            val isClaimed = achievement.id in profile.claimedAchievementIds
            val rawProgress = achievement.progressExtractor(profile)
            val current = if (isClaimed) achievement.target else rawProgress.coerceIn(0L, achievement.target)
            val isReady = !isClaimed && current >= achievement.target
            val progressFrac = (current.toFloat() / achievement.target.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)

            GothicPanel(
                accentColor = when {
                    isReady -> EmeraldReady
                    isClaimed -> AntiqueBrass.copy(alpha = 0.45f)
                    else -> AntiqueBrass.copy(alpha = 0.70f)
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
                            onClick = { onClaimAchievement(achievement) },
                            enabled = isReady,
                            containerColor = EmeraldReady,
                            contentColor = ObsidianVoid,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("claim_achievement_${achievement.id}")
                        ) {
                            if (isClaimed) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = stringResource(R.string.cd_claimed),
                                    tint = EmeraldReady,
                                    modifier = Modifier.size(18.dp)
                                )
                            } else {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = GothicIcons.AstralGem,
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text("+${achievement.gemReward}", style = MaterialTheme.typography.labelMedium)
                                    }
                                    if (achievement.shardReward > 0.0) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Icon(
                                                imageVector = GothicIcons.AstralShard,
                                                contentDescription = null,
                                                tint = if (isReady) ObsidianVoid else AmethystEpic,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = "+${RpgGameCatalog.formatCompactNumber(achievement.shardReward)}",
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (leftHandedMode) claimBtn()

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = stringResource(achievement.category.labelRes).uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = ArcaneCyan
                        )
                        Text(
                            text = stringResource(achievement.titleRes),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(achievement.descRes),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        GothicProgressBar(
                            progress = progressFrac,
                            color = if (isClaimed || isReady) EmeraldReady else BurnishedGold,
                            height = 7.dp
                        )
                        Text(
                            text = "${RpgGameCatalog.formatCompactNumber(current)} / ${RpgGameCatalog.formatCompactNumber(achievement.target)}",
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
