package com.minimalpomodoro.app.domain.model

enum class TimerPhase {
    FOCUS,
    SHORT_BREAK,
    LONG_BREAK;

    fun isBreak(): Boolean = this != FOCUS
}
