// Developed by Shashwat Mishra
package com.shashwatmishra.lockscreen.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ShashwatDarkColorScheme = darkColorScheme(
    primary = GlacierCyan,
    onPrimary = ObsidianBackground,
    primaryContainer = GlacierCyanContainer,
    onPrimaryContainer = OnGlacierCyanContainer,
    secondary = EmeraldGranted,
    onSecondary = ObsidianBackground,
    secondaryContainer = EmeraldContainer,
    onSecondaryContainer = EmeraldGranted,
    tertiary = AmberTorch,
    onTertiary = ObsidianBackground,
    tertiaryContainer = AmberContainer,
    onTertiaryContainer = AmberTorch,
    background = ObsidianBackground,
    onBackground = PearlWhite,
    surface = ObsidianSurface,
    onSurface = PearlWhite,
    surfaceVariant = ObsidianSurfaceElevated,
    onSurfaceVariant = SlateMist,
    surfaceContainerLowest = ObsidianBackground,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianSurfaceElevated,
    surfaceContainerHigh = ObsidianSurfaceHigh,
    outline = ObsidianBorder,
    outlineVariant = ObsidianBorder.copy(alpha = 0.6f),
    error = CoralWarn,
    errorContainer = CoralContainer,
    onErrorContainer = CoralWarn
)

private val ShashwatShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun ShashwatLockTheme(
    content: @Composable () -> Unit
) {
    // Flagship obsidian lock screen suite intentionally uses a unified luxury dark palette
    MaterialTheme(
        colorScheme = ShashwatDarkColorScheme,
        typography = AppTypography,
        shapes = ShashwatShapes,
        content = content
    )
}
