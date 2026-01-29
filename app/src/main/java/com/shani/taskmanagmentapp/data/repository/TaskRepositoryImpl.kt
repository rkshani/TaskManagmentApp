package com.shani.taskmanagmentapp.data.repository

import android.content.Context
import com.shani.taskmanagmentapp.data.local.TaskDao
import com.shani.taskmanagmentapp.data.remote.api.TaskApiService
import com.shani.taskmanagmentapp.data.remote.dto.CreateTaskRequestDto
import com.shani.taskmanagmentapp.domain.model.Task
import com.shani.taskmanagmentapp.domain.repository.TaskRepository
import com.shani.taskmanagmentapp.utils.isInternetAvailable
import com.shani.taskmanagmentapp.utils.toDomain
import com.shani.taskmanagmentapp.utils.toEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class TaskRepositoryImpl @Inject constructor(
    private val api: TaskApiService,
    private val dao: TaskDao,
    @ApplicationContext private val context: Context
) : TaskRepository {

    override suspend fun getTasks(): List<Task> {
        return if (isInternetAvailable(context)) {
            // online → api → cache
            val remote = api.getTasks().map { it.toDomain() }
            dao.upsertAll(remote.map { it.toEntity() })
            remote
        } else {

            dao.getAll().map { it.toDomain() }
        }
    }

    override suspend fun getTaskDetail(id: String): Task {
        return if (isInternetAvailable(context)) {
            val dto = api.getTaskById("eq.$id").firstOrNull()
                ?: throw Exception("Task not found")
            val task = dto.toDomain()
            dao.upsert(task.toEntity())
            task
        } else {
            dao.getById(id)?.toDomain()
                ?: throw Exception("No cached task found")
        }
    }

    override suspend fun createTask(
        title: String,
        description: String,
        imageUrl: String?,
        lat: Double?,
        lng: Double?
    ): Task {
        if (!isInternetAvailable(context)) {
            throw Exception("No Internet Connection. Task counld'nt be created.")
        }

        val body = CreateTaskRequestDto(
            title = title,
            description = description,
            image_url = imageUrl,
            latitude = lat,
            longitude = lng
        )

        val dto = api.createTask(body).firstOrNull()
            ?: throw Exception("Task creation failed")

        val task = dto.toDomain()
        dao.upsert(task.toEntity())
        return task
    }
}
