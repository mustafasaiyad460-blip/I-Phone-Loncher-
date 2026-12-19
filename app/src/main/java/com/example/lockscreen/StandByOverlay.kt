package com.example.lockscreen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.launcher.SystemTelemetryState
import com.example.ui.theme.IosGreen
import com.example.ui.theme.IosOrange
import com.example.ui.theme.IosRed
import com.example.ui.theme.OutfitFamily
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun StandByOverlay(
    visible: Boolean,
    telemetry: SystemTelemetryState,
    onDismiss: () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        var nightRedTint by remember { mutableStateOf(false) }
        var now by remember { mutableStateOf(Date()) }
        LaunchedEffect(Unit) {
            while (true) {
                now = Date()
                delay(15_000)
            }
        }

        val timeText = remember(now) { SimpleDateFormat("h:mm", Locale.getDefault()).format(now) }
        val dayText = remember(now) { SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(now) }
        val accent = if (nightRedTint) IosRed else Color.White
        val secondary = if (nightRedTint) IosRed.copy(alpha = 0.72f) else IosOrange
        val topPad = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        val botPad = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .padding(top = topPad + 16.dp, bottom = botPad + 24.dp, start = 24.dp, end = 24.dp)
        ) {
            // Top bar: StandBy label + Night Red toggle + Close
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.White.copy(alpha = 0.1f))
                        .clickable { nightRedTint = !nightRedTint }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bedtime,
                        contentDescription = "Night Mode",
                        tint = if (nightRedTint) IosRed else Color.White.copy(alpha = 0.8f),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (nightRedTint) "Night Tint On" else "StandBy",
                        style = MaterialTheme.typography.labelLarge,
                        color = accent
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("standby_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Exit StandBy",
                        tint = accent.copy(alpha = 0.85f)
                    )
                }
            }

            // Center giant Always-On Clock + Battery Ring
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Text(
                    text = dayText.uppercase(),
                    style = MaterialTheme.typography.titleMedium.copy(
                        letterSpacing = 2.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = secondary
                )

                Text(
                    text = timeText,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily = OutfitFamily,
                        fontSize = 116.sp,
                        lineHeight = 116.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-3).sp
                    ),
                    color = accent
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(22.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Box(modifier = Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                            val ringColor = if (nightRedTint) IosRed else IosGreen
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawArc(
                                    color = ringColor.copy(alpha = 0.22f),
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(8f, cap = StrokeCap.Round)
                                )
                                drawArc(
                                    color = ringColor,
                                    startAngle = -90f,
                                    sweepAngle = (telemetry.batteryPercent / 100f) * 360f,
                                    useCenter = false,
                                    style = Stroke(8f, cap = StrokeCap.Round)
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.BatteryChargingFull,
                                contentDescription = null,
                                tint = ringColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "${telemetry.batteryPercent}%",
                                style = MaterialTheme.typography.titleLarge,
                                color = accent
                            )
                            Text(
                                text = if (telemetry.isCharging) "Charging" else "Battery",
                                style = MaterialTheme.typography.labelSmall,
                                color = accent.copy(alpha = 0.65f)
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(22.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WbSunny,
                            contentDescription = null,
                            tint = if (nightRedTint) IosRed else Color(0xFFFFD60A),
                            modifier = Modifier.size(28.dp)
                        )
                        Column {
                            Text("72°", style = MaterialTheme.typography.titleLarge, color = accent)
                            Text("Clear", style = MaterialTheme.typography.labelSmall, color = accent.copy(alpha = 0.65f))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(1.dp))
            Text(
                text = "Tap Close to return",
                style = MaterialTheme.typography.labelSmall,
                color = accent.copy(alpha = 0.45f),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .clickable(onClick = onDismiss)
            )
        }
    }
}
