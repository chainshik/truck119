package com.comkan.truck119.data.auth

data class RepairShopJoinRequest(
    val kakao_id: String,
    val nickname: String,
    val email: String?,
    val profile_image_url: String?,
    val shop_type: String,
    val shop_name: String,
    val main_specialty: String,
    val repair_category_ids: List<Int>,
    val company_phone: String,
    val mobile_phone: String,
    val sido: String,
    val sigungu: String,
    val address: String,
    val address_detail: String,
    val latitude: Double?,
    val longitude: Double?,
    val repair_summary: String,
    val is_mobile_service: Int
)