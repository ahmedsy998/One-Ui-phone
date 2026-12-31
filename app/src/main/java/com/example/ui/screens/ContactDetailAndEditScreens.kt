package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Message
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.db.ContactBackgroundEntity
import com.example.data.device.PhoneIntentHelper
import com.example.data.model.CallerBackgroundCatalog
import com.example.data.model.DeviceContact
import com.example.ui.backgrounds.CallerBackgroundCanvas
import com.example.ui.components.ContactAvatar
import com.example.ui.components.OneUiLargeHeader
import com.example.ui.components.OneUiSectionCard
import com.example.ui.components.OneUiSettingsRow
import com.example.ui.theme.CallGreen
import com.example.ui.theme.LocalOneUiColors
import com.example.ui.theme.StarGold

@Composable
fun ContactDetailScreen(
    contact: DeviceContact,
    assignedBackground: ContactBackgroundEntity?,
    globalBackgroundId: String,
    animationEnabled: Boolean,
    isFavorite: Boolean,
    onBack: () -> Unit,
    onCall: (String) -> Unit,
    onMessage: (String) -> Unit,
    onToggleFavorite: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onChangeBackground: () -> Unit,
    onRemoveBackground: () -> Unit,
    onPreviewCall: () -> Unit,
) {
    val ext = LocalOneUiColors.current
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val activeBgId = assignedBackground?.backgroundId ?: globalBackgroundId
    val bgTheme = CallerBackgroundCatalog.findById(activeBgId)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ext.canvasBackground)
            .verticalScroll(rememberScrollState()),
    ) {
        OneUiLargeHeader(
            title = stringResource(R.string.contact_details_title),
            onBackClick = onBack,
            trailing = {
                Row {
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.testTag("contact_favorite_toggle"),
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                            contentDescription = stringResource(
                                if (isFavorite) R.string.action_favorite_remove else R.string.action_favorite_add,
                            ),
                            tint = if (isFavorite) StarGold else ext.textPrimary,
                        )
                    }
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.testTag("contact_edit_button"),
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = stringResource(R.string.action_edit))
                    }
                    IconButton(
                        onClick = { showDeleteConfirm = true },
                        modifier = Modifier.testTag("contact_delete_button"),
                    ) {
                        Icon(
                            Icons.Rounded.Delete,
                            contentDescription = stringResource(R.string.action_delete),
                            tint = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            },
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(10.dp))
            ContactAvatar(
                name = contact.displayName,
                photoUri = contact.photoUri,
                size = 104.dp,
            )
            Spacer(Modifier.height(14.dp))
            Text(
                text = contact.displayName,
                style = MaterialTheme.typography.headlineLarge,
                color = ext.textPrimary,
            )
            if (contact.primaryPhone.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = PhoneIntentHelper.formatDisplayNumber(contact.primaryPhone),
                    style = MaterialTheme.typography.bodyLarge,
                    color = ext.textSecondary,
                )
            }

            Spacer(Modifier.height(20.dp))

            // Quick actions row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                ContactQuickActionButton(
                    icon = Icons.Rounded.Phone,
                    label = stringResource(R.string.action_call),
                    color = CallGreen,
                    enabled = contact.primaryPhone.isNotBlank(),
                    onClick = { onCall(contact.primaryPhone) },
                )
                ContactQuickActionButton(
                    icon = Icons.AutoMirrored.Rounded.Message,
                    label = stringResource(R.string.action_message),
                    color = ext.accent,
                    enabled = contact.primaryPhone.isNotBlank(),
                    onClick = { onMessage(contact.primaryPhone) },
                )
                ContactQuickActionButton(
                    icon = Icons.Rounded.AutoAwesome,
                    label = stringResource(R.string.action_preview),
                    color = Color(0xFF9333EA),
                    enabled = true,
                    onClick = onPreviewCall,
                )
                ContactQuickActionButton(
                    icon = Icons.Rounded.Wallpaper,
                    label = stringResource(R.string.contact_background_change),
                    color = Color(0xFF0284C7),
                    enabled = true,
                    onClick = onChangeBackground,
                )
            }

            Spacer(Modifier.height(22.dp))

            // Assigned Caller ID Background Card with live thumbnail
            OneUiSectionCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.contact_background_section),
                        style = MaterialTheme.typography.titleMedium,
                        color = ext.textPrimary,
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .width(72.dp)
                                .height(104.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable(onClick = onPreviewCall),
                        ) {
                            CallerBackgroundCanvas(
                                backgroundId = activeBgId,
                                animate = animationEnabled && (assignedBackground?.backgroundType != "STATIC"),
                                isThumbnail = false,
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(bgTheme.titleRes),
                                style = MaterialTheme.typography.titleMedium,
                                color = ext.textPrimary,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (assignedBackground != null) {
                                    stringResource(R.string.contact_background_assigned, stringResource(bgTheme.titleRes))
                                } else {
                                    stringResource(R.string.contact_background_default_used, stringResource(bgTheme.titleRes))
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.textSecondary,
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = onChangeBackground,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.testTag("contact_change_bg_button"),
                                ) {
                                    Text(stringResource(R.string.contact_background_change), maxLines = 1)
                                }
                            }
                            if (assignedBackground != null) {
                                TextButton(onClick = onRemoveBackground) {
                                    Text(stringResource(R.string.action_remove_background))
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Phone numbers card
            if (contact.phoneNumbers.isNotEmpty()) {
                OneUiSectionCard {
                    Column {
                        contact.phoneNumbers.forEachIndexed { idx, entry ->
                            val typeLabel = when (entry.labelType) {
                                "HOME" -> stringResource(R.string.contact_phone_home)
                                "WORK" -> stringResource(R.string.contact_phone_work)
                                "MOBILE" -> stringResource(R.string.contact_phone_mobile)
                                else -> stringResource(R.string.contact_phone_other)
                            }
                            OneUiSettingsRow(
                                icon = Icons.Rounded.Phone,
                                iconTint = CallGreen,
                                title = PhoneIntentHelper.formatDisplayNumber(entry.number),
                                subtitle = typeLabel,
                                showDivider = idx < contact.phoneNumbers.lastIndex,
                                onClick = { onCall(entry.number) },
                                trailing = {
                                    IconButton(onClick = { onMessage(entry.number) }) {
                                        Icon(
                                            Icons.AutoMirrored.Rounded.Message,
                                            contentDescription = stringResource(R.string.action_message),
                                            tint = ext.accent,
                                        )
                                    }
                                },
                            )
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
            }

            // Emails card
            if (contact.emails.isNotEmpty()) {
                OneUiSectionCard {
                    Column {
                        contact.emails.forEachIndexed { idx, email ->
                            OneUiSettingsRow(
                                icon = Icons.Rounded.Email,
                                iconTint = ext.accent,
                                title = email,
                                subtitle = stringResource(R.string.contact_emails),
                                showDivider = idx < contact.emails.lastIndex,
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(40.dp))
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(stringResource(R.string.contact_delete_confirm_title)) },
            text = { Text(stringResource(R.string.contact_delete_confirm_desc, contact.displayName)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete()
                    },
                ) {
                    Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }
}

@Composable
private fun ContactQuickActionButton(
    icon: ImageVector,
    label: String,
    color: Color,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(78.dp),
    ) {
        Surface(
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .clickable(enabled = enabled, onClick = onClick),
            shape = CircleShape,
            color = if (enabled) color.copy(alpha = 0.14f) else color.copy(alpha = 0.05f),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (enabled) color else color.copy(alpha = 0.35f),
                    modifier = Modifier.size(24.dp),
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = LocalOneUiColors.current.textSecondary,
            maxLines = 1,
        )
    }
}

@Composable
fun AddEditContactScreen(
    existingContact: DeviceContact?,
    initialPhone: String = "",
    onBack: () -> Unit,
    onSave: (name: String, primaryPhone: String, extraPhone: String?, email: String?) -> Unit,
) {
    val ext = LocalOneUiColors.current
    var name by remember(existingContact) { mutableStateOf(existingContact?.displayName.orEmpty()) }
    var phone by remember(existingContact, initialPhone) {
        mutableStateOf(existingContact?.primaryPhone ?: initialPhone)
    }
    var extraPhone by remember(existingContact) {
        mutableStateOf(existingContact?.phoneNumbers?.getOrNull(1)?.number.orEmpty())
    }
    var email by remember(existingContact) {
        mutableStateOf(existingContact?.emails?.firstOrNull().orEmpty())
    }
    var showNameError by remember { mutableStateOf(false) }
    var showPhoneError by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ext.canvasBackground)
            .verticalScroll(rememberScrollState()),
    ) {
        OneUiLargeHeader(
            title = if (existingContact == null) {
                stringResource(R.string.contact_add_title)
            } else {
                stringResource(R.string.contact_edit_title)
            },
            onBackClick = onBack,
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            OneUiSectionCard {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = {
                            name = it
                            showNameError = false
                        },
                        label = { Text(stringResource(R.string.contact_field_name)) },
                        leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                        isError = showNameError,
                        supportingText = if (showNameError) {
                            { Text(stringResource(R.string.contact_validation_name)) }
                        } else null,
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("contact_name_input"),
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = {
                            phone = it
                            showPhoneError = false
                        },
                        label = { Text(stringResource(R.string.contact_field_phone)) },
                        leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        isError = showPhoneError,
                        supportingText = if (showPhoneError) {
                            { Text(stringResource(R.string.contact_validation_phone)) }
                        } else null,
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("contact_phone_input"),
                    )
                    OutlinedTextField(
                        value = extraPhone,
                        onValueChange = { extraPhone = it },
                        label = { Text(stringResource(R.string.contact_field_phone_extra)) },
                        leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text(stringResource(R.string.contact_field_email)) },
                        leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape = RoundedCornerShape(18.dp),
                ) {
                    Text(stringResource(R.string.action_cancel))
                }
                Button(
                    onClick = {
                        val validName = name.trim().isNotEmpty()
                        val validPhone = PhoneIntentHelper.isValidDialableNumber(phone)
                        showNameError = !validName
                        showPhoneError = !validPhone
                        if (validName && validPhone) {
                            onSave(
                                name.trim(),
                                phone.trim(),
                                extraPhone.trim().takeIf { it.isNotEmpty() },
                                email.trim().takeIf { it.isNotEmpty() },
                            )
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("contact_save_button"),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ext.accent),
                ) {
                    Text(stringResource(R.string.action_save))
                }
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}
