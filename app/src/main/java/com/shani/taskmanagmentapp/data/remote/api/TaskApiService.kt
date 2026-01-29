package com.shani.taskmanagmentapp.data.remote.api

import com.shani.taskmanagmentapp.data.remote.dto.CreateTaskRequestDto
import com.shani.taskmanagmentapp.data.remote.dto.TaskDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query

interface TaskApiService {

    @GET("rest/v1/tasks")
    suspend fun getTasks(
        @Query("select") select: String = "*",
        @Query("order") order: String = "created_at.desc"
    ): List<TaskDto>

    @GET("rest/v1/tasks")
    suspend fun getTaskById(
        @Query("id") idFilter: String, // "eq.<id>"
        @Query("select") select: String = "*"
    ): List<TaskDto>

    @POST("rest/v1/tasks")
    suspend fun createTask(
        @Body body: CreateTaskRequestDto,
        @Header("Prefer") prefer: String = "return=representation"
    ): List<TaskDto>
}
