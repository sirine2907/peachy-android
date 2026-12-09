package com.sirine.peachy.data.repository

import com.sirine.peachy.data.local.dao.MealDao
import com.sirine.peachy.data.mapper.toDomain
import com.sirine.peachy.data.mapper.toEntity
import com.sirine.peachy.domain.model.DaySummary
import com.sirine.peachy.domain.model.Meal
import com.sirine.peachy.domain.repository.MealRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

// Room runs suspend DAO calls on its own background threads,
// so there is no need for withContext(Dispatchers.IO) here.
class MealRepositoryImpl @Inject constructor(
    private val mealDao: MealDao,
    private val clock: Clock,
) : MealRepository {

    override fun observeMeals(date: LocalDate): Flow<List<Meal>> =
        mealDao.observeByDate(date).map { entities -> entities.map { it.toDomain() } }

    override fun observeDaySummaries(): Flow<List<DaySummary>> =
        mealDao.observeDailyTotals().map { rows -> rows.map { it.toDomain() } }

    override suspend fun getMeal(id: Long): Meal? = mealDao.getById(id)?.toDomain()

    override suspend fun saveMeal(meal: Meal): Long {
        val isNew = meal.id == 0L
        // Keep the original creation time when editing.
        val createdAt = if (isNew) clock.instant() else mealDao.getById(meal.id)?.createdAt ?: clock.instant()
        val rowId = mealDao.upsert(meal.toEntity(createdAt))
        return if (isNew) rowId else meal.id
    }

    override suspend fun deleteMeal(id: Long) = mealDao.deleteById(id)
}
