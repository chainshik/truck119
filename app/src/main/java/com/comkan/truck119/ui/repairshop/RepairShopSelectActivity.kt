package com.comkan.truck119.ui.repairshop

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.comkan.truck119.BuildConfig
import com.comkan.truck119.data.network.RetrofitClient
import com.comkan.truck119.data.repairshop.KakaoCreateRepairShopRequest
import com.comkan.truck119.data.repairshop.KakaoPlaceApi
import com.comkan.truck119.data.repairshop.KakaoPlaceDto
import com.comkan.truck119.data.repairshop.RepairShopSelectApi
import com.comkan.truck119.data.repairshop.RepairShopSimpleDto
import com.comkan.truck119.databinding.ActivityRepairShopSelectBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import android.util.Log

class RepairShopSelectActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRepairShopSelectBinding
    private lateinit var repairShopApi: RepairShopSelectApi
    private lateinit var kakaoPlaceApi: KakaoPlaceApi
    private lateinit var adapter: RepairShopSelectAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityRepairShopSelectBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repairShopApi = RetrofitClient.create<RepairShopSelectApi>()

        kakaoPlaceApi = Retrofit.Builder()
            .baseUrl("https://dapi.kakao.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(KakaoPlaceApi::class.java)

        adapter = RepairShopSelectAdapter(
            onDbClick = { selectDbShop(it) },
            onKakaoClick = { createFromKakao(it) }
        )

        binding.recyclerRepairShop.layoutManager = LinearLayoutManager(this)
        binding.recyclerRepairShop.adapter = adapter

        binding.btnDbSearch.setOnClickListener {
            hideKeyboard()
            searchDbThenKakao()
        }

        binding.editKeyword.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                hideKeyboard()
                searchDbThenKakao()
                true
            } else {
                false
            }
        }
    }

    private fun keyword(): String {
        return binding.editKeyword.text.toString().trim()
    }

    private fun hideKeyboard() {
        val imm =
            getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager

        imm.hideSoftInputFromWindow(
            binding.editKeyword.windowToken,
            0
        )

        binding.editKeyword.clearFocus()
    }

    private fun searchDbThenKakao() {
        val keyword = keyword()

        if (keyword.isEmpty()) {
            Toast.makeText(this, "검색어를 입력하세요.", Toast.LENGTH_SHORT).show()
            return
        }

        binding.textResultInfo.text = "검색 중..."

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response =
                    repairShopApi.searchRepairShops(keyword = keyword)

                withContext(Dispatchers.Main) {
                    if (
                        response.isSuccessful &&
                        response.body()?.success == true
                    ) {
                        val items =
                            response.body()?.data?.items ?: emptyList()

                        if (items.isNotEmpty()) {
                            adapter.submitDb(items)
                            binding.textResultInfo.text =
                                "검색 결과 ${items.size}개"
                        } else {
                            searchKakao()
                        }
                    } else {
                        searchKakao()
                    }
                }

            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    searchKakao()
                }
            }
        }
    }

    private fun searchKakao() {
        val keyword = keyword()

        binding.textResultInfo.text = "검색 중..."

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response =
                    kakaoPlaceApi.searchKeyword(
                        authorization = "KakaoAK ${BuildConfig.KAKAO_REST_API_KEY}",
                        query = keyword
                    )

                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        val items =
                            response.body()?.documents ?: emptyList()

                        adapter.submitKakao(items)

                        binding.textResultInfo.text =
                            if (items.isEmpty()) {
                                "검색 결과가 없습니다."
                            } else {
                                "검색 결과 ${items.size}개"
                            }
                    } else {
                        binding.textResultInfo.text = "검색 실패"
                        Toast.makeText(
                            this@RepairShopSelectActivity,
                            "카카오 검색 실패: ${response.code()}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    binding.textResultInfo.text = "검색 오류"
                    Toast.makeText(
                        this@RepairShopSelectActivity,
                        "카카오 검색 오류: ${e.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun selectDbShop(item: RepairShopSimpleDto) {

        try {

            Log.d(
                "TRUCK119_REPAIR",
                "selectDbShop() start"
            )

            Log.d(
                "TRUCK119_REPAIR",
                "shop id = ${item.id}"
            )

            Log.d(
                "TRUCK119_REPAIR",
                "shop name = ${item.shop_name}"
            )

            val intent = Intent().apply {

                putExtra(
                    "repair_shop_id",
                    item.id
                )

                putExtra(
                    "shop_name",
                    item.shop_name ?: ""
                )
            }

            Log.d(
                "TRUCK119_REPAIR",
                "setResult()"
            )

            setResult(
                Activity.RESULT_OK,
                intent
            )

            Log.d(
                "TRUCK119_REPAIR",
                "finish()"
            )

            finish()

        } catch (e: Exception) {

            Log.e(
                "TRUCK119_REPAIR",
                "selectDbShop error",
                e
            )

            Toast.makeText(
                this,
                "정비소 선택 오류: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun createFromKakao(item: KakaoPlaceDto) {

        try {
            Log.d("TRUCK119_REPAIR", "createFromKakao start")
            Log.d("TRUCK119_REPAIR", "kakao id = ${item.id}")
            Log.d("TRUCK119_REPAIR", "shop name = ${item.place_name}")

            binding.textResultInfo.text = "정비소 등록 중..."

            val lat = item.y?.toDoubleOrNull()
            val lng = item.x?.toDoubleOrNull()

            val request =
                KakaoCreateRepairShopRequest(
                    kakao_place_id = item.id,
                    shop_name = item.place_name,
                    phone_number = item.phone ?: "",
                    address = item.address_name ?: "",
                    road_address = item.road_address_name ?: "",
                    latitude = lat,
                    longitude = lng
                )

            CoroutineScope(Dispatchers.IO).launch {

                try {

                    Log.d("TRUCK119_REPAIR", "server request start")

                    val response =
                        repairShopApi.createFromKakao(request)

                    val code = response.code()
                    val body = response.body()
                    val errorText = response.errorBody()?.string()

                    Log.d("TRUCK119_REPAIR", "server response code = $code")
                    Log.d("TRUCK119_REPAIR", "server body success = ${body?.success}")
                    Log.d("TRUCK119_REPAIR", "server body message = ${body?.message}")
                    Log.d("TRUCK119_REPAIR", "server error = $errorText")

                    withContext(Dispatchers.Main) {

                        if (
                            response.isSuccessful &&
                            body?.success == true &&
                            body.data != null
                        ) {

                            Log.d("TRUCK119_REPAIR", "create success")
                            Log.d("TRUCK119_REPAIR", "server id = ${body.data.id}")

                            selectDbShop(body.data)

                        } else {

                            val message =
                                body?.message
                                    ?: errorText
                                    ?: "정비소 등록 실패"

                            Log.e("TRUCK119_REPAIR", "create fail = $message")

                            binding.textResultInfo.text = "정비소 등록 실패"

                            Toast.makeText(
                                this@RepairShopSelectActivity,
                                message,
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }

                } catch (e: Exception) {

                    Log.e("TRUCK119_REPAIR", "create exception in coroutine", e)

                    withContext(Dispatchers.Main) {

                        binding.textResultInfo.text = "정비소 등록 오류"

                        Toast.makeText(
                            this@RepairShopSelectActivity,
                            "정비소 등록 오류: ${e.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }

        } catch (e: Exception) {

            Log.e("TRUCK119_REPAIR", "createFromKakao outer error", e)

            Toast.makeText(
                this,
                "선택 처리 오류: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}