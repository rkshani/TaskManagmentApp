package com.shani.taskmanagmentapp.data.remote.dto


data class BaseResponseDto<T>(
    val status: Boolean,
    val message: String,
    val data: T
)
