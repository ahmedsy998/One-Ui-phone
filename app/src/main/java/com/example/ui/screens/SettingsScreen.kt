package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PhoneInTalk
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SimCard
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.data.db.GlobalSettingsEntity
import com.example.data.model.CallPreviewState
import com.example.data.model.CallerBackgroundCatalog
import com.example.data.model.SimInfo
import com.example.ui.components.OneUiLargeHeader
import com.example.ui.components.OneUiSectionCard
import com.example.ui.components.OneUiSettingsRow
import com.example.ui.theme.CallGreen
import com.example.ui.theme.LocalOneUiColors

@Composable
fun SettingsScreen(
    settings: GlobalSettingsEntity,
    activeSims: List<SimInfo>,
    callRecordsCount: Int,
    customBackgroundsCount: Int,
    favoritesCount: Int,
    isDefaultDialer: Boolean,
    onRequestDefaultDialer: () -> Unit,
    onSetThemeMode: (String) -> Unit,
    onSetLanguage: (String) -> Unit,
    onSetAnimationEnabled: (Boolean) -> Unit,
    onSetHapticsEnabled: (Boolean) -> Unit,
    onSetDialpadHighlight: (Boolean) -> Unit,
    onSetDefaultSim: (Int) -> Unit,
    onOpenGlobalGallery: () -> Unit,
    onOpenUnknownGallery: () -> Unit,
    onResetContactBackgrounds: () -> Unit,
    onPreviewCallState: (CallPreviewState) -> Unit,
    onReopenOnboarding: () -> Unit,
) {
    val ext = LocalOneUiColors.current
    val context = LocalContext.current

    var showThemeDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showSimDialog by remember { mutableStateOf(false) }
    var showDefaultDialerDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

    val notificationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { }

    val globalBgTheme = CallerBackgroundCatalog.findById(settings.globalBackgroundId)
    val unknownBgTheme = CallerBackgroundCatalog.findById(settings.unknownBackgroundId)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ext.canvasBackground),
    ) {
        OneUiLargeHeader(title = stringResource(R.string.settings_title))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Section: Appearance & Language
            item {
                SectionLabel(stringResource(R.string.settings_section_appearance))
                OneUiSectionCard {
                    Column {
                        OneUiSettingsRow(
                            icon = Icons.Rounded.DarkMode,
                            title = stringResource(R.string.settings_theme),
                            subtitle = when (settings.themeMode) {
                                "LIGHT" -> stringResource(R.string.settings_theme_light)
                                "DARK" -> stringResource(R.string.settings_theme_dark)
                                else -> stringResource(R.string.settings_theme_system)
                            },
                            showDivider = true,
                            onClick = { showThemeDialog = true },
                            testTag = "settings_theme_row",
                            trailing = {
                                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = ext.textSecondary)
                            },
                        )
                        OneUiSettingsRow(
                            icon = Icons.Rounded.Language,
                            title = stringResource(R.string.settings_language),
                            subtitle = if (settings.language == "en") {
                                stringResource(R.string.settings_language_en)
                            } else {
                                stringResource(R.string.settings_language_ar)
                            },
                            showDivider = true,
                            onClick = { showLanguageDialog = true },
                            testTag = "settings_language_row",
                            trailing = {
                                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = ext.textSecondary)
                            },
                        )
                        OneUiSettingsRow(
                            icon = Icons.Rounded.Wallpaper,
                            iconTint = Color(0xFF9333EA),
                            title = stringResource(R.string.settings_backgrounds),
                            subtitle = stringResource(globalBgTheme.titleRes),
                            showDivider = true,
                            onClick = onOpenGlobalGallery,
                            testTag = "settings_backgrounds_row",
                            trailing = {
                                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = ext.textSecondary)
                            },
                        )
                        OneUiSettingsRow(
                            icon = Icons.Rounded.AutoAwesome,
                            iconTint = Color(0xFF0284C7),
                            title = stringResource(R.string.settings_unknown_background),
                            subtitle = stringResource(unknownBgTheme.titleRes),
                            showDivider = true,
                            onClick = onOpenUnknownGallery,
                            trailing = {
                                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = ext.textSecondary)
                            },
                        )
                        OneUiSettingsRow(
                            icon = Icons.Rounded.Animation,
                            iconTint = CallGreen,
                            title = stringResource(R.string.settings_animation),
                            subtitle = stringResource(R.string.settings_animation_sub),
                            trailing = {
                                Switch(
                                    checked = settings.animationEnabled,
                                    onCheckedChange = onSetAnimationEnabled,
                                    modifier = Modifier.testTag("settings_animation_switch"),
                                )
                            },
                        )
                    }
                }
            }

            // Section: Call Screen Previews
            item {
                SectionLabel(stringResource(R.string.call_preview_badge))
                OneUiSectionCard {
                    Column {
                        OneUiSettingsRow(
                            icon = Icons.Rounded.PhoneInTalk,
                            iconTint = CallGreen,
                            title = stringResource(R.string.settings_preview_incoming),
                            showDivider = true,
                            onClick = { onPreviewCallState(CallPreviewState.INCOMING) },
                            testTag = "settings_preview_incoming",
                            trailing = {
                                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = ext.textSecondary)
                            },
                        )
                        OneUiSettingsRow(
                            icon = Icons.Rounded.PhoneInTalk,
                            iconTint = ext.accent,
                            title = stringResource(R.string.settings_preview_outgoing),
                            showDivider = true,
                            onClick = { onPreviewCallState(CallPreviewState.DIALING) },
                            trailing = {
                                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = ext.textSecondary)
                            },
                        )
                        OneUiSettingsRow(
                            icon = Icons.Rounded.PhoneInTalk,
                            iconTint = Color(0xFF9333EA),
                            title = stringResource(R.string.settings_preview_active),
                            onClick = { onPreviewCallState(CallPreviewState.CONNECTED) },
                            trailing = {
                                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = ext.textSecondary)
                            },
                        )
                    }
                }
            }

            // Section: Calling & SIM
            item {
                SectionLabel(stringResource(R.string.settings_section_calling))
                OneUiSectionCard {
                    Column {
                        OneUiSettingsRow(
                            icon = Icons.Rounded.SimCard,
                            title = stringResource(R.string.settings_sim_prefs),
                            subtitle = if (activeSims.isEmpty()) {
                                stringResource(R.string.settings_sim_none)
                            } else {
                                stringResource(R.string.settings_sim_detected, activeSims.size)
                            },
                            showDivider = true,
                            onClick = { showSimDialog = true },
                            trailing = {
                                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = ext.textSecondary)
                            },
                        )
                        OneUiSettingsRow(
                            icon = Icons.Rounded.Security,
                            iconTint = CallGreen,
                            title = stringResource(R.string.settings_default_dialer),
                            subtitle = if (isDefaultDialer) {
                                stringResource(R.string.default_dialer_active)
                            } else {
                                stringResource(R.string.default_dialer_set_button)
                            },
                            showDivider = true,
                            onClick = {
                                if (!isDefaultDialer) {
                                    onRequestDefaultDialer()
                                } else {
                                    showDefaultDialerDialog = true
                                }
                            },
                            trailing = {
                                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = ext.textSecondary)
                            },
                        )
                        OneUiSettingsRow(
                            icon = Icons.Rounded.Vibration,
                            title = stringResource(R.string.settings_haptics),
                            subtitle = stringResource(R.string.settings_haptics_sub),
                            showDivider = true,
                            trailing = {
                                Switch(
                                    checked = settings.hapticsEnabled,
                                    onCheckedChange = onSetHapticsEnabled,
                                )
                            },
                        )
                        OneUiSettingsRow(
                            icon = Icons.Rounded.Dialpad,
                            title = stringResource(R.string.settings_dialpad_sound),
                            subtitle = stringResource(R.string.settings_dialpad_tones),
                            trailing = {
                                Switch(
                                    checked = settings.dialpadHighlightEnabled,
                                    onCheckedChange = onSetDialpadHighlight,
                                )
                            },
                        )
                    }
                }
            }

            // Section: Privacy & Storage
            item {
                SectionLabel(stringResource(R.string.settings_section_data))
                OneUiSectionCard {
                    Column {
                        OneUiSettingsRow(
                            icon = Icons.Rounded.Notifications,
                            title = stringResource(R.string.settings_notifications),
                            subtitle = stringResource(R.string.settings_notifications_sub),
                            showDivider = true,
                            onClick = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                        data = Uri.fromParts("package", context.packageName, null)
                                    }
                                    context.startActivity(intent)
                                }
                            },
                        )
                        OneUiSettingsRow(
                            icon = Icons.Rounded.Security,
                            title = stringResource(R.string.settings_privacy),
                            showDivider = true,
                            onClick = { showPrivacyDialog = true },
                            trailing = {
                                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = ext.textSecondary)
                            },
                        )
                        OneUiSettingsRow(
                            icon = Icons.Rounded.Storage,
                            title = stringResource(R.string.settings_storage),
                            subtitle = stringResource(
                                R.string.settings_storage_summary,
                                callRecordsCount,
                                customBackgroundsCount,
                                favoritesCount,
                            ),
                            showDivider = true,
                        )
                        OneUiSettingsRow(
                            icon = Icons.Rounded.Restore,
                            iconTint = MaterialTheme.colorScheme.error,
                            title = stringResource(R.string.settings_reset_backgrounds),
                            onClick = { showResetConfirm = true },
                        )
                    }
                }
            }

            // Section: About
            item {
                SectionLabel(stringResource(R.string.settings_section_about))
                OneUiSectionCard {
                    Column {
                        OneUiSettingsRow(
                            icon = Icons.Rounded.AutoAwesome,
                            title = stringResource(R.string.settings_onboarding_reopen),
                            showDivider = true,
                            onClick = onReopenOnboarding,
                        )
                        OneUiSettingsRow(
                            icon = Icons.Rounded.Info,
                            title = stringResource(R.string.settings_about),
                            subtitle = stringResource(R.string.settings_about_version, BuildConfig.VERSION_NAME),
                            onClick = { showAboutDialog = true },
                            trailing = {
                                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = ext.textSecondary)
                            },
                        )
                    }
                }
            }
        }
    }

    if (showThemeDialog) {
        AlertDialog(
            onDismissRequest = { showThemeDialog = false },
            title = { Text(stringResource(R.string.settings_theme)) },
            text = {
                Column {
                    listOf(
                        "SYSTEM" to R.string.settings_theme_system,
                        "LIGHT" to R.string.settings_theme_light,
                        "DARK" to R.string.settings_theme_dark,
                    ).forEach { (value, labelRes) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(
                                selected = settings.themeMode == value,
                                onClick = {
                                    onSetThemeMode(value)
                                    showThemeDialog = false
                                },
                            )
                            Text(stringResource(labelRes))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showThemeDialog = false }) { Text(stringResource(R.string.action_close)) }
            },
        )
    }

    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            title = { Text(stringResource(R.string.settings_language)) },
            text = {
                Column {
                    listOf(
                        "ar" to R.string.settings_language_ar,
                        "en" to R.string.settings_language_en,
                    ).forEach { (code, labelRes) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(
                                selected = settings.language == code,
                                onClick = {
                                    onSetLanguage(code)
                                    showLanguageDialog = false
                                },
                            )
                            Text(stringResource(labelRes))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLanguageDialog = false }) { Text(stringResource(R.string.action_close)) }
            },
        )
    }

    if (showSimDialog) {
        AlertDialog(
            onDismissRequest = { showSimDialog = false },
            title = { Text(stringResource(R.string.settings_sim_prefs)) },
            text = {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = settings.defaultSimPreference == -1,
                            onClick = {
                                onSetDefaultSim(-1)
                                showSimDialog = false
                            },
                        )
                        Text(stringResource(R.string.dialpad_sim_ask))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = settings.defaultSimPreference == 0,
                            onClick = {
                                onSetDefaultSim(0)
                                showSimDialog = false
                            },
                        )
                        Text(
                            activeSims.firstOrNull { it.slotIndex == 0 }?.displayName
                                ?: stringResource(R.string.recents_sim_label, 1),
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = settings.defaultSimPreference == 1,
                            onClick = {
                                onSetDefaultSim(1)
                                showSimDialog = false
                            },
                        )
                        Text(
                            activeSims.firstOrNull { it.slotIndex == 1 }?.displayName
                                ?: stringResource(R.string.recents_sim_label, 2),
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSimDialog = false }) { Text(stringResource(R.string.action_close)) }
            },
        )
    }

    if (showDefaultDialerDialog) {
        AlertDialog(
            onDismissRequest = { showDefaultDialerDialog = false },
            title = { Text(stringResource(R.string.default_dialer_title)) },
            text = {
                Text(
                    if (isDefaultDialer) {
                        stringResource(R.string.default_dialer_active)
                    } else {
                        stringResource(R.string.onboarding_real_dialer_desc)
                    },
                )
            },
            confirmButton = {
                TextButton(onClick = { showDefaultDialerDialog = false }) {
                    Text(stringResource(R.string.action_done))
                }
            },
        )
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text(stringResource(R.string.settings_privacy)) },
            text = { Text(stringResource(R.string.settings_privacy_desc)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showPrivacyDialog = false
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.fromParts("package", context.packageName, null)
                        }
                        context.startActivity(intent)
                    },
                ) {
                    Text(stringResource(R.string.action_open_settings))
                }
            },
            dismissButton = {
                TextButton(onClick = { showPrivacyDialog = false }) {
                    Text(stringResource(R.string.action_close))
                }
            },
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text(stringResource(R.string.settings_reset_backgrounds)) },
            text = { Text(stringResource(R.string.settings_reset_confirm)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetConfirm = false
                        onResetContactBackgrounds()
                    },
                ) {
                    Text(stringResource(R.string.action_restore_default), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text(stringResource(R.string.settings_about)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(R.string.settings_about_version, BuildConfig.VERSION_NAME),
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Text(stringResource(R.string.settings_about_desc))
                }
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text(stringResource(R.string.action_close))
                }
            },
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = LocalOneUiColors.current.accent,
        modifier = Modifier.padding(start = 12.dp, bottom = 6.dp, top = 2.dp),
    )
}
