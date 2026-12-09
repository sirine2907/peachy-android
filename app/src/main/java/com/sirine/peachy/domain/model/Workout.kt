package com.sirine.peachy.domain.model

import java.time.Instant
import java.time.LocalDate

data class Exercise(
    val id: Long = 0,
    val plan: PlanType,
    val name: String,
    val setCount: Int,
    /** Free text, e.g. "8–12" or "30–45 s". */
    val targetReps: String,
    val position: Int = 0,
)

/** One set of one exercise in a session: the checkbox and the reps field. */
data class WorkoutSet(
    val id: Long,
    val exerciseId: Long,
    val setIndex: Int,
    val reps: Int?,
    val done: Boolean,
)

data class WorkoutSession(
    val id: Long,
    val date: LocalDate,
    val plan: PlanType,
    val finishedAt: Instant?,
    val sets: List<WorkoutSet>,
) {
    val isFinished: Boolean get() = finishedAt != null
    val doneSets: Int get() = sets.count { it.done }
}

data class ExerciseWithSets(
    val exercise: Exercise,
    /** Empty until the workout is started. */
    val sets: List<WorkoutSet>,
    /** Reps per set index from the last session of the same plan, shown as a hint. */
    val previousReps: Map<Int, Int>,
)

/** Everything the workout tab shows for one day. */
data class WorkoutDay(
    val date: LocalDate,
    /** The plan on screen: today's session's plan, or the one about to be started. */
    val plan: PlanType,
    /** What alternating says should come next (the opposite of the last session). */
    val suggestedPlan: PlanType,
    val session: WorkoutSession?,
    val exercises: List<ExerciseWithSets>,
) {
    val totalSets: Int = session?.sets?.size ?: exercises.sumOf { it.exercise.setCount }
    val doneSets: Int = session?.doneSets ?: 0
}
