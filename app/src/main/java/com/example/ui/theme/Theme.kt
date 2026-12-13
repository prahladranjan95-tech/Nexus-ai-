package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorMixCyanDark = androidx.compose.ui.graphics.Color(0xFF0A2E3D)
private val ColorMixPurpleDark = androidx.compose.ui.graphics.Color(0xFF2B1647)

private val NexusDarkColorScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = NexusObsidian,
    primaryContainer = ColorMixCyanDark,
    onPrimaryContainer = NeonCyan,
    secondary = NeonPurple,
    onSecondary = NexusTextPrimary,
    secondaryContainer = ColorMixPurpleDark,
    onSecondaryContainer = NeonVioletGlow,
    tertiary = NeonEmerald,
    onTertiary = NexusObsidian,
    background = NexusObsidian,
    onBackground = NexusTextPrimary,
    surface = NexusDeepSpace,
    onSurface = NexusTextPrimary,
    surfaceVariant = NexusGlassSurface,
    onSurfaceVariant = NexusTextSecondary,
    surfaceContainerLowest = NexusObsidian,
    surfaceContainerLow = NexusDeepSpace,
    surfaceContainer = NexusGlassSurface,
    surfaceContainerHigh = NexusGlassElevated,
    outline = NexusGlassBorder,
    outlineVariant = NexusGlassBorder.copy(alpha = 0.5f),
    error = NeonCrimson,
    onError = NexusTextPrimary
)

val NexusShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun NexusAiTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NexusDarkColorScheme,
        typography = NexusTypography,
        shapes = NexusShapes,
        content = content
    )
}
