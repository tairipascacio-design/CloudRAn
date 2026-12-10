package com.example.ui

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PulseTimerViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(PulseTimerUiState())
    val uiState: StateFlow<PulseTimerUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    fun selectDestination(destination: PulseDestination) {
        _uiState.update { it.copy(activeDestination = destination) }
    }

    fun toggleTheme() {
        _uiState.update { it.copy(darkTheme = !it.darkTheme) }
    }

    fun selectPreset(preset: TimerPreset, autoSwitchToTimer: Boolean = false) {
        stopTimerJob()
        _uiState.update { state ->
            state.copy(
                selectedPreset = preset,
                totalSeconds = preset.durationSeconds,
                remainingSeconds = preset.durationSeconds,
                status = TimerStatus.READY,
                activeDestination = if (autoSwitchToTimer) PulseDestination.TIMER else state.activeDestination
            )
        }
    }

    fun updateCustomMinutes(minutes: Int) {
        val clamped = minutes.coerceIn(1, 90)
        _uiState.update { it.copy(customDurationMinutes = clamped) }
    }

    fun applyCustomDuration() {
        stopTimerJob()
        val minutes = _uiState.value.customDurationMinutes
        val durationSec = minutes * 60
        _uiState.update { state ->
            state.copy(
                totalSeconds = durationSec,
                remainingSeconds = durationSec,
                status = TimerStatus.READY,
                activeDestination = PulseDestination.TIMER
            )
        }
    }

    fun toggleStartPause() {
        when (_uiState.value.status) {
            TimerStatus.RUNNING -> pauseTimer()
            TimerStatus.READY, TimerStatus.PAUSED -> startTimer()
            TimerStatus.COMPLETED -> {
                resetTimer()
                startTimer()
            }
        }
    }

    fun adjustMinutes(deltaMinutes: Int) {
        val deltaSeconds = deltaMinutes * 60
        _uiState.update { state ->
            val updatedRemaining = (state.remainingSeconds + deltaSeconds).coerceIn(60, 90 * 60)
            val updatedTotal = maxOf(state.totalSeconds, updatedRemaining)
            state.copy(
                totalSeconds = if (state.status == TimerStatus.READY) updatedRemaining else updatedTotal,
                remainingSeconds = updatedRemaining,
                status = if (state.status == TimerStatus.COMPLETED) TimerStatus.READY else state.status
            )
        }
        if (_uiState.value.status == TimerStatus.RUNNING) {
            startTimer()
        }
    }

    fun resetTimer() {
        stopTimerJob()
        _uiState.update { state ->
            state.copy(
                remainingSeconds = state.totalSeconds,
                status = TimerStatus.READY
            )
        }
    }

    private fun startTimer() {
        stopTimerJob()
        val initialRemaining = _uiState.value.remainingSeconds
        if (initialRemaining <= 0) return

        val endTimeMillis = SystemClock.elapsedRealtime() + (initialRemaining * 1000L)
        _uiState.update { it.copy(status = TimerStatus.RUNNING) }

        timerJob = viewModelScope.launch {
            while (true) {
                val millisLeft = endTimeMillis - SystemClock.elapsedRealtime()
                val secondsLeft = ((millisLeft + 999L) / 1000L).toInt().coerceAtLeast(0)

                _uiState.update { state ->
                    if (state.remainingSeconds != secondsLeft) {
                        state.copy(remainingSeconds = secondsLeft)
                    } else {
                        state
                    }
                }

                if (secondsLeft <= 0) {
                    onSessionCompleted()
                    break
                }
                delay(200L)
            }
        }
    }

    private fun pauseTimer() {
        stopTimerJob()
        _uiState.update { it.copy(status = TimerStatus.PAUSED) }
    }

    private fun onSessionCompleted() {
        stopTimerJob()
        _uiState.update { state ->
            val addedMinutes = if (state.selectedPreset.isBreak) {
                0
            } else {
                (state.totalSeconds / 60).coerceAtLeast(1)
            }
            state.copy(
                remainingSeconds = 0,
                status = TimerStatus.COMPLETED,
                completedSessions = state.completedSessions + 1,
                totalFocusedMinutes = state.totalFocusedMinutes + addedMinutes
            )
        }
    }

    private fun stopTimerJob() {
        timerJob?.cancel()
        timerJob = null
    }

    override fun onCleared() {
        stopTimerJob()
        super.onCleared()
    }
}
