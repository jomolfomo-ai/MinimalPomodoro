package com.minimalpomodoro.app.domain.model

data class TimerUiState(
    val phase: TimerPhase = TimerPhase.FOCUS,
    val runState: TimerRunState = TimerRunState.IDLE,
    val remainingSeconds: Int = 25 * 60,
    val totalSeconds: Int = 25 * 60,
    val completedFocusCount: Int = 0,
    val boundTaskId: Long? = null,
    val boundTaskTitle: String? = null
) {
    val progress: Float
        get() = if (totalSeconds <= 0) 0f
        else 1f - (remainingSeconds.toFloat() / totalSeconds.toFloat())

    val formattedTime: String
        get() {
            val m = remainingSeconds / 60
            val s = remainingSeconds % 60
            return "%02d:%02d".format(m, s)
        }
}
