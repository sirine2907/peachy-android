package com.sirine.peachy.domain.usecase.workout

import com.sirine.peachy.domain.model.Exercise
import com.sirine.peachy.domain.model.PlanType
import com.sirine.peachy.domain.model.WorkoutSession
import com.sirine.peachy.domain.repository.WorkoutRepository
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import javax.inject.Inject

class StartWorkoutUseCase @Inject constructor(
    private val repository: WorkoutRepository,
) {
    suspend operator fun invoke(date: LocalDate, plan: PlanType): Long = repository.startSession(date, plan)
}

class UpdateSetUseCase @Inject constructor(
    private val repository: WorkoutRepository,
) {
    /** Reps outside 0..999 are ignored rather than saved. */
    suspend operator fun invoke(setId: Long, done: Boolean, reps: Int?) {
        val safeReps = reps?.takeIf { it in 0..999 }
        repository.updateSet(setId, done, safeReps)
    }
}

class FinishWorkoutUseCase @Inject constructor(
    private val repository: WorkoutRepository,
) {
    suspend operator fun invoke(sessionId: Long, finished: Boolean) = repository.setSessionFinished(sessionId, finished)
}

class ObserveRecentWorkoutsUseCase @Inject constructor(
    private val repository: WorkoutRepository,
) {
    operator fun invoke(limit: Int = 5): Flow<List<WorkoutSession>> = repository.observeRecentSessions(limit)
}

class SaveExerciseUseCase @Inject constructor(
    private val repository: WorkoutRepository,
) {
    /** Returns false (and saves nothing) for a blank name, a blank target or 0 / too many sets. */
    suspend operator fun invoke(exercise: Exercise): Boolean {
        val valid = exercise.name.isNotBlank() && exercise.targetReps.isNotBlank() && exercise.setCount in 1..10
        if (valid) {
            repository.saveExercise(exercise.copy(name = exercise.name.trim(), targetReps = exercise.targetReps.trim()))
        }
        return valid
    }
}

class DeleteExerciseUseCase @Inject constructor(
    private val repository: WorkoutRepository,
) {
    suspend operator fun invoke(id: Long) = repository.deleteExercise(id)
}
