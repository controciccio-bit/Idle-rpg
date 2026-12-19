package com.aistudio.aethelgard.kxrqzp.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.aethelgard.kxrqzp.R
import com.aistudio.aethelgard.kxrqzp.data.model.BiomeDef
import com.aistudio.aethelgard.kxrqzp.data.model.BossModifier
import com.aistudio.aethelgard.kxrqzp.data.model.HeroClass
import com.aistudio.aethelgard.kxrqzp.data.model.RpgGameCatalog
import com.aistudio.aethelgard.kxrqzp.ui.theme.ArcaneCyan
import com.aistudio.aethelgard.kxrqzp.ui.theme.BrightGold
import com.aistudio.aethelgard.kxrqzp.ui.theme.BurnishedGold
import com.aistudio.aethelgard.kxrqzp.ui.theme.CrimsonBoss
import com.aistudio.aethelgard.kxrqzp.ui.theme.GothicArtwork
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianVoid
import com.aistudio.aethelgard.kxrqzp.ui.theme.TextPrimary
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

private data class StageParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var size: Float,
    var life: Float,
    var maxLife: Float,
    var color: Color,
    var isCoin: Boolean = false
)

private data class SlashEffect(
    val id: Long,
    val angleDeg: Float,
    val createdAtMs: Long,
    val color: Color,
    val isHeavy: Boolean
)

private data class AmbientMote(
    val seedX: Float,
    val seedY: Float,
    val speed: Float,
    val radius: Float,
    val phase: Float,
    val isPrimary: Boolean
)

private data class ArcaneBolt(
    var startX: Float,
    var startY: Float,
    var progress: Float,
    var color: Color
)

@Composable
fun GothicBattleStage(
    stage: Long,
    isBoss: Boolean,
    enemyName: String,
    biome: BiomeDef,
    bossModifier: BossModifier,
    bossShieldRemainingSec: Float,
    heroClass: HeroClass,
    heroName: String,
    unlockedCompanionIds: List<String>,
    furyActive: Boolean,
    goldRainActive: Boolean,
    dailyGoldActive: Boolean,
    bossTelegraphActive: Boolean,
    bossTelegraphProgress: Float,
    hitPulseToken: Long,
    heavyHitToken: Long,
    enemySlainToken: Long,
    lastSlashAngleDeg: Float,
    resetViewSignal: Long,
    reduceEffects: Boolean,
    batterySaver: Boolean,
    isAppInForeground: Boolean,
    onTapAttack: () -> Unit,
    onSwipeSlash: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val latestTap by rememberUpdatedState(onTapAttack)
    val latestSwipe by rememberUpdatedState(onSwipeSlash)

    var panOffsetX by remember { mutableFloatStateOf(0f) }
    val heroLunge = remember { Animatable(0f) }
    val enemyRecoil = remember { Animatable(0f) }
    val enemyFlash = remember { Animatable(0f) }
    val enemySpawn = remember { Animatable(1f) }
    val shakeIntensity = remember { Animatable(0f) }

    val particles = remember { mutableStateListOf<StageParticle>() }
    val slashes = remember { mutableStateListOf<SlashEffect>() }
    val bolts = remember { mutableStateListOf<ArcaneBolt>() }
    var slashSeq by remember { mutableLongStateOf(0L) }
    var vfxTick by remember { mutableLongStateOf(0L) }

    val maxMotes = when {
        reduceEffects -> 4
        batterySaver -> 9
        else -> 22
    }
    val ambientMotes = remember(maxMotes) {
        List(maxMotes) {
            AmbientMote(
                seedX = Random.nextFloat(),
                seedY = Random.nextFloat(),
                speed = 0.02f + Random.nextFloat() * 0.045f,
                radius = 2f + Random.nextFloat() * 3.5f,
                phase = Random.nextFloat() * 6.28f,
                isPrimary = Random.nextBoolean()
            )
        }
    }

    val biomeAccent = Color(biome.accentHex)
    val biomeSecondary = Color(biome.secondaryHex)
    val biomeTint = Color(biome.tintHex)
    val heroAccent = GothicArtwork.heroAccentColor(heroClass)
    val enemyAccent = if (isBoss && bossModifier != BossModifier.NONE) {
        Color(bossModifier.badgeColorHex)
    } else if (isBoss) {
        CrimsonBoss
    } else {
        biomeAccent
    }

    // Pause infinite animations when backgrounded
    val infinite = rememberInfiniteTransition(label = "gothicStage")
    val breathPhase by if (isAppInForeground) {
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(tween(if (batterySaver) 4800 else 3400, easing = LinearEasing)),
            label = "breath"
        )
    } else {
        remember { mutableFloatStateOf(0f) }
    }
    val ambientClock by if (isAppInForeground) {
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(if (batterySaver) 14000 else 9000, easing = LinearEasing)),
            label = "ambient"
        )
    } else {
        remember { mutableFloatStateOf(0f) }
    }
    val torchPulse by if (isAppInForeground && !reduceEffects) {
        infinite.animateFloat(
            initialValue = 0.85f,
            targetValue = 1.15f,
            animationSpec = infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "torch"
        )
    } else {
        remember { mutableFloatStateOf(1.0f) }
    }

    LaunchedEffect(resetViewSignal) {
        if (resetViewSignal > 0L) panOffsetX = 0f
    }

    // Hit animations & slash VFX
    LaunchedEffect(hitPulseToken) {
        if (hitPulseToken == 0L || !isAppInForeground) return@LaunchedEffect
        val slashColor = if (furyActive) CrimsonBoss else heroAccent
        slashSeq++
        slashes.add(
            SlashEffect(
                id = slashSeq,
                angleDeg = lastSlashAngleDeg,
                createdAtMs = System.currentTimeMillis(),
                color = slashColor,
                isHeavy = furyActive
            )
        )
        if (slashes.size > if (reduceEffects) 2 else 5) slashes.removeAt(0)

        val sparkCount = when {
            reduceEffects -> 2
            batterySaver -> 4
            furyActive -> 12
            else -> 7
        }
        repeat(sparkCount) {
            if (particles.size < if (batterySaver) 28 else 60) {
                particles.add(
                    StageParticle(
                        x = 0.72f + (Random.nextFloat() - 0.5f) * 0.08f,
                        y = 0.45f + (Random.nextFloat() - 0.5f) * 0.12f,
                        vx = (Random.nextFloat() - 0.5f) * 0.55f,
                        vy = -(0.18f + Random.nextFloat() * 0.35f),
                        size = 4f + Random.nextFloat() * 5f,
                        life = 0f,
                        maxLife = 0.42f + Random.nextFloat() * 0.25f,
                        color = if (Random.nextBoolean()) BrightGold else slashColor
                    )
                )
            }
        }

        launch {
            heroLunge.snapTo(0f)
            heroLunge.animateTo(1f, tween(75, easing = FastOutSlowInEasing))
            heroLunge.animateTo(0f, spring(stiffness = 380f, dampingRatio = 0.65f))
        }
        launch {
            enemyRecoil.snapTo(1f)
            enemyRecoil.animateTo(0f, spring(stiffness = 420f, dampingRatio = 0.5f))
        }
        launch {
            enemyFlash.snapTo(if (reduceEffects) 0.35f else 0.72f)
            enemyFlash.animateTo(0f, tween(170))
        }
        if (!reduceEffects) {
            launch {
                shakeIntensity.snapTo(if (furyActive) 9f else 4.5f)
                shakeIntensity.animateTo(0f, tween(150))
            }
        }
    }

    // Brief hit-stop & heavier screen-shake on crits, counters, and boss kills
    LaunchedEffect(heavyHitToken) {
        if (heavyHitToken == 0L || reduceEffects || !isAppInForeground) return@LaunchedEffect
        shakeIntensity.snapTo(13f)
        delay(42L) // Micro hit-stop feel
        shakeIntensity.animateTo(0f, tween(210))
    }

    // Enemy slain coin shower & spawn entrance
    LaunchedEffect(enemySlainToken) {
        if (enemySlainToken == 0L || !isAppInForeground) return@LaunchedEffect
        val coinCount = when {
            reduceEffects -> 4
            batterySaver -> 7
            isBoss -> 20
            else -> 11
        }
        repeat(coinCount) {
            if (particles.size < if (batterySaver) 34 else 70) {
                particles.add(
                    StageParticle(
                        x = 0.72f + (Random.nextFloat() - 0.5f) * 0.12f,
                        y = 0.44f,
                        vx = (Random.nextFloat() - 0.5f) * 0.65f,
                        vy = -(0.35f + Random.nextFloat() * 0.42f),
                        size = 7f + Random.nextFloat() * 5f,
                        life = 0f,
                        maxLife = 0.95f + Random.nextFloat() * 0.35f,
                        color = BrightGold,
                        isCoin = true
                    )
                )
            }
        }
        launch {
            enemySpawn.snapTo(0f)
            enemySpawn.animateTo(1f, spring(stiffness = 280f, dampingRatio = 0.72f))
        }
    }

    // Periodic companion arcane bolts (paused when backgrounded)
    LaunchedEffect(unlockedCompanionIds, isAppInForeground, reduceEffects) {
        if (!isAppInForeground || reduceEffects) return@LaunchedEffect
        while (isActive) {
            delay(if (batterySaver) 1600L else 1100L)
            if (unlockedCompanionIds.isNotEmpty() && bolts.size < 6) {
                val pickIdx = Random.nextInt(unlockedCompanionIds.size.coerceAtMost(5))
                val cid = unlockedCompanionIds[pickIdx]
                bolts.add(
                    ArcaneBolt(
                        startX = 0.12f + pickIdx * 0.06f,
                        startY = 0.64f,
                        progress = 0f,
                        color = GothicArtwork.companionAccentColor(cid)
                    )
                )
            }
        }
    }

    // VFX frame loop — paused when app is in background & FPS-limited in battery saver mode
    LaunchedEffect(isAppInForeground, batterySaver) {
        if (!isAppInForeground) return@LaunchedEffect
        var lastNs = withFrameNanos { it }
        while (isActive) {
            if (batterySaver) {
                delay(38L) // ~25 FPS cap for battery saving
            }
            val nowNs = withFrameNanos { it }
            val dt = ((nowNs - lastNs) / 1_000_000_000f).coerceIn(0.001f, 0.06f)
            lastNs = nowNs

            var changed = false
            val pIt = particles.iterator()
            while (pIt.hasNext()) {
                val p = pIt.next()
                p.life += dt
                if (p.life >= p.maxLife) {
                    pIt.remove()
                } else {
                    p.vy += (if (p.isCoin) 1.35f else 0.9f) * dt
                    p.x += p.vx * dt
                    p.y += p.vy * dt
                    if (p.isCoin && p.y > 0.68f) {
                        p.y = 0.68f
                        p.vy = -p.vy * 0.42f
                        p.vx *= 0.8f
                    }
                }
                changed = true
            }

            val bIt = bolts.iterator()
            while (bIt.hasNext()) {
                val b = bIt.next()
                b.progress += dt * 2.2f
                if (b.progress >= 1f) bIt.remove()
                changed = true
            }

            val nowMs = System.currentTimeMillis()
            val sIt = slashes.iterator()
            while (sIt.hasNext()) {
                if (nowMs - sIt.next().createdAtMs > 280L) {
                    sIt.remove()
                    changed = true
                }
            }
            if (changed) vfxTick++
        }
    }

    val shakeX = if (!reduceEffects && shakeIntensity.value > 0.2f) {
        sin(breathPhase * 22f) * shakeIntensity.value
    } else 0f

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .pointerInput(Unit) {
                detectTapGestures(onTap = { latestTap() })
            }
            .pointerInput(Unit) {
                var accumDx = 0f
                var accumDy = 0f
                var slashed = false
                detectDragGestures(
                    onDragStart = {
                        accumDx = 0f
                        accumDy = 0f
                        slashed = false
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        accumDx += dragAmount.x
                        accumDy += dragAmount.y
                        panOffsetX = (panOffsetX + dragAmount.x * 0.28f).coerceIn(-48f, 48f)
                        val speed = hypot(dragAmount.x, dragAmount.y)
                        val dist = hypot(accumDx, accumDy)
                        if (!slashed && speed > 16f && dist > 38f) {
                            slashed = true
                            val angleDeg = atan2(accumDy, accumDx) * 180f / PI.toFloat()
                            latestSwipe(angleDeg)
                        }
                    }
                )
            }
    ) {
        val compact = maxWidth < 420.dp
        val heroCardSize = if (compact) 136.dp else 182.dp
        val enemyCardSize = when {
            isBoss && compact -> 158.dp
            isBoss -> 212.dp
            compact -> 138.dp
            else -> 182.dp
        }

        // Layer 1: Backdrop image tinted dynamically per Biome
        val backdropRes = if ((biome.id == "frost_crypt" || biome.id == "astral_abyss")) {
            R.drawable.img_welcome_citadel
        } else {
            R.drawable.img_arena_dungeon
        }
        Image(
            painter = painterResource(id = backdropRes),
            contentDescription = stringResource(R.string.cd_arena_backdrop),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val scale = if (reduceEffects) 1.08f else 1.14f + sin(breathPhase * 0.4f) * 0.015f
                    scaleX = scale
                    scaleY = scale
                    translationX = panOffsetX + shakeX * 0.5f
                }
        )

        // Layer 2: Biome Atmospheric Wash + Torchlight / Fury / Gold Hour Glow
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(color = biomeTint.copy(alpha = biome.tintAlpha))
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        ObsidianVoid.copy(alpha = 0.76f),
                        Color.Transparent,
                        ObsidianVoid.copy(alpha = 0.35f),
                        ObsidianVoid.copy(alpha = 0.92f)
                    )
                )
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        biomeAccent.copy(alpha = 0.22f * torchPulse),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.22f, size.height * 0.52f),
                    radius = size.minDimension * 0.42f
                ),
                radius = size.minDimension * 0.42f,
                center = Offset(size.width * 0.22f, size.height * 0.52f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        (if (furyActive || bossTelegraphActive) CrimsonBoss else biomeSecondary).copy(alpha = 0.22f * torchPulse),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.78f, size.height * 0.48f),
                    radius = size.minDimension * 0.46f
                ),
                radius = size.minDimension * 0.46f,
                center = Offset(size.width * 0.78f, size.height * 0.48f)
            )
            if (goldRainActive || dailyGoldActive) {
                drawRect(color = BrightGold.copy(alpha = 0.08f * torchPulse))
            }
            if (furyActive) {
                drawRect(color = CrimsonBoss.copy(alpha = 0.08f * torchPulse))
            }
        }

        // Layer 3: Combat Stage — Gothic Hero, Companions & Enemy/Boss
        Row(
            modifier = Modifier
                .align(Alignment.Center)
                .widthIn(max = 760.dp)
                .fillMaxWidth()
                .offset { IntOffset((shakeX + panOffsetX * 0.18f).roundToInt(), (-10).dp.roundToPx()) }
                .padding(horizontal = if (compact) 14.dp else 28.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Gothic Illustrated Hero & Companion Medallions
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val heroBobDp = if (reduceEffects) 0f else sin(breathPhase) * 4f
                val heroOffsetX = heroLunge.value * 42f
                val heroTilt = if (reduceEffects) 0f else heroLunge.value * 7f

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .offset { IntOffset(heroOffsetX.roundToInt(), heroBobDp.dp.roundToPx()) }
                        .graphicsLayer { rotationZ = heroTilt }
                        .drawBehind {
                            drawOval(
                                color = Color.Black.copy(alpha = 0.62f),
                                topLeft = Offset(size.width * 0.08f, size.height * 0.90f),
                                size = Size(size.width * 0.84f, size.height * 0.16f)
                            )
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        (if (furyActive) CrimsonBoss else heroAccent).copy(alpha = 0.42f * torchPulse),
                                        Color.Transparent
                                    )
                                ),
                                radius = size.maxDimension * 0.68f
                            )
                        }
                ) {
                    Surface(
                        shape = RoundedCornerShape(topStart = 42.dp, topEnd = 42.dp, bottomStart = 18.dp, bottomEnd = 18.dp),
                        color = ObsidianVoid,
                        border = BorderStroke(
                            width = if (furyActive) 3.dp else 2.5.dp,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    if (furyActive) CrimsonBoss else BrightGold,
                                    heroAccent,
                                    heroAccent.copy(alpha = 0.4f)
                                )
                            )
                        ),
                        shadowElevation = 14.dp,
                        modifier = Modifier.size(heroCardSize)
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Image(
                                painter = painterResource(id = GothicArtwork.heroDrawable(heroClass)),
                                contentDescription = "$heroName — ${heroClass.displayName}",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                Color.Transparent,
                                                Color.Transparent,
                                                ObsidianVoid.copy(alpha = 0.56f)
                                            )
                                        )
                                    )
                            )
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = ObsidianVoid.copy(alpha = 0.82f),
                                border = BorderStroke(1.dp, heroAccent.copy(alpha = 0.7f)),
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 8.dp, start = 6.dp, end = 6.dp)
                            ) {
                                Text(
                                    text = heroName,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = if (compact) 10.sp else 11.sp
                                    ),
                                    color = BrightGold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }

                if (unlockedCompanionIds.isNotEmpty()) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy((-8).dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        unlockedCompanionIds.take(5).forEachIndexed { idx, cid ->
                            val compAccent = GothicArtwork.companionAccentColor(cid)
                            val compBob = if (reduceEffects) 0f else sin(breathPhase * 1.2f + idx * 1.1f) * 2.5f
                            Surface(
                                shape = CircleShape,
                                color = ObsidianVoid,
                                border = BorderStroke(1.8.dp, compAccent),
                                shadowElevation = 6.dp,
                                modifier = Modifier
                                    .size(if (compact) 32.dp else 38.dp)
                                    .offset(y = compBob.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = GothicArtwork.companionDrawable(cid)),
                                    contentDescription = RpgGameCatalog.companions.firstOrNull { it.id == cid }?.name ?: cid,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }
            }

            // Right: Gothic Illustrated Enemy / Boss
            val enemyBobDp = if (reduceEffects) 0f else sin(breathPhase + 1.4f) * (if (isBoss) 5.5f else 4f)
            val enemyOffsetX = enemyRecoil.value * 26f
            val enemyScale = (0.72f + enemySpawn.value * 0.28f) * (1f + enemyRecoil.value * 0.05f)
            val isShieldActive = isBoss && bossShieldRemainingSec > 0f

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .offset { IntOffset(enemyOffsetX.roundToInt(), enemyBobDp.dp.roundToPx()) }
                    .scale(enemyScale)
                    .alpha(enemySpawn.value.coerceIn(0f, 1f))
                    .drawBehind {
                        drawOval(
                            color = Color.Black.copy(alpha = 0.68f),
                            topLeft = Offset(size.width * 0.05f, size.height * 0.90f),
                            size = Size(size.width * 0.90f, size.height * 0.17f)
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    (if (isShieldActive) ArcaneCyan else enemyAccent).copy(
                                        alpha = if (bossTelegraphActive || isShieldActive) 0.72f else 0.42f * torchPulse
                                    ),
                                    Color.Transparent
                                )
                            ),
                            radius = size.maxDimension * (if (bossTelegraphActive) 0.80f else 0.68f)
                        )
                        if (isBoss && bossTelegraphActive) {
                            val r = size.maxDimension * (0.48f + bossTelegraphProgress * 0.34f)
                            drawCircle(
                                color = CrimsonBoss.copy(alpha = 0.92f),
                                radius = r,
                                style = Stroke(width = 6f)
                            )
                            drawCircle(
                                color = BrightGold.copy(alpha = 0.75f),
                                radius = r * 0.92f,
                                style = Stroke(width = 2.5f)
                            )
                        }
                    }
            ) {
                Surface(
                    shape = RoundedCornerShape(
                        topStart = if (isBoss) 52.dp else 40.dp,
                        topEnd = if (isBoss) 52.dp else 40.dp,
                        bottomStart = 20.dp,
                        bottomEnd = 20.dp
                    ),
                    color = ObsidianVoid,
                    border = BorderStroke(
                        width = if (isBoss || isShieldActive) 3.dp else 2.2.dp,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                when {
                                    isShieldActive -> ArcaneCyan
                                    bossTelegraphActive -> BrightGold
                                    else -> enemyAccent
                                },
                                enemyAccent.copy(alpha = 0.55f),
                                ObsidianVoid
                            )
                        )
                    ),
                    shadowElevation = 18.dp,
                    modifier = Modifier
                        .size(enemyCardSize)
                        .aspectRatio(1f)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = GothicArtwork.enemyDrawable(stage, isBoss)),
                            contentDescription = enemyName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        if (isShieldActive) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(ArcaneCyan.copy(alpha = 0.28f))
                            )
                        }
                        if (enemyFlash.value > 0.02f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(BrightGold.copy(alpha = enemyFlash.value * 0.55f))
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color.Transparent,
                                            ObsidianVoid.copy(alpha = 0.58f)
                                        )
                                    )
                                )
                        )
                        if (isBoss) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isShieldActive) ArcaneCyan.copy(alpha = 0.92f) else Color(bossModifier.badgeColorHex).copy(alpha = 0.92f),
                                border = BorderStroke(1.dp, BrightGold.copy(alpha = 0.75f)),
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(top = 8.dp)
                            ) {
                                Text(
                                    text = if (isShieldActive) {
                                        "SCUDO ${String.format(Locale.US, "%.1f", bossShieldRemainingSec)}s"
                                    } else {
                                        "BOSS • ${bossModifier.displayName.uppercase()}"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.6.sp
                                    ),
                                    color = ObsidianVoid,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = ObsidianVoid.copy(alpha = 0.82f),
                            border = BorderStroke(1.dp, enemyAccent.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 8.dp, start = 6.dp, end = 6.dp)
                        ) {
                            Text(
                                text = enemyName,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = if (compact) 10.sp else 11.sp
                                ),
                                color = if (isBoss) BrightGold else TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }

        // Layer 4: Ambient Embers, Companion Bolts, Crescent Slashes & Particles
        Canvas(modifier = Modifier.fillMaxSize()) {
            val tick = vfxTick
            val w = size.width
            val h = size.height

            ambientMotes.forEach { m ->
                val yNorm = (m.seedY - ambientClock * m.speed * 10f).let { raw ->
                    var v = raw % 1f
                    if (v < 0f) v += 1f
                    v
                }
                val xNorm = (m.seedX + sin(ambientClock * 6.28f + m.phase) * 0.03f).coerceIn(0f, 1f)
                val alpha = (sin(yNorm * PI).toFloat() * 0.55f).coerceIn(0f, 0.55f)
                drawCircle(
                    color = (if (goldRainActive || dailyGoldActive) BrightGold else if (m.isPrimary) biomeAccent else biomeSecondary).copy(alpha = alpha),
                    radius = m.radius,
                    center = Offset(xNorm * w, yNorm * h)
                )
            }

            bolts.forEach { b ->
                val bx = (b.startX + (0.72f - b.startX) * b.progress) * w
                val by = (b.startY + (0.45f - b.startY) * b.progress - sin(b.progress * PI).toFloat() * 0.14f) * h
                drawCircle(color = b.color.copy(alpha = 0.38f), radius = 18f, center = Offset(bx, by))
                drawCircle(color = Color.White, radius = 6f, center = Offset(bx, by))
            }

            if (!reduceEffects && enemyFlash.value > 0.08f) {
                val flareCenter = Offset(w * 0.72f, h * 0.46f)
                val flareRadius = (if (furyActive) 180f else 130f) * (0.65f + enemyFlash.value * 0.6f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = enemyFlash.value * 0.55f),
                            (if (furyActive) CrimsonBoss else BrightGold).copy(alpha = enemyFlash.value * 0.32f),
                            Color.Transparent
                        ),
                        center = flareCenter,
                        radius = flareRadius
                    ),
                    radius = flareRadius,
                    center = flareCenter
                )
            }

            val nowMs = System.currentTimeMillis() + (tick * 0L)
            slashes.forEach { s ->
                val t = ((nowMs - s.createdAtMs) / 260f).coerceIn(0f, 1f)
                val alpha = (1f - t).coerceIn(0f, 1f)
                val cx = w * 0.72f
                val cy = h * 0.45f
                val arcLen = (if (s.isHeavy) 230f else 175f) * (0.85f + t * 0.45f)
                val thickness = (if (s.isHeavy) 26f else 18f) * alpha

                rotate(degrees = s.angleDeg, pivot = Offset(cx, cy)) {
                    val path = Path().apply {
                        moveTo(cx - arcLen * 0.6f, cy + arcLen * 0.25f)
                        quadraticTo(cx, cy - arcLen * 0.36f, cx + arcLen * 0.65f, cy + arcLen * 0.12f)
                    }
                    drawPath(
                        path = path,
                        color = s.color.copy(alpha = alpha * 0.85f),
                        style = Stroke(width = thickness, cap = StrokeCap.Round)
                    )
                    drawPath(
                        path = path,
                        color = Color.White.copy(alpha = alpha),
                        style = Stroke(width = thickness * 0.35f, cap = StrokeCap.Round)
                    )
                }
            }

            particles.forEach { p ->
                val alpha = (1f - p.life / p.maxLife).coerceIn(0f, 1f)
                val px = p.x * w
                val py = p.y * h
                if (p.isCoin) {
                    drawCircle(color = p.color.copy(alpha = alpha), radius = p.size, center = Offset(px, py))
                    drawCircle(
                        color = Color(0xFFB45309).copy(alpha = alpha),
                        radius = p.size,
                        center = Offset(px, py),
                        style = Stroke(width = 2f)
                    )
                } else {
                    drawCircle(color = p.color.copy(alpha = alpha), radius = p.size, center = Offset(px, py))
                }
            }
        }
    }
}
