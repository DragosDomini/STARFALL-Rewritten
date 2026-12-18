package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val StarfallDarkColorScheme = darkColorScheme(
    primary = CosmicPurple,
    onPrimary = CosmicText,
    primaryContainer = CosmicPrimaryBottom,
    onPrimaryContainer = CosmicText,
    secondary = CosmicBlurple,
    onSecondary = CosmicText,
    secondaryContainer = CosmicButtonTop,
    onSecondaryContainer = CosmicText,
    tertiary = PieceCyan,
    onTertiary = CosmicBg,
    background = CosmicBg,
    onBackground = CosmicText,
    surface = CosmicPanelSolid,
    onSurface = CosmicText,
    surfaceVariant = CosmicButtonBottom,
    onSurfaceVariant = CosmicMuted,
    error = CosmicRed,
    onError = CosmicText,
    outline = CosmicBorder,
    outlineVariant = CosmicDivider
)

val StarfallShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun StarfallTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = StarfallDarkColorScheme,
        typography = StarfallTypography,
        shapes = StarfallShapes,
        content = content
    )
}
