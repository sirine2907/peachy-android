package com.sirine.peachy.di

import com.sirine.peachy.data.repository.MealRepositoryImpl
import com.sirine.peachy.data.settings.SettingsRepositoryImpl
import com.sirine.peachy.domain.repository.MealRepository
import com.sirine.peachy.domain.repository.SettingsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** "When someone asks for the interface, give them this implementation." */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindMealRepository(impl: MealRepositoryImpl): MealRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository
}
