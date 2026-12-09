package com.sirine.peachy.domain.repository

import com.sirine.peachy.domain.model.Macros
import com.sirine.peachy.domain.model.UserSettings
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface SettingsRepository {
    val settings: Flow<UserSettings>

    suspend fun setTargets(targets: Macros)

    suspend fun setGapAlertHours(hours: Int)

    suspend fun setLastCelebratedDate(date: LocalDate)
}
