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
import android.widget.RemoteViews
import android.widget.Toast
import com.haytool.freezer.R
import com.haytool.freezer.data.PrefsStore
import com.haytool.freezer.profiles.FreezeProfile
import com.haytool.freezer.profiles.ProfileIcon
import com.haytool.freezer.profiles.ProfileRepository
import com.haytool.freezer.profiles.ProfileRunner
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ProfileWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (id in appWidgetIds) {
            updateWidget(context, appWidgetManager, id)
        }
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        for (id in appWidgetIds) {
            ProfileRepository.removeProfileWidget(context, id)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)

        when (intent.action) {
            ACTION_PROFILE_PIN_CREATED -> {
                val widgetId = intent.getIntExtra(
                    AppWidgetManager.EXTRA_APPWIDGET_ID,
                    AppWidgetManager.INVALID_APPWIDGET_ID
                )
                val profileId = intent.getStringExtra(EXTRA_PROFILE_ID)
                if (widgetId != AppWidgetManager.INVALID_APPWIDGET_ID && !profileId.isNullOrBlank()) {
                    ProfileRepository.saveProfileWidget(context, widgetId, profileId)
                    updateWidget(context, AppWidgetManager.getInstance(context), widgetId)
                }
            }

            ACTION_RUN_PROFILE -> {
                val widgetId = intent.getIntExtra(
                    AppWidgetManager.EXTRA_APPWIDGET_ID,
                    AppWidgetManager.INVALID_APPWIDGET_ID
                )
                val profileId = intent.getStringExtra(EXTRA_PROFILE_ID)
                    ?: if (widgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                        ProfileRepository.getProfileIdForWidget(context, widgetId)
                    } else null
                if (profileId.isNullOrBlank()) return

                val pending = goAsync()
                val appCtx = context.applicationContext
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val profile = ProfileRepository.getById(appCtx, profileId)
                        val msg = if (profile == null) {
                            appCtx.getString(R.string.profile_not_found)
                        } else {
                            val res = ProfileRunner.applyProfile(appCtx, profile)
                            appCtx.getString(
                                R.string.toast_profile_applied,
                                profile.name,
                                res.frozenCount,
                                res.unfrozenCount
                            )
                        }
                        Handler(Looper.getMainLooper()).post {
                            Toast.makeText(appCtx, msg, Toast.LENGTH_SHORT).show()
                        }
                    } finally {
                        pending.finish()
                    }
                }
            }
        }
    }

    companion object {
        const val ACTION_RUN_PROFILE = "com.haytool.freezer.ACTION_RUN_PROFILE"
        const val ACTION_PROFILE_PIN_CREATED = "com.haytool.freezer.ACTION_PROFILE_PIN_CREATED"
        const val EXTRA_PROFILE_ID = "extra_profile_id"

        fun updateWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val profileId = ProfileRepository.getProfileIdForWidget(context, appWidgetId)
            val profile = profileId?.let { ProfileRepository.getById(context, it) }
            val views = RemoteViews(context.packageName, R.layout.widget_profile)

            val style = PrefsStore.getWidgetStyle(context)
            views.setImageViewBitmap(
                R.id.widget_profile_bg_image,
                IconUtils.createRoundedBgBitmap(style.bgColorWithAlpha())
            )
            views.setTextColor(R.id.widget_profile_label, style.textColorInt())

            if (profile == null) {
                views.setTextViewText(R.id.widget_profile_label, context.getString(R.string.profile_widget_select))
                appWidgetManager.updateAppWidget(appWidgetId, views)
                return
            }

            views.setTextViewText(R.id.widget_profile_label, profile.name)
            views.setImageViewResource(
                R.id.widget_profile_icon,
                ProfileIcon.fromKey(profile.iconKey).drawableRes
            )

            val runIntent = Intent(context, ProfileWidgetProvider::class.java).apply {
                action = ACTION_RUN_PROFILE
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                putExtra(EXTRA_PROFILE_ID, profile.id)
            }
            val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            val pi = PendingIntent.getBroadcast(context, appWidgetId + 50000, runIntent, flags)
            views.setOnClickPendingIntent(R.id.widget_profile_root, pi)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        fun refreshAll(context: Context) {
            val mgr = AppWidgetManager.getInstance(context)
            for (id in ProfileRepository.getAllProfileWidgetIds(context)) {
                updateWidget(context, mgr, id)
            }
        }

        fun pinWidgetForProfile(context: Context, profile: FreezeProfile): Boolean {
            val mgr = AppWidgetManager.getInstance(context)
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O || !mgr.isRequestPinAppWidgetSupported) {
                return false
            }
            val provider = ComponentName(context, ProfileWidgetProvider::class.java)
            val cb = Intent(context, ProfileWidgetProvider::class.java).apply {
                action = ACTION_PROFILE_PIN_CREATED
                putExtra(EXTRA_PROFILE_ID, profile.id)
            }
            val flags = PendingIntent.FLAG_UPDATE_CURRENT or
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0
            val pi = PendingIntent.getBroadcast(context, profile.id.hashCode(), cb, flags)
            return mgr.requestPinAppWidget(provider, null, pi)
        }
    }
}
