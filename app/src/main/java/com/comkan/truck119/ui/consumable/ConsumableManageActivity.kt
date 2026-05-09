package com.comkan.truck119.ui.consumable

import android.app.AlertDialog
import android.os.Bundle
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.comkan.truck119.data.consumable.ConsumableCreateCustomRequest
import com.comkan.truck119.data.consumable.ConsumableDto
import com.comkan.truck119.data.consumable.ConsumableRepository
import com.comkan.truck119.data.consumable.ConsumableUpdateRequest
import com.comkan.truck119.data.network.RetrofitClient
import com.comkan.truck119.data.vehicle.VehicleApi
import com.comkan.truck119.data.vehicle.VehicleDto
import com.comkan.truck119.databinding.ActivityConsumableManageBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ConsumableManageActivity : AppCompatActivity() {

    private lateinit var binding: ActivityConsumableManageBinding
    private lateinit var adapter: ConsumableAdapter

    private val repository = ConsumableRepository()
    private lateinit var vehicleApi: VehicleApi

    private var vehicleId: Long = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityConsumableManageBinding.inflate(layoutInflater)
        setContentView(binding.root)

        RetrofitClient.init(this)
        vehicleApi = RetrofitClient.create<VehicleApi>()

        setupRecyclerView()
        setupClickEvents()

        vehicleId = intent.getLongExtra("vehicle_id", 0L)

        if (vehicleId > 0L) {
            loadConsumables()
        } else {
            loadMainVehicle()
        }
    }

    private fun setupRecyclerView() {
        adapter = ConsumableAdapter(
            mutableListOf(),
            onUpdate = { showUpdateDialog(it) },
            onToggleUsed = { toggleUsed(it) },
            onDelete = { deleteConsumable(it) }
        )

        binding.recyclerConsumable.layoutManager = LinearLayoutManager(this)
        binding.recyclerConsumable.adapter = adapter
    }

    private fun setupClickEvents() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnInit.setOnClickListener {
            if (vehicleId <= 0L) {
                Toast.makeText(this, "차량 정보가 없습니다.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            initVehicleConsumables()
        }

        binding.btnAddCustom.setOnClickListener {
            if (vehicleId <= 0L) {
                Toast.makeText(this, "차량 정보가 없습니다.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            showCreateCustomDialog()
        }
    }

    private fun loadMainVehicle() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = vehicleApi.getVehicles()

                withContext(Dispatchers.Main) {
                    val body = response.body()

                    if (!response.isSuccessful || body?.success != true) {
                        Toast.makeText(
                            this@ConsumableManageActivity,
                            body?.message ?: "차량 정보를 불러오지 못했습니다.",
                            Toast.LENGTH_SHORT
                        ).show()
                        finish()
                        return@withContext
                    }

                    val vehicles: List<VehicleDto> = body.data?.items ?: emptyList()

                    if (vehicles.isEmpty()) {
                        Toast.makeText(
                            this@ConsumableManageActivity,
                            "등록된 차량이 없습니다. 먼저 차량을 등록해주세요.",
                            Toast.LENGTH_SHORT
                        ).show()
                        finish()
                        return@withContext
                    }

                    val mainVehicle: VehicleDto =
                        vehicles.firstOrNull { vehicle ->
                            vehicle.is_main == 1
                        } ?: vehicles.first()

                    vehicleId = mainVehicle.id
                    loadConsumables()
                }

            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        this@ConsumableManageActivity,
                        "차량 조회 실패: ${e.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                    finish()
                }
            }
        }
    }

    private fun loadConsumables() {
        CoroutineScope(Dispatchers.IO).launch {
            val result = repository.list(vehicleId)

            withContext(Dispatchers.Main) {
                if (result.success) {
                    adapter.replaceAll(result.data ?: emptyList())
                } else {
                    Toast.makeText(
                        this@ConsumableManageActivity,
                        result.message ?: "소모품 목록을 불러오지 못했습니다.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun initVehicleConsumables() {
        CoroutineScope(Dispatchers.IO).launch {
            val result = repository.initVehicle(vehicleId)

            withContext(Dispatchers.Main) {
                Toast.makeText(
                    this@ConsumableManageActivity,
                    result.message ?: if (result.success) "기본 소모품이 생성되었습니다." else "생성 실패",
                    Toast.LENGTH_SHORT
                ).show()

                if (result.success) {
                    loadConsumables()
                }
            }
        }
    }

    private fun showUpdateDialog(item: ConsumableDto) {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 20, 40, 0)
        }

        val edtDate = EditText(this).apply {
            hint = "마지막 교체일 예: 2026-05-05"
            setText(item.last_replaced_at ?: "")
        }

        val edtMileage = EditText(this).apply {
            hint = "마지막 교체 km"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
            setText(item.last_mileage?.toString() ?: "")
        }

        val edtCycleKm = EditText(this).apply {
            hint = "교체 주기 km"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
            setText(item.replace_cycle_km?.toString() ?: "")
        }

        val edtCycleMonth = EditText(this).apply {
            hint = "교체 주기 개월"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
            setText(item.replace_cycle_month?.toString() ?: "")
        }

        val edtMemo = EditText(this).apply {
            hint = "메모"
            setText(item.memo ?: "")
        }

        layout.addView(edtDate)
        layout.addView(edtMileage)
        layout.addView(edtCycleKm)
        layout.addView(edtCycleMonth)
        layout.addView(edtMemo)

        AlertDialog.Builder(this)
            .setTitle("소모품 수정")
            .setView(layout)
            .setPositiveButton("저장") { _, _ ->
                updateConsumable(
                    ConsumableUpdateRequest(
                        id = item.id,
                        last_replaced_at = edtDate.text.toString().trim().ifEmpty { null },
                        last_mileage = edtMileage.text.toString().trim().toIntOrNull(),
                        replace_cycle_km = edtCycleKm.text.toString().trim().toIntOrNull(),
                        replace_cycle_month = edtCycleMonth.text.toString().trim().toIntOrNull(),
                        memo = edtMemo.text.toString().trim().ifEmpty { null }
                    )
                )
            }
            .setNegativeButton("취소", null)
            .show()
    }

    private fun updateConsumable(request: ConsumableUpdateRequest) {
        CoroutineScope(Dispatchers.IO).launch {
            val result = repository.update(request)

            withContext(Dispatchers.Main) {
                Toast.makeText(
                    this@ConsumableManageActivity,
                    result.message ?: if (result.success) "수정되었습니다." else "수정 실패",
                    Toast.LENGTH_SHORT
                ).show()

                if (result.success) {
                    loadConsumables()
                }
            }
        }
    }

    private fun toggleUsed(item: ConsumableDto) {
        val nextUsed = if (item.is_used == 1) 0 else 1

        CoroutineScope(Dispatchers.IO).launch {
            val result = repository.setUsed(item.id, nextUsed)

            withContext(Dispatchers.Main) {
                Toast.makeText(
                    this@ConsumableManageActivity,
                    result.message ?: if (result.success) "변경되었습니다." else "변경 실패",
                    Toast.LENGTH_SHORT
                ).show()

                if (result.success) {
                    loadConsumables()
                }
            }
        }
    }

    private fun deleteConsumable(item: ConsumableDto) {
        AlertDialog.Builder(this)
            .setTitle("삭제")
            .setMessage("삭제하시겠습니까?")
            .setPositiveButton("삭제") { _, _ ->
                CoroutineScope(Dispatchers.IO).launch {
                    val result = repository.delete(item.id)

                    withContext(Dispatchers.Main) {
                        Toast.makeText(
                            this@ConsumableManageActivity,
                            result.message ?: if (result.success) "삭제되었습니다." else "삭제 실패",
                            Toast.LENGTH_SHORT
                        ).show()

                        if (result.success) {
                            loadConsumables()
                        }
                    }
                }
            }
            .setNegativeButton("취소", null)
            .show()
    }

    private fun showCreateCustomDialog() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 20, 40, 0)
        }

        val edtName = EditText(this).apply {
            hint = "소모품 이름"
        }

        val edtCycleKm = EditText(this).apply {
            hint = "교체 주기 km"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
        }

        val edtCycleMonth = EditText(this).apply {
            hint = "교체 주기 개월"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
        }

        val edtMemo = EditText(this).apply {
            hint = "메모"
        }

        layout.addView(edtName)
        layout.addView(edtCycleKm)
        layout.addView(edtCycleMonth)
        layout.addView(edtMemo)

        AlertDialog.Builder(this)
            .setTitle("사용자 소모품 추가")
            .setView(layout)
            .setPositiveButton("추가") { _, _ ->
                val name = edtName.text.toString().trim()

                if (name.isEmpty()) {
                    Toast.makeText(this, "소모품 이름을 입력하세요.", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                createCustomConsumable(
                    ConsumableCreateCustomRequest(
                        vehicle_id = vehicleId,
                        custom_name = name,
                        replace_cycle_km = edtCycleKm.text.toString().trim().toIntOrNull(),
                        replace_cycle_month = edtCycleMonth.text.toString().trim().toIntOrNull(),
                        memo = edtMemo.text.toString().trim().ifEmpty { null }
                    )
                )
            }
            .setNegativeButton("취소", null)
            .show()
    }

    private fun createCustomConsumable(request: ConsumableCreateCustomRequest) {
        CoroutineScope(Dispatchers.IO).launch {
            val result = repository.createCustom(request)

            withContext(Dispatchers.Main) {
                Toast.makeText(
                    this@ConsumableManageActivity,
                    result.message ?: if (result.success) "추가되었습니다." else "추가 실패",
                    Toast.LENGTH_SHORT
                ).show()

                if (result.success) {
                    loadConsumables()
                }
            }
        }
    }
}