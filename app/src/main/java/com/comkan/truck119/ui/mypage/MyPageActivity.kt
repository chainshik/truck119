package com.comkan.truck119.ui.mypage

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.comkan.truck119.data.local.SessionManager
import com.comkan.truck119.databinding.ActivityMyPageBinding
import com.comkan.truck119.ui.consumable.ConsumableManageActivity
import com.comkan.truck119.ui.maintenance.MaintenanceListActivity
import com.comkan.truck119.ui.maintenance.MaintenanceStatsActivity
import com.comkan.truck119.ui.repairshop.RepairShopDetailActivity
import com.comkan.truck119.ui.repairshop.RepairShopEditActivity
import com.comkan.truck119.ui.vehicle.VehicleManageActivity

class MyPageActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMyPageBinding
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMyPageBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)

        setupUserTypeMenu()
        setupClickEvents()
    }

    private fun setupUserTypeMenu() {
        val userType = sessionManager.getUserType()

        when (userType) {

            "truck_owner" -> {
                binding.txtUserType.text = "화물차 회원"
                binding.txtUserInfo.text =
                    "차량, 정비내역, 소모품, 정비 통계를 관리할 수 있습니다."

                binding.layoutTruckOwnerMenu.visibility = View.VISIBLE
                binding.layoutRepairShopMenu.visibility = View.GONE
            }

            "repair_shop_owner" -> {
                binding.txtUserType.text = "정비소 회원"
                binding.txtUserInfo.text = "내 정비소 정보를 관리할 수 있습니다."

                binding.layoutTruckOwnerMenu.visibility = View.GONE
                binding.layoutRepairShopMenu.visibility = View.VISIBLE
            }

            else -> {
                binding.txtUserType.text = "회원 정보 없음"
                binding.txtUserInfo.text = "로그인 정보가 올바르지 않습니다."

                binding.layoutTruckOwnerMenu.visibility = View.GONE
                binding.layoutRepairShopMenu.visibility = View.GONE
            }
        }
    }

    private fun setupClickEvents() {

        binding.btnVehicleManage.setOnClickListener {
            startActivity(
                Intent(this, VehicleManageActivity::class.java)
            )
        }

        binding.btnMaintenanceManage.setOnClickListener {
            startActivity(
                Intent(this, MaintenanceListActivity::class.java)
            )
        }

        binding.btnConsumableManage.setOnClickListener {
            startActivity(
                Intent(this, ConsumableManageActivity::class.java)
            )
        }

        binding.btnMaintenanceStats.setOnClickListener {
            startActivity(
                Intent(this, MaintenanceStatsActivity::class.java)
            )
        }

        binding.btnRepairShopDetail.setOnClickListener {
            startActivity(
                Intent(this, RepairShopDetailActivity::class.java)
            )
        }

        binding.btnRepairShopEdit.setOnClickListener {
            startActivity(
                Intent(this, RepairShopEditActivity::class.java)
            )
        }
    }
}