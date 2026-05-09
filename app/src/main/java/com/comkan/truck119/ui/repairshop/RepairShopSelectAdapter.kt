package com.comkan.truck119.ui.repairshop

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.comkan.truck119.data.repairshop.KakaoPlaceDto
import com.comkan.truck119.data.repairshop.RepairShopSimpleDto
import com.comkan.truck119.databinding.ItemRepairShopSelectBinding

class RepairShopSelectAdapter(
    private val onDbClick: (RepairShopSimpleDto) -> Unit,
    private val onKakaoClick: (KakaoPlaceDto) -> Unit
) : RecyclerView.Adapter<RepairShopSelectAdapter.VH>() {

    private val dbItems = mutableListOf<RepairShopSimpleDto>()
    private val kakaoItems = mutableListOf<KakaoPlaceDto>()

    private var mode: Mode = Mode.DB

    enum class Mode {
        DB, KAKAO
    }

    fun submitDb(items: List<RepairShopSimpleDto>) {
        mode = Mode.DB
        dbItems.clear()
        dbItems.addAll(items)
        kakaoItems.clear()
        notifyDataSetChanged()
    }

    fun submitKakao(items: List<KakaoPlaceDto>) {
        mode = Mode.KAKAO
        kakaoItems.clear()
        kakaoItems.addAll(items)
        dbItems.clear()
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemRepairShopSelectBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VH(binding)
    }

    override fun getItemCount(): Int {
        return if (mode == Mode.DB) dbItems.size else kakaoItems.size
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        if (mode == Mode.DB) {
            holder.bindDb(dbItems[position])
        } else {
            holder.bindKakao(kakaoItems[position])
        }
    }

    inner class VH(
        private val binding: ItemRepairShopSelectBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bindDb(item: RepairShopSimpleDto) {
            binding.textShopName.text = item.shop_name ?: ""
            binding.textPhone.text = item.phone_number ?: "전화번호 없음"
            binding.textAddress.text = listOfNotNull(
                item.address,
                item.address_detail
            ).joinToString(" ").ifBlank { "주소 없음" }

            binding.textSource.visibility = View.GONE

            binding.root.setOnClickListener {
                onDbClick(item)
            }
        }

        fun bindKakao(item: KakaoPlaceDto) {
            binding.textShopName.text = item.place_name
            binding.textPhone.text = item.phone ?: "전화번호 없음"
            binding.textAddress.text =
                item.road_address_name?.ifBlank { null }
                    ?: item.address_name
                            ?: "주소 없음"

            binding.textSource.visibility = View.GONE

            binding.root.setOnClickListener {
                onKakaoClick(item)
            }
        }
    }
}