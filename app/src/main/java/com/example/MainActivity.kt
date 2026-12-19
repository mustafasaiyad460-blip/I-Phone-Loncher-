package com.example

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.controlcenter.ControlCenterOverlay
import com.example.controlcenter.NotificationCenterOverlay
import com.example.launcher.AppScreen
import com.example.launcher.FolderOverlayModal
import com.example.launcher.HomeScreen
import com.example.launcher.LauncherViewModel
import com.example.launcher.SpotlightOverlay
import com.example.lockscreen.LockScreenOverlay
import com.example.overlay.AssistiveTouchOverlay
import com.example.overlay.IosStatusBarOverlay
import com.example.permissions.PermissionKind
import com.example.settings.DashboardScreen
import com.example.settings.SettingsScreen
import com.example.settings.SetupWizardSheet
import com.example.ui.theme.IphoneLauncherTheme
import com.example.ui.theme.LauncherWallpaperBackground
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    companion object {
        const val EXTRA_SHOW_LOCK_SCREEN = "com.example.extra.SHOW_LOCK_SCREEN"
    }

    private val viewModel: LauncherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        configureLockScreenWindowFlags()
        handleIncomingIntent(intent)

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()

            // Hide Android's native status bar on Home, Lock Screen & StandBy so only the sleek iOS status bar is visible
            val hideNativeStatusBar = state.currentScreen == AppScreen.HOME || state.isLocked || state.showStandBy
            LaunchedEffect(hideNativeStatusBar) {
                val controller = WindowCompat.getInsetsController(window, window.decorView)
                controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                if (hideNativeStatusBar) {
                    controller.hide(WindowInsetsCompat.Type.statusBars())
                } else {
                    controller.show(WindowInsetsCompat.Type.statusBars())
                }
            }

            IphoneLauncherTheme(darkTheme = state.settings.darkMode) {
                IphoneLauncherRoot(viewModel = viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun configureLockScreenWindowFlags() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            )
        }
    }

    private fun handleIncomingIntent(intent: Intent?) {
        when {
            intent?.getBooleanExtra(EXTRA_SHOW_LOCK_SCREEN, false) == true -> {
                viewModel.lockNow()
            }
            intent?.hasCategory(Intent.CATEGORY_HOME) == true -> {
                viewModel.navigateTo(AppScreen.HOME)
            }
        }
    }
}

@Composable
private fun IphoneLauncherRoot(viewModel: LauncherViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        viewModel.refreshPermissions()
        viewModel.refreshTelemetry()
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshPermissions()
                viewModel.refreshTelemetry()
                viewModel.reloadApps()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(state.toastMessage) {
        if (state.toastMessage != null) {
            delay(2600)
            viewModel.clearToast()
        }
    }

    // Back handling for overlays
    BackHandler(
        enabled = state.showControlCenter || state.showNotificationCenter ||
            state.showSpotlight || state.openFolder != null || state.jiggleMode
    ) {
        when {
            state.showControlCenter -> viewModel.setShowControlCenter(false)
            state.showNotificationCenter -> viewModel.setShowNotificationCenter(false)
            state.showSpotlight -> viewModel.setShowSpotlight(false)
            state.openFolder != null -> viewModel.openFolder(null)
            state.jiggleMode -> viewModel.setJiggleMode(false)
        }
    }

    val blurActive = state.showControlCenter || state.showNotificationCenter ||
        state.showSpotlight || state.openFolder != null

    Box(modifier = Modifier.fillMaxSize()) {
        // Primary Content
        when (state.currentScreen) {
            AppScreen.DASHBOARD -> {
                DashboardScreen(
                    state = state,
                    onToggleMasterMode = { viewModel.setIphoneModeEnabled(it) },
                    onOpenSetupWizard = { viewModel.showSetupWizard(true) },
                    onRequestPermission = { kind ->
                        runCatching { permissionLauncher.launch(viewModel.requestPermission(kind)) }
                    },
                    onOpenHome = { viewModel.navigateTo(AppScreen.HOME) },
                    onOpenSettings = { viewModel.navigateTo(AppScreen.SETTINGS) },
                    onPreviewLock = { viewModel.lockNow() },
                    onOpenControlCenter = { viewModel.setShowControlCenter(true) },
                    onDismissRestoreDialog = { viewModel.dismissRestoreLauncherDialog() },
                    onOpenSystemHomeChooser = { viewModel.openSystemHomeChooser() }
                )
            }

            AppScreen.HOME -> {
                Box(modifier = Modifier.fillMaxSize()) {
                    LauncherWallpaperBackground(
                        wallpaper = state.settings.wallpaper,
                        customWallpaperUri = state.settings.customWallpaperUri,
                        blurRadius = if (blurActive) 26.dp else 0.dp,
                        dimAlpha = if (blurActive) 0.25f else 0.05f
                    )

                    HomeScreen(
                        state = state,
                        onLaunchApp = { app, ox, oy -> viewModel.launchApp(app, ox, oy) },
                        onOpenControlCenter = { viewModel.setShowControlCenter(true) },
                        onOpenNotificationCenter = { viewModel.setShowNotificationCenter(true) },
                        onOpenSpotlight = { viewModel.setShowSpotlight(true) },
                        onSetJiggleMode = { viewModel.setJiggleMode(it) },
                        onRenameApp = { pkg, name -> viewModel.renameApp(pkg, name) },
                        onChangeAppIcon = { pkg, packId, uri -> viewModel.changeAppIcon(pkg, packId, uri) },
                        onCreateOrAddToFolder = { src, tgt -> viewModel.createOrAddToFolder(src, tgt) },
                        onOpenFolder = { viewModel.openFolder(it) },
                        onCycleDockApp = { viewModel.cycleDockApp(it) },
                        onToggleWidgetSize = { viewModel.toggleWidgetSize(it) },
                        onAddWidget = { viewModel.addWidget(it) },
                        onRemoveWidget = { viewModel.removeWidget(it) },
                        onUpdateSettings = { viewModel.updateSettings(it) }
                    )

                    IosStatusBarOverlay(
                        telemetry = state.telemetry,
                        dynamicIslandEnabled = state.settings.dynamicIslandEnabled,
                        dynamicIslandExpanded = state.dynamicIslandExpanded,
                        screenRecordActive = state.screenRecordActive,
                        onToggleIsland = { viewModel.setDynamicIslandExpanded(!state.dynamicIslandExpanded) },
                        onToggleTimer = { viewModel.toggleTimer() },
                        onTogglePlayPause = { viewModel.toggleMediaPlayPause() },
                        onLeftClick = { viewModel.setShowNotificationCenter(true) },
                        onRightClick = { viewModel.setShowControlCenter(true) }
                    )
                }
            }

            AppScreen.SETTINGS -> {
                SettingsScreen(
                    settings = state.settings,
                    grantedPermissionsCount = state.permissions.count { it.granted },
                    totalPermissionsCount = state.permissions.size,
                    onBack = { viewModel.navigateTo(AppScreen.HOME) },
                    onToggleMasterMode = { viewModel.setIphoneModeEnabled(it) },
                    onOpenPermissions = { viewModel.navigateTo(AppScreen.DASHBOARD) },
                    onPreviewLock = { viewModel.lockNow() },
                    onOpenStandBy = { viewModel.setShowStandBy(true) },
                    onUpdateSettings = { viewModel.updateSettings(it) },
                    onOpenSystemShortcut = { viewModel.openSystemShortcut(it) }
                )
            }
        }

        // Virtual iPhone 16/17 Hardware Edge Triggers (Action Button & Camera Control)
        if (!state.isLocked && !state.showStandBy && state.currentScreen == AppScreen.HOME) {
            com.example.launcher.HardwareEdgeButtons(
                actionButtonEnabled = state.settings.actionButtonEnabled,
                cameraControlEnabled = state.settings.cameraControlEnabled,
                onActionButtonTrigger = { viewModel.triggerActionButton() },
                onCameraControlTrigger = { viewModel.launchCamera() }
            )
        }

        // Open Folder Modal
        state.openFolder?.let { folder ->
            FolderOverlayModal(
                folder = folder,
                allApps = state.apps,
                onRename = { viewModel.renameFolder(folder.id, it) },
                onLaunchApp = { app -> viewModel.launchApp(app) },
                onDismiss = { viewModel.openFolder(null) }
            )
        }

        // Spotlight Overlay
        SpotlightOverlay(
            visible = state.showSpotlight,
            apps = state.apps,
            onLaunchApp = { app -> viewModel.launchApp(app) },
            onOpenControlCenter = { viewModel.setShowControlCenter(true) },
            onOpenSettings = { viewModel.navigateTo(AppScreen.SETTINGS) },
            onLockScreen = { viewModel.lockNow() },
            onDismiss = { viewModel.setShowSpotlight(false) }
        )

        // Multi-Page Liquid Glass Control Center Overlay
        ControlCenterOverlay(
            visible = state.showControlCenter,
            settings = state.settings,
            telemetry = state.telemetry,
            screenRecordActive = state.screenRecordActive,
            onBrightnessChange = { viewModel.updateBrightness(it) },
            onVolumeChange = { viewModel.updateVolume(it) },
            onWifiClick = { viewModel.openWifiPanel() },
            onBluetoothClick = { viewModel.openBluetoothPanel() },
            onAirplaneClick = { viewModel.openAirplanePanel() },
            onMobileDataClick = { viewModel.openMobileDataPanel() },
            onToggleAutoRotate = { viewModel.toggleAutoRotate() },
            onToggleDnd = { viewModel.toggleDnd() },
            onToggleFlashlight = { viewModel.toggleFlashlight() },
            onToggleTimer = { viewModel.toggleTimer() },
            onOpenCalculator = { viewModel.launchCalculator() },
            onOpenCamera = { viewModel.launchCamera() },
            onToggleScreenRecord = { viewModel.toggleScreenRecordIndicator() },
            onMediaPlayPause = { viewModel.toggleMediaPlayPause() },
            onMediaPrev = { viewModel.mediaPrevious() },
            onMediaNext = { viewModel.mediaNext() },
            onLockScreen = { viewModel.lockNow() },
            onDismiss = { viewModel.setShowControlCenter(false) }
        )

        // Notification Center Overlay
        val notifGranted = state.permissions.firstOrNull { it.kind == PermissionKind.NOTIFICATION_LISTENER }?.granted == true
        NotificationCenterOverlay(
            visible = state.showNotificationCenter,
            notifications = state.notifications,
            notificationAccessGranted = notifGranted,
            onGrantNotificationAccess = {
                runCatching {
                    permissionLauncher.launch(viewModel.requestPermission(PermissionKind.NOTIFICATION_LISTENER))
                }
            },
            onOpenNotification = { viewModel.openNotification(it) },
            onDismissNotification = { viewModel.dismissNotification(it) },
            onClearAll = { viewModel.clearAllNotifications() },
            onDismiss = { viewModel.setShowNotificationCenter(false) }
        )

        // AssistiveTouch Floating Button
        AssistiveTouchOverlay(
            enabled = state.settings.assistiveTouchEnabled && !state.isLocked && !state.showStandBy,
            position = state.settings.assistivePosition,
            onHome = { viewModel.performAccessibilityAction("home") },
            onLock = { viewModel.performAccessibilityAction("lock") },
            onControlCenter = { viewModel.setShowControlCenter(true) },
            onNotifications = { viewModel.setShowNotificationCenter(true) },
            onRecents = { viewModel.performAccessibilityAction("recents") },
            onDashboard = { viewModel.navigateTo(AppScreen.DASHBOARD) }
        )

        // Lock Screen Overlay (iOS 26 Adaptive Tall Glass Clock + Customizable Shortcuts)
        LockScreenOverlay(
            visible = state.isLocked && !state.showStandBy,
            settings = state.settings,
            telemetry = state.telemetry,
            notifications = state.notifications,
            onTriggerShortcut = { action -> viewModel.triggerLockShortcut(action) },
            onOpenStandBy = { viewModel.setShowStandBy(true) },
            onDismissNotification = { viewModel.dismissNotification(it) },
            onOpenNotification = { viewModel.openNotification(it) },
            onUnlock = { viewModel.unlockHome() }
        )

        // Always-On StandBy Bedside Mode Overlay
        com.example.lockscreen.StandByOverlay(
            visible = state.showStandBy,
            telemetry = state.telemetry,
            onDismiss = { viewModel.setShowStandBy(false) }
        )

        // Guided Permission Setup Wizard Sheet
        if (state.showSetupWizard) {
            SetupWizardSheet(
                permissions = state.permissions,
                onRequestPermission = { kind ->
                    runCatching { permissionLauncher.launch(viewModel.requestPermission(kind)) }
                },
                onContinueToHome = {
                    viewModel.showSetupWizard(false)
                    viewModel.navigateTo(AppScreen.HOME)
                },
                onDismiss = { viewModel.showSetupWizard(false) }
            )
        }

        // Translucent iOS Toast Pill
        val navBot = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        AnimatedVisibility(
            visible = state.toastMessage != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = navBot + 96.dp, start = 24.dp, end = 24.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color.Black.copy(alpha = 0.82f))
                    .padding(horizontal = 18.dp, vertical = 10.dp)
            ) {
                Text(
                    text = state.toastMessage.orEmpty(),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White
                )
            }
        }
    }
}
