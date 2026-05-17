package com.minimalpomodoro.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.minimalpomodoro.app.data.local.dao.SessionDao
import com.minimalpomodoro.app.data.local.dao.TaskDao
import com.minimalpomodoro.app.data.local.entity.PomodoroSessionEntity
import com.minimalpomodoro.app.data.local.entity.TaskEntity

@Database(
    entities = [TaskEntity::class, PomodoroSessionEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun sessionDao(): SessionDao
}
