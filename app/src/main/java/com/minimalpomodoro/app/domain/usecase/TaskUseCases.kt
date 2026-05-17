package com.minimalpomodoro.app.domain.usecase

import com.minimalpomodoro.app.domain.model.Task
import com.minimalpomodoro.app.domain.repository.TaskFilter
import com.minimalpomodoro.app.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveTasksUseCase @Inject constructor(
    private val repository: TaskRepository
) {
    operator fun invoke(filter: TaskFilter): Flow<List<Task>> = repository.observeTasks(filter)
}

class CreateTaskUseCase @Inject constructor(
    private val repository: TaskRepository
) {
    suspend operator fun invoke(title: String, estimated: Int?, tag: String?) =
        repository.createTask(title, estimated, tag)
}

class UpdateTaskUseCase @Inject constructor(
    private val repository: TaskRepository
) {
    suspend operator fun invoke(task: Task) = repository.updateTask(task)
}

class DeleteTaskUseCase @Inject constructor(
    private val repository: TaskRepository
) {
    suspend operator fun invoke(task: Task) = repository.deleteTask(task)
}

class CompleteTaskUseCase @Inject constructor(
    private val repository: TaskRepository
) {
    suspend operator fun invoke(task: Task) = repository.markComplete(task)
}

class BindTaskToTimerUseCase @Inject constructor(
    private val repository: com.minimalpomodoro.app.domain.repository.SettingsRepository
) {
    suspend operator fun invoke(taskId: Long?, title: String?) =
        repository.bindTask(taskId, title)
}
