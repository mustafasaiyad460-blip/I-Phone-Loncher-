package com.example.controlcenter

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CellTower
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FiberManualRecord
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.ScreenLockRotation
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.launcher.LauncherSettings
import com.example.launcher.SurfaceMaterialMode
import com.example.launcher.SystemTelemetryState
import com.example.ui.theme.IosBlue
import com.example.ui.theme.IosGreen
import com.example.ui.theme.IosIndigo
import com.example.ui.theme.IosOrange
import com.example.ui.theme.IosRed
import com.example.ui.theme.frostedGlass
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ControlCenterOverlay(
    visible: Boolean,
    settings: LauncherSettings,
    telemetry: SystemTelemetryState,
    screenRecordActive: Boolean,
    onBrightnessChange: (Float) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onWifiClick: () -> Unit,
    onBluetoothClick: () -> Unit,
    onAirplaneClick: () -> Unit,
    onMobileDataClick: () -> Unit,
    onToggleAutoRotate: () -> Unit,
    onToggleDnd: () -> Unit,
    onToggleFlashlight: () -> Unit,
    onToggleTimer: () -> Unit,
    onOpenCalculator: () -> Unit,
    onOpenCamera: () -> Unit,
    onToggleScreenRecord: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaPrev: () -> Unit,
    onMediaNext: () -> Unit,
    onLockScreen: () -> Unit,
    onDismiss: () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(spring(stiffness = Spring.StiffnessMedium)) + slideInVertically { -it / 6 },
        exit = fadeOut(spring(stiffness = Spring.StiffnessMedium)) + slideOutVertically { -it / 6 }
    ) {
        val topPad = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        val botPad = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        val haptic = LocalHapticFeedback.current
        val pagerState = rememberPagerState(initialPage = 0, pageCount = { 3 })
        val scope = rememberCoroutineScope()
        val isLiquid = settings.surfaceMaterial == SurfaceMaterialMode.LIQUID_GLASS

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = if (isLiquid) 0.38f else 0.56f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
        ) {
            // Top bar with Power button (iOS 18/26 style)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = topPad + 10.dp, start = 20.dp, end = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when (pagerState.currentPage) {
                        0 -> "Favorites"
                        1 -> "Now Playing"
                        else -> "Connectivity"
                    },
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White.copy(alpha = 0.88f)
                )
                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onDismiss()
                        onLockScreen()
                    },
                    modifier = Modifier.testTag("cc_power_lock_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PowerSettingsNew,
                        contentDescription = "Lock screen",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            // Right-side vertical page selector dots (iOS 26 multi-page Control Center)
            Column(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val pageIcons = listOf(Icons.Rounded.Favorite, Icons.Rounded.MusicNote, Icons.Rounded.Wifi)
                pageIcons.forEachIndexed { idx, icon ->
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(
                                if (pagerState.currentPage == idx) Color.White.copy(alpha = 0.28f)
                                else Color.Transparent
                            )
                            .clickable {
                                scope.launch { pagerState.animateScrollToPage(idx) }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = "Control page ${idx + 1}",
                            tint = Color.White.copy(alpha = if (pagerState.currentPage == idx) 1f else 0.45f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            VerticalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = topPad + 54.dp, start = 18.dp, end = 44.dp, bottom = botPad + 34.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {}
            ) { page ->
                when (page) {
                    0 -> FavoritesPage(
                        settings = settings,
                        telemetry = telemetry,
                        screenRecordActive = screenRecordActive,
                        isLiquid = isLiquid,
                        onBrightnessChange = onBrightnessChange,
                        onVolumeChange = onVolumeChange,
                        onWifiClick = onWifiClick,
                        onBluetoothClick = onBluetoothClick,
                        onAirplaneClick = onAirplaneClick,
                        onMobileDataClick = onMobileDataClick,
                        onToggleAutoRotate = onToggleAutoRotate,
                        onToggleDnd = onToggleDnd,
                        onToggleFlashlight = onToggleFlashlight,
                        onToggleTimer = onToggleTimer,
                        onOpenCalculator = onOpenCalculator,
                        onOpenCamera = onOpenCamera,
                        onToggleScreenRecord = onToggleScreenRecord,
                        onMediaPlayPause = onMediaPlayPause,
                        onMediaPrev = onMediaPrev,
                        onMediaNext = onMediaNext,
                        onDismiss = onDismiss
                    )
                    1 -> ExpandedMediaPage(
                        telemetry = telemetry,
                        isLiquid = isLiquid,
                        onVolumeChange = onVolumeChange,
                        onMediaPlayPause = onMediaPlayPause,
                        onMediaPrev = onMediaPrev,
                        onMediaNext = onMediaNext
                    )
                    else -> ExpandedConnectivityPage(
                        telemetry = telemetry,
                        isLiquid = isLiquid,
                        onAirplaneClick = onAirplaneClick,
                        onMobileDataClick = onMobileDataClick,
                        onWifiClick = onWifiClick,
                        onBluetoothClick = onBluetoothClick
                    )
                }
            }

            // Dismiss drag indicator at bottom
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = botPad + 14.dp)
                    .size(width = 128.dp, height = 5.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color.White.copy(alpha = 0.65f))
                    .clickable(onClick = onDismiss)
            )
        }
    }
}

@Composable
private fun FavoritesPage(
    settings: LauncherSettings,
    telemetry: SystemTelemetryState,
    screenRecordActive: Boolean,
    isLiquid: Boolean,
    onBrightnessChange: (Float) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onWifiClick: () -> Unit,
    onBluetoothClick: () -> Unit,
    onAirplaneClick: () -> Unit,
    onMobileDataClick: () -> Unit,
    onToggleAutoRotate: () -> Unit,
    onToggleDnd: () -> Unit,
    onToggleFlashlight: () -> Unit,
    onToggleTimer: () -> Unit,
    onOpenCalculator: () -> Unit,
    onOpenCamera: () -> Unit,
    onToggleScreenRecord: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaPrev: () -> Unit,
    onMediaNext: () -> Unit,
    onDismiss: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Row 1: Connectivity + Media
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .height(166.dp)
                    .frostedGlass(cornerRadius = 28.dp, tintAlpha = 0.56f, borderAlpha = 0.28f, isLiquidGlass = isLiquid)
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ConnectivityCircle(Icons.Rounded.AirplanemodeActive, telemetry.airplaneMode, IosOrange, "Airplane Mode", onAirplaneClick)
                    ConnectivityCircle(Icons.Rounded.CellTower, telemetry.cellularConnected && !telemetry.airplaneMode, IosGreen, "Mobile Data", onMobileDataClick)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ConnectivityCircle(Icons.Rounded.Wifi, telemetry.wifiEnabled, IosBlue, "Wi-Fi", onWifiClick)
                    ConnectivityCircle(Icons.Rounded.Bluetooth, telemetry.bluetoothEnabled, IosBlue, "Bluetooth", onBluetoothClick)
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .height(166.dp)
                    .frostedGlass(cornerRadius = 28.dp, tintAlpha = 0.56f, borderAlpha = 0.28f, isLiquidGlass = isLiquid)
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = telemetry.mediaTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = telemetry.mediaArtist,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.65f),
                        maxLines = 1
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onMediaPrev) {
                        Icon(Icons.Rounded.SkipPrevious, "Previous", tint = Color.White, modifier = Modifier.size(24.dp))
                    }
                    IconButton(onClick = onMediaPlayPause) {
                        Icon(
                            if (telemetry.mediaPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            "Play or pause",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    IconButton(onClick = onMediaNext) {
                        Icon(Icons.Rounded.SkipNext, "Next", tint = Color.White, modifier = Modifier.size(24.dp))
                    }
                }
            }
        }

        // Row 2: Toggles + Vertical Pill Sliders
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    CircleOrSquircleTile(Icons.Rounded.ScreenLockRotation, !telemetry.autoRotateEnabled, Color.White, IosRed, "Orientation Lock", isLiquid, {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleAutoRotate()
                    }, Modifier.weight(1f))
                    CircleOrSquircleTile(Icons.Rounded.DarkMode, telemetry.dndEnabled, IosIndigo, Color.White, "Do Not Disturb", isLiquid, {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleDnd()
                    }, Modifier.weight(1f))
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(74.dp)
                        .frostedGlass(cornerRadius = 26.dp, tintAlpha = 0.56f, borderAlpha = 0.28f, isLiquidGlass = isLiquid)
                        .clickable { onToggleDnd() }
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(if (telemetry.dndEnabled) IosIndigo else Color.White.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.DarkMode, null, tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                    Text(
                        text = if (telemetry.dndEnabled) "Focus On" else "Focus",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                }
            }

            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                VerticalPillSlider(telemetry.brightness, Icons.Rounded.BrightnessHigh, "Brightness", isLiquid, onBrightnessChange, Modifier.weight(1f).testTag("cc_brightness_slider"))
                VerticalPillSlider(telemetry.mediaVolume, Icons.Rounded.VolumeUp, "Volume", isLiquid, onVolumeChange, Modifier.weight(1f).testTag("cc_volume_slider"))
            }
        }

        // Row 3: Quick Action Tiles
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (settings.showFlashlightTile) {
                CircleOrSquircleTile(Icons.Rounded.FlashlightOn, telemetry.flashlightOn, Color.White, IosBlue, "Flashlight", isLiquid, {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onToggleFlashlight()
                }, Modifier.weight(1f))
            }
            if (settings.showTimerTile) {
                CircleOrSquircleTile(Icons.Rounded.Timer, telemetry.timerRunning, IosOrange, Color.White, "Timer", isLiquid, {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onToggleTimer()
                }, Modifier.weight(1f))
            }
            if (settings.showCalculatorTile) {
                CircleOrSquircleTile(Icons.Rounded.Calculate, false, Color.White, Color.Black, "Calculator", isLiquid, {
                    onDismiss(); onOpenCalculator()
                }, Modifier.weight(1f))
            }
            if (settings.showCameraTile) {
                CircleOrSquircleTile(Icons.Rounded.CameraAlt, false, Color.White, Color.Black, "Camera", isLiquid, {
                    onDismiss(); onOpenCamera()
                }, Modifier.weight(1f))
            }
            if (settings.showScreenRecordTile) {
                CircleOrSquircleTile(Icons.Rounded.FiberManualRecord, screenRecordActive, Color.White, IosRed, "Screen Record", isLiquid, {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onToggleScreenRecord()
                }, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun ExpandedMediaPage(
    telemetry: SystemTelemetryState,
    isLiquid: Boolean,
    onVolumeChange: (Float) -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaPrev: () -> Unit,
    onMediaNext: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .frostedGlass(cornerRadius = 32.dp, tintAlpha = 0.56f, borderAlpha = 0.3f, isLiquidGlass = isLiquid)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Box(
            modifier = Modifier
                .size(140.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(Color.White.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.MusicNote, null, tint = Color.White, modifier = Modifier.size(64.dp))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(telemetry.mediaTitle, style = MaterialTheme.typography.headlineMedium, color = Color.White)
            Text(telemetry.mediaArtist, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.7f))
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onMediaPrev) {
                Icon(Icons.Rounded.SkipPrevious, "Previous", tint = Color.White, modifier = Modifier.size(36.dp))
            }
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f))
                    .clickable(onClick = onMediaPlayPause),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (telemetry.mediaPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    "Play or pause",
                    tint = Color.White,
                    modifier = Modifier.size(38.dp)
                )
            }
            IconButton(onClick = onMediaNext) {
                Icon(Icons.Rounded.SkipNext, "Next", tint = Color.White, modifier = Modifier.size(36.dp))
            }
        }
        VerticalPillSlider(telemetry.mediaVolume, Icons.Rounded.VolumeUp, "Volume", isLiquid, onVolumeChange, Modifier.size(width = 72.dp, height = 140.dp))
    }
}

@Composable
private fun ExpandedConnectivityPage(
    telemetry: SystemTelemetryState,
    isLiquid: Boolean,
    onAirplaneClick: () -> Unit,
    onMobileDataClick: () -> Unit,
    onWifiClick: () -> Unit,
    onBluetoothClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .frostedGlass(cornerRadius = 32.dp, tintAlpha = 0.56f, borderAlpha = 0.3f, isLiquidGlass = isLiquid)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ConnectivityListRow(Icons.Rounded.AirplanemodeActive, "Airplane Mode", if (telemetry.airplaneMode) "On" else "Off", telemetry.airplaneMode, IosOrange, onAirplaneClick)
        ConnectivityListRow(Icons.Rounded.CellTower, "Cellular Data", if (telemetry.cellularConnected && !telemetry.airplaneMode) "Connected" else "Off", telemetry.cellularConnected && !telemetry.airplaneMode, IosGreen, onMobileDataClick)
        ConnectivityListRow(Icons.Rounded.Wifi, "Wi-Fi", if (telemetry.wifiEnabled) "On" else "Off", telemetry.wifiEnabled, IosBlue, onWifiClick)
        ConnectivityListRow(Icons.Rounded.Bluetooth, "Bluetooth", if (telemetry.bluetoothEnabled) "On" else "Off", telemetry.bluetoothEnabled, IosBlue, onBluetoothClick)
    }
}

@Composable
private fun ConnectivityListRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    active: Boolean,
    activeColor: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ConnectivityCircle(icon, active, activeColor, title, onClick)
        Column {
            Text(title, style = MaterialTheme.typography.titleMedium, color = Color.White)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f))
        }
    }
}

@Composable
private fun ConnectivityCircle(
    icon: ImageVector,
    active: Boolean,
    activeColor: Color,
    desc: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(54.dp)
            .clip(CircleShape)
            .background(if (active) activeColor else Color.White.copy(alpha = 0.16f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = desc, tint = Color.White, modifier = Modifier.size(24.dp))
    }
}

@Composable
private fun CircleOrSquircleTile(
    icon: ImageVector,
    active: Boolean,
    activeColor: Color,
    activeIconTint: Color,
    contentDesc: String,
    isLiquid: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(72.dp)
            .frostedGlass(
                cornerRadius = 24.dp,
                tintAlpha = if (active) 0f else 0.56f,
                borderAlpha = if (active) 0f else 0.28f,
                isLiquidGlass = isLiquid
            )
            .background(if (active) activeColor else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = contentDesc, tint = if (active) activeIconTint else Color.White, modifier = Modifier.size(26.dp))
    }
}

@Composable
private fun VerticalPillSlider(
    value: Float,
    icon: ImageVector,
    label: String,
    isLiquid: Boolean,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    Box(
        modifier = modifier
            .height(162.dp)
            .frostedGlass(cornerRadius = 28.dp, tintAlpha = 0.54f, borderAlpha = 0.28f, isLiquidGlass = isLiquid)
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove) },
                    onVerticalDrag = { _, dragAmount ->
                        val delta = -dragAmount / size.height.toFloat().coerceAtLeast(1f)
                        onValueChange((value + delta).coerceIn(0f, 1f))
                    }
                )
            }
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onValueChange(if (value > 0.7f) 0.35f else (value + 0.2f).coerceAtMost(1f))
            }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(value.coerceIn(0.05f, 1f))
                .align(Alignment.BottomCenter)
                .background(Color.White.copy(alpha = 0.92f))
        )
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (value > 0.32f) Color(0xFF1C1C1E) else Color.White,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp)
                .size(24.dp)
        )
    }
}
