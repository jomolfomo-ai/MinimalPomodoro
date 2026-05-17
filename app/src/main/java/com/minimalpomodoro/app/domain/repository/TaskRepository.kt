package com.minimalpomodoro.app.domain.repository

import com.minimalpomodoro.app.domain.model.Task
import kotlinx.coroutines.flow.Flow

enum class TaskFilter { TODAY, ALL, COMPLETED }

interface TaskRepository {
    fun observeTasks(filter: TaskFilter): Flow<List<Task>>
    suspend fun getTask(id: Long): Task?
    suspend fun createTask(title: String, estimated: Int?, tag: String?): Long
    suspend fun updateTask(task: Task)
    suspend fun deleteTask(task: Task)
    suspend fun markComplete(task: Task)
    suspend fun incrementPomodoro(taskId: Long)
    suspend fun countCompletedToday(): Int
}
