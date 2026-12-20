package com.aistudio.aethelgard.kxrqzp.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.aethelgard.kxrqzp.R
import com.aistudio.aethelgard.kxrqzp.data.model.BossModifier
import com.aistudio.aethelgard.kxrqzp.data.model.EquipSlot
import com.aistudio.aethelgard.kxrqzp.data.model.EquipmentItem
import com.aistudio.aethelgard.kxrqzp.data.model.Rarity
import com.aistudio.aethelgard.kxrqzp.data.model.RpgGameCatalog
import com.aistudio.aethelgard.kxrqzp.ui.theme.AmethystEpic
import com.aistudio.aethelgard.kxrqzp.ui.theme.AntiqueBrass
import com.aistudio.aethelgard.kxrqzp.ui.theme.ArcaneCyan
import com.aistudio.aethelgard.kxrqzp.ui.theme.BrightGold
import com.aistudio.aethelgard.kxrqzp.ui.theme.BurnishedGold
import com.aistudio.aethelgard.kxrqzp.ui.theme.CrimsonBoss
import com.aistudio.aethelgard.kxrqzp.ui.theme.GothicArtwork
import com.aistudio.aethelgard.kxrqzp.ui.theme.GothicButton
import com.aistudio.aethelgard.kxrqzp.ui.theme.GothicIcons
import com.aistudio.aethelgard.kxrqzp.ui.theme.GothicPanel
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianCard
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianVoid
import com.aistudio.aethelgard.kxrqzp.ui.theme.RarityLegendary
import com.aistudio.aethelgard.kxrqzp.ui.theme.TextPrimary
import com.aistudio.aethelgard.kxrqzp.ui.theme.TextSecondary
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Dramatic non-blocking Boss entrance banner showing Boss name and active modifier in large gothic typography.
 */
@Composable
fun BossIntroBannerOverlay(
    visible: Boolean,
    bossName: String,
    modifierDef: BossModifier,
    stage: Long,
    modifier: Modifier = Modifier
) {
    val accent = if (modifierDef != BossModifier.NONE) Color(modifierDef.badgeColorHex) else CrimsonBoss
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(220)) + scaleIn(initialScale = 0.88f, animationSpec = tween(260)),
        exit = fadeOut(tween(340)),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            ObsidianVoid.copy(alpha = 0.90f),
                            ObsidianVoid.copy(alpha = 0.94f),
                            ObsidianVoid.copy(alpha = 0.90f),
                            Color.Transparent
                        )
                    )
                )
                .padding(vertical = 18.dp, horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Top ornamental brass rule
                Box(
                    modifier = Modifier
                        .widthIn(max = 260.dp)
                        .fillMaxWidth(0.75f)
                        .height(1.5.dp)
                        .background(
                            Brush.horizontalGradient(listOf(Color.Transparent, accent, BrightGold, accent, Color.Transparent))
                        )
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(GothicIcons.BossSkull, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                    Text(
                        text = stringResource(R.string.boss_intro_header, stage),
                        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.6.sp),
                        color = accent
                    )
                }
                Text(
                    text = bossName,
                    style = MaterialTheme.typography.headlineMedium,
                    color = BrightGold,
                    textAlign = TextAlign.Center
                )
                if (modifierDef != BossModifier.NONE) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = accent.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, accent)
                    ) {
                        Text(
                            text = "${stringResource(modifierDef.nameRes).uppercase()} — ${stringResource(modifierDef.descRes)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextPrimary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                // Bottom ornamental rule
                Box(
                    modifier = Modifier
                        .widthIn(max = 260.dp)
                        .fillMaxWidth(0.75f)
                        .height(1.5.dp)
                        .background(
                            Brush.horizontalGradient(listOf(Color.Transparent, accent, BrightGold, accent, Color.Transparent))
                        )
                )
            }
        }
    }
}

/**
 * Full-screen Astral Ascension celebration overlay with rotating rune rings, astral particles, and reward summary.
 */
@Composable
fun AscensionCinematicOverlay(
    shardsGained: Double,
    totalShardsAfter: Double,
    reduceEffects: Boolean,
    reduceFlashes: Boolean = false,
    onDismiss: () -> Unit
) {
    val reveal = remember { Animatable(if (reduceEffects) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (!reduceEffects) {
            reveal.animateTo(1f, spring(stiffness = 180f, dampingRatio = 0.72f))
        }
    }
    val infinite = rememberInfiniteTransition(label = "ascension")
    val spin by if (!reduceEffects) {
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing)),
            label = "ascSpin"
        )
    } else remember { mutableFloatStateOf(0f) }
    val pulse by if (!reduceEffects && !reduceFlashes) {
        infinite.animateFloat(
            initialValue = 0.85f,
            targetValue = 1.15f,
            animationSpec = infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "ascPulse"
        )
    } else remember { mutableFloatStateOf(1f) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid.copy(alpha = 0.94f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            ),
        contentAlignment = Alignment.Center
    ) {
        if (!reduceEffects && !reduceFlashes) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val maxR = size.minDimension * 0.65f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            AmethystEpic.copy(alpha = 0.42f * pulse),
                            BrightGold.copy(alpha = 0.14f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = maxR * 1.15f
                    ),
                    radius = maxR * 1.15f,
                    center = center
                )
                rotate(degrees = spin, pivot = center) {
                    for (i in 0 until 12) {
                        val ang = (i * 30.0) * PI / 180.0
                        val end = Offset(
                            center.x + cos(ang).toFloat() * maxR,
                            center.y + sin(ang).toFloat() * maxR
                        )
                        drawLine(
                            color = (if (i % 2 == 0) BrightGold else AmethystEpic).copy(alpha = 0.22f),
                            start = center,
                            end = end,
                            strokeWidth = if (i % 2 == 0) 6f else 3f,
                            cap = StrokeCap.Round
                        )
                    }
                    drawCircle(
                        color = BrightGold.copy(alpha = 0.55f),
                        radius = size.minDimension * 0.34f,
                        center = center,
                        style = Stroke(width = 3f)
                    )
                }
                rotate(degrees = -spin * 0.7f, pivot = center) {
                    drawCircle(
                        color = ArcaneCyan.copy(alpha = 0.45f),
                        radius = size.minDimension * 0.40f,
                        center = center,
                        style = Stroke(width = 2f)
                    )
                    for (i in 0 until 16) {
                        val ang = (i * 22.5) * PI / 180.0
                        val px = center.x + cos(ang).toFloat() * size.minDimension * 0.40f
                        val py = center.y + sin(ang).toFloat() * size.minDimension * 0.40f
                        drawCircle(
                            color = if (i % 2 == 0) BrightGold else Color.White,
                            radius = if (i % 2 == 0) 6f else 4f,
                            center = Offset(px, py)
                        )
                    }
                }
            }
        }

        GothicPanel(
            accentColor = AmethystEpic,
            backgroundColor = ObsidianCard.copy(alpha = 0.96f),
            cornerRadius = 24.dp,
            borderWidth = 2.dp,
            modifier = Modifier
                .padding(24.dp)
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .scale(0.84f + reveal.value * 0.16f)
                .alpha(reveal.value)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = GothicIcons.AstralShard,
                    contentDescription = null,
                    tint = BrightGold,
                    modifier = Modifier.size(48.dp)
                )
                Text(
                    text = stringResource(R.string.ascension_overlay_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = BrightGold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = stringResource(R.string.ascension_overlay_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ObsidianVoid.copy(alpha = 0.78f),
                    border = BorderStroke(1.2.dp, AmethystEpic.copy(alpha = 0.75f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = stringResource(
                                R.string.ascension_overlay_gained,
                                RpgGameCatalog.formatCompactNumber(shardsGained)
                            ),
                            style = MaterialTheme.typography.titleLarge,
                            color = BrightGold
                        )
                        Text(
                            text = stringResource(
                                R.string.ascension_overlay_total_bonus,
                                RpgGameCatalog.formatCompactNumber(totalShardsAfter * 35.0)
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = ArcaneCyan
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                GothicButton(
                    onClick = onDismiss,
                    containerColor = BurnishedGold,
                    contentColor = ObsidianVoid,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dismiss_ascension_overlay")
                ) {
                    Text(stringResource(R.string.ascension_overlay_continue), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

/**
 * Tiered relic forge reveal animation where Legendary relics get a dramatic sunburst,
 * double rotating rune rings, and golden spark aura far beyond Common/Rare/Epic.
 */
@Composable
fun ForgeRevealOverlay(
    item: EquipmentItem,
    reduceEffects: Boolean,
    reduceFlashes: Boolean = false,
    onDismiss: () -> Unit
) {
    val rarity = Rarity.fromRaw(item.rarity)
    val slot = EquipSlot.fromRaw(item.slot)
    val accent = GothicArtwork.rarityColor(rarity)
    val isLegendary = rarity == Rarity.LEGENDARY
    val isEpicOrHigher = rarity == Rarity.EPIC || isLegendary

    val pop = remember(item) { Animatable(if (reduceEffects) 1f else 0f) }
    LaunchedEffect(item) {
        if (!reduceEffects) {
            pop.animateTo(
                1f,
                spring(
                    stiffness = if (isLegendary) 140f else 240f,
                    dampingRatio = if (isLegendary) 0.56f else 0.72f
                )
            )
        }
    }
    val infinite = rememberInfiniteTransition(label = "forgeReveal")
    val spin by if (!reduceEffects && rarity != Rarity.COMMON) {
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(if (isLegendary) 6500 else 11000, easing = LinearEasing)),
            label = "forgeSpin"
        )
    } else remember { mutableFloatStateOf(0f) }
    val pulse by if (!reduceEffects && !reduceFlashes && isEpicOrHigher) {
        infinite.animateFloat(
            initialValue = 0.86f,
            targetValue = 1.16f,
            animationSpec = infiniteRepeatable(tween(1200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "forgePulse"
        )
    } else remember { mutableFloatStateOf(1f) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid.copy(alpha = if (isLegendary) 0.94f else 0.86f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            ),
        contentAlignment = Alignment.Center
    ) {
        if (!reduceEffects && !reduceFlashes && rarity != Rarity.COMMON) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val baseR = size.minDimension * (if (isLegendary) 0.58f else 0.36f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            accent.copy(alpha = (if (isLegendary) 0.52f else 0.28f) * pulse),
                            Color.Transparent
                        ),
                        center = center,
                        radius = baseR
                    ),
                    radius = baseR,
                    center = center
                )
                if (isLegendary) {
                    rotate(degrees = spin, pivot = center) {
                        for (i in 0 until 16) {
                            val ang = (i * 22.5) * PI / 180.0
                            drawLine(
                                color = (if (i % 2 == 0) BrightGold else RarityLegendary).copy(alpha = 0.30f),
                                start = center,
                                end = Offset(
                                    center.x + cos(ang).toFloat() * size.minDimension * 0.65f,
                                    center.y + sin(ang).toFloat() * size.minDimension * 0.65f
                                ),
                                strokeWidth = if (i % 2 == 0) 9f else 4f,
                                cap = StrokeCap.Round
                            )
                        }
                    }
                    rotate(degrees = -spin * 0.6f, pivot = center) {
                        drawCircle(
                            color = BrightGold.copy(alpha = 0.65f),
                            radius = size.minDimension * 0.38f,
                            center = center,
                            style = Stroke(width = 3.5f)
                        )
                    }
                } else if (isEpicOrHigher) {
                    rotate(degrees = spin, pivot = center) {
                        drawCircle(
                            color = accent.copy(alpha = 0.45f),
                            radius = size.minDimension * 0.34f,
                            center = center,
                            style = Stroke(width = 2.5f)
                        )
                    }
                }
            }
        }

        GothicPanel(
            accentColor = accent,
            backgroundColor = ObsidianCard.copy(alpha = 0.97f),
            cornerRadius = if (isLegendary) 26.dp else 20.dp,
            borderWidth = if (isLegendary) 2.5.dp else 1.5.dp,
            modifier = Modifier
                .padding(24.dp)
                .widthIn(max = 380.dp)
                .fillMaxWidth()
                .scale(0.75f + pop.value * 0.25f)
                .alpha(pop.value)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = stringResource(if (isLegendary) R.string.forge_reveal_legendary else R.string.forge_reveal_success),
                    style = if (isLegendary) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.titleLarge,
                    color = accent,
                    textAlign = TextAlign.Center
                )
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = ObsidianVoid,
                    border = BorderStroke(if (isLegendary) 2.5.dp else 1.8.dp, accent),
                    shadowElevation = if (isLegendary) 16.dp else 8.dp,
                    modifier = Modifier.size(if (isLegendary) 118.dp else 94.dp)
                ) {
                    Image(
                        painter = painterResource(id = GothicArtwork.equipSlotDrawable(slot)),
                        contentDescription = item.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Text(
                    text = "${stringResource(rarity.nameRes).uppercase()} • ${stringResource(slot.nameRes).uppercase()}",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.1.sp),
                    color = accent
                )
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = if (isLegendary) BrightGold else TextPrimary,
                    textAlign = TextAlign.Center
                )
                val tapLabel = stringResource(R.string.stat_tap)
                val dpsLabel = stringResource(R.string.stat_dps)
                val critLabel = stringResource(R.string.stat_crit)
                val goldLabel = stringResource(R.string.stat_gold)
                Text(
                    text = buildList {
                        if (item.atkBonus > 0.0) add("+${RpgGameCatalog.formatCompactNumber(item.atkBonus)} $tapLabel")
                        if (item.dpsMultiplierPct > 0.0) add("+${RpgGameCatalog.formatCompactNumber(item.dpsMultiplierPct)}% $dpsLabel")
                        if (item.critBonusPct > 0L) add("+${item.critBonusPct}% $critLabel")
                        if (item.goldBonusPct > 0L) add("+${item.goldBonusPct}% $goldLabel")
                    }.joinToString("  •  "),
                    style = MaterialTheme.typography.labelMedium,
                    color = BurnishedGold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                GothicButton(
                    onClick = onDismiss,
                    containerColor = if (isLegendary) RarityLegendary else AntiqueBrass,
                    contentColor = ObsidianVoid,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dismiss_forge_reveal")
                ) {
                    Text(stringResource(R.string.forge_reveal_collect), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
