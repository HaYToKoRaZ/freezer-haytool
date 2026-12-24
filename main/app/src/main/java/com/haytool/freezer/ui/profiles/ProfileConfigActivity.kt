package com.haytool.freezer.ui.profiles

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.haytool.freezer.R
import com.haytool.freezer.profiles.ProfileRepository
import com.haytool.freezer.ui.widget.ProfileWidgetProvider

class ProfileConfigActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setResult(RESULT_CANCELED)

        val widgetId = intent?.extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        if (widgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        val profiles = ProfileRepository.getAll(this)
        if (profiles.isEmpty()) {
            Toast.makeText(this, R.string.profiles_empty_hint, Toast.LENGTH_LONG).show()
            finish()
            return
        }

        val names = profiles.map { it.name }
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.profile_widget_select)
            .setAdapter(ArrayAdapter(this, android.R.layout.simple_list_item_1, names)) { _, which ->
                val chosen = profiles[which]
                ProfileRepository.saveProfileWidget(this, widgetId, chosen.id)
                ProfileWidgetProvider.updateWidget(this, AppWidgetManager.getInstance(this), widgetId)
                val result = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                setResult(RESULT_OK, result)
                finish()
            }
            .setOnCancelListener { finish() }
            .show()
    }
}
