package com.example.overlay

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.FiberManualRecord
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.launcher.SystemTelemetryState
import com.example.ui.theme.IosGreen
import com.example.ui.theme.IosOrange
import com.example.ui.theme.IosRed

@Composable
fun DynamicIslandPill(
    telemetry: SystemTelemetryState,
    expanded: Boolean,
    screenRecordActive: Boolean,
    onToggleExpand: () -> Unit,
    onToggleTimer: () -> Unit,
    onTogglePlayPause: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hasActivity = telemetry.isCharging || telemetry.timerRunning || telemetry.mediaPlaying || screenRecordActive
    val corner = if (expanded) 28.dp else 20.dp

    Box(
        modifier = modifier
            .animateContentSize(
                animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium)
            )
            .clip(RoundedCornerShape(corner))
            .background(Color.Black)
            .clickable(onClick = onToggleExpand)
            .testTag("dynamic_island_pill"),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(targetState = expanded, label = "island_expand") { isExpanded ->
            if (isExpanded) {
                Column(
                    modifier = Modifier
                        .width(280.dp)
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = when {
                                    screenRecordActive -> Icons.Rounded.FiberManualRecord
                                    telemetry.timerRunning -> Icons.Rounded.Timer
                                    telemetry.isCharging -> Icons.Rounded.BatteryChargingFull
                                    else -> Icons.Rounded.GraphicEq
                                },
                                contentDescription = null,
                                tint = when {
                                    screenRecordActive -> IosRed
                                    telemetry.timerRunning -> IosOrange
                                    telemetry.isCharging -> IosGreen
                                    else -> Color.White
                                },
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = when {
                                    screenRecordActive -> "Screen Recording"
                                    telemetry.timerRunning -> "Timer Running"
                                    telemetry.isCharging -> "Charging · ${telemetry.batteryPercent}%"
                                    telemetry.mediaPlaying -> telemetry.mediaTitle
                                    else -> "Dynamic Island"
                                },
                                style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                                color = Color.White
                            )
                        }
                        if (telemetry.timerRunning) {
                            Text(
                                text = formatTimer(telemetry.activeTimerSeconds),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = IosOrange
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (telemetry.mediaPlaying) telemetry.mediaArtist else "Tap controls to interact",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.65f)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            IconButton(onClick = onToggleTimer) {
                                Icon(
                                    imageVector = Icons.Rounded.Timer,
                                    contentDescription = "Toggle timer",
                                    tint = if (telemetry.timerRunning) IosOrange else Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            IconButton(onClick = onTogglePlayPause) {
                                Icon(
                                    imageVector = if (telemetry.mediaPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = "Play or pause",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .height(30.dp)
                        .padding(horizontal = if (hasActivity) 12.dp else 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (screenRecordActive) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(IosRed)
                        )
                    }
                    when {
                        telemetry.timerRunning -> {
                            Icon(Icons.Rounded.Timer, contentDescription = null, tint = IosOrange, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = formatTimer(telemetry.activeTimerSeconds),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = IosOrange
                            )
                        }
                        telemetry.isCharging -> {
                            Icon(Icons.Rounded.BatteryChargingFull, contentDescription = null, tint = IosGreen, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "${telemetry.batteryPercent}%",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = IosGreen
                            )
                        }
                        telemetry.mediaPlaying -> {
                            Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = Color(0xFFBF5AF2), modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(26.dp))
                        }
                        else -> {
                            Spacer(modifier = Modifier.width(54.dp))
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF0E1324))
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatTimer(sec: Int): String {
    val m = sec / 60
    val s = sec % 60
    return "%d:%02d".format(m, s)
}
