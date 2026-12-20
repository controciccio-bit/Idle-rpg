package com.aistudio.aethelgard.kxrqzp

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aistudio.aethelgard.kxrqzp.auth.onGoogleSignInClicked
import com.aistudio.aethelgard.kxrqzp.auth.signOut
import com.aistudio.aethelgard.kxrqzp.data.local.ConflictResolutionChoice
import com.aistudio.aethelgard.kxrqzp.data.local.GameSettingsStore
import com.aistudio.aethelgard.kxrqzp.data.local.GuestMigrationHelper
import com.aistudio.aethelgard.kxrqzp.data.local.LocalSaveSnapshot
import com.aistudio.aethelgard.kxrqzp.data.local.LocalSaveStore
import com.aistudio.aethelgard.kxrqzp.data.repository.CloudSaveSummary
import com.aistudio.aethelgard.kxrqzp.data.repository.RpgRepository
import com.aistudio.aethelgard.kxrqzp.notifications.ReturnNotificationReceiver
import com.aistudio.aethelgard.kxrqzp.telemetry.GameTelemetry
import com.aistudio.aethelgard.kxrqzp.ui.i18n.LocaleHelper
import com.aistudio.aethelgard.kxrqzp.ui.screens.AethelgardApp
import com.aistudio.aethelgard.kxrqzp.ui.screens.CloudConflictChoiceDialog
import com.aistudio.aethelgard.kxrqzp.ui.theme.AethelgardTheme
import com.aistudio.aethelgard.kxrqzp.ui.theme.BrightGold
import com.aistudio.aethelgard.kxrqzp.ui.theme.BurnishedGold
import com.aistudio.aethelgard.kxrqzp.ui.theme.GothicButton
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianCard
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianVoid
import com.aistudio.aethelgard.kxrqzp.ui.theme.TextPrimary
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

private data class PendingGuestCloudConflict(
    val user: FirebaseUser,
    val guestSnapshot: LocalSaveSnapshot,
    val cloudSummary: CloudSaveSummary
)

data class NotificationLaunchTarget(
    val route: String,
    val openMissions: Boolean,
    val token: Long
)

class MainActivity : ComponentActivity() {
    private var notificationLaunchTarget by mutableStateOf<NotificationLaunchTarget?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        consumeIntentTarget(intent)
        setContent {
            AppContent(
                notificationTarget = notificationLaunchTarget,
                onConsumeNotificationTarget = { notificationLaunchTarget = null }
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        consumeIntentTarget(intent)
    }

    private fun consumeIntentTarget(intent: Intent?) {
        runCatching {
            val route = intent?.getStringExtra(ReturnNotificationReceiver.EXTRA_TARGET_ROUTE) ?: return
            val openMissions = intent.getBooleanExtra(ReturnNotificationReceiver.EXTRA_OPEN_MISSIONS, false)
            notificationLaunchTarget = NotificationLaunchTarget(
                route = route,
                openMissions = openMissions,
                token = System.currentTimeMillis()
            )
            intent.removeExtra(ReturnNotificationReceiver.EXTRA_TARGET_ROUTE)
            intent.removeExtra(ReturnNotificationReceiver.EXTRA_OPEN_MISSIONS)
        }
    }
}

@Composable
fun AppContent(
    notificationTarget: NotificationLaunchTarget? = null,
    onConsumeNotificationTarget: () -> Unit = {},
    forceFirebaseAvailable: Boolean? = null
) {
    val hostContext = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(hostContext) {
        runCatching { CredentialManager.create(hostContext) }.getOrNull()
    }
    val localSaveStore = remember(hostContext) { LocalSaveStore(hostContext) }
    val settingsStore = remember(hostContext) { GameSettingsStore(hostContext) }
    val settings by settingsStore.settings.collectAsStateWithLifecycle()
    val localizedContext = remember(hostContext, settings.language) {
        LocaleHelper.localizedContext(hostContext, settings.language)
    }

    // Check/initialize Firebase BEFORE initializing GameTelemetry so telemetry never runs
    // against an uninitialized FirebaseApp and safely degrades when Firebase is unavailable.
    val firebaseReady = remember(hostContext, forceFirebaseAvailable) {
        forceFirebaseAvailable ?: runCatching {
            FirebaseApp.getApps(hostContext).isNotEmpty() || FirebaseApp.initializeApp(hostContext) != null
        }.getOrDefault(false)
    }

    val telemetry = remember(hostContext, settingsStore, firebaseReady) {
        GameTelemetry(
            context = hostContext,
            settingsStore = settingsStore,
            firebaseAvailable = firebaseReady
        ).also {
            it.applyConsentState(settingsStore.settings.value.analyticsConsentGranted)
        }
    }

    AethelgardTheme(
        textSize = settings.textSize,
        highContrast = settings.highContrast,
        leftHandedMode = settings.leftHandedMode,
        reduceFlashes = settings.reduceFlashes
    ) {
        CompositionLocalProvider(
            LocalContext provides localizedContext,
            LocalConfiguration provides localizedContext.resources.configuration
        ) {
            val repository = remember(hostContext, firebaseReady) {
                if (!firebaseReady) {
                    null
                } else {
                    runCatching {
                        val dbId = hostContext.getString(R.string.firestore_database_id)
                        RpgRepository(FirebaseFirestore.getInstance(dbId))
                    }.getOrNull()
                }
            }

            var activeFirebaseUser by remember(firebaseReady) {
                mutableStateOf(
                    if (firebaseReady) runCatching { Firebase.auth.currentUser }.getOrNull() else null
                )
            }
            var isLinkingGuest by remember { mutableStateOf(false) }
            var isApplyingConflictChoice by remember { mutableStateOf(false) }
            var pendingConflict by remember { mutableStateOf<PendingGuestCloudConflict?>(null) }
            var linkError by remember { mutableStateOf<String?>(null) }
            var linkStatusMessage by remember { mutableStateOf<String?>(null) }

            DisposableEffect(firebaseReady) {
                if (!firebaseReady) {
                    onDispose { }
                } else {
                    val listener = FirebaseAuth.AuthStateListener { auth ->
                        val user = auth.currentUser
                        // Hold switching away from guest while migration or conflict choice is in flight
                        if (!isLinkingGuest && pendingConflict == null) {
                            activeFirebaseUser = user
                        }
                    }
                    val registered = runCatching {
                        Firebase.auth.addAuthStateListener(listener)
                        true
                    }.getOrDefault(false)
                    onDispose {
                        if (registered) {
                            runCatching { Firebase.auth.removeAuthStateListener(listener) }
                        }
                    }
                }
            }

            fun finalizeLinkToUser(
                user: FirebaseUser,
                guestSnap: LocalSaveSnapshot?,
                choice: ConflictResolutionChoice?,
                cloudSummary: CloudSaveSummary?
            ) {
                val repo = repository ?: return
                scope.launch {
                    isApplyingConflictChoice = true
                    try {
                        if (guestSnap != null) {
                            when {
                                choice == ConflictResolutionChoice.KEEP_CLOUD && cloudSummary != null -> {
                                    val resolved = GuestMigrationHelper.resolveLocalSnapshotForChoice(
                                        choice = ConflictResolutionChoice.KEEP_CLOUD,
                                        localGuest = guestSnap,
                                        cloudSummary = cloudSummary,
                                        targetUserId = user.uid,
                                        accountDisplayName = user.displayName
                                    )
                                    localSaveStore.save(resolved)
                                    localSaveStore.clear(LocalSaveStore.GUEST_USER_ID)
                                    linkStatusMessage = localizedContext.getString(R.string.link_status_cloud_loaded)
                                }
                                else -> {
                                    val migrated = LocalSaveStore.migrateSnapshotToUser(
                                        guestSnapshot = guestSnap,
                                        targetUserId = user.uid,
                                        accountDisplayName = user.displayName
                                    )
                                    val pushRes = repo.migrateLocalSnapshotToCloud(user.uid, migrated)
                                    val resolved = GuestMigrationHelper.resolveLocalSnapshotForChoice(
                                        choice = ConflictResolutionChoice.KEEP_LOCAL,
                                        localGuest = guestSnap,
                                        cloudSummary = cloudSummary ?: CloudSaveSummary(
                                            profile = migrated.profile,
                                            equipmentCount = migrated.equipment.size,
                                            updatedAtEpochMs = System.currentTimeMillis()
                                        ),
                                        targetUserId = user.uid,
                                        accountDisplayName = user.displayName,
                                        migratedRemoteEquipment = pushRes.getOrNull(),
                                        cloudSyncedSuccessfully = pushRes.isSuccess
                                    )
                                    localSaveStore.save(resolved)
                                    localSaveStore.clear(LocalSaveStore.GUEST_USER_ID)
                                    linkStatusMessage = if (pushRes.isSuccess) {
                                        localizedContext.getString(R.string.link_status_migrated)
                                    } else {
                                        localizedContext.getString(R.string.link_status_pending_online)
                                    }
                                }
                            }
                        }
                        telemetry.logGoogleAccountLinked(hadConflict = cloudSummary != null)
                        pendingConflict = null
                        isLinkingGuest = false
                        activeFirebaseUser = user
                    } finally {
                        isApplyingConflictChoice = false
                    }
                }
            }

            fun startGoogleLinkFlow(capturedGuestSnapshot: LocalSaveSnapshot?) {
                val repo = repository
                if (!firebaseReady || repo == null) {
                    linkError = localizedContext.getString(R.string.firebase_missing_body)
                    return
                }
                isLinkingGuest = true
                linkError = null
                onGoogleSignInClicked(
                    context = localizedContext,
                    credentialManager = credentialManager,
                    onAuthSuccess = {
                        val signedUser = runCatching { Firebase.auth.currentUser }.getOrNull()
                        if (signedUser == null) {
                            isLinkingGuest = false
                            return@onGoogleSignInClicked
                        }
                val guestSnap = capturedGuestSnapshot ?: localSaveStore.load(LocalSaveStore.GUEST_USER_ID)
                if (guestSnap == null) {
                    telemetry.logGoogleAccountLinked(hadConflict = false)
                    isLinkingGuest = false
                    activeFirebaseUser = signedUser
                    linkStatusMessage = localizedContext.getString(R.string.link_status_connected)
                    return@onGoogleSignInClicked
                }
                        scope.launch {
                            val inspectRes = repo.inspectExistingCloudSave(signedUser.uid)
                    inspectRes.onSuccess { existingCloud ->
                        if (existingCloud == null) {
                            finalizeLinkToUser(
                                user = signedUser,
                                guestSnap = guestSnap,
                                choice = ConflictResolutionChoice.KEEP_LOCAL,
                                cloudSummary = null
                            )
                        } else {
                            pendingConflict = PendingGuestCloudConflict(
                                user = signedUser,
                                guestSnapshot = guestSnap,
                                cloudSummary = existingCloud
                            )
                            isLinkingGuest = false
                        }
                    }.onFailure { err ->
                        // Cloud inspection failed (e.g. offline): still preserve local progress under user UID
                        val migrated = LocalSaveStore.migrateSnapshotToUser(
                            guestSnapshot = guestSnap,
                            targetUserId = signedUser.uid,
                            accountDisplayName = signedUser.displayName
                        )
                        localSaveStore.save(migrated)
                        localSaveStore.clear(LocalSaveStore.GUEST_USER_ID)
                        telemetry.logGoogleAccountLinked(hadConflict = false)
                        isLinkingGuest = false
                        activeFirebaseUser = signedUser
                        val detail = err.localizedMessage ?: localizedContext.getString(R.string.link_pending_network)
                        linkStatusMessage = localizedContext.getString(R.string.link_status_offline_fmt, detail)
                    }
                }
            },
            onAuthError = { msg ->
                isLinkingGuest = false
                linkError = msg
            },
            scope = scope,
            onAuthCancelled = { msg ->
                isLinkingGuest = false
                linkError = msg
            }
        )
    }

    pendingConflict?.let { conflict ->
        val (localEntry, cloudEntry) = remember(conflict) {
            GuestMigrationHelper.buildComparison(conflict.guestSnapshot, conflict.cloudSummary)
        }
        CloudConflictChoiceDialog(
            localEntry = localEntry,
            cloudEntry = cloudEntry,
            isApplying = isApplyingConflictChoice,
            onKeepLocal = {
                finalizeLinkToUser(
                    user = conflict.user,
                    guestSnap = conflict.guestSnapshot,
                    choice = ConflictResolutionChoice.KEEP_LOCAL,
                    cloudSummary = conflict.cloudSummary
                )
            },
            onKeepCloud = {
                finalizeLinkToUser(
                    user = conflict.user,
                    guestSnap = conflict.guestSnapshot,
                    choice = ConflictResolutionChoice.KEEP_CLOUD,
                    cloudSummary = conflict.cloudSummary
                )
            },
            onCancelStayGuest = {
                pendingConflict = null
                isLinkingGuest = false
                signOut(credentialManager, scope) {
                    activeFirebaseUser = null
                }
            }
        )
    }

    if (linkError != null) {
        AlertDialog(
            onDismissRequest = { linkError = null },
            containerColor = ObsidianCard,
            title = { Text(stringResource(R.string.link_dialog_title), color = BrightGold) },
            text = { Text(linkError!!, color = TextPrimary) },
            confirmButton = {
                GothicButton(
                    onClick = { linkError = null },
                    containerColor = BurnishedGold,
                    contentColor = ObsidianVoid
                ) {
                    Text(stringResource(R.string.common_ok))
                }
            }
        )
    }

    val user = activeFirebaseUser
    val uid = user?.uid ?: LocalSaveStore.GUEST_USER_ID
    val displayName = user?.displayName?.takeIf { it.isNotBlank() } ?: stringResource(R.string.default_hero_name)

        key(uid) {
            AethelgardApp(
                currentUserId = uid,
                defaultDisplayName = displayName,
                accountEmail = user?.email,
                firebaseAvailable = firebaseReady,
                repository = repository,
                externalTelemetry = telemetry,
                externalSettingsStore = settingsStore,
                isGuestLinkingInProgress = isLinkingGuest || isApplyingConflictChoice,
                externalStatusMessage = linkStatusMessage,
                onConsumeExternalStatusMessage = { linkStatusMessage = null },
                notificationTarget = notificationTarget,
                onConsumeNotificationTarget = onConsumeNotificationTarget,
                onRequestGoogleLink = { capturedSnapshot ->
                    startGoogleLinkFlow(capturedSnapshot)
                }
            )
        }
    }
    }
}
