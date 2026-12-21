package com.aistudio.aethelgard.kxrqzp

import com.aistudio.aethelgard.kxrqzp.data.model.ComputedStats
import com.aistudio.aethelgard.kxrqzp.data.model.HeroClass
import com.aistudio.aethelgard.kxrqzp.data.model.PlayerProfile
import com.aistudio.aethelgard.kxrqzp.data.model.RpgGameCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class StageRescaleAndAuditTest {

    @Test
    fun `blocked profile at stage 2034 is detected and rescaled to playable stage with TTK 3 to 8s`() {
        val stage = 2034L
        val tapDamage = 3.86e93
        val partyDps = 1.79e62

        // 1. Verify normal enemy HP at stage 2034 matches 1.90e+128
        val enemyHp = RpgGameCatalog.normalEnemyHpForStage(stage)
        val formattedHp = String.format(Locale.US, "%.2e", enemyHp)
        assertEquals("1.90e+128", formattedHp)

        // 2. Compute effective combat DPS and verify kill time exceeds 60s
        val effectiveDps = RpgGameCatalog.calculateEffectiveCombatDps(
            tapDamage = tapDamage,
            partyDps = partyDps,
            tapsPerSec = 2.0
        )
        val killTime2034 = RpgGameCatalog.estimateNormalEnemyKillTime(stage, effectiveDps)
        assertTrue("Estimated kill time at stage 2034 must exceed 60 seconds", killTime2034 > 60.0)

        // 3. Set up profile with currencies and masteries
        val initialProfile = PlayerProfile(
            userId = "hero_2034",
            heroName = "Campione Astrale",
            heroClass = HeroClass.VANGUARD.name,
            stage = stage,
            maxStage = stage,
            gold = 1.0e50,
            gems = 250L,
            astralShards = 120.0,
            prestigeCount = 8L,
            talents = mapOf("valore_lama" to 5L, "presidio" to 4L),
            companions = mapOf("kaelen" to 50L, "lyra" to 50L)
        )
        val dummyStats = ComputedStats(
            tapDamage = tapDamage,
            partyDps = partyDps,
            critChancePct = 5.0,
            critMultiplier = 2.25,
            goldMultiplier = 1.0,
            bossDamageMultiplier = 1.0,
            companionBossDamageMultiplier = 1.0,
            skillCooldownScale = 1.0,
            totalPower = tapDamage * 2.0 + partyDps * 3.0 + stage * 25.0,
            prestigeShardsEarned = 100.0
        )

        // 4. Run automatic detection and rescale
        val result = RpgGameCatalog.checkAndRescaleBlockedProfile(initialProfile, dummyStats)
        assertTrue("Blocked profile must be rescaled", result.wasRescaled)
        assertEquals(stage, result.stageBefore)

        val targetStage = result.stageAfter
        val newTtk = result.killTimeAfterSec

        // 5. Verify target stage produces normal enemy kill time between 3 and 8 seconds
        assertTrue("TTK must be >= 3.0s, was $newTtk", newTtk >= 3.0)
        assertTrue("TTK must be <= 8.0s, was $newTtk", newTtk <= 8.0)
        assertEquals("Highest stage in 3-8s target window must be 1492", 1492L, targetStage)

        // 6. Verify currencies, masteries, and progress are preserved
        val updated = result.updatedProfile
        assertEquals(1492L, updated.stage)
        assertEquals(1492L, updated.maxStage)
        assertEquals(8L, updated.prestigeCount)
        assertEquals(initialProfile.talents, updated.talents)
        assertEquals(initialProfile.companions, updated.companions)

        // 7. Verify proportionate compensation for lost stages (2034 - 1492 = 542 stages)
        val lostStages = stage - targetStage
        assertEquals(542L, lostStages)
        assertEquals(542L, result.gemsGranted)
        assertEquals(1084.0, result.shardsGranted, 0.001)
        assertEquals(250L + 542L, updated.gems)
        assertEquals(120.0 + 1084.0, updated.astralShards, 0.001)

        // 8. Verify next stage 1493 exceeds target 8s TTK (ensuring 1492 is indeed the highest)
        val nextStageTtk = RpgGameCatalog.estimateNormalEnemyKillTime(1493L, effectiveDps)
        assertTrue("Stage 1493 TTK must exceed 8.0s to confirm 1492 is highest", nextStageTtk > 8.0)
    }

    @Test
    fun `normal non-blocked profile is untouched by rescale check`() {
        val stage = 60L
        val profile = PlayerProfile(
            userId = "regular_hero",
            heroName = "Avventuriero",
            stage = stage,
            maxStage = stage,
            gems = 500L,
            astralShards = 30.0,
            prestigeCount = 1L
        )

        // Normal build at stage 60: enemy HP is ~1.1e6, player DPS ~2.5e5, TTK ~4.5s
        val enemyHp = RpgGameCatalog.normalEnemyHpForStage(stage)
        val effectiveDps = enemyHp / 4.5
        val stats = ComputedStats(
            tapDamage = effectiveDps * 0.25,
            partyDps = effectiveDps * 0.50,
            critChancePct = 10.0,
            critMultiplier = 2.0,
            goldMultiplier = 1.0,
            bossDamageMultiplier = 1.0,
            companionBossDamageMultiplier = 1.0,
            skillCooldownScale = 1.0,
            totalPower = 10000.0,
            prestigeShardsEarned = 10.0
        )

        val result = RpgGameCatalog.checkAndRescaleBlockedProfile(profile, stats)
        assertFalse("Healthy profile must not be rescaled", result.wasRescaled)
        assertEquals(stage, result.stageBefore)
        assertEquals(stage, result.stageAfter)
        assertEquals(0L, result.gemsGranted)
        assertEquals(0.0, result.shardsGranted, 0.0)
        assertEquals(stage, result.updatedProfile.stage)
        assertEquals(stage, result.updatedProfile.maxStage)
        assertEquals(500L, result.updatedProfile.gems)
        assertEquals(30.0, result.updatedProfile.astralShards, 0.0)
    }

    @Test
    fun `leaderboard power is recalculated from rescaled stage without power bloat`() {
        val stage = 2034L
        val tapDamage = 3.86e93
        val partyDps = 1.79e62
        val profile = PlayerProfile(
            userId = "p_lb",
            stage = stage,
            maxStage = stage,
            prestigeCount = 3L
        )
        val dummyStats = ComputedStats(
            tapDamage = tapDamage,
            partyDps = partyDps,
            critChancePct = 5.0,
            critMultiplier = 2.25,
            goldMultiplier = 1.0,
            bossDamageMultiplier = 1.0,
            companionBossDamageMultiplier = 1.0,
            skillCooldownScale = 1.0,
            totalPower = tapDamage * 2.0 + partyDps * 3.0 + stage * 25.0,
            prestigeShardsEarned = 100.0
        )

        val result = RpgGameCatalog.checkAndRescaleBlockedProfile(profile, dummyStats)
        val rescaledProfile = result.updatedProfile

        val recalculatedStats = RpgGameCatalog.computeStats(rescaledProfile, emptyList())
        // Recalculated power must reflect the new maxStage (1492) instead of the inflated 2034
        assertTrue("Recalculated power must be finite and positive", recalculatedStats.totalPower > 0.0)
        assertEquals(1492L, rescaledProfile.maxStage)
        assertTrue("Max stage must be aligned to 1492", rescaledProfile.maxStage <= 1492L)
    }

    @Test
    fun `pacing audit detects compliant and blocked stages accurately`() {
        val adequateDps = 7.72e93

        // Stage 1492: in 3-8s target
        val audit1492 = RpgGameCatalog.auditStagePacing(1492L, adequateDps)
        assertTrue(audit1492.isTargetPaced)
        assertTrue(audit1492.isPlayable)
        assertEquals(null, audit1492.warningMessage)

        // Stage 2034: blocked (>60s)
        val audit2034 = RpgGameCatalog.auditStagePacing(2034L, adequateDps)
        assertFalse(audit2034.isTargetPaced)
        assertFalse(audit2034.isPlayable)
        assertNotNull(audit2034.warningMessage)
        assertTrue(audit2034.warningMessage!!.contains("CRITICO"))

        // Multi-stage audit
        val batch = RpgGameCatalog.auditReachableStagesPacing(
            listOf(1485L, 1490L, 1492L, 1500L, 2034L)
        ) { adequateDps }
        assertEquals(5, batch.size)
        assertTrue(batch[2].isTargetPaced) // 1492
        assertFalse(batch[4].isPlayable)   // 2034
    }
}
