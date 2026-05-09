package com.comkan.truck119.ui.repairshop

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.CheckBox
import android.widget.GridLayout
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.comkan.truck119.data.auth.AuthApi
import com.comkan.truck119.data.auth.RepairCategoryDto
import com.comkan.truck119.data.local.SessionManager
import com.comkan.truck119.data.network.RetrofitClient
import com.comkan.truck119.data.repairshop.RepairShopApi
import com.comkan.truck119.data.repairshop.RepairShopDto
import com.comkan.truck119.data.repairshop.RepairShopUpdateRequest
import com.comkan.truck119.databinding.ActivityRepairShopEditBinding
import com.comkan.truck119.ui.common.AddressSearchActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject

class RepairShopEditActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRepairShopEditBinding
    private lateinit var sessionManager: SessionManager
    private lateinit var authApi: AuthApi
    private lateinit var repairShopApi: RepairShopApi

    private var sido: String = ""
    private var sigungu: String = ""
    private var latitude: Double? = null
    private var longitude: Double? = null

    private var currentShopType: String = "GENERAL"
    private var currentBrandId: Int? = null

    private val repairCategories = mutableListOf<RepairCategoryDto>()
    private val selectedCategoryIds = mutableSetOf<Int>()

    private val addressLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val json = result.data?.getStringExtra("address") ?: ""

            try {
                val obj = JSONObject(json)

                val address = obj.optString("address", "")
                sido = obj.optString("sido", "")
                sigungu = obj.optString("sigungu", "")
                latitude = obj.optDouble("latitude", 0.0).takeIf { it != 0.0 }
                longitude = obj.optDouble("longitude", 0.0).takeIf { it != 0.0 }

                binding.editAddress.setText(address)
                binding.editAddressDetail.requestFocus()

            } catch (e: Exception) {
                Toast.makeText(this, "주소 처리 오류", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityRepairShopEditBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)
        RetrofitClient.init(this)

        authApi = RetrofitClient.create()
        repairShopApi = RetrofitClient.create()

        setupPhoneFormatter(binding.editCompanyPhone)
        setupPhoneFormatter(binding.editMobilePhone)

        binding.editAddress.setOnClickListener {
            openAddressSearch()
        }

        binding.btnFindAddress.setOnClickListener {
            openAddressSearch()
        }

        binding.btnSave.setOnClickListener {
            updateRepairShop()
        }

        binding.btnBack.setOnClickListener {
            finish()
        }

        loadRepairCategoriesAndShop()
    }

    private fun openAddressSearch() {
        val intent = Intent(this, AddressSearchActivity::class.java)
        addressLauncher.launch(intent)
    }

    private fun loadRepairCategoriesAndShop() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val categoryRes = authApi.getRepairCategories()
                val shopRes = repairShopApi.getMyRepairShop()

                withContext(Dispatchers.Main) {
                    if (categoryRes.success && categoryRes.data != null) {
                        repairCategories.clear()
                        repairCategories.addAll(categoryRes.data)
                        drawRepairCategoryCheckboxes()
                    } else {
                        Toast.makeText(
                            this@RepairShopEditActivity,
                            categoryRes.message ?: "정비 항목을 불러오지 못했습니다.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                    if (shopRes.isSuccessful && shopRes.body()?.success == true && shopRes.body()?.data != null) {
                        bindShopData(shopRes.body()!!.data!!)
                    } else {
                       Toast.makeText(
                            this@RepairShopEditActivity,
                            "정비소 정보를 불러오지 못했습니다.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        this@RepairShopEditActivity,
                        "서버 연결 실패: ${e.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun bindShopData(shop: RepairShopDto) {
        currentShopType = shop.shop_type ?: "GENERAL"
        currentBrandId = shop.brand_id

        sido = shop.sido ?: ""
        sigungu = shop.sigungu ?: ""
        latitude = shop.latitude
        longitude = shop.longitude

        binding.editShopName.setText(shop.shop_name ?: "")
        binding.editCompanyPhone.setText(shop.company_phone ?: "")
        binding.editMobilePhone.setText(shop.mobile_phone ?: "")
        binding.editAddress.setText(shop.address ?: "")
        binding.editAddressDetail.setText(shop.address_detail ?: "")
        binding.editRepairSummary.setText(shop.repair_summary ?: "")
        binding.checkMobileService.isChecked = shop.is_mobile_service == 1

        val selectedNames = (shop.main_specialty ?: "")
            .split(",")
            .map { it.trim() }
            .filter { it.isNotBlank() }

        for (i in 0 until binding.layoutRepairCategories.childCount) {
            val view = binding.layoutRepairCategories.getChildAt(i)
            if (view is CheckBox) {
                val checked = selectedNames.contains(view.text.toString())
                view.isChecked = checked
            }
        }
    }

    private fun drawRepairCategoryCheckboxes() {
        binding.layoutRepairCategories.removeAllViews()
        selectedCategoryIds.clear()

        repairCategories.forEach { category ->
            val checkBox = CheckBox(this).apply {
                text = category.category_name
                textSize = 17f

                layoutParams = GridLayout.LayoutParams().apply {
                    width = 0
                    height = GridLayout.LayoutParams.WRAP_CONTENT
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                    setMargins(4, 8, 4, 8)
                }

                setOnCheckedChangeListener { _, isChecked ->
                    if (isChecked) {
                        selectedCategoryIds.add(category.id)
                    } else {
                        selectedCategoryIds.remove(category.id)
                    }
                }
            }

            binding.layoutRepairCategories.addView(checkBox)
        }
    }

    private fun updateRepairShop() {
        val shopName = binding.editShopName.text.toString().trim()
        val companyPhone = binding.editCompanyPhone.text.toString().trim()
        val mobilePhone = binding.editMobilePhone.text.toString().trim()
        val address = binding.editAddress.text.toString().trim()
        val addressDetail = binding.editAddressDetail.text.toString().trim()
        val repairSummary = binding.editRepairSummary.text.toString().trim()
        val isMobileService = if (binding.checkMobileService.isChecked) 1 else 0

        if (shopName.isBlank()) {
            Toast.makeText(this, "정비소명을 입력하세요.", Toast.LENGTH_SHORT).show()
            return
        }

        if (selectedCategoryIds.isEmpty()) {
            Toast.makeText(this, "주요 정비 항목을 1개 이상 선택하세요.", Toast.LENGTH_SHORT).show()
            return
        }

        if (companyPhone.isBlank() && mobilePhone.isBlank()) {
            Toast.makeText(this, "회사전화 또는 휴대전화 중 하나는 입력하세요.", Toast.LENGTH_SHORT).show()
            return
        }

        if (address.isBlank()) {
            Toast.makeText(this, "주소를 입력하세요.", Toast.LENGTH_SHORT).show()
            return
        }

        val finalSido = if (sido.isNotBlank()) sido else extractSido(address)
        val finalSigungu = if (sigungu.isNotBlank()) sigungu else extractSigungu(address)

        val selectedNames = repairCategories
            .filter { selectedCategoryIds.contains(it.id) }
            .joinToString(",") { it.category_name }

        val request = RepairShopUpdateRequest(
            shop_name = shopName,
            shop_type = currentShopType,
            brand_id = currentBrandId,
            main_specialty = selectedNames,
            sido = finalSido,
            sigungu = finalSigungu,
            address = address,
            address_detail = addressDetail,
            company_phone = companyPhone.ifBlank { null },
            mobile_phone = mobilePhone,
            latitude = latitude,
            longitude = longitude,
            repair_summary = repairSummary,
            is_mobile_service = isMobileService
        )

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val res = repairShopApi.updateMyRepairShop(request)

                withContext(Dispatchers.Main) {
                    if (res.isSuccessful && res.body()?.success == true) {
                        Toast.makeText(
                            this@RepairShopEditActivity,
                            "정비소 정보가 수정되었습니다.",
                            Toast.LENGTH_SHORT
                        ).show()
                        finish()
                    } else {
                        Toast.makeText(
                            this@RepairShopEditActivity,
                            res.body()?.message ?: "정비소 수정 실패",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        this@RepairShopEditActivity,
                        "서버 연결 실패: ${e.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun extractSido(address: String): String {
        val parts = address.trim().split(" ")
        return parts.getOrNull(0) ?: ""
    }

    private fun extractSigungu(address: String): String {
        val parts = address.trim().split(" ")
        return parts.getOrNull(1) ?: ""
    }

    private fun setupPhoneFormatter(editText: android.widget.EditText) {
        editText.inputType = android.text.InputType.TYPE_CLASS_PHONE

        editText.addTextChangedListener(object : TextWatcher {
            private var isFormatting = false

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                if (isFormatting) return

                isFormatting = true

                val digits = s.toString().replace(Regex("[^0-9]"), "")
                val formatted = formatPhoneNumber(digits)

                editText.setText(formatted)
                editText.setSelection(formatted.length)

                isFormatting = false
            }
        })
    }

    private fun formatPhoneNumber(digits: String): String {
        val numbers = digits.take(11)

        return when {
            numbers.startsWith("02") -> {
                when {
                    numbers.length <= 2 -> numbers
                    numbers.length <= 5 -> "${numbers.substring(0, 2)}-${numbers.substring(2)}"
                    numbers.length <= 9 -> "${numbers.substring(0, 2)}-${numbers.substring(2, numbers.length - 4)}-${numbers.substring(numbers.length - 4)}"
                    else -> "${numbers.substring(0, 2)}-${numbers.substring(2, 6)}-${numbers.substring(6, 10)}"
                }
            }

            numbers.startsWith("010") -> {
                when {
                    numbers.length <= 3 -> numbers
                    numbers.length <= 7 -> "${numbers.substring(0, 3)}-${numbers.substring(3)}"
                    else -> "${numbers.substring(0, 3)}-${numbers.substring(3, 7)}-${numbers.substring(7)}"
                }
            }

            else -> {
                when {
                    numbers.length <= 3 -> numbers
                    numbers.length <= 7 -> "${numbers.substring(0, 3)}-${numbers.substring(3)}"
                    else -> "${numbers.substring(0, 3)}-${numbers.substring(3, 7)}-${numbers.substring(7)}"
                }
            }
        }
    }
}