package com.dryft.core.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.dryft.core.domain.model.SleepWindow
import com.dryft.core.domain.repo.SettingsRepository
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class SettingsDataStore @Inject constructor(
    private val ds: DataStore<Preferences>,
) : SettingsRepository {

    private val start = intPreferencesKey("sleep_start")
    private val end = intPreferencesKey("sleep_end")
    private val name = stringPreferencesKey("user_name")

    // Default sleep window 23:00–07:00 (1380–420).
    override val sleepWindow = ds.data.map { SleepWindow(it[start] ?: 1380, it[end] ?: 420) }

    override suspend fun setSleepWindow(w: SleepWindow) {
        ds.edit { it[start] = w.startMinute; it[end] = w.endMinute }
    }

    override val userName = ds.data.map { it[name] ?: "" }

    override suspend fun setUserName(name: String) {
        ds.edit { it[this.name] = name }
    }

    private val sealDay = longPreferencesKey("last_seal_day")

    override val lastSealDay = ds.data.map { it[sealDay] ?: 0L }

    override suspend fun setLastSealDay(dayStartMs: Long) {
        ds.edit { it[sealDay] = dayStartMs }
    }

    private val seal = intPreferencesKey("seal_minute")

    // Default 23:00 (1380) — the reveal-time the founder locked before it became configurable.
    override val sealMinute = ds.data.map { it[seal] ?: 23 * 60 }

    override suspend fun setSealMinute(minute: Int) {
        ds.edit { it[seal] = minute }
    }
}
