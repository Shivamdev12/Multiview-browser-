package com.example.ui

import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.StopCircle
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SystemUpdateAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.ControlConsole
import com.example.ui.components.UpdateDialog
import com.example.ui.components.VideoTabCard
import kotlinx.coroutines.flow.SharedFlow

@Composable
fun StreamGridScreen(
    uiState: StreamGridUiState,
    commands: SharedFlow<PlayerCommand>,
    onUrlChange: (String) -> Unit,
    onPasteUrl: (String) -> Unit,
    onClearUrl: () -> Unit,
    onSelectSample: (SampleYouTubeVideo) -> Unit,
    onTabCountTextChange: (String) -> Unit,
    onSelectTabCount: (Int) -> Unit,
    onDecrementTabs: () -> Unit,
    onIncrementTabs: () -> Unit,
    onToggleLoop: () -> Unit,
    onToggleKeepAwake: () -> Unit,
    onToggleConsoleExpanded: () -> Unit,
    onLaunchTabs: () -> Unit,
    onPlayAll: () -> Unit,
    onPauseAll: () -> Unit,
    onMuteAll: () -> Unit,
    onReloadAll: () -> Unit,
    onStopAll: () -> Unit,
    onToggleTabMute: (Long) -> Unit,
    onReloadTab: (Long) -> Unit,
    onCloseTab: (Long) -> Unit,
    onTabStatusChange: (Long, PlaybackStatus) -> Unit,
    onOpenUpdateDialog: () -> Unit,
    onDismissUpdateDialog: () -> Unit,
    onCheckForUpdates: (String) -> Unit,
    onDownloadUpdate: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val glowPrimary = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
    val glowSecondary = MaterialTheme.colorScheme.secondary.copy(alpha = 0.06f)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    // Ambient cinema lighting backdrop
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(glowPrimary, Color.Transparent),
                            center = Offset(size.width * 0.18f, 0f),
                            radius = size.width * 0.95f,
                        ),
                        center = Offset(size.width * 0.18f, 0f),
                        radius = size.width * 0.95f,
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(glowSecondary, Color.Transparent),
                            center = Offset(size.width * 0.9f, size.height * 0.35f),
                            radius = size.width * 0.8f,
                        ),
                        center = Offset(size.width * 0.9f, size.height * 0.35f),
                        radius = size.width * 0.8f,
                    )
                }
                .padding(innerPadding)
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                StudioHeader(
                    uiState = uiState,
                    onToggleConsole = onToggleConsoleExpanded,
                    onOpenUpdateDialog = onOpenUpdateDialog,
                )

                AnimatedVisibility(
                    visible = uiState.isConsoleExpanded || !uiState.hasActiveTabs,
                    enter = fadeIn(animationSpec = spring()) + expandVertically(animationSpec = spring()),
                    exit = fadeOut(animationSpec = spring()) + shrinkVertically(animationSpec = spring()),
                ) {
                    ControlConsole(
                        uiState = uiState,
                        onUrlChange = onUrlChange,
                        onPasteClick = {
                            val pasted = readClipboardText(context)
                            if (pasted.isNullOrBlank()) {
                                Toast.makeText(
                                    context,
                                    context.getString(R.string.clipboard_empty_toast),
                                    Toast.LENGTH_SHORT,
                                ).show()
                            } else {
                                onPasteUrl(pasted)
                            }
                        },
                        onClearUrl = onClearUrl,
                        onSelectSample = onSelectSample,
                        onTabCountTextChange = onTabCountTextChange,
                        onSelectTabCount = onSelectTabCount,
                        onDecrementTabs = onDecrementTabs,
                        onIncrementTabs = onIncrementTabs,
                        onToggleLoop = onToggleLoop,
                        onToggleKeepAwake = onToggleKeepAwake,
                        onLaunchClick = onLaunchTabs,
                    )
                }

                if (uiState.hasActiveTabs) {
                    ActiveSessionToolbar(
                        onPlayAll = onPlayAll,
                        onPauseAll = onPauseAll,
                        onMuteAll = onMuteAll,
                        onReloadAll = onReloadAll,
                        onStopAll = onStopAll,
                        muteAllEnabled = !uiState.allMuted,
                    )

                    // 2-column grid kept alive in a Column so all up to 12 tabs stay playing
                    val rows = uiState.tabs.chunked(2)
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        rows.forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                pair.forEach { tab ->
                                    androidx.compose.runtime.key(tab.id) {
                                        VideoTabCard(
                                            tab = tab,
                                            isLoopEnabled = uiState.isLoopEnabled,
                                            commands = commands,
                                            onToggleMute = { onToggleTabMute(tab.id) },
                                            onReload = { onReloadTab(tab.id) },
                                            onClose = { onCloseTab(tab.id) },
                                            onStatusChange = { status ->
                                                onTabStatusChange(tab.id, status)
                                            },
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                }
                                if (pair.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                } else {
                    CinemaEmptyState()
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }

    if (uiState.isUpdateDialogVisible) {
        UpdateDialog(
            updateState = uiState.updateState,
            repoSlug = uiState.updateRepoSlug,
            onCheckForUpdates = onCheckForUpdates,
            onDownloadUpdate = onDownloadUpdate,
            onDismiss = onDismissUpdateDialog,
        )
    }
}

@Composable
private fun StudioHeader(
    uiState: StreamGridUiState,
    onToggleConsole: () -> Unit,
    onOpenUpdateDialog: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Minimal geometric 2x2 cinema brand badge
            Surface(
                modifier = Modifier.size(38.dp),
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
            ) {
                Column(
                    modifier = Modifier.padding(7.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    repeat(2) {
                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            repeat(2) { idx ->
                                Box(
                                    modifier = Modifier
                                        .size(9.dp)
                                        .clip(RoundedCornerShape(2.5.dp))
                                        .background(
                                            if (idx == 0) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                                            },
                                        ),
                                )
                            }
                        }
                    }
                }
            }

            Column {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = stringResource(R.string.brand_subtitle),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (uiState.hasActiveTabs) {
                // Live playing counter pill
                val isPlayingAny = uiState.playingCount > 0
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isPlayingAny) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.tertiaryContainer
                    },
                    border = BorderStroke(
                        1.dp,
                        if (isPlayingAny) {
                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)
                        } else {
                            MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f)
                        },
                    ),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isPlayingAny) {
                                        MaterialTheme.colorScheme.secondary
                                    } else {
                                        MaterialTheme.colorScheme.tertiary
                                    },
                                ),
                        )
                        Text(
                            text = if (isPlayingAny) {
                                stringResource(R.string.playing_count_format, uiState.playingCount)
                            } else {
                                stringResource(R.string.active_tabs_format, uiState.tabs.size)
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = if (isPlayingAny) {
                                MaterialTheme.colorScheme.secondary
                            } else {
                                MaterialTheme.colorScheme.tertiary
                            },
                        )
                    }
                }

                // Expand / Collapse Setup console button
                TextButton(
                    onClick = onToggleConsole,
                    modifier = Modifier.testTag("toggle_console_button"),
                ) {
                    Icon(
                        imageVector = if (uiState.isConsoleExpanded) {
                            Icons.Outlined.KeyboardArrowUp
                        } else {
                            Icons.Outlined.Edit
                        },
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (uiState.isConsoleExpanded) {
                            stringResource(R.string.action_hide_setup)
                        } else {
                            stringResource(R.string.action_edit_setup)
                        },
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }

            // In-app Update button with badge when new GitHub Release exists
            Box {
                IconButton(
                    onClick = onOpenUpdateDialog,
                    modifier = Modifier.testTag("open_updates_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SystemUpdateAlt,
                        contentDescription = stringResource(R.string.cd_check_updates),
                        tint = if (uiState.hasUpdateAvailable) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(20.dp),
                    )
                }
                if (uiState.hasUpdateAvailable) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 10.dp, end = 10.dp)
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                    )
                }
            }
        }
    }
}

@Composable
private fun ActiveSessionToolbar(
    onPlayAll: () -> Unit,
    onPauseAll: () -> Unit,
    onMuteAll: () -> Unit,
    onReloadAll: () -> Unit,
    onStopAll: () -> Unit,
    muteAllEnabled: Boolean,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SessionActionChip(
            label = stringResource(R.string.action_play_all),
            icon = Icons.Rounded.PlayArrow,
            onClick = onPlayAll,
            accentColor = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.testTag("play_all_button"),
        )
        SessionActionChip(
            label = stringResource(R.string.action_pause_all),
            icon = Icons.Rounded.Pause,
            onClick = onPauseAll,
            modifier = Modifier.testTag("pause_all_button"),
        )
        SessionActionChip(
            label = stringResource(R.string.action_mute_all),
            icon = Icons.AutoMirrored.Rounded.VolumeOff,
            onClick = onMuteAll,
            enabled = muteAllEnabled,
            accentColor = if (muteAllEnabled) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            modifier = Modifier.testTag("mute_all_button"),
        )
        SessionActionChip(
            label = stringResource(R.string.action_reload_all),
            icon = Icons.Rounded.Refresh,
            onClick = onReloadAll,
            modifier = Modifier.testTag("reload_all_button"),
        )
        SessionActionChip(
            label = stringResource(R.string.action_stop_all),
            icon = Icons.Outlined.StopCircle,
            onClick = onStopAll,
            accentColor = MaterialTheme.colorScheme.error,
            modifier = Modifier.testTag("stop_all_button"),
        )
    }
}

@Composable
private fun SessionActionChip(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    accentColor: Color = MaterialTheme.colorScheme.onSurface,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(
            1.dp,
            if (enabled) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (enabled) accentColor else accentColor.copy(alpha = 0.45f),
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (enabled) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                },
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun CinemaEmptyState() {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("empty_state_card"),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_empty_cinema_stage_1797875475215),
                    contentDescription = stringResource(R.string.empty_hero_cd),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                // Smooth dark gradient blend into card surface
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Transparent,
                                    MaterialTheme.colorScheme.surfaceContainer,
                                ),
                            ),
                        ),
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.empty_state_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(R.string.empty_state_body),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    StepHintTile(
                        title = stringResource(R.string.empty_step_1_title),
                        description = stringResource(R.string.empty_step_1_desc),
                        modifier = Modifier.weight(1f),
                    )
                    StepHintTile(
                        title = stringResource(R.string.empty_step_2_title),
                        description = stringResource(R.string.empty_step_2_desc),
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun StepHintTile(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.7f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private fun readClipboardText(context: Context): String? {
    val manager = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        ?: return null
    val clip = manager.primaryClip ?: return null
    if (clip.itemCount <= 0) return null
    return clip.getItemAt(0).coerceToText(context)?.toString()
}
