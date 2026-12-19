package com.example.overlay

import com.example.launcher.LiveNotificationItem
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow

sealed interface OverlayCommand {
    data object OpenControlCenter : OverlayCommand
    data object OpenNotificationCenter : OverlayCommand
    data object LockScreen : OverlayCommand
    data object GoHome : OverlayCommand
    data object DisableIphoneMode : OverlayCommand
}

object OverlayBridge {
    private val _overlayRunning = MutableStateFlow(false)
    val overlayRunning: StateFlow<Boolean> = _overlayRunning.asStateFlow()

    private val _accessibilityConnected = MutableStateFlow(false)
    val accessibilityConnected: StateFlow<Boolean> = _accessibilityConnected.asStateFlow()

    private val _notifications = MutableStateFlow<List<LiveNotificationItem>>(emptyList())
    val notifications: StateFlow<List<LiveNotificationItem>> = _notifications.asStateFlow()

    private val _commands = MutableSharedFlow<OverlayCommand>(extraBufferCapacity = 8)
    val commands: SharedFlow<OverlayCommand> = _commands.asSharedFlow()

    var onDismissNotification: ((String) -> Unit)? = null
    var onClearAllNotifications: (() -> Unit)? = null
    var onOpenNotification: ((String) -> Unit)? = null

    fun setOverlayRunning(running: Boolean) {
        _overlayRunning.value = running
    }

    fun setAccessibilityConnected(connected: Boolean) {
        _accessibilityConnected.value = connected
    }

    fun publishNotifications(items: List<LiveNotificationItem>) {
        _notifications.value = items
    }

    fun emitCommand(cmd: OverlayCommand) {
        _commands.tryEmit(cmd)
    }
}
