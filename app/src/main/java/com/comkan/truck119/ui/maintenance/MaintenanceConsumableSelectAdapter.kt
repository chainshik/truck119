package com.comkan.truck119.ui.maintenance

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.comkan.truck119.data.consumable.ConsumableMasterItem
import com.comkan.truck119.databinding.ItemMaintenanceConsumableSelectBinding

class MaintenanceConsumableSelectAdapter(
    private val items: MutableList<ConsumableMasterItem>,
    private val selectedIds: MutableSet<Long>
) : RecyclerView.Adapter<MaintenanceConsumableSelectAdapter.ViewHolder>() {

    inner class ViewHolder(
        private val binding: ItemMaintenanceConsumableSelectBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: ConsumableMasterItem) {
            binding.checkConsumable.text = buildString {
                append(item.item_name ?: "-")

                if (item.default_cycle_km != null || item.default_cycle_month != null) {
                    append("  (")

                    if (item.default_cycle_km != null) {
                        append("${item.default_cycle_km}km")
                    }

                    if (item.default_cycle_km != null && item.default_cycle_month != null) {
                        append(" / ")
                    }

                    if (item.default_cycle_month != null) {
                        append("${item.default_cycle_month}개월")
                    }

                    append(")")
                }
            }

            binding.checkConsumable.isChecked = selectedIds.contains(item.id)

            binding.checkConsumable.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked) {
                    selectedIds.add(item.id)
                } else {
                    selectedIds.remove(item.id)
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemMaintenanceConsumableSelectBinding.inflate(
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

    fun setItems(newItems: List<ConsumableMasterItem>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    fun getSelectedItems(): List<ConsumableMasterItem> {
        return items.filter { selectedIds.contains(it.id) }
    }
}