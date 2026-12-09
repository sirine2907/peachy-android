package com.sirine.peachy.domain.model

import java.time.LocalDate

/** One day of eating compared with the targets: what the day screen shows. */
data class DayOverview(
    val date: LocalDate,
    val meals: List<Meal>,
    val targets: Macros,
) {
    val totals: Macros = meals.totalMacros()
    val remaining: Macros = totals.remainingTo(targets)
    val targetReached: Boolean = targets.kcal > 0 && totals.kcal >= targets.kcal
}
