package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val StreamGridLightColorScheme = lightColorScheme(
    primary = CinemaCrimson,
    onPrimary = Color.White,
    primaryContainer = CinemaCrimsonContainer,
    onPrimaryContainer = CinemaCrimsonOnContainer,
    secondary = SignalEmerald,
    onSecondary = Color.White,
    secondaryContainer = SignalEmeraldContainer,
    onSecondaryContainer = SignalEmeraldOnContainer,
    tertiary = StudioAmber,
    onTertiary = Color.White,
    tertiaryContainer = StudioAmberContainer,
    onTertiaryContainer = StudioAmberOnContainer,
    background = StudioCanvas,
    onBackground = InkPrimary,
    surface = StudioSurface,
    onSurface = InkPrimary,
    surfaceVariant = StudioSurfaceLow,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = StudioSurfaceLow,
    surfaceContainerLow = StudioSurfaceLow,
    surfaceContainer = StudioSurface,
    surfaceContainerHigh = StudioSurfaceHigh,
    surfaceContainerHighest = StudioSurfaceHighest,
    outline = StudioOutline,
    outlineVariant = StudioOutlineSubtle,
    error = ErrorRose,
    onError = Color.White,
    errorContainer = ErrorRoseContainer,
    onErrorContainer = ErrorRoseOnContainer,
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
        colorScheme = StreamGridLightColorScheme,
        typography = Typography,
        shapes = StreamGridShapes,
        content = content,
    )
}
