package com.comkan.truck119.data.auth

data class RepairCategoryResponse(
    val success: Boolean,
    val data: List<RepairCategoryDto>?,
    val message: String?
)