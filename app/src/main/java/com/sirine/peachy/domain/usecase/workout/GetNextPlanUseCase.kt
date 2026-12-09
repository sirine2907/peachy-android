package com.sirine.peachy.domain.usecase.workout

import com.sirine.peachy.domain.model.PlanType
import com.sirine.peachy.domain.repository.WorkoutRepository
import java.time.LocalDate
import javax.inject.Inject

/** Plans alternate: after A comes B, after B comes A. The very first workout is A. */
class GetNextPlanUseCase @Inject constructor(
    private val repository: WorkoutRepository,
) {
    suspend operator fun invoke(date: LocalDate): PlanType =
        repository.getLastSessionBefore(date)?.plan?.other() ?: PlanType.A
}
