package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.db.ContactBackgroundEntity
import com.example.data.device.PhoneIntentHelper
import com.example.data.model.DeviceContact
import com.example.ui.components.ContactAvatar
import com.example.ui.components.OneUiEmptyState
import com.example.ui.components.OneUiLargeHeader
import com.example.ui.components.OneUiSectionCard
import com.example.ui.theme.CallGreen
import com.example.ui.theme.LocalOneUiColors
import com.example.ui.theme.StarGold
import kotlinx.coroutines.launch

@Composable
fun ContactsScreen(
    contacts: List<DeviceContact>,
    contactBackgrounds: List<ContactBackgroundEntity>,
    favoriteIds: Set<String>,
    isLoading: Boolean,
    hasPermission: Boolean,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onPermissionsUpdated: () -> Unit,
    onOpenContact: (DeviceContact) -> Unit,
    onAddContact: () -> Unit,
    onCallContact: (DeviceContact) -> Unit,
) {
    val ext = LocalOneUiColors.current
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { onPermissionsUpdated() }

    val bgIdsByContact = remember(contactBackgrounds) {
        contactBackgrounds.associateBy { it.contactId }
    }

    val filteredContacts by remember(contacts, searchQuery) {
        derivedStateOf {
            if (searchQuery.isBlank()) {
                contacts
            } else {
                val q = searchQuery.trim().lowercase()
                contacts.filter { c ->
                    c.displayName.lowercase().contains(q) ||
                        c.phoneNumbers.any { it.number.contains(q) } ||
                        c.emails.any { it.lowercase().contains(q) }
                }
            }
        }
    }

    val grouped by remember(filteredContacts) {
        derivedStateOf {
            filteredContacts.groupBy { contact ->
                contact.displayName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "#"
            }
        }
    }

    val sectionHeaders = remember(grouped) { grouped.keys.toList() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ext.canvasBackground),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            OneUiLargeHeader(
                title = stringResource(R.string.contacts_title),
                subtitle = if (hasPermission) stringResource(R.string.contacts_count, contacts.size) else null,
            )

            if (!hasPermission) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    val previewPainter = if (LocalInspectionMode.current) {
                        painterResource(R.drawable.img_empty_contacts_1798670415978)
                    } else {
                        null
                    }
                    AsyncImage(
                        model = R.drawable.img_empty_contacts_1798670415978,
                        contentDescription = stringResource(R.string.contacts_title),
                        placeholder = previewPainter,
                        error = previewPainter,
                        modifier = Modifier
                            .size(180.dp)
                            .clip(RoundedCornerShape(32.dp)),
                        contentScale = ContentScale.Crop,
                    )
                    Spacer(Modifier.height(20.dp))
                    Text(
                        text = stringResource(R.string.permission_contacts_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = ext.textPrimary,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.permission_contacts_required),
                        style = MaterialTheme.typography.bodyMedium,
                        color = ext.textSecondary,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(20.dp))
                    Button(
                        onClick = {
                            permissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.READ_CONTACTS,
                                    Manifest.permission.WRITE_CONTACTS,
                                ),
                            )
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.testTag("contacts_grant_permission_button"),
                    ) {
                        Text(stringResource(R.string.action_grant_permission))
                    }
                }
            } else {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text(stringResource(R.string.contacts_search_hint)) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.action_clear))
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(20.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = ext.cardSurface,
                        unfocusedContainerColor = ext.cardSurface,
                        unfocusedBorderColor = Color.Transparent,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .testTag("contacts_search_input"),
                )

                when {
                    isLoading -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                    filteredContacts.isEmpty() -> {
                        OneUiEmptyState(
                            icon = Icons.Rounded.Contacts,
                            title = if (searchQuery.isBlank()) {
                                stringResource(R.string.contacts_empty_title)
                            } else {
                                stringResource(R.string.contacts_no_results)
                            },
                            description = stringResource(R.string.contacts_empty_desc),
                            actionLabel = if (searchQuery.isBlank()) stringResource(R.string.action_add_contact) else null,
                            onAction = onAddContact,
                        )
                    }
                    else -> {
                        Box(modifier = Modifier.fillMaxSize()) {
                            LazyColumn(
                                state = listState,
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(
                                    start = 16.dp,
                                    end = if (sectionHeaders.size > 4) 36.dp else 16.dp,
                                    top = 8.dp,
                                    bottom = 96.dp,
                                ),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                grouped.forEach { (letter, list) ->
                                    item(key = "header_$letter") {
                                        Text(
                                            text = letter,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = ext.accent,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        )
                                    }
                                    items(list, key = { it.id }) { contact ->
                                        val hasCustomBg = bgIdsByContact.containsKey(contact.id)
                                        val isFav = favoriteIds.contains(contact.id)
                                        OneUiSectionCard {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable { onOpenContact(contact) }
                                                    .padding(horizontal = 14.dp, vertical = 12.dp)
                                                    .testTag("contact_row_${contact.id}"),
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                ContactAvatar(
                                                    name = contact.displayName,
                                                    photoUri = contact.photoUri,
                                                    size = 46.dp,
                                                )
                                                Spacer(Modifier.width(12.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Text(
                                                            text = contact.displayName,
                                                            style = MaterialTheme.typography.titleMedium,
                                                            color = ext.textPrimary,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                            modifier = Modifier.weight(1f, fill = false),
                                                        )
                                                        if (isFav) {
                                                            Spacer(Modifier.width(4.dp))
                                                            Icon(
                                                                imageVector = Icons.Rounded.Star,
                                                                contentDescription = null,
                                                                tint = StarGold,
                                                                modifier = Modifier.size(16.dp),
                                                            )
                                                        }
                                                        if (hasCustomBg) {
                                                            Spacer(Modifier.width(4.dp))
                                                            Icon(
                                                                imageVector = Icons.Rounded.Wallpaper,
                                                                contentDescription = null,
                                                                tint = ext.accent,
                                                                modifier = Modifier.size(15.dp),
                                                            )
                                                        }
                                                    }
                                                    if (contact.primaryPhone.isNotBlank()) {
                                                        Text(
                                                            text = PhoneIntentHelper.formatDisplayNumber(contact.primaryPhone),
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = ext.textSecondary,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                        )
                                                    }
                                                }
                                                if (contact.primaryPhone.isNotBlank()) {
                                                    IconButton(onClick = { onCallContact(contact) }) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(36.dp)
                                                                .clip(CircleShape)
                                                                .background(CallGreen.copy(alpha = 0.14f)),
                                                            contentAlignment = Alignment.Center,
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Rounded.Phone,
                                                                contentDescription = stringResource(R.string.action_call),
                                                                tint = CallGreen,
                                                                modifier = Modifier.size(18.dp),
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Alphabetical quick jump strip
                            if (sectionHeaders.size > 4) {
                                Surface(
                                    modifier = Modifier
                                        .align(Alignment.CenterEnd)
                                        .padding(end = 6.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    color = ext.cardSurface.copy(alpha = 0.85f),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        sectionHeaders.take(18).forEach { letter ->
                                            Text(
                                                text = letter,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = ext.accent,
                                                modifier = Modifier
                                                    .clickable {
                                                        var targetIndex = 0
                                                        for ((key, value) in grouped) {
                                                            if (key == letter) break
                                                            targetIndex += 1 + value.size
                                                        }
                                                        scope.launch {
                                                            listState.animateScrollToItem(targetIndex)
                                                        }
                                                    }
                                                    .padding(horizontal = 4.dp, vertical = 1.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (hasPermission) {
            FloatingActionButton(
                onClick = onAddContact,
                containerColor = ext.accent,
                contentColor = Color.White,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 20.dp, bottom = 20.dp)
                    .testTag("contacts_add_fab"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.action_add_contact))
            }
        }
    }
}
