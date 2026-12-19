package com.aistudio.aethelgard.kxrqzp

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.aistudio.aethelgard.kxrqzp.data.local.GameSettingsStore
import com.aistudio.aethelgard.kxrqzp.data.local.LocalSaveSnapshot
import com.aistudio.aethelgard.kxrqzp.data.local.LocalSaveStore
import com.aistudio.aethelgard.kxrqzp.data.model.EquipSlot
import com.aistudio.aethelgard.kxrqzp.data.model.EquipmentItem
import com.aistudio.aethelgard.kxrqzp.data.model.HeroClass
import com.aistudio.aethelgard.kxrqzp.data.model.PlayerProfile
import com.aistudio.aethelgard.kxrqzp.data.model.Rarity
import com.aistudio.aethelgard.kxrqzp.data.model.RpgGameCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LocalSaveAndSystemsTest {

    @Test
    fun `local save persists and reloads accurately after simulated forced close`() {
        val tempDir = File.createTempFile("aethelgard_test_", "").apply {
            delete()
            mkdirs()
        }
        try {
            val store1 = LocalSaveStore(tempDir)
            val profile = PlayerProfile(
                userId = "user_alpha",
                heroName = "Valerius",
                heroClass = HeroClass.PALADIN.name,
                stage = 215L,
                maxStage = 220L,
                gold = 4.5e42,
                gems = 310L,
                astralShards = 12_500.0,
                prestigeCount = 3L,
                tapDamageLevel = 140L,
                critChanceLevel = 22L,
                goldBonusLevel = 95L,
                monstersSlain = 4_200L,
                bossesSlain = 44L,
                totalTaps = 18_000L,
                itemsForged = 17L,
                companions = mapOf("kaelen" to 75L, "lyra" to 50L),
                talents = mapOf("astral_power" to 4L),
                claimedQuestIds = listOf("slay_25", "boss_10"),
                lastActiveEpochMs = 1_750_000_000_000L
            )
            val item = EquipmentItem(
                id = "relic_01",
                userId = "user_alpha",
                name = "Lama del Crepuscolo",
                slot = EquipSlot.WEAPON.name,
                rarity = Rarity.LEGENDARY.name,
                upgradeLevel = 12L,
                atkBonus = 1.25e18,
                dpsMultiplierPct = 420.5,
                critBonusPct = 8L,
                goldBonusPct = 30L,
                equipped = true
            )
            val snapshot = LocalSaveSnapshot(
                profile = profile,
                equipment = listOf(item),
                tutorialCompleted = true,
                tutorialTapCount = 5,
                visitedForgeInTutorial = true,
                claimedObjectiveIds = setOf("obj_boss_5", "obj_forge_1"),
                lastDailyEventDay = 20123,
                dailyEventEndsAtEpochMs = 1_750_000_600_000L,
                pendingCloudSync = true,
                lastCloudSyncEpochMs = 1_749_999_900_000L,
                localSavedAtEpochMs = 1_750_000_000_000L
            )
            assertTrue(store1.save(snapshot))

            // Simulate process restart with a brand new LocalSaveStore instance
            val store2 = LocalSaveStore(tempDir)
            val loaded = store2.load("user_alpha")
            assertNotNull(loaded)
            loaded!!
            assertEquals("Valerius", loaded.profile.heroName)
            assertEquals(215L, loaded.profile.stage)
            assertEquals(220L, loaded.profile.maxStage)
            assertEquals(4.5e42, loaded.profile.gold, 1e35)
            assertEquals(12_500.0, loaded.profile.astralShards, 0.01)
            assertEquals(1, loaded.equipment.size)
            assertEquals(1.25e18, loaded.equipment.first().atkBonus, 1e11)
            assertTrue(loaded.tutorialCompleted)
            assertTrue(loaded.visitedForgeInTutorial)
            assertTrue(loaded.claimedObjectiveIds.contains("obj_boss_5"))
            assertTrue(loaded.pendingCloudSync)
            assertEquals(20123, loaded.lastDailyEventDay)
        } finally {
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun `legacy integer JSON save migrates cleanly via LocalSaveStore`() {
        val legacyJson = """
            {
              "profile": {
                "userId": "legacy_42",
                "heroName": "Antico",
                "heroClass": "BERSERKER",
                "level": 9,
                "stage": 28,
                "maxStage": 31,
                "gold": 987654321,
                "gems": 120,
                "astralShards": 42,
                "prestigeCount": 1,
                "tapDamageLevel": 14,
                "companions": {"kaelen": 12},
                "claimedQuestIds": ["q1"]
              },
              "equipment": [
                {
                  "id": "eq_old",
                  "userId": "legacy_42",
                  "name": "Ascia Vecchia",
                  "slot": "WEAPON",
                  "rarity": "RARE",
                  "upgradeLevel": 3,
                  "atkBonus": 250,
                  "dpsMultiplierPct": 45,
                  "critBonusPct": 3,
                  "goldBonusPct": 10,
                  "equipped": true
                }
              ]
            }
        """.trimIndent()

        val loaded = LocalSaveStore.fromJsonString(legacyJson, fallbackUserId = "fallback")
        assertNotNull(loaded)
        loaded!!
        assertEquals("legacy_42", loaded.profile.userId)
        assertEquals(987654321.0, loaded.profile.gold, 0.001)
        assertEquals(42.0, loaded.profile.astralShards, 0.001)
        assertEquals(250.0, loaded.equipment.first().atkBonus, 0.001)
        assertEquals(45.0, loaded.equipment.first().dpsMultiplierPct, 0.001)
        assertFalse(loaded.tutorialCompleted)
    }

    @Test
    fun `conflict resolution never loses progress and merges quests`() {
        val localAhead = PlayerProfile(
            userId = "u_sync",
            stage = 80L,
            maxStage = 95L,
            prestigeCount = 2L,
            monstersSlain = 900L,
            claimedQuestIds = listOf("q_local"),
            lastActiveEpochMs = 200_000L
        )
        val remoteBehind = PlayerProfile(
            userId = "u_sync",
            stage = 60L,
            maxStage = 70L,
            prestigeCount = 1L,
            monstersSlain = 1_100L,
            claimedQuestIds = listOf("q_remote"),
            lastActiveEpochMs = 100_000L
        )
        val (merged1, usedLocal1) = LocalSaveStore.resolveConflict(localAhead, remoteBehind)
        assertTrue(usedLocal1)
        assertEquals(95L, merged1.maxStage)
        assertEquals(2L, merged1.prestigeCount)
        assertEquals(1_100L, merged1.monstersSlain)
        assertTrue(merged1.claimedQuestIds.containsAll(listOf("q_local", "q_remote")))

        val (merged2, usedLocal2) = LocalSaveStore.resolveConflict(remoteBehind, localAhead)
        assertFalse(usedLocal2)
        assertEquals(95L, merged2.maxStage)
        assertEquals(2L, merged2.prestigeCount)
        assertEquals(1_100L, merged2.monstersSlain)
        assertTrue(merged2.claimedQuestIds.containsAll(listOf("q_local", "q_remote")))
    }

    @Test
    fun `game settings store persists all toggles`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = GameSettingsStore(context)
        store.setSoundEnabled(false)
        store.setHapticsEnabled(false)
        store.setReduceEffects(true)
        store.setBatterySaver(true)

        val reloaded = GameSettingsStore(context).settings.value
        assertFalse(reloaded.soundEnabled)
        assertFalse(reloaded.hapticsEnabled)
        assertTrue(reloaded.reduceEffects)
        assertTrue(reloaded.batterySaver)
    }

    @Test
    fun `objectives advance automatically including procedural milestones past stage 200`() {
        val claimed = mutableSetOf<String>()
        var profile = PlayerProfile(userId = "u_obj", maxStage = 1L)
        val first = RpgGameCatalog.currentObjective(profile, claimed)
        assertNotNull(first.id)

        // Claim all fixed sequential objectives
        repeat(RpgGameCatalog.objectives.size) {
            val current = RpgGameCatalog.currentObjective(profile, claimed)
            claimed.add(current.id)
        }
        profile = profile.copy(maxStage = 215L)
        val proc = RpgGameCatalog.currentObjective(profile, claimed)
        assertTrue("Expected milestone > 215, got ${proc.target}", proc.target > 215L)
        assertTrue("Expected obj_milestone_ id, got ${proc.id}", proc.id.startsWith("obj_milestone_"))
        assertTrue(proc.goldReward.isFinite() && proc.goldReward > 0.0)
    }
}
