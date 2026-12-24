package com.haytool.freezer.ui.theme

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import com.haytool.freezer.data.PrefsStore

enum class AppThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

object ThemeManager {

    fun applySavedTheme(context: Context) {
        applyMode(PrefsStore.getThemeMode(context))
    }

    fun setTheme(context: Context, mode: AppThemeMode) {
        PrefsStore.setThemeMode(context, mode)
        applyMode(mode)
        if (PrefsStore.getLauncherIconMode(context) == LauncherIconMode.AUTO_THEME) {
            LauncherIconManager.applyIconMode(context, LauncherIconMode.AUTO_THEME)
        }
    }

    private fun applyMode(mode: AppThemeMode) {
        val nightMode = when (mode) {
            AppThemeMode.SYSTEM -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            AppThemeMode.LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
            AppThemeMode.DARK -> AppCompatDelegate.MODE_NIGHT_YES
        }
        AppCompatDelegate.setDefaultNightMode(nightMode)
    }
}
