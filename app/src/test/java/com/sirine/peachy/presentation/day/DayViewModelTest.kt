package com.sirine.peachy.presentation.day

import androidx.lifecycle.SavedStateHandle
import com.sirine.peachy.core.util.MinuteTicker
import com.sirine.peachy.domain.model.DayOverview
import com.sirine.peachy.domain.model.UserSettings
import com.sirine.peachy.domain.usecase.meal.ObserveDayUseCase
import com.sirine.peachy.testutil.MainDispatcherRule
import com.sirine.peachy.testutil.TODAY
import com.sirine.peachy.testutil.meal
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DayViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val observeDay = mockk<ObserveDayUseCase>()
    private val ticker = mockk<MinuteTicker> {
        every { ticks() } returns flowOf(TODAY.atTime(14, 0))
    }

    @Test
    fun `today tab shows the ticker's day`() = runTest {
        val overview = DayOverview(TODAY, listOf(meal(kcal = 650)), UserSettings.DefaultTargets)
        every { observeDay(TODAY) } returns flowOf(overview)

        val viewModel = DayViewModel(SavedStateHandle(), observeDay, ticker)
        // uiState only runs while someone collects it (WhileSubscribed), so collect in the background.
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertTrue(state.isToday)
        assertEquals(650, state.overview?.totals?.kcal)
    }

    @Test
    fun `a day opened from history shows that day`() = runTest {
        val pastDay = TODAY.minusDays(3)
        every { observeDay(pastDay) } returns flowOf(DayOverview(pastDay, emptyList(), UserSettings.DefaultTargets))

        val viewModel = DayViewModel(SavedStateHandle(mapOf("epochDay" to pastDay.toEpochDay())), observeDay, ticker)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }

        val state = viewModel.uiState.value
        assertFalse(state.isToday)
        assertEquals(pastDay, state.overview?.date)
    }
}
