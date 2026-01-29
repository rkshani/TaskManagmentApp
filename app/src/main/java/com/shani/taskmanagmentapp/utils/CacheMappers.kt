package com.shani.taskmanagmentapp.utils

import com.shani.taskmanagmentapp.data.local.TaskEntity
import com.shani.taskmanagmentapp.domain.model.Task

fun TaskEntity.toDomain() = Task(
    id = id,
    title = title,
    description = description,
    imageUrl = imageUrl,
    latitude = latitude,
    longitude = longitude
)

fun Task.toEntity() = TaskEntity(
    id = id,
    title = title,
    description = description,
    imageUrl = imageUrl,
    latitude = latitude,
    longitude = longitude
)
