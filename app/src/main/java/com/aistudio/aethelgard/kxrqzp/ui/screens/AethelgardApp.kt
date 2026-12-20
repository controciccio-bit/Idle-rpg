package com.aistudio.aethelgard.kxrqzp.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.aistudio.aethelgard.kxrqzp.NotificationLaunchTarget
import com.aistudio.aethelgard.kxrqzp.R
import com.aistudio.aethelgard.kxrqzp.auth.signOut
import com.aistudio.aethelgard.kxrqzp.data.local.GameSettings
import com.aistudio.aethelgard.kxrqzp.data.local.GameSettingsStore
import com.aistudio.aethelgard.kxrqzp.data.local.LocalSaveSnapshot
import com.aistudio.aethelgard.kxrqzp.data.local.LocalSaveStore
import com.aistudio.aethelgard.kxrqzp.data.model.HeroClass
import com.aistudio.aethelgard.kxrqzp.data.model.RpgGameCatalog
import com.aistudio.aethelgard.kxrqzp.data.model.SyncStatus
import com.aistudio.aethelgard.kxrqzp.data.repository.RpgRepository
import com.aistudio.aethelgard.kxrqzp.notifications.ReturnNotificationScheduler
import com.aistudio.aethelgard.kxrqzp.telemetry.GameTelemetry
import com.aistudio.aethelgard.kxrqzp.ui.feedback.GameAudioHaptics
import com.aistudio.aethelgard.kxrqzp.ui.i18n.AppLanguage
import com.aistudio.aethelgard.kxrqzp.data.local.TextSizePreference
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import com.aistudio.aethelgard.kxrqzp.ui.theme.AmethystEpic
import com.aistudio.aethelgard.kxrqzp.ui.theme.AntiqueBrass
import com.aistudio.aethelgard.kxrqzp.ui.theme.ArcaneCyan
import com.aistudio.aethelgard.kxrqzp.ui.theme.BrightGold
import com.aistudio.aethelgard.kxrqzp.ui.theme.BurnishedGold
import com.aistudio.aethelgard.kxrqzp.ui.theme.CrimsonBoss
import com.aistudio.aethelgard.kxrqzp.ui.theme.EmeraldReady
import com.aistudio.aethelgard.kxrqzp.ui.theme.GothicArtwork
import com.aistudio.aethelgard.kxrqzp.ui.theme.GothicButton
import com.aistudio.aethelgard.kxrqzp.ui.theme.GothicIcons
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianBorder
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianCard
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianElevated
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianSurface
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianVoid
import com.aistudio.aethelgard.kxrqzp.ui.theme.TextPrimary
import com.aistudio.aethelgard.kxrqzp.ui.theme.TextSecondary
import com.aistudio.aethelgard.kxrqzp.ui.viewmodel.OfflineEarningsReport
import com.aistudio.aethelgard.kxrqzp.ui.viewmodel.RpgViewModel
import com.aistudio.aethelgard.kxrqzp.ui.viewmodel.UiState
import com.google.firebase.firestore.FirebaseFirestore

const val ROUTE_ARENA = "arena"
const val ROUTE_HEROES = "heroes"
const val ROUTE_FORGE = "forge"
const val ROUTE_PVP = "pvp"
const val ROUTE_REALM = "realm"

private data class NavTab(
    val route: String,
    val labelRes: Int,
    val icon: ImageVector
)

private val navTabs = listOf(
    NavTab(ROUTE_ARENA, R.string.tab_arena, GothicIcons.CrossedBlades),
    NavTab(ROUTE_HEROES, R.string.tab_heroes, GothicIcons.PartyCrest),
    NavTab(ROUTE_FORGE, R.string.tab_forge, GothicIcons.RunicAnvil),
    NavTab(ROUTE_PVP, R.string.tab_pvp, GothicIcons.ShieldGlyph),
    NavTab(ROUTE_REALM, R.string.tab_realm, GothicIcons.CrownHall)
)

@Composable
fun AethelgardApp(
    currentUserId: String,
    defaultDisplayName: String,
    firebaseAvailable: Boolean = true,
    repository: RpgRepository? = null,
    externalTelemetry: GameTelemetry? = null,
    externalSettingsStore: GameSettingsStore? = null,
    isGuestLinkingInProgress: Boolean = false,
    externalStatusMessage: String? = null,
    onConsumeExternalStatusMessage: () -> Unit = {},
    notificationTarget: NotificationLaunchTarget? = null,
    onConsumeNotificationTarget: () -> Unit = {},
    onRequestGoogleLink: (LocalSaveSnapshot?) -> Unit = {}
) {
    val context = LocalContext.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) {
        runCatching { CredentialManager.create(context) }.getOrNull()
    }
    val settingsStore = externalSettingsStore ?: remember(context) { GameSettingsStore(context) }
    val settings by settingsStore.settings.collectAsStateWithLifecycle()
    val telemetry = externalTelemetry ?: remember(context, settingsStore, firebaseAvailable) {
        GameTelemetry(context, settingsStore, firebaseAvailable = firebaseAvailable)
    }

    val viewModel: RpgViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY mancante in CreationExtras"
                }
                val resolvedRepository = repository ?: if (firebaseAvailable) {
                    runCatching {
                        val databaseId = app.getString(R.string.firestore_database_id)
                        RpgRepository(FirebaseFirestore.getInstance(databaseId))
                    }.getOrNull()
                } else {
                    null
                }
                RpgViewModel(
                    repository = resolvedRepository,
                    localSaveStore = LocalSaveStore(app),
                    currentUserId = currentUserId,
                    defaultDisplayName = defaultDisplayName,
                    telemetry = telemetry,
                    appContext = app,
                    settingsStore = settingsStore
                )
            }
        }
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val combatState by viewModel.combatState.collectAsStateWithLifecycle()
    val pvpBattleState by viewModel.pvpBattleState.collectAsStateWithLifecycle()
    val offlineReport by viewModel.offlineReport.collectAsStateWithLifecycle()
    var isAppInForeground by remember { mutableStateOf(true) }
    var openMissionsSignal by remember { mutableLongStateOf(0L) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(viewModel) {
        viewModel.toastEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    LaunchedEffect(externalStatusMessage) {
        if (!externalStatusMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(externalStatusMessage)
            onConsumeExternalStatusMessage()
        }
    }

    LaunchedEffect(viewModel, settings) {
        viewModel.feedbackEvents.collect { event ->
            GameAudioHaptics.playSfx(event.sfx, enabled = settings.soundEnabled)
            if (event.haptic) {
                GameAudioHaptics.triggerHaptic(view, heavy = event.heavyHaptic, enabled = settings.hapticsEnabled)
            }
        }
    }

    var showNotificationExplainDialog by remember { mutableStateOf(false) }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        settingsStore.setNotificationPermissionPrompted(true)
        settingsStore.setNotificationsEnabled(granted)
        val profile = (uiState as? UiState.Success)?.data?.profile
        if (granted) {
            ReturnNotificationScheduler.scheduleNextReturnNotification(
                context = context,
                profile = profile,
                settings = settingsStore.settings.value
            )
        } else {
            ReturnNotificationScheduler.cancelScheduled(context)
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, viewModel, settings) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    isAppInForeground = true
                    viewModel.setAppForeground(true)
                    telemetry.checkReturnAfter24h()
                }
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> {
                    isAppInForeground = false
                    viewModel.setAppForeground(false)
                    val currentProfile = (uiState as? UiState.Success)?.data?.profile
                    ReturnNotificationScheduler.scheduleNextReturnNotification(
                        context = context,
                        profile = currentProfile,
                        settings = settings
                    )
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    var showProfileDialog by remember { mutableStateOf(false) }
    var manualGuestLinkReasonRes by remember { mutableStateOf<Int?>(null) }

    when (val state = uiState) {
        is UiState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianVoid),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(color = BurnishedGold)
                    Text(
                        text = stringResource(R.string.loading_summon_hero),
                        style = MaterialTheme.typography.titleMedium,
                        color = BrightGold
                    )
                }
            }
        }

        is UiState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianVoid)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = stringResource(R.string.error_connection_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = CrimsonBoss
                    )
                    Text(
                        text = state.message,
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary
                    )
                    GothicButton(
                        onClick = { signOut(credentialManager, scope) },
                        containerColor = BurnishedGold,
                        contentColor = ObsidianVoid,
                        modifier = Modifier.testTag("error_sign_out_button")
                    ) {
                        Text(stringResource(R.string.error_back_to_login), style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        is UiState.Success -> {
            val data = state.data
            val navController = rememberNavController()
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentDestination = navBackStackEntry?.destination

            LaunchedEffect(currentDestination?.route) {
                if (currentDestination?.route == ROUTE_FORGE) {
                    viewModel.onForgeTabOpened()
                }
            }

            LaunchedEffect(notificationTarget?.token) {
                val target = notificationTarget ?: return@LaunchedEffect
                if (target.openMissions) {
                    openMissionsSignal++
                }
                val validRoute = when (target.route) {
                    ROUTE_PVP -> ROUTE_PVP
                    ROUTE_REALM -> ROUTE_REALM
                    else -> ROUTE_ARENA
                }
                navController.navigate(validRoute) {
                    popUpTo(navController.graph.findStartDestination().id) {
                        saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                }
                onConsumeNotificationTarget()
            }

            // Ask notification permission ONLY after defeating the first boss
            LaunchedEffect(data.profile.bossesSlain, settings.notificationPermissionPrompted, settings.notificationsEnabled) {
                if (data.profile.bossesSlain >= 1L &&
                    !settings.notificationPermissionPrompted &&
                    settings.notificationsEnabled
                ) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        !ReturnNotificationScheduler.hasNotificationPermission(context)
                    ) {
                        showNotificationExplainDialog = true
                    } else {
                        settingsStore.setNotificationPermissionPrompted(true)
                        ReturnNotificationScheduler.scheduleNextReturnNotification(
                            context = context,
                            profile = data.profile,
                            settings = settings
                        )
                    }
                }
            }

            if (showNotificationExplainDialog) {
                AlertDialog(
                    onDismissRequest = {
                        showNotificationExplainDialog = false
                        settingsStore.setNotificationPermissionPrompted(true)
                    },
                    containerColor = ObsidianCard,
                    shape = RoundedCornerShape(20.dp),
                    title = {
                        Text(stringResource(R.string.notif_prompt_title), color = BrightGold)
                    },
                    text = {
                        Text(
                            stringResource(R.string.notif_prompt_body),
                            color = TextPrimary
                        )
                    },
                    confirmButton = {
                        GothicButton(
                            onClick = {
                                showNotificationExplainDialog = false
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    settingsStore.setNotificationPermissionPrompted(true)
                                }
                            },
                            containerColor = BurnishedGold,
                            contentColor = ObsidianVoid,
                            modifier = Modifier.testTag("accept_notifications_button")
                        ) {
                            Text(stringResource(R.string.notif_prompt_accept), style = MaterialTheme.typography.labelLarge)
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = {
                                showNotificationExplainDialog = false
                                settingsStore.setNotificationPermissionPrompted(true)
                                settingsStore.setNotificationsEnabled(false)
                                ReturnNotificationScheduler.cancelScheduled(context)
                            },
                            modifier = Modifier.testTag("decline_notifications_button")
                        ) {
                            Text(stringResource(R.string.notif_prompt_decline), color = TextSecondary)
                        }
                    }
                )
            }

            if (!settings.analyticsConsentPrompted) {
                AlertDialog(
                    onDismissRequest = {
                        settingsStore.setAnalyticsConsent(granted = false, prompted = true)
                        telemetry.applyConsentState(false)
                    },
                    containerColor = ObsidianCard,
                    shape = RoundedCornerShape(20.dp),
                    title = {
                        Text(stringResource(R.string.privacy_prompt_title), color = BrightGold)
                    },
                    text = {
                        Text(
                            stringResource(R.string.privacy_prompt_body),
                            color = TextPrimary
                        )
                    },
                    confirmButton = {
                        GothicButton(
                            onClick = {
                                settingsStore.setAnalyticsConsent(granted = true, prompted = true)
                                telemetry.applyConsentState(true)
                            },
                            containerColor = BurnishedGold,
                            contentColor = ObsidianVoid,
                            modifier = Modifier.testTag("accept_analytics_button")
                        ) {
                            Text(stringResource(R.string.privacy_prompt_accept), style = MaterialTheme.typography.labelLarge)
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = {
                                settingsStore.setAnalyticsConsent(granted = false, prompted = true)
                                telemetry.applyConsentState(false)
                            },
                            modifier = Modifier.testTag("decline_analytics_button")
                        ) {
                            Text(stringResource(R.string.privacy_prompt_decline), color = TextSecondary)
                        }
                    }
                )
            }

            if (offlineReport != null) {
                OfflineEarningsDialog(
                    report = offlineReport!!,
                    onCollect = { viewModel.dismissOfflineReport() }
                )
            }

            val linkDialogReason = manualGuestLinkReasonRes?.let { stringResource(it) } ?: if (data.shouldPromptGoogleLink) {
                stringResource(R.string.guest_prompt_timer_reason)
            } else {
                null
            }

            if (data.isGuest && linkDialogReason != null) {
                GuestLinkPromptDialog(
                    reasonText = linkDialogReason,
                    isLoading = isGuestLinkingInProgress,
                    onConfirmLink = {
                        manualGuestLinkReasonRes = null
                        viewModel.dismissGuestLinkPrompt()
                        onRequestGoogleLink(viewModel.prepareSnapshotForLinking())
                    },
                    onDismiss = {
                        manualGuestLinkReasonRes = null
                        viewModel.dismissGuestLinkPrompt()
                    }
                )
            }

            if (showProfileDialog) {
                BackHandler { showProfileDialog = false }
                HeroProfileDialog(
                    currentName = data.profile.heroName,
                    currentClass = HeroClass.fromRaw(data.profile.heroClass),
                    isGuest = data.isGuest,
                    settings = settings,
                    onToggleSound = settingsStore::setSoundEnabled,
                    onToggleHaptics = settingsStore::setHapticsEnabled,
                    onToggleReduceEffects = settingsStore::setReduceEffects,
                    onToggleBatterySaver = settingsStore::setBatterySaver,
                    onToggleNotifications = { enabled ->
                        if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            !ReturnNotificationScheduler.hasNotificationPermission(context)
                        ) {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            settingsStore.setNotificationsEnabled(enabled)
                            if (enabled) {
                                ReturnNotificationScheduler.scheduleNextReturnNotification(
                                    context = context,
                                    profile = data.profile,
                                    settings = settingsStore.settings.value
                                )
                            } else {
                                ReturnNotificationScheduler.cancelScheduled(context)
                            }
                        }
                    },
                    onToggleAnalyticsConsent = { granted ->
                        settingsStore.setAnalyticsConsent(granted = granted, prompted = true)
                        telemetry.applyConsentState(granted)
                    },
                    onSelectLanguage = settingsStore::setLanguage,
                    onSelectTextSize = settingsStore::setTextSize,
                    onToggleLeftHanded = settingsStore::setLeftHandedMode,
                    onToggleReduceFlashes = settingsStore::setReduceFlashes,
                    onToggleHighContrast = settingsStore::setHighContrast,
                    onSave = { newName, newClass ->
                        viewModel.updateHeroIdentity(newName, newClass)
                        showProfileDialog = false
                    },
                    onLinkGoogle = {
                        showProfileDialog = false
                        onRequestGoogleLink(viewModel.prepareSnapshotForLinking())
                    },
                    onSignOut = {
                        showProfileDialog = false
                        viewModel.flushProgressToCloud(force = true)
                        signOut(credentialManager, scope)
                    },
                    onDismiss = { showProfileDialog = false }
                )
            }

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianVoid)
            ) {
                val useRail = maxWidth >= 600.dp

                Scaffold(
                    containerColor = ObsidianVoid,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    contentWindowInsets = WindowInsets.navigationBars,
                    topBar = {
                        HeroHudTopBar(
                            heroName = data.profile.heroName,
                            heroClass = HeroClass.fromRaw(data.profile.heroClass),
                            gold = data.profile.gold,
                            gems = data.profile.gems,
                            shards = data.profile.astralShards,
                            syncStatus = data.syncStatus,
                            onProfileClick = { showProfileDialog = true },
                            onSyncClick = {
                                if (data.isGuest) {
                                    manualGuestLinkReasonRes = R.string.guest_prompt_sync_reason
                                } else {
                                    viewModel.flushProgressToCloud(force = true)
                                }
                            }
                        )
                    },
                    bottomBar = {
                        if (!useRail) {
                            Column {
                                HorizontalDivider(color = AntiqueBrass.copy(alpha = 0.45f), thickness = 1.dp)
                                NavigationBar(
                                    containerColor = ObsidianSurface,
                                    tonalElevation = 6.dp
                                ) {
                                    navTabs.forEach { tab ->
                                        val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = {
                                                navController.navigate(tab.route) {
                                                    popUpTo(navController.graph.findStartDestination().id) {
                                                        saveState = true
                                                    }
                                                    launchSingleTop = true
                                                    restoreState = true
                                                }
                                            },
                                            icon = {
                                                val badgeCount = when (tab.route) {
                                                    ROUTE_REALM -> data.claimableMissionCount + data.claimableAchievementCount
                                                    ROUTE_PVP -> if (data.pvpSeasonRewardReady) 1 else 0
                                                    else -> 0
                                                }
                                                BadgedBox(
                                                    badge = {
                                                        if (badgeCount > 0) {
                                                            Badge(
                                                                containerColor = EmeraldReady,
                                                                contentColor = ObsidianVoid
                                                            ) {
                                                                Text(if (tab.route == ROUTE_REALM) "$badgeCount" else "!")
                                                            }
                                                        }
                                                    }
                                                ) {
                                                    Icon(
                                                        imageVector = tab.icon,
                                                        contentDescription = stringResource(tab.labelRes),
                                                        modifier = Modifier.size(22.dp)
                                                    )
                                                }
                                            },
                                            label = {
                                                Text(
                                                    text = stringResource(tab.labelRes),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = ObsidianVoid,
                                                selectedTextColor = BrightGold,
                                                indicatorColor = BurnishedGold,
                                                unselectedIconColor = TextSecondary,
                                                unselectedTextColor = TextSecondary
                                            ),
                                            modifier = Modifier.testTag("nav_tab_${tab.route}")
                                        )
                                    }
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (useRail) {
                            NavigationRail(
                                containerColor = ObsidianSurface,
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                Spacer(modifier = Modifier.height(12.dp))
                                navTabs.forEach { tab ->
                                    val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = {
                                            navController.navigate(tab.route) {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        },
                                        icon = {
                                            val badgeCount = when (tab.route) {
                                                ROUTE_REALM -> data.claimableMissionCount + data.claimableAchievementCount
                                                ROUTE_PVP -> if (data.pvpSeasonRewardReady) 1 else 0
                                                else -> 0
                                            }
                                            BadgedBox(
                                                badge = {
                                                    if (badgeCount > 0) {
                                                        Badge(
                                                            containerColor = EmeraldReady,
                                                            contentColor = ObsidianVoid
                                                        ) {
                                                            Text(if (tab.route == ROUTE_REALM) "$badgeCount" else "!")
                                                        }
                                                    }
                                                }
                                            ) {
                                                Icon(
                                                    imageVector = tab.icon,
                                                    contentDescription = stringResource(tab.labelRes),
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }
                                        },
                                        label = {
                                            Text(
                                                text = stringResource(tab.labelRes),
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1
                                            )
                                        },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = ObsidianVoid,
                                            selectedTextColor = BrightGold,
                                            indicatorColor = BurnishedGold,
                                            unselectedIconColor = TextSecondary,
                                            unselectedTextColor = TextSecondary
                                        ),
                                        modifier = Modifier.testTag("rail_tab_${tab.route}")
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .width(1.dp)
                                    .background(AntiqueBrass.copy(alpha = 0.4f))
                            )
                        }

                        NavHost(
                            navController = navController,
                            startDestination = ROUTE_ARENA,
                            enterTransition = {
                                if (settings.reduceEffects) {
                                    fadeIn(tween(80))
                                } else {
                                    fadeIn(tween(190)) + slideInHorizontally(tween(210)) { it / 16 }
                                }
                            },
                            exitTransition = {
                                if (settings.reduceEffects) {
                                    fadeOut(tween(80))
                                } else {
                                    fadeOut(tween(160)) + slideOutHorizontally(tween(180)) { -it / 16 }
                                }
                            },
                            popEnterTransition = {
                                if (settings.reduceEffects) {
                                    fadeIn(tween(80))
                                } else {
                                    fadeIn(tween(190)) + slideInHorizontally(tween(210)) { -it / 16 }
                                }
                            },
                            popExitTransition = {
                                if (settings.reduceEffects) {
                                    fadeOut(tween(80))
                                } else {
                                    fadeOut(tween(160)) + slideOutHorizontally(tween(180)) { it / 16 }
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            composable(ROUTE_ARENA) {
                                BattleScreen(
                                    data = data,
                                    combat = combatState,
                                    settings = settings,
                                    isAppInForeground = isAppInForeground,
                                    onTapAttack = viewModel::onTapAttack,
                                    onSwipeSlash = viewModel::onSwipeSlash,
                                    onTriggerSkill = viewModel::triggerSkill,
                                    onChallengeBoss = viewModel::challengeNextStageBoss,
                                    onClaimObjective = viewModel::claimCurrentObjective,
                                    onSkipTutorial = viewModel::skipTutorial,
                                    onActivateDailyGoldHour = viewModel::activateDailyGoldHour,
                                    onOpenMissions = {
                                        openMissionsSignal++
                                        navController.navigate(ROUTE_REALM) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                )
                            }
                            composable(ROUTE_HEROES) {
                                HeroesScreen(
                                    data = data,
                                    leftHandedMode = settings.leftHandedMode,
                                    onUpgradeTap = viewModel::upgradeTapMastery,
                                    onUpgradeCrit = viewModel::upgradeCritMastery,
                                    onUpgradeGold = viewModel::upgradeGoldMastery,
                                    onUpgradeCompanion = viewModel::upgradeCompanion
                                )
                            }
                            composable(ROUTE_FORGE) {
                                ForgeScreen(
                                    data = data,
                                    reduceEffects = settings.reduceEffects,
                                    reduceFlashes = settings.reduceFlashes,
                                    leftHandedMode = settings.leftHandedMode,
                                    onForgeNormal = { viewModel.forgeEquipment(mythic = false) },
                                    onForgeMythic = { viewModel.forgeEquipment(mythic = true) },
                                    onForgeWithAutoSalvage = { isMythic ->
                                        viewModel.forgeEquipment(mythic = isMythic, autoSalvageWeakest = true)
                                    },
                                    onEquipItem = viewModel::equipItem,
                                    onUpgradeItem = viewModel::upgradeEquipment,
                                    onSalvageItem = viewModel::salvageEquipment,
                                    onSalvageAllCommon = viewModel::salvageAllCommonUnequipped
                                )
                            }
                            composable(ROUTE_PVP) {
                                PvpArenaScreen(
                                    data = data,
                                    battle = pvpBattleState,
                                    settings = settings,
                                    onRefreshOpponents = viewModel::refreshPvpOpponents,
                                    onStartBattle = viewModel::startPvpBattle,
                                    onTapAttack = viewModel::onPvpTapAttack,
                                    onSwipeSlash = viewModel::onPvpSwipeSlash,
                                    onTriggerSkill = viewModel::triggerPvpSkill,
                                    onForfeit = viewModel::forfeitPvpBattle,
                                    onDismissOutcome = viewModel::dismissPvpOutcome,
                                    onClaimSeasonReward = viewModel::claimPvpSeasonReward,
                                    onRequestLinkGoogle = {
                                        manualGuestLinkReasonRes = R.string.guest_prompt_pvp_reason
                                    }
                                )
                            }
                            composable(ROUTE_REALM) {
                                RealmScreen(
                                    data = data,
                                    currentUserId = currentUserId,
                                    reduceEffects = settings.reduceEffects,
                                    reduceFlashes = settings.reduceFlashes,
                                    leftHandedMode = settings.leftHandedMode,
                                    openMissionsSignal = openMissionsSignal,
                                    onPerformPrestige = viewModel::performPrestige,
                                    onUpgradeTalent = viewModel::upgradeTalent,
                                    onClaimQuest = viewModel::claimQuest,
                                    onClaimGeneratedMission = viewModel::claimGeneratedMission,
                                    onClaimDailyAllClear = viewModel::claimDailyAllClearBonus,
                                    onClaimStreakMilestone = viewModel::claimStreakMilestone,
                                    onClaimAchievement = viewModel::claimAchievement,
                                    onRequestLinkGoogle = {
                                        manualGuestLinkReasonRes = R.string.guest_prompt_leaderboard_reason
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroHudTopBar(
    heroName: String,
    heroClass: HeroClass,
    gold: Double,
    gems: Long,
    shards: Double,
    syncStatus: SyncStatus,
    onProfileClick: () -> Unit,
    onSyncClick: () -> Unit
) {
    val syncIcon = when (syncStatus) {
        SyncStatus.SYNCED -> Icons.Filled.CloudDone
        SyncStatus.SYNCING -> Icons.Filled.CloudSync
        SyncStatus.LOCAL_PENDING, SyncStatus.GUEST -> Icons.Filled.CloudUpload
        SyncStatus.OFFLINE, SyncStatus.ERROR -> Icons.Filled.CloudOff
    }
    val syncTint = when (syncStatus) {
        SyncStatus.SYNCED -> EmeraldReady
        SyncStatus.SYNCING -> ArcaneCyan
        SyncStatus.LOCAL_PENDING -> BurnishedGold
        SyncStatus.GUEST -> ArcaneCyan
        SyncStatus.OFFLINE, SyncStatus.ERROR -> CrimsonBoss
    }

    Surface(
        color = ObsidianSurface,
        tonalElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = onProfileClick)
                            .testTag("hero_profile_button")
                    ) {
                        Surface(
                            shape = RoundedCornerShape(
                                topStart = 16.dp,
                                topEnd = 16.dp,
                                bottomStart = 10.dp,
                                bottomEnd = 10.dp
                            ),
                            color = ObsidianVoid,
                            border = BorderStroke(1.5.dp, GothicArtwork.heroAccentColor(heroClass)),
                            shadowElevation = 4.dp,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Image(
                                painter = painterResource(id = GothicArtwork.heroDrawable(heroClass)),
                                contentDescription = stringResource(R.string.cd_portrait_of, heroName),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Column {
                            Text(
                                text = heroName,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = stringResource(heroClass.nameRes),
                                style = MaterialTheme.typography.bodyMedium,
                                color = BurnishedGold
                            )
                        }
                    }

                    IconButton(
                        onClick = onSyncClick,
                        modifier = Modifier.testTag("cloud_status_profile_button")
                    ) {
                        Icon(
                            imageVector = syncIcon,
                            contentDescription = stringResource(syncStatus.labelRes),
                            tint = syncTint
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CurrencyPill(
                        icon = GothicIcons.GoldCoin,
                        value = RpgGameCatalog.formatCompactNumber(gold),
                        label = stringResource(R.string.currency_gold),
                        tint = BurnishedGold,
                        modifier = Modifier.weight(1f)
                    )
                    CurrencyPill(
                        icon = GothicIcons.AstralGem,
                        value = RpgGameCatalog.formatCompactNumber(gems),
                        label = stringResource(R.string.currency_gems),
                        tint = ArcaneCyan,
                        modifier = Modifier.weight(1f)
                    )
                    CurrencyPill(
                        icon = GothicIcons.AstralShard,
                        value = RpgGameCatalog.formatCompactNumber(shards),
                        label = stringResource(R.string.currency_shards),
                        tint = AmethystEpic,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            HorizontalDivider(
                color = AntiqueBrass.copy(alpha = 0.45f),
                thickness = 1.dp
            )
        }
    }
}

@Composable
private fun CurrencyPill(
    icon: ImageVector,
    value: String,
    label: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = ObsidianCard,
        border = BorderStroke(1.dp, ObsidianBorder),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium,
                color = TextPrimary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun OfflineEarningsDialog(
    report: OfflineEarningsReport,
    onCollect: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCollect,
        containerColor = ObsidianCard,
        title = {
            Text(stringResource(R.string.offline_welcome_title), color = BrightGold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    stringResource(R.string.offline_welcome_body, report.elapsedMinutes),
                    color = TextPrimary
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ObsidianElevated,
                    border = BorderStroke(1.dp, BurnishedGold.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            stringResource(R.string.offline_gold_collected, RpgGameCatalog.formatCompactNumber(report.goldEarned)),
                            style = MaterialTheme.typography.titleMedium,
                            color = BurnishedGold
                        )
                        Text(
                            stringResource(R.string.offline_monsters_slain, RpgGameCatalog.formatCompactNumber(report.monstersDefeated)),
                            style = MaterialTheme.typography.bodyMedium,
                            color = ArcaneCyan
                        )
                    }
                }
            }
        },
        confirmButton = {
            GothicButton(
                onClick = onCollect,
                containerColor = BurnishedGold,
                contentColor = ObsidianVoid,
                modifier = Modifier.testTag("collect_offline_button")
            ) {
                Text(stringResource(R.string.offline_collect_button), style = MaterialTheme.typography.labelLarge)
            }
        }
    )
}

@Composable
private fun HeroProfileDialog(
    currentName: String,
    currentClass: HeroClass,
    isGuest: Boolean,
    settings: GameSettings,
    onToggleSound: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onToggleReduceEffects: (Boolean) -> Unit,
    onToggleBatterySaver: (Boolean) -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onToggleAnalyticsConsent: (Boolean) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectTextSize: (TextSizePreference) -> Unit,
    onToggleLeftHanded: (Boolean) -> Unit,
    onToggleReduceFlashes: (Boolean) -> Unit,
    onToggleHighContrast: (Boolean) -> Unit,
    onSave: (String, HeroClass) -> Unit,
    onLinkGoogle: () -> Unit,
    onSignOut: () -> Unit,
    onDismiss: () -> Unit
) {
    var nameInput by remember(currentName) { mutableStateOf(currentName) }
    var selectedClass by remember(currentClass) { mutableStateOf(currentClass) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCard,
        title = {
            Text(stringResource(R.string.settings_title), color = BrightGold)
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { if (it.length <= 30) nameInput = it },
                    label = { Text(stringResource(R.string.settings_hero_name_label)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BurnishedGold,
                        focusedLabelColor = BurnishedGold,
                        unfocusedBorderColor = ObsidianBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hero_name_input")
                )

                Text(stringResource(R.string.settings_hero_class_header), style = MaterialTheme.typography.labelLarge, color = ArcaneCyan)

                HeroClass.entries.forEach { cls ->
                    val isSelected = selectedClass == cls
                    val clsAccent = GothicArtwork.heroAccentColor(cls)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) clsAccent.copy(alpha = 0.14f) else ObsidianElevated,
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) clsAccent else ObsidianBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedClass = cls }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(
                                    topStart = 14.dp,
                                    topEnd = 14.dp,
                                    bottomStart = 8.dp,
                                    bottomEnd = 8.dp
                                ),
                                color = ObsidianVoid,
                                border = BorderStroke(1.5.dp, clsAccent),
                                modifier = Modifier.size(48.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = GothicArtwork.heroDrawable(cls)),
                                    contentDescription = stringResource(cls.nameRes),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(cls.nameRes),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isSelected) BrightGold else TextPrimary
                                )
                                Text(
                                    text = stringResource(cls.perkRes),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                            }
                            RadioButton(
                                selected = isSelected,
                                onClick = { selectedClass = cls },
                                colors = RadioButtonDefaults.colors(selectedColor = clsAccent)
                            )
                        }
                    }
                }

                HorizontalDivider(color = ObsidianBorder, modifier = Modifier.padding(vertical = 4.dp))
                Text(stringResource(R.string.settings_preferences_header), style = MaterialTheme.typography.labelLarge, color = ArcaneCyan)

                SettingToggleRow(
                    label = stringResource(R.string.settings_sound),
                    checked = settings.soundEnabled,
                    onCheckedChange = onToggleSound,
                    testTag = "toggle_sound"
                )
                SettingToggleRow(
                    label = stringResource(R.string.settings_haptics),
                    checked = settings.hapticsEnabled,
                    onCheckedChange = onToggleHaptics,
                    testTag = "toggle_haptics"
                )
                SettingToggleRow(
                    label = stringResource(R.string.settings_reduce_effects),
                    checked = settings.reduceEffects,
                    onCheckedChange = onToggleReduceEffects,
                    testTag = "toggle_reduce_effects"
                )
                SettingToggleRow(
                    label = stringResource(R.string.settings_battery_saver),
                    checked = settings.batterySaver,
                    onCheckedChange = onToggleBatterySaver,
                    testTag = "toggle_battery_saver"
                )
                SettingToggleRow(
                    label = stringResource(R.string.settings_notifications),
                    checked = settings.notificationsEnabled,
                    onCheckedChange = onToggleNotifications,
                    testTag = "toggle_notifications"
                )
                SettingToggleRow(
                    label = stringResource(R.string.settings_analytics),
                    checked = settings.analyticsConsentGranted,
                    onCheckedChange = onToggleAnalyticsConsent,
                    testTag = "toggle_analytics_consent"
                )

                Text(
                    text = stringResource(R.string.settings_language_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = ArcaneCyan,
                    modifier = Modifier.padding(top = 4.dp)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val options = listOf(
                        AppLanguage.AUTO to R.string.language_auto,
                        AppLanguage.IT to R.string.language_italian,
                        AppLanguage.EN to R.string.language_english
                    )
                    options.forEach { (lang, labelRes) ->
                        val isSelected = settings.language == lang
                        FilterChip(
                            selected = isSelected,
                            onClick = { onSelectLanguage(lang) },
                            label = {
                                Text(
                                    text = stringResource(labelRes),
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = ObsidianElevated,
                                labelColor = TextSecondary,
                                selectedContainerColor = BurnishedGold,
                                selectedLabelColor = ObsidianVoid
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = ObsidianBorder,
                                selectedBorderColor = BrightGold
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("language_option_${lang.name.lowercase()}")
                        )
                    }
                }

                HorizontalDivider(color = ObsidianBorder, modifier = Modifier.padding(vertical = 4.dp))
                Text(
                    text = stringResource(R.string.settings_accessibility_header),
                    style = MaterialTheme.typography.labelLarge,
                    color = ArcaneCyan
                )
                Text(
                    text = stringResource(R.string.settings_text_size),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val sizeOptions = listOf(
                        TextSizePreference.SMALL to R.string.text_size_small,
                        TextSizePreference.NORMAL to R.string.text_size_normal,
                        TextSizePreference.LARGE to R.string.text_size_large
                    )
                    sizeOptions.forEach { (pref, labelRes) ->
                        val isSelected = settings.textSize == pref
                        FilterChip(
                            selected = isSelected,
                            onClick = { onSelectTextSize(pref) },
                            label = {
                                Text(
                                    text = stringResource(labelRes),
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = ObsidianElevated,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                selectedContainerColor = BurnishedGold,
                                selectedLabelColor = ObsidianVoid
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = MaterialTheme.colorScheme.outline,
                                selectedBorderColor = BrightGold
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("text_size_option_${pref.name.lowercase()}")
                        )
                    }
                }
                SettingToggleRow(
                    label = stringResource(R.string.settings_left_handed),
                    checked = settings.leftHandedMode,
                    onCheckedChange = onToggleLeftHanded,
                    testTag = "toggle_left_handed"
                )
                SettingToggleRow(
                    label = stringResource(R.string.settings_reduce_flashes),
                    checked = settings.reduceFlashes,
                    onCheckedChange = onToggleReduceFlashes,
                    testTag = "toggle_reduce_flashes"
                )
                SettingToggleRow(
                    label = stringResource(R.string.settings_high_contrast),
                    checked = settings.highContrast,
                    onCheckedChange = onToggleHighContrast,
                    testTag = "toggle_high_contrast"
                )

                Spacer(modifier = Modifier.height(6.dp))

                if (isGuest) {
                    GothicButton(
                        onClick = onLinkGoogle,
                        containerColor = ArcaneCyan,
                        contentColor = ObsidianVoid,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("link_google_account_button")
                    ) {
                        Icon(Icons.Filled.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.settings_link_google), style = MaterialTheme.typography.labelLarge)
                    }
                } else {
                    OutlinedButton(
                        onClick = onSignOut,
                        border = BorderStroke(1.dp, CrimsonBoss.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("sign_out_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = CrimsonBoss, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.settings_sign_out), color = CrimsonBoss)
                    }
                }
            }
        },
        confirmButton = {
            GothicButton(
                onClick = { onSave(nameInput, selectedClass) },
                containerColor = BurnishedGold,
                contentColor = ObsidianVoid,
                modifier = Modifier.testTag("save_profile_button")
            ) {
                Text(stringResource(R.string.common_save), style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.common_close), color = TextSecondary)
            }
        }
    )
}

@Composable
private fun SettingToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ObsidianVoid,
                checkedTrackColor = BurnishedGold
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}
