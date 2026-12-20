package com.aistudio.aethelgard.kxrqzp

import com.aistudio.aethelgard.kxrqzp.data.local.LocalSaveSnapshot
import com.aistudio.aethelgard.kxrqzp.data.local.LocalSaveStore
import com.aistudio.aethelgard.kxrqzp.data.model.AchievementCatalog
import com.aistudio.aethelgard.kxrqzp.data.model.AchievementCategory
import com.aistudio.aethelgard.kxrqzp.data.model.PlayerProfile
import com.aistudio.aethelgard.kxrqzp.data.model.RpgGameCatalog
import com.aistudio.aethelgard.kxrqzp.data.model.WeeklyEventEngine
import com.aistudio.aethelgard.kxrqzp.data.model.WeeklyEventType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar
import java.util.TimeZone

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CollectionAndWeeklyEventTest {

    @Test
    fun achievementCatalog_hasAtLeast40UniqueAchievementsAcrossAll6Categories() {
        val list = AchievementCatalog.achievements
        assertTrue("Expected >= 40 achievements, got ${list.size}", list.size >= 40)
        assertEquals(list.size, list.map { it.id }.distinct().size)

        AchievementCategory.entries.forEach { category ->
            val inCat = list.filter { it.category == category }
            assertTrue("Category $category should have >= 5 achievements", inCat.size >= 5)
        }

        list.forEach { def ->
            assertTrue("Title res missing for ${def.id}", def.titleRes != 0)
            assertTrue("Desc res missing for ${def.id}", def.descRes != 0)
            assertTrue("Target <= 0 for ${def.id}", def.target > 0L)
            assertTrue("Gem reward <= 0 for ${def.id}", def.gemReward > 0L)
            assertTrue("Shard reward < 0 for ${def.id}", def.shardReward >= 0.0)
        }
    }

    @Test
    fun achievementCatalog_readinessAndClaimableCountRespectClaims() {
        val base = PlayerProfile(
            userId = "u1",
            totalTaps = 1500L,
            monstersSlain = 60L,
            itemsForged = 1L,
            maxStage = 10L
        )
        val firstTapAch = AchievementCatalog.achievements.first { it.id == "ach_c_taps_100" }
        assertTrue(AchievementCatalog.isReady(base, firstTapAch))
        val readyBefore = AchievementCatalog.claimableCount(base)
        assertTrue(readyBefore >= 4)

        val claimed = base.copy(claimedAchievementIds = listOf("ach_c_taps_100"))
        assertFalse(AchievementCatalog.isReady(claimed, firstTapAch))
        assertEquals(readyBefore - 1, AchievementCatalog.claimableCount(claimed))
    }

    @Test
    fun localSaveStore_roundTripAndConflictMergePreserveClaimedAchievements() {
        val local = PlayerProfile(
            userId = "u1",
            maxStage = 30L,
            lastActiveEpochMs = 20_000L,
            claimedAchievementIds = listOf("ach_c_taps_100", "ach_f_forge_1")
        )
        val remote = PlayerProfile(
            userId = "u1",
            maxStage = 20L,
            lastActiveEpochMs = 10_000L,
            claimedAchievementIds = listOf("ach_f_forge_1", "ach_b_whisper_boss")
        )
        val (merged, _) = LocalSaveStore.resolveConflict(local, remote)
        assertTrue(
            merged.claimedAchievementIds.containsAll(
                listOf("ach_c_taps_100", "ach_f_forge_1", "ach_b_whisper_boss")
            )
        )
        assertEquals(3, merged.claimedAchievementIds.size)

        val snapshot = LocalSaveSnapshot(profile = merged)
        val json = LocalSaveStore.toJsonString(snapshot)
        val restored = LocalSaveStore.fromJsonString(json, fallbackUserId = "u1")
        assertNotNull(restored)
        assertEquals(merged.claimedAchievementIds, restored!!.profile.claimedAchievementIds)
    }

    @Test
    fun weeklyEventEngine_rotatesDeterministicallyThroughAllEventsAcrossYearBoundary() {
        val tz = TimeZone.getTimeZone("UTC")
        // Monday 2026-12-28 12:00 UTC (crosses into 2027 on the next Thursday/Monday)
        val cal = Calendar.getInstance(tz).apply {
            clear()
            set(2026, Calendar.DECEMBER, 28, 12, 0, 0)
        }
        val weekMs = 7L * 24L * 3_600_000L
        val observedTypes = mutableListOf<WeeklyEventType>()
        for (i in 0 until WeeklyEventType.entries.size) {
            val epoch = cal.timeInMillis + i * weekMs
            val event = WeeklyEventEngine.activeEventForEpoch(epoch, tz)
            observedTypes.add(event.type)
            assertTrue("Weekly remainingMs should be in (0, 7d]", event.remainingMs in 1L..weekMs)
        }
        assertEquals(WeeklyEventType.entries.size, observedTypes.distinct().size)

        // Same timestamp yields same deterministic event
        val e1 = WeeklyEventEngine.activeEventForEpoch(cal.timeInMillis, tz)
        val e2 = WeeklyEventEngine.activeEventForEpoch(cal.timeInMillis + 3_600_000L, tz)
        assertEquals(e1.type, e2.type)
        assertEquals(e1.weeklyKey, e2.weeklyKey)
    }

    @Test
    fun weeklyEventModifiers_affectGoldCritForgeCostAndAscensionShards() {
        val profile = PlayerProfile(
            userId = "u1",
            stage = 30L,
            maxStage = 30L,
            tapDamageLevel = 10L,
            critChanceLevel = 2L,
            goldBonusLevel = 5L
        )
        val baseline = RpgGameCatalog.computeStats(profile, emptyList(), weeklyEvent = null)
        val goldTide = RpgGameCatalog.computeStats(profile, emptyList(), weeklyEvent = WeeklyEventType.GOLD_TIDE)
        val bloodMoon = RpgGameCatalog.computeStats(profile, emptyList(), weeklyEvent = WeeklyEventType.BLOOD_MOON)

        assertEquals(baseline.goldMultiplier * 1.50, goldTide.goldMultiplier, 0.0001)
        assertEquals(baseline.critChancePct + 6.0, bloodMoon.critChancePct, 0.0001)
        assertTrue(bloodMoon.critMultiplier > baseline.critMultiplier)

        val normalForgeCost = RpgGameCatalog.forgeGoldCost(30L, null)
        val masterForgeCost = RpgGameCatalog.forgeGoldCost(30L, WeeklyEventType.MASTER_FORGE)
        assertTrue(masterForgeCost < normalForgeCost)

        val baseShards = RpgGameCatalog.computePrestigeShards(30L, null)
        val riftShards = RpgGameCatalog.computePrestigeShards(30L, WeeklyEventType.ASTRAL_RIFT)
        assertTrue(riftShards > baseShards)
    }
}
