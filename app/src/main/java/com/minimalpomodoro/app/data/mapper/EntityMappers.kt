package com.minimalpomodoro.app.data.mapper

import com.minimalpomodoro.app.data.local.entity.PomodoroSessionEntity
import com.minimalpomodoro.app.data.local.entity.TaskEntity
import com.minimalpomodoro.app.domain.model.PomodoroSession
import com.minimalpomodoro.app.domain.model.Task
import com.minimalpomodoro.app.domain.model.TimerPhase

fun TaskEntity.toDomain(): Task = Task(
    id = id,
    title = title,
    estimatedPomodoros = estimatedPomodoros,
    tag = tag,
    completedPomodoros = completedPomodoros,
    isCompleted = isCompleted,
    createdAt = createdAt,
    completedAt = completedAt
)

fun PomodoroSessionEntity.toDomain(): PomodoroSession = PomodoroSession(
    id = id,
    taskId = taskId,
    taskTitle = taskTitle,
    phase = TimerPhase.valueOf(phase),
    durationMinutes = durationMinutes,
    completedAt = completedAt,
    isCompleted = isCompleted
)
