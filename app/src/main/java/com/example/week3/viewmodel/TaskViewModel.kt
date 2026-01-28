package com.example.week3.viewmodel

import com.example.week3.model.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TaskViewModel : ViewModel() {
    // coroutines StateFlow
    private val _uiState = MutableStateFlow(TaskUiState())
    val uiState: StateFlow<TaskUiState> = _uiState.asStateFlow()

    // Selected task
    private val _selectedTask = MutableStateFlow<Task?>(null)
    val selectedTask: StateFlow<Task?> = _selectedTask

    // Mock datan init
    init {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            try {
                _uiState.value = _uiState.value.copy(
                    tasks = mockTasks,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.message
                )
            }
        }
    }

    // Funktiot
    fun addTask(newTitle: String) {
        if (newTitle.isEmpty()) return
        val newTask = Task(
            title = newTitle,
            description = "",
            dueDate = "",
            done = false
        )
        _uiState.value = _uiState.value.copy(
            tasks = _uiState.value.tasks + newTask,
        )
    }

    fun toggleDone(id: String) {
        _uiState.value = _uiState.value.copy(
            tasks = _uiState.value.tasks.map { task ->
                if (task.id == id) { task.copy(done = ! task.done) }
                else { task }
            }
        )
    }

    fun updateTask(update: Task) {
        _uiState.value = _uiState.value.copy(
            tasks = _uiState.value.tasks.map {
                if (it.id == update.id) update else it
            },
        )
        _selectedTask.value = null
    }

    fun removeTask(id: String) {
        _uiState.value = _uiState.value.copy(
            tasks = _uiState.value.tasks.filter { it.id != id }
        )
    }

    fun sortByDueDate() {
        _uiState.value = _uiState.value.copy(
            tasks = _uiState.value.tasks.sortedBy { it.dueDate }
        )
    }

    fun setFilter(filter: TaskFilter) {
        _uiState.value = _uiState.value.copy(filter = filter)
    }

    fun getFilteredTasks(): List<Task> {
        return when (_uiState.value.filter) {
            TaskFilter.ALL -> _uiState.value.tasks
            TaskFilter.COMPLETED -> _uiState.value.tasks.filter { it.done }
        }
    }

    fun selectTask(task: Task) {
        _selectedTask.value = task
    }

    fun unselectTask() {
        _selectedTask.value = null
    }
}