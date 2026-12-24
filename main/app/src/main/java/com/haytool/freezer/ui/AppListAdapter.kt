package com.haytool.freezer.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.haytool.freezer.R
import com.haytool.freezer.data.AppInfo
import com.haytool.freezer.data.AppRepository
import com.haytool.freezer.data.PrefsStore
import com.haytool.freezer.databinding.ItemAppBinding
import java.util.Locale

class AppListAdapter(
    private val pickerMode: Boolean,
    private val onPrimaryAction: (AppInfo) -> Unit,
    private val onMoreOptions: ((AppInfo, View) -> Unit)? = null,
    private val onSelectionChanged: ((Int) -> Unit)? = null
) : ListAdapter<AppInfo, AppListAdapter.AppViewHolder>(DiffCallback) {

    var multiSelectMode: Boolean = false
        private set

    private val selectedPackages = linkedSetOf<String>()

    fun getSelectedPackages(): Set<String> = selectedPackages.toSet()

    fun clearSelection() {
        multiSelectMode = false
        selectedPackages.clear()
        notifyDataSetChanged()
        onSelectionChanged?.invoke(0)
    }

    private fun toggleSelection(pkg: String) {
        if (pkg in selectedPackages) selectedPackages.remove(pkg) else selectedPackages.add(pkg)
        if (selectedPackages.isEmpty()) multiSelectMode = false
        notifyDataSetChanged()
        onSelectionChanged?.invoke(selectedPackages.size)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AppViewHolder {
        val binding = ItemAppBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return AppViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AppViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class AppViewHolder(
        private val binding: ItemAppBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(app: AppInfo) {
            val ctx = binding.root.context
            binding.tvAppLabel.text = app.label
            binding.tvPackageName.text = app.packageName

            val icon = AppRepository.getAppIcon(ctx, app.packageName)
            if (icon != null) {
                binding.ivAppIcon.setImageDrawable(icon)
            } else {
                binding.ivAppIcon.setImageResource(R.drawable.ic_snowflake)
            }

            if (app.isFrozen) {
                binding.tvStatusBadge.text = ctx.getString(R.string.status_frozen)
                binding.tvStatusBadge.setBackgroundResource(R.drawable.bg_badge_frozen)
                binding.tvStatusBadge.setTextColor(ContextCompat.getColor(ctx, R.color.frozen_badge_text))
            } else {
                binding.tvStatusBadge.text = ctx.getString(R.string.status_active)
                binding.tvStatusBadge.setBackgroundResource(R.drawable.bg_badge_active)
                binding.tvStatusBadge.setTextColor(ContextCompat.getColor(ctx, R.color.active_badge_text))
            }

            binding.tvSystemBadge.visibility = if (app.isSystemApp) View.VISIBLE else View.GONE
            binding.ivProtectedBadge.visibility =
                if (!pickerMode && PrefsStore.isProtected(ctx, app.packageName)) View.VISIBLE else View.GONE

            if (app.apkSizeBytes > 0L) {
                val mb = app.apkSizeBytes / (1024.0 * 1024.0)
                binding.tvAppSize.text = if (mb >= 1.0) {
                    String.format(Locale.US, "%.1f MB", mb)
                } else {
                    "${(app.apkSizeBytes / 1024L).coerceAtLeast(1L)} KB"
                }
                binding.tvAppSize.visibility = View.VISIBLE
            } else {
                binding.tvAppSize.visibility = View.GONE
            }

            if (pickerMode) {
                binding.cbMultiSelect.visibility = View.GONE
                binding.btnToggleFreeze.visibility = View.GONE
                binding.btnMoreOptions.visibility = View.GONE
                binding.root.setOnClickListener { onPrimaryAction(app) }
                binding.root.setOnLongClickListener(null)
                return
            }

            if (multiSelectMode) {
                binding.cbMultiSelect.visibility = View.VISIBLE
                binding.cbMultiSelect.isChecked = app.packageName in selectedPackages
                binding.btnToggleFreeze.visibility = View.GONE
                binding.btnMoreOptions.visibility = View.GONE
                binding.root.setOnClickListener { toggleSelection(app.packageName) }
                binding.root.setOnLongClickListener {
                    toggleSelection(app.packageName)
                    true
                }
            } else {
                binding.cbMultiSelect.visibility = View.GONE
                binding.btnToggleFreeze.visibility = View.VISIBLE
                binding.btnMoreOptions.visibility = View.VISIBLE
                binding.btnToggleFreeze.text = if (app.isFrozen) {
                    ctx.getString(R.string.action_unfreeze)
                } else {
                    ctx.getString(R.string.action_freeze)
                }
                binding.btnToggleFreeze.setOnClickListener { onPrimaryAction(app) }
                binding.btnMoreOptions.setOnClickListener { anchor ->
                    onMoreOptions?.invoke(app, anchor)
                }
                binding.root.setOnClickListener { onPrimaryAction(app) }
                binding.root.setOnLongClickListener {
                    multiSelectMode = true
                    toggleSelection(app.packageName)
                    true
                }
            }
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<AppInfo>() {
        override fun areItemsTheSame(oldItem: AppInfo, newItem: AppInfo): Boolean {
            return oldItem.packageName == newItem.packageName
        }

        override fun areContentsTheSame(oldItem: AppInfo, newItem: AppInfo): Boolean {
            return oldItem == newItem
        }
    }
}
