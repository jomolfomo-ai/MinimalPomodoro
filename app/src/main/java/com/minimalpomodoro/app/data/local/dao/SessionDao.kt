package com.minimalpomodoro.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.minimalpomodoro.app.data.local.entity.PomodoroSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SessionDao {

    @Insert
    suspend fun insert(session: PomodoroSessionEntity): Long

    @Query("SELECT * FROM pomodoro_sessions ORDER BY completedAt DESC")
    fun observeAll(): Flow<List<PomodoroSessionEntity>>

    @Query(
        """
        SELECT COUNT(*) FROM pomodoro_sessions
        WHERE phase = 'FOCUS' AND isCompleted = 1
        AND completedAt >= :start AND completedAt < :end
        """
    )
    suspend fun countFocusCompleted(start: Long, end: Long): Int

    @Query(
        """
        SELECT COALESCE(SUM(durationMinutes), 0) FROM pomodoro_sessions
        WHERE phase = 'FOCUS' AND isCompleted = 1
        AND completedAt >= :start AND completedAt < :end
        """
    )
    suspend fun sumFocusMinutes(start: Long, end: Long): Int

    @Query(
        """
        SELECT strftime('%Y-%m-%d', completedAt / 1000, 'unixepoch', 'localtime') AS day,
               COUNT(*) AS cnt
        FROM pomodoro_sessions
        WHERE phase = 'FOCUS' AND isCompleted = 1
        AND completedAt >= :start AND completedAt < :end
        GROUP BY day
        ORDER BY day ASC
        """
    )
    suspend fun dailyFocusCounts(start: Long, end: Long): List<DailyCountRow>
}

data class DailyCountRow(
    val day: String,
    val cnt: Int
)
