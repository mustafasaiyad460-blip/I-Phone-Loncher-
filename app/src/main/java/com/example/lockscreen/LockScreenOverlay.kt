package com.example.lockscreen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.controlcenter.NotificationCard
import com.example.launcher.LauncherSettings
import com.example.launcher.LiveNotificationItem
import com.example.launcher.LockClockStyle
import com.example.launcher.LockShortcutAction
import com.example.launcher.SurfaceMaterialMode
import com.example.launcher.SystemTelemetryState
import com.example.ui.theme.InterFamily
import com.example.ui.theme.IosGreen
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LauncherWallpaperBackground
import com.example.ui.theme.OutfitFamily
import com.example.ui.theme.PlayfairFamily
import com.example.ui.theme.PlusJakartaFamily
import com.example.ui.theme.frostedGlass
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun LockScreenOverlay(
    visible: Boolean,
    settings: LauncherSettings,
    telemetry: SystemTelemetryState,
    notifications: List<LiveNotificationItem>,
    onTriggerShortcut: (LockShortcutAction) -> Unit,
    onOpenStandBy: () -> Unit,
    onDismissNotification: (String) -> Unit,
    onOpenNotification: (String) -> Unit,
    onUnlock: () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(spring(stiffness = Spring.StiffnessMediumLow)),
        exit = fadeOut(spring(stiffness = Spring.StiffnessMedium))
    ) {
        val topPad = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        val botPad = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        val haptic = LocalHapticFeedback.current
        val scope = rememberCoroutineScope()

        var now by remember { mutableStateOf(Date()) }
        LaunchedEffect(Unit) {
            while (true) {
                now = Date()
                delay(15_000)
            }
        }

        val timeText = remember(now) { SimpleDateFormat("h:mm", Locale.getDefault()).format(now) }
        val dateText = remember(now) { SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(now) }
        val dragY = remember { Animatable(0f) }
        var unlockedIcon by remember { mutableStateOf(false) }

        val clockFamily = when (settings.lockClockStyle) {
            LockClockStyle.BOLD -> OutfitFamily
            LockClockStyle.ROUNDED -> PlusJakartaFamily
            LockClockStyle.SERIF -> PlayfairFamily
            LockClockStyle.MONO -> JetBrainsMonoFamily
        }
        val baseClockColor = Color(settings.lockClockColor.hex)
        val displayClockColor = if (settings.lockClockGlass) baseClockColor.copy(alpha = 0.72f) else baseClockColor
        val isLiquid = settings.surfaceMaterial == SurfaceMaterialMode.LIQUID_GLASS

        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectVerticalDragGestures(
                        onDragEnd = {
                            if (dragY.value < -180f) {
                                scope.launch {
                                    unlockedIcon = true
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    dragY.animateTo(-1200f, spring(stiffness = Spring.StiffnessMedium))
                                    onUnlock()
                                    dragY.snapTo(0f)
                                    unlockedIcon = false
                                }
                            } else {
                                scope.launch {
                                    dragY.animateTo(0f, spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMedium))
                                }
                            }
                        },
                        onDragCancel = {
                            scope.launch { dragY.animateTo(0f, spring()) }
                        },
                        onVerticalDrag = { _, dragAmount ->
                            scope.launch {
                                val next = (dragY.value + dragAmount).coerceAtMost(0f)
                                dragY.snapTo(next)
                            }
                        }
                    )
                }
                .offset { IntOffset(0, dragY.value.roundToInt()) }
                .graphicsLayer {
                    alpha = (1f + dragY.value / 1100f).coerceIn(0.25f, 1f)
                }
        ) {
            LauncherWallpaperBackground(
                wallpaper = settings.wallpaper,
                customWallpaperUri = settings.customWallpaperUri,
                dimAlpha = 0.14f
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Black.copy(alpha = 0.25f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.42f)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = topPad + 44.dp, bottom = botPad + 18.dp, start = 20.dp, end = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top row: StandBy shortcut + Face ID / Padlock icon
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(modifier = Modifier.size(40.dp))

                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.24f))
                            .clickable {
                                scope.launch {
                                    unlockedIcon = true
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    delay(220)
                                    onUnlock()
                                    unlockedIcon = false
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (unlockedIcon) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                            contentDescription = "Unlock",
                            tint = if (unlockedIcon) IosGreen else Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .frostedGlass(cornerRadius = 999.dp, tintAlpha = 0.28f, borderAlpha = 0.28f, isLiquidGlass = isLiquid)
                            .clickable(onClick = onOpenStandBy)
                            .testTag("lock_standby_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bedtime,
                            contentDescription = "Open StandBy Mode",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = dateText,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = InterFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp
                    ),
                    color = baseClockColor.copy(alpha = 0.9f)
                )

                // iOS 26 Adaptive Tall Glass Clock with subtle depth glow
                Text(
                    text = timeText,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily = clockFamily,
                        fontSize = if (settings.lockClockTall) 118.sp else 88.sp,
                        lineHeight = if (settings.lockClockTall) 116.sp else 90.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-3.8).sp,
                        shadow = androidx.compose.ui.graphics.Shadow(
                            color = Color.Black.copy(alpha = 0.28f),
                            offset = androidx.compose.ui.geometry.Offset(0f, 6f),
                            blurRadius = 24f
                        )
                    ),
                    color = displayClockColor,
                    modifier = Modifier.graphicsLayer {
                        scaleY = if (settings.lockClockTall) 1.24f else 1f
                    }
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Liquid Glass Compact Lock Widgets
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LockCompactWidget(
                        icon = Icons.Rounded.BatteryChargingFull,
                        label = "${telemetry.batteryPercent}%",
                        accent = if (telemetry.isCharging) IosGreen else Color.White,
                        isLiquid = isLiquid
                    )
                    LockCompactWidget(
                        icon = Icons.Rounded.WbSunny,
                        label = "72° Clear",
                        accent = Color(0xFFFFD60A),
                        isLiquid = isLiquid
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Live Notifications Stack
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    notifications.take(3).forEach { notif ->
                        NotificationCard(
                            item = notif,
                            onClick = {
                                onUnlock()
                                onOpenNotification(notif.key)
                            },
                            onDismiss = { onDismissNotification(notif.key) }
                        )
                    }
                }

                // Customizable iOS 18/26 Bottom Shortcut Buttons
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (settings.lockLeftShortcut != LockShortcutAction.NONE) {
                        LockActionOrb(
                            icon = lockShortcutIcon(settings.lockLeftShortcut),
                            active = isShortcutActive(settings.lockLeftShortcut, telemetry),
                            desc = settings.lockLeftShortcut.label,
                            isLiquid = isLiquid,
                            onActivate = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onTriggerShortcut(settings.lockLeftShortcut)
                            }
                        )
                    } else {
                        Spacer(modifier = Modifier.size(56.dp))
                    }

                    if (settings.lockRightShortcut != LockShortcutAction.NONE) {
                        LockActionOrb(
                            icon = lockShortcutIcon(settings.lockRightShortcut),
                            active = isShortcutActive(settings.lockRightShortcut, telemetry),
                            desc = settings.lockRightShortcut.label,
                            isLiquid = isLiquid,
                            onActivate = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onTriggerShortcut(settings.lockRightShortcut)
                            }
                        )
                    } else {
                        Spacer(modifier = Modifier.size(56.dp))
                    }
                }

                // Swipe-up Hint & Home Bar
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .clickable { onUnlock() }
                        .testTag("lock_swipe_up_bar")
                ) {
                    Text(
                        text = "Swipe up to open",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                        color = Color.White.copy(alpha = 0.78f)
                    )
                    Box(
                        modifier = Modifier
                            .size(width = 136.dp, height = 5.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color.White.copy(alpha = 0.85f))
                    )
                }
            }
        }
    }
}

private fun lockShortcutIcon(action: LockShortcutAction): ImageVector = when (action) {
    LockShortcutAction.FLASHLIGHT -> Icons.Rounded.FlashlightOn
    LockShortcutAction.CAMERA -> Icons.Rounded.CameraAlt
    LockShortcutAction.CALCULATOR -> Icons.Rounded.Calculate
    LockShortcutAction.TIMER -> Icons.Rounded.Timer
    LockShortcutAction.FOCUS -> Icons.Rounded.DarkMode
    LockShortcutAction.SPOTLIGHT -> Icons.Rounded.Search
    LockShortcutAction.SETTINGS -> Icons.Rounded.Settings
    LockShortcutAction.NONE -> Icons.Rounded.Lock
}

private fun isShortcutActive(action: LockShortcutAction, telemetry: SystemTelemetryState): Boolean = when (action) {
    LockShortcutAction.FLASHLIGHT -> telemetry.flashlightOn
    LockShortcutAction.TIMER -> telemetry.timerRunning
    LockShortcutAction.FOCUS -> telemetry.dndEnabled
    else -> false
}

@Composable
private fun LockCompactWidget(
    icon: ImageVector,
    label: String,
    accent: Color,
    isLiquid: Boolean
) {
    Row(
        modifier = Modifier
            .frostedGlass(cornerRadius = 999.dp, tintAlpha = 0.34f, borderAlpha = 0.28f, isLiquidGlass = isLiquid)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = Color.White
        )
    }
}

@Composable
private fun LockActionOrb(
    icon: ImageVector,
    active: Boolean,
    desc: String,
    isLiquid: Boolean,
    onActivate: () -> Unit
) {
    var pressed by remember { mutableFloatStateOf(1f) }
    Box(
        modifier = Modifier
            .size(58.dp)
            .graphicsLayer {
                scaleX = pressed
                scaleY = pressed
            }
            .frostedGlass(
                cornerRadius = 999.dp,
                tintAlpha = if (active) 0f else 0.34f,
                borderAlpha = if (active) 0f else 0.32f,
                isLiquidGlass = isLiquid
            )
            .background(if (active) Color.White else Color.Transparent)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        pressed = 1.15f
                        tryAwaitRelease()
                        pressed = 1f
                    },
                    onLongPress = { onActivate() },
                    onTap = { onActivate() }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = desc,
            tint = if (active) Color.Black else Color.White,
            modifier = Modifier.size(24.dp)
        )
    }
}
