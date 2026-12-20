package com.aistudio.aethelgard.kxrqzp

import com.aistudio.aethelgard.kxrqzp.data.local.ConflictResolutionChoice
import com.aistudio.aethelgard.kxrqzp.data.local.GuestMigrationHelper
import com.aistudio.aethelgard.kxrqzp.data.local.LocalSaveSnapshot
import com.aistudio.aethelgard.kxrqzp.data.local.LocalSaveStore
import com.aistudio.aethelgard.kxrqzp.data.model.EquipSlot
import com.aistudio.aethelgard.kxrqzp.data.model.EquipmentItem
import com.aistudio.aethelgard.kxrqzp.data.model.HeroClass
import com.aistudio.aethelgard.kxrqzp.data.model.MissionState
import com.aistudio.aethelgard.kxrqzp.data.model.PlayerProfile
import com.aistudio.aethelgard.kxrqzp.data.model.PvpState
import com.aistudio.aethelgard.kxrqzp.data.model.Rarity
import com.aistudio.aethelgard.kxrqzp.data.repository.CloudSaveSummary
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
class GuestModeAndMigrationTest {

    @Test
    fun `guest save migrates to authenticated user without losing any progress or equipment`() {
        val tempDir = File.createTempFile("aethelgard_guest_", "").apply {
            delete()
            mkdirs()
        }
        try {
            val store = LocalSaveStore(tempDir)
            val guestProfile = PlayerProfile(
                userId = LocalSaveStore.GUEST_USER_ID,
                heroName = "Viandante",
                heroClass = HeroClass.SHADOW.name,
                level = 22L,
                stage = 42L,
                maxStage = 45L,
                gold = 8.4e14,
                gems = 290L,
                astralShards = 120.0,
                prestigeCount = 2L,
                tapDamageLevel = 35L,
                critChanceLevel = 15L,
                goldBonusLevel = 20L,
                monstersSlain = 940L,
                bossesSlain = 12L,
                totalTaps = 3_500L,
                itemsForged = 8L,
                companions = mapOf("kaelen" to 40L, "lyra" to 25L),
                talents = mapOf("astral_power" to 3L),
                claimedQuestIds = listOf("q_stage_25", "q_boss_5"),
                lastActiveEpochMs = 1_760_000_000_000L,
                missionState = MissionState(streakDays = 4, claimedKeys = setOf("d_20260101_1")),
                pvpState = PvpState(arenaPoints = 640L, wins = 7L, losses = 2L)
            )
            val guestItems = listOf(
                EquipmentItem(
                    id = "local_w1",
                    userId = LocalSaveStore.GUEST_USER_ID,
                    name = "Lama d'Ombra",
                    slot = EquipSlot.WEAPON.name,
                    rarity = Rarity.EPIC.name,
                    upgradeLevel = 6L,
                    atkBonus = 1500.0,
                    dpsMultiplierPct = 85.0,
                    critBonusPct = 7L,
                    goldBonusPct = 10L,
                    equipped = true
                ),
                EquipmentItem(
                    id = "local_r1",
                    userId = LocalSaveStore.GUEST_USER_ID,
                    name = "Anello Runico",
                    slot = EquipSlot.RING.name,
                    rarity = Rarity.RARE.name,
                    upgradeLevel = 2L,
                    atkBonus = 240.0,
                    dpsMultiplierPct = 20.0,
                    critBonusPct = 2L,
                    goldBonusPct = 18L,
                    equipped = false
                )
            )
            val guestSnap = LocalSaveSnapshot(
                profile = guestProfile,
                equipment = guestItems,
                tutorialCompleted = true,
                tutorialTapCount = 3,
                visitedForgeInTutorial = true,
                claimedObjectiveIds = setOf("obj_boss_5", "obj_stage_25"),
                guestPlaySeconds = 215L,
                guestLinkPromptDismissed = false,
                localSavedAtEpochMs = 1_760_000_123_000L
            )
            assertTrue(store.save(guestSnap))

            val reloadedGuest = store.load(LocalSaveStore.GUEST_USER_ID)
            assertNotNull(reloadedGuest)
            assertEquals(215L, reloadedGuest!!.guestPlaySeconds)

            val migrated = LocalSaveStore.migrateSnapshotToUser(
                guestSnapshot = reloadedGuest,
                targetUserId = "google_uid_999",
                accountDisplayName = "Ares"
            )

            assertEquals("google_uid_999", migrated.profile.userId)
            // Replaces default "Viandante" with Google display name when present
            assertEquals("Ares", migrated.profile.heroName)
            assertEquals(HeroClass.SHADOW.name, migrated.profile.heroClass)
            assertEquals(42L, migrated.profile.stage)
            assertEquals(45L, migrated.profile.maxStage)
            assertEquals(8.4e14, migrated.profile.gold, 1e8)
            assertEquals(290L, migrated.profile.gems)
            assertEquals(120.0, migrated.profile.astralShards, 0.001)
            assertEquals(2L, migrated.profile.prestigeCount)
            assertEquals(40L, migrated.profile.companions["kaelen"])
            assertEquals(25L, migrated.profile.companions["lyra"])
            assertEquals(3L, migrated.profile.talents["astral_power"])
            assertEquals(listOf("q_stage_25", "q_boss_5"), migrated.profile.claimedQuestIds)
            assertEquals(4, migrated.profile.missionState.streakDays)
            assertEquals(640L, migrated.profile.pvpState.arenaPoints)
            assertEquals(7L, migrated.profile.pvpState.wins)
            assertTrue(migrated.tutorialCompleted)
            assertTrue(migrated.claimedObjectiveIds.containsAll(setOf("obj_boss_5", "obj_stage_25")))
            assertEquals(2, migrated.equipment.size)
            assertTrue(migrated.equipment.all { it.userId == "google_uid_999" })
            assertTrue(migrated.pendingCloudSync)
        } finally {
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun `cloud conflict comparison and both KEEP_LOCAL and KEEP_CLOUD choices work accurately`() {
        val localGuest = LocalSaveSnapshot(
            profile = PlayerProfile(
                userId = LocalSaveStore.GUEST_USER_ID,
                heroName = "OmbraLocale",
                stage = 35L,
                maxStage = 38L,
                prestigeCount = 1L,
                gold = 50_000.0
            ),
            equipment = listOf(
                EquipmentItem(id = "local_1", name = "Spada Locale", slot = EquipSlot.WEAPON.name, equipped = true)
            ),
            tutorialCompleted = true,
            claimedObjectiveIds = setOf("obj_1"),
            localSavedAtEpochMs = 1_760_000_500_000L
        )
        val cloudSummary = CloudSaveSummary(
            profile = PlayerProfile(
                userId = "uid_cloud_1",
                heroName = "CampioneCloud",
                stage = 90L,
                maxStage = 95L,
                prestigeCount = 4L,
                gold = 9.0e18
            ),
            equipmentCount = 6,
            updatedAtEpochMs = 1_759_900_000_000L
        )

        val (localEntry, cloudEntry) = GuestMigrationHelper.buildComparison(localGuest, cloudSummary)
        assertEquals(35L, localEntry.stage)
        assertEquals(1L, localEntry.prestigeCount)
        assertEquals(1_760_000_500_000L, localEntry.updatedAtEpochMs)
        assertEquals(90L, cloudEntry.stage)
        assertEquals(4L, cloudEntry.prestigeCount)
        assertEquals(1_759_900_000_000L, cloudEntry.updatedAtEpochMs)
        assertTrue(GuestMigrationHelper.formatTimestamp(localEntry.updatedAtEpochMs).isNotBlank())

        val keepLocalSnap = GuestMigrationHelper.resolveLocalSnapshotForChoice(
            choice = ConflictResolutionChoice.KEEP_LOCAL,
            localGuest = localGuest,
            cloudSummary = cloudSummary,
            targetUserId = "uid_cloud_1",
            accountDisplayName = "IgnoredBecauseCustomName",
            migratedRemoteEquipment = listOf(
                EquipmentItem(id = "remote_new_1", userId = "uid_cloud_1", name = "Spada Locale", equipped = true)
            ),
            cloudSyncedSuccessfully = true
        )
        assertEquals("OmbraLocale", keepLocalSnap.profile.heroName)
        assertEquals(35L, keepLocalSnap.profile.stage)
        assertEquals(1L, keepLocalSnap.profile.prestigeCount)
        assertEquals("remote_new_1", keepLocalSnap.equipment.first().id)
        assertFalse(keepLocalSnap.pendingCloudSync)

        val keepCloudSnap = GuestMigrationHelper.resolveLocalSnapshotForChoice(
            choice = ConflictResolutionChoice.KEEP_CLOUD,
            localGuest = localGuest,
            cloudSummary = cloudSummary,
            targetUserId = "uid_cloud_1",
            accountDisplayName = "CampioneCloud"
        )
        assertEquals("CampioneCloud", keepCloudSnap.profile.heroName)
        assertEquals(90L, keepCloudSnap.profile.stage)
        assertEquals(4L, keepCloudSnap.profile.prestigeCount)
        assertFalse(keepCloudSnap.pendingCloudSync)
    }
}
