package com.sirine.peachy.data.mapper

import com.sirine.peachy.data.local.dao.SessionWithSets
import com.sirine.peachy.data.local.entity.ExerciseEntity
import com.sirine.peachy.data.local.entity.WorkoutSetEntity
import com.sirine.peachy.domain.model.Exercise
import com.sirine.peachy.domain.model.WorkoutSession
import com.sirine.peachy.domain.model.WorkoutSet

fun ExerciseEntity.toDomain() = Exercise(
    id = id,
    plan = plan,
    name = name,
    setCount = setCount,
    targetReps = targetReps,
    position = position,
)

fun Exercise.toEntity() = ExerciseEntity(
    id = id,
    plan = plan,
    name = name,
    setCount = setCount,
    targetReps = targetReps,
    position = position,
)

fun WorkoutSetEntity.toDomain() = WorkoutSet(
    id = id,
    exerciseId = exerciseId,
    setIndex = setIndex,
    reps = reps,
    done = done,
)

fun SessionWithSets.toDomain() = WorkoutSession(
    id = session.id,
    date = session.date,
    plan = session.plan,
    finishedAt = session.finishedAt,
    sets = sets.map { it.toDomain() },
)
