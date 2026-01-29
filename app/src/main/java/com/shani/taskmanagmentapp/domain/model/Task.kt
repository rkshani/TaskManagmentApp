package com.shani.taskmanagmentapp.domain.model

data class Task(
    val id: String,
    val title: String,
    val description: String,
    val imageUrl: String?,
    val latitude: Double?,
    val longitude: Double?
)
