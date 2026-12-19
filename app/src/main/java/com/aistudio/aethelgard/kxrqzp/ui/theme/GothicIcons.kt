package com.aistudio.aethelgard.kxrqzp.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Custom cohesive gothic dark-fantasy vector icon set drawn on a 24x24 grid
 * so currencies, tabs, skills, and upgrades share a single visual hand (no emojis or generic glyphs).
 */
object GothicIcons {

    private fun buildIcon(
        name: String,
        block: ImageVector.Builder.() -> Unit
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply(block).build()

    // Currencies
    val GoldCoin: ImageVector by lazy {
        buildIcon("GoldCoin") {
            path(
                fill = SolidColor(Color.White),
                fillAlpha = 0.25f,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 2.5f)
                lineTo(18.5f, 6.2f)
                lineTo(20.5f, 12f)
                lineTo(18.5f, 17.8f)
                lineTo(12f, 21.5f)
                lineTo(5.5f, 17.8f)
                lineTo(3.5f, 12f)
                lineTo(5.5f, 6.2f)
                close()
            }
            path(fill = SolidColor(Color.White)) {
                moveTo(12f, 6.2f)
                lineTo(15.2f, 12f)
                lineTo(12f, 17.8f)
                lineTo(8.8f, 12f)
                close()
            }
        }
    }

    val AstralGem: ImageVector by lazy {
        buildIcon("AstralGem") {
            path(
                fill = SolidColor(Color.White),
                fillAlpha = 0.22f,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.8f,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 2f)
                lineTo(19f, 9f)
                lineTo(12f, 22f)
                lineTo(5f, 9f)
                close()
            }
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.4f,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5f, 9f)
                lineTo(19f, 9f)
                moveTo(12f, 2f)
                lineTo(9.2f, 9f)
                lineTo(12f, 22f)
                lineTo(14.8f, 9f)
                close()
            }
        }
    }

    val AstralShard: ImageVector by lazy {
        buildIcon("AstralShard") {
            path(
                fill = SolidColor(Color.White),
                fillAlpha = 0.28f,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.7f,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 1.8f)
                lineTo(14.4f, 8.8f)
                lineTo(21.2f, 11.4f)
                lineTo(14.4f, 14f)
                lineTo(12f, 21.8f)
                lineTo(9.6f, 14f)
                lineTo(2.8f, 11.4f)
                lineTo(9.6f, 8.8f)
                close()
            }
            path(fill = SolidColor(Color.White)) {
                moveTo(12f, 7.8f)
                lineTo(13.6f, 11.4f)
                lineTo(12f, 15f)
                lineTo(10.4f, 11.4f)
                close()
            }
        }
    }

    // Navigation & Sections
    val CrossedBlades: ImageVector by lazy {
        buildIcon("CrossedBlades") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 20f)
                lineTo(19f, 5f)
                moveTo(15f, 4f)
                lineTo(20f, 4f)
                lineTo(20f, 9f)
                moveTo(20f, 20f)
                lineTo(5f, 5f)
                moveTo(9f, 4f)
                lineTo(4f, 4f)
                lineTo(4f, 9f)
                moveTo(6.5f, 14.5f)
                lineTo(9.5f, 17.5f)
                moveTo(17.5f, 14.5f)
                lineTo(14.5f, 17.5f)
            }
        }
    }

    val PartyCrest: ImageVector by lazy {
        buildIcon("PartyCrest") {
            path(
                fill = SolidColor(Color.White),
                fillAlpha = 0.2f,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.8f,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 2.5f)
                lineTo(19.5f, 5.5f)
                lineTo(18.5f, 14f)
                curveTo(17.8f, 18.2f, 14.5f, 20.5f, 12f, 21.8f)
                curveTo(9.5f, 20.5f, 6.2f, 18.2f, 5.5f, 14f)
                lineTo(4.5f, 5.5f)
                close()
            }
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.6f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(12f, 6.5f)
                lineTo(12f, 16.5f)
                moveTo(8.5f, 10.5f)
                lineTo(15.5f, 10.5f)
            }
        }
    }

    val RunicAnvil: ImageVector by lazy {
        buildIcon("RunicAnvil") {
            path(
                fill = SolidColor(Color.White),
                fillAlpha = 0.25f,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.8f,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3f, 8.5f)
                lineTo(20.5f, 8.5f)
                lineTo(19f, 12.2f)
                lineTo(15.5f, 13.5f)
                lineTo(16.8f, 18.5f)
                lineTo(19f, 20f)
                lineTo(6.5f, 20f)
                lineTo(8.8f, 18.2f)
                lineTo(9.5f, 13.5f)
                lineTo(5.8f, 12.2f)
                close()
            }
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.6f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(10f, 3.8f)
                lineTo(14f, 6.2f)
                moveTo(12f, 3f)
                lineTo(12f, 6.8f)
            }
        }
    }

    val CrownHall: ImageVector by lazy {
        buildIcon("CrownHall") {
            path(
                fill = SolidColor(Color.White),
                fillAlpha = 0.24f,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.8f,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3f, 18f)
                lineTo(4.5f, 8f)
                lineTo(9f, 12f)
                lineTo(12f, 4.5f)
                lineTo(15f, 12f)
                lineTo(19.5f, 8f)
                lineTo(21f, 18f)
                close()
            }
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(4.5f, 20.5f)
                lineTo(19.5f, 20.5f)
            }
        }
    }

    // Combat Skills & Upgrades
    val SolarBlade: ImageVector by lazy {
        buildIcon("SolarBlade") {
            path(
                fill = SolidColor(Color.White),
                fillAlpha = 0.25f,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.8f,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(14.2f, 2.5f)
                lineTo(6.5f, 12.8f)
                lineTo(11.6f, 12.8f)
                lineTo(9.8f, 21.5f)
                lineTo(17.5f, 11.2f)
                lineTo(12.4f, 11.2f)
                close()
            }
        }
    }

    val CrimsonFlame: ImageVector by lazy {
        buildIcon("CrimsonFlame") {
            path(
                fill = SolidColor(Color.White),
                fillAlpha = 0.25f,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.8f,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 2.5f)
                curveTo(14.5f, 6.5f, 19.2f, 8.8f, 19.2f, 14f)
                curveTo(19.2f, 18.4f, 16f, 21.5f, 12f, 21.5f)
                curveTo(8f, 21.5f, 4.8f, 18.4f, 4.8f, 14f)
                curveTo(4.8f, 11.2f, 6.4f, 9f, 7.8f, 7.8f)
                curveTo(7.5f, 9.8f, 8.8f, 10.6f, 9.8f, 10.2f)
                curveTo(9.2f, 7.6f, 10.2f, 4.8f, 12f, 2.5f)
                close()
            }
            path(
                fill = SolidColor(Color.White),
                pathFillType = PathFillType.NonZero
            ) {
                moveTo(12f, 13f)
                curveTo(13.6f, 14.8f, 14.6f, 16f, 14.6f, 17.5f)
                curveTo(14.6f, 19f, 13.4f, 20f, 12f, 20f)
                curveTo(10.6f, 20f, 9.4f, 19f, 9.4f, 17.5f)
                curveTo(9.4f, 16f, 10.4f, 14.8f, 12f, 13f)
                close()
            }
        }
    }

    val ShieldGlyph: ImageVector by lazy {
        buildIcon("ShieldGlyph") {
            path(
                fill = SolidColor(Color.White),
                fillAlpha = 0.22f,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.8f,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 2.2f)
                lineTo(19.2f, 5.2f)
                lineTo(18.5f, 12.8f)
                curveTo(18f, 17.5f, 15f, 20.2f, 12f, 21.8f)
                curveTo(9f, 20.2f, 6f, 17.5f, 5.5f, 12.8f)
                lineTo(4.8f, 5.2f)
                close()
            }
            path(fill = SolidColor(Color.White)) {
                moveTo(12f, 7.5f)
                lineTo(14.6f, 12f)
                lineTo(12f, 16.5f)
                lineTo(9.4f, 12f)
                close()
            }
        }
    }

    val SunHour: ImageVector by lazy {
        buildIcon("SunHour") {
            path(
                fill = SolidColor(Color.White),
                fillAlpha = 0.28f,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.7f
            ) {
                moveTo(12f, 7.5f)
                lineTo(15.2f, 8.8f)
                lineTo(16.5f, 12f)
                lineTo(15.2f, 15.2f)
                lineTo(12f, 16.5f)
                lineTo(8.8f, 15.2f)
                lineTo(7.5f, 12f)
                lineTo(8.8f, 8.8f)
                close()
            }
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(12f, 2.2f); lineTo(12f, 5f)
                moveTo(12f, 19f); lineTo(12f, 21.8f)
                moveTo(2.2f, 12f); lineTo(5f, 12f)
                moveTo(19f, 12f); lineTo(21.8f, 12f)
                moveTo(5.1f, 5.1f); lineTo(7.1f, 7.1f)
                moveTo(16.9f, 16.9f); lineTo(18.9f, 18.9f)
                moveTo(18.9f, 5.1f); lineTo(16.9f, 7.1f)
                moveTo(7.1f, 16.9f); lineTo(5.1f, 18.9f)
            }
        }
    }

    val BossSkull: ImageVector by lazy {
        buildIcon("BossSkull") {
            path(
                fill = SolidColor(Color.White),
                fillAlpha = 0.2f,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.8f,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 2.8f)
                curveTo(7.3f, 2.8f, 4f, 6.2f, 4f, 10.6f)
                curveTo(4f, 13.4f, 5.4f, 15.4f, 7.3f, 16.5f)
                lineTo(7.3f, 20.2f)
                lineTo(16.7f, 20.2f)
                lineTo(16.7f, 16.5f)
                curveTo(18.6f, 15.4f, 20f, 13.4f, 20f, 10.6f)
                curveTo(20f, 6.2f, 16.7f, 2.8f, 12f, 2.8f)
                close()
            }
            path(fill = SolidColor(Color.White)) {
                moveTo(8.2f, 10.5f); lineTo(10.5f, 12f); lineTo(8.2f, 13.2f); close()
                moveTo(15.8f, 10.5f); lineTo(13.5f, 12f); lineTo(15.8f, 13.2f); close()
            }
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.6f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(10f, 17.5f); lineTo(10f, 20f)
                moveTo(12f, 17.5f); lineTo(12f, 20f)
                moveTo(14f, 17.5f); lineTo(14f, 20f)
            }
        }
    }
}
