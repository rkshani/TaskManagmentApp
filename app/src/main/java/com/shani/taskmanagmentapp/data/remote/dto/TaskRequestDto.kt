package com.shani.taskmanagmentapp.data.remote.dto

data class TaskRequestDto(
    val title: String,
    val description: String,
    val image: String?,
    val latitude: Double,
    val longitude: Double
)

