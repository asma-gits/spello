package com.example.spellowordgame.data.models

data class BaseResponse<T>(
    val success: Boolean,
    val data: T?,
    val message: String?
)
