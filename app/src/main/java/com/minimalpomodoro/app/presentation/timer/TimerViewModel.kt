package com.minimalpomodoro.app.presentation.timer

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.minimalpomodoro.app.domain.model.Task
import com.minimalpomodoro.app.domain.model.TimerRunState
import com.minimalpomodoro.app.domain.model.TimerUiState
import com.minimalpomodoro.app.domain.model.UserSettings
import com.minimalpomodoro.app.domain.repository.SettingsRepository
import com.minimalpomodoro.app.domain.repository.TaskFilter
import com.minimalpomodoro.app.domain.usecase.BindTaskToTimerUseCase
import com.minimalpomodoro.app.domain.usecase.ObserveTasksUseCase
import com.minimalpomodoro.app.service.TimerController
import com.minimalpomodoro.app.service.TimerForegroundService
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TimerScreenState(
    val timer: TimerUiState = TimerUiState(),
    val settings: UserSettings = UserSettings(),
    val activeTasks: List<Task> = emptyList(),
    val showTaskPicker: Boolean = false
)

@HiltViewModel
class TimerViewModel @Inject constructor(
  private val timerController: TimerController,
  private val settingsRepository: SettingsRepository,
  observeTasks: ObserveTasksUseCase,
  private val bindTask: BindTaskToTimerUseCase,
  @ApplicationContext private val appContext: Context
) : ViewModel() {

    val uiState: StateFlow<TimerScreenState> = combine(
        timerController.state,
        settingsRepository.settings,
        observeTasks(TaskFilter.TODAY)
    ) { timer, settings, tasks ->
        TimerScreenState(timer = timer, settings = settings, activeTasks = tasks)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TimerScreenState())

    fun toggleTimer() {
        val state = timerController.state.value.runState
        if (state == TimerRunState.RUNNING) {
            timerController.pause()
        } else {
            TimerForegroundService.start(appContext)
            timerController.start()
        }
    }

    fun skip() {
        timerController.skip()
    }

    fun bindTask(task: Task?) {
        viewModelScope.launch {
            bindTask(task?.id, task?.title)
        }
    }
}
