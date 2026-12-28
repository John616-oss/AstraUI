package com.example.data.repository

import android.app.Notification
import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import com.example.core.database.NotificationHistoryDao
import com.example.core.database.NotificationHistoryEntity
import com.example.core.platform.AstraNotificationListenerService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ActiveNotificationItem(
    val key: String,
    val packageName: String,
    val appLabel: String,
    val title: String,
    val text: String,
    val postedAt: Long,
    val isClearable: Boolean,
    val isOngoing: Boolean,
    val contentIntent: PendingIntent? = null,
)

class NotificationRepository(
    private val context: Context,
    private val historyDao: NotificationHistoryDao,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _activeNotifications = MutableStateFlow<List<ActiveNotificationItem>>(emptyList())
    val activeNotifications: StateFlow<List<ActiveNotificationItem>> = _activeNotifications.asStateFlow()

    private val _isAccessGranted = MutableStateFlow(checkListenerEnabled())
    val isAccessGranted: StateFlow<Boolean> = _isAccessGranted.asStateFlow()

    val historyFlow: Flow<List<NotificationHistoryEntity>> = historyDao.observeHistory()

    @Volatile
    private var saveHistoryEnabled: Boolean = true

    fun setSaveHistoryEnabled(enabled: Boolean) {
        saveHistoryEnabled = enabled
    }

    fun checkListenerEnabled(): Boolean {
        val enabledListeners = Settings.Secure.getString(
            context.contentResolver,
            "enabled_notification_listeners",
        ) ?: return false
        val expectedComponent = ComponentName(context, AstraNotificationListenerService::class.java)
            .flattenToString()
        return enabledListeners.contains(expectedComponent, ignoreCase = true)
    }

    fun refreshAccessStatus() {
        val granted = checkListenerEnabled()
        _isAccessGranted.value = granted
        if (!granted) {
            _activeNotifications.value = emptyList()
        } else {
            AstraNotificationListenerService.requestSync()
        }
    }

    fun openNotificationAccessSettings(): Boolean {
        return try {
            val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            try {
                context.startActivity(
                    Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
                true
            } catch (_: Exception) {
                false
            }
        }
    }

    fun resolveAppLabel(packageName: String): String {
        return try {
            val pm = context.packageManager
            val info = pm.getApplicationInfo(packageName, 0)
            pm.getApplicationLabel(info).toString().ifBlank { packageName }
        } catch (_: Exception) {
            packageName.substringAfterLast('.').replaceFirstChar { it.uppercase() }
        }
    }

    internal fun onActiveListReplaced(items: List<ActiveNotificationItem>) {
        _isAccessGranted.value = checkListenerEnabled()
        _activeNotifications.value = items
            .sortedByDescending { it.postedAt }
    }

    internal fun onNotificationPosted(item: ActiveNotificationItem) {
        _isAccessGranted.value = checkListenerEnabled()
        val updated = _activeNotifications.value
            .filterNot { it.key == item.key }
            .toMutableList()
            .apply { add(0, item) }
            .sortedByDescending { it.postedAt }
        _activeNotifications.value = updated

        if (saveHistoryEnabled && (item.title.isNotBlank() || item.text.isNotBlank())) {
            scope.launch {
                historyDao.insert(
                    NotificationHistoryEntity(
                        notificationKey = item.key,
                        packageName = item.packageName,
                        appLabel = item.appLabel,
                        title = item.title,
                        text = item.text,
                        postedAt = item.postedAt,
                        isOngoing = item.isOngoing,
                    )
                )
                historyDao.pruneOldEntries()
            }
        }
    }

    internal fun onNotificationRemoved(key: String) {
        _activeNotifications.value = _activeNotifications.value.filterNot { it.key == key }
    }

    fun dismissNotification(key: String): Boolean {
        return AstraNotificationListenerService.dismissByKey(key)
    }

    fun dismissGroup(packageName: String): Boolean {
        val clearableKeys = _activeNotifications.value
            .filter { it.packageName == packageName && it.isClearable }
            .map { it.key }
        if (clearableKeys.isEmpty()) return false
        clearableKeys.forEach { AstraNotificationListenerService.dismissByKey(it) }
        return true
    }

    fun dismissAllClearable(): Boolean {
        return AstraNotificationListenerService.dismissAll()
    }

    fun openNotification(item: ActiveNotificationItem): Boolean {
        val pending = item.contentIntent ?: return false
        return try {
            pending.send()
            true
        } catch (_: PendingIntent.CanceledException) {
            false
        }
    }

    fun deleteHistoryEntry(id: Long) {
        scope.launch { historyDao.deleteById(id) }
    }

    fun clearHistory() {
        scope.launch { historyDao.clearAll() }
    }
}
