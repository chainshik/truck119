package com.comkan.truck119.ui.maintenance

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.comkan.truck119.data.maintenance.MaintenanceApi
import com.comkan.truck119.data.network.RetrofitClient
import com.comkan.truck119.databinding.ActivityDueSoonBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DueSoonActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDueSoonBinding
    private lateinit var maintenanceApi: MaintenanceApi
    private lateinit var adapter: DueSoonAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityDueSoonBinding.inflate(layoutInflater)
        setContentView(binding.root)

        maintenanceApi = RetrofitClient.create<MaintenanceApi>()

        setupRecyclerView()
        loadDueSoonList()
    }

    private fun setupRecyclerView() {
        adapter = DueSoonAdapter(mutableListOf())

        binding.recyclerDueSoon.layoutManager =
            LinearLayoutManager(this)

        binding.recyclerDueSoon.adapter =
            adapter
    }

    private fun loadDueSoonList() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = maintenanceApi.getDueSoonList()

                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        val body = response.body()

                        if (body?.success == true) {
                            val list = body.data ?: emptyList()

                            adapter.setItems(list)

                            binding.tvEmpty.visibility =
                                if (list.isEmpty()) View.VISIBLE else View.GONE
                        } else {
                            toast(body?.message ?: "교체 예정 목록을 불러오지 못했습니다.")
                        }
                    } else {
                        toast("서버 오류: ${response.code()}")
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    toast("서버 연결 실패")
                }
            }
        }
    }

    private fun toast(message: String) {
        Toast.makeText(
            this,
            message,
            Toast.LENGTH_SHORT
        ).show()
    }
}