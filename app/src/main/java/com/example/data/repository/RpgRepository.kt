package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.model.EquipSlot
import com.example.data.model.EquipmentItem
import com.example.data.model.HeroClass
import com.example.data.model.LeaderboardEntry
import com.example.data.model.PlayerProfile
import com.example.data.model.Rarity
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
import kotlin.math.roundToLong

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

    fun observePlayerProfile(userId: String): Flow<PlayerProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Sessione utente non corrispondente." }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(PlayerProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else {
                        null
                    }
                }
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
                    snapshot.toObjects(EquipmentItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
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
                    snapshot.toObjects(LeaderboardEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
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
                val parsed = existing.toObject(PlayerProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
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
                "gold" to 40L,
                "gems" to 50L,
                "astralShards" to 0L,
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
                "atkBonus" to 12L,
                "dpsMultiplierPct" to 5L,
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
                "totalPower" to 50L,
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
                gold = 40L,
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

    suspend fun saveProgressSnapshot(profile: PlayerProfile, totalPower: Long): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Non autenticato"))
        if (uid != profile.userId) return Result.failure(IllegalStateException("UID non corrispondente"))
        val path = "users/$uid"
        return try {
            val cleanName = profile.heroName.trim().take(30).ifBlank { "Viandante" }
            val cleanClass = HeroClass.fromRaw(profile.heroClass).name
            val nowMs = System.currentTimeMillis().coerceAtLeast(0L)

            val profileUpdate = mapOf(
                "heroName" to cleanName,
                "heroClass" to cleanClass,
                "level" to profile.level.coerceAtLeast(1L),
                "stage" to profile.stage.coerceAtLeast(1L),
                "maxStage" to profile.maxStage.coerceAtLeast(1L),
                "gold" to profile.gold.coerceAtLeast(0L),
                "gems" to profile.gems.coerceAtLeast(0L),
                "astralShards" to profile.astralShards.coerceAtLeast(0L),
                "prestigeCount" to profile.prestigeCount.coerceAtLeast(0L),
                "tapDamageLevel" to profile.tapDamageLevel.coerceAtLeast(1L),
                "critChanceLevel" to profile.critChanceLevel.coerceAtLeast(0L),
                "goldBonusLevel" to profile.goldBonusLevel.coerceAtLeast(0L),
                "monstersSlain" to profile.monstersSlain.coerceAtLeast(0L),
                "bossesSlain" to profile.bossesSlain.coerceAtLeast(0L),
                "totalTaps" to profile.totalTaps.coerceAtLeast(0L),
                "itemsForged" to profile.itemsForged.coerceAtLeast(0L),
                "companions" to profile.companions.entries.take(10).associate { it.key to it.value.coerceAtLeast(0L) },
                "talents" to profile.talents.entries.take(10).associate { it.key to it.value.coerceAtLeast(0L) },
                "claimedQuestIds" to profile.claimedQuestIds.take(50),
                "lastActiveEpochMs" to nowMs,
                "updatedAt" to FieldValue.serverTimestamp()
            )

            db.collection("users").document(uid).update(profileUpdate).await()

            // Sync public leaderboard document
            val lbRef = db.collection("leaderboard").document(uid)
            val lbSnapshot = lbRef.get().await()
            if (lbSnapshot.exists()) {
                lbRef.update(
                    mapOf(
                        "heroName" to cleanName,
                        "heroClass" to cleanClass,
                        "maxStage" to profile.maxStage.coerceAtLeast(1L),
                        "totalPower" to totalPower.coerceAtLeast(0L),
                        "prestigeCount" to profile.prestigeCount.coerceAtLeast(0L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                lbRef.set(
                    mapOf(
                        "userId" to uid,
                        "heroName" to cleanName,
                        "heroClass" to cleanClass,
                        "maxStage" to profile.maxStage.coerceAtLeast(1L),
                        "totalPower" to totalPower.coerceAtLeast(0L),
                        "prestigeCount" to profile.prestigeCount.coerceAtLeast(0L),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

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
        newGold: Long,
        newGems: Long,
        newItemsForged: Long
    ): Result<Unit> {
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
                "upgradeLevel" to newItem.upgradeLevel.coerceIn(1L, 999L),
                "atkBonus" to newItem.atkBonus.coerceAtLeast(0L),
                "dpsMultiplierPct" to newItem.dpsMultiplierPct.coerceAtLeast(0L),
                "critBonusPct" to newItem.critBonusPct.coerceAtLeast(0L),
                "goldBonusPct" to newItem.goldBonusPct.coerceAtLeast(0L),
                "equipped" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            val batch = db.batch()
            batch.set(itemRef, itemPayload)
            batch.update(
                userRef,
                mapOf(
                    "gold" to newGold.coerceAtLeast(0L),
                    "gems" to newGems.coerceAtLeast(0L),
                    "itemsForged" to newItemsForged.coerceAtLeast(0L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun equipItem(userId: String, targetItem: EquipmentItem, allItems: List<EquipmentItem>): Result<Unit> {
        val path = "users/$userId/equipment/${targetItem.id}"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "UID non corrispondente" }
            require(targetItem.id.isNotBlank()) { "ID oggetto non valido" }

            val equipCol = db.collection("users").document(uid).collection("equipment")
            val batch = db.batch()
            allItems
                .filter { it.slot == targetItem.slot && it.equipped && it.id != targetItem.id && it.id.isNotBlank() }
                .forEach { oldItem ->
                    batch.update(
                        equipCol.document(oldItem.id),
                        mapOf("equipped" to false, "updatedAt" to FieldValue.serverTimestamp())
                    )
                }
            batch.update(
                equipCol.document(targetItem.id),
                mapOf("equipped" to true, "updatedAt" to FieldValue.serverTimestamp())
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

    suspend fun upgradeEquipment(userId: String, item: EquipmentItem, newGold: Long): Result<Unit> {
        val path = "users/$userId/equipment/${item.id}"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "UID non corrispondente" }
            require(item.id.isNotBlank()) { "ID oggetto non valido" }
            require(item.upgradeLevel < 999L) { "Livello massimo raggiunto" }

            val nextLevel = (item.upgradeLevel + 1L).coerceAtMost(999L)
            val nextAtk = (item.atkBonus * 1.25 + 4).roundToLong()
            val nextDps = (item.dpsMultiplierPct * 1.18 + 2).roundToLong()
            val nextCrit = item.critBonusPct + if (nextLevel % 4L == 0L) 1L else 0L
            val nextGoldPct = item.goldBonusPct + if (item.goldBonusPct > 0L && nextLevel % 2L == 0L) 2L else 0L

            val userRef = db.collection("users").document(uid)
            val itemRef = userRef.collection("equipment").document(item.id)

            val batch = db.batch()
            batch.update(
                itemRef,
                mapOf(
                    "upgradeLevel" to nextLevel,
                    "atkBonus" to nextAtk,
                    "dpsMultiplierPct" to nextDps,
                    "critBonusPct" to nextCrit,
                    "goldBonusPct" to nextGoldPct,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                userRef,
                mapOf(
                    "gold" to newGold.coerceAtLeast(0L),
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
}
