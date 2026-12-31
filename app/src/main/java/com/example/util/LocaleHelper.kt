package com.example.util

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

/**
 * Persists the user's chosen language synchronously so Activities can apply locale
 * via [android.view.ContextThemeWrapper.applyOverrideConfiguration] inside
 * `attachBaseContext`, preserving the genuine ComponentActivity instance as
 * `LocalContext.current` (required for `rememberLauncherForActivityResult`,
 * BackHandler/NavHost, and Telecom system dialogs).
 */
object LocaleHelper {
    private const val PREFS_NAME = "oneui_locale_prefs"
    private const val KEY_LANGUAGE = "language"
    const val DEFAULT_LANGUAGE = "ar"

    fun getSavedLanguage(context: Context): String {
        return runCatching {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            normalize(prefs.getString(KEY_LANGUAGE, DEFAULT_LANGUAGE))
        }.getOrDefault(DEFAULT_LANGUAGE)
    }

    fun saveLanguage(context: Context, languageCode: String) {
        runCatching {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit().putString(KEY_LANGUAGE, normalize(languageCode)).apply()
        }
    }

    fun normalize(languageCode: String?): String =
        if (languageCode == "en") "en" else DEFAULT_LANGUAGE

    fun createOverrideConfiguration(base: Context, languageCode: String): Configuration {
        val normalized = normalize(languageCode)
        val locale = Locale.forLanguageTag(normalized)
        Locale.setDefault(locale)
        val config = Configuration(base.resources.configuration)
        config.setLocale(locale)
        config.setLayoutDirection(locale)
        return config
    }
}
