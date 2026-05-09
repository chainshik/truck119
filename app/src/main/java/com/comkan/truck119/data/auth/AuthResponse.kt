package com.comkan.truck119.data.auth

data class AuthResponse(
    val success: Boolean = false,
    val data: Data? = null,
    val message: String? = null,
    val error_code: String? = null
) {
    data class Data(
        val is_registered: Boolean = false,
        val needs_join: Boolean = false,
        val user: UserDto? = null,
        val access_token: String? = null,
        val refresh_token: String? = null,
        val user_id: Long? = null,
        val user_type: String? = null,
        val repair_shop_id: Long? = null
    )
}