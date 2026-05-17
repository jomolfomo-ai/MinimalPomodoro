package com.minimalpomodoro.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.minimalpomodoro.app.domain.model.AccentColor
import com.minimalpomodoro.app.domain.model.AlertSoundType
import com.minimalpomodoro.app.domain.model.ThemeMode
import com.minimalpomodoro.app.domain.model.UserSettings
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_settings")

@Singleton
class SettingsDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val FOCUS = intPreferencesKey("focus_minutes")
        val SHORT = intPreferencesKey("short_break_minutes")
        val LONG = intPreferencesKey("long_break_minutes")
        val INTERVAL = intPreferencesKey("long_break_interval")
        val AUTO_START = booleanPreferencesKey("auto_start")
        val SOUND = booleanPreferencesKey("sound_enabled")
        val VIBRATION = booleanPreferencesKey("vibration_enabled")
        val NOTIFICATIONS = booleanPreferencesKey("notifications_enabled")
        val THEME = stringPreferencesKey("theme_mode")
        val ACCENT = stringPreferencesKey("accent_color")
        val SOUND_TYPE = stringPreferencesKey("sound_type")
        val RINGTONE_URI = stringPreferencesKey("ringtone_uri")
        val BOUND_TASK_ID = stringPreferencesKey("bound_task_id")
        val BOUND_TASK_TITLE = stringPreferencesKey("bound_task_title")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        UserSettings(
            focusMinutes = prefs[Keys.FOCUS] ?: 25,
            shortBreakMinutes = prefs[Keys.SHORT] ?: 5,
            longBreakMinutes = prefs[Keys.LONG] ?: 15,
            longBreakInterval = prefs[Keys.INTERVAL] ?: 4,
            autoStartNextPhase = prefs[Keys.AUTO_START] ?: false,
            soundEnabled = prefs[Keys.SOUND] ?: true,
            vibrationEnabled = prefs[Keys.VIBRATION] ?: true,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS] ?: true,
            themeMode = prefs[Keys.THEME]?.let { ThemeMode.valueOf(it) } ?: ThemeMode.SYSTEM,
            accentColor = prefs[Keys.ACCENT]?.let { AccentColor.valueOf(it) } ?: AccentColor.TOMATO,
            soundType = prefs[Keys.SOUND_TYPE]?.let { AlertSoundType.valueOf(it) } ?: AlertSoundType.BELL,
            systemRingtoneUri = prefs[Keys.RINGTONE_URI]
        )
    }

    val boundTaskFlow: Flow<Pair<Long?, String?>> = context.dataStore.data.map { prefs ->
        val id = prefs[Keys.BOUND_TASK_ID]?.toLongOrNull()
        val title = prefs[Keys.BOUND_TASK_TITLE]
        id to title
    }

    suspend fun updateSettings(transform: (UserSettings) -> UserSettings) {
        context.dataStore.edit { prefs ->
            val current = UserSettings(
                focusMinutes = prefs[Keys.FOCUS] ?: 25,
                shortBreakMinutes = prefs[Keys.SHORT] ?: 5,
                longBreakMinutes = prefs[Keys.LONG] ?: 15,
                longBreakInterval = prefs[Keys.INTERVAL] ?: 4,
                autoStartNextPhase = prefs[Keys.AUTO_START] ?: false,
                soundEnabled = prefs[Keys.SOUND] ?: true,
                vibrationEnabled = prefs[Keys.VIBRATION] ?: true,
                notificationsEnabled = prefs[Keys.NOTIFICATIONS] ?: true,
                themeMode = prefs[Keys.THEME]?.let { ThemeMode.valueOf(it) } ?: ThemeMode.SYSTEM,
                accentColor = prefs[Keys.ACCENT]?.let { AccentColor.valueOf(it) } ?: AccentColor.TOMATO,
                soundType = prefs[Keys.SOUND_TYPE]?.let { AlertSoundType.valueOf(it) } ?: AlertSoundType.BELL,
                systemRingtoneUri = prefs[Keys.RINGTONE_URI]
            )
            val updated = transform(current)
            prefs[Keys.FOCUS] = updated.focusMinutes
            prefs[Keys.SHORT] = updated.shortBreakMinutes
            prefs[Keys.LONG] = updated.longBreakMinutes
            prefs[Keys.INTERVAL] = updated.longBreakInterval
            prefs[Keys.AUTO_START] = updated.autoStartNextPhase
            prefs[Keys.SOUND] = updated.soundEnabled
            prefs[Keys.VIBRATION] = updated.vibrationEnabled
            prefs[Keys.NOTIFICATIONS] = updated.notificationsEnabled
            prefs[Keys.THEME] = updated.themeMode.name
            prefs[Keys.ACCENT] = updated.accentColor.name
            prefs[Keys.SOUND_TYPE] = updated.soundType.name
            updated.systemRingtoneUri?.let { prefs[Keys.RINGTONE_URI] = it }
                ?: prefs.remove(Keys.RINGTONE_URI)
        }
    }

    suspend fun setBoundTask(taskId: Long?, title: String?) {
        context.dataStore.edit { prefs ->
            if (taskId == null) {
                prefs.remove(Keys.BOUND_TASK_ID)
                prefs.remove(Keys.BOUND_TASK_TITLE)
            } else {
                prefs[Keys.BOUND_TASK_ID] = taskId.toString()
                prefs[Keys.BOUND_TASK_TITLE] = title.orEmpty()
            }
        }
    }
}
