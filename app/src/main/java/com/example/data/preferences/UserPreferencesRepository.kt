package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import com.example.model.AppThemeMode
import com.example.model.CurrencyCode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Locale

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "jehman_prefs")

data class UserPreferences(
    val activeCurrency: CurrencyCode = CurrencyCode.EUR,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val language: AppLanguage = AppLanguage.FR
)

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val ACTIVE_CURRENCY = stringPreferencesKey("active_currency")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LANGUAGE = stringPreferencesKey("language")
    }

    private val defaultLanguage: AppLanguage =
        if (Locale.getDefault().language == "en") AppLanguage.EN else AppLanguage.FR

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            activeCurrency = CurrencyCode.fromCode(prefs[Keys.ACTIVE_CURRENCY]),
            themeMode = prefs[Keys.THEME_MODE]?.let { name ->
                AppThemeMode.entries.firstOrNull { it.name == name }
            } ?: AppThemeMode.SYSTEM,
            language = prefs[Keys.LANGUAGE]?.let { tag ->
                AppLanguage.fromTag(tag)
            } ?: defaultLanguage
        )
    }

    suspend fun setActiveCurrency(currency: CurrencyCode) {
        context.dataStore.edit { it[Keys.ACTIVE_CURRENCY] = currency.code }
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.tag }
    }
}
