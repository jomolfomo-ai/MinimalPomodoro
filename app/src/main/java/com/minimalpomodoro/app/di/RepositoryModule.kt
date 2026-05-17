package com.minimalpomodoro.app.di

import com.minimalpomodoro.app.data.repository.SessionRepositoryImpl
import com.minimalpomodoro.app.data.repository.SettingsRepositoryImpl
import com.minimalpomodoro.app.data.repository.TaskRepositoryImpl
import com.minimalpomodoro.app.domain.repository.SessionRepository
import com.minimalpomodoro.app.domain.repository.SettingsRepository
import com.minimalpomodoro.app.domain.repository.TaskRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindTaskRepository(impl: TaskRepositoryImpl): TaskRepository

    @Binds
    @Singleton
    abstract fun bindSessionRepository(impl: SessionRepositoryImpl): SessionRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository
}
