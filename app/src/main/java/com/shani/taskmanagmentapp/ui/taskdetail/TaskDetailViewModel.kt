package com.shani.taskmanagmentapp.ui.taskdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shani.taskmanagmentapp.domain.model.Task
import com.shani.taskmanagmentapp.domain.usecase.GetTaskByIdUseCase
import com.shani.taskmanagmentapp.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TaskDetailViewModel @Inject constructor(
    private val getTaskByIdUseCase: GetTaskByIdUseCase
) : ViewModel() {

    private val _taskState = MutableStateFlow<Resource<Task>>(Resource.Loading())
    val taskState: StateFlow<Resource<Task>> = _taskState.asStateFlow()

    fun loadTask(id: String) {
        viewModelScope.launch {
            _taskState.value = Resource.Loading()
            runCatching { getTaskByIdUseCase(id) }
                .onSuccess { _taskState.value = Resource.Success(it) }
                .onFailure { _taskState.value = Resource.Error(it.message ?: "Failed") }
        }
    }
}
