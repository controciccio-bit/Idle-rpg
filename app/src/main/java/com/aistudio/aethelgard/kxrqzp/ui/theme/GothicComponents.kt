package com.aistudio.aethelgard.kxrqzp.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Surface
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Ornate obsidian panel with subtle metallic corner filigree ticks and beveled dark-fantasy border.
 * Adapts border contrast and thickness when High Contrast accessibility mode is enabled.
 */
@Composable
fun GothicPanel(
    modifier: Modifier = Modifier,
    accentColor: Color = AntiqueBrass,
    backgroundColor: Color = ObsidianCard,
    cornerRadius: Dp = 16.dp,
    borderWidth: Dp = 1.2.dp,
    showFiligree: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val highContrast = LocalAccessibilityStyle.current.highContrast
    val effectiveBorderWidth = if (highContrast) borderWidth + 0.9.dp else borderWidth
    val effectiveBg = if (highContrast && backgroundColor == ObsidianCard) ObsidianVoid else backgroundColor
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        shape = shape,
        color = effectiveBg,
        border = BorderStroke(
            width = effectiveBorderWidth,
            brush = Brush.verticalGradient(
                colors = if (highContrast) {
                    listOf(
                        accentColor,
                        accentColor.copy(alpha = 0.85f),
                        ObsidianBorderHighContrast
                    )
                } else {
                    listOf(
                        accentColor.copy(alpha = 0.85f),
                        accentColor.copy(alpha = 0.35f),
                        ObsidianBorder.copy(alpha = 0.65f)
                    )
                }
            )
        ),
        shadowElevation = 6.dp,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.03f),
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.16f)
                        )
                    )
                )
                .drawWithContent {
                    drawContent()
                    if (showFiligree) {
                        val tick = 9.dp.toPx()
                        val inset = 5.dp.toPx()
                        val stroke = (if (highContrast) 2.dp else 1.5.dp).toPx()
                        val col = accentColor.copy(alpha = if (highContrast) 0.92f else 0.55f)
                        // Top-left
                        drawLine(col, Offset(inset, inset), Offset(inset + tick, inset), stroke)
                        drawLine(col, Offset(inset, inset), Offset(inset, inset + tick), stroke)
                        // Top-right
                        drawLine(col, Offset(size.width - inset, inset), Offset(size.width - inset - tick, inset), stroke)
                        drawLine(col, Offset(size.width - inset, inset), Offset(size.width - inset, inset + tick), stroke)
                        // Bottom-left
                        drawLine(col, Offset(inset, size.height - inset), Offset(inset + tick, size.height - inset), stroke)
                        drawLine(col, Offset(inset, size.height - inset), Offset(inset, size.height - inset - tick), stroke)
                        // Bottom-right
                        drawLine(col, Offset(size.width - inset, size.height - inset), Offset(size.width - inset - tick, size.height - inset), stroke)
                        drawLine(col, Offset(size.width - inset, size.height - inset), Offset(size.width - inset, size.height - inset - tick), stroke)
                    }
                },
            content = content
        )
    }
}

/**
 * Tactile dark-fantasy metallic button with clearly visible pressed & disabled states
 * and guaranteed >= 48.dp touch height.
 */
@Composable
fun GothicButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = BurnishedGold,
    contentColor: Color = ObsidianVoid,
    shape: Shape = RoundedCornerShape(12.dp),
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
    content: @Composable RowScope.() -> Unit
) {
    val highContrast = LocalAccessibilityStyle.current.highContrast
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.96f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "gothicBtnScale"
    )
    val bgTop by animateColorAsState(
        targetValue = when {
            !enabled -> ObsidianElevated
            pressed -> containerColor.copy(alpha = 0.85f)
            else -> Color(
                red = (containerColor.red + 0.10f).coerceAtMost(1f),
                green = (containerColor.green + 0.10f).coerceAtMost(1f),
                blue = (containerColor.blue + 0.08f).coerceAtMost(1f),
                alpha = 1f
            )
        },
        animationSpec = tween(110),
        label = "gothicBtnTop"
    )
    val bgBottom by animateColorAsState(
        targetValue = if (!enabled) ObsidianSurface else containerColor.copy(alpha = 0.88f),
        animationSpec = tween(110),
        label = "gothicBtnBottom"
    )
    val resolvedContentColor = if (enabled) contentColor else if (highContrast) TextSecondaryHighContrast else TextMuted

    Surface(
        shape = shape,
        color = Color.Transparent,
        border = BorderStroke(
            width = if (highContrast) 2.dp else if (enabled) 1.2.dp else 1.dp,
            color = when {
                highContrast && enabled -> Color.White.copy(alpha = 0.85f)
                highContrast && !enabled -> ObsidianBorderHighContrast
                enabled -> Color.White.copy(alpha = if (pressed) 0.45f else 0.25f)
                else -> ObsidianBorder
            }
        ),
        shadowElevation = if (enabled && !pressed) 4.dp else 0.dp,
        modifier = modifier
            .heightIn(min = 48.dp)
            .scale(scale)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(bgTop, bgBottom)))
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(color = if (enabled) contentColor else Color.Transparent),
                onClick = onClick
            )
    ) {
        CompositionLocalProvider(LocalContentColor provides resolvedContentColor) {
            Row(
                modifier = Modifier.padding(contentPadding),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                content = content
            )
        }
    }
}

/**
 * Fluid animated dark-fantasy bar with gleaming specular top ridge and beveled obsidian track.
 */
@Composable
fun GothicProgressBar(
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier,
    trackColor: Color = ObsidianSurface,
    height: Dp = 9.dp
) {
    val highContrast = LocalAccessibilityStyle.current.highContrast
    val effectiveTrack = if (highContrast) ObsidianTrackHighContrast else trackColor
    val effectiveHeight = if (highContrast) (height + 2.dp) else height
    val animatedFraction by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.85f),
        label = "gothicBar"
    )
    val shape = RoundedCornerShape(50)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(effectiveHeight)
            .clip(shape)
            .background(effectiveTrack)
            .then(
                if (highContrast) {
                    Modifier.border(1.4.dp, ObsidianBorderHighContrast, shape)
                } else {
                    Modifier
                }
            )
            .drawWithContent {
                drawContent()
                drawLine(
                    color = Color.White.copy(alpha = if (highContrast) 0.25f else 0.08f),
                    start = Offset(0f, size.height - 1f),
                    end = Offset(size.width, size.height - 1f),
                    strokeWidth = 1f
                )
            }
    ) {
        if (animatedFraction > 0.004f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedFraction)
                    .fillMaxHeight()
                    .clip(shape)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                color.copy(alpha = if (highContrast) 0.96f else 0.82f),
                                color,
                                Color(
                                    red = (color.red + 0.24f).coerceAtMost(1f),
                                    green = (color.green + 0.24f).coerceAtMost(1f),
                                    blue = (color.blue + 0.20f).coerceAtMost(1f),
                                    alpha = 1f
                                )
                            )
                        )
                    )
                    .drawWithContent {
                        drawContent()
                        drawLine(
                            color = Color.White.copy(alpha = if (highContrast) 0.65f else 0.42f),
                            start = Offset(size.height * 0.4f, size.height * 0.24f),
                            end = Offset((size.width - size.height * 0.4f).coerceAtLeast(size.height * 0.4f), size.height * 0.24f),
                            strokeWidth = (size.height * 0.22f).coerceAtLeast(1.5f)
                        )
                    }
            )
        }
    }
}
