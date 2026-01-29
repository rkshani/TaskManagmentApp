package com.shani.taskmanagmentapp.domain.usecase

import com.shani.taskmanagmentapp.domain.repository.TaskRepository
import javax.inject.Inject

class GetAllTasksUseCase @Inject constructor(
    private val repo: TaskRepository
) {
    suspend operator fun invoke() = repo.getTasks()
}
