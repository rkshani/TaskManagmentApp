package com.shani.taskmanagmentapp.ui.tasklist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shani.taskmanagmentapp.domain.model.Task
import com.shani.taskmanagmentapp.domain.usecase.GetAllTasksUseCase
import com.shani.taskmanagmentapp.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TaskListViewModel @Inject constructor(
    private val getAllTasksUseCase: GetAllTasksUseCase
) : ViewModel() {

    private val _tasksState = MutableStateFlow<Resource<List<Task>>>(Resource.Loading())
    val tasksState: StateFlow<Resource<List<Task>>> = _tasksState.asStateFlow()

    init { fetchTasks() }

    fun fetchTasks() {
        viewModelScope.launch {
            _tasksState.value = Resource.Loading()
            runCatching { getAllTasksUseCase() }
                .onSuccess { _tasksState.value = Resource.Success(it) }
                .onFailure { _tasksState.value = Resource.Error(it.message ?: "Failed") }
        }
    }
}
