package com.sirine.peachy.presentation.day

import com.sirine.peachy.domain.model.DayOverview

data class DayUiState(
    val isLoading: Boolean = true,
    val isToday: Boolean = true,
    val overview: DayOverview? = null,
)
