package com.comkan.truck119.data.auth

data class UserDto(
    val id: Long = 0,
    val kakao_id: String? = null,
    val nickname: String? = null,
    val email: String? = null,
    val profile_image_url: String? = null,
    val user_type: String = "pending",

    // 정비소 승인 여부 판단용
    // null이면 승인 대기, 값이 있으면 승인 완료
    val repair_shop_id: Long? = null
)