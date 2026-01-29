package com.shani.taskmanagmentapp.domain.usecase

import com.shani.taskmanagmentapp.domain.repository.TaskRepository
import javax.inject.Inject

class GetTaskByIdUseCase @Inject constructor(
    private val repo: TaskRepository
) {
    suspend operator fun invoke(id: String) = repo.getTaskDetail(id)
}
