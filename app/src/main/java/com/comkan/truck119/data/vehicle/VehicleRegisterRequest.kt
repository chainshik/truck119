package com.comkan.truck119.data.vehicle

data class VehicleRegisterRequest(
    val brand_id: Long?,
    val model_id: Long?,
    val type_code: String?,
    val vehicle_number: String,
    val vehicle_name: String?,
    val year: Int?,
    val odometer_km: Int
)