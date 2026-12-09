package com.sirine.peachy.di

import android.content.Context
import androidx.room.Room
import com.sirine.peachy.data.local.PeachyDatabase
import com.sirine.peachy.data.local.SeedExercisesCallback
import com.sirine.peachy.data.local.dao.ExerciseDao
import com.sirine.peachy.data.local.dao.MealDao
import com.sirine.peachy.data.local.dao.WorkoutDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * A Hilt module says "here is how to build X". SingletonComponent means one instance
 * for the whole app, like `registerLazySingleton` in get_it.
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): PeachyDatabase =
        Room.databaseBuilder(context, PeachyDatabase::class.java, PeachyDatabase.NAME)
            .addCallback(SeedExercisesCallback)
            .build()

    @Provides
    fun provideMealDao(database: PeachyDatabase): MealDao = database.mealDao()

    @Provides
    fun provideExerciseDao(database: PeachyDatabase): ExerciseDao = database.exerciseDao()

    @Provides
    fun provideWorkoutDao(database: PeachyDatabase): WorkoutDao = database.workoutDao()
}
