package com.sirine.peachy.data.local.dao

import androidx.room.ColumnInfo
import java.time.LocalDate

/** Not a table: Room fills this from the columns of the GROUP BY query in [MealDao]. */
data class DailyTotalsRow(
    val date: LocalDate,
    @ColumnInfo(name = "meal_count") val mealCount: Int,
    val kcal: Int,
    @ColumnInfo(name = "protein_g") val proteinG: Double,
    @ColumnInfo(name = "carbs_g") val carbsG: Double,
    @ColumnInfo(name = "fat_g") val fatG: Double,
)
