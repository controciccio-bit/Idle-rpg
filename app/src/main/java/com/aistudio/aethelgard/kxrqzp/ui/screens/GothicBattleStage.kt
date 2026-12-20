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
import com.aistudio.aethelgard.kxrqzp.ui.theme.AntiqueBrass
import com.aistudio.aethelgard.kxrqzp.ui.theme.ArcaneCyan
import com.aistudio.aethelgard.kxrqzp.ui.theme.BrightGold
import com.aistudio.aethelgard.kxrqzp.ui.theme.CrimsonBoss
import com.aistudio.aethelgard.kxrqzp.ui.theme.DamageCompanion
import com.aistudio.aethelgard.kxrqzp.ui.theme.GothicArtwork
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianVoid
import com.aistudio.aethelgard.kxrqzp.ui.theme.TextPrimary
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

private class PooledParticle {
    var active = false
    var x = 0f
    var y = 0f
    var startX = 0f
    var startY = 0f
    var vx = 0f
    var vy = 0f
    var size = 4f
    var life = 0f
    var maxLife = 1f
    var color = Color.White
    var isCoin = false
    var coinSpin = 0f
}

private class PooledSlash {
    var active = false
    var angleDeg = 0f
    var life = 0f
    var maxLife = 0.28f
    var color = Color.White
    var isHeavy = false
}

private class PooledBolt {
    var active = false
    var startX = 0f
    var startY = 0f
    var progress = 0f
    var color = ArcaneCyan
}

private data class AmbientMote(
    val seedX: Float,
    val seedY: Float,
    val speed: Float,
    val radius: Float,
    val phase: Float,
    val isPrimary: Boolean
)

private const val MAX_PARTICLES_FULL = 72
private const val MAX_PARTICLES_BATTERY = 28
private const val MAX_SLASHES = 6
private const val MAX_BOLTS = 6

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
    reduceFlashes: Boolean = false,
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
    val bossIntroZoom = remember { Animatable(0f) }
    val shockwaveAnim = remember { Animatable(0f) }
    var slowMoRemainingSec by remember { mutableFloatStateOf(0f) }
    var lastHitWasHeavy by remember { mutableLongStateOf(0L) }
    var wasBossPrevious by remember { mutableLongStateOf(0L) }
    var hitLightColor by remember { mutableFloatStateOf(0f) } // 0 = hero accent, 1 = bright crit white-gold

    // Pre-allocated object pools (zero per-frame heap churn)
    val particlePool = remember { Array(MAX_PARTICLES_FULL) { PooledParticle() } }
    val slashPool = remember { Array(MAX_SLASHES) { PooledSlash() } }
    val boltPool = remember { Array(MAX_BOLTS) { PooledBolt() } }
    val reusableSlashPath = remember { Path() }
    val reusableDiamondPath = remember { Path() }
    var vfxTick by remember { mutableLongStateOf(0L) }

    val particleCap = when {
        reduceEffects -> 10
        batterySaver -> MAX_PARTICLES_BATTERY
        else -> MAX_PARTICLES_FULL
    }

    val maxMotes = when {
        reduceEffects -> 0
        batterySaver -> 4
        else -> 24
    }
    val ambientMotes = remember(maxMotes, biome.id) {
        List(maxMotes) {
            AmbientMote(
                seedX = Random.nextFloat(),
                seedY = Random.nextFloat(),
                speed = when (biome.id) {
                    "fire_citadel" -> 0.055f + Random.nextFloat() * 0.06f
                    "frost_crypt" -> 0.025f + Random.nextFloat() * 0.03f
                    else -> 0.02f + Random.nextFloat() * 0.04f
                },
                radius = when (biome.id) {
                    "frost_crypt" -> 2.2f + Random.nextFloat() * 3.8f
                    "astral_abyss" -> 1.8f + Random.nextFloat() * 3.0f
                    else -> 2.0f + Random.nextFloat() * 3.6f
                },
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

    fun spawnParticle(
        x: Float,
        y: Float,
        vx: Float,
        vy: Float,
        size: Float,
        maxLife: Float,
        color: Color,
        isCoin: Boolean = false
    ) {
        var activeCount = 0
        var freeSlot: PooledParticle? = null
        for (i in particlePool.indices) {
            val p = particlePool[i]
            if (p.active) activeCount++ else if (freeSlot == null) freeSlot = p
        }
        if (activeCount >= particleCap || freeSlot == null) return
        freeSlot.active = true
        freeSlot.x = x
        freeSlot.y = y
        freeSlot.startX = x
        freeSlot.startY = y
        freeSlot.vx = vx
        freeSlot.vy = vy
        freeSlot.size = size
        freeSlot.life = 0f
        freeSlot.maxLife = maxLife
        freeSlot.color = color
        freeSlot.isCoin = isCoin
        freeSlot.coinSpin = Random.nextFloat() * 6.28f
    }

    fun spawnSlash(angleDeg: Float, color: Color, isHeavy: Boolean) {
        val slot = slashPool.firstOrNull { !it.active } ?: slashPool.maxByOrNull { it.life } ?: return
        slot.active = true
        slot.angleDeg = angleDeg
        slot.life = 0f
        slot.maxLife = if (isHeavy) 0.30f else 0.24f
        slot.color = color
        slot.isHeavy = isHeavy
    }

    // Track boss stage entry for dramatic camera zoom + lighting shift
    LaunchedEffect(stage, isBoss) {
        if (isBoss) {
            wasBossPrevious = stage
            if (!reduceEffects) {
                bossIntroZoom.snapTo(0f)
                bossIntroZoom.animateTo(1f, tween(340, easing = FastOutSlowInEasing))
                delay(750L)
                bossIntroZoom.animateTo(0f, tween(680, easing = FastOutSlowInEasing))
            }
        } else {
            wasBossPrevious = 0L
        }
    }

    // Pause infinite animations when backgrounded or when reduceEffects is active
    val infinite = rememberInfiniteTransition(label = "gothicStage")
    val breathPhase by if (isAppInForeground && !reduceEffects) {
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(tween(if (batterySaver) 5200 else 3600, easing = LinearEasing)),
            label = "breath"
        )
    } else {
        remember { mutableFloatStateOf(0f) }
    }
    val ambientClock by if (isAppInForeground && !reduceEffects) {
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(if (batterySaver) 16000 else 10000, easing = LinearEasing)),
            label = "ambient"
        )
    } else {
        remember { mutableFloatStateOf(0f) }
    }
    val torchPulse by if (isAppInForeground && !reduceEffects && !reduceFlashes) {
        infinite.animateFloat(
            initialValue = 0.86f,
            targetValue = 1.14f,
            animationSpec = infiniteRepeatable(tween(1550, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "torch"
        )
    } else {
        remember { mutableFloatStateOf(1.0f) }
    }

    LaunchedEffect(resetViewSignal) {
        if (resetViewSignal > 0L) panOffsetX = 0f
    }

    // Hit animations & luminous directional slash VFX
    LaunchedEffect(hitPulseToken) {
        if (hitPulseToken == 0L || !isAppInForeground) return@LaunchedEffect
        val isHeavy = furyActive || (System.currentTimeMillis() - lastHitWasHeavy < 180L)
        val slashColor = if (furyActive) CrimsonBoss else heroAccent
        hitLightColor = if (isHeavy) 1f else 0f
        spawnSlash(lastSlashAngleDeg, slashColor, isHeavy)

        val sparkCount = when {
            reduceEffects -> 2
            batterySaver -> 4
            isHeavy -> 12
            else -> 7
        }
        repeat(sparkCount) {
            spawnParticle(
                x = 0.72f + (Random.nextFloat() - 0.5f) * 0.08f,
                y = 0.46f + (Random.nextFloat() - 0.5f) * 0.10f,
                vx = (Random.nextFloat() - 0.5f) * (if (isHeavy) 0.72f else 0.52f),
                vy = -(0.20f + Random.nextFloat() * 0.36f),
                size = (if (isHeavy) 4.8f else 3.8f) + Random.nextFloat() * 4.5f,
                maxLife = 0.38f + Random.nextFloat() * 0.24f,
                color = if (it % 2 == 0) Color.White else if (Random.nextBoolean()) BrightGold else slashColor
            )
        }

        launch {
            heroLunge.snapTo(0f)
            heroLunge.animateTo(1f, tween(70, easing = FastOutSlowInEasing))
            heroLunge.animateTo(0f, spring(stiffness = 380f, dampingRatio = 0.65f))
        }
        launch {
            enemyRecoil.snapTo(1f)
            enemyRecoil.animateTo(0f, spring(stiffness = 440f, dampingRatio = 0.5f))
        }
        if (!reduceFlashes) {
            launch {
                enemyFlash.snapTo(if (reduceEffects) 0.35f else if (isHeavy) 0.92f else 0.70f)
                enemyFlash.animateTo(0f, tween(165))
            }
        }
        if (!reduceEffects) {
            launch {
                shakeIntensity.snapTo(if (furyActive) 8.5f else 4f)
                shakeIntensity.animateTo(0f, tween(140))
            }
        }
    }

    // Brief hit-stop & heavier screen-shake on crits, counters, and boss strikes
    LaunchedEffect(heavyHitToken) {
        if (heavyHitToken == 0L || reduceEffects || !isAppInForeground) return@LaunchedEffect
        lastHitWasHeavy = System.currentTimeMillis()
        hitLightColor = 1f
        shakeIntensity.snapTo(12.5f)
        delay(40L) // Crisp micro hit-stop
        shakeIntensity.animateTo(0f, tween(210))
    }

    // Enemy slain: 3D coin explosion arcing to gold counter + cinematic slow-mo on boss defeat
    LaunchedEffect(enemySlainToken) {
        if (enemySlainToken == 0L || !isAppInForeground) return@LaunchedEffect
        val killedBoss = wasBossPrevious > 0L && wasBossPrevious % 5L == 0L
        val coinCount = when {
            reduceEffects -> 4
            batterySaver -> 7
            killedBoss -> 22
            else -> 11
        }
        repeat(coinCount) {
            spawnParticle(
                x = 0.72f + (Random.nextFloat() - 0.5f) * 0.12f,
                y = 0.45f,
                vx = (Random.nextFloat() - 0.5f) * 0.70f,
                vy = -(0.32f + Random.nextFloat() * 0.45f),
                size = 7.5f + Random.nextFloat() * 4.5f,
                maxLife = 1.05f + Random.nextFloat() * 0.32f,
                color = BrightGold,
                isCoin = true
            )
        }
        // Impact debris burst
        if (!reduceEffects) {
            repeat(if (killedBoss) 20 else 10) {
                val ang = Random.nextFloat() * 6.28f
                val spd = 0.28f + Random.nextFloat() * 0.55f
                spawnParticle(
                    x = 0.72f,
                    y = 0.46f,
                    vx = cos(ang) * spd,
                    vy = sin(ang) * spd - 0.15f,
                    size = 3.5f + Random.nextFloat() * 5f,
                    maxLife = 0.55f + Random.nextFloat() * 0.35f,
                    color = if (killedBoss) BrightGold else enemyAccent
                )
            }
        }
        if (killedBoss && !reduceEffects) {
            slowMoRemainingSec = 0.28f
            if (!reduceFlashes) {
                launch {
                    shockwaveAnim.snapTo(0.02f)
                    shockwaveAnim.animateTo(1f, tween(520, easing = FastOutSlowInEasing))
                    shockwaveAnim.snapTo(0f)
                }
            }
        }
        launch {
            enemySpawn.snapTo(0f)
            enemySpawn.animateTo(1f, spring(stiffness = 280f, dampingRatio = 0.74f))
        }
    }

    // Periodic companion arcane bolts (paused when backgrounded or reduceEffects)
    LaunchedEffect(unlockedCompanionIds, isAppInForeground, reduceEffects, batterySaver) {
        if (!isAppInForeground || reduceEffects) return@LaunchedEffect
        while (isActive) {
            delay(if (batterySaver) 1700L else 1150L)
            if (unlockedCompanionIds.isNotEmpty()) {
                val free = boltPool.firstOrNull { !it.active }
                if (free != null) {
                    val pickIdx = Random.nextInt(unlockedCompanionIds.size.coerceAtMost(5))
                    val cid = unlockedCompanionIds[pickIdx]
                    free.active = true
                    free.startX = 0.12f + pickIdx * 0.055f
                    free.startY = 0.65f
                    free.progress = 0f
                    free.color = GothicArtwork.companionAccentColor(cid)
                }
            }
        }
    }

    // Zero-allocation VFX simulation loop — paused in background & FPS-limited in battery saver mode
    LaunchedEffect(isAppInForeground, batterySaver) {
        if (!isAppInForeground) return@LaunchedEffect
        var lastNs = withFrameNanos { it }
        while (isActive) {
            if (batterySaver) delay(38L) // ~25 FPS cap
            val nowNs = withFrameNanos { it }
            val rawDt = ((nowNs - lastNs) / 1_000_000_000f).coerceIn(0.001f, 0.06f)
            lastNs = nowNs

            val timeScale = if (slowMoRemainingSec > 0f) {
                slowMoRemainingSec = (slowMoRemainingSec - rawDt).coerceAtLeast(0f)
                0.28f
            } else 1f
            val dt = rawDt * timeScale

            var changed = false
            for (i in particlePool.indices) {
                val p = particlePool[i]
                if (!p.active) continue
                p.life += dt
                if (p.life >= p.maxLife) {
                    p.active = false
                } else if (p.isCoin) {
                    val frac = p.life / p.maxLife
                    p.coinSpin += dt * 11f
                    if (frac < 0.42f) {
                        // Bounce out from slain enemy
                        p.vy += 1.45f * dt
                        p.x += p.vx * dt
                        p.y += p.vy * dt
                        if (p.y > 0.68f) {
                            p.y = 0.68f
                            p.vy = -p.vy * 0.35f
                        }
                    } else {
                        // Magnet arc straight up to top-left Gold counter HUD
                        val pullT = ((frac - 0.42f) / 0.58f).coerceIn(0f, 1f)
                        val ease = pullT * pullT
                        val targetX = 0.19f
                        val targetY = 0.05f
                        p.x += (targetX - p.x) * (ease * 0.24f + 0.04f)
                        p.y += (targetY - p.y) * (ease * 0.26f + 0.04f)
                    }
                } else {
                    p.vy += 0.85f * dt
                    p.x += p.vx * dt
                    p.y += p.vy * dt
                }
                changed = true
            }

            for (i in boltPool.indices) {
                val b = boltPool[i]
                if (!b.active) continue
                b.progress += dt * 2.1f
                if (b.progress >= 1f) {
                    b.active = false
                    spawnParticle(
                        x = 0.72f + (Random.nextFloat() - 0.5f) * 0.05f,
                        y = 0.46f + (Random.nextFloat() - 0.5f) * 0.05f,
                        vx = (Random.nextFloat() - 0.5f) * 0.25f,
                        vy = -0.18f,
                        size = 4.5f,
                        maxLife = 0.30f,
                        color = DamageCompanion
                    )
                }
                changed = true
            }

            for (i in slashPool.indices) {
                val s = slashPool[i]
                if (!s.active) continue
                s.life += dt
                if (s.life >= s.maxLife) s.active = false
                changed = true
            }
            if (changed) vfxTick++
        }
    }

    val shakeX = if (!reduceEffects && shakeIntensity.value > 0.2f) {
        sin(breathPhase * 24f) * shakeIntensity.value
    } else 0f
    val cameraZoom = if (reduceEffects) 1.04f else 1.12f + bossIntroZoom.value * 0.09f + sin(breathPhase * 0.35f) * 0.012f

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
                        panOffsetX = (panOffsetX + dragAmount.x * 0.30f).coerceIn(-56f, 56f)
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
            isBoss && compact -> 160.dp
            isBoss -> 216.dp
            compact -> 138.dp
            else -> 184.dp
        }

        // Layer 1: Dedicated Biome WebP Backdrop with parallax pan & boss intro zoom
        Image(
            painter = painterResource(id = GothicArtwork.biomeBackdropDrawable(biome.id)),
            contentDescription = stringResource(R.string.cd_arena_backdrop),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = cameraZoom
                    scaleY = cameraZoom
                    translationX = panOffsetX * 0.38f + shakeX * 0.45f
                }
        )

        // Layer 2: Biome Atmospheric Wash, Depth Fog & Boss Arena Lighting Shift
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawRect(color = biomeTint.copy(alpha = if (isBoss) biome.tintAlpha + 0.10f else biome.tintAlpha))
            if (isBoss) {
                drawRect(color = enemyAccent.copy(alpha = 0.11f * torchPulse))
            }

            // Drifting soft depth fog bands (parallax layer 0.60x)
            if (!reduceEffects) {
                val fogShift = panOffsetX * 0.60f + sin(ambientClock * 6.28f) * w * 0.04f
                drawOval(
                    color = biomeAccent.copy(alpha = 0.08f),
                    topLeft = Offset(fogShift - w * 0.15f, h * 0.56f),
                    size = Size(w * 0.90f, h * 0.28f)
                )
                drawOval(
                    color = biomeSecondary.copy(alpha = 0.07f),
                    topLeft = Offset(-fogShift + w * 0.22f, h * 0.60f),
                    size = Size(w * 0.92f, h * 0.26f)
                )
            }

            // Top/bottom atmospheric vignette keeping HUD text razor legible
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        ObsidianVoid.copy(alpha = 0.78f),
                        Color.Transparent,
                        ObsidianVoid.copy(alpha = 0.32f),
                        ObsidianVoid.copy(alpha = 0.94f)
                    )
                )
            )

            // Twin atmospheric rim-lights (hero side & enemy side)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        biomeAccent.copy(alpha = 0.24f * torchPulse),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.22f + panOffsetX * 0.5f, h * 0.50f),
                    radius = size.minDimension * 0.44f
                ),
                radius = size.minDimension * 0.44f,
                center = Offset(w * 0.22f + panOffsetX * 0.5f, h * 0.50f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        (if (furyActive || bossTelegraphActive || isBoss) enemyAccent else biomeSecondary).copy(alpha = (if (isBoss) 0.34f else 0.22f) * torchPulse),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.78f + panOffsetX * 0.5f, h * 0.48f),
                    radius = size.minDimension * 0.48f
                ),
                radius = size.minDimension * 0.48f,
                center = Offset(w * 0.78f + panOffsetX * 0.5f, h * 0.48f)
            )
            if ((goldRainActive || dailyGoldActive) && !reduceFlashes) {
                drawRect(color = BrightGold.copy(alpha = 0.08f * torchPulse))
            }
            if (furyActive && !reduceFlashes) {
                drawRect(color = CrimsonBoss.copy(alpha = 0.09f * torchPulse))
            }
        }

        // Layer 3: Foreground Combat Stage — Hero, Companions, Enemy/Boss (parallax 0.85x)
        Row(
            modifier = Modifier
                .align(Alignment.Center)
                .widthIn(max = 760.dp)
                .fillMaxWidth()
                .offset { IntOffset((shakeX + panOffsetX * 0.22f).roundToInt(), (-10).dp.roundToPx()) }
                .graphicsLayer {
                    val stageZoom = 1f + bossIntroZoom.value * 0.06f
                    scaleX = stageZoom
                    scaleY = stageZoom
                }
                .padding(horizontal = if (compact) 14.dp else 28.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Gothic Hero & Companion Medallions with soft contact shadows
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val heroBobDp = if (reduceEffects) 0f else sin(breathPhase) * 4f
                val heroOffsetX = heroLunge.value * 44f
                val heroTilt = if (reduceEffects) 0f else heroLunge.value * 7f

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .offset { IntOffset(heroOffsetX.roundToInt(), heroBobDp.dp.roundToPx()) }
                        .graphicsLayer { rotationZ = heroTilt }
                        .drawBehind {
                            drawOval(
                                brush = Brush.radialGradient(
                                    colors = listOf(Color.Black.copy(alpha = 0.65f), Color.Transparent),
                                    center = Offset(size.width * 0.5f, size.height * 0.99f),
                                    radius = size.width * 0.52f
                                ),
                                topLeft = Offset(size.width * 0.02f, size.height * 0.88f),
                                size = Size(size.width * 0.96f, size.height * 0.22f)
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
                            width = if (furyActive) 3.dp else 2.4.dp,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    if (furyActive) CrimsonBoss else BrightGold,
                                    heroAccent,
                                    AntiqueBrass.copy(alpha = 0.6f)
                                )
                            )
                        ),
                        shadowElevation = 14.dp,
                        modifier = Modifier.size(heroCardSize)
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Image(
                                painter = painterResource(id = GothicArtwork.heroDrawable(heroClass)),
                                contentDescription = "$heroName — ${stringResource(heroClass.nameRes)}",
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
                                                ObsidianVoid.copy(alpha = 0.64f)
                                            )
                                        )
                                    )
                            )
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = ObsidianVoid.copy(alpha = 0.86f),
                                border = BorderStroke(1.dp, heroAccent.copy(alpha = 0.8f)),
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
                            Box(
                                modifier = Modifier
                                    .offset(y = compBob.dp)
                                    .drawBehind {
                                        drawOval(
                                            color = Color.Black.copy(alpha = 0.55f),
                                            topLeft = Offset(size.width * 0.1f, size.height * 0.88f),
                                            size = Size(size.width * 0.8f, size.height * 0.22f)
                                        )
                                    }
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = ObsidianVoid,
                                    border = BorderStroke(1.8.dp, compAccent),
                                    shadowElevation = 6.dp,
                                    modifier = Modifier.size(if (compact) 32.dp else 38.dp)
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
            }

            // Right: Gothic Enemy / Boss with soft contact shadow & hit flash
            val enemyBobDp = if (reduceEffects) 0f else sin(breathPhase + 1.4f) * (if (isBoss) 5.5f else 4f)
            val enemyOffsetX = enemyRecoil.value * 26f
            val enemyScale = (0.72f + enemySpawn.value * 0.28f) * (1f + enemyRecoil.value * 0.06f)
            val isShieldActive = isBoss && bossShieldRemainingSec > 0f

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .offset { IntOffset(enemyOffsetX.roundToInt(), enemyBobDp.dp.roundToPx()) }
                    .scale(enemyScale)
                    .alpha(enemySpawn.value.coerceIn(0f, 1f))
                    .drawBehind {
                        drawOval(
                            brush = Brush.radialGradient(
                                colors = listOf(Color.Black.copy(alpha = 0.72f), Color.Transparent),
                                center = Offset(size.width * 0.5f, size.height * 0.99f),
                                radius = size.width * 0.54f
                            ),
                            topLeft = Offset(0f, size.height * 0.88f),
                            size = Size(size.width, size.height * 0.24f)
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    (if (isShieldActive) ArcaneCyan else enemyAccent).copy(
                                        alpha = if (bossTelegraphActive || isShieldActive) 0.76f else 0.44f * torchPulse
                                    ),
                                    Color.Transparent
                                )
                            ),
                            radius = size.maxDimension * (if (bossTelegraphActive) 0.82f else 0.70f)
                        )
                        if (isBoss && bossTelegraphActive) {
                            val r = size.maxDimension * (0.48f + bossTelegraphProgress * 0.34f)
                            drawCircle(
                                color = CrimsonBoss.copy(alpha = 0.92f),
                                radius = r,
                                style = Stroke(width = 6f)
                            )
                            drawCircle(
                                color = BrightGold.copy(alpha = 0.80f),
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
                                enemyAccent.copy(alpha = 0.58f),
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
                        if (!reduceFlashes && enemyFlash.value > 0.02f) {
                            val flashTint = if (hitLightColor > 0.5f) Color.White else BrightGold
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(flashTint.copy(alpha = enemyFlash.value * 0.62f))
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
                                            ObsidianVoid.copy(alpha = 0.64f)
                                        )
                                    )
                                )
                        )
                        if (isBoss) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isShieldActive) ArcaneCyan.copy(alpha = 0.94f) else Color(bossModifier.badgeColorHex).copy(alpha = 0.94f),
                                border = BorderStroke(1.dp, BrightGold.copy(alpha = 0.85f)),
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(top = 8.dp)
                            ) {
                                Text(
                                    text = if (isShieldActive) {
                                        stringResource(R.string.stage_shield_badge, String.format(Locale.US, "%.1f", bossShieldRemainingSec))
                                    } else if (bossModifier == BossModifier.NONE) {
                                        stringResource(R.string.stage_boss_guardian_badge)
                                    } else {
                                        stringResource(R.string.stage_boss_mod_badge, stringResource(bossModifier.nameRes).uppercase())
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.5.sp
                                    ),
                                    color = ObsidianVoid,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = ObsidianVoid.copy(alpha = 0.86f),
                            border = BorderStroke(1.dp, enemyAccent.copy(alpha = 0.78f)),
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

        // Layer 4: Zero-Allocation Ambient Biome Particles, Companion Bolts, Slash Trails, 3D Coins & Shockwave
        Canvas(modifier = Modifier.fillMaxSize()) {
            val tick = vfxTick
            val w = size.width
            val h = size.height

            // Biome-specific ambient particles
            for (i in ambientMotes.indices) {
                val m = ambientMotes[i]
                val falling = biome.id == "frost_crypt"
                val rawY = if (falling) m.seedY + ambientClock * m.speed * 10f else m.seedY - ambientClock * m.speed * 10f
                var yNorm = rawY % 1f
                if (yNorm < 0f) yNorm += 1f
                val swayAmp = if (biome.id == "whisper_forest" || biome.id == "frost_crypt") 0.045f else 0.024f
                val xNorm = (m.seedX + sin(ambientClock * 6.28f + m.phase) * swayAmp + panOffsetX * 0.0012f).coerceIn(0f, 1f)
                val alpha = (sin(yNorm * PI).toFloat() * 0.62f).coerceIn(0f, 0.62f)
                val col = when {
                    goldRainActive || dailyGoldActive -> BrightGold
                    m.isPrimary -> biomeAccent
                    else -> biomeSecondary
                }.copy(alpha = alpha)
                val cx = xNorm * w
                val cy = yNorm * h

                when (biome.id) {
                    "obsidian_ruins", "astral_abyss" -> {
                        reusableDiamondPath.reset()
                        reusableDiamondPath.moveTo(cx, cy - m.radius * 1.4f)
                        reusableDiamondPath.lineTo(cx + m.radius, cy)
                        reusableDiamondPath.lineTo(cx, cy + m.radius * 1.4f)
                        reusableDiamondPath.lineTo(cx - m.radius, cy)
                        reusableDiamondPath.close()
                        drawPath(reusableDiamondPath, color = col)
                    }
                    "frost_crypt" -> {
                        drawCircle(color = Color.White.copy(alpha = alpha * 0.85f), radius = m.radius * 0.7f, center = Offset(cx, cy))
                        drawCircle(color = col, radius = m.radius * 1.45f, center = Offset(cx, cy), style = Stroke(width = 1.2f))
                    }
                    else -> {
                        drawCircle(color = col, radius = m.radius, center = Offset(cx, cy))
                    }
                }
            }

            // Companion arcane bolts
            for (i in boltPool.indices) {
                val b = boltPool[i]
                if (!b.active) continue
                val bx = (b.startX + (0.72f - b.startX) * b.progress) * w
                val by = (b.startY + (0.45f - b.startY) * b.progress - sin(b.progress * PI).toFloat() * 0.14f) * h
                drawCircle(color = b.color.copy(alpha = 0.40f), radius = 19f, center = Offset(bx, by))
                drawCircle(color = Color.White, radius = 6f, center = Offset(bx, by))
            }

            // Dynamic brief impact point-light on hit/crit
            if (!reduceEffects && !reduceFlashes && enemyFlash.value > 0.05f) {
                val flareCenter = Offset(w * 0.72f, h * 0.46f)
                val flareRadius = (if (hitLightColor > 0.5f || furyActive) 210f else 145f) * (0.65f + enemyFlash.value * 0.6f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = enemyFlash.value * 0.60f),
                            (if (furyActive) CrimsonBoss else BrightGold).copy(alpha = enemyFlash.value * 0.34f),
                            Color.Transparent
                        ),
                        center = flareCenter,
                        radius = flareRadius
                    ),
                    radius = flareRadius,
                    center = flareCenter
                )
            }

            // Boss kill expanding golden shockwave ring
            if (!reduceFlashes && shockwaveAnim.value > 0.01f) {
                val waveT = shockwaveAnim.value
                val waveAlpha = (1f - waveT).coerceIn(0f, 1f)
                val waveCenter = Offset(w * 0.72f, h * 0.46f)
                drawCircle(
                    color = BrightGold.copy(alpha = waveAlpha * 0.85f),
                    radius = size.minDimension * (0.14f + waveT * 0.72f),
                    center = waveCenter,
                    style = Stroke(width = 16f * waveAlpha)
                )
                drawCircle(
                    color = Color.White.copy(alpha = waveAlpha * 0.90f),
                    radius = size.minDimension * (0.10f + waveT * 0.55f),
                    center = waveCenter,
                    style = Stroke(width = 6f * waveAlpha)
                )
            }

            // Directional luminous crescent slashes (reusing single Path)
            for (i in slashPool.indices) {
                val s = slashPool[i]
                if (!s.active) continue
                val t = (s.life / s.maxLife).coerceIn(0f, 1f)
                val alpha = (1f - t).coerceIn(0f, 1f)
                val cx = w * 0.72f
                val cy = h * 0.46f
                val arcLen = (if (s.isHeavy) 250f else 185f) * (0.85f + t * 0.45f)
                val thickness = (if (s.isHeavy) 28f else 18f) * alpha

                rotate(degrees = s.angleDeg, pivot = Offset(cx, cy)) {
                    reusableSlashPath.reset()
                    reusableSlashPath.moveTo(cx - arcLen * 0.62f, cy + arcLen * 0.25f)
                    reusableSlashPath.quadraticTo(cx, cy - arcLen * 0.38f, cx + arcLen * 0.66f, cy + arcLen * 0.12f)
                    drawPath(
                        path = reusableSlashPath,
                        color = s.color.copy(alpha = alpha * 0.45f),
                        style = Stroke(width = thickness * 1.65f, cap = StrokeCap.Round)
                    )
                    drawPath(
                        path = reusableSlashPath,
                        color = s.color.copy(alpha = alpha * 0.90f),
                        style = Stroke(width = thickness, cap = StrokeCap.Round)
                    )
                    drawPath(
                        path = reusableSlashPath,
                        color = Color.White.copy(alpha = alpha),
                        style = Stroke(width = thickness * 0.34f, cap = StrokeCap.Round)
                    )
                    // Leading tip glint
                    drawCircle(
                        color = Color.White.copy(alpha = alpha),
                        radius = (thickness * 0.48f).coerceAtLeast(2f),
                        center = Offset(cx + arcLen * 0.66f, cy + arcLen * 0.12f)
                    )
                }
            }

            // Pooled hit sparks & 3D-shaded tumbling gold coins
            for (i in particlePool.indices) {
                val p = particlePool[i]
                if (!p.active) continue
                val alpha = (1f - p.life / p.maxLife).coerceIn(0f, 1f)
                val px = p.x * w
                val py = p.y * h
                if (p.isCoin) {
                    val spinW = (p.size * (0.45f + 0.55f * kotlin.math.abs(cos(p.coinSpin)))).coerceAtLeast(2.5f)
                    val coinH = p.size
                    // Outer bronze rim
                    drawOval(
                        color = Color(0xFFB45309).copy(alpha = alpha),
                        topLeft = Offset(px - spinW - 1.5f, py - coinH - 1.5f),
                        size = Size((spinW + 1.5f) * 2f, (coinH + 1.5f) * 2f)
                    )
                    // Gold coin body
                    drawOval(
                        color = BrightGold.copy(alpha = alpha),
                        topLeft = Offset(px - spinW, py - coinH),
                        size = Size(spinW * 2f, coinH * 2f)
                    )
                    // Specular highlight ridge
                    drawOval(
                        color = Color.White.copy(alpha = alpha * 0.65f),
                        topLeft = Offset(px - spinW * 0.45f, py - coinH * 0.62f),
                        size = Size(spinW * 0.7f, coinH * 0.55f)
                    )
                } else {
                    drawCircle(color = p.color.copy(alpha = alpha), radius = p.size, center = Offset(px, py))
                }
            }
            if (tick < 0L) Unit
        }
    }
}
