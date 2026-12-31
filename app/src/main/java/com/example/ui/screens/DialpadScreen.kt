package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.Message
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.SimCard
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.device.PhoneIntentHelper
import com.example.data.model.DeviceContact
import com.example.data.model.SimInfo
import com.example.ui.components.ContactAvatar
import com.example.ui.theme.CallGreen
import com.example.ui.theme.CallGreenDark
import com.example.ui.theme.LocalOneUiColors

private data class DialKey(val digit: String, val letters: String)

private val DialRows = listOf(
    listOf(DialKey("1", ""), DialKey("2", "ABC"), DialKey("3", "DEF")),
    listOf(DialKey("4", "GHI"), DialKey("5", "JKL"), DialKey("6", "MNO")),
    listOf(DialKey("7", "PQRS"), DialKey("8", "TUV"), DialKey("9", "WXYZ")),
    listOf(DialKey("*", ""), DialKey("0", "+"), DialKey("#", "")),
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DialpadScreen(
    number: String,
    contacts: List<DeviceContact>,
    activeSims: List<SimInfo>,
    selectedSimSlot: Int?,
    hapticsEnabled: Boolean,
    onDigitPress: (String) -> Unit,
    onBackspace: () -> Unit,
    onClearAll: () -> Unit,
    onSetNumber: (String) -> Unit,
    onSelectSimSlot: (Int?) -> Unit,
    onCall: (String) -> Unit,
    onMessage: (String) -> Unit,
    onAddContact: (String) -> Unit,
    onPreviewCall: (String, DeviceContact?) -> Unit,
    onNotify: (Int) -> Unit,
) {
    val ext = LocalOneUiColors.current
    val context = LocalContext.current
    var showSimMenu by remember { mutableStateOf(false) }

    val suggestions by remember(number, contacts) {
        derivedStateOf {
            if (number.isBlank()) {
                emptyList()
            } else {
                val norm = number.filter { it.isDigit() || it == '+' }
                contacts.filter { c ->
                    c.phoneNumbers.any { PhoneIntentHelper.normalizePhoneNumber(it.number).contains(norm) } ||
                        c.displayName.lowercase().contains(number.lowercase())
                }.take(3)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ext.subtleSurface)
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Top utility strip: Dual-SIM selector + Copy/Paste
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ext.accentSoft,
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { showSimMenu = true }
                        .testTag("dialpad_sim_selector"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SimCard,
                            contentDescription = stringResource(R.string.dialpad_sim_select),
                            tint = ext.accent,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        val label = when {
                            selectedSimSlot != null -> {
                                activeSims.firstOrNull { it.slotIndex == selectedSimSlot }?.displayName
                                    ?: stringResource(R.string.recents_sim_label, selectedSimSlot + 1)
                            }
                            activeSims.isNotEmpty() -> stringResource(R.string.dialpad_sim_default)
                            else -> stringResource(R.string.dialpad_sim_ask)
                        }
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            color = ext.accent,
                        )
                    }
                }
                DropdownMenu(
                    expanded = showSimMenu,
                    onDismissRequest = { showSimMenu = false },
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.dialpad_sim_ask)) },
                        onClick = {
                            onSelectSimSlot(null)
                            showSimMenu = false
                        },
                    )
                    if (activeSims.isEmpty()) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.recents_sim_label, 1)) },
                            onClick = {
                                onSelectSimSlot(0)
                                showSimMenu = false
                            },
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.recents_sim_label, 2)) },
                            onClick = {
                                onSelectSimSlot(1)
                                showSimMenu = false
                            },
                        )
                    } else {
                        activeSims.forEach { sim ->
                            DropdownMenuItem(
                                text = { Text("${sim.displayName} (${sim.carrierName.ifBlank { "SIM ${sim.slotIndex + 1}" }})") },
                                onClick = {
                                    onSelectSimSlot(sim.slotIndex)
                                    showSimMenu = false
                                },
                            )
                        }
                    }
                }
            }

            Row {
                IconButton(
                    onClick = {
                        if (number.isNotEmpty()) {
                            PhoneIntentHelper.copyToClipboard(context, number)
                            onNotify(R.string.action_copied)
                        }
                    },
                    modifier = Modifier.testTag("dialpad_copy_button"),
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = stringResource(R.string.action_copy), tint = ext.textSecondary)
                }
                IconButton(
                    onClick = {
                        val pasted = PhoneIntentHelper.readFromClipboard(context)
                        if (pasted != null) {
                            onSetNumber(pasted)
                        } else {
                            onNotify(R.string.dialpad_paste_empty)
                        }
                    },
                    modifier = Modifier.testTag("dialpad_paste_button"),
                ) {
                    Icon(Icons.Rounded.ContentPaste, contentDescription = stringResource(R.string.action_paste), tint = ext.textSecondary)
                }
            }
        }

        // Smart contact suggestions
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AnimatedVisibility(visible = suggestions.isNotEmpty()) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height((suggestions.size * 58).coerceAtMost(172).dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        items(suggestions, key = { it.id }) { contact ->
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = ext.canvasBackground,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onSetNumber(contact.primaryPhone)
                                    },
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    ContactAvatar(contact.displayName, contact.photoUri, size = 36.dp)
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = contact.displayName,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = ext.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = PhoneIntentHelper.formatDisplayNumber(contact.primaryPhone),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ext.textSecondary,
                                        )
                                    }
                                    IconButton(onClick = { onPreviewCall(contact.primaryPhone, contact) }) {
                                        Icon(Icons.Rounded.AutoAwesome, contentDescription = stringResource(R.string.action_preview), tint = ext.accent, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Number display (always LTR for phone digits)
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = if (number.isEmpty()) "" else PhoneIntentHelper.formatDisplayNumber(number),
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = when {
                                number.length > 14 -> 26.sp
                                number.length > 10 -> 32.sp
                                else -> 38.sp
                            },
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = ext.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .testTag("dialpad_number_display"),
                    )
                }

                // Quick actions beneath entered number
                AnimatedVisibility(visible = number.isNotEmpty()) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TextButton(onClick = { onAddContact(number) }) {
                            Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(stringResource(R.string.action_add_contact), style = MaterialTheme.typography.labelMedium)
                        }
                        TextButton(onClick = { onMessage(number) }) {
                            Icon(Icons.AutoMirrored.Rounded.Message, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(stringResource(R.string.action_message), style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // Always lay out numeric keypad left-to-right (1 2 3) as standard on Android devices
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                DialRows.forEach { row ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        row.forEach { key ->
                            DialPadCircleButton(
                                digit = key.digit,
                                letters = key.letters,
                                onClick = {
                                    PhoneIntentHelper.performLightHaptic(context, hapticsEnabled)
                                    onDigitPress(key.digit)
                                },
                                onLongClick = if (key.digit == "0") {
                                    {
                                        PhoneIntentHelper.performLightHaptic(context, hapticsEnabled)
                                        onDigitPress("+")
                                    }
                                } else null,
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Bottom action row: Preview | Call | Backspace
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 18.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = {
                    val target = number.ifBlank { "" }
                    onPreviewCall(target, suggestions.firstOrNull())
                },
                modifier = Modifier
                    .size(56.dp)
                    .testTag("dialpad_preview_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = stringResource(R.string.action_preview),
                    tint = ext.accent,
                    modifier = Modifier.size(26.dp),
                )
            }

            Surface(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .clickable {
                        PhoneIntentHelper.performLightHaptic(context, hapticsEnabled)
                        if (PhoneIntentHelper.isValidDialableNumber(number)) {
                            onCall(number)
                        } else {
                            onNotify(R.string.dialpad_invalid_number)
                        }
                    }
                    .testTag("dialpad_call_button"),
                shape = CircleShape,
                color = Color.Transparent,
                shadowElevation = 4.dp,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.linearGradient(listOf(CallGreenDark, CallGreen))),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Phone,
                        contentDescription = stringResource(R.string.dialpad_call_button_desc),
                        tint = Color.White,
                        modifier = Modifier.size(32.dp),
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .combinedClickable(
                        onClick = {
                            if (number.isNotEmpty()) {
                                PhoneIntentHelper.performLightHaptic(context, hapticsEnabled)
                                onBackspace()
                            }
                        },
                        onLongClick = {
                            if (number.isNotEmpty()) {
                                PhoneIntentHelper.performLightHaptic(context, hapticsEnabled)
                                onClearAll()
                            }
                        },
                    )
                    .testTag("dialpad_backspace_button"),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Backspace,
                    contentDescription = stringResource(R.string.dialpad_backspace_desc),
                    tint = if (number.isNotEmpty()) ext.textPrimary else ext.textSecondary.copy(alpha = 0.35f),
                    modifier = Modifier.size(24.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DialPadCircleButton(
    digit: String,
    letters: String,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)?,
) {
    val ext = LocalOneUiColors.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.92f else 1f, label = "dial_scale")

    Box(
        modifier = Modifier
            .size(76.dp)
            .scale(scale)
            .clip(CircleShape)
            .background(if (pressed) ext.accentSoft else ext.canvasBackground)
            .combinedClickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .testTag("dial_key_$digit"),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = digit,
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Medium,
                    lineHeight = 32.sp,
                ),
                color = ext.textPrimary,
            )
            if (letters.isNotEmpty()) {
                Text(
                    text = letters,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        letterSpacing = 1.sp,
                    ),
                    color = ext.textSecondary,
                )
            }
        }
    }
}
