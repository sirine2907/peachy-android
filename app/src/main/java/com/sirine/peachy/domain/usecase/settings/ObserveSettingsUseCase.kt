package com.sirine.peachy.domain.usecase.settings

import com.sirine.peachy.domain.model.UserSettings
import com.sirine.peachy.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveSettingsUseCase @Inject constructor(
    private val repository: SettingsRepository,
) {
    operator fun invoke(): Flow<UserSettings> = repository.settings
}
