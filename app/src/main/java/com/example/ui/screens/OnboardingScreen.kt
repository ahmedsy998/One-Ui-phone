package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PhoneInTalk
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SimCard
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.telecom.DefaultDialerHelper
import com.example.ui.components.OneUiSectionCard
import com.example.ui.components.OneUiSettingsRow
import com.example.ui.theme.CallGreen
import com.example.ui.theme.LocalOneUiColors

@Composable
fun SplashOverlay() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF071A3C), Color(0xFF092857), Color(0xFF101114)),
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(
                modifier = Modifier.size(96.dp),
                shape = RoundedCornerShape(30.dp),
                color = Color(0xFF2563EB),
                shadowElevation = 12.dp,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Phone,
                        contentDescription = stringResource(R.string.app_name),
                        tint = Color.White,
                        modifier = Modifier.size(48.dp),
                    )
                }
            }
            Spacer(Modifier.height(20.dp))
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.displayMedium,
                color = Color.White,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.app_name_en_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.7f),
            )
        }
    }
}

@Composable
fun OnboardingScreen(
    hasContactsPermission: Boolean,
    hasCallLogPermission: Boolean,
    hasPhoneStatePermission: Boolean,
    isDefaultDialer: Boolean,
    onPermissionsUpdated: () -> Unit,
    onComplete: () -> Unit,
) {
    val ext = LocalOneUiColors.current
    val context = LocalContext.current
    var step by remember { mutableIntStateOf(0) }

    val contactsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { onPermissionsUpdated() }

    val callLogLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { onPermissionsUpdated() }

    val phoneLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { onPermissionsUpdated() }

    val notificationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { onPermissionsUpdated() }

    val defaultDialerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { onPermissionsUpdated() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ext.canvasBackground)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ext.accentSoft,
                    modifier = Modifier.size(36.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Phone,
                            contentDescription = null,
                            tint = ext.accent,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleMedium,
                    color = ext.textPrimary,
                )
            }
            TextButton(
                onClick = onComplete,
                modifier = Modifier.testTag("onboarding_skip_button"),
            ) {
                Text(stringResource(R.string.action_skip))
            }
        }

        Spacer(Modifier.height(12.dp))

        val previewPainter = if (LocalInspectionMode.current) {
            painterResource(R.drawable.img_onboarding_hero_1798670414270)
        } else {
            null
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .clip(RoundedCornerShape(32.dp)),
        ) {
            AsyncImage(
                model = R.drawable.img_onboarding_hero_1798670414270,
                contentDescription = stringResource(R.string.app_name),
                placeholder = previewPainter,
                error = previewPainter,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color(0xCC06142B)),
                        ),
                    ),
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(22.dp),
            ) {
                val badgeIcon = when (step) {
                    0 -> Icons.Rounded.Phone
                    1 -> Icons.Rounded.AutoAwesome
                    else -> Icons.Rounded.Security
                }
                Icon(
                    imageVector = badgeIcon,
                    contentDescription = null,
                    tint = Color(0xFF93C5FD),
                    modifier = Modifier.size(28.dp),
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = when (step) {
                        0 -> stringResource(R.string.onboarding_title_1)
                        1 -> stringResource(R.string.onboarding_title_2)
                        else -> stringResource(R.string.onboarding_title_3)
                    },
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        AnimatedContent(targetState = step, label = "onboarding_desc") { current ->
            Text(
                text = when (current) {
                    0 -> stringResource(R.string.onboarding_desc_1)
                    1 -> stringResource(R.string.onboarding_desc_2)
                    else -> stringResource(R.string.onboarding_desc_3)
                },
                style = MaterialTheme.typography.bodyLarge,
                color = ext.textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp),
            )
        }

        Spacer(Modifier.height(14.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(3) { idx ->
                Box(
                    modifier = Modifier
                        .height(8.dp)
                        .width(if (idx == step) 26.dp else 8.dp)
                        .clip(CircleShape)
                        .background(if (idx == step) ext.accent else ext.divider),
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        // Real Default Phone App Role Card
        OneUiSectionCard {
            OneUiSettingsRow(
                icon = Icons.Rounded.PhoneInTalk,
                title = stringResource(R.string.onboarding_real_dialer_title),
                subtitle = stringResource(R.string.onboarding_real_dialer_desc),
                iconTint = CallGreen,
                trailing = {
                    if (isDefaultDialer) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = stringResource(R.string.default_dialer_active),
                            tint = CallGreen,
                        )
                    } else {
                        Button(
                            onClick = {
                                val intent = DefaultDialerHelper.createRequestDefaultDialerIntent(context)
                                if (intent != null) {
                                    runCatching { defaultDialerLauncher.launch(intent) }
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("set_default_dialer_button"),
                        ) {
                            Text(stringResource(R.string.default_dialer_set_button), maxLines = 1)
                        }
                    }
                },
            )
        }

        Spacer(Modifier.height(14.dp))

        // Permissions card
        OneUiSectionCard {
            Column {
                OneUiSettingsRow(
                    icon = Icons.Rounded.Contacts,
                    title = stringResource(R.string.permission_contacts_title),
                    subtitle = stringResource(R.string.permission_contacts_desc),
                    showDivider = true,
                    trailing = {
                        if (hasContactsPermission) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = CallGreen)
                        } else {
                            OutlinedButton(
                                onClick = {
                                    contactsLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.READ_CONTACTS,
                                            Manifest.permission.WRITE_CONTACTS,
                                        ),
                                    )
                                },
                            ) {
                                Text(stringResource(R.string.action_grant_permission), maxLines = 1)
                            }
                        }
                    },
                )
                OneUiSettingsRow(
                    icon = Icons.Rounded.Call,
                    title = stringResource(R.string.permission_calllog_title),
                    subtitle = stringResource(R.string.permission_calllog_desc),
                    showDivider = true,
                    trailing = {
                        if (hasCallLogPermission) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = CallGreen)
                        } else {
                            OutlinedButton(
                                onClick = {
                                    callLogLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.READ_CALL_LOG,
                                            Manifest.permission.WRITE_CALL_LOG,
                                            Manifest.permission.CALL_PHONE,
                                            Manifest.permission.ANSWER_PHONE_CALLS,
                                        ),
                                    )
                                },
                            ) {
                                Text(stringResource(R.string.action_grant_permission), maxLines = 1)
                            }
                        }
                    },
                )
                OneUiSettingsRow(
                    icon = Icons.Rounded.SimCard,
                    title = stringResource(R.string.permission_phone_state_title),
                    subtitle = stringResource(R.string.permission_phone_state_desc),
                    showDivider = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU,
                    trailing = {
                        if (hasPhoneStatePermission) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = CallGreen)
                        } else {
                            OutlinedButton(
                                onClick = {
                                    val perms = buildList {
                                        add(Manifest.permission.READ_PHONE_STATE)
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                            add(Manifest.permission.READ_PHONE_NUMBERS)
                                        }
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                            add(Manifest.permission.BLUETOOTH_CONNECT)
                                        }
                                    }.toTypedArray()
                                    phoneLauncher.launch(perms)
                                },
                            ) {
                                Text(stringResource(R.string.action_grant_permission), maxLines = 1)
                            }
                        }
                    },
                )
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    OneUiSettingsRow(
                        icon = Icons.Rounded.Notifications,
                        title = stringResource(R.string.permission_notifications_title),
                        subtitle = stringResource(R.string.permission_notifications_desc),
                        trailing = {
                            OutlinedButton(
                                onClick = {
                                    notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                },
                            ) {
                                Text(stringResource(R.string.action_grant_permission), maxLines = 1)
                            }
                        },
                    )
                }
            }
        }

        Spacer(Modifier.height(22.dp))

        Button(
            onClick = {
                if (step < 2) step += 1 else onComplete()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("onboarding_next_button"),
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ext.accent),
        ) {
            Text(
                text = if (step < 2) stringResource(R.string.action_continue) else stringResource(R.string.action_start),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Spacer(Modifier.height(16.dp))
    }
}
