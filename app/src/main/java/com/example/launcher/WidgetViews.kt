package com.example.launcher

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.RemoveCircle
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.IosGreen
import com.example.ui.theme.IosOrange
import com.example.ui.theme.IosRed
import com.example.ui.theme.frostedGlass
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun HomeWidgetCard(
    widget: HomeWidgetConfig,
    telemetry: SystemTelemetryState,
    jiggleMode: Boolean,
    onToggleSize: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(148.dp)
            .clickable {
                if (!jiggleMode) onToggleSize()
            }
    ) {
        when (widget.type) {
            WidgetType.CLOCK -> ClockWidget(modifier = Modifier.fillMaxSize())
            WidgetType.BATTERY -> BatteryWidget(telemetry = telemetry, modifier = Modifier.fillMaxSize())
            WidgetType.WEATHER -> WeatherWidget(modifier = Modifier.fillMaxSize())
            WidgetType.CALENDAR -> CalendarWidget(modifier = Modifier.fillMaxSize())
            WidgetType.PHOTOS -> PhotosWidget(modifier = Modifier.fillMaxSize())
        }

        if (jiggleMode) {
            IconButton(
                onClick = onRemove,
                modifier = Modifier.align(Alignment.TopStart)
            ) {
                Icon(
                    imageVector = Icons.Rounded.RemoveCircle,
                    contentDescription = "Remove ${widget.type.title} widget",
                    tint = Color.White.copy(alpha = 0.92f),
                    modifier = Modifier.size(22.dp)
                )
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color.Black.copy(alpha = 0.55f))
                    .clickable(onClick = onToggleSize)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = if (widget.size == WidgetSize.SMALL) "Expand" else "Compact",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun ClockWidget(modifier: Modifier = Modifier) {
    var now by remember { mutableStateOf(Calendar.getInstance()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = Calendar.getInstance()
            delay(15_000)
        }
    }
    val hour = now.get(Calendar.HOUR)
    val minute = now.get(Calendar.MINUTE)
    val digital = remember(now) { SimpleDateFormat("h:mm", Locale.getDefault()).format(now.time) }
    val amPm = remember(now) { SimpleDateFormat("a", Locale.getDefault()).format(now.time) }

    Box(
        modifier = modifier
            .frostedGlass(cornerRadius = 24.dp, tintAlpha = 0.45f, borderAlpha = 0.25f)
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Canvas(modifier = Modifier.size(96.dp)) {
                val r = size.minDimension / 2f
                val center = Offset(size.width / 2f, size.height / 2f)
                drawCircle(color = Color.White.copy(alpha = 0.14f), radius = r)
                drawCircle(color = Color.White.copy(alpha = 0.35f), radius = r, style = Stroke(2f))
                for (i in 0 until 12) {
                    val angle = (i * 30.0 - 90.0) * PI / 180.0
                    val inner = r * 0.78f
                    val outer = r * 0.90f
                    drawLine(
                        color = Color.White.copy(alpha = 0.75f),
                        start = Offset(center.x + (cos(angle) * inner).toFloat(), center.y + (sin(angle) * inner).toFloat()),
                        end = Offset(center.x + (cos(angle) * outer).toFloat(), center.y + (sin(angle) * outer).toFloat()),
                        strokeWidth = if (i % 3 == 0) 4f else 2f,
                        cap = StrokeCap.Round
                    )
                }
                val hourAngle = (((hour + minute / 60f) * 30.0) - 90.0) * PI / 180.0
                drawLine(
                    color = Color.White,
                    start = center,
                    end = Offset(center.x + (cos(hourAngle) * r * 0.48f).toFloat(), center.y + (sin(hourAngle) * r * 0.48f).toFloat()),
                    strokeWidth = 6f,
                    cap = StrokeCap.Round
                )
                val minAngle = ((minute * 6.0) - 90.0) * PI / 180.0
                drawLine(
                    color = IosOrange,
                    start = center,
                    end = Offset(center.x + (cos(minAngle) * r * 0.7f).toFloat(), center.y + (sin(minAngle) * r * 0.7f).toFloat()),
                    strokeWidth = 4f,
                    cap = StrokeCap.Round
                )
                drawCircle(color = Color.White, radius = 5f, center = center)
            }
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(start = 6.dp)
            ) {
                Text(
                    text = digital,
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    maxLines = 1
                )
                Text(
                    text = amPm,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.7f)
                )
            }
        }
    }
}

@Composable
private fun BatteryWidget(
    telemetry: SystemTelemetryState,
    modifier: Modifier = Modifier
) {
    val pct = telemetry.batteryPercent.coerceIn(0, 100)
    val ringColor = when {
        telemetry.isCharging -> IosGreen
        pct <= 20 -> IosRed
        pct <= 45 -> IosOrange
        else -> IosGreen
    }

    Column(
        modifier = modifier
            .frostedGlass(cornerRadius = 24.dp, tintAlpha = 0.45f, borderAlpha = 0.25f)
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Box(modifier = Modifier.size(64.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawArc(
                    color = Color.White.copy(alpha = 0.16f),
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = 11f, cap = StrokeCap.Round)
                )
                drawArc(
                    color = ringColor,
                    startAngle = -90f,
                    sweepAngle = (pct / 100f) * 360f,
                    useCenter = false,
                    style = Stroke(width = 11f, cap = StrokeCap.Round)
                )
            }
            Icon(
                imageVector = if (telemetry.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.Bolt,
                contentDescription = "Battery",
                tint = ringColor,
                modifier = Modifier.size(24.dp)
            )
        }
        Column {
            Text(
                text = "$pct%",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
            Text(
                text = if (telemetry.isCharging) "Charging" else "Device Battery",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.72f)
            )
        }
    }
}

@Composable
private fun WeatherWidget(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.verticalGradient(listOf(Color(0xFF2F72C4), Color(0xFF1A437E)))
            )
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column {
                Text(
                    text = "Local",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White
                )
                Text(
                    text = "72°",
                    style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Light, fontSize = 36.sp),
                    color = Color.White
                )
            }
            Icon(
                imageVector = Icons.Rounded.WbSunny,
                contentDescription = "Sunny",
                tint = Color(0xFFFFD60A),
                modifier = Modifier.size(28.dp)
            )
        }
        Column {
            Text(
                text = "Clear Sky",
                style = MaterialTheme.typography.labelLarge,
                color = Color.White
            )
            Text(
                text = "H:76°  L:58°",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.78f)
            )
        }
    }
}

@Composable
private fun CalendarWidget(modifier: Modifier = Modifier) {
    val now = remember { Date() }
    val dayOfWeek = remember(now) { SimpleDateFormat("EEEE", Locale.getDefault()).format(now).uppercase() }
    val dayNum = remember(now) { SimpleDateFormat("d", Locale.getDefault()).format(now) }
    val monthYear = remember(now) { SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(now) }

    Column(
        modifier = modifier
            .frostedGlass(cornerRadius = 24.dp, tintAlpha = 0.48f, borderAlpha = 0.25f)
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = dayOfWeek,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp),
                color = IosRed
            )
            Text(
                text = dayNum,
                style = MaterialTheme.typography.headlineLarge.copy(fontSize = 38.sp, fontWeight = FontWeight.Light),
                color = Color.White
            )
        }
        Text(
            text = monthYear,
            style = MaterialTheme.typography.labelLarge,
            color = Color.White.copy(alpha = 0.75f)
        )
    }
}

@Composable
private fun PhotosWidget(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_photo_widget),
            contentDescription = "Featured Photo",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.58f))
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(14.dp)
        ) {
            Text(
                text = "FEATURED",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                color = Color.White.copy(alpha = 0.8f)
            )
            Text(
                text = "Alpine Reflection",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White
            )
        }
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp)
                .size(8.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.85f))
        )
    }
}
