package com.minimalpomodoro.app.domain.usecase

import com.minimalpomodoro.app.domain.model.TimerPhase
import javax.inject.Inject

/**
 * 专注阶段结束后的下一阶段：每 N 个番茄触发长休息，否则短休息。
 */
class ResolveNextPhaseUseCase @Inject constructor() {

    fun afterFocusCompleted(completedFocusCount: Int, longBreakInterval: Int): TimerPhase {
        if (completedFocusCount <= 0) return TimerPhase.SHORT_BREAK
        return if (completedFocusCount % longBreakInterval == 0) {
            TimerPhase.LONG_BREAK
        } else {
            TimerPhase.SHORT_BREAK
        }
    }

    fun afterBreakCompleted(): TimerPhase = TimerPhase.FOCUS
}
