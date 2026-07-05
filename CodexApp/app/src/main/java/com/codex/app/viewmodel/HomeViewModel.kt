package com.codex.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.codex.app.data.db.entities.Todo
import com.codex.app.data.repository.FocusRepository
import com.codex.app.data.repository.TodoRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class HomeViewModel(
    private val todoRepository: TodoRepository,
    private val focusRepository: FocusRepository
) : ViewModel() {

    val activeTodos = todoRepository.activeTodos.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val completedCount = todoRepository.completedCount.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    val activeCount = todoRepository.activeCount.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    val todayFocusSeconds = focusRepository.getTodayTotalDuration().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    fun addTodo(title: String) {
        viewModelScope.launch {
            todoRepository.addTodo(title)
        }
    }

    fun toggleTodo(id: Long, completed: Boolean) {
        viewModelScope.launch {
            todoRepository.toggleTodo(id, completed)
        }
    }

    fun deleteTodo(todo: Todo) {
        viewModelScope.launch {
            todoRepository.deleteTodo(todo)
        }
    }

    class Factory(
        private val todoRepository: TodoRepository,
        private val focusRepository: FocusRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HomeViewModel(todoRepository, focusRepository) as T
        }
    }
}
