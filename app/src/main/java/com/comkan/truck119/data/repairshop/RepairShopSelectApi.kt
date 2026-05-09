package com.comkan.truck119.data.repairshop

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.Query

interface RepairShopSelectApi {

    @GET("repair_shop.php")
    suspend fun searchRepairShops(
        @Query("mode") mode: String = "search",
        @Query("keyword") keyword: String
    ): Response<RepairShopSearchResponse>

    @POST("repair_shop.php?mode=create_from_kakao")
    suspend fun createFromKakao(
        @Body request: KakaoCreateRepairShopRequest
    ): Response<RepairShopCreateResponse>
}

data class RepairShopCreateResponse(
    val success: Boolean,
    val data: RepairShopSimpleDto?,
    val message: String?,
    val error_code: String?
)