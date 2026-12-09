package com.sirine.peachy.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.sirine.peachy.data.local.dao.MealDao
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

    companion object {
        const val NAME = "peachy.db"
    }
}
