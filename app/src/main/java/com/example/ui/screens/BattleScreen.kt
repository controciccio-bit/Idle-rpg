package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.HeroClass
import com.example.data.model.RpgGameCatalog
import com.example.ui.theme.ArcaneCyan
import com.example.ui.theme.BrightGold
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.CrimsonBoss
import com.example.ui.theme.EmeraldReady
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.ActiveSkill
import com.example.ui.viewmodel.CombatState
import com.example.ui.viewmodel.RpgDashboardData
import kotlin.math.ceil
import kotlin.math.roundToInt

@Composable
fun BattleScreen(
    data: RpgDashboardData,
    combat: CombatState,
    onTapAttack: () -> Unit,
    onSwipeSlash: (Float) -> Unit,
    onTriggerSkill: (ActiveSkill) -> Unit,
    onChallengeBoss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hpFraction by animateFloatAsState(
        targetValue = (combat.currentHp.toFloat() / combat.enemy.maxHp.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "enemyHp"
    )
    var resetCamSignal by remember { mutableLongStateOf(0L) }

    val unlockedCompanionIds = remember(data.profile.companions) {
        RpgGameCatalog.companions
            .filter { (data.profile.companions[it.id] ?: 0L) > 0L }
            .map { it.id }
    }
    val heroClass = HeroClass.fromRaw(data.profile.heroClass)
    val furyActive = (combat.skillRemainingSec[ActiveSkill.CRIMSON_FURY] ?: 0f) > 0f
    val goldRainActive = (combat.skillRemainingSec[ActiveSkill.GOLD_RAIN] ?: 0f) > 0f

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid)
    ) {
        // Gothic Illustrated 2.5D Combat Stage
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .testTag("battle_arena_3d_viewport")
        ) {
            val areaWidthPx = constraints.maxWidth.toFloat()
            val areaHeightPx = constraints.maxHeight.toFloat()

            GothicBattleStage(
                stage = data.profile.stage,
                isBoss = combat.enemy.isBoss,
                enemyName = combat.enemy.name,
                heroClass = heroClass,
                heroName = data.profile.heroName,
                unlockedCompanionIds = unlockedCompanionIds,
                furyActive = furyActive,
                goldRainActive = goldRainActive,
                bossTelegraphActive = combat.bossTelegraphActive,
                bossTelegraphProgress = combat.bossTelegraphProgress,
                hitPulseToken = combat.hitPulseToken,
                enemySlainToken = combat.enemySlainToken,
                lastSlashAngleDeg = combat.lastSlashAngleDeg,
                resetViewSignal = resetCamSignal,
                onTapAttack = onTapAttack,
                onSwipeSlash = onSwipeSlash,
                modifier = Modifier.fillMaxSize()
            )

            // Floating Gothic Combat Damage Popups with dark shadow outline
            combat.floatingDamages.forEach { dmg ->
                val xPx = (areaWidthPx * (0.50f + dmg.offsetXFraction * 0.30f)).roundToInt()
                val yPx = (areaHeightPx * (0.24f + dmg.offsetYFraction * 0.24f)).roundToInt()
                Text(
                    text = dmg.customLabel ?: if (dmg.isCrit) {
                        "CRIT -${RpgGameCatalog.formatCompactNumber(dmg.amount)}!"
                    } else {
                        "-${RpgGameCatalog.formatCompactNumber(dmg.amount)}"
                    },
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = if (dmg.customLabel != null || dmg.isCrit) 18.sp else 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        shadow = Shadow(
                            color = Color.Black,
                            offset = Offset(0f, 3f),
                            blurRadius = 8f
                        )
                    ),
                    color = when {
                        dmg.customLabel != null -> ArcaneCyan
                        dmg.isCrit -> BrightGold
                        else -> TextPrimary
                    },
                    modifier = Modifier.offset { IntOffset(xPx, yPx) }
                )
            }
        }

        // Top Translucent 3D HUD Overlay
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .widthIn(max = 840.dp)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(ObsidianVoid.copy(alpha = 0.84f), Color.Transparent)
                    )
                )
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = combat.enemy.chapterName.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = BurnishedGold
                    )
                    Text(
                        text = "Stage ${data.profile.stage}  •  Record ${data.profile.maxStage}",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (combat.comboCount >= 2) {
                        Surface(
                            color = BurnishedGold.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, BurnishedGold)
                        ) {
                            Text(
                                text = "COMBO x${String.format("%.2f", combat.comboMultiplier)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = BrightGold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    if (combat.isFarmingMode) {
                        Button(
                            onClick = onChallengeBoss,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CrimsonBoss,
                                contentColor = TextPrimary
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("challenge_boss_button")
                        ) {
                            Icon(Icons.Filled.Whatshot, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("Sfida Boss", style = MaterialTheme.typography.labelMedium)
                        }
                    } else if (combat.enemy.isBoss) {
                        Surface(
                            color = CrimsonBoss.copy(alpha = 0.25f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, CrimsonBoss)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Filled.Timer, contentDescription = null, tint = CrimsonBoss, modifier = Modifier.size(15.dp))
                                Text(
                                    text = "${ceil(combat.bossTimerRemainingSec).toInt()}s",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextPrimary
                                )
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ObsidianCard.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, ObsidianBorder)
                    ) {
                        IconButton(
                            onClick = { resetCamSignal++ },
                            modifier = Modifier.testTag("reset_3d_camera_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CenterFocusStrong,
                                contentDescription = "Ripristina visuale dell'arena",
                                tint = ArcaneCyan,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // Boss Counter-Attack Telegraph Banner
            AnimatedVisibility(
                visible = combat.enemy.isBoss && combat.bossTelegraphActive,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CrimsonBoss.copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, BrightGold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = BrightGold, modifier = Modifier.size(18.dp))
                        Text(
                            text = "ATTACCO BOSS! Scorri sul mostro per Contrattacco x3.5!",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimary
                        )
                    }
                }
            }
        }

        // Bottom Translucent Dark-Glass Combat HUD (HP Bar + Skills + Stats)
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .widthIn(max = 840.dp)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, ObsidianVoid.copy(alpha = 0.92f), ObsidianVoid)
                    )
                )
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Enemy Name + HP Bar
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ObsidianCard.copy(alpha = 0.88f),
                border = BorderStroke(
                    1.dp,
                    if (combat.enemy.isBoss) CrimsonBoss.copy(alpha = 0.7f) else ObsidianBorder
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = combat.enemy.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (combat.enemy.isBoss) CrimsonBoss else TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = combat.enemy.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = "${RpgGameCatalog.formatCompactNumber(combat.currentHp)} / ${RpgGameCatalog.formatCompactNumber(combat.enemy.maxHp)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimary
                        )
                    }

                    LinearProgressIndicator(
                        progress = { hpFraction },
                        color = if (combat.enemy.isBoss) CrimsonBoss else ArcaneCyan,
                        trackColor = ObsidianSurface,
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(9.dp)
                            .clip(RoundedCornerShape(50))
                    )
                }
            }

            // Active Skills Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ActiveSkill.entries.forEach { skill ->
                    val cooldown = combat.skillCooldownSec[skill] ?: 0f
                    val remaining = combat.skillRemainingSec[skill] ?: 0f
                    SkillActionCard(
                        skill = skill,
                        cooldownSec = cooldown,
                        activeRemainingSec = remaining,
                        onClick = { onTriggerSkill(skill) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("skill_button_${skill.name.lowercase()}")
                    )
                }
            }

            // Compact Combat Stats + 3D Gesture Hint
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = ObsidianCard.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, ObsidianBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatBadge("Tocco", RpgGameCatalog.formatCompactNumber(data.stats.tapDamage), BurnishedGold)
                        StatBadge("DPS", "${RpgGameCatalog.formatCompactNumber(data.stats.partyDps)}/s", ArcaneCyan)
                        StatBadge("Crit", "${data.stats.critChancePct.roundToInt()}%", CrimsonBoss)
                        StatBadge("Oro", "x${String.format("%.1f", data.stats.goldMultiplier)}", EmeraldReady)
                    }
                    Text(
                        text = "Tocca o scorri per fendenti e combo • Trascina per muovere la scena",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun SkillActionCard(
    skill: ActiveSkill,
    cooldownSec: Float,
    activeRemainingSec: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isReady = cooldownSec <= 0f
    val isActive = activeRemainingSec > 0f
    val accentColor = when (skill) {
        ActiveSkill.SOLAR_SLASH -> BurnishedGold
        ActiveSkill.CRIMSON_FURY -> CrimsonBoss
        ActiveSkill.GOLD_RAIN -> EmeraldReady
    }
    val icon: ImageVector = when (skill) {
        ActiveSkill.SOLAR_SLASH -> Icons.Filled.Bolt
        ActiveSkill.CRIMSON_FURY -> Icons.Filled.LocalFireDepartment
        ActiveSkill.GOLD_RAIN -> Icons.Filled.MonetizationOn
    }

    Surface(
        onClick = onClick,
        enabled = isReady,
        shape = RoundedCornerShape(14.dp),
        color = when {
            isActive -> accentColor.copy(alpha = 0.25f)
            isReady -> ObsidianCard.copy(alpha = 0.90f)
            else -> ObsidianSurface.copy(alpha = 0.75f)
        },
        border = BorderStroke(
            width = 1.dp,
            color = when {
                isActive -> accentColor
                isReady -> accentColor.copy(alpha = 0.6f)
                else -> ObsidianBorder
            }
        ),
        modifier = modifier.height(68.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = skill.title,
                tint = if (isReady || isActive) accentColor else TextSecondary.copy(alpha = 0.5f),
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = skill.title,
                style = MaterialTheme.typography.labelSmall,
                color = if (isReady || isActive) TextPrimary else TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = when {
                    isActive -> "${ceil(activeRemainingSec).toInt()}s"
                    isReady -> "Pronta"
                    else -> "${ceil(cooldownSec).toInt()}s"
                },
                style = MaterialTheme.typography.labelSmall,
                color = if (isReady) EmeraldReady else accentColor
            )
        }
    }
}

@Composable
private fun StatBadge(label: String, value: String, tint: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(text = "$label:", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        Text(text = value, style = MaterialTheme.typography.labelMedium, color = tint)
    }
}
