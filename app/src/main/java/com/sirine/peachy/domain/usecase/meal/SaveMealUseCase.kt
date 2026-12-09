package com.sirine.peachy.domain.usecase.meal

import com.sirine.peachy.domain.model.Meal
import com.sirine.peachy.domain.repository.MealRepository
import javax.inject.Inject

enum class MealError { BlankName, KcalOutOfRange, MacroOutOfRange }

sealed interface SaveMealResult {
    data class Saved(val id: Long) : SaveMealResult
    data class Invalid(val error: MealError) : SaveMealResult
}

class SaveMealUseCase @Inject constructor(
    private val repository: MealRepository,
) {
    suspend operator fun invoke(meal: Meal): SaveMealResult {
        val name = meal.name.trim()
        val macros = meal.macros
        val error = when {
            name.isEmpty() -> MealError.BlankName
            macros.kcal !in 1..MAX_KCAL -> MealError.KcalOutOfRange
            listOf(macros.proteinG, macros.carbsG, macros.fatG).any { it !in 0.0..MAX_GRAMS } -> MealError.MacroOutOfRange
            else -> null
        }
        if (error != null) return SaveMealResult.Invalid(error)

        val id = repository.saveMeal(meal.copy(name = name))
        return SaveMealResult.Saved(id)
    }

    companion object {
        const val MAX_KCAL = 5000
        const val MAX_GRAMS = 500.0
    }
}
