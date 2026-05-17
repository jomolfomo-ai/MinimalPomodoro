package com.minimalpomodoro.app.domain.usecase

import com.minimalpomodoro.app.domain.model.TimerPhase
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class ResolveNextPhaseUseCaseTest {

    private val useCase = ResolveNextPhaseUseCase()

    @Test
    fun `short break before long break interval`() {
        assertEquals(TimerPhase.SHORT_BREAK, useCase.afterFocusCompleted(1, 4))
        assertEquals(TimerPhase.SHORT_BREAK, useCase.afterFocusCompleted(3, 4))
    }

    @Test
    fun `long break every N pomodoros`() {
        assertEquals(TimerPhase.LONG_BREAK, useCase.afterFocusCompleted(4, 4))
        assertEquals(TimerPhase.LONG_BREAK, useCase.afterFocusCompleted(8, 4))
    }

    @Test
    fun `after break returns focus`() {
        assertEquals(TimerPhase.FOCUS, useCase.afterBreakCompleted())
    }
}
