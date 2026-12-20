package com.aistudio.aethelgard.kxrqzp.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp
import com.aistudio.aethelgard.kxrqzp.data.local.TextSizePreference

@Immutable
data class AccessibilityStyle(
    val highContrast: Boolean = false,
    val textScale: Float = 1.0f,
    val leftHandedMode: Boolean = false,
    val reduceFlashes: Boolean = false
)

val LocalAccessibilityStyle = staticCompositionLocalOf { AccessibilityStyle() }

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

private val AethelgardHighContrastColorScheme = darkColorScheme(
    primary = BrightGold,
    onPrimary = ObsidianVoid,
    primaryContainer = DeepBronze,
    onPrimaryContainer = TextPrimaryHighContrast,
    secondary = ArcaneCyan,
    onSecondary = ObsidianVoid,
    secondaryContainer = ArcaneCyanDark,
    onSecondaryContainer = TextPrimaryHighContrast,
    tertiary = AmethystEpic,
    onTertiary = ObsidianVoid,
    tertiaryContainer = AmethystDark,
    onTertiaryContainer = TextPrimaryHighContrast,
    background = ObsidianTrackHighContrast,
    onBackground = TextPrimaryHighContrast,
    surface = ObsidianVoid,
    onSurface = TextPrimaryHighContrast,
    surfaceVariant = ObsidianCard,
    onSurfaceVariant = TextSecondaryHighContrast,
    surfaceContainerHigh = ObsidianElevated,
    outline = ObsidianBorderHighContrast,
    error = CrimsonGlow,
    onError = ObsidianVoid,
    errorContainer = CrimsonDark,
    onErrorContainer = TextPrimaryHighContrast
)

private val AethelgardShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun AethelgardTheme(
    textSize: TextSizePreference = TextSizePreference.NORMAL,
    highContrast: Boolean = false,
    leftHandedMode: Boolean = false,
    reduceFlashes: Boolean = false,
    content: @Composable () -> Unit
) {
    val typography = remember(textSize) { scaledTypography(textSize.scale) }
    val colorScheme = if (highContrast) AethelgardHighContrastColorScheme else AethelgardColorScheme
    val a11yStyle = remember(highContrast, textSize, leftHandedMode, reduceFlashes) {
        AccessibilityStyle(
            highContrast = highContrast,
            textScale = textSize.scale,
            leftHandedMode = leftHandedMode,
            reduceFlashes = reduceFlashes
        )
    }
    CompositionLocalProvider(LocalAccessibilityStyle provides a11yStyle) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = AethelgardShapes,
            content = content
        )
    }
}
