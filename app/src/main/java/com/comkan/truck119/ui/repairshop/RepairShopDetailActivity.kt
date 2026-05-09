package com.comkan.truck119.ui.repairshop

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.comkan.truck119.data.network.RetrofitClient
import com.comkan.truck119.data.repairshop.RepairShopApi
import com.comkan.truck119.databinding.ActivityRepairShopDetailBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RepairShopDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRepairShopDetailBinding
    private lateinit var repairShopApi: RepairShopApi

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityRepairShopDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        RetrofitClient.init(this)
        repairShopApi = RetrofitClient.create()

        loadMyShop()
    }

    private fun loadMyShop() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = repairShopApi.getMyRepairShop()
                val body = response.body()

                withContext(Dispatchers.Main) {
                    if (response.isSuccessful && body?.success == true && body.data != null) {

                        val shop = body.data

                        binding.txtShopName.text = shop.shop_name ?: "정비소명 없음"

                        binding.txtPhone.text =
                            "정비소 전화: ${shop.company_phone ?: "-"} / 휴대전화: ${shop.mobile_phone ?: "-"}"

                        val address = listOfNotNull(
                            shop.sido,
                            shop.sigungu,
                            shop.address,
                            shop.address_detail
                        ).joinToString(" ")

                        binding.txtAddress.text =
                            "주소: ${if (address.isBlank()) "-" else address}"

                        binding.txtMainSpecialty.text =
                            "대표 정비: ${shop.main_specialty ?: "-"}"

                        binding.txtMobileService.text =
                            "출장정비: ${if (shop.is_mobile_service == 1) "가능" else "불가"}"

                        binding.txtRepairSummary.text =
                            "소개: ${shop.repair_summary ?: "-"}"

                    } else {
                        Toast.makeText(
                            this@RepairShopDetailActivity,
                            body?.message ?: "정비소 정보 없음",
                            Toast.LENGTH_SHORT
                        ).show()
                        finish()
                    }
                }

            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        this@RepairShopDetailActivity,
                        "서버 오류: ${e.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }
}