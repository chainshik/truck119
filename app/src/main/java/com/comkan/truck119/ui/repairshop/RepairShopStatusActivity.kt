package com.comkan.truck119.ui.repairshop

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.comkan.truck119.databinding.ActivityRepairShopStatusBinding

class RepairShopStatusActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRepairShopStatusBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityRepairShopStatusBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.txtStatus.text = "승인 대기중"
        binding.txtShopName.text = "정비소 신청이 접수되었습니다."
        binding.txtMemo.text = "관리자 승인 후 트럭119 정비소 기능을 이용할 수 있습니다."
    }
}