package com.codex.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.codex.app.data.repository.FocusRepository
import com.codex.app.data.repository.UserStatsRepository
import com.codex.app.ui.components.TimerState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class TimerViewModel(
    private val focusRepository: FocusRepository,
    private val userStatsRepository: UserStatsRepository
) : ViewModel() {

    private var _timerState = MutableStateFlow(TimerState.IDLE)
    val timerState: StateFlow<TimerState> = _timerState

    private val _displaySeconds = MutableStateFlow(0)
    val displaySeconds: StateFlow<Int> = _displaySeconds

    private var startTimeMs = 0L
    private var pausedElapsed = 0L
    private var tickJob: Job? = null

    val todayFocusSeconds = focusRepository.getTodayTotalDuration().stateIn(
        scope = viewModelScope, started = SharingStarted.WhileSubscribed(5000), initialValue = 0
    )

    val allSessions = focusRepository.allSessions.stateIn(
        scope = viewModelScope, started = SharingStarted.WhileSubscribed(5000), initialValue = emptyList()
    )

    fun start() {
        if (_timerState.value == TimerState.PAUSED) {
            startTimeMs = System.currentTimeMillis()
            _timerState.value = TimerState.RUNNING
            startTick()
        } else {
            pausedElapsed = 0
            _displaySeconds.value = 0
            startTimeMs = System.currentTimeMillis()
            _timerState.value = TimerState.RUNNING
            startTick()
        }
    }

    fun pause() {
        if (_timerState.value == TimerState.RUNNING) {
            pausedElapsed += (System.currentTimeMillis() - startTimeMs) / 1000
            startTimeMs = 0
            tickJob?.cancel()
            _timerState.value = TimerState.PAUSED
        }
    }

    fun stop(taskName: String) {
        val final = pausedElapsed + if (startTimeMs > 0) (System.currentTimeMillis() - startTimeMs) / 1000 else 0
        tickJob?.cancel()
        _timerState.value = TimerState.FINISHED
        _displaySeconds.value = 0
        pausedElapsed = 0
        startTimeMs = 0
        if (final > 0) {
            viewModelScope.launch {
                focusRepository.saveSession(taskName, final.toInt())
                userStatsRepository.addFocusTime(final.toInt())
            }
        }
    }

    private fun startTick() {
        tickJob?.cancel()
        tickJob = viewModelScope.launch {
            while (_timerState.value == TimerState.RUNNING) {
                delay(200L)
                val total = pausedElapsed + if (startTimeMs > 0) (System.currentTimeMillis() - startTimeMs) / 1000 else 0
                _displaySeconds.value = total.toInt()
            }
        }
    }

    class Factory(
        private val focusRepository: FocusRepository,
        private val userStatsRepository: UserStatsRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = TimerViewModel(focusRepository, userStatsRepository) as T
    }
}
