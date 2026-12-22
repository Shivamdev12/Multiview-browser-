package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.PlaybackStatus
import com.example.ui.PlayerCommand
import com.example.ui.VideoTabState
import kotlinx.coroutines.flow.SharedFlow

@Composable
fun VideoTabCard(
    tab: VideoTabState,
    isLoopEnabled: Boolean,
    commands: SharedFlow<PlayerCommand>,
    onToggleMute: () -> Unit,
    onReload: () -> Unit,
    onClose: () -> Unit,
    onStatusChange: (PlaybackStatus) -> Unit,
    modifier: Modifier = Modifier,
) {
    val borderColor by animateColorAsState(
        targetValue = when {
            !tab.isMuted -> MaterialTheme.colorScheme.primary
            tab.status is PlaybackStatus.Error -> MaterialTheme.colorScheme.error.copy(alpha = 0.65f)
            else -> MaterialTheme.colorScheme.outlineVariant
        },
        label = "tab_border",
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("video_tab_card_${tab.indexLabel}"),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(if (!tab.isMuted) 1.5.dp else 1.dp, borderColor),
        tonalElevation = if (!tab.isMuted) 6.dp else 2.dp,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // 16:9 YouTube Player Viewport with overlay badge
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(Color.Black),
            ) {
                YouTubeWebPlayer(
                    tab = tab,
                    isLoopEnabled = isLoopEnabled,
                    commands = commands,
                    onStatusChange = onStatusChange,
                    modifier = Modifier.fillMaxSize(),
                )

                // Top scrim for crisp badge readability
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(4.5f)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.72f),
                                    Color.Transparent,
                                ),
                            ),
                        ),
                )

                // Tab number + status pill
                TabStatusBadge(
                    indexLabel = tab.indexLabel,
                    status = tab.status,
                    isAudioOn = !tab.isMuted,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp),
                )

                // Error overlay when embed fails or is blocked
                val errorStatus = tab.status as? PlaybackStatus.Error
                if (errorStatus != null) {
                    TabErrorOverlay(
                        errorCode = errorStatus.code,
                        onRetry = onReload,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }

            // Per-tab control strip (48.dp touch targets preserved)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .padding(horizontal = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                // Mute / Unmute toggle
                IconButton(
                    onClick = onToggleMute,
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = if (!tab.isMuted) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            Color.Transparent
                        },
                        contentColor = if (!tab.isMuted) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    ),
                    modifier = Modifier.testTag("tab_mute_button_${tab.indexLabel}"),
                ) {
                    Icon(
                        imageVector = if (tab.isMuted) {
                            Icons.AutoMirrored.Rounded.VolumeOff
                        } else {
                            Icons.AutoMirrored.Rounded.VolumeUp
                        },
                        contentDescription = if (tab.isMuted) {
                            stringResource(R.string.cd_unmute_tab, tab.indexLabel)
                        } else {
                            stringResource(R.string.cd_mute_tab, tab.indexLabel)
                        },
                        modifier = Modifier.size(19.dp),
                    )
                }

                // Reload tab
                IconButton(
                    onClick = onReload,
                    modifier = Modifier.testTag("tab_reload_button_${tab.indexLabel}"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = stringResource(R.string.cd_reload_tab, tab.indexLabel),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }

                // Close tab
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("tab_close_button_${tab.indexLabel}"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = stringResource(R.string.cd_close_tab, tab.indexLabel),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun TabStatusBadge(
    indexLabel: Int,
    status: PlaybackStatus,
    isAudioOn: Boolean,
    modifier: Modifier = Modifier,
) {
    val dotColor = when (status) {
        PlaybackStatus.Playing -> MaterialTheme.colorScheme.secondary
        PlaybackStatus.Loading -> MaterialTheme.colorScheme.tertiary
        PlaybackStatus.Paused, PlaybackStatus.Ended -> MaterialTheme.colorScheme.onSurfaceVariant
        is PlaybackStatus.Error -> MaterialTheme.colorScheme.error
    }

    val statusText = when (status) {
        PlaybackStatus.Playing -> stringResource(R.string.status_playing)
        PlaybackStatus.Loading -> stringResource(R.string.status_loading)
        PlaybackStatus.Paused -> stringResource(R.string.status_paused)
        PlaybackStatus.Ended -> stringResource(R.string.status_ended)
        is PlaybackStatus.Error -> stringResource(R.string.status_error)
    }

    val shouldPulse = status == PlaybackStatus.Playing || status == PlaybackStatus.Loading
    val pulseAlpha = if (shouldPulse) {
        val transition = rememberInfiniteTransition(label = "status_pulse")
        transition.animateFloat(
            initialValue = 1f,
            targetValue = 0.35f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 850),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "dot_alpha",
        ).value
    } else {
        1f
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = Color.Black.copy(alpha = 0.72f),
        border = BorderStroke(
            width = 1.dp,
            color = if (isAudioOn) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
            } else {
                Color.White.copy(alpha = 0.14f)
            },
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .alpha(pulseAlpha)
                    .clip(CircleShape)
                    .background(dotColor),
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = if (isAudioOn) {
                    "${stringResource(R.string.tab_badge_format, indexLabel)} • ${stringResource(R.string.audio_active_hint)}"
                } else {
                    "${stringResource(R.string.tab_badge_format, indexLabel)} • $statusText"
                },
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = if (isAudioOn) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun TabErrorOverlay(
    errorCode: Int,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val message = when (errorCode) {
        101, 150, 153 -> stringResource(R.string.error_embed_disabled, errorCode)
        100 -> stringResource(R.string.error_video_unavailable, errorCode)
        else -> stringResource(R.string.error_generic_player, errorCode)
    }

    Box(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.94f))
            .padding(8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.ErrorOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            FilledTonalButton(
                onClick = onRetry,
                shape = RoundedCornerShape(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.action_retry),
                    style = MaterialTheme.typography.labelSmall,
                )
            }
        }
    }
}
