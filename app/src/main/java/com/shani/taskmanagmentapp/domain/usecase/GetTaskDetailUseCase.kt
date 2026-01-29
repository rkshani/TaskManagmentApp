package com.shani.taskmanagmentapp.domain.usecase

import com.shani.taskmanagmentapp.domain.repository.TaskRepository

class GetTaskDetailUseCase(private val repo: TaskRepository) {
    suspend operator fun invoke(id: String) = repo.getTaskDetail(id)
}
