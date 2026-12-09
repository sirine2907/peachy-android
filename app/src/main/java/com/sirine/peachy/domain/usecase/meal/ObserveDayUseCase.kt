package com.sirine.peachy.domain.usecase.meal

import com.sirine.peachy.domain.model.DayOverview
import com.sirine.peachy.domain.repository.MealRepository
import com.sirine.peachy.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.LocalDate
import javax.inject.Inject

/**
 * Meals of a day + current targets, as one stream. `combine` re-emits whenever either side
 * changes (like rxdart's CombineLatestStream), so editing a target updates the screen too.
 */
class ObserveDayUseCase @Inject constructor(
    private val mealRepository: MealRepository,
    private val settingsRepository: SettingsRepository,
) {
    operator fun invoke(date: LocalDate): Flow<DayOverview> =
        combine(mealRepository.observeMeals(date), settingsRepository.settings) { meals, settings ->
            DayOverview(date = date, meals = meals.sortedBy { it.time }, targets = settings.targets)
        }
}
