package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import com.example.data.model.CompanionDef
import com.example.data.model.RpgGameCatalog
import com.example.ui.theme.ArcaneCyan
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.CrimsonBoss
import com.example.ui.theme.EmeraldReady
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.RpgDashboardData
import kotlin.math.roundToLong

@Composable
fun HeroesScreen(
    data: RpgDashboardData,
    onUpgradeTap: () -> Unit,
    onUpgradeCrit: () -> Unit,
    onUpgradeGold: () -> Unit,
    onUpgradeCompanion: (CompanionDef, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var buyMultiplier by remember { mutableIntStateOf(1) }
    val profile = data.profile

    val tapCost = RpgGameCatalog.tapUpgradeCost(profile.tapDamageLevel)
    val critCost = RpgGameCatalog.critUpgradeCost(profile.critChanceLevel)
    val goldCost = RpgGameCatalog.goldUpgradeCost(profile.goldBonusLevel)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Maestrie dell'Eroe",
                    style = MaterialTheme.typography.titleLarge,
                    color = BurnishedGold
                )

                MasteryUpgradeRow(
                    title = "Lama Solare",
                    subtitle = "Lv.${profile.tapDamageLevel} • Potenzia il danno da Tocco",
                    icon = Icons.Filled.Bolt,
                    tint = BurnishedGold,
                    cost = tapCost,
                    canAfford = profile.gold >= tapCost,
                    buttonLabel = RpgGameCatalog.formatCompactNumber(tapCost),
                    testTag = "upgrade_tap_button",
                    onClick = onUpgradeTap
                )

                MasteryUpgradeRow(
                    title = "Istinto Letale",
                    subtitle = if (profile.critChanceLevel >= 40L) "Lv.MAX • Probabilità Critica massima"
                    else "Lv.${profile.critChanceLevel}/40 • +1.5% Prob. Critica",
                    icon = Icons.Filled.Whatshot,
                    tint = CrimsonBoss,
                    cost = critCost,
                    canAfford = profile.gold >= critCost && profile.critChanceLevel < 40L,
                    buttonLabel = if (profile.critChanceLevel >= 40L) "MAX" else RpgGameCatalog.formatCompactNumber(critCost),
                    testTag = "upgrade_crit_button",
                    onClick = onUpgradeCrit
                )

                MasteryUpgradeRow(
                    title = "Avidità Aurea",
                    subtitle = "Lv.${profile.goldBonusLevel} • +15% Oro per nemico",
                    icon = Icons.Filled.MonetizationOn,
                    tint = EmeraldReady,
                    cost = goldCost,
                    canAfford = profile.gold >= goldCost,
                    buttonLabel = RpgGameCatalog.formatCompactNumber(goldCost),
                    testTag = "upgrade_gold_button",
                    onClick = onUpgradeGold
                )
            }
        }

        item {
            Row(
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Compagni di Squadra",
                        style = MaterialTheme.typography.titleLarge,
                        color = ArcaneCyan
                    )
                    Text(
                        text = "Traguardi Lv.10, 25, 50, 100 raddoppiano il DPS",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(1, 10).forEach { mult ->
                        FilterChip(
                            selected = buyMultiplier == mult,
                            onClick = { buyMultiplier = mult },
                            label = { Text("x$mult", style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BurnishedGold,
                                selectedLabelColor = ObsidianVoid
                            ),
                            modifier = Modifier.testTag("companion_mult_$mult")
                        )
                    }
                }
            }
        }

        items(RpgGameCatalog.companions, key = { it.id }) { companion ->
            val currentLv = profile.companions[companion.id] ?: 0L
            val cost = RpgGameCatalog.companionMultiUpgradeCost(companion, currentLv, buyMultiplier)
            val currentDps = RpgGameCatalog.companionDps(companion, currentLv).roundToLong()
            val canAfford = profile.gold >= cost

            Card(
                colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                border = BorderStroke(
                    1.dp,
                    if (currentLv > 0L) ArcaneCyan.copy(alpha = 0.45f) else ObsidianBorder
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
                        shape = RoundedCornerShape(12.dp),
                        color = ObsidianElevated,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = companion.name,
                            tint = if (currentLv > 0L) ArcaneCyan else TextSecondary,
                            modifier = Modifier.padding(10.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = companion.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = ArcaneCyan.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = if (currentLv == 0L) "Bloccato" else "Lv.$currentLv",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ArcaneCyan,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "${companion.role} • ${RpgGameCatalog.formatCompactNumber(currentDps)} DPS",
                            style = MaterialTheme.typography.bodyMedium,
                            color = BurnishedGold
                        )
                        Text(
                            text = companion.lore,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }

                    Button(
                        onClick = { onUpgradeCompanion(companion, buyMultiplier) },
                        enabled = canAfford,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BurnishedGold,
                            contentColor = ObsidianVoid,
                            disabledContainerColor = ObsidianElevated,
                            disabledContentColor = TextSecondary
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("upgrade_companion_${companion.id}")
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (currentLv == 0L && buyMultiplier == 1) "Recluta" else "+$buyMultiplier Lv",
                                style = MaterialTheme.typography.labelSmall
                            )
                            Text(
                                text = "${RpgGameCatalog.formatCompactNumber(cost)} Oro",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MasteryUpgradeRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color,
    cost: Long,
    canAfford: Boolean,
    buttonLabel: String,
    testTag: String,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = ObsidianCard),
        border = BorderStroke(1.dp, ObsidianBorder),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = tint.copy(alpha = 0.16f),
                modifier = Modifier.size(44.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = tint,
                    modifier = Modifier.padding(10.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
            Button(
                onClick = onClick,
                enabled = canAfford,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = tint,
                    contentColor = ObsidianVoid,
                    disabledContainerColor = ObsidianElevated,
                    disabledContentColor = TextSecondary
                ),
                modifier = Modifier
                    .height(48.dp)
                    .testTag(testTag)
            ) {
                Text(
                    text = if (buttonLabel == "MAX") "MAX" else "$buttonLabel Oro",
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}
