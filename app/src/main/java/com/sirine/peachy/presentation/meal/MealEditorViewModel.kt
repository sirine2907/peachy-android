package com.sirine.peachy.presentation.meal

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sirine.peachy.domain.model.Macros
import com.sirine.peachy.domain.model.Meal
import com.sirine.peachy.domain.parser.MealTextParser
import com.sirine.peachy.domain.usecase.meal.DeleteMealUseCase
import com.sirine.peachy.domain.usecase.meal.GetMealUseCase
import com.sirine.peachy.domain.usecase.meal.MealError
import com.sirine.peachy.domain.usecase.meal.SaveMealResult
import com.sirine.peachy.domain.usecase.meal.SaveMealUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate
import java.time.LocalTime
import java.time.temporal.ChronoUnit
import javax.inject.Inject

@HiltViewModel
class MealEditorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getMeal: GetMealUseCase,
    private val saveMeal: SaveMealUseCase,
    private val deleteMeal: DeleteMealUseCase,
    private val parser: MealTextParser,
    clock: Clock,
) : ViewModel() {

    // Navigation arguments from MealEditorRoute.
    private val mealId: Long = savedStateHandle.get<Long>("mealId") ?: 0L
    private val date: LocalDate =
        savedStateHandle.get<Long>("epochDay")?.let(LocalDate::ofEpochDay) ?: LocalDate.now(clock)

    private val _uiState = MutableStateFlow(
        MealEditorUiState(
            isEditing = mealId != 0L,
            date = date,
            time = LocalTime.now(clock).truncatedTo(ChronoUnit.MINUTES),
        ),
    )
    val uiState: StateFlow<MealEditorUiState> = _uiState.asStateFlow()

    init {
        if (mealId != 0L) loadMeal()
    }

    private fun loadMeal() {
        viewModelScope.launch {
            val meal = getMeal(mealId) ?: return@launch
            _uiState.update {
                it.copy(
                    name = meal.name,
                    kcal = meal.macros.kcal.toString(),
                    protein = meal.macros.proteinG.toInputText(),
                    carbs = meal.macros.carbsG.toInputText(),
                    fat = meal.macros.fatG.toInputText(),
                    date = meal.date,
                    time = meal.time,
                )
            }
        }
    }

    fun onFieldChange(field: MealField, value: String) {
        _uiState.update { state ->
            val updated = when (field) {
                MealField.Name -> state.copy(name = value)
                MealField.Kcal -> state.copy(kcal = value)
                MealField.Protein -> state.copy(protein = value)
                MealField.Carbs -> state.copy(carbs = value)
                MealField.Fat -> state.copy(fat = value)
            }
            updated.copy(errors = state.errors - field)
        }
    }

    fun onModeChange(mode: EditorMode) {
        _uiState.update { it.copy(mode = mode, pasteResult = null) }
    }

    fun onPasteTextChange(text: String) {
        _uiState.update { it.copy(pasteText = text, pasteResult = null) }
    }

    /**
     * Reads the pasted text and copies whatever it found into the form, then switches to the
     * typed view so every number can be checked (and fixed) before saving.
     */
    fun readPastedText() {
        val parsed = parser.parse(_uiState.value.pasteText)
        if (!parsed.foundAnything) {
            _uiState.update { it.copy(pasteResult = PasteResult.NothingFound) }
            return
        }
        _uiState.update {
            it.copy(
                name = parsed.name ?: it.name,
                kcal = parsed.kcal?.toString() ?: it.kcal,
                protein = parsed.proteinG?.toInputText() ?: it.protein,
                carbs = parsed.carbsG?.toInputText() ?: it.carbs,
                fat = parsed.fatG?.toInputText() ?: it.fat,
                errors = emptySet(),
                mode = EditorMode.Type,
                pasteResult = PasteResult.Filled,
            )
        }
    }

    fun onTimeChange(time: LocalTime) {
        _uiState.update { it.copy(time = time) }
    }

    fun save() {
        val state = _uiState.value
        val kcal = state.kcal.trim().toIntOrNull()
        val protein = state.protein.toGramsOrNull()
        val carbs = state.carbs.toGramsOrNull()
        val fat = state.fat.toGramsOrNull()

        if (state.name.isBlank() || kcal == null || protein == null || carbs == null || fat == null) {
            val errors = buildSet {
                if (state.name.isBlank()) add(MealField.Name)
                if (kcal == null) add(MealField.Kcal)
                if (protein == null) add(MealField.Protein)
                if (carbs == null) add(MealField.Carbs)
                if (fat == null) add(MealField.Fat)
            }
            _uiState.update { it.copy(errors = errors) }
            return
        }

        val meal = Meal(
            id = mealId,
            name = state.name,
            macros = Macros(kcal = kcal, proteinG = protein, carbsG = carbs, fatG = fat),
            date = state.date,
            time = state.time,
        )
        viewModelScope.launch {
            when (val result = saveMeal(meal)) {
                is SaveMealResult.Saved -> _uiState.update { it.copy(isFinished = true) }
                is SaveMealResult.Invalid -> _uiState.update { it.copy(errors = result.error.toFields(meal.macros)) }
            }
        }
    }

    fun delete() {
        if (mealId == 0L) return
        viewModelScope.launch {
            deleteMeal(mealId)
            _uiState.update { it.copy(isFinished = true) }
        }
    }

    private fun MealError.toFields(macros: Macros): Set<MealField> = when (this) {
        MealError.BlankName -> setOf(MealField.Name)
        MealError.KcalOutOfRange -> setOf(MealField.Kcal)
        MealError.MacroOutOfRange -> buildSet {
            val range = 0.0..SaveMealUseCase.MAX_GRAMS
            if (macros.proteinG !in range) add(MealField.Protein)
            if (macros.carbsG !in range) add(MealField.Carbs)
            if (macros.fatG !in range) add(MealField.Fat)
        }
    }
}

/** Empty means 0 g; a comma works as the decimal separator too ("12,5"). */
internal fun String.toGramsOrNull(): Double? {
    val cleaned = trim().replace(',', '.')
    return if (cleaned.isEmpty()) 0.0 else cleaned.toDoubleOrNull()
}

/** 25.0 -> "25", 12.5 -> "12.5", for putting a number back into a text field. */
internal fun Double.toInputText(): String = if (this % 1.0 == 0.0) toLong().toString() else toString()
