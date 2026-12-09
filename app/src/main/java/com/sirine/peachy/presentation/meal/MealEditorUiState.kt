package com.sirine.peachy.presentation.meal

import java.time.LocalDate
import java.time.LocalTime

enum class MealField { Name, Kcal, Protein, Carbs, Fat }

/** A new meal can be typed in or pasted; pasting fills the typed form for review. */
enum class EditorMode { Type, Paste }

enum class PasteResult { Filled, NothingFound }

/** The numbers are kept as the raw text the user typed; they are parsed only on save. */
data class MealEditorUiState(
    val isEditing: Boolean = false,
    val mode: EditorMode = EditorMode.Type,
    val name: String = "",
    val kcal: String = "",
    val protein: String = "",
    val carbs: String = "",
    val fat: String = "",
    val date: LocalDate,
    val time: LocalTime,
    val errors: Set<MealField> = emptySet(),
    val pasteText: String = "",
    val pasteResult: PasteResult? = null,
    /** Set once the meal is saved or deleted; the screen then closes itself. */
    val isFinished: Boolean = false,
)
