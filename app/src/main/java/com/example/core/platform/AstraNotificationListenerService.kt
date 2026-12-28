package com.example.core.platform

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.example.AstraApplication
import com.example.data.repository.ActiveNotificationItem
import java.lang.ref.WeakReference

/**
 * Opt-in NotificationListenerService.
 * Android only binds this service after the user explicitly enables AstraUI inside
 * System Settings → Notification Access.
 */
class AstraNotificationListenerService : NotificationListenerService() {

    private val repository by lazy {
        (application as AstraApplication).container.notificationRepository
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        instanceRef = WeakReference(this)
        syncActiveNotifications()
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        instanceRef = null
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        val item = sbn?.let { mapToItem(it) } ?: return
        repository.onNotificationPosted(item)
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        val key = sbn?.key ?: return
        repository.onNotificationRemoved(key)
    }

    private fun syncActiveNotifications() {
        val current = try {
            activeNotifications.orEmpty().mapNotNull { mapToItem(it) }
        } catch (_: SecurityException) {
            emptyList()
        }
        repository.onActiveListReplaced(current)
    }

    private fun mapToItem(sbn: StatusBarNotification): ActiveNotificationItem? {
        val notification = sbn.notification ?: return null
        val extras = notification.extras ?: return null

        val isGroupSummary = (notification.flags and Notification.FLAG_GROUP_SUMMARY) != 0
        if (isGroupSummary) return null

        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
        val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()?.trim()
        val normalText = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim()
        val text = (bigText?.takeIf { it.isNotEmpty() } ?: normalText).orEmpty()

        if (title.isEmpty() && text.isEmpty()) return null

        return ActiveNotificationItem(
            key = sbn.key,
            packageName = sbn.packageName,
            appLabel = repository.resolveAppLabel(sbn.packageName),
            title = title.ifEmpty { repository.resolveAppLabel(sbn.packageName) },
            text = text,
            postedAt = sbn.postTime,
            isClearable = sbn.isClearable,
            isOngoing = sbn.isOngoing,
            contentIntent = notification.contentIntent,
        )
    }

    companion object {
        @Volatile
        private var instanceRef: WeakReference<AstraNotificationListenerService>? = null

        fun requestSync() {
            instanceRef?.get()?.syncActiveNotifications()
        }

        fun dismissByKey(key: String): Boolean {
            val service = instanceRef?.get() ?: return false
            return try {
                service.cancelNotification(key)
                true
            } catch (_: SecurityException) {
                false
            }
        }

        fun dismissAll(): Boolean {
            val service = instanceRef?.get() ?: return false
            return try {
                service.cancelAllNotifications()
                true
            } catch (_: SecurityException) {
                false
            }
        }
    }
}
