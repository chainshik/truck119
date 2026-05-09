package com.comkan.truck119.data.consumable

data class ConsumableResponse<T>(
    val success: Boolean,
    val data: T?,
    val message: String?,
    val error_code: String?
)

data class ConsumableDto(
    val id: Long,
    val user_id: Long?,
    val vehicle_id: Long?,
    val consumable_item_id: Long?,
    val custom_name: String?,
    val item_name: String?,
    val item_code: String?,
    val category_name: String?,
    val last_replaced_at: String?,
    val last_mileage: Int?,
    val replace_cycle_km: Int?,
    val replace_cycle_month: Int?,
    val is_used: Int,
    val is_custom: Int,
    val memo: String?,
    val status: String?,
    val remain_km: Int?,
    val created_at: String?,
    val updated_at: String?
)

data class ConsumableUpdateRequest(
    val id: Long,
    val last_replaced_at: String?,
    val last_mileage: Int?,
    val replace_cycle_km: Int?,
    val replace_cycle_month: Int?,
    val memo: String?
)

data class ConsumableSetUsedRequest(
    val id: Long,
    val is_used: Int
)

data class ConsumableCreateCustomRequest(
    val vehicle_id: Long,
    val custom_name: String,
    val replace_cycle_km: Int?,
    val replace_cycle_month: Int?,
    val memo: String?
)

data class ConsumableDeleteRequest(
    val id: Long
)

data class ConsumableInitVehicleRequest(
    val vehicle_id: Long
)