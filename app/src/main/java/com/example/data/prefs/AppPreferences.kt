package com.example.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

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

    val themeMode: Flow<String> = context.oneUiDataStore.data.map { it[Keys.THEME_MODE] ?: "SYSTEM" }
    val language: Flow<String> = context.oneUiDataStore.data.map { it[Keys.LANGUAGE] ?: "ar" }
    val onboardingCompleted: Flow<Boolean> =
        context.oneUiDataStore.data.map { it[Keys.ONBOARDING_COMPLETED] ?: false }

    suspend fun setThemeMode(mode: String) {
        context.oneUiDataStore.edit { it[Keys.THEME_MODE] = mode }
    }

    suspend fun setLanguage(lang: String) {
        context.oneUiDataStore.edit { it[Keys.LANGUAGE] = lang }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.oneUiDataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun setAnimationEnabled(enabled: Boolean) {
        context.oneUiDataStore.edit { it[Keys.ANIMATION_ENABLED] = enabled }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.oneUiDataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun setDefaultSim(slot: Int) {
        context.oneUiDataStore.edit { it[Keys.DEFAULT_SIM] = slot }
    }
}
