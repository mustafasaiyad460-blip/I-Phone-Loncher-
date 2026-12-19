package com.example.overlay

import android.app.Notification
import android.content.pm.PackageManager
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.example.launcher.LiveNotificationItem

class LauncherNotificationListenerService : NotificationListenerService() {

    override fun onListenerConnected() {
        super.onListenerConnected()
        OverlayBridge.onDismissNotification = { key ->
            runCatching { cancelNotification(key) }
        }
        OverlayBridge.onClearAllNotifications = {
            runCatching { cancelAllNotifications() }
        }
        OverlayBridge.onOpenNotification = { key ->
            runCatching {
                val target = activeNotifications?.firstOrNull { it.key == key }
                target?.notification?.contentIntent?.send()
            }
        }
        syncCurrentNotifications()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        syncCurrentNotifications()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        syncCurrentNotifications()
    }

    override fun onListenerDisconnected() {
        OverlayBridge.onDismissNotification = null
        OverlayBridge.onClearAllNotifications = null
        OverlayBridge.onOpenNotification = null
        super.onListenerDisconnected()
    }

    private fun syncCurrentNotifications() {
        val list = runCatching {
            activeNotifications
                ?.filter { !it.isOngoing && it.packageName != packageName }
                ?.mapNotNull { sbn ->
                    val extras = sbn.notification.extras
                    val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
                    val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim().orEmpty()
                    if (title.isEmpty() && text.isEmpty()) return@mapNotNull null
                    val appLabel = runCatching {
                        val ai = packageManager.getApplicationInfo(sbn.packageName, PackageManager.ApplicationInfoFlags.of(0))
                        packageManager.getApplicationLabel(ai).toString()
                    }.getOrElse {
                        runCatching {
                            @Suppress("DEPRECATION")
                            val ai = packageManager.getApplicationInfo(sbn.packageName, 0)
                            packageManager.getApplicationLabel(ai).toString()
                        }.getOrDefault(sbn.packageName.substringAfterLast('.'))
                    }
                    LiveNotificationItem(
                        key = sbn.key,
                        packageName = sbn.packageName,
                        appName = appLabel,
                        title = title.ifEmpty { appLabel },
                        text = text,
                        timestamp = sbn.postTime
                    )
                }
                ?.sortedByDescending { it.timestamp }
                ?.take(25)
                .orEmpty()
        }.getOrDefault(emptyList())

        OverlayBridge.publishNotifications(list)
    }
}
