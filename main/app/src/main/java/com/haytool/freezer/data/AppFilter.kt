package com.haytool.freezer.data

import java.util.Locale

enum class FreezeStatusFilter {
    ALL,
    FROZEN,
    ACTIVE
}

enum class AppTypeFilter {
    ALL,
    USER,
    SYSTEM
}

enum class AppSortOrder {
    FROZEN_FIRST,
    NAME_ASC,
    INSTALL_NEWEST,
    SIZE_DESC
}

data class AppFilterState(
    val query: String = "",
    val status: FreezeStatusFilter = FreezeStatusFilter.ALL,
    val type: AppTypeFilter = AppTypeFilter.ALL,
    val sort: AppSortOrder = AppSortOrder.FROZEN_FIRST
)

object AppFilter {
    fun apply(apps: List<AppInfo>, state: AppFilterState): List<AppInfo> {
        val needle = state.query.trim().lowercase(Locale.getDefault())
        val filtered = apps.filter { app ->
            val matchesStatus = when (state.status) {
                FreezeStatusFilter.ALL -> true
                FreezeStatusFilter.FROZEN -> app.isFrozen
                FreezeStatusFilter.ACTIVE -> !app.isFrozen
            }
            if (!matchesStatus) return@filter false

            val matchesType = when (state.type) {
                AppTypeFilter.ALL -> true
                AppTypeFilter.USER -> !app.isSystemApp
                AppTypeFilter.SYSTEM -> app.isSystemApp
            }
            if (!matchesType) return@filter false

            if (needle.isEmpty()) {
                true
            } else {
                app.label.lowercase(Locale.getDefault()).contains(needle) ||
                    app.packageName.lowercase(Locale.getDefault()).contains(needle)
            }
        }

        return when (state.sort) {
            AppSortOrder.FROZEN_FIRST -> filtered.sortedWith(
                compareByDescending<AppInfo> { it.isFrozen }
                    .thenBy(String.CASE_INSENSITIVE_ORDER) { it.label }
            )
            AppSortOrder.NAME_ASC -> filtered.sortedWith(
                compareBy(String.CASE_INSENSITIVE_ORDER) { it.label }
            )
            AppSortOrder.INSTALL_NEWEST -> filtered.sortedWith(
                compareByDescending<AppInfo> { it.firstInstallTime }
                    .thenBy(String.CASE_INSENSITIVE_ORDER) { it.label }
            )
            AppSortOrder.SIZE_DESC -> filtered.sortedWith(
                compareByDescending<AppInfo> { it.apkSizeBytes }
                    .thenBy(String.CASE_INSENSITIVE_ORDER) { it.label }
            )
        }
    }
}
