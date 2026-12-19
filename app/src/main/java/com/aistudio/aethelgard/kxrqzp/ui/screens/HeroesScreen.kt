package com.aistudio.aethelgard.kxrqzp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.MonetizationOn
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aistudio.aethelgard.kxrqzp.data.model.CompanionDef
import com.aistudio.aethelgard.kxrqzp.data.model.HeroClass
import com.aistudio.aethelgard.kxrqzp.data.model.RpgGameCatalog
import com.aistudio.aethelgard.kxrqzp.ui.theme.ArcaneCyan
import com.aistudio.aethelgard.kxrqzp.ui.theme.BrightGold
import com.aistudio.aethelgard.kxrqzp.ui.theme.BurnishedGold
import com.aistudio.aethelgard.kxrqzp.ui.theme.CrimsonBoss
import com.aistudio.aethelgard.kxrqzp.ui.theme.EmeraldReady
import com.aistudio.aethelgard.kxrqzp.ui.theme.GothicArtwork
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianBorder
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianCard
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianElevated
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianVoid
import com.aistudio.aethelgard.kxrqzp.ui.theme.TextPrimary
import com.aistudio.aethelgard.kxrqzp.ui.theme.TextSecondary
import com.aistudio.aethelgard.kxrqzp.ui.viewmodel.RpgDashboardData
import kotlin.math.roundToInt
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
            HeroShowcaseBanner(
                heroName = profile.heroName,
                heroClass = HeroClass.fromRaw(profile.heroClass),
                tapDamage = data.stats.tapDamage,
                partyDps = data.stats.partyDps,
                critChancePct = data.stats.critChancePct,
                totalPower = data.stats.totalPower,
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxWidth()
            )
        }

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
            val currentDps = RpgGameCatalog.companionDps(companion, currentLv)
            val canAfford = profile.gold >= cost

            val compAccent = GothicArtwork.companionAccentColor(companion.id)
            val isUnlocked = currentLv > 0L
            val lockedColorFilter = remember {
                ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0.15f) })
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                border = BorderStroke(
                    if (isUnlocked) 1.5.dp else 1.dp,
                    if (isUnlocked) compAccent.copy(alpha = 0.65f) else ObsidianBorder
                ),
                shape = RoundedCornerShape(18.dp),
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
                        shape = RoundedCornerShape(
                            topStart = 20.dp,
                            topEnd = 20.dp,
                            bottomStart = 12.dp,
                            bottomEnd = 12.dp
                        ),
                        color = ObsidianElevated,
                        border = BorderStroke(
                            1.5.dp,
                            if (isUnlocked) compAccent else ObsidianBorder
                        ),
                        shadowElevation = if (isUnlocked) 6.dp else 0.dp,
                        modifier = Modifier.size(64.dp)
                    ) {
                        Image(
                            painter = painterResource(id = GothicArtwork.companionDrawable(companion.id)),
                            contentDescription = companion.name,
                            contentScale = ContentScale.Crop,
                            colorFilter = if (isUnlocked) null else lockedColorFilter,
                            modifier = Modifier
                                .fillMaxSize()
                                .alpha(if (isUnlocked) 1f else 0.58f)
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
private fun HeroShowcaseBanner(
    heroName: String,
    heroClass: HeroClass,
    tapDamage: Double,
    partyDps: Double,
    critChancePct: Double,
    totalPower: Double,
    modifier: Modifier = Modifier
) {
    val accent = GothicArtwork.heroAccentColor(heroClass)
    Card(
        colors = CardDefaults.cardColors(containerColor = ObsidianCard),
        border = BorderStroke(
            width = 1.5.dp,
            brush = Brush.horizontalGradient(
                colors = listOf(BrightGold, accent, ObsidianBorder)
            )
        ),
        shape = RoundedCornerShape(22.dp),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            accent.copy(alpha = 0.16f),
                            ObsidianCard,
                            ObsidianCard
                        )
                    )
                )
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = RoundedCornerShape(
                        topStart = 28.dp,
                        topEnd = 28.dp,
                        bottomStart = 14.dp,
                        bottomEnd = 14.dp
                    ),
                    color = ObsidianVoid,
                    border = BorderStroke(2.dp, accent),
                    shadowElevation = 10.dp,
                    modifier = Modifier.size(92.dp)
                ) {
                    Image(
                        painter = painterResource(id = GothicArtwork.heroDrawable(heroClass)),
                        contentDescription = "$heroName — ${heroClass.displayName}",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = heroName,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = BrightGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${heroClass.displayName} • ${heroClass.title}",
                        style = MaterialTheme.typography.labelMedium,
                        color = accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = heroClass.perkDescription,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        HeroStatChip("Tocco", RpgGameCatalog.formatCompactNumber(tapDamage), BurnishedGold)
                        HeroStatChip("DPS", RpgGameCatalog.formatCompactNumber(partyDps), ArcaneCyan)
                        HeroStatChip("Crit", "${critChancePct.roundToInt()}%", CrimsonBoss)
                    }
                    Text(
                        text = "Potenza Totale: ${RpgGameCatalog.formatCompactNumber(totalPower)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldReady
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroStatChip(label: String, value: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.35f))
    ) {
        Text(
            text = "$label $value",
            style = MaterialTheme.typography.labelSmall,
            color = color,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun MasteryUpgradeRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color,
    cost: Double,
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
