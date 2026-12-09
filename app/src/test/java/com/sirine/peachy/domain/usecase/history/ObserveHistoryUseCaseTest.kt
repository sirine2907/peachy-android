package com.sirine.peachy.domain.usecase.history

import com.sirine.peachy.domain.model.DaySummary
import com.sirine.peachy.domain.model.Macros
import com.sirine.peachy.domain.model.UserSettings
import com.sirine.peachy.domain.repository.MealRepository
import com.sirine.peachy.domain.repository.SettingsRepository
import com.sirine.peachy.testutil.FIXED_CLOCK
import com.sirine.peachy.testutil.TODAY
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ObserveHistoryUseCaseTest {

    private val mealRepository = mockk<MealRepository>()
    private val settingsRepository = mockk<SettingsRepository> {
        every { settings } returns flowOf(UserSettings(targets = Macros(2000, 100.0, 250.0, 70.0)))
    }
    private val observeHistory = ObserveHistoryUseCase(mealRepository, settingsRepository, FIXED_CLOCK)

    private fun day(daysAgo: Long, kcal: Int) = DaySummary(TODAY.minusDays(daysAgo), Macros(kcal = kcal), mealCount = 3)

    @Test
    fun `lists days newest first and marks the ones on target`() = runTest {
        every { mealRepository.observeDaySummaries() } returns flowOf(listOf(day(2, 1500), day(0, 2100), day(1, 2000)))

        val history = observeHistory().first()

        assertEquals(listOf(TODAY, TODAY.minusDays(1), TODAY.minusDays(2)), history.days.map { it.summary.date })
        assertEquals(listOf(true, true, false), history.days.map { it.reachedTarget })
    }

    @Test
    fun `week summary only counts the last 7 days`() = runTest {
        every { mealRepository.observeDaySummaries() } returns flowOf(
            listOf(day(0, 2400), day(3, 1600), day(6, 2000), day(7, 5000), day(30, 100)),
        )

        val history = observeHistory().first()

        assertEquals(3, history.loggedDaysThisWeek)
        assertEquals(2000, history.weekAverageKcal)
        assertEquals(2, history.daysOnTargetThisWeek)
        assertEquals(5, history.days.size)
    }

    @Test
    fun `no logged days gives an empty, zeroed summary`() = runTest {
        every { mealRepository.observeDaySummaries() } returns flowOf(emptyList())

        val history = observeHistory().first()

        assertEquals(0, history.weekAverageKcal)
        assertEquals(0, history.daysOnTargetThisWeek)
        assertEquals(emptyList<Any>(), history.days)
    }
}
