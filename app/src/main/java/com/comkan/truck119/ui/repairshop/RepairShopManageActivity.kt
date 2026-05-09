package com.comkan.truck119.ui.repairshop

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.comkan.truck119.databinding.ActivityRepairShopManageBinding

class RepairShopManageActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRepairShopManageBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRepairShopManageBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnEditRepairShop.setOnClickListener {
            startActivity(Intent(this, RepairShopEditActivity::class.java))
        }

        binding.btnBack.setOnClickListener {
            finish()
        }
    }
}