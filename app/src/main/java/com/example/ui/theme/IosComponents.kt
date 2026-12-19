package com.example.ui.theme

import android.net.Uri
import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.launcher.WallpaperOption

@Composable
fun IosSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    testTag: String? = null
) {
    val trackColor by animateColorAsState(
        targetValue = if (checked) IosGreen else Color(0xFF787880).copy(alpha = 0.36f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "ios_switch_track"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.dp else 2.dp,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
        label = "ios_switch_thumb"
    )

    Box(
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .minimumInteractiveComponentSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onCheckedChange(!checked) },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(51.dp)
                .height(31.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(trackColor),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .size(27.dp)
                    .shadow(3.dp, CircleShape)
                    .clip(CircleShape)
                    .background(Color.White)
            )
        }
    }
}

@Composable
fun LauncherWallpaperBackground(
    wallpaper: WallpaperOption,
    customWallpaperUri: String?,
    blurRadius: Dp = 0.dp,
    dimAlpha: Float = 0f,
    modifier: Modifier = Modifier
) {
    val blurMod = if (blurRadius > 0.dp && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Modifier.blur(blurRadius, BlurredEdgeTreatment.Rectangle)
    } else {
        Modifier
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (wallpaper == WallpaperOption.CUSTOM && !customWallpaperUri.isNullOrBlank()) {
            AsyncImage(
                model = Uri.parse(customWallpaperUri),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().then(blurMod)
            )
        } else {
            val resId = when (wallpaper) {
                WallpaperOption.SUNSET -> R.drawable.img_wallpaper_sunset
                WallpaperOption.DESERT -> R.drawable.img_wallpaper_desert
                else -> R.drawable.img_wallpaper_aurora
            }
            Image(
                painter = painterResource(id = resId),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().then(blurMod)
            )
        }

        val fallbackDim = if (blurRadius > 0.dp && Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            (dimAlpha + 0.35f).coerceAtMost(0.75f)
        } else {
            dimAlpha
        }

        if (fallbackDim > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = fallbackDim))
            )
        }
    }
}

fun Modifier.frostedGlass(
    cornerRadius: Dp = 24.dp,
    tintAlpha: Float = 0.36f,
    borderAlpha: Float = 0.24f,
    darkTint: Boolean = true,
    isLiquidGlass: Boolean = true
): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    val base = if (darkTint) Color(0xFF14161D) else Color.White
    val effectiveAlpha = if (isLiquidGlass) (tintAlpha * 0.68f).coerceAtLeast(0.14f) else (tintAlpha + 0.28f).coerceAtMost(0.92f)
    val rimBrush = if (isLiquidGlass) {
        Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = (borderAlpha + 0.36f).coerceAtMost(0.75f)),
                Color.White.copy(alpha = 0.08f),
                Color.White.copy(alpha = (borderAlpha + 0.14f).coerceAtMost(0.45f))
            )
        )
    } else {
        Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = borderAlpha * 0.7f),
                Color.White.copy(alpha = borderAlpha * 0.4f)
            )
        )
    }
    return this
        .clip(shape)
        .background(
            Brush.verticalGradient(
                listOf(
                    base.copy(alpha = (effectiveAlpha + if (isLiquidGlass) 0.10f else 0.04f).coerceAtMost(0.95f)),
                    base.copy(alpha = effectiveAlpha),
                    Color.White.copy(alpha = if (isLiquidGlass) 0.05f else 0.0f)
                )
            )
        )
        .border(if (isLiquidGlass) 1.dp else 0.6.dp, rimBrush, shape)
}
