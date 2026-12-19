package com.example.launcher

import android.app.Application
import android.provider.Settings
import android.view.KeyEvent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.overlay.LauncherAccessibilityService
import com.example.overlay.OverlayBridge
import com.example.overlay.OverlayCommand
import com.example.overlay.OverlayForegroundService
import com.example.permissions.PermissionKind
import com.example.permissions.PermissionManager
import com.example.permissions.PermissionStatus
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LauncherUiState(
    val settings: LauncherSettings = LauncherSettings(),
    val currentScreen: AppScreen = AppScreen.DASHBOARD,
    val apps: List<InstalledApp> = emptyList(),
    val permissions: List<PermissionStatus> = emptyList(),
    val telemetry: SystemTelemetryState = SystemTelemetryState(),
    val notifications: List<LiveNotificationItem> = emptyList(),
    val overlayServiceRunning: Boolean = false,
    val showSetupWizard: Boolean = false,
    val showRestoreLauncherDialog: Boolean = false,
    val isLocked: Boolean = false,
    val unlockFlyInToken: Int = 0,
    val showControlCenter: Boolean = false,
    val showNotificationCenter: Boolean = false,
    val showSpotlight: Boolean = false,
    val jiggleMode: Boolean = false,
    val dynamicIslandExpanded: Boolean = false,
    val openFolder: AppFolder? = null,
    val launchingApp: InstalledApp? = null,
    val launchSourceX: Float = 0.5f,
    val launchSourceY: Float = 0.5f,
    val screenRecordActive: Boolean = false,
    val showStandBy: Boolean = false,
    val toastMessage: String? = null
)

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val context = application.applicationContext
    private val preferences = LauncherPreferences(context)
    private val appsRepository = SystemAppsRepository(context)
    private val systemController = SystemController(context)

    private val _uiState = MutableStateFlow(LauncherUiState())
    val uiState: StateFlow<LauncherUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    init {
        refreshPermissions()
        refreshTelemetry()

        viewModelScope.launch {
            preferences.settingsFlow.collect { settings ->
                _uiState.update { it.copy(settings = settings) }
                if (settings.iphoneModeEnabled && PermissionManager.canDrawOverlays(context)) {
                    runCatching { OverlayForegroundService.start(context) }
                }
            }
        }

        viewModelScope.launch {
            preferences.settingsFlow
                .map { it.appOverrides }
                .distinctUntilChanged()
                .collect { overrides ->
                    val loaded = appsRepository.loadApps(overrides)
                    val currentDock = _uiState.value.settings.dockPackages
                    if (currentDock.isEmpty() && loaded.isNotEmpty()) {
                        val defaultDock = appsRepository.pickDefaultDock(loaded)
                        preferences.updateSettings { it.copy(dockPackages = defaultDock) }
                    }
                    _uiState.update { it.copy(apps = loaded) }
                }
        }

        viewModelScope.launch {
            OverlayBridge.overlayRunning.collect { running ->
                _uiState.update { it.copy(overlayServiceRunning = running) }
            }
        }

        viewModelScope.launch {
            OverlayBridge.notifications.collect { list ->
                _uiState.update { it.copy(notifications = list) }
            }
        }

        viewModelScope.launch {
            OverlayBridge.commands.collect { cmd ->
                when (cmd) {
                    OverlayCommand.OpenControlCenter -> _uiState.update {
                        it.copy(showControlCenter = true, showNotificationCenter = false, showSpotlight = false)
                    }
                    OverlayCommand.OpenNotificationCenter -> _uiState.update {
                        it.copy(showNotificationCenter = true, showControlCenter = false, showSpotlight = false)
                    }
                    OverlayCommand.LockScreen -> _uiState.update {
                        it.copy(isLocked = true, showControlCenter = false, showNotificationCenter = false, showSpotlight = false)
                    }
                    OverlayCommand.GoHome -> _uiState.update {
                        it.copy(
                            currentScreen = AppScreen.HOME,
                            showControlCenter = false,
                            showNotificationCenter = false,
                            showSpotlight = false,
                            openFolder = null,
                            jiggleMode = false
                        )
                    }
                    OverlayCommand.DisableIphoneMode -> setIphoneModeEnabled(false)
                }
            }
        }
    }

    fun refreshPermissions() {
        val statuses = PermissionManager.getAllStatuses(context)
        _uiState.update { it.copy(permissions = statuses) }
    }

    fun refreshTelemetry() {
        _uiState.update { it.copy(telemetry = systemController.readSnapshot(it.telemetry)) }
    }

    fun reloadApps() {
        viewModelScope.launch {
            val loaded = appsRepository.loadApps(_uiState.value.settings.appOverrides)
            _uiState.update { it.copy(apps = loaded) }
        }
    }

    fun setIphoneModeEnabled(enabled: Boolean) {
        viewModelScope.launch {
            if (enabled) {
                refreshPermissions()
                val allGranted = _uiState.value.permissions.all { it.granted }
                preferences.updateSettings { it.copy(iphoneModeEnabled = true) }
                if (PermissionManager.canDrawOverlays(context)) {
                    runCatching { OverlayForegroundService.start(context) }
                }
                _uiState.update {
                    it.copy(
                        showSetupWizard = !allGranted,
                        toastMessage = if (allGranted) "iPhone Mode active" else "Complete setup steps for full experience"
                    )
                }
            } else {
                preferences.updateSettings { it.copy(iphoneModeEnabled = false) }
                OverlayForegroundService.stop(context)
                _uiState.update {
                    it.copy(
                        isLocked = false,
                        showControlCenter = false,
                        showNotificationCenter = false,
                        showSpotlight = false,
                        jiggleMode = false,
                        showSetupWizard = false,
                        showRestoreLauncherDialog = PermissionManager.isDefaultHomeApp(context),
                        toastMessage = "iPhone Mode turned off"
                    )
                }
            }
        }
    }

    fun dismissRestoreLauncherDialog() {
        _uiState.update { it.copy(showRestoreLauncherDialog = false) }
    }

    fun openSystemHomeChooser() {
        _uiState.update { it.copy(showRestoreLauncherDialog = false) }
        PermissionManager.openHomeChooser(context)
    }

    fun showSetupWizard(show: Boolean) {
        refreshPermissions()
        _uiState.update { it.copy(showSetupWizard = show) }
    }

    fun navigateTo(screen: AppScreen) {
        _uiState.update {
            it.copy(
                currentScreen = screen,
                showControlCenter = false,
                showNotificationCenter = false,
                showSpotlight = false,
                openFolder = null,
                jiggleMode = false
            )
        }
        if (screen == AppScreen.DASHBOARD) {
            refreshPermissions()
        }
    }

    fun setShowControlCenter(show: Boolean) {
        if (show) refreshTelemetry()
        _uiState.update {
            it.copy(showControlCenter = show, showNotificationCenter = if (show) false else it.showNotificationCenter)
        }
    }

    fun setShowNotificationCenter(show: Boolean) {
        _uiState.update {
            it.copy(showNotificationCenter = show, showControlCenter = if (show) false else it.showControlCenter)
        }
    }

    fun setShowSpotlight(show: Boolean) {
        _uiState.update { it.copy(showSpotlight = show) }
    }

    fun setJiggleMode(enabled: Boolean) {
        _uiState.update { it.copy(jiggleMode = enabled) }
    }

    fun setDynamicIslandExpanded(expanded: Boolean) {
        _uiState.update { it.copy(dynamicIslandExpanded = expanded) }
    }

    fun lockNow() {
        _uiState.update {
            it.copy(
                isLocked = true,
                showControlCenter = false,
                showNotificationCenter = false,
                showSpotlight = false,
                openFolder = null,
                jiggleMode = false
            )
        }
    }

    fun unlockHome() {
        _uiState.update {
            it.copy(
                isLocked = false,
                showStandBy = false,
                currentScreen = AppScreen.HOME,
                unlockFlyInToken = it.unlockFlyInToken + 1
            )
        }
    }

    fun setShowStandBy(show: Boolean) {
        if (show) refreshTelemetry()
        _uiState.update {
            it.copy(
                showStandBy = show,
                showControlCenter = false,
                showNotificationCenter = false,
                showSpotlight = false
            )
        }
    }

    fun triggerActionButton() {
        when (_uiState.value.settings.actionButtonAction) {
            ActionButtonAction.SILENT_FOCUS -> {
                toggleDnd()
                _uiState.update { it.copy(toastMessage = "Focus toggled") }
            }
            ActionButtonAction.CAMERA -> launchCamera()
            ActionButtonAction.FLASHLIGHT -> toggleFlashlight()
            ActionButtonAction.CONTROL_CENTER -> setShowControlCenter(true)
            ActionButtonAction.SPOTLIGHT -> setShowSpotlight(true)
            ActionButtonAction.STANDBY -> setShowStandBy(true)
        }
    }

    fun triggerLockShortcut(action: LockShortcutAction) {
        when (action) {
            LockShortcutAction.FLASHLIGHT -> toggleFlashlight()
            LockShortcutAction.CAMERA -> launchCamera()
            LockShortcutAction.CALCULATOR -> {
                unlockHome()
                launchCalculator()
            }
            LockShortcutAction.TIMER -> {
                toggleTimer()
                _uiState.update { it.copy(toastMessage = if (_uiState.value.telemetry.timerRunning) "Timer started" else "Timer stopped") }
            }
            LockShortcutAction.FOCUS -> toggleDnd()
            LockShortcutAction.SPOTLIGHT -> {
                unlockHome()
                setShowSpotlight(true)
            }
            LockShortcutAction.SETTINGS -> {
                unlockHome()
                navigateTo(AppScreen.SETTINGS)
            }
            LockShortcutAction.NONE -> Unit
        }
    }

    fun openFolder(folder: AppFolder?) {
        _uiState.update { it.copy(openFolder = folder) }
    }

    fun launchApp(app: InstalledApp, originX: Float = 0.5f, originY: Float = 0.5f) {
        if (app.isInternal) {
            when (app.internalRoute) {
                "settings" -> navigateTo(AppScreen.SETTINGS)
                "dashboard" -> navigateTo(AppScreen.DASHBOARD)
                "lock" -> lockNow()
            }
            return
        }
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    launchingApp = app,
                    launchSourceX = originX,
                    launchSourceY = originY,
                    showSpotlight = false,
                    openFolder = null
                )
            }
            delay(260)
            appsRepository.launchApp(app)
            delay(180)
            _uiState.update { it.copy(launchingApp = null) }
        }
    }

    fun launchDialer() = appsRepository.launchDialer()
    fun launchCamera() = appsRepository.launchCamera()
    fun launchCalculator() = appsRepository.launchCalculator()
    fun launchMessages() = appsRepository.launchMessages()
    fun launchBrowser() = appsRepository.launchBrowser()

    fun updateBrightness(value: Float) {
        val clamped = value.coerceIn(0.05f, 1f)
        _uiState.update { it.copy(telemetry = it.telemetry.copy(brightness = clamped)) }
        if (!systemController.setBrightness(clamped)) {
            _uiState.update { it.copy(toastMessage = "Grant Modify System Settings to control brightness") }
        }
    }

    fun updateVolume(value: Float) {
        val clamped = value.coerceIn(0f, 1f)
        _uiState.update { it.copy(telemetry = it.telemetry.copy(mediaVolume = clamped)) }
        systemController.setMediaVolume(clamped)
    }

    fun toggleFlashlight() {
        val next = !_uiState.value.telemetry.flashlightOn
        val ok = systemController.setFlashlight(next)
        if (ok) {
            _uiState.update { it.copy(telemetry = it.telemetry.copy(flashlightOn = next)) }
        } else {
            _uiState.update {
                it.copy(
                    telemetry = it.telemetry.copy(flashlightOn = next),
                    toastMessage = if (!it.telemetry.hasFlashlight) "Flashlight unavailable on this device" else null
                )
            }
        }
    }

    fun toggleAutoRotate() {
        val next = !_uiState.value.telemetry.autoRotateEnabled
        if (systemController.setAutoRotate(next)) {
            _uiState.update { it.copy(telemetry = it.telemetry.copy(autoRotateEnabled = next)) }
        } else {
            _uiState.update { it.copy(toastMessage = "Grant Modify System Settings for orientation lock") }
        }
    }

    fun toggleDnd() {
        val next = !_uiState.value.telemetry.dndEnabled
        if (systemController.toggleDnd(next)) {
            _uiState.update { it.copy(telemetry = it.telemetry.copy(dndEnabled = next)) }
        } else {
            _uiState.update { it.copy(toastMessage = "Allow Do Not Disturb access to toggle focus mode") }
        }
    }

    fun openWifiPanel() = systemController.openConnectivityPanel(Settings.ACTION_WIFI_SETTINGS)
    fun openBluetoothPanel() = systemController.openConnectivityPanel(Settings.ACTION_BLUETOOTH_SETTINGS)
    fun openAirplanePanel() = systemController.openConnectivityPanel(Settings.ACTION_AIRPLANE_MODE_SETTINGS)
    fun openMobileDataPanel() = systemController.openConnectivityPanel(Settings.ACTION_DATA_ROAMING_SETTINGS)

    fun toggleMediaPlayPause() {
        val playing = !_uiState.value.telemetry.mediaPlaying
        systemController.dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
        _uiState.update {
            it.copy(
                telemetry = it.telemetry.copy(
                    mediaPlaying = playing,
                    mediaTitle = if (playing) "Now Playing" else "Paused"
                )
            )
        }
    }

    fun mediaPrevious() = systemController.dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS)
    fun mediaNext() = systemController.dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT)

    fun toggleTimer() {
        val current = _uiState.value.telemetry
        if (current.timerRunning) {
            timerJob?.cancel()
            _uiState.update { it.copy(telemetry = it.telemetry.copy(timerRunning = false, activeTimerSeconds = 0)) }
        } else {
            val startSec = if (current.activeTimerSeconds > 0) current.activeTimerSeconds else 60
            _uiState.update { it.copy(telemetry = it.telemetry.copy(timerRunning = true, activeTimerSeconds = startSec)) }
            timerJob?.cancel()
            timerJob = viewModelScope.launch {
                while (true) {
                    delay(1000)
                    val s = _uiState.value.telemetry.activeTimerSeconds
                    if (s <= 1) {
                        _uiState.update {
                            it.copy(
                                telemetry = it.telemetry.copy(timerRunning = false, activeTimerSeconds = 0),
                                toastMessage = "Timer complete"
                            )
                        }
                        break
                    } else {
                        _uiState.update {
                            it.copy(telemetry = it.telemetry.copy(activeTimerSeconds = s - 1))
                        }
                    }
                }
            }
        }
    }

    fun toggleScreenRecordIndicator() {
        val next = !_uiState.value.screenRecordActive
        _uiState.update {
            it.copy(
                screenRecordActive = next,
                toastMessage = if (next) "Screen record indicator active" else "Screen record stopped"
            )
        }
    }

    fun dismissNotification(key: String) {
        OverlayBridge.onDismissNotification?.invoke(key)
        _uiState.update { it.copy(notifications = it.notifications.filterNot { n -> n.key == key }) }
    }

    fun clearAllNotifications() {
        OverlayBridge.onClearAllNotifications?.invoke()
        _uiState.update { it.copy(notifications = emptyList()) }
    }

    fun openNotification(key: String) {
        OverlayBridge.onOpenNotification?.invoke(key)
        _uiState.update { it.copy(showNotificationCenter = false) }
    }

    fun renameApp(packageName: String, newName: String) {
        viewModelScope.launch {
            preferences.updateSettings { settings ->
                val prev = settings.appOverrides[packageName] ?: AppOverride()
                val updated = settings.appOverrides.toMutableMap().apply {
                    put(packageName, prev.copy(customLabel = newName.trim().ifBlank { null }))
                }
                settings.copy(appOverrides = updated)
            }
        }
    }

    fun changeAppIcon(packageName: String, iconPackId: String?, customImageUri: String?) {
        viewModelScope.launch {
            preferences.updateSettings { settings ->
                val prev = settings.appOverrides[packageName] ?: AppOverride()
                val updated = settings.appOverrides.toMutableMap().apply {
                    put(
                        packageName,
                        prev.copy(
                            iconPackId = iconPackId ?: prev.iconPackId,
                            customImageUri = customImageUri
                        )
                    )
                }
                settings.copy(appOverrides = updated)
            }
        }
    }

    fun createOrAddToFolder(sourcePkg: String, targetPkg: String) {
        if (sourcePkg == targetPkg) return
        viewModelScope.launch {
            preferences.updateSettings { settings ->
                val existing = settings.folders.firstOrNull { targetPkg in it.packageNames }
                val updatedFolders = if (existing != null) {
                    settings.folders.map { folder ->
                        if (folder.id == existing.id && sourcePkg !in folder.packageNames) {
                            folder.copy(packageNames = folder.packageNames + sourcePkg)
                        } else folder
                    }
                } else {
                    val targetApp = _uiState.value.apps.firstOrNull { it.packageName == targetPkg }
                    val name = targetApp?.category?.displayName?.split(" ")?.firstOrNull() ?: "Folder"
                    settings.folders + AppFolder(
                        id = "folder_${System.currentTimeMillis()}",
                        name = name,
                        packageNames = listOf(targetPkg, sourcePkg)
                    )
                }
                settings.copy(folders = updatedFolders)
            }
        }
    }

    fun renameFolder(folderId: String, name: String) {
        viewModelScope.launch {
            preferences.updateSettings { settings ->
                val updated = settings.folders.map {
                    if (it.id == folderId) it.copy(name = name.trim().ifBlank { "Folder" }) else it
                }
                settings.copy(folders = updated)
            }
            _uiState.update { state ->
                state.copy(
                    openFolder = state.openFolder?.let {
                        if (it.id == folderId) it.copy(name = name.trim().ifBlank { "Folder" }) else it
                    }
                )
            }
        }
    }

    fun toggleWidgetSize(widgetId: String) {
        viewModelScope.launch {
            preferences.updateSettings { settings ->
                val updated = settings.widgets.map { w ->
                    if (w.id == widgetId) {
                        w.copy(size = if (w.size == WidgetSize.SMALL) WidgetSize.MEDIUM else WidgetSize.SMALL)
                    } else w
                }
                settings.copy(widgets = updated)
            }
        }
    }

    fun cycleDockApp(packageName: String) {
        viewModelScope.launch {
            preferences.updateSettings { settings ->
                val list = settings.dockPackages.toMutableList()
                if (packageName in list) {
                    list.remove(packageName)
                } else {
                    if (list.size >= 4) list.removeAt(list.lastIndex)
                    list.add(packageName)
                }
                settings.copy(dockPackages = list)
            }
        }
    }

    fun addWidget(type: WidgetType) {
        viewModelScope.launch {
            preferences.updateSettings { settings ->
                if (settings.widgets.any { it.type == type }) return@updateSettings settings
                settings.copy(widgets = settings.widgets + HomeWidgetConfig("w_${type.id}_${System.currentTimeMillis()}", type, WidgetSize.SMALL))
            }
        }
    }

    fun removeWidget(widgetId: String) {
        viewModelScope.launch {
            preferences.updateSettings { settings ->
                settings.copy(widgets = settings.widgets.filterNot { it.id == widgetId })
            }
        }
    }

    fun updateSettings(transform: (LauncherSettings) -> LauncherSettings) {
        viewModelScope.launch {
            preferences.updateSettings(transform)
        }
    }

    fun performAccessibilityAction(action: String) {
        val ok = when (action) {
            "home" -> LauncherAccessibilityService.performHome()
            "back" -> LauncherAccessibilityService.performBack()
            "recents" -> LauncherAccessibilityService.performRecents()
            "lock" -> LauncherAccessibilityService.performLockScreen()
            else -> false
        }
        if (!ok && action == "lock") {
            lockNow()
        } else if (!ok && action == "home") {
            navigateTo(AppScreen.HOME)
        }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    fun openSystemShortcut(action: String) {
        PermissionManager.openSystemShortcut(context, action)
    }

    fun requestPermission(kind: PermissionKind) = PermissionManager.buildRequestIntent(context, kind)

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }
}
