package com.sirine.peachy.presentation.day

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sirine.peachy.core.util.MinuteTicker
import com.sirine.peachy.domain.usecase.meal.BuildTimelineUseCase
import com.sirine.peachy.domain.usecase.meal.ObserveDayUseCase
import com.sirine.peachy.domain.usecase.settings.MarkCelebratedUseCase
import com.sirine.peachy.domain.usecase.settings.ObserveSettingsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import javax.inject.Inject

/**
 * Plays the role of a Cubit: it turns use-case streams into one [StateFlow] of UI state,
 * and survives rotation because Android keeps ViewModels alive across configuration changes.
 *
 * The same ViewModel powers the Today tab and a past day opened from History:
 * with an "epochDay" navigation argument it shows that day, without one it follows the clock,
 * so the screen flips to the new day at midnight by itself.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class DayViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeDay: ObserveDayUseCase,
    observeSettings: ObserveSettingsUseCase,
    buildTimeline: BuildTimelineUseCase,
    private val markCelebrated: MarkCelebratedUseCase,
    ticker: MinuteTicker,
) : ViewModel() {

    private val fixedDate: LocalDate? = savedStateHandle.get<Long>("epochDay")?.let(LocalDate::ofEpochDay)

    /** Ticks every minute, so gap alerts ("No meal for 4h 12m") stay up to date. */
    private val now: Flow<LocalDateTime> = ticker.ticks()

    private val dates: Flow<LocalDate> =
        if (fixedDate != null) flowOf(fixedDate) else now.map { it.toLocalDate() }.distinctUntilChanged()

    val uiState: StateFlow<DayUiState> = combine(
        dates.flatMapLatest { date -> observeDay(date) },
        now,
        observeSettings(),
    ) { overview, now, settings ->
        DayUiState(
            isLoading = false,
            isToday = fixedDate == null,
            overview = overview,
            timeline = buildTimeline(overview.meals, overview.date, now, settings.gapAlertHours),
            showCelebration = fixedDate == null &&
                overview.targetReached &&
                settings.lastCelebratedDate != overview.date,
        )
    }
        // WhileSubscribed(5s): stop the database queries when the screen is gone,
        // but survive the short gap of a screen rotation.
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DayUiState(isToday = fixedDate == null))

    fun onCelebrationShown() {
        val date = uiState.value.overview?.date ?: return
        viewModelScope.launch { markCelebrated(date) }
    }
}
