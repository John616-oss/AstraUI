package com.example.feature.launcher

import android.content.Intent
import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.core.database.LauncherItemEntity
import com.example.core.datastore.AstraPreferences
import com.example.core.datastore.IconShapeStyle
import com.example.core.datastore.LauncherGridPreset
import com.example.core.datastore.PreferencesRepository
import com.example.core.platform.AppShortcutItem
import com.example.core.platform.DeviceDiagnostics
import com.example.core.platform.InstalledApp
import com.example.core.platform.InstalledAppsRepository
import com.example.core.platform.SystemInfoProvider
import com.example.data.repository.LauncherLayoutRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class LauncherDisplayItem(
    val app: InstalledApp,
    val displayLabel: String,
    val isPinned: Boolean,
    val isDock: Boolean,
    val isHidden: Boolean,
    val pageIndex: Int,
    val position: Int,
)

enum class DrawerFilter(val label: String) {
    ALL("All Apps"),
    PINNED("Pinned"),
    HIDDEN("Hidden"),
}

data class LauncherUiState(
    val preferences: AstraPreferences = AstraPreferences(),
    val diagnostics: DeviceDiagnostics? = null,
    val timeText: String = "09:41",
    val dateText: String = "Monday, Dec 28",
    val dayProgress: Float = 0.5f,
    val isLoadingApps: Boolean = true,
    val installedApps: List<InstalledApp> = emptyList(),
    val homePages: List<List<LauncherDisplayItem>> = listOf(emptyList()),
    val dockItems: List<LauncherDisplayItem> = emptyList(),
    val drawerItems: List<LauncherDisplayItem> = emptyList(),
    val hiddenCount: Int = 0,
    val searchQuery: String = "",
    val drawerFilter: DrawerFilter = DrawerFilter.ALL,
    val selectedItem: LauncherDisplayItem? = null,
    val selectedItemShortcuts: List<AppShortcutItem> = emptyList(),
)

private data class LauncherTransientState(
    val searchQuery: String,
    val drawerFilter: DrawerFilter,
    val selectedItem: LauncherDisplayItem?,
    val shortcuts: List<AppShortcutItem>,
    val timeInfo: Triple<String, String, Float>,
)

class LauncherViewModel(
    private val preferencesRepository: PreferencesRepository,
    private val appsRepository: InstalledAppsRepository,
    private val layoutRepository: LauncherLayoutRepository,
    private val systemInfoProvider: SystemInfoProvider,
) : ViewModel() {

    private val searchQueryFlow = MutableStateFlow("")
    private val drawerFilterFlow = MutableStateFlow(DrawerFilter.ALL)
    private val selectedKeyFlow = MutableStateFlow<String?>(null)
    private val shortcutsFlow = MutableStateFlow<List<AppShortcutItem>>(emptyList())
    private val diagnosticsFlow = MutableStateFlow(systemInfoProvider.readDiagnostics())
    private val timeFlow = MutableStateFlow(currentTimeSnapshot())

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val events: SharedFlow<String> = _events.asSharedFlow()

    private val transientFlow = combine(
        searchQueryFlow,
        drawerFilterFlow,
        selectedKeyFlow,
        shortcutsFlow,
        timeFlow,
    ) { query, filter, selectedKey, shortcuts, time ->
        Triple(query, filter, selectedKey) to (shortcuts to time)
    }

    val uiState: StateFlow<LauncherUiState> = combine(
        preferencesRepository.preferencesFlow,
        appsRepository.installedApps,
        appsRepository.isLoading,
        combine(layoutRepository.pinnedItemsFlow, layoutRepository.hiddenAppsFlow) { p, h -> p to h },
        transientFlow,
    ) { prefs, installed, isLoading, dbPair, transient ->
        val (pinnedEntities, hiddenEntities) = dbPair
        val (qft, shortcutTime) = transient
        val (query, filter, selectedKey) = qft
        val (shortcuts, timeInfo) = shortcutTime

        val appMap = installed.associateBy { it.componentKey }
        val hiddenSet = hiddenEntities.map { it.packageName }.toSet()
        val pinnedMap = pinnedEntities.associateBy { it.componentKey }

        fun toDisplay(app: InstalledApp, entity: LauncherItemEntity?): LauncherDisplayItem {
            val label = entity?.customLabel?.takeIf { it.isNotBlank() } ?: app.label
            return LauncherDisplayItem(
                app = app,
                displayLabel = label,
                isPinned = entity != null,
                isDock = entity?.isDock == true,
                isHidden = app.packageName in hiddenSet,
                pageIndex = entity?.pageIndex ?: 0,
                position = entity?.position ?: 0,
            )
        }

        val dock = pinnedEntities
            .filter { it.isDock }
            .sortedBy { it.position }
            .mapNotNull { entity -> appMap[entity.componentKey]?.let { toDisplay(it, entity) } }
            .take(4)

        val homeOnly = pinnedEntities
            .filter { !it.isDock }
            .mapNotNull { entity -> appMap[entity.componentKey]?.let { toDisplay(it, entity) } }

        val maxPage = (homeOnly.maxOfOrNull { it.pageIndex } ?: 0).coerceAtLeast(0)
        val pages = (0..maxPage).map { pageIdx ->
            homeOnly
                .filter { it.pageIndex == pageIdx }
                .sortedBy { it.position }
        }

        val trimmedQuery = query.trim().lowercase(Locale.getDefault())
        val drawer = installed
            .map { app -> toDisplay(app, pinnedMap[app.componentKey]) }
            .filter { item ->
                when (filter) {
                    DrawerFilter.ALL -> !item.isHidden
                    DrawerFilter.PINNED -> item.isPinned
                    DrawerFilter.HIDDEN -> item.isHidden
                }
            }
            .filter { item ->
                trimmedQuery.isEmpty() ||
                    item.displayLabel.lowercase(Locale.getDefault()).contains(trimmedQuery) ||
                    item.app.label.lowercase(Locale.getDefault()).contains(trimmedQuery) ||
                    item.app.packageName.lowercase(Locale.getDefault()).contains(trimmedQuery)
            }

        val selectedDisplay = selectedKey?.let { key ->
            appMap[key]?.let { toDisplay(it, pinnedMap[key]) }
        }

        LauncherUiState(
            preferences = prefs,
            diagnostics = diagnosticsFlow.value,
            timeText = timeInfo.first,
            dateText = timeInfo.second,
            dayProgress = timeInfo.third,
            isLoadingApps = isLoading,
            installedApps = installed,
            homePages = pages,
            dockItems = dock,
            drawerItems = drawer,
            hiddenCount = hiddenSet.size,
            searchQuery = query,
            drawerFilter = filter,
            selectedItem = selectedDisplay,
            selectedItemShortcuts = shortcuts,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LauncherUiState(diagnostics = diagnosticsFlow.value),
    )

    init {
        appsRepository.registerPackageObserver()
        reloadInstalledAppsAndSeed()

        viewModelScope.launch {
            appsRepository.packageChangeVersion.collect { version ->
                if (version > 0) {
                    appsRepository.refreshApps()
                    diagnosticsFlow.value = systemInfoProvider.readDiagnostics()
                }
            }
        }

        viewModelScope.launch {
            while (true) {
                timeFlow.value = currentTimeSnapshot()
                diagnosticsFlow.value = systemInfoProvider.readDiagnostics()
                delay(20_000)
            }
        }
    }

    fun reloadInstalledAppsAndSeed() {
        viewModelScope.launch {
            val apps = appsRepository.refreshApps()
            val dockCandidates = appsRepository.findDefaultDockCandidates(apps)
            layoutRepository.seedInitialLayoutIfEmpty(apps, dockCandidates, perPageCapacity = 12)
            diagnosticsFlow.value = systemInfoProvider.readDiagnostics()
        }
    }

    fun refreshDiagnostics() {
        diagnosticsFlow.value = systemInfoProvider.readDiagnostics()
        timeFlow.value = currentTimeSnapshot()
    }

    suspend fun loadIcon(app: InstalledApp): Bitmap? = appsRepository.loadAppIcon(app)

    fun launchApp(app: InstalledApp) {
        if (!appsRepository.launchApp(app.packageName, app.activityName)) {
            _events.tryEmit("Unable to launch ${app.label}.")
        }
    }

    fun setSearchQuery(query: String) {
        searchQueryFlow.value = query
    }

    fun setDrawerFilter(filter: DrawerFilter) {
        drawerFilterFlow.value = filter
    }

    fun openItemActions(item: LauncherDisplayItem) {
        selectedKeyFlow.value = item.app.componentKey
        shortcutsFlow.value = appsRepository.loadShortcuts(item.app.packageName)
    }

    fun dismissItemActions() {
        selectedKeyFlow.value = null
        shortcutsFlow.value = emptyList()
    }

    fun togglePin(item: LauncherDisplayItem, currentPage: Int) {
        viewModelScope.launch {
            if (item.isPinned) {
                layoutRepository.unpin(item.app.componentKey)
                _events.emit("${item.displayLabel} removed from Home.")
            } else {
                layoutRepository.pinToHome(item.app, currentPage)
                _events.emit("${item.displayLabel} pinned to page ${currentPage + 1}.")
            }
            dismissItemActions()
        }
    }

    fun toggleDock(item: LauncherDisplayItem, currentPage: Int) {
        viewModelScope.launch {
            val dockCount = uiState.value.dockItems.size
            layoutRepository.toggleDock(item.app, dockCount, currentPage)
            _events.emit(
                if (item.isDock) "${item.displayLabel} moved off the Dock."
                else "${item.displayLabel} added to the Dock."
            )
            dismissItemActions()
        }
    }

    fun moveItem(item: LauncherDisplayItem, delta: Int) {
        viewModelScope.launch {
            layoutRepository.moveItemHorizontal(item.app.componentKey, delta)
        }
    }

    fun moveItemToPage(item: LauncherDisplayItem, targetPage: Int) {
        viewModelScope.launch {
            layoutRepository.moveItemToPage(item.app.componentKey, targetPage)
            _events.emit("Moved ${item.displayLabel} to page ${targetPage + 1}.")
            dismissItemActions()
        }
    }

    fun renameItem(item: LauncherDisplayItem, newLabel: String) {
        viewModelScope.launch {
            if (!item.isPinned) {
                layoutRepository.pinToHome(item.app, item.pageIndex)
            }
            layoutRepository.setCustomLabel(item.app.componentKey, newLabel)
            _events.emit("Label updated.")
            dismissItemActions()
        }
    }

    fun toggleHideApp(item: LauncherDisplayItem) {
        viewModelScope.launch {
            if (item.isHidden) {
                layoutRepository.unhideApp(item.app.packageName)
                _events.emit("${item.displayLabel} restored to App Library.")
            } else {
                layoutRepository.hideApp(item.app.packageName)
                _events.emit("${item.displayLabel} hidden from App Library.")
            }
            dismissItemActions()
        }
    }

    fun unhideAllApps() {
        viewModelScope.launch {
            layoutRepository.unhideAllApps()
            _events.emit("All hidden apps restored to App Library.")
        }
    }

    fun openAppInfo(item: LauncherDisplayItem) {
        if (!appsRepository.openAppInfo(item.app.packageName)) {
            _events.tryEmit("Unable to open App Info.")
        }
        dismissItemActions()
    }

    fun requestUninstall(item: LauncherDisplayItem) {
        if (!appsRepository.requestUninstall(item.app.packageName)) {
            _events.tryEmit("Unable to start uninstall prompt.")
        }
        dismissItemActions()
    }

    fun launchShortcut(packageName: String, shortcutId: String) {
        if (!appsRepository.startShortcut(packageName, shortcutId)) {
            _events.tryEmit("Shortcuts require AstraUI to be set as the default Home app.")
        }
        dismissItemActions()
    }

    fun resetLayout() {
        viewModelScope.launch {
            val apps = appsRepository.installedApps.value.ifEmpty { appsRepository.refreshApps() }
            val dock = appsRepository.findDefaultDockCandidates(apps)
            layoutRepository.resetLayout(apps, dock, perPageCapacity = 12)
            _events.emit("Home screen layout reset.")
        }
    }

    fun setIconShapeStyle(style: IconShapeStyle) {
        viewModelScope.launch { preferencesRepository.setIconShapeStyle(style) }
    }

    fun setLauncherGrid(preset: LauncherGridPreset) {
        viewModelScope.launch { preferencesRepository.setLauncherGrid(preset) }
    }

    fun setShowDockLabels(show: Boolean) {
        viewModelScope.launch { preferencesRepository.setShowDockLabels(show) }
    }

    fun setShowHomeLabels(show: Boolean) {
        viewModelScope.launch { preferencesRepository.setShowHomeLabels(show) }
    }

    fun createDefaultHomeIntent(): Intent? = systemInfoProvider.createDefaultHomeRoleIntent()

    fun emitMessage(msg: String) {
        _events.tryEmit(msg)
    }

    private fun currentTimeSnapshot(): Triple<String, String, Float> {
        val now = Date()
        val timeFmt = SimpleDateFormat("HH:mm", Locale.getDefault())
        val dateFmt = SimpleDateFormat("EEEE, MMM d", Locale.getDefault())
        val cal = java.util.Calendar.getInstance()
        val minutesPassed = cal.get(java.util.Calendar.HOUR_OF_DAY) * 60 + cal.get(java.util.Calendar.MINUTE)
        return Triple(timeFmt.format(now), dateFmt.format(now), (minutesPassed / 1440f).coerceIn(0f, 1f))
    }

    companion object {
        fun provideFactory(
            preferencesRepository: PreferencesRepository,
            appsRepository: InstalledAppsRepository,
            layoutRepository: LauncherLayoutRepository,
            systemInfoProvider: SystemInfoProvider,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return LauncherViewModel(
                    preferencesRepository = preferencesRepository,
                    appsRepository = appsRepository,
                    layoutRepository = layoutRepository,
                    systemInfoProvider = systemInfoProvider,
                ) as T
            }
        }
    }
}
