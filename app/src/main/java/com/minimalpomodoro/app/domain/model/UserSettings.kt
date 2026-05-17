package com.minimalpomodoro.app.domain.model

data class UserSettings(
    val focusMinutes: Int = 25,
    val shortBreakMinutes: Int = 5,
    val longBreakMinutes: Int = 15,
    val longBreakInterval: Int = 4,
    val autoStartNextPhase: Boolean = false,
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val accentColor: AccentColor = AccentColor.TOMATO,
    val soundType: AlertSoundType = AlertSoundType.BELL,
    val systemRingtoneUri: String? = null
) {
    fun minutesForPhase(phase: TimerPhase): Int = when (phase) {
        TimerPhase.FOCUS -> focusMinutes
        TimerPhase.SHORT_BREAK -> shortBreakMinutes
        TimerPhase.LONG_BREAK -> longBreakMinutes
    }
}

enum class ThemeMode { SYSTEM, LIGHT, DARK }

enum class AccentColor(val hex: Long) {
    TOMATO(0xFFE53935),
    OCEAN(0xFF1E88E5),
    FOREST(0xFF43A047),
    SUNSET(0xFFFF7043),
    GRAPE(0xFF8E24AA)
}

enum class AlertSoundType { BELL, CHIME, TICK, SYSTEM }
