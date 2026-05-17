package com.minimalpomodoro.app.domain.repository

import com.minimalpomodoro.app.domain.model.DailyStats
import com.minimalpomodoro.app.domain.model.PomodoroSession
import com.minimalpomodoro.app.domain.model.TimerPhase
import com.minimalpomodoro.app.domain.model.TodaySummary
import kotlinx.coroutines.flow.Flow

interface SessionRepository {
    fun observeSessions(): Flow<List<PomodoroSession>>
    suspend fun recordSession(
        taskId: Long?,
        taskTitle: String?,
        phase: TimerPhase,
        durationMinutes: Int,
        isCompleted: Boolean
    )
    suspend fun getTodaySummary(): TodaySummary
    suspend fun getDailyStats(startMillis: Long, endMillis: Long): List<DailyStats>
}
