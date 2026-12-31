package com.example.ui.screens

import android.text.format.DateFormat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CallMade
import androidx.compose.material.icons.automirrored.rounded.CallMissed
import androidx.compose.material.icons.automirrored.rounded.CallReceived
import androidx.compose.material.icons.automirrored.rounded.Message
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.db.LocalCallRecordEntity
import com.example.data.device.PhoneIntentHelper
import com.example.data.model.CallFilter
import com.example.data.model.CallSortOrder
import com.example.data.model.DeviceContact
import com.example.ui.components.ContactAvatar
import com.example.ui.components.OneUiEmptyState
import com.example.ui.components.OneUiLargeHeader
import com.example.ui.components.OneUiSectionCard
import com.example.ui.theme.CallGreen
import com.example.ui.theme.CallIncomingEmerald
import com.example.ui.theme.CallMissedRed
import com.example.ui.theme.CallOutgoingBlue
import com.example.ui.theme.CallRejectedAmber
import com.example.ui.theme.LocalOneUiColors
import java.util.Calendar
import java.util.Date

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun RecentsScreen(
    records: List<LocalCallRecordEntity>,
    contacts: List<DeviceContact>,
    filter: CallFilter,
    sortOrder: CallSortOrder,
    searchQuery: String,
    onFilterChange: (CallFilter) -> Unit,
    onSortChange: (CallSortOrder) -> Unit,
    onSearchChange: (String) -> Unit,
    onCall: (String) -> Unit,
    onMessage: (String) -> Unit,
    onOpenContact: (DeviceContact) -> Unit,
    onAddContactWithNumber: (String) -> Unit,
    onDeleteRecord: (Long) -> Unit,
    onDeleteRecords: (List<Long>) -> Unit,
    onClearAll: () -> Unit,
    onPreviewIncoming: () -> Unit,
) {
    val ext = LocalOneUiColors.current
    val context = LocalContext.current
    var showSearch by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }
    var showClearDialog by remember { mutableStateOf(false) }
    val selectedIds = remember { mutableStateListOf<Long>() }
    val isSelectionMode = selectedIds.isNotEmpty()
    var expandedId by remember { mutableStateOf<Long?>(null) }

    val filteredRecords by remember(records, filter, sortOrder, searchQuery, contacts) {
        derivedStateOf {
            records
                .filter { rec ->
                    when (filter) {
                        CallFilter.ALL -> true
                        CallFilter.OUTGOING -> rec.callType == "OUTGOING"
                        CallFilter.INCOMING -> rec.callType == "INCOMING"
                        CallFilter.MISSED -> rec.callType == "MISSED"
                        CallFilter.REJECTED -> rec.callType == "REJECTED"
                    }
                }
                .filter { rec ->
                    if (searchQuery.isBlank()) {
                        true
                    } else {
                        val q = searchQuery.trim().lowercase()
                        (rec.displayName?.lowercase()?.contains(q) == true) ||
                            rec.phoneNumber.lowercase().contains(q)
                    }
                }
                .let { list ->
                    when (sortOrder) {
                        CallSortOrder.NEWEST -> list.sortedByDescending { it.timestamp }
                        CallSortOrder.OLDEST -> list.sortedBy { it.timestamp }
                        CallSortOrder.NAME -> list.sortedBy { (it.displayName ?: it.phoneNumber).lowercase() }
                    }
                }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ext.canvasBackground),
    ) {
        if (isSelectionMode) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = { selectedIds.clear() }) {
                    Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.action_cancel))
                }
                Text(
                    text = stringResource(R.string.recents_selected_count, selectedIds.size),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = {
                        if (selectedIds.size == filteredRecords.size) {
                            selectedIds.clear()
                        } else {
                            selectedIds.clear()
                            selectedIds.addAll(filteredRecords.map { it.id })
                        }
                    },
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = stringResource(R.string.action_select_all))
                }
                IconButton(
                    onClick = {
                        onDeleteRecords(selectedIds.toList())
                        selectedIds.clear()
                    },
                    modifier = Modifier.testTag("recents_bulk_delete_button"),
                ) {
                    Icon(
                        Icons.Rounded.Delete,
                        contentDescription = stringResource(R.string.action_delete),
                        tint = MaterialTheme.colorScheme.error,
                    )
                }
            }
        } else {
            OneUiLargeHeader(
                title = stringResource(R.string.recents_title),
                subtitle = stringResource(R.string.recents_subtitle_local),
                trailing = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onPreviewIncoming,
                            modifier = Modifier.testTag("recents_preview_incoming_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = stringResource(R.string.recents_preview_incoming),
                                tint = ext.accent,
                            )
                        }
                        IconButton(
                            onClick = {
                                showSearch = !showSearch
                                if (!showSearch) onSearchChange("")
                            },
                            modifier = Modifier.testTag("recents_search_toggle"),
                        ) {
                            Icon(
                                imageVector = if (showSearch) Icons.Rounded.Close else Icons.Rounded.Search,
                                contentDescription = stringResource(R.string.action_search),
                            )
                        }
                        Box {
                            IconButton(
                                onClick = { showSortMenu = true },
                                modifier = Modifier.testTag("recents_sort_button"),
                            ) {
                                Icon(Icons.Rounded.Sort, contentDescription = stringResource(R.string.recents_sort_newest))
                            }
                            DropdownMenu(
                                expanded = showSortMenu,
                                onDismissRequest = { showSortMenu = false },
                            ) {
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.recents_sort_newest)) },
                                    onClick = {
                                        onSortChange(CallSortOrder.NEWEST)
                                        showSortMenu = false
                                    },
                                )
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.recents_sort_oldest)) },
                                    onClick = {
                                        onSortChange(CallSortOrder.OLDEST)
                                        showSortMenu = false
                                    },
                                )
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.recents_sort_name)) },
                                    onClick = {
                                        onSortChange(CallSortOrder.NAME)
                                        showSortMenu = false
                                    },
                                )
                                if (records.isNotEmpty()) {
                                    HorizontalDivider()
                                    DropdownMenuItem(
                                        leadingIcon = {
                                            Icon(
                                                Icons.Rounded.DeleteSweep,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.error,
                                            )
                                        },
                                        text = {
                                            Text(
                                                stringResource(R.string.action_clear_all),
                                                color = MaterialTheme.colorScheme.error,
                                            )
                                        },
                                        onClick = {
                                            showSortMenu = false
                                            showClearDialog = true
                                        },
                                    )
                                }
                            }
                        }
                    }
                },
            )
        }

        AnimatedVisibility(visible = showSearch) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text(stringResource(R.string.recents_search_hint)) },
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
                    .testTag("recents_search_input"),
            )
        }

        // Filter chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val filters = listOf(
                CallFilter.ALL to R.string.recents_filter_all,
                CallFilter.OUTGOING to R.string.recents_filter_outgoing,
                CallFilter.INCOMING to R.string.recents_filter_incoming,
                CallFilter.MISSED to R.string.recents_filter_missed,
                CallFilter.REJECTED to R.string.recents_filter_rejected,
            )
            filters.forEach { (item, labelRes) ->
                FilterChip(
                    selected = filter == item,
                    onClick = { onFilterChange(item) },
                    label = { Text(stringResource(labelRes), maxLines = 1) },
                    modifier = Modifier.testTag("recents_filter_${item.name.lowercase()}"),
                )
            }
        }

        if (filteredRecords.isEmpty()) {
            OneUiEmptyState(
                icon = Icons.Rounded.History,
                title = stringResource(R.string.recents_empty_title),
                description = stringResource(R.string.recents_empty_desc),
                actionLabel = stringResource(R.string.recents_preview_incoming),
                onAction = onPreviewIncoming,
                modifier = Modifier.weight(1f),
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(filteredRecords, key = { it.id }) { rec ->
                    val matchedContact = remember(rec.contactId, rec.phoneNumber, contacts) {
                        contacts.firstOrNull { c ->
                            (rec.contactId != null && c.id == rec.contactId) ||
                                c.phoneNumbers.any { PhoneIntentHelper.phonesMatch(it.number, rec.phoneNumber) }
                        }
                    }
                    val displayTitle = matchedContact?.displayName
                        ?: rec.displayName
                        ?: PhoneIntentHelper.formatDisplayNumber(rec.phoneNumber)
                    val isSelected = selectedIds.contains(rec.id)
                    val isExpanded = expandedId == rec.id

                    OneUiSectionCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .combinedClickable(
                                    onClick = {
                                        if (isSelectionMode) {
                                            if (isSelected) selectedIds.remove(rec.id) else selectedIds.add(rec.id)
                                        } else {
                                            expandedId = if (isExpanded) null else rec.id
                                        }
                                    },
                                    onLongClick = {
                                        if (!isSelected) selectedIds.add(rec.id)
                                    },
                                )
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (isSelectionMode) {
                                    Checkbox(
                                        checked = isSelected,
                                        onCheckedChange = { checked ->
                                            if (checked) selectedIds.add(rec.id) else selectedIds.remove(rec.id)
                                        },
                                    )
                                    Spacer(Modifier.width(4.dp))
                                }
                                ContactAvatar(
                                    name = displayTitle,
                                    photoUri = matchedContact?.photoUri ?: rec.photoUri,
                                    size = 46.dp,
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = displayTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (rec.callType == "MISSED") CallMissedRed else ext.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        val (icon, tint) = when (rec.callType) {
                                            "INCOMING" -> Icons.AutoMirrored.Rounded.CallReceived to CallIncomingEmerald
                                            "MISSED" -> Icons.AutoMirrored.Rounded.CallMissed to CallMissedRed
                                            "REJECTED" -> Icons.Rounded.Block to CallRejectedAmber
                                            else -> Icons.AutoMirrored.Rounded.CallMade to CallOutgoingBlue
                                        }
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = null,
                                            tint = tint,
                                            modifier = Modifier.size(14.dp),
                                        )
                                        Text(
                                            text = formatCallTimestamp(context, rec.timestamp),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ext.textSecondary,
                                        )
                                        if (rec.simSlot != null) {
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = ext.accentSoft,
                                            ) {
                                                Text(
                                                    text = stringResource(R.string.recents_sim_label, rec.simSlot + 1),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = ext.accent,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                                IconButton(
                                    onClick = { onCall(rec.phoneNumber) },
                                    modifier = Modifier.testTag("recent_call_button_${rec.id}"),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(CallGreen.copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Phone,
                                            contentDescription = stringResource(R.string.action_call),
                                            tint = CallGreen,
                                            modifier = Modifier.size(19.dp),
                                        )
                                    }
                                }
                            }

                            AnimatedVisibility(visible = isExpanded && !isSelectionMode) {
                                Column {
                                    Spacer(Modifier.height(10.dp))
                                    HorizontalDivider(color = ext.divider)
                                    Spacer(Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceEvenly,
                                    ) {
                                        IconButton(onClick = { onCall(rec.phoneNumber) }) {
                                            Icon(Icons.Rounded.Phone, contentDescription = stringResource(R.string.action_call), tint = CallGreen)
                                        }
                                        IconButton(onClick = { onMessage(rec.phoneNumber) }) {
                                            Icon(Icons.AutoMirrored.Rounded.Message, contentDescription = stringResource(R.string.action_message), tint = ext.accent)
                                        }
                                        if (matchedContact != null) {
                                            IconButton(onClick = { onOpenContact(matchedContact) }) {
                                                Icon(Icons.Rounded.Info, contentDescription = stringResource(R.string.action_details), tint = ext.textPrimary)
                                            }
                                        } else {
                                            IconButton(onClick = { onAddContactWithNumber(rec.phoneNumber) }) {
                                                Icon(Icons.Rounded.PersonAdd, contentDescription = stringResource(R.string.action_add_contact), tint = ext.textPrimary)
                                            }
                                        }
                                        IconButton(onClick = { onDeleteRecord(rec.id) }) {
                                            Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.action_delete), tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(92.dp)) }
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text(stringResource(R.string.recents_clear_confirm_title)) },
            text = { Text(stringResource(R.string.recents_clear_confirm_desc)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearDialog = false
                        onClearAll()
                    },
                ) {
                    Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }
}

private fun formatCallTimestamp(context: android.content.Context, timestamp: Long): String {
    val cal = Calendar.getInstance().apply { timeInMillis = timestamp }
    val now = Calendar.getInstance()
    val timeStr = DateFormat.getTimeFormat(context).format(Date(timestamp))
    return when {
        cal.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
            cal.get(Calendar.DAY_OF_YEAR) == now.get(Calendar.DAY_OF_YEAR) ->
            "${context.getString(R.string.recents_today)} · $timeStr"
        cal.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
            cal.get(Calendar.DAY_OF_YEAR) == now.get(Calendar.DAY_OF_YEAR) - 1 ->
            "${context.getString(R.string.recents_yesterday)} · $timeStr"
        else -> "${DateFormat.getMediumDateFormat(context).format(Date(timestamp))} · $timeStr"
    }
}
