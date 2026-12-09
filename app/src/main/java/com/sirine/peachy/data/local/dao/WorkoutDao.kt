package com.sirine.peachy.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.sirine.peachy.data.local.entity.ExerciseEntity
import com.sirine.peachy.data.local.entity.WorkoutSessionEntity
import com.sirine.peachy.data.local.entity.WorkoutSetEntity
import com.sirine.peachy.domain.model.PlanType
import kotlinx.coroutines.flow.Flow
import java.time.Instant
import java.time.LocalDate

/** An abstract class (not an interface) so it can hold the @Transaction method below. */
@Dao
abstract class WorkoutDao {

    // @Transaction because @Relation runs two queries that must see the same data.
    @Transaction
    @Query("SELECT * FROM workout_sessions WHERE date = :date")
    abstract fun observeByDate(date: LocalDate): Flow<SessionWithSets?>

    @Transaction
    @Query("SELECT * FROM workout_sessions ORDER BY date DESC LIMIT :limit")
    abstract fun observeRecent(limit: Int): Flow<List<SessionWithSets>>

    @Transaction
    @Query("SELECT * FROM workout_sessions WHERE date < :date ORDER BY date DESC LIMIT 1")
    abstract suspend fun getLastBefore(date: LocalDate): SessionWithSets?

    @Transaction
    @Query("SELECT * FROM workout_sessions WHERE plan = :plan AND date < :date ORDER BY date DESC LIMIT 1")
    abstract suspend fun getLastOfPlanBefore(plan: PlanType, date: LocalDate): SessionWithSets?

    @Insert
    protected abstract suspend fun insertSession(session: WorkoutSessionEntity): Long

    @Insert
    protected abstract suspend fun insertSets(sets: List<WorkoutSetEntity>)

    /** Session + all its empty sets, written together or not at all. */
    @Transaction
    open suspend fun startSession(session: WorkoutSessionEntity, exercises: List<ExerciseEntity>): Long {
        val sessionId = insertSession(session)
        val sets = exercises.flatMap { exercise ->
            (0 until exercise.setCount).map { index ->
                WorkoutSetEntity(sessionId = sessionId, exerciseId = exercise.id, setIndex = index)
            }
        }
        insertSets(sets)
        return sessionId
    }

    @Query("UPDATE workout_sets SET done = :done, reps = :reps WHERE id = :setId")
    abstract suspend fun updateSet(setId: Long, done: Boolean, reps: Int?)

    @Query("UPDATE workout_sessions SET finished_at = :finishedAt WHERE id = :sessionId")
    abstract suspend fun setFinishedAt(sessionId: Long, finishedAt: Instant?)
}
