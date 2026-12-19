package com.example.launcher

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SystemAppsRepository(private val context: Context) {

    companion object {
        const val INTERNAL_SETTINGS_PKG = "internal.ios.settings"
        const val INTERNAL_DASHBOARD_PKG = "internal.ios.dashboard"
        const val INTERNAL_LOCK_PKG = "internal.ios.lock"
    }

    suspend fun loadApps(overrides: Map<String, AppOverride>): List<InstalledApp> =
        withContext(Dispatchers.IO) {
            val pm = context.packageManager
            val mainIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(mainIntent, PackageManager.ResolveInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(mainIntent, 0)
            }

            val internalApps = listOf(
                buildInternalApp(
                    packageName = INTERNAL_SETTINGS_PKG,
                    baseName = "Settings",
                    category = AppCategory.SYSTEM,
                    defaultIconId = BuiltInIconPack.SETTINGS.id,
                    route = "settings",
                    overrides = overrides
                ),
                buildInternalApp(
                    packageName = INTERNAL_DASHBOARD_PKG,
                    baseName = "iOS Mode",
                    category = AppCategory.UTILITIES,
                    defaultIconId = BuiltInIconPack.APP_STORE.id,
                    route = "dashboard",
                    overrides = overrides
                ),
                buildInternalApp(
                    packageName = INTERNAL_LOCK_PKG,
                    baseName = "Lock Screen",
                    category = AppCategory.UTILITIES,
                    defaultIconId = BuiltInIconPack.CLOCK.id,
                    route = "lock",
                    overrides = overrides
                )
            )

            val discovered = resolved
                .filter { it.activityInfo.packageName != context.packageName }
                .distinctBy { it.activityInfo.packageName }
                .map { info ->
                    val pkg = info.activityInfo.packageName
                    val origLabel = info.loadLabel(pm)?.toString()?.ifBlank { pkg } ?: pkg
                    val mapping = mapToIosMetadata(pkg, origLabel)
                    val ov = overrides[pkg]
                    val drawable = runCatching { info.loadIcon(pm) }.getOrNull()
                    val cachedBmp = if (drawable != null && (ov?.iconPackId ?: mapping.iconId) == BuiltInIconPack.ANDROID_ORIGINAL.id) {
                        runCatching { drawable.toBitmap(144, 144).asImageBitmap() }.getOrNull()
                    } else {
                        null
                    }
                    InstalledApp(
                        packageName = pkg,
                        activityName = info.activityInfo.name,
                        originalLabel = origLabel,
                        displayLabel = ov?.customLabel?.takeIf { it.isNotBlank() } ?: mapping.cleanName,
                        category = mapping.category,
                        iosIconId = ov?.iconPackId ?: mapping.iconId,
                        customImageUri = ov?.customImageUri,
                        originalIcon = drawable,
                        iconBitmap = cachedBmp
                    )
                }
                .sortedBy { it.displayLabel.lowercase() }

            internalApps + discovered
        }

    private fun buildInternalApp(
        packageName: String,
        baseName: String,
        category: AppCategory,
        defaultIconId: String,
        route: String,
        overrides: Map<String, AppOverride>
    ): InstalledApp {
        val ov = overrides[packageName]
        return InstalledApp(
            packageName = packageName,
            activityName = route,
            originalLabel = baseName,
            displayLabel = ov?.customLabel?.takeIf { it.isNotBlank() } ?: baseName,
            category = category,
            iosIconId = ov?.iconPackId ?: defaultIconId,
            customImageUri = ov?.customImageUri,
            isInternal = true,
            internalRoute = route
        )
    }

    fun launchApp(app: InstalledApp): Boolean {
        return runCatching {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                component = ComponentName(app.packageName, app.activityName)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
            }
            context.startActivity(intent)
            true
        }.getOrElse {
            runCatching {
                val fallback = context.packageManager.getLaunchIntentForPackage(app.packageName)
                if (fallback != null) {
                    fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(fallback)
                    true
                } else {
                    false
                }
            }.getOrDefault(false)
        }
    }

    fun launchDialer() {
        runCatching {
            val intent = Intent(Intent.ACTION_DIAL).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    }

    fun launchCamera() {
        runCatching {
            val intent = Intent("android.media.action.STILL_IMAGE_CAMERA").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }.onFailure {
            runCatching {
                context.startActivity(
                    Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            }
        }
    }

    fun launchCalculator() {
        val calcIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_APP_CALCULATOR)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(calcIntent) }.onFailure {
            runCatching {
                val intent = context.packageManager.getLaunchIntentForPackage("com.google.android.calculator")
                    ?: context.packageManager.getLaunchIntentForPackage("com.android.calculator2")
                intent?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                if (intent != null) context.startActivity(intent)
            }
        }
    }

    fun launchBrowser() {
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    }

    fun launchMessages() {
        runCatching {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_APP_MESSAGING)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    private data class IosMapping(val cleanName: String, val iconId: String, val category: AppCategory)

    private fun mapToIosMetadata(pkg: String, label: String): IosMapping {
        val p = pkg.lowercase()
        val l = label.lowercase()
        return when {
            p.contains("dialer") || p.contains("telecom") || p.contains("contacts") && l.contains("phone") || l == "phone" ->
                IosMapping("Phone", BuiltInIconPack.PHONE.id, AppCategory.SOCIAL)
            p.contains("mms") || p.contains("messaging") || l == "messages" ->
                IosMapping("Messages", BuiltInIconPack.MESSAGES.id, AppCategory.SOCIAL)
            p.contains("camera") || l == "camera" ->
                IosMapping("Camera", BuiltInIconPack.CAMERA.id, AppCategory.CREATIVITY)
            p.contains("gallery") || p.contains("photos") || l == "photos" || l == "gallery" ->
                IosMapping("Photos", BuiltInIconPack.PHOTOS.id, AppCategory.CREATIVITY)
            p.contains("chrome") || p.contains("browser") || p.contains("firefox") || p.contains("edge") ->
                IosMapping("Safari", BuiltInIconPack.SAFARI.id, AppCategory.UTILITIES)
            p == "com.android.settings" || l == "settings" ->
                IosMapping("Settings", BuiltInIconPack.SETTINGS.id, AppCategory.SYSTEM)
            p.contains("deskclock") || p.contains("clock") || l == "clock" ->
                IosMapping("Clock", BuiltInIconPack.CLOCK.id, AppCategory.UTILITIES)
            p.contains("calculator") || l == "calculator" ->
                IosMapping("Calculator", BuiltInIconPack.CALCULATOR.id, AppCategory.PRODUCTIVITY)
            p.contains("vending") || l.contains("play store") ->
                IosMapping("App Store", BuiltInIconPack.APP_STORE.id, AppCategory.UTILITIES)
            p.contains("music") || p.contains("spotify") || p.contains("youtube.music") ->
                IosMapping("Music", BuiltInIconPack.MUSIC.id, AppCategory.ENTERTAINMENT)
            p.contains("maps") || l == "maps" ->
                IosMapping("Maps", BuiltInIconPack.MAPS.id, AppCategory.UTILITIES)
            p.contains("gm") || p.contains("mail") || p.contains("outlook") ->
                IosMapping("Mail", BuiltInIconPack.MAIL.id, AppCategory.PRODUCTIVITY)
            p.contains("keep") || p.contains("notes") || l.contains("notes") ->
                IosMapping("Notes", BuiltInIconPack.NOTES.id, AppCategory.PRODUCTIVITY)
            p.contains("calendar") || l.contains("calendar") ->
                IosMapping("Calendar", BuiltInIconPack.CALENDAR.id, AppCategory.PRODUCTIVITY)
            p.contains("weather") || l.contains("weather") ->
                IosMapping("Weather", BuiltInIconPack.WEATHER.id, AppCategory.UTILITIES)
            p.contains("documentsui") || p.contains("files") ->
                IosMapping("Files", BuiltInIconPack.FILES.id, AppCategory.PRODUCTIVITY)
            p.contains("youtube") || p.contains("netflix") || p.contains("twitch") || p.contains("tiktok") ->
                IosMapping(label, BuiltInIconPack.ANDROID_ORIGINAL.id, AppCategory.ENTERTAINMENT)
            p.contains("whatsapp") || p.contains("instagram") || p.contains("twitter") || p.contains("facebook") || p.contains("telegram") || p.contains("discord") || p.contains("snapchat") ->
                IosMapping(label, BuiltInIconPack.ANDROID_ORIGINAL.id, AppCategory.SOCIAL)
            p.contains("docs") || p.contains("sheets") || p.contains("drive") || p.contains("office") || p.contains("bank") || p.contains("pay") ->
                IosMapping(label, BuiltInIconPack.ANDROID_ORIGINAL.id, AppCategory.PRODUCTIVITY)
            p.contains("photo") || p.contains("edit") || p.contains("figma") || p.contains("canva") ->
                IosMapping(label, BuiltInIconPack.ANDROID_ORIGINAL.id, AppCategory.CREATIVITY)
            else ->
                IosMapping(label, BuiltInIconPack.ANDROID_ORIGINAL.id, AppCategory.UTILITIES)
        }
    }

    fun pickDefaultDock(apps: List<InstalledApp>): List<String> {
        val preferredIds = listOf(
            BuiltInIconPack.PHONE.id,
            BuiltInIconPack.SAFARI.id,
            BuiltInIconPack.MESSAGES.id,
            BuiltInIconPack.SETTINGS.id
        )
        val result = mutableListOf<String>()
        for (iconId in preferredIds) {
            apps.firstOrNull { it.iosIconId == iconId && it.packageName !in result }?.let {
                result.add(it.packageName)
            }
        }
        if (result.size < 4) {
            apps.filter { it.packageName !in result }.take(4 - result.size).forEach {
                result.add(it.packageName)
            }
        }
        return result.take(4)
    }
}
