package com.example.settings

import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.material.icons.automirrored.rounded.ArrowBackIos
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.launcher.ActionButtonAction
import com.example.launcher.AnimationSpeed
import com.example.launcher.AssistivePosition
import com.example.launcher.IconAppearanceStyle
import com.example.launcher.IconTintPreset
import com.example.launcher.LauncherSettings
import com.example.launcher.LockClockColor
import com.example.launcher.LockClockStyle
import com.example.launcher.LockShortcutAction
import com.example.launcher.SurfaceMaterialMode
import com.example.launcher.WallpaperOption
import com.example.ui.theme.IosBlue
import com.example.ui.theme.IosGreen
import com.example.ui.theme.IosIndigo
import com.example.ui.theme.IosOrange
import com.example.ui.theme.IosRed
import com.example.ui.theme.IosSwitch

@Composable
fun SettingsScreen(
    settings: LauncherSettings,
    grantedPermissionsCount: Int,
    totalPermissionsCount: Int,
    onBack: () -> Unit,
    onToggleMasterMode: (Boolean) -> Unit,
    onOpenPermissions: () -> Unit,
    onPreviewLock: () -> Unit,
    onOpenStandBy: () -> Unit,
    onUpdateSettings: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onOpenSystemShortcut: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    val wallpaperPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onUpdateSettings {
                it.copy(wallpaper = WallpaperOption.CUSTOM, customWallpaperUri = uri.toString())
            }
        }
    }

    val topPad = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val botPad = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = topPad + 12.dp,
                bottom = botPad + 36.dp
            ),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Large iOS Navigation Title + Search Bar + Profile Banner Card
            item {
                var settingsQuery by remember { mutableStateOf("") }
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_button")) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBackIos,
                                contentDescription = "Back",
                                tint = IosBlue,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Text(
                            text = "Home",
                            style = MaterialTheme.typography.titleMedium,
                            color = IosBlue,
                            modifier = Modifier.clickable(onClick = onBack)
                        )
                    }
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                    // Authentic iOS Settings Search Pill
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search settings",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Box(modifier = Modifier.weight(1f)) {
                            if (settingsQuery.isEmpty()) {
                                Text(
                                    text = "Search",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            BasicTextField(
                                value = settingsQuery,
                                onValueChange = { settingsQuery = it },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                                cursorBrush = SolidColor(IosBlue),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    // Authentic iOS Top Profile / Mode Card
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .clickable(onClick = onOpenPermissions)
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(listOf(IosBlue, IosIndigo))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "iPhone Launcher",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "iOS 26 Experience · $grantedPermissionsCount/$totalPermissionsCount Permissions",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Section 1: iPhone Mode & Permissions
            item {
                SettingsSection("IPHONE MODE") {
                    SettingsToggleRow(
                        icon = Icons.Rounded.Home,
                        iconBg = IosGreen,
                        title = "iPhone Mode",
                        subtitle = if (settings.iphoneModeEnabled) "Active" else "Off",
                        checked = settings.iphoneModeEnabled,
                        onCheckedChange = onToggleMasterMode
                    )
                    SettingsDivider()
                    SettingsNavRow(
                        icon = Icons.Rounded.Security,
                        iconBg = IosBlue,
                        title = "Permission Manager",
                        trailingText = "$grantedPermissionsCount/$totalPermissionsCount",
                        onClick = onOpenPermissions
                    )
                    SettingsDivider()
                    SettingsToggleRow(
                        icon = Icons.Rounded.DarkMode,
                        iconBg = IosIndigo,
                        title = "Dark Mode",
                        checked = settings.darkMode,
                        onCheckedChange = { dark -> onUpdateSettings { it.copy(darkMode = dark) } }
                    )
                }
            }

            // Section 2: Lock Screen & Wallpaper
            item {
                SettingsSection("LOCK SCREEN & WALLPAPER") {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            WallpaperThumb(
                                resId = R.drawable.img_wallpaper_aurora,
                                label = "Aurora",
                                selected = settings.wallpaper == WallpaperOption.AURORA,
                                onClick = { onUpdateSettings { it.copy(wallpaper = WallpaperOption.AURORA) } }
                            )
                            WallpaperThumb(
                                resId = R.drawable.img_wallpaper_sunset,
                                label = "Sunset",
                                selected = settings.wallpaper == WallpaperOption.SUNSET,
                                onClick = { onUpdateSettings { it.copy(wallpaper = WallpaperOption.SUNSET) } }
                            )
                            WallpaperThumb(
                                resId = R.drawable.img_wallpaper_desert,
                                label = "Titanium",
                                selected = settings.wallpaper == WallpaperOption.DESERT,
                                onClick = { onUpdateSettings { it.copy(wallpaper = WallpaperOption.DESERT) } }
                            )
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.clickable {
                                    wallpaperPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 72.dp, height = 112.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .border(
                                            width = if (settings.wallpaper == WallpaperOption.CUSTOM) 2.5.dp else 1.dp,
                                            color = if (settings.wallpaper == WallpaperOption.CUSTOM) IosBlue else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                                            shape = RoundedCornerShape(14.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AddPhotoAlternate,
                                        contentDescription = "Pick custom wallpaper",
                                        tint = IosBlue
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Gallery", style = MaterialTheme.typography.labelSmall)
                            }
                        }

                        // Clock Style Chips
                        Text("Clock Font", style = MaterialTheme.typography.labelLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            LockClockStyle.entries.forEach { style ->
                                PillChip(
                                    label = style.label,
                                    selected = settings.lockClockStyle == style,
                                    onClick = { onUpdateSettings { it.copy(lockClockStyle = style) } }
                                )
                            }
                        }

                        // Clock Color Dots
                        Text("Clock Color", style = MaterialTheme.typography.labelLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            LockClockColor.entries.forEach { c ->
                                val selected = settings.lockClockColor == c
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(Color(c.hex))
                                        .border(
                                            width = if (selected) 3.dp else 1.dp,
                                            color = if (selected) IosBlue else Color.Gray.copy(alpha = 0.4f),
                                            shape = CircleShape
                                        )
                                        .clickable { onUpdateSettings { it.copy(lockClockColor = c) } }
                                )
                            }
                        }

                        // Lock Screen Shortcuts
                        Text("Bottom-Left Shortcut", style = MaterialTheme.typography.labelLarge)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            LockShortcutAction.entries.forEach { act ->
                                PillChip(act.label, settings.lockLeftShortcut == act) {
                                    onUpdateSettings { it.copy(lockLeftShortcut = act) }
                                }
                            }
                        }
                        Text("Bottom-Right Shortcut", style = MaterialTheme.typography.labelLarge)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            LockShortcutAction.entries.forEach { act ->
                                PillChip(act.label, settings.lockRightShortcut == act) {
                                    onUpdateSettings { it.copy(lockRightShortcut = act) }
                                }
                            }
                        }
                    }
                    SettingsDivider()
                    SettingsToggleRow(
                        icon = Icons.Rounded.Lock,
                        iconBg = IosBlue,
                        title = "Liquid Glass Clock",
                        checked = settings.lockClockGlass,
                        onCheckedChange = { v -> onUpdateSettings { it.copy(lockClockGlass = v) } }
                    )
                    SettingsDivider()
                    SettingsToggleRow(
                        icon = Icons.Rounded.Lock,
                        iconBg = IosIndigo,
                        title = "Tall Adaptive Clock",
                        checked = settings.lockClockTall,
                        onCheckedChange = { v -> onUpdateSettings { it.copy(lockClockTall = v) } }
                    )
                    SettingsDivider()
                    SettingsNavRow(
                        icon = Icons.Rounded.Lock,
                        iconBg = IosIndigo,
                        title = "Preview Lock Screen",
                        onClick = onPreviewLock
                    )
                    SettingsDivider()
                    SettingsNavRow(
                        icon = Icons.Rounded.Bedtime,
                        iconBg = Color.Black,
                        title = "Launch StandBy Mode",
                        onClick = onOpenStandBy
                    )
                }
            }

            // Section 3: Liquid Glass & Icon Style (iOS 26 / iPhone 17)
            item {
                SettingsSection("LIQUID GLASS & ICON STYLE") {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Interface Material", style = MaterialTheme.typography.bodyLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SurfaceMaterialMode.entries.forEach { mode ->
                                PillChip(mode.label, settings.surfaceMaterial == mode) {
                                    onUpdateSettings { it.copy(surfaceMaterial = mode) }
                                }
                            }
                        }
                        Text("Icon Appearance", style = MaterialTheme.typography.bodyLarge)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            IconAppearanceStyle.entries.forEach { st ->
                                PillChip(st.label, settings.iconAppearance == st) {
                                    onUpdateSettings { it.copy(iconAppearance = st) }
                                }
                            }
                        }
                        if (settings.iconAppearance == IconAppearanceStyle.TINTED) {
                            Text("Hardware Tint Match", style = MaterialTheme.typography.labelLarge)
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                IconTintPreset.entries.forEach { preset ->
                                    val selected = settings.iconTint == preset
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(CircleShape)
                                            .background(Color(preset.hex))
                                            .border(
                                                width = if (selected) 3.dp else 1.dp,
                                                color = if (selected) IosBlue else Color.Gray.copy(alpha = 0.4f),
                                                shape = CircleShape
                                            )
                                            .clickable { onUpdateSettings { it.copy(iconTint = preset) } }
                                    )
                                }
                            }
                        }
                    }
                    SettingsDivider()
                    SettingsToggleRow(
                        icon = Icons.Rounded.Wallpaper,
                        iconBg = IosBlue,
                        title = "Large Icons (Hide Labels)",
                        checked = settings.largeIcons,
                        onCheckedChange = { v -> onUpdateSettings { it.copy(largeIcons = v) } }
                    )
                }
            }

            // Section 4: Action Button & Camera Control
            item {
                SettingsSection("ACTION BUTTON & CAMERA CONTROL") {
                    SettingsToggleRow(
                        icon = Icons.Rounded.Bolt,
                        iconBg = IosOrange,
                        title = "Action Button",
                        subtitle = "Left edge quick trigger",
                        checked = settings.actionButtonEnabled,
                        onCheckedChange = { v -> onUpdateSettings { it.copy(actionButtonEnabled = v) } }
                    )
                    if (settings.actionButtonEnabled) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ActionButtonAction.entries.forEach { act ->
                                PillChip(act.label, settings.actionButtonAction == act) {
                                    onUpdateSettings { it.copy(actionButtonAction = act) }
                                }
                            }
                        }
                    }
                    SettingsDivider()
                    SettingsToggleRow(
                        icon = Icons.Rounded.CameraAlt,
                        iconBg = Color(0xFF3A3A3C),
                        title = "Camera Control Button",
                        subtitle = "Lower-right instant shutter",
                        checked = settings.cameraControlEnabled,
                        onCheckedChange = { v -> onUpdateSettings { it.copy(cameraControlEnabled = v) } }
                    )
                }
            }

            // Section 3: Home Screen & Icons
            item {
                SettingsSection("HOME SCREEN & ICONS") {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Grid Columns", style = MaterialTheme.typography.bodyLarge)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                PillChip("4 Columns", settings.gridColumns == 4) {
                                    onUpdateSettings { it.copy(gridColumns = 4) }
                                }
                                PillChip("5 Columns", settings.gridColumns == 5) {
                                    onUpdateSettings { it.copy(gridColumns = 5) }
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Icon Size", style = MaterialTheme.typography.bodyLarge)
                            Text("${settings.iconSizeDp} dp", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Slider(
                            value = settings.iconSizeDp.toFloat(),
                            onValueChange = { v -> onUpdateSettings { it.copy(iconSizeDp = v.toInt()) } },
                            valueRange = 48f..68f,
                            colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = IosBlue)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Animation Speed", style = MaterialTheme.typography.bodyLarge)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                AnimationSpeed.entries.forEach { sp ->
                                    PillChip(sp.label, settings.animationSpeed == sp) {
                                        onUpdateSettings { it.copy(animationSpeed = sp) }
                                    }
                                }
                            }
                        }
                    }
                    SettingsDivider()
                    SettingsToggleRow(
                        icon = Icons.Rounded.Wallpaper,
                        iconBg = IosOrange,
                        title = "Show App Labels",
                        checked = settings.showLabels,
                        onCheckedChange = { show -> onUpdateSettings { it.copy(showLabels = show) } }
                    )
                }
            }

            // Section 4: Control Center
            item {
                SettingsSection("CONTROL CENTER") {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Swipe Sensitivity", style = MaterialTheme.typography.bodyLarge)
                            Text("${(settings.controlCenterSensitivity * 100).toInt()}%", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Slider(
                            value = settings.controlCenterSensitivity,
                            onValueChange = { v -> onUpdateSettings { it.copy(controlCenterSensitivity = v) } },
                            valueRange = 0.3f..1.0f,
                            colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = IosBlue)
                        )
                    }
                    SettingsDivider()
                    SettingsToggleRow(
                        icon = Icons.Rounded.Tune,
                        iconBg = Color(0xFF8E8E93),
                        title = "Flashlight Tile",
                        checked = settings.showFlashlightTile,
                        onCheckedChange = { v -> onUpdateSettings { it.copy(showFlashlightTile = v) } }
                    )
                    SettingsDivider()
                    SettingsToggleRow(
                        icon = Icons.Rounded.Tune,
                        iconBg = IosOrange,
                        title = "Timer Tile",
                        checked = settings.showTimerTile,
                        onCheckedChange = { v -> onUpdateSettings { it.copy(showTimerTile = v) } }
                    )
                    SettingsDivider()
                    SettingsToggleRow(
                        icon = Icons.Rounded.Tune,
                        iconBg = IosBlue,
                        title = "Calculator Tile",
                        checked = settings.showCalculatorTile,
                        onCheckedChange = { v -> onUpdateSettings { it.copy(showCalculatorTile = v) } }
                    )
                    SettingsDivider()
                    SettingsToggleRow(
                        icon = Icons.Rounded.Tune,
                        iconBg = IosRed,
                        title = "Screen Record Tile",
                        checked = settings.showScreenRecordTile,
                        onCheckedChange = { v -> onUpdateSettings { it.copy(showScreenRecordTile = v) } }
                    )
                }
            }

            // Section 5: Dynamic Island & AssistiveTouch
            item {
                SettingsSection("DYNAMIC ISLAND & ASSISTIVETOUCH") {
                    SettingsToggleRow(
                        icon = Icons.Rounded.TouchApp,
                        iconBg = Color.Black,
                        title = "Dynamic Island",
                        checked = settings.dynamicIslandEnabled,
                        onCheckedChange = { v -> onUpdateSettings { it.copy(dynamicIslandEnabled = v) } }
                    )
                    SettingsDivider()
                    SettingsToggleRow(
                        icon = Icons.Rounded.TouchApp,
                        iconBg = IosBlue,
                        title = "AssistiveTouch Button",
                        checked = settings.assistiveTouchEnabled,
                        onCheckedChange = { v -> onUpdateSettings { it.copy(assistiveTouchEnabled = v) } }
                    )
                    if (settings.assistiveTouchEnabled) {
                        SettingsDivider()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AssistivePosition.entries.forEach { pos ->
                                PillChip(pos.label, settings.assistivePosition == pos) {
                                    onUpdateSettings { it.copy(assistivePosition = pos) }
                                }
                            }
                        }
                    }
                }
            }

            // Section 6: Real Android System Shortcuts
            item {
                SettingsSection("SYSTEM SHORTCUTS") {
                    SettingsNavRow(Icons.Rounded.Wifi, IosBlue, "Wi-Fi") {
                        onOpenSystemShortcut(Settings.ACTION_WIFI_SETTINGS)
                    }
                    SettingsDivider()
                    SettingsNavRow(Icons.Rounded.Bluetooth, IosBlue, "Bluetooth") {
                        onOpenSystemShortcut(Settings.ACTION_BLUETOOTH_SETTINGS)
                    }
                    SettingsDivider()
                    SettingsNavRow(Icons.Rounded.Brightness6, IosOrange, "Display") {
                        onOpenSystemShortcut(Settings.ACTION_DISPLAY_SETTINGS)
                    }
                    SettingsDivider()
                    SettingsNavRow(Icons.Rounded.BatteryChargingFull, IosGreen, "Battery") {
                        onOpenSystemShortcut(Settings.ACTION_BATTERY_SAVER_SETTINGS)
                    }
                    SettingsDivider()
                    SettingsNavRow(Icons.Rounded.VolumeUp, IosRed, "Sound & Vibration") {
                        onOpenSystemShortcut(Settings.ACTION_SOUND_SETTINGS)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSection(
    header: String,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = header,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.7.sp
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 14.dp)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(MaterialTheme.colorScheme.surface)
        ) {
            content()
        }
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(start = 58.dp),
        thickness = 0.5.dp,
        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
    )
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    iconBg: Color,
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SettingsIconBadge(icon, iconBg)
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        IosSwitch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SettingsNavRow(
    icon: ImageVector,
    iconBg: Color,
    title: String,
    trailingText: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SettingsIconBadge(icon, iconBg)
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        if (trailingText != null) {
            Text(
                text = trailingText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun SettingsIconBadge(icon: ImageVector, bg: Color) {
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(bg),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun WallpaperThumb(
    resId: Int,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Image(
            painter = painterResource(id = resId),
            contentDescription = label,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(width = 72.dp, height = 112.dp)
                .clip(RoundedCornerShape(14.dp))
                .border(
                    width = if (selected) 2.5.dp else 0.dp,
                    color = if (selected) IosBlue else Color.Transparent,
                    shape = RoundedCornerShape(14.dp)
                )
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun PillChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(
                if (selected) IosBlue
                else MaterialTheme.colorScheme.surfaceVariant
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
        )
    }
}
