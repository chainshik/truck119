package com.comkan.truck119.ui.maintenance

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.comkan.truck119.data.maintenance.MaintenanceApi
import com.comkan.truck119.data.network.RetrofitClient
import com.comkan.truck119.databinding.ActivityFavoriteRepairShopBinding
import com.comkan.truck119.ui.repairshop.RepairShopDetailActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class FavoriteRepairShopActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFavoriteRepairShopBinding
    private lateinit var maintenanceApi: MaintenanceApi
    private lateinit var adapter: FavoriteRepairShopAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding =
            ActivityFavoriteRepairShopBinding.inflate(layoutInflater)

        setContentView(binding.root)

        maintenanceApi = RetrofitClient.create<MaintenanceApi>()

        setupRecycler()
        loadFavoriteShops()
    }

    private fun setupRecycler() {

        adapter = FavoriteRepairShopAdapter(
            mutableListOf()
        ) { item ->

            val intent =
                Intent(
                    this,
                    RepairShopDetailActivity::class.java
                )

            intent.putExtra(
                "repair_shop_id",
                item.repair_shop_id ?: 0L
            )

            startActivity(intent)
        }

        binding.recyclerFavoriteShops.layoutManager =
            LinearLayoutManager(this)

        binding.recyclerFavoriteShops.adapter =
            adapter
    }

    private fun loadFavoriteShops() {

        CoroutineScope(Dispatchers.IO).launch {

            try {

                val response =
                    maintenanceApi.getFavoriteRepairShops()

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