package com.sirine.peachy.domain.usecase.meal

import com.sirine.peachy.domain.model.Meal
import com.sirine.peachy.domain.model.TimelineItem
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import javax.inject.Inject

/**
 * Puts a day's meals in time order and adds a gap item wherever two meals are at least
 * [gapAlertHours] apart. On the current day it also adds an "ongoing" gap when the last
 * meal was that long ago, which is what drives the in-app "No meal for 4h 🍑" alert.
 */
class BuildTimelineUseCase @Inject constructor() {

    operator fun invoke(
        meals: List<Meal>,
        date: LocalDate,
        now: LocalDateTime,
        gapAlertHours: Int,
    ): List<TimelineItem> {
        val threshold = Duration.ofHours(gapAlertHours.toLong())
        val sorted = meals.sortedBy { it.time }
        val items = mutableListOf<TimelineItem>()

        sorted.forEachIndexed { index, meal ->
            val previous = sorted.getOrNull(index - 1)
            if (previous != null) {
                val gap = Duration.between(previous.time, meal.time)
                if (gap >= threshold) {
                    items += TimelineItem.GapItem(from = previous.time, to = meal.time, length = gap, isOngoing = false)
                }
            }
            items += TimelineItem.MealItem(meal)
        }

        val lastMeal = sorted.lastOrNull()
        if (lastMeal != null && now.toLocalDate() == date && now.toLocalTime().isAfter(lastMeal.time)) {
            val sinceLastMeal = Duration.between(lastMeal.time, now.toLocalTime())
            if (sinceLastMeal >= threshold) {
                items += TimelineItem.GapItem(
                    from = lastMeal.time,
                    to = now.toLocalTime(),
                    length = sinceLastMeal,
                    isOngoing = true,
                )
            }
        }
        return items
    }
}
