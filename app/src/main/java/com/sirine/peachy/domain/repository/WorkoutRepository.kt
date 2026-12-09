package com.sirine.peachy.domain.repository

import com.sirine.peachy.domain.model.Exercise
import com.sirine.peachy.domain.model.PlanType
import com.sirine.peachy.domain.model.WorkoutSession
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface WorkoutRepository {
    fun observeExercises(plan: PlanType): Flow<List<Exercise>>

    fun observeSession(date: LocalDate): Flow<WorkoutSession?>

    fun observeRecentSessions(limit: Int): Flow<List<WorkoutSession>>

    suspend fun getLastSessionBefore(date: LocalDate): WorkoutSession?

    suspend fun getLastSessionOfPlan(plan: PlanType, before: LocalDate): WorkoutSession?

    /** Creates the session and one empty set row per planned set. Returns the session id. */
    suspend fun startSession(date: LocalDate, plan: PlanType): Long

    suspend fun updateSet(setId: Long, done: Boolean, reps: Int?)

    suspend fun setSessionFinished(sessionId: Long, finished: Boolean)

    suspend fun saveExercise(exercise: Exercise)

    suspend fun deleteExercise(id: Long)
}
