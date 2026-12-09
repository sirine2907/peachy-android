package com.sirine.peachy.domain.repository

import com.sirine.peachy.domain.model.DaySummary
import com.sirine.peachy.domain.model.Meal
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface MealRepository {
    /** Emits again every time a meal of [date] is added, edited or deleted. */
    fun observeMeals(date: LocalDate): Flow<List<Meal>>

    /** One row per day that has at least one meal, with that day's totals. */
    fun observeDaySummaries(): Flow<List<DaySummary>>

    suspend fun getMeal(id: Long): Meal?

    /** Inserts when `meal.id == 0`, updates otherwise. Returns the meal's id. */
    suspend fun saveMeal(meal: Meal): Long

    suspend fun deleteMeal(id: Long)
}
