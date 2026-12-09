package com.sirine.peachy.di

import com.sirine.peachy.core.util.ClockMinuteTicker
import com.sirine.peachy.core.util.MinuteTicker
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import java.time.Clock
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    /** Anything that asks "what time is it?" gets this, so tests can pass a fixed clock instead. */
    @Provides
    @Singleton
    fun provideClock(): Clock = Clock.systemDefaultZone()

    @Provides
    fun provideMinuteTicker(clock: Clock): MinuteTicker = ClockMinuteTicker(clock)
}
