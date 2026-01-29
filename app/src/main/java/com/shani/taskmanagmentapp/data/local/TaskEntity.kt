package com.shani.taskmanagmentapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val imageUrl: String?,
    val latitude: Double?,
    val longitude: Double?,
    val updatedAt: Long = System.currentTimeMillis()
)
