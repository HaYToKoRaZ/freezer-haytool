package com.haytool.freezer.ui.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Başka bir uygulama, ADB veya Sistem Ayarları üzerinden herhangi bir uygulama
 * dondurulduğunda ya da açıldığında widget ikonlarını anında canlı günceller.
 */
class PackageStateReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action != Intent.ACTION_PACKAGE_CHANGED &&
            action != Intent.ACTION_PACKAGE_REPLACED &&
            action != Intent.ACTION_PACKAGE_REMOVED
        ) {
            return
        }
        val pkg = intent.data?.schemeSpecificPart ?: return
        if (pkg.isBlank()) return
        AppToggleWidgetProvider.refreshWidgetsForPackage(context.applicationContext, pkg)
    }
}
