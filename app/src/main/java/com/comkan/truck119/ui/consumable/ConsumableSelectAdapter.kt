package com.comkan.truck119.ui.consumable

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.comkan.truck119.data.consumable.ConsumableDto
import com.comkan.truck119.databinding.ItemConsumableSelectBinding

class ConsumableSelectAdapter(
    private val items: MutableList<ConsumableDto>,
    private val selectedIds: MutableSet<Long>
) : RecyclerView.Adapter<ConsumableSelectAdapter.ConsumableSelectViewHolder>() {

    inner class ConsumableSelectViewHolder(
        private val binding: ItemConsumableSelectBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: ConsumableDto) {
            val name = item.custom_name ?: item.item_name ?: "소모품"

            binding.txtName.text = name
            binding.txtInfo.text = "${item.category_name ?: "기타"} · ${if (item.is_used == 1) "사용중" else "미사용"}"

            binding.checkSelect.setOnCheckedChangeListener(null)
            binding.checkSelect.isChecked = selectedIds.contains(item.id)

            binding.checkSelect.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked) {
                    selectedIds.add(item.id)
                } else {
                    selectedIds.remove(item.id)
                }
            }

            binding.rootItem.setOnClickListener {
                binding.checkSelect.isChecked = !binding.checkSelect.isChecked
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ConsumableSelectViewHolder {
        val binding = ItemConsumableSelectBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ConsumableSelectViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ConsumableSelectViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    fun replaceAll(newItems: List<ConsumableDto>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }
}