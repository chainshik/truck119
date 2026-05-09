package com.comkan.truck119.ui.consumable

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.comkan.truck119.data.consumable.ConsumableDto
import com.comkan.truck119.databinding.ItemConsumableBinding

class ConsumableAdapter(
    private val items: MutableList<ConsumableDto>,
    private val onUpdate: (ConsumableDto) -> Unit,
    private val onToggleUsed: (ConsumableDto) -> Unit,
    private val onDelete: (ConsumableDto) -> Unit
) : RecyclerView.Adapter<ConsumableAdapter.ConsumableViewHolder>() {

    inner class ConsumableViewHolder(
        private val binding: ItemConsumableBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: ConsumableDto) {
            val name = item.custom_name ?: item.item_name ?: "소모품"
            binding.txtName.text = name
            binding.txtCategory.text = item.category_name ?: "기타"

            binding.txtCycle.text = "교체주기: ${item.replace_cycle_km ?: 0}km / ${item.replace_cycle_month ?: 0}개월"
            binding.txtLast.text = "마지막 교체: ${item.last_replaced_at ?: "-"} / ${item.last_mileage ?: 0}km"
            binding.txtMemo.text = item.memo ?: ""

            val statusText = when (item.status) {
                "GOOD" -> "정상"
                "SOON" -> "교체 임박"
                "NEED" -> "교체 필요"
                else -> "상태 미확인"
            }

            binding.txtStatus.text = statusText

            val statusColor = when (item.status) {
                "GOOD" -> Color.parseColor("#2E7D32")
                "SOON" -> Color.parseColor("#F57C00")
                "NEED" -> Color.parseColor("#D32F2F")
                else -> Color.parseColor("#666666")
            }

            binding.txtStatus.setTextColor(statusColor)

            binding.btnEdit.setOnClickListener {
                onUpdate(item)
            }

            binding.btnUsed.text = if (item.is_used == 1) "미사용" else "사용"
            binding.btnUsed.setOnClickListener {
                onToggleUsed(item)
            }

            binding.btnDelete.setOnClickListener {
                onDelete(item)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ConsumableViewHolder {
        val binding = ItemConsumableBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ConsumableViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ConsumableViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    fun replaceAll(newItems: List<ConsumableDto>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }
}