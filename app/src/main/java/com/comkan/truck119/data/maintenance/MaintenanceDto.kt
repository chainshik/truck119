package com.comkan.truck119.data.maintenance

data class MaintenanceListResponse(
    val success: Boolean,
    val data: List<MaintenanceListItem>?,
    val message: String?,
    val error_code: String?
)

data class MaintenanceDetailResponse(
    val success: Boolean,
    val data: MaintenanceDetail?,
    val message: String?,
    val error_code: String?
)

data class MaintenanceSimpleResponse(
    val success: Boolean,
    val data: MaintenanceIdData?,
    val message: String?,
    val error_code: String?
)

data class MaintenanceIdData(
    val id: Long?
)

data class MaintenanceListItem(
    val id: Long,
    val user_id: Long?,
    val vehicle_id: Long?,
    val repair_shop_id: Long?,

    val maintenance_mode: String?,
    val maintenance_type: String?,
    val target_type: String?,

    val repair_category_id: Long?,
    val repair_category_name: String?,

    val shop_name_snapshot: String?,
    val content: String?,
    val maintenance_date: String?,
    val mileage: Int?,
    val cost: Int?,
    val is_public: Int?,

    val created_at: String?,

    val vehicle_number: String?,
    val vehicle_name: String?,
    val vehicle_model_name: String?,

    val repair_shop_name: String?,
    val consumable_names: String?,
    val has_due_soon: Int?
)

data class MaintenanceDetail(
    val id: Long,
    val user_id: Long?,
    val vehicle_id: Long?,
    val repair_shop_id: Long?,

    val maintenance_mode: String?,
    val maintenance_type: String?,
    val target_type: String?,

    val repair_category_id: Long?,
    val repair_category_name: String?,

    val shop_name_snapshot: String?,
    val content: String?,
    val maintenance_date: String?,
    val mileage: Int?,
    val cost: Int?,
    val is_public: Int?,

    val created_at: String?,
    val updated_at: String?,

    val vehicle_number: String?,
    val vehicle_name: String?,
    val vehicle_model_name: String?,

    val repair_shop_name: String?,

    val consumables: List<MaintenanceConsumable>?,
    val photos: List<MaintenancePhoto>?
)

data class MaintenanceConsumable(
    val id: Long?,
    val maintenance_record_id: Long?,
    val consumable_item_id: Long?,
    val consumable_name: String?,

    val current_mileage: Int?,
    val cycle_km: Int?,
    val cycle_month: Int?,
    val next_change_km: Int?,
    val next_change_date: String?,
    val is_due_soon: Int?
)

data class MaintenancePhoto(
    val id: Long?,
    val maintenance_record_id: Long?,
    val photo_url: String?,
    val sort_order: Int?
)

data class MaintenanceCreateRequest(
    val vehicle_id: Long? = null,
    val repair_shop_id: Long? = null,

    val maintenance_mode: String,
    val maintenance_type: String = "REGULAR",
    val target_type: String? = null,

    val repair_category_id: Long? = null,
    val repair_category_name: String,

    val shop_name_snapshot: String? = null,
    val content: String,

    val maintenance_date: String,
    val mileage: Int,
    val cost: Int? = null,
    val is_public: Int = 1,

    val consumables: List<MaintenanceConsumableRequest> = emptyList(),
    val photos: List<MaintenancePhotoRequest> = emptyList()
)

data class MaintenanceUpdateRequest(
    val id: Long,

    val vehicle_id: Long? = null,
    val repair_shop_id: Long? = null,

    val maintenance_mode: String,
    val maintenance_type: String = "REGULAR",
    val target_type: String? = null,

    val repair_category_id: Long? = null,
    val repair_category_name: String,

    val shop_name_snapshot: String? = null,
    val content: String,

    val maintenance_date: String,
    val mileage: Int,
    val cost: Int? = null,
    val is_public: Int = 1,

    val consumables: List<MaintenanceConsumableRequest> = emptyList(),
    val photos: List<MaintenancePhotoRequest> = emptyList()
)

data class MaintenanceDeleteRequest(
    val id: Long
)

data class MaintenanceConsumableRequest(
    val consumable_item_id: Long? = null,
    val consumable_name: String,
    val cycle_km: Int? = null,
    val cycle_month: Int? = null
)

data class MaintenancePhotoRequest(
    val photo_url: String
)

data class DueSoonResponse(
    val success: Boolean,
    val data: List<DueSoonItem>?,
    val message: String?,
    val error_code: String?
)

data class DueSoonItem(
    val id: Long?,
    val maintenance_record_id: Long?,
    val consumable_item_id: Long?,
    val consumable_name: String?,
    val current_mileage: Int?,
    val next_change_km: Int?,
    val next_change_date: String?,
    val days_left: Int?,

    val vehicle_id: Long?,
    val vehicle_number: String?,
    val vehicle_name: String?,
    val vehicle_model_name: String?
)

data class FavoriteShopResponse(
    val success: Boolean,
    val data: List<FavoriteRepairShopItem>?,
    val message: String?,
    val error_code: String?
)

data class FavoriteRepairShopItem(
    val id: Long?,
    val user_id: Long?,
    val repair_shop_id: Long?,
    val custom_shop_name: String?,
    val visit_count: Int?,
    val last_visited_at: String?,

    val shop_name: String?,
    val sido: String?,
    val sigungu: String?,
    val address: String?,
    val latitude: Double?,
    val longitude: Double?,
    val main_specialty: String?,
    val is_mobile_service: Int?
)

data class ShopPublicMaintenanceResponse(
    val success: Boolean,
    val data: List<ShopPublicMaintenanceItem>?,
    val message: String?,
    val error_code: String?
)

data class ShopPublicMaintenanceItem(
    val id: Long?,
    val maintenance_date: String?,
    val repair_category_name: String?,
    val content: String?,
    val vehicle_name: String?,
    val vehicle_model_name: String?,
    val consumable_names: String?
)