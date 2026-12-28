package com.example

import android.content.Context
import android.content.pm.PackageManager
import android.content.pm.PermissionInfo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.core.database.AstraDatabase
import com.example.core.database.HiddenAppEntity
import com.example.core.database.LauncherItemEntity
import com.example.core.database.NotificationHistoryEntity
import com.example.core.datastore.NavBarStyle
import com.example.core.design.AstraDynamicStatusPill
import com.example.core.design.AstraSegmentedControl
import com.example.core.design.AstraToggleRow
import com.example.core.navigation.AstraDestination
import com.example.core.navigation.AstraFloatingNavBar
import com.example.core.platform.SystemInfoProvider
import com.example.ui.theme.AstraTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Local JVM Robolectric suite covering permissions, device compatibility,
 * Room persistence & bounded history pruning, Compose UI interactions, and accessibility semantics.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AstraSystemAndUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun permissions_manifestRequestsZeroDangerousOrRestrictedPermissions() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val pkgInfo = context.packageManager.getPackageInfo(
            context.packageName,
            PackageManager.GET_PERMISSIONS,
        )
        val requested = pkgInfo.requestedPermissions?.toList().orEmpty()

        assertFalse(
            "QUERY_ALL_PACKAGES must not be declared",
            requested.contains("android.permission.QUERY_ALL_PACKAGES"),
        )
        assertFalse(
            "REQUEST_IGNORE_BATTERY_OPTIMIZATIONS must not be declared",
            requested.contains("android.permission.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS"),
        )

        val dangerous = requested.filter { perm ->
            try {
                val info = context.packageManager.getPermissionInfo(perm, 0)
                info.protection == PermissionInfo.PROTECTION_DANGEROUS
            } catch (_: PackageManager.NameNotFoundException) {
                false
            }
        }
        assertTrue("Expected zero dangerous permissions, found: $dangerous", dangerous.isEmpty())
    }

    @Test
    fun compatibility_systemInfoProviderReadsSafely() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val provider = SystemInfoProvider(context)

        val diag = provider.readDiagnostics()
        assertTrue(diag.batteryPercent in 0..100)
        assertTrue(diag.sdkInt > 0)

        val battery = provider.readBatteryDiagnostics()
        assertTrue(battery.percent in 0..100)

        val audio = provider.readAudioSystemInfo()
        assertTrue(audio.maxMusicVolume >= 1)

        val display = provider.readDisplaySummary()
        assertTrue(display.isNotBlank())

        val security = provider.readLockScreenSecurityInfo()
        assertFalse(security.isKeyguardSecure && security.nextAlarmLabel == "invalid")
    }

    @Test
    fun roomDatabase_persistsLauncherAndPrunesNotificationHistory() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AstraDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val launcherDao = db.launcherDao()
            launcherDao.upsertItem(
                LauncherItemEntity(
                    componentKey = "com.test/.Main",
                    packageName = "com.test",
                    activityName = "com.test.Main",
                    pageIndex = 0,
                    position = 0,
                    isDock = false,
                )
            )
            assertEquals(1, launcherDao.getItemCount())

            launcherDao.hideApp(HiddenAppEntity("com.test.hidden"))
            assertEquals(1, launcherDao.observeHiddenApps().first().size)
            launcherDao.clearHiddenApps()
            assertEquals(0, launcherDao.observeHiddenApps().first().size)

            val historyDao = db.notificationHistoryDao()
            repeat(135) { i ->
                historyDao.insert(
                    NotificationHistoryEntity(
                        notificationKey = "key_$i",
                        packageName = "com.example.pkg",
                        appLabel = "App",
                        title = "Title $i",
                        text = "Body $i",
                        postedAt = 1000L + i,
                    )
                )
            }
            historyDao.pruneOldEntries()
            val remaining = historyDao.observeHistory().first()
            assertEquals(120, remaining.size)
            assertEquals("Title 134", remaining.first().title)
        } finally {
            db.close()
        }
    }

    @Test
    fun composeUi_toggleAndSegmentedControlRespondToTaps() {
        var checked = false
        var selected = "Light"

        composeRule.setContent {
            AstraTheme(darkTheme = false, dynamicColor = false, reduceMotion = true) {
                androidx.compose.foundation.layout.Column {
                    AstraToggleRow(
                        title = "Reduce Motion",
                        checked = checked,
                        onCheckedChange = { checked = it },
                        testTag = "test_toggle",
                    )
                    AstraSegmentedControl(
                        options = listOf("Light", "Dark"),
                        selectedOption = selected,
                        labelProvider = { it },
                        onOptionSelected = { selected = it },
                        testTagPrefix = "test_seg",
                    )
                }
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("test_toggle").assertIsDisplayed().performClick()
        assertTrue(checked)

        composeRule.onNodeWithTag("test_seg_1").assertIsDisplayed().performClick()
        assertEquals("Dark", selected)
    }

    @Test
    fun accessibility_statusPillAndNavBarExposeLabelsAndActions() {
        var alertsOpened = false
        var controlsOpened = false
        var navigatedTo: AstraDestination? = null

        composeRule.setContent {
            AstraTheme(darkTheme = true, dynamicColor = false, reduceMotion = true) {
                androidx.compose.foundation.layout.Column {
                    AstraDynamicStatusPill(
                        timeText = "09:41",
                        batteryPercent = 84,
                        isCharging = true,
                        wifiConnected = true,
                        cellularConnected = false,
                        airplaneModeOn = false,
                        isTorchOn = false,
                        isMusicActive = false,
                        notificationCount = 2,
                        onOpenNotifications = { alertsOpened = true },
                        onOpenControlCenter = { controlsOpened = true },
                    )
                    AstraFloatingNavBar(
                        currentDestination = AstraDestination.OVERVIEW,
                        onNavigate = { navigatedTo = it },
                        style = NavBarStyle.FLOATING_GLASS,
                        showGestureIndicator = true,
                    )
                }
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithContentDescription("Open Notification Center").performClick()
        assertTrue(alertsOpened)

        composeRule.onNodeWithContentDescription("Open Control Center").performClick()
        assertTrue(controlsOpened)

        composeRule.onNodeWithTag("nav_settings").assertIsDisplayed().performClick()
        assertEquals(AstraDestination.SETTINGS, navigatedTo)
    }
}
