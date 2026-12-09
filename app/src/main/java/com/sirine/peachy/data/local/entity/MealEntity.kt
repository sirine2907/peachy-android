package com.sirine.peachy.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime

/**
 * One logged meal. [date] and [time] are separate on purpose: the day a meal counts for
 * is an explicit choice (a 1am snack can still belong to yesterday), and "all meals of a day"
 * becomes a simple `WHERE date = ?` on an indexed column.
 */
@Entity(tableName = "meals", indices = [Index("date")])
data class MealEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val kcal: Int,
    @ColumnInfo(name = "protein_g") val proteinG: Double,
    @ColumnInfo(name = "carbs_g") val carbsG: Double,
    @ColumnInfo(name = "fat_g") val fatG: Double,
    val date: LocalDate,
    val time: LocalTime,
    @ColumnInfo(name = "created_at") val createdAt: Instant,
)
