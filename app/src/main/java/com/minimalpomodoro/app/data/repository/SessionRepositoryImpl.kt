package com.minimalpomodoro.app.data.repository

import com.minimalpomodoro.app.data.local.dao.SessionDao
import com.minimalpomodoro.app.data.local.entity.PomodoroSessionEntity
import com.minimalpomodoro.app.data.mapper.toDomain
import com.minimalpomodoro.app.domain.model.DailyStats
import com.minimalpomodoro.app.domain.model.PomodoroSession
import com.minimalpomodoro.app.domain.model.TimerPhase
import com.minimalpomodoro.app.domain.model.TodaySummary
import com.minimalpomodoro.app.domain.repository.SessionRepository
import com.minimalpomodoro.app.domain.repository.TaskRepository
import com.minimalpomodoro.app.util.DayBounds
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionRepositoryImpl @Inject constructor(
    private val sessionDao: SessionDao,
    private val taskRepository: TaskRepository,
    private val dayBounds: DayBounds
) : SessionRepository {

    override fun observeSessions(): Flow<List<PomodoroSession>> =
        sessionDao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun recordSession(
        taskId: Long?,
        taskTitle: String?,
        phase: TimerPhase,
        durationMinutes: Int,
        isCompleted: Boolean
    ) {
        sessionDao.insert(
            PomodoroSessionEntity(
                taskId = taskId,
                taskTitle = taskTitle,
                phase = phase.name,
                durationMinutes = durationMinutes,
                completedAt = System.currentTimeMillis(),
                isCompleted = isCompleted
            )
        )
    }

    override suspend fun getTodaySummary(): TodaySummary {
        val (start, end) = dayBounds.today()
        val pomodoros = sessionDao.countFocusCompleted(start, end)
        val minutes = sessionDao.sumFocusMinutes(start, end)
        val tasksDone = taskRepository.countCompletedToday()
        return TodaySummary(pomodoros, minutes, tasksDone)
    }

    override suspend fun getDailyStats(startMillis: Long, endMillis: Long): List<DailyStats> =
        sessionDao.dailyFocusCounts(startMillis, endMillis).map { row ->
            DailyStats(dateKey = row.day, pomodoroCount = row.cnt, focusMinutes = row.cnt)
        }
}
