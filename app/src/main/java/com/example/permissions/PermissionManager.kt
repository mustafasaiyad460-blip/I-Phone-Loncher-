package com.example.permissions

import android.app.role.RoleManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.text.TextUtils
import com.example.overlay.LauncherAccessibilityService
import com.example.overlay.LauncherNotificationListenerService

enum class PermissionKind(
    val id: String,
    val title: String,
    val subtitle: String,
    val stepNumber: Int
) {
    HOME_ROLE(
        id = "role_home",
        title = "Default Home App",
        subtitle = "Set iPhone Launcher as your primary home screen (ROLE_HOME)",
        stepNumber = 1
    ),
    OVERLAY(
        id = "system_alert_window",
        title = "Display Over Other Apps",
        subtitle = "Enable Status Bar, Dynamic Island, Control Center & Lock Screen overlays",
        stepNumber = 2
    ),
    ACCESSIBILITY(
        id = "bind_accessibility_service",
        title = "Accessibility Service",
        subtitle = "Power top-edge swipe gestures, lock trigger & smooth navigation",
        stepNumber = 3
    ),
    NOTIFICATION_LISTENER(
        id = "bind_notification_listener",
        title = "Notification Access",
        subtitle = "Sync live app notifications to iOS Notification Center & Lock Screen",
        stepNumber = 4
    ),
    WRITE_SETTINGS(
        id = "write_settings",
        title = "Modify System Settings",
        subtitle = "Adjust screen brightness, auto-rotate & sound directly in Control Center",
        stepNumber = 5
    )
}

data class PermissionStatus(
    val kind: PermissionKind,
    val granted: Boolean
)

object PermissionManager {

    fun getAllStatuses(context: Context): List<PermissionStatus> = listOf(
        PermissionStatus(PermissionKind.HOME_ROLE, isDefaultHomeApp(context)),
        PermissionStatus(PermissionKind.OVERLAY, canDrawOverlays(context)),
        PermissionStatus(PermissionKind.ACCESSIBILITY, isAccessibilityServiceEnabled(context)),
        PermissionStatus(PermissionKind.NOTIFICATION_LISTENER, isNotificationListenerEnabled(context)),
        PermissionStatus(PermissionKind.WRITE_SETTINGS, canWriteSettings(context))
    )

    fun isDefaultHomeApp(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(RoleManager::class.java)
            roleManager?.isRoleHeld(RoleManager.ROLE_HOME) == true || checkResolveHome(context)
        } else {
            checkResolveHome(context)
        }
    }

    private fun checkResolveHome(context: Context): Boolean {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val resolveInfo = context.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
        return resolveInfo?.activityInfo?.packageName == context.packageName
    }

    fun canDrawOverlays(context: Context): Boolean {
        return Settings.canDrawOverlays(context)
    }

    fun isAccessibilityServiceEnabled(context: Context): Boolean {
        val expectedComponent = ComponentName(context, LauncherAccessibilityService::class.java)
        val enabledServices = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false

        val splitter = TextUtils.SimpleStringSplitter(':')
        splitter.setString(enabledServices)
        while (splitter.hasNext()) {
            val componentName = ComponentName.unflattenFromString(splitter.next())
            if (componentName == expectedComponent) {
                return true
            }
        }
        return false
    }

    fun isNotificationListenerEnabled(context: Context): Boolean {
        val expectedComponent = ComponentName(context, LauncherNotificationListenerService::class.java)
        val flat = Settings.Secure.getString(
            context.contentResolver,
            "enabled_notification_listeners"
        ) ?: return false
        return flat.split(':').any { entry ->
            ComponentName.unflattenFromString(entry) == expectedComponent
        }
    }

    fun canWriteSettings(context: Context): Boolean {
        return Settings.System.canWrite(context)
    }

    fun buildRequestIntent(context: Context, kind: PermissionKind): Intent {
        return when (kind) {
            PermissionKind.HOME_ROLE -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val roleManager = context.getSystemService(RoleManager::class.java)
                    if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_HOME) && !roleManager.isRoleHeld(RoleManager.ROLE_HOME)) {
                        roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME)
                    } else {
                        Intent(Settings.ACTION_HOME_SETTINGS)
                    }
                } else {
                    Intent(Settings.ACTION_HOME_SETTINGS)
                }
            }
            PermissionKind.OVERLAY -> Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:${context.packageName}")
            )
            PermissionKind.ACCESSIBILITY -> Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
            PermissionKind.NOTIFICATION_LISTENER -> Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
            PermissionKind.WRITE_SETTINGS -> Intent(
                Settings.ACTION_MANAGE_WRITE_SETTINGS,
                Uri.parse("package:${context.packageName}")
            )
        }
    }

    fun openHomeChooser(context: Context) {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Intent(Settings.ACTION_HOME_SETTINGS)
        } else {
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
    }

    fun openAppInfo(context: Context, packageName: String) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.parse("package:$packageName")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun requestUninstall(context: Context, packageName: String) {
        val intent = Intent(Intent.ACTION_DELETE).apply {
            data = Uri.parse("package:$packageName")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun openSystemShortcut(context: Context, action: String) {
        val intent = Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
    }
}
