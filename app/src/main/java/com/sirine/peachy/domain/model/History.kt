package com.sirine.peachy.domain.model

import java.time.LocalDate

/** Totals of one logged day, as read from the database. */
data class DaySummary(
    val date: LocalDate,
    val totals: Macros,
    val mealCount: Int,
)

data class HistoryDay(
    val summary: DaySummary,
    val targets: Macros,
) {
    val reachedTarget: Boolean = targets.kcal > 0 && summary.totals.kcal >= targets.kcal
    val progress: Float = if (targets.kcal > 0) summary.totals.kcal.toFloat() / targets.kcal else 0f
}

data class HistoryOverview(
    val days: List<HistoryDay>,
    /** Average kcal of the days logged in the last 7 days (today included). */
    val weekAverageKcal: Int,
    val loggedDaysThisWeek: Int,
    val daysOnTargetThisWeek: Int,
)
