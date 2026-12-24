package com.haytool.freezer.ui.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.RemoteViews
import android.widget.Toast
import com.haytool.freezer.R
import com.haytool.freezer.core.AutoRefreezeManager
import com.haytool.freezer.core.FreezerEngine
import com.haytool.freezer.data.AppRepository
import com.haytool.freezer.data.PrefsStore
import com.haytool.freezer.data.WidgetClickAction
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AppToggleWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (widgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, widgetId)
        }
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        for (widgetId in appWidgetIds) {
            PrefsStore.removeWidgetMapping(context, widgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)

        when (intent.action) {
            ACTION_PIN_CREATED -> {
                val widgetId = intent.getIntExtra(
                    AppWidgetManager.EXTRA_APPWIDGET_ID,
                    AppWidgetManager.INVALID_APPWIDGET_ID
                )
                val pkg = intent.getStringExtra(EXTRA_PACKAGE_NAME)
                val label = intent.getStringExtra(EXTRA_APP_LABEL)
                if (widgetId != AppWidgetManager.INVALID_APPWIDGET_ID && !pkg.isNullOrBlank()) {
                    val resolvedLabel = label ?: AppRepository.getAppLabel(context, pkg)
                    PrefsStore.saveWidgetMapping(context, widgetId, pkg, resolvedLabel)
                    val mgr = AppWidgetManager.getInstance(context)
                    updateWidget(context, mgr, widgetId)

                    val confirm = Intent(ACTION_WIDGET_PIN_CONFIRMED).apply {
                        setPackage(context.packageName)
                        putExtra(EXTRA_PACKAGE_NAME, pkg)
                        putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                    }
                    context.sendBroadcast(confirm)
                }
            }

            ACTION_TOGGLE_APP -> {
                val widgetId = intent.getIntExtra(
                    AppWidgetManager.EXTRA_APPWIDGET_ID,
                    AppWidgetManager.INVALID_APPWIDGET_ID
                )
                val pkg = intent.getStringExtra(EXTRA_PACKAGE_NAME)
                    ?: if (widgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                        PrefsStore.getWidgetPackage(context, widgetId)
                    } else null

                if (pkg.isNullOrBlank()) return

                val pendingResult = goAsync()
                val appContext = context.applicationContext
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val result = FreezerEngine.toggleApp(appContext, pkg)
                        refreshWidgetsForPackage(appContext, pkg)

                        if (result.success && !result.newFrozenState) {
                            AutoRefreezeManager.onAppUnfrozenFromWidget(appContext, pkg)
                        }

                        val shouldLaunch = result.success &&
                            !result.newFrozenState &&
                            PrefsStore.getWidgetClickAction(appContext) == WidgetClickAction.UNFREEZE_AND_LAUNCH

                        if (shouldLaunch) {
                            Handler(Looper.getMainLooper()).post {
                                val launchIntent = appContext.packageManager.getLaunchIntentForPackage(pkg)
                                if (launchIntent != null) {
                                    launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    runCatching { appContext.startActivity(launchIntent) }
                                }
                            }
                        }
                        val label = PrefsStore.getWidgetLabel(appContext, widgetId)
                            ?: AppRepository.getAppLabel(appContext, pkg)
                        val msg = if (result.success) {
                            if (result.newFrozenState) {
                                appContext.getString(R.string.toast_app_frozen, label)
                            } else {
                                appContext.getString(R.string.toast_app_unfrozen, label)
                            }
                        } else if (result.errorMessage == "NO_BACKEND") {
                            appContext.getString(R.string.error_no_backend)
                        } else {
                            appContext.getString(
                                R.string.toast_action_failed,
                                result.errorMessage ?: ""
                            )
                        }
                        Handler(Looper.getMainLooper()).post {
                            Toast.makeText(appContext, msg, Toast.LENGTH_SHORT).show()
                        }
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
        }
    }

    companion object {
        const val ACTION_TOGGLE_APP = "com.haytool.freezer.ACTION_TOGGLE_APP"
        const val ACTION_PIN_CREATED = "com.haytool.freezer.ACTION_PIN_CREATED"
        const val ACTION_WIDGET_PIN_CONFIRMED = "com.haytool.freezer.ACTION_WIDGET_PIN_CONFIRMED"
        const val EXTRA_PACKAGE_NAME = "extra_package_name"
        const val EXTRA_APP_LABEL = "extra_app_label"

        fun updateWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val pkg = PrefsStore.getWidgetPackage(context, appWidgetId)
            val views = RemoteViews(context.packageName, R.layout.widget_app_toggle)
            val style = PrefsStore.getWidgetStyle(context)
            views.setImageViewBitmap(
                R.id.widget_bg_image,
                IconUtils.createRoundedBgBitmap(style.bgColorWithAlpha())
            )
            views.setTextColor(R.id.widget_app_label, style.textColorInt())

            if (pkg.isNullOrBlank()) {
                views.setTextViewText(R.id.widget_app_label, context.getString(R.string.widget_unconfigured))
                views.setViewVisibility(R.id.widget_frozen_badge, View.GONE)
                appWidgetManager.updateAppWidget(appWidgetId, views)
                return
            }

            val label = PrefsStore.getWidgetLabel(context, appWidgetId)
                ?: AppRepository.getAppLabel(context, pkg)
            val isFrozen = AppRepository.isAppFrozen(context, pkg)
            val applyFrost = isFrozen && PrefsStore.isWidgetFrostEffectEnabled(context)

            views.setTextViewText(R.id.widget_app_label, label)
            views.setViewVisibility(
                R.id.widget_frozen_badge,
                if (applyFrost) View.VISIBLE else View.GONE
            )

            val iconDrawable = AppRepository.getAppIcon(context, pkg)
            if (iconDrawable != null) {
                val bmp = IconUtils.drawableToBitmap(iconDrawable, sizePx = 128, frozen = applyFrost)
                views.setImageViewBitmap(R.id.widget_app_icon, bmp)
            } else {
                views.setImageViewResource(R.id.widget_app_icon, R.drawable.ic_snowflake)
            }

            val toggleIntent = Intent(context, AppToggleWidgetProvider::class.java).apply {
                action = ACTION_TOGGLE_APP
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                putExtra(EXTRA_PACKAGE_NAME, pkg)
            }
            val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            val pendingIntent = PendingIntent.getBroadcast(context, appWidgetId, toggleIntent, flags)
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        fun refreshWidgetsForPackage(context: Context, packageName: String) {
            val mgr = AppWidgetManager.getInstance(context)
            val ids = PrefsStore.getWidgetIdsForPackage(context, packageName)
            for (id in ids) {
                updateWidget(context, mgr, id)
            }
        }

        fun refreshAllWidgets(context: Context) {
            val mgr = AppWidgetManager.getInstance(context)
            val ids = mgr.getAppWidgetIds(ComponentName(context, AppToggleWidgetProvider::class.java))
            for (id in ids) {
                updateWidget(context, mgr, id)
            }
        }

        fun pinWidgetForApp(context: Context, packageName: String, label: String): Boolean {
            val mgr = AppWidgetManager.getInstance(context)
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O || !mgr.isRequestPinAppWidgetSupported) {
                return false
            }
            val provider = ComponentName(context, AppToggleWidgetProvider::class.java)
            val callbackIntent = Intent(context, AppToggleWidgetProvider::class.java).apply {
                action = ACTION_PIN_CREATED
                putExtra(EXTRA_PACKAGE_NAME, packageName)
                putExtra(EXTRA_APP_LABEL, label)
            }
            val flags = PendingIntent.FLAG_UPDATE_CURRENT or
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0
            val successCallback = PendingIntent.getBroadcast(
                context,
                packageName.hashCode(),
                callbackIntent,
                flags
            )
            return mgr.requestPinAppWidget(provider, null, successCallback)
        }
    }
}
