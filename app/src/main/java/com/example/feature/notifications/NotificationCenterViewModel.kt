package com.example.feature.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.core.database.NotificationHistoryEntity
import com.example.core.datastore.AstraPreferences
import com.example.core.datastore.PreferencesRepository
import com.example.data.repository.ActiveNotificationItem
import com.example.data.repository.NotificationRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class NotificationTab(val label: String) {
    ACTIVE("Active"),
    HISTORY("History"),
    PRIVACY("Privacy"),
}

data class NotificationCenterUiState(
    val preferences: AstraPreferences = AstraPreferences(),
    val isAccessGranted: Boolean = false,
    val selectedTab: NotificationTab = NotificationTab.ACTIVE,
    val activeNotifications: List<ActiveNotificationItem> = emptyList(),
    val history: List<NotificationHistoryEntity> = emptyList(),
    val historySearch: String = "",
)

class NotificationCenterViewModel(
    private val preferencesRepository: PreferencesRepository,
    private val notificationRepository: NotificationRepository,
) : ViewModel() {

    private val selectedTabFlow = MutableStateFlow(NotificationTab.ACTIVE)
    private val historySearchFlow = MutableStateFlow("")

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val events: SharedFlow<String> = _events.asSharedFlow()

    val uiState: StateFlow<NotificationCenterUiState> = combine(
        preferencesRepository.preferencesFlow,
        notificationRepository.isAccessGranted,
        notificationRepository.activeNotifications,
        notificationRepository.historyFlow,
        combine(selectedTabFlow, historySearchFlow) { t, s -> t to s },
    ) { prefs, granted, active, history, tabSearch ->
        notificationRepository.setSaveHistoryEnabled(prefs.notifSaveHistory)
        val (tab, search) = tabSearch
        val query = search.trim().lowercase()
        val filteredHistory = if (query.isEmpty()) {
            history
        } else {
            history.filter {
                it.appLabel.lowercase().contains(query) ||
                    it.title.lowercase().contains(query) ||
                    it.text.lowercase().contains(query)
            }
        }

        NotificationCenterUiState(
            preferences = prefs,
            isAccessGranted = granted,
            selectedTab = tab,
            activeNotifications = active,
            history = filteredHistory,
            historySearch = search,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = NotificationCenterUiState(
            isAccessGranted = notificationRepository.isAccessGranted.value,
        ),
    )

    fun refreshAccess() {
        notificationRepository.refreshAccessStatus()
    }

    fun selectTab(tab: NotificationTab) {
        selectedTabFlow.value = tab
    }

    fun setHistorySearch(query: String) {
        historySearchFlow.value = query
    }

    fun openAccessSettings() {
        if (!notificationRepository.openNotificationAccessSettings()) {
            _events.tryEmit("Unable to open Android Notification Access settings.")
        }
    }

    fun dismissNotification(key: String) {
        if (!notificationRepository.dismissNotification(key)) {
            _events.tryEmit("Enable Notification Access to dismiss system notifications.")
        }
    }

    fun dismissGroup(packageName: String) {
        if (!notificationRepository.dismissGroup(packageName)) {
            _events.tryEmit("No clearable notifications in this group.")
        }
    }

    fun dismissAll() {
        if (!notificationRepository.dismissAllClearable()) {
            _events.tryEmit("Enable Notification Access to clear notifications.")
        } else {
            _events.tryEmit("Clearable notifications dismissed.")
        }
    }

    fun openNotification(item: ActiveNotificationItem) {
        if (!notificationRepository.openNotification(item)) {
            _events.tryEmit("This notification has no active action.")
        }
    }

    fun deleteHistoryItem(id: Long) {
        notificationRepository.deleteHistoryEntry(id)
    }

    fun clearHistory() {
        notificationRepository.clearHistory()
        _events.tryEmit("Local notification history cleared.")
    }

    fun setSaveHistory(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setNotifSaveHistory(enabled) }
    }

    fun setHidePreviews(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setNotifHidePreviews(enabled) }
    }

    fun setGroupByApp(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setNotifGroupByApp(enabled) }
    }

    companion object {
        fun provideFactory(
            preferencesRepository: PreferencesRepository,
            notificationRepository: NotificationRepository,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return NotificationCenterViewModel(
                    preferencesRepository = preferencesRepository,
                    notificationRepository = notificationRepository,
                ) as T
            }
        }
    }
}
