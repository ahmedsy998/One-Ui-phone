package com.example

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.MainViewModel
import com.example.ui.OneUiPhoneRoot
import com.example.ui.theme.OneUiPhoneTheme
import com.example.util.LocaleHelper

class MainActivity : ComponentActivity() {

    private var appliedLanguage: String = LocaleHelper.DEFAULT_LANGUAGE

    private val viewModel: MainViewModel by viewModels {
        val app = application as OneUiPhoneApp
        MainViewModel.Factory(app, app.container.repository)
    }

    override fun attachBaseContext(newBase: Context) {
        val lang = LocaleHelper.getSavedLanguage(newBase)
        appliedLanguage = lang
        super.attachBaseContext(newBase)
        runCatching {
            val config = LocaleHelper.createOverrideConfiguration(newBase, lang)
            applyOverrideConfiguration(config)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val initialTel = extractTelNumber(intent)

        setContent {
            val settings by viewModel.settings.collectAsStateWithLifecycle()

            OneUiPhoneTheme(
                themeMode = settings.themeMode,
                languageCode = settings.language,
            ) {
                OneUiPhoneRoot(
                    viewModel = viewModel,
                    initialTelNumber = initialTel,
                    onLanguageSelected = { newLang ->
                        val normalized = LocaleHelper.normalize(newLang)
                        LocaleHelper.saveLanguage(this, normalized)
                        viewModel.setLanguage(normalized)
                        if (normalized != appliedLanguage) {
                            appliedLanguage = normalized
                            recreate()
                        }
                    },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        extractTelNumber(intent)?.let { viewModel.setDialNumber(it) }
    }

    override fun onResume() {
        super.onResume()
        runCatching {
            viewModel.refreshPermissionsAndDeviceData()
        }
    }

    private fun extractTelNumber(intent: Intent?): String? {
        if (intent?.action == Intent.ACTION_VIEW && intent.data?.scheme == "tel") {
            return intent.data?.schemeSpecificPart?.trim()?.takeIf { it.isNotEmpty() }
        }
        return null
    }
}
