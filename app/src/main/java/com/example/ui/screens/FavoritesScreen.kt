package com.example.ui.screens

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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Message
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.db.FavoriteContactEntity
import com.example.data.device.PhoneIntentHelper
import com.example.data.model.DeviceContact
import com.example.ui.components.ContactAvatar
import com.example.ui.components.OneUiEmptyState
import com.example.ui.components.OneUiLargeHeader
import com.example.ui.components.OneUiSectionCard
import com.example.ui.theme.CallGreen
import com.example.ui.theme.LocalOneUiColors
import com.example.ui.theme.StarGold

@Composable
fun FavoritesScreen(
    favorites: List<FavoriteContactEntity>,
    allContacts: List<DeviceContact>,
    onCall: (String) -> Unit,
    onMessage: (String) -> Unit,
    onOpenContact: (DeviceContact) -> Unit,
    onToggleFavorite: (DeviceContact) -> Unit,
    onRemoveFavorite: (String) -> Unit,
    onMoveFavorite: (index: Int, delta: Int) -> Unit,
) {
    val ext = LocalOneUiColors.current
    var showPicker by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ext.canvasBackground),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            OneUiLargeHeader(
                title = stringResource(R.string.favorites_title),
                subtitle = stringResource(R.string.favorites_subtitle),
            )

            if (favorites.isEmpty()) {
                OneUiEmptyState(
                    icon = Icons.Rounded.Star,
                    title = stringResource(R.string.favorites_empty_title),
                    description = stringResource(R.string.favorites_empty_desc),
                    actionLabel = if (allContacts.isNotEmpty()) stringResource(R.string.action_favorite_add) else null,
                    onAction = { showPicker = true },
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    itemsIndexed(favorites, key = { _, fav -> fav.contactId }) { index, fav ->
                        val matched = allContacts.firstOrNull { it.id == fav.contactId }
                        OneUiSectionCard {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (matched != null) onOpenContact(matched) else onCall(fav.phoneNumber)
                                    }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                ContactAvatar(
                                    name = matched?.displayName ?: fav.displayName,
                                    photoUri = matched?.photoUri ?: fav.photoUri,
                                    size = 50.dp,
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = matched?.displayName ?: fav.displayName,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = ext.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Icon(
                                            imageVector = Icons.Rounded.Star,
                                            contentDescription = null,
                                            tint = StarGold,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                    Text(
                                        text = PhoneIntentHelper.formatDisplayNumber(
                                            matched?.primaryPhone ?: fav.phoneNumber,
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ext.textSecondary,
                                    )
                                }
                                Column {
                                    if (index > 0) {
                                        IconButton(onClick = { onMoveFavorite(index, -1) }) {
                                            Icon(
                                                Icons.Rounded.ArrowUpward,
                                                contentDescription = stringResource(R.string.favorites_move_up),
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    }
                                    if (index < favorites.lastIndex) {
                                        IconButton(onClick = { onMoveFavorite(index, 1) }) {
                                            Icon(
                                                Icons.Rounded.ArrowDownward,
                                                contentDescription = stringResource(R.string.favorites_move_down),
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    }
                                }
                                IconButton(onClick = { onMessage(fav.phoneNumber) }) {
                                    Icon(
                                        Icons.AutoMirrored.Rounded.Message,
                                        contentDescription = stringResource(R.string.action_message),
                                        tint = ext.accent,
                                    )
                                }
                                IconButton(onClick = { onCall(fav.phoneNumber) }) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(CallGreen.copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            Icons.Rounded.Phone,
                                            contentDescription = stringResource(R.string.action_call),
                                            tint = CallGreen,
                                            modifier = Modifier.size(19.dp),
                                        )
                                    }
                                }
                                IconButton(onClick = { onRemoveFavorite(fav.contactId) }) {
                                    Icon(
                                        Icons.Rounded.Close,
                                        contentDescription = stringResource(R.string.action_favorite_remove),
                                        tint = ext.textSecondary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (allContacts.isNotEmpty()) {
            FloatingActionButton(
                onClick = { showPicker = true },
                containerColor = StarGold,
                contentColor = Color.White,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 20.dp, bottom = 20.dp)
                    .testTag("favorites_add_fab"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.action_favorite_add))
            }
        }
    }

    if (showPicker) {
        val favIds = favorites.map { it.contactId }.toSet()
        val available = allContacts.filter { it.id !in favIds }
        AlertDialog(
            onDismissRequest = { showPicker = false },
            title = { Text(stringResource(R.string.favorites_add_prompt)) },
            text = {
                if (available.isEmpty()) {
                    Text(stringResource(R.string.contacts_empty_title))
                } else {
                    LazyColumn(modifier = Modifier.height(300.dp)) {
                        itemsIndexed(available) { _, c ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onToggleFavorite(c)
                                        showPicker = false
                                    }
                                    .padding(vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                ContactAvatar(c.displayName, c.photoUri, size = 40.dp)
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(c.displayName, style = MaterialTheme.typography.titleSmall)
                                    Text(c.primaryPhone, style = MaterialTheme.typography.bodySmall, color = ext.textSecondary)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPicker = false }) {
                    Text(stringResource(R.string.action_close))
                }
            },
        )
    }
}
