package com.example.settings

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Pending
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.launcher.LauncherUiState
import com.example.permissions.PermissionKind
import com.example.permissions.PermissionStatus
import com.example.ui.theme.IosBlue
import com.example.ui.theme.IosGreen
import com.example.ui.theme.IosIndigo
import com.example.ui.theme.IosOrange
import com.example.ui.theme.IosSwitch
import com.example.ui.theme.LauncherWallpaperBackground
import com.example.ui.theme.frostedGlass

@Composable
fun DashboardScreen(
    state: LauncherUiState,
    onToggleMasterMode: (Boolean) -> Unit,
    onOpenSetupWizard: () -> Unit,
    onRequestPermission: (PermissionKind) -> Unit,
    onOpenHome: () -> Unit,
    onOpenSettings: () -> Unit,
    onPreviewLock: () -> Unit,
    onOpenControlCenter: () -> Unit,
    onDismissRestoreDialog: () -> Unit,
    onOpenSystemHomeChooser: () -> Unit
) {
    val grantedCount = state.permissions.count { it.granted }
    val totalCount = state.permissions.size.coerceAtLeast(1)
    val progress by animateFloatAsState(
        targetValue = grantedCount.toFloat() / totalCount.toFloat(),
        animationSpec = spring(),
        label = "perm_progress"
    )
    val statusColor by animateColorAsState(
        targetValue = if (state.settings.iphoneModeEnabled) IosGreen else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "status_color"
    )
    val isDark = state.settings.darkMode
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(modifier = Modifier.fillMaxSize()) {
        LauncherWallpaperBackground(
            wallpaper = state.settings.wallpaper,
            customWallpaperUri = state.settings.customWallpaperUri,
            blurRadius = 32.dp,
            dimAlpha = if (isDark) 0.56f else 0.16f
        )

        if (!isDark) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White.copy(alpha = 0.68f))
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = statusTop + 20.dp,
                bottom = navBottom + 32.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "iPhone Launcher",
                        style = MaterialTheme.typography.headlineLarge,
                        color = if (isDark) Color.White else Color.Black
                    )
                    Text(
                        text = if (state.settings.iphoneModeEnabled) {
                            "Liquid Glass, Dynamic Island & overlays active"
                        } else {
                            "Liquid Glass icons, StandBy, Action Button & Controls"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isDark) Color.White.copy(alpha = 0.72f) else Color.Black.copy(alpha = 0.62f)
                    )
                }
            }

            // Master Toggle Hero Card
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .frostedGlass(
                            cornerRadius = 26.dp,
                            tintAlpha = if (isDark) 0.52f else 0.82f,
                            borderAlpha = if (isDark) 0.25f else 0.65f,
                            darkTint = isDark
                        )
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        Brush.linearGradient(
                                            if (state.settings.iphoneModeEnabled) {
                                                listOf(IosGreen, Color(0xFF1F9D45))
                                            } else {
                                                listOf(IosBlue, IosIndigo)
                                            }
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Home,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Enable iPhone Mode",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = if (isDark) Color.White else Color.Black
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(statusColor)
                                    )
                                    Text(
                                        text = if (state.settings.iphoneModeEnabled) {
                                            if (state.overlayServiceRunning) "ON · Overlays running" else "ON · Ready"
                                        } else {
                                            "OFF · Standard Android"
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        color = statusColor
                                    )
                                }
                            }
                        }

                        IosSwitch(
                            checked = state.settings.iphoneModeEnabled,
                            onCheckedChange = onToggleMasterMode,
                            testTag = "master_mode_switch"
                        )
                    }

                    // Permission Readiness Bar
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Setup Readiness",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isDark) Color.White.copy(alpha = 0.78f) else Color.Black.copy(alpha = 0.7f)
                            )
                            Text(
                                text = "$grantedCount of $totalCount Granted",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = if (grantedCount == totalCount) IosGreen else IosOrange
                            )
                        }
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = if (grantedCount == totalCount) IosGreen else IosBlue,
                            trackColor = if (isDark) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.1f),
                            strokeCap = StrokeCap.Round
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onOpenHome,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = IosBlue),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("open_home_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.GridView,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Home Screen",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Button(
                            onClick = onOpenSetupWizard,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isDark) Color.White.copy(alpha = 0.16f) else Color.Black.copy(alpha = 0.08f),
                                contentColor = if (isDark) Color.White else Color.Black
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("guided_setup_button")
                        ) {
                            Text(
                                text = if (grantedCount == totalCount) "Review Setup" else "Setup Wizard",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Quick Launch Previews
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DashboardQuickCard(
                        icon = Icons.Rounded.Lock,
                        title = "Lock Screen",
                        subtitle = "Preview",
                        accent = IosIndigo,
                        isDark = isDark,
                        onClick = onPreviewLock,
                        modifier = Modifier.weight(1f).testTag("preview_lock_card")
                    )
                    DashboardQuickCard(
                        icon = Icons.Rounded.Tune,
                        title = "Control Center",
                        subtitle = "Quick panel",
                        accent = IosBlue,
                        isDark = isDark,
                        onClick = onOpenControlCenter,
                        modifier = Modifier.weight(1f).testTag("preview_cc_card")
                    )
                    DashboardQuickCard(
                        icon = Icons.Rounded.Settings,
                        title = "Settings",
                        subtitle = "Customize",
                        accent = Color(0xFF8E8E93),
                        isDark = isDark,
                        onClick = onOpenSettings,
                        modifier = Modifier.weight(1f).testTag("open_settings_card")
                    )
                }
            }

            // Permissions Checklist Header
            item {
                Text(
                    text = "REQUIRED PERMISSIONS",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 0.8.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = if (isDark) Color.White.copy(alpha = 0.56f) else Color.Black.copy(alpha = 0.54f),
                    modifier = Modifier.padding(start = 6.dp, top = 4.dp)
                )
            }

            items(state.permissions, key = { it.kind.id }) { status ->
                PermissionRowCard(
                    status = status,
                    isDark = isDark,
                    onClick = { onRequestPermission(status.kind) }
                )
            }
        }
    }

    if (state.showRestoreLauncherDialog) {
        AlertDialog(
            onDismissRequest = onDismissRestoreDialog,
            title = { Text("Switch Back to Default Launcher") },
            text = {
                Text(
                    "All iPhone Mode overlays have been stopped cleanly. Would you like to switch back to your previous Android home launcher?"
                )
            },
            confirmButton = {
                Button(onClick = onOpenSystemHomeChooser) {
                    Text("Choose Launcher")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissRestoreDialog) {
                    Text("Stay Here")
                }
            }
        )
    }
}

@Composable
private fun DashboardQuickCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .frostedGlass(
                cornerRadius = 20.dp,
                tintAlpha = if (isDark) 0.44f else 0.78f,
                borderAlpha = if (isDark) 0.2f else 0.5f,
                darkTint = isDark
            )
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(accent),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = if (isDark) Color.White else Color.Black,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = if (isDark) Color.White.copy(alpha = 0.6f) else Color.Black.copy(alpha = 0.56f),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun PermissionRowCard(
    status: PermissionStatus,
    isDark: Boolean,
    onClick: () -> Unit
) {
    val icon = when (status.kind) {
        PermissionKind.HOME_ROLE -> Icons.Rounded.Home
        PermissionKind.OVERLAY -> Icons.Rounded.Layers
        PermissionKind.ACCESSIBILITY -> Icons.Rounded.AccessibilityNew
        PermissionKind.NOTIFICATION_LISTENER -> Icons.Rounded.Notifications
        PermissionKind.WRITE_SETTINGS -> Icons.Rounded.Tune
    }
    val tint = when (status.kind) {
        PermissionKind.HOME_ROLE -> IosBlue
        PermissionKind.OVERLAY -> IosIndigo
        PermissionKind.ACCESSIBILITY -> Color(0xFFBF5AF2)
        PermissionKind.NOTIFICATION_LISTENER -> Color(0xFFFF375F)
        PermissionKind.WRITE_SETTINGS -> IosOrange
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .frostedGlass(
                cornerRadius = 18.dp,
                tintAlpha = if (isDark) 0.44f else 0.82f,
                borderAlpha = if (isDark) 0.16f else 0.5f,
                darkTint = isDark
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp)
            .testTag("perm_card_${status.kind.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(tint),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = status.kind.title,
                style = MaterialTheme.typography.titleMedium,
                color = if (isDark) Color.White else Color.Black,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = status.kind.subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = if (isDark) Color.White.copy(alpha = 0.65f) else Color.Black.copy(alpha = 0.58f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        if (status.granted) IosGreen.copy(alpha = 0.2f)
                        else IosOrange.copy(alpha = 0.2f)
                    )
                    .border(
                        0.5.dp,
                        if (status.granted) IosGreen.copy(alpha = 0.55f) else IosOrange.copy(alpha = 0.55f),
                        RoundedCornerShape(999.dp)
                    )
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (status.granted) Icons.Rounded.CheckCircle else Icons.Rounded.Pending,
                        contentDescription = null,
                        tint = if (status.granted) IosGreen else IosOrange,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = if (status.granted) "Granted" else "Pending",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = if (status.granted) IosGreen else IosOrange
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = "Configure ${status.kind.title}",
                tint = if (isDark) Color.White.copy(alpha = 0.4f) else Color.Black.copy(alpha = 0.35f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
