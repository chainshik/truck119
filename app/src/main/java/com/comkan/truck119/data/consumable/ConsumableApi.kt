package com.comkan.truck119.data.consumable

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface ConsumableApi {

    @GET("consumable.php")
    suspend fun list(
        @Query("mode") mode: String = "list",
        @Query("vehicle_id") vehicleId: Long
    ): Response<ConsumableResponse<List<ConsumableDto>>>

    @GET("consumable.php")
    suspend fun masterList(
        @Query("mode") mode: String = "master_list"
    ): Response<ConsumableResponse<List<ConsumableDto>>>

    @POST("consumable.php?mode=init_vehicle")
    suspend fun initVehicle(
        @Body request: ConsumableInitVehicleRequest
    ): Response<ConsumableResponse<Any>>

    @POST("consumable.php?mode=update")
    suspend fun update(
        @Body request: ConsumableUpdateRequest
    ): Response<ConsumableResponse<Any>>

    @POST("consumable.php?mode=set_used")
    suspend fun setUsed(
        @Body request: ConsumableSetUsedRequest
    ): Response<ConsumableResponse<Any>>

    @POST("consumable.php?mode=create_custom")
    suspend fun createCustom(
        @Body request: ConsumableCreateCustomRequest
    ): Response<ConsumableResponse<Any>>

    @POST("consumable.php?mode=delete")
    suspend fun delete(
        @Body request: ConsumableDeleteRequest
    ): Response<ConsumableResponse<Any>>
}