package com.example.telecom

import android.app.KeyguardManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.telecom.Call
import android.telecom.CallAudioState
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Message
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.SimCard
import androidx.compose.material.icons.rounded.SwapCalls
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.OneUiPhoneApp
import com.example.R
import com.example.data.device.PhoneIntentHelper
import com.example.ui.backgrounds.CallerBackgroundCanvas
import com.example.ui.components.ContactAvatar
import com.example.ui.theme.CallGreen
import com.example.ui.theme.CallRed
import com.example.ui.theme.OneUiPhoneTheme
import kotlinx.coroutines.delay
import java.util.Locale

/**
 * Full-screen lock-screen capable native Android call UI driven by real [OneUiInCallService] state.
 */
class CallActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        configureLockScreenFlags()

        val app = application as OneUiPhoneApp

        setContent {
            val settings by app.container.repository.settingsFlow.collectAsStateWithLifecycle(
                initialValue = com.example.data.db.GlobalSettingsEntity(),
            )
            val baseContext = LocalContext.current
            val localizedContext = remember(baseContext, settings.language) {
                val locale = Locale.forLanguageTag(settings.language)
                val config = Configuration(baseContext.resources.configuration)
                config.setLocale(locale)
                config.setLayoutDirection(locale)
                baseContext.createConfigurationContext(config)
            }

            val callState by OneUiCallManager.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(callState) {
                if (callState == null) {
                    finish()
                } else if (callState?.callState == Call.STATE_DISCONNECTED) {
                    delay(1200)
                    finish()
                }
            }

            CompositionLocalProvider(LocalContext provides localizedContext) {
                OneUiPhoneTheme(
                    themeMode = "DARK",
                    languageCode = settings.language,
                ) {
                    val state = callState
                    if (state != null) {
                        RealCallScreen(
                            state = state,
                            onAnswer = { OneUiCallManager.answer() },
                            onReject = { OneUiCallManager.reject() },
                            onDisconnect = { OneUiCallManager.disconnect() },
                            onToggleMute = { OneUiCallManager.toggleMute() },
                            onToggleSpeaker = {
                                val target = if (state.audioRoute == CallAudioState.ROUTE_SPEAKER) {
                                    CallAudioState.ROUTE_EARPIECE
                                } else {
                                    CallAudioState.ROUTE_SPEAKER
                                }
                                OneUiCallManager.setAudioRoute(target)
                            },
                            onToggleBluetooth = {
                                val hasBt = (state.supportedRouteMask and CallAudioState.ROUTE_BLUETOOTH) != 0
                                if (hasBt) {
                                    val target = if (state.audioRoute == CallAudioState.ROUTE_BLUETOOTH) {
                                        CallAudioState.ROUTE_EARPIECE
                                    } else {
                                        CallAudioState.ROUTE_BLUETOOTH
                                    }
                                    OneUiCallManager.setAudioRoute(target)
                                }
                            },
                            onToggleHold = { OneUiCallManager.toggleHold() },
                            onSwapCalls = { OneUiCallManager.swapCalls() },
                            onDtmfPress = { digit ->
                                OneUiCallManager.playDtmf(digit)
                            },
                            onDtmfRelease = { OneUiCallManager.stopDtmf() },
                            onQuickMessage = {
                                PhoneIntentHelper.launchSystemSms(this, state.phoneNumber)
                            },
                        )
                    }
                }
            }
        }
    }

    private fun configureLockScreenFlags() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
            val km = getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
            km?.requestDismissKeyguard(this, null)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD,
            )
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }
}

@Composable
private fun RealCallScreen(
    state: LiveCallUiState,
    onAnswer: () -> Unit,
    onReject: () -> Unit,
    onDisconnect: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleSpeaker: () -> Unit,
    onToggleBluetooth: () -> Unit,
    onToggleHold: () -> Unit,
    onSwapCalls: () -> Unit,
    onDtmfPress: (Char) -> Unit,
    onDtmfRelease: () -> Unit,
    onQuickMessage: () -> Unit,
) {
    var showKeypad by remember { mutableStateOf(false) }
    var dtmfBuffer by remember { mutableStateOf("") }
    var elapsedSeconds by remember { mutableLongStateOf(0L) }

    val isIncoming = state.callState == Call.STATE_RINGING
    val isActive = state.callState == Call.STATE_ACTIVE
    val isHolding = state.callState == Call.STATE_HOLDING

    LaunchedEffect(state.callState, state.connectTimeMillis) {
        if (isActive && state.connectTimeMillis > 0L) {
            while (true) {
                elapsedSeconds = ((System.currentTimeMillis() - state.connectTimeMillis) / 1000L).coerceAtLeast(0L)
                delay(1000L)
            }
        } else if (isActive) {
            while (true) {
                delay(1000L)
                elapsedSeconds += 1L
            }
        }
    }

    val pulse = if (isIncoming && state.animateBackground) {
        val transition = rememberInfiniteTransition(label = "real_call_pulse")
        val value by transition.animateFloat(
            initialValue = 1f,
            targetValue = 1.09f,
            animationSpec = infiniteRepeatable(
                animation = tween(1000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "scale",
        )
        value
    } else 1f

    Box(modifier = Modifier.fillMaxSize()) {
        CallerBackgroundCanvas(
            backgroundId = state.backgroundId,
            animate = state.animateBackground,
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0x66000000), Color(0x22000000), Color(0xB8000000)),
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (!state.simLabel.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White.copy(alpha = 0.18f),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.SimCard, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(state.simLabel, style = MaterialTheme.typography.labelMedium, color = Color.White)
                    }
                }
            }

            Spacer(Modifier.height(34.dp))

            val statusText = when (state.callState) {
                Call.STATE_RINGING -> stringResource(R.string.call_state_incoming)
                Call.STATE_DIALING, Call.STATE_CONNECTING -> stringResource(R.string.call_state_dialing)
                Call.STATE_HOLDING -> stringResource(R.string.call_on_hold)
                Call.STATE_ACTIVE -> String.format(Locale.US, "%02d:%02d", elapsedSeconds / 60, elapsedSeconds % 60)
                Call.STATE_DISCONNECTED, Call.STATE_DISCONNECTING -> state.disconnectReason ?: stringResource(R.string.call_state_ended)
                else -> stringResource(R.string.call_state_dialing)
            }
            Text(
                text = statusText,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White.copy(alpha = 0.9f),
            )

            Spacer(Modifier.height(18.dp))

            Box(
                modifier = Modifier
                    .scale(pulse)
                    .size(116.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.16f))
                    .padding(6.dp),
                contentAlignment = Alignment.Center,
            ) {
                ContactAvatar(
                    name = state.displayName.ifBlank { state.phoneNumber },
                    photoUri = state.photoUri,
                    size = 104.dp,
                )
            }

            Spacer(Modifier.height(18.dp))

            Text(
                text = state.displayName.ifBlank { stringResource(R.string.recents_unknown_caller) },
                style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                textAlign = TextAlign.Center,
            )
            if (state.phoneNumber.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = PhoneIntentHelper.formatDisplayNumber(state.phoneNumber),
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
                    color = Color.White.copy(alpha = 0.85f),
                )
            }

            Spacer(Modifier.weight(1f))

            if (isIncoming) {
                if (state.phoneNumber.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White.copy(alpha = 0.18f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .clickable(onClick = onQuickMessage),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Message, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.call_quick_message), color = Color.White)
                        }
                    }
                    Spacer(Modifier.height(26.dp))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    RoundCallButton(
                        icon = Icons.Rounded.CallEnd,
                        label = stringResource(R.string.call_decline),
                        color = CallRed,
                        onClick = onReject,
                    )
                    RoundCallButton(
                        icon = Icons.Rounded.Call,
                        label = stringResource(R.string.call_answer),
                        color = CallGreen,
                        onClick = onAnswer,
                    )
                }
            } else if (state.callState != Call.STATE_DISCONNECTED) {
                AnimatedVisibility(visible = showKeypad) {
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = Color.Black.copy(alpha = 0.58f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = dtmfBuffer,
                                color = Color.White,
                                style = MaterialTheme.typography.titleLarge,
                                maxLines = 1,
                            )
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                listOf(
                                    listOf('1', '2', '3'),
                                    listOf('4', '5', '6'),
                                    listOf('7', '8', '9'),
                                    listOf('*', '0', '#'),
                                ).forEach { row ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                                        row.forEach { ch ->
                                            Surface(
                                                shape = CircleShape,
                                                color = Color.White.copy(alpha = 0.14f),
                                                modifier = Modifier
                                                    .size(52.dp)
                                                    .clip(CircleShape)
                                                    .clickable {
                                                        dtmfBuffer += ch
                                                        onDtmfPress(ch)
                                                        onDtmfRelease()
                                                    },
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(ch.toString(), color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Medium)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(30.dp),
                    color = Color.Black.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 18.dp, horizontal = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                        ) {
                            ActiveControlButton(
                                icon = Icons.Rounded.MicOff,
                                label = stringResource(R.string.call_mute),
                                active = state.isMuted,
                                onClick = onToggleMute,
                            )
                            ActiveControlButton(
                                icon = Icons.AutoMirrored.Rounded.VolumeUp,
                                label = stringResource(R.string.call_speaker),
                                active = state.audioRoute == CallAudioState.ROUTE_SPEAKER,
                                onClick = onToggleSpeaker,
                            )
                            ActiveControlButton(
                                icon = Icons.Rounded.Bluetooth,
                                label = stringResource(R.string.call_bluetooth),
                                active = state.audioRoute == CallAudioState.ROUTE_BLUETOOTH,
                                onClick = onToggleBluetooth,
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                        ) {
                            ActiveControlButton(
                                icon = Icons.Rounded.Dialpad,
                                label = stringResource(R.string.call_keypad),
                                active = showKeypad,
                                onClick = { showKeypad = !showKeypad },
                            )
                            ActiveControlButton(
                                icon = Icons.Rounded.Pause,
                                label = stringResource(R.string.call_hold),
                                active = isHolding,
                                onClick = onToggleHold,
                            )
                            ActiveControlButton(
                                icon = Icons.Rounded.SwapCalls,
                                label = stringResource(R.string.call_swap),
                                active = state.hasSecondCall,
                                onClick = onSwapCalls,
                            )
                        }
                    }
                }

                Spacer(Modifier.height(22.dp))

                Surface(
                    shape = CircleShape,
                    color = CallRed,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onDisconnect),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Rounded.CallEnd,
                            contentDescription = stringResource(R.string.call_end),
                            tint = Color.White,
                            modifier = Modifier.size(32.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun RoundCallButton(
    icon: ImageVector,
    label: String,
    color: Color,
    onClick: () -> Unit,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            shape = CircleShape,
            color = color,
            modifier = Modifier
                .size(74.dp)
                .clip(CircleShape)
                .clickable(onClick = onClick),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(34.dp))
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(label, color = Color.White, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun ActiveControlButton(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(80.dp),
    ) {
        Surface(
            shape = CircleShape,
            color = if (active) Color.White else Color.White.copy(alpha = 0.14f),
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .clickable(onClick = onClick),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (active) Color(0xFF101114) else Color.White,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(label, color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.labelSmall, maxLines = 1)
    }
}
