package com.shani.taskmanagmentapp.ui.createtask

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shani.taskmanagmentapp.domain.model.Task
import com.shani.taskmanagmentapp.domain.usecase.CreateTaskUseCase
import com.shani.taskmanagmentapp.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CreateTaskViewModel @Inject constructor(
    private val createTaskUseCase: CreateTaskUseCase,
    private val imageUploader: com.shani.taskmanagmentapp.data.remote.ImageUploader
) : ViewModel() {

    private val _createState = MutableStateFlow<Resource<Task>>(Resource.Error(""))
    val createState: StateFlow<Resource<Task>> = _createState.asStateFlow()

    fun createTask(
        title: String,
        description: String,
        imageUri: android.net.Uri?,
        lat: Double?,
        lng: Double?,
        contentResolver: android.content.ContentResolver
    ) {
        viewModelScope.launch {
            _createState.value = Resource.Loading()

            runCatching {
                val uploadedUrl = if (imageUri != null) {
                    imageUploader.uploadImage(contentResolver, imageUri)
                } else null

                createTaskUseCase(
                    title = title.trim(),
                    description = description.trim(),
                    imageUrl = uploadedUrl,
                    lat = lat,
                    lng = lng
                )
            }.onSuccess {
                _createState.value = Resource.Success(it)
            }.onFailure {
                _createState.value = Resource.Error(it.message ?: "Create failed")
            }
        }
    }
}
