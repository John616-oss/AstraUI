package com.example

import android.app.Application
import com.example.core.di.AppContainer

class AstraApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        registerActivityLifecycleCallbacks(container.appLifecycleMonitor)
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (::container.isInitialized) {
            container.appLifecycleMonitor.onTrimMemoryEvent(level)
        }
    }
}
