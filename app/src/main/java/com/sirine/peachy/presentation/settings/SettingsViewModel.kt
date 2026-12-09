package com.sirine.peachy.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sirine.peachy.domain.model.Macros
import com.sirine.peachy.domain.usecase.settings.ObserveSettingsUseCase
import com.sirine.peachy.domain.usecase.settings.UpdateTargetsUseCase
import com.sirine.peachy.presentation.meal.toGramsOrNull
import com.sirine.peachy.presentation.meal.toInputText
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val observeSettings: ObserveSettingsUseCase,
    private val updateTargets: UpdateTargetsUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        // The form is filled once with the saved targets; after that the text fields are the source of truth.
        viewModelScope.launch {
            val targets = observeSettings().first().targets
            _uiState.update {
                it.copy(
                    isLoading = false,
                    kcal = targets.kcal.toString(),
                    protein = targets.proteinG.toInputText(),
                    carbs = targets.carbsG.toInputText(),
                    fat = targets.fatG.toInputText(),
                )
            }
        }
    }

    fun onTargetChange(field: TargetField, value: String) {
        _uiState.update { state ->
            val updated = when (field) {
                TargetField.Kcal -> state.copy(kcal = value)
                TargetField.Protein -> state.copy(protein = value)
                TargetField.Carbs -> state.copy(carbs = value)
                TargetField.Fat -> state.copy(fat = value)
            }
            updated.copy(targetsError = false)
        }
    }

    fun saveTargets() {
        val state = _uiState.value
        val kcal = state.kcal.trim().toIntOrNull()
        val protein = state.protein.toGramsOrNull()
        val carbs = state.carbs.toGramsOrNull()
        val fat = state.fat.toGramsOrNull()
        if (kcal == null || protein == null || carbs == null || fat == null) {
            _uiState.update { it.copy(targetsError = true) }
            return
        }
        viewModelScope.launch {
            val saved = updateTargets(Macros(kcal = kcal, proteinG = protein, carbsG = carbs, fatG = fat))
            _uiState.update { it.copy(targetsError = !saved, targetsSaved = saved) }
        }
    }

    fun onSavedMessageShown() {
        _uiState.update { it.copy(targetsSaved = false) }
    }
}
