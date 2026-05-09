package com.comkan.truck119.ui.maintenance

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.comkan.truck119.data.maintenance.MaintenanceApi
import com.comkan.truck119.data.network.RetrofitClient
import com.comkan.truck119.databinding.ActivityMaintenanceListBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MaintenanceListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMaintenanceListBinding
    private lateinit var maintenanceApi: MaintenanceApi
    private lateinit var adapter: MaintenanceAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMaintenanceListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        maintenanceApi = RetrofitClient.create<MaintenanceApi>()

        setupRecyclerView()
        setupClickEvents()
    }

    override fun onResume() {
        super.onResume()
        loadMaintenanceList()
    }

    private fun setupRecyclerView() {
        adapter = MaintenanceAdapter(mutableListOf()) { item ->
            val intent = Intent(this, MaintenanceDetailActivity::class.java)
            intent.putExtra("maintenance_id", item.id)
            startActivity(intent)
        }

        binding.recyclerMaintenance.layoutManager = LinearLayoutManager(this)
        binding.recyclerMaintenance.adapter = adapter
    }

    private fun setupClickEvents() {
        binding.btnAddMaintenance.setOnClickListener {
            val intent = Intent(this, MaintenanceWriteActivity::class.java)
            startActivity(intent)
        }
    }

    private fun loadMaintenanceList() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = maintenanceApi.getMaintenanceList()

                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        val body = response.body()

                        if (body?.success == true) {
                            val list = body.data ?: emptyList()
                            adapter.setItems(list)

                            binding.tvEmpty.visibility =
                                if (list.isEmpty()) View.VISIBLE else View.GONE
                        } else {
                            Toast.makeText(
                                this@MaintenanceListActivity,
                                body?.message ?: "정비내역을 불러오지 못했습니다.",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    } else {
                        Toast.makeText(
                            this@MaintenanceListActivity,
                            "서버 오류: ${response.code()}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        this@MaintenanceListActivity,
                        "서버 연결 실패: ${e.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }
}