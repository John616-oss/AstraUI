package com.example.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.astraDataStore: DataStore<Preferences> by preferencesDataStore(name = "astra_ui_preferences")

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark"),
}

enum class WallpaperPreset(val label: String) {
    AUTO("Adaptive"),
    AURORA_LIGHT("Pearl"),
    OBSIDIAN_DARK("Obsidian"),
}

enum class IconShapeStyle(val label: String) {
    SQUIRCLE("Squircle"),
    ROUNDED("Rounded"),
    CIRCLE("Circle"),
}

enum class LauncherGridPreset(val label: String, val columns: Int, val rows: Int) {
    GRID_4X5("4 × 5", 4, 5),
    GRID_4X6("4 × 6", 4, 6),
    GRID_5X6("5 × 6", 5, 6),
}

enum class LockClockStyle(val label: String) {
    CLASSIC("Bold"),
    LIGHT("Airy"),
    STACKED("Stacked"),
    EDITORIAL("Wide"),
}

enum class LockClockTint(val label: String) {
    AUTO("Auto"),
    AZURE("Azure"),
    VIOLET("Violet"),
    EMERALD("Teal"),
}

enum class LockWidgetSlot(val label: String) {
    BATTERY("Battery"),
    ALARM("Alarm"),
    PROGRESS("Day %"),
    NONE("None"),
}

enum class NavBarStyle(val label: String) {
    FLOATING_GLASS("Floating"),
    COMPACT_PILL("Compact"),
    CLASSIC_BAR("Edge"),
}

enum class NavTransitionStyle(val label: String) {
    FLUID_SLIDE("Slide"),
    FADE_SCALE("Scale"),
    INSTANT("Instant"),
}

data class AstraPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val useDynamicColor: Boolean = false,
    val wallpaperPreset: WallpaperPreset = WallpaperPreset.AUTO,
    val glassOpacity: Float = 0.80f,
    val reduceMotion: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val iconShapeStyle: IconShapeStyle = IconShapeStyle.SQUIRCLE,
    val launcherGrid: LauncherGridPreset = LauncherGridPreset.GRID_4X6,
    val showDockLabels: Boolean = false,
    val showHomeLabels: Boolean = true,
    val lockClockStyle: LockClockStyle = LockClockStyle.CLASSIC,
    val lockClockTint: LockClockTint = LockClockTint.AUTO,
    val lockWidgetSlot: LockWidgetSlot = LockWidgetSlot.BATTERY,
    val lockWallpaperPreset: WallpaperPreset = WallpaperPreset.OBSIDIAN_DARK,
    val lockShowDate: Boolean = true,
    val lockShowNotificationSlot: Boolean = true,
    val lock24HourFormat: Boolean = true,
    val notifSaveHistory: Boolean = true,
    val notifHidePreviews: Boolean = false,
    val notifGroupByApp: Boolean = true,
    val navBarStyle: NavBarStyle = NavBarStyle.FLOATING_GLASS,
    val navTransitionStyle: NavTransitionStyle = NavTransitionStyle.FLUID_SLIDE,
    val showInAppStatusBar: Boolean = true,
    val showGestureIndicator: Boolean = true,
    val ccShowMediaModule: Boolean = true,
    val ccShowQuickActions: Boolean = true,
    val ccShowSystemRow: Boolean = true,
)

interface PreferencesRepository {
    val preferencesFlow: Flow<AstraPreferences>
    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setDynamicColor(enabled: Boolean)
    suspend fun setWallpaperPreset(preset: WallpaperPreset)
    suspend fun setGlassOpacity(opacity: Float)
    suspend fun setReduceMotion(enabled: Boolean)
    suspend fun setHapticsEnabled(enabled: Boolean)
    suspend fun setIconShapeStyle(style: IconShapeStyle)
    suspend fun setLauncherGrid(preset: LauncherGridPreset)
    suspend fun setShowDockLabels(show: Boolean)
    suspend fun setShowHomeLabels(show: Boolean)
    suspend fun setLockClockStyle(style: LockClockStyle)
    suspend fun setLockClockTint(tint: LockClockTint)
    suspend fun setLockWidgetSlot(slot: LockWidgetSlot)
    suspend fun setLockWallpaperPreset(preset: WallpaperPreset)
    suspend fun setLockShowDate(show: Boolean)
    suspend fun setLockShowNotificationSlot(show: Boolean)
    suspend fun setLock24HourFormat(enabled: Boolean)
    suspend fun setNotifSaveHistory(enabled: Boolean)
    suspend fun setNotifHidePreviews(enabled: Boolean)
    suspend fun setNotifGroupByApp(enabled: Boolean)
    suspend fun setNavBarStyle(style: NavBarStyle)
    suspend fun setNavTransitionStyle(style: NavTransitionStyle)
    suspend fun setShowInAppStatusBar(show: Boolean)
    suspend fun setShowGestureIndicator(show: Boolean)
    suspend fun setCcShowMediaModule(show: Boolean)
    suspend fun setCcShowQuickActions(show: Boolean)
    suspend fun setCcShowSystemRow(show: Boolean)
    suspend fun resetDefaults()
}

class DataStorePreferencesRepository(
    private val context: Context,
) : PreferencesRepository {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val WALLPAPER_PRESET = stringPreferencesKey("wallpaper_preset")
        val GLASS_OPACITY = floatPreferencesKey("glass_opacity")
        val REDUCE_MOTION = booleanPreferencesKey("reduce_motion")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val ICON_SHAPE_STYLE = stringPreferencesKey("icon_shape_style")
        val LAUNCHER_GRID = stringPreferencesKey("launcher_grid")
        val SHOW_DOCK_LABELS = booleanPreferencesKey("show_dock_labels")
        val SHOW_HOME_LABELS = booleanPreferencesKey("show_home_labels")
        val LOCK_CLOCK_STYLE = stringPreferencesKey("lock_clock_style")
        val LOCK_CLOCK_TINT = stringPreferencesKey("lock_clock_tint")
        val LOCK_WIDGET_SLOT = stringPreferencesKey("lock_widget_slot")
        val LOCK_WALLPAPER_PRESET = stringPreferencesKey("lock_wallpaper_preset")
        val LOCK_SHOW_DATE = booleanPreferencesKey("lock_show_date")
        val LOCK_SHOW_NOTIF_SLOT = booleanPreferencesKey("lock_show_notif_slot")
        val LOCK_24_HOUR = booleanPreferencesKey("lock_24_hour")
        val NOTIF_SAVE_HISTORY = booleanPreferencesKey("notif_save_history")
        val NOTIF_HIDE_PREVIEWS = booleanPreferencesKey("notif_hide_previews")
        val NOTIF_GROUP_BY_APP = booleanPreferencesKey("notif_group_by_app")
        val NAV_BAR_STYLE = stringPreferencesKey("nav_bar_style")
        val NAV_TRANSITION_STYLE = stringPreferencesKey("nav_transition_style")
        val SHOW_STATUS_BAR = booleanPreferencesKey("show_in_app_status_bar")
        val SHOW_GESTURE_INDICATOR = booleanPreferencesKey("show_gesture_indicator")
        val CC_SHOW_MEDIA = booleanPreferencesKey("cc_show_media_module")
        val CC_SHOW_QUICK_ACTIONS = booleanPreferencesKey("cc_show_quick_actions")
        val CC_SHOW_SYSTEM_ROW = booleanPreferencesKey("cc_show_system_row")
    }

    override val preferencesFlow: Flow<AstraPreferences> =
        context.astraDataStore.data
            .catch { exception ->
                if (exception is IOException) {
                    emit(androidx.datastore.preferences.core.emptyPreferences())
                } else {
                    throw exception
                }
            }
            .map { prefs ->
                AstraPreferences(
                    themeMode = prefs[Keys.THEME_MODE]?.let { name ->
                        ThemeMode.entries.firstOrNull { it.name == name }
                    } ?: ThemeMode.SYSTEM,
                    useDynamicColor = prefs[Keys.DYNAMIC_COLOR] ?: false,
                    wallpaperPreset = prefs[Keys.WALLPAPER_PRESET]?.let { name ->
                        WallpaperPreset.entries.firstOrNull { it.name == name }
                    } ?: WallpaperPreset.AUTO,
                    glassOpacity = (prefs[Keys.GLASS_OPACITY] ?: 0.80f).coerceIn(0.50f, 0.96f),
                    reduceMotion = prefs[Keys.REDUCE_MOTION] ?: false,
                    hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
                    iconShapeStyle = prefs[Keys.ICON_SHAPE_STYLE]?.let { name ->
                        IconShapeStyle.entries.firstOrNull { it.name == name }
                    } ?: IconShapeStyle.SQUIRCLE,
                    launcherGrid = prefs[Keys.LAUNCHER_GRID]?.let { name ->
                        LauncherGridPreset.entries.firstOrNull { it.name == name }
                    } ?: LauncherGridPreset.GRID_4X6,
                    showDockLabels = prefs[Keys.SHOW_DOCK_LABELS] ?: false,
                    showHomeLabels = prefs[Keys.SHOW_HOME_LABELS] ?: true,
                    lockClockStyle = prefs[Keys.LOCK_CLOCK_STYLE]?.let { name ->
                        LockClockStyle.entries.firstOrNull { it.name == name }
                    } ?: LockClockStyle.CLASSIC,
                    lockClockTint = prefs[Keys.LOCK_CLOCK_TINT]?.let { name ->
                        LockClockTint.entries.firstOrNull { it.name == name }
                    } ?: LockClockTint.AUTO,
                    lockWidgetSlot = prefs[Keys.LOCK_WIDGET_SLOT]?.let { name ->
                        LockWidgetSlot.entries.firstOrNull { it.name == name }
                    } ?: LockWidgetSlot.BATTERY,
                    lockWallpaperPreset = prefs[Keys.LOCK_WALLPAPER_PRESET]?.let { name ->
                        WallpaperPreset.entries.firstOrNull { it.name == name }
                    } ?: WallpaperPreset.OBSIDIAN_DARK,
                    lockShowDate = prefs[Keys.LOCK_SHOW_DATE] ?: true,
                    lockShowNotificationSlot = prefs[Keys.LOCK_SHOW_NOTIF_SLOT] ?: true,
                    lock24HourFormat = prefs[Keys.LOCK_24_HOUR] ?: true,
                    notifSaveHistory = prefs[Keys.NOTIF_SAVE_HISTORY] ?: true,
                    notifHidePreviews = prefs[Keys.NOTIF_HIDE_PREVIEWS] ?: false,
                    notifGroupByApp = prefs[Keys.NOTIF_GROUP_BY_APP] ?: true,
                    navBarStyle = prefs[Keys.NAV_BAR_STYLE]?.let { name ->
                        NavBarStyle.entries.firstOrNull { it.name == name }
                    } ?: NavBarStyle.FLOATING_GLASS,
                    navTransitionStyle = prefs[Keys.NAV_TRANSITION_STYLE]?.let { name ->
                        NavTransitionStyle.entries.firstOrNull { it.name == name }
                    } ?: NavTransitionStyle.FLUID_SLIDE,
                    showInAppStatusBar = prefs[Keys.SHOW_STATUS_BAR] ?: true,
                    showGestureIndicator = prefs[Keys.SHOW_GESTURE_INDICATOR] ?: true,
                    ccShowMediaModule = prefs[Keys.CC_SHOW_MEDIA] ?: true,
                    ccShowQuickActions = prefs[Keys.CC_SHOW_QUICK_ACTIONS] ?: true,
                    ccShowSystemRow = prefs[Keys.CC_SHOW_SYSTEM_ROW] ?: true,
                )
            }

    override suspend fun setThemeMode(mode: ThemeMode) {
        context.astraDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    override suspend fun setDynamicColor(enabled: Boolean) {
        context.astraDataStore.edit { it[Keys.DYNAMIC_COLOR] = enabled }
    }

    override suspend fun setWallpaperPreset(preset: WallpaperPreset) {
        context.astraDataStore.edit { it[Keys.WALLPAPER_PRESET] = preset.name }
    }

    override suspend fun setGlassOpacity(opacity: Float) {
        context.astraDataStore.edit { it[Keys.GLASS_OPACITY] = opacity.coerceIn(0.50f, 0.96f) }
    }

    override suspend fun setReduceMotion(enabled: Boolean) {
        context.astraDataStore.edit { it[Keys.REDUCE_MOTION] = enabled }
    }

    override suspend fun setHapticsEnabled(enabled: Boolean) {
        context.astraDataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    override suspend fun setIconShapeStyle(style: IconShapeStyle) {
        context.astraDataStore.edit { it[Keys.ICON_SHAPE_STYLE] = style.name }
    }

    override suspend fun setLauncherGrid(preset: LauncherGridPreset) {
        context.astraDataStore.edit { it[Keys.LAUNCHER_GRID] = preset.name }
    }

    override suspend fun setShowDockLabels(show: Boolean) {
        context.astraDataStore.edit { it[Keys.SHOW_DOCK_LABELS] = show }
    }

    override suspend fun setShowHomeLabels(show: Boolean) {
        context.astraDataStore.edit { it[Keys.SHOW_HOME_LABELS] = show }
    }

    override suspend fun setLockClockStyle(style: LockClockStyle) {
        context.astraDataStore.edit { it[Keys.LOCK_CLOCK_STYLE] = style.name }
    }

    override suspend fun setLockClockTint(tint: LockClockTint) {
        context.astraDataStore.edit { it[Keys.LOCK_CLOCK_TINT] = tint.name }
    }

    override suspend fun setLockWidgetSlot(slot: LockWidgetSlot) {
        context.astraDataStore.edit { it[Keys.LOCK_WIDGET_SLOT] = slot.name }
    }

    override suspend fun setLockWallpaperPreset(preset: WallpaperPreset) {
        context.astraDataStore.edit { it[Keys.LOCK_WALLPAPER_PRESET] = preset.name }
    }

    override suspend fun setLockShowDate(show: Boolean) {
        context.astraDataStore.edit { it[Keys.LOCK_SHOW_DATE] = show }
    }

    override suspend fun setLockShowNotificationSlot(show: Boolean) {
        context.astraDataStore.edit { it[Keys.LOCK_SHOW_NOTIF_SLOT] = show }
    }

    override suspend fun setLock24HourFormat(enabled: Boolean) {
        context.astraDataStore.edit { it[Keys.LOCK_24_HOUR] = enabled }
    }

    override suspend fun setNotifSaveHistory(enabled: Boolean) {
        context.astraDataStore.edit { it[Keys.NOTIF_SAVE_HISTORY] = enabled }
    }

    override suspend fun setNotifHidePreviews(enabled: Boolean) {
        context.astraDataStore.edit { it[Keys.NOTIF_HIDE_PREVIEWS] = enabled }
    }

    override suspend fun setNotifGroupByApp(enabled: Boolean) {
        context.astraDataStore.edit { it[Keys.NOTIF_GROUP_BY_APP] = enabled }
    }

    override suspend fun setNavBarStyle(style: NavBarStyle) {
        context.astraDataStore.edit { it[Keys.NAV_BAR_STYLE] = style.name }
    }

    override suspend fun setNavTransitionStyle(style: NavTransitionStyle) {
        context.astraDataStore.edit { it[Keys.NAV_TRANSITION_STYLE] = style.name }
    }

    override suspend fun setShowInAppStatusBar(show: Boolean) {
        context.astraDataStore.edit { it[Keys.SHOW_STATUS_BAR] = show }
    }

    override suspend fun setShowGestureIndicator(show: Boolean) {
        context.astraDataStore.edit { it[Keys.SHOW_GESTURE_INDICATOR] = show }
    }

    override suspend fun setCcShowMediaModule(show: Boolean) {
        context.astraDataStore.edit { it[Keys.CC_SHOW_MEDIA] = show }
    }

    override suspend fun setCcShowQuickActions(show: Boolean) {
        context.astraDataStore.edit { it[Keys.CC_SHOW_QUICK_ACTIONS] = show }
    }

    override suspend fun setCcShowSystemRow(show: Boolean) {
        context.astraDataStore.edit { it[Keys.CC_SHOW_SYSTEM_ROW] = show }
    }

    override suspend fun resetDefaults() {
        context.astraDataStore.edit { it.clear() }
    }
}
