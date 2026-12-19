package com.aistudio.aethelgard.kxrqzp.ui.arena3d

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import com.aistudio.aethelgard.kxrqzp.data.model.HeroClass
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

data class ArenaRenderState(
    val stage: Long = 1L,
    val isBoss: Boolean = false,
    val heroClass: HeroClass = HeroClass.VANGUARD,
    val activeCompanions: Int = 1,
    val furyActive: Boolean = false,
    val goldRainActive: Boolean = false,
    val bossTelegraphActive: Boolean = false,
    val bossTelegraphProgress: Float = 0f,
    val hitPulseToken: Long = 0L,
    val enemySlainToken: Long = 0L,
    val lastSlashAngleDeg: Float = 35f
)

private data class Particle3D(
    var active: Boolean = false,
    var x: Float = 0f,
    var y: Float = 0f,
    var z: Float = 0f,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var vz: Float = 0f,
    var scale: Float = 0.1f,
    var rotY: Float = 0f,
    var life: Float = 0f,
    var maxLife: Float = 1f,
    var r: Float = 1f,
    var g: Float = 0.8f,
    var b: Float = 0.2f,
    var isCoin: Boolean = false
)

private data class SlashWave3D(
    var active: Boolean = false,
    var x: Float = 0f,
    var y: Float = 1.2f,
    var z: Float = 0f,
    var angleDeg: Float = 35f,
    var life: Float = 0f,
    var maxLife: Float = 0.28f,
    var r: Float = 1f,
    var g: Float = 0.85f,
    var b: Float = 0.35f
)

private data class CompanionBolt3D(
    var active: Boolean = false,
    var startX: Float = -2.2f,
    var startY: Float = 1.8f,
    var startZ: Float = 0f,
    var progress: Float = 0f,
    var r: Float = 0.22f,
    var g: Float = 0.74f,
    var b: Float = 0.97f
)

class Arena3DRenderer : GLSurfaceView.Renderer {

    @Volatile
    var state: ArenaRenderState = ArenaRenderState()

    private lateinit var shader: ArenaShader
    private lateinit var cubeMesh: GlMesh
    private lateinit var crystalMesh: GlMesh
    private lateinit var bladeMesh: GlMesh
    private lateinit var planeMesh: GlMesh
    private lateinit var arenaRingMesh: GlMesh
    private lateinit var slashArcMesh: GlMesh

    private val projMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val vpMatrix = FloatArray(16)
    private val modelMatrix = FloatArray(16)
    private val mvpMatrix = FloatArray(16)

    private var lastFrameNs = System.nanoTime()
    private var elapsedSec = 0f

    // Camera orbit & trauma shake
    @Volatile
    private var targetYawDeg = 12f
    @Volatile
    private var targetPitchDeg = 24f
    private var currentYawDeg = 12f
    private var currentPitchDeg = 24f
    private var cameraShake = 0f

    // Combat animation state
    private var lastSeenHitToken = 0L
    private var lastSeenSlainToken = 0L
    private var heroAttackTimer = 0f
    private var autoSwingTimer = 0f
    private var companionBoltTimer = 0f
    private var enemyHitFlash = 0f
    private var enemyRecoil = 0f
    private var enemySpawnDrop = 0f

    private val particles = Array(64) { Particle3D() }
    private val slashWaves = Array(6) { SlashWave3D() }
    private val bolts = Array(6) { CompanionBolt3D() }

    fun addCameraOrbit(deltaYawDeg: Float, deltaPitchDeg: Float) {
        targetYawDeg = (targetYawDeg + deltaYawDeg).coerceIn(-55f, 55f)
        targetPitchDeg = (targetPitchDeg + deltaPitchDeg).coerceIn(12f, 44f)
    }

    fun resetCameraOrbit() {
        targetYawDeg = 12f
        targetPitchDeg = 24f
    }

    override fun onSurfaceCreated(unused: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0.043f, 0.051f, 0.090f, 1.0f)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)

        shader = ArenaShader()
        cubeMesh = GlMesh.createCube()
        crystalMesh = GlMesh.createOctahedron()
        bladeMesh = GlMesh.createBlade()
        planeMesh = GlMesh.createPlane()
        arenaRingMesh = GlMesh.createRing(innerRadius = 2.6f, outerRadius = 2.9f, segments = 48)
        slashArcMesh = GlMesh.createRing(innerRadius = 0.75f, outerRadius = 1.45f, segments = 20, arcDegrees = 135f)
        lastFrameNs = System.nanoTime()
    }

    override fun onSurfaceChanged(unused: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
        val ratio = width.toFloat() / height.coerceAtLeast(1).toFloat()
        Matrix.perspectiveM(projMatrix, 0, 46f, ratio, 0.5f, 50f)
    }

    override fun onDrawFrame(unused: GL10?) {
        val nowNs = System.nanoTime()
        val dt = ((nowNs - lastFrameNs) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
        lastFrameNs = nowNs
        elapsedSec += dt

        val snap = state
        updateCombatEvents(snap, dt)
        updateVfx(dt)

        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        GLES20.glUseProgram(shader.programId)

        // Smooth camera orbit + idle sway + impact shake
        currentYawDeg += (targetYawDeg - currentYawDeg) * (dt * 7f).coerceAtMost(1f)
        currentPitchDeg += (targetPitchDeg - currentPitchDeg) * (dt * 7f).coerceAtMost(1f)
        val idleSway = sin(elapsedSec * 0.45f) * 2.5f
        val yawRad = ((currentYawDeg + idleSway) * PI / 180.0).toFloat()
        val pitchRad = (currentPitchDeg * PI / 180.0).toFloat()
        val camDist = 8.4f

        val shakeX = if (cameraShake > 0.005f) (Random.nextFloat() - 0.5f) * cameraShake else 0f
        val shakeY = if (cameraShake > 0.005f) (Random.nextFloat() - 0.5f) * cameraShake else 0f
        val camX = sin(yawRad) * cos(pitchRad) * camDist + shakeX
        val camY = sin(pitchRad) * camDist + 0.5f + shakeY
        val camZ = cos(yawRad) * cos(pitchRad) * camDist

        Matrix.setLookAtM(viewMatrix, 0, camX, camY, camZ, 0f, 1.05f, 0f, 0f, 1f, 0f)
        Matrix.multiplyMM(vpMatrix, 0, projMatrix, 0, viewMatrix, 0)

        GLES20.glUniform3f(shader.uCameraPos, camX, camY, camZ)
        GLES20.glUniform3f(shader.uLightDir, -0.45f, 0.85f, 0.55f)

        drawEnvironment(snap)
        drawHero(snap)
        drawCompanions(snap)
        drawEnemy(snap)
        drawVfx()
    }

    private fun updateCombatEvents(snap: ArenaRenderState, dt: Float) {
        if (snap.hitPulseToken != lastSeenHitToken) {
            lastSeenHitToken = snap.hitPulseToken
            heroAttackTimer = 0.28f
            enemyHitFlash = 1.0f
            enemyRecoil = 0.42f
            cameraShake = if (snap.furyActive) 0.24f else 0.14f
            spawnSlashWave(snap.lastSlashAngleDeg, snap.furyActive)
            spawnBurstParticles(1.75f, if (snap.isBoss) 1.5f else 1.05f, 0f, 10, snap.furyActive)
        }

        if (snap.enemySlainToken != lastSeenSlainToken) {
            lastSeenSlainToken = snap.enemySlainToken
            enemySpawnDrop = 1.0f
            cameraShake = 0.32f
            spawnCoinFountain(1.75f, 1.0f, 0f, if (snap.isBoss) 18 else 10)
        }

        // Periodic auto-attack animation from hero & companions
        autoSwingTimer += dt
        if (autoSwingTimer >= (if (snap.furyActive) 0.65f else 1.25f)) {
            autoSwingTimer = 0f
            if (heroAttackTimer <= 0f) {
                heroAttackTimer = 0.22f
                enemyHitFlash = 0.45f
                enemyRecoil = 0.16f
            }
        }

        companionBoltTimer += dt
        if (snap.activeCompanions > 0 && companionBoltTimer >= 0.45f) {
            companionBoltTimer = 0f
            spawnCompanionBolt(snap.activeCompanions)
        }

        heroAttackTimer = (heroAttackTimer - dt).coerceAtLeast(0f)
        enemyHitFlash = (enemyHitFlash - dt * 4.5f).coerceAtLeast(0f)
        enemyRecoil = (enemyRecoil - dt * 3.2f).coerceAtLeast(0f)
        enemySpawnDrop = (enemySpawnDrop - dt * 3.5f).coerceAtLeast(0f)
        cameraShake = (cameraShake - dt * 1.4f).coerceAtLeast(0f)
    }

    private fun updateVfx(dt: Float) {
        for (p in particles) {
            if (!p.active) continue
            p.life += dt
            if (p.life >= p.maxLife) {
                p.active = false
                continue
            }
            p.vy -= 12f * dt
            p.x += p.vx * dt
            p.y += p.vy * dt
            p.z += p.vz * dt
            p.rotY += 360f * dt
            if (p.y < 0.08f) {
                p.y = 0.08f
                p.vy = -p.vy * 0.45f
                p.vx *= 0.78f
                p.vz *= 0.78f
            }
        }

        for (s in slashWaves) {
            if (!s.active) continue
            s.life += dt
            if (s.life >= s.maxLife) {
                s.active = false
            }
        }

        for (b in bolts) {
            if (!b.active) continue
            b.progress += dt * 3.2f
            if (b.progress >= 1f) {
                b.active = false
                spawnBurstParticles(1.75f, 1.0f, 0f, 3, false)
            }
        }
    }

    private fun drawEnvironment(snap: ArenaRenderState) {
        // Checkered 3D Obsidian Dungeon Floor
        for (ix in -3..3) {
            for (iz in -2..2) {
                val isLight = (ix + iz) % 2 == 0
                val r = if (isLight) 0.105f else 0.068f
                val g = if (isLight) 0.130f else 0.082f
                val b = if (isLight) 0.215f else 0.145f
                drawPart(
                    mesh = cubeMesh,
                    x = ix * 1.65f,
                    y = -0.10f,
                    z = iz * 1.65f,
                    sx = 1.60f,
                    sy = 0.20f,
                    sz = 1.60f,
                    r = r,
                    g = g,
                    b = b,
                    emissive = 0.0f
                )
            }
        }

        // Rotating Glowing Arcane Arena Sigil Ring on floor
        val sigilColor = when {
            snap.bossTelegraphActive -> Triple(0.96f, 0.24f, 0.37f)
            snap.goldRainActive -> Triple(0.96f, 0.72f, 0.25f)
            snap.furyActive -> Triple(0.96f, 0.30f, 0.35f)
            else -> Triple(0.22f, 0.74f, 0.97f)
        }
        drawPart(
            mesh = arenaRingMesh,
            x = 0f,
            y = 0.02f,
            z = 0f,
            sx = 1.0f,
            sy = 1.0f,
            sz = 1.0f,
            rotY = elapsedSec * 18f,
            r = sigilColor.first,
            g = sigilColor.second,
            b = sigilColor.third,
            emissive = 0.65f,
            alpha = 0.55f
        )

        // Boss Telegraph Expanding Danger Ring around Boss
        if (snap.isBoss && snap.bossTelegraphActive) {
            val scale = 0.55f + snap.bossTelegraphProgress * 0.9f
            drawPart(
                mesh = arenaRingMesh,
                x = 1.75f,
                y = 0.04f,
                z = 0f,
                sx = scale,
                sy = 1f,
                sz = scale,
                rotY = -elapsedSec * 90f,
                r = 0.96f,
                g = 0.20f,
                b = 0.32f,
                emissive = 0.95f,
                alpha = 0.85f
            )
        }

        // 4 Ancient Runic Pillars framing the 3D Arena
        val pillarCoords = listOf(
            -4.4f to -3.0f,
            4.4f to -3.0f,
            -4.4f to 3.0f,
            4.4f to 3.0f
        )
        for ((idx, coord) in pillarCoords.withIndex()) {
            val (px, pz) = coord
            drawPart(cubeMesh, px, 1.3f, pz, 0.65f, 2.6f, 0.65f, r = 0.14f, g = 0.17f, b = 0.28f)
            drawPart(cubeMesh, px, 2.65f, pz, 0.82f, 0.22f, 0.82f, r = 0.22f, g = 0.26f, b = 0.40f)
            // Floating glowing crystal atop each pillar
            val bob = sin(elapsedSec * 2.2f + idx * 1.4f) * 0.14f
            drawPart(
                mesh = crystalMesh,
                x = px,
                y = 3.25f + bob,
                z = pz,
                sx = 0.42f,
                sy = 0.56f,
                sz = 0.42f,
                rotY = elapsedSec * 55f + idx * 45f,
                r = if (snap.isBoss) 0.96f else 0.96f,
                g = if (snap.isBoss) 0.26f else 0.72f,
                b = if (snap.isBoss) 0.38f else 0.25f,
                emissive = 0.85f
            )
        }
    }

    private data class HeroPalette(
        val armorR: Float,
        val armorG: Float,
        val armorB: Float,
        val accentR: Float,
        val accentG: Float,
        val accentB: Float
    )

    private fun drawHero(snap: ArenaRenderState) {
        val lungeProgress = if (heroAttackTimer > 0f) sin((heroAttackTimer / 0.28f) * PI).toFloat() else 0f
        val heroX = -1.75f + lungeProgress * 1.35f
        val breath = sin(elapsedSec * 3.1f) * 0.04f

        val palette = when (snap.heroClass) {
            HeroClass.VANGUARD -> HeroPalette(0.24f, 0.34f, 0.58f, 0.96f, 0.72f, 0.25f)
            HeroClass.ARCANIST -> HeroPalette(0.22f, 0.20f, 0.52f, 0.22f, 0.78f, 0.98f)
            HeroClass.BERSERKER -> HeroPalette(0.48f, 0.14f, 0.20f, 0.98f, 0.35f, 0.25f)
            HeroClass.SHADOW -> HeroPalette(0.18f, 0.18f, 0.26f, 0.68f, 0.35f, 0.96f)
            HeroClass.PALADIN -> HeroPalette(0.85f, 0.82f, 0.74f, 0.98f, 0.80f, 0.28f)
        }
        val armorR = palette.armorR
        val armorG = palette.armorG
        val armorB = palette.armorB
        val accentR = palette.accentR
        val accentG = palette.accentG
        val accentB = palette.accentB

        // Ground shadow disc
        drawPart(planeMesh, heroX, 0.015f, 0f, 1.15f, 1f, 1.15f, r = 0.01f, g = 0.01f, b = 0.02f, alpha = 0.55f)

        // Legs
        drawPart(cubeMesh, heroX - 0.14f, 0.32f, -0.14f, 0.20f, 0.62f, 0.20f, r = armorR * 0.7f, g = armorG * 0.7f, b = armorB * 0.7f)
        drawPart(cubeMesh, heroX + 0.14f, 0.32f, 0.14f, 0.20f, 0.62f, 0.20f, r = armorR * 0.7f, g = armorG * 0.7f, b = armorB * 0.7f)

        // Torso Armor
        val torsoY = 0.92f + breath
        drawPart(cubeMesh, heroX, torsoY, 0f, 0.58f, 0.68f, 0.42f, r = armorR, g = armorG, b = armorB)
        // Chest Emblem
        drawPart(cubeMesh, heroX + 0.29f, torsoY + 0.05f, 0f, 0.06f, 0.28f, 0.22f, r = accentR, g = accentG, b = accentB, emissive = 0.6f)

        // Pauldrons
        drawPart(cubeMesh, heroX, torsoY + 0.26f, -0.34f, 0.34f, 0.26f, 0.28f, r = accentR, g = accentG, b = accentB)
        drawPart(cubeMesh, heroX, torsoY + 0.26f, 0.34f, 0.34f, 0.26f, 0.28f, r = accentR, g = accentG, b = accentB)

        // Flowing Cape behind Hero
        val capeTilt = -18f - lungeProgress * 28f + sin(elapsedSec * 4.2f) * 6f
        drawPart(
            mesh = cubeMesh,
            x = heroX - 0.32f,
            y = torsoY - 0.12f,
            z = 0f,
            sx = 0.08f,
            sy = 0.78f,
            sz = 0.54f,
            rotZ = capeTilt,
            r = accentR * 0.6f,
            g = accentG * 0.3f,
            b = accentB * 0.4f
        )

        // Helmet & Visor
        val headY = torsoY + 0.56f
        drawPart(cubeMesh, heroX, headY, 0f, 0.42f, 0.42f, 0.40f, r = armorR, g = armorG, b = armorB)
        drawPart(cubeMesh, heroX + 0.20f, headY + 0.02f, 0f, 0.08f, 0.10f, 0.30f, r = accentR, g = accentG, b = accentB, emissive = 0.9f)
        // Helm Crest
        drawPart(bladeMesh, heroX - 0.02f, headY + 0.20f, 0f, 0.35f, 0.35f, 0.35f, rotZ = 18f, r = accentR, g = accentG, b = accentB, emissive = 0.5f)

        // Shield on left arm
        drawPart(cubeMesh, heroX + 0.25f, torsoY - 0.02f, -0.38f, 0.12f, 0.56f, 0.44f, rotY = -18f, r = armorR, g = armorG, b = armorB)
        drawPart(crystalMesh, heroX + 0.31f, torsoY - 0.02f, -0.38f, 0.16f, 0.22f, 0.16f, r = accentR, g = accentG, b = accentB, emissive = 0.7f)

        // 3D Runic Greatsword (animated swing!)
        val swingAngle = -28f - lungeProgress * 105f
        val swordX = heroX + 0.42f + lungeProgress * 0.3f
        val swordY = torsoY + 0.12f
        val swordZ = 0.36f
        drawPart(
            mesh = bladeMesh,
            x = swordX,
            y = swordY,
            z = swordZ,
            sx = 0.85f,
            sy = 1.38f,
            sz = 0.85f,
            rotZ = swingAngle,
            r = if (snap.furyActive) 1.0f else accentR,
            g = if (snap.furyActive) 0.32f else accentG,
            b = if (snap.furyActive) 0.25f else accentB,
            emissive = if (snap.furyActive) 0.95f else 0.75f
        )
    }

    private fun drawCompanions(snap: ArenaRenderState) {
        val count = snap.activeCompanions.coerceIn(0, 5)
        for (i in 0 until count) {
            val angle = elapsedSec * 1.4f + i * (2f * PI.toFloat() / count.coerceAtLeast(1))
            val cx = -2.2f + cos(angle) * 0.95f
            val cy = 1.65f + sin(elapsedSec * 2.8f + i) * 0.18f
            val cz = sin(angle) * 0.95f
            drawPart(
                mesh = crystalMesh,
                x = cx,
                y = cy,
                z = cz,
                sx = 0.28f,
                sy = 0.42f,
                sz = 0.28f,
                rotY = elapsedSec * 120f,
                r = 0.22f,
                g = 0.76f,
                b = 0.98f,
                emissive = 0.9f
            )
        }
    }

    private fun drawEnemy(snap: ArenaRenderState) {
        val ex = 1.75f + enemyRecoil * 0.75f
        val dropY = enemySpawnDrop * 2.4f
        val flash = enemyHitFlash
        val bob = sin(elapsedSec * 2.6f) * 0.08f

        // Shadow under enemy
        drawPart(planeMesh, ex, 0.015f, 0f, if (snap.isBoss) 2.2f else 1.25f, 1f, if (snap.isBoss) 2.2f else 1.25f, r = 0.01f, g = 0.01f, b = 0.02f, alpha = 0.6f)

        if (snap.isBoss) {
            // Colossal 3D Shadow Dragon Boss
            val scale = 1.45f
            val bodyY = 1.28f + bob + dropY
            // Torso & Magma Core
            drawPart(cubeMesh, ex, bodyY, 0f, 0.95f * scale, 1.05f * scale, 0.85f * scale, r = 0.18f, g = 0.11f, b = 0.22f, hitFlash = flash)
            drawPart(crystalMesh, ex - 0.48f * scale, bodyY + 0.05f, 0f, 0.42f * scale, 0.56f * scale, 0.42f * scale, rotY = elapsedSec * 70f, r = 0.98f, g = 0.24f, b = 0.28f, emissive = 0.95f, hitFlash = flash)

            // Dragon Head & Horns
            val headY = bodyY + 0.78f * scale
            drawPart(cubeMesh, ex - 0.18f, headY, 0f, 0.62f * scale, 0.52f * scale, 0.52f * scale, r = 0.22f, g = 0.12f, b = 0.26f, hitFlash = flash)
            // Glowing Boss Eyes
            drawPart(cubeMesh, ex - 0.48f, headY + 0.08f, -0.16f, 0.10f, 0.10f, 0.12f, r = 1.0f, g = 0.82f, b = 0.25f, emissive = 1.0f)
            drawPart(cubeMesh, ex - 0.48f, headY + 0.08f, 0.16f, 0.10f, 0.10f, 0.12f, r = 1.0f, g = 0.82f, b = 0.25f, emissive = 1.0f)
            // Twin Horns
            drawPart(bladeMesh, ex - 0.05f, headY + 0.30f, -0.22f, 0.65f, 0.75f, 0.65f, rotZ = -18f, r = 0.92f, g = 0.28f, b = 0.32f, emissive = 0.6f, hitFlash = flash)
            drawPart(bladeMesh, ex - 0.05f, headY + 0.30f, 0.22f, 0.65f, 0.75f, 0.65f, rotZ = -18f, r = 0.92f, g = 0.28f, b = 0.32f, emissive = 0.6f, hitFlash = flash)

            // Animated Flapping Dragon Wings
            val flap = sin(elapsedSec * 4.5f) * 24f
            drawPart(cubeMesh, ex + 0.25f, bodyY + 0.35f, -0.95f, 0.18f, 0.95f, 1.35f, rotX = -25f - flap, rotY = 18f, r = 0.32f, g = 0.10f, b = 0.22f, hitFlash = flash)
            drawPart(cubeMesh, ex + 0.25f, bodyY + 0.35f, 0.95f, 0.18f, 0.95f, 1.35f, rotX = 25f + flap, rotY = -18f, r = 0.32f, g = 0.10f, b = 0.22f, hitFlash = flash)

            // Boss Heavy Legs
            drawPart(cubeMesh, ex, 0.42f + dropY, -0.40f, 0.38f, 0.82f, 0.34f, r = 0.15f, g = 0.10f, b = 0.18f, hitFlash = flash)
            drawPart(cubeMesh, ex, 0.42f + dropY, 0.40f, 0.38f, 0.82f, 0.34f, r = 0.15f, g = 0.10f, b = 0.18f, hitFlash = flash)
        } else {
            // Varied 3D Monster Archetype by Stage
            val archetype = (snap.stage % 3L).toInt()
            when (archetype) {
                0 -> {
                    // 3D Stone Titan Golem
                    val bodyY = 1.02f + bob + dropY
                    drawPart(cubeMesh, ex, bodyY, 0f, 0.76f, 0.82f, 0.72f, r = 0.28f, g = 0.34f, b = 0.44f, hitFlash = flash)
                    drawPart(crystalMesh, ex - 0.38f, bodyY, 0f, 0.32f, 0.42f, 0.32f, r = 0.22f, g = 0.86f, b = 0.78f, emissive = 0.9f, hitFlash = flash)
                    drawPart(cubeMesh, ex, bodyY + 0.58f, 0f, 0.42f, 0.38f, 0.42f, r = 0.32f, g = 0.38f, b = 0.50f, hitFlash = flash)
                    // Orbiting Stone Fists
                    val fistBob = sin(elapsedSec * 4f) * 0.18f
                    drawPart(cubeMesh, ex - 0.30f, bodyY + fistBob, -0.68f, 0.34f, 0.34f, 0.34f, r = 0.24f, g = 0.30f, b = 0.40f, hitFlash = flash)
                    drawPart(cubeMesh, ex - 0.30f, bodyY - fistBob, 0.68f, 0.34f, 0.34f, 0.34f, r = 0.24f, g = 0.30f, b = 0.40f, hitFlash = flash)
                }
                1 -> {
                    // 3D Arcane Wraith
                    val bodyY = 1.25f + bob * 1.8f + dropY
                    drawPart(bladeMesh, ex, bodyY - 0.45f, 0f, 1.15f, 1.45f, 1.15f, rotZ = 180f, r = 0.38f, g = 0.18f, b = 0.58f, hitFlash = flash)
                    drawPart(crystalMesh, ex, bodyY + 0.45f, 0f, 0.52f, 0.62f, 0.52f, rotY = elapsedSec * 85f, r = 0.72f, g = 0.34f, b = 0.98f, emissive = 0.8f, hitFlash = flash)
                    for (s in 0..2) {
                        val a = elapsedSec * 3.0f + s * 2.1f
                        drawPart(
                            crystalMesh,
                            ex + cos(a) * 0.75f,
                            bodyY + 0.1f,
                            sin(a) * 0.75f,
                            0.20f, 0.32f, 0.20f,
                            r = 0.22f, g = 0.82f, b = 0.98f, emissive = 0.9f, hitFlash = flash
                        )
                    }
                }
                else -> {
                    // 3D Obsidian Beast
                    val bodyY = 0.68f + bob + dropY
                    drawPart(cubeMesh, ex + 0.12f, bodyY, 0f, 0.95f, 0.52f, 0.54f, r = 0.18f, g = 0.22f, b = 0.32f, hitFlash = flash)
                    drawPart(cubeMesh, ex - 0.44f, bodyY + 0.28f, 0f, 0.48f, 0.42f, 0.44f, r = 0.22f, g = 0.26f, b = 0.38f, hitFlash = flash)
                    drawPart(cubeMesh, ex - 0.68f, bodyY + 0.34f, -0.14f, 0.10f, 0.10f, 0.10f, r = 0.98f, g = 0.28f, b = 0.35f, emissive = 1.0f)
                    drawPart(cubeMesh, ex - 0.68f, bodyY + 0.34f, 0.14f, 0.10f, 0.10f, 0.10f, r = 0.98f, g = 0.28f, b = 0.35f, emissive = 1.0f)
                    drawPart(bladeMesh, ex + 0.55f, bodyY + 0.20f, 0f, 0.42f, 0.68f, 0.42f, rotZ = -35f, r = 0.95f, g = 0.60f, b = 0.20f, emissive = 0.6f, hitFlash = flash)
                }
            }
        }
    }

    private fun drawVfx() {
        // 3D Crescent Slash Arcs
        for (s in slashWaves) {
            if (!s.active) continue
            val t = s.life / s.maxLife
            val alpha = (1f - t).coerceIn(0f, 1f)
            val scale = 0.85f + t * 0.95f
            drawPart(
                mesh = slashArcMesh,
                x = s.x,
                y = s.y,
                z = s.z,
                sx = scale,
                sy = scale,
                sz = scale,
                rotX = s.angleDeg,
                rotY = 90f,
                rotZ = -65f + t * 130f,
                r = s.r,
                g = s.g,
                b = s.b,
                emissive = 1.0f,
                alpha = alpha
            )
        }

        // Companion Arcane Bolts
        for (b in bolts) {
            if (!b.active) continue
            val bx = b.startX + (1.75f - b.startX) * b.progress
            val by = b.startY + (1.05f - b.startY) * b.progress + sin(b.progress * PI).toFloat() * 0.45f
            val bz = b.startZ * (1f - b.progress)
            drawPart(
                mesh = crystalMesh,
                x = bx,
                y = by,
                z = bz,
                sx = 0.24f,
                sy = 0.24f,
                sz = 0.42f,
                rotY = elapsedSec * 240f,
                r = b.r,
                g = b.g,
                b = b.b,
                emissive = 1.0f
            )
        }

        // 3D Physics Sparks & Gold Coins
        for (p in particles) {
            if (!p.active) continue
            val alpha = (1f - p.life / p.maxLife).coerceIn(0f, 1f)
            drawPart(
                mesh = if (p.isCoin) cubeMesh else crystalMesh,
                x = p.x,
                y = p.y,
                z = p.z,
                sx = p.scale,
                sy = if (p.isCoin) p.scale * 0.35f else p.scale,
                sz = p.scale,
                rotY = p.rotY,
                r = p.r,
                g = p.g,
                b = p.b,
                emissive = 0.9f,
                alpha = alpha
            )
        }
    }

    private fun spawnSlashWave(angleDeg: Float, fury: Boolean) {
        val slot = slashWaves.firstOrNull { !it.active } ?: slashWaves[0]
        slot.active = true
        slot.x = 1.25f
        slot.y = 1.15f
        slot.z = 0f
        slot.angleDeg = angleDeg
        slot.life = 0f
        slot.maxLife = 0.26f
        slot.r = if (fury) 1.0f else 1.0f
        slot.g = if (fury) 0.28f else 0.84f
        slot.b = if (fury) 0.36f else 0.32f
    }

    private fun spawnCompanionBolt(activeCount: Int) {
        val slot = bolts.firstOrNull { !it.active } ?: return
        val idx = Random.nextInt(activeCount.coerceAtLeast(1))
        val angle = elapsedSec * 1.4f + idx * (2f * PI.toFloat() / activeCount.coerceAtLeast(1))
        slot.active = true
        slot.startX = -2.2f + cos(angle) * 0.95f
        slot.startY = 1.65f
        slot.startZ = sin(angle) * 0.95f
        slot.progress = 0f
    }

    private fun spawnBurstParticles(x: Float, y: Float, z: Float, count: Int, fury: Boolean) {
        var spawned = 0
        for (p in particles) {
            if (p.active) continue
            p.active = true
            p.isCoin = false
            p.x = x
            p.y = y
            p.z = z
            p.vx = (Random.nextFloat() - 0.5f) * 5.2f
            p.vy = Random.nextFloat() * 4.0f + 1.2f
            p.vz = (Random.nextFloat() - 0.5f) * 5.2f
            p.scale = Random.nextFloat() * 0.14f + 0.08f
            p.rotY = Random.nextFloat() * 360f
            p.life = 0f
            p.maxLife = 0.55f
            p.r = if (fury) 1.0f else 0.98f
            p.g = if (fury) 0.28f else 0.78f
            p.b = if (fury) 0.36f else 0.28f
            spawned++
            if (spawned >= count) break
        }
    }

    private fun spawnCoinFountain(x: Float, y: Float, z: Float, count: Int) {
        var spawned = 0
        for (p in particles) {
            if (p.active) continue
            p.active = true
            p.isCoin = true
            p.x = x
            p.y = y
            p.z = z
            p.vx = (Random.nextFloat() - 0.5f) * 4.8f
            p.vy = Random.nextFloat() * 4.8f + 3.2f
            p.vz = (Random.nextFloat() - 0.5f) * 4.8f
            p.scale = 0.20f
            p.rotY = Random.nextFloat() * 360f
            p.life = 0f
            p.maxLife = 1.15f
            p.r = 1.0f
            p.g = 0.84f
            p.b = 0.22f
            spawned++
            if (spawned >= count) break
        }
    }

    private fun drawPart(
        mesh: GlMesh,
        x: Float,
        y: Float,
        z: Float,
        sx: Float,
        sy: Float,
        sz: Float,
        rotX: Float = 0f,
        rotY: Float = 0f,
        rotZ: Float = 0f,
        r: Float,
        g: Float,
        b: Float,
        emissive: Float = 0f,
        hitFlash: Float = 0f,
        alpha: Float = 1.0f
    ) {
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, x, y, z)
        if (rotY != 0f) Matrix.rotateM(modelMatrix, 0, rotY, 0f, 1f, 0f)
        if (rotX != 0f) Matrix.rotateM(modelMatrix, 0, rotX, 1f, 0f, 0f)
        if (rotZ != 0f) Matrix.rotateM(modelMatrix, 0, rotZ, 0f, 0f, 1f)
        Matrix.scaleM(modelMatrix, 0, sx, sy, sz)
        Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)

        GLES20.glUniformMatrix4fv(shader.uMvpMatrix, 1, false, mvpMatrix, 0)
        GLES20.glUniformMatrix4fv(shader.uModelMatrix, 1, false, modelMatrix, 0)
        GLES20.glUniform3f(shader.uBaseColor, r, g, b)
        GLES20.glUniform1f(shader.uEmissive, emissive)
        GLES20.glUniform1f(shader.uHitFlash, hitFlash)
        GLES20.glUniform1f(shader.uAlpha, alpha)

        mesh.draw(shader.aPosition, shader.aNormal)
    }
}
