package com.sirine.peachy.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.sirine.peachy.data.local.entity.ExerciseEntity
import com.sirine.peachy.domain.model.PlanType
import kotlinx.coroutines.flow.Flow

@Dao
interface ExerciseDao {

    @Query("SELECT * FROM exercises WHERE plan = :plan ORDER BY position")
    fun observeByPlan(plan: PlanType): Flow<List<ExerciseEntity>>

    @Query("SELECT * FROM exercises WHERE plan = :plan ORDER BY position")
    suspend fun getByPlan(plan: PlanType): List<ExerciseEntity>

    /** Where a new exercise goes: after the last one of its plan. */
    @Query("SELECT COALESCE(MAX(position), -1) + 1 FROM exercises WHERE plan = :plan")
    suspend fun nextPosition(plan: PlanType): Int

    @Upsert
    suspend fun upsert(exercise: ExerciseEntity)

    @Query("DELETE FROM exercises WHERE id = :id")
    suspend fun deleteById(id: Long)
}
