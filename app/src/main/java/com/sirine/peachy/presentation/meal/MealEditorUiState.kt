package com.sirine.peachy.presentation.meal

import java.time.LocalDate
import java.time.LocalTime

enum class MealField { Name, Kcal, Protein, Carbs, Fat }

/** The numbers are kept as the raw text the user typed; they are parsed only on save. */
data class MealEditorUiState(
    val isEditing: Boolean = false,
    val name: String = "",
    val kcal: String = "",
    val protein: String = "",
    val carbs: String = "",
    val fat: String = "",
    val date: LocalDate,
    val time: LocalTime,
    val errors: Set<MealField> = emptySet(),
    /** Set once the meal is saved or deleted; the screen then closes itself. */
    val isFinished: Boolean = false,
)
