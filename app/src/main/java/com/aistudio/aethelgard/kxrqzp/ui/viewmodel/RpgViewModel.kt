package com.aistudio.aethelgard.kxrqzp.ui.viewmodel

import android.content.Context
import android.util.Log
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aistudio.aethelgard.kxrqzp.R
import com.aistudio.aethelgard.kxrqzp.data.local.BuyQuantity
import com.aistudio.aethelgard.kxrqzp.data.local.GameSettingsStore
import com.aistudio.aethelgard.kxrqzp.data.local.LocalSaveSnapshot
import com.aistudio.aethelgard.kxrqzp.data.local.LocalSaveStore
import com.aistudio.aethelgard.kxrqzp.data.model.AchievementCatalog
import com.aistudio.aethelgard.kxrqzp.data.model.AchievementDef
import com.aistudio.aethelgard.kxrqzp.data.model.BlessingCatalog
import com.aistudio.aethelgard.kxrqzp.data.model.BossModifier
import com.aistudio.aethelgard.kxrqzp.data.model.BossPhase
import com.aistudio.aethelgard.kxrqzp.data.model.CompanionDef
import com.aistudio.aethelgard.kxrqzp.data.model.CompanionRow
import com.aistudio.aethelgard.kxrqzp.data.model.ComputedStats
import com.aistudio.aethelgard.kxrqzp.data.model.EndlessTowerCatalog
import com.aistudio.aethelgard.kxrqzp.data.model.EnemyBehavior
import com.aistudio.aethelgard.kxrqzp.data.model.LoginCalendarCatalog
import com.aistudio.aethelgard.kxrqzp.data.model.LoreCatalog
import com.aistudio.aethelgard.kxrqzp.data.model.EquipSlot
import com.aistudio.aethelgard.kxrqzp.data.model.EquipmentItem
import com.aistudio.aethelgard.kxrqzp.data.model.GeneratedMission
import com.aistudio.aethelgard.kxrqzp.data.model.HeroClass
import com.aistudio.aethelgard.kxrqzp.data.model.LeaderboardEntry
import com.aistudio.aethelgard.kxrqzp.data.model.MasteryCatalog
import com.aistudio.aethelgard.kxrqzp.data.model.MissionEngine
import com.aistudio.aethelgard.kxrqzp.data.model.MissionMetric
import com.aistudio.aethelgard.kxrqzp.data.model.MissionPeriod
import com.aistudio.aethelgard.kxrqzp.data.model.PlayerProfile
import com.aistudio.aethelgard.kxrqzp.data.model.PvpMatchmaker
import com.aistudio.aethelgard.kxrqzp.data.model.PvpOpponent
import com.aistudio.aethelgard.kxrqzp.data.model.PvpRules
import com.aistudio.aethelgard.kxrqzp.data.model.PvpState
import com.aistudio.aethelgard.kxrqzp.data.model.QuestDef
import com.aistudio.aethelgard.kxrqzp.data.model.Rarity
import com.aistudio.aethelgard.kxrqzp.data.model.RpgGameCatalog
import com.aistudio.aethelgard.kxrqzp.data.model.SafeMath
import com.aistudio.aethelgard.kxrqzp.data.model.SkillLoadoutRules
import com.aistudio.aethelgard.kxrqzp.data.model.StreakMilestone
import com.aistudio.aethelgard.kxrqzp.data.model.SyncStatus
import com.aistudio.aethelgard.kxrqzp.data.model.TalentDef
import com.aistudio.aethelgard.kxrqzp.data.model.TutorialStep
import com.aistudio.aethelgard.kxrqzp.data.model.WeeklyEventEngine
import com.aistudio.aethelgard.kxrqzp.data.model.WeeklyEventType
import com.aistudio.aethelgard.kxrqzp.data.repository.RpgRepository
import com.aistudio.aethelgard.kxrqzp.telemetry.GameTelemetry
import com.aistudio.aethelgard.kxrqzp.ui.feedback.SfxType
import com.aistudio.aethelgard.kxrqzp.ui.i18n.AppLanguage
import com.aistudio.aethelgard.kxrqzp.ui.i18n.LocaleHelper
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
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.UUID
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.abs
import kotlin.math.floor
import kotlin.random.Random

class RpgViewModel(
    private val repository: RpgRepository?,
    private val localSaveStore: LocalSaveStore,
    private val currentUserId: String,
    private val defaultDisplayName: String,
    private val telemetry: GameTelemetry? = null,
    private val appContext: Context? = null,
    private val settingsStore: GameSettingsStore? = null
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

    private val _pvpBattleState = MutableStateFlow(PvpBattleState())
    val pvpBattleState: StateFlow<PvpBattleState> = _pvpBattleState.asStateFlow()

    private val _pvpRefreshSeed = MutableStateFlow(1L)
    private val _clockEpochMs = MutableStateFlow(System.currentTimeMillis())

    private val _offlineReport = MutableStateFlow<OfflineEarningsReport?>(null)
    val offlineReport: StateFlow<OfflineEarningsReport?> = _offlineReport.asStateFlow()

    private val _equipmentMigrationReport = MutableStateFlow<EquipmentMigrationReport?>(null)
    val equipmentMigrationReport: StateFlow<EquipmentMigrationReport?> = _equipmentMigrationReport.asStateFlow()

    private val _stageRescaleReport = MutableStateFlow<StageRescaleReport?>(null)
    val stageRescaleReport: StateFlow<StageRescaleReport?> = _stageRescaleReport.asStateFlow()

    private val isGuest: Boolean = currentUserId == LocalSaveStore.GUEST_USER_ID

    private val _tutorialCompleted = MutableStateFlow(false)
    private val _tutorialTapCount = MutableStateFlow(0)
    private val _visitedForgeInTutorial = MutableStateFlow(false)
    private val _claimedObjectiveIds = MutableStateFlow<Set<String>>(emptySet())
    private val _guestPlaySeconds = MutableStateFlow(0L)
    private val _guestLinkPromptDismissed = MutableStateFlow(false)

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
    private var localEconomyVersion = RpgGameCatalog.CURRENT_ECONOMY_VERSION
    private var isAppInForeground = true
    private var backgroundedAtEpochMs = 0L
    private var combatLoopJob: Job? = null
    private val normalizingEquipmentIds = mutableSetOf<String>()
    private val migratedEquipmentIds = mutableSetOf<String>()

    private val languageFlow = settingsStore?.settings?.map { it.language } ?: flowOf(AppLanguage.AUTO)

    val uiState: StateFlow<UiState<RpgDashboardData>> = combine(
        _workingProfile,
        _equipment,
        _leaderboard,
        combine(_initError, _pvpRefreshSeed, _clockEpochMs, languageFlow) { err, seed, clock, lang ->
            EnvBundle(err, seed, clock, lang)
        },
        combine(
            _syncStatus,
            _tutorialCompleted,
            _tutorialTapCount,
            _visitedForgeInTutorial,
            _claimedObjectiveIds
        ) { status, tutDone, tutTaps, visitedForge, claimedObj ->
            MetaUiBundle(status, tutDone, tutTaps, visitedForge, claimedObj)
        }.combine(combine(_guestPlaySeconds, _guestLinkPromptDismissed) { secs, dismissed -> secs to dismissed }) { bundle, guestPair ->
            bundle.copy(
                guestPlaySeconds = guestPair.first,
                guestLinkPromptDismissed = guestPair.second
            )
        }
    ) { profile, equip, lb, env, meta ->
        val err = env.initError
        val pvpSeed = env.pvpRefreshSeed
        val clockNow = env.clockEpochMs
        val useEn = LocaleHelper.resolveLocale(env.language).language.equals("en", ignoreCase = true)
        when {
            err != null && profile == null -> UiState.Error(err)
            profile == null -> UiState.Loading
            else -> {
                val activeWeeklyEvent = WeeklyEventEngine.activeEventForEpoch(clockNow)
                val stats = RpgGameCatalog.computeStats(profile, equip, activeWeeklyEvent.type)
                val tutorialStep = computeTutorialStep(
                    profile = profile,
                    completed = meta.tutorialCompleted,
                    tapCount = meta.tutorialTapCount,
                    visitedForge = meta.visitedForgeInTutorial
                )
                val obj = RpgGameCatalog.currentObjective(profile, meta.claimedObjectiveIds)
                val objProgress = obj.progressExtractor(profile).coerceAtMost(obj.target)

                val syncedMissions = MissionEngine.syncPeriods(profile.missionState, profile, clockNow)
                val missionGoldMult = MasteryCatalog.missionGoldMultiplier(profile.talents)
                val missionGemMult = MasteryCatalog.missionGemMultiplier(profile.talents)
                val dailyList = MissionEngine.generatePeriodMissions(
                    MissionPeriod.DAILY,
                    syncedMissions.dailyKey,
                    syncedMissions.dailyAnchorStage,
                    syncedMissions.dailyAnchorPrestige,
                    rewardGoldMult = missionGoldMult,
                    rewardGemMult = missionGemMult
                )
                val weeklyList = MissionEngine.generatePeriodMissions(
                    MissionPeriod.WEEKLY,
                    syncedMissions.weeklyKey,
                    syncedMissions.weeklyAnchorStage,
                    syncedMissions.weeklyAnchorPrestige,
                    rewardGoldMult = missionGoldMult,
                    rewardGemMult = missionGemMult
                )
                val syncedPvp = PvpRules.syncState(profile.pvpState, clockNow)
                val seasonReady = PvpRules.hasSeasonReward(syncedPvp)
                val readyCount = dailyList.count { MissionEngine.isMissionReady(syncedMissions, it) } +
                    weeklyList.count { MissionEngine.isMissionReady(syncedMissions, it) } +
                    (if (MissionEngine.isDailyAllClearReady(syncedMissions, dailyList)) 1 else 0) +
                    (if (MissionEngine.readyStreakMilestone(syncedMissions) != null) 1 else 0) +
                    (if (seasonReady) 1 else 0)
                val readyAchCount = AchievementCatalog.claimableCount(profile)

                val (chargesAvail, nextChargeMs) = PvpRules.computeAvailableCharges(syncedPvp, clockNow)
                val opponents = PvpMatchmaker.buildOpponents(
                    selfUserId = currentUserId,
                    playerPower = stats.totalPower,
                    playerMaxStage = profile.maxStage,
                    playerPrestige = profile.prestigeCount,
                    playerArenaPoints = syncedPvp.arenaPoints,
                    leaderboard = lb,
                    refreshSeed = pvpSeed,
                    useEnglish = useEn
                )

                UiState.Success(
                    RpgDashboardData(
                        profile = profile.copy(missionState = syncedMissions, pvpState = syncedPvp),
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
                        ),
                        dailyMissions = dailyList,
                        weeklyMissions = weeklyList,
                        dailyResetInMs = MissionEngine.millisUntilNextDailyReset(clockNow),
                        weeklyResetInMs = MissionEngine.millisUntilNextWeeklyReset(clockNow),
                        claimableMissionCount = readyCount,
                        claimableAchievementCount = readyAchCount,
                        activeWeeklyEvent = activeWeeklyEvent,
                        pvpOpponents = opponents,
                        pvpChargesAvailable = chargesAvail,
                        pvpNextChargeInMs = nextChargeMs,
                        pvpSeasonRewardReady = seasonReady,
                        isGuest = isGuest,
                        shouldPromptGoogleLink = isGuest &&
                            meta.guestPlaySeconds >= GUEST_LINK_PROMPT_SECONDS &&
                            !meta.guestLinkPromptDismissed
                    )
                )
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = UiState.Loading
    )

    private data class EnvBundle(
        val initError: String?,
        val pvpRefreshSeed: Long,
        val clockEpochMs: Long,
        val language: AppLanguage
    )

    private data class MetaUiBundle(
        val syncStatus: SyncStatus,
        val tutorialCompleted: Boolean,
        val tutorialTapCount: Int,
        val visitedForgeInTutorial: Boolean,
        val claimedObjectiveIds: Set<String>,
        val guestPlaySeconds: Long = 0L,
        val guestLinkPromptDismissed: Boolean = false
    )

    init {
        bootstrapPlayer()
    }

    private fun currentWeeklyEventType(nowEpochMs: Long = System.currentTimeMillis()): WeeklyEventType {
        return WeeklyEventEngine.activeEventForEpoch(nowEpochMs).type
    }

    private fun isEnglishUi(): Boolean {
        val lang = settingsStore?.settings?.value?.language ?: AppLanguage.AUTO
        return LocaleHelper.resolveLocale(lang).language.equals("en", ignoreCase = true)
    }

    private fun localizedResContext(): Context? {
        val ctx = appContext ?: return null
        val lang = settingsStore?.settings?.value?.language ?: AppLanguage.AUTO
        return LocaleHelper.localizedContext(ctx, lang)
    }

    private fun vmString(@StringRes resId: Int, vararg args: Any, fallback: String): String {
        val ctx = localizedResContext() ?: return fallback
        return runCatching {
            if (args.isEmpty()) ctx.getString(resId) else ctx.getString(resId, *args)
        }.getOrDefault(fallback)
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
        if (profile.maxStage > 8L && profile.itemsForged > 0L && (profile.pvpState.wins + profile.pvpState.losses) > 0L) return null
        return when {
            tapCount < 3 -> TutorialStep.TAP_ATTACK
            profile.tapDamageLevel < 2L -> TutorialStep.UPGRADE_HERO
            profile.bossesSlain < 1L -> TutorialStep.DEFEAT_BOSS
            profile.itemsForged < 1L && !visitedForge -> TutorialStep.OPEN_FORGE
            profile.missionState.streakDays < 1 && profile.missionState.claimedKeys.isEmpty() -> TutorialStep.CLAIM_DAILY_MISSION
            (profile.pvpState.wins + profile.pvpState.losses) < 1L -> TutorialStep.TRY_PVP_DUEL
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
            telemetry?.logTutorialFinished(skipped = false)
            persistLocalSnapshot(markDirty = false)
        }
    }

    fun skipTutorial() {
        _tutorialCompleted.value = true
        telemetry?.logTutorialFinished(skipped = true)
        persistLocalSnapshot(markDirty = false)
    }

    fun dismissGuestLinkPrompt() {
        _guestLinkPromptDismissed.value = true
        persistLocalSnapshot(markDirty = false)
    }

    fun prepareSnapshotForLinking(): LocalSaveSnapshot? {
        persistLocalSnapshot(markDirty = hasPendingCloudChanges)
        return localSaveStore.load(currentUserId)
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
        var pendingLocalMigratedItems: List<EquipmentItem> = emptyList()
        if (localSnap != null) {
            _tutorialCompleted.value = localSnap.tutorialCompleted
            _tutorialTapCount.value = localSnap.tutorialTapCount
            _visitedForgeInTutorial.value = localSnap.visitedForgeInTutorial
            _claimedObjectiveIds.value = localSnap.claimedObjectiveIds
            _guestPlaySeconds.value = localSnap.guestPlaySeconds
            _guestLinkPromptDismissed.value = localSnap.guestLinkPromptDismissed
            lastDailyEventDay = localSnap.lastDailyEventDay
            dailyEventEndsAtEpochMs = localSnap.dailyEventEndsAtEpochMs
            lastCloudSyncEpochMs = localSnap.lastCloudSyncEpochMs
            hasPendingCloudChanges = localSnap.pendingCloudSync
            localEconomyVersion = localSnap.economyVersion

            applyAndNormalizeEquipment(localSnap.equipment, syncDuplicatesToCloud = false, persistLocal = false)
            val (migratedLocal, didMigrateTalents) = MasteryCatalog.migrateLegacyTalents(
                localSnap.profile,
                _equipment.value,
                currentWeeklyEventType()
            )
            val forceEquipEcon = localEconomyVersion < RpgGameCatalog.CURRENT_ECONOMY_VERSION
            val powerBeforeEquipMig = RpgGameCatalog.computeStats(
                migratedLocal,
                _equipment.value,
                currentWeeklyEventType()
            ).totalPower
            val equipMig = RpgGameCatalog.migrateEquipmentEconomy(
                _equipment.value,
                migratedLocal.maxStage,
                forceLegacyCheck = forceEquipEcon
            )
            localEconomyVersion = RpgGameCatalog.CURRENT_ECONOMY_VERSION
            val equipmentAfterMig = if (equipMig.itemsAdjusted > 0) {
                _equipment.value = equipMig.migratedItems
                pendingLocalMigratedItems = equipMig.changedItems
                migratedEquipmentIds.addAll(equipMig.changedItems.map { it.id }.filter { it.isNotBlank() })
                equipMig.migratedItems
            } else {
                _equipment.value
            }
            val baseCompensated = if (equipMig.itemsAdjusted > 0) {
                migratedLocal.copy(
                    gems = migratedLocal.gems + equipMig.gemsGranted,
                    astralShards = SafeMath.sanitize(migratedLocal.astralShards + equipMig.shardsGranted)
                )
            } else {
                migratedLocal
            }
            val floorShards = if (forceEquipEcon) {
                RpgGameCatalog.computeV3PowerFloorShardCompensation(
                    baseCompensated,
                    equipmentAfterMig,
                    currentWeeklyEventType()
                )
            } else {
                0.0
            }
            val totalShardsGranted = SafeMath.sanitize(equipMig.shardsGranted + floorShards)
            val profileAfterEquipMig = if (equipMig.itemsAdjusted > 0 || floorShards > 0.0) {
                val compensated = baseCompensated.copy(
                    astralShards = SafeMath.sanitize(baseCompensated.astralShards + floorShards)
                )
                val powerAfterEquipMig = RpgGameCatalog.computeStats(
                    compensated,
                    equipmentAfterMig,
                    currentWeeklyEventType()
                ).totalPower
                _equipmentMigrationReport.value = EquipmentMigrationReport(
                    itemsAdjusted = equipMig.itemsAdjusted,
                    maxOldLevel = equipMig.maxOldLevel,
                    maxNewLevel = equipMig.maxNewLevel,
                    gemsGranted = equipMig.gemsGranted,
                    shardsGranted = totalShardsGranted,
                    powerBefore = powerBeforeEquipMig,
                    powerAfter = powerAfterEquipMig
                )
                compensated
            } else {
                baseCompensated
            }

            val stageRescale = RpgGameCatalog.checkAndRescaleBlockedProfile(
                profile = profileAfterEquipMig,
                equipment = equipmentAfterMig,
                weeklyEvent = currentWeeklyEventType()
            )
            val profileAfterRescale = if (stageRescale.wasRescaled) {
                val statsBefore = RpgGameCatalog.computeStats(profileAfterEquipMig, equipmentAfterMig, currentWeeklyEventType())
                val statsAfter = RpgGameCatalog.computeStats(stageRescale.updatedProfile, equipmentAfterMig, currentWeeklyEventType())
                _stageRescaleReport.value = StageRescaleReport(
                    stageBefore = stageRescale.stageBefore,
                    stageAfter = stageRescale.stageAfter,
                    killTimeBeforeSec = stageRescale.killTimeBeforeSec,
                    killTimeAfterSec = stageRescale.killTimeAfterSec,
                    gemsGranted = stageRescale.gemsGranted,
                    shardsGranted = stageRescale.shardsGranted,
                    powerBefore = statsBefore.totalPower,
                    powerAfter = statsAfter.totalPower
                )
                stageRescale.updatedProfile
            } else {
                profileAfterEquipMig
            }

            val withOffline = applyOfflineEarningsIfEligible(profileAfterRescale)
            _workingProfile.value = withOffline
            hasInitializedProfile = true
            if (didMigrateTalents || forceEquipEcon || equipMig.itemsAdjusted > 0 || stageRescale.wasRescaled) {
                hasPendingCloudChanges = true
                persistLocalSnapshot(markDirty = true)
            }
            _syncStatus.value = when {
                isGuest -> SyncStatus.GUEST
                hasPendingCloudChanges -> SyncStatus.LOCAL_PENDING
                else -> SyncStatus.SYNCED
            }
            spawnEnemyForStage(withOffline.stage, withOffline.prestigeCount, farmingMode = false)
            refreshDailyEventState()
            startCombatLoop()
        }

        if (isGuest || repository == null) {
            if (_workingProfile.value == null) {
                createStarterProfileLocally(
                    syncStatus = if (isGuest) SyncStatus.GUEST else SyncStatus.OFFLINE,
                    markDirty = !isGuest
                )
            } else if (repository == null && !isGuest) {
                _syncStatus.value = SyncStatus.OFFLINE
            }
            return
        }

        // 2. Connect to Firestore in background to merge/sync or initialize new player
        viewModelScope.launch {
            val initResult = repository.ensurePlayerProfile(currentUserId, defaultDisplayName)
            if (initResult.isFailure) {
                if (_workingProfile.value == null) {
                    // Offline on very first launch -> create local starter profile so game works offline!
                    createStarterProfileLocally(syncStatus = SyncStatus.OFFLINE, markDirty = true)
                } else {
                    _syncStatus.value = SyncStatus.OFFLINE
                }
                return@launch
            }

            val remoteProfile = initResult.getOrNull()
            if (remoteProfile != null) {
                val (migratedRemote, didMigrateRemote) = MasteryCatalog.migrateLegacyTalents(
                    remoteProfile,
                    _equipment.value,
                    currentWeeklyEventType()
                )
                val currentLocal = _workingProfile.value
                if (currentLocal == null) {
                    val remoteRescale = RpgGameCatalog.checkAndRescaleBlockedProfile(
                        profile = migratedRemote,
                        equipment = _equipment.value,
                        weeklyEvent = currentWeeklyEventType()
                    )
                    val safeRemote = if (remoteRescale.wasRescaled) {
                        val statsBefore = RpgGameCatalog.computeStats(migratedRemote, _equipment.value, currentWeeklyEventType())
                        val statsAfter = RpgGameCatalog.computeStats(remoteRescale.updatedProfile, _equipment.value, currentWeeklyEventType())
                        _stageRescaleReport.value = StageRescaleReport(
                            stageBefore = remoteRescale.stageBefore,
                            stageAfter = remoteRescale.stageAfter,
                            killTimeBeforeSec = remoteRescale.killTimeBeforeSec,
                            killTimeAfterSec = remoteRescale.killTimeAfterSec,
                            gemsGranted = remoteRescale.gemsGranted,
                            shardsGranted = remoteRescale.shardsGranted,
                            powerBefore = statsBefore.totalPower,
                            powerAfter = statsAfter.totalPower
                        )
                        remoteRescale.updatedProfile
                    } else {
                        migratedRemote
                    }
                    val withOffline = applyOfflineEarningsIfEligible(safeRemote)
                    _workingProfile.value = withOffline
                    hasInitializedProfile = true
                    _syncStatus.value = if (didMigrateRemote || remoteRescale.wasRescaled) SyncStatus.LOCAL_PENDING else SyncStatus.SYNCED
                    persistLocalSnapshot(markDirty = didMigrateRemote || remoteRescale.wasRescaled)
                    if (didMigrateRemote || remoteRescale.wasRescaled) flushProgressToCloud(force = true)
                    spawnEnemyForStage(withOffline.stage, withOffline.prestigeCount, farmingMode = false)
                    refreshDailyEventState()
                    startCombatLoop()
                } else {
                    val (merged, localWon) = LocalSaveStore.resolveConflict(currentLocal, migratedRemote)
                    val safeMerged = if (pendingLocalMigratedItems.isNotEmpty() && !localWon) {
                        merged.copy(
                            gems = maxOf(merged.gems, currentLocal.gems),
                            astralShards = maxOf(merged.astralShards, currentLocal.astralShards)
                        )
                    } else {
                        merged
                    }
                    val resolvedRescale = RpgGameCatalog.checkAndRescaleBlockedProfile(
                        profile = safeMerged,
                        equipment = _equipment.value,
                        weeklyEvent = currentWeeklyEventType()
                    )
                    val finalMerged = if (resolvedRescale.wasRescaled) {
                        val statsBefore = RpgGameCatalog.computeStats(safeMerged, _equipment.value, currentWeeklyEventType())
                        val statsAfter = RpgGameCatalog.computeStats(resolvedRescale.updatedProfile, _equipment.value, currentWeeklyEventType())
                        _stageRescaleReport.value = StageRescaleReport(
                            stageBefore = resolvedRescale.stageBefore,
                            stageAfter = resolvedRescale.stageAfter,
                            killTimeBeforeSec = resolvedRescale.killTimeBeforeSec,
                            killTimeAfterSec = resolvedRescale.killTimeAfterSec,
                            gemsGranted = resolvedRescale.gemsGranted,
                            shardsGranted = resolvedRescale.shardsGranted,
                            powerBefore = statsBefore.totalPower,
                            powerAfter = statsAfter.totalPower
                        )
                        resolvedRescale.updatedProfile
                    } else {
                        safeMerged
                    }
                    _workingProfile.value = finalMerged
                    if (resolvedRescale.wasRescaled) {
                        spawnEnemyForStage(finalMerged.stage, finalMerged.prestigeCount, farmingMode = false)
                    }
                    if (pendingLocalMigratedItems.isNotEmpty()) {
                        repository.syncMigratedEquipment(
                            userId = currentUserId,
                            changedItems = pendingLocalMigratedItems,
                            newGems = finalMerged.gems,
                            newAstralShards = finalMerged.astralShards
                        )
                    }
                    val shouldSaveAndSync = localWon || didMigrateRemote || pendingLocalMigratedItems.isNotEmpty() || hasPendingCloudChanges || resolvedRescale.wasRescaled
                    persistLocalSnapshot(markDirty = shouldSaveAndSync)
                    if (shouldSaveAndSync) {
                        flushProgressToCloud(force = true)
                    } else {
                        _syncStatus.value = SyncStatus.SYNCED
                    }
                }
            }
            observeCloudStreams()
        }
    }

    private fun createStarterProfileLocally(syncStatus: SyncStatus, markDirty: Boolean) {
        val defaultHero = vmString(R.string.default_hero_name, fallback = "Viandante")
        val cleanName = defaultDisplayName.trim().take(30).ifBlank { defaultHero }
        val now = System.currentTimeMillis()
        val starter = PlayerProfile(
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
            name = vmString(R.string.default_starter_sword, fallback = "Spada dell'Iniziato"),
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
        _workingProfile.value = starter
        hasInitializedProfile = true
        hasPendingCloudChanges = markDirty
        _syncStatus.value = syncStatus
        persistLocalSnapshot(markDirty = markDirty)
        spawnEnemyForStage(1L, 0L, farmingMode = false)
        refreshDailyEventState()
        startCombatLoop()
    }

    private fun observeCloudStreams() {
        val repo = repository ?: return
        viewModelScope.launch {
            repo.observePlayerProfile(currentUserId)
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
            repo.observeEquipment(currentUserId)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    Log.w(TAG, "Equipment stream error", firestoreError ?: error)
                }
                .collect { items ->
                    if (items.isNotEmpty() || _equipment.value.isEmpty()) {
                        applyAndNormalizeEquipment(items, syncDuplicatesToCloud = true, persistLocal = true)
                    }
                }
        }

        viewModelScope.launch {
            repo.observeLeaderboard()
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
        val stats = RpgGameCatalog.computeStats(profile, _equipment.value, currentWeeklyEventType(now))
        val enemy = RpgGameCatalog.enemyForStage(profile.stage, profile.prestigeCount)
        val effectiveDps = stats.partyDps.coerceAtLeast(1.0)
        val secondsPerKill = (enemy.maxHp / effectiveDps).coerceAtLeast(1.2)
        val monstersDefeated = floor(cappedSeconds / secondsPerKill).toLong().coerceIn(1L, 50_000L)
        val goldEarned = SafeMath.sanitize(monstersDefeated * enemy.goldReward * stats.goldMultiplier * 0.65, min = 10.0)

        _offlineReport.value = OfflineEarningsReport(
            elapsedMinutes = (cappedSeconds / 60L).coerceAtLeast(1L),
            goldEarned = goldEarned,
            monstersDefeated = monstersDefeated,
            stage = profile.stage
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

    fun dismissEquipmentMigrationReport() {
        _equipmentMigrationReport.value = null
    }

    fun dismissStageRescaleReport() {
        _stageRescaleReport.value = null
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

    private fun withMissionUpdate(
        profile: PlayerProfile,
        metric: MissionMetric,
        delta: Double = 1.0,
        absoluteValue: Double? = null
    ): PlayerProfile {
        val now = System.currentTimeMillis()
        val synced = MissionEngine.syncPeriods(profile.missionState, profile, now)
        val updated = MissionEngine.recordProgress(synced, metric, delta = delta, absoluteValue = absoluteValue)
        return profile.copy(missionState = updated)
    }

    fun activateDailyGoldHour() {
        val now = System.currentTimeMillis()
        val today = currentCalendarDay()
        if (lastDailyEventDay >= today) {
            _toastEvents.tryEmit(vmString(R.string.toast_gold_hour_already, fallback = "Hai già attivato l'Ora d'Oro oggi!"))
            return
        }
        lastDailyEventDay = today
        dailyEventEndsAtEpochMs = now + DAILY_GOLD_DURATION_MS
        _workingProfile.value?.let { p ->
            _workingProfile.value = withMissionUpdate(p, MissionMetric.ACTIVATE_GOLD_HOUR, delta = 1.0)
            hasPendingCloudChanges = true
        }
        refreshDailyEventState()
        persistLocalSnapshot(markDirty = hasPendingCloudChanges)
        _feedbackEvents.tryEmit(FeedbackEvent(SfxType.ASCENSION, haptic = true, heavyHaptic = true))
        _toastEvents.tryEmit(vmString(R.string.toast_gold_hour_activated, fallback = "Ora d'Oro attivata! +100% Oro per 10 minuti!"))
    }

    private fun spawnEnemyForStage(stage: Long, prestigeCount: Long, farmingMode: Boolean) {
        val profile = _workingProfile.value
        val extraTimer = if (profile != null) {
            RpgGameCatalog.computeStats(profile, _equipment.value, currentWeeklyEventType()).extraBossTimerSec
        } else 0f
        val enemy = RpgGameCatalog.enemyForStage(stage, prestigeCount)
        val behavior = EnemyBehavior.forEncounter(stage, enemy.isBoss, enemy.bossModifier)
        val bossTimer = if (enemy.isBoss) enemy.bossModifier.timerSeconds + extraTimer else 30f
        val shieldSec = when {
            enemy.isBoss -> enemy.bossModifier.shieldDurationSec
            behavior == EnemyBehavior.SHIELDED -> behavior.normalShieldDurationSec
            else -> 0f
        }
        val shieldCd = when {
            enemy.isBoss && enemy.bossModifier == BossModifier.SHIELDED -> 11f
            !enemy.isBoss && behavior == EnemyBehavior.SHIELDED -> 14f
            else -> 0f
        }
        _combatState.update { current ->
            current.copy(
                enemy = enemy,
                currentHp = enemy.maxHp,
                bossTimerRemainingSec = bossTimer,
                bossTimerMaxSec = bossTimer,
                bossShieldRemainingSec = shieldSec,
                bossShieldCooldownSec = shieldCd,
                isFarmingMode = farmingMode,
                lastBossDefeatStage = null,
                bossTelegraphActive = false,
                bossTelegraphProgress = 0f,
                bossTelegraphCooldownSec = if (behavior == EnemyBehavior.SWIFT) 4.4f else 5.5f,
                enemyBehavior = behavior,
                bossPhase = BossPhase.PHASE_1,
                phaseBanner = null,
                phaseBannerUntilMs = 0L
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
                if (_pvpBattleState.value.isActive) {
                    processPvpCombatTick()
                } else {
                    processCombatTick(tickCounter)
                }
                // Update countdowns (daily/weekly reset & PvP charge timer) once per second
                if (tickCounter % 10 == 0) {
                    _clockEpochMs.value = System.currentTimeMillis()
                    if (isGuest) {
                        _guestPlaySeconds.value = _guestPlaySeconds.value + 1L
                    }
                }
                // Save locally every 5 seconds continuously
                if (tickCounter % 50 == 0) {
                    persistLocalSnapshot(markDirty = hasPendingCloudChanges)
                }
                // Sync cloud at most every 2 minutes during active play
                val now = System.currentTimeMillis()
                if (!isGuest && hasPendingCloudChanges && now - lastCloudSyncEpochMs >= CLOUD_SYNC_INTERVAL_MS) {
                    flushProgressToCloud(force = false)
                }
            }
        }
    }

    private fun processCombatTick(tickCounter: Int) {
        val profile = _workingProfile.value ?: return
        val now = System.currentTimeMillis()
        val stats = RpgGameCatalog.computeStats(profile, _equipment.value, currentWeeklyEventType(now))
        val combat = _combatState.value

        val updatedDurations = combat.skillRemainingSec.mapValues { (_, v) -> (v - 0.1f).coerceAtLeast(0f) }
        val updatedCooldowns = combat.skillCooldownSec.mapValues { (_, v) -> (v - 0.1f).coerceAtLeast(0f) }

        val dailyRemSec = ((dailyEventEndsAtEpochMs - now) / 1000L).coerceAtLeast(0L)
        val dailyAvailable = lastDailyEventDay < currentCalendarDay() && dailyRemSec <= 0L

        val aegisActive = (updatedDurations[ActiveSkill.AEGIS_WARD] ?: 0f) > 0f
        val rallyActive = (updatedDurations[ActiveSkill.RALLY_HYMN] ?: 0f) > 0f
        val chronoActive = (updatedDurations[ActiveSkill.CHRONO_FROST] ?: 0f) > 0f
        val behavior = combat.enemyBehavior

        val shieldTick = if (chronoActive) 0.05f else 0.1f
        var nextShieldSec = (combat.bossShieldRemainingSec - 0.1f).coerceAtLeast(0f)
        var nextShieldCooldown = combat.bossShieldCooldownSec
        var nextFloating = combat.floatingDamages.filter { now - it.createdAtMs < 850L }
        if (combat.enemy.isBoss && combat.enemy.bossModifier == BossModifier.SHIELDED && nextShieldSec <= 0f) {
            nextShieldCooldown -= shieldTick
            if (nextShieldCooldown <= 0f) {
                nextShieldSec = if (chronoActive) 1.5f else 2.5f
                nextShieldCooldown = 11.0f
                nextFloating = nextFloating.takeLast(6) + FloatingDamage(
                    id = damageIdGen.getAndIncrement(),
                    amount = 0.0,
                    isCrit = false,
                    offsetXFraction = 0.45f,
                    offsetYFraction = 0.25f,
                    createdAtMs = now,
                    customLabel = vmString(R.string.boss_shield_recharged_callout, fallback = "SCUDO RIGENERATO!")
                )
            }
        } else if (!combat.enemy.isBoss && behavior == EnemyBehavior.SHIELDED && nextShieldSec <= 0f) {
            nextShieldCooldown -= shieldTick
            if (nextShieldCooldown <= 0f) {
                nextShieldSec = behavior.normalShieldDurationSec
                nextShieldCooldown = 14.0f
            }
        }
        val isShielded = nextShieldSec > 0f

        val furyActive = (updatedDurations[ActiveSkill.CRIMSON_FURY] ?: 0f) > 0f
        val dpsScale = (if (furyActive) 2.0 else 1.0) * (if (rallyActive) 1.65 else 1.0)
        val bossScale = if (combat.enemy.isBoss) {
            stats.bossDamageMultiplier * stats.companionBossDamageMultiplier
        } else {
            1.0
        }
        val rawArmor = when {
            combat.enemy.isBoss -> (combat.enemy.bossModifier.armorDamageReductionFraction + combat.bossPhase.extraArmorFraction).coerceAtMost(0.60)
            behavior == EnemyBehavior.ARMORED -> behavior.armorReductionFraction
            else -> 0.0
        }
        val effectiveArmor = if (aegisActive) rawArmor * 0.5 else rawArmor
        val armorMult = (1.0 - effectiveArmor).coerceIn(0.25, 1.0)
        val hpFracBefore = (combat.currentHp / combat.enemy.maxHp.coerceAtLeast(1.0)).coerceIn(0.0, 1.0)
        val executeScale = if (hpFracBefore < 0.35) 1.0 + stats.executeDamageBonusFraction else 1.0
        val tickDamage = if (isShielded) 0.0 else SafeMath.sanitize(stats.partyDps * 0.1 * dpsScale * bossScale * armorMult * executeScale, min = 0.0)

        var newHp = SafeMath.sanitize(combat.currentHp - tickDamage, min = -1.0, max = combat.enemy.maxHp)
        if (newHp > 0.0) {
            val baseRegen = when {
                combat.enemy.isBoss && combat.enemy.bossModifier == BossModifier.REGENERATING -> combat.enemy.bossModifier.regenFractionPerSec
                !combat.enemy.isBoss && behavior == EnemyBehavior.REGENERATING -> behavior.regenFractionPerSec
                else -> 0.0
            }
            if (baseRegen > 0.0) {
                val regenScale = (if (aegisActive) 0.5 else 1.0) * (if (chronoActive) 0.5 else 1.0)
                val regen = combat.enemy.maxHp * baseRegen * 0.1 * regenScale
                newHp = (newHp + regen).coerceAtMost(combat.enemy.maxHp)
            }
        }

        val newHpFrac = (newHp / combat.enemy.maxHp.coerceAtLeast(1.0)).coerceIn(0.0, 1.0)
        val nextPhase = if (combat.enemy.isBoss) BossPhase.forHpFraction(newHpFrac) else BossPhase.PHASE_1
        var nextPhaseBanner = combat.phaseBanner
        var nextPhaseBannerUntil = combat.phaseBannerUntilMs
        if (combat.enemy.isBoss && nextPhase.index > combat.bossPhase.index && newHp > 0.0) {
            nextPhaseBanner = nextPhase
            nextPhaseBannerUntil = now + 2600L
            _feedbackEvents.tryEmit(FeedbackEvent(SfxType.BOSS_DEFEATED, haptic = true, heavyHaptic = nextPhase == BossPhase.PHASE_3))
        } else if (now >= nextPhaseBannerUntil) {
            nextPhaseBanner = null
        }

        var newBossTimer = combat.bossTimerRemainingSec
        var nextTelegraphActive = combat.bossTelegraphActive
        var nextTelegraphProgress = combat.bossTelegraphProgress
        var nextTelegraphCooldown = combat.bossTelegraphCooldownSec

        if (combat.enemy.isBoss) {
            val timerDrain = if (chronoActive) 0.05f else 0.1f
            newBossTimer = (newBossTimer - timerDrain).coerceAtLeast(0f)
            if (nextTelegraphActive) {
                nextTelegraphProgress += (if (chronoActive) 0.06f else 0.1f) / 2.6f
                if (nextTelegraphProgress >= 1f) {
                    nextTelegraphActive = false
                    nextTelegraphProgress = 0f
                    val baseCd = if (behavior == EnemyBehavior.SWIFT) 5.2f else 6.5f
                    nextTelegraphCooldown = baseCd * nextPhase.telegraphCooldownScale
                    if (combat.enemy.bossModifier == BossModifier.FRENZIED && newHp > 0.0) {
                        if (aegisActive) {
                            nextFloating = nextFloating.takeLast(6) + FloatingDamage(
                                id = damageIdGen.getAndIncrement(),
                                amount = 0.0,
                                isCrit = false,
                                offsetXFraction = 0.45f,
                                offsetYFraction = 0.25f,
                                createdAtMs = now,
                                customLabel = vmString(R.string.skill_aegis_block_callout, fallback = "BLOCCATO!")
                            )
                        } else {
                            val frenzyHeal = combat.enemy.maxHp * 0.06
                            newHp = (newHp + frenzyHeal).coerceAtMost(combat.enemy.maxHp)
                            nextFloating = nextFloating.takeLast(6) + FloatingDamage(
                                id = damageIdGen.getAndIncrement(),
                                amount = 0.0,
                                isCrit = false,
                                offsetXFraction = 0.45f,
                                offsetYFraction = 0.25f,
                                createdAtMs = now,
                                customLabel = vmString(R.string.boss_frenzy_heal_callout, fallback = "FRENESIA! +6% HP")
                            )
                        }
                    }
                }
            } else {
                nextTelegraphCooldown -= (if (chronoActive) 0.06f else 0.1f)
                if (nextTelegraphCooldown <= 0f) {
                    nextTelegraphActive = true
                    nextTelegraphProgress = 0f
                }
            }
        }

        val nextComboCount = if (combat.comboCount > 0 && now - combat.lastComboAtMs > 3200L) 0 else combat.comboCount

        if (newHp <= 0.0) {
            handleEnemyDefeated(
                profile = profile,
                stats = stats,
                combat = combat.copy(
                    floatingDamages = nextFloating,
                    skillRemainingSec = updatedDurations,
                    skillCooldownSec = updatedCooldowns,
                    comboCount = nextComboCount,
                    bossShieldRemainingSec = nextShieldSec,
                    bossShieldCooldownSec = nextShieldCooldown,
                    bossPhase = nextPhase,
                    phaseBanner = nextPhaseBanner,
                    phaseBannerUntilMs = nextPhaseBannerUntil,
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
            val farmBehavior = EnemyBehavior.forEncounter(safeFarmStage, isBoss = false, bossModifier = BossModifier.NONE)
            _combatState.value = combat.copy(
                enemy = farmEnemy,
                currentHp = farmEnemy.maxHp,
                bossTimerRemainingSec = 30f,
                bossTimerMaxSec = 30f,
                bossShieldRemainingSec = 0f,
                bossShieldCooldownSec = 0f,
                isFarmingMode = true,
                lastBossDefeatStage = profile.stage,
                bossTelegraphActive = false,
                bossTelegraphProgress = 0f,
                bossTelegraphCooldownSec = 6f,
                enemyBehavior = farmBehavior,
                bossPhase = BossPhase.PHASE_1,
                phaseBanner = null,
                phaseBannerUntilMs = 0L,
                comboCount = nextComboCount,
                floatingDamages = nextFloating,
                skillRemainingSec = updatedDurations,
                skillCooldownSec = updatedCooldowns,
                dailyGoldEventRemainingSec = dailyRemSec,
                dailyGoldEventAvailableToday = dailyAvailable
            )
            _toastEvents.tryEmit(
                vmString(R.string.toast_boss_timeout_farm, safeFarmStage, fallback = "Tempo scaduto! Modalità Farm allo Stage $safeFarmStage")
            )
        } else {
            _combatState.value = combat.copy(
                currentHp = newHp,
                bossTimerRemainingSec = newBossTimer,
                bossShieldRemainingSec = nextShieldSec,
                bossShieldCooldownSec = nextShieldCooldown,
                bossTelegraphActive = nextTelegraphActive,
                bossTelegraphProgress = nextTelegraphProgress,
                bossTelegraphCooldownSec = nextTelegraphCooldown,
                bossPhase = nextPhase,
                phaseBanner = nextPhaseBanner,
                phaseBannerUntilMs = nextPhaseBannerUntil,
                comboCount = nextComboCount,
                floatingDamages = nextFloating,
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
        val bossGoldMult = if (combat.enemy.isBoss) 1.0 + stats.bossGoldBonusFraction else 1.0
        val behaviorGoldMult = combat.enemyBehavior.goldMultiplier
        val goldDrop = SafeMath.sanitize(combat.enemy.goldReward * stats.goldMultiplier * skillGoldScale * bossGoldMult * behaviorGoldMult, min = 1.0)

        val gemDrop = if (combat.enemy.isBoss) 8L + combat.enemy.bossModifier.bonusGems else 0L
        val nextStage = if (combat.isFarmingMode) profile.stage else profile.stage + 1L
        val nextMaxStage = maxOf(profile.maxStage, nextStage)
        val nextBosses = if (combat.enemy.isBoss) profile.bossesSlain + 1L else profile.bossesSlain

        var mState = MissionEngine.syncPeriods(profile.missionState, profile, now)
        mState = MissionEngine.recordProgress(mState, MissionMetric.SLAY_ENEMIES, delta = 1.0)
        mState = MissionEngine.recordProgress(mState, MissionMetric.EARN_GOLD, delta = goldDrop)
        mState = MissionEngine.recordProgress(mState, MissionMetric.REACH_STAGE, absoluteValue = nextMaxStage.toDouble())
        if (combat.enemy.isBoss) {
            mState = MissionEngine.recordProgress(mState, MissionMetric.SLAY_BOSSES, delta = 1.0)
            if (combat.enemy.bossModifier != BossModifier.NONE) {
                mState = MissionEngine.recordProgress(mState, MissionMetric.SLAY_MOD_BOSSES, delta = 1.0)
            }
        }

        val updatedProfile = profile.copy(
            stage = nextStage,
            maxStage = nextMaxStage,
            gold = SafeMath.sanitize(profile.gold + goldDrop),
            gems = profile.gems + gemDrop,
            monstersSlain = profile.monstersSlain + 1L,
            bossesSlain = nextBosses,
            missionState = mState,
            lastActiveEpochMs = now
        )
        _workingProfile.value = updatedProfile
        hasPendingCloudChanges = true
        checkAndFinishTutorialIfReady()

        val nextEnemy = RpgGameCatalog.enemyForStage(nextStage, updatedProfile.prestigeCount)
        val nextBehavior = EnemyBehavior.forEncounter(nextStage, nextEnemy.isBoss, nextEnemy.bossModifier)
        val nextTimer = if (nextEnemy.isBoss) nextEnemy.bossModifier.timerSeconds + stats.extraBossTimerSec else 30f
        val nextShield = when {
            nextEnemy.isBoss -> nextEnemy.bossModifier.shieldDurationSec
            nextBehavior == EnemyBehavior.SHIELDED -> nextBehavior.normalShieldDurationSec
            else -> 0f
        }
        val nextShieldCd = when {
            nextEnemy.isBoss && nextEnemy.bossModifier == BossModifier.SHIELDED -> 11f
            !nextEnemy.isBoss && nextBehavior == EnemyBehavior.SHIELDED -> 14f
            else -> 0f
        }

        _combatState.value = combat.copy(
            enemy = nextEnemy,
            currentHp = nextEnemy.maxHp,
            bossTimerRemainingSec = nextTimer,
            bossTimerMaxSec = nextTimer,
            bossShieldRemainingSec = nextShield,
            bossShieldCooldownSec = nextShieldCd,
            enemyBehavior = nextBehavior,
            bossPhase = BossPhase.PHASE_1,
            phaseBanner = null,
            phaseBannerUntilMs = 0L,
            isFarmingMode = combat.isFarmingMode,
            enemySlainToken = combat.enemySlainToken + 1L,
            heavyHitToken = if (combat.enemy.isBoss) combat.heavyHitToken + 1L else combat.heavyHitToken,
            bossTelegraphActive = false,
            bossTelegraphProgress = 0f,
            bossTelegraphCooldownSec = 5.5f
        )

        if (combat.enemy.isBoss) {
            telemetry?.logFirstBossDefeated(profile.stage)
            _feedbackEvents.tryEmit(FeedbackEvent(SfxType.BOSS_DEFEATED, haptic = true, heavyHaptic = true, hitStop = true))
            val formattedGold = RpgGameCatalog.formatCompactNumber(goldDrop)
            _toastEvents.tryEmit(
                vmString(
                    R.string.toast_boss_defeated,
                    formattedGold,
                    gemDrop,
                    fallback = "Boss Sconfitto! +$formattedGold Oro • +$gemDrop Gemme"
                )
            )
            persistLocalSnapshot(markDirty = true)
            flushProgressToCloud(force = true)
        } else {
            _feedbackEvents.tryEmit(FeedbackEvent(SfxType.ENEMY_DEATH))
            // Notify biome transition every 25 stages
            if (!combat.isFarmingMode && (nextStage - 1L) % 25L == 0L && nextStage > 1L) {
                val biomeName = if (nextEnemy.biome.nameRes != 0) {
                    vmString(nextEnemy.biome.nameRes, fallback = nextEnemy.biome.name)
                } else nextEnemy.biome.name
                _toastEvents.tryEmit(
                    vmString(R.string.toast_new_biome, biomeName, fallback = "Nuovo Bioma: $biomeName!")
                )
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
        val now = System.currentTimeMillis()
        val stats = RpgGameCatalog.computeStats(profile, _equipment.value, currentWeeklyEventType(now))
        val combat = _combatState.value

        // Increment tutorial tap progress
        if (!_tutorialCompleted.value && _tutorialTapCount.value < 3) {
            _tutorialTapCount.value = _tutorialTapCount.value + 1
            checkAndFinishTutorialIfReady()
        }

        val isShielded = combat.enemy.isBoss && combat.bossShieldRemainingSec > 0f
        if (isShielded) {
            val shieldSecStr = String.format(java.util.Locale.US, "%.1f", combat.bossShieldRemainingSec)
            val popup = FloatingDamage(
                id = damageIdGen.getAndIncrement(),
                amount = 0.0,
                isCrit = false,
                offsetXFraction = 0.45f,
                offsetYFraction = 0.25f,
                createdAtMs = now,
                customLabel = vmString(R.string.combat_shield_time, shieldSecStr, fallback = "SCUDO (${shieldSecStr}s)")
            )
            _combatState.value = combat.copy(
                hitPulseToken = combat.hitPulseToken + 1L,
                lastSlashAngleDeg = angleDeg,
                floatingDamages = combat.floatingDamages.takeLast(6) + popup
            )
            _feedbackEvents.tryEmit(FeedbackEvent(SfxType.NORMAL_HIT))
            return
        }

        val aegisActive = (combat.skillRemainingSec[ActiveSkill.AEGIS_WARD] ?: 0f) > 0f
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
        // Armored enemies/bosses reduce non-crit, non-counter strike damage; crits & swipe counters pierce cleanly
        val rawArmor = when {
            combat.enemy.isBoss -> (combat.enemy.bossModifier.armorDamageReductionFraction + combat.bossPhase.extraArmorFraction).coerceAtMost(0.60)
            combat.enemyBehavior == EnemyBehavior.ARMORED -> combat.enemyBehavior.armorReductionFraction
            else -> 0.0
        }
        val effectiveArmor = if (aegisActive) rawArmor * 0.5 else rawArmor
        val armorMult = if (!isCrit && !isCounter) {
            (1.0 - effectiveArmor).coerceIn(0.25, 1.0)
        } else {
            1.0
        }
        val hpFrac = (combat.currentHp / combat.enemy.maxHp.coerceAtLeast(1.0)).coerceIn(0.0, 1.0)
        val executeScale = if (hpFrac < 0.35) 1.0 + stats.executeDamageBonusFraction else 1.0
        val critMultApplied = if (isCrit) {
            val phaseBonus = if (combat.enemy.isBoss) combat.bossPhase.critDamageTakenMultiplier else 1.0
            val cursedBonus = if (combat.enemyBehavior == EnemyBehavior.CURSED && isCounter) combat.enemyBehavior.cursedCritBonusAdditive else 0.0
            (stats.critMultiplier + cursedBonus) * phaseBonus
        } else 1.0

        val damage = SafeMath.sanitize(
            stats.tapDamage * bossScale * swipeScale * comboMult * armorMult * executeScale * critMultApplied,
            min = 1.0
        )

        val counterDmgStr = RpgGameCatalog.formatCompactNumber(damage)
        val popup = FloatingDamage(
            id = damageIdGen.getAndIncrement(),
            amount = damage,
            isCrit = isCrit,
            offsetXFraction = Random.nextFloat() * 0.4f + 0.3f,
            offsetYFraction = Random.nextFloat() * 0.3f + 0.2f,
            createdAtMs = now,
            customLabel = if (isCounter) vmString(R.string.combat_counter_hit, counterDmgStr, fallback = "CONTRATTACCO! -$counterDmgStr") else null
        )

        val newHp = combat.currentHp - damage
        var mState = MissionEngine.syncPeriods(profile.missionState, profile, now)
        mState = MissionEngine.recordProgress(mState, MissionMetric.ACTIVE_TAPS, delta = 1.0)
        var critGoldBonus = 0.0
        if (isCrit) {
            mState = MissionEngine.recordProgress(mState, MissionMetric.CRIT_TAPS, delta = 1.0)
            if (stats.critGoldFraction > 0.0) {
                val maxCritGold = SafeMath.sanitize(combat.enemy.goldReward * stats.goldMultiplier * 0.25, min = 1.0)
                critGoldBonus = minOf(SafeMath.sanitize(damage * stats.critGoldFraction, min = 1.0), maxCritGold)
                mState = MissionEngine.recordProgress(mState, MissionMetric.EARN_GOLD, delta = critGoldBonus)
            }
        }
        val updatedProfile = profile.copy(
            gold = SafeMath.sanitize(profile.gold + critGoldBonus),
            totalTaps = profile.totalTaps + 1L,
            missionState = mState,
            lastActiveEpochMs = now
        )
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
        if (!SkillLoadoutRules.isUnlocked(skill.name, profile.maxStage, profile.prestigeCount)) return
        val stats = RpgGameCatalog.computeStats(profile, _equipment.value, currentWeeklyEventType())

        val nextCooldowns = combat.skillCooldownSec.toMutableMap().apply {
            if (skill == ActiveSkill.RALLY_HYMN) {
                for (entry in entries.toList()) {
                    if (entry.key != ActiveSkill.RALLY_HYMN) {
                        this[entry.key] = (entry.value - 3f).coerceAtLeast(0f)
                    }
                }
            }
            this[skill] = (skill.cooldownSec * stats.skillCooldownScale).toFloat().coerceAtLeast(2f)
        }
        val nextDurations = combat.skillRemainingSec.toMutableMap().apply {
            if (skill.durationSec > 0) this[skill] = skill.durationSec.toFloat()
        }

        val updatedProfileWithSkill = withMissionUpdate(profile, MissionMetric.USE_SKILLS, delta = 1.0)
        _workingProfile.value = updatedProfileWithSkill
        hasPendingCloudChanges = true

        when (skill) {
            ActiveSkill.SOLAR_SLASH -> {
                val isShielded = combat.bossShieldRemainingSec > 0f
                val burstDamage = if (isShielded) 0.0 else SafeMath.sanitize(
                    stats.tapDamage * stats.solarSlashMultiplier * if (combat.enemy.isBoss) stats.bossDamageMultiplier else 1.0,
                    min = 15.0
                )
                val popup = FloatingDamage(
                    id = damageIdGen.getAndIncrement(),
                    amount = burstDamage,
                    isCrit = true,
                    offsetXFraction = 0.5f,
                    offsetYFraction = 0.25f,
                    createdAtMs = System.currentTimeMillis(),
                    customLabel = if (isShielded) vmString(R.string.combat_shield_bang, fallback = "SCUDO!") else null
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
                    handleEnemyDefeated(updatedProfileWithSkill, stats, updatedCombat)
                } else {
                    _combatState.value = updatedCombat
                }
            }
            ActiveSkill.SOUL_EXECUTE -> {
                val crackedShield = (combat.bossShieldRemainingSec - 1.2f).coerceAtLeast(0f)
                val hpFrac = (combat.currentHp / combat.enemy.maxHp.coerceAtLeast(1.0)).coerceIn(0.0, 1.0)
                val mult = SkillLoadoutRules.executeMultiplier(hpFrac, isPvp = false, extraExecuteBonus = stats.executeDamageBonusFraction)
                val burstDamage = SafeMath.sanitize(
                    stats.tapDamage * mult * if (combat.enemy.isBoss) stats.bossDamageMultiplier else 1.0,
                    min = 15.0
                )
                val label = if (hpFrac < 0.35) {
                    vmString(R.string.skill_execute_callout, RpgGameCatalog.formatCompactNumber(burstDamage), fallback = "ESECUZIONE!")
                } else null
                val popup = FloatingDamage(
                    id = damageIdGen.getAndIncrement(),
                    amount = burstDamage,
                    isCrit = true,
                    offsetXFraction = 0.5f,
                    offsetYFraction = 0.22f,
                    createdAtMs = System.currentTimeMillis(),
                    customLabel = label
                )
                val newHp = combat.currentHp - burstDamage
                _feedbackEvents.tryEmit(FeedbackEvent(SfxType.CRIT_HIT, haptic = true, heavyHaptic = true, hitStop = true))
                val updatedCombat = combat.copy(
                    currentHp = newHp,
                    bossShieldRemainingSec = crackedShield,
                    hitPulseToken = combat.hitPulseToken + 1L,
                    heavyHitToken = combat.heavyHitToken + 1L,
                    floatingDamages = combat.floatingDamages.takeLast(6) + popup,
                    skillCooldownSec = nextCooldowns,
                    skillRemainingSec = nextDurations
                )
                if (newHp <= 0.0) {
                    handleEnemyDefeated(updatedProfileWithSkill, stats, updatedCombat)
                } else {
                    _combatState.value = updatedCombat
                }
            }
            else -> {
                _feedbackEvents.tryEmit(FeedbackEvent(SfxType.UPGRADE, haptic = true))
                _combatState.value = combat.copy(
                    skillCooldownSec = nextCooldowns,
                    skillRemainingSec = nextDurations
                )
            }
        }
    }

    fun equipSkillInSlot(slotIndex: Int, skill: ActiveSkill) {
        val profile = _workingProfile.value ?: return
        if (!SkillLoadoutRules.isUnlocked(skill.name, profile.maxStage, profile.prestigeCount)) return
        val nextLoadout = SkillLoadoutRules.equipInSlot(
            current = profile.equippedSkills,
            slotIndex = slotIndex,
            skillId = skill.name,
            maxStage = profile.maxStage,
            prestigeCount = profile.prestigeCount
        )
        _workingProfile.value = profile.copy(
            equippedSkills = nextLoadout,
            lastActiveEpochMs = System.currentTimeMillis()
        )
        hasPendingCloudChanges = true
        persistLocalSnapshot(markDirty = true)
        _feedbackEvents.tryEmit(FeedbackEvent(SfxType.UPGRADE, haptic = true))
    }

    fun setCompanionRow(companionId: String, row: CompanionRow) {
        val profile = _workingProfile.value ?: return
        if ((profile.companions[companionId] ?: 0L) <= 0L) return
        val nextFormation = profile.companionFormation.toMutableMap().apply {
            this[companionId] = row.name
        }
        _workingProfile.value = profile.copy(
            companionFormation = nextFormation,
            lastActiveEpochMs = System.currentTimeMillis()
        )
        hasPendingCloudChanges = true
        persistLocalSnapshot(markDirty = true)
        _feedbackEvents.tryEmit(FeedbackEvent(SfxType.UPGRADE, haptic = true))
    }

    fun chooseAscensionBlessing(blessingId: String) {
        val profile = _workingProfile.value ?: return
        val def = BlessingCatalog.findById(blessingId) ?: return
        if (blessingId !in profile.pendingBlessingDraft) return
        val currentRank = profile.blessingRanks[blessingId] ?: 0L
        if (currentRank >= def.maxRank) return
        val nextRanks = profile.blessingRanks.toMutableMap().apply {
            this[blessingId] = (currentRank + 1L).coerceAtMost(def.maxRank)
        }
        _workingProfile.value = profile.copy(
            blessingRanks = nextRanks,
            pendingBlessingDraft = emptyList(),
            lastActiveEpochMs = System.currentTimeMillis()
        )
        hasPendingCloudChanges = true
        persistLocalSnapshot(markDirty = true)
        _feedbackEvents.tryEmit(FeedbackEvent(SfxType.ASCENSION, haptic = true))
        val name = vmString(def.nameRes, fallback = def.id)
        _toastEvents.tryEmit(
            vmString(R.string.toast_blessing_chosen, name, currentRank + 1L, def.maxRank, fallback = "$name Lv.${currentRank + 1}/${def.maxRank}")
        )
    }

    fun challengeNextStageBoss() {
        val profile = _workingProfile.value ?: return
        val nextStage = profile.stage + 1L
        _workingProfile.value = profile.copy(stage = nextStage, lastActiveEpochMs = System.currentTimeMillis())
        hasPendingCloudChanges = true
        persistLocalSnapshot(markDirty = true)
        spawnEnemyForStage(nextStage, profile.prestigeCount, farmingMode = false)
    }

    fun retryLastBoss() {
        val profile = _workingProfile.value ?: return
        val targetStage = _combatState.value.lastBossDefeatStage ?: (profile.stage + 1L)
        _workingProfile.value = profile.copy(stage = targetStage, lastActiveEpochMs = System.currentTimeMillis())
        hasPendingCloudChanges = true
        persistLocalSnapshot(markDirty = true)
        spawnEnemyForStage(targetStage, profile.prestigeCount, farmingMode = false)
    }

    fun claimCurrentObjective() {
        val profile = _workingProfile.value ?: return
        val obj = RpgGameCatalog.currentObjective(profile, _claimedObjectiveIds.value)
        if (obj.progressExtractor(profile) < obj.target) return
        _claimedObjectiveIds.value = _claimedObjectiveIds.value + obj.id
        _workingProfile.value = withMissionUpdate(
            profile.copy(
                gold = SafeMath.sanitize(profile.gold + obj.goldReward),
                gems = profile.gems + obj.gemReward,
                lastActiveEpochMs = System.currentTimeMillis()
            ),
            MissionMetric.COMPLETE_OBJECTIVES,
            delta = 1.0
        )
        hasPendingCloudChanges = true
        _feedbackEvents.tryEmit(FeedbackEvent(SfxType.UPGRADE, haptic = true))
        val goldWord = vmString(R.string.currency_gold, fallback = "Oro")
        val gemsWord = vmString(R.string.currency_gems, fallback = "Gemme")
        val rewardParts = buildList {
            if (obj.goldReward > 0.0) add("+${RpgGameCatalog.formatCompactNumber(obj.goldReward)} $goldWord")
            if (obj.gemReward > 0L) add("+${obj.gemReward} $gemsWord")
        }.joinToString(" • ")
        _toastEvents.tryEmit(vmString(R.string.toast_objective_completed, rewardParts, fallback = "Obiettivo completato! $rewardParts"))
        persistLocalSnapshot(markDirty = true)
    }

    fun upgradeTapMastery(
        mode: BuyQuantity = BuyQuantity.X1,
        expectedLevels: Int? = null,
        expectedCost: Double? = null,
        expectedCurrentLevel: Long? = null
    ) {
        val profile = _workingProfile.value ?: return
        if (profile.tapDamageLevel >= RpgGameCatalog.MAX_TAP_LEVEL) return
        if (expectedCurrentLevel != null && profile.tapDamageLevel != expectedCurrentLevel) {
            _toastEvents.tryEmit(vmString(R.string.toast_purchase_stale, fallback = "Saldo o livello cambiato: acquisto annullato."))
            return
        }
        val quote = RpgGameCatalog.quoteHeroTapPurchase(profile.tapDamageLevel, profile.gold, mode.fixedLevels)
        if (!quote.canAfford) return
        if ((expectedLevels != null && quote.levelsToBuy != expectedLevels) ||
            (expectedCost != null && abs(quote.totalCost - expectedCost) > 0.5)
        ) {
            _toastEvents.tryEmit(vmString(R.string.toast_purchase_stale, fallback = "Saldo o livello cambiato: acquisto annullato."))
            return
        }
        val nextGold = SafeMath.sanitize(profile.gold - quote.totalCost)
        if (profile.gold < quote.totalCost - 1e-6) {
            _toastEvents.tryEmit(vmString(R.string.toast_purchase_stale, fallback = "Saldo o livello cambiato: acquisto annullato."))
            return
        }
        val nextLv = quote.targetLevel.coerceAtMost(RpgGameCatalog.MAX_TAP_LEVEL)
        val bought = (nextLv - profile.tapDamageLevel).coerceAtLeast(0L)
        if (bought <= 0L) return
        _workingProfile.value = withMissionUpdate(
            profile.copy(
                gold = nextGold,
                tapDamageLevel = nextLv,
                level = profile.level + bought,
                lastActiveEpochMs = System.currentTimeMillis()
            ),
            MissionMetric.UPGRADE_HERO,
            delta = bought.toDouble()
        )
        hasPendingCloudChanges = true
        checkAndFinishTutorialIfReady()
        _feedbackEvents.tryEmit(FeedbackEvent(SfxType.UPGRADE))
        if (quote.partialAffordability) {
            _toastEvents.tryEmit(
                vmString(R.string.toast_partial_buy, bought, mode.fixedLevels ?: bought.toInt(), fallback = "Acquistati +$bought/${mode.fixedLevels ?: bought.toInt()} livelli (oro disponibile).")
            )
        }
        persistLocalSnapshot(markDirty = true)
    }

    fun upgradeCritMastery(
        mode: BuyQuantity = BuyQuantity.X1,
        expectedLevels: Int? = null,
        expectedCost: Double? = null,
        expectedCurrentLevel: Long? = null
    ) {
        val profile = _workingProfile.value ?: return
        if (profile.critChanceLevel >= RpgGameCatalog.MAX_CRIT_LEVEL) return
        if (expectedCurrentLevel != null && profile.critChanceLevel != expectedCurrentLevel) {
            _toastEvents.tryEmit(vmString(R.string.toast_purchase_stale, fallback = "Saldo o livello cambiato: acquisto annullato."))
            return
        }
        val quote = RpgGameCatalog.quoteHeroCritPurchase(profile.critChanceLevel, profile.gold, mode.fixedLevels)
        if (!quote.canAfford) return
        if ((expectedLevels != null && quote.levelsToBuy != expectedLevels) ||
            (expectedCost != null && abs(quote.totalCost - expectedCost) > 0.5) ||
            profile.gold < quote.totalCost - 1e-6
        ) {
            _toastEvents.tryEmit(vmString(R.string.toast_purchase_stale, fallback = "Saldo o livello cambiato: acquisto annullato."))
            return
        }
        val nextLv = quote.targetLevel.coerceAtMost(RpgGameCatalog.MAX_CRIT_LEVEL)
        val bought = (nextLv - profile.critChanceLevel).coerceAtLeast(0L)
        if (bought <= 0L) return
        _workingProfile.value = withMissionUpdate(
            profile.copy(
                gold = SafeMath.sanitize(profile.gold - quote.totalCost),
                critChanceLevel = nextLv,
                lastActiveEpochMs = System.currentTimeMillis()
            ),
            MissionMetric.UPGRADE_HERO,
            delta = bought.toDouble()
        )
        hasPendingCloudChanges = true
        _feedbackEvents.tryEmit(FeedbackEvent(SfxType.UPGRADE))
        if (quote.partialAffordability) {
            _toastEvents.tryEmit(
                vmString(R.string.toast_partial_buy, bought, mode.fixedLevels ?: bought.toInt(), fallback = "Acquistati +$bought/${mode.fixedLevels ?: bought.toInt()} livelli (oro disponibile).")
            )
        }
        persistLocalSnapshot(markDirty = true)
    }

    fun upgradeGoldMastery(
        mode: BuyQuantity = BuyQuantity.X1,
        expectedLevels: Int? = null,
        expectedCost: Double? = null,
        expectedCurrentLevel: Long? = null
    ) {
        val profile = _workingProfile.value ?: return
        if (profile.goldBonusLevel >= RpgGameCatalog.MAX_GOLD_LEVEL) return
        if (expectedCurrentLevel != null && profile.goldBonusLevel != expectedCurrentLevel) {
            _toastEvents.tryEmit(vmString(R.string.toast_purchase_stale, fallback = "Saldo o livello cambiato: acquisto annullato."))
            return
        }
        val quote = RpgGameCatalog.quoteHeroGoldPurchase(profile.goldBonusLevel, profile.gold, mode.fixedLevels)
        if (!quote.canAfford) return
        if ((expectedLevels != null && quote.levelsToBuy != expectedLevels) ||
            (expectedCost != null && abs(quote.totalCost - expectedCost) > 0.5) ||
            profile.gold < quote.totalCost - 1e-6
        ) {
            _toastEvents.tryEmit(vmString(R.string.toast_purchase_stale, fallback = "Saldo o livello cambiato: acquisto annullato."))
            return
        }
        val nextLv = quote.targetLevel.coerceAtMost(RpgGameCatalog.MAX_GOLD_LEVEL)
        val bought = (nextLv - profile.goldBonusLevel).coerceAtLeast(0L)
        if (bought <= 0L) return
        _workingProfile.value = withMissionUpdate(
            profile.copy(
                gold = SafeMath.sanitize(profile.gold - quote.totalCost),
                goldBonusLevel = nextLv,
                lastActiveEpochMs = System.currentTimeMillis()
            ),
            MissionMetric.UPGRADE_HERO,
            delta = bought.toDouble()
        )
        hasPendingCloudChanges = true
        _feedbackEvents.tryEmit(FeedbackEvent(SfxType.UPGRADE))
        if (quote.partialAffordability) {
            _toastEvents.tryEmit(
                vmString(R.string.toast_partial_buy, bought, mode.fixedLevels ?: bought.toInt(), fallback = "Acquistati +$bought/${mode.fixedLevels ?: bought.toInt()} livelli (oro disponibile).")
            )
        }
        persistLocalSnapshot(markDirty = true)
    }

    fun upgradeCompanion(
        companion: CompanionDef,
        levelsToAdd: Int,
        isMaxMode: Boolean = false,
        expectedLevels: Int? = null,
        expectedCost: Double? = null,
        expectedCurrentLevel: Long? = null
    ) {
        val profile = _workingProfile.value ?: return
        val currentLv = profile.companions[companion.id] ?: 0L
        if (currentLv >= RpgGameCatalog.MAX_COMPANION_LEVEL) return
        if (expectedCurrentLevel != null && currentLv != expectedCurrentLevel) {
            _toastEvents.tryEmit(vmString(R.string.toast_purchase_stale, fallback = "Saldo o livello cambiato: acquisto annullato."))
            return
        }
        val requested = if (isMaxMode) null else levelsToAdd.coerceAtLeast(1)
        val quote = RpgGameCatalog.quoteCompanionPurchase(companion, currentLv, profile.gold, requested)
        if (!quote.canAfford) return
        if ((expectedLevels != null && quote.levelsToBuy != expectedLevels) ||
            (expectedCost != null && abs(quote.totalCost - expectedCost) > 0.5) ||
            profile.gold < quote.totalCost - 1e-6
        ) {
            _toastEvents.tryEmit(vmString(R.string.toast_purchase_stale, fallback = "Saldo o livello cambiato: acquisto annullato."))
            return
        }

        val effectiveAdd = (quote.targetLevel - currentLv).coerceAtLeast(0L).toInt()
        if (effectiveAdd <= 0) return
        val isUnlock = currentLv == 0L
        val updatedCompanions = profile.companions.toMutableMap().apply {
            this[companion.id] = (currentLv + effectiveAdd).coerceAtMost(RpgGameCatalog.MAX_COMPANION_LEVEL)
        }
        _workingProfile.value = withMissionUpdate(
            profile.copy(
                gold = SafeMath.sanitize(profile.gold - quote.totalCost),
                companions = updatedCompanions,
                lastActiveEpochMs = System.currentTimeMillis()
            ),
            MissionMetric.UPGRADE_COMPANIONS,
            delta = effectiveAdd.toDouble()
        )
        hasPendingCloudChanges = true
        _feedbackEvents.tryEmit(FeedbackEvent(if (isUnlock) SfxType.BOSS_DEFEATED else SfxType.UPGRADE, haptic = isUnlock))
        if (quote.partialAffordability && requested != null) {
            _toastEvents.tryEmit(
                vmString(R.string.toast_partial_buy, effectiveAdd, requested, fallback = "Acquistati +$effectiveAdd/$requested livelli (oro disponibile).")
            )
        }
        persistLocalSnapshot(markDirty = true)
        if (isUnlock) {
            flushProgressToCloud(force = true)
        }
    }

    private fun applyAndNormalizeEquipment(
        items: List<EquipmentItem>,
        syncDuplicatesToCloud: Boolean,
        persistLocal: Boolean
    ) {
        val (normalized, duplicates) = RpgGameCatalog.normalizeEquippedPerSlot(items)
        val profile = _workingProfile.value
        val equipMig = if (syncDuplicatesToCloud && profile != null) {
            RpgGameCatalog.migrateEquipmentEconomy(normalized, profile.maxStage, forceLegacyCheck = false)
        } else {
            null
        }
        val finalItems = equipMig?.migratedItems ?: normalized
        _equipment.value = finalItems

        if (equipMig != null && equipMig.itemsAdjusted > 0) {
            val unmigratedIds = equipMig.changedItems
                .map { it.id }
                .filter { it.isNotBlank() && migratedEquipmentIds.add(it) }
            if (unmigratedIds.isNotEmpty() && profile != null) {
                val powerBefore = RpgGameCatalog.computeStats(profile, normalized, currentWeeklyEventType()).totalPower
                val compensated = profile.copy(
                    gems = profile.gems + equipMig.gemsGranted,
                    astralShards = SafeMath.sanitize(profile.astralShards + equipMig.shardsGranted)
                )
                _workingProfile.value = compensated
                val powerAfter = RpgGameCatalog.computeStats(compensated, finalItems, currentWeeklyEventType()).totalPower
                if (_equipmentMigrationReport.value == null) {
                    _equipmentMigrationReport.value = EquipmentMigrationReport(
                        itemsAdjusted = equipMig.itemsAdjusted,
                        maxOldLevel = equipMig.maxOldLevel,
                        maxNewLevel = equipMig.maxNewLevel,
                        gemsGranted = equipMig.gemsGranted,
                        shardsGranted = equipMig.shardsGranted,
                        powerBefore = powerBefore,
                        powerAfter = powerAfter
                    )
                }
                hasPendingCloudChanges = true
                if (persistLocal) persistLocalSnapshot(markDirty = true)
                if (!isGuest && repository != null) {
                    viewModelScope.launch {
                        repository.syncMigratedEquipment(
                            userId = currentUserId,
                            changedItems = equipMig.changedItems,
                            newGems = compensated.gems,
                            newAstralShards = compensated.astralShards
                        )
                        flushProgressToCloud(force = true)
                    }
                }
            }
        }

        if (duplicates.isNotEmpty()) {
            hasPendingCloudChanges = true
            if (persistLocal) {
                persistLocalSnapshot(markDirty = true)
            }
            if (syncDuplicatesToCloud && !isGuest && repository != null) {
                val remoteDuplicates = duplicates.filter {
                    it.id.isNotBlank() && !it.id.startsWith("local_") && normalizingEquipmentIds.add(it.id)
                }
                if (remoteDuplicates.isNotEmpty()) {
                    viewModelScope.launch {
                        val res = repository.unequipItems(currentUserId, remoteDuplicates)
                        res.onSuccess {
                            _toastEvents.tryEmit(
                                vmString(
                                    R.string.toast_equip_normalized,
                                    remoteDuplicates.size,
                                    fallback = "Equipaggiamento normalizzato: rimossi ${remoteDuplicates.size} doppioni dello stesso slot."
                                )
                            )
                            flushProgressToCloud(force = true)
                        }.onFailure {
                            normalizingEquipmentIds.removeAll(remoteDuplicates.map { d -> d.id }.toSet())
                            _syncStatus.value = SyncStatus.OFFLINE
                        }
                    }
                }
            }
        } else if (persistLocal) {
            persistLocalSnapshot(markDirty = hasPendingCloudChanges)
        }
    }

    fun forgeEquipment(mythic: Boolean, autoSalvageWeakest: Boolean = false) {
        val profile = _workingProfile.value ?: return
        val eventType = currentWeeklyEventType()
        val goldCost = if (mythic) 0.0 else RpgGameCatalog.forgeGoldCost(profile.maxStage, eventType, profile.talents)
        val gemCost = if (mythic) 30L else 0L

        val currentItems = _equipment.value
        val needsSalvage = !RpgGameCatalog.canForgeIntoInventory(currentItems.size)
        var weakestToSalvage: EquipmentItem? = null
        var salvageGemsEarned = 0L

        if (needsSalvage) {
            if (!autoSalvageWeakest) {
                _toastEvents.tryEmit(
                    vmString(
                        R.string.toast_inventory_full,
                        currentItems.size,
                        RpgGameCatalog.MAX_INVENTORY_SIZE,
                        fallback = "Inventario pieno (${currentItems.size}/${RpgGameCatalog.MAX_INVENTORY_SIZE})! Ricicla un oggetto per forgiare."
                    )
                )
                return
            }
            weakestToSalvage = RpgGameCatalog.weakestUnequippedItem(currentItems)
            if (weakestToSalvage == null) {
                _toastEvents.tryEmit(
                    vmString(R.string.toast_no_salvageable, fallback = "Nessun oggetto non equipaggiato disponibile da riciclare!")
                )
                return
            }
            salvageGemsEarned = Rarity.fromRaw(weakestToSalvage.rarity).gemSalvage
        }

        val availableGems = profile.gems + salvageGemsEarned
        if (profile.gold < goldCost || availableGems < gemCost) {
            _toastEvents.tryEmit(vmString(R.string.toast_insufficient_resources, fallback = "Risorse insufficienti per forgiare!"))
            return
        }

        val rolled = RpgGameCatalog.rollEquipment(
            userId = currentUserId,
            maxStage = profile.maxStage,
            mythicForge = mythic,
            useEnglish = isEnglishUi(),
            masterForgeEvent = eventType == WeeklyEventType.MASTER_FORGE,
            talents = profile.talents
        )
        val nextGold = SafeMath.sanitize(profile.gold - goldCost)
        val gemsAfterSalvage = profile.gems + salvageGemsEarned
        val nextGems = (gemsAfterSalvage - gemCost).coerceAtLeast(0L)
        val nextForged = profile.itemsForged + 1L

        _workingProfile.value = withMissionUpdate(
            profile.copy(
                gold = nextGold,
                gems = nextGems,
                itemsForged = nextForged,
                lastActiveEpochMs = System.currentTimeMillis()
            ),
            MissionMetric.FORGE_ITEMS,
            delta = 1.0
        )
        checkAndFinishTutorialIfReady()
        telemetry?.logFirstForge(rolled.rarity)
        _feedbackEvents.tryEmit(FeedbackEvent(SfxType.FORGE, haptic = true))
        hasPendingCloudChanges = true

        // Optimistically apply optional weakest-item salvage + add forged item locally
        val localTemp = rolled.copy(id = "local_${UUID.randomUUID()}")
        val baseAfterSalvage = if (weakestToSalvage != null) {
            currentItems.filterNot { it.id == weakestToSalvage.id }
        } else {
            currentItems
        }
        _equipment.value = listOf(localTemp) + baseAfterSalvage
        persistLocalSnapshot(markDirty = true)

        val rarityEnum = Rarity.fromRaw(rolled.rarity)
        val rarityLabel = vmString(rarityEnum.nameRes, fallback = rarityEnum.displayName)
        val salvageSuffix = if (weakestToSalvage != null) {
            vmString(
                R.string.toast_forged_salvage_suffix,
                weakestToSalvage.name,
                salvageGemsEarned,
                fallback = " (riciclato ${weakestToSalvage.name}: +$salvageGemsEarned Gemme)"
            )
        } else ""

        if (isGuest || repository == null) {
            if (!isGuest) _syncStatus.value = SyncStatus.OFFLINE
            _toastEvents.tryEmit(
                vmString(
                    R.string.toast_forged_item,
                    rolled.name,
                    rarityLabel,
                    salvageSuffix,
                    fallback = "Forgiato: ${rolled.name} ($rarityLabel)!$salvageSuffix"
                )
            )
            return
        }

        viewModelScope.launch {
            if (weakestToSalvage != null && !weakestToSalvage.id.startsWith("local_")) {
                val salvageRes = repository.salvageEquipment(currentUserId, weakestToSalvage, gemsAfterSalvage)
                if (salvageRes.isFailure) {
                    _syncStatus.value = SyncStatus.OFFLINE
                    _toastEvents.tryEmit(
                        vmString(
                            R.string.toast_forged_local,
                            rolled.name,
                            fallback = "Forgiato in locale: ${rolled.name} (sync in attesa di rete)"
                        )
                    )
                    return@launch
                }
            }
            val result = repository.forgeEquipment(currentUserId, rolled, nextGold, nextGems, nextForged)
            result.onSuccess { remoteId ->
                _equipment.value = _equipment.value.map {
                    if (it.id == localTemp.id) it.copy(id = remoteId) else it
                }
                persistLocalSnapshot(markDirty = false)
                _toastEvents.tryEmit(
                    vmString(
                        R.string.toast_forged_item,
                        rolled.name,
                        rarityLabel,
                        salvageSuffix,
                        fallback = "Forgiato: ${rolled.name} ($rarityLabel)!$salvageSuffix"
                    )
                )
            }.onFailure {
                _syncStatus.value = SyncStatus.OFFLINE
                _toastEvents.tryEmit(
                    vmString(
                        R.string.toast_forged_local,
                        rolled.name,
                        fallback = "Forgiato in locale: ${rolled.name} (sync in attesa di rete)"
                    )
                )
            }
        }
    }

    fun equipItem(item: EquipmentItem) {
        // Capture state BEFORE local mutation so repository receives previous equipped items too.
        val previousEquipment = _equipment.value
        _equipment.value = RpgGameCatalog.applyEquipLocally(previousEquipment, item)
        hasPendingCloudChanges = true
        _feedbackEvents.tryEmit(FeedbackEvent(SfxType.UPGRADE))
        persistLocalSnapshot(markDirty = true)

        if (!isGuest && repository != null && !item.id.startsWith("local_")) {
            viewModelScope.launch {
                val result = repository.equipItem(currentUserId, item, previousEquipment)
                result.onSuccess {
                    flushProgressToCloud(force = true)
                }.onFailure {
                    _syncStatus.value = SyncStatus.OFFLINE
                }
            }
        }
    }

    fun equipBestItems(): Int {
        val currentEquipment = _equipment.value
        val plan = RpgGameCatalog.computeEquipBestPlan(currentEquipment)
        if (plan.changes.isEmpty()) {
            _toastEvents.tryEmit(vmString(R.string.toast_equip_best_already, fallback = "Hai già equipaggiato le reliquie migliori!"))
            return 0
        }
        _equipment.value = plan.normalizedEquipment
        hasPendingCloudChanges = true
        _feedbackEvents.tryEmit(FeedbackEvent(SfxType.UPGRADE, haptic = true))
        persistLocalSnapshot(markDirty = true)

        val changedSummary = plan.changes.joinToString(", ") { change ->
            val slotLabel = vmString(change.slot.nameRes, fallback = change.slot.displayName)
            "$slotLabel → ${change.newItem.name}"
        }
        _toastEvents.tryEmit(
            vmString(
                R.string.toast_equip_best_done,
                plan.changes.size,
                changedSummary,
                fallback = "Equipaggiate ${plan.changes.size} reliquie migliori: $changedSummary"
            )
        )

        if (!isGuest && repository != null && (plan.itemsToEquip.isNotEmpty() || plan.itemsToUnequip.isNotEmpty())) {
            viewModelScope.launch {
                val res = repository.equipBestBatch(currentUserId, plan.itemsToEquip, plan.itemsToUnequip)
                res.onSuccess {
                    flushProgressToCloud(force = true)
                }.onFailure {
                    _syncStatus.value = SyncStatus.OFFLINE
                }
            }
        }
        return plan.changes.size
    }

    fun upgradeEquipment(
        item: EquipmentItem,
        mode: BuyQuantity = BuyQuantity.X1,
        expectedLevels: Int? = null,
        expectedCost: Double? = null,
        expectedCurrentLevel: Long? = null
    ) {
        val profile = _workingProfile.value ?: return
        val liveItem = _equipment.value.firstOrNull { it.id == item.id } ?: item
        if (RpgGameCatalog.isItemAtMaxLevel(liveItem)) return
        if (expectedCurrentLevel != null && liveItem.upgradeLevel != expectedCurrentLevel) {
            _toastEvents.tryEmit(vmString(R.string.toast_purchase_stale, fallback = "Saldo o livello cambiato: acquisto annullato."))
            return
        }
        val quote = RpgGameCatalog.quoteEquipmentUpgrade(liveItem, profile.gold, mode.fixedLevels)
        if (!quote.canAfford) {
            _toastEvents.tryEmit(vmString(R.string.toast_insufficient_gold_upgrade, fallback = "Oro insufficiente per potenziare"))
            return
        }
        if ((expectedLevels != null && quote.levelsToBuy != expectedLevels) ||
            (expectedCost != null && abs(quote.totalCost - expectedCost) > 0.5) ||
            profile.gold < quote.totalCost - 1e-6
        ) {
            _toastEvents.tryEmit(vmString(R.string.toast_purchase_stale, fallback = "Saldo o livello cambiato: acquisto annullato."))
            return
        }
        val nextGold = SafeMath.sanitize(profile.gold - quote.totalCost)
        val upgradedLocal = RpgGameCatalog.applyEquipmentMultiUpgrade(liveItem, quote.levelsToBuy)
        val nextLevel = upgradedLocal.upgradeLevel
        val bought = (nextLevel - liveItem.upgradeLevel).coerceAtLeast(0L)
        if (bought <= 0L) return

        _workingProfile.value = profile.copy(gold = nextGold, lastActiveEpochMs = System.currentTimeMillis())
        _equipment.value = _equipment.value.map { if (it.id == liveItem.id) upgradedLocal else it }
        hasPendingCloudChanges = true
        _feedbackEvents.tryEmit(FeedbackEvent(SfxType.FORGE))
        persistLocalSnapshot(markDirty = true)

        val message = if (quote.partialAffordability && mode.fixedLevels != null) {
            vmString(
                R.string.toast_partial_buy,
                bought,
                mode.fixedLevels,
                fallback = "Acquistati +$bought/${mode.fixedLevels} livelli (oro disponibile)."
            )
        } else {
            vmString(R.string.toast_item_upgraded, liveItem.name, nextLevel, fallback = "${liveItem.name} potenziata al Lv.$nextLevel!")
        }

        if (!isGuest && repository != null && !liveItem.id.startsWith("local_")) {
            viewModelScope.launch {
                val result = repository.upgradeEquipmentMulti(currentUserId, liveItem, upgradedLocal, nextGold)
                result.onSuccess {
                    _toastEvents.tryEmit(message)
                }.onFailure {
                    _syncStatus.value = SyncStatus.OFFLINE
                }
            }
        } else {
            _toastEvents.tryEmit(message)
        }
    }

    fun empowerEquipment(item: EquipmentItem) {
        val profile = _workingProfile.value ?: return
        if (RpgGameCatalog.isItemAtMaxLevel(item)) return
        val gemCost = RpgGameCatalog.empowerGemCost(item)
        if (profile.gems < gemCost) {
            _toastEvents.tryEmit(vmString(R.string.toast_insufficient_resources, fallback = "Risorse insufficienti per forgiare!"))
            return
        }
        val nextGems = (profile.gems - gemCost).coerceAtLeast(0L)
        val empoweredLocal = RpgGameCatalog.nextEmpoweredEquipment(item)
        val nextLevel = empoweredLocal.upgradeLevel
        _workingProfile.value = profile.copy(gems = nextGems, lastActiveEpochMs = System.currentTimeMillis())
        _equipment.value = _equipment.value.map { if (it.id == item.id) empoweredLocal else it }
        hasPendingCloudChanges = true
        _feedbackEvents.tryEmit(FeedbackEvent(SfxType.ASCENSION, haptic = true))
        persistLocalSnapshot(markDirty = true)

        if (!isGuest && repository != null && !item.id.startsWith("local_")) {
            viewModelScope.launch {
                val result = repository.empowerEquipment(currentUserId, item, nextGems)
                result.onSuccess {
                    _toastEvents.tryEmit(vmString(R.string.toast_item_empowered, item.name, nextLevel, fallback = "Tempratura Astrale! ${item.name} al Lv.$nextLevel"))
                }.onFailure {
                    _syncStatus.value = SyncStatus.OFFLINE
                }
            }
        } else {
            _toastEvents.tryEmit(vmString(R.string.toast_item_empowered, item.name, nextLevel, fallback = "Tempratura Astrale! ${item.name} al Lv.$nextLevel"))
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

        if (!isGuest && repository != null && !item.id.startsWith("local_")) {
            viewModelScope.launch {
                val result = repository.salvageEquipment(currentUserId, item, nextGems)
                result.onSuccess {
                    _toastEvents.tryEmit(vmString(R.string.toast_item_salvaged, gemsEarned, fallback = "Riciclato: +$gemsEarned Gemme Astrali"))
                }.onFailure {
                    _syncStatus.value = SyncStatus.OFFLINE
                }
            }
        } else {
            _toastEvents.tryEmit(vmString(R.string.toast_item_salvaged, gemsEarned, fallback = "Riciclato: +$gemsEarned Gemme Astrali"))
        }
    }

    fun salvageAllCommonUnequipped() {
        val profile = _workingProfile.value ?: return
        val targets = RpgGameCatalog.commonUnequippedItems(_equipment.value)
        if (targets.isEmpty()) return

        val gemsEarned = RpgGameCatalog.totalSalvageGems(targets)
        val nextGems = profile.gems + gemsEarned
        val targetIds = targets.map { it.id }.toSet()

        _workingProfile.value = profile.copy(gems = nextGems, lastActiveEpochMs = System.currentTimeMillis())
        _equipment.value = _equipment.value.filterNot { it.id in targetIds }
        hasPendingCloudChanges = true
        _feedbackEvents.tryEmit(FeedbackEvent(SfxType.FORGE))
        persistLocalSnapshot(markDirty = true)

        val remoteTargets = targets.filter { it.id.isNotBlank() && !it.id.startsWith("local_") }
        if (!isGuest && repository != null && remoteTargets.isNotEmpty()) {
            viewModelScope.launch {
                val result = repository.salvageEquipmentBatch(currentUserId, remoteTargets, nextGems)
                result.onSuccess {
                    _toastEvents.tryEmit(vmString(R.string.toast_bulk_salvaged, targets.size, gemsEarned, fallback = "Riciclati ${targets.size} comuni: +$gemsEarned Gemme Astrali!"))
                }.onFailure {
                    _syncStatus.value = SyncStatus.OFFLINE
                    _toastEvents.tryEmit(vmString(R.string.toast_bulk_salvaged_local, targets.size, gemsEarned, fallback = "Riciclati in locale ${targets.size} comuni: +$gemsEarned Gemme"))
                }
            }
        } else {
            _toastEvents.tryEmit(vmString(R.string.toast_bulk_salvaged, targets.size, gemsEarned, fallback = "Riciclati ${targets.size} comuni: +$gemsEarned Gemme Astrali!"))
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
        _toastEvents.tryEmit(vmString(R.string.toast_quest_claimed, quest.gemReward, fallback = "Missione completata! +${quest.gemReward} Gemme"))
        persistLocalSnapshot(markDirty = true)
        flushProgressToCloud(force = true)
    }

    fun claimAchievement(achievement: AchievementDef) {
        val profile = _workingProfile.value ?: return
        if (achievement.id in profile.claimedAchievementIds) return
        if (profile.claimedAchievementIds.size >= AchievementCatalog.MAX_CLAIMED_CAP) return
        if (achievement.progressExtractor(profile) < achievement.target) return

        val nextClaimed = (profile.claimedAchievementIds + achievement.id)
            .distinct()
            .take(AchievementCatalog.MAX_CLAIMED_CAP)
        _workingProfile.value = profile.copy(
            gems = profile.gems + achievement.gemReward,
            astralShards = SafeMath.sanitize(profile.astralShards + achievement.shardReward),
            claimedAchievementIds = nextClaimed,
            lastActiveEpochMs = System.currentTimeMillis()
        )
        hasPendingCloudChanges = true
        _feedbackEvents.tryEmit(FeedbackEvent(SfxType.UPGRADE, haptic = true))
        val gemsWord = vmString(R.string.currency_gems, fallback = "Gemme")
        val shardsWord = vmString(R.string.currency_shards_short, fallback = "Fram.")
        val rewardText = buildList {
            if (achievement.gemReward > 0L) add("+${achievement.gemReward} $gemsWord")
            if (achievement.shardReward > 0.0) add("+${RpgGameCatalog.formatCompactNumber(achievement.shardReward)} $shardsWord")
        }.joinToString(" • ")
        val achTitle = vmString(achievement.titleRes, fallback = achievement.id)
        _toastEvents.tryEmit(
            vmString(
                R.string.toast_achievement_claimed,
                achTitle,
                rewardText,
                fallback = "$achTitle sbloccato! $rewardText"
            )
        )
        persistLocalSnapshot(markDirty = true)
        flushProgressToCloud(force = true)
    }

    fun claimAllAchievements(): ClaimAllReport {
        val profile = _workingProfile.value ?: return ClaimAllReport(0, 0, 0.0, 0L, 0.0)
        val claimedSet = profile.claimedAchievementIds.toMutableSet()
        var working = profile
        var totalGems = 0L
        var totalShards = 0.0
        var count = 0

        repeat(5) {
            var passCount = 0
            for (ach in AchievementCatalog.achievements) {
                if (claimedSet.size >= AchievementCatalog.MAX_CLAIMED_CAP) break
                if (ach.id in claimedSet) continue
                if (ach.progressExtractor(working) >= ach.target) {
                    claimedSet.add(ach.id)
                    totalGems += ach.gemReward
                    totalShards += ach.shardReward
                    working = working.copy(
                        gems = working.gems + ach.gemReward,
                        astralShards = SafeMath.sanitize(working.astralShards + ach.shardReward),
                        claimedAchievementIds = claimedSet.toList().distinct().take(AchievementCatalog.MAX_CLAIMED_CAP)
                    )
                    passCount++
                    count++
                }
            }
            if (passCount == 0) return@repeat
        }
        if (count == 0) {
            _toastEvents.tryEmit(vmString(R.string.toast_claim_all_none, fallback = "Nessuna ricompensa pronta da riscattare."))
            return ClaimAllReport(0, 0, 0.0, 0L, 0.0)
        }
        _workingProfile.value = working.copy(
            lastActiveEpochMs = System.currentTimeMillis()
        )
        hasPendingCloudChanges = true
        _feedbackEvents.tryEmit(FeedbackEvent(SfxType.ASCENSION, haptic = true, heavyHaptic = true))
        _toastEvents.tryEmit(
            vmString(
                R.string.toast_claim_all_achievements,
                count,
                totalGems,
                fallback = "Riscattati $count trofei: +$totalGems Gemme!"
            )
        )
        persistLocalSnapshot(markDirty = true)
        flushProgressToCloud(force = true)
        return ClaimAllReport(0, count, 0.0, totalGems, totalShards)
    }

    fun upgradeMasteryNode(nodeId: String) {
        val profile = _workingProfile.value ?: return
        val upgraded = MasteryCatalog.applyUpgrade(profile, nodeId) ?: return
        _workingProfile.value = upgraded.copy(lastActiveEpochMs = System.currentTimeMillis())
        hasPendingCloudChanges = true
        _feedbackEvents.tryEmit(FeedbackEvent(SfxType.UPGRADE, haptic = true))
        persistLocalSnapshot(markDirty = true)
        flushProgressToCloud(force = true)
    }

    fun respecMasteries() {
        val profile = _workingProfile.value ?: return
        val refunded = MasteryCatalog.investedShards(profile.talents)
        if (refunded <= 0.0 && profile.talents.isEmpty()) return
        _workingProfile.value = MasteryCatalog.respec(profile).copy(lastActiveEpochMs = System.currentTimeMillis())
        hasPendingCloudChanges = true
        _feedbackEvents.tryEmit(FeedbackEvent(SfxType.ASCENSION, haptic = true))
        _toastEvents.tryEmit(
            vmString(
                R.string.toast_mastery_respec,
                RpgGameCatalog.formatCompactNumber(refunded),
                fallback = "Maestrie azzerate! +${RpgGameCatalog.formatCompactNumber(refunded)} Frammenti rimborsati."
            )
        )
        persistLocalSnapshot(markDirty = true)
        flushProgressToCloud(force = true)
    }

    fun upgradeTalent(talent: TalentDef) {
        upgradeMasteryNode(talent.id)
    }

    fun performPrestige() {
        val profile = _workingProfile.value ?: return
        val stats = RpgGameCatalog.computeStats(profile, _equipment.value, currentWeeklyEventType())
        if (stats.prestigeShardsEarned <= 0.0) return

        val nextPrestige = profile.prestigeCount + 1L
        val draftOptions = BlessingCatalog.rollDraftOptions(
            currentRanks = profile.blessingRanks,
            seed = SkillLoadoutRules.stableDraftSeed(profile.userId, nextPrestige, profile.maxStage)
        )
        val updatedProfile = withMissionUpdate(
            profile.copy(
                stage = 1L,
                gold = 50.0,
                tapDamageLevel = 1L,
                critChanceLevel = 0L,
                goldBonusLevel = 0L,
                companions = mapOf("kaelen" to 1L),
                astralShards = SafeMath.sanitize(profile.astralShards + stats.prestigeShardsEarned),
                prestigeCount = nextPrestige,
                pendingBlessingDraft = draftOptions,
                lastActiveEpochMs = System.currentTimeMillis()
            ),
            MissionMetric.ASCEND,
            delta = 1.0
        )
        _workingProfile.value = updatedProfile
        hasPendingCloudChanges = true
        telemetry?.logFirstAscension(stats.prestigeShardsEarned)
        spawnEnemyForStage(1L, updatedProfile.prestigeCount, farmingMode = false)
        _feedbackEvents.tryEmit(FeedbackEvent(SfxType.ASCENSION, haptic = true, heavyHaptic = true, hitStop = true))
        _toastEvents.tryEmit(
            vmString(
                R.string.toast_ascension,
                RpgGameCatalog.formatCompactNumber(stats.prestigeShardsEarned),
                fallback = "Rinascita Astrale! +${RpgGameCatalog.formatCompactNumber(stats.prestigeShardsEarned)} Frammenti Astrali"
            )
        )
        persistLocalSnapshot(markDirty = true)
        flushProgressToCloud(force = true)
    }

    // --- DAILY / WEEKLY MISSIONS & STREAKS ---

    fun claimGeneratedMission(mission: GeneratedMission) {
        val profile = _workingProfile.value ?: return
        val now = System.currentTimeMillis()
        val synced = MissionEngine.syncPeriods(profile.missionState, profile, now)
        val claimedState = MissionEngine.claimMission(synced, mission, now) ?: return
        val nextProfile = profile.copy(
            gold = SafeMath.sanitize(profile.gold + mission.goldReward),
            gems = profile.gems + mission.gemReward,
            astralShards = SafeMath.sanitize(profile.astralShards + mission.shardReward),
            missionState = claimedState,
            lastActiveEpochMs = now
        )
        _workingProfile.value = nextProfile
        hasPendingCloudChanges = true
        checkAndFinishTutorialIfReady()
        telemetry?.logFirstMissionCompleted(mission.period.name)
        _feedbackEvents.tryEmit(FeedbackEvent(SfxType.UPGRADE, haptic = true))
        val goldWord = vmString(R.string.currency_gold, fallback = "Oro")
        val gemsWord = vmString(R.string.currency_gems, fallback = "Gemme")
        val shardsWord = vmString(R.string.currency_shards_short, fallback = "Fram.")
        val bonusText = buildList {
            add("+${RpgGameCatalog.formatCompactNumber(mission.goldReward)} $goldWord")
            add("+${mission.gemReward} $gemsWord")
            if (mission.shardReward > 0.0) add("+${RpgGameCatalog.formatCompactNumber(mission.shardReward)} $shardsWord")
        }.joinToString(" • ")
        val mTitle = if (mission.titleRes != 0) vmString(mission.titleRes, fallback = mission.title) else mission.title
        _toastEvents.tryEmit(
            vmString(R.string.toast_mission_completed, mTitle, bonusText, fallback = "${mission.title} completata! $bonusText")
        )
        persistLocalSnapshot(markDirty = true)
    }

    fun claimDailyAllClearBonus() {
        val profile = _workingProfile.value ?: return
        val now = System.currentTimeMillis()
        val synced = MissionEngine.syncPeriods(profile.missionState, profile, now)
        val missionGoldMult = MasteryCatalog.missionGoldMultiplier(profile.talents)
        val missionGemMult = MasteryCatalog.missionGemMultiplier(profile.talents)
        val dailyList = MissionEngine.generatePeriodMissions(
            MissionPeriod.DAILY,
            synced.dailyKey,
            synced.dailyAnchorStage,
            synced.dailyAnchorPrestige,
            rewardGoldMult = missionGoldMult,
            rewardGemMult = missionGemMult
        )
        val updatedState = MissionEngine.claimDailyAllClear(synced, dailyList) ?: return
        val (gold, gems, shards) = MissionEngine.dailyAllClearReward(
            synced.dailyAnchorStage,
            synced.dailyAnchorPrestige,
            rewardGoldMult = missionGoldMult,
            rewardGemMult = missionGemMult
        )
        _workingProfile.value = profile.copy(
            gold = SafeMath.sanitize(profile.gold + gold),
            gems = profile.gems + gems,
            astralShards = SafeMath.sanitize(profile.astralShards + shards),
            missionState = updatedState,
            lastActiveEpochMs = now
        )
        hasPendingCloudChanges = true
        _feedbackEvents.tryEmit(FeedbackEvent(SfxType.BOSS_DEFEATED, haptic = true, heavyHaptic = true))
        _toastEvents.tryEmit(
            vmString(
                R.string.toast_daily_all_clear,
                RpgGameCatalog.formatCompactNumber(gold),
                gems,
                fallback = "Bonus Giornaliero! +${RpgGameCatalog.formatCompactNumber(gold)} Oro • +$gems Gemme"
            )
        )
        persistLocalSnapshot(markDirty = true)
    }

    fun claimStreakMilestone(milestone: StreakMilestone) {
        val profile = _workingProfile.value ?: return
        val now = System.currentTimeMillis()
        val synced = MissionEngine.syncPeriods(profile.missionState, profile, now)
        if (synced.streakDays < milestone.days || milestone.days in synced.claimedStreakMilestones) return
        val gold = MissionEngine.streakRewardGold(milestone, synced.dailyAnchorStage, synced.dailyAnchorPrestige)
        _workingProfile.value = profile.copy(
            gold = SafeMath.sanitize(profile.gold + gold),
            gems = profile.gems + milestone.gemReward,
            astralShards = SafeMath.sanitize(profile.astralShards + milestone.shardReward),
            missionState = synced.copy(
                claimedStreakMilestones = synced.claimedStreakMilestones + milestone.days
            ),
            lastActiveEpochMs = now
        )
        hasPendingCloudChanges = true
        _feedbackEvents.tryEmit(FeedbackEvent(SfxType.ASCENSION, haptic = true, heavyHaptic = true))
        _toastEvents.tryEmit(
            vmString(R.string.toast_streak_milestone, milestone.days, milestone.gemReward, fallback = "Serie ${milestone.days} giorni! +${milestone.gemReward} Gemme")
        )
        persistLocalSnapshot(markDirty = true)
    }

    fun claimAllMissions(): ClaimAllReport {
        val profile = _workingProfile.value ?: return ClaimAllReport(0, 0, 0.0, 0L, 0.0)
        val now = System.currentTimeMillis()
        var mState = MissionEngine.syncPeriods(profile.missionState, profile, now)
        val missionGoldMult = MasteryCatalog.missionGoldMultiplier(profile.talents)
        val missionGemMult = MasteryCatalog.missionGemMultiplier(profile.talents)
        val dailyList = MissionEngine.generatePeriodMissions(
            MissionPeriod.DAILY,
            mState.dailyKey,
            mState.dailyAnchorStage,
            mState.dailyAnchorPrestige,
            rewardGoldMult = missionGoldMult,
            rewardGemMult = missionGemMult
        )
        val weeklyList = MissionEngine.generatePeriodMissions(
            MissionPeriod.WEEKLY,
            mState.weeklyKey,
            mState.weeklyAnchorStage,
            mState.weeklyAnchorPrestige,
            rewardGoldMult = missionGoldMult,
            rewardGemMult = missionGemMult
        )

        var totalGold = 0.0
        var totalGems = 0L
        var totalShards = 0.0
        var claimedCount = 0

        for (mission in dailyList + weeklyList) {
            val next = MissionEngine.claimMission(mState, mission, now)
            if (next != null) {
                mState = next
                totalGold += mission.goldReward
                totalGems += mission.gemReward
                totalShards += mission.shardReward
                claimedCount++
            }
        }

        val allClearNext = MissionEngine.claimDailyAllClear(mState, dailyList)
        if (allClearNext != null) {
            val (g, gem, sh) = MissionEngine.dailyAllClearReward(
                mState.dailyAnchorStage,
                mState.dailyAnchorPrestige,
                rewardGoldMult = missionGoldMult,
                rewardGemMult = missionGemMult
            )
            mState = allClearNext
            totalGold += g
            totalGems += gem
            totalShards += sh
            claimedCount++
        }

        while (true) {
            val readyStreak = MissionEngine.readyStreakMilestone(mState) ?: break
            val g = MissionEngine.streakRewardGold(readyStreak, mState.dailyAnchorStage, mState.dailyAnchorPrestige)
            mState = mState.copy(claimedStreakMilestones = mState.claimedStreakMilestones + readyStreak.days)
            totalGold += g
            totalGems += readyStreak.gemReward
            totalShards += readyStreak.shardReward
            claimedCount++
        }

        if (claimedCount == 0) {
            _toastEvents.tryEmit(vmString(R.string.toast_claim_all_none, fallback = "Nessuna ricompensa pronta da riscattare."))
            return ClaimAllReport(0, 0, 0.0, 0L, 0.0)
        }

        _workingProfile.value = profile.copy(
            gold = SafeMath.sanitize(profile.gold + totalGold),
            gems = profile.gems + totalGems,
            astralShards = SafeMath.sanitize(profile.astralShards + totalShards),
            missionState = mState,
            lastActiveEpochMs = now
        )
        hasPendingCloudChanges = true
        checkAndFinishTutorialIfReady()
        _feedbackEvents.tryEmit(FeedbackEvent(SfxType.BOSS_DEFEATED, haptic = true, heavyHaptic = true))
        _toastEvents.tryEmit(
            vmString(
                R.string.toast_claim_all_missions,
                claimedCount,
                RpgGameCatalog.formatCompactNumber(totalGold),
                totalGems,
                fallback = "Riscattate $claimedCount missioni: +${RpgGameCatalog.formatCompactNumber(totalGold)} Oro • +$totalGems Gemme!"
            )
        )
        persistLocalSnapshot(markDirty = true)
        flushProgressToCloud(force = true)
        return ClaimAllReport(claimedCount, 0, totalGold, totalGems, totalShards)
    }

    // --- ASYNC PVP: ARENA DEI CAMPIONI ---

    fun refreshPvpOpponents() {
        _pvpRefreshSeed.value = _pvpRefreshSeed.value + 1L
        _clockEpochMs.value = System.currentTimeMillis()
    }

    fun startPvpBattle(opponent: PvpOpponent) {
        val profile = _workingProfile.value ?: return
        val now = System.currentTimeMillis()
        val nextPvp = PvpRules.consumeCharge(profile.pvpState, now)
        if (nextPvp == null) {
            _toastEvents.tryEmit(vmString(R.string.toast_pvp_no_charges, fallback = "Nessuna sfida gratuita disponibile ora. Attendi la ricarica!"))
            return
        }
        val stats = RpgGameCatalog.computeStats(profile, _equipment.value, currentWeeklyEventType(now))
        val playerMaxHp = PvpRules.playerBattleMaxHp(
            stats = stats,
            maxStage = profile.maxStage,
            hpMultiplier = MasteryCatalog.pvpMaxHpBonusScale(profile.talents)
        )
        val startingShield = MasteryCatalog.pvpStartingShieldSec(profile.talents)
        _workingProfile.value = profile.copy(pvpState = nextPvp, lastActiveEpochMs = now)
        hasPendingCloudChanges = true
        persistLocalSnapshot(markDirty = true)

        _pvpBattleState.value = PvpBattleState(
            isActive = true,
            opponent = opponent,
            playerMaxHp = playerMaxHp,
            playerHp = playerMaxHp,
            opponentMaxHp = opponent.maxHp,
            opponentHp = opponent.maxHp,
            timeRemainingSec = PvpRules.MATCH_DURATION_SEC,
            ghostSkillCooldownSec = 7.5f,
            ghostTelegraphActive = false,
            playerShieldRemainingSec = startingShield,
            lastOutcome = null
        )
        _feedbackEvents.tryEmit(FeedbackEvent(SfxType.BOSS_DEFEATED, haptic = true))
    }

    private fun processPvpCombatTick() {
        val battle = _pvpBattleState.value
        val opponent = battle.opponent ?: return
        val profile = _workingProfile.value ?: return
        val now = System.currentTimeMillis()
        val stats = RpgGameCatalog.computeStats(profile, _equipment.value, currentWeeklyEventType(now))

        val updatedDurations = battle.skillRemainingSec.mapValues { (_, v) -> (v - 0.1f).coerceAtLeast(0f) }
        val updatedCooldowns = battle.skillCooldownSec.mapValues { (_, v) -> (v - 0.1f).coerceAtLeast(0f) }
        val nextShield = (battle.playerShieldRemainingSec - 0.1f).coerceAtLeast(0f)
        val nextSlow = (battle.enemySlowRemainingSec - 0.1f).coerceAtLeast(0f)

        val furyActive = (updatedDurations[ActiveSkill.CRIMSON_FURY] ?: 0f) > 0f
        val rallyActive = (updatedDurations[ActiveSkill.RALLY_HYMN] ?: 0f) > 0f
        val playerAutoDmg = SafeMath.sanitize(stats.partyDps * 0.1 * (if (furyActive) 2.0 else 1.0) * (if (rallyActive) 1.55 else 1.0))
        val newOppHp = (battle.opponentHp - playerAutoDmg).coerceAtLeast(0.0)

        val slowMult = if (nextSlow > 0f) 0.55 else 1.0
        var ghostDmgThisTick = SafeMath.sanitize(opponent.dps * 0.1 * slowMult)
        var nextGhostCd = battle.ghostSkillCooldownSec - (if (nextSlow > 0f) 0.055f else 0.1f)
        var nextTelegraph = battle.ghostTelegraphActive
        var floating = battle.floatingDamages.filter { now - it.createdAtMs < 850L }

        if (nextGhostCd <= 1.8f && nextGhostCd > 0f) {
            nextTelegraph = true
        }
        if (nextGhostCd <= 0f) {
            ghostDmgThisTick += opponent.skillBurstDamage
            nextGhostCd = 8.5f
            nextTelegraph = false
            floating = floating.takeLast(6) + FloatingDamage(
                id = damageIdGen.getAndIncrement(),
                amount = opponent.skillBurstDamage * (if (nextShield > 0f) 0.35 else 1.0),
                isCrit = false,
                offsetXFraction = 0.22f,
                offsetYFraction = 0.42f,
                createdAtMs = now,
                customLabel = if (nextShield > 0f) vmString(R.string.pvp_callout_blocked, fallback = "PARATO!") else vmString(R.string.pvp_callout_enemy_hit, fallback = "COLPO NEMICO")
            )
        }
        if (nextShield > 0f) {
            ghostDmgThisTick *= 0.35
        }
        val newPlayerHp = (battle.playerHp - ghostDmgThisTick).coerceAtLeast(0.0)
        val newTime = (battle.timeRemainingSec - 0.1f).coerceAtLeast(0f)

        when {
            newOppHp <= 0.0 -> finishPvpBattle(
                battle.copy(opponentHp = 0.0, playerHp = newPlayerHp, timeRemainingSec = newTime),
                victory = true,
                reason = vmString(R.string.pvp_reason_ko, fallback = "KO dell'avversario!")
            )
            newPlayerHp <= 0.0 -> finishPvpBattle(
                battle.copy(opponentHp = newOppHp, playerHp = 0.0, timeRemainingSec = newTime),
                victory = false,
                reason = vmString(R.string.pvp_reason_defeated, fallback = "Sconfitto in duello!")
            )
            newTime <= 0f -> {
                val pPct = newPlayerHp / battle.playerMaxHp.coerceAtLeast(1.0)
                val oPct = newOppHp / battle.opponentMaxHp.coerceAtLeast(1.0)
                val won = pPct >= oPct
                val pInt = (pPct * 100).toInt()
                val oInt = (oPct * 100).toInt()
                finishPvpBattle(
                    battle.copy(opponentHp = newOppHp, playerHp = newPlayerHp, timeRemainingSec = 0f),
                    victory = won,
                    reason = if (won) vmString(R.string.pvp_reason_points_win, pInt, oInt, fallback = "Vittoria ai punti ($pInt% vs $oInt%)")
                    else vmString(R.string.pvp_reason_timeout_loss, pInt, oInt, fallback = "Tempo scaduto ($pInt% vs $oInt%)")
                )
            }
            else -> _pvpBattleState.value = battle.copy(
                playerHp = newPlayerHp,
                opponentHp = newOppHp,
                timeRemainingSec = newTime,
                ghostSkillCooldownSec = nextGhostCd,
                ghostTelegraphActive = nextTelegraph,
                playerShieldRemainingSec = nextShield,
                enemySlowRemainingSec = nextSlow,
                floatingDamages = floating,
                skillRemainingSec = updatedDurations,
                skillCooldownSec = updatedCooldowns
            )
        }
    }

    fun onPvpTapAttack() = executePvpStrike(isSwipe = false, angleDeg = Random.nextFloat() * 70f - 35f)
    fun onPvpSwipeSlash(angleDeg: Float) = executePvpStrike(isSwipe = true, angleDeg = angleDeg)

    private fun executePvpStrike(isSwipe: Boolean, angleDeg: Float) {
        val battle = _pvpBattleState.value
        if (!battle.isActive || battle.opponent == null) return
        val profile = _workingProfile.value ?: return
        val now = System.currentTimeMillis()
        val stats = RpgGameCatalog.computeStats(profile, _equipment.value, currentWeeklyEventType(now))

        val furyActive = (battle.skillRemainingSec[ActiveSkill.CRIMSON_FURY] ?: 0f) > 0f
        val effectiveCrit = (stats.critChancePct + if (furyActive) 35.0 else 0.0).coerceAtMost(95.0)
        val isCounter = isSwipe && battle.ghostTelegraphActive
        val isCrit = isCounter || (Random.nextDouble(0.0, 100.0) < effectiveCrit)
        val swipeMult = when {
            isCounter -> 2.8
            isSwipe -> 1.5
            else -> 1.0
        }
        val dmg = SafeMath.sanitize(stats.tapDamage * swipeMult * (if (isCrit) stats.critMultiplier else 1.0), min = 1.0)
        val newOppHp = (battle.opponentHp - dmg).coerceAtLeast(0.0)

        var updatedProfile = withMissionUpdate(profile, MissionMetric.ACTIVE_TAPS, delta = 1.0)
        if (isCrit) updatedProfile = withMissionUpdate(updatedProfile, MissionMetric.CRIT_TAPS, delta = 1.0)
        _workingProfile.value = updatedProfile

        val pvpCounterDmg = RpgGameCatalog.formatCompactNumber(dmg)
        val popup = FloatingDamage(
            id = damageIdGen.getAndIncrement(),
            amount = dmg,
            isCrit = isCrit,
            offsetXFraction = Random.nextFloat() * 0.35f + 0.35f,
            offsetYFraction = Random.nextFloat() * 0.25f + 0.22f,
            createdAtMs = now,
            customLabel = if (isCounter) vmString(R.string.combat_counter_hit, pvpCounterDmg, fallback = "CONTRATTACCO! -$pvpCounterDmg") else null
        )

        _feedbackEvents.tryEmit(FeedbackEvent(if (isCrit) SfxType.CRIT_HIT else SfxType.NORMAL_HIT, haptic = isCrit, heavyHaptic = isCounter))

        val nextBattle = battle.copy(
            opponentHp = newOppHp,
            hitPulseToken = battle.hitPulseToken + 1L,
            heavyHitToken = if (isCrit || isCounter) battle.heavyHitToken + 1L else battle.heavyHitToken,
            lastSlashAngleDeg = angleDeg,
            ghostTelegraphActive = if (isCounter) false else battle.ghostTelegraphActive,
            ghostSkillCooldownSec = if (isCounter) 9.0f else battle.ghostSkillCooldownSec,
            floatingDamages = battle.floatingDamages.takeLast(6) + popup
        )
        if (newOppHp <= 0.0) {
            finishPvpBattle(nextBattle, victory = true, reason = vmString(R.string.pvp_reason_ko, fallback = "KO dell'avversario!"))
        } else {
            _pvpBattleState.value = nextBattle
        }
    }

    fun triggerPvpSkill(skill: ActiveSkill) {
        val battle = _pvpBattleState.value
        if (!battle.isActive || battle.opponent == null) return
        if ((battle.skillCooldownSec[skill] ?: 0f) > 0f) return
        val profile = _workingProfile.value ?: return
        if (!SkillLoadoutRules.isUnlocked(skill.name, profile.maxStage, profile.prestigeCount)) return
        val stats = RpgGameCatalog.computeStats(profile, _equipment.value, currentWeeklyEventType())

        _workingProfile.value = withMissionUpdate(profile, MissionMetric.USE_SKILLS, delta = 1.0)

        val nextCd = battle.skillCooldownSec.toMutableMap().apply {
            this[skill] = (skill.cooldownSec * stats.skillCooldownScale).toFloat().coerceAtLeast(2f)
        }
        val nextDur = battle.skillRemainingSec.toMutableMap().apply {
            if (skill.durationSec > 0) this[skill] = skill.durationSec.toFloat()
        }

        when (skill) {
            ActiveSkill.SOLAR_SLASH -> {
                val burst = SafeMath.sanitize(stats.tapDamage * 12.0 * (stats.solarSlashMultiplier / 15.0), min = 20.0)
                val newOppHp = (battle.opponentHp - burst).coerceAtLeast(0.0)
                val popup = FloatingDamage(
                    id = damageIdGen.getAndIncrement(),
                    amount = burst,
                    isCrit = true,
                    offsetXFraction = 0.5f,
                    offsetYFraction = 0.25f,
                    createdAtMs = System.currentTimeMillis()
                )
                _feedbackEvents.tryEmit(FeedbackEvent(SfxType.CRIT_HIT, haptic = true, heavyHaptic = true, hitStop = true))
                val updated = battle.copy(
                    opponentHp = newOppHp,
                    hitPulseToken = battle.hitPulseToken + 1L,
                    heavyHitToken = battle.heavyHitToken + 1L,
                    floatingDamages = battle.floatingDamages.takeLast(6) + popup,
                    skillCooldownSec = nextCd,
                    skillRemainingSec = nextDur
                )
                if (newOppHp <= 0.0) finishPvpBattle(updated, victory = true, reason = vmString(R.string.pvp_reason_solar_ko, fallback = "KO con Fendente Solare!"))
                else _pvpBattleState.value = updated
            }
            ActiveSkill.CRIMSON_FURY -> {
                _feedbackEvents.tryEmit(FeedbackEvent(SfxType.UPGRADE, haptic = true))
                _pvpBattleState.value = battle.copy(skillCooldownSec = nextCd, skillRemainingSec = nextDur)
            }
            ActiveSkill.GOLD_RAIN -> {
                _feedbackEvents.tryEmit(FeedbackEvent(SfxType.UPGRADE, haptic = true))
                _pvpBattleState.value = battle.copy(
                    playerShieldRemainingSec = maxOf(battle.playerShieldRemainingSec, 6.0f),
                    skillCooldownSec = nextCd,
                    skillRemainingSec = nextDur
                )
            }
            ActiveSkill.AEGIS_WARD -> {
                _feedbackEvents.tryEmit(FeedbackEvent(SfxType.UPGRADE, haptic = true))
                _pvpBattleState.value = battle.copy(
                    playerShieldRemainingSec = maxOf(battle.playerShieldRemainingSec, 7.0f),
                    skillCooldownSec = nextCd,
                    skillRemainingSec = nextDur
                )
            }
            ActiveSkill.RALLY_HYMN -> {
                val heal = battle.playerMaxHp * 0.10
                val nextHp = (battle.playerHp + heal).coerceAtMost(battle.playerMaxHp)
                _feedbackEvents.tryEmit(FeedbackEvent(SfxType.UPGRADE, haptic = true))
                _pvpBattleState.value = battle.copy(
                    playerHp = nextHp,
                    skillCooldownSec = nextCd,
                    skillRemainingSec = nextDur
                )
            }
            ActiveSkill.SOUL_EXECUTE -> {
                val hpFrac = (battle.opponentHp / battle.opponentMaxHp.coerceAtLeast(1.0)).coerceIn(0.0, 1.0)
                val mult = SkillLoadoutRules.executeMultiplier(hpFrac, isPvp = true, extraExecuteBonus = stats.executeDamageBonusFraction)
                val burst = SafeMath.sanitize(stats.tapDamage * mult, min = 20.0)
                val newOppHp = (battle.opponentHp - burst).coerceAtLeast(0.0)
                val popup = FloatingDamage(
                    id = damageIdGen.getAndIncrement(),
                    amount = burst,
                    isCrit = true,
                    offsetXFraction = 0.5f,
                    offsetYFraction = 0.22f,
                    createdAtMs = System.currentTimeMillis(),
                    customLabel = if (hpFrac < 0.35) vmString(R.string.skill_execute_callout, RpgGameCatalog.formatCompactNumber(burst), fallback = "ESECUZIONE!") else null
                )
                _feedbackEvents.tryEmit(FeedbackEvent(SfxType.CRIT_HIT, haptic = true, heavyHaptic = true, hitStop = true))
                val updated = battle.copy(
                    opponentHp = newOppHp,
                    hitPulseToken = battle.hitPulseToken + 1L,
                    heavyHitToken = battle.heavyHitToken + 1L,
                    floatingDamages = battle.floatingDamages.takeLast(6) + popup,
                    skillCooldownSec = nextCd,
                    skillRemainingSec = nextDur
                )
                if (newOppHp <= 0.0) finishPvpBattle(updated, victory = true, reason = vmString(R.string.pvp_reason_ko, fallback = "KO dell'avversario!"))
                else _pvpBattleState.value = updated
            }
            ActiveSkill.CHRONO_FROST -> {
                _feedbackEvents.tryEmit(FeedbackEvent(SfxType.UPGRADE, haptic = true))
                _pvpBattleState.value = battle.copy(
                    enemySlowRemainingSec = maxOf(battle.enemySlowRemainingSec, 7.0f),
                    skillCooldownSec = nextCd,
                    skillRemainingSec = nextDur
                )
            }
        }
    }

    fun forfeitPvpBattle() {
        val battle = _pvpBattleState.value
        if (!battle.isActive || battle.opponent == null) return
        finishPvpBattle(battle, victory = false, reason = vmString(R.string.pvp_reason_forfeit, fallback = "Ritiro dal duello"))
    }

    fun dismissPvpOutcome() {
        _pvpBattleState.value = PvpBattleState()
    }

    private fun finishPvpBattle(battle: PvpBattleState, victory: Boolean, reason: String) {
        val opponent = battle.opponent ?: return
        val profile = _workingProfile.value ?: return
        val oldLeague = profile.pvpState.league
        val now = System.currentTimeMillis()
        val (updatedPvp, deltaPts, goldEarned) = PvpRules.applyBattleResult(
            state = profile.pvpState,
            opponent = opponent,
            victory = victory,
            maxStage = profile.maxStage,
            prestigeCount = profile.prestigeCount
        )
        val isArenaFury = currentWeeklyEventType(now) == WeeklyEventType.ARENA_FURY
        val finalGoldEarned = if (isArenaFury) SafeMath.sanitize(goldEarned * 1.50, min = 10.0) else goldEarned
        val finalDeltaPts: Long
        val finalPvpState: PvpState
        if (isArenaFury && victory) {
            val bonusPts = (deltaPts * 0.25).toLong().coerceAtLeast(1L)
            val maxPts = PvpRules.maxPlausibleArenaPoints(profile.maxStage, profile.prestigeCount)
            val targetPts = (updatedPvp.arenaPoints + bonusPts).coerceIn(0L, maxPts)
            finalDeltaPts = targetPts - profile.pvpState.arenaPoints
            finalPvpState = updatedPvp.copy(arenaPoints = targetPts)
        } else {
            finalDeltaPts = deltaPts
            finalPvpState = updatedPvp
        }

        val gemsEarned = if (victory) opponent.tier.gemReward else 0L
        var mState = MissionEngine.syncPeriods(profile.missionState, profile, now)
        mState = MissionEngine.recordProgress(mState, MissionMetric.PLAY_PVP, delta = 1.0)
        if (victory) {
            mState = MissionEngine.recordProgress(mState, MissionMetric.WIN_PVP, delta = 1.0)
        }
        val nextProfile = profile.copy(
            gold = SafeMath.sanitize(profile.gold + finalGoldEarned),
            gems = profile.gems + gemsEarned,
            pvpState = finalPvpState,
            missionState = mState,
            lastActiveEpochMs = now
        )
        _workingProfile.value = nextProfile
        hasPendingCloudChanges = true
        checkAndFinishTutorialIfReady()
        telemetry?.logFirstPvpBattle(victory)

        val pPct = (battle.playerHp / battle.playerMaxHp.coerceAtLeast(1.0)).toFloat().coerceIn(0f, 1f)
        val oPct = (battle.opponentHp / battle.opponentMaxHp.coerceAtLeast(1.0)).toFloat().coerceIn(0f, 1f)
        _pvpBattleState.value = battle.copy(
            isActive = false,
            lastOutcome = PvpBattleOutcome(
                opponent = opponent,
                victory = victory,
                reason = reason,
                deltaPoints = finalDeltaPts,
                newArenaPoints = finalPvpState.arenaPoints,
                goldEarned = finalGoldEarned,
                gemsEarned = gemsEarned,
                playerHpPct = pPct,
                opponentHpPct = oPct
            )
        )
        _feedbackEvents.tryEmit(
            FeedbackEvent(
                if (victory) SfxType.BOSS_DEFEATED else SfxType.ENEMY_DEATH,
                haptic = victory,
                heavyHaptic = victory
            )
        )
        persistLocalSnapshot(markDirty = true)
        if (finalPvpState.league != oldLeague) {
            val lName = vmString(finalPvpState.league.nameRes, fallback = finalPvpState.league.displayName)
            _toastEvents.tryEmit(vmString(R.string.toast_pvp_league_reached, lName, fallback = "Lega raggiunta: ${finalPvpState.league.displayName}!"))
            flushProgressToCloud(force = true)
        }
    }

    fun claimPvpSeasonReward() {
        val profile = _workingProfile.value ?: return
        val now = System.currentTimeMillis()
        val synced = PvpRules.syncState(profile.pvpState, now)
        if (!PvpRules.hasSeasonReward(synced)) return
        val (gold, gems, shards) = PvpRules.seasonRewardForPoints(
            synced.pendingSeasonRewardPoints,
            profile.maxStage,
            profile.prestigeCount
        )
        _workingProfile.value = profile.copy(
            gold = SafeMath.sanitize(profile.gold + gold),
            gems = profile.gems + gems,
            astralShards = SafeMath.sanitize(profile.astralShards + shards),
            pvpState = synced.copy(lastClaimedSeasonKey = synced.pendingSeasonRewardKey),
            lastActiveEpochMs = now
        )
        hasPendingCloudChanges = true
        _feedbackEvents.tryEmit(FeedbackEvent(SfxType.ASCENSION, haptic = true, heavyHaptic = true))
        _toastEvents.tryEmit(
            vmString(
                R.string.toast_pvp_season_reward,
                gems,
                RpgGameCatalog.formatCompactNumber(gold),
                fallback = "Ricompensa di Stagione! +$gems Gemme • +${RpgGameCatalog.formatCompactNumber(gold)} Oro"
            )
        )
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
        _toastEvents.tryEmit(vmString(R.string.toast_identity_updated, fallback = "Identità eroica aggiornata!"))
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
            localSavedAtEpochMs = now,
            guestPlaySeconds = _guestPlaySeconds.value,
            guestLinkPromptDismissed = _guestLinkPromptDismissed.value,
            economyVersion = localEconomyVersion
        )
        localSaveStore.save(snap)
        if (isGuest) {
            _syncStatus.value = SyncStatus.GUEST
        } else if (markDirty && _syncStatus.value == SyncStatus.SYNCED) {
            _syncStatus.value = SyncStatus.LOCAL_PENDING
        }
    }

    fun flushProgressToCloud(force: Boolean = false) {
        if (isGuest) {
            _syncStatus.value = SyncStatus.GUEST
            persistLocalSnapshot(markDirty = false)
            return
        }
        val profile = _workingProfile.value ?: return
        val now = System.currentTimeMillis()
        if (!force && (!hasPendingCloudChanges || now - lastCloudSyncEpochMs < CLOUD_SYNC_INTERVAL_MS)) {
            return
        }
        val equipSnapshot = _equipment.value
        val stats = RpgGameCatalog.computeStats(profile, equipSnapshot, currentWeeklyEventType(now))
        val equippedSummary = RpgGameCatalog.effectiveEquippedBySlot(equipSnapshot).values
            .joinToString(" • ") { it.name }
            .take(120)
        val companionSummary = RpgGameCatalog.companions
            .filter { (profile.companions[it.id] ?: 0L) > 0L }
            .joinToString(", ") { it.name }
            .take(120)

        if (repository == null) {
            _syncStatus.value = SyncStatus.OFFLINE
            persistLocalSnapshot(markDirty = true)
            return
        }
        viewModelScope.launch {
            _isSaving.value = true
            _syncStatus.value = SyncStatus.SYNCING
            val result = repository.saveProgressSnapshot(
                profile = profile,
                totalPower = stats.totalPower,
                tapDamage = stats.tapDamage,
                partyDps = stats.partyDps,
                critChancePct = stats.critChancePct,
                equippedSummary = equippedSummary,
                companionSummary = companionSummary
            )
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

    fun claimLoginReward() {
        val profile = _workingProfile.value ?: return
        val todayKey = LoginCalendarCatalog.todayDateKey()
        if (profile.lastLoginDateKey == todayKey) {
            _toastEvents.tryEmit(vmString(R.string.toast_login_already_claimed, fallback = "Hai già riscosso il premio di oggi!"))
            return
        }
        val nextStreak = if (profile.lastLoginDateKey.isNotBlank()) {
            profile.loginStreakCount + 1L
        } else {
            1L
        }
        val dayIndex = ((nextStreak - 1L) % 7L).toInt() + 1
        val reward = LoginCalendarCatalog.rewards.firstOrNull { it.dayIndex == dayIndex } ?: LoginCalendarCatalog.rewards.first()

        val nextGems = profile.gems + reward.gems
        val nextShards = SafeMath.sanitize(profile.astralShards + reward.astralShards)
        val nextGold = SafeMath.sanitize(profile.gold + reward.gold)
        val newLore = LoreCatalog.checkUnlocks(profile.maxStage, profile.prestigeCount, profile.unlockedLoreIds)

        _workingProfile.value = profile.copy(
            gems = nextGems,
            astralShards = nextShards,
            gold = nextGold,
            lastLoginDateKey = todayKey,
            loginStreakCount = nextStreak,
            lastClaimedLoginDay = dayIndex.toLong(),
            unlockedLoreIds = newLore,
            lastActiveEpochMs = System.currentTimeMillis()
        )
        if (reward.rewardRarity != null) {
            val rolled = RpgGameCatalog.rollEquipment(
                userId = currentUserId,
                maxStage = profile.maxStage,
                mythicForge = false,
                useEnglish = isEnglishUi()
            ).copy(id = "login_${UUID.randomUUID()}", rarity = reward.rewardRarity.name)
            _equipment.value = listOf(rolled) + _equipment.value
        }
        persistLocalSnapshot(markDirty = true)
        _toastEvents.tryEmit(vmString(R.string.toast_login_claimed, fallback = "Premio del Giorno riscosso con successo!"))
    }

    fun fuseEquipmentItems(itemIds: List<String>) {
        if (itemIds.size != 3) return
        val items = _equipment.value
        val targets = items.filter { it.id in itemIds && !it.equipped }
        if (targets.size != 3) return
        val firstRarity = targets[0].rarity
        if (targets.any { it.rarity != firstRarity }) return
        val rarityEnum = Rarity.fromRaw(firstRarity)
        if (rarityEnum == Rarity.LEGENDARY) return

        val nextRarity = when (rarityEnum) {
            Rarity.COMMON -> Rarity.RARE
            Rarity.RARE -> Rarity.EPIC
            Rarity.EPIC -> Rarity.LEGENDARY
            Rarity.LEGENDARY -> Rarity.LEGENDARY
        }

        val profile = _workingProfile.value ?: return
        val fused = RpgGameCatalog.rollEquipment(
            userId = currentUserId,
            maxStage = profile.maxStage,
            mythicForge = false,
            useEnglish = isEnglishUi()
        ).copy(
            id = "fused_${UUID.randomUUID()}",
            rarity = nextRarity.name,
            equipped = false
        )

        val remaining = items.filterNot { it.id in itemIds }
        _equipment.value = listOf(fused) + remaining
        persistLocalSnapshot(markDirty = true)
        _toastEvents.tryEmit(vmString(R.string.toast_fusion_success, fallback = "Fusione riuscita! Ottenuto oggetto superiore."))
    }

    fun challengeEndlessTowerFloor(floor: Long) {
        val profile = _workingProfile.value ?: return
        if (profile.endlessTowerFloor >= floor) {
            _toastEvents.tryEmit(vmString(R.string.toast_tower_already_cleared, fallback = "Piano già completato!"))
            return
        }
        val goldReward = EndlessTowerCatalog.floorGoldReward(floor)
        val gemReward = EndlessTowerCatalog.floorGemReward(floor)
        val shardReward = EndlessTowerCatalog.floorShardReward(floor)

        val nextGold = SafeMath.sanitize(profile.gold + goldReward)
        val nextGems = profile.gems + gemReward
        val nextShards = SafeMath.sanitize(profile.astralShards + shardReward)
        val newUnlockedLore = LoreCatalog.checkUnlocks(profile.maxStage, profile.prestigeCount, profile.unlockedLoreIds)

        _workingProfile.value = profile.copy(
            gold = nextGold,
            gems = nextGems,
            astralShards = nextShards,
            endlessTowerFloor = floor,
            unlockedLoreIds = newUnlockedLore,
            lastActiveEpochMs = System.currentTimeMillis()
        )
        persistLocalSnapshot(markDirty = true)
        _toastEvents.tryEmit(vmString(R.string.toast_tower_victory, fallback = "Vittoria nella Torre Infinita!"))
    }

    fun exportSaveJson(): String? {
        return localSaveStore.exportSnapshotJson(currentUserId)
    }

    fun importSaveJson(json: String): Boolean {
        val success = localSaveStore.importSnapshotJson(json, currentUserId)
        if (success) {
            val loaded = localSaveStore.load(currentUserId)
            if (loaded != null) {
                val stageRescale = RpgGameCatalog.checkAndRescaleBlockedProfile(
                    profile = loaded.profile,
                    equipment = loaded.equipment
                )
                val finalProfile = if (stageRescale.wasRescaled) {
                    val statsBefore = RpgGameCatalog.computeStats(loaded.profile, loaded.equipment)
                    val statsAfter = RpgGameCatalog.computeStats(stageRescale.updatedProfile, loaded.equipment)
                    _stageRescaleReport.value = StageRescaleReport(
                        stageBefore = stageRescale.stageBefore,
                        stageAfter = stageRescale.stageAfter,
                        killTimeBeforeSec = stageRescale.killTimeBeforeSec,
                        killTimeAfterSec = stageRescale.killTimeAfterSec,
                        gemsGranted = stageRescale.gemsGranted,
                        shardsGranted = stageRescale.shardsGranted,
                        powerBefore = statsBefore.totalPower,
                        powerAfter = statsAfter.totalPower
                    )
                    hasPendingCloudChanges = true
                    stageRescale.updatedProfile
                } else {
                    loaded.profile
                }
                _workingProfile.value = finalProfile
                _equipment.value = loaded.equipment
                spawnEnemyForStage(finalProfile.stage, finalProfile.prestigeCount, farmingMode = false)
                persistLocalSnapshot(markDirty = true)
                flushProgressToCloud(force = true)
                _toastEvents.tryEmit(vmString(R.string.toast_backup_imported, fallback = "Salvataggio importato con successo!"))
            }
        }
        return success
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
        const val GUEST_LINK_PROMPT_SECONDS = 180L // 3 minutes of active guest gameplay
    }
}
