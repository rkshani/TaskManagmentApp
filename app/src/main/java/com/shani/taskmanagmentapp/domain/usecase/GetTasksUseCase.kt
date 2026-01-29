package com.shani.taskmanagmentapp.domain.usecase

import com.shani.taskmanagmentapp.domain.repository.TaskRepository

class GetTasksUseCase(private val repo: TaskRepository) {
    suspend operator fun invoke() = repo.getTasks()
}
