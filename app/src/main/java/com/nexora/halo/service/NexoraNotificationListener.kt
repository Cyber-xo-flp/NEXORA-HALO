package com.nexora.halo.service

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.nexora.halo.data.SettingsRepository

class NexoraNotificationListener : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        sbn ?: return
        val extras = sbn.notification.extras
        val title = extras.getCharSequence("android.title")?.toString().orEmpty()
        val body = extras.getCharSequence("android.text")?.toString().orEmpty()
        if (title.isNotBlank() || body.isNotBlank()) {
            SettingsRepository(this).latestNotification = listOf(title, body).filter { it.isNotBlank() }.joinToString(" · ")
        }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) = Unit
}
