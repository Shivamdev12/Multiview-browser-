package com.example.ui

import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SystemUpdateAlt
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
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
import com.example.data.SavedLink
import com.example.ui.components.ControlConsole
import com.example.ui.components.FullscreenTabOverlay
import com.example.ui.components.SaveLinkDialog
import com.example.ui.components.TabLinkPickerDialog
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
    onSaveCurrentClick: () -> Unit,
    onConfirmSaveCurrentLink: (String) -> Boolean,
    onDismissSaveLinkDialog: () -> Unit,
    onSelectSavedLink: (SavedLink) -> Unit,
    onToggleFavoriteLink: (String) -> Unit,
    onDeleteSavedLink: (String) -> Unit,
    onTabCountTextChange: (String) -> Unit,
    onSelectTabCount: (Int) -> Unit,
    onDecrementTabs: () -> Unit,
    onIncrementTabs: () -> Unit,
    onSetGridColumns: (Int) -> Unit,
    onToggleLoop: () -> Unit,
    onToggleKeepAwake: () -> Unit,
    onToggleConsoleExpanded: () -> Unit,
    onLaunchTabs: () -> Unit,
    onPlayAll: () -> Unit,
    onPauseAll: () -> Unit,
    onMuteAll: () -> Unit,
    onReloadAll: () -> Unit,
    onStopAll: () -> Unit,
    onOpenAddTabDialog: () -> Unit,
    onConfirmAddTab: (String) -> Boolean,
    onDismissAddTabDialog: () -> Unit,
    onToggleTabMute: (Long) -> Unit,
    onExpandTab: (Long?) -> Unit,
    onOpenEditTabLink: (Long) -> Unit,
    onConfirmEditTabLink: (Long, String) -> Boolean,
    onDismissEditTabLink: () -> Unit,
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
    val glowPrimary = Color(0xFFE11D48).copy(alpha = 0.10f)
    val glowSecondary = Color(0xFF10B981).copy(alpha = 0.09f)
    val glowSky = Color(0xFF38BDF8).copy(alpha = 0.07f)

    Box(modifier = modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(glowPrimary, Color.Transparent),
                                center = Offset(size.width * 0.12f, 0f),
                                radius = size.width * 0.9f,
                            ),
                            center = Offset(size.width * 0.12f, 0f),
                            radius = size.width * 0.9f,
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(glowSecondary, Color.Transparent),
                                center = Offset(size.width * 0.92f, size.height * 0.25f),
                                radius = size.width * 0.8f,
                            ),
                            center = Offset(size.width * 0.92f, size.height * 0.25f),
                            radius = size.width * 0.8f,
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(glowSky, Color.Transparent),
                                center = Offset(size.width * 0.5f, size.height * 0.85f),
                                radius = size.width * 0.95f,
                            ),
                            center = Offset(size.width * 0.5f, size.height * 0.85f),
                            radius = size.width * 0.95f,
                        )
                    }
                    .padding(innerPadding)
                    .navigationBarsPadding(),
                contentAlignment = Alignment.TopCenter,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 860.dp)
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
                            onSaveCurrentClick = onSaveCurrentClick,
                            onSelectSavedLink = onSelectSavedLink,
                            onToggleFavoriteLink = onToggleFavoriteLink,
                            onDeleteSavedLink = onDeleteSavedLink,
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
                            gridColumns = uiState.gridColumns,
                            canAddTab = uiState.canAddTab,
                            muteAllEnabled = !uiState.allMuted,
                            onSetGridColumns = onSetGridColumns,
                            onAddTab = {
                                if (uiState.canAddTab) {
                                    onOpenAddTabDialog()
                                } else {
                                    Toast.makeText(
                                        context,
                                        context.getString(R.string.max_tabs_reached),
                                        Toast.LENGTH_SHORT,
                                    ).show()
                                }
                            },
                            onPlayAll = onPlayAll,
                            onPauseAll = onPauseAll,
                            onMuteAll = onMuteAll,
                            onReloadAll = onReloadAll,
                            onStopAll = onStopAll,
                        )

                        // Persistent 1/2/3 column grid so every launched WebView stays playing while scrolling
                        val cols = uiState.gridColumns.coerceIn(
                            StreamGridUiState.MIN_COLUMNS,
                            StreamGridUiState.MAX_COLUMNS,
                        )
                        val rows = uiState.tabs.chunked(cols)
                        val spacing = if (cols == 3) 8.dp else 10.dp
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(spacing),
                        ) {
                            rows.forEach { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(spacing),
                                ) {
                                    rowItems.forEach { tab ->
                                        key(tab.id) {
                                            VideoTabCard(
                                                tab = tab,
                                                gridColumns = cols,
                                                isExpandedInFullscreen = uiState.expandedTabId == tab.id,
                                                isLoopEnabled = uiState.isLoopEnabled,
                                                commands = commands,
                                                onToggleMute = { onToggleTabMute(tab.id) },
                                                onExpand = { onExpandTab(tab.id) },
                                                onEditLink = { onOpenEditTabLink(tab.id) },
                                                onReload = { onReloadTab(tab.id) },
                                                onClose = { onCloseTab(tab.id) },
                                                onStatusChange = { status ->
                                                    onTabStatusChange(tab.id, status)
                                                },
                                                modifier = Modifier.weight(1f),
                                            )
                                        }
                                    }
                                    val missing = cols - rowItems.size
                                    repeat(missing) {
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

        // Fullscreen expand overlay for any selected tab
        val expandedTab = uiState.expandedTab
        AnimatedVisibility(
            visible = expandedTab != null,
            enter = fadeIn(animationSpec = spring()),
            exit = fadeOut(animationSpec = spring()),
        ) {
            if (expandedTab != null) {
                FullscreenTabOverlay(
                    tab = expandedTab,
                    isLoopEnabled = uiState.isLoopEnabled,
                    commands = commands,
                    onToggleMute = { onToggleTabMute(expandedTab.id) },
                    onReload = { onReloadTab(expandedTab.id) },
                    onEditLink = { onOpenEditTabLink(expandedTab.id) },
                    onStatusChange = { status -> onTabStatusChange(expandedTab.id, status) },
                    onExitFullscreen = { onExpandTab(null) },
                )
            }
        }
    }

    if (uiState.isSaveLinkDialogVisible) {
        SaveLinkDialog(
            urlToSave = uiState.urlInput.trim(),
            onConfirmSave = { label ->
                if (onConfirmSaveCurrentLink(label)) {
                    Toast.makeText(
                        context,
                        context.getString(R.string.saved_link_toast),
                        Toast.LENGTH_SHORT,
                    ).show()
                }
            },
            onDismiss = onDismissSaveLinkDialog,
        )
    }

    val editingTab = uiState.editingTab
    if (editingTab != null) {
        TabLinkPickerDialog(
            title = stringResource(R.string.edit_tab_dialog_title, editingTab.indexLabel),
            initialUrl = "https://www.youtube.com/watch?v=${editingTab.videoId}",
            savedLinks = uiState.savedLinks,
            onConfirm = { newUrl -> onConfirmEditTabLink(editingTab.id, newUrl) },
            onDismiss = onDismissEditTabLink,
        )
    }

    if (uiState.isAddingCustomTab) {
        TabLinkPickerDialog(
            title = stringResource(R.string.add_tab_dialog_title),
            initialUrl = uiState.urlInput,
            savedLinks = uiState.savedLinks,
            onConfirm = onConfirmAddTab,
            onDismiss = onDismissAddTabDialog,
        )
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
            Surface(
                modifier = Modifier.size(44.dp),
                shape = RoundedCornerShape(14.dp),
                color = Color.Transparent,
                shadowElevation = 5.dp,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFFE11D48),
                                    Color(0xFFFB7185),
                                ),
                            ),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(3.5.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        repeat(2) { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(3.5.dp)) {
                                repeat(2) { col ->
                                    Box(
                                        modifier = Modifier
                                            .size(9.dp)
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(
                                                if ((row + col) % 2 == 0) {
                                                    Color.White
                                                } else {
                                                    Color.White.copy(alpha = 0.65f)
                                                },
                                            ),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                    ) {
                        Text(
                            text = "STUDIO",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                        )
                    }
                }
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

            Box {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 3.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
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
                                MaterialTheme.colorScheme.onSurface
                            },
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                if (uiState.hasUpdateAvailable) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 6.dp, end = 6.dp)
                            .size(9.dp)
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
    gridColumns: Int,
    canAddTab: Boolean,
    muteAllEnabled: Boolean,
    onSetGridColumns: (Int) -> Unit,
    onAddTab: () -> Unit,
    onPlayAll: () -> Unit,
    onPauseAll: () -> Unit,
    onMuteAll: () -> Unit,
    onReloadAll: () -> Unit,
    onStopAll: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Layout Switcher (1 / 2 / 3 columns) + Add Custom Tab button
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 3.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    ColumnOptionButton(
                        icon = Icons.Rounded.ViewAgenda,
                        contentDescription = stringResource(R.string.cd_grid_1_col),
                        selected = gridColumns == 1,
                        onClick = { onSetGridColumns(1) },
                        modifier = Modifier.testTag("grid_cols_1_button"),
                    )
                    ColumnOptionButton(
                        icon = Icons.Rounded.GridView,
                        contentDescription = stringResource(R.string.cd_grid_2_col),
                        selected = gridColumns == 2,
                        onClick = { onSetGridColumns(2) },
                        modifier = Modifier.testTag("grid_cols_2_button"),
                    )
                    ColumnOptionButton(
                        icon = Icons.Rounded.Apps,
                        contentDescription = stringResource(R.string.cd_grid_3_col),
                        selected = gridColumns == 3,
                        onClick = { onSetGridColumns(3) },
                        modifier = Modifier.testTag("grid_cols_3_button"),
                    )
                }
            }

            SessionActionChip(
                label = stringResource(R.string.action_add_tab),
                icon = Icons.Rounded.Add,
                onClick = onAddTab,
                enabled = canAddTab,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                accentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.testTag("add_custom_tab_button"),
            )
        }

        // Scrollable session actions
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
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                accentColor = MaterialTheme.colorScheme.onSecondaryContainer,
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
                containerColor = MaterialTheme.colorScheme.errorContainer,
                accentColor = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.testTag("stop_all_button"),
            )
        }
    }
}

@Composable
private fun ColumnOptionButton(
    icon: ImageVector,
    contentDescription: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    IconButton(
        onClick = onClick,
        modifier = modifier,
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(
                    if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        Color.Transparent
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (selected) {
                    Color.White
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun SessionActionChip(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    accentColor: Color = MaterialTheme.colorScheme.onSurface,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = if (enabled) containerColor else MaterialTheme.colorScheme.surfaceContainerLow,
        shadowElevation = if (enabled) 2.dp else 0.dp,
        border = BorderStroke(
            1.dp,
            if (enabled) accentColor.copy(alpha = 0.22f) else MaterialTheme.colorScheme.outlineVariant,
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
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = if (enabled) {
                    accentColor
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
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 6.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_empty_light_stage_1797925762522),
                    contentDescription = stringResource(R.string.empty_hero_cd),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Transparent,
                                    MaterialTheme.colorScheme.surface,
                                ),
                            ),
                        ),
                )
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                    shadowElevation = 3.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.secondary),
                        )
                        Text(
                            text = "1–12 Screens",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.empty_state_title),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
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
                        stepNumber = "1",
                        title = stringResource(R.string.empty_step_1_title).removePrefix("1. "),
                        description = stringResource(R.string.empty_step_1_desc),
                        accent = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f),
                    )
                    StepHintTile(
                        stepNumber = "2",
                        title = stringResource(R.string.empty_step_2_title).removePrefix("2. "),
                        description = stringResource(R.string.empty_step_2_desc),
                        accent = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun StepHintTile(
    stepNumber: String,
    title: String,
    description: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = accent.copy(alpha = 0.06f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.22f)),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(accent),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stepNumber,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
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
