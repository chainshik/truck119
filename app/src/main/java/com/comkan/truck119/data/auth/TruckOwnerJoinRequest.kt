package com.comkan.truck119.data.auth

data class TruckOwnerJoinRequest(
    val kakao_id: String,
    val nickname: String,
    val email: String?,
    val profile_image_url: String?,
    val mobile_phone: String
)