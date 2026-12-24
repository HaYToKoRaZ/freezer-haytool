package com.haytool.freezer.ui.backup

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.haytool.freezer.R
import com.haytool.freezer.backup.BackupManager
import com.haytool.freezer.backup.BackupPayload
import com.haytool.freezer.core.FreezerEngine
import com.haytool.freezer.data.AppRepository
import com.haytool.freezer.databinding.ActivityBackupRestoreBinding
import com.haytool.freezer.profiles.ProfileRepository
import com.haytool.freezer.ui.widget.AppToggleWidgetProvider
import com.haytool.freezer.ui.widget.ProfileWidgetProvider
import kotlinx.coroutines.launch

class BackupRestoreActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBackupRestoreBinding
    private lateinit var adapter: BackupRestoreAdapter

    private val restoreItems = mutableListOf<RestoreWidgetItem>()
    private var loadedPayload: BackupPayload? = null
    private var activeQueue: MutableList<Int> = mutableListOf()
    private var currentQueuePosition = -1

    private val exportLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@registerForActivityResult
        lifecycleScope.launch {
            runCatching { BackupManager.exportToUri(this@BackupRestoreActivity, uri) }
                .onSuccess { payload ->
                    Toast.makeText(
                        this@BackupRestoreActivity,
                        getString(
                            R.string.backup_export_success,
                            payload.widgets.size,
                            payload.frozenPackages.size
                        ),
                        Toast.LENGTH_LONG
                    ).show()
                    refreshSummary()
                }
                .onFailure { err ->
                    Toast.makeText(
                        this@BackupRestoreActivity,
                        getString(R.string.backup_error, err.message ?: ""),
                        Toast.LENGTH_LONG
                    ).show()
                }
        }
    }

    private val importLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@registerForActivityResult
        lifecycleScope.launch {
            runCatching { BackupManager.importFromUri(this@BackupRestoreActivity, uri) }
                .onSuccess { payload -> onPayloadLoaded(payload) }
                .onFailure { err ->
                    Toast.makeText(
                        this@BackupRestoreActivity,
                        getString(R.string.backup_error, err.message ?: ""),
                        Toast.LENGTH_LONG
                    ).show()
                }
        }
    }

    private val pinConfirmedReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action != AppToggleWidgetProvider.ACTION_WIDGET_PIN_CONFIRMED) return
            val pkg = intent.getStringExtra(AppToggleWidgetProvider.EXTRA_PACKAGE_NAME) ?: return
            if (currentQueuePosition in activeQueue.indices) {
                val itemIdx = activeQueue[currentQueuePosition]
                val item = restoreItems.getOrNull(itemIdx)
                if (item != null && item.packageName == pkg) {
                    item.status = RestoreItemStatus.ADDED
                    item.selected = false
                    adapter.notifyItemChanged(itemIdx)
                    advanceWidgetQueue()
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBackupRestoreBinding.inflate(layoutInflater)
        setContentView(binding.root)
        com.haytool.freezer.ui.SystemBarInsets.apply(binding.root)

        binding.topAppBar.setNavigationOnClickListener { finish() }

        adapter = BackupRestoreAdapter(restoreItems) { updateRestoreButtons() }
        binding.rvBackupWidgets.layoutManager = LinearLayoutManager(this)
        binding.rvBackupWidgets.adapter = adapter

        binding.btnExportBackup.setOnClickListener {
            exportLauncher.launch(BackupManager.defaultBackupFileName())
        }

        binding.btnImportBackup.setOnClickListener {
            importLauncher.launch(arrayOf("application/json", "*/*"))
        }

        binding.btnStartBatchWidgets.setOnClickListener {
            startBatchWidgetRestore()
        }

        binding.btnNextOrSkipWidget.setOnClickListener {
            advanceWidgetQueue()
        }

        binding.btnRestoreFrozenApps.setOnClickListener {
            restoreFrozenPackages()
        }

        ContextCompat.registerReceiver(
            this,
            pinConfirmedReceiver,
            IntentFilter(AppToggleWidgetProvider.ACTION_WIDGET_PIN_CONFIRMED),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )

        refreshSummary()
    }

    override fun onDestroy() {
        runCatching { unregisterReceiver(pinConfirmedReceiver) }
        super.onDestroy()
    }

    private fun refreshSummary() {
        lifecycleScope.launch {
            val current = BackupManager.collectCurrentPayload(this@BackupRestoreActivity)
            binding.tvCurrentSummary.text = getString(
                R.string.backup_current_summary,
                current.widgets.size,
                current.frozenPackages.size
            )
        }
    }

    private fun onPayloadLoaded(payload: BackupPayload) {
        loadedPayload = payload
        if (payload.profiles.isNotEmpty()) {
            payload.profiles.forEach { ProfileRepository.save(this, it) }
            ProfileWidgetProvider.refreshAll(this)
        }
        lifecycleScope.launch {
            val installedPkgs = AppRepository.loadInstalledApps(this@BackupRestoreActivity)
                .map { it.packageName }
                .toSet()

            val mapped = payload.widgets.map { entry ->
                val installed = entry.packageName in installedPkgs
                RestoreWidgetItem(
                    packageName = entry.packageName,
                    label = entry.label,
                    isInstalled = installed,
                    selected = installed,
                    status = if (installed) RestoreItemStatus.PENDING else RestoreItemStatus.NOT_INSTALLED
                )
            }

            adapter.replaceAll(mapped)
            binding.cardRestoreSection.visibility = View.VISIBLE
            binding.tvLoadedInfo.text = getString(
                R.string.backup_loaded_info,
                payload.widgets.size,
                payload.frozenPackages.size,
                payload.exportedAtIso
            )
            binding.btnRestoreFrozenApps.visibility =
                if (payload.frozenPackages.isNotEmpty()) View.VISIBLE else View.GONE
            binding.btnNextOrSkipWidget.visibility = View.GONE
            activeQueue.clear()
            currentQueuePosition = -1
            updateRestoreButtons()
        }
    }

    private fun updateRestoreButtons() {
        val selectedCount = restoreItems.count { it.selected && it.isInstalled && it.status != RestoreItemStatus.ADDED }
        binding.btnStartBatchWidgets.isEnabled = selectedCount > 0
        binding.btnStartBatchWidgets.text = getString(R.string.backup_start_batch_widgets, selectedCount)
    }

    private fun startBatchWidgetRestore() {
        activeQueue = restoreItems.indices
            .filter { idx ->
                val item = restoreItems[idx]
                item.selected && item.isInstalled && item.status != RestoreItemStatus.ADDED
            }
            .toMutableList()

        if (activeQueue.isEmpty()) return
        currentQueuePosition = -1
        binding.btnNextOrSkipWidget.visibility = View.VISIBLE
        advanceWidgetQueue()
    }

    private fun advanceWidgetQueue() {
        currentQueuePosition++
        if (currentQueuePosition >= activeQueue.size) {
            binding.btnNextOrSkipWidget.visibility = View.GONE
            binding.tvQueueProgress.text = getString(R.string.backup_batch_done)
            updateRestoreButtons()
            refreshSummary()
            Toast.makeText(this, R.string.backup_batch_done, Toast.LENGTH_SHORT).show()
            return
        }

        val itemIdx = activeQueue[currentQueuePosition]
        val item = restoreItems[itemIdx]
        item.status = RestoreItemStatus.PINNING
        adapter.notifyItemChanged(itemIdx)

        binding.tvQueueProgress.text = getString(
            R.string.backup_batch_progress,
            currentQueuePosition + 1,
            activeQueue.size,
            item.label
        )

        val ok = AppToggleWidgetProvider.pinWidgetForApp(this, item.packageName, item.label)
        if (!ok) {
            binding.btnNextOrSkipWidget.visibility = View.GONE
            Toast.makeText(this, R.string.toast_widget_pin_unsupported, Toast.LENGTH_LONG).show()
        }
    }

    private fun restoreFrozenPackages() {
        val pkgs = loadedPayload?.frozenPackages.orEmpty()
        if (pkgs.isEmpty()) return

        binding.btnRestoreFrozenApps.isEnabled = false
        lifecycleScope.launch {
            var successCount = 0
            for (pkg in pkgs) {
                val res = FreezerEngine.setFrozen(this@BackupRestoreActivity, pkg, freeze = true)
                if (res.success) {
                    successCount++
                    AppToggleWidgetProvider.refreshWidgetsForPackage(this@BackupRestoreActivity, pkg)
                }
            }
            binding.btnRestoreFrozenApps.isEnabled = true
            Toast.makeText(
                this@BackupRestoreActivity,
                getString(R.string.backup_frozen_restored, successCount, pkgs.size),
                Toast.LENGTH_LONG
            ).show()
            refreshSummary()
        }
    }
}
