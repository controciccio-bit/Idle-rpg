package com.aistudio.aethelgard.kxrqzp.data.local

import android.content.Context
import android.util.Log
import com.aistudio.aethelgard.kxrqzp.data.model.AchievementCatalog
import com.aistudio.aethelgard.kxrqzp.data.model.EquipmentItem
import com.aistudio.aethelgard.kxrqzp.data.model.HeroClass
import com.aistudio.aethelgard.kxrqzp.data.model.MasteryCatalog
import com.aistudio.aethelgard.kxrqzp.data.model.PlayerProfile
import com.aistudio.aethelgard.kxrqzp.data.model.RpgGameCatalog
import com.aistudio.aethelgard.kxrqzp.data.model.SafeMath
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class LocalSaveSnapshot(
    val profile: PlayerProfile,
    val equipment: List<EquipmentItem> = emptyList(),
    val tutorialCompleted: Boolean = false,
    val tutorialTapCount: Int = 0,
    val visitedForgeInTutorial: Boolean = false,
    val claimedObjectiveIds: Set<String> = emptySet(),
    val lastDailyEventDay: Int = 0,
    val dailyEventEndsAtEpochMs: Long = 0L,
    val pendingCloudSync: Boolean = false,
    val lastCloudSyncEpochMs: Long = 0L,
    val localSavedAtEpochMs: Long = 0L,
    val guestPlaySeconds: Long = 0L,
    val guestLinkPromptDismissed: Boolean = false,
    val economyVersion: Int = RpgGameCatalog.CURRENT_ECONOMY_VERSION
)

class LocalSaveStore(private val storageDir: File) {

    constructor(context: Context) : this(File(context.applicationContext.filesDir, "saves"))

    private fun fileForUser(userId: String): File {
        val safeId = userId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(80).ifBlank { "default" }
        return File(storageDir, "aethelgard_save_$safeId.json")
    }

    @Synchronized
    fun load(userId: String): LocalSaveSnapshot? {
        return try {
            val file = fileForUser(userId)
            if (!file.exists()) return null
            val text = file.readText(Charsets.UTF_8)
            if (text.isBlank()) return null
            fromJsonString(text, fallbackUserId = userId)
        } catch (e: Exception) {
            Log.w(TAG, "Failed to load local save for $userId", e)
            null
        }
    }

    @Synchronized
    fun save(snapshot: LocalSaveSnapshot): Boolean {
        return try {
            if (!storageDir.exists()) storageDir.mkdirs()
            val target = fileForUser(snapshot.profile.userId)
            val tmp = File(storageDir, "${target.name}.tmp")
            tmp.writeText(toJsonString(snapshot), Charsets.UTF_8)
            if (target.exists() && !target.delete()) {
                Log.w(TAG, "Could not remove previous save file before rename")
            }
            if (!tmp.renameTo(target)) {
                tmp.copyTo(target, overwrite = true)
                tmp.delete()
            }
            true
        } catch (e: Exception) {
            Log.w(TAG, "Failed to write local save", e)
            false
        }
    }

    @Synchronized
    fun clear(userId: String) {
        try {
            val target = fileForUser(userId)
            if (target.exists()) target.delete()
        } catch (e: Exception) {
            Log.w(TAG, "Failed to clear local save", e)
        }
    }

    @Synchronized
    fun exportSnapshotJson(userId: String): String? {
        val snapshot = load(userId) ?: return null
        return toJsonString(snapshot)
    }

    @Synchronized
    fun importSnapshotJson(jsonString: String, targetUserId: String): Boolean {
        val snapshot = fromJsonString(jsonString, fallbackUserId = targetUserId) ?: return false
        val adjusted = snapshot.copy(profile = snapshot.profile.copy(userId = targetUserId))
        return save(adjusted)
    }

    companion object {
        private const val TAG = "LocalSaveStore"
        const val GUEST_USER_ID = "guest_local"

        /**
         * Migrates a local guest snapshot to an authenticated user account without losing any
         * profile progress, currencies, companions, talents, missions, PvP stats, tutorial state,
         * objectives, or inventory equipment.
         */
        fun migrateSnapshotToUser(
            guestSnapshot: LocalSaveSnapshot,
            targetUserId: String,
            accountDisplayName: String? = null
        ): LocalSaveSnapshot {
            require(targetUserId.isNotBlank() && targetUserId != GUEST_USER_ID) {
                "Target userId must be a valid authenticated UID"
            }
            val currentName = guestSnapshot.profile.heroName.trim()
            val resolvedName = if (
                (currentName.isBlank() || currentName == "Viandante") &&
                !accountDisplayName.isNullOrBlank()
            ) {
                accountDisplayName.trim().take(30)
            } else {
                currentName.ifBlank { "Viandante" }.take(30)
            }
            val migratedProfile = guestSnapshot.profile.copy(
                userId = targetUserId,
                heroName = resolvedName,
                lastActiveEpochMs = maxOf(guestSnapshot.profile.lastActiveEpochMs, System.currentTimeMillis())
            )
            val (normalizedEquip, _) = RpgGameCatalog.normalizeEquippedPerSlot(
                guestSnapshot.equipment.map { item ->
                    item.copy(userId = targetUserId)
                }
            )
            return guestSnapshot.copy(
                profile = migratedProfile,
                equipment = normalizedEquip,
                pendingCloudSync = true,
                localSavedAtEpochMs = System.currentTimeMillis()
            )
        }

        /**
         * Resolves conflicts between local and remote saves without ever losing progress.
         * Prefers the more recent/further-progressed snapshot while preserving the union of quests
         * and highest career counters.
         */
        fun resolveConflict(local: PlayerProfile, remote: PlayerProfile): Pair<PlayerProfile, Boolean> {
            val localAheadInProgress =
                local.prestigeCount > remote.prestigeCount ||
                    (local.prestigeCount == remote.prestigeCount && local.maxStage > remote.maxStage) ||
                    (local.prestigeCount == remote.prestigeCount && local.maxStage == remote.maxStage && local.monstersSlain > remote.monstersSlain)

            val localIsNewer = local.lastActiveEpochMs > remote.lastActiveEpochMs + 2_000L
            val useLocalPrimary = localAheadInProgress || (localIsNewer && local.prestigeCount >= remote.prestigeCount && local.maxStage >= remote.maxStage)

            val mergedQuests = (local.claimedQuestIds + remote.claimedQuestIds).distinct().take(50)
            val mergedAchievements = (local.claimedAchievementIds + remote.claimedAchievementIds)
                .distinct()
                .take(AchievementCatalog.MAX_CLAIMED_CAP)
            val mergedMissions = com.aistudio.aethelgard.kxrqzp.data.model.MissionState.merge(local.missionState, remote.missionState)
            val mergedPvp = com.aistudio.aethelgard.kxrqzp.data.model.PvpState.merge(local.pvpState, remote.pvpState)
            val mergedBlessings = (local.blessingRanks.keys + remote.blessingRanks.keys).associateWith { key ->
                maxOf(local.blessingRanks[key] ?: 0L, remote.blessingRanks[key] ?: 0L)
            }.filterValues { it > 0L }
            val mergedProfile = if (useLocalPrimary) {
                local.copy(
                    maxStage = maxOf(local.maxStage, remote.maxStage),
                    monstersSlain = maxOf(local.monstersSlain, remote.monstersSlain),
                    bossesSlain = maxOf(local.bossesSlain, remote.bossesSlain),
                    totalTaps = maxOf(local.totalTaps, remote.totalTaps),
                    itemsForged = maxOf(local.itemsForged, remote.itemsForged),
                    claimedQuestIds = mergedQuests,
                    claimedAchievementIds = mergedAchievements,
                    blessingRanks = mergedBlessings,
                    pendingBlessingDraft = local.pendingBlessingDraft.ifEmpty { remote.pendingBlessingDraft },
                    missionState = mergedMissions,
                    pvpState = mergedPvp,
                    createdAt = remote.createdAt ?: local.createdAt
                )
            } else {
                remote.copy(
                    maxStage = maxOf(local.maxStage, remote.maxStage),
                    monstersSlain = maxOf(local.monstersSlain, remote.monstersSlain),
                    bossesSlain = maxOf(local.bossesSlain, remote.bossesSlain),
                    totalTaps = maxOf(local.totalTaps, remote.totalTaps),
                    itemsForged = maxOf(local.itemsForged, remote.itemsForged),
                    claimedQuestIds = mergedQuests,
                    claimedAchievementIds = mergedAchievements,
                    blessingRanks = mergedBlessings,
                    pendingBlessingDraft = remote.pendingBlessingDraft.ifEmpty { local.pendingBlessingDraft },
                    missionState = mergedMissions,
                    pvpState = mergedPvp
                )
            }
            val (migratedMerged, _) = MasteryCatalog.migrateLegacyTalents(mergedProfile)
            return migratedMerged to useLocalPrimary
        }

        fun toJsonString(snapshot: LocalSaveSnapshot): String {
            val p = snapshot.profile
            val root = JSONObject()
            root.put("schemaVersion", 4)
            root.put("tutorialCompleted", snapshot.tutorialCompleted)
            root.put("tutorialTapCount", snapshot.tutorialTapCount)
            root.put("visitedForgeInTutorial", snapshot.visitedForgeInTutorial)
            root.put("claimedObjectiveIds", JSONArray(snapshot.claimedObjectiveIds.toList()))
            root.put("lastDailyEventDay", snapshot.lastDailyEventDay)
            root.put("dailyEventEndsAtEpochMs", snapshot.dailyEventEndsAtEpochMs)
            root.put("pendingCloudSync", snapshot.pendingCloudSync)
            root.put("lastCloudSyncEpochMs", snapshot.lastCloudSyncEpochMs)
            root.put("localSavedAtEpochMs", snapshot.localSavedAtEpochMs)
            root.put("guestPlaySeconds", snapshot.guestPlaySeconds)
            root.put("guestLinkPromptDismissed", snapshot.guestLinkPromptDismissed)
            root.put("economyVersion", snapshot.economyVersion)

            val profObj = JSONObject().apply {
                put("userId", p.userId)
                put("heroName", p.heroName)
                put("heroClass", p.heroClass)
                put("level", p.level)
                put("stage", p.stage)
                put("maxStage", p.maxStage)
                put("gold", SafeMath.sanitize(p.gold))
                put("gems", p.gems)
                put("astralShards", SafeMath.sanitize(p.astralShards))
                put("prestigeCount", p.prestigeCount)
                put("tapDamageLevel", p.tapDamageLevel)
                put("critChanceLevel", p.critChanceLevel)
                put("goldBonusLevel", p.goldBonusLevel)
                put("monstersSlain", p.monstersSlain)
                put("bossesSlain", p.bossesSlain)
                put("totalTaps", p.totalTaps)
                put("itemsForged", p.itemsForged)
                put("lastActiveEpochMs", p.lastActiveEpochMs)
                put("companions", JSONObject(p.companions))
                put("talents", JSONObject(p.talents))
                put("claimedQuestIds", JSONArray(p.claimedQuestIds))
                put("claimedAchievementIds", JSONArray(p.claimedAchievementIds))
                put("equippedSkills", JSONArray(p.equippedSkills))
                put("companionFormation", JSONObject(p.companionFormation))
                put("blessingRanks", JSONObject(p.blessingRanks))
                put("pendingBlessingDraft", JSONArray(p.pendingBlessingDraft))
                put("lastLoginDateKey", p.lastLoginDateKey)
                put("loginStreakCount", p.loginStreakCount)
                put("lastClaimedLoginDay", p.lastClaimedLoginDay)
                put("forgePityCounter", p.forgePityCounter)
                put("endlessTowerFloor", p.endlessTowerFloor)
                put("unlockedLoreIds", JSONArray(p.unlockedLoreIds))
                val m = p.missionState
                put("missionState", JSONObject().apply {
                    put("dailyKey", m.dailyKey)
                    put("weeklyKey", m.weeklyKey)
                    put("dailyAnchorStage", m.dailyAnchorStage)
                    put("dailyAnchorPrestige", m.dailyAnchorPrestige)
                    put("weeklyAnchorStage", m.weeklyAnchorStage)
                    put("weeklyAnchorPrestige", m.weeklyAnchorPrestige)
                    put("dailyProgress", JSONObject(m.dailyProgress))
                    put("weeklyProgress", JSONObject(m.weeklyProgress))
                    put("claimedKeys", JSONArray(m.claimedKeys.toList()))
                    put("dailyAllClearClaimedKey", m.dailyAllClearClaimedKey)
                    put("streakDays", m.streakDays)
                    put("lastStreakDayKey", m.lastStreakDayKey)
                    put("claimedStreakMilestones", JSONArray(m.claimedStreakMilestones.toList()))
                    put("highestSeenEpochMs", m.highestSeenEpochMs)
                })
                val pv = p.pvpState
                put("pvpState", JSONObject().apply {
                    put("arenaPoints", pv.arenaPoints)
                    put("wins", pv.wins)
                    put("losses", pv.losses)
                    put("seasonKey", pv.seasonKey)
                    put("battlesUsed", pv.battlesUsed)
                    put("lastChargeResetAtMs", pv.lastChargeResetAtMs)
                    put("pendingSeasonRewardPoints", pv.pendingSeasonRewardPoints)
                    put("pendingSeasonRewardKey", pv.pendingSeasonRewardKey)
                    put("lastClaimedSeasonKey", pv.lastClaimedSeasonKey)
                    put("highestSeenEpochMs", pv.highestSeenEpochMs)
                })
            }
            root.put("profile", profObj)

            val eqArr = JSONArray()
            snapshot.equipment.forEach { item ->
                eqArr.put(
                    JSONObject().apply {
                        put("id", item.id)
                        put("userId", item.userId)
                        put("name", item.name)
                        put("slot", item.slot)
                        put("rarity", item.rarity)
                        put("upgradeLevel", item.upgradeLevel)
                        put("atkBonus", SafeMath.sanitize(item.atkBonus))
                        put("dpsMultiplierPct", SafeMath.sanitize(item.dpsMultiplierPct))
                        put("critBonusPct", item.critBonusPct)
                        put("goldBonusPct", item.goldBonusPct)
                        put("equipped", item.equipped)
                        put("setId", item.setId)
                        put("affixId", item.affixId)
                        put("affixValue", SafeMath.sanitize(item.affixValue, min = 0.0, max = 30.0))
                    }
                )
            }
            root.put("equipment", eqArr)
            return root.toString()
        }

        fun fromJsonString(raw: String, fallbackUserId: String = ""): LocalSaveSnapshot? {
            if (raw.isBlank()) return null
            return try {
                val root = JSONObject(raw)
                val profObj = root.optJSONObject("profile") ?: return null
                fun jsonToMap(obj: JSONObject): MutableMap<String, Any?> {
                    val res = mutableMapOf<String, Any?>()
                    val ks = obj.keys()
                    while (ks.hasNext()) {
                        val key = ks.next()
                        val value = obj.opt(key)
                        res[key] = when (value) {
                            is JSONObject -> jsonToMap(value)
                            is JSONArray -> List(value.length()) { idx -> value.opt(idx) }
                            JSONObject.NULL -> null
                            else -> value
                        }
                    }
                    return res
                }
                val profileMap = jsonToMap(profObj)
                val profile = PlayerProfile.fromMap(profileMap, fallbackUserId = fallbackUserId)

                val eqList = mutableListOf<EquipmentItem>()
                val eqArr = root.optJSONArray("equipment")
                if (eqArr != null) {
                    for (i in 0 until eqArr.length()) {
                        val obj = eqArr.optJSONObject(i) ?: continue
                        val eqMap = jsonToMap(obj)
                        eqList.add(EquipmentItem.fromMap(obj.optString("id"), eqMap, fallbackUserId = profile.userId))
                    }
                }

                val objSet = mutableSetOf<String>()
                val objArr = root.optJSONArray("claimedObjectiveIds")
                if (objArr != null) {
                    for (i in 0 until objArr.length()) {
                        val s = objArr.optString(i)
                        if (s.isNotBlank() && s != "null") objSet.add(s)
                    }
                }

                LocalSaveSnapshot(
                    profile = profile,
                    equipment = eqList,
                    tutorialCompleted = root.optBoolean("tutorialCompleted", false),
                    tutorialTapCount = root.optInt("tutorialTapCount", 0).coerceAtLeast(0),
                    visitedForgeInTutorial = root.optBoolean("visitedForgeInTutorial", false),
                    claimedObjectiveIds = objSet,
                    lastDailyEventDay = root.optInt("lastDailyEventDay", 0).coerceAtLeast(0),
                    dailyEventEndsAtEpochMs = root.optLong("dailyEventEndsAtEpochMs", 0L).coerceAtLeast(0L),
                    pendingCloudSync = root.optBoolean("pendingCloudSync", false),
                    lastCloudSyncEpochMs = root.optLong("lastCloudSyncEpochMs", 0L).coerceAtLeast(0L),
                    localSavedAtEpochMs = root.optLong("localSavedAtEpochMs", 0L).coerceAtLeast(0L),
                    guestPlaySeconds = root.optLong("guestPlaySeconds", 0L).coerceAtLeast(0L),
                    guestLinkPromptDismissed = root.optBoolean("guestLinkPromptDismissed", false),
                    economyVersion = root.optInt("economyVersion", 1).coerceAtLeast(1)
                )
            } catch (e: Exception) {
                Log.w(TAG, "Failed to parse local save JSON", e)
                null
            }
        }
    }
}
