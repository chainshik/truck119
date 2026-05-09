package com.comkan.truck119.data.maintenance

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface MaintenanceApi {

    @GET("maintenance.php")
    suspend fun getMaintenanceList(
        @Query("mode") mode: String = "list",
        @Query("vehicle_id") vehicleId: Long? = null
    ): Response<MaintenanceListResponse>

    @GET("maintenance.php")
    suspend fun getMaintenanceDetail(
        @Query("mode") mode: String = "detail",
        @Query("id") id: Long
    ): Response<MaintenanceDetailResponse>

    @POST("maintenance.php?mode=create")
    suspend fun createMaintenance(
        @Body request: MaintenanceCreateRequest
    ): Response<MaintenanceSimpleResponse>

    @POST("maintenance.php?mode=update")
    suspend fun updateMaintenance(
        @Body request: MaintenanceUpdateRequest
    ): Response<MaintenanceSimpleResponse>

    @POST("maintenance.php?mode=delete")
    suspend fun deleteMaintenance(
        @Body request: MaintenanceDeleteRequest
    ): Response<MaintenanceSimpleResponse>

    @GET("maintenance.php")
    suspend fun getDueSoonList(
        @Query("mode") mode: String = "due_soon"
    ): Response<DueSoonResponse>

    @GET("maintenance.php")
    suspend fun getFavoriteRepairShops(
        @Query("mode") mode: String = "favorite_shops"
    ): Response<FavoriteShopResponse>

    @GET("maintenance.php")
    suspend fun getShopPublicMaintenanceRecords(
        @Query("mode") mode: String = "shop_public_records",
        @Query("repair_shop_id") repairShopId: Long
    ): Response<ShopPublicMaintenanceResponse>
}