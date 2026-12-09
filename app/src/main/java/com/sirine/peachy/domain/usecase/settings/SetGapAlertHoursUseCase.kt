package com.sirine.peachy.domain.usecase.settings

import com.sirine.peachy.domain.repository.SettingsRepository
import javax.inject.Inject

class SetGapAlertHoursUseCase @Inject constructor(
    private val repository: SettingsRepository,
) {
    suspend operator fun invoke(hours: Int) {
        repository.setGapAlertHours(hours.coerceIn(RANGE))
    }

    companion object {
        val RANGE = 2..8
    }
}
