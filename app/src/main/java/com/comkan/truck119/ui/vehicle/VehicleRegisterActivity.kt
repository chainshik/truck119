package com.comkan.truck119.ui.vehicle

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.comkan.truck119.data.network.RetrofitClient
import com.comkan.truck119.data.vehicle.VehicleApi
import com.comkan.truck119.data.vehicle.VehicleBrandDto
import com.comkan.truck119.data.vehicle.VehicleModelDto
import com.comkan.truck119.data.vehicle.VehicleSaveRequest
import com.comkan.truck119.data.vehicle.VehicleTypeDto
import com.comkan.truck119.databinding.ActivityVehicleRegisterBinding
import com.comkan.truck119.ui.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class VehicleRegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityVehicleRegisterBinding
    private lateinit var vehicleApi: VehicleApi

    private val brandList = mutableListOf<VehicleBrandDto>()
    private val modelList = mutableListOf<VehicleModelDto>()
    private val typeList = mutableListOf<VehicleTypeDto>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityVehicleRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        RetrofitClient.init(this)
        vehicleApi = RetrofitClient.create<VehicleApi>()

        loadInitialData()

        binding.btnRegisterVehicle.setOnClickListener {
            registerVehicle()
        }
    }

    private fun loadInitialData() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val brandsRes = vehicleApi.getBrands()
                val typesRes = vehicleApi.getTypes()

                withContext(Dispatchers.Main) {
                    if (brandsRes.isSuccessful && brandsRes.body()?.success == true) {
                        brandList.clear()
                        brandList.addAll(brandsRes.body()?.data?.items ?: emptyList())
                        setBrandSpinner()
                    }

                    if (typesRes.isSuccessful && typesRes.body()?.success == true) {
                        typeList.clear()
                        typeList.addAll(typesRes.body()?.data?.items ?: emptyList())
                        setTypeSpinner()
                    }
                }

            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        this@VehicleRegisterActivity,
                        "차량 선택정보 로드 실패: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    private fun setBrandSpinner() {
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            brandList
        )

        binding.spinnerBrand.adapter = adapter

        binding.spinnerBrand.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    val brand = brandList.getOrNull(position) ?: return
                    loadModels(brand.id)
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }
    }

    private fun loadModels(brandId: Long) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val res = vehicleApi.getModels(brandId)

                withContext(Dispatchers.Main) {
                    modelList.clear()

                    if (res.isSuccessful && res.body()?.success == true) {
                        modelList.addAll(res.body()?.data?.items ?: emptyList())
                    }

                    val adapter = ArrayAdapter(
                        this@VehicleRegisterActivity,
                        android.R.layout.simple_spinner_dropdown_item,
                        modelList
                    )

                    binding.spinnerModel.adapter = adapter
                }

            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        this@VehicleRegisterActivity,
                        "모델 목록 로드 실패",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun setTypeSpinner() {
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            typeList
        )

        binding.spinnerType.adapter = adapter
    }

    private fun registerVehicle() {
        val selectedBrand = binding.spinnerBrand.selectedItem as? VehicleBrandDto
        val selectedModel = binding.spinnerModel.selectedItem as? VehicleModelDto
        val selectedType = binding.spinnerType.selectedItem as? VehicleTypeDto

        val vehicleNumber = binding.editVehicleNumber.text.toString().trim()
        val yearText = binding.editYear.text.toString().trim()
        val odometerText = binding.editOdometer.text.toString().trim()

        if (selectedBrand == null) {
            Toast.makeText(this, "브랜드를 선택해주세요.", Toast.LENGTH_SHORT).show()
            return
        }

        if (selectedModel == null) {
            Toast.makeText(this, "모델을 선택해주세요.", Toast.LENGTH_SHORT).show()
            return
        }

        if (selectedType == null) {
            Toast.makeText(this, "차종을 선택해주세요.", Toast.LENGTH_SHORT).show()
            return
        }

        if (vehicleNumber.isEmpty()) {
            Toast.makeText(this, "차량번호를 입력해주세요.", Toast.LENGTH_SHORT).show()
            return
        }

        val request = VehicleSaveRequest(
            id = null,
            brand_id = selectedBrand.id,
            model_id = selectedModel.id,
            type_code = selectedType.code,
            vehicle_number = vehicleNumber,
            year = yearText.toIntOrNull(),
            odometer_km = odometerText.toIntOrNull() ?: 0,
            is_main = 1
        )

        binding.btnRegisterVehicle.isEnabled = false

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = vehicleApi.createVehicle(request)

                withContext(Dispatchers.Main) {
                    binding.btnRegisterVehicle.isEnabled = true

                    if (response.isSuccessful && response.body()?.success == true) {
                        Toast.makeText(
                            this@VehicleRegisterActivity,
                            "차량등록이 완료되었습니다.",
                            Toast.LENGTH_SHORT
                        ).show()

                        val intent = Intent(this@VehicleRegisterActivity, MainActivity::class.java)
                        intent.flags =
                            Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK

                        startActivity(intent)
                        finish()
                    } else {
                        Toast.makeText(
                            this@VehicleRegisterActivity,
                            response.body()?.message ?: "차량등록 실패",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    binding.btnRegisterVehicle.isEnabled = true

                    Toast.makeText(
                        this@VehicleRegisterActivity,
                        "오류: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }
}