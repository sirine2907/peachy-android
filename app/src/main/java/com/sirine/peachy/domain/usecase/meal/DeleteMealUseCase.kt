package com.sirine.peachy.domain.usecase.meal

import com.sirine.peachy.domain.repository.MealRepository
import javax.inject.Inject

class DeleteMealUseCase @Inject constructor(
    private val repository: MealRepository,
) {
    suspend operator fun invoke(id: Long) = repository.deleteMeal(id)
}
