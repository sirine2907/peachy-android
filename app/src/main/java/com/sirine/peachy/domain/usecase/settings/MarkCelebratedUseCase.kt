package com.sirine.peachy.domain.usecase.settings

import com.sirine.peachy.domain.repository.SettingsRepository
import java.time.LocalDate
import javax.inject.Inject

class MarkCelebratedUseCase @Inject constructor(
    private val repository: SettingsRepository,
) {
    suspend operator fun invoke(date: LocalDate) = repository.setLastCelebratedDate(date)
}
