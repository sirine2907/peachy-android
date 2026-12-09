package com.sirine.peachy.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.sirine.peachy.data.local.dao.ExerciseDao
import com.sirine.peachy.data.local.dao.MealDao
import com.sirine.peachy.data.local.dao.WorkoutDao
import com.sirine.peachy.data.local.entity.DayNoteEntity
import com.sirine.peachy.data.local.entity.ExerciseEntity
import com.sirine.peachy.data.local.entity.MealEntity
import com.sirine.peachy.data.local.entity.WeightEntryEntity
import com.sirine.peachy.data.local.entity.WorkoutSessionEntity
import com.sirine.peachy.data.local.entity.WorkoutSetEntity

@Database(
    entities = [
        MealEntity::class,
        ExerciseEntity::class,
        WorkoutSessionEntity::class,
        WorkoutSetEntity::class,
        WeightEntryEntity::class,
        DayNoteEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class PeachyDatabase : RoomDatabase() {

    abstract fun mealDao(): MealDao

    abstract fun exerciseDao(): ExerciseDao

    abstract fun workoutDao(): WorkoutDao

    companion object {
        const val NAME = "peachy.db"
    }
}
