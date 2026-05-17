package com.minimalpomodoro.app.domain.usecase

import com.minimalpomodoro.app.domain.model.DailyStats
import com.minimalpomodoro.app.domain.model.PomodoroSession
import com.minimalpomodoro.app.domain.model.TodaySummary
import com.minimalpomodoro.app.domain.repository.SessionRepository
import com.minimalpomodoro.app.util.DayBounds
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveSessionsUseCase @Inject constructor(
    private val repository: SessionRepository
) {
    operator fun invoke(): Flow<List<PomodoroSession>> = repository.observeSessions()
}

class GetTodaySummaryUseCase @Inject constructor(
    private val repository: SessionRepository
) {
    suspend operator fun invoke(): TodaySummary = repository.getTodaySummary()
}

class GetDailyStatsUseCase @Inject constructor(
    private val repository: SessionRepository,
    private val dayBounds: DayBounds
) {
    suspend operator fun invoke(days: Int): List<DailyStats> {
        val (start, end) = dayBounds.rangeForDaysBack(days)
        return repository.getDailyStats(start, end)
    }
}
