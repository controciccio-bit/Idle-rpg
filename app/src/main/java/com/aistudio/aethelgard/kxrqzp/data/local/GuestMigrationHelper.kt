package com.aistudio.aethelgard.kxrqzp.data.local

import com.aistudio.aethelgard.kxrqzp.data.model.EquipmentItem
import com.aistudio.aethelgard.kxrqzp.data.repository.CloudSaveSummary
import java.text.DateFormat
import java.util.Date
import java.util.Locale

enum class ConflictResolutionChoice {
    KEEP_LOCAL,
    KEEP_CLOUD
}

data class SaveComparisonEntry(
    val heroName: String,
    val stage: Long,
    val maxStage: Long,
    val prestigeCount: Long,
    val updatedAtEpochMs: Long,
    val equipmentCount: Int
)

object GuestMigrationHelper {

    fun buildComparison(
        localGuest: LocalSaveSnapshot,
        cloudSummary: CloudSaveSummary
    ): Pair<SaveComparisonEntry, SaveComparisonEntry> {
        val localUpdated = localGuest.localSavedAtEpochMs
            .takeIf { it > 0L }
            ?: localGuest.profile.lastActiveEpochMs
        val localEntry = SaveComparisonEntry(
            heroName = localGuest.profile.heroName,
            stage = localGuest.profile.stage,
            maxStage = localGuest.profile.maxStage,
            prestigeCount = localGuest.profile.prestigeCount,
            updatedAtEpochMs = localUpdated,
            equipmentCount = localGuest.equipment.size
        )
        val cloudEntry = SaveComparisonEntry(
            heroName = cloudSummary.profile.heroName,
            stage = cloudSummary.profile.stage,
            maxStage = cloudSummary.profile.maxStage,
            prestigeCount = cloudSummary.profile.prestigeCount,
            updatedAtEpochMs = cloudSummary.updatedAtEpochMs,
            equipmentCount = cloudSummary.equipmentCount
        )
        return localEntry to cloudEntry
    }

    fun resolveLocalSnapshotForChoice(
        choice: ConflictResolutionChoice,
        localGuest: LocalSaveSnapshot,
        cloudSummary: CloudSaveSummary,
        targetUserId: String,
        accountDisplayName: String?,
        migratedRemoteEquipment: List<EquipmentItem>? = null,
        cloudSyncedSuccessfully: Boolean = false
    ): LocalSaveSnapshot {
        val now = System.currentTimeMillis()
        return when (choice) {
            ConflictResolutionChoice.KEEP_LOCAL -> {
                val migrated = LocalSaveStore.migrateSnapshotToUser(
                    guestSnapshot = localGuest,
                    targetUserId = targetUserId,
                    accountDisplayName = accountDisplayName
                )
                migrated.copy(
                    equipment = migratedRemoteEquipment ?: migrated.equipment,
                    pendingCloudSync = !cloudSyncedSuccessfully,
                    lastCloudSyncEpochMs = if (cloudSyncedSuccessfully) now else migrated.lastCloudSyncEpochMs,
                    localSavedAtEpochMs = now
                )
            }
            ConflictResolutionChoice.KEEP_CLOUD -> {
                LocalSaveSnapshot(
                    profile = cloudSummary.profile.copy(userId = targetUserId),
                    equipment = emptyList(),
                    tutorialCompleted = cloudSummary.profile.maxStage > 5L,
                    claimedObjectiveIds = emptySet(),
                    pendingCloudSync = false,
                    lastCloudSyncEpochMs = now,
                    localSavedAtEpochMs = now
                )
            }
        }
    }

    fun formatTimestamp(epochMs: Long, locale: Locale = Locale.getDefault()): String {
        if (epochMs <= 0L) return "—"
        val fmt = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT, locale)
        return fmt.format(Date(epochMs))
    }
}
