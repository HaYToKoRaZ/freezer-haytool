package com.haytool.freezer.ui

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.haytool.freezer.R
import com.haytool.freezer.data.AppFilter
import com.haytool.freezer.data.AppFilterState
import com.haytool.freezer.data.AppInfo
import com.haytool.freezer.data.AppRepository
import com.haytool.freezer.data.AppTypeFilter
import com.haytool.freezer.data.FreezeStatusFilter
import com.haytool.freezer.data.PrefsStore
import com.haytool.freezer.databinding.ActivityWidgetConfigBinding
import com.haytool.freezer.ui.widget.AppToggleWidgetProvider
import kotlinx.coroutines.launch

class WidgetConfigActivity : AppCompatActivity() {

    private lateinit var binding: ActivityWidgetConfigBinding
    private lateinit var adapter: AppListAdapter

    private var appWidgetId: Int = AppWidgetManager.INVALID_APPWIDGET_ID
    private var allApps: List<AppInfo> = emptyList()
    private var filterState = AppFilterState()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setResult(RESULT_CANCELED)

        appWidgetId = intent?.extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        binding = ActivityWidgetConfigBinding.inflate(layoutInflater)
        setContentView(binding.root)
        SystemBarInsets.apply(binding.root)

        binding.topAppBar.setNavigationOnClickListener { finish() }

        adapter = AppListAdapter(
            pickerMode = true,
            onPrimaryAction = { app -> selectAppForWidget(app) }
        )
        binding.rvApps.layoutManager = LinearLayoutManager(this)
        binding.rvApps.adapter = adapter

        setupFilters()
        loadApps()
    }

    private fun setupFilters() {
        binding.etSearch.doAfterTextChanged { text ->
            filterState = filterState.copy(query = text?.toString().orEmpty())
            applyFilter()
        }

        binding.chipGroupStatus.setOnCheckedStateChangeListener { _, checkedIds ->
            val status = when (checkedIds.firstOrNull()) {
                R.id.chipStatusFrozen -> FreezeStatusFilter.FROZEN
                R.id.chipStatusActive -> FreezeStatusFilter.ACTIVE
                else -> FreezeStatusFilter.ALL
            }
            filterState = filterState.copy(status = status)
            applyFilter()
        }

        binding.chipGroupType.setOnCheckedStateChangeListener { _, checkedIds ->
            val type = when (checkedIds.firstOrNull()) {
                R.id.chipTypeUser -> AppTypeFilter.USER
                R.id.chipTypeSystem -> AppTypeFilter.SYSTEM
                else -> AppTypeFilter.ALL
            }
            filterState = filterState.copy(type = type)
            applyFilter()
        }
    }

    private fun loadApps() {
        binding.progressBar.visibility = View.VISIBLE
        lifecycleScope.launch {
            allApps = AppRepository.loadInstalledApps(this@WidgetConfigActivity)
            binding.progressBar.visibility = View.GONE
            applyFilter()
        }
    }

    private fun applyFilter() {
        val filtered = AppFilter.apply(allApps, filterState)
        adapter.submitList(filtered)
        binding.tvAppCount.text = getString(R.string.app_count_format, filtered.size, allApps.size)
        binding.tvEmptyState.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun selectAppForWidget(app: AppInfo) {
        PrefsStore.saveWidgetMapping(this, appWidgetId, app.packageName, app.label)
        val mgr = AppWidgetManager.getInstance(this)
        AppToggleWidgetProvider.updateWidget(this, mgr, appWidgetId)

        val resultIntent = Intent().apply {
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
        }
        setResult(RESULT_OK, resultIntent)
        finish()
    }
}
