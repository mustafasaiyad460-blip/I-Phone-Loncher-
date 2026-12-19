package com.example.overlay

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.launcher.SystemTelemetryState
import com.example.ui.theme.IosGreen
import com.example.ui.theme.IosRed
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun IosStatusBarOverlay(
    telemetry: SystemTelemetryState,
    dynamicIslandEnabled: Boolean,
    dynamicIslandExpanded: Boolean,
    screenRecordActive: Boolean,
    onToggleIsland: () -> Unit,
    onToggleTimer: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onLeftClick: () -> Unit,
    onRightClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var nowText by remember {
        mutableStateOf(SimpleDateFormat("h:mm", Locale.getDefault()).format(Date()))
    }
    LaunchedEffect(Unit) {
        while (true) {
            nowText = SimpleDateFormat("h:mm", Locale.getDefault()).format(Date())
            delay(15_000)
        }
    }

    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = (topInset - 2.dp).coerceAtLeast(6.dp), start = 20.dp, end = 18.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left Clock (tap opens Notification Center)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onLeftClick)
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            ) {
                Text(
                    text = nowText,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = (-0.2).sp
                    ),
                    color = Color.White
                )
            }

            // Right Signal + Wi-Fi + Battery Pill (tap opens Control Center)
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onRightClick)
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (telemetry.airplaneMode) {
                    Icon(
                        imageVector = Icons.Rounded.AirplanemodeActive,
                        contentDescription = "Airplane mode",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                } else {
                    SignalBarsIcon()
                    if (telemetry.wifiEnabled) {
                        Icon(
                            imageVector = Icons.Rounded.Wifi,
                            contentDescription = "Wi-Fi",
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
                BatteryPillIcon(
                    percent = telemetry.batteryPercent,
                    isCharging = telemetry.isCharging
                )
            }
        }

        if (dynamicIslandEnabled) {
            DynamicIslandPill(
                telemetry = telemetry,
                expanded = dynamicIslandExpanded,
                screenRecordActive = screenRecordActive,
                onToggleExpand = onToggleIsland,
                onToggleTimer = onToggleTimer,
                onTogglePlayPause = onTogglePlayPause,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    }
}

@Composable
private fun SignalBarsIcon() {
    Canvas(modifier = Modifier.size(width = 16.dp, height = 11.dp)) {
        val barWidth = size.width / 5.5f
        val gap = (size.width - barWidth * 4f) / 3f
        val heights = listOf(0.38f, 0.56f, 0.78f, 1f)
        heights.forEachIndexed { idx, frac ->
            val bh = size.height * frac
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(idx * (barWidth + gap), size.height - bh),
                size = Size(barWidth, bh),
                cornerRadius = CornerRadius(2f, 2f)
            )
        }
    }
}

@Composable
private fun BatteryPillIcon(percent: Int, isCharging: Boolean) {
    val clamped = percent.coerceIn(0, 100)
    val fill = when {
        isCharging -> IosGreen
        clamped <= 20 -> IosRed
        else -> Color.White
    }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        Box(
            modifier = Modifier
                .width(25.dp)
                .height(12.dp)
                .clip(RoundedCornerShape(3.5.dp))
                .background(Color.White.copy(alpha = 0.28f))
                .padding(1.5.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(clamped / 100f)
                    .height(9.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(fill)
            )
            if (isCharging) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = "Charging",
                    tint = Color.Black,
                    modifier = Modifier
                        .size(10.dp)
                        .align(Alignment.Center)
                )
            }
        }
        Box(
            modifier = Modifier
                .width(2.dp)
                .height(5.dp)
                .clip(RoundedCornerShape(topEnd = 2.dp, bottomEnd = 2.dp))
                .background(Color.White.copy(alpha = 0.55f))
        )
    }
}
