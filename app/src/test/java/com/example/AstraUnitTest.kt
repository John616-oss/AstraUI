package com.example

import android.content.ComponentCallbacks2
import com.example.core.datastore.AstraPreferences
import com.example.core.datastore.IconShapeStyle
import com.example.core.datastore.LauncherGridPreset
import com.example.core.datastore.LockClockStyle
import com.example.core.datastore.LockClockTint
import com.example.core.datastore.LockWidgetSlot
import com.example.core.datastore.NavBarStyle
import com.example.core.datastore.NavTransitionStyle
import com.example.core.datastore.ThemeMode
import com.example.core.datastore.WallpaperPreset
import com.example.core.platform.AppLifecycleMonitor
import com.example.core.platform.SystemIntegrationSnapshot
import com.example.feature.aosp.AospResearchData
import com.example.feature.settings.SettingsCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pure JVM unit tests verifying AstraUI models, defaults, readiness scoring,
 * Settings coverage, AOSP research completeness, and lifecycle trim state handling.
 */
class AstraUnitTest {

    @Test
    fun preferences_defaultsAreSensible() {
        val prefs = AstraPreferences()
        assertEquals(ThemeMode.SYSTEM, prefs.themeMode)
        assertEquals(WallpaperPreset.AUTO, prefs.wallpaperPreset)
        assertEquals(IconShapeStyle.SQUIRCLE, prefs.iconShapeStyle)
        assertEquals(LauncherGridPreset.GRID_4X6, prefs.launcherGrid)
        assertEquals(LockClockStyle.CLASSIC, prefs.lockClockStyle)
        assertEquals(LockClockTint.AUTO, prefs.lockClockTint)
        assertEquals(LockWidgetSlot.BATTERY, prefs.lockWidgetSlot)
        assertEquals(NavBarStyle.FLOATING_GLASS, prefs.navBarStyle)
        assertEquals(NavTransitionStyle.FLUID_SLIDE, prefs.navTransitionStyle)
        assertTrue(prefs.glassOpacity in 0.52f..0.95f)
        assertTrue(prefs.hapticsEnabled)
        assertTrue(prefs.showInAppStatusBar)
        assertTrue(prefs.ccShowMediaModule)
        assertTrue(prefs.ccShowQuickActions)
        assertTrue(prefs.ccShowSystemRow)
        assertFalse(prefs.reduceMotion)
    }

    @Test
    fun systemIntegration_readinessScoreMatchesFlags() {
        val empty = SystemIntegrationSnapshot(
            isHomeRoleHeld = false,
            isNotificationAccessGranted = false,
            isWallpaperSupported = false,
            isSetWallpaperAllowed = false,
            isBackgroundRestricted = true,
            dangerousPermissionCount = 1,
        )
        assertEquals(0, empty.readinessCount)
        assertEquals(5, empty.readinessTotal)

        val full = SystemIntegrationSnapshot(
            isHomeRoleHeld = true,
            isNotificationAccessGranted = true,
            isWallpaperSupported = true,
            isSetWallpaperAllowed = true,
            isBackgroundRestricted = false,
            dangerousPermissionCount = 0,
        )
        assertEquals(5, full.readinessCount)
    }

    @Test
    fun settings_containsAllTwelveRequiredCategories() {
        val categories = SettingsCategory.entries
        assertEquals(12, categories.size)
        assertTrue(categories.all { it.title.isNotBlank() && it.searchKeywords.isNotBlank() })
        val names = categories.map { it.title }.toSet()
        assertEquals(12, names.size)
    }

    @Test
    fun aospResearch_coversAllNineFeasibilityPillars() {
        assertEquals("SM-A156E", AospResearchData.TARGET_MODEL)
        assertEquals("a15x", AospResearchData.TARGET_CODENAME)
        assertEquals(9, AospResearchData.topics.size)
        assertTrue(AospResearchData.topics.all { it.title.isNotBlank() && it.keyNotes.isNotEmpty() })
        assertTrue(AospResearchData.boundaries.isNotEmpty())
    }

    @Test
    fun lifecycleMonitor_tracksTrimMemoryLevels() {
        val monitor = AppLifecycleMonitor()
        assertEquals("Healthy", monitor.snapshot.value.lastTrimLevelLabel)

        monitor.onTrimMemoryEvent(ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN)
        assertEquals("UI Hidden", monitor.snapshot.value.lastTrimLevelLabel)

        monitor.onTrimMemoryEvent(ComponentCallbacks2.TRIM_MEMORY_MODERATE)
        assertEquals("Moderate", monitor.snapshot.value.lastTrimLevelLabel)

        monitor.onTrimMemoryEvent(ComponentCallbacks2.TRIM_MEMORY_COMPLETE)
        assertEquals("Critical", monitor.snapshot.value.lastTrimLevelLabel)
    }
}
