package com.sirine.peachy.data.repository

import com.sirine.peachy.data.local.dao.ExerciseDao
import com.sirine.peachy.data.local.dao.WorkoutDao
import com.sirine.peachy.data.local.entity.WorkoutSessionEntity
import com.sirine.peachy.data.mapper.toDomain
import com.sirine.peachy.data.mapper.toEntity
import com.sirine.peachy.domain.model.Exercise
import com.sirine.peachy.domain.model.PlanType
import com.sirine.peachy.domain.model.WorkoutSession
import com.sirine.peachy.domain.repository.WorkoutRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

class WorkoutRepositoryImpl @Inject constructor(
    private val exerciseDao: ExerciseDao,
    private val workoutDao: WorkoutDao,
    private val clock: Clock,
) : WorkoutRepository {

    override fun observeExercises(plan: PlanType): Flow<List<Exercise>> =
        exerciseDao.observeByPlan(plan).map { list -> list.map { it.toDomain() } }

    override fun observeSession(date: LocalDate): Flow<WorkoutSession?> =
        workoutDao.observeByDate(date).map { it?.toDomain() }

    override fun observeRecentSessions(limit: Int): Flow<List<WorkoutSession>> =
        workoutDao.observeRecent(limit).map { list -> list.map { it.toDomain() } }

    override suspend fun getLastSessionBefore(date: LocalDate): WorkoutSession? =
        workoutDao.getLastBefore(date)?.toDomain()

    override suspend fun getLastSessionOfPlan(plan: PlanType, before: LocalDate): WorkoutSession? =
        workoutDao.getLastOfPlanBefore(plan, before)?.toDomain()

    override suspend fun startSession(date: LocalDate, plan: PlanType): Long =
        workoutDao.startSession(
            session = WorkoutSessionEntity(date = date, plan = plan),
            exercises = exerciseDao.getByPlan(plan),
        )

    override suspend fun updateSet(setId: Long, done: Boolean, reps: Int?) =
        workoutDao.updateSet(setId, done, reps)

    override suspend fun setSessionFinished(sessionId: Long, finished: Boolean) =
        workoutDao.setFinishedAt(sessionId, if (finished) clock.instant() else null)

    override suspend fun saveExercise(exercise: Exercise) {
        val position = if (exercise.id == 0L) exerciseDao.nextPosition(exercise.plan) else exercise.position
        exerciseDao.upsert(exercise.copy(position = position).toEntity())
    }

    override suspend fun deleteExercise(id: Long) = exerciseDao.deleteById(id)
}
