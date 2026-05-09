package com.comkan.truck119.ui.repairshop

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.comkan.truck119.data.repairshop.RepairShopDto
import com.comkan.truck119.data.repairshop.RepairShopUpdateRequest
import kotlinx.coroutines.launch

class RepairShopEditViewModel(
    private val repository: RepairShopRepository
) : ViewModel() {

    private val _shop = MutableLiveData<RepairShopDto?>()
    val shop: LiveData<RepairShopDto?> = _shop

    private val _updateResult = MutableLiveData<Boolean>()
    val updateResult: LiveData<Boolean> = _updateResult

    fun loadMyShop(token: String) {
        viewModelScope.launch {
            try {
                Log.d("API_DEBUG", "==============================")
                Log.d("API_DEBUG", "loadMyShop 시작")
                Log.d("API_DEBUG", "token = $token")

                val response = repository.getMyShop(token)

                Log.d("API_DEBUG", "response.code = ${response.code()}")
                Log.d("API_DEBUG", "response.isSuccessful = ${response.isSuccessful}")

                val body = response.body()
                Log.d("API_DEBUG", "response.body = $body")

                if (body != null) {
                    Log.d("API_DEBUG", "success = ${body.success}")
                    Log.d("API_DEBUG", "data = ${body.data}")
                    Log.d("API_DEBUG", "message = ${body.message}")
                }

                val error = response.errorBody()?.string()
                Log.d("API_DEBUG", "errorBody = $error")

                if (response.isSuccessful && body?.success == true) {
                    _shop.value = body.data
                } else {
                    _shop.value = null
                }

                Log.d("API_DEBUG", "==============================")

            } catch (e: Exception) {
                Log.e("API_DEBUG", "Exception = ${e.message}")
                _shop.value = null
            }
        }
    }

    fun updateMyShop(token: String, request: RepairShopUpdateRequest) {
        viewModelScope.launch {
            try {
                Log.d("API_DEBUG", "updateMyShop 시작")

                val response = repository.updateMyShop(token, request)

                Log.d("API_DEBUG", "update response.code = ${response.code()}")
                Log.d("API_DEBUG", "update response.body = ${response.body()}")

                _updateResult.value =
                    response.isSuccessful && response.body()?.success == true

            } catch (e: Exception) {
                Log.e("API_DEBUG", "update Exception = ${e.message}")
                _updateResult.value = false
            }
        }
    }
}