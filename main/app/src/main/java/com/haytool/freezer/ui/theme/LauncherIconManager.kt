package com.haytool.freezer.ui.theme

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import com.haytool.freezer.R
import com.haytool.freezer.data.PrefsStore

enum class LauncherIconMode {
    AUTO_THEME,
    LIGHT,
    DARK,
    HHK
}

object LauncherIconManager {

    private const val ALIAS_LIGHT = "com.haytool.freezer.MainActivityAliasLight"
    private const val ALIAS_DARK = "com.haytool.freezer.MainActivityAliasDark"
    private const val ALIAS_HHK = "com.haytool.freezer.MainActivityAliasHhk"

    fun applySavedIcon(context: Context) {
        applyIconMode(context, PrefsStore.getLauncherIconMode(context))
    }

    fun setIconMode(context: Context, mode: LauncherIconMode) {
        PrefsStore.setLauncherIconMode(context, mode)
        applyIconMode(context, mode)
    }

    fun applyIconMode(context: Context, mode: LauncherIconMode) {
        val targetAlias = when (mode) {
            LauncherIconMode.LIGHT -> ALIAS_LIGHT
            LauncherIconMode.DARK -> ALIAS_DARK
            LauncherIconMode.HHK -> ALIAS_HHK
            LauncherIconMode.AUTO_THEME -> resolveThemeAlias(context)
        }
        val pm = context.packageManager
        val aliases = listOf(ALIAS_LIGHT, ALIAS_DARK, ALIAS_HHK)
        for (alias in aliases) {
            val comp = ComponentName(context.packageName, alias)
            val desired = if (alias == targetAlias) {
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            } else {
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            }
            if (pm.getComponentEnabledSetting(comp) != desired) {
                pm.setComponentEnabledSetting(comp, desired, PackageManager.DONT_KILL_APP)
            }
        }
    }

    fun getActiveIconRes(context: Context): Int {
        return when (PrefsStore.getLauncherIconMode(context)) {
            LauncherIconMode.LIGHT -> R.mipmap.ic_launcher_light
            LauncherIconMode.DARK -> R.mipmap.ic_launcher_dark
            LauncherIconMode.HHK -> R.drawable.ic_launcher_hayto
            LauncherIconMode.AUTO_THEME -> {
                if (resolveThemeAlias(context) == ALIAS_DARK) R.mipmap.ic_launcher_dark
                else R.mipmap.ic_launcher_light
            }
        }
    }

    private fun resolveThemeAlias(context: Context): String {
        return when (PrefsStore.getThemeMode(context)) {
            AppThemeMode.LIGHT -> ALIAS_LIGHT
            AppThemeMode.DARK -> ALIAS_DARK
            AppThemeMode.SYSTEM -> {
                val nightMask = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
                if (nightMask == Configuration.UI_MODE_NIGHT_YES) ALIAS_DARK else ALIAS_LIGHT
            }
        }
    }
}
