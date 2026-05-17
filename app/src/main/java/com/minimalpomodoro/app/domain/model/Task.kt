package com.minimalpomodoro.app.domain.model

data class Task(
    val id: Long,
    val title: String,
    val estimatedPomodoros: Int?,
    val tag: String?,
    val completedPomodoros: Int,
    val isCompleted: Boolean,
    val createdAt: Long,
    val completedAt: Long?
)
