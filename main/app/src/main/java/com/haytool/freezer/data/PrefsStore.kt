package com.haytool.freezer.data

import android.content.Context
import com.haytool.freezer.core.FreezeBackend
import com.haytool.freezer.ui.theme.AppThemeMode
import com.haytool.freezer.ui.theme.LauncherIconMode

enum class WidgetClickAction {
    TOGGLE_ONLY,
    UNFREEZE_AND_LAUNCH
}

enum class AutoRefreezeMode(val delayMs: Long) {
    OFF(-1L),
    IMMEDIATE(0L),
    DELAY_1M(60_000L),
    DELAY_5M(300_000L)
}

object PrefsStore {
    private const val PREFS_NAME = "freezer_haytool_prefs"
    private const val KEY_BACKEND = "preferred_backend"
    private const val KEY_THEME_MODE = "theme_mode"
    private const val KEY_LAUNCHER_ICON = "launcher_icon_mode"
    private const val KEY_WIDGET_CLICK_ACTION = "widget_click_action"
    private const val KEY_WIDGET_FROST_EFFECT = "widget_frost_effect"
    private const val KEY_WIDGET_BG_COLOR = "widget_bg_color"
    private const val KEY_WIDGET_BG_ALPHA = "widget_bg_alpha"
    private const val KEY_WIDGET_TEXT_COLOR = "widget_text_color"
    private const val KEY_FILTER_STATUS = "filter_status"
    private const val KEY_FILTER_TYPE = "filter_type"
    private const val KEY_FILTER_SORT = "filter_sort"
    private const val KEY_PROTECTED_PKGS = "protected_packages"
    private const val KEY_AUTO_REFREEZE_MODE = "auto_refreeze_mode"
    private const val KEY_PENDING_REFREEZE_PKGS = "pending_refreeze_pkgs"
    private const val KEY_QS_TILE_PROFILE = "qs_tile_profile_id"
    private const val PREFIX_WIDGET_PKG = "widget_pkg_"
    private const val PREFIX_WIDGET_LABEL = "widget_label_"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getPreferredBackend(context: Context): FreezeBackend {
        val raw = prefs(context).getString(KEY_BACKEND, FreezeBackend.AUTO.name)
        return runCatching { FreezeBackend.valueOf(raw ?: FreezeBackend.AUTO.name) }
            .getOrDefault(FreezeBackend.AUTO)
    }

    fun setPreferredBackend(context: Context, backend: FreezeBackend) {
        prefs(context).edit().putString(KEY_BACKEND, backend.name).apply()
    }

    fun getThemeMode(context: Context): AppThemeMode {
        val raw = prefs(context).getString(KEY_THEME_MODE, AppThemeMode.SYSTEM.name)
        return runCatching { AppThemeMode.valueOf(raw ?: AppThemeMode.SYSTEM.name) }
            .getOrDefault(AppThemeMode.SYSTEM)
    }

    fun setThemeMode(context: Context, mode: AppThemeMode) {
        prefs(context).edit().putString(KEY_THEME_MODE, mode.name).apply()
    }

    fun getLauncherIconMode(context: Context): LauncherIconMode {
        val raw = prefs(context).getString(KEY_LAUNCHER_ICON, LauncherIconMode.AUTO_THEME.name)
        return runCatching { LauncherIconMode.valueOf(raw ?: LauncherIconMode.AUTO_THEME.name) }
            .getOrDefault(LauncherIconMode.AUTO_THEME)
    }

    fun setLauncherIconMode(context: Context, mode: LauncherIconMode) {
        prefs(context).edit().putString(KEY_LAUNCHER_ICON, mode.name).apply()
    }

    fun getWidgetClickAction(context: Context): WidgetClickAction {
        val raw = prefs(context).getString(KEY_WIDGET_CLICK_ACTION, WidgetClickAction.UNFREEZE_AND_LAUNCH.name)
        return runCatching { WidgetClickAction.valueOf(raw ?: WidgetClickAction.UNFREEZE_AND_LAUNCH.name) }
            .getOrDefault(WidgetClickAction.UNFREEZE_AND_LAUNCH)
    }

    fun setWidgetClickAction(context: Context, action: WidgetClickAction) {
        prefs(context).edit().putString(KEY_WIDGET_CLICK_ACTION, action.name).apply()
    }

    fun isWidgetFrostEffectEnabled(context: Context): Boolean {
        return prefs(context).getBoolean(KEY_WIDGET_FROST_EFFECT, true)
    }

    fun setWidgetFrostEffectEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_WIDGET_FROST_EFFECT, enabled).apply()
    }

    fun getWidgetStyle(context: Context): WidgetStyle {
        val sp = prefs(context)
        return WidgetStyle(
            bgColorHex = sp.getString(KEY_WIDGET_BG_COLOR, "#000000") ?: "#000000",
            bgAlphaPercent = sp.getInt(KEY_WIDGET_BG_ALPHA, 20),
            textColorHex = sp.getString(KEY_WIDGET_TEXT_COLOR, "#FFFFFFFF") ?: "#FFFFFFFF"
        )
    }

    fun setWidgetStyle(context: Context, style: WidgetStyle) {
        prefs(context).edit()
            .putString(KEY_WIDGET_BG_COLOR, style.bgColorHex)
            .putInt(KEY_WIDGET_BG_ALPHA, style.bgAlphaPercent)
            .putString(KEY_WIDGET_TEXT_COLOR, style.textColorHex)
            .apply()
    }

    fun getSavedFilterState(context: Context): AppFilterState {
        val sp = prefs(context)
        val status = runCatching {
            FreezeStatusFilter.valueOf(sp.getString(KEY_FILTER_STATUS, FreezeStatusFilter.ALL.name)!!)
        }.getOrDefault(FreezeStatusFilter.ALL)
        val type = runCatching {
            AppTypeFilter.valueOf(sp.getString(KEY_FILTER_TYPE, AppTypeFilter.ALL.name)!!)
        }.getOrDefault(AppTypeFilter.ALL)
        val sort = runCatching {
            AppSortOrder.valueOf(sp.getString(KEY_FILTER_SORT, AppSortOrder.FROZEN_FIRST.name)!!)
        }.getOrDefault(AppSortOrder.FROZEN_FIRST)
        return AppFilterState(query = "", status = status, type = type, sort = sort)
    }

    fun saveFilterState(context: Context, state: AppFilterState) {
        prefs(context).edit()
            .putString(KEY_FILTER_STATUS, state.status.name)
            .putString(KEY_FILTER_TYPE, state.type.name)
            .putString(KEY_FILTER_SORT, state.sort.name)
            .apply()
    }

    fun getProtectedPackages(context: Context): Set<String> {
        return prefs(context).getStringSet(KEY_PROTECTED_PKGS, emptySet())?.toSet() ?: emptySet()
    }

    fun isProtected(context: Context, packageName: String): Boolean {
        return packageName in getProtectedPackages(context)
    }

    fun setProtected(context: Context, packageName: String, protected: Boolean) {
        val current = getProtectedPackages(context).toMutableSet()
        if (protected) current.add(packageName) else current.remove(packageName)
        prefs(context).edit().putStringSet(KEY_PROTECTED_PKGS, current).apply()
    }

    fun getAutoRefreezeMode(context: Context): AutoRefreezeMode {
        val raw = prefs(context).getString(KEY_AUTO_REFREEZE_MODE, AutoRefreezeMode.OFF.name)
        return runCatching { AutoRefreezeMode.valueOf(raw ?: AutoRefreezeMode.OFF.name) }
            .getOrDefault(AutoRefreezeMode.OFF)
    }

    fun setAutoRefreezeMode(context: Context, mode: AutoRefreezeMode) {
        prefs(context).edit().putString(KEY_AUTO_REFREEZE_MODE, mode.name).apply()
    }

    fun getPendingAutoRefreeze(context: Context): Set<String> {
        return prefs(context).getStringSet(KEY_PENDING_REFREEZE_PKGS, emptySet())?.toSet() ?: emptySet()
    }

    fun addPendingAutoRefreeze(context: Context, packageName: String) {
        val cur = getPendingAutoRefreeze(context).toMutableSet()
        cur.add(packageName)
        prefs(context).edit().putStringSet(KEY_PENDING_REFREEZE_PKGS, cur).apply()
    }

    fun clearPendingAutoRefreeze(context: Context) {
        prefs(context).edit().remove(KEY_PENDING_REFREEZE_PKGS).apply()
    }

    fun getQsTileProfileId(context: Context): String? {
        return prefs(context).getString(KEY_QS_TILE_PROFILE, null)
    }

    fun setQsTileProfileId(context: Context, profileId: String?) {
        prefs(context).edit().putString(KEY_QS_TILE_PROFILE, profileId).apply()
    }

    fun saveWidgetMapping(context: Context, appWidgetId: Int, packageName: String, label: String) {
        prefs(context).edit()
            .putString(PREFIX_WIDGET_PKG + appWidgetId, packageName)
            .putString(PREFIX_WIDGET_LABEL + appWidgetId, label)
            .apply()
    }

    fun getWidgetPackage(context: Context, appWidgetId: Int): String? {
        return prefs(context).getString(PREFIX_WIDGET_PKG + appWidgetId, null)
    }

    fun getWidgetLabel(context: Context, appWidgetId: Int): String? {
        return prefs(context).getString(PREFIX_WIDGET_LABEL + appWidgetId, null)
    }

    fun removeWidgetMapping(context: Context, appWidgetId: Int) {
        prefs(context).edit()
            .remove(PREFIX_WIDGET_PKG + appWidgetId)
            .remove(PREFIX_WIDGET_LABEL + appWidgetId)
            .apply()
    }

    fun getWidgetIdsForPackage(context: Context, packageName: String): List<Int> {
        val all = prefs(context).all
        val ids = mutableListOf<Int>()
        for ((key, value) in all) {
            if (key.startsWith(PREFIX_WIDGET_PKG) && value == packageName) {
                key.removePrefix(PREFIX_WIDGET_PKG).toIntOrNull()?.let { ids.add(it) }
            }
        }
        return ids
    }

    data class StoredWidget(
        val appWidgetId: Int,
        val packageName: String,
        val label: String
    )

    fun getAllWidgetMappings(context: Context): List<StoredWidget> {
        val sp = prefs(context)
        val result = mutableListOf<StoredWidget>()
        for ((key, value) in sp.all) {
            if (key.startsWith(PREFIX_WIDGET_PKG) && value is String && value.isNotBlank()) {
                val id = key.removePrefix(PREFIX_WIDGET_PKG).toIntOrNull() ?: continue
                val label = sp.getString(PREFIX_WIDGET_LABEL + id, value) ?: value
                result.add(StoredWidget(id, value, label))
            }
        }
        return result.sortedBy { it.appWidgetId }
    }
}
