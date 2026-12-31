package com.example

import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.MainViewModel
import com.example.ui.OneUiPhoneRoot
import com.example.ui.theme.OneUiPhoneTheme
import java.util.Locale

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels {
        val app = application as OneUiPhoneApp
        MainViewModel.Factory(app, app.container.repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val initialTel = extractTelNumber(intent)

        setContent {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val baseContext = LocalContext.current
            val localizedContext = remember(baseContext, settings.language) {
                val locale = Locale.forLanguageTag(settings.language)
                Locale.setDefault(locale)
                val config = Configuration(baseContext.resources.configuration)
                config.setLocale(locale)
                config.setLayoutDirection(locale)
                baseContext.createConfigurationContext(config)
            }

            CompositionLocalProvider(LocalContext provides localizedContext) {
                OneUiPhoneTheme(
                    themeMode = settings.themeMode,
                    languageCode = settings.language,
                ) {
                    OneUiPhoneRoot(
                        viewModel = viewModel,
                        initialTelNumber = initialTel,
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        extractTelNumber(intent)?.let { viewModel.setDialNumber(it) }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshPermissionsAndDeviceData()
    }

    private fun extractTelNumber(intent: Intent?): String? {
        if (intent?.action == Intent.ACTION_VIEW && intent.data?.scheme == "tel") {
            return intent.data?.schemeSpecificPart?.trim()?.takeIf { it.isNotEmpty() }
        }
        return null
    }
}
