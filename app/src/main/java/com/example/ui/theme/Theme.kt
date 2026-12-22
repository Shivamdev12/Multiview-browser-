package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorSurfaceLow = androidx.compose.ui.graphics.Color(0xFF101219)
private val ColorOutlineSubtle = androidx.compose.ui.graphics.Color(0xFF222735)

private val StreamGridDarkColorScheme = darkColorScheme(
    primary = CinemaCrimson,
    onPrimary = ChalkWhite,
    primaryContainer = CinemaCrimsonContainer,
    onPrimaryContainer = CinemaCrimsonOnContainer,
    secondary = SignalEmerald,
    onSecondary = ObsidianVoid,
    secondaryContainer = SignalEmeraldContainer,
    onSecondaryContainer = SignalEmerald,
    tertiary = StudioAmber,
    onTertiary = ObsidianVoid,
    tertiaryContainer = StudioAmberContainer,
    onTertiaryContainer = StudioAmber,
    background = ObsidianVoid,
    onBackground = ChalkWhite,
    surface = CharcoalSurface,
    onSurface = ChalkWhite,
    surfaceVariant = CharcoalElevated,
    onSurfaceVariant = CoolSlate,
    surfaceContainerLowest = ObsidianVoid,
    surfaceContainerLow = ColorSurfaceLow,
    surfaceContainer = CharcoalSurface,
    surfaceContainerHigh = CharcoalElevated,
    surfaceContainerHighest = CharcoalHighest,
    outline = HairlineBorder,
    outlineVariant = ColorOutlineSubtle,
    error = ErrorRose,
    onError = ObsidianVoid,
    errorContainer = ErrorRoseContainer,
    onErrorContainer = ErrorRose,
)

private val StreamGridShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp),
)

@Composable
fun StreamGridTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = StreamGridDarkColorScheme,
        typography = Typography,
        shapes = StreamGridShapes,
        content = content,
    )
}
