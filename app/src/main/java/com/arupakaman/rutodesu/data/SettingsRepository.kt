package com.arupakaman.rutodesu.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.SharedPreferencesMigration
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.arupakaman.rutodesu.uiModules.theme.ThemeMode
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

/** Preferences file used by version 1.x. */
internal const val LEGACY_PREFS = "RutodesuSharedPrefs"

// Same key names as version 1.x, so its values carry over.
private val THEME = intPreferencesKey("selectedThemeMode")
private val CHECK_COUNT = intPreferencesKey("checkRootCount")

private val Context.settingsStore: DataStore<Preferences> by preferencesDataStore(
    name = "settings",
    produceMigrations = { context ->
        listOf(SharedPreferencesMigration(context, LEGACY_PREFS, setOf(THEME.name, CHECK_COUNT.name)))
    }
)

class SettingsRepository(context: Context) {

    private val store = context.applicationContext.settingsStore

    val themeMode: Flow<ThemeMode> = store.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { ThemeMode.fromId(it[THEME] ?: ThemeMode.SYSTEM.id) }

    suspend fun setThemeMode(mode: ThemeMode) {
        store.edit { it[THEME] = mode.id }
    }

    /** Counts one root check and returns how many there have been since [resetCheckCount]. */
    suspend fun countCheck(): Int = store.edit { it[CHECK_COUNT] = (it[CHECK_COUNT] ?: 0) + 1 }[CHECK_COUNT] ?: 0

    suspend fun resetCheckCount() {
        store.edit { it[CHECK_COUNT] = 0 }
    }
}
