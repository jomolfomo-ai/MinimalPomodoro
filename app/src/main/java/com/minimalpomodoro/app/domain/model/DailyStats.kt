package com.minimalpomodoro.app.domain.model

data class DailyStats(
    val dateKey: String,
    val pomodoroCount: Int,
    val focusMinutes: Int
)

data class TodaySummary(
    val pomodoroCount: Int,
    val focusMinutes: Int,
    val tasksCompleted: Int
)
