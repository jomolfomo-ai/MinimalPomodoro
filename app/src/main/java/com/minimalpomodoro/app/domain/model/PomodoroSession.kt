package com.minimalpomodoro.app.domain.model

data class PomodoroSession(
    val id: Long,
    val taskId: Long?,
    val taskTitle: String?,
    val phase: TimerPhase,
    val durationMinutes: Int,
    val completedAt: Long,
    val isCompleted: Boolean
)
