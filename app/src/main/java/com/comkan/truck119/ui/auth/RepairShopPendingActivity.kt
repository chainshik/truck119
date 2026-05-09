package com.comkan.truck119.ui.auth

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.comkan.truck119.databinding.ActivityRepairShopPendingBinding

class RepairShopPendingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRepairShopPendingBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityRepairShopPendingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnCloseApp.setOnClickListener {
            finishAffinity()
        }
    }
}