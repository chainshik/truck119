package com.comkan.truck119.ui.maintenance

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.comkan.truck119.data.maintenance.MaintenanceApi
import com.comkan.truck119.data.maintenance.MaintenanceConsumableRequest
import com.comkan.truck119.data.maintenance.MaintenanceCreateRequest
import com.comkan.truck119.data.maintenance.MaintenanceUpdateRequest
import com.comkan.truck119.data.network.RetrofitClient
import com.comkan.truck119.data.vehicle.VehicleApi
import com.comkan.truck119.databinding.ActivityMaintenanceWriteBinding
import com.comkan.truck119.ui.consumable.ConsumableSelectActivity
import com.comkan.truck119.ui.repairshop.RepairShopSelectActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar

class MaintenanceWriteActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMaintenanceWriteBinding

    private lateinit var maintenanceApi: MaintenanceApi
    private lateinit var vehicleApi: VehicleApi

    private val selectedConsumableIds = mutableSetOf<Long>()

    private var maintenanceId: Long = 0L
    private var vehicleId: Long = 0L

    private var selectedRepairShopId: Long? = null
    private var selectedRepairShopName: String? = null

    private val modeMap = mapOf(
        "정비소 정비" to "SHOP",
        "자가 정비" to "SELF",
        "출장 정비" to "MOBILE",
        "기타" to "UNKNOWN"
    )

    private val repairShopSelectLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->

            if (result.resultCode == RESULT_OK) {

                val data = result.data

                selectedRepairShopId =
                    data?.getLongExtra("repair_shop_id", 0L)?.takeIf { it > 0L }

                selectedRepairShopName =
                    data?.getStringExtra("shop_name")

                binding.textSelectedRepairShop.text =
                    selectedRepairShopName ?: "정비소 선택 안됨"

                binding.etShopName.setText(
                    selectedRepairShopName ?: ""
                )
            }
        }

    private val consumableSelectLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->

            if (result.resultCode == RESULT_OK) {

                val data = result.data

                val selectedIds =
                    data?.getStringExtra("selected_consumable_ids").orEmpty()

                selectedConsumableIds.clear()

                selectedIds.split(",")
                    .mapNotNull { it.trim().toLongOrNull() }
                    .forEach { id ->
                        selectedConsumableIds.add(id)
                    }

                binding.txtSelectedConsumables.text =
                    "선택 ${selectedConsumableIds.size}개"
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMaintenanceWriteBinding.inflate(layoutInflater)
        setContentView(binding.root)

        maintenanceApi = RetrofitClient.create<MaintenanceApi>()
        vehicleApi = RetrofitClient.create<VehicleApi>()

        maintenanceId = intent.getLongExtra("maintenance_id", 0L)
        vehicleId = intent.getLongExtra("vehicle_id", 0L)

        setupModeSpinner()
        setupDatePicker()
        setupButtons()

        binding.txtSelectedConsumables.text =
            "선택 ${selectedConsumableIds.size}개"

        if (maintenanceId > 0L) {
            loadDetail()
        } else {
            updateRepairShopUiByMode("SHOP")
        }
    }

    private fun setupModeSpinner() {

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            modeMap.keys.toList()
        )

        binding.spinnerMode.adapter = adapter

        binding.spinnerMode.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    val selectedText =
                        binding.spinnerMode.selectedItem.toString()

                    val mode =
                        modeMap[selectedText] ?: "UNKNOWN"

                    updateRepairShopUiByMode(mode)
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {
                }
            }
    }

    private fun setupDatePicker() {

        binding.etMaintenanceDate.setOnClickListener {

            val calendar = Calendar.getInstance()

            DatePickerDialog(
                this,
                { _, year, month, day ->

                    val date = String.format(
                        "%04d-%02d-%02d",
                        year,
                        month + 1,
                        day
                    )

                    binding.etMaintenanceDate.setText(date)

                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
    }

    private fun setupButtons() {

        binding.btnSave.setOnClickListener {
            saveMaintenance()
        }

        binding.btnSelectRepairShop.setOnClickListener {
            val intent = Intent(this, RepairShopSelectActivity::class.java)
            repairShopSelectLauncher.launch(intent)
        }

        binding.btnSelectConsumables.setOnClickListener {
            openConsumableSelect()
        }
    }

    private fun openConsumableSelect() {

        if (vehicleId > 0L) {
            openConsumableSelectWithVehicle(vehicleId)
            return
        }

        CoroutineScope(Dispatchers.IO).launch {

            try {

                val response =
                    vehicleApi.getVehicles()

                withContext(Dispatchers.Main) {

                    val body =
                        response.body()

                    if (!response.isSuccessful || body?.success != true) {
                        toast(
                            body?.message ?: "차량 정보를 불러오지 못했습니다."
                        )
                        return@withContext
                    }

                    val vehicles =
                        body.data?.items ?: emptyList()

                    if (vehicles.isEmpty()) {
                        toast("등록된 차량이 없습니다.")
                        return@withContext
                    }

                    val mainVehicle =
                        vehicles.firstOrNull { vehicle ->
                            vehicle.is_main == 1
                        } ?: vehicles.first()

                    vehicleId =
                        mainVehicle.id

                    openConsumableSelectWithVehicle(vehicleId)
                }

            } catch (e: Exception) {

                withContext(Dispatchers.Main) {
                    toast("차량 조회 실패")
                }
            }
        }
    }

    private fun openConsumableSelectWithVehicle(vehicleId: Long) {

        val intent =
            Intent(this, ConsumableSelectActivity::class.java)

        intent.putExtra(
            "vehicle_id",
            vehicleId
        )

        intent.putExtra(
            "selected_consumable_ids",
            selectedConsumableIds.joinToString(",")
        )

        consumableSelectLauncher.launch(intent)
    }

    private fun updateRepairShopUiByMode(mode: String) {

        when (mode) {

            "SHOP" -> {
                binding.layoutRepairShopSelect.visibility = View.VISIBLE
                binding.layoutMobileShopName.visibility = View.GONE
            }

            "MOBILE" -> {
                binding.layoutRepairShopSelect.visibility = View.GONE
                binding.layoutMobileShopName.visibility = View.VISIBLE

                selectedRepairShopId = null
                selectedRepairShopName = null
                binding.textSelectedRepairShop.text = "정비소 선택 안됨"
                binding.etShopName.setText("")
            }

            "SELF", "UNKNOWN" -> {
                binding.layoutRepairShopSelect.visibility = View.GONE
                binding.layoutMobileShopName.visibility = View.GONE

                selectedRepairShopId = null
                selectedRepairShopName = null
                binding.textSelectedRepairShop.text = "정비소 선택 안됨"
                binding.etShopName.setText("")
                binding.editMobileShopName.setText("")
            }
        }
    }

    private fun loadDetail() {

        CoroutineScope(Dispatchers.IO).launch {

            try {

                val response =
                    maintenanceApi.getMaintenanceDetail(
                        id = maintenanceId
                    )

                withContext(Dispatchers.Main) {

                    if (
                        response.isSuccessful &&
                        response.body()?.success == true
                    ) {

                        val item =
                            response.body()?.data ?: return@withContext

                        binding.etRepairCategory.setText(
                            item.repair_category_name ?: ""
                        )

                        binding.etShopName.setText(
                            item.shop_name_snapshot ?: ""
                        )

                        selectedRepairShopName =
                            item.shop_name_snapshot

                        selectedRepairShopId =
                            item.repair_shop_id

                        binding.textSelectedRepairShop.text =
                            item.shop_name_snapshot ?: "정비소 선택 안됨"

                        binding.editMobileShopName.setText(
                            item.shop_name_snapshot ?: ""
                        )

                        binding.etMaintenanceDate.setText(
                            item.maintenance_date ?: ""
                        )

                        binding.etMileage.setText(
                            item.mileage?.toString() ?: ""
                        )

                        binding.etCost.setText(
                            item.cost?.toString() ?: ""
                        )

                        binding.etContent.setText(
                            item.content ?: ""
                        )

                        binding.switchPublic.isChecked =
                            item.is_public == 1

                        val spinnerPosition =
                            when (item.maintenance_mode) {
                                "SHOP" -> 0
                                "SELF" -> 1
                                "MOBILE" -> 2
                                else -> 3
                            }

                        binding.spinnerMode.setSelection(
                            spinnerPosition
                        )

                        updateRepairShopUiByMode(
                            item.maintenance_mode ?: "UNKNOWN"
                        )

                        selectedConsumableIds.clear()

                        item.consumables?.forEach {

                            it.consumable_item_id?.let { id ->
                                selectedConsumableIds.add(id)
                            }
                        }

                        binding.txtSelectedConsumables.text =
                            "선택 ${selectedConsumableIds.size}개"
                    }
                }

            } catch (e: Exception) {

                withContext(Dispatchers.Main) {
                    toast("상세정보 불러오기 실패")
                }
            }
        }
    }

    private fun saveMaintenance() {

        val repairCategory =
            binding.etRepairCategory.text.toString().trim()

        val maintenanceDate =
            binding.etMaintenanceDate.text.toString().trim()

        val mileageText =
            binding.etMileage.text.toString().trim()

        val costText =
            binding.etCost.text.toString().trim()

        val content =
            binding.etContent.text.toString().trim()

        val selectedText =
            binding.spinnerMode.selectedItem.toString()

        val mode =
            modeMap[selectedText] ?: "UNKNOWN"

        val shopName =
            when (mode) {
                "SHOP" -> selectedRepairShopName ?: ""
                "MOBILE" -> binding.editMobileShopName.text.toString().trim()
                else -> ""
            }

        if (repairCategory.isBlank()) {
            toast("정비 전문분야를 입력해주세요.")
            return
        }

        if (mode == "SHOP" && selectedRepairShopId == null) {
            toast("정비소를 선택해주세요.")
            return
        }

        if (mode == "MOBILE" && shopName.isBlank()) {
            toast("출장 업체명을 입력해주세요.")
            return
        }

        if (maintenanceDate.isBlank()) {
            toast("정비일을 선택해주세요.")
            return
        }

        if (mileageText.isBlank()) {
            toast("주행거리를 입력해주세요.")
            return
        }

        if (content.isBlank()) {
            toast("정비내용을 입력해주세요.")
            return
        }

        val consumableRequests =
            mutableListOf<MaintenanceConsumableRequest>()

        selectedConsumableIds.forEach { id ->

            consumableRequests.add(
                MaintenanceConsumableRequest(
                    consumable_item_id = id,
                    consumable_name = "",
                    cycle_km = null,
                    cycle_month = null
                )
            )
        }

        CoroutineScope(Dispatchers.IO).launch {

            try {

                val mileage =
                    mileageText.toIntOrNull() ?: 0

                val cost =
                    costText.toIntOrNull()

                val isPublic =
                    if (binding.switchPublic.isChecked) 1 else 0

                val response =
                    if (maintenanceId > 0L) {

                        maintenanceApi.updateMaintenance(
                            MaintenanceUpdateRequest(
                                id = maintenanceId,
                                maintenance_mode = mode,
                                repair_shop_id = selectedRepairShopId,
                                repair_category_name = repairCategory,
                                shop_name_snapshot = shopName,
                                maintenance_date = maintenanceDate,
                                mileage = mileage,
                                cost = cost,
                                content = content,
                                is_public = isPublic,
                                consumables = consumableRequests
                            )
                        )

                    } else {

                        maintenanceApi.createMaintenance(
                            MaintenanceCreateRequest(
                                maintenance_mode = mode,
                                repair_shop_id = selectedRepairShopId,
                                repair_category_name = repairCategory,
                                shop_name_snapshot = shopName,
                                maintenance_date = maintenanceDate,
                                mileage = mileage,
                                cost = cost,
                                content = content,
                                is_public = isPublic,
                                consumables = consumableRequests
                            )
                        )
                    }

                withContext(Dispatchers.Main) {

                    if (
                        response.isSuccessful &&
                        response.body()?.success == true
                    ) {

                        toast("저장되었습니다.")
                        finish()

                    } else {

                        toast(
                            response.body()?.message ?: "저장 실패"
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