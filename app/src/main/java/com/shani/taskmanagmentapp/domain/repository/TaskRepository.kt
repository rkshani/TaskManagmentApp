package com.shani.taskmanagmentapp.domain.repository

import com.shani.taskmanagmentapp.domain.model.Task

interface TaskRepository {
    suspend fun getTasks(): List<Task>
    suspend fun getTaskDetail(id: String): Task
    suspend fun createTask(
        title: String,
        description: String,
        imageUrl: String?,
        lat: Double?,
        lng: Double?
    ): Task
}
