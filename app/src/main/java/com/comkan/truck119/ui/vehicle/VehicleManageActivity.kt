package com.comkan.truck119.ui.vehicle

import android.os.Bundle
import android.text.InputType
import android.util.Log
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.comkan.truck119.data.network.RetrofitClient
import com.comkan.truck119.data.vehicle.*
import com.comkan.truck119.databinding.ActivityVehicleManageBinding
import kotlinx.coroutines.*

class VehicleManageActivity : AppCompatActivity() {

    private lateinit var binding: ActivityVehicleManageBinding
    private lateinit var vehicleApi: VehicleApi

    private val activityScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private val vehicles = mutableListOf<VehicleDto>()
    private val brands = mutableListOf<VehicleBrandDto>()
    private val models = mutableListOf<VehicleModelDto>()
    private val types = mutableListOf<VehicleTypeDto>()

    private lateinit var adapter: VehicleAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityVehicleManageBinding.inflate(layoutInflater)
        setContentView(binding.root)

        RetrofitClient.init(this)
        vehicleApi = RetrofitClient.create()

        adapter = VehicleAdapter(
            items = vehicles,
            onEdit = { showVehicleDialog(it) },
            onDelete = { confirmDelete(it) }
        )

        binding.recyclerVehicles.layoutManager = LinearLayoutManager(this)
        binding.recyclerVehicles.adapter = adapter

        binding.btnAddVehicle.setOnClickListener {
            showVehicleDialog(null)
        }

        loadBaseData()
    }

    private fun loadBaseData() {
        activityScope.launch {
            try {
                val brandRes = withContext(Dispatchers.IO) {
                    vehicleApi.getBrands()
                }

                val typeRes = withContext(Dispatchers.IO) {
                    vehicleApi.getTypes()
                }

                if (brandRes.isSuccessful && brandRes.body()?.success == true) {
                    brands.clear()
                    brands.addAll(brandRes.body()?.data?.items ?: emptyList())
                }

                if (typeRes.isSuccessful && typeRes.body()?.success == true) {
                    types.clear()
                    types.addAll(typeRes.body()?.data?.items ?: emptyList())
                }

                loadVehicles()

            } catch (e: Throwable) {
                Log.e("VehicleManage", "loadBaseData 오류", e)
                toast("기본 데이터 오류: ${e.message}")
            }
        }
    }

    private fun loadVehicles() {
        activityScope.launch {
            try {
                val res = withContext(Dispatchers.IO) {
                    vehicleApi.getVehicles()
                }

                if (res.isSuccessful && res.body()?.success == true) {
                    vehicles.clear()
                    vehicles.addAll(res.body()?.data?.items ?: emptyList())
                    adapter.notifyDataSetChanged()
                } else {
                    toast(res.body()?.message ?: "차량 목록 불러오기 실패")
                }

            } catch (e: Throwable) {
                Log.e("VehicleManage", "loadVehicles 오류", e)
                toast("목록 오류: ${e.message}")
            }
        }
    }

    private fun showVehicleDialog(vehicle: VehicleDto?) {
        if (brands.isEmpty()) {
            toast("제조사 데이터를 불러오지 못했습니다.")
            return
        }

        if (types.isEmpty()) {
            toast("차종 데이터를 불러오지 못했습니다.")
            return
        }

        val container = ScrollView(this)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 20, 40, 80)
        }

        container.addView(root)

        val spinnerBrand = Spinner(this)
        val spinnerModel = Spinner(this)
        val spinnerType = Spinner(this)

        val editNumber = EditText(this).apply {
            hint = "차량번호"
            textSize = 18f
            setText(vehicle?.vehicle_number.orEmpty())
        }

        val editYear = EditText(this).apply {
            hint = "연식"
            textSize = 18f
            inputType = InputType.TYPE_CLASS_NUMBER
            setText(vehicle?.year?.toString().orEmpty())
        }

        val editOdometer = EditText(this).apply {
            hint = "주행거리(km)"
            textSize = 18f
            inputType = InputType.TYPE_CLASS_NUMBER
            setText(vehicle?.odometer_km?.toString() ?: "0")
        }

        val checkMain = CheckBox(this).apply {
            text = "대표 차량으로 설정"
            textSize = 17f
            isChecked = vehicle?.is_main == 1 || vehicle == null
        }

        root.addView(label("제조사"))
        root.addView(spinnerBrand)
        root.addView(label("모델"))
        root.addView(spinnerModel)
        root.addView(label("차종"))
        root.addView(spinnerType)
        root.addView(editNumber)
        root.addView(editYear)
        root.addView(editOdometer)
        root.addView(checkMain)

        spinnerBrand.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            brands.map { it.name }
        )

        spinnerType.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            types.map { it.name }
        )

        val selectedBrandIndex = brands.indexOfFirst {
            it.id == vehicle?.brand_id
        }.takeIf { it >= 0 } ?: 0

        val selectedTypeIndex = types.indexOfFirst {
            it.code == vehicle?.type_code
        }.takeIf { it >= 0 } ?: 0

        spinnerBrand.setSelection(selectedBrandIndex)
        spinnerType.setSelection(selectedTypeIndex)

        fun loadModelsForBrand(brandId: Long, selectedModelId: Long?) {
            activityScope.launch {
                try {
                    val res = withContext(Dispatchers.IO) {
                        vehicleApi.getModels(brandId)
                    }

                    models.clear()

                    if (res.isSuccessful && res.body()?.success == true) {
                        models.addAll(res.body()?.data?.items ?: emptyList())
                    }

                    spinnerModel.adapter = ArrayAdapter(
                        this@VehicleManageActivity,
                        android.R.layout.simple_spinner_dropdown_item,
                        models.map { it.name }
                    )

                    val selectedModelIndex = models.indexOfFirst {
                        it.id == selectedModelId
                    }.takeIf { it >= 0 } ?: 0

                    if (models.isNotEmpty()) {
                        spinnerModel.setSelection(selectedModelIndex)
                    }

                } catch (e: Throwable) {
                    Log.e("VehicleManage", "모델 불러오기 오류", e)
                }
            }
        }

        loadModelsForBrand(brands[selectedBrandIndex].id, vehicle?.model_id)

        spinnerBrand.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: android.view.View?,
                position: Int,
                id: Long
            ) {
                val brand = brands.getOrNull(position) ?: return
                loadModelsForBrand(brand.id, null)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        val dialog = AlertDialog.Builder(this)
            .setTitle(if (vehicle == null) "신규 차량 등록" else "차량 정보 수정")
            .setView(container)
            .setPositiveButton("저장", null)
            .setNegativeButton("취소", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val vehicleNumber = editNumber.text.toString().trim()
                val year = editYear.text.toString().trim().toIntOrNull()
                val odometer = editOdometer.text.toString().trim().toIntOrNull() ?: 0

                if (vehicleNumber.isEmpty()) {
                    toast("차량번호를 입력해주세요.")
                    return@setOnClickListener
                }

                val brand = brands.getOrNull(spinnerBrand.selectedItemPosition)
                val model = models.getOrNull(spinnerModel.selectedItemPosition)
                val type = types.getOrNull(spinnerType.selectedItemPosition)

                val request = VehicleSaveRequest(
                    id = vehicle?.id,
                    brand_id = brand?.id,
                    model_id = model?.id,
                    type_code = type?.code,
                    vehicle_number = vehicleNumber,
                    year = year,
                    odometer_km = odometer,
                    is_main = if (checkMain.isChecked) 1 else 0
                )

                saveVehicle(request, vehicle == null)
                dialog.dismiss()
            }
        }

        dialog.show()
    }

    private fun saveVehicle(request: VehicleSaveRequest, isCreate: Boolean) {
        activityScope.launch {
            try {
                val res = withContext(Dispatchers.IO) {
                    if (isCreate) {
                        vehicleApi.createVehicle(request)
                    } else {
                        vehicleApi.updateVehicle(request)
                    }
                }

                if (res.isSuccessful && res.body()?.success == true) {
                    toast(res.body()?.message ?: "저장 완료")
                    loadVehicles()
                } else {
                    toast(res.body()?.message ?: "저장 실패")
                }

            } catch (e: Throwable) {
                Log.e("VehicleManage", "저장 오류", e)
                toast("저장 오류: ${e.message}")
            }
        }
    }

    private fun confirmDelete(vehicle: VehicleDto) {
        AlertDialog.Builder(this)
            .setTitle("차량 삭제")
            .setMessage("${vehicle.vehicle_number ?: ""} 차량을 삭제할까요?")
            .setPositiveButton("삭제") { _, _ ->
                deleteVehicle(vehicle.id)
            }
            .setNegativeButton("취소", null)
            .show()
    }

    private fun deleteVehicle(id: Long) {
        activityScope.launch {
            try {
                val res = withContext(Dispatchers.IO) {
                    vehicleApi.deleteVehicle(VehicleDeleteRequest(id))
                }

                if (res.isSuccessful && res.body()?.success == true) {
                    toast("삭제 완료")
                    loadVehicles()
                } else {
                    toast(res.body()?.message ?: "삭제 실패")
                }

            } catch (e: Throwable) {
                Log.e("VehicleManage", "삭제 오류", e)
                toast("삭제 오류: ${e.message}")
            }
        }
    }

    private fun label(text: String): TextView {
        return TextView(this).apply {
            this.text = text
            textSize = 16f
            setPadding(0, 18, 0, 6)
        }
    }

    private fun toast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroy() {
        activityScope.cancel()
        super.onDestroy()
    }
}