package com.comkan.truck119.data.consumable

data class ConsumableMasterResponse(
    val success: Boolean,
    val data: List<ConsumableMasterItem>?,
    val message: String?,
    val error_code: String?
)

data class ConsumableMasterItem(
    val id: Long,
    val item_name: String?,
    val category_name: String?,
    val default_cycle_km: Int?,
    val default_cycle_month: Int?,
    val is_active: Int?
)