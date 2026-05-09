package com.comkan.truck119.ui.maintenance

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.comkan.truck119.data.maintenance.MaintenanceApi
import com.comkan.truck119.data.maintenance.MaintenanceDetail
import com.comkan.truck119.data.maintenance.MaintenanceDeleteRequest
import com.comkan.truck119.data.network.RetrofitClient
import com.comkan.truck119.databinding.ActivityMaintenanceDetailBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MaintenanceDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMaintenanceDetailBinding
    private lateinit var maintenanceApi: MaintenanceApi

    private var maintenanceId: Long = 0L
    private var detailData: MaintenanceDetail? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMaintenanceDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        maintenanceApi = RetrofitClient.create<MaintenanceApi>()

        maintenanceId = intent.getLongExtra("maintenance_id", 0L)

        setupButtons()
        loadDetail()
    }

    private fun setupButtons() {

        binding.btnEdit.setOnClickListener {
            val intent = Intent(this, MaintenanceWriteActivity::class.java)
            intent.putExtra("maintenance_id", maintenanceId)
            startActivity(intent)
        }

        binding.btnDelete.setOnClickListener {
            deleteMaintenance()
        }

        binding.btnShare.setOnClickListener {
            shareMaintenance()
        }
    }

    private fun loadDetail() {

        CoroutineScope(Dispatchers.IO).launch {

            try {

                val response = maintenanceApi.getMaintenanceDetail(id = maintenanceId)

                withContext(Dispatchers.Main) {

                    if (response.isSuccessful) {

                        val body = response.body()

                        if (body?.success == true && body.data != null) {

                            detailData = body.data
                            bindDetail(body.data)

                        } else {

                            Toast.makeText(
                                this@MaintenanceDetailActivity,
                                body?.message ?: "상세 정보를 불러오지 못했습니다.",
                                Toast.LENGTH_SHORT
                            ).show()
                        }

                    } else {

                        Toast.makeText(
                            this@MaintenanceDetailActivity,
                            "서버 오류: ${response.code()}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

            } catch (e: Exception) {

                withContext(Dispatchers.Main) {

                    Toast.makeText(
                        this@MaintenanceDetailActivity,
                        "서버 연결 실패",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun bindDetail(item: MaintenanceDetail) {

        binding.tvCategory.text = item.repair_category_name ?: "-"
        binding.tvDate.text = item.maintenance_date ?: "-"

        binding.tvShopName.text = when (item.maintenance_mode) {
            "SHOP" -> item.repair_shop_name ?: item.shop_name_snapshot ?: "정비소"
            "SELF" -> "자가정비"
            "MOBILE" -> item.shop_name_snapshot ?: "출장정비"
            else -> "기타"
        }

        binding.tvMileage.text =
            "주행거리 : ${(item.mileage ?: 0).toString()} km"

        binding.tvCost.text =
            "정비금액 : ${(item.cost ?: 0).toString()} 원"

        binding.tvContent.text = item.content ?: ""

        binding.layoutConsumables.removeAllViews()

        item.consumables?.forEach { consumable ->

            val tv = TextView(this).apply {

                text = buildString {

                    append("• ")
                    append(consumable.consumable_name ?: "")

                    if (consumable.next_change_date != null) {
                        append("\n다음 교체일 : ")
                        append(consumable.next_change_date)
                    }

                    if (consumable.next_change_km != null) {
                        append("\n다음 교체거리 : ")
                        append(consumable.next_change_km)
                        append(" km")
                    }
                }

                textSize = 17f
                setTextColor(
                    if (consumable.is_due_soon == 1)
                        Color.parseColor("#D32F2F")
                    else
                        Color.parseColor("#333333")
                )

                setPadding(0, 0, 0, 30)
            }

            binding.layoutConsumables.addView(tv)
        }

        binding.layoutPhotos.removeAllViews()

        item.photos?.forEach { photo ->

            val imageView = ImageView(this).apply {

                layoutParams = LinearLayout.LayoutParams(
                    dp(120),
                    dp(120)
                ).apply {
                    rightMargin = dp(10)
                }

                scaleType = ImageView.ScaleType.CENTER_CROP
            }

            Glide.with(this)
                .load(photo.photo_url)
                .into(imageView)

            binding.layoutPhotos.addView(imageView)
        }
    }

    private fun deleteMaintenance() {

        CoroutineScope(Dispatchers.IO).launch {

            try {

                val response = maintenanceApi.deleteMaintenance(
                    MaintenanceDeleteRequest(
                        id = maintenanceId
                    )
                )

                withContext(Dispatchers.Main) {

                    if (response.isSuccessful &&
                        response.body()?.success == true
                    ) {

                        Toast.makeText(
                            this@MaintenanceDetailActivity,
                            "삭제되었습니다.",
                            Toast.LENGTH_SHORT
                        ).show()

                        finish()

                    } else {

                        Toast.makeText(
                            this@MaintenanceDetailActivity,
                            response.body()?.message ?: "삭제 실패",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

            } catch (e: Exception) {

                withContext(Dispatchers.Main) {

                    Toast.makeText(
                        this@MaintenanceDetailActivity,
                        "서버 연결 실패",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun shareMaintenance() {

        val item = detailData ?: return

        val text = buildString {

            append("🔧 정비내역\n\n")

            append("정비일 : ")
            append(item.maintenance_date ?: "-")
            append("\n")

            append("정비분야 : ")
            append(item.repair_category_name ?: "-")
            append("\n")

            append("정비내용 : ")
            append(item.content ?: "-")
            append("\n\n")

            append("교체소모품\n")

            item.consumables?.forEach {
                append("- ")
                append(it.consumable_name ?: "")
                append("\n")
            }
        }

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }

        startActivity(Intent.createChooser(intent, "공유하기"))
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }
}