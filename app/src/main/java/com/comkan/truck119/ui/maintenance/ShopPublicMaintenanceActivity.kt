package com.comkan.truck119.ui.maintenance

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.comkan.truck119.data.maintenance.MaintenanceApi
import com.comkan.truck119.data.network.RetrofitClient
import com.comkan.truck119.databinding.ActivityShopPublicMaintenanceBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ShopPublicMaintenanceActivity : AppCompatActivity() {

    private lateinit var binding: ActivityShopPublicMaintenanceBinding
    private lateinit var maintenanceApi: MaintenanceApi
    private lateinit var adapter: ShopPublicMaintenanceAdapter

    private var repairShopId: Long = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding =
            ActivityShopPublicMaintenanceBinding.inflate(layoutInflater)

        setContentView(binding.root)

        maintenanceApi =  RetrofitClient.create<MaintenanceApi>()

        repairShopId =
            intent.getLongExtra("repair_shop_id", 0L)

        setupRecycler()
        loadPublicMaintenance()
    }

    private fun setupRecycler() {

        adapter = ShopPublicMaintenanceAdapter(
            mutableListOf()
        )

        binding.recyclerPublicMaintenance.layoutManager =
            LinearLayoutManager(this)

        binding.recyclerPublicMaintenance.adapter =
            adapter
    }

    private fun loadPublicMaintenance() {

        CoroutineScope(Dispatchers.IO).launch {

            try {

                val response =
                    maintenanceApi.getShopPublicMaintenanceRecords(
                        repairShopId = repairShopId
                    )

                withContext(Dispatchers.Main) {

                    if (
                        response.isSuccessful &&
                        response.body()?.success == true
                    ) {

                        val list =
                            response.body()?.data
                                ?: emptyList()

                        adapter.setItems(list)

                        binding.tvEmpty.visibility =
                            if (list.isEmpty())
                                View.VISIBLE
                            else
                                View.GONE

                    } else {

                        toast(
                            response.body()?.message
                                ?: "목록 불러오기 실패"
                        )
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