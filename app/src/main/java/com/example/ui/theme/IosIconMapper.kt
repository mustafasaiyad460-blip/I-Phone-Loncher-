package com.example.ui.theme

import android.graphics.drawable.Drawable
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import coil.compose.AsyncImage
import com.example.launcher.BuiltInIconPack
import com.example.launcher.IconAppearanceStyle
import com.example.launcher.IconTintPreset

val SquircleShape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    val c = w * 0.24f
    moveTo(0f, h * 0.5f)
    cubicTo(0f, c * 0.45f, c * 0.45f, 0f, w * 0.5f, 0f)
    cubicTo(w - c * 0.45f, 0f, w, c * 0.45f, w, h * 0.5f)
    cubicTo(w, h - c * 0.45f, w - c * 0.45f, h, w * 0.5f, h)
    cubicTo(c * 0.45f, h, 0f, h - c * 0.45f, 0f, h * 0.5f)
    close()
}

data class IosIconVisual(
    val icon: ImageVector,
    val gradient: List<Color>,
    val tint: Color = Color.White
)

fun iosIconVisualFor(iconId: String): IosIconVisual = when (iconId) {
    BuiltInIconPack.PHONE.id -> IosIconVisual(Icons.Rounded.Phone, listOf(Color(0xFF4CE06F), Color(0xFF1F9D45)))
    BuiltInIconPack.MESSAGES.id -> IosIconVisual(Icons.Rounded.Sms, listOf(Color(0xFF5CEB76), Color(0xFF21B847)))
    BuiltInIconPack.CAMERA.id -> IosIconVisual(Icons.Rounded.CameraAlt, listOf(Color(0xFF6B7280), Color(0xFF27272A)))
    BuiltInIconPack.PHOTOS.id -> IosIconVisual(Icons.Rounded.PhotoLibrary, listOf(Color(0xFFFFFFFF), Color(0xFFF3F4F6)), tint = Color(0xFFFF375F))
    BuiltInIconPack.SAFARI.id -> IosIconVisual(Icons.Rounded.Explore, listOf(Color(0xFF48C6FF), Color(0xFF0A66FF)))
    BuiltInIconPack.SETTINGS.id -> IosIconVisual(Icons.Rounded.Settings, listOf(Color(0xFF9CA3AF), Color(0xFF4B5563)))
    BuiltInIconPack.CLOCK.id -> IosIconVisual(Icons.Rounded.Schedule, listOf(Color(0xFF1C1C1E), Color(0xFF000000)))
    BuiltInIconPack.CALCULATOR.id -> IosIconVisual(Icons.Rounded.Calculate, listOf(Color(0xFF3A3A3C), Color(0xFF1C1C1E)), tint = Color(0xFFFF9F0A))
    BuiltInIconPack.APP_STORE.id -> IosIconVisual(Icons.Rounded.Storefront, listOf(Color(0xFF3AC0FF), Color(0xFF006CFF)))
    BuiltInIconPack.MUSIC.id -> IosIconVisual(Icons.Rounded.MusicNote, listOf(Color(0xFFFF5C7C), Color(0xFFE01F49)))
    BuiltInIconPack.MAPS.id -> IosIconVisual(Icons.Rounded.Map, listOf(Color(0xFF52E082), Color(0xFF0A84FF)))
    BuiltInIconPack.MAIL.id -> IosIconVisual(Icons.Rounded.Mail, listOf(Color(0xFF5CC8FF), Color(0xFF007AFF)))
    BuiltInIconPack.NOTES.id -> IosIconVisual(Icons.Rounded.Description, listOf(Color(0xFFFFE57F), Color(0xFFF5B700)), tint = Color(0xFF3A2D00))
    BuiltInIconPack.CALENDAR.id -> IosIconVisual(Icons.Rounded.CalendarMonth, listOf(Color(0xFFFFFFFF), Color(0xFFF2F2F7)), tint = Color(0xFFFF3B30))
    BuiltInIconPack.WEATHER.id -> IosIconVisual(Icons.Rounded.Cloud, listOf(Color(0xFF48B4FF), Color(0xFF1E5ED8)))
    BuiltInIconPack.FILES.id -> IosIconVisual(Icons.Rounded.Folder, listOf(Color(0xFF56B2FF), Color(0xFF006EFF)))
    else -> IosIconVisual(Icons.Rounded.Apps, listOf(Color(0xFF5E5CE6), Color(0xFF2B28A8)))
}

@Composable
fun IosAppIconTile(
    iconId: String,
    customImageUri: String? = null,
    originalIcon: Drawable? = null,
    size: Dp = 60.dp,
    appearance: IconAppearanceStyle = IconAppearanceStyle.DEFAULT,
    tintPreset: IconTintPreset = IconTintPreset.SKY_BLUE,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(size * 0.25f)
    val tintColor = Color(tintPreset.hex)

    val rimBrush = when (appearance) {
        IconAppearanceStyle.LIQUID_GLASS -> Brush.linearGradient(
            listOf(Color.White.copy(alpha = 0.72f), Color.White.copy(alpha = 0.14f), Color.White.copy(alpha = 0.45f))
        )
        IconAppearanceStyle.TINTED -> Brush.linearGradient(
            listOf(tintColor.copy(alpha = 0.75f), tintColor.copy(alpha = 0.18f))
        )
        IconAppearanceStyle.DARK -> Brush.linearGradient(
            listOf(Color.White.copy(alpha = 0.22f), Color.White.copy(alpha = 0.06f))
        )
        IconAppearanceStyle.DEFAULT -> Brush.linearGradient(
            listOf(Color.White.copy(alpha = 0.28f), Color.White.copy(alpha = 0.08f))
        )
    }

    val shadowElev = if (appearance == IconAppearanceStyle.LIQUID_GLASS) 10.dp else 6.dp

    Box(
        modifier = modifier
            .size(size)
            .shadow(elevation = shadowElev, shape = shape, clip = false)
            .clip(shape)
            .border(width = if (appearance == IconAppearanceStyle.LIQUID_GLASS) 1.dp else 0.6.dp, brush = rimBrush, shape = shape),
        contentAlignment = Alignment.Center
    ) {
        when {
            !customImageUri.isNullOrBlank() -> {
                AsyncImage(
                    model = Uri.parse(customImageUri),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            iconId == BuiltInIconPack.ANDROID_ORIGINAL.id && originalIcon != null -> {
                val bitmap = remember(originalIcon) {
                    runCatching { originalIcon.toBitmap(128, 128).asImageBitmap() }.getOrNull()
                }
                if (bitmap != null) {
                    val filter = when (appearance) {
                        IconAppearanceStyle.LIQUID_GLASS -> ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0.15f) })
                        IconAppearanceStyle.TINTED -> ColorFilter.tint(tintColor)
                        else -> null
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                when (appearance) {
                                    IconAppearanceStyle.LIQUID_GLASS -> Color.White.copy(alpha = 0.16f)
                                    IconAppearanceStyle.DARK -> Color(0xFF141519)
                                    IconAppearanceStyle.TINTED -> Color(0xFF111318)
                                    IconAppearanceStyle.DEFAULT -> Color.White
                                }
                            )
                    ) {
                        Image(
                            bitmap = bitmap,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            colorFilter = filter,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(if (appearance == IconAppearanceStyle.LIQUID_GLASS || appearance == IconAppearanceStyle.DARK) size * 0.08f else 0.dp)
                        )
                    }
                } else {
                    StyledIosVectorIcon(iconId, size, appearance, tintColor)
                }
            }
            else -> StyledIosVectorIcon(iconId, size, appearance, tintColor)
        }
    }
}

@Composable
private fun StyledIosVectorIcon(
    iconId: String,
    size: Dp,
    appearance: IconAppearanceStyle,
    tintColor: Color
) {
    val visual = remember(iconId) { iosIconVisualFor(iconId) }

    val bgBrush = when (appearance) {
        IconAppearanceStyle.LIQUID_GLASS -> Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = 0.34f),
                Color.White.copy(alpha = 0.10f),
                Color.White.copy(alpha = 0.20f)
            )
        )
        IconAppearanceStyle.DARK -> Brush.verticalGradient(
            listOf(Color(0xFF282A30), Color(0xFF121318))
        )
        IconAppearanceStyle.TINTED -> Brush.verticalGradient(
            listOf(tintColor.copy(alpha = 0.26f), Color(0xFF121318))
        )
        IconAppearanceStyle.DEFAULT -> Brush.verticalGradient(visual.gradient)
    }

    val glyphTint = when (appearance) {
        IconAppearanceStyle.LIQUID_GLASS -> Color.White.copy(alpha = 0.94f)
        IconAppearanceStyle.DARK -> visual.gradient.first().let { if (it == Color.White) visual.tint else it }
        IconAppearanceStyle.TINTED -> tintColor
        IconAppearanceStyle.DEFAULT -> visual.tint
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgBrush),
        contentAlignment = Alignment.Center
    ) {
        // Specular top sheen for Liquid Glass & Default
        if (appearance == IconAppearanceStyle.LIQUID_GLASS || appearance == IconAppearanceStyle.DEFAULT) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = size * 0.44f)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = if (appearance == IconAppearanceStyle.LIQUID_GLASS) 0.36f else 0.24f),
                                Color.Transparent
                            )
                        )
                    )
            )
        }
        Icon(
            imageVector = visual.icon,
            contentDescription = null,
            tint = glyphTint,
            modifier = Modifier.size(size * 0.54f)
        )
    }
}
