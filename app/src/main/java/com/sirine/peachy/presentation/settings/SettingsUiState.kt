package com.sirine.peachy.presentation.settings

import com.sirine.peachy.domain.model.UserSettings

data class SettingsUiState(
    val isLoading: Boolean = true,
    val kcal: String = "",
    val protein: String = "",
    val carbs: String = "",
    val fat: String = "",
    val targetsError: Boolean = false,
    /** True right after a successful save, until the "Saved" snackbar has been shown. */
    val targetsSaved: Boolean = false,
    val gapAlertHours: Int = UserSettings.DEFAULT_GAP_ALERT_HOURS,
)

enum class TargetField { Kcal, Protein, Carbs, Fat }
