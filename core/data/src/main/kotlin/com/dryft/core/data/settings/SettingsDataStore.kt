package com.dryft.core.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import com.dryft.core.domain.model.SleepWindow
import com.dryft.core.domain.repo.SettingsRepository
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class SettingsDataStore @Inject constructor(
    private val ds: DataStore<Preferences>,
) : SettingsRepository {

    private val start = intPreferencesKey("sleep_start")
    private val end = intPreferencesKey("sleep_end")

    // Default sleep window 23:00–07:00 (1380–420).
    override val sleepWindow = ds.data.map { SleepWindow(it[start] ?: 1380, it[end] ?: 420) }

    override suspend fun setSleepWindow(w: SleepWindow) {
        ds.edit { it[start] = w.startMinute; it[end] = w.endMinute }
    }
}
