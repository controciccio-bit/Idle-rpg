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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aistudio.aethelgard.kxrqzp.R
import com.aistudio.aethelgard.kxrqzp.data.model.CompanionDef
import com.aistudio.aethelgard.kxrqzp.data.model.HeroClass
import com.aistudio.aethelgard.kxrqzp.data.model.RpgGameCatalog
import com.aistudio.aethelgard.kxrqzp.ui.theme.AntiqueBrass
import com.aistudio.aethelgard.kxrqzp.ui.theme.ArcaneCyan
import com.aistudio.aethelgard.kxrqzp.ui.theme.BrightGold
import com.aistudio.aethelgard.kxrqzp.ui.theme.BurnishedGold
import com.aistudio.aethelgard.kxrqzp.ui.theme.CrimsonBoss
import com.aistudio.aethelgard.kxrqzp.ui.theme.EmeraldReady
import com.aistudio.aethelgard.kxrqzp.ui.theme.GothicArtwork
import com.aistudio.aethelgard.kxrqzp.ui.theme.GothicButton
import com.aistudio.aethelgard.kxrqzp.ui.theme.GothicIcons
import com.aistudio.aethelgard.kxrqzp.ui.theme.GothicPanel
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianBorder
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianCard
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianElevated
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianVoid
import com.aistudio.aethelgard.kxrqzp.ui.theme.TextPrimary
import com.aistudio.aethelgard.kxrqzp.ui.theme.TextSecondary
import com.aistudio.aethelgard.kxrqzp.ui.viewmodel.RpgDashboardData
import kotlin.math.roundToInt

@Composable
fun HeroesScreen(
    data: RpgDashboardData,
    leftHandedMode: Boolean = false,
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
                    text = stringResource(R.string.heroes_masteries_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = BurnishedGold
                )

                MasteryUpgradeRow(
                    title = stringResource(R.string.heroes_solar_blade),
                    subtitle = stringResource(R.string.heroes_solar_blade_sub, profile.tapDamageLevel),
                    icon = GothicIcons.SolarBlade,
                    tint = BurnishedGold,
                    canAfford = profile.gold >= tapCost,
                    isMax = false,
                    buttonLabel = RpgGameCatalog.formatCompactNumber(tapCost),
                    leftHandedMode = leftHandedMode,
                    testTag = "upgrade_tap_button",
                    onClick = onUpgradeTap
                )

                val critMaxed = profile.critChanceLevel >= 40L
                MasteryUpgradeRow(
                    title = stringResource(R.string.heroes_lethal_instinct),
                    subtitle = if (critMaxed) {
                        stringResource(R.string.heroes_lethal_instinct_max)
                    } else {
                        stringResource(R.string.heroes_lethal_instinct_sub, profile.critChanceLevel)
                    },
                    icon = GothicIcons.CrimsonFlame,
                    tint = CrimsonBoss,
                    canAfford = profile.gold >= critCost && !critMaxed,
                    isMax = critMaxed,
                    buttonLabel = if (critMaxed) stringResource(R.string.common_max) else RpgGameCatalog.formatCompactNumber(critCost),
                    leftHandedMode = leftHandedMode,
                    testTag = "upgrade_crit_button",
                    onClick = onUpgradeCrit
                )

                MasteryUpgradeRow(
                    title = stringResource(R.string.heroes_golden_greed),
                    subtitle = stringResource(R.string.heroes_golden_greed_sub, profile.goldBonusLevel),
                    icon = GothicIcons.GoldCoin,
                    tint = EmeraldReady,
                    canAfford = profile.gold >= goldCost,
                    isMax = false,
                    buttonLabel = RpgGameCatalog.formatCompactNumber(goldCost),
                    leftHandedMode = leftHandedMode,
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.heroes_companions_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = ArcaneCyan
                    )
                    Text(
                        text = stringResource(R.string.heroes_companions_sub),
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
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("companion_mult_$mult")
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
                ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0.18f) })
            }

            GothicPanel(
                accentColor = if (isUnlocked) compAccent else ObsidianBorder,
                backgroundColor = ObsidianCard,
                cornerRadius = 18.dp,
                showFiligree = isUnlocked,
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
                    val actionBtn: @Composable () -> Unit = {
                        GothicButton(
                            onClick = { onUpgradeCompanion(companion, buyMultiplier) },
                            enabled = canAfford,
                            containerColor = BurnishedGold,
                            contentColor = ObsidianVoid,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("upgrade_companion_${companion.id}")
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = if (currentLv == 0L && buyMultiplier == 1) stringResource(R.string.heroes_recruit) else "+$buyMultiplier Lv",
                                    style = MaterialTheme.typography.labelSmall
                                )
                                Text(
                                    text = stringResource(R.string.heroes_gold_cost, RpgGameCatalog.formatCompactNumber(cost)),
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }
                    val portraitView: @Composable () -> Unit = {
                        Surface(
                            shape = RoundedCornerShape(
                                topStart = 20.dp,
                                topEnd = 20.dp,
                                bottomStart = 12.dp,
                                bottomEnd = 12.dp
                            ),
                            color = ObsidianElevated,
                            border = BorderStroke(1.6.dp, if (isUnlocked) compAccent else ObsidianBorder),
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
                                    .alpha(if (isUnlocked) 1f else 0.56f)
                            )
                        }
                    }
                    if (leftHandedMode) {
                        actionBtn()
                    } else {
                        portraitView()
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = companion.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = (if (isUnlocked) ArcaneCyan else ObsidianBorder).copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = if (currentLv == 0L) stringResource(R.string.heroes_locked) else "Lv.$currentLv",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isUnlocked) ArcaneCyan else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        val compRole = if (companion.roleRes != 0) stringResource(companion.roleRes) else companion.role
                        val compLore = if (companion.loreRes != 0) stringResource(companion.loreRes) else companion.lore
                        Text(
                            text = "$compRole • ${RpgGameCatalog.formatCompactNumber(currentDps)} ${stringResource(R.string.stat_dps)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = BurnishedGold
                        )
                        Text(
                            text = compLore,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (leftHandedMode) {
                        portraitView()
                    } else {
                        actionBtn()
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
    GothicPanel(
        accentColor = accent,
        backgroundColor = ObsidianCard,
        cornerRadius = 22.dp,
        borderWidth = 1.6.dp,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(accent.copy(alpha = 0.16f), Color.Transparent)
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
                        contentDescription = "$heroName — ${stringResource(heroClass.nameRes)}",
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
                        text = "${stringResource(heroClass.nameRes)} • ${stringResource(heroClass.titleRes)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = stringResource(heroClass.perkRes),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        HeroStatChip(stringResource(R.string.stat_tap), RpgGameCatalog.formatCompactNumber(tapDamage), BurnishedGold)
                        HeroStatChip(stringResource(R.string.stat_dps), RpgGameCatalog.formatCompactNumber(partyDps), ArcaneCyan)
                        HeroStatChip(stringResource(R.string.stat_crit), "${critChancePct.roundToInt()}%", CrimsonBoss)
                    }
                    Text(
                        text = stringResource(R.string.heroes_total_power, RpgGameCatalog.formatCompactNumber(totalPower)),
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
        border = BorderStroke(1.dp, color.copy(alpha = 0.42f))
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
    canAfford: Boolean,
    isMax: Boolean,
    buttonLabel: String,
    leftHandedMode: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    GothicPanel(
        accentColor = AntiqueBrass.copy(alpha = 0.65f),
        backgroundColor = ObsidianCard,
        cornerRadius = 16.dp,
        showFiligree = false,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val iconView: @Composable () -> Unit = {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = tint.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, tint.copy(alpha = 0.45f)),
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = tint,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
            val upgradeBtn: @Composable () -> Unit = {
                GothicButton(
                    onClick = onClick,
                    enabled = canAfford,
                    containerColor = tint,
                    contentColor = ObsidianVoid,
                    modifier = Modifier.testTag(testTag)
                ) {
                    Text(
                        text = if (isMax) stringResource(R.string.common_max) else stringResource(R.string.heroes_gold_cost, buttonLabel),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            if (leftHandedMode) upgradeBtn() else iconView()
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (leftHandedMode) iconView() else upgradeBtn()
        }
    }
}
