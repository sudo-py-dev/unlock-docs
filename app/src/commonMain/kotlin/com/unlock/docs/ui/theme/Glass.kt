package com.unlock.docs.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class GlassLevel {
    Base,
    Elevated,
    Muted,
}

/**
 * Soft neutral backdrop with a subtle vertical glow so translucent glass can read as layered.
 */
@Composable
fun GlassBackdrop(modifier: Modifier = Modifier) {
    val tokens = LocalGlassTokens.current
    val c = tokens.colors
    Box(
        modifier =
            modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(c.backdropGlow, c.backdrop, c.backdrop),
                    ),
                ),
    )
}

/**
 * Translucent glass panel with specular top/left edge and soft border.
 * Layered translucent fill + highlight acts as the blur fallback on platforms
 * without true backdrop blur (desktop Skia / older Android).
 */
@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    level: GlassLevel = GlassLevel.Base,
    radius: Dp = LocalGlassTokens.current.radii.md,
    content: @Composable BoxScope.() -> Unit,
) {
    val tokens = LocalGlassTokens.current
    val c = tokens.colors
    val fill =
        when (level) {
            GlassLevel.Base -> c.glassFill
            GlassLevel.Elevated -> c.glassFillElevated
            GlassLevel.Muted -> c.glassFillMuted
        }
    val shape = RoundedCornerShape(radius)
    val elevation =
        when (level) {
            GlassLevel.Elevated -> tokens.elevation.soft
            else -> tokens.elevation.none
        }

    Box(
        modifier =
            modifier
                .shadow(elevation = elevation, shape = shape, clip = false)
                .clip(shape)
                .background(
                    brush =
                        Brush.linearGradient(
                            colors =
                                listOf(
                                    fill.copy(alpha = (fill.alpha + tokens.opacity.sheen).coerceAtMost(1f)),
                                    fill,
                                    fill.copy(alpha = (fill.alpha * 0.92f).coerceAtLeast(0.04f)),
                                ),
                            start = Offset.Zero,
                            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
                        ),
                )
                .border(width = tokens.spacing.hairline, brush = SolidColor(c.border), shape = shape)
                .drawWithContent {
                    val stroke = tokens.spacing.hairline.toPx()
                    drawRect(
                        brush =
                            Brush.verticalGradient(
                                colors = listOf(c.transparent, c.innerShadow),
                                startY = size.height * 0.72f,
                                endY = size.height,
                            ),
                        size = Size(size.width, size.height),
                    )
                    drawContent()
                    drawLine(
                        color = c.specular,
                        start = Offset(stroke, stroke),
                        end = Offset(size.width - stroke, stroke),
                        strokeWidth = stroke,
                    )
                    drawLine(
                        color = c.specular.copy(alpha = c.specular.alpha * 0.45f),
                        start = Offset(stroke, stroke),
                        end = Offset(stroke, size.height - stroke),
                        strokeWidth = stroke,
                    )
                },
        content = content,
    )
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    level: GlassLevel = GlassLevel.Elevated,
    content: @Composable BoxScope.() -> Unit,
) {
    val tokens = LocalGlassTokens.current
    GlassSurface(
        modifier = modifier,
        level = level,
        radius = tokens.radii.lg,
        content = content,
    )
}

@Composable
fun GlassBar(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val tokens = LocalGlassTokens.current
    GlassSurface(
        modifier = modifier,
        level = GlassLevel.Elevated,
        radius = tokens.radii.sm,
        content = content,
    )
}


/**
 * Floating glass chrome for screen headers — pill/soft bar, not a solid slab.
 */
@Composable
fun GlassTopBar(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val tokens = LocalGlassTokens.current
    GlassSurface(
        modifier = modifier.statusBarsPadding(),
        level = GlassLevel.Muted,
        radius = tokens.radii.lg,
        content = content,
    )
}


fun Modifier.glassContentColumn(space: GlassSpacingTokens): Modifier =
    this.widthIn(max = space.panelMaxWidth).fillMaxWidth()
