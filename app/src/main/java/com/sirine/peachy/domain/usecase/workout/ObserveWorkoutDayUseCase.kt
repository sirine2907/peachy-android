package com.sirine.peachy.domain.usecase.workout

import com.sirine.peachy.domain.model.ExerciseWithSets
import com.sirine.peachy.domain.model.PlanType
import com.sirine.peachy.domain.model.WorkoutDay
import com.sirine.peachy.domain.repository.WorkoutRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject

/**
 * The workout of [date]. Before a session is started it shows [chosenPlan] if the user
 * picked one, otherwise the suggested next plan. Once started, it shows the session's plan.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ObserveWorkoutDayUseCase @Inject constructor(
    private val repository: WorkoutRepository,
    private val getNextPlan: GetNextPlanUseCase,
) {
    operator fun invoke(date: LocalDate, chosenPlan: PlanType?): Flow<WorkoutDay> =
        repository.observeSession(date).flatMapLatest { session ->
            val suggested = getNextPlan(date)
            val plan = session?.plan ?: chosenPlan ?: suggested
            val previous = repository.getLastSessionOfPlan(plan, before = date)

            repository.observeExercises(plan).map { exercises ->
                WorkoutDay(
                    date = date,
                    plan = plan,
                    suggestedPlan = suggested,
                    session = session,
                    exercises = exercises.map { exercise ->
                        ExerciseWithSets(
                            exercise = exercise,
                            sets = session?.sets.orEmpty()
                                .filter { it.exerciseId == exercise.id }
                                .sortedBy { it.setIndex },
                            previousReps = previous?.sets.orEmpty()
                                .filter { it.exerciseId == exercise.id && it.reps != null }
                                .associate { it.setIndex to it.reps!! },
                        )
                    },
                )
            }
        }
}
