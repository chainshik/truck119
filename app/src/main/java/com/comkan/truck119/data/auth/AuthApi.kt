package com.comkan.truck119.data.auth

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface AuthApi {

    @POST("auth.php?mode=kakao_check")
    suspend fun kakaoCheck(
        @Body request: KakaoCheckRequest
    ): AuthResponse

    @POST("auth.php?mode=truck_owner_join")
    suspend fun joinTruckOwner(
        @Body request: TruckOwnerJoinRequest
    ): AuthResponse

    @POST("auth.php?mode=repair_shop_join")
    suspend fun joinRepairShop(
        @Body request: RepairShopJoinRequest
    ): AuthResponse

    @GET("repair_category.php")
    suspend fun getRepairCategories(): RepairCategoryResponse
}