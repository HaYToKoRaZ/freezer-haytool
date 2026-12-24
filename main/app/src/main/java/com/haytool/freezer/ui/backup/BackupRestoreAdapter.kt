package com.haytool.freezer.ui.backup

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.haytool.freezer.R
import com.haytool.freezer.data.AppRepository
import com.haytool.freezer.databinding.ItemBackupWidgetBinding

enum class RestoreItemStatus {
    PENDING,
    PINNING,
    ADDED,
    NOT_INSTALLED
}

data class RestoreWidgetItem(
    val packageName: String,
    val label: String,
    val isInstalled: Boolean,
    var selected: Boolean,
    var status: RestoreItemStatus
)

class BackupRestoreAdapter(
    private val items: MutableList<RestoreWidgetItem>,
    private val onSelectionChanged: () -> Unit
) : RecyclerView.Adapter<BackupRestoreAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemBackupWidgetBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    fun replaceAll(newItems: List<RestoreWidgetItem>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    inner class ViewHolder(
        private val binding: ItemBackupWidgetBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: RestoreWidgetItem) {
            val ctx = binding.root.context
            binding.tvLabel.text = item.label
            binding.tvPackage.text = item.packageName

            val icon = AppRepository.getAppIcon(ctx, item.packageName)
            if (icon != null) {
                binding.ivIcon.setImageDrawable(icon)
            } else {
                binding.ivIcon.setImageResource(R.drawable.ic_snowflake)
            }

            binding.cbSelect.setOnCheckedChangeListener(null)
            binding.cbSelect.isEnabled = item.isInstalled && item.status != RestoreItemStatus.ADDED
            binding.cbSelect.isChecked = item.selected
            binding.cbSelect.setOnCheckedChangeListener { _, checked ->
                item.selected = checked
                onSelectionChanged()
            }

            binding.tvStatus.text = when (item.status) {
                RestoreItemStatus.PENDING -> ctx.getString(R.string.restore_status_pending)
                RestoreItemStatus.PINNING -> ctx.getString(R.string.restore_status_pinning)
                RestoreItemStatus.ADDED -> ctx.getString(R.string.restore_status_added)
                RestoreItemStatus.NOT_INSTALLED -> ctx.getString(R.string.restore_status_missing)
            }
        }
    }
}
