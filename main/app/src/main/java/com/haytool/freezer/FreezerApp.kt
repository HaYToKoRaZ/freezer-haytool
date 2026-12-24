package com.haytool.freezer

import android.app.Application
import com.haytool.freezer.core.AutoRefreezeManager
import com.haytool.freezer.data.AutoRefreezeMode
import com.haytool.freezer.data.PrefsStore
import com.haytool.freezer.ui.theme.LauncherIconManager
import com.haytool.freezer.ui.theme.ThemeManager

class FreezerApp : Application() {
    override fun onCreate() {
        super.onCreate()
        ThemeManager.applySavedTheme(this)
        LauncherIconManager.applySavedIcon(this)
        if (PrefsStore.getAutoRefreezeMode(this) != AutoRefreezeMode.OFF) {
            AutoRefreezeManager.ensureRegistered(this)
        }
    }
}
