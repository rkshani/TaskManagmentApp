package com.shani.taskmanagmentapp.data.remote.dto

data class CreateTaskRequestDto(
    val title: String,
    val description: String,
    val image_url: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null
)
