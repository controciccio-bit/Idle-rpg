package com.aistudio.aethelgard.kxrqzp

import com.aistudio.aethelgard.kxrqzp.data.model.HeroClass
import com.aistudio.aethelgard.kxrqzp.data.model.LeaderboardEntry
import com.aistudio.aethelgard.kxrqzp.data.model.MissionCatalog
import com.aistudio.aethelgard.kxrqzp.data.model.MissionEngine
import com.aistudio.aethelgard.kxrqzp.data.model.MissionMetric
import com.aistudio.aethelgard.kxrqzp.data.model.MissionPeriod
import com.aistudio.aethelgard.kxrqzp.data.model.MissionState
import com.aistudio.aethelgard.kxrqzp.data.model.PlayerProfile
import com.aistudio.aethelgard.kxrqzp.data.model.PvpDifficultyTier
import com.aistudio.aethelgard.kxrqzp.data.model.PvpLeague
import com.aistudio.aethelgard.kxrqzp.data.model.PvpMatchmaker
import com.aistudio.aethelgard.kxrqzp.data.model.PvpRules
import com.aistudio.aethelgard.kxrqzp.data.model.PvpState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class MissionsAndPvpTest {

    private val utc: TimeZone = TimeZone.getTimeZone("UTC")

    private fun epochUtc(year: Int, month1Based: Int, day: Int, hour: Int = 12, minute: Int = 0): Long {
        return Calendar.getInstance(utc).apply {
            clear()
            set(year, month1Based - 1, day, hour, minute, 0)
        }.timeInMillis
    }

    @Test
    fun catalogHasAtLeast20UniqueTemplates() {
        assertTrue(MissionCatalog.templates.size >= 20)
        assertEquals(22, MissionCatalog.templates.size)
        val uniqueIds = MissionCatalog.templates.map { it.id }.toSet()
        assertEquals(MissionCatalog.templates.size, uniqueIds.size)
    }

    @Test
    fun missionGenerationIsDeterministicForSameDateAndWeek() {
        val dailyA = MissionEngine.generatePeriodMissions(
            period = MissionPeriod.DAILY,
            periodKey = 20261219,
            anchorStage = 20L,
            anchorPrestige = 1L
        )
        val dailyB = MissionEngine.generatePeriodMissions(
            period = MissionPeriod.DAILY,
            periodKey = 20261219,
            anchorStage = 20L,
            anchorPrestige = 1L
        )
        assertEquals(3, dailyA.size)
        assertEquals(dailyA.map { it.instanceKey }, dailyB.map { it.instanceKey })
        assertEquals(dailyA.map { it.target }, dailyB.map { it.target })
        // Distinct metrics within the same period
        assertEquals(3, dailyA.map { it.metric }.toSet().size)

        val weeklyA = MissionEngine.generatePeriodMissions(
            period = MissionPeriod.WEEKLY,
            periodKey = 202651,
            anchorStage = 40L,
            anchorPrestige = 2L
        )
        val weeklyB = MissionEngine.generatePeriodMissions(
            period = MissionPeriod.WEEKLY,
            periodKey = 202651,
            anchorStage = 40L,
            anchorPrestige = 2L
        )
        assertEquals(3, weeklyA.size)
        assertEquals(weeklyA.map { it.instanceKey }, weeklyB.map { it.instanceKey })
        assertEquals(3, weeklyA.map { it.metric }.toSet().size)
    }

    @Test
    fun dailyMidnightAndMondayWeeklyResetsWorkCorrectly() {
        val profile = PlayerProfile(stage = 25L, maxStage = 25L, prestigeCount = 1L)
        // Sunday 2026-12-20 23:55 UTC
        val sundayNight = epochUtc(2026, 12, 20, 23, 55)
        // Monday 2026-12-21 00:05 UTC
        val mondayMorning = epochUtc(2026, 12, 21, 0, 5)

        val sundayState = MissionEngine.syncPeriods(MissionState(), profile, sundayNight, utc)
        assertEquals(20261220, sundayState.dailyKey)
        val sundayWeekKey = sundayState.weeklyKey
        // Verify countdown to midnight is 5 minutes
        assertEquals(5L * 60L * 1000L, MissionEngine.millisUntilNextDailyReset(sundayNight, utc))
        assertEquals(5L * 60L * 1000L, MissionEngine.millisUntilNextWeeklyReset(sundayNight, utc))

        val mondayState = MissionEngine.syncPeriods(sundayState, profile, mondayMorning, utc)
        assertEquals(20261221, mondayState.dailyKey)
        assertTrue(mondayState.weeklyKey > sundayWeekKey)
    }

    @Test
    fun clockRollbackNeverResetsPeriodsOrReenablesClaims() {
        val profile = PlayerProfile(stage = 10L, maxStage = 10L)
        val day2 = epochUtc(2026, 12, 20, 14, 0)
        val day1Rollback = epochUtc(2026, 12, 18, 10, 0)

        var state = MissionEngine.syncPeriods(MissionState(), profile, day2, utc)
        val dailyMissions = MissionEngine.generatePeriodMissions(
            MissionPeriod.DAILY, state.dailyKey, state.dailyAnchorStage, state.dailyAnchorPrestige
        )
        val target = dailyMissions.first()
        state = MissionEngine.recordProgress(state, target.metric, delta = target.target + 10.0)
        state = checkNotNull(MissionEngine.claimMission(state, target, day2, utc))

        // Roll device clock backwards by 2 days
        val rolledBack = MissionEngine.syncPeriods(state, profile, day1Rollback, utc)
        assertEquals(state.dailyKey, rolledBack.dailyKey)
        assertEquals(state.weeklyKey, rolledBack.weeklyKey)
        assertEquals(day2, rolledBack.highestSeenEpochMs)
        assertTrue(MissionEngine.isMissionClaimed(rolledBack, target))
        assertNull(MissionEngine.claimMission(rolledBack, target, day1Rollback, utc))
    }

    @Test
    fun preventsDoubleClaimOnMissionsAllClearAndStreakMilestones() {
        val profile = PlayerProfile(stage = 15L, maxStage = 15L, prestigeCount = 1L)
        val t1 = epochUtc(2026, 12, 19, 10, 0)
        var state = MissionEngine.syncPeriods(MissionState(), profile, t1, utc)
        val dailyMissions = MissionEngine.generatePeriodMissions(
            MissionPeriod.DAILY, state.dailyKey, state.dailyAnchorStage, state.dailyAnchorPrestige
        )

        dailyMissions.forEach { m ->
            state = MissionEngine.recordProgress(state, m.metric, delta = m.target + 5.0)
            val afterClaim = MissionEngine.claimMission(state, m, t1, utc)
            assertNotNull(afterClaim)
            state = afterClaim!!
            // Double claim must fail
            assertNull(MissionEngine.claimMission(state, m, t1, utc))
        }

        // Daily all-clear bonus can be claimed exactly once
        assertTrue(MissionEngine.isDailyAllClearReady(state, dailyMissions))
        state = checkNotNull(MissionEngine.claimDailyAllClear(state, dailyMissions))
        assertNull(MissionEngine.claimDailyAllClear(state, dailyMissions))

        // Advance streak across 3 consecutive days and check milestone cannot be double-claimed
        val t2 = epochUtc(2026, 12, 20, 10, 0)
        state = MissionEngine.syncPeriods(state, profile, t2, utc)
        val d2 = MissionEngine.generatePeriodMissions(MissionPeriod.DAILY, state.dailyKey, state.dailyAnchorStage, state.dailyAnchorPrestige).first()
        state = MissionEngine.recordProgress(state, d2.metric, delta = d2.target + 5.0)
        state = checkNotNull(MissionEngine.claimMission(state, d2, t2, utc))
        assertEquals(2, state.streakDays)

        val t3 = epochUtc(2026, 12, 21, 10, 0)
        state = MissionEngine.syncPeriods(state, profile, t3, utc)
        val d3 = MissionEngine.generatePeriodMissions(MissionPeriod.DAILY, state.dailyKey, state.dailyAnchorStage, state.dailyAnchorPrestige).first()
        state = MissionEngine.recordProgress(state, d3.metric, delta = d3.target + 5.0)
        state = checkNotNull(MissionEngine.claimMission(state, d3, t3, utc))
        assertEquals(3, state.streakDays)

        val milestone = MissionEngine.readyStreakMilestone(state)
        assertNotNull(milestone)
        assertEquals(3, milestone!!.days)
        val claimedMilestoneState = state.copy(claimedStreakMilestones = state.claimedStreakMilestones + milestone.days)
        assertNull(MissionEngine.readyStreakMilestone(claimedMilestoneState))
    }

    @Test
    fun targetsAndRewardsScaleWithStageAndPrestige() {
        val early = MissionEngine.generatePeriodMissions(MissionPeriod.DAILY, 20261219, anchorStage = 1L, anchorPrestige = 0L)
        val late = MissionEngine.generatePeriodMissions(MissionPeriod.DAILY, 20261219, anchorStage = 60L, anchorPrestige = 5L)

        // Same day key guarantees same template choices (ignoring minStage filter for common ones)
        val earlyByMetric = early.associateBy { it.metric }
        val lateByMetric = late.associateBy { it.metric }
        val common = earlyByMetric.keys.intersect(lateByMetric.keys)
        assertTrue(common.isNotEmpty())
        common.forEach { metric ->
            val e = earlyByMetric.getValue(metric)
            val l = lateByMetric.getValue(metric)
            assertTrue("Expected gold reward scaling for $metric", l.goldReward > e.goldReward)
            assertTrue("Expected gem reward scaling for $metric", l.gemReward >= e.gemReward)
            assertTrue("Expected target scaling for $metric", l.target >= e.target)
        }
    }

    @Test
    fun pvpMatchmakingUsesRealGhostsAndSynthesizesMissingBrackets() {
        val leaderboard = listOf(
            LeaderboardEntry(
                userId = "self",
                heroName = "Io",
                heroClass = HeroClass.VANGUARD.name,
                maxStage = 20L,
                totalPower = 1000.0,
                arenaPoints = 300L
            ),
            LeaderboardEntry(
                userId = "real_even",
                heroName = "KaelenReal",
                heroClass = HeroClass.ARCANIST.name,
                maxStage = 21L,
                totalPower = 1020.0,
                partyDps = 120.0,
                tapDamage = 60.0,
                equippedSummary = "Bastone Astrale",
                companionSummary = "Lyra, Sera",
                arenaPoints = 320L
            )
        )

        val opponents = PvpMatchmaker.buildOpponents(
            selfUserId = "self",
            playerPower = 1000.0,
            playerMaxStage = 20L,
            playerPrestige = 1L,
            playerArenaPoints = 300L,
            leaderboard = leaderboard,
            refreshSeed = 42L
        )
        assertEquals(3, opponents.size)
        assertEquals(PvpDifficultyTier.EASY, opponents[0].tier)
        assertEquals(PvpDifficultyTier.EVEN, opponents[1].tier)
        assertEquals(PvpDifficultyTier.HARD, opponents[2].tier)

        // Never matches self
        assertTrue(opponents.none { it.id == "self" })
        // Uses the real ghost for EVEN bracket
        assertFalse(opponents[1].isSynthetic)
        assertEquals("real_even", opponents[1].id)
        // Synthesizes credible AI ghosts for missing EASY & HARD brackets
        assertTrue(opponents[0].isSynthetic)
        assertTrue(opponents[2].isSynthetic)

        // Offline / empty leaderboard still yields 3 synthetic opponents
        val offlineOpponents = PvpMatchmaker.buildOpponents(
            selfUserId = "self",
            playerPower = 500.0,
            playerMaxStage = 10L,
            playerPrestige = 0L,
            playerArenaPoints = 100L,
            leaderboard = emptyList(),
            refreshSeed = 7L
        )
        assertEquals(3, offlineOpponents.size)
        assertTrue(offlineOpponents.all { it.isSynthetic && it.maxHp > 0.0 && it.dps > 0.0 })
    }

    @Test
    fun pvpLeaguesChargesAndMonthlySeasonSoftResetWork() {
        assertEquals(PvpLeague.BRONZE, PvpLeague.fromPoints(0L))
        assertEquals(PvpLeague.SILVER, PvpLeague.fromPoints(250L))
        assertEquals(PvpLeague.GOLD, PvpLeague.fromPoints(600L))
        assertEquals(PvpLeague.PLATINUM, PvpLeague.fromPoints(1000L))
        assertEquals(PvpLeague.DIAMOND, PvpLeague.fromPoints(1500L))
        assertEquals(PvpLeague.LEGEND, PvpLeague.fromPoints(2100L))

        val t0 = epochUtc(2026, 12, 15, 10, 0)
        var state = PvpRules.syncState(PvpState(arenaPoints = 1200L), t0, utc)
        assertEquals(202612, state.seasonKey)

        // Consume 2 charges -> 3 remaining
        state = checkNotNull(PvpRules.consumeCharge(state, t0))
        state = checkNotNull(PvpRules.consumeCharge(state, t0))
        val (availAfter2, nextInMs) = PvpRules.computeAvailableCharges(state, t0)
        assertEquals(3, availAfter2)
        assertTrue(nextInMs > 0L)

        // After 2 hours, 1 charge recharges -> 4 remaining
        val tPlus2h = t0 + PvpRules.CHARGE_RECHARGE_MS
        val (availAfter2h, _) = PvpRules.computeAvailableCharges(state, tPlus2h)
        assertEquals(4, availAfter2h)

        // Next month rollover triggers soft reset & unlocks end-of-season reward
        val nextMonth = epochUtc(2027, 1, 2, 10, 0)
        val rolled = PvpRules.syncState(state, nextMonth, utc)
        assertEquals(202701, rolled.seasonKey)
        assertNotEquals(1200L, rolled.arenaPoints)
        assertEquals(500L, rolled.arenaPoints) // floor((1200 - 200) * 0.5)
        assertTrue(PvpRules.hasSeasonReward(rolled))
        assertEquals(1200L, rolled.pendingSeasonRewardPoints)
    }
}
