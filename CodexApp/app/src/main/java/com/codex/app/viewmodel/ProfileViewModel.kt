package com.codex.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.codex.app.data.repository.FocusRepository
import com.codex.app.data.repository.TodoRepository
import com.codex.app.data.repository.UserStatsRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val focusRepository: FocusRepository,
    private val todoRepository: TodoRepository,
    private val userStatsRepository: UserStatsRepository
) : ViewModel() {

    val stats = userStatsRepository.stats.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    // Additional stats that might not be in UserStats yet
    private val _totalFocusSeconds = MutableStateFlow(0L)
    val totalFocusSeconds: StateFlow<Long> = _totalFocusSeconds

    private val _totalCompletedTodos = MutableStateFlow(0)
    val totalCompletedTodos: StateFlow<Int> = _totalCompletedTodos

    private val _totalActiveDays = MutableStateFlow(0)
    val totalActiveDays: StateFlow<Int> = _totalActiveDays

    init {
        viewModelScope.launch {
            _totalFocusSeconds.value = focusRepository.getTotalDuration()
            _totalActiveDays.value = focusRepository.getTotalActiveDays()
            todoRepository.completedCount.collect { count ->
                _totalCompletedTodos.value = count
            }
        }
    }

    class Factory(
        private val focusRepository: FocusRepository,
        private val todoRepository: TodoRepository,
        private val userStatsRepository: UserStatsRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ProfileViewModel(focusRepository, todoRepository, userStatsRepository) as T
        }
    }
}
