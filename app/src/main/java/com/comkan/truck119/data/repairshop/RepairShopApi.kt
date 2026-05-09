package com.comkan.truck119.data.repairshop

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface RepairShopApi {

    // 내 정비소 조회
    @GET("repair_shop.php?mode=my_shop")
    suspend fun getMyRepairShop(): Response<RepairShopMyResponse>

    // 정비소 수정
    @POST("repair_shop.php?mode=update_my_shop")
    suspend fun updateMyRepairShop(
        @Body request: RepairShopUpdateRequest
    ): Response<RepairShopMyResponse>
}