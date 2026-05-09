package com.comkan.truck119.data.consumable

import com.comkan.truck119.data.network.RetrofitClient

class ConsumableRepository {

    private val api: ConsumableApi =
        RetrofitClient.create<ConsumableApi>()

    suspend fun list(vehicleId: Long): ConsumableResponse<List<ConsumableDto>> {
        val response = api.list(vehicleId = vehicleId)
        return response.body() ?: ConsumableResponse(false, null, "응답이 없습니다.", "EMPTY_RESPONSE")
    }

    suspend fun initVehicle(vehicleId: Long): ConsumableResponse<Any> {
        val response = api.initVehicle(ConsumableInitVehicleRequest(vehicleId))
        return response.body() ?: ConsumableResponse(false, null, "응답이 없습니다.", "EMPTY_RESPONSE")
    }

    suspend fun update(request: ConsumableUpdateRequest): ConsumableResponse<Any> {
        val response = api.update(request)
        return response.body() ?: ConsumableResponse(false, null, "응답이 없습니다.", "EMPTY_RESPONSE")
    }

    suspend fun setUsed(id: Long, isUsed: Int): ConsumableResponse<Any> {
        val response = api.setUsed(ConsumableSetUsedRequest(id, isUsed))
        return response.body() ?: ConsumableResponse(false, null, "응답이 없습니다.", "EMPTY_RESPONSE")
    }

    suspend fun createCustom(request: ConsumableCreateCustomRequest): ConsumableResponse<Any> {
        val response = api.createCustom(request)
        return response.body() ?: ConsumableResponse(false, null, "응답이 없습니다.", "EMPTY_RESPONSE")
    }

    suspend fun delete(id: Long): ConsumableResponse<Any> {
        val response = api.delete(ConsumableDeleteRequest(id))
        return response.body() ?: ConsumableResponse(false, null, "응답이 없습니다.", "EMPTY_RESPONSE")
    }
}