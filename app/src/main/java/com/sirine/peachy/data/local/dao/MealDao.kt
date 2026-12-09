package com.sirine.peachy.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.sirine.peachy.data.local.entity.MealEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/**
 * Room generates the implementation at compile time (KSP), and checks every SQL query
 * against the schema, so a typo in a column name is a build error.
 */
@Dao
interface MealDao {

    @Query("SELECT * FROM meals WHERE date = :date ORDER BY time")
    fun observeByDate(date: LocalDate): Flow<List<MealEntity>>

    @Query("SELECT * FROM meals WHERE id = :id")
    suspend fun getById(id: Long): MealEntity?

    /** Returns the new row id on insert, or -1 when an existing row was updated. */
    @Upsert
    suspend fun upsert(meal: MealEntity): Long

    @Query("DELETE FROM meals WHERE id = :id")
    suspend fun deleteById(id: Long)
}
