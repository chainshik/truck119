package com.comkan.truck119.ui.maintenance

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.comkan.truck119.databinding.ActivityMaintenanceStatsBinding

class MaintenanceStatsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMaintenanceStatsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMaintenanceStatsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener {
            finish()
        }
    }
}