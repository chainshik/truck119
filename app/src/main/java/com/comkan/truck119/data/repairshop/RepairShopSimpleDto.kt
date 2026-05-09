package com.comkan.truck119.data.repairshop

data class RepairShopSimpleDto(
    val id: Long,
    val shop_name: String?,
    val phone_number: String?,
    val sido: String?,
    val sigungu: String?,
    val address: String?,
    val address_detail: String?,
    val latitude: Double?,
    val longitude: Double?,
    val is_mobile_service: Int?,
    val kakao_place_id: String?,
    val source_type: String?
)