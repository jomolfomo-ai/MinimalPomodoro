package com.minimalpomodoro.app.domain.repository

import com.minimalpomodoro.app.domain.model.UserSettings
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val settings: Flow<UserSettings>
    val boundTask: Flow<Pair<Long?, String?>>
    suspend fun updateSettings(transform: (UserSettings) -> UserSettings)
    suspend fun bindTask(taskId: Long?, title: String?)
}
