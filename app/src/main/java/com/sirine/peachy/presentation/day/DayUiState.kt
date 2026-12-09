package com.sirine.peachy.presentation.day

import com.sirine.peachy.domain.model.DayOverview
import com.sirine.peachy.domain.model.TimelineItem

data class DayUiState(
    val isLoading: Boolean = true,
    val isToday: Boolean = true,
    val overview: DayOverview? = null,
    val timeline: List<TimelineItem> = emptyList(),
    /** True the first time today's kcal target is reached; cleared once the user has seen it. */
    val showCelebration: Boolean = false,
) {
    /** The stretch without food that is still going on right now (today only). */
    val ongoingGap: TimelineItem.GapItem?
        get() = (timeline.lastOrNull() as? TimelineItem.GapItem)?.takeIf { it.isOngoing }
}
