package com.aistudio.aethelgard.kxrqzp.data.repository

import android.content.Context
import com.aistudio.aethelgard.kxrqzp.R
import com.aistudio.aethelgard.kxrqzp.data.local.LocalSaveSnapshot
import com.aistudio.aethelgard.kxrqzp.data.model.AchievementCatalog
import com.aistudio.aethelgard.kxrqzp.data.model.EquipSlot
import com.aistudio.aethelgard.kxrqzp.data.model.EquipmentItem
import com.aistudio.aethelgard.kxrqzp.data.model.HeroClass
import com.aistudio.aethelgard.kxrqzp.data.model.LeaderboardEntry
import com.aistudio.aethelgard.kxrqzp.data.model.PlayerProfile
import com.aistudio.aethelgard.kxrqzp.data.model.PvpRules
import com.aistudio.aethelgard.kxrqzp.data.model.Rarity
import com.aistudio.aethelgard.kxrqzp.data.model.RpgGameCatalog
import com.aistudio.aethelgard.kxrqzp.data.model.SafeMath
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

data class CloudSaveSummary(
    val profile: PlayerProfile,
    val equipmentCount: Int,
    val updatedAtEpochMs: Long
)

class RpgRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("L'utente deve accedere con Google prima di accedere a Firestore.")
    }

    private fun parseProfileSnapshot(snapshot: DocumentSnapshot): PlayerProfile? {
        if (!snapshot.exists()) return null
        val data = snapshot.getData(DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) ?: return null
        return PlayerProfile.fromMap(data, fallbackUserId = snapshot.id)
    }

    private fun parseEquipmentSnapshot(snapshot: DocumentSnapshot): EquipmentItem? {
        val data = snapshot.getData(DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) ?: return null
        return EquipmentItem.fromMap(snapshot.id, data)
    }

    private fun parseLeaderboardSnapshot(snapshot: DocumentSnapshot): LeaderboardEntry? {
        val data = snapshot.getData(DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) ?: return null
        return LeaderboardEntry.fromMap(snapshot.id, data)
    }

    fun observePlayerProfile(userId: String): Flow<PlayerProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Sessione utente non corrispondente." }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot -> parseProfileSnapshot(snapshot) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeEquipment(userId: String): Flow<List<EquipmentItem>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Sessione utente non corrispondente." }
        val path = "users/$uid/equipment"
        emitAll(
            db.collection("users").document(uid).collection("equipment")
                .snapshots()
                .map { snapshot ->
                    snapshot.documents
                        .mapNotNull { parseEquipmentSnapshot(it) }
                        .sortedWith(
                            compareByDescending<EquipmentItem> { it.equipped }
                                .thenByDescending { Rarity.fromRaw(it.rarity).ordinal }
                                .thenByDescending { it.upgradeLevel }
                        )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeLeaderboard(): Flow<List<LeaderboardEntry>> = flow {
        val uid = requireUserId()
        val path = "leaderboard"
        emitAll(
            db.collection("leaderboard")
                .whereGreaterThanOrEqualTo("maxStage", 1L)
                .orderBy("maxStage", Query.Direction.DESCENDING)
                .limit(25L)
                .snapshots()
                .map { snapshot ->
                    snapshot.documents.mapNotNull { parseLeaderboardSnapshot(it) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensurePlayerProfile(userId: String, defaultName: String): Result<PlayerProfile> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "UID mismatch" }
            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            if (existing.exists()) {
                val parsed = parseProfileSnapshot(existing)
                if (parsed != null) return Result.success(parsed)
            }

            val cleanName = defaultName.trim().take(30).ifBlank { "Viandante" }
            val nowMs = System.currentTimeMillis().coerceAtLeast(0L)
            val initialPayload = mapOf(
                "userId" to uid,
                "heroName" to cleanName,
                "heroClass" to HeroClass.VANGUARD.name,
                "level" to 1L,
                "stage" to 1L,
                "maxStage" to 1L,
                "gold" to 40.0,
                "gems" to 50L,
                "astralShards" to 0.0,
                "prestigeCount" to 0L,
                "tapDamageLevel" to 1L,
                "critChanceLevel" to 0L,
                "goldBonusLevel" to 0L,
                "monstersSlain" to 0L,
                "bossesSlain" to 0L,
                "totalTaps" to 0L,
                "itemsForged" to 0L,
                "companions" to mapOf("kaelen" to 1L),
                "talents" to emptyMap<String, Long>(),
                "claimedQuestIds" to emptyList<String>(),
                "claimedAchievementIds" to emptyList<String>(),
                "lastActiveEpochMs" to nowMs,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            val starterSwordRef = docRef.collection("equipment").document()
            val starterSwordPayload = mapOf(
                "userId" to uid,
                "name" to "Spada dell'Iniziato",
                "slot" to EquipSlot.WEAPON.name,
                "rarity" to Rarity.COMMON.name,
                "upgradeLevel" to 1L,
                "atkBonus" to 12.0,
                "dpsMultiplierPct" to 5.0,
                "critBonusPct" to 2L,
                "goldBonusPct" to 0L,
                "equipped" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            val leaderboardRef = db.collection("leaderboard").document(uid)
            val leaderboardPayload = mapOf(
                "userId" to uid,
                "heroName" to cleanName,
                "heroClass" to HeroClass.VANGUARD.name,
                "maxStage" to 1L,
                "totalPower" to 50.0,
                "prestigeCount" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            val batch = db.batch()
            batch.set(docRef, initialPayload)
            batch.set(starterSwordRef, starterSwordPayload)
            batch.set(leaderboardRef, leaderboardPayload)
            batch.commit().await()

            val created = PlayerProfile(
                userId = uid,
                heroName = cleanName,
                heroClass = HeroClass.VANGUARD.name,
                gold = 40.0,
                gems = 50L,
                lastActiveEpochMs = nowMs
            )
            Result.success(created)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveProgressSnapshot(
        profile: PlayerProfile,
        totalPower: Double,
        tapDamage: Double = 10.0,
        partyDps: Double = 6.0,
        critChancePct: Double = 5.0,
        equippedSummary: String = "",
        companionSummary: String = ""
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Non autenticato"))
        if (uid != profile.userId) return Result.failure(IllegalStateException("UID non corrispondente"))
        val path = "users/$uid"
        return try {
            val cleanName = profile.heroName.trim().take(30).ifBlank { "Viandante" }
            val cleanClass = HeroClass.fromRaw(profile.heroClass).name
            val nowMs = System.currentTimeMillis().coerceAtLeast(0L)
            val safeStage = profile.stage.coerceIn(1L, 10_000L)
            val safeMaxStage = maxOf(profile.maxStage, safeStage).coerceIn(1L, 10_000L)
            val safePrestige = profile.prestigeCount.coerceIn(0L, 5_000L)
            val safeLevel = profile.level.coerceIn(1L, 1_000_000L)
            val safePower = SafeMath.sanitize(totalPower, min = 0.0, max = 1e150)
            val safeArenaPoints = profile.pvpState.arenaPoints.coerceIn(
                0L,
                com.aistudio.aethelgard.kxrqzp.data.model.PvpRules.maxPlausibleArenaPoints(safeMaxStage, safePrestige)
            )
            val safePvpWins = profile.pvpState.wins.coerceIn(0L, 1_000_000L)
            val safePvpLosses = profile.pvpState.losses.coerceIn(0L, 1_000_000L)
            val safePvpSeason = profile.pvpState.seasonKey.coerceAtLeast(0).toLong()

            val userRef = db.collection("users").document(uid)
            val profileUpdate = mapOf(
                "heroName" to cleanName,
                "heroClass" to cleanClass,
                "level" to safeLevel,
                "stage" to safeStage,
                "maxStage" to safeMaxStage,
                "gold" to SafeMath.sanitize(profile.gold, min = 0.0, max = 1e150),
                "gems" to profile.gems.coerceIn(0L, 100_000_000L),
                "astralShards" to SafeMath.sanitize(profile.astralShards, min = 0.0, max = 1e150),
                "prestigeCount" to safePrestige,
                "tapDamageLevel" to profile.tapDamageLevel.coerceIn(1L, 1_000_000L),
                "critChanceLevel" to profile.critChanceLevel.coerceIn(0L, 40L),
                "goldBonusLevel" to profile.goldBonusLevel.coerceIn(0L, 100_000L),
                "monstersSlain" to profile.monstersSlain.coerceIn(0L, 1_000_000_000L),
                "bossesSlain" to profile.bossesSlain.coerceIn(0L, 100_000_000L),
                "totalTaps" to profile.totalTaps.coerceIn(0L, 1_000_000_000L),
                "itemsForged" to profile.itemsForged.coerceIn(0L, 1_000_000L),
                "companions" to profile.companions.entries.take(10).associate { it.key to it.value.coerceAtLeast(0L) },
                "talents" to profile.talents.entries.take(10).associate { it.key to it.value.coerceAtLeast(0L) },
                "claimedQuestIds" to profile.claimedQuestIds.take(50),
                "claimedAchievementIds" to profile.claimedAchievementIds.distinct().take(AchievementCatalog.MAX_CLAIMED_CAP),
                "lastActiveEpochMs" to nowMs,
                "missionState" to profile.missionState.toFirestoreMap(),
                "pvpState" to profile.pvpState.copy(arenaPoints = safeArenaPoints).toFirestoreMap(),
                "equippedSkills" to profile.equippedSkills.take(3),
                "companionFormation" to profile.companionFormation.entries.take(10).associate { it.key to it.value },
                "blessingRanks" to profile.blessingRanks.entries.take(16).associate { it.key to it.value.coerceAtLeast(0L) },
                "pendingBlessingDraft" to profile.pendingBlessingDraft.take(3),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            // Update user profile first so leaderboard getAfter() anti-cheat check sees fresh stage, prestige & PvP stats
            val lbRef = db.collection("leaderboard").document(uid)
            val lbSnapshot = lbRef.get().await()
            val cleanEquipped = equippedSummary.trim().take(120)
            val cleanSquad = companionSummary.trim().take(120)
            val lbUpdateFields = mapOf(
                "heroName" to cleanName,
                "heroClass" to cleanClass,
                "maxStage" to safeMaxStage,
                "totalPower" to safePower,
                "prestigeCount" to safePrestige,
                "level" to safeLevel,
                "tapDamage" to SafeMath.sanitize(tapDamage, min = 0.0, max = 1e150),
                "partyDps" to SafeMath.sanitize(partyDps, min = 0.0, max = 1e150),
                "critChancePct" to SafeMath.sanitize(critChancePct, min = 0.0, max = 95.0),
                "equippedSummary" to cleanEquipped,
                "companionSummary" to cleanSquad,
                "arenaPoints" to safeArenaPoints,
                "pvpWins" to safePvpWins,
                "pvpLosses" to safePvpLosses,
                "pvpSeasonKey" to safePvpSeason,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val batch = db.batch()
            batch.update(userRef, profileUpdate)
            if (lbSnapshot.exists()) {
                batch.update(lbRef, lbUpdateFields)
            } else {
                batch.set(
                    lbRef,
                    lbUpdateFields + mapOf(
                        "userId" to uid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun forgeEquipment(
        userId: String,
        newItem: EquipmentItem,
        newGold: Double,
        newGems: Long,
        newItemsForged: Long
    ): Result<String> {
        val path = "users/$userId/equipment"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "UID non corrispondente" }
            val userRef = db.collection("users").document(uid)
            val itemRef = userRef.collection("equipment").document()

            val itemPayload = mapOf(
                "userId" to uid,
                "name" to newItem.name.trim().take(60).ifBlank { "Reliquia Antica" },
                "slot" to EquipSlot.fromRaw(newItem.slot).name,
                "rarity" to Rarity.fromRaw(newItem.rarity).name,
                "upgradeLevel" to newItem.upgradeLevel.coerceIn(1L, RpgGameCatalog.maxUpgradeLevelFor(newItem)),
                "atkBonus" to SafeMath.sanitize(newItem.atkBonus, min = 0.0, max = 1e150),
                "dpsMultiplierPct" to SafeMath.sanitize(newItem.dpsMultiplierPct, min = 0.0, max = 1e150),
                "critBonusPct" to newItem.critBonusPct.coerceIn(0L, 500L),
                "goldBonusPct" to newItem.goldBonusPct.coerceIn(0L, 10_000L),
                "equipped" to false,
                "setId" to newItem.setId.take(32),
                "affixId" to newItem.affixId.take(32),
                "affixValue" to SafeMath.sanitize(newItem.affixValue, min = 0.0, max = 30.0),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            val batch = db.batch()
            batch.set(itemRef, itemPayload)
            batch.update(
                userRef,
                mapOf(
                    "gold" to SafeMath.sanitize(newGold, min = 0.0, max = 1e150),
                    "gems" to newGems.coerceAtLeast(0L),
                    "itemsForged" to newItemsForged.coerceAtLeast(0L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(itemRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun equipItem(
        userId: String,
        targetItem: EquipmentItem,
        previousItems: List<EquipmentItem>
    ): Result<List<String>> {
        val path = "users/$userId/equipment/${targetItem.id}"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "UID non corrispondente" }
            require(targetItem.id.isNotBlank()) { "ID oggetto non valido" }

            val targetSlot = EquipSlot.fromRaw(targetItem.slot).name
            val equipCol = db.collection("users").document(uid).collection("equipment")

            // Query Firestore directly so no duplicate equipped item can survive even if caller state is stale.
            val remoteSlotDocs = equipCol
                .whereEqualTo("slot", targetSlot)
                .get()
                .await()
                .documents
                .mapNotNull { parseEquipmentSnapshot(it) }

            val idsToUnequip = collectUnequipIdsForSlot(
                remoteSlotItems = remoteSlotDocs,
                previousItems = previousItems,
                targetSlot = targetSlot,
                targetItemId = targetItem.id
            )

            val batch = db.batch()
            idsToUnequip.forEach { oldId ->
                batch.update(
                    equipCol.document(oldId),
                    mapOf("equipped" to false, "updatedAt" to FieldValue.serverTimestamp())
                )
            }
            batch.update(
                equipCol.document(targetItem.id),
                mapOf("equipped" to true, "updatedAt" to FieldValue.serverTimestamp())
            )
            batch.commit().await()
            Result.success(idsToUnequip)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun unequipItems(userId: String, itemsToUnequip: List<EquipmentItem>): Result<Unit> {
        val validIds = itemsToUnequip
            .map { it.id }
            .filter { it.isNotBlank() && !it.startsWith("local_") }
            .distinct()
        if (validIds.isEmpty()) return Result.success(Unit)

        val path = "users/$userId/equipment"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "UID non corrispondente" }
            val equipCol = db.collection("users").document(uid).collection("equipment")
            val batch = db.batch()
            validIds.forEach { docId ->
                batch.update(
                    equipCol.document(docId),
                    mapOf("equipped" to false, "updatedAt" to FieldValue.serverTimestamp())
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun upgradeEquipment(userId: String, item: EquipmentItem, newGold: Double): Result<Unit> {
        val path = "users/$userId/equipment/${item.id}"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "UID non corrispondente" }
            require(item.id.isNotBlank()) { "ID oggetto non valido" }
            val maxRarityLv = RpgGameCatalog.maxUpgradeLevelFor(item)
            require(item.upgradeLevel < maxRarityLv) { "Livello massimo raggiunto" }

            val upgraded = RpgGameCatalog.nextUpgradedEquipment(item)
            val userRef = db.collection("users").document(uid)
            val itemRef = userRef.collection("equipment").document(item.id)

            val batch = db.batch()
            batch.update(
                itemRef,
                mapOf(
                    "upgradeLevel" to upgraded.upgradeLevel.coerceIn(1L, maxRarityLv),
                    "atkBonus" to SafeMath.sanitize(upgraded.atkBonus, min = 1.0, max = 1e150),
                    "dpsMultiplierPct" to SafeMath.sanitize(upgraded.dpsMultiplierPct, min = 1.0, max = 1e150),
                    "critBonusPct" to upgraded.critBonusPct.coerceIn(0L, 500L),
                    "goldBonusPct" to upgraded.goldBonusPct.coerceIn(0L, 10_000L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                userRef,
                mapOf(
                    "gold" to SafeMath.sanitize(newGold, min = 0.0, max = 1e150),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun upgradeEquipmentMulti(
        userId: String,
        item: EquipmentItem,
        upgradedItem: EquipmentItem,
        newGold: Double
    ): Result<Unit> {
        val path = "users/$userId/equipment/${item.id}"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "UID non corrispondente" }
            require(item.id.isNotBlank()) { "ID oggetto non valido" }
            val maxRarityLv = RpgGameCatalog.maxUpgradeLevelFor(item)
            require(upgradedItem.upgradeLevel <= maxRarityLv) { "Livello massimo superato" }
            require(upgradedItem.upgradeLevel > item.upgradeLevel) { "Nessun livello aggiunto" }

            val userRef = db.collection("users").document(uid)
            val itemRef = userRef.collection("equipment").document(item.id)

            val batch = db.batch()
            batch.update(
                itemRef,
                mapOf(
                    "upgradeLevel" to upgradedItem.upgradeLevel.coerceIn(1L, maxRarityLv),
                    "atkBonus" to SafeMath.sanitize(upgradedItem.atkBonus, min = 1.0, max = 1e150),
                    "dpsMultiplierPct" to SafeMath.sanitize(upgradedItem.dpsMultiplierPct, min = 1.0, max = 1e150),
                    "critBonusPct" to upgradedItem.critBonusPct.coerceIn(0L, 500L),
                    "goldBonusPct" to upgradedItem.goldBonusPct.coerceIn(0L, 10_000L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                userRef,
                mapOf(
                    "gold" to SafeMath.sanitize(newGold, min = 0.0, max = 1e150),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun equipBestBatch(
        userId: String,
        itemsToEquip: List<EquipmentItem>,
        itemsToUnequip: List<EquipmentItem>
    ): Result<Unit> {
        val equipIds = itemsToEquip.map { it.id }.filter { it.isNotBlank() && !it.startsWith("local_") }.distinct()
        val unequipIds = itemsToUnequip.map { it.id }.filter { it.isNotBlank() && !it.startsWith("local_") && it !in equipIds }.distinct()
        if (equipIds.isEmpty() && unequipIds.isEmpty()) return Result.success(Unit)
        val path = "users/$userId/equipment"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "UID non corrispondente" }
            val equipCol = db.collection("users").document(uid).collection("equipment")
            val batch = db.batch()
            unequipIds.forEach { oldId ->
                batch.update(
                    equipCol.document(oldId),
                    mapOf("equipped" to false, "updatedAt" to FieldValue.serverTimestamp())
                )
            }
            equipIds.forEach { newId ->
                batch.update(
                    equipCol.document(newId),
                    mapOf("equipped" to true, "updatedAt" to FieldValue.serverTimestamp())
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun empowerEquipment(userId: String, item: EquipmentItem, newGems: Long): Result<Unit> {
        val path = "users/$userId/equipment/${item.id}"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "UID non corrispondente" }
            require(item.id.isNotBlank()) { "ID oggetto non valido" }
            val maxRarityLv = RpgGameCatalog.maxUpgradeLevelFor(item)
            require(item.upgradeLevel < maxRarityLv) { "Livello massimo raggiunto" }

            val empowered = RpgGameCatalog.nextEmpoweredEquipment(item)
            val userRef = db.collection("users").document(uid)
            val itemRef = userRef.collection("equipment").document(item.id)

            val batch = db.batch()
            batch.update(
                itemRef,
                mapOf(
                    "upgradeLevel" to empowered.upgradeLevel.coerceIn(1L, maxRarityLv),
                    "atkBonus" to SafeMath.sanitize(empowered.atkBonus, min = 1.0, max = 1e150),
                    "dpsMultiplierPct" to SafeMath.sanitize(empowered.dpsMultiplierPct, min = 1.0, max = 1e150),
                    "critBonusPct" to empowered.critBonusPct.coerceIn(0L, 500L),
                    "goldBonusPct" to empowered.goldBonusPct.coerceIn(0L, 10_000L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                userRef,
                mapOf(
                    "gems" to newGems.coerceIn(0L, 100_000_000L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun syncMigratedEquipment(
        userId: String,
        changedItems: List<EquipmentItem>,
        newGems: Long,
        newAstralShards: Double
    ): Result<Unit> {
        val remoteItems = changedItems.filter { it.id.isNotBlank() && !it.id.startsWith("local_") }
        val path = "users/$userId/equipment"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "UID non corrispondente" }
            val userRef = db.collection("users").document(uid)
            val equipCol = userRef.collection("equipment")

            val chunks = if (remoteItems.isEmpty()) listOf(emptyList()) else remoteItems.chunked(400)
            chunks.forEachIndexed { idx, chunk ->
                val batch = db.batch()
                chunk.forEach { item ->
                    val maxRarityLv = RpgGameCatalog.maxUpgradeLevelFor(item)
                    batch.update(
                        equipCol.document(item.id),
                        mapOf(
                            "upgradeLevel" to item.upgradeLevel.coerceIn(1L, maxRarityLv),
                            "atkBonus" to SafeMath.sanitize(item.atkBonus, min = 1.0, max = 1e150),
                            "dpsMultiplierPct" to SafeMath.sanitize(item.dpsMultiplierPct, min = 1.0, max = 1e150),
                            "critBonusPct" to item.critBonusPct.coerceIn(0L, 500L),
                            "goldBonusPct" to item.goldBonusPct.coerceIn(0L, 10_000L),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                if (idx == 0) {
                    batch.update(
                        userRef,
                        mapOf(
                            "gems" to newGems.coerceIn(0L, 100_000_000L),
                            "astralShards" to SafeMath.sanitize(newAstralShards, min = 0.0, max = 1e150),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun salvageEquipment(userId: String, item: EquipmentItem, newGems: Long): Result<Unit> {
        val path = "users/$userId/equipment/${item.id}"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "UID non corrispondente" }
            require(item.id.isNotBlank()) { "ID oggetto non valido" }
            require(!item.equipped) { "Impossibile riciclare un oggetto equipaggiato" }

            val userRef = db.collection("users").document(uid)
            val itemRef = userRef.collection("equipment").document(item.id)

            val batch = db.batch()
            batch.delete(itemRef)
            batch.update(
                userRef,
                mapOf(
                    "gems" to newGems.coerceAtLeast(0L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun salvageEquipmentBatch(
        userId: String,
        items: List<EquipmentItem>,
        newGems: Long
    ): Result<Unit> {
        val safeItems = items.filter { !it.equipped && it.id.isNotBlank() && !it.id.startsWith("local_") }
        val path = "users/$userId/equipment"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "UID non corrispondente" }
            val userRef = db.collection("users").document(uid)
            val equipCol = userRef.collection("equipment")

            val batch = db.batch()
            safeItems.distinctBy { it.id }.forEach { item ->
                batch.delete(equipCol.document(item.id))
            }
            batch.update(
                userRef,
                mapOf(
                    "gems" to newGems.coerceAtLeast(0L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun inspectExistingCloudSave(userId: String): Result<CloudSaveSummary?> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "UID non corrispondente" }
            val userRef = db.collection("users").document(uid)
            val snap = userRef.get().await()
            if (!snap.exists()) {
                return Result.success(null)
            }
            val parsed = parseProfileSnapshot(snap) ?: return Result.success(null)
            val equipSnap = userRef.collection("equipment").get().await()
            val updatedAtMs = parsed.updatedAt?.toDate()?.time
                ?: parsed.lastActiveEpochMs.takeIf { it > 0L }
                ?: System.currentTimeMillis()
            Result.success(
                CloudSaveSummary(
                    profile = parsed,
                    equipmentCount = equipSnap.size(),
                    updatedAtEpochMs = updatedAtMs
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun migrateLocalSnapshotToCloud(
        userId: String,
        migratedSnapshot: LocalSaveSnapshot
    ): Result<List<EquipmentItem>> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "UID non corrispondente" }

            val userRef = db.collection("users").document(uid)
            val equipCol = userRef.collection("equipment")
            val lbRef = db.collection("leaderboard").document(uid)

            val existingUser = userRef.get().await()
            val existingEquipDocs = equipCol.get().await()
            val existingLb = lbRef.get().await()

            val p = migratedSnapshot.profile
            val nowMs = System.currentTimeMillis().coerceAtLeast(0L)
            val cleanName = p.heroName.trim().take(30).ifBlank { "Viandante" }
            val cleanClass = HeroClass.fromRaw(p.heroClass).name
            val safeStage = p.stage.coerceIn(1L, 10_000L)
            val safeMaxStage = maxOf(p.maxStage, safeStage).coerceIn(1L, 10_000L)
            val safePrestige = p.prestigeCount.coerceIn(0L, 5_000L)
            val safeLevel = p.level.coerceIn(1L, 1_000_000L)
            val safeArenaPoints = p.pvpState.arenaPoints.coerceIn(
                0L,
                PvpRules.maxPlausibleArenaPoints(safeMaxStage, safePrestige)
            )

            val mutableFields = mapOf(
                "heroName" to cleanName,
                "heroClass" to cleanClass,
                "level" to safeLevel,
                "stage" to safeStage,
                "maxStage" to safeMaxStage,
                "gold" to SafeMath.sanitize(p.gold, min = 0.0, max = 1e150),
                "gems" to p.gems.coerceIn(0L, 100_000_000L),
                "astralShards" to SafeMath.sanitize(p.astralShards, min = 0.0, max = 1e150),
                "prestigeCount" to safePrestige,
                "tapDamageLevel" to p.tapDamageLevel.coerceIn(1L, 1_000_000L),
                "critChanceLevel" to p.critChanceLevel.coerceIn(0L, 40L),
                "goldBonusLevel" to p.goldBonusLevel.coerceIn(0L, 100_000L),
                "monstersSlain" to p.monstersSlain.coerceIn(0L, 1_000_000_000L),
                "bossesSlain" to p.bossesSlain.coerceIn(0L, 100_000_000L),
                "totalTaps" to p.totalTaps.coerceIn(0L, 1_000_000_000L),
                "itemsForged" to p.itemsForged.coerceIn(0L, 1_000_000L),
                "companions" to p.companions.entries.take(10).associate { it.key to it.value.coerceAtLeast(0L) },
                "talents" to p.talents.entries.take(10).associate { it.key to it.value.coerceAtLeast(0L) },
                "claimedQuestIds" to p.claimedQuestIds.take(50),
                "claimedAchievementIds" to p.claimedAchievementIds.distinct().take(AchievementCatalog.MAX_CLAIMED_CAP),
                "lastActiveEpochMs" to nowMs,
                "missionState" to p.missionState.toFirestoreMap(),
                "pvpState" to p.pvpState.copy(arenaPoints = safeArenaPoints).toFirestoreMap(),
                "equippedSkills" to p.equippedSkills.take(3),
                "companionFormation" to p.companionFormation.entries.take(10).associate { it.key to it.value },
                "blessingRanks" to p.blessingRanks.entries.take(16).associate { it.key to it.value.coerceAtLeast(0L) },
                "pendingBlessingDraft" to p.pendingBlessingDraft.take(3),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            val (normalizedEquip, _) = RpgGameCatalog.normalizeEquippedPerSlot(
                migratedSnapshot.equipment.take(RpgGameCatalog.MAX_INVENTORY_SIZE)
            )
            val stats = RpgGameCatalog.computeStats(p, normalizedEquip)
            val equippedSummary = RpgGameCatalog.effectiveEquippedBySlot(normalizedEquip).values
                .joinToString(" • ") { it.name }
                .take(120)
            val companionSummary = RpgGameCatalog.companions
                .filter { (p.companions[it.id] ?: 0L) > 0L }
                .joinToString(", ") { it.name }
                .take(120)

            val lbUpdateFields = mapOf(
                "heroName" to cleanName,
                "heroClass" to cleanClass,
                "maxStage" to safeMaxStage,
                "totalPower" to SafeMath.sanitize(stats.totalPower, min = 0.0, max = 1e150),
                "prestigeCount" to safePrestige,
                "level" to safeLevel,
                "tapDamage" to SafeMath.sanitize(stats.tapDamage, min = 0.0, max = 1e150),
                "partyDps" to SafeMath.sanitize(stats.partyDps, min = 0.0, max = 1e150),
                "critChancePct" to SafeMath.sanitize(stats.critChancePct, min = 0.0, max = 95.0),
                "equippedSummary" to equippedSummary,
                "companionSummary" to companionSummary,
                "arenaPoints" to safeArenaPoints,
                "pvpWins" to p.pvpState.wins.coerceIn(0L, 1_000_000L),
                "pvpLosses" to p.pvpState.losses.coerceIn(0L, 1_000_000L),
                "pvpSeasonKey" to p.pvpState.seasonKey.coerceAtLeast(0).toLong(),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            val batch = db.batch()
            if (existingUser.exists()) {
                batch.update(userRef, mutableFields)
            } else {
                batch.set(
                    userRef,
                    mutableFields + mapOf(
                        "userId" to uid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            existingEquipDocs.documents.forEach { oldDoc ->
                batch.delete(oldDoc.reference)
            }

            val remoteEquipment = normalizedEquip.map { item ->
                val newRef = equipCol.document()
                val payload = mapOf(
                    "userId" to uid,
                    "name" to item.name.trim().take(60).ifBlank { "Reliquia Antica" },
                    "slot" to EquipSlot.fromRaw(item.slot).name,
                    "rarity" to Rarity.fromRaw(item.rarity).name,
                    "upgradeLevel" to item.upgradeLevel.coerceIn(1L, RpgGameCatalog.maxUpgradeLevelFor(item)),
                    "atkBonus" to SafeMath.sanitize(item.atkBonus, min = 0.0, max = 1e150),
                    "dpsMultiplierPct" to SafeMath.sanitize(item.dpsMultiplierPct, min = 0.0, max = 1e150),
                    "critBonusPct" to item.critBonusPct.coerceIn(0L, 500L),
                    "goldBonusPct" to item.goldBonusPct.coerceIn(0L, 10_000L),
                    "equipped" to item.equipped,
                    "setId" to item.setId.take(32),
                    "affixId" to item.affixId.take(32),
                    "affixValue" to SafeMath.sanitize(item.affixValue, min = 0.0, max = 30.0),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                batch.set(newRef, payload)
                item.copy(id = newRef.id, userId = uid)
            }

            if (existingLb.exists()) {
                batch.update(lbRef, lbUpdateFields)
            } else {
                batch.set(
                    lbRef,
                    lbUpdateFields + mapOf(
                        "userId" to uid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            batch.commit().await()
            Result.success(remoteEquipment)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    companion object {
        /**
         * Merges remote slot documents with the caller's previous list to find every other
         * equipped item in the same slot that must be unequipped atomically.
         */
        fun collectUnequipIdsForSlot(
            remoteSlotItems: List<EquipmentItem>,
            previousItems: List<EquipmentItem>,
            targetSlot: String,
            targetItemId: String
        ): List<String> {
            val normalizedSlot = EquipSlot.fromRaw(targetSlot).name
            return (remoteSlotItems + previousItems)
                .filter {
                    EquipSlot.fromRaw(it.slot).name == normalizedSlot &&
                        it.equipped &&
                        it.id.isNotBlank() &&
                        !it.id.startsWith("local_") &&
                        it.id != targetItemId
                }
                .map { it.id }
                .distinct()
        }
    }
}
