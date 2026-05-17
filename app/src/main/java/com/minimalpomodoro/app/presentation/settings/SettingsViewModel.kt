package com.minimalpomodoro.app.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.minimalpomodoro.app.domain.model.AccentColor
import com.minimalpomodoro.app.domain.model.AlertSoundType
import com.minimalpomodoro.app.domain.model.ThemeMode
import com.minimalpomodoro.app.domain.model.UserSettings
import com.minimalpomodoro.app.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: SettingsRepository
) : ViewModel() {

    val settings: StateFlow<UserSettings> = repository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserSettings())

    fun update(transform: (UserSettings) -> UserSettings) {
        viewModelScope.launch { repository.updateSettings(transform) }
    }

    fun setFocusMinutes(minutes: Int) = update { it.copy(focusMinutes = minutes.coerceIn(1, 120)) }
    fun setShortBreak(minutes: Int) = update { it.copy(shortBreakMinutes = minutes.coerceIn(1, 120)) }
    fun setLongBreak(minutes: Int) = update { it.copy(longBreakMinutes = minutes.coerceIn(1, 120)) }
    fun setInterval(n: Int) = update { it.copy(longBreakInterval = n.coerceIn(1, 12)) }
    fun setAutoStart(v: Boolean) = update { it.copy(autoStartNextPhase = v) }
    fun setSound(v: Boolean) = update { it.copy(soundEnabled = v) }
    fun setVibration(v: Boolean) = update { it.copy(vibrationEnabled = v) }
    fun setNotifications(v: Boolean) = update { it.copy(notificationsEnabled = v) }
    fun setTheme(mode: ThemeMode) = update { it.copy(themeMode = mode) }
    fun setAccent(color: AccentColor) = update { it.copy(accentColor = color) }
    fun setSoundType(type: AlertSoundType) = update { it.copy(soundType = type) }
    fun setSystemRingtone(uri: String?) = update { it.copy(soundType = AlertSoundType.SYSTEM, systemRingtoneUri = uri) }
}
