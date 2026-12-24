package com.haytool.freezer.ui.settings

import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.chip.Chip
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.haytool.freezer.BuildConfig
import com.haytool.freezer.R
import com.haytool.freezer.core.AutoRefreezeManager
import com.haytool.freezer.core.FreezeBackend
import com.haytool.freezer.core.FreezerEngine
import com.haytool.freezer.data.AutoRefreezeMode
import com.haytool.freezer.data.PrefsStore
import com.haytool.freezer.data.WidgetClickAction
import com.haytool.freezer.data.WidgetStyle
import com.haytool.freezer.databinding.ActivitySettingsBinding
import com.haytool.freezer.i18n.AppLanguage
import com.haytool.freezer.i18n.LocaleManager
import com.haytool.freezer.profiles.ProfileRepository
import com.haytool.freezer.ui.theme.AppThemeMode
import com.haytool.freezer.ui.theme.LauncherIconManager
import com.haytool.freezer.ui.theme.LauncherIconMode
import com.haytool.freezer.ui.theme.ThemeManager
import com.haytool.freezer.ui.widget.AppToggleWidgetProvider
import com.haytool.freezer.ui.widget.IconUtils
import com.haytool.freezer.ui.widget.ProfileWidgetProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import rikka.shizuku.Shizuku

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding

    private val shizukuListener =
        Shizuku.OnRequestPermissionResultListener { reqCode, grantResult ->
            if (reqCode == SHIZUKU_REQ_CODE) {
                val msg = if (grantResult == PackageManager.PERMISSION_GRANTED) {
                    getString(R.string.shizuku_permission_granted)
                } else {
                    getString(R.string.shizuku_permission_denied)
                }
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                refreshBackendStatus()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        com.haytool.freezer.ui.SystemBarInsets.apply(binding.root)

        binding.topAppBar.setNavigationOnClickListener { finish() }
        binding.tvVersionFooter.text = getString(R.string.version_label_format, BuildConfig.VERSION_NAME)

        Shizuku.addRequestPermissionResultListener(shizukuListener)

        setupBackendSection()
        setupThemeSection()
        setupLauncherIconSection()
        setupLanguageSection()
        setupWidgetActionSection()
        setupWidgetStyleSection()
        setupAutomationSection()
        refreshBackendStatus()
    }

    override fun onDestroy() {
        Shizuku.removeRequestPermissionResultListener(shizukuListener)
        super.onDestroy()
    }

    private fun setupBackendSection() {
        binding.btnSelectBackend.setOnClickListener { showBackendPicker() }
        binding.btnTestRoot.setOnClickListener {
            binding.tvRootTestResult.visibility = View.VISIBLE
            binding.tvRootTestResult.text = getString(R.string.root_test_running)
            lifecycleScope.launch {
                val (ok, detail) = FreezerEngine.testRootDetailed()
                binding.tvRootTestResult.text = if (ok) {
                    getString(R.string.root_test_success, detail)
                } else {
                    getString(R.string.root_test_failed, detail)
                }
                refreshBackendStatus()
            }
        }
        binding.btnGrantShizuku.setOnClickListener {
            if (FreezerEngine.isShizukuRunning()) {
                runCatching { Shizuku.requestPermission(SHIZUKU_REQ_CODE) }
            } else {
                Toast.makeText(this, R.string.shizuku_not_running, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun refreshBackendStatus() {
        lifecycleScope.launch {
            val status = withContext(Dispatchers.IO) {
                FreezerEngine.getStatus(this@SettingsActivity, forceRefreshRoot = false)
            }
            binding.tvBackendSummary.text = when (status.resolvedBackend) {
                FreezeBackend.ROOT -> getString(R.string.backend_active_root)
                FreezeBackend.SHIZUKU -> getString(R.string.backend_active_shizuku)
                FreezeBackend.DEVICE_OWNER -> getString(R.string.backend_active_device_owner)
                else -> if (status.shizukuRunning && !status.shizukuGranted) {
                    getString(R.string.backend_shizuku_needs_permission)
                } else {
                    getString(R.string.backend_none_detected)
                }
            }
        }
    }

    private fun showBackendPicker() {
        val backends = arrayOf(
            FreezeBackend.AUTO,
            FreezeBackend.ROOT,
            FreezeBackend.SHIZUKU,
            FreezeBackend.DEVICE_OWNER
        )
        val labels = arrayOf(
            getString(R.string.backend_option_auto),
            getString(R.string.backend_option_root),
            getString(R.string.backend_option_shizuku),
            getString(R.string.backend_option_device_owner)
        )
        val idx = backends.indexOf(PrefsStore.getPreferredBackend(this)).coerceAtLeast(0)
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.dialog_backend_title)
            .setSingleChoiceItems(labels, idx) { d, which ->
                PrefsStore.setPreferredBackend(this, backends[which])
                refreshBackendStatus()
                d.dismiss()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun setupThemeSection() {
        when (PrefsStore.getThemeMode(this)) {
            AppThemeMode.SYSTEM -> binding.chipThemeSystem.isChecked = true
            AppThemeMode.LIGHT -> binding.chipThemeLight.isChecked = true
            AppThemeMode.DARK -> binding.chipThemeDark.isChecked = true
        }
        binding.chipGroupTheme.setOnCheckedStateChangeListener { _, checkedIds ->
            val mode = when (checkedIds.firstOrNull()) {
                R.id.chipThemeLight -> AppThemeMode.LIGHT
                R.id.chipThemeDark -> AppThemeMode.DARK
                else -> AppThemeMode.SYSTEM
            }
            if (mode != PrefsStore.getThemeMode(this)) {
                ThemeManager.setTheme(this, mode)
            }
        }
    }

    private fun setupLauncherIconSection() {
        when (PrefsStore.getLauncherIconMode(this)) {
            LauncherIconMode.AUTO_THEME -> binding.chipIconAuto.isChecked = true
            LauncherIconMode.LIGHT -> binding.chipIconLight.isChecked = true
            LauncherIconMode.DARK -> binding.chipIconDark.isChecked = true
            LauncherIconMode.HHK -> binding.chipIconHhk.isChecked = true
        }
        binding.chipGroupLauncherIcon.setOnCheckedStateChangeListener { _, checkedIds ->
            val mode = when (checkedIds.firstOrNull()) {
                R.id.chipIconLight -> LauncherIconMode.LIGHT
                R.id.chipIconDark -> LauncherIconMode.DARK
                R.id.chipIconHhk -> LauncherIconMode.HHK
                else -> LauncherIconMode.AUTO_THEME
            }
            if (mode != PrefsStore.getLauncherIconMode(this)) {
                LauncherIconManager.setIconMode(this, mode)
                binding.previewWidgetIcon.setImageResource(LauncherIconManager.getActiveIconRes(this))
                Toast.makeText(this, R.string.toast_icon_updated, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupLanguageSection() {
        val current = LocaleManager.getCurrentLanguage()
        for (lang in AppLanguage.entries) {
            val chip = Chip(this).apply {
                text = if (lang == AppLanguage.SYSTEM) getString(R.string.lang_system) else lang.displayLabel
                isCheckable = true
                isChecked = (lang == current)
                setOnClickListener {
                    if (lang != LocaleManager.getCurrentLanguage()) {
                        LocaleManager.applyLanguage(lang)
                    }
                }
            }
            binding.chipGroupLanguage.addView(chip)
        }
    }

    private fun setupWidgetActionSection() {
        when (PrefsStore.getWidgetClickAction(this)) {
            WidgetClickAction.TOGGLE_ONLY -> binding.chipWidgetToggleOnly.isChecked = true
            WidgetClickAction.UNFREEZE_AND_LAUNCH -> binding.chipWidgetUnfreezeLaunch.isChecked = true
        }
        binding.chipGroupWidgetAction.setOnCheckedStateChangeListener { _, checkedIds ->
            val action = when (checkedIds.firstOrNull()) {
                R.id.chipWidgetUnfreezeLaunch -> WidgetClickAction.UNFREEZE_AND_LAUNCH
                else -> WidgetClickAction.TOGGLE_ONLY
            }
            PrefsStore.setWidgetClickAction(this, action)
        }

        binding.switchWidgetFrostEffect.isChecked = PrefsStore.isWidgetFrostEffectEnabled(this)
        binding.switchWidgetFrostEffect.setOnCheckedChangeListener { _, isChecked ->
            PrefsStore.setWidgetFrostEffectEnabled(this, isChecked)
            AppToggleWidgetProvider.refreshAllWidgets(this)
        }
    }

    private fun setupWidgetStyleSection() {
        val style = PrefsStore.getWidgetStyle(this)

        val bgColors = listOf(
            "#000000" to getString(R.string.color_black),
            "#FFFFFF" to getString(R.string.color_white),
            "#0F172A" to getString(R.string.color_slate),
            "#0284C7" to getString(R.string.color_ice),
            "#6D28D9" to getString(R.string.color_purple),
            "#059669" to getString(R.string.color_green)
        )
        for ((hex, label) in bgColors) {
            val chip = createColorChip(label, hex, style.bgColorHex.equals(hex, true)) {
                applyWidgetStyle(PrefsStore.getWidgetStyle(this).copy(bgColorHex = hex))
            }
            binding.chipGroupBgColor.addView(chip)
        }

        val alphas = listOf(0, 20, 40, 60, 80, 100)
        for (a in alphas) {
            val chip = Chip(this).apply {
                text = "$a%"
                isCheckable = true
                isChecked = (style.bgAlphaPercent == a)
                setOnClickListener {
                    applyWidgetStyle(PrefsStore.getWidgetStyle(this@SettingsActivity).copy(bgAlphaPercent = a))
                }
            }
            binding.chipGroupBgAlpha.addView(chip)
        }

        val textColors = listOf(
            "#FFFFFFFF" to getString(R.string.color_white),
            "#FF111111" to getString(R.string.color_black),
            "#FF80DEEA" to getString(R.string.color_ice),
            "#FFFFE082" to getString(R.string.color_yellow),
            "#FFA5D6A7" to getString(R.string.color_green),
            "#FFFF8A80" to getString(R.string.color_coral),
            "#FFF48FB1" to getString(R.string.color_pink),
            "#FFFFAB40" to getString(R.string.color_orange)
        )
        for ((hex, label) in textColors) {
            val chip = createColorChip(label, hex, style.textColorHex.equals(hex, true)) {
                applyWidgetStyle(PrefsStore.getWidgetStyle(this).copy(textColorHex = hex))
            }
            binding.chipGroupTextColor.addView(chip)
        }

        updatePreview(style)
    }

    private fun createColorChip(label: String, hex: String, checked: Boolean, onPick: () -> Unit): Chip {
        return Chip(this).apply {
            text = label
            isCheckable = true
            isChecked = checked
            chipStrokeWidth = 2f
            runCatching {
                chipStrokeColor = ColorStateList.valueOf(Color.parseColor(hex))
            }
            setOnClickListener { onPick() }
        }
    }

    private fun applyWidgetStyle(newStyle: WidgetStyle) {
        PrefsStore.setWidgetStyle(this, newStyle)
        updatePreview(newStyle)
        AppToggleWidgetProvider.refreshAllWidgets(this)
        ProfileWidgetProvider.refreshAll(this)
    }

    private fun updatePreview(style: WidgetStyle) {
        binding.previewWidgetIcon.setImageResource(LauncherIconManager.getActiveIconRes(this))
        binding.previewWidgetBg.setImageBitmap(IconUtils.createRoundedBgBitmap(style.bgColorWithAlpha()))
        binding.previewWidgetLabel.setTextColor(style.textColorInt())
    }

    private fun setupAutomationSection() {
        when (PrefsStore.getAutoRefreezeMode(this)) {
            AutoRefreezeMode.OFF -> binding.chipRefreezeOff.isChecked = true
            AutoRefreezeMode.IMMEDIATE -> binding.chipRefreezeNow.isChecked = true
            AutoRefreezeMode.DELAY_1M -> binding.chipRefreeze1m.isChecked = true
            AutoRefreezeMode.DELAY_5M -> binding.chipRefreeze5m.isChecked = true
        }
        binding.chipGroupAutoRefreeze.setOnCheckedStateChangeListener { _, checkedIds ->
            val mode = when (checkedIds.firstOrNull()) {
                R.id.chipRefreezeNow -> AutoRefreezeMode.IMMEDIATE
                R.id.chipRefreeze1m -> AutoRefreezeMode.DELAY_1M
                R.id.chipRefreeze5m -> AutoRefreezeMode.DELAY_5M
                else -> AutoRefreezeMode.OFF
            }
            PrefsStore.setAutoRefreezeMode(this, mode)
            if (mode != AutoRefreezeMode.OFF) {
                AutoRefreezeManager.ensureRegistered(this)
            }
        }

        refreshQsTileLabel()
        binding.btnSelectQsTileProfile.setOnClickListener { showQsTileProfilePicker() }
    }

    private fun refreshQsTileLabel() {
        val id = PrefsStore.getQsTileProfileId(this)
        val profile = id?.let { ProfileRepository.getById(this, it) }
            ?: ProfileRepository.getAll(this).firstOrNull()
        binding.tvQsTileProfile.text = profile?.name ?: getString(R.string.qs_tile_no_profile)
    }

    private fun showQsTileProfilePicker() {
        val profiles = ProfileRepository.getAll(this)
        if (profiles.isEmpty()) {
            Toast.makeText(this, R.string.qs_tile_no_profile, Toast.LENGTH_SHORT).show()
            return
        }
        val names = profiles.map { it.name }.toTypedArray()
        val curId = PrefsStore.getQsTileProfileId(this)
        val idx = profiles.indexOfFirst { it.id == curId }.coerceAtLeast(0)
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.settings_qs_tile_title)
            .setSingleChoiceItems(names, idx) { d, which ->
                PrefsStore.setQsTileProfileId(this, profiles[which].id)
                refreshQsTileLabel()
                d.dismiss()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    companion object {
        private const val SHIZUKU_REQ_CODE = 4202
    }
}
