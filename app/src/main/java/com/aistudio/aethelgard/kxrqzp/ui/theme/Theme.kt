package com.aistudio.aethelgard.kxrqzp.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val AethelgardColorScheme = darkColorScheme(
    primary = BurnishedGold,
    onPrimary = ObsidianVoid,
    primaryContainer = DeepBronze,
    onPrimaryContainer = BrightGold,
    secondary = ArcaneCyan,
    onSecondary = ObsidianVoid,
    secondaryContainer = ArcaneCyanDark,
    onSecondaryContainer = TextPrimary,
    tertiary = AmethystEpic,
    onTertiary = ObsidianVoid,
    tertiaryContainer = AmethystDark,
    onTertiaryContainer = TextPrimary,
    background = ObsidianVoid,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerHigh = ObsidianElevated,
    outline = ObsidianBorder,
    error = CrimsonBoss,
    onError = TextPrimary,
    errorContainer = CrimsonDark,
    onErrorContainer = TextPrimary
)

private val AethelgardShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun AethelgardTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AethelgardColorScheme,
        typography = AppTypography,
        shapes = AethelgardShapes,
        content = content
    )
}
