package com.sirine.peachy.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import com.sirine.peachy.domain.model.Macros
import com.sirine.peachy.domain.model.UserSettings
import com.sirine.peachy.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import java.time.LocalDate
import javax.inject.Inject

/**
 * DataStore is the modern SharedPreferences: async, and it exposes the values as a Flow,
 * so the UI reacts to a change without being told (shared_preferences can't do that).
 */
class SettingsRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : SettingsRepository {

    override val settings: Flow<UserSettings> = dataStore.data
        .catch { error ->
            // A corrupted or unreadable file falls back to the defaults instead of crashing.
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { prefs ->
            val defaults = UserSettings.DefaultTargets
            UserSettings(
                targets = Macros(
                    kcal = prefs[Keys.TARGET_KCAL] ?: defaults.kcal,
                    proteinG = prefs[Keys.TARGET_PROTEIN] ?: defaults.proteinG,
                    carbsG = prefs[Keys.TARGET_CARBS] ?: defaults.carbsG,
                    fatG = prefs[Keys.TARGET_FAT] ?: defaults.fatG,
                ),
                gapAlertHours = prefs[Keys.GAP_ALERT_HOURS] ?: UserSettings.DEFAULT_GAP_ALERT_HOURS,
                lastCelebratedDate = prefs[Keys.LAST_CELEBRATED_DAY]?.let(LocalDate::ofEpochDay),
            )
        }

    override suspend fun setTargets(targets: Macros) {
        dataStore.edit { prefs ->
            prefs[Keys.TARGET_KCAL] = targets.kcal
            prefs[Keys.TARGET_PROTEIN] = targets.proteinG
            prefs[Keys.TARGET_CARBS] = targets.carbsG
            prefs[Keys.TARGET_FAT] = targets.fatG
        }
    }

    override suspend fun setGapAlertHours(hours: Int) {
        dataStore.edit { it[Keys.GAP_ALERT_HOURS] = hours }
    }

    override suspend fun setLastCelebratedDate(date: LocalDate) {
        dataStore.edit { it[Keys.LAST_CELEBRATED_DAY] = date.toEpochDay() }
    }

    private object Keys {
        val TARGET_KCAL = intPreferencesKey("target_kcal")
        val TARGET_PROTEIN = doublePreferencesKey("target_protein")
        val TARGET_CARBS = doublePreferencesKey("target_carbs")
        val TARGET_FAT = doublePreferencesKey("target_fat")
        val GAP_ALERT_HOURS = intPreferencesKey("gap_alert_hours")
        val LAST_CELEBRATED_DAY = longPreferencesKey("last_celebrated_day")
    }
}
