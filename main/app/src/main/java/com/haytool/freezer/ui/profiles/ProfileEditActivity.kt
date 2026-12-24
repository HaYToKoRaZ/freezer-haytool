package com.haytool.freezer.ui.profiles

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.haytool.freezer.R
import com.haytool.freezer.data.AppFilter
import com.haytool.freezer.data.AppFilterState
import com.haytool.freezer.data.AppInfo
import com.haytool.freezer.data.AppRepository
import com.haytool.freezer.data.AppTypeFilter
import com.haytool.freezer.databinding.ActivityProfileEditBinding
import com.haytool.freezer.databinding.ItemProfileAppRuleBinding
import com.haytool.freezer.profiles.FreezeProfile
import com.haytool.freezer.profiles.ProfileAction
import com.haytool.freezer.profiles.ProfileIcon
import com.haytool.freezer.profiles.ProfileRepository
import com.haytool.freezer.profiles.ProfileRule
import com.haytool.freezer.ui.widget.ProfileWidgetProvider
import kotlinx.coroutines.launch
import java.util.UUID

class ProfileEditActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileEditBinding
    private var editingId: String? = null
    private var selectedIconKey: String = ProfileIcon.SNOWFLAKE.key
    private var allApps: List<AppInfo> = emptyList()
    private var visibleApps: List<AppInfo> = emptyList()
    private var filterState = AppFilterState()
    private val ruleMap = linkedMapOf<String, ProfileAction>()
    private lateinit var adapter: RulePickerAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileEditBinding.inflate(layoutInflater)
        setContentView(binding.root)
        com.haytool.freezer.ui.SystemBarInsets.apply(binding.root)

        binding.topAppBar.setNavigationOnClickListener { finish() }

        editingId = intent.getStringExtra(EXTRA_PROFILE_ID)
        editingId?.let { id ->
            ProfileRepository.getById(this, id)?.let { existing ->
                binding.etProfileName.setText(existing.name)
                selectedIconKey = existing.iconKey
                existing.rules.forEach { ruleMap[it.packageName] = it.action }
            }
        }

        setupIconChips()

        adapter = RulePickerAdapter()
        binding.rvApps.layoutManager = LinearLayoutManager(this)
        binding.rvApps.adapter = adapter

        binding.etSearch.doAfterTextChanged { text ->
            filterState = filterState.copy(query = text?.toString().orEmpty())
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

        binding.btnSaveProfile.setOnClickListener { saveProfile() }

        loadApps()
    }

    private fun loadApps() {
        lifecycleScope.launch {
            allApps = AppRepository.loadInstalledApps(this@ProfileEditActivity)
            applyFilter()
        }
    }

    private fun applyFilter() {
        visibleApps = AppFilter.apply(allApps, filterState)
        adapter.notifyDataSetChanged()
        updateRuleSummary()
    }

    private fun updateRuleSummary() {
        val f = ruleMap.values.count { it == ProfileAction.FREEZE }
        val u = ruleMap.values.count { it == ProfileAction.UNFREEZE }
        binding.tvRuleSummary.text = getString(R.string.profile_rule_counts, f, u)
    }

    private fun setupIconChips() {
        for (icon in ProfileIcon.entries) {
            val chip = com.google.android.material.chip.Chip(this).apply {
                text = icon.key.replaceFirstChar { it.uppercase() }
                setChipIconResource(icon.drawableRes)
                isCheckable = true
                isChecked = (icon.key == selectedIconKey)
                setOnClickListener { selectedIconKey = icon.key }
            }
            binding.chipGroupProfileIcon.addView(chip)
        }
    }

    private fun saveProfile() {
        val name = binding.etProfileName.text?.toString()?.trim().orEmpty()
        if (name.isBlank()) {
            Toast.makeText(this, R.string.profile_name_required, Toast.LENGTH_SHORT).show()
            return
        }
        val labelByPkg = allApps.associate { it.packageName to it.label }
        val rules = ruleMap.map { (pkg, action) ->
            ProfileRule(pkg, labelByPkg[pkg] ?: pkg, action)
        }
        val profile = FreezeProfile(
            id = editingId ?: UUID.randomUUID().toString(),
            name = name,
            iconKey = selectedIconKey,
            rules = rules
        )
        ProfileRepository.save(this, profile)
        ProfileWidgetProvider.refreshAll(this)
        Toast.makeText(this, getString(R.string.profile_saved, name), Toast.LENGTH_SHORT).show()
        finish()
    }

    private inner class RulePickerAdapter : RecyclerView.Adapter<RulePickerAdapter.VH>() {
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val b = ItemProfileAppRuleBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return VH(b)
        }

        override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(visibleApps[position])

        override fun getItemCount(): Int = visibleApps.size

        inner class VH(private val b: ItemProfileAppRuleBinding) : RecyclerView.ViewHolder(b.root) {
            fun bind(app: AppInfo) {
                b.tvLabel.text = app.label
                b.tvPackage.text = app.packageName
                val icon = AppRepository.getAppIcon(this@ProfileEditActivity, app.packageName)
                if (icon != null) b.ivIcon.setImageDrawable(icon)
                else b.ivIcon.setImageResource(R.drawable.ic_snowflake)

                b.toggleRuleGroup.clearOnButtonCheckedListeners()
                when (ruleMap[app.packageName]) {
                    ProfileAction.FREEZE -> b.toggleRuleGroup.check(R.id.btnRuleFreeze)
                    ProfileAction.UNFREEZE -> b.toggleRuleGroup.check(R.id.btnRuleUnfreeze)
                    null -> b.toggleRuleGroup.check(R.id.btnRuleNone)
                }
                b.toggleRuleGroup.addOnButtonCheckedListener { _, checkedId, isChecked ->
                    if (!isChecked) return@addOnButtonCheckedListener
                    when (checkedId) {
                        R.id.btnRuleFreeze -> ruleMap[app.packageName] = ProfileAction.FREEZE
                        R.id.btnRuleUnfreeze -> ruleMap[app.packageName] = ProfileAction.UNFREEZE
                        else -> ruleMap.remove(app.packageName)
                    }
                    updateRuleSummary()
                }
            }
        }
    }

    companion object {
        const val EXTRA_PROFILE_ID = "extra_profile_id"
    }
}
