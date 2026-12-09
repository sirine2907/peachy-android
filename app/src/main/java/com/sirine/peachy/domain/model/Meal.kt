package com.sirine.peachy.domain.model

import java.time.LocalDate
import java.time.LocalTime

data class Meal(
    val id: Long = 0,
    val name: String,
    val macros: Macros,
    val date: LocalDate,
    val time: LocalTime,
)

fun List<Meal>.totalMacros(): Macros = fold(Macros.Zero) { total, meal -> total + meal.macros }
