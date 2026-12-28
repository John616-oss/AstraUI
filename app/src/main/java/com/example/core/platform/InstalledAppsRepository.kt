package com.example.core.platform

import android.content.ActivityNotFoundException
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.os.Process
import android.provider.Settings
import android.util.LruCache
import androidx.core.content.ContextCompat
import androidx.core.graphics.createBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.util.Locale

data class InstalledApp(
    val packageName: String,
    val activityName: String,
    val label: String,
    val isSystemApp: Boolean,
) {
    val componentKey: String get() = "$packageName/$activityName"
}

data class AppShortcutItem(
    val id: String,
    val shortLabel: String,
    val longLabel: String,
)

class InstalledAppsRepository(
    private val context: Context,
) {
    private val packageManager: PackageManager = context.packageManager

    // Bounded in-memory bitmap cache (max 96 icons @ ~144px) for smooth scrolling on A15 5G
    private val iconCache = object : LruCache<String, Bitmap>(96) {}

    private val _installedApps = MutableStateFlow<List<InstalledApp>>(emptyList())
    val installedApps: StateFlow<List<InstalledApp>> = _installedApps.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private var receiverRegistered = false

    private val packageReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            // Clear stale cached icon on update/removal
            val pkg = intent?.data?.schemeSpecificPart
            if (pkg != null) {
                val keysToRemove = iconCache.snapshot().keys.filter { it.startsWith("$pkg/") }
                keysToRemove.forEach { iconCache.remove(it) }
            }
            // Reload triggered lazily or by caller; expose refresh token
            _packageChangeVersion.value += 1
        }
    }

    private val _packageChangeVersion = MutableStateFlow(0)
    val packageChangeVersion: StateFlow<Int> = _packageChangeVersion.asStateFlow()

    fun registerPackageObserver() {
        if (receiverRegistered) return
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addDataScheme("package")
        }
        ContextCompat.registerReceiver(
            context,
            packageReceiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        receiverRegistered = true
    }

    suspend fun refreshApps(): List<InstalledApp> = withContext(Dispatchers.IO) {
        _isLoading.value = true
        try {
            val intent = Intent(Intent.ACTION_MAIN, null).addCategory(Intent.CATEGORY_LAUNCHER)
            val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                packageManager.queryIntentActivities(
                    intent,
                    PackageManager.ResolveInfoFlags.of(0L),
                )
            } else {
                @Suppress("DEPRECATION")
                packageManager.queryIntentActivities(intent, 0)
            }

            val ownPackage = context.packageName
            val apps = resolved
                .mapNotNull { info ->
                    val activityInfo = info.activityInfo ?: return@mapNotNull null
                    val pkg = activityInfo.packageName
                    val cls = activityInfo.name
                    // Keep AstraUI Hub visible so users can always jump back to AstraUI Settings
                    val label = info.loadLabel(packageManager)?.toString()?.trim()
                        ?.takeIf { it.isNotEmpty() } ?: pkg
                    val isSystem = (activityInfo.applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_SYSTEM) != 0
                    if (pkg == ownPackage && cls.endsWith("LauncherActivity")) {
                        return@mapNotNull null
                    }
                    InstalledApp(
                        packageName = pkg,
                        activityName = cls,
                        label = label,
                        isSystemApp = isSystem,
                    )
                }
                .distinctBy { it.componentKey }
                .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.label })

            _installedApps.value = apps
            apps
        } finally {
            _isLoading.value = false
        }
    }

    suspend fun loadAppIcon(app: InstalledApp): Bitmap? = withContext(Dispatchers.IO) {
        iconCache.get(app.componentKey)?.let { return@withContext it }
        try {
            val component = ComponentName(app.packageName, app.activityName)
            val drawable = packageManager.getActivityIcon(component)
            val bitmap = drawableToBitmap(drawable, targetPx = 144)
            iconCache.put(app.componentKey, bitmap)
            bitmap
        } catch (_: Exception) {
            null
        }
    }

    fun launchApp(packageName: String, activityName: String): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                component = ComponentName(packageName, activityName)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
            }
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: SecurityException) {
            false
        }
    }

    fun openAppInfo(packageName: String): Boolean {
        return try {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun requestUninstall(packageName: String): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_DELETE).apply {
                data = Uri.fromParts("package", packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun loadShortcuts(packageName: String): List<AppShortcutItem> {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N_MR1) return emptyList()
        return try {
            val launcherApps = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as? LauncherApps
                ?: return emptyList()
            if (!launcherApps.hasShortcutHostPermission()) return emptyList()
            val query = LauncherApps.ShortcutQuery().apply {
                setQueryFlags(
                    LauncherApps.ShortcutQuery.FLAG_MATCH_DYNAMIC or
                        LauncherApps.ShortcutQuery.FLAG_MATCH_MANIFEST or
                        LauncherApps.ShortcutQuery.FLAG_MATCH_PINNED
                )
                setPackage(packageName)
            }
            launcherApps.getShortcuts(query, Process.myUserHandle())
                .orEmpty()
                .take(4)
                .map { info ->
                    AppShortcutItem(
                        id = info.id,
                        shortLabel = info.shortLabel?.toString() ?: info.id,
                        longLabel = info.longLabel?.toString() ?: info.shortLabel?.toString() ?: info.id,
                    )
                }
        } catch (_: SecurityException) {
            emptyList()
        } catch (_: IllegalStateException) {
            emptyList()
        }
    }

    fun startShortcut(packageName: String, shortcutId: String): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N_MR1) return false
        return try {
            val launcherApps = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as? LauncherApps
                ?: return false
            if (!launcherApps.hasShortcutHostPermission()) return false
            launcherApps.startShortcut(packageName, shortcutId, null, null, Process.myUserHandle())
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun drawableToBitmap(drawable: Drawable, targetPx: Int): Bitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            return Bitmap.createScaledBitmap(drawable.bitmap, targetPx, targetPx, true)
        }
        val bitmap = createBitmap(targetPx, targetPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
    }

    fun findDefaultDockCandidates(apps: List<InstalledApp>): List<InstalledApp> {
        val preferredKeywords = listOf("phone", "dial", "message", "sms", "camera", "settings")
        val picked = mutableListOf<InstalledApp>()
        for (keyword in preferredKeywords) {
            if (picked.size >= 4) break
            val match = apps.firstOrNull { app ->
                app !in picked && (
                    app.label.lowercase(Locale.US).contains(keyword) ||
                        app.packageName.lowercase(Locale.US).contains(keyword)
                    )
            }
            if (match != null) picked.add(match)
        }
        if (picked.size < 4) {
            for (app in apps) {
                if (picked.size >= 4) break
                if (app !in picked) picked.add(app)
            }
        }
        return picked.take(4)
    }
}
