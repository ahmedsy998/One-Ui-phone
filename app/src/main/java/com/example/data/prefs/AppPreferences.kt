package com.example.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.oneUiDataStore by preferencesDataStore(name = "oneui_phone_prefs")

class AppPreferences(private val context: Context) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LANGUAGE = stringPreferencesKey("language")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val ANIMATION_ENABLED = booleanPreferencesKey("animation_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val DEFAULT_SIM = intPreferencesKey("default_sim")
    }

    private val safeData: Flow<Preferences> = context.oneUiDataStore.data
        .catch { err ->
            if (err is IOException) {
                emit(emptyPreferences())
            } else {
                throw err
            }
        }

    val themeMode: Flow<String> = safeData.map { it[Keys.THEME_MODE] ?: "SYSTEM" }
    val language: Flow<String> = safeData.map { it[Keys.LANGUAGE] ?: "ar" }
    val onboardingCompleted: Flow<Boolean> =
        safeData.map { it[Keys.ONBOARDING_COMPLETED] ?: false }

    suspend fun setThemeMode(mode: String) {
        runCatching { context.oneUiDataStore.edit { it[Keys.THEME_MODE] = mode } }
    }

    suspend fun setLanguage(lang: String) {
        runCatching { context.oneUiDataStore.edit { it[Keys.LANGUAGE] = lang } }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        runCatching { context.oneUiDataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed } }
    }

    suspend fun setAnimationEnabled(enabled: Boolean) {
        runCatching { context.oneUiDataStore.edit { it[Keys.ANIMATION_ENABLED] = enabled } }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        runCatching { context.oneUiDataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled } }
    }

    suspend fun setDefaultSim(slot: Int) {
        runCatching { context.oneUiDataStore.edit { it[Keys.DEFAULT_SIM] = slot } }
    }
}
