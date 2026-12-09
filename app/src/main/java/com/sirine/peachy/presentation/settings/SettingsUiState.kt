package com.sirine.peachy.presentation.settings

data class SettingsUiState(
    val isLoading: Boolean = true,
    val kcal: String = "",
    val protein: String = "",
    val carbs: String = "",
    val fat: String = "",
    val targetsError: Boolean = false,
    /** True right after a successful save, until the "Saved" snackbar has been shown. */
    val targetsSaved: Boolean = false,
)

enum class TargetField { Kcal, Protein, Carbs, Fat }
