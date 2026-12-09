package com.sirine.peachy.domain.usecase.settings

import com.sirine.peachy.domain.model.Macros
import com.sirine.peachy.domain.repository.SettingsRepository
import javax.inject.Inject

class UpdateTargetsUseCase @Inject constructor(
    private val repository: SettingsRepository,
) {
    /** Returns false (and saves nothing) when a target is outside a sensible range. */
    suspend operator fun invoke(targets: Macros): Boolean {
        val valid = targets.kcal in KCAL_RANGE &&
            listOf(targets.proteinG, targets.carbsG, targets.fatG).all { it in GRAMS_RANGE }
        if (valid) repository.setTargets(targets)
        return valid
    }

    companion object {
        val KCAL_RANGE = 1000..8000
        val GRAMS_RANGE = 1.0..1000.0
    }
}
