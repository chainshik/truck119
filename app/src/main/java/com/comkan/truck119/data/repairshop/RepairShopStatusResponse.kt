package com.comkan.truck119.data.repairshop

data class RepairShopStatusResponse(
    val success: Boolean,
    val data: Data?,
    val message: String?,
    val error_code: String?
) {
    data class Data(
        val claim: Claim?
    )

    data class Claim(
        val id: Long,
        val shop_name: String?,
        val status: String?,
        val admin_memo: String?
    )
}