package com.shani.taskmanagmentapp.domain.usecase

import com.shani.taskmanagmentapp.domain.repository.TaskRepository
import javax.inject.Inject

class CreateTaskUseCase @Inject constructor(
    private val repo: TaskRepository
) {
    suspend operator fun invoke(
        title: String,
        description: String,
        imageUrl: String?,
        lat: Double?,
        lng: Double?
    ) = repo.createTask(title, description, imageUrl, lat, lng)
}
