package com.sirine.peachy.data.mapper

import com.sirine.peachy.data.local.entity.MealEntity
import com.sirine.peachy.domain.model.Macros
import com.sirine.peachy.domain.model.Meal
import java.time.Instant

fun MealEntity.toDomain() = Meal(
    id = id,
    name = name,
    macros = Macros(kcal = kcal, proteinG = proteinG, carbsG = carbsG, fatG = fatG),
    date = date,
    time = time,
)

fun Meal.toEntity(createdAt: Instant) = MealEntity(
    id = id,
    name = name,
    kcal = macros.kcal,
    proteinG = macros.proteinG,
    carbsG = macros.carbsG,
    fatG = macros.fatG,
    date = date,
    time = time,
    createdAt = createdAt,
)
