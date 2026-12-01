package com.example.mypets.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

enum class ThemeMode(val label: String) {
    SYSTEM("Zgodnie z systemem"),
    LIGHT("Jasny"),
    DARK("Ciemny")
}

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val remindersEnabled: Boolean = true,
    val showTodayPopup: Boolean = true
)

interface SettingsRepository {
    val settings: Flow<AppSettings>
    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setRemindersEnabled(enabled: Boolean)
    suspend fun setShowTodayPopup(enabled: Boolean)
}

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

/** Ustawienia w Jetpack DataStore (następca SharedPreferences, asynchroniczny, oparty na Flow). */
class DataStoreSettingsRepository(private val context: Context) : SettingsRepository {

    private object Keys {
        val THEME = stringPreferencesKey("theme_mode")
        val REMINDERS = booleanPreferencesKey("reminders_enabled")
        val TODAY_POPUP = booleanPreferencesKey("show_today_popup")
    }

    override val settings: Flow<AppSettings> = context.dataStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { prefs ->
            AppSettings(
                themeMode = prefs[Keys.THEME]
                    ?.let { name -> ThemeMode.entries.firstOrNull { it.name == name } }
                    ?: ThemeMode.SYSTEM,
                remindersEnabled = prefs[Keys.REMINDERS] ?: true,
                showTodayPopup = prefs[Keys.TODAY_POPUP] ?: true
            )
        }

    override suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME] = mode.name }
    }

    override suspend fun setRemindersEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.REMINDERS] = enabled }
    }

    override suspend fun setShowTodayPopup(enabled: Boolean) {
        context.dataStore.edit { it[Keys.TODAY_POPUP] = enabled }
    }
}
