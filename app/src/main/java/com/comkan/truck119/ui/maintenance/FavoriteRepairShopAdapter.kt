package com.comkan.truck119.ui.maintenance

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.comkan.truck119.data.maintenance.FavoriteRepairShopItem
import com.comkan.truck119.databinding.ItemFavoriteRepairShopBinding

class FavoriteRepairShopAdapter(
    private val items: MutableList<FavoriteRepairShopItem>,
    private val onClick: (FavoriteRepairShopItem) -> Unit
) : RecyclerView.Adapter<FavoriteRepairShopAdapter.ViewHolder>() {

    inner class ViewHolder(
        private val binding: ItemFavoriteRepairShopBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: FavoriteRepairShopItem) {

            binding.tvShopName.text =
                item.shop_name ?: "정비소"

            binding.tvAddress.text =
                buildString {

                    append(item.sido ?: "")

                    if (!item.sigungu.isNullOrBlank()) {
                        append(" ")
                        append(item.sigungu)
                    }

                    if (!item.address.isNullOrBlank()) {
                        append("\n")
                        append(item.address)
                    }
                }

            binding.tvSpecialty.text =
                item.main_specialty ?: "-"

            binding.tvVisitCount.text =
                "방문 ${item.visit_count ?: 0}회"

            binding.tvMobile.text =
                if (item.is_mobile_service == 1)
                    "출장가능"
                else
                    "매장정비"

            binding.root.setOnClickListener {
                onClick(item)
            }
        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {

        val binding =
            ItemFavoriteRepairShopBinding.inflate(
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

    fun setItems(newItems: List<FavoriteRepairShopItem>) {

        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }
}