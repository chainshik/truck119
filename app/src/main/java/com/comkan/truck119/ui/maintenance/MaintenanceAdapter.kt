package com.comkan.truck119.ui.maintenance

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.comkan.truck119.data.maintenance.MaintenanceListItem
import com.comkan.truck119.databinding.ItemMaintenanceBinding

class MaintenanceAdapter(
    private val items: MutableList<MaintenanceListItem>,
    private val onClick: (MaintenanceListItem) -> Unit
) : RecyclerView.Adapter<MaintenanceAdapter.MaintenanceViewHolder>() {

    inner class MaintenanceViewHolder(
        private val binding: ItemMaintenanceBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: MaintenanceListItem) {
            binding.tvDate.text = item.maintenance_date ?: "-"
            binding.tvCategory.text = item.repair_category_name ?: "정비분야 없음"

            binding.tvShopName.text = when (item.maintenance_mode) {
                "SHOP" -> item.repair_shop_name
                    ?: item.shop_name_snapshot
                    ?: "정비소 정비"
                "SELF" -> "자가정비"
                "MOBILE" -> item.shop_name_snapshot ?: "출장정비"
                else -> "기타정비"
            }

            binding.tvContent.text = item.content ?: ""

            val consumables = item.consumable_names.orEmpty()
            if (consumables.isBlank()) {
                binding.tvConsumables.visibility = View.GONE
            } else {
                binding.tvConsumables.visibility = View.VISIBLE
                binding.tvConsumables.text = "교체소모품: $consumables"
            }

            if (item.has_due_soon == 1) {
                binding.tvDueSoon.visibility = View.VISIBLE
                binding.tvCategory.setTextColor(Color.parseColor("#D32F2F"))
            } else {
                binding.tvDueSoon.visibility = View.GONE
                binding.tvCategory.setTextColor(Color.parseColor("#111111"))
            }

            binding.root.setOnClickListener {
                onClick(item)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MaintenanceViewHolder {
        val binding = ItemMaintenanceBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return MaintenanceViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MaintenanceViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    fun setItems(newItems: List<MaintenanceListItem>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }
}