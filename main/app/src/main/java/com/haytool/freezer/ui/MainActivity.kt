package com.haytool.freezer.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.PopupMenu
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.haytool.freezer.BuildConfig
import com.haytool.freezer.R
import com.haytool.freezer.core.FreezerEngine
import com.haytool.freezer.data.AppFilter
import com.haytool.freezer.data.AppFilterState
import com.haytool.freezer.data.AppInfo
import com.haytool.freezer.data.AppRepository
import com.haytool.freezer.data.AppSortOrder
import com.haytool.freezer.data.AppTypeFilter
import com.haytool.freezer.data.FreezeStatusFilter
import com.haytool.freezer.data.PrefsStore
import com.haytool.freezer.databinding.ActivityMainBinding
import com.haytool.freezer.ui.about.AboutActivity
import com.haytool.freezer.ui.backup.BackupRestoreActivity
import com.haytool.freezer.ui.profiles.ProfilesActivity
import com.haytool.freezer.ui.settings.SettingsActivity
import com.haytool.freezer.ui.theme.LauncherIconManager
import com.haytool.freezer.ui.widget.AppToggleWidgetProvider
import com.haytool.freezer.updater.UpdateChecker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import rikka.shizuku.Shizuku
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: AppListAdapter

    private var allApps: List<AppInfo> = emptyList()
    private var currentFiltered: List<AppInfo> = emptyList()
    private var filterState = AppFilterState()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        SystemBarInsets.apply(binding.root)

        // Son bırakılan filtre ve sıralamayı geri yükle
        filterState = PrefsStore.getSavedFilterState(this)

        setupToolbar()
        setupRecyclerView()
        setupMultiSelectBar()
        setupFilters()
        setupQuickScroll()
        loadApps()
        checkFirstLaunchBackendPermission()
    }

    private fun checkFirstLaunchBackendPermission() {
        lifecycleScope.launch {
            val status = withContext(Dispatchers.IO) {
                FreezerEngine.getStatus(this@MainActivity, forceRefreshRoot = true)
            }
            if (status.resolvedBackend == null && status.shizukuRunning && !status.shizukuGranted) {
                runCatching { Shizuku.requestPermission(SHIZUKU_REQ_CODE) }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        binding.ivToolbarLogo.setImageResource(LauncherIconManager.getActiveIconRes(this))
        if (allApps.isNotEmpty()) loadApps()
    }

    private fun setupToolbar() {
        binding.ivToolbarLogo.setImageResource(LauncherIconManager.getActiveIconRes(this))
        binding.tvVersionBadge.text = "v${BuildConfig.VERSION_NAME}"
        binding.topAppBar.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.menu_profiles -> {
                    startActivity(Intent(this, ProfilesActivity::class.java))
                    true
                }
                R.id.menu_backup -> {
                    startActivity(Intent(this, BackupRestoreActivity::class.java))
                    true
                }
                R.id.menu_settings -> {
                    startActivity(Intent(this, SettingsActivity::class.java))
                    true
                }
                R.id.menu_check_updates -> {
                    checkForUpdates()
                    true
                }
                R.id.menu_about -> {
                    startActivity(Intent(this, AboutActivity::class.java))
                    true
                }
                R.id.menu_refresh -> {
                    loadApps()
                    true
                }
                else -> false
            }
        }
    }

    private fun setupRecyclerView() {
        adapter = AppListAdapter(
            pickerMode = false,
            onPrimaryAction = { app -> toggleApp(app) },
            onMoreOptions = { app, anchor -> showAppOptionsMenu(app, anchor) },
            onSelectionChanged = { count ->
                binding.multiSelectBar.visibility = if (count > 0) View.VISIBLE else View.GONE
                binding.tvSelectionCount.text = getString(R.string.multiselect_count, count)
            }
        )
        binding.rvApps.layoutManager = LinearLayoutManager(this)
        binding.rvApps.adapter = adapter
        binding.swipeRefresh.setOnRefreshListener { loadApps() }
    }

    private fun setupMultiSelectBar() {
        binding.btnCancelMultiSelect.setOnClickListener { adapter.clearSelection() }
        binding.btnBatchFreeze.setOnClickListener { runBatchAction(freeze = true) }
        binding.btnBatchUnfreeze.setOnClickListener { runBatchAction(freeze = false) }
    }

    private fun runBatchAction(freeze: Boolean) {
        val pkgs = adapter.getSelectedPackages()
        if (pkgs.isEmpty()) return
        adapter.clearSelection()
        lifecycleScope.launch {
            var okCount = 0
            var protectedSkipped = 0
            for (pkg in pkgs) {
                val res = FreezerEngine.setFrozen(this@MainActivity, pkg, freeze)
                if (res.success) {
                    okCount++
                    AppToggleWidgetProvider.refreshWidgetsForPackage(this@MainActivity, pkg)
                } else if (res.errorMessage == "PROTECTED") {
                    protectedSkipped++
                }
            }
            loadApps()
            val msg = if (protectedSkipped > 0) {
                getString(R.string.toast_batch_done_protected, okCount, protectedSkipped)
            } else {
                getString(R.string.toast_batch_done, okCount)
            }
            Toast.makeText(this@MainActivity, msg, Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupQuickScroll() {
        binding.fabScrollTop.setOnClickListener {
            binding.rvApps.smoothScrollToPosition(0)
        }
        binding.fabScrollBottom.setOnClickListener {
            val last = (adapter.itemCount - 1).coerceAtLeast(0)
            binding.rvApps.smoothScrollToPosition(last)
        }
        binding.alphabetIndex.onLetterSelected = { letter ->
            val idx = if (letter == "#") {
                0
            } else {
                currentFiltered.indexOfFirst {
                    it.label.trim().uppercase(Locale.getDefault()).startsWith(letter)
                }
            }
            if (idx >= 0) {
                (binding.rvApps.layoutManager as? LinearLayoutManager)
                    ?.scrollToPositionWithOffset(idx, 0)
            }
        }
    }

    private fun setupFilters() {
        binding.etSearch.doAfterTextChanged { text ->
            filterState = filterState.copy(query = text?.toString().orEmpty())
            applyFilter()
        }

        binding.btnFilterStatus.setOnClickListener { anchor ->
            val popup = PopupMenu(this, anchor)
            popup.menu.add(0, 0, 0, R.string.filter_all)
            popup.menu.add(0, 1, 1, R.string.filter_frozen)
            popup.menu.add(0, 2, 2, R.string.filter_active)
            popup.setOnMenuItemClickListener { item ->
                val status = when (item.itemId) {
                    1 -> FreezeStatusFilter.FROZEN
                    2 -> FreezeStatusFilter.ACTIVE
                    else -> FreezeStatusFilter.ALL
                }
                filterState = filterState.copy(status = status)
                PrefsStore.saveFilterState(this, filterState)
                updateFilterButtons()
                applyFilter()
                true
            }
            popup.show()
        }

        binding.btnFilterType.setOnClickListener { anchor ->
            val popup = PopupMenu(this, anchor)
            popup.menu.add(0, 0, 0, R.string.filter_type_all)
            popup.menu.add(0, 1, 1, R.string.filter_type_user)
            popup.menu.add(0, 2, 2, R.string.filter_type_system)
            popup.setOnMenuItemClickListener { item ->
                val type = when (item.itemId) {
                    1 -> AppTypeFilter.USER
                    2 -> AppTypeFilter.SYSTEM
                    else -> AppTypeFilter.ALL
                }
                filterState = filterState.copy(type = type)
                PrefsStore.saveFilterState(this, filterState)
                updateFilterButtons()
                applyFilter()
                true
            }
            popup.show()
        }

        binding.btnFilterSort.setOnClickListener { anchor ->
            val popup = PopupMenu(this, anchor)
            popup.menu.add(0, 0, 0, R.string.sort_frozen_first)
            popup.menu.add(0, 1, 1, R.string.sort_name_asc)
            popup.menu.add(0, 2, 2, R.string.sort_install_newest)
            popup.menu.add(0, 3, 3, R.string.sort_size_desc)
            popup.setOnMenuItemClickListener { item ->
                val sort = when (item.itemId) {
                    1 -> AppSortOrder.NAME_ASC
                    2 -> AppSortOrder.INSTALL_NEWEST
                    3 -> AppSortOrder.SIZE_DESC
                    else -> AppSortOrder.FROZEN_FIRST
                }
                filterState = filterState.copy(sort = sort)
                PrefsStore.saveFilterState(this, filterState)
                updateFilterButtons()
                applyFilter()
                true
            }
            popup.show()
        }

        updateFilterButtons()
    }

    private fun updateFilterButtons() {
        binding.btnFilterStatus.text = when (filterState.status) {
            FreezeStatusFilter.ALL -> ""
            FreezeStatusFilter.FROZEN -> getString(R.string.filter_frozen)
            FreezeStatusFilter.ACTIVE -> getString(R.string.filter_active)
        }
        binding.btnFilterType.text = when (filterState.type) {
            AppTypeFilter.ALL -> ""
            AppTypeFilter.USER -> getString(R.string.filter_type_user)
            AppTypeFilter.SYSTEM -> getString(R.string.filter_type_system)
        }
        binding.btnFilterType.setIconResource(
            when (filterState.type) {
                AppTypeFilter.USER -> R.drawable.ic_filter_user
                AppTypeFilter.SYSTEM -> R.drawable.ic_filter_system
                AppTypeFilter.ALL -> R.drawable.ic_apps_grid
            }
        )
        binding.btnFilterSort.text = when (filterState.sort) {
            AppSortOrder.FROZEN_FIRST -> getString(R.string.sort_frozen_first)
            AppSortOrder.NAME_ASC -> getString(R.string.sort_name_asc)
            AppSortOrder.INSTALL_NEWEST -> getString(R.string.sort_install_newest)
            AppSortOrder.SIZE_DESC -> getString(R.string.sort_size_desc)
        }
        binding.alphabetIndex.visibility =
            if (filterState.sort == AppSortOrder.NAME_ASC) View.VISIBLE else View.GONE
    }

    private fun loadApps() {
        binding.swipeRefresh.isRefreshing = true
        lifecycleScope.launch {
            allApps = AppRepository.loadInstalledApps(this@MainActivity)
            applyFilter()
            binding.swipeRefresh.isRefreshing = false
        }
    }

    private fun applyFilter() {
        currentFiltered = AppFilter.apply(allApps, filterState)
        adapter.submitList(currentFiltered)
        binding.tvAppCount.text = getString(R.string.app_count_format, currentFiltered.size, allApps.size)
        binding.tvEmptyState.visibility = if (currentFiltered.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun toggleApp(app: AppInfo) {
        lifecycleScope.launch {
            val targetFreeze = !app.isFrozen
            val result = FreezerEngine.setFrozen(this@MainActivity, app.packageName, targetFreeze)
            if (result.success) {
                allApps = allApps.map {
                    if (it.packageName == app.packageName) it.copy(isFrozen = result.newFrozenState) else it
                }
                applyFilter()
                AppToggleWidgetProvider.refreshWidgetsForPackage(this@MainActivity, app.packageName)

                val msg = if (result.newFrozenState) {
                    getString(R.string.toast_app_frozen, app.label)
                } else {
                    getString(R.string.toast_app_unfrozen, app.label)
                }
                Toast.makeText(this@MainActivity, msg, Toast.LENGTH_SHORT).show()
            } else {
                val msg = when (result.errorMessage) {
                    "NO_BACKEND" -> getString(R.string.error_no_backend)
                    "PROTECTED" -> getString(R.string.error_app_protected, app.label)
                    else -> getString(R.string.toast_action_failed, result.errorMessage ?: "")
                }
                Toast.makeText(this@MainActivity, msg, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun showAppOptionsMenu(app: AppInfo, anchor: View) {
        val popup = PopupMenu(this, anchor)
        popup.menuInflater.inflate(R.menu.menu_app_item, popup.menu)
        popup.menu.findItem(R.id.action_item_toggle)?.title = if (app.isFrozen) {
            getString(R.string.action_unfreeze)
        } else {
            getString(R.string.action_freeze)
        }
        val isProt = PrefsStore.isProtected(this, app.packageName)
        popup.menu.findItem(R.id.action_item_protect)?.title = if (isProt) {
            getString(R.string.action_unprotect_app)
        } else {
            getString(R.string.action_protect_app)
        }

        popup.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_item_toggle -> {
                    toggleApp(app)
                    true
                }
                R.id.action_item_create_widget -> {
                    val pinned = AppToggleWidgetProvider.pinWidgetForApp(
                        this,
                        app.packageName,
                        app.label
                    )
                    val msg = if (pinned) {
                        getString(R.string.toast_widget_pin_requested, app.label)
                    } else {
                        getString(R.string.toast_widget_pin_unsupported)
                    }
                    Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
                    true
                }
                R.id.action_item_protect -> {
                    PrefsStore.setProtected(this, app.packageName, !isProt)
                    adapter.notifyDataSetChanged()
                    val msg = if (!isProt) {
                        getString(R.string.toast_app_protected, app.label)
                    } else {
                        getString(R.string.toast_app_unprotected, app.label)
                    }
                    Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                    true
                }
                R.id.action_item_open_store -> {
                    openInStore(app.packageName)
                    true
                }
                R.id.action_item_app_info -> {
                    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = Uri.fromParts("package", app.packageName, null)
                    }
                    startActivity(intent)
                    true
                }
                else -> false
            }
        }
        popup.show()
    }

    private fun checkForUpdates() {
        Toast.makeText(this, R.string.update_checking, Toast.LENGTH_SHORT).show()
        lifecycleScope.launch {
            val res = UpdateChecker.checkLatest(BuildConfig.VERSION_NAME)
            when {
                !res.success -> {
                    Toast.makeText(
                        this@MainActivity,
                        getString(R.string.update_check_failed, res.errorMessage ?: ""),
                        Toast.LENGTH_LONG
                    ).show()
                }
                res.hasUpdate -> {
                    MaterialAlertDialogBuilder(this@MainActivity)
                        .setTitle(R.string.update_available_title)
                        .setMessage(
                            getString(
                                R.string.update_available_msg,
                                BuildConfig.VERSION_NAME,
                                res.latestVersion
                            )
                        )
                        .setPositiveButton(R.string.update_download_btn) { _, _ ->
                            runCatching {
                                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(res.releaseUrl)))
                            }
                        }
                        .setNegativeButton(android.R.string.cancel, null)
                        .show()
                }
                else -> {
                    Toast.makeText(
                        this@MainActivity,
                        getString(R.string.update_up_to_date, BuildConfig.VERSION_NAME),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun openInStore(packageName: String) {
        val marketIntent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$packageName"))
        runCatching { startActivity(marketIntent) }.onFailure {
            val webIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://play.google.com/store/apps/details?id=$packageName")
            )
            runCatching { startActivity(webIntent) }
        }
    }

    companion object {
        private const val SHIZUKU_REQ_CODE = 4201
    }
}
