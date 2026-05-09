package com.comkan.truck119.data.vehicle

data class VehicleRegisterResponse(
    val success: Boolean,
    val data: Data?,
    val message: String?,
    val error_code: String?
) {
    data class Data(
        val id: Long
    )
}