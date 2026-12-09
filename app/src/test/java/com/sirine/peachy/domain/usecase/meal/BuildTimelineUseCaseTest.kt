package com.sirine.peachy.domain.usecase.meal

import com.sirine.peachy.domain.model.TimelineItem
import com.sirine.peachy.testutil.TODAY
import com.sirine.peachy.testutil.meal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Duration
import java.time.LocalTime

class BuildTimelineUseCaseTest {

    private val buildTimeline = BuildTimelineUseCase()

    private val breakfast = meal(id = 1, time = LocalTime.of(8, 0))
    private val lunch = meal(id = 2, time = LocalTime.of(12, 30))
    private val snack = meal(id = 3, time = LocalTime.of(14, 0))

    @Test
    fun `meals come in time order with a gap item where they are far apart`() {
        val items = buildTimeline(listOf(snack, breakfast, lunch), TODAY, TODAY.atTime(15, 0), gapAlertHours = 4)

        assertEquals(
            listOf(
                TimelineItem.MealItem(breakfast),
                TimelineItem.GapItem(LocalTime.of(8, 0), LocalTime.of(12, 30), Duration.ofMinutes(270), isOngoing = false),
                TimelineItem.MealItem(lunch),
                TimelineItem.MealItem(snack),
            ),
            items,
        )
    }

    @Test
    fun `a gap of exactly the threshold counts`() {
        val items = buildTimeline(listOf(breakfast, meal(id = 2, time = LocalTime.of(12, 0))), TODAY, TODAY.atTime(13, 0), 4)

        assertTrue(items[1] is TimelineItem.GapItem)
    }

    @Test
    fun `no gap below the threshold`() {
        val items = buildTimeline(listOf(breakfast, lunch), TODAY, TODAY.atTime(13, 0), gapAlertHours = 5)

        assertEquals(listOf(TimelineItem.MealItem(breakfast), TimelineItem.MealItem(lunch)), items)
    }

    @Test
    fun `today ends with an ongoing gap when the last meal was long ago`() {
        val items = buildTimeline(listOf(lunch), TODAY, TODAY.atTime(17, 15), gapAlertHours = 4)

        val gap = items.last() as TimelineItem.GapItem
        assertTrue(gap.isOngoing)
        assertEquals(Duration.ofMinutes(285), gap.length)
    }

    @Test
    fun `a past day never has an ongoing gap`() {
        val yesterday = TODAY.minusDays(1)

        val items = buildTimeline(listOf(meal(date = yesterday, time = LocalTime.of(9, 0))), yesterday, TODAY.atTime(20, 0), 4)

        assertEquals(1, items.size)
    }

    @Test
    fun `an empty day has an empty timeline`() {
        assertEquals(emptyList<TimelineItem>(), buildTimeline(emptyList(), TODAY, TODAY.atTime(20, 0), 4))
    }
}
