package com.comkan.truck119.ui.maintenance

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.comkan.truck119.data.maintenance.ShopPublicMaintenanceItem
import com.comkan.truck119.databinding.ItemShopPublicMaintenanceBinding

class ShopPublicMaintenanceAdapter(
    private val items: MutableList<ShopPublicMaintenanceItem>
) : RecyclerView.Adapter<ShopPublicMaintenanceAdapter.ViewHolder>() {

    inner class ViewHolder(
        private val binding: ItemShopPublicMaintenanceBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: ShopPublicMaintenanceItem) {

            binding.tvDate.text =
                item.maintenance_date ?: "-"

            binding.tvCategory.text =
                item.repair_category_name ?: "-"

            binding.tvVehicle.text =
                buildString {

                    append(item.vehicle_name ?: "")

                    if (!item.vehicle_model_name.isNullOrBlank()) {

                        append(" ")
                        append(item.vehicle_model_name)
                    }
                }

            binding.tvContent.text =
                item.content ?: "-"

            binding.tvConsumables.text =
                item.consumable_names ?: "-"
        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {

        val binding =
            ItemShopPublicMaintenanceBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )

        return ViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {

        holder.bind(items[position])
    }

    override fun getItemCount(): Int {
        return items.size
    }

    fun setItems(newItems: List<ShopPublicMaintenanceItem>) {

        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }
}