package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CallPreviewState
import com.example.data.model.CallerBackgroundCatalog
import com.example.data.model.CallerBackgroundTheme
import com.example.data.model.DeviceContact
import com.example.ui.backgrounds.CallerBackgroundCanvas
import com.example.ui.components.ContactAvatar
import com.example.ui.components.OneUiLargeHeader
import com.example.ui.components.OneUiSectionCard
import com.example.ui.components.OneUiSettingsRow
import com.example.ui.theme.CallGreen
import com.example.ui.theme.CallRed
import com.example.ui.theme.LocalOneUiColors

enum class BackgroundGalleryMode {
    GLOBAL,
    UNKNOWN,
    CONTACT,
}

@Composable
fun BackgroundGalleryScreen(
    mode: BackgroundGalleryMode,
    targetContact: DeviceContact?,
    selectedBackgroundId: String,
    globalBackgroundId: String,
    animationEnabled: Boolean,
    customizedContactsCount: Int,
    onBack: () -> Unit,
    onToggleAnimation: (Boolean) -> Unit,
    onPreviewTheme: (CallerBackgroundTheme) -> Unit,
    onRestoreDefault: (() -> Unit)? = null,
) {
    val ext = LocalOneUiColors.current
    val title = when (mode) {
        BackgroundGalleryMode.GLOBAL -> stringResource(R.string.backgrounds_title)
        BackgroundGalleryMode.UNKNOWN -> stringResource(R.string.backgrounds_unknown_title)
        BackgroundGalleryMode.CONTACT -> stringResource(
            R.string.backgrounds_contact_title,
            targetContact?.displayName.orEmpty(),
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ext.canvasBackground),
    ) {
        OneUiLargeHeader(
            title = title,
            subtitle = if (mode == BackgroundGalleryMode.GLOBAL && customizedContactsCount > 0) {
                stringResource(R.string.backgrounds_assigned_count, customizedContactsCount)
            } else {
                stringResource(R.string.backgrounds_subtitle)
            },
            onBackClick = onBack,
            trailing = if (mode == BackgroundGalleryMode.CONTACT && onRestoreDefault != null) {
                {
                    IconButton(onClick = onRestoreDefault) {
                        Icon(
                            imageVector = Icons.Rounded.Restore,
                            contentDescription = stringResource(R.string.action_restore_default),
                        )
                    }
                }
            } else null,
        )

        // Animation toggle card
        Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
            OneUiSectionCard {
                OneUiSettingsRow(
                    icon = Icons.Rounded.Animation,
                    title = stringResource(R.string.backgrounds_animation_toggle),
                    subtitle = stringResource(R.string.settings_animation_sub),
                    trailing = {
                        Switch(
                            checked = animationEnabled,
                            onCheckedChange = onToggleAnimation,
                            modifier = Modifier.testTag("gallery_animation_switch"),
                        )
                    },
                )
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(CallerBackgroundCatalog.all, key = { it.id }) { theme ->
                val isSelected = theme.id == selectedBackgroundId
                val isDefault = theme.id == globalBackgroundId
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.68f)
                        .clip(RoundedCornerShape(24.dp))
                        .then(
                            if (isSelected) {
                                Modifier.border(3.dp, ext.accent, RoundedCornerShape(24.dp))
                            } else {
                                Modifier.border(1.dp, ext.divider, RoundedCornerShape(24.dp))
                            },
                        )
                        .clickable { onPreviewTheme(theme) }
                        .testTag("bg_card_${theme.id}"),
                ) {
                    // Use static thumbnail rendering inside grid for smooth 120Hz scrolling on Adreno 710
                    CallerBackgroundCanvas(
                        backgroundId = theme.id,
                        animate = false,
                        isThumbnail = true,
                    )
                    // Subtle scrim for readable title
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, Color.Transparent, Color(0xCC060912)),
                                ),
                            ),
                    )
                    // Top badges
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (isDefault) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color.Black.copy(alpha = 0.55f),
                            ) {
                                Text(
                                    text = stringResource(R.string.backgrounds_current_default),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                        } else {
                            Spacer(Modifier.width(1.dp))
                        }
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = stringResource(R.string.backgrounds_active),
                                tint = Color(0xFF93C5FD),
                                modifier = Modifier
                                    .size(24.dp)
                                    .background(Color.Black.copy(alpha = 0.5f), CircleShape),
                            )
                        }
                    }

                    // Theme title & short description
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp),
                    ) {
                        Text(
                            text = stringResource(theme.titleRes),
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = stringResource(theme.descriptionRes),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.78f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BackgroundPreviewScreen(
    theme: CallerBackgroundTheme,
    mode: BackgroundGalleryMode,
    targetContact: DeviceContact?,
    initialAnimationEnabled: Boolean,
    onBack: () -> Unit,
    onApply: (animated: Boolean) -> Unit,
) {
    var previewAnimated by remember { mutableStateOf(initialAnimationEnabled) }
    var previewCallMode by remember { mutableStateOf(CallPreviewState.INCOMING) }

    Box(modifier = Modifier.fillMaxSize()) {
        CallerBackgroundCanvas(
            backgroundId = theme.id,
            animate = previewAnimated,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0x55000000), Color.Transparent, Color(0x99000000)),
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.action_back),
                        tint = Color.White,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(theme.titleRes),
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                    )
                    Text(
                        text = stringResource(theme.descriptionRes),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Mode chips (Incoming / Outgoing / Active)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val modes = listOf(
                    CallPreviewState.INCOMING to R.string.backgrounds_preview_mode_incoming,
                    CallPreviewState.DIALING to R.string.backgrounds_preview_mode_outgoing,
                    CallPreviewState.CONNECTED to R.string.backgrounds_preview_mode_active,
                )
                modes.forEach { (state, labelRes) ->
                    FilterChip(
                        selected = previewCallMode == state,
                        onClick = { previewCallMode = state },
                        label = { Text(stringResource(labelRes)) },
                    )
                }
            }

            Spacer(Modifier.height(34.dp))

            // Mock caller identity preview
            ContactAvatar(
                name = targetContact?.displayName ?: stringResource(R.string.app_name),
                photoUri = targetContact?.photoUri,
                size = 96.dp,
            )
            Spacer(Modifier.height(14.dp))
            Text(
                text = targetContact?.displayName ?: stringResource(R.string.recents_unknown_caller),
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White,
            )
            Text(
                text = when (previewCallMode) {
                    CallPreviewState.INCOMING -> stringResource(R.string.call_state_incoming)
                    CallPreviewState.DIALING -> stringResource(R.string.call_state_dialing)
                    else -> "00:42"
                },
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.85f),
            )

            Spacer(Modifier.weight(1f))

            // Mini call button preview
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 18.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                if (previewCallMode == CallPreviewState.INCOMING) {
                    Surface(shape = CircleShape, color = CallRed, modifier = Modifier.size(60.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.CallEnd, contentDescription = null, tint = Color.White)
                        }
                    }
                    Surface(shape = CircleShape, color = CallGreen, modifier = Modifier.size(60.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Call, contentDescription = null, tint = Color.White)
                        }
                    }
                } else {
                    Surface(shape = CircleShape, color = CallRed, modifier = Modifier.size(60.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.CallEnd, contentDescription = null, tint = Color.White)
                        }
                    }
                }
            }

            // Bottom apply panel
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = Color.Black.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (previewAnimated) {
                                stringResource(R.string.backgrounds_animated_label)
                            } else {
                                stringResource(R.string.backgrounds_static_label)
                            },
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Switch(
                            checked = previewAnimated,
                            onCheckedChange = { previewAnimated = it },
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedButton(
                            onClick = onBack,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                        ) {
                            Text(stringResource(R.string.action_cancel), color = Color.White)
                        }
                        Button(
                            onClick = { onApply(previewAnimated) },
                            modifier = Modifier
                                .weight(2f)
                                .testTag("bg_preview_apply_button"),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4169E1)),
                        ) {
                            Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = when (mode) {
                                    BackgroundGalleryMode.GLOBAL -> stringResource(R.string.backgrounds_apply_global)
                                    BackgroundGalleryMode.UNKNOWN -> stringResource(R.string.backgrounds_apply_unknown)
                                    BackgroundGalleryMode.CONTACT -> stringResource(R.string.backgrounds_apply_contact)
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}
