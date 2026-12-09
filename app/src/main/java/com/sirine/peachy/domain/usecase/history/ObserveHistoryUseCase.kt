package com.sirine.peachy.domain.usecase.history

import com.sirine.peachy.domain.model.HistoryDay
import com.sirine.peachy.domain.model.HistoryOverview
import com.sirine.peachy.domain.repository.MealRepository
import com.sirine.peachy.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

/** Every logged day (newest first) plus a small summary of the last 7 days. */
class ObserveHistoryUseCase @Inject constructor(
    private val mealRepository: MealRepository,
    private val settingsRepository: SettingsRepository,
    private val clock: Clock,
) {
    operator fun invoke(): Flow<HistoryOverview> =
        combine(mealRepository.observeDaySummaries(), settingsRepository.settings) { summaries, settings ->
            val days = summaries
                .sortedByDescending { it.date }
                .map { HistoryDay(summary = it, targets = settings.targets) }

            val today = LocalDate.now(clock)
            val lastWeek = today.minusDays(6)..today
            val thisWeek = days.filter { it.summary.date in lastWeek }

            HistoryOverview(
                days = days,
                weekAverageKcal = if (thisWeek.isEmpty()) 0 else thisWeek.sumOf { it.summary.totals.kcal } / thisWeek.size,
                loggedDaysThisWeek = thisWeek.size,
                daysOnTargetThisWeek = thisWeek.count { it.reachedTarget },
            )
        }
}
