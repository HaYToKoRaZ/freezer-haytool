package com.haytool.freezer.core

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.PowerManager
import com.haytool.freezer.data.AutoRefreezeMode
import com.haytool.freezer.data.PrefsStore
import com.haytool.freezer.ui.widget.AppToggleWidgetProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

object AutoRefreezeManager {

    private var registered = false
    private var scheduledJob: Job? = null

    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val appCtx = context.applicationContext
            when (intent.action) {
                Intent.ACTION_SCREEN_OFF -> scheduleRefreeze(appCtx)
                Intent.ACTION_SCREEN_ON -> {
                    scheduledJob?.cancel()
                    scheduledJob = null
                }
            }
        }
    }

    @Synchronized
    fun ensureRegistered(context: Context) {
        if (registered) return
        val appCtx = context.applicationContext
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
        }
        runCatching {
            appCtx.registerReceiver(screenReceiver, filter)
            registered = true
        }
    }

    fun onAppUnfrozenFromWidget(context: Context, packageName: String) {
        val mode = PrefsStore.getAutoRefreezeMode(context)
        if (mode == AutoRefreezeMode.OFF) return
        if (PrefsStore.isProtected(context, packageName)) return
        PrefsStore.addPendingAutoRefreeze(context, packageName)
        ensureRegistered(context)
    }

    private fun scheduleRefreeze(appCtx: Context) {
        val mode = PrefsStore.getAutoRefreezeMode(appCtx)
        if (mode == AutoRefreezeMode.OFF) return
        val pending = PrefsStore.getPendingAutoRefreeze(appCtx)
        if (pending.isEmpty()) return

        scheduledJob?.cancel()
        scheduledJob = CoroutineScope(Dispatchers.IO).launch {
            if (mode.delayMs > 0L) {
                delay(mode.delayMs)
            }
            val pm = appCtx.getSystemService(Context.POWER_SERVICE) as? PowerManager
            if (pm != null && pm.isInteractive) return@launch

            val toFreeze = PrefsStore.getPendingAutoRefreeze(appCtx)
            for (pkg in toFreeze) {
                if (!PrefsStore.isProtected(appCtx, pkg)) {
                    val res = FreezerEngine.setFrozen(appCtx, pkg, freeze = true)
                    if (res.success) {
                        AppToggleWidgetProvider.refreshWidgetsForPackage(appCtx, pkg)
                    }
                }
            }
            PrefsStore.clearPendingAutoRefreeze(appCtx)
        }
    }
}
