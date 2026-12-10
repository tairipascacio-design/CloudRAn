package com.example.ui

import androidx.annotation.StringRes
import com.example.R

enum class TimerStatus {
    READY,
    RUNNING,
    PAUSED,
    COMPLETED
}

enum class PulseDestination {
    TIMER,
    ROUTINES
}

data class TimerPreset(
    val id: String,
    @StringRes val titleRes: Int,
    @StringRes val descriptionRes: Int,
    val durationSeconds: Int,
    val isBreak: Boolean = false
)

val DefaultTimerPresets = listOf(
    TimerPreset(
        id = "focus",
        titleRes = R.string.preset_focus_title,
        descriptionRes = R.string.preset_focus_desc,
        durationSeconds = 25 * 60
    ),
    TimerPreset(
        id = "sprint",
        titleRes = R.string.preset_sprint_title,
        descriptionRes = R.string.preset_sprint_desc,
        durationSeconds = 10 * 60
    ),
    TimerPreset(
        id = "marathon",
        titleRes = R.string.preset_marathon_title,
        descriptionRes = R.string.preset_marathon_desc,
        durationSeconds = 45 * 60
    ),
    TimerPreset(
        id = "break",
        titleRes = R.string.preset_break_title,
        descriptionRes = R.string.preset_break_desc,
        durationSeconds = 5 * 60,
        isBreak = true
    )
)

data class PulseTimerUiState(
    val selectedPreset: TimerPreset = DefaultTimerPresets.first(),
    val totalSeconds: Int = DefaultTimerPresets.first().durationSeconds,
    val remainingSeconds: Int = DefaultTimerPresets.first().durationSeconds,
    val status: TimerStatus = TimerStatus.READY,
    val completedSessions: Int = 0,
    val totalFocusedMinutes: Int = 0,
    val customDurationMinutes: Int = 20,
    val darkTheme: Boolean = true,
    val activeDestination: PulseDestination = PulseDestination.TIMER
) {
    val progress: Float
        get() = if (totalSeconds <= 0) {
            0f
        } else {
            (remainingSeconds.toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f)
        }

    val formattedTime: String
        get() {
            val mins = remainingSeconds / 60
            val secs = remainingSeconds % 60
            return "%02d:%02d".format(mins, secs)
        }
}
