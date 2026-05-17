package com.minimalpomodoro.app.data.repository

import com.minimalpomodoro.app.data.local.dao.TaskDao
import com.minimalpomodoro.app.data.local.entity.TaskEntity
import com.minimalpomodoro.app.data.mapper.toDomain
import com.minimalpomodoro.app.domain.model.Task
import com.minimalpomodoro.app.domain.repository.TaskFilter
import com.minimalpomodoro.app.domain.repository.TaskRepository
import com.minimalpomodoro.app.util.DayBounds
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TaskRepositoryImpl @Inject constructor(
    private val taskDao: TaskDao,
    private val dayBounds: DayBounds
) : TaskRepository {

    override fun observeTasks(filter: TaskFilter): Flow<List<Task>> {
        val flow = when (filter) {
            TaskFilter.TODAY -> {
                val (start, end) = dayBounds.today()
                taskDao.observeTodayTasks(start, end)
            }
            TaskFilter.ALL -> taskDao.observeAllTasks()
            TaskFilter.COMPLETED -> taskDao.observeCompletedTasks()
        }
        return flow.map { list -> list.map { it.toDomain() } }
    }

    override suspend fun getTask(id: Long): Task? =
        taskDao.getById(id)?.toDomain()

    override suspend fun createTask(title: String, estimated: Int?, tag: String?): Long =
        taskDao.insert(
            TaskEntity(
                title = title.trim(),
                estimatedPomodoros = estimated,
                tag = tag?.trim()?.takeIf { it.isNotEmpty() },
                createdAt = System.currentTimeMillis()
            )
        )

    override suspend fun updateTask(task: Task) {
        taskDao.update(
            TaskEntity(
                id = task.id,
                title = task.title,
                estimatedPomodoros = task.estimatedPomodoros,
                tag = task.tag,
                completedPomodoros = task.completedPomodoros,
                isCompleted = task.isCompleted,
                createdAt = task.createdAt,
                completedAt = task.completedAt
            )
        )
    }

    override suspend fun deleteTask(task: Task) {
        taskDao.delete(
            TaskEntity(
                id = task.id,
                title = task.title,
                estimatedPomodoros = task.estimatedPomodoros,
                tag = task.tag,
                completedPomodoros = task.completedPomodoros,
                isCompleted = task.isCompleted,
                createdAt = task.createdAt,
                completedAt = task.completedAt
            )
        )
    }

    override suspend fun markComplete(task: Task) {
        taskDao.update(
            TaskEntity(
                id = task.id,
                title = task.title,
                estimatedPomodoros = task.estimatedPomodoros,
                tag = task.tag,
                completedPomodoros = task.completedPomodoros,
                isCompleted = true,
                createdAt = task.createdAt,
                completedAt = System.currentTimeMillis()
            )
        )
    }

    override suspend fun incrementPomodoro(taskId: Long) {
        taskDao.incrementPomodoro(taskId)
    }

    override suspend fun countCompletedToday(): Int {
        val (start, end) = dayBounds.today()
        return taskDao.countCompletedToday(start, end)
    }
}
