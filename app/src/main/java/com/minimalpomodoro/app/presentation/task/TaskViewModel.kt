package com.minimalpomodoro.app.presentation.task

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.minimalpomodoro.app.domain.model.Task
import com.minimalpomodoro.app.domain.repository.TaskFilter
import com.minimalpomodoro.app.domain.usecase.CompleteTaskUseCase
import com.minimalpomodoro.app.domain.usecase.CreateTaskUseCase
import com.minimalpomodoro.app.domain.usecase.DeleteTaskUseCase
import com.minimalpomodoro.app.domain.usecase.ObserveTasksUseCase
import com.minimalpomodoro.app.domain.usecase.UpdateTaskUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TaskScreenState(
    val filter: TaskFilter = TaskFilter.TODAY,
    val tasks: List<Task> = emptyList(),
    val editorTask: Task? = null,
    val showEditor: Boolean = false
)

@HiltViewModel
class TaskViewModel @Inject constructor(
    observeTasks: ObserveTasksUseCase,
    private val createTask: CreateTaskUseCase,
    private val updateTask: UpdateTaskUseCase,
    private val deleteTask: DeleteTaskUseCase,
    private val completeTask: CompleteTaskUseCase
) : ViewModel() {

    private val filter = MutableStateFlow(TaskFilter.TODAY)
    private val editor = MutableStateFlow<Pair<Boolean, Task?>>(false to null)

    val uiState: StateFlow<TaskScreenState> = filter
        .flatMapLatest { f -> observeTasks(f) }
        .combine(editor) { tasks, (show, editing) ->
            TaskScreenState(
                filter = filter.value,
                tasks = tasks,
                editorTask = editing,
                showEditor = show
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TaskScreenState())

    fun setFilter(f: TaskFilter) {
        filter.value = f
    }

    fun openEditor(task: Task? = null) {
        editor.value = true to task
    }

    fun closeEditor() {
        editor.value = false to null
    }

    fun saveTask(title: String, estimated: Int?, tag: String?, existing: Task?) {
        viewModelScope.launch {
            if (existing == null) {
                createTask(title, estimated, tag)
            } else {
                updateTask(
                    existing.copy(
                        title = title.trim(),
                        estimatedPomodoros = estimated,
                        tag = tag?.trim()?.takeIf { it.isNotEmpty() }
                    )
                )
            }
            closeEditor()
        }
    }

    fun delete(task: Task) {
        viewModelScope.launch { deleteTask(task) }
    }

    fun complete(task: Task) {
        viewModelScope.launch { completeTask(task) }
    }
}
