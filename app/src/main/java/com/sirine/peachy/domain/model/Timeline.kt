package com.sirine.peachy.domain.model

import java.time.Duration
import java.time.LocalTime

/** What the day timeline shows, top to bottom: meals, with gaps between the ones far apart. */
sealed interface TimelineItem {

    data class MealItem(val meal: Meal) : TimelineItem

    /** A long stretch without food. [isOngoing] means it is still going on right now. */
    data class GapItem(
        val from: LocalTime,
        val to: LocalTime,
        val length: Duration,
        val isOngoing: Boolean,
    ) : TimelineItem
}
