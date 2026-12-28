package com.example.core.di

import android.content.Context
import com.example.core.database.AstraDatabase
import com.example.core.datastore.DataStorePreferencesRepository
import com.example.core.datastore.PreferencesRepository
import com.example.core.platform.AppLifecycleMonitor
import com.example.core.platform.ControlCenterController
import com.example.core.platform.FlashlightController
import com.example.core.platform.InstalledAppsRepository
import com.example.core.platform.SystemInfoProvider
import com.example.core.platform.SystemIntegrationManager
import com.example.data.repository.LauncherLayoutRepository
import com.example.data.repository.NotificationRepository

/**
 * Manual dependency injection container managing repositories, database, and platform services.
 */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val database: AstraDatabase by lazy {
        AstraDatabase.getInstance(appContext)
    }

    val preferencesRepository: PreferencesRepository by lazy {
        DataStorePreferencesRepository(appContext)
    }

    val systemInfoProvider: SystemInfoProvider by lazy {
        SystemInfoProvider(appContext)
    }

    val flashlightController: FlashlightController by lazy {
        FlashlightController(appContext)
    }

    val controlCenterController: ControlCenterController by lazy {
        ControlCenterController(appContext)
    }

    val installedAppsRepository: InstalledAppsRepository by lazy {
        InstalledAppsRepository(appContext)
    }

    val launcherLayoutRepository: LauncherLayoutRepository by lazy {
        LauncherLayoutRepository(database.launcherDao())
    }

    val notificationRepository: NotificationRepository by lazy {
        NotificationRepository(appContext, database.notificationHistoryDao())
    }

    val appLifecycleMonitor: AppLifecycleMonitor by lazy {
        AppLifecycleMonitor()
    }

    val systemIntegrationManager: SystemIntegrationManager by lazy {
        SystemIntegrationManager(appContext, systemInfoProvider, notificationRepository)
    }
}
