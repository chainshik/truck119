package com.comkan.truck119.data.repairshop

data class RepairShopMyResponse(
    val success: Boolean,
    val data: RepairShopDto?,
    val message: String?,
    val error_code: String?
)

data class RepairShopDto(
    val id: Long,
    val shop_name: String?,
    val shop_type: String?,
    val brand_id: Int?,
    val company_phone: String?,
    val mobile_phone: String?,
    val main_specialty: String?,
    val sido: String?,
    val sigungu: String?,
    val address: String?,
    val address_detail: String?,
    val latitude: Double?,
    val longitude: Double?,
    val repair_summary: String?,
    val is_mobile_service: Int?
)