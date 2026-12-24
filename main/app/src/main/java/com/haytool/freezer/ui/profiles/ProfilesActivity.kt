package com.haytool.freezer.ui.profiles

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.haytool.freezer.R
import com.haytool.freezer.databinding.ActivityProfilesBinding
import com.haytool.freezer.databinding.ItemProfileBinding
import com.haytool.freezer.profiles.FreezeProfile
import com.haytool.freezer.profiles.ProfileAction
import com.haytool.freezer.profiles.ProfileIcon
import com.haytool.freezer.profiles.ProfileRepository
import com.haytool.freezer.profiles.ProfileRunner
import com.haytool.freezer.ui.widget.ProfileWidgetProvider
import kotlinx.coroutines.launch

class ProfilesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfilesBinding
    private val profiles = mutableListOf<FreezeProfile>()
    private lateinit var adapter: ProfilesAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfilesBinding.inflate(layoutInflater)
        setContentView(binding.root)
        com.haytool.freezer.ui.SystemBarInsets.apply(binding.root)

        binding.topAppBar.setNavigationOnClickListener { finish() }

        adapter = ProfilesAdapter()
        binding.rvProfiles.layoutManager = LinearLayoutManager(this)
        binding.rvProfiles.adapter = adapter

        binding.btnSaveCurrentSnapshot.setOnClickListener {
            showSaveSnapshotDialog()
        }

        binding.fabAddProfile.setOnClickListener {
            startActivity(Intent(this, ProfileEditActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        loadProfiles()
    }

    private fun loadProfiles() {
        profiles.clear()
        profiles.addAll(ProfileRepository.getAll(this))
        adapter.notifyDataSetChanged()
        binding.tvEmptyProfiles.visibility = if (profiles.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun showSaveSnapshotDialog() {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val pad = (20 * resources.displayMetrics.density).toInt()
            setPadding(pad, pad / 2, pad, 0)
        }
        val nameInput = EditText(this).apply {
            hint = getString(R.string.profile_name_hint)
            setSingleLine(true)
        }
        container.addView(nameInput)

        var selectedIcon = ProfileIcon.SNOWFLAKE
        val chipGroup = ChipGroup(this).apply {
            isSingleSelection = true
            isSelectionRequired = true
        }
        for (icon in ProfileIcon.entries) {
            val chip = Chip(this).apply {
                text = icon.key.replaceFirstChar { it.uppercase() }
                setChipIconResource(icon.drawableRes)
                isCheckable = true
                isChecked = (icon == selectedIcon)
                setOnClickListener { selectedIcon = icon }
            }
            chipGroup.addView(chip)
        }
        container.addView(chipGroup)

        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.profile_save_current_title)
            .setMessage(R.string.profile_save_current_desc)
            .setView(container)
            .setPositiveButton(R.string.action_save) { _, _ ->
                val name = nameInput.text?.toString()?.trim().orEmpty()
                if (name.isBlank()) {
                    Toast.makeText(this, R.string.profile_name_required, Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                lifecycleScope.launch {
                    val snapshot = ProfileRunner.captureCurrentSnapshot(
                        this@ProfilesActivity,
                        name,
                        selectedIcon.key
                    )
                    ProfileRepository.save(this@ProfilesActivity, snapshot)
                    loadProfiles()
                    Toast.makeText(
                        this@ProfilesActivity,
                        getString(R.string.profile_saved, name),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun runProfile(profile: FreezeProfile) {
        lifecycleScope.launch {
            val res = ProfileRunner.applyProfile(this@ProfilesActivity, profile)
            Toast.makeText(
                this@ProfilesActivity,
                getString(R.string.toast_profile_applied, profile.name, res.frozenCount, res.unfrozenCount),
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun confirmDelete(profile: FreezeProfile) {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.profile_delete_title)
            .setMessage(getString(R.string.profile_delete_msg, profile.name))
            .setPositiveButton(R.string.action_delete) { _, _ ->
                ProfileRepository.delete(this, profile.id)
                ProfileWidgetProvider.refreshAll(this)
                loadProfiles()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private inner class ProfilesAdapter : RecyclerView.Adapter<ProfilesAdapter.VH>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val b = ItemProfileBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return VH(b)
        }

        override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(profiles[position])

        override fun getItemCount(): Int = profiles.size

        inner class VH(private val b: ItemProfileBinding) : RecyclerView.ViewHolder(b.root) {
            fun bind(p: FreezeProfile) {
                val freezeCount = p.rules.count { it.action == ProfileAction.FREEZE }
                val unfreezeCount = p.rules.count { it.action == ProfileAction.UNFREEZE }
                b.ivProfileIcon.setImageResource(ProfileIcon.fromKey(p.iconKey).drawableRes)
                b.tvProfileName.text = p.name
                b.tvProfileSummary.text = getString(R.string.profile_rule_counts, freezeCount, unfreezeCount)

                b.btnRunProfile.setOnClickListener { runProfile(p) }
                b.btnPinProfileWidget.setOnClickListener {
                    val ok = ProfileWidgetProvider.pinWidgetForProfile(this@ProfilesActivity, p)
                    val msg = if (ok) {
                        getString(R.string.toast_widget_pin_requested, p.name)
                    } else {
                        getString(R.string.toast_widget_pin_unsupported)
                    }
                    Toast.makeText(this@ProfilesActivity, msg, Toast.LENGTH_LONG).show()
                }
                b.btnEditProfile.setOnClickListener {
                    val i = Intent(this@ProfilesActivity, ProfileEditActivity::class.java).apply {
                        putExtra(ProfileEditActivity.EXTRA_PROFILE_ID, p.id)
                    }
                    startActivity(i)
                }
                b.btnDeleteProfile.setOnClickListener { confirmDelete(p) }
            }
        }
    }
}
