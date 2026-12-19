package com.aistudio.aethelgard.kxrqzp.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aistudio.aethelgard.kxrqzp.data.local.LocalSaveSnapshot
import com.aistudio.aethelgard.kxrqzp.data.local.LocalSaveStore
import com.aistudio.aethelgard.kxrqzp.data.model.BossModifier
import com.aistudio.aethelgard.kxrqzp.data.model.CompanionDef
import com.aistudio.aethelgard.kxrqzp.data.model.ComputedStats
import com.aistudio.aethelgard.kxrqzp.data.model.EquipSlot
import com.aistudio.aethelgard.kxrqzp.data.model.EquipmentItem
import com.aistudio.aethelgard.kxrqzp.data.model.HeroClass
import com.aistudio.aethelgard.kxrqzp.data.model.LeaderboardEntry
import com.aistudio.aethelgard.kxrqzp.data.model.PlayerProfile
import com.aistudio.aethelgard.kxrqzp.data.model.QuestDef
import com.aistudio.aethelgard.kxrqzp.data.model.Rarity
import com.aistudio.aethelgard.kxrqzp.data.model.RpgGameCatalog
import com.aistudio.aethelgard.kxrqzp.data.model.SafeMath
import com.aistudio.aethelgard.kxrqzp.data.model.SyncStatus
import com.aistudio.aethelgard.kxrqzp.data.model.TalentDef
import com.aistudio.aethelgard.kxrqzp.data.model.TutorialStep
import com.aistudio.aethelgard.kxrqzp.data.repository.RpgRepository
import com.aistudio.aethelgard.kxrqzp.ui.feedback.SfxType
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.UUID
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.floor
import kotlin.random.Random

class RpgViewModel(
    private val repository: RpgRepository,
    private val localSaveStore: LocalSaveStore,
    private val currentUserId: String,
    private val defaultDisplayName: String
) : ViewModel() {

    private val _workingProfile = MutableStateFlow<PlayerProfile?>(null)
    private val _equipment = MutableStateFlow<List<EquipmentItem>>(emptyList())
    private val _leaderboard = MutableStateFlow<List<LeaderboardEntry>>(emptyList())
    private val _initError = MutableStateFlow<String?>(null)
    private val _syncStatus = MutableStateFlow(SyncStatus.LOCAL_PENDING)
    val syncStatus: StateFlow<SyncStatus> = _syncStatus.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _combatState = MutableStateFlow(CombatState())
    val combatState: StateFlow<CombatState> = _combatState.asStateFlow()

    private val _offlineReport = MutableStateFlow<OfflineEarningsReport?>(null)
    val offlineReport: StateFlow<OfflineEarningsReport?> = _offlineReport.asStateFlow()

    private val _tutorialCompleted = MutableStateFlow(false)
    private val _tutorialTapCount = MutableStateFlow(0)
    private val _visitedForgeInTutorial = MutableStateFlow(false)
    private val _claimedObjectiveIds = MutableStateFlow<Set<String>>(emptySet())

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 10)
    val toastEvents = _toastEvents.asSharedFlow()

    private val _feedbackEvents = MutableSharedFlow<FeedbackEvent>(extraBufferCapacity = 16)
    val feedbackEvents = _feedbackEvents.asSharedFlow()

    private val damageIdGen = AtomicLong(1L)
    private var hasInitializedProfile = false
    private var hasPendingCloudChanges = false
    private var lastCloudSyncEpochMs = 0L
    private var lastLocalWriteEpochMs = 0L
    private var lastDailyEventDay = 0
    private var dailyEventEndsAtEpochMs = 0L
    private var isAppInForeground = true
    private var backgroundedAtEpochMs = 0L
    private var combatLoopJob: Job? = null

    val uiState: StateFlow<UiState<RpgDashboardData>> = combine(
        _workingProfile,
        _equipment,
        _leaderboard,
        _initError,
        combine(
            _syncStatus,
            _tutorialCompleted,
            _tutorialTapCount,
            _visitedForgeInTutorial,
            _claimedObjectiveIds
        ) { status, tutDone, tutTaps, visitedForge, claimedObj ->
            MetaUiBundle(status, tutDone, tutTaps, visitedForge, claimedObj)
        }
    ) { profile, equip, lb, err, meta ->
        when {
            err != null && profile == null -> UiState.Error(err)
            profile == null -> UiState.Loading
            else -> {
                val stats = RpgGameCatalog.computeStats(profile, equip)
                val tutorialStep = computeTutorialStep(
                    profile = profile,
                    completed = meta.tutorialCompleted,
                    tapCount = meta.tutorialTapCount,
                    visitedForge = meta.visitedForgeInTutorial
                )
                val obj = RpgGameCatalog.currentObjective(profile, meta.claimedObjectiveIds)
                val objProgress = obj.progressExtractor(profile).coerceAtMost(obj.target)
                UiState.Success(
                    RpgDashboardData(
                        profile = profile,
                        stats = stats,
                        equipment = equip,
                        leaderboard = lb,
                        syncStatus = meta.syncStatus,
                        activeTutorialStep = tutorialStep,
                        tutorialTapCount = meta.tutorialTapCount,
                        currentObjective = ObjectiveSnapshot(
                            objective = obj,
                            current = objProgress,
                            isReady = objProgress >= obj.target
                        )
                    )
                )
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = UiState.Loading
    )

    private data class MetaUiBundle(
        val syncStatus: SyncStatus,
        val tutorialCompleted: Boolean,
        val tutorialTapCount: Int,
        val visitedForgeInTutorial: Boolean,
        val claimedObjectiveIds: Set<String>
    )

    init {
        bootstrapPlayer()
    }

    private fun currentCalendarDay(): Int {
        val cal = Calendar.getInstance()
        return cal.get(Calendar.YEAR) * 10_000 + (cal.get(Calendar.MONTH) + 1) * 100 + cal.get(Calendar.DAY_OF_MONTH)
    }

    private fun computeTutorialStep(
        profile: PlayerProfile,
        completed: Boolean,
        tapCount: Int,
        visitedForge: Boolean
    ): TutorialStep? {
        if (completed) return null
        if (profile.maxStage > 5L && profile.itemsForged > 0L) return null
        return when {
            tapCount < 3 -> TutorialStep.TAP_ATTACK
            profile.tapDamageLevel < 2L -> TutorialStep.UPGRADE_HERO
            profile.bossesSlain < 1L -> TutorialStep.DEFEAT_BOSS
            profile.itemsForged < 1L && !visitedForge -> TutorialStep.OPEN_FORGE
            else -> null
        }
    }

    private fun checkAndFinishTutorialIfReady() {
        val profile = _workingProfile.value ?: return
        if (_tutorialCompleted.value) return
        val next = computeTutorialStep(
            profile = profile,
            completed = false,
            tapCount = _tutorialTapCount.value,
            visitedForge = _visitedForgeInTutorial.value
        )
        if (next == null) {
            _tutorialCompleted.value = true
            persistLocalSnapshot(markDirty = false)
        }
    }

    fun skipTutorial() {
        _tutorialCompleted.value = true
        persistLocalSnapshot(markDirty = false)
    }

    fun onForgeTabOpened() {
        if (!_tutorialCompleted.value &&
            _workingProfile.value?.bossesSlain?.let { it >= 1L } == true &&
            !_visitedForgeInTutorial.value
        ) {
            _visitedForgeInTutorial.value = true
            checkAndFinishTutorialIfReady()
            persistLocalSnapshot(markDirty = false)
        }
    }

    private fun bootstrapPlayer() {
        // 1. Load local save FIRST for instant startup and full offline playability
        val localSnap = localSaveStore.load(currentUserId)
        if (localSnap != null) {
            _tutorialCompleted.value = localSnap.tutorialCompleted
            _tutorialTapCount.value = localSnap.tutorialTapCount
            _visitedForgeInTutorial.value = localSnap.visitedForgeInTutorial
            _claimedObjectiveIds.value = localSnap.claimedObjectiveIds
            lastDailyEventDay = localSnap.lastDailyEventDay
            dailyEventEndsAtEpochMs = localSnap.dailyEventEndsAtEpochMs
            lastCloudSyncEpochMs = localSnap.lastCloudSyncEpochMs
            hasPendingCloudChanges = localSnap.pendingCloudSync

            _equipment.value = localSnap.equipment
            val withOffline = applyOfflineEarningsIfEligible(localSnap.profile)
            _workingProfile.value = withOffline
            hasInitializedProfile = true
            _syncStatus.value = if (localSnap.pendingCloudSync) SyncStatus.LOCAL_PENDING else SyncStatus.SYNCED
            spawnEnemyForStage(withOffline.stage, withOffline.prestigeCount, farmingMode = false)
            refreshDailyEventState()
            startCombatLoop()
        }

        // 2. Connect to Firestore in background to merge/sync or initialize new player
        viewModelScope.launch {
            val initResult = repository.ensurePlayerProfile(currentUserId, defaultDisplayName)
            if (initResult.isFailure) {
                if (_workingProfile.value == null) {
                    // Offline on very first launch -> create local starter profile so game works offline!
                    val cleanName = defaultDisplayName.trim().take(30).ifBlank { "Viandante" }
                    val now = System.currentTimeMillis()
                    val offlineStarter = PlayerProfile(
                        userId = currentUserId,
                        heroName = cleanName,
                        heroClass = HeroClass.VANGUARD.name,
                        gold = 40.0,
                        gems = 50L,
                        lastActiveEpochMs = now
                    )
                    val starterSword = EquipmentItem(
                        id = "local_starter_${UUID.randomUUID()}",
                        userId = currentUserId,
                        name = "Spada dell'Iniziato",
                        slot = EquipSlot.WEAPON.name,
                        rarity = Rarity.COMMON.name,
                        upgradeLevel = 1L,
                        atkBonus = 12.0,
                        dpsMultiplierPct = 5.0,
                        critBonusPct = 2L,
                        goldBonusPct = 0L,
                        equipped = true
                    )
                    _equipment.value = listOf(starterSword)
                    _workingProfile.value = offlineStarter
                    hasInitializedProfile = true
                    hasPendingCloudChanges = true
                    _syncStatus.value = SyncStatus.OFFLINE
                    persistLocalSnapshot(markDirty = true)
                    spawnEnemyForStage(1L, 0L, farmingMode = false)
                    refreshDailyEventState()
                    startCombatLoop()
                } else {
                    _syncStatus.value = SyncStatus.OFFLINE
                }
                return@launch
            }

            val remoteProfile = initResult.getOrNull()
            if (remoteProfile != null) {
                val currentLocal = _workingProfile.value
                if (currentLocal == null) {
                    val withOffline = applyOfflineEarningsIfEligible(remoteProfile)
                    _workingProfile.value = withOffline
                    hasInitializedProfile = true
                    _syncStatus.value = SyncStatus.SYNCED
                    persistLocalSnapshot(markDirty = false)
                    spawnEnemyForStage(withOffline.stage, withOffline.prestigeCount, farmingMode = false)
                    refreshDailyEventState()
                    startCombatLoop()
                } else {
                    val (merged, localWon) = LocalSaveStore.resolveConflict(currentLocal, remoteProfile)
                    _workingProfile.value = merged
                    persistLocalSnapshot(markDirty = localWon || hasPendingCloudChanges)
                    if (localWon || hasPendingCloudChanges) {
                        flushProgressToCloud(force = true)
                    } else {
                        _syncStatus.value = SyncStatus.SYNCED
                    }
                }
            }
            observeCloudStreams()
        }
    }

    private fun observeCloudStreams() {
        viewModelScope.launch {
            repository.observePlayerProfile(currentUserId)
                .map<PlayerProfile?, Result<PlayerProfile?>> { Result.success(it) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    Log.w(TAG, "Profile stream error", firestoreError ?: error)
                    emit(Result.failure(firestoreError ?: error))
                }
                .collect { result ->
                    result.onSuccess { remoteProfile ->
                        if (remoteProfile != null && !hasInitializedProfile) {
                            hasInitializedProfile = true
                            val withOffline = applyOfflineEarningsIfEligible(remoteProfile)
                            _workingProfile.value = withOffline
                            spawnEnemyForStage(withOffline.stage, withOffline.prestigeCount, farmingMode = false)
                            refreshDailyEventState()
                            persistLocalSnapshot(markDirty = false)
                            startCombatLoop()
                        }
                    }.onFailure {
                        _syncStatus.value = SyncStatus.OFFLINE
                    }
                }
        }

        viewModelScope.launch {
            repository.observeEquipment(currentUserId)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    Log.w(TAG, "Equipment stream error", firestoreError ?: error)
                }
                .collect { items ->
                    if (items.isNotEmpty() || _equipment.value.isEmpty()) {
                        _equipment.value = items
                        persistLocalSnapshot(markDirty = hasPendingCloudChanges)
                    }
                }
        }

        viewModelScope.launch {
            repository.observeLeaderboard()
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    Log.w(TAG, "Leaderboard stream error", firestoreError ?: error)
                }
                .collect { entries ->
                    _leaderboard.value = entries
                }
        }
    }

    private fun applyOfflineEarningsIfEligible(profile: PlayerProfile): PlayerProfile {
        val now = System.currentTimeMillis()
        val lastActive = profile.lastActiveEpochMs
        if (lastActive <= 0L || now <= lastActive + 60_000L) {
            return profile.copy(lastActiveEpochMs = now)
        }
        val cappedSeconds = ((now - lastActive) / 1000L).coerceIn(0L, 12L * 3600L)
        val stats = RpgGameCatalog.computeStats(profile, _equipment.value)
        val enemy = RpgGameCatalog.enemyForStage(profile.stage, profile.prestigeCount)
        val effectiveDps = stats.partyDps.coerceAtLeast(1.0)
        val secondsPerKill = (enemy.maxHp / effectiveDps).coerceAtLeast(1.2)
        val monstersDefeated = floor(cappedSeconds / secondsPerKill).toLong().coerceIn(1L, 50_000L)
        val goldEarned = SafeMath.sanitize(monstersDefeated * enemy.goldReward * stats.goldMultiplier * 0.65, min = 10.0)

        _offlineReport.value = OfflineEarningsReport(
            elapsedMinutes = (cappedSeconds / 60L).coerceAtLeast(1L),
            goldEarned = goldEarned,
            monstersDefeated = monstersDefeated
        )
        hasPendingCloudChanges = true
        return profile.copy(
            gold = SafeMath.sanitize(profile.gold + goldEarned),
            monstersSlain = profile.monstersSlain + monstersDefeated,
            lastActiveEpochMs = now
        )
    }

    fun dismissOfflineReport() {
        _offlineReport.value = null
        persistLocalSnapshot(markDirty = true)
        flushProgressToCloud(force = true)
    }

    private fun refreshDailyEventState() {
        val now = System.currentTimeMillis()
        val today = currentCalendarDay()
        val remainingSec = ((dailyEventEndsAtEpochMs - now) / 1000L).coerceAtLeast(0L)
        val available = lastDailyEventDay < today && remainingSec <= 0L
        _combatState.update {
            it.copy(
                dailyGoldEventRemainingSec = remainingSec,
                dailyGoldEventAvailableToday = available
            )
        }
    }

    fun activateDailyGoldHour() {
        val now = System.currentTimeMillis()
        val today = currentCalendarDay()
        if (lastDailyEventDay >= today) {
            _toastEvents.tryEmit("Hai già attivato l'Ora d'Oro oggi!")
            return
        }
        lastDailyEventDay = today
        dailyEventEndsAtEpochMs = now + DAILY_GOLD_DURATION_MS
        refreshDailyEventState()
        persistLocalSnapshot(markDirty = false)
        _feedbackEvents.tryEmit(FeedbackEvent(SfxType.ASCENSION, haptic = true, heavyHaptic = true))
        _toastEvents.tryEmit("Ora d'Oro attivata! +100% Oro per 10 minuti!")
    }

    private fun spawnEnemyForStage(stage: Long, prestigeCount: Long, farmingMode: Boolean) {
        val enemy = RpgGameCatalog.enemyForStage(stage, prestigeCount)
        val bossTimer = if (enemy.isBoss) enemy.bossModifier.timerSeconds else 30f
        val shieldSec = if (enemy.isBoss) enemy.bossModifier.shieldDurationSec else 0f
        _combatState.update { current ->
            current.copy(
                enemy = enemy,
                currentHp = enemy.maxHp,
                bossTimerRemainingSec = bossTimer,
                bossTimerMaxSec = bossTimer,
                bossShieldRemainingSec = shieldSec,
                isFarmingMode = farmingMode,
                bossTelegraphActive = false,
                bossTelegraphProgress = 0f,
                bossTelegraphCooldownSec = 5.5f
            )
        }
    }

    fun setAppForeground(inForeground: Boolean) {
        if (isAppInForeground == inForeground) return
        isAppInForeground = inForeground
        if (!inForeground) {
            backgroundedAtEpochMs = System.currentTimeMillis()
            combatLoopJob?.cancel()
            combatLoopJob = null
            persistLocalSnapshot(markDirty = hasPendingCloudChanges)
            flushProgressToCloud(force = true)
        } else {
            val now = System.currentTimeMillis()
            val profile = _workingProfile.value
            if (profile != null && backgroundedAtEpochMs > 0L && now - backgroundedAtEpochMs > 60_000L) {
                val updated = applyOfflineEarningsIfEligible(profile.copy(lastActiveEpochMs = backgroundedAtEpochMs))
                _workingProfile.value = updated
                persistLocalSnapshot(markDirty = true)
            }
            backgroundedAtEpochMs = 0L
            refreshDailyEventState()
            if (hasInitializedProfile) {
                startCombatLoop()
            }
        }
    }

    private fun startCombatLoop() {
        if (!isAppInForeground) return
        combatLoopJob?.cancel()
        combatLoopJob = viewModelScope.launch {
            var tickCounter = 0
            while (isActive && isAppInForeground) {
                delay(100L)
                tickCounter++
                processCombatTick(tickCounter)
                // Save locally every 5 seconds continuously
                if (tickCounter % 50 == 0) {
                    persistLocalSnapshot(markDirty = hasPendingCloudChanges)
                }
                // Sync cloud at most every 2 minutes during active play
                val now = System.currentTimeMillis()
                if (hasPendingCloudChanges && now - lastCloudSyncEpochMs >= CLOUD_SYNC_INTERVAL_MS) {
                    flushProgressToCloud(force = false)
                }
            }
        }
    }

    private fun processCombatTick(tickCounter: Int) {
        val profile = _workingProfile.value ?: return
        val stats = RpgGameCatalog.computeStats(profile, _equipment.value)
        val now = System.currentTimeMillis()
        val combat = _combatState.value

        val updatedDurations = combat.skillRemainingSec.mapValues { (_, v) -> (v - 0.1f).coerceAtLeast(0f) }
        val updatedCooldowns = combat.skillCooldownSec.mapValues { (_, v) -> (v - 0.1f).coerceAtLeast(0f) }

        val dailyRemSec = ((dailyEventEndsAtEpochMs - now) / 1000L).coerceAtLeast(0L)
        val dailyAvailable = lastDailyEventDay < currentCalendarDay() && dailyRemSec <= 0L

        val nextShieldSec = (combat.bossShieldRemainingSec - 0.1f).coerceAtLeast(0f)
        val isShielded = combat.enemy.isBoss && nextShieldSec > 0f

        val furyActive = (updatedDurations[ActiveSkill.CRIMSON_FURY] ?: 0f) > 0f
        val dpsScale = if (furyActive) 2.0 else 1.0
        val bossScale = if (combat.enemy.isBoss) stats.bossDamageMultiplier else 1.0
        val tickDamage = if (isShielded) 0.0 else SafeMath.sanitize(stats.partyDps * 0.1 * dpsScale * bossScale, min = 0.0)

        var newHp = SafeMath.sanitize(combat.currentHp - tickDamage, min = -1.0, max = combat.enemy.maxHp)
        if (combat.enemy.isBoss && combat.enemy.bossModifier == BossModifier.REGENERATING && newHp > 0.0) {
            val regen = combat.enemy.maxHp * combat.enemy.bossModifier.regenFractionPerSec * 0.1
            newHp = (newHp + regen).coerceAtMost(combat.enemy.maxHp)
        }

        var newBossTimer = combat.bossTimerRemainingSec
        var nextTelegraphActive = combat.bossTelegraphActive
        var nextTelegraphProgress = combat.bossTelegraphProgress
        var nextTelegraphCooldown = combat.bossTelegraphCooldownSec

        if (combat.enemy.isBoss) {
            newBossTimer = (newBossTimer - 0.1f).coerceAtLeast(0f)
            if (nextTelegraphActive) {
                nextTelegraphProgress += 0.1f / 2.6f
                if (nextTelegraphProgress >= 1f) {
                    nextTelegraphActive = false
                    nextTelegraphProgress = 0f
                    nextTelegraphCooldown = 6.5f
                }
            } else {
                nextTelegraphCooldown -= 0.1f
                if (nextTelegraphCooldown <= 0f) {
                    nextTelegraphActive = true
                    nextTelegraphProgress = 0f
                }
            }
        }

        val nextComboCount = if (combat.comboCount > 0 && now - combat.lastComboAtMs > 3200L) 0 else combat.comboCount
        val prunedFloating = combat.floatingDamages.filter { now - it.createdAtMs < 850L }

        if (newHp <= 0.0) {
            handleEnemyDefeated(
                profile = profile,
                stats = stats,
                combat = combat.copy(
                    floatingDamages = prunedFloating,
                    skillRemainingSec = updatedDurations,
                    skillCooldownSec = updatedCooldowns,
                    comboCount = nextComboCount,
                    bossShieldRemainingSec = nextShieldSec,
                    dailyGoldEventRemainingSec = dailyRemSec,
                    dailyGoldEventAvailableToday = dailyAvailable
                )
            )
        } else if (combat.enemy.isBoss && newBossTimer <= 0f) {
            val safeFarmStage = (profile.stage - 1L).coerceAtLeast(1L)
            _workingProfile.value = profile.copy(stage = safeFarmStage, lastActiveEpochMs = now)
            hasPendingCloudChanges = true
            persistLocalSnapshot(markDirty = true)
            val farmEnemy = RpgGameCatalog.enemyForStage(safeFarmStage, profile.prestigeCount)
            _combatState.value = combat.copy(
                enemy = farmEnemy,
                currentHp = farmEnemy.maxHp,
                bossTimerRemainingSec = 30f,
                bossTimerMaxSec = 30f,
                bossShieldRemainingSec = 0f,
                isFarmingMode = true,
                bossTelegraphActive = false,
                bossTelegraphProgress = 0f,
                bossTelegraphCooldownSec = 6f,
                comboCount = nextComboCount,
                floatingDamages = prunedFloating,
                skillRemainingSec = updatedDurations,
                skillCooldownSec = updatedCooldowns,
                dailyGoldEventRemainingSec = dailyRemSec,
                dailyGoldEventAvailableToday = dailyAvailable
            )
            _toastEvents.tryEmit("Tempo scaduto! Modalità Farm allo Stage $safeFarmStage")
        } else {
            _combatState.value = combat.copy(
                currentHp = newHp,
                bossTimerRemainingSec = newBossTimer,
                bossShieldRemainingSec = nextShieldSec,
                bossTelegraphActive = nextTelegraphActive,
                bossTelegraphProgress = nextTelegraphProgress,
                bossTelegraphCooldownSec = nextTelegraphCooldown,
                comboCount = nextComboCount,
                floatingDamages = prunedFloating,
                skillRemainingSec = updatedDurations,
                skillCooldownSec = updatedCooldowns,
                dailyGoldEventRemainingSec = dailyRemSec,
                dailyGoldEventAvailableToday = dailyAvailable
            )
        }
    }

    private fun handleEnemyDefeated(
        profile: PlayerProfile,
        stats: ComputedStats,
        combat: CombatState
    ) {
        val now = System.currentTimeMillis()
        val goldRainActive = (combat.skillRemainingSec[ActiveSkill.GOLD_RAIN] ?: 0f) > 0f
        val dailyGoldActive = combat.dailyGoldEventRemainingSec > 0L
        val skillGoldScale = (if (goldRainActive) 2.5 else 1.0) * (if (dailyGoldActive) 2.0 else 1.0)
        val goldDrop = SafeMath.sanitize(combat.enemy.goldReward * stats.goldMultiplier * skillGoldScale, min = 1.0)

        val gemDrop = if (combat.enemy.isBoss) 8L + combat.enemy.bossModifier.bonusGems else 0L
        val nextStage = if (combat.isFarmingMode) profile.stage else profile.stage + 1L
        val nextMaxStage = maxOf(profile.maxStage, nextStage)
        val nextBosses = if (combat.enemy.isBoss) profile.bossesSlain + 1L else profile.bossesSlain

        val updatedProfile = profile.copy(
            stage = nextStage,
            maxStage = nextMaxStage,
            gold = SafeMath.sanitize(profile.gold + goldDrop),
            gems = profile.gems + gemDrop,
            monstersSlain = profile.monstersSlain + 1L,
            bossesSlain = nextBosses,
            lastActiveEpochMs = now
        )
        _workingProfile.value = updatedProfile
        hasPendingCloudChanges = true
        checkAndFinishTutorialIfReady()

        val nextEnemy = RpgGameCatalog.enemyForStage(nextStage, updatedProfile.prestigeCount)
        val nextTimer = if (nextEnemy.isBoss) nextEnemy.bossModifier.timerSeconds else 30f
        val nextShield = if (nextEnemy.isBoss) nextEnemy.bossModifier.shieldDurationSec else 0f

        _combatState.value = combat.copy(
            enemy = nextEnemy,
            currentHp = nextEnemy.maxHp,
            bossTimerRemainingSec = nextTimer,
            bossTimerMaxSec = nextTimer,
            bossShieldRemainingSec = nextShield,
            isFarmingMode = combat.isFarmingMode,
            enemySlainToken = combat.enemySlainToken + 1L,
            heavyHitToken = if (combat.enemy.isBoss) combat.heavyHitToken + 1L else combat.heavyHitToken,
            bossTelegraphActive = false,
            bossTelegraphProgress = 0f,
            bossTelegraphCooldownSec = 5.5f
        )

        if (combat.enemy.isBoss) {
            _feedbackEvents.tryEmit(FeedbackEvent(SfxType.BOSS_DEFEATED, haptic = true, heavyHaptic = true, hitStop = true))
            val formattedGold = RpgGameCatalog.formatCompactNumber(goldDrop)
            _toastEvents.tryEmit("Boss Sconfitto! +$formattedGold Oro • +$gemDrop Gemme")
            persistLocalSnapshot(markDirty = true)
            flushProgressToCloud(force = true)
        } else {
            _feedbackEvents.tryEmit(FeedbackEvent(SfxType.ENEMY_DEATH))
            // Notify biome transition every 25 stages
            if (!combat.isFarmingMode && (nextStage - 1L) % 25L == 0L && nextStage > 1L) {
                _toastEvents.tryEmit("Nuovo Bioma: ${nextEnemy.biome.name}!")
            }
            if (now - lastLocalWriteEpochMs > 2_000L) {
                persistLocalSnapshot(markDirty = true)
            }
        }
    }

    fun onTapAttack() {
        executeActiveStrike(isSwipe = false, angleDeg = Random.nextFloat() * 70f - 35f)
    }

    fun onSwipeSlash(angleDeg: Float) {
        executeActiveStrike(isSwipe = true, angleDeg = angleDeg)
    }

    private fun executeActiveStrike(isSwipe: Boolean, angleDeg: Float) {
        val profile = _workingProfile.value ?: return
        val stats = RpgGameCatalog.computeStats(profile, _equipment.value)
        val combat = _combatState.value
        val now = System.currentTimeMillis()

        // Increment tutorial tap progress
        if (!_tutorialCompleted.value && _tutorialTapCount.value < 3) {
            _tutorialTapCount.value = _tutorialTapCount.value + 1
            checkAndFinishTutorialIfReady()
        }

        val isShielded = combat.enemy.isBoss && combat.bossShieldRemainingSec > 0f
        if (isShielded) {
            val popup = FloatingDamage(
                id = damageIdGen.getAndIncrement(),
                amount = 0.0,
                isCrit = false,
                offsetXFraction = 0.45f,
                offsetYFraction = 0.25f,
                createdAtMs = now,
                customLabel = "SCUDO (${String.format(java.util.Locale.US, "%.1f", combat.bossShieldRemainingSec)}s)"
            )
            _combatState.value = combat.copy(
                hitPulseToken = combat.hitPulseToken + 1L,
                lastSlashAngleDeg = angleDeg,
                floatingDamages = combat.floatingDamages.takeLast(6) + popup
            )
            _feedbackEvents.tryEmit(FeedbackEvent(SfxType.NORMAL_HIT))
            return
        }

        val furyActive = (combat.skillRemainingSec[ActiveSkill.CRIMSON_FURY] ?: 0f) > 0f
        val effectiveCrit = (stats.critChancePct + if (furyActive) 35.0 else 0.0).coerceAtMost(95.0)
        val isCounter = isSwipe && combat.enemy.isBoss && combat.bossTelegraphActive
        val isCrit = isCounter || (Random.nextDouble(0.0, 100.0) < effectiveCrit)
        val bossScale = if (combat.enemy.isBoss) stats.bossDamageMultiplier else 1.0
        val swipeScale = when {
            isCounter -> 3.5
            isSwipe -> 1.65
            else -> 1.0
        }
        val nextCombo = (combat.comboCount + if (isSwipe) 2 else 1).coerceAtMost(30)
        val comboMult = 1.0 + (nextCombo.coerceAtMost(24) * 0.05)

        val damage = SafeMath.sanitize(
            stats.tapDamage * bossScale * swipeScale * comboMult * (if (isCrit) stats.critMultiplier else 1.0),
            min = 1.0
        )

        val popup = FloatingDamage(
            id = damageIdGen.getAndIncrement(),
            amount = damage,
            isCrit = isCrit,
            offsetXFraction = Random.nextFloat() * 0.4f + 0.3f,
            offsetYFraction = Random.nextFloat() * 0.3f + 0.2f,
            createdAtMs = now,
            customLabel = if (isCounter) "CONTRATTACCO! -${RpgGameCatalog.formatCompactNumber(damage)}" else null
        )

        val newHp = combat.currentHp - damage
        val updatedProfile = profile.copy(totalTaps = profile.totalTaps + 1L, lastActiveEpochMs = now)
        _workingProfile.value = updatedProfile
        hasPendingCloudChanges = true

        _feedbackEvents.tryEmit(
            FeedbackEvent(
                sfx = if (isCrit) SfxType.CRIT_HIT else SfxType.NORMAL_HIT,
                haptic = isCrit,
                heavyHaptic = isCounter,
                hitStop = isCounter || (isCrit && newHp <= 0.0)
            )
        )

        val updatedCombat = combat.copy(
            hitPulseToken = combat.hitPulseToken + 1L,
            heavyHitToken = if (isCrit || isCounter) combat.heavyHitToken + 1L else combat.heavyHitToken,
            lastSlashAngleDeg = angleDeg,
            comboCount = nextCombo,
            lastComboAtMs = now,
            bossTelegraphActive = if (isCounter) false else combat.bossTelegraphActive,
            bossTelegraphProgress = if (isCounter) 0f else combat.bossTelegraphProgress,
            bossTelegraphCooldownSec = if (isCounter) 7.0f else combat.bossTelegraphCooldownSec,
            floatingDamages = combat.floatingDamages.takeLast(6) + popup
        )

        if (newHp <= 0.0) {
            handleEnemyDefeated(updatedProfile, stats, updatedCombat)
        } else {
            _combatState.value = updatedCombat.copy(currentHp = newHp)
        }
    }

    fun triggerSkill(skill: ActiveSkill) {
        val combat = _combatState.value
        val cooldown = combat.skillCooldownSec[skill] ?: 0f
        if (cooldown > 0f) return

        val profile = _workingProfile.value ?: return
        val stats = RpgGameCatalog.computeStats(profile, _equipment.value)

        val nextCooldowns = combat.skillCooldownSec.toMutableMap().apply {
            this[skill] = skill.cooldownSec.toFloat()
        }
        val nextDurations = combat.skillRemainingSec.toMutableMap().apply {
            if (skill.durationSec > 0) this[skill] = skill.durationSec.toFloat()
        }

        if (skill == ActiveSkill.SOLAR_SLASH) {
            val isShielded = combat.enemy.isBoss && combat.bossShieldRemainingSec > 0f
            val burstDamage = if (isShielded) 0.0 else SafeMath.sanitize(
                stats.tapDamage * 15.0 * if (combat.enemy.isBoss) stats.bossDamageMultiplier else 1.0,
                min = 15.0
            )
            val popup = FloatingDamage(
                id = damageIdGen.getAndIncrement(),
                amount = burstDamage,
                isCrit = true,
                offsetXFraction = 0.5f,
                offsetYFraction = 0.25f,
                createdAtMs = System.currentTimeMillis(),
                customLabel = if (isShielded) "SCUDO!" else null
            )
            val newHp = combat.currentHp - burstDamage
            _feedbackEvents.tryEmit(FeedbackEvent(SfxType.CRIT_HIT, haptic = true, heavyHaptic = true, hitStop = true))
            val updatedCombat = combat.copy(
                currentHp = newHp,
                hitPulseToken = combat.hitPulseToken + 1L,
                heavyHitToken = combat.heavyHitToken + 1L,
                floatingDamages = combat.floatingDamages.takeLast(6) + popup,
                skillCooldownSec = nextCooldowns,
                skillRemainingSec = nextDurations
            )
            if (newHp <= 0.0) {
                handleEnemyDefeated(profile, stats, updatedCombat)
            } else {
                _combatState.value = updatedCombat
            }
        } else {
            _feedbackEvents.tryEmit(FeedbackEvent(SfxType.UPGRADE, haptic = true))
            _combatState.value = combat.copy(
                skillCooldownSec = nextCooldowns,
                skillRemainingSec = nextDurations
            )
        }
    }

    fun challengeNextStageBoss() {
        val profile = _workingProfile.value ?: return
        val nextStage = profile.stage + 1L
        _workingProfile.value = profile.copy(stage = nextStage, lastActiveEpochMs = System.currentTimeMillis())
        hasPendingCloudChanges = true
        persistLocalSnapshot(markDirty = true)
        spawnEnemyForStage(nextStage, profile.prestigeCount, farmingMode = false)
    }

    fun claimCurrentObjective() {
        val profile = _workingProfile.value ?: return
        val obj = RpgGameCatalog.currentObjective(profile, _claimedObjectiveIds.value)
        if (obj.progressExtractor(profile) < obj.target) return
        _claimedObjectiveIds.value = _claimedObjectiveIds.value + obj.id
        _workingProfile.value = profile.copy(
            gold = SafeMath.sanitize(profile.gold + obj.goldReward),
            gems = profile.gems + obj.gemReward,
            lastActiveEpochMs = System.currentTimeMillis()
        )
        hasPendingCloudChanges = true
        _feedbackEvents.tryEmit(FeedbackEvent(SfxType.UPGRADE, haptic = true))
        val rewardParts = buildList {
            if (obj.goldReward > 0.0) add("+${RpgGameCatalog.formatCompactNumber(obj.goldReward)} Oro")
            if (obj.gemReward > 0L) add("+${obj.gemReward} Gemme")
        }.joinToString(" • ")
        _toastEvents.tryEmit("Obiettivo completato! $rewardParts")
        persistLocalSnapshot(markDirty = true)
    }

    fun upgradeTapMastery() {
        val profile = _workingProfile.value ?: return
        val cost = RpgGameCatalog.tapUpgradeCost(profile.tapDamageLevel)
        if (profile.gold < cost) return
        _workingProfile.value = profile.copy(
            gold = SafeMath.sanitize(profile.gold - cost),
            tapDamageLevel = profile.tapDamageLevel + 1L,
            level = profile.level + 1L,
            lastActiveEpochMs = System.currentTimeMillis()
        )
        hasPendingCloudChanges = true
        checkAndFinishTutorialIfReady()
        _feedbackEvents.tryEmit(FeedbackEvent(SfxType.UPGRADE))
        persistLocalSnapshot(markDirty = true)
    }

    fun upgradeCritMastery() {
        val profile = _workingProfile.value ?: return
        val cost = RpgGameCatalog.critUpgradeCost(profile.critChanceLevel)
        if (profile.gold < cost || profile.critChanceLevel >= 40L) return
        _workingProfile.value = profile.copy(
            gold = SafeMath.sanitize(profile.gold - cost),
            critChanceLevel = profile.critChanceLevel + 1L,
            lastActiveEpochMs = System.currentTimeMillis()
        )
        hasPendingCloudChanges = true
        _feedbackEvents.tryEmit(FeedbackEvent(SfxType.UPGRADE))
        persistLocalSnapshot(markDirty = true)
    }

    fun upgradeGoldMastery() {
        val profile = _workingProfile.value ?: return
        val cost = RpgGameCatalog.goldUpgradeCost(profile.goldBonusLevel)
        if (profile.gold < cost) return
        _workingProfile.value = profile.copy(
            gold = SafeMath.sanitize(profile.gold - cost),
            goldBonusLevel = profile.goldBonusLevel + 1L,
            lastActiveEpochMs = System.currentTimeMillis()
        )
        hasPendingCloudChanges = true
        _feedbackEvents.tryEmit(FeedbackEvent(SfxType.UPGRADE))
        persistLocalSnapshot(markDirty = true)
    }

    fun upgradeCompanion(companion: CompanionDef, levelsToAdd: Int) {
        val profile = _workingProfile.value ?: return
        val currentLv = profile.companions[companion.id] ?: 0L
        val cost = RpgGameCatalog.companionMultiUpgradeCost(companion, currentLv, levelsToAdd)
        if (profile.gold < cost) return

        val isUnlock = currentLv == 0L
        val updatedCompanions = profile.companions.toMutableMap().apply {
            this[companion.id] = currentLv + levelsToAdd
        }
        _workingProfile.value = profile.copy(
            gold = SafeMath.sanitize(profile.gold - cost),
            companions = updatedCompanions,
            lastActiveEpochMs = System.currentTimeMillis()
        )
        hasPendingCloudChanges = true
        _feedbackEvents.tryEmit(FeedbackEvent(if (isUnlock) SfxType.BOSS_DEFEATED else SfxType.UPGRADE, haptic = isUnlock))
        persistLocalSnapshot(markDirty = true)
        if (isUnlock) {
            flushProgressToCloud(force = true)
        }
    }

    fun forgeEquipment(mythic: Boolean) {
        val profile = _workingProfile.value ?: return
        val goldCost = if (mythic) 0.0 else RpgGameCatalog.forgeGoldCost(profile.maxStage)
        val gemCost = if (mythic) 30L else 0L

        if (profile.gold < goldCost || profile.gems < gemCost) {
            _toastEvents.tryEmit("Risorse insufficienti per forgiare!")
            return
        }

        val rolled = RpgGameCatalog.rollEquipment(currentUserId, profile.maxStage, mythic)
        val nextGold = SafeMath.sanitize(profile.gold - goldCost)
        val nextGems = profile.gems - gemCost
        val nextForged = profile.itemsForged + 1L

        _workingProfile.value = profile.copy(
            gold = nextGold,
            gems = nextGems,
            itemsForged = nextForged,
            lastActiveEpochMs = System.currentTimeMillis()
        )
        checkAndFinishTutorialIfReady()
        _feedbackEvents.tryEmit(FeedbackEvent(SfxType.FORGE, haptic = true))
        hasPendingCloudChanges = true

        // Optimistically add locally so offline forging works seamlessly
        val localTemp = rolled.copy(id = "local_${UUID.randomUUID()}")
        _equipment.value = (listOf(localTemp) + _equipment.value)
        persistLocalSnapshot(markDirty = true)

        viewModelScope.launch {
            val result = repository.forgeEquipment(currentUserId, rolled, nextGold, nextGems, nextForged)
            result.onSuccess { remoteId ->
                _equipment.value = _equipment.value.map {
                    if (it.id == localTemp.id) it.copy(id = remoteId) else it
                }
                persistLocalSnapshot(markDirty = false)
                _toastEvents.tryEmit("Forgiato: ${rolled.name} (${Rarity.fromRaw(rolled.rarity).displayName})!")
            }.onFailure {
                _syncStatus.value = SyncStatus.OFFLINE
                _toastEvents.tryEmit("Forgiato in locale: ${rolled.name} (sync in attesa di rete)")
            }
        }
    }

    fun equipItem(item: EquipmentItem) {
        _equipment.value = _equipment.value.map {
            when {
                it.id == item.id -> it.copy(equipped = true)
                it.slot == item.slot && it.equipped -> it.copy(equipped = false)
                else -> it
            }
        }
        hasPendingCloudChanges = true
        _feedbackEvents.tryEmit(FeedbackEvent(SfxType.UPGRADE))
        persistLocalSnapshot(markDirty = true)

        if (!item.id.startsWith("local_")) {
            viewModelScope.launch {
                val result = repository.equipItem(currentUserId, item, _equipment.value)
                result.onSuccess {
                    flushProgressToCloud(force = true)
                }.onFailure {
                    _syncStatus.value = SyncStatus.OFFLINE
                }
            }
        }
    }

    fun upgradeEquipment(item: EquipmentItem) {
        val profile = _workingProfile.value ?: return
        val cost = RpgGameCatalog.equipmentUpgradeCost(item)
        if (profile.gold < cost) {
            _toastEvents.tryEmit("Oro insufficiente per potenziare")
            return
        }
        val nextGold = SafeMath.sanitize(profile.gold - cost)
        val nextLevel = (item.upgradeLevel + 1L).coerceAtMost(999L)
        val upgradedLocal = item.copy(
            upgradeLevel = nextLevel,
            atkBonus = SafeMath.sanitize(item.atkBonus * 1.25 + 4.0, min = 1.0),
            dpsMultiplierPct = SafeMath.sanitize(item.dpsMultiplierPct * 1.18 + 2.0, min = 1.0),
            critBonusPct = item.critBonusPct + if (nextLevel % 4L == 0L) 1L else 0L,
            goldBonusPct = item.goldBonusPct + if (item.goldBonusPct > 0L && nextLevel % 2L == 0L) 2L else 0L
        )
        _workingProfile.value = profile.copy(gold = nextGold, lastActiveEpochMs = System.currentTimeMillis())
        _equipment.value = _equipment.value.map { if (it.id == item.id) upgradedLocal else it }
        hasPendingCloudChanges = true
        _feedbackEvents.tryEmit(FeedbackEvent(SfxType.FORGE))
        persistLocalSnapshot(markDirty = true)

        if (!item.id.startsWith("local_")) {
            viewModelScope.launch {
                val result = repository.upgradeEquipment(currentUserId, item, nextGold)
                result.onSuccess {
                    _toastEvents.tryEmit("${item.name} potenziata al Lv.$nextLevel!")
                }.onFailure {
                    _syncStatus.value = SyncStatus.OFFLINE
                }
            }
        } else {
            _toastEvents.tryEmit("${item.name} potenziata al Lv.$nextLevel!")
        }
    }

    fun salvageEquipment(item: EquipmentItem) {
        if (item.equipped) return
        val profile = _workingProfile.value ?: return
        val gemsEarned = Rarity.fromRaw(item.rarity).gemSalvage
        val nextGems = profile.gems + gemsEarned
        _workingProfile.value = profile.copy(gems = nextGems, lastActiveEpochMs = System.currentTimeMillis())
        _equipment.value = _equipment.value.filterNot { it.id == item.id }
        hasPendingCloudChanges = true
        persistLocalSnapshot(markDirty = true)

        if (!item.id.startsWith("local_")) {
            viewModelScope.launch {
                val result = repository.salvageEquipment(currentUserId, item, nextGems)
                result.onSuccess {
                    _toastEvents.tryEmit("Riciclato: +$gemsEarned Gemme Astrali")
                }.onFailure {
                    _syncStatus.value = SyncStatus.OFFLINE
                }
            }
        } else {
            _toastEvents.tryEmit("Riciclato: +$gemsEarned Gemme Astrali")
        }
    }

    fun claimQuest(quest: QuestDef) {
        val profile = _workingProfile.value ?: return
        if (quest.id in profile.claimedQuestIds) return
        if (quest.progressExtractor(profile) < quest.target) return
        if (profile.claimedQuestIds.size >= 50) return

        _workingProfile.value = profile.copy(
            gems = profile.gems + quest.gemReward,
            claimedQuestIds = profile.claimedQuestIds + quest.id,
            lastActiveEpochMs = System.currentTimeMillis()
        )
        hasPendingCloudChanges = true
        _feedbackEvents.tryEmit(FeedbackEvent(SfxType.UPGRADE, haptic = true))
        _toastEvents.tryEmit("Missione completata! +${quest.gemReward} Gemme")
        persistLocalSnapshot(markDirty = true)
        flushProgressToCloud(force = true)
    }

    fun upgradeTalent(talent: TalentDef) {
        val profile = _workingProfile.value ?: return
        val currentLv = profile.talents[talent.id] ?: 0L
        if (currentLv >= talent.maxLevel) return
        val cost = RpgGameCatalog.talentCost(talent, currentLv)
        if (profile.astralShards < cost) return

        val nextTalents = profile.talents.toMutableMap().apply {
            this[talent.id] = currentLv + 1L
        }
        _workingProfile.value = profile.copy(
            astralShards = SafeMath.sanitize(profile.astralShards - cost),
            talents = nextTalents,
            lastActiveEpochMs = System.currentTimeMillis()
        )
        hasPendingCloudChanges = true
        _feedbackEvents.tryEmit(FeedbackEvent(SfxType.UPGRADE, haptic = true))
        persistLocalSnapshot(markDirty = true)
        flushProgressToCloud(force = true)
    }

    fun performPrestige() {
        val profile = _workingProfile.value ?: return
        val stats = RpgGameCatalog.computeStats(profile, _equipment.value)
        if (stats.prestigeShardsEarned <= 0.0) return

        val updatedProfile = profile.copy(
            stage = 1L,
            gold = 50.0,
            tapDamageLevel = 1L,
            critChanceLevel = 0L,
            goldBonusLevel = 0L,
            companions = mapOf("kaelen" to 1L),
            astralShards = SafeMath.sanitize(profile.astralShards + stats.prestigeShardsEarned),
            prestigeCount = profile.prestigeCount + 1L,
            lastActiveEpochMs = System.currentTimeMillis()
        )
        _workingProfile.value = updatedProfile
        hasPendingCloudChanges = true
        spawnEnemyForStage(1L, updatedProfile.prestigeCount, farmingMode = false)
        _feedbackEvents.tryEmit(FeedbackEvent(SfxType.ASCENSION, haptic = true, heavyHaptic = true, hitStop = true))
        _toastEvents.tryEmit("Rinascita Astrale! +${RpgGameCatalog.formatCompactNumber(stats.prestigeShardsEarned)} Frammenti Astrali")
        persistLocalSnapshot(markDirty = true)
        flushProgressToCloud(force = true)
    }

    fun updateHeroIdentity(newName: String, newClass: HeroClass) {
        val profile = _workingProfile.value ?: return
        val cleanName = newName.trim().take(30).ifBlank { profile.heroName }
        _workingProfile.value = profile.copy(
            heroName = cleanName,
            heroClass = newClass.name,
            lastActiveEpochMs = System.currentTimeMillis()
        )
        hasPendingCloudChanges = true
        persistLocalSnapshot(markDirty = true)
        flushProgressToCloud(force = true)
        _toastEvents.tryEmit("Identità eroica aggiornata!")
    }

    private fun persistLocalSnapshot(markDirty: Boolean) {
        val profile = _workingProfile.value ?: return
        val now = System.currentTimeMillis()
        lastLocalWriteEpochMs = now
        val snap = LocalSaveSnapshot(
            profile = profile.copy(lastActiveEpochMs = now),
            equipment = _equipment.value,
            tutorialCompleted = _tutorialCompleted.value,
            tutorialTapCount = _tutorialTapCount.value,
            visitedForgeInTutorial = _visitedForgeInTutorial.value,
            claimedObjectiveIds = _claimedObjectiveIds.value,
            lastDailyEventDay = lastDailyEventDay,
            dailyEventEndsAtEpochMs = dailyEventEndsAtEpochMs,
            pendingCloudSync = markDirty,
            lastCloudSyncEpochMs = lastCloudSyncEpochMs,
            localSavedAtEpochMs = now
        )
        localSaveStore.save(snap)
        if (markDirty && _syncStatus.value == SyncStatus.SYNCED) {
            _syncStatus.value = SyncStatus.LOCAL_PENDING
        }
    }

    fun flushProgressToCloud(force: Boolean = false) {
        val profile = _workingProfile.value ?: return
        val now = System.currentTimeMillis()
        if (!force && (!hasPendingCloudChanges || now - lastCloudSyncEpochMs < CLOUD_SYNC_INTERVAL_MS)) {
            return
        }
        val stats = RpgGameCatalog.computeStats(profile, _equipment.value)
        viewModelScope.launch {
            _isSaving.value = true
            _syncStatus.value = SyncStatus.SYNCING
            val result = repository.saveProgressSnapshot(profile, stats.totalPower)
            _isSaving.value = false
            result.onSuccess {
                hasPendingCloudChanges = false
                lastCloudSyncEpochMs = System.currentTimeMillis()
                _syncStatus.value = SyncStatus.SYNCED
                persistLocalSnapshot(markDirty = false)
            }.onFailure {
                _syncStatus.value = SyncStatus.OFFLINE
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        combatLoopJob?.cancel()
        persistLocalSnapshot(markDirty = hasPendingCloudChanges)
    }

    private companion object {
        const val TAG = "RpgViewModel"
        const val CLOUD_SYNC_INTERVAL_MS = 120_000L // Max once every 2 minutes
        const val DAILY_GOLD_DURATION_MS = 10L * 60L * 1000L // 10 minutes
    }
}
