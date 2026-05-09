package com.comkan.truck119.data.auth

data class KakaoCheckRequest(
    val kakao_id: String,
    val nickname: String,
    val email: String?,
    val profile_image_url: String?
)