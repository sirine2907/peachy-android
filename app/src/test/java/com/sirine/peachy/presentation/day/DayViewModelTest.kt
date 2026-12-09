package com.sirine.peachy.presentation.day

import androidx.lifecycle.SavedStateHandle
import com.sirine.peachy.core.util.MinuteTicker
import com.sirine.peachy.domain.model.DayOverview
import com.sirine.peachy.domain.model.UserSettings
import com.sirine.peachy.domain.usecase.meal.BuildTimelineUseCase
import com.sirine.peachy.domain.usecase.meal.ObserveDayUseCase
import com.sirine.peachy.domain.usecase.settings.MarkCelebratedUseCase
import com.sirine.peachy.domain.usecase.settings.ObserveSettingsUseCase
import com.sirine.peachy.testutil.MainDispatcherRule
import com.sirine.peachy.testutil.TODAY
import com.sirine.peachy.testutil.meal
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDateTime
import java.time.LocalTime

@OptIn(ExperimentalCoroutinesApi::class)
class DayViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val observeDay = mockk<ObserveDayUseCase>()
    private val observeSettings = mockk<ObserveSettingsUseCase> {
        every { this@mockk.invoke() } returns flowOf(UserSettings(gapAlertHours = 4))
    }

    private val markCelebrated = mockk<MarkCelebratedUseCase>(relaxed = true)

    private fun viewModel(now: LocalDateTime, savedState: SavedStateHandle = SavedStateHandle()) = DayViewModel(
        savedStateHandle = savedState,
        observeDay = observeDay,
        observeSettings = observeSettings,
        buildTimeline = BuildTimelineUseCase(),
        markCelebrated = markCelebrated,
        ticker = mockk<MinuteTicker> { every { ticks() } returns flowOf(now) },
    )

    /** uiState only runs while someone collects it (WhileSubscribed), so collect in the background. */
    private fun TestScope.startCollecting(viewModel: DayViewModel) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }
    }

    @Test
    fun `today tab shows the ticker's day`() = runTest {
        every { observeDay(TODAY) } returns flowOf(DayOverview(TODAY, listOf(meal(kcal = 650)), UserSettings.DefaultTargets))

        val viewModel = viewModel(now = TODAY.atTime(9, 0))
        startCollecting(viewModel)

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertTrue(state.isToday)
        assertEquals(650, state.overview?.totals?.kcal)
        assertNull(state.ongoingGap)
    }

    @Test
    fun `a long time since the last meal shows an ongoing gap`() = runTest {
        val lunch = meal(time = LocalTime.of(12, 0))
        every { observeDay(TODAY) } returns flowOf(DayOverview(TODAY, listOf(lunch), UserSettings.DefaultTargets))

        val viewModel = viewModel(now = TODAY.atTime(16, 30))
        startCollecting(viewModel)

        val gap = viewModel.uiState.value.ongoingGap
        assertNotNull(gap)
        assertEquals(270L, gap!!.length.toMinutes())
    }

    @Test
    fun `a day opened from history shows that day`() = runTest {
        val pastDay = TODAY.minusDays(3)
        every { observeDay(pastDay) } returns flowOf(DayOverview(pastDay, emptyList(), UserSettings.DefaultTargets))

        val viewModel = viewModel(
            now = TODAY.atTime(9, 0),
            savedState = SavedStateHandle(mapOf("epochDay" to pastDay.toEpochDay())),
        )
        startCollecting(viewModel)

        val state = viewModel.uiState.value
        assertFalse(state.isToday)
        assertEquals(pastDay, state.overview?.date)
    }

    @Test
    fun `reaching the kcal target celebrates once`() = runTest {
        val targets = UserSettings.DefaultTargets.copy(kcal = 1000)
        every { observeDay(TODAY) } returns flowOf(DayOverview(TODAY, listOf(meal(kcal = 1200)), targets))

        val viewModel = viewModel(now = TODAY.atTime(20, 0))
        startCollecting(viewModel)
        assertTrue(viewModel.uiState.value.showCelebration)

        viewModel.onCelebrationShown()
        coVerify { markCelebrated(TODAY) }
    }

    @Test
    fun `no celebration when today was already celebrated`() = runTest {
        val targets = UserSettings.DefaultTargets.copy(kcal = 1000)
        every { observeSettings() } returns flowOf(UserSettings(lastCelebratedDate = TODAY))
        every { observeDay(TODAY) } returns flowOf(DayOverview(TODAY, listOf(meal(kcal = 1200)), targets))

        val viewModel = viewModel(now = TODAY.atTime(20, 0))
        startCollecting(viewModel)

        assertFalse(viewModel.uiState.value.showCelebration)
    }
}
