package com.aistudio.aethelgard.kxrqzp.ui.screens

import android.Manifest
import android.os.Build
import java.util.Locale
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
import androidx.compose.material.icons.filled.Settings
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
import com.aistudio.aethelgard.kxrqzp.data.local.BuyQuantity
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
import com.aistudio.aethelgard.kxrqzp.ui.viewmodel.EquipmentMigrationReport
import com.aistudio.aethelgard.kxrqzp.ui.viewmodel.OfflineEarningsReport
import com.aistudio.aethelgard.kxrqzp.ui.viewmodel.RpgViewModel
import com.aistudio.aethelgard.kxrqzp.ui.viewmodel.StageRescaleReport
import com.aistudio.aethelgard.kxrqzp.ui.viewmodel.UiState
import com.google.firebase.firestore.FirebaseFirestore

const val ROUTE_ARENA = "arena"
const val ROUTE_HEROES = "heroes"
const val ROUTE_FORGE = "forge"
const val ROUTE_PVP = "pvp"
const val ROUTE_REALM = "realm"
const val ROUTE_SETTINGS = "settings"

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
    accountEmail: String? = null,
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
    val equipmentMigrationReport by viewModel.equipmentMigrationReport.collectAsStateWithLifecycle()
    val stageRescaleReport by viewModel.stageRescaleReport.collectAsStateWithLifecycle()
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

            equipmentMigrationReport?.let { mig ->
                EquipmentMigrationDialog(
                    report = mig,
                    onDismiss = { viewModel.dismissEquipmentMigrationReport() }
                )
            }

            stageRescaleReport?.let { rescale ->
                StageRescaleDialog(
                    report = rescale,
                    onDismiss = { viewModel.dismissStageRescaleReport() }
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

            val isSettingsRoute = currentDestination?.route == ROUTE_SETTINGS

            if (showProfileDialog) {
                BackHandler { showProfileDialog = false }
                HeroIdentityDialog(
                    currentName = data.profile.heroName,
                    currentClass = HeroClass.fromRaw(data.profile.heroClass),
                    onSave = { newName, newClass ->
                        viewModel.updateHeroIdentity(newName, newClass)
                        showProfileDialog = false
                    },
                    onOpenSettings = {
                        showProfileDialog = false
                        navController.navigate(ROUTE_SETTINGS) { launchSingleTop = true }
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
                            onSettingsClick = {
                                if (currentDestination?.route == ROUTE_SETTINGS) {
                                    navController.popBackStack()
                                } else {
                                    navController.navigate(ROUTE_SETTINGS) { launchSingleTop = true }
                                }
                            },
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
                        if (!useRail && !isSettingsRoute) {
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
                        if (useRail && !isSettingsRoute) {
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
                                    onRetryBoss = viewModel::retryLastBoss,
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
                                    },
                                    onEquipSkillInSlot = viewModel::equipSkillInSlot
                                )
                            }
                            composable(ROUTE_HEROES) {
                                HeroesScreen(
                                    data = data,
                                    leftHandedMode = settings.leftHandedMode,
                                    buyQuantity = settings.buyQuantity,
                                    onSelectBuyQuantity = settingsStore::setBuyQuantity,
                                    onUpgradeTap = { mode, quote, curLv ->
                                        viewModel.upgradeTapMastery(mode, quote.levelsToBuy, quote.totalCost, curLv)
                                    },
                                    onUpgradeCrit = { mode, quote, curLv ->
                                        viewModel.upgradeCritMastery(mode, quote.levelsToBuy, quote.totalCost, curLv)
                                    },
                                    onUpgradeGold = { mode, quote, curLv ->
                                        viewModel.upgradeGoldMastery(mode, quote.levelsToBuy, quote.totalCost, curLv)
                                    },
                                    onUpgradeCompanion = { comp, mode, quote, curLv ->
                                        viewModel.upgradeCompanion(
                                            companion = comp,
                                            levelsToAdd = mode.fixedLevels ?: 1,
                                            isMaxMode = mode == BuyQuantity.MAX,
                                            expectedLevels = quote.levelsToBuy,
                                            expectedCost = quote.totalCost,
                                            expectedCurrentLevel = curLv
                                        )
                                    },
                                    onSetCompanionRow = viewModel::setCompanionRow
                                )
                            }
                            composable(ROUTE_FORGE) {
                                ForgeScreen(
                                    data = data,
                                    reduceEffects = settings.reduceEffects,
                                    reduceFlashes = settings.reduceFlashes,
                                    leftHandedMode = settings.leftHandedMode,
                                    buyQuantity = settings.buyQuantity,
                                    onSelectBuyQuantity = settingsStore::setBuyQuantity,
                                    onForgeNormal = { viewModel.forgeEquipment(mythic = false) },
                                    onForgeMythic = { viewModel.forgeEquipment(mythic = true) },
                                    onForgeWithAutoSalvage = { isMythic ->
                                        viewModel.forgeEquipment(mythic = isMythic, autoSalvageWeakest = true)
                                    },
                                    onEquipItem = viewModel::equipItem,
                                    onEquipBest = { viewModel.equipBestItems() },
                                    onUpgradeItem = { item, mode, quote, curLv ->
                                        viewModel.upgradeEquipment(item, mode, quote.levelsToBuy, quote.totalCost, curLv)
                                    },
                                    onEmpowerItem = viewModel::empowerEquipment,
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
                                    onUpgradeMasteryNode = viewModel::upgradeMasteryNode,
                                    onRespecMasteries = viewModel::respecMasteries,
                                    onClaimQuest = viewModel::claimQuest,
                                    onClaimGeneratedMission = viewModel::claimGeneratedMission,
                                    onClaimAllMissions = { viewModel.claimAllMissions() },
                                    onClaimDailyAllClear = viewModel::claimDailyAllClearBonus,
                                    onClaimStreakMilestone = viewModel::claimStreakMilestone,
                                    onClaimAchievement = viewModel::claimAchievement,
                                    onClaimAllAchievements = { viewModel.claimAllAchievements() },
                                    onRequestLinkGoogle = {
                                        manualGuestLinkReasonRes = R.string.guest_prompt_leaderboard_reason
                                    }
                                )
                            }
                            composable(ROUTE_SETTINGS) {
                                SettingsScreen(
                                    heroName = data.profile.heroName,
                                    isGuest = data.isGuest,
                                    accountEmail = accountEmail,
                                    accountDisplayName = defaultDisplayName,
                                    settings = settings,
                                    onSelectLanguage = settingsStore::setLanguage,
                                    onToggleSound = settingsStore::setSoundEnabled,
                                    onToggleHaptics = settingsStore::setHapticsEnabled,
                                    onSelectTextSize = settingsStore::setTextSize,
                                    onToggleLeftHanded = settingsStore::setLeftHandedMode,
                                    onToggleHighContrast = settingsStore::setHighContrast,
                                    onToggleReduceFlashes = settingsStore::setReduceFlashes,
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
                                    onLinkGoogle = {
                                        onRequestGoogleLink(viewModel.prepareSnapshotForLinking())
                                    },
                                    onSignOut = {
                                        viewModel.flushProgressToCloud(force = true)
                                        signOut(credentialManager, scope)
                                    },
                                    onExportSave = { viewModel.exportSaveJson() },
                                    onImportSave = { json -> viewModel.importSaveJson(json) },
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        }
                    }
                    if (data.profile.pendingBlessingDraft.isNotEmpty()) {
                        AscensionBlessingDraftDialog(
                            optionIds = data.profile.pendingBlessingDraft,
                            currentRanks = data.profile.blessingRanks,
                            onChoose = viewModel::chooseAscensionBlessing
                        )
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
    onSettingsClick: () -> Unit,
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
                            .heightIn(min = 48.dp)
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

                    val syncPillLabelRes = when (syncStatus) {
                        SyncStatus.SYNCED -> R.string.cloud_pill_synced
                        SyncStatus.SYNCING -> R.string.cloud_pill_syncing
                        SyncStatus.LOCAL_PENDING -> R.string.cloud_pill_pending
                        SyncStatus.GUEST -> R.string.cloud_pill_guest
                        SyncStatus.OFFLINE, SyncStatus.ERROR -> R.string.cloud_pill_offline
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            onClick = onSyncClick,
                            shape = RoundedCornerShape(14.dp),
                            color = syncTint.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, syncTint.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("cloud_status_profile_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = syncIcon,
                                    contentDescription = stringResource(syncStatus.labelRes),
                                    tint = syncTint,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = stringResource(syncPillLabelRes),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = syncTint,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        IconButton(
                            onClick = onSettingsClick,
                            modifier = Modifier.testTag("settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = stringResource(R.string.cd_open_settings),
                                tint = BrightGold
                            )
                        }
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
                        Text(
                            stringResource(R.string.offline_stage_fmt, report.stage),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                        if (report.itemsFoundNames.isNotEmpty()) {
                            Text(
                                text = report.itemsFoundNames.joinToString(", "),
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldReady
                            )
                        } else {
                            Text(
                                text = stringResource(R.string.offline_items_none),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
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
private fun EquipmentMigrationDialog(
    report: EquipmentMigrationReport,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCard,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.testTag("equipment_migration_dialog"),
        title = {
            Text(stringResource(R.string.migration_equip_title), color = BrightGold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    stringResource(R.string.migration_equip_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ObsidianElevated,
                    border = BorderStroke(1.dp, BurnishedGold.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            stringResource(
                                R.string.migration_equip_items_fmt,
                                report.itemsAdjusted,
                                report.maxOldLevel,
                                report.maxNewLevel
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                        Text(
                            stringResource(
                                R.string.migration_equip_comp_fmt,
                                report.gemsGranted,
                                RpgGameCatalog.formatCompactNumber(report.shardsGranted)
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            color = ArcaneCyan
                        )
                        Text(
                            stringResource(
                                R.string.migration_equip_power_fmt,
                                RpgGameCatalog.formatCompactNumber(report.powerBefore),
                                RpgGameCatalog.formatCompactNumber(report.powerAfter)
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldReady
                        )
                    }
                }
            }
        },
        confirmButton = {
            GothicButton(
                onClick = onDismiss,
                containerColor = BurnishedGold,
                contentColor = ObsidianVoid,
                modifier = Modifier.testTag("dismiss_migration_report_button")
            ) {
                Text(stringResource(R.string.migration_equip_cta), style = MaterialTheme.typography.labelLarge)
            }
        }
    )
}

private fun formatDurationCompact(seconds: Double): String {
    if (seconds.isNaN() || seconds.isInfinite() || seconds >= 1_000.0) {
        return "${RpgGameCatalog.formatCompactNumber(seconds)}s"
    }
    return String.format(Locale.US, "%.1fs", seconds.coerceAtLeast(0.0))
}

@Composable
private fun StageRescaleDialog(
    report: StageRescaleReport,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCard,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.testTag("stage_rescale_dialog"),
        title = {
            Text(stringResource(R.string.stage_rescale_title), color = BrightGold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    stringResource(R.string.stage_rescale_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ObsidianElevated,
                    border = BorderStroke(1.dp, BurnishedGold.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            stringResource(
                                R.string.stage_rescale_stage_fmt,
                                report.stageBefore,
                                report.stageAfter
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                        Text(
                            stringResource(
                                R.string.stage_rescale_ttk_fmt,
                                formatDurationCompact(report.killTimeBeforeSec),
                                formatDurationCompact(report.killTimeAfterSec)
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            color = EmeraldReady
                        )
                        Text(
                            stringResource(
                                R.string.stage_rescale_comp_fmt,
                                report.gemsGranted,
                                RpgGameCatalog.formatCompactNumber(report.shardsGranted)
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            color = ArcaneCyan
                        )
                        Text(
                            stringResource(
                                R.string.stage_rescale_power_fmt,
                                RpgGameCatalog.formatCompactNumber(report.powerBefore),
                                RpgGameCatalog.formatCompactNumber(report.powerAfter)
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Text(
                            stringResource(R.string.stage_rescale_preserved_note),
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldReady
                        )
                    }
                }
            }
        },
        confirmButton = {
            GothicButton(
                onClick = onDismiss,
                containerColor = BurnishedGold,
                contentColor = ObsidianVoid,
                modifier = Modifier.testTag("dismiss_stage_rescale_button")
            ) {
                Text(stringResource(R.string.stage_rescale_confirm), style = MaterialTheme.typography.labelLarge)
            }
        }
    )
}

@Composable
private fun HeroIdentityDialog(
    currentName: String,
    currentClass: HeroClass,
    onSave: (String, HeroClass) -> Unit,
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    var nameInput by remember(currentName) { mutableStateOf(currentName) }
    var selectedClass by remember(currentClass) { mutableStateOf(currentClass) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCard,
        title = {
            Text(stringResource(R.string.hero_identity_title), color = BrightGold)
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

                OutlinedButton(
                    onClick = onOpenSettings,
                    border = BorderStroke(1.dp, ArcaneCyan.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("open_full_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = null,
                        tint = ArcaneCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.hero_open_full_settings), color = ArcaneCyan)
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
