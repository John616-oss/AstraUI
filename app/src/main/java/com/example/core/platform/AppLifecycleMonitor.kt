package com.example.core.platform

import android.app.Activity
import android.app.Application
import android.os.Bundle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class AppLifecycleSnapshot(
    val isInForeground: Boolean = true,
    val activeActivityName: String = "MainActivity",
    val resumeCount: Int = 0,
    val lastResumedLabel: String = "Active now",
    val lastTrimLevelLabel: String = "Healthy",
)

/**
 * Tracks real Android Activity lifecycle transitions across MainActivity and LauncherActivity
 * without adding extra background services or third-party lifecycle dependencies.
 */
class AppLifecycleMonitor : Application.ActivityLifecycleCallbacks {

    private var startedCount = 0
    private val _snapshot = MutableStateFlow(AppLifecycleSnapshot())
    val snapshot: StateFlow<AppLifecycleSnapshot> = _snapshot.asStateFlow()

    fun onTrimMemoryEvent(level: Int) {
        val label = when {
            level >= android.content.ComponentCallbacks2.TRIM_MEMORY_COMPLETE -> "Critical"
            level >= android.content.ComponentCallbacks2.TRIM_MEMORY_MODERATE -> "Moderate"
            level >= android.content.ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN -> "UI Hidden"
            else -> "Healthy"
        }
        _snapshot.value = _snapshot.value.copy(lastTrimLevelLabel = label)
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit

    override fun onActivityStarted(activity: Activity) {
        startedCount += 1
        _snapshot.value = _snapshot.value.copy(
            isInForeground = true,
            activeActivityName = activity.javaClass.simpleName,
        )
    }

    override fun onActivityResumed(activity: Activity) {
        val current = _snapshot.value
        val timeFmt = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        _snapshot.value = current.copy(
            isInForeground = true,
            activeActivityName = activity.javaClass.simpleName,
            resumeCount = current.resumeCount + 1,
            lastResumedLabel = timeFmt.format(Date()),
        )
    }

    override fun onActivityPaused(activity: Activity) = Unit

    override fun onActivityStopped(activity: Activity) {
        startedCount = (startedCount - 1).coerceAtLeast(0)
        if (startedCount == 0) {
            _snapshot.value = _snapshot.value.copy(isInForeground = false)
        }
    }

    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit

    override fun onActivityDestroyed(activity: Activity) = Unit
}
