package com.example.overlay

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.launcher.AssistivePosition
import com.example.ui.theme.frostedGlass

@Composable
fun AssistiveTouchOverlay(
    enabled: Boolean,
    position: AssistivePosition,
    onHome: () -> Unit,
    onLock: () -> Unit,
    onControlCenter: () -> Unit,
    onNotifications: () -> Unit,
    onRecents: () -> Unit,
    onDashboard: () -> Unit
) {
    if (!enabled) return
    var menuOpen by remember { mutableStateOf(false) }

    val align = when (position) {
        AssistivePosition.LEFT_MID -> Alignment.CenterStart
        AssistivePosition.BOTTOM_RIGHT -> Alignment.BottomEnd
        AssistivePosition.RIGHT_MID -> Alignment.CenterEnd
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (!menuOpen) {
            Box(
                modifier = Modifier
                    .align(align)
                    .padding(horizontal = 10.dp, vertical = 120.dp)
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.45f))
                    .border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                    .clickable { menuOpen = true },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.35f))
                        .border(2.dp, Color.White.copy(alpha = 0.72f), CircleShape)
                )
            }
        }

        AnimatedVisibility(
            visible = menuOpen,
            enter = fadeIn() + scaleIn(initialScale = 0.7f),
            exit = fadeOut() + scaleOut(targetScale = 0.7f),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Box(
                modifier = Modifier
                    .frostedGlass(cornerRadius = 30.dp, tintAlpha = 0.78f, borderAlpha = 0.24f)
                    .padding(20.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                        AssistiveTile(Icons.Rounded.Notifications, "Alerts") {
                            menuOpen = false; onNotifications()
                        }
                        AssistiveTile(Icons.Rounded.Tune, "Controls") {
                            menuOpen = false; onControlCenter()
                        }
                        AssistiveTile(Icons.Rounded.Lock, "Lock") {
                            menuOpen = false; onLock()
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                        AssistiveTile(Icons.Rounded.Home, "Home") {
                            menuOpen = false; onHome()
                        }
                        AssistiveTile(Icons.Rounded.ViewCarousel, "Recents") {
                            menuOpen = false; onRecents()
                        }
                        AssistiveTile(Icons.Rounded.Dashboard, "Mode") {
                            menuOpen = false; onDashboard()
                        }
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color.White.copy(alpha = 0.16f))
                            .clickable { menuOpen = false }
                            .padding(horizontal = 20.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "Close",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AssistiveTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .size(72.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = Color.White,
            modifier = Modifier.size(28.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White
        )
    }
}
