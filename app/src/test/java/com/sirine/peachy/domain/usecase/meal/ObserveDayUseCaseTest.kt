package com.sirine.peachy.domain.usecase.meal

import com.sirine.peachy.domain.model.Macros
import com.sirine.peachy.domain.model.UserSettings
import com.sirine.peachy.domain.repository.MealRepository
import com.sirine.peachy.domain.repository.SettingsRepository
import com.sirine.peachy.testutil.TODAY
import com.sirine.peachy.testutil.meal
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalTime

class ObserveDayUseCaseTest {

    private val mealRepository = mockk<MealRepository>()
    private val settingsRepository = mockk<SettingsRepository>()
    private val observeDay = ObserveDayUseCase(mealRepository, settingsRepository)

    @Test
    fun `combines the day's meals with the targets, sorted by time`() = runTest {
        val lunch = meal(id = 2, kcal = 800, time = LocalTime.of(12, 40))
        val breakfast = meal(id = 1, kcal = 600, time = LocalTime.of(8, 10))
        val targets = Macros(2000, 100.0, 250.0, 70.0)
        every { mealRepository.observeMeals(TODAY) } returns flowOf(listOf(lunch, breakfast))
        every { settingsRepository.settings } returns flowOf(UserSettings(targets = targets))

        val overview = observeDay(TODAY).first()

        assertEquals(listOf(breakfast, lunch), overview.meals)
        assertEquals(1400, overview.totals.kcal)
        assertEquals(600, overview.remaining.kcal)
        assertEquals(targets, overview.targets)
    }
}
