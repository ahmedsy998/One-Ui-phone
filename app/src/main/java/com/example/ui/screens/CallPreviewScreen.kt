package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.SimCard
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.device.PhoneIntentHelper
import com.example.data.model.CallPreviewState
import com.example.ui.CallPreviewPayload
import com.example.ui.backgrounds.CallerBackgroundCanvas
import com.example.ui.components.ContactAvatar
import com.example.ui.theme.CallGreen
import com.example.ui.theme.CallRed
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun CallPreviewScreen(
    payload: CallPreviewPayload,
    onClose: () -> Unit,
    onPlaceRealCall: (String) -> Unit,
    onSendMessage: (String) -> Unit,
) {
    var callState by remember(payload) { mutableStateOf(payload.initialState) }
    var elapsedSeconds by remember(payload) { mutableIntStateOf(0) }
    var muted by remember { mutableStateOf(false) }
    var speaker by remember { mutableStateOf(false) }
    var bluetooth by remember { mutableStateOf(false) }
    var onHold by remember { mutableStateOf(false) }
    var showKeypad by remember { mutableStateOf(false) }

    // Advance Dialing -> Ringing -> Connected automatically for realistic preview
    LaunchedEffect(callState) {
        when (callState) {
            CallPreviewState.DIALING -> {
                delay(1800)
                callState = CallPreviewState.RINGING
            }
            CallPreviewState.RINGING -> {
                delay(2000)
                callState = CallPreviewState.CONNECTED
            }
            CallPreviewState.CONNECTED -> {
                while (true) {
                    delay(1000)
                    if (!onHold) elapsedSeconds += 1
                }
            }
            CallPreviewState.ENDED -> {
                delay(1200)
                onClose()
            }
            else -> Unit
        }
    }

    val pulse = if (callState == CallPreviewState.INCOMING && payload.animate) {
        val transition = rememberInfiniteTransition(label = "incoming_pulse")
        val value by transition.animateFloat(
            initialValue = 1f,
            targetValue = 1.09f,
            animationSpec = infiniteRepeatable(
                animation = tween(1100, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "pulse_scale",
        )
        value
    } else 1f

    Box(modifier = Modifier.fillMaxSize()) {
        CallerBackgroundCanvas(
            backgroundId = payload.backgroundId,
            animate = payload.animate,
        )
        // Contrast gradient overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0x66000000), Color(0x22000000), Color(0xAA000000)),
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Honest preview mode badge
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.Black.copy(alpha = 0.48f),
                modifier = Modifier.testTag("call_preview_mode_badge"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = Color(0xFF93C5FD),
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.call_preview_badge),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // SIM info pill
            if (!payload.simLabel.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White.copy(alpha = 0.16f),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            Icons.Rounded.SimCard,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(payload.simLabel, style = MaterialTheme.typography.labelSmall, color = Color.White)
                    }
                }
            }

            Spacer(Modifier.height(42.dp))

            // Call status
            AnimatedContent(targetState = callState, label = "call_status") { state ->
                Text(
                    text = when (state) {
                        CallPreviewState.INCOMING -> stringResource(R.string.call_state_incoming)
                        CallPreviewState.DIALING -> stringResource(R.string.call_state_dialing)
                        CallPreviewState.RINGING -> stringResource(R.string.call_state_ringing)
                        CallPreviewState.CONNECTED -> {
                            if (onHold) {
                                stringResource(R.string.call_on_hold)
                            } else {
                                String.format(Locale.US, "%02d:%02d", elapsedSeconds / 60, elapsedSeconds % 60)
                            }
                        }
                        CallPreviewState.ENDED -> stringResource(R.string.call_state_ended)
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White.copy(alpha = 0.9f),
                )
            }

            Spacer(Modifier.height(18.dp))

            // Caller avatar with gentle pulse on incoming
            Box(
                modifier = Modifier
                    .scale(pulse)
                    .size(118.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.16f))
                    .padding(6.dp),
                contentAlignment = Alignment.Center,
            ) {
                ContactAvatar(
                    name = payload.displayName,
                    photoUri = payload.photoUri,
                    size = 106.dp,
                )
            }

            Spacer(Modifier.height(18.dp))

            Text(
                text = payload.displayName,
                style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                textAlign = TextAlign.Center,
            )
            if (payload.phoneNumber.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = PhoneIntentHelper.formatDisplayNumber(payload.phoneNumber),
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
                    color = Color.White.copy(alpha = 0.85f),
                )
            }

            Spacer(Modifier.weight(1f))

            // Controls area depending on state
            when (callState) {
                CallPreviewState.INCOMING -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        if (payload.phoneNumber.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = Color.White.copy(alpha = 0.18f),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable { onSendMessage(payload.phoneNumber) },
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Rounded.Message,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        stringResource(R.string.call_quick_message),
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                }
                            }
                            Spacer(Modifier.height(26.dp))
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Surface(
                                    shape = CircleShape,
                                    color = CallRed,
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(CircleShape)
                                        .clickable { callState = CallPreviewState.ENDED }
                                        .testTag("call_decline_button"),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            Icons.Rounded.CallEnd,
                                            contentDescription = stringResource(R.string.call_decline),
                                            tint = Color.White,
                                            modifier = Modifier.size(32.dp),
                                        )
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(stringResource(R.string.call_decline), color = Color.White, style = MaterialTheme.typography.labelLarge)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Surface(
                                    shape = CircleShape,
                                    color = CallGreen,
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(CircleShape)
                                        .clickable { callState = CallPreviewState.CONNECTED }
                                        .testTag("call_answer_button"),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            Icons.Rounded.Call,
                                            contentDescription = stringResource(R.string.call_answer),
                                            tint = Color.White,
                                            modifier = Modifier.size(32.dp),
                                        )
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(stringResource(R.string.call_answer), color = Color.White, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
                CallPreviewState.DIALING, CallPreviewState.RINGING, CallPreviewState.CONNECTED -> {
                    Surface(
                        shape = RoundedCornerShape(30.dp),
                        color = Color.Black.copy(alpha = 0.42f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 20.dp, horizontal = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(18.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                            ) {
                                CallControlToggle(
                                    icon = Icons.Rounded.MicOff,
                                    label = stringResource(R.string.call_mute),
                                    active = muted,
                                    onClick = { muted = !muted },
                                )
                                CallControlToggle(
                                    icon = Icons.AutoMirrored.Rounded.VolumeUp,
                                    label = stringResource(R.string.call_speaker),
                                    active = speaker,
                                    onClick = { speaker = !speaker },
                                )
                                CallControlToggle(
                                    icon = Icons.Rounded.Bluetooth,
                                    label = stringResource(R.string.call_bluetooth),
                                    active = bluetooth,
                                    onClick = { bluetooth = !bluetooth },
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                            ) {
                                CallControlToggle(
                                    icon = Icons.Rounded.Dialpad,
                                    label = stringResource(R.string.call_keypad),
                                    active = showKeypad,
                                    onClick = { showKeypad = !showKeypad },
                                )
                                CallControlToggle(
                                    icon = Icons.Rounded.Pause,
                                    label = stringResource(R.string.call_hold),
                                    active = onHold,
                                    onClick = { onHold = !onHold },
                                )
                                CallControlToggle(
                                    icon = Icons.Rounded.Add,
                                    label = stringResource(R.string.call_add),
                                    active = false,
                                    onClick = { },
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
                            .clickable { callState = CallPreviewState.ENDED }
                            .testTag("call_end_button"),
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
                CallPreviewState.ENDED -> {
                    Spacer(Modifier.height(72.dp))
                }
            }

            if (payload.phoneNumber.isNotBlank() && callState != CallPreviewState.ENDED) {
                Spacer(Modifier.height(18.dp))
                Button(
                    onClick = { onPlaceRealCall(payload.phoneNumber) },
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.2f)),
                    modifier = Modifier.testTag("call_place_real_button"),
                ) {
                    Icon(Icons.Rounded.Phone, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.call_place_real_call), color = Color.White)
                }
            }

            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun CallControlToggle(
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
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.9f),
            maxLines = 1,
        )
    }
}
