package com.minimalpomodoro.app.service

import com.minimalpomodoro.app.domain.model.TimerPhase
import com.minimalpomodoro.app.domain.model.TimerRunState
import com.minimalpomodoro.app.domain.model.TimerUiState
import com.minimalpomodoro.app.domain.model.UserSettings
import com.minimalpomodoro.app.domain.repository.SessionRepository
import com.minimalpomodoro.app.domain.repository.SettingsRepository
import com.minimalpomodoro.app.domain.repository.TaskRepository
import com.minimalpomodoro.app.domain.usecase.ResolveNextPhaseUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

sealed class TimerEvent {
    data class PhaseFinished(val phase: TimerPhase) : TimerEvent()
}

/**
 * 单例计时核心：Foreground Service 与 ViewModel 共享同一份状态，避免双端同步问题。
 */
@Singleton
class TimerController @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val sessionRepository: SessionRepository,
    private val taskRepository: TaskRepository,
    private val resolveNextPhase: ResolveNextPhaseUseCase
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val _state = MutableStateFlow(TimerUiState())
    val state: StateFlow<TimerUiState> = _state.asStateFlow()

    private val _events = MutableSharedFlow<TimerEvent>(extraBufferCapacity = 4)
    val events: SharedFlow<TimerEvent> = _events.asSharedFlow()

    private var cachedSettings: UserSettings = UserSettings()

    init {
        scope.launch {
            settingsRepository.settings.collect { settings ->
                cachedSettings = settings
                if (_state.value.runState == TimerRunState.IDLE) {
                    resetPhase(_state.value.phase, settings)
                }
            }
        }
        scope.launch {
            settingsRepository.boundTask.collect { (id, title) ->
                _state.update { it.copy(boundTaskId = id, boundTaskTitle = title) }
            }
        }
    }

    fun tick() {
        val current = _state.value
        if (current.runState != TimerRunState.RUNNING) return
        if (current.remainingSeconds <= 1) {
            onPhaseComplete(wasSkipped = false)
        } else {
            _state.update { it.copy(remainingSeconds = it.remainingSeconds - 1) }
        }
    }

    fun start() {
        val current = _state.value
        when (current.runState) {
            TimerRunState.IDLE, TimerRunState.COMPLETED -> {
                resetPhase(current.phase, cachedSettings)
                _state.update { it.copy(runState = TimerRunState.RUNNING) }
            }
            TimerRunState.PAUSED -> _state.update { it.copy(runState = TimerRunState.RUNNING) }
            TimerRunState.RUNNING -> Unit
        }
    }

    fun pause() {
        if (_state.value.runState == TimerRunState.RUNNING) {
            _state.update { it.copy(runState = TimerRunState.PAUSED) }
        }
    }

    fun skip() {
        if (_state.value.runState == TimerRunState.IDLE) return
        onPhaseComplete(wasSkipped = true)
    }

    fun startNextFromNotification() {
        start()
    }

    private fun onPhaseComplete(wasSkipped: Boolean) {
        scope.launch {
            val settings = cachedSettings
            val current = _state.value
            val durationMinutes = settings.minutesForPhase(current.phase)

            sessionRepository.recordSession(
                taskId = current.boundTaskId,
                taskTitle = current.boundTaskTitle,
                phase = current.phase,
                durationMinutes = durationMinutes,
                isCompleted = !wasSkipped
            )

            if (current.phase == TimerPhase.FOCUS && !wasSkipped) {
                current.boundTaskId?.let { taskRepository.incrementPomodoro(it) }
                _state.update { it.copy(completedFocusCount = it.completedFocusCount + 1) }
            }

            _events.tryEmit(TimerEvent.PhaseFinished(current.phase))
            // 始终进入下一阶段；是否自动运行由设置决定
            advancePhase(settings, autoStart = settings.autoStartNextPhase)
        }
    }

    private suspend fun advancePhase(settings: UserSettings, autoStart: Boolean) {
        val current = _state.value
        val nextPhase = when (current.phase) {
            TimerPhase.FOCUS -> resolveNextPhase.afterFocusCompleted(
                current.completedFocusCount,
                settings.longBreakInterval
            )
            TimerPhase.SHORT_BREAK, TimerPhase.LONG_BREAK -> resolveNextPhase.afterBreakCompleted()
        }
        resetPhase(nextPhase, settings)
        _state.update {
            it.copy(runState = if (autoStart) TimerRunState.RUNNING else TimerRunState.IDLE)
        }
    }

    private fun resetPhase(phase: TimerPhase, settings: UserSettings) {
        val total = settings.minutesForPhase(phase).coerceIn(1, 120) * 60
        _state.update {
            it.copy(
                phase = phase,
                totalSeconds = total,
                remainingSeconds = total,
                runState = TimerRunState.IDLE
            )
        }
    }
}
