package com.comkan.truck119.data.repairshop

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface KakaoPlaceApi {

    @GET("v2/local/search/keyword.json")
    suspend fun searchKeyword(
        @Header("Authorization") authorization: String,
        @Query("query") query: String,
        @Query("category_group_code") categoryGroupCode: String? = null,
        @Query("size") size: Int = 15
    ): Response<KakaoPlaceSearchResponse>
}