package com.sirine.peachy.presentation.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sirine.peachy.domain.model.HistoryOverview
import com.sirine.peachy.domain.usecase.history.ObserveHistoryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class HistoryUiState(
    val isLoading: Boolean = true,
    val overview: HistoryOverview? = null,
)

@HiltViewModel
class HistoryViewModel @Inject constructor(
    observeHistory: ObserveHistoryUseCase,
) : ViewModel() {

    val uiState: StateFlow<HistoryUiState> = observeHistory()
        .map { HistoryUiState(isLoading = false, overview = it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HistoryUiState())
}
