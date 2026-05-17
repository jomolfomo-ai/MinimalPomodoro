package com.minimalpomodoro.app.data.repository

import com.minimalpomodoro.app.data.local.SettingsDataStore
import com.minimalpomodoro.app.domain.model.UserSettings
import com.minimalpomodoro.app.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    private val dataStore: SettingsDataStore
) : SettingsRepository {

    override val settings: Flow<UserSettings> = dataStore.settingsFlow
    override val boundTask: Flow<Pair<Long?, String?>> = dataStore.boundTaskFlow

    override suspend fun updateSettings(transform: (UserSettings) -> UserSettings) {
        dataStore.updateSettings(transform)
    }

    override suspend fun bindTask(taskId: Long?, title: String?) {
        dataStore.setBoundTask(taskId, title)
    }
}
