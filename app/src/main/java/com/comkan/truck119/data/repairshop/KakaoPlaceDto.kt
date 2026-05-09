package com.comkan.truck119.data.repairshop

data class KakaoPlaceSearchResponse(
    val documents: List<KakaoPlaceDto>
)

data class KakaoPlaceDto(
    val id: String,
    val place_name: String,
    val phone: String?,
    val address_name: String?,
    val road_address_name: String?,
    val x: String?,
    val y: String?
)

data class KakaoCreateRepairShopRequest(
    val kakao_place_id: String,
    val shop_name: String,
    val phone_number: String?,
    val address: String?,
    val road_address: String?,
    val latitude: Double?,
    val longitude: Double?
)