package com.shani.taskmanagmentapp.data.remote.dto

data class TaskDto(
    val id: String?,
    val title: String?,
    val description: String?,
    val image_url: String?,
    val latitude: Double?,
    val longitude: Double?,
    val created_at: String?
)
