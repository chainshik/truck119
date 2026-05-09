package com.comkan.truck119.data.vehicle

data class VehicleListResponse(
    val success: Boolean,
    val data: VehicleListData?,
    val message: String?,
    val error_code: String?
)

data class VehicleListData(
    val items: List<VehicleDto>
)

data class VehicleDto(
    val id: Long,
    val brand_id: Long?,
    val brand_name: String?,
    val model_id: Long?,
    val model_name: String?,
    val type_code: String?,
    val type_name: String?,
    val vehicle_number: String?,
    val vehicle_name: String?,
    val year: Int?,
    val odometer_km: Int,
    val is_main: Int
)

data class VehicleBrandListResponse(
    val success: Boolean,
    val data: VehicleBrandListData?,
    val message: String?,
    val error_code: String?
)

data class VehicleBrandListData(
    val items: List<VehicleBrandDto>
)

data class VehicleBrandDto(
    val id: Long,
    val name: String
)

data class VehicleModelListResponse(
    val success: Boolean,
    val data: VehicleModelListData?,
    val message: String?,
    val error_code: String?
)

data class VehicleModelListData(
    val items: List<VehicleModelDto>
)

data class VehicleModelDto(
    val id: Long,
    val brand_id: Long,
    val name: String
)

data class VehicleTypeListResponse(
    val success: Boolean,
    val data: VehicleTypeListData?,
    val message: String?,
    val error_code: String?
)

data class VehicleTypeListData(
    val items: List<VehicleTypeDto>
)

data class VehicleTypeDto(
    val code: String,
    val name: String
)

data class VehicleSaveRequest(
    val id: Long? = null,
    val brand_id: Long?,
    val model_id: Long?,
    val type_code: String?,
    val vehicle_number: String,
    val year: Int?,
    val odometer_km: Int,
    val is_main: Int = 0
)

data class VehicleDeleteRequest(
    val id: Long
)

data class VehicleSaveResponse(
    val success: Boolean,
    val data: VehicleSaveData?,
    val message: String?,
    val error_code: String?
)

data class VehicleSaveData(
    val id: Long?
)