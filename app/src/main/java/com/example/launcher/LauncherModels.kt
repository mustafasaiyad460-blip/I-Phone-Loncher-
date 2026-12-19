package com.example.launcher

import android.graphics.drawable.Drawable
import androidx.compose.ui.graphics.ImageBitmap

enum class AppCategory(val displayName: String) {
    SUGGESTIONS("Suggestions"),
    PRODUCTIVITY("Productivity & Finance"),
    SOCIAL("Social"),
    ENTERTAINMENT("Entertainment"),
    UTILITIES("Utilities"),
    CREATIVITY("Creativity"),
    SYSTEM("System & Settings")
}

enum class BuiltInIconPack(val id: String, val label: String) {
    AUTO("auto", "iOS Style"),
    PHONE("phone", "Phone"),
    MESSAGES("messages", "Messages"),
    CAMERA("camera", "Camera"),
    PHOTOS("photos", "Photos"),
    SAFARI("safari", "Browser"),
    SETTINGS("settings", "Settings"),
    CLOCK("clock", "Clock"),
    CALCULATOR("calculator", "Calculator"),
    APP_STORE("appstore", "Store"),
    MUSIC("music", "Music"),
    MAPS("maps", "Maps"),
    MAIL("mail", "Mail"),
    NOTES("notes", "Notes"),
    CALENDAR("calendar", "Calendar"),
    WEATHER("weather", "Weather"),
    FILES("files", "Files"),
    ANDROID_ORIGINAL("original", "Original")
}

enum class WidgetType(val id: String, val title: String) {
    CLOCK("clock", "Clock"),
    WEATHER("weather", "Weather"),
    BATTERY("battery", "Battery"),
    CALENDAR("calendar", "Calendar"),
    PHOTOS("photos", "Photos")
}

enum class WidgetSize(val spanCols: Int, val label: String) {
    SMALL(2, "Small"),
    MEDIUM(4, "Medium")
}

data class HomeWidgetConfig(
    val id: String,
    val type: WidgetType,
    val size: WidgetSize = WidgetSize.SMALL
)

data class AppOverride(
    val customLabel: String? = null,
    val iconPackId: String? = null,
    val customImageUri: String? = null
)

data class AppFolder(
    val id: String,
    val name: String,
    val packageNames: List<String>,
    val page: Int = 0
)

data class InstalledApp(
    val packageName: String,
    val activityName: String,
    val originalLabel: String,
    val displayLabel: String,
    val category: AppCategory,
    val iosIconId: String,
    val customImageUri: String? = null,
    val isInternal: Boolean = false,
    val internalRoute: String? = null,
    val originalIcon: Drawable? = null,
    val iconBitmap: ImageBitmap? = null
)

enum class WallpaperOption(val id: String, val title: String) {
    AURORA("aurora", "Aurora Glass"),
    SUNSET("sunset", "Sunset Silk"),
    DESERT("desert", "Titanium Dune"),
    CUSTOM("custom", "Custom Photo")
}

enum class LockClockStyle(val id: String, val label: String) {
    BOLD("bold", "Modern"),
    ROUNDED("rounded", "Rounded"),
    SERIF("serif", "Editorial"),
    MONO("mono", "Technical")
}

enum class LockClockColor(val id: String, val label: String, val hex: Long) {
    WHITE("white", "Pure White", 0xFFFFFFFF),
    ICE("ice", "Ice Blue", 0xFFBEE7FF),
    PEACH("peach", "Warm Peach", 0xFFFFD8C2),
    MINT("mint", "Mint Frost", 0xFFB8F7DF),
    LILAC("lilac", "Soft Lilac", 0xFFE2CCFF)
}

enum class AnimationSpeed(val id: String, val label: String, val stiffnessMultiplier: Float) {
    CRISP("crisp", "Snappy", 1.35f),
    NORMAL("normal", "Fluid", 1.0f),
    RELAXED("relaxed", "Smooth", 0.72f)
}

enum class AssistivePosition(val id: String, val label: String) {
    RIGHT_MID("right_mid", "Right Edge"),
    LEFT_MID("left_mid", "Left Edge"),
    BOTTOM_RIGHT("bottom_right", "Lower Right")
}

enum class IconAppearanceStyle(val id: String, val label: String) {
    DEFAULT("default", "Default"),
    DARK("dark", "Dark"),
    TINTED("tinted", "Tinted"),
    LIQUID_GLASS("liquid_glass", "Clear Glass")
}

enum class IconTintPreset(val id: String, val label: String, val hex: Long) {
    SKY_BLUE("sky_blue", "Sky Blue", 0xFF64D2FF),
    COSMIC_ORANGE("cosmic_orange", "Desert Gold", 0xFFFF9F4A),
    SAGE("sage", "Sage", 0xFF7AD6A6),
    LAVENDER("lavender", "Lavender", 0xFFC8A6FF),
    TITANIUM("titanium", "Titanium", 0xFFD1D5DB),
    ROSE("rose", "Rose", 0xFFFF7AA2)
}

enum class SurfaceMaterialMode(val id: String, val label: String) {
    LIQUID_GLASS("liquid_glass", "Liquid Glass"),
    SOLID("solid", "Solid Frost")
}

enum class LockShortcutAction(val id: String, val label: String) {
    FLASHLIGHT("flashlight", "Flashlight"),
    CAMERA("camera", "Camera"),
    CALCULATOR("calculator", "Calculator"),
    TIMER("timer", "Timer"),
    FOCUS("focus", "Focus"),
    SPOTLIGHT("spotlight", "Search"),
    SETTINGS("settings", "Settings"),
    NONE("none", "Hidden")
}

enum class ActionButtonAction(val id: String, val label: String) {
    SILENT_FOCUS("silent", "Focus / DND"),
    CAMERA("camera", "Camera"),
    FLASHLIGHT("flashlight", "Flashlight"),
    CONTROL_CENTER("cc", "Controls"),
    SPOTLIGHT("spotlight", "Search"),
    STANDBY("standby", "StandBy")
}

enum class AppScreen {
    DASHBOARD,
    HOME,
    SETTINGS
}

data class LauncherSettings(
    val themeVersion: Int = 2,
    val iphoneModeEnabled: Boolean = false,
    val darkMode: Boolean = true,
    val wallpaper: WallpaperOption = WallpaperOption.AURORA,
    val customWallpaperUri: String? = null,
    val gridColumns: Int = 4,
    val iconSizeDp: Int = 60,
    val showLabels: Boolean = true,
    val largeIcons: Boolean = false,
    val iconAppearance: IconAppearanceStyle = IconAppearanceStyle.DEFAULT,
    val iconTint: IconTintPreset = IconTintPreset.SKY_BLUE,
    val surfaceMaterial: SurfaceMaterialMode = SurfaceMaterialMode.LIQUID_GLASS,
    val lockClockGlass: Boolean = true,
    val lockClockTall: Boolean = true,
    val lockLeftShortcut: LockShortcutAction = LockShortcutAction.FLASHLIGHT,
    val lockRightShortcut: LockShortcutAction = LockShortcutAction.CAMERA,
    val actionButtonEnabled: Boolean = false,
    val actionButtonAction: ActionButtonAction = ActionButtonAction.FLASHLIGHT,
    val cameraControlEnabled: Boolean = false,
    val animationSpeed: AnimationSpeed = AnimationSpeed.CRISP,
    val dynamicIslandEnabled: Boolean = true,
    val assistiveTouchEnabled: Boolean = false,
    val assistivePosition: AssistivePosition = AssistivePosition.RIGHT_MID,
    val lockClockStyle: LockClockStyle = LockClockStyle.BOLD,
    val lockClockColor: LockClockColor = LockClockColor.WHITE,
    val controlCenterSensitivity: Float = 0.55f,
    val showFlashlightTile: Boolean = true,
    val showTimerTile: Boolean = true,
    val showCalculatorTile: Boolean = true,
    val showCameraTile: Boolean = true,
    val showScreenRecordTile: Boolean = true,
    val dockPackages: List<String> = emptyList(),
    val appOverrides: Map<String, AppOverride> = emptyMap(),
    val folders: List<AppFolder> = emptyList(),
    val widgets: List<HomeWidgetConfig> = listOf(
        HomeWidgetConfig("w_clock", WidgetType.CLOCK, WidgetSize.SMALL),
        HomeWidgetConfig("w_battery", WidgetType.BATTERY, WidgetSize.SMALL),
        HomeWidgetConfig("w_photos", WidgetType.PHOTOS, WidgetSize.MEDIUM)
    )
)

data class LiveNotificationItem(
    val key: String,
    val packageName: String,
    val appName: String,
    val title: String,
    val text: String,
    val timestamp: Long
)

data class SystemTelemetryState(
    val brightness: Float = 0.65f,
    val mediaVolume: Float = 0.5f,
    val batteryPercent: Int = 86,
    val isCharging: Boolean = false,
    val wifiEnabled: Boolean = true,
    val bluetoothEnabled: Boolean = true,
    val cellularConnected: Boolean = true,
    val airplaneMode: Boolean = false,
    val dndEnabled: Boolean = false,
    val autoRotateEnabled: Boolean = false,
    val flashlightOn: Boolean = false,
    val hasFlashlight: Boolean = false,
    val activeTimerSeconds: Int = 0,
    val timerRunning: Boolean = false,
    val mediaTitle: String = "No Media Playing",
    val mediaArtist: String = "Audio Controls",
    val mediaPlaying: Boolean = false
)
