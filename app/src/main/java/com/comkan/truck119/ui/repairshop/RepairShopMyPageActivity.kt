package com.comkan.truck119.ui.repairshop

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.comkan.truck119.databinding.ActivityRepairShopMyPageBinding
import com.comkan.truck119.ui.auth.LoginActivity
import com.comkan.truck119.ui.auth.UserTypeSelectActivity
import com.comkan.truck119.ui.repairshop.RepairShopEditActivity

class RepairShopMyPageActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRepairShopMyPageBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityRepairShopMyPageBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initClick()
    }

    private fun initClick() {

        // 1. 내 정보
        binding.menuMyInfo.setOnClickListener {
            Toast.makeText(this, "내 정보 화면 준비중", Toast.LENGTH_SHORT).show()
            // TODO: MyInfoActivity 연결
        }

        // 2. 내 정비소 정보
        binding.menuMyShop.setOnClickListener {
            Toast.makeText(this, "내 정비소 정보 이동", Toast.LENGTH_SHORT).show()
            startActivity(
                Intent(this, RepairShopDetailActivity::class.java)
            )
        }

        // 3. 정비소 수정
        binding.menuEditShop.setOnClickListener {
            startActivity(
                Intent(this, RepairShopEditActivity::class.java)
            )
        }

        // 4. 승인 상태
        binding.menuStatus.setOnClickListener {
            startActivity(
                Intent(this, RepairShopStatusActivity::class.java)
            )
        }
    }
}