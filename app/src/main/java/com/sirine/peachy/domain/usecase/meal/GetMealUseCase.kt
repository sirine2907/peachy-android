package com.sirine.peachy.domain.usecase.meal

import com.sirine.peachy.domain.model.Meal
import com.sirine.peachy.domain.repository.MealRepository
import javax.inject.Inject

class GetMealUseCase @Inject constructor(
    private val repository: MealRepository,
) {
    suspend operator fun invoke(id: Long): Meal? = repository.getMeal(id)
}
