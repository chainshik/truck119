package com.comkan.truck119.data.vehicle

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface VehicleApi {

    @GET("vehicle.php?mode=list")
    suspend fun getVehicles(): Response<VehicleListResponse>

    @GET("vehicle.php?mode=brands")
    suspend fun getBrands(): Response<VehicleBrandListResponse>

    @GET("vehicle.php?mode=models")
    suspend fun getModels(
        @Query("brand_id") brandId: Long
    ): Response<VehicleModelListResponse>

    @GET("vehicle.php?mode=types")
    suspend fun getTypes(): Response<VehicleTypeListResponse>

    @POST("vehicle.php?mode=create")
    suspend fun createVehicle(
        @Body request: VehicleSaveRequest
    ): Response<VehicleSaveResponse>

    @POST("vehicle.php?mode=update")
    suspend fun updateVehicle(
        @Body request: VehicleSaveRequest
    ): Response<VehicleSaveResponse>

    @POST("vehicle.php?mode=delete")
    suspend fun deleteVehicle(
        @Body request: VehicleDeleteRequest
    ): Response<VehicleSaveResponse>
}