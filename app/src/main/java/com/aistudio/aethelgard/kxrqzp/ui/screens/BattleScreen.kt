package com.aistudio.aethelgard.kxrqzp.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.aethelgard.kxrqzp.R
import com.aistudio.aethelgard.kxrqzp.data.local.GameSettings
import com.aistudio.aethelgard.kxrqzp.data.model.BossModifier
import com.aistudio.aethelgard.kxrqzp.data.model.HeroClass
import com.aistudio.aethelgard.kxrqzp.data.model.RpgGameCatalog
import com.aistudio.aethelgard.kxrqzp.data.model.TutorialStep
import com.aistudio.aethelgard.kxrqzp.ui.i18n.LocaleHelper
import com.aistudio.aethelgard.kxrqzp.ui.theme.AntiqueBrass
import com.aistudio.aethelgard.kxrqzp.ui.theme.ArcaneCyan
import com.aistudio.aethelgard.kxrqzp.ui.theme.BrightGold
import com.aistudio.aethelgard.kxrqzp.ui.theme.BurnishedGold
import com.aistudio.aethelgard.kxrqzp.ui.theme.CrimsonBoss
import com.aistudio.aethelgard.kxrqzp.ui.theme.DamageCompanion
import com.aistudio.aethelgard.kxrqzp.ui.theme.DamageCrit
import com.aistudio.aethelgard.kxrqzp.ui.theme.DamageCritGlow
import com.aistudio.aethelgard.kxrqzp.ui.theme.DamageNormal
import com.aistudio.aethelgard.kxrqzp.ui.theme.EmeraldReady
import com.aistudio.aethelgard.kxrqzp.ui.theme.GothicButton
import com.aistudio.aethelgard.kxrqzp.ui.theme.GothicIcons
import com.aistudio.aethelgard.kxrqzp.ui.theme.GothicPanel
import com.aistudio.aethelgard.kxrqzp.ui.theme.GothicProgressBar
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianBorder
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianCard
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianSurface
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianVoid
import com.aistudio.aethelgard.kxrqzp.ui.theme.TextMuted
import com.aistudio.aethelgard.kxrqzp.ui.theme.TextPrimary
import com.aistudio.aethelgard.kxrqzp.ui.theme.TextSecondary
import com.aistudio.aethelgard.kxrqzp.ui.viewmodel.ActiveSkill
import com.aistudio.aethelgard.kxrqzp.ui.viewmodel.CombatState
import com.aistudio.aethelgard.kxrqzp.ui.viewmodel.ObjectiveSnapshot
import com.aistudio.aethelgard.kxrqzp.ui.viewmodel.RpgDashboardData
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.roundToInt

@Composable
fun BattleScreen(
    data: RpgDashboardData,
    combat: CombatState,
    settings: GameSettings,
    isAppInForeground: Boolean,
    onTapAttack: () -> Unit,
    onSwipeSlash: (Float) -> Unit,
    onTriggerSkill: (ActiveSkill) -> Unit,
    onChallengeBoss: () -> Unit,
    onRetryBoss: () -> Unit = onChallengeBoss,
    onClaimObjective: () -> Unit,
    onSkipTutorial: () -> Unit,
    onActivateDailyGoldHour: () -> Unit,
    onOpenMissions: () -> Unit,
    onEquipSkillInSlot: (Int, ActiveSkill) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    val hpFraction = (combat.currentHp / combat.enemy.maxHp.coerceAtLeast(1.0)).toFloat().coerceIn(0f, 1f)
    var resetCamSignal by remember { mutableLongStateOf(0L) }
    var showBossIntro by remember { mutableStateOf(false) }
    var showSkillLoadout by remember { mutableStateOf(false) }
    val equippedSkills = remember(data.profile.equippedSkills, data.profile.maxStage, data.profile.prestigeCount) {
        com.aistudio.aethelgard.kxrqzp.data.model.SkillLoadoutRules.normalize(
            data.profile.equippedSkills,
            data.profile.maxStage,
            data.profile.prestigeCount
        ).map { ActiveSkill.fromRaw(it) }
    }

    if (showSkillLoadout) {
        SkillLoadoutDialog(
            profile = data.profile,
            onEquipSkillInSlot = onEquipSkillInSlot,
            onDismiss = { showSkillLoadout = false }
        )
    }

    // Trigger dramatic boss presentation banner when entering a new boss stage
    LaunchedEffect(data.profile.stage, combat.enemy.isBoss, combat.isFarmingMode) {
        if (combat.enemy.isBoss && !combat.isFarmingMode) {
            showBossIntro = true
            delay(if (settings.reduceEffects) 1100L else 1850L)
            showBossIntro = false
        } else {
            showBossIntro = false
        }
    }

    val unlockedCompanionIds = remember(data.profile.companions) {
        RpgGameCatalog.companions
            .filter { (data.profile.companions[it.id] ?: 0L) > 0L }
            .map { it.id }
    }
    val heroClass = HeroClass.fromRaw(data.profile.heroClass)
    val furyActive = (combat.skillRemainingSec[ActiveSkill.CRIMSON_FURY] ?: 0f) > 0f
    val goldRainActive = (combat.skillRemainingSec[ActiveSkill.GOLD_RAIN] ?: 0f) > 0f
    val dailyGoldActive = combat.dailyGoldEventRemainingSec > 0L
    val biomeAccent = Color(combat.enemy.biome.accentHex)
    val biomeBaseName = if (combat.enemy.biome.nameRes != 0) {
        stringResource(combat.enemy.biome.nameRes)
    } else {
        combat.enemy.biome.name
    }
    val chapterTitle = if (combat.enemy.cycle > 1L) {
        stringResource(R.string.biome_cycle_fmt, biomeBaseName, combat.enemy.cycle)
    } else {
        biomeBaseName
    }
    val localizedEnemyName = when {
        combat.enemy.isBoss -> combat.enemy.name
        combat.enemy.nameRes != 0 -> stringResource(combat.enemy.nameRes)
        else -> combat.enemy.name
    }
    val localizedEnemySubtitle = when {
        combat.enemy.isBoss && combat.enemy.bossModifier == BossModifier.NONE ->
            stringResource(R.string.boss_guardian_stage_sub, combat.enemy.stage)
        combat.enemy.isBoss ->
            stringResource(
                R.string.boss_mod_stage_sub,
                stringResource(combat.enemy.bossModifier.nameRes),
                combat.enemy.stage
            )
        combat.enemy.subtitleRes != 0 -> stringResource(combat.enemy.subtitleRes)
        else -> combat.enemy.subtitle
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid)
    ) {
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
                enemyName = localizedEnemyName,
                biome = combat.enemy.biome,
                bossModifier = combat.enemy.bossModifier,
                bossShieldRemainingSec = combat.bossShieldRemainingSec,
                heroClass = heroClass,
                heroName = data.profile.heroName,
                unlockedCompanionIds = unlockedCompanionIds,
                furyActive = furyActive,
                goldRainActive = goldRainActive,
                dailyGoldActive = dailyGoldActive,
                bossTelegraphActive = combat.bossTelegraphActive,
                bossTelegraphProgress = combat.bossTelegraphProgress,
                hitPulseToken = combat.hitPulseToken,
                heavyHitToken = combat.heavyHitToken,
                enemySlainToken = combat.enemySlainToken,
                lastSlashAngleDeg = combat.lastSlashAngleDeg,
                resetViewSignal = resetCamSignal,
                reduceEffects = settings.reduceEffects,
                reduceFlashes = settings.reduceFlashes,
                batterySaver = settings.batterySaver,
                isAppInForeground = isAppInForeground,
                onTapAttack = onTapAttack,
                onSwipeSlash = onSwipeSlash,
                modifier = Modifier.fillMaxSize()
            )

            // Damage Popups with distinct visual hierarchy for Normal, Crit, and Skill/Companion hits
            combat.floatingDamages.forEach { dmg ->
                val xPx = (areaWidthPx * (0.50f + dmg.offsetXFraction * 0.28f)).roundToInt()
                val yPx = (areaHeightPx * (0.31f + dmg.offsetYFraction * 0.16f)).roundToInt()
                val isSpecial = dmg.customLabel != null
                Text(
                    text = dmg.customLabel ?: if (dmg.isCrit) {
                        stringResource(R.string.battle_crit_popup, RpgGameCatalog.formatCompactNumber(dmg.amount))
                    } else {
                        "-${RpgGameCatalog.formatCompactNumber(dmg.amount)}"
                    },
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = when {
                            isSpecial -> 19.sp
                            dmg.isCrit -> 22.sp
                            else -> 14.sp
                        },
                        fontWeight = FontWeight.ExtraBold,
                        shadow = Shadow(
                            color = if (dmg.isCrit) DamageCritGlow else Color.Black,
                            offset = Offset(0f, 3f),
                            blurRadius = if (dmg.isCrit) 12f else 6f
                        )
                    ),
                    color = when {
                        isSpecial -> DamageCompanion
                        dmg.isCrit -> DamageCrit
                        else -> DamageNormal
                    },
                    modifier = Modifier.offset { IntOffset(xPx, yPx) }
                )
            }
        }

        // Boss Entrance Presentation (centered in arena, never covers top timer or bottom HP bar)
        BossIntroBannerOverlay(
            visible = showBossIntro,
            bossName = localizedEnemyName,
            modifierDef = combat.enemy.bossModifier,
            stage = data.profile.stage,
            modifier = Modifier.align(Alignment.Center)
        )

        // Top HUD Overlay
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .widthIn(max = 840.dp)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(ObsidianVoid.copy(alpha = 0.90f), Color.Transparent)
                    )
                )
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val stageTitleBlock: @Composable (Modifier) -> Unit = { titleMod ->
                    Column(modifier = titleMod) {
                        Text(
                            text = chapterTitle.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                            color = biomeAccent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = stringResource(R.string.battle_stage_record, data.profile.stage, data.profile.maxStage),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                    }
                }
                val actionClusterBlock: @Composable () -> Unit = {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (dailyGoldActive) {
                            val mins = combat.dailyGoldEventRemainingSec / 60L
                            val secs = combat.dailyGoldEventRemainingSec % 60L
                            Surface(
                                color = BrightGold.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, BrightGold)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(GothicIcons.SunHour, contentDescription = null, tint = BrightGold, modifier = Modifier.size(14.dp))
                                    Text(
                                        text = String.format(Locale.US, "2x %d:%02d", mins, secs),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BrightGold
                                    )
                                }
                            }
                        } else if (combat.dailyGoldEventAvailableToday) {
                            Surface(
                                onClick = onActivateDailyGoldHour,
                                color = BurnishedGold.copy(alpha = 0.24f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, BrightGold),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("daily_gold_event_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(GothicIcons.SunHour, contentDescription = stringResource(R.string.battle_gold_hour_cd), tint = BrightGold, modifier = Modifier.size(15.dp))
                                    Text(stringResource(R.string.battle_gold_hour), style = MaterialTheme.typography.labelSmall, color = BrightGold)
                                }
                            }
                        }

                        if (combat.comboCount >= 2) {
                            Surface(
                                color = BurnishedGold.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, BurnishedGold)
                            ) {
                                Text(
                                    text = "x${String.format(Locale.US, "%.2f", combat.comboMultiplier)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BrightGold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                )
                            }
                        }

                        if (combat.isFarmingMode) {
                            val isRetry = combat.lastBossDefeatStage != null
                            GothicButton(
                                onClick = if (isRetry) onRetryBoss else onChallengeBoss,
                                containerColor = CrimsonBoss,
                                contentColor = TextPrimary,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier.testTag(if (isRetry) "retry_boss_button" else "challenge_boss_button")
                            ) {
                                Icon(GothicIcons.BossSkull, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.size(4.dp))
                                Text(
                                    text = stringResource(if (isRetry) R.string.battle_retry_boss_button else R.string.battle_boss_button),
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        } else if (combat.enemy.isBoss) {
                            Surface(
                                color = CrimsonBoss.copy(alpha = 0.26f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, CrimsonBoss)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Filled.Timer, contentDescription = null, tint = CrimsonBoss, modifier = Modifier.size(14.dp))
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
                            color = ObsidianCard.copy(alpha = 0.88f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            IconButton(
                                onClick = { resetCamSignal++ },
                                modifier = Modifier.testTag("reset_3d_camera_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CenterFocusStrong,
                                    contentDescription = stringResource(R.string.battle_reset_cam_cd),
                                    tint = ArcaneCyan,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                }
                if (settings.leftHandedMode) {
                    actionClusterBlock()
                    Spacer(modifier = Modifier.size(8.dp))
                    stageTitleBlock(Modifier.weight(1f))
                } else {
                    stageTitleBlock(Modifier.weight(1f))
                    actionClusterBlock()
                }
            }

            run {
                val context = LocalContext.current
                val weeklyEvent = data.activeWeeklyEvent
                val eventColor = Color(weeklyEvent.type.accentHex)
                val eventName = stringResource(weeklyEvent.type.nameRes)
                val eventDesc = stringResource(weeklyEvent.type.descRes)
                val remainingText = LocaleHelper.formatCountdown(context, weeklyEvent.remainingMs)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ObsidianCard.copy(alpha = 0.86f),
                    border = BorderStroke(1.dp, eventColor.copy(alpha = 0.72f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("weekly_event_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = GothicIcons.AstralShard,
                            contentDescription = null,
                            tint = eventColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "${stringResource(R.string.weekly_event_banner_title, eventName)} • $eventDesc",
                            style = MaterialTheme.typography.labelSmall,
                            color = eventColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = remainingText,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            maxLines = 1
                        )
                    }
                }
            }

            AnimatedVisibility(visible = data.activeTutorialStep != null, enter = fadeIn(tween(180)), exit = fadeOut(tween(180))) {
                data.activeTutorialStep?.let { step ->
                    TutorialBannerCard(
                        step = step,
                        tapCount = data.tutorialTapCount,
                        onSkip = onSkipTutorial
                    )
                }
            }

            data.currentObjective?.let { objSnap ->
                ObjectiveTrackerCard(
                    snapshot = objSnap,
                    leftHandedMode = settings.leftHandedMode,
                    onClaim = onClaimObjective
                )
            }

            AnimatedVisibility(
                visible = data.claimableMissionCount > 0,
                enter = fadeIn(tween(180)),
                exit = fadeOut(tween(180))
            ) {
                val count = data.claimableMissionCount
                Surface(
                    onClick = onOpenMissions,
                    shape = RoundedCornerShape(12.dp),
                    color = EmeraldReady.copy(alpha = 0.20f),
                    border = BorderStroke(1.2.dp, EmeraldReady),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("missions_reward_ready_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = GothicIcons.CrownHall,
                                contentDescription = null,
                                tint = BrightGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (count == 1) {
                                    stringResource(R.string.battle_mission_ready_one)
                                } else {
                                    stringResource(R.string.battle_mission_ready_many, count)
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldReady,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = stringResource(R.string.battle_claim_arrow),
                            style = MaterialTheme.typography.labelSmall,
                            color = BrightGold
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = combat.enemy.isBoss && combat.enemy.bossModifier != BossModifier.NONE,
                enter = fadeIn(tween(180)),
                exit = fadeOut(tween(180))
            ) {
                val modColor = Color(combat.enemy.bossModifier.badgeColorHex)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ObsidianCard.copy(alpha = 0.90f),
                    border = BorderStroke(1.dp, modColor.copy(alpha = 0.85f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(GothicIcons.ShieldGlyph, contentDescription = null, tint = modColor, modifier = Modifier.size(15.dp))
                        Text(
                            text = stringResource(
                                R.string.battle_boss_mod_line,
                                stringResource(combat.enemy.bossModifier.nameRes),
                                stringResource(combat.enemy.bossModifier.descRes)
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = modColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = combat.enemy.isBoss && combat.bossTelegraphActive,
                enter = fadeIn(tween(140)),
                exit = fadeOut(tween(140))
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CrimsonBoss.copy(alpha = 0.92f),
                    border = BorderStroke(1.2.dp, BrightGold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = BrightGold, modifier = Modifier.size(18.dp))
                        Text(
                            text = stringResource(R.string.battle_telegraph_warning),
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimary
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = combat.enemy.isBoss && combat.phaseBanner != null,
                enter = fadeIn(tween(140)),
                exit = fadeOut(tween(180))
            ) {
                combat.phaseBanner?.let { bannerPhase ->
                    BossPhaseBannerCard(phase = bannerPhase)
                }
            }
        }

        // Bottom Ornate Combat HUD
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
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GothicPanel(
                accentColor = if (combat.enemy.isBoss) CrimsonBoss else biomeAccent,
                backgroundColor = ObsidianCard.copy(alpha = 0.92f),
                cornerRadius = 16.dp,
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
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = localizedEnemyName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (combat.enemy.isBoss) BrightGold else TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                EnemyBehaviorChip(behavior = combat.enemyBehavior)
                                if (combat.enemy.isBoss) {
                                    BossPhaseChip(phase = combat.bossPhase)
                                }
                            }
                            Text(
                                text = localizedEnemySubtitle,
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

                    GothicProgressBar(
                        progress = hpFraction,
                        color = if (combat.enemy.isBoss) CrimsonBoss else biomeAccent,
                        trackColor = ObsidianSurface,
                        height = 10.dp
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                equippedSkills.forEach { skill ->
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
                Surface(
                    onClick = { showSkillLoadout = true },
                    shape = RoundedCornerShape(14.dp),
                    color = ObsidianCard.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, AntiqueBrass.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .size(width = 48.dp, height = 56.dp)
                        .testTag("skill_loadout_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Filled.AutoAwesome,
                            contentDescription = stringResource(R.string.skill_loadout_btn_cd),
                            tint = BrightGold,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            GothicPanel(
                accentColor = AntiqueBrass.copy(alpha = 0.75f),
                backgroundColor = ObsidianCard.copy(alpha = 0.90f),
                cornerRadius = 14.dp,
                showFiligree = false,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatBadge(stringResource(R.string.stat_tap), RpgGameCatalog.formatCompactNumber(data.stats.tapDamage), BurnishedGold)
                        StatBadge(stringResource(R.string.stat_dps), "${RpgGameCatalog.formatCompactNumber(data.stats.partyDps)}/s", ArcaneCyan)
                        StatBadge(stringResource(R.string.stat_crit), "${data.stats.critChancePct.roundToInt()}%", CrimsonBoss)
                        val totalGoldMult = data.stats.goldMultiplier * (if (dailyGoldActive) 2.0 else 1.0)
                        StatBadge(stringResource(R.string.stat_gold), "x${String.format(Locale.US, "%.1f", totalGoldMult)}", EmeraldReady)
                    }
                    Text(
                        text = stringResource(R.string.battle_hint_bar),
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
private fun TutorialBannerCard(
    step: TutorialStep,
    tapCount: Int,
    onSkip: () -> Unit
) {
    GothicPanel(
        accentColor = BrightGold,
        backgroundColor = ObsidianCard.copy(alpha = 0.95f),
        cornerRadius = 14.dp,
        showFiligree = false,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tutorial_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Filled.School, contentDescription = null, tint = BrightGold, modifier = Modifier.size(20.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(
                        R.string.tutorial_banner_title,
                        step.index,
                        TutorialStep.TOTAL_STEPS,
                        stringResource(step.titleRes)
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = BrightGold
                )
                val stepDesc = stringResource(step.instructionRes)
                Text(
                    text = if (step == TutorialStep.TAP_ATTACK) {
                        "$stepDesc ($tapCount/3)"
                    } else {
                        stepDesc
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            TextButton(
                onClick = onSkip,
                modifier = Modifier.testTag("skip_tutorial_button")
            ) {
                Text(stringResource(R.string.tutorial_skip), style = MaterialTheme.typography.labelMedium, color = ArcaneCyan)
            }
        }
    }
}

@Composable
private fun ObjectiveTrackerCard(
    snapshot: ObjectiveSnapshot,
    leftHandedMode: Boolean,
    onClaim: () -> Unit
) {
    val obj = snapshot.objective
    val frac = (snapshot.current.toFloat() / obj.target.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)
    val objTitle = when {
        obj.milestoneStageArg != null -> stringResource(obj.titleRes, obj.milestoneStageArg)
        obj.titleRes != 0 -> stringResource(obj.titleRes)
        else -> obj.title
    }
    GothicPanel(
        accentColor = if (snapshot.isReady) EmeraldReady else AntiqueBrass,
        backgroundColor = ObsidianCard.copy(alpha = 0.88f),
        cornerRadius = 12.dp,
        showFiligree = false,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("objective_tracker_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val actionSide: @Composable () -> Unit = {
                if (snapshot.isReady) {
                    GothicButton(
                        onClick = onClaim,
                        containerColor = EmeraldReady,
                        contentColor = ObsidianVoid,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("claim_objective_button")
                    ) {
                        Text(stringResource(R.string.common_claim), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        if (obj.gemReward > 0L) {
                            Text("+${obj.gemReward}", style = MaterialTheme.typography.labelSmall, color = ArcaneCyan)
                            Icon(GothicIcons.AstralGem, contentDescription = stringResource(R.string.currency_gems), tint = ArcaneCyan, modifier = Modifier.size(13.dp))
                        } else {
                            Text("+${RpgGameCatalog.formatCompactNumber(obj.goldReward)}", style = MaterialTheme.typography.labelSmall, color = BrightGold)
                            Icon(GothicIcons.GoldCoin, contentDescription = stringResource(R.string.currency_gold), tint = BrightGold, modifier = Modifier.size(13.dp))
                        }
                    }
                }
            }
            if (leftHandedMode) {
                actionSide()
            } else {
                Icon(
                    Icons.Filled.Flag,
                    contentDescription = null,
                    tint = if (snapshot.isReady) EmeraldReady else BurnishedGold,
                    modifier = Modifier.size(16.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = objTitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${snapshot.current}/${obj.target}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                GothicProgressBar(
                    progress = frac,
                    color = if (snapshot.isReady) EmeraldReady else BurnishedGold,
                    trackColor = ObsidianSurface,
                    height = 5.dp
                )
            }
            if (leftHandedMode) {
                Icon(
                    Icons.Filled.Flag,
                    contentDescription = null,
                    tint = if (snapshot.isReady) EmeraldReady else BurnishedGold,
                    modifier = Modifier.size(16.dp)
                )
            } else {
                actionSide()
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
    val accentColor = skillColorFor(skill)
    val icon: ImageVector = skillIconFor(skill)
    val skillTitle = stringResource(skill.titleRes)

    Surface(
        onClick = onClick,
        enabled = isReady,
        shape = RoundedCornerShape(14.dp),
        color = when {
            isActive -> accentColor.copy(alpha = 0.24f)
            isReady -> ObsidianCard.copy(alpha = 0.92f)
            else -> ObsidianSurface.copy(alpha = 0.78f)
        },
        border = BorderStroke(
            width = if (isActive) 1.6.dp else 1.1.dp,
            color = when {
                isActive -> accentColor
                isReady -> accentColor.copy(alpha = 0.68f)
                else -> ObsidianBorder
            }
        ),
        shadowElevation = if (isReady) 4.dp else 0.dp,
        modifier = modifier.heightIn(min = 66.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = skillTitle,
                tint = if (isReady || isActive) accentColor else TextMuted,
                modifier = Modifier.size(19.dp)
            )
            Text(
                text = skillTitle,
                style = MaterialTheme.typography.labelSmall,
                color = if (isReady || isActive) TextPrimary else TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = when {
                    isActive -> "${ceil(activeRemainingSec).toInt()}s"
                    isReady -> stringResource(R.string.common_ready)
                    else -> "${ceil(cooldownSec).toInt()}s"
                },
                style = MaterialTheme.typography.labelSmall,
                color = if (isReady) EmeraldReady else if (isActive) accentColor else TextSecondary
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
