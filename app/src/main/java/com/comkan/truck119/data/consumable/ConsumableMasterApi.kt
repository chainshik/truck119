package com.comkan.truck119.data.consumable

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface ConsumableMasterApi {

    @GET("consumable.php")
    suspend fun getConsumableMasterList(
        @Query("mode") mode: String = "master_list"
    ): Response<ConsumableMasterResponse>
}