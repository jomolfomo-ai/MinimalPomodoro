package com.minimalpomodoro.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pomodoro_sessions")
data class PomodoroSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val taskId: Long?,
    val taskTitle: String?,
    val phase: String,
    val durationMinutes: Int,
    val completedAt: Long,
    val isCompleted: Boolean
)
