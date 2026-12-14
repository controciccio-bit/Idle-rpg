package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.CompanionDef
import com.example.data.model.ComputedStats
import com.example.data.model.EquipmentItem
import com.example.data.model.HeroClass
import com.example.data.model.LeaderboardEntry
import com.example.data.model.PlayerProfile
import com.example.data.model.QuestDef
import com.example.data.model.Rarity
import com.example.data.model.RpgGameCatalog
import com.example.data.model.TalentDef
import com.example.data.repository.RpgRepository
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
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.roundToLong
import kotlin.random.Random

class RpgViewModel(
    private val repository: RpgRepository,
    private val currentUserId: String,
    private val defaultDisplayName: String
) : ViewModel() {

    private val _workingProfile = MutableStateFlow<PlayerProfile?>(null)
    private val _equipment = MutableStateFlow<List<EquipmentItem>>(emptyList())
    private val _leaderboard = MutableStateFlow<List<LeaderboardEntry>>(emptyList())
    private val _initError = MutableStateFlow<String?>(null)
    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _combatState = MutableStateFlow(CombatState())
    val combatState: StateFlow<CombatState> = _combatState.asStateFlow()

    private val _offlineReport = MutableStateFlow<OfflineEarningsReport?>(null)
    val offlineReport: StateFlow<OfflineEarningsReport?> = _offlineReport.asStateFlow()

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastEvents = _toastEvents.asSharedFlow()

    private val damageIdGen = AtomicLong(1L)
    private var hasInitializedProfile = false
    private var hasDirtyChanges = false
    private var combatLoopJob: Job? = null

    val uiState: StateFlow<UiState<RpgDashboardData>> = combine(
        _workingProfile,
        _equipment,
        _leaderboard,
        _initError
    ) { profile, equip, lb, err ->
        when {
            err != null && profile == null -> UiState.Error(err)
            profile == null -> UiState.Loading
            else -> {
                val stats = RpgGameCatalog.computeStats(profile, equip)
                UiState.Success(
                    RpgDashboardData(
                        profile = profile,
                        stats = stats,
                        equipment = equip,
                        leaderboard = lb
                    )
                )
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = UiState.Loading
    )

    init {
        bootstrapPlayer()
    }

    private fun bootstrapPlayer() {
        viewModelScope.launch {
            val initResult = repository.ensurePlayerProfile(currentUserId, defaultDisplayName)
            if (initResult.isFailure) {
                _initError.value = initResult.exceptionOrNull()?.localizedMessage
                    ?: "Impossibile caricare il profilo dal cloud."
                return@launch
            }
            observeCloudStreams()
        }
    }

    private fun observeCloudStreams() {
        // Profile stream (initializes workingProfile once to keep 10-FPS combat smooth)
        viewModelScope.launch {
            repository.observePlayerProfile(currentUserId)
                .map<PlayerProfile?, Result<PlayerProfile?>> { Result.success(it) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    Log.w(TAG, "Profile stream error", rootError)
                    emit(Result.failure(rootError))
                }
                .collect { result ->
                    result.onSuccess { remoteProfile ->
                        if (remoteProfile != null && !hasInitializedProfile) {
                            hasInitializedProfile = true
                            val withOffline = applyOfflineEarningsIfEligible(remoteProfile)
                            _workingProfile.value = withOffline
                            spawnEnemyForStage(withOffline.stage, farmingMode = false)
                            startCombatLoop()
                        }
                    }.onFailure { err ->
                        if (_workingProfile.value == null) {
                            _initError.value = err.message ?: "Errore di connessione al profilo."
                        }
                    }
                }
        }

        // Equipment inventory stream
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
                    _equipment.value = items
                }
        }

        // Global leaderboard stream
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
            return profile
        }
        val cappedSeconds = ((now - lastActive) / 1000L).coerceIn(0L, 12L * 3600L)
        val stats = RpgGameCatalog.computeStats(profile, _equipment.value)
        val enemy = RpgGameCatalog.enemyForStage(profile.stage)
        val effectiveDps = stats.partyDps.toDouble().coerceAtLeast(1.0)
        val secondsPerKill = (enemy.maxHp.toDouble() / effectiveDps).coerceAtLeast(1.2)
        val monstersDefeated = (cappedSeconds / secondsPerKill).toLong().coerceAtLeast(1L)
        val goldEarned = (monstersDefeated * enemy.goldReward * stats.goldMultiplier * 0.65)
            .roundToLong()
            .coerceAtLeast(10L)

        _offlineReport.value = OfflineEarningsReport(
            elapsedMinutes = (cappedSeconds / 60L).coerceAtLeast(1L),
            goldEarned = goldEarned,
            monstersDefeated = monstersDefeated
        )
        hasDirtyChanges = true
        return profile.copy(
            gold = profile.gold + goldEarned,
            monstersSlain = profile.monstersSlain + monstersDefeated,
            lastActiveEpochMs = now
        )
    }

    fun dismissOfflineReport() {
        _offlineReport.value = null
        flushProgressToCloud()
    }

    private fun spawnEnemyForStage(stage: Long, farmingMode: Boolean) {
        val enemy = RpgGameCatalog.enemyForStage(stage)
        _combatState.update { current ->
            current.copy(
                enemy = enemy,
                currentHp = enemy.maxHp,
                bossTimerRemainingSec = 30f,
                bossTimerMaxSec = 30f,
                isFarmingMode = farmingMode,
                bossTelegraphActive = false,
                bossTelegraphProgress = 0f,
                bossTelegraphCooldownSec = 5.5f
            )
        }
    }

    private fun startCombatLoop() {
        combatLoopJob?.cancel()
        combatLoopJob = viewModelScope.launch {
            var tickCounter = 0
            while (isActive) {
                delay(100L)
                tickCounter++
                processCombatTick()
                if (tickCounter % 80 == 0 && hasDirtyChanges) {
                    flushProgressToCloud()
                }
            }
        }
    }

    private fun processCombatTick() {
        val profile = _workingProfile.value ?: return
        val stats = RpgGameCatalog.computeStats(profile, _equipment.value)
        val now = System.currentTimeMillis()
        val combat = _combatState.value

        // Update skill active durations & cooldowns
        val updatedDurations = combat.skillRemainingSec.mapValues { (_, v) -> (v - 0.1f).coerceAtLeast(0f) }
        val updatedCooldowns = combat.skillCooldownSec.mapValues { (_, v) -> (v - 0.1f).coerceAtLeast(0f) }

        val furyActive = (updatedDurations[ActiveSkill.CRIMSON_FURY] ?: 0f) > 0f
        val dpsScale = if (furyActive) 2.0 else 1.0
        val bossScale = if (combat.enemy.isBoss) stats.bossDamageMultiplier else 1.0
        val tickDamage = ((stats.partyDps * 0.1) * dpsScale * bossScale).roundToLong().coerceAtLeast(1L)

        var newHp = combat.currentHp - tickDamage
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

        if (newHp <= 0L) {
            handleEnemyDefeated(
                profile = profile,
                stats = stats,
                combat = combat.copy(
                    floatingDamages = prunedFloating,
                    skillRemainingSec = updatedDurations,
                    skillCooldownSec = updatedCooldowns,
                    comboCount = nextComboCount
                ),
                furyActive = furyActive
            )
        } else if (combat.enemy.isBoss && newBossTimer <= 0f) {
            // Boss timer expired -> safely retreat 1 stage into farm mode
            val safeFarmStage = (profile.stage - 1L).coerceAtLeast(1L)
            _workingProfile.value = profile.copy(stage = safeFarmStage)
            hasDirtyChanges = true
            val farmEnemy = RpgGameCatalog.enemyForStage(safeFarmStage)
            _combatState.value = combat.copy(
                enemy = farmEnemy,
                currentHp = farmEnemy.maxHp,
                bossTimerRemainingSec = 30f,
                isFarmingMode = true,
                bossTelegraphActive = false,
                bossTelegraphProgress = 0f,
                bossTelegraphCooldownSec = 6f,
                comboCount = nextComboCount,
                floatingDamages = prunedFloating,
                skillRemainingSec = updatedDurations,
                skillCooldownSec = updatedCooldowns
            )
            _toastEvents.tryEmit("Tempo scaduto! Modalità Farm allo Stage $safeFarmStage")
        } else {
            _combatState.value = combat.copy(
                currentHp = newHp,
                bossTimerRemainingSec = newBossTimer,
                bossTelegraphActive = nextTelegraphActive,
                bossTelegraphProgress = nextTelegraphProgress,
                bossTelegraphCooldownSec = nextTelegraphCooldown,
                comboCount = nextComboCount,
                floatingDamages = prunedFloating,
                skillRemainingSec = updatedDurations,
                skillCooldownSec = updatedCooldowns
            )
        }
    }

    private fun handleEnemyDefeated(
        profile: PlayerProfile,
        stats: ComputedStats,
        combat: CombatState,
        furyActive: Boolean
    ) {
        val goldRainActive = (combat.skillRemainingSec[ActiveSkill.GOLD_RAIN] ?: 0f) > 0f
        val skillGoldScale = if (goldRainActive) 2.5 else 1.0
        val goldDrop = (combat.enemy.goldReward * stats.goldMultiplier * skillGoldScale)
            .roundToLong()
            .coerceAtLeast(1L)

        val gemDrop = if (combat.enemy.isBoss) 8L else 0L
        val nextStage = if (combat.isFarmingMode) profile.stage else profile.stage + 1L
        val nextMaxStage = maxOf(profile.maxStage, nextStage)
        val nextBosses = if (combat.enemy.isBoss) profile.bossesSlain + 1L else profile.bossesSlain

        val updatedProfile = profile.copy(
            stage = nextStage,
            maxStage = nextMaxStage,
            gold = profile.gold + goldDrop,
            gems = profile.gems + gemDrop,
            monstersSlain = profile.monstersSlain + 1L,
            bossesSlain = nextBosses
        )
        _workingProfile.value = updatedProfile
        hasDirtyChanges = true

        val nextEnemy = RpgGameCatalog.enemyForStage(nextStage)
        _combatState.value = combat.copy(
            enemy = nextEnemy,
            currentHp = nextEnemy.maxHp,
            bossTimerRemainingSec = 30f,
            isFarmingMode = combat.isFarmingMode,
            enemySlainToken = combat.enemySlainToken + 1L,
            bossTelegraphActive = false,
            bossTelegraphProgress = 0f,
            bossTelegraphCooldownSec = 5.5f
        )

        if (combat.enemy.isBoss) {
            _toastEvents.tryEmit("Boss Sconfitto! +$goldDrop Oro • +$gemDrop Gemme")
            flushProgressToCloud()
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

        val rawDamage = stats.tapDamage * bossScale * swipeScale * comboMult * (if (isCrit) stats.critMultiplier else 1.0)
        val damage = rawDamage.roundToLong().coerceAtLeast(1L)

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
        val updatedProfile = profile.copy(totalTaps = profile.totalTaps + 1L)
        _workingProfile.value = updatedProfile
        hasDirtyChanges = true

        val updatedCombat = combat.copy(
            hitPulseToken = combat.hitPulseToken + 1L,
            lastSlashAngleDeg = angleDeg,
            comboCount = nextCombo,
            lastComboAtMs = now,
            bossTelegraphActive = if (isCounter) false else combat.bossTelegraphActive,
            bossTelegraphProgress = if (isCounter) 0f else combat.bossTelegraphProgress,
            bossTelegraphCooldownSec = if (isCounter) 7.0f else combat.bossTelegraphCooldownSec,
            floatingDamages = (combat.floatingDamages.takeLast(6) + popup)
        )

        if (newHp <= 0L) {
            handleEnemyDefeated(
                profile = updatedProfile,
                stats = stats,
                combat = updatedCombat,
                furyActive = furyActive
            )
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
            val burstDamage = (stats.tapDamage * 15L * if (combat.enemy.isBoss) stats.bossDamageMultiplier else 1.0)
                .roundToLong()
                .coerceAtLeast(15L)
            val popup = FloatingDamage(
                id = damageIdGen.getAndIncrement(),
                amount = burstDamage,
                isCrit = true,
                offsetXFraction = 0.5f,
                offsetYFraction = 0.25f,
                createdAtMs = System.currentTimeMillis()
            )
            val newHp = combat.currentHp - burstDamage
            val updatedCombat = combat.copy(
                currentHp = newHp,
                hitPulseToken = combat.hitPulseToken + 1L,
                floatingDamages = (combat.floatingDamages.takeLast(6) + popup),
                skillCooldownSec = nextCooldowns,
                skillRemainingSec = nextDurations
            )
            if (newHp <= 0L) {
                handleEnemyDefeated(profile, stats, updatedCombat, furyActive = true)
            } else {
                _combatState.value = updatedCombat
            }
        } else {
            _combatState.value = combat.copy(
                skillCooldownSec = nextCooldowns,
                skillRemainingSec = nextDurations
            )
        }
    }

    fun challengeNextStageBoss() {
        val profile = _workingProfile.value ?: return
        val nextStage = profile.stage + 1L
        _workingProfile.value = profile.copy(stage = nextStage)
        hasDirtyChanges = true
        spawnEnemyForStage(nextStage, farmingMode = false)
    }

    fun upgradeTapMastery() {
        val profile = _workingProfile.value ?: return
        val cost = RpgGameCatalog.tapUpgradeCost(profile.tapDamageLevel)
        if (profile.gold < cost) return
        _workingProfile.value = profile.copy(
            gold = profile.gold - cost,
            tapDamageLevel = profile.tapDamageLevel + 1L,
            level = profile.level + 1L
        )
        hasDirtyChanges = true
    }

    fun upgradeCritMastery() {
        val profile = _workingProfile.value ?: return
        val cost = RpgGameCatalog.critUpgradeCost(profile.critChanceLevel)
        if (profile.gold < cost || profile.critChanceLevel >= 40L) return
        _workingProfile.value = profile.copy(
            gold = profile.gold - cost,
            critChanceLevel = profile.critChanceLevel + 1L
        )
        hasDirtyChanges = true
    }

    fun upgradeGoldMastery() {
        val profile = _workingProfile.value ?: return
        val cost = RpgGameCatalog.goldUpgradeCost(profile.goldBonusLevel)
        if (profile.gold < cost) return
        _workingProfile.value = profile.copy(
            gold = profile.gold - cost,
            goldBonusLevel = profile.goldBonusLevel + 1L
        )
        hasDirtyChanges = true
    }

    fun upgradeCompanion(companion: CompanionDef, levelsToAdd: Int) {
        val profile = _workingProfile.value ?: return
        val currentLv = profile.companions[companion.id] ?: 0L
        val cost = RpgGameCatalog.companionMultiUpgradeCost(companion, currentLv, levelsToAdd)
        if (profile.gold < cost) return

        val updatedCompanions = profile.companions.toMutableMap().apply {
            this[companion.id] = currentLv + levelsToAdd
        }
        _workingProfile.value = profile.copy(
            gold = profile.gold - cost,
            companions = updatedCompanions
        )
        hasDirtyChanges = true
        flushProgressToCloud()
    }

    fun forgeEquipment(mythic: Boolean) {
        val profile = _workingProfile.value ?: return
        val goldCost = if (mythic) 0L else RpgGameCatalog.forgeGoldCost(profile.maxStage)
        val gemCost = if (mythic) 30L else 0L

        if (profile.gold < goldCost || profile.gems < gemCost) {
            _toastEvents.tryEmit("Risorse insufficienti per forgiare!")
            return
        }

        val rolled = RpgGameCatalog.rollEquipment(currentUserId, profile.maxStage, mythic)
        val nextGold = profile.gold - goldCost
        val nextGems = profile.gems - gemCost
        val nextForged = profile.itemsForged + 1L

        _workingProfile.value = profile.copy(
            gold = nextGold,
            gems = nextGems,
            itemsForged = nextForged
        )

        viewModelScope.launch {
            val result = repository.forgeEquipment(currentUserId, rolled, nextGold, nextGems, nextForged)
            result.onSuccess {
                _toastEvents.tryEmit("Forgiato: ${rolled.name} (${Rarity.fromRaw(rolled.rarity).displayName})!")
            }.onFailure { err ->
                _toastEvents.tryEmit(err.localizedMessage ?: "Errore durante la forgiatura")
            }
        }
    }

    fun equipItem(item: EquipmentItem) {
        viewModelScope.launch {
            val result = repository.equipItem(currentUserId, item, _equipment.value)
            result.onFailure { err ->
                _toastEvents.tryEmit(err.localizedMessage ?: "Errore nell'equipaggiamento")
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
        val nextGold = profile.gold - cost
        _workingProfile.value = profile.copy(gold = nextGold)

        viewModelScope.launch {
            val result = repository.upgradeEquipment(currentUserId, item, nextGold)
            result.onSuccess {
                _toastEvents.tryEmit("${item.name} potenziata al Lv.${item.upgradeLevel + 1}!")
            }.onFailure { err ->
                _toastEvents.tryEmit(err.localizedMessage ?: "Errore nel potenziamento")
            }
        }
    }

    fun salvageEquipment(item: EquipmentItem) {
        if (item.equipped) return
        val profile = _workingProfile.value ?: return
        val gemsEarned = Rarity.fromRaw(item.rarity).gemSalvage
        val nextGems = profile.gems + gemsEarned
        _workingProfile.value = profile.copy(gems = nextGems)

        viewModelScope.launch {
            val result = repository.salvageEquipment(currentUserId, item, nextGems)
            result.onSuccess {
                _toastEvents.tryEmit("Riciclato: +$gemsEarned Gemme Astrali")
            }.onFailure { err ->
                _toastEvents.tryEmit(err.localizedMessage ?: "Errore nel riciclo")
            }
        }
    }

    fun claimQuest(quest: QuestDef) {
        val profile = _workingProfile.value ?: return
        if (quest.id in profile.claimedQuestIds) return
        if (quest.progressExtractor(profile) < quest.target) return
        if (profile.claimedQuestIds.size >= 50) return

        _workingProfile.value = profile.copy(
            gems = profile.gems + quest.gemReward,
            claimedQuestIds = profile.claimedQuestIds + quest.id
        )
        hasDirtyChanges = true
        _toastEvents.tryEmit("Missione completata! +${quest.gemReward} Gemme")
        flushProgressToCloud()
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
            astralShards = profile.astralShards - cost,
            talents = nextTalents
        )
        hasDirtyChanges = true
        flushProgressToCloud()
    }

    fun performPrestige() {
        val profile = _workingProfile.value ?: return
        val stats = RpgGameCatalog.computeStats(profile, _equipment.value)
        if (stats.prestigeShardsEarned <= 0L) return

        val updatedProfile = profile.copy(
            stage = 1L,
            gold = 50L,
            tapDamageLevel = 1L,
            critChanceLevel = 0L,
            goldBonusLevel = 0L,
            companions = mapOf("kaelen" to 1L),
            astralShards = profile.astralShards + stats.prestigeShardsEarned,
            prestigeCount = profile.prestigeCount + 1L
        )
        _workingProfile.value = updatedProfile
        hasDirtyChanges = true
        spawnEnemyForStage(1L, farmingMode = false)
        _toastEvents.tryEmit("Rinascita Astrale! +${stats.prestigeShardsEarned} Frammenti Astrali")
        flushProgressToCloud()
    }

    fun updateHeroIdentity(newName: String, newClass: HeroClass) {
        val profile = _workingProfile.value ?: return
        val cleanName = newName.trim().take(30).ifBlank { profile.heroName }
        _workingProfile.value = profile.copy(
            heroName = cleanName,
            heroClass = newClass.name
        )
        hasDirtyChanges = true
        flushProgressToCloud()
        _toastEvents.tryEmit("Identità eroica aggiornata!")
    }

    fun flushProgressToCloud() {
        val profile = _workingProfile.value ?: return
        val stats = RpgGameCatalog.computeStats(profile, _equipment.value)
        hasDirtyChanges = false
        viewModelScope.launch {
            _isSaving.value = true
            repository.saveProgressSnapshot(profile, stats.totalPower)
            _isSaving.value = false
        }
    }

    override fun onCleared() {
        super.onCleared()
        combatLoopJob?.cancel()
    }

    private companion object {
        const val TAG = "RpgViewModel"
    }
}
