package com.example.overlay

import android.accessibilityservice.AccessibilityService
import android.os.Build
import android.view.accessibility.AccessibilityEvent

class LauncherAccessibilityService : AccessibilityService() {

    companion object {
        @Volatile
        private var instance: LauncherAccessibilityService? = null

        fun performHome(): Boolean = instance?.performGlobalAction(GLOBAL_ACTION_HOME) == true

        fun performBack(): Boolean = instance?.performGlobalAction(GLOBAL_ACTION_BACK) == true

        fun performRecents(): Boolean = instance?.performGlobalAction(GLOBAL_ACTION_RECENTS) == true

        fun performLockScreen(): Boolean {
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                instance?.performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN) == true
            } else {
                false
            }
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        OverlayBridge.setAccessibilityConnected(true)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Intentionally lightweight: no heavy content scraping or battery-draining polling.
    }

    override fun onInterrupt() {
        // No-op
    }

    override fun onDestroy() {
        instance = null
        OverlayBridge.setAccessibilityConnected(false)
        super.onDestroy()
    }
}
