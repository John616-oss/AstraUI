package com.example.data.repository

import com.example.core.database.HiddenAppEntity
import com.example.core.database.LauncherDao
import com.example.core.database.LauncherItemEntity
import com.example.core.platform.InstalledApp
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class LauncherLayoutRepository(
    private val dao: LauncherDao,
) {
    val pinnedItemsFlow: Flow<List<LauncherItemEntity>> = dao.observeAllItems()
    val hiddenAppsFlow: Flow<List<HiddenAppEntity>> = dao.observeHiddenApps()

    suspend fun seedInitialLayoutIfEmpty(
        installedApps: List<InstalledApp>,
        dockCandidates: List<InstalledApp>,
        perPageCapacity: Int = 12,
    ) {
        if (dao.getItemCount() > 0 || installedApps.isEmpty()) return

        val dockKeys = dockCandidates.map { it.componentKey }.toSet()
        val entities = mutableListOf<LauncherItemEntity>()

        dockCandidates.forEachIndexed { idx, app ->
            entities += LauncherItemEntity(
                componentKey = app.componentKey,
                packageName = app.packageName,
                activityName = app.activityName,
                pageIndex = 0,
                position = idx,
                isDock = true,
            )
        }

        val homeApps = installedApps.filter { it.componentKey !in dockKeys }.take(perPageCapacity * 2)
        homeApps.forEachIndexed { index, app ->
            val page = index / perPageCapacity
            val pos = index % perPageCapacity
            entities += LauncherItemEntity(
                componentKey = app.componentKey,
                packageName = app.packageName,
                activityName = app.activityName,
                pageIndex = page,
                position = pos,
                isDock = false,
            )
        }

        dao.upsertAll(entities)
    }

    suspend fun pinToHome(app: InstalledApp, targetPage: Int) {
        val current = dao.observeAllItems().first()
        val maxPos = current
            .filter { !it.isDock && it.pageIndex == targetPage }
            .maxOfOrNull { it.position } ?: -1
        dao.upsertItem(
            LauncherItemEntity(
                componentKey = app.componentKey,
                packageName = app.packageName,
                activityName = app.activityName,
                pageIndex = targetPage,
                position = maxPos + 1,
                isDock = false,
            )
        )
    }

    suspend fun unpin(componentKey: String) {
        dao.deleteItem(componentKey)
    }

    suspend fun toggleDock(app: InstalledApp, currentDockCount: Int, fallbackPage: Int) {
        val all = dao.observeAllItems().first()
        val existing = all.firstOrNull { it.componentKey == app.componentKey }
        if (existing?.isDock == true) {
            val maxPos = all.filter { !it.isDock && it.pageIndex == fallbackPage }
                .maxOfOrNull { it.position } ?: -1
            dao.upsertItem(existing.copy(isDock = false, pageIndex = fallbackPage, position = maxPos + 1))
        } else {
            val dockItems = all.filter { it.isDock }.sortedBy { it.position }
            if (dockItems.size >= 4) {
                // Swap out the last dock item onto the home page
                val displaced = dockItems.last()
                val maxPos = all.filter { !it.isDock && it.pageIndex == fallbackPage }
                    .maxOfOrNull { it.position } ?: -1
                dao.upsertItem(displaced.copy(isDock = false, pageIndex = fallbackPage, position = maxPos + 1))
                dao.upsertItem(
                    LauncherItemEntity(
                        componentKey = app.componentKey,
                        packageName = app.packageName,
                        activityName = app.activityName,
                        pageIndex = 0,
                        position = displaced.position,
                        isDock = true,
                        customLabel = existing?.customLabel,
                    )
                )
            } else {
                dao.upsertItem(
                    LauncherItemEntity(
                        componentKey = app.componentKey,
                        packageName = app.packageName,
                        activityName = app.activityName,
                        pageIndex = 0,
                        position = currentDockCount,
                        isDock = true,
                        customLabel = existing?.customLabel,
                    )
                )
            }
        }
    }

    suspend fun moveItemHorizontal(componentKey: String, delta: Int) {
        val all = dao.observeAllItems().first()
        val target = all.firstOrNull { it.componentKey == componentKey } ?: return
        val siblings = all
            .filter { it.isDock == target.isDock && (target.isDock || it.pageIndex == target.pageIndex) }
            .sortedBy { it.position }
            .toMutableList()
        val idx = siblings.indexOfFirst { it.componentKey == componentKey }
        if (idx == -1) return
        val newIdx = (idx + delta).coerceIn(0, siblings.lastIndex)
        if (newIdx == idx) return

        siblings.removeAt(idx)
        siblings.add(newIdx, target)
        val updated = siblings.mapIndexed { pos, item -> item.copy(position = pos) }
        dao.upsertAll(updated)
    }

    suspend fun moveItemToPage(componentKey: String, targetPage: Int) {
        val all = dao.observeAllItems().first()
        val target = all.firstOrNull { it.componentKey == componentKey } ?: return
        val maxPos = all.filter { !it.isDock && it.pageIndex == targetPage }
            .maxOfOrNull { it.position } ?: -1
        dao.upsertItem(
            target.copy(isDock = false, pageIndex = targetPage.coerceAtLeast(0), position = maxPos + 1)
        )
    }

    suspend fun setCustomLabel(componentKey: String, label: String?) {
        dao.updateCustomLabel(componentKey, label?.trim()?.takeIf { it.isNotEmpty() })
    }

    suspend fun hideApp(packageName: String) {
        dao.hideApp(HiddenAppEntity(packageName))
    }

    suspend fun unhideApp(packageName: String) {
        dao.unhideApp(packageName)
    }

    suspend fun unhideAllApps() {
        dao.clearHiddenApps()
    }

    suspend fun resetLayout(
        installedApps: List<InstalledApp>,
        dockCandidates: List<InstalledApp>,
        perPageCapacity: Int = 12,
    ) {
        dao.clearAllItems()
        seedInitialLayoutIfEmpty(installedApps, dockCandidates, perPageCapacity)
    }
}
