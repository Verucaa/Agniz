/*
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.agniz.shared.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.agniz.shared.settings.Settings

@Immutable
data class AgnizGlassTokens(
    val enabled: Boolean,
    val isLightTheme: Boolean,
    val containerColor: Color,
    val elevatedContainerColor: Color,
    val sheenColor: Color,
    val borderBrush: Brush,
    val subtleBorderBrush: Brush,
    val borderStroke: BorderStroke,
    val subtleBorderStroke: BorderStroke,
    val borderWidth: Dp,
)

fun computeAgnizGlassTokens(
    enabled: Boolean,
    tintColor: Color? = null,
    elevated: Boolean = false,
    colorScheme: ColorScheme,
): AgnizGlassTokens {
    val isLightTheme = colorScheme.surface.luminance() >= 0.5f
    val isPureBlack = !isLightTheme && colorScheme.surface == Color.Black && colorScheme.surfaceContainerLowest == Color.Black
    val amoledFrostedBase =
        lerp(
            start = if (elevated) Color(0xFF1A1A1D) else Color(0xFF121214),
            stop = Color.White,
            fraction = if (elevated) 0.20f else 0.14f,
        )
    val darkGlassBase =
        lerp(
            start = if (elevated) colorScheme.surfaceContainerHigh else colorScheme.surfaceContainer,
            stop = Color.White,
            fraction = if (elevated) 0.22f else 0.14f,
        )
    val isOpaqueBlackTint = tintColor != null && tintColor.red == 0f && tintColor.green == 0f && tintColor.blue == 0f
    val baseSurface =
        when {
            tintColor != null && !(isPureBlack && isOpaqueBlackTint) -> tintColor
            isPureBlack -> amoledFrostedBase
            isLightTheme -> Color.White
            else -> darkGlassBase
        }

    val containerAlpha =
        when {
            !enabled -> 1f
            isPureBlack && elevated -> 0.82f
            isPureBlack -> 0.74f
            isLightTheme && elevated -> 0.90f
            isLightTheme -> 0.82f
            elevated -> 0.82f
            else -> 0.74f
        }
    val elevatedAlpha =
        when {
            !enabled -> 1f
            isPureBlack -> 0.86f
            isLightTheme -> 0.95f
            else -> 0.88f
        }

    val topHighlight =
        when {
            !enabled -> Color.Transparent
            isLightTheme -> Color.White.copy(alpha = 0.96f)
            isPureBlack -> Color.White.copy(alpha = 0.72f)
            else -> Color.White.copy(alpha = 0.58f)
        }
    val midAccent =
        when {
            !enabled -> Color.Transparent
            isLightTheme -> Color.White.copy(alpha = 0.60f)
            isPureBlack -> Color.White.copy(alpha = 0.44f)
            else -> Color.White.copy(alpha = 0.36f)
        }
    val bottomEdge =
        when {
            !enabled -> Color.Transparent
            isLightTheme -> Color(0xFF000000).copy(alpha = 0.08f)
            isPureBlack -> Color.White.copy(alpha = 0.24f)
            else -> Color.White.copy(alpha = 0.18f)
        }

    val borderBrush =
        Brush.linearGradient(
            colors = listOf(topHighlight, midAccent, bottomEdge),
        )
    val subtleBorderBrush =
        Brush.linearGradient(
            colors =
                listOf(
                    topHighlight.copy(alpha = topHighlight.alpha * 0.76f),
                    bottomEdge.copy(alpha = bottomEdge.alpha * 0.85f),
                ),
        )
    val borderWidth = if (isPureBlack) 1.15.dp else 1.dp

    return AgnizGlassTokens(
        enabled = enabled,
        isLightTheme = isLightTheme,
        containerColor = baseSurface.copy(alpha = containerAlpha),
        elevatedContainerColor = baseSurface.copy(alpha = elevatedAlpha),
        sheenColor =
            when {
                !enabled -> Color.Transparent
                isLightTheme -> Color.White.copy(alpha = 0.48f)
                isPureBlack -> Color.White.copy(alpha = 0.24f)
                else -> Color.White.copy(alpha = 0.20f)
            },
        borderBrush = borderBrush,
        subtleBorderBrush = subtleBorderBrush,
        borderStroke = BorderStroke(borderWidth, borderBrush),
        subtleBorderStroke = BorderStroke(0.85.dp, subtleBorderBrush),
        borderWidth = borderWidth,
    )
}

@Composable
fun rememberAgnizGlassTokens(
    tintColor: Color? = null,
    elevated: Boolean = false,
    forceEnabled: Boolean? = null,
    colorScheme: ColorScheme = MaterialTheme.colorScheme,
): AgnizGlassTokens {
    val enabled = forceEnabled ?: Settings.shared.liquidGlassEnabled
    return remember(enabled, tintColor, elevated, colorScheme) {
        computeAgnizGlassTokens(
            enabled = enabled,
            tintColor = tintColor,
            elevated = elevated,
            colorScheme = colorScheme,
        )
    }
}

/**
 * Lightweight, GPU-friendly Liquid Glass decoration suitable for bars, cards, pills, and sheets
 * across all Compose Multiplatform targets without allocating per-item offscreen blur shaders.
 */
@Composable
fun Modifier.agnizLiquidGlass(
    shape: Shape,
    elevated: Boolean = false,
    tintColor: Color? = null,
    drawFill: Boolean = true,
    enabled: Boolean = Settings.shared.liquidGlassEnabled,
): Modifier {
    if (!enabled) return this
    val tokens = rememberAgnizGlassTokens(tintColor = tintColor, elevated = elevated, forceEnabled = true)
    val fillColor = if (elevated) tokens.elevatedContainerColor else tokens.containerColor
    val sheenTop = tokens.sheenColor
    val rimBrush = tokens.borderBrush
    val strokeWidthDp = tokens.borderWidth

    return this.drawWithCache {
        val outline = shape.createOutline(size, layoutDirection, this)
        val strokePx = strokeWidthDp.toPx()
        val sheenBrush =
            Brush.verticalGradient(
                colors = listOf(sheenTop, Color.Transparent),
                startY = 0f,
                endY = (size.height * 0.55f).coerceAtLeast(1f),
            )
        val clipPath =
            when (outline) {
                is Outline.Rounded -> Path().apply { addRoundRect(outline.roundRect) }
                is Outline.Generic -> outline.path
                is Outline.Rectangle -> Path().apply { addRect(outline.rect) }
            }
        onDrawBehind {
            if (drawFill) {
                drawOutline(outline = outline, color = fillColor)
                drawPath(path = clipPath, brush = sheenBrush)
            }
            if (outline is Outline.Rounded && outline.roundRect.topLeftCornerRadius.x > 0f) {
                drawRoundRect(
                    brush = rimBrush,
                    cornerRadius = CornerRadius(outline.roundRect.topLeftCornerRadius.x, outline.roundRect.topLeftCornerRadius.y),
                    style = Stroke(width = strokePx),
                )
            } else {
                drawOutline(
                    outline = outline,
                    brush = rimBrush,
                    style = Stroke(width = strokePx),
                )
            }
        }
    }
}

/**
 * Ambient color wash placed behind top-level screens when Liquid Glass is active so translucent
 * chrome, chips, and floating bars catch gentle depth from the active accent color.
 */
@Composable
fun AgnizAmbientAuraBackdrop(
    modifier: Modifier = Modifier,
    accentColor: Color = Color.White,
    secondaryColor: Color = Color.White,
    enabled: Boolean = Settings.shared.liquidGlassEnabled,
    content: @Composable BoxScope.() -> Unit,
) {
    val isLight = MaterialTheme.colorScheme.surface.luminance() >= 0.5f
    val primaryAlpha = if (isLight) 0.32f else 0.10f
    val secondaryAlpha = if (isLight) 0.22f else 0.06f

    Box(
        modifier =
            modifier.then(
                if (!enabled) {
                    Modifier
                } else {
                    Modifier.drawWithCache {
                        val primaryCenter = Offset(size.width * 0.18f, size.height * 0.08f)
                        val primaryRadius = (maxOf(size.width, size.height) * 0.65f).coerceAtLeast(1f)
                        val primaryBrush =
                            Brush.radialGradient(
                                colors =
                                    listOf(
                                        accentColor.copy(alpha = primaryAlpha),
                                        Color.Transparent,
                                    ),
                                center = primaryCenter,
                                radius = primaryRadius,
                            )
                        val secondaryCenter = Offset(size.width * 0.86f, size.height * 0.24f)
                        val secondaryRadius = (maxOf(size.width, size.height) * 0.55f).coerceAtLeast(1f)
                        val secondaryBrush =
                            Brush.radialGradient(
                                colors =
                                    listOf(
                                        secondaryColor.copy(alpha = secondaryAlpha),
                                        Color.Transparent,
                                    ),
                                center = secondaryCenter,
                                radius = secondaryRadius,
                            )
                        onDrawBehind {
                            drawCircle(
                                brush = primaryBrush,
                                radius = primaryRadius,
                                center = primaryCenter,
                            )
                            drawCircle(
                                brush = secondaryBrush,
                                radius = secondaryRadius,
                                center = secondaryCenter,
                            )
                        }
                    }
                },
            ),
        content = content,
    )
}
