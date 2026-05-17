package com.minimalpomodoro.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val estimatedPomodoros: Int?,
    val tag: String?,
    val completedPomodoros: Int = 0,
    val isCompleted: Boolean = false,
    val createdAt: Long,
    val completedAt: Long? = null
)
