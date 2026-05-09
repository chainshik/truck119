package com.comkan.truck119.data.repairshop

data class RepairShopSearchResponse(
    val success: Boolean,
    val data: Data?,
    val message: String?,
    val error_code: String?
) {
    data class Data(
        val items: List<RepairShopSimpleDto>?
    )
}