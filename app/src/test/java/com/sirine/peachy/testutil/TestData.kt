package com.sirine.peachy.testutil

import com.sirine.peachy.domain.model.Macros
import com.sirine.peachy.domain.model.Meal
import java.time.Clock
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset

val TODAY: LocalDate = LocalDate.of(2026, 12, 9)

/** 9 Dec 2026, 12:30 UTC. */
val FIXED_CLOCK: Clock = Clock.fixed(TODAY.atTime(12, 30).toInstant(ZoneOffset.UTC), ZoneOffset.UTC)

fun meal(
    id: Long = 0,
    name: String = "Oats bowl",
    kcal: Int = 650,
    protein: Double = 25.0,
    carbs: Double = 90.0,
    fat: Double = 18.0,
    date: LocalDate = TODAY,
    time: LocalTime = LocalTime.of(8, 10),
) = Meal(id = id, name = name, macros = Macros(kcal, protein, carbs, fat), date = date, time = time)
