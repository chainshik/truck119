package com.comkan.truck119.ui.maintenance

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.comkan.truck119.data.maintenance.DueSoonItem
import com.comkan.truck119.databinding.ItemDueSoonBinding

class DueSoonAdapter(
    private val items: MutableList<DueSoonItem>
) : RecyclerView.Adapter<DueSoonAdapter.ViewHolder>() {

    inner class ViewHolder(
        private val binding: ItemDueSoonBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: DueSoonItem) {
            binding.tvConsumableName.text =
                item.consumable_name ?: "소모품"

            binding.tvVehicle.text =
                item.vehicle_number
                    ?: item.vehicle_model_name
                            ?: "차량 정보 없음"

            binding.tvNextDate.text =
                "교체 예정일: ${item.next_change_date ?: "-"}"

            binding.tvNextKm.text =
                "교체 예정거리: ${item.next_change_km ?: 0} km"

            binding.tvDaysLeft.text =
                "남은 기간: ${item.days_left ?: 0}일"

            binding.tvConsumableName.setTextColor(Color.parseColor("#D32F2F"))
            binding.tvDaysLeft.setTextColor(Color.parseColor("#D32F2F"))
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemDueSoonBinding.inflate(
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

    fun setItems(newItems: List<DueSoonItem>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }
}