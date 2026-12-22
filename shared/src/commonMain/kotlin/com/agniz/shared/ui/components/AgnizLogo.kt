/*
 * Agniz Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.agniz.shared.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.agniz.shared.ui.theme.DefaultThemeColor
import com.agniz.shared.ui.theme.rememberAgnizGlassTokens

/**
 * Normalized 100x100 coordinates for the Agniz "an" interlocking ligature emblem.
 * Split into the 'a' upper swoosh, 'n' arch, lower 'a' bowl, and inner 'a' counter hole
 * so the mark renders cleanly with PathFillType.EvenOdd and animates fluidly.
 */
private val AN_UPPER_SWOOSH_POINTS =
    floatArrayOf(
        24.86f, 31.66f, 37.95f, 31.66f, 38.13f, 31.92f, 39.28f, 31.93f, 39.45f, 32.19f,
        40.34f, 32.19f, 40.49f, 32.44f, 41.70f, 32.73f, 41.82f, 32.97f, 42.49f, 33.00f,
        42.62f, 33.24f, 43.58f, 33.54f, 43.95f, 34.04f, 44.91f, 34.34f, 45.28f, 34.84f,
        45.71f, 34.87f, 47.12f, 36.42f, 47.55f, 36.46f, 48.11f, 37.02f, 48.16f, 37.46f,
        50.77f, 40.21f, 50.82f, 40.65f, 51.84f, 41.54f, 51.89f, 41.98f, 52.90f, 42.86f,
        52.95f, 43.31f, 54.23f, 44.46f, 54.28f, 44.91f, 55.29f, 45.79f, 55.34f, 46.24f,
        56.62f, 47.38f, 56.67f, 47.83f, 57.95f, 48.98f, 58.00f, 49.43f, 59.28f, 50.57f,
        59.33f, 51.02f, 60.34f, 51.90f, 60.39f, 52.35f, 61.67f, 53.50f, 61.72f, 53.95f,
        62.73f, 54.83f, 62.78f, 55.27f, 64.06f, 56.42f, 64.11f, 56.87f, 65.39f, 58.02f,
        65.44f, 58.46f, 66.72f, 59.61f, 66.77f, 60.06f, 68.05f, 61.21f, 68.10f, 61.65f,
        69.38f, 62.80f, 69.43f, 63.25f, 70.71f, 64.40f, 70.76f, 64.84f, 73.70f, 67.79f,
        74.15f, 67.84f, 74.19f, 68.25f, 73.99f, 68.33f, 73.81f, 68.08f, 65.24f, 68.07f,
        65.06f, 67.81f, 63.35f, 67.53f, 63.23f, 67.29f, 61.23f, 66.47f, 60.86f, 65.97f,
        60.41f, 65.92f, 59.79f, 65.18f, 59.45f, 65.15f, 56.94f, 62.72f, 56.89f, 62.27f,
        55.61f, 61.12f, 55.56f, 60.67f, 52.95f, 57.93f, 52.90f, 57.48f, 51.89f, 56.60f,
        51.84f, 56.16f, 50.56f, 55.01f, 50.51f, 54.56f, 47.90f, 51.82f, 47.85f, 51.37f,
        46.84f, 50.49f, 46.79f, 50.04f, 45.51f, 48.90f, 45.46f, 48.45f, 44.18f, 47.30f,
        44.13f, 46.85f, 42.85f, 45.71f, 42.80f, 45.26f, 41.52f, 44.11f, 41.47f, 43.66f,
        39.59f, 41.78f, 39.16f, 41.75f, 38.79f, 41.25f, 37.83f, 40.95f, 37.71f, 40.71f,
        36.80f, 40.69f, 36.59f, 40.43f, 20.08f, 40.43f, 19.85f, 40.70f, 17.95f, 40.70f,
        17.75f, 40.96f, 16.59f, 40.97f, 16.42f, 41.22f, 15.77f, 41.24f, 15.62f, 41.49f,
        14.97f, 41.51f, 14.32f, 42.01f, 13.64f, 42.04f, 13.27f, 42.53f, 12.29f, 42.85f,
        11.68f, 43.60f, 11.25f, 43.63f, 10.88f, 44.13f, 10.68f, 44.11f, 10.67f, 43.42f,
        10.91f, 43.29f, 12.01f, 40.74f, 12.51f, 40.37f, 12.81f, 39.41f, 13.56f, 38.79f,
        13.61f, 38.35f, 16.55f, 35.40f, 17.00f, 35.35f, 17.61f, 34.61f, 18.06f, 34.56f,
        18.43f, 34.06f, 18.84f, 34.04f, 18.96f, 33.80f, 20.96f, 32.97f, 21.09f, 32.73f,
        21.76f, 32.71f, 21.89f, 32.47f, 22.53f, 32.45f, 22.68f, 32.20f, 23.33f, 32.19f,
        23.50f, 31.93f, 24.66f, 31.92f,
    )

private val AN_RIGHT_ARCH_POINTS =
    floatArrayOf(
        67.93f, 31.66f, 76.73f, 31.66f, 76.94f, 31.92f, 78.36f, 31.93f, 78.53f, 32.19f,
        80.24f, 32.47f, 80.90f, 32.97f, 81.57f, 33.00f, 81.70f, 33.24f, 83.70f, 34.06f,
        84.86f, 35.09f, 85.31f, 35.14f, 86.19f, 36.15f, 86.64f, 36.20f, 87.99f, 37.55f,
        88.04f, 38.00f, 89.05f, 38.88f, 89.10f, 39.33f, 89.58f, 39.67f, 90.68f, 42.23f,
        90.92f, 42.35f, 90.94f, 43.00f, 91.19f, 43.15f, 91.21f, 43.80f, 91.46f, 43.97f,
        91.47f, 44.86f, 91.73f, 45.04f, 91.74f, 46.46f, 92.00f, 46.66f, 91.96f, 68.05f,
        82.46f, 68.03f, 82.43f, 54.14f, 82.43f, 46.93f, 82.17f, 46.72f, 82.15f, 46.07f,
        81.90f, 45.93f, 81.89f, 45.28f, 81.65f, 45.15f, 81.34f, 44.19f, 80.59f, 43.58f,
        80.54f, 43.13f, 80.00f, 42.58f, 79.55f, 42.53f, 78.93f, 41.78f, 78.51f, 41.75f,
        78.14f, 41.25f, 77.18f, 40.95f, 77.05f, 40.71f, 76.14f, 40.69f, 75.93f, 40.43f,
        74.54f, 40.43f, 74.34f, 40.16f, 70.32f, 40.16f, 70.12f, 40.43f, 68.43f, 40.43f,
        68.28f, 40.68f, 67.61f, 40.71f, 67.48f, 40.95f, 65.99f, 41.52f, 63.32f, 43.93f,
        63.27f, 44.38f, 62.77f, 44.75f, 62.75f, 45.15f, 62.23f, 45.83f, 62.22f, 46.48f,
        61.97f, 46.63f, 61.95f, 47.28f, 61.70f, 47.43f, 61.58f, 50.27f, 60.66f, 49.43f,
        60.61f, 48.98f, 59.33f, 47.83f, 59.28f, 47.38f, 58.00f, 46.24f, 57.95f, 45.79f,
        56.67f, 44.64f, 56.62f, 44.19f, 55.61f, 43.31f, 55.56f, 42.86f, 54.54f, 41.98f,
        54.52f, 41.32f, 54.77f, 41.17f, 54.80f, 40.76f, 55.56f, 40.12f, 55.59f, 39.70f,
        56.09f, 39.33f, 56.14f, 38.88f, 57.15f, 38.00f, 57.20f, 37.55f, 59.08f, 35.67f,
        59.53f, 35.62f, 60.14f, 34.87f, 60.59f, 34.82f, 61.74f, 33.81f, 63.76f, 32.97f,
        63.89f, 32.73f, 64.53f, 32.72f, 64.68f, 32.47f, 65.33f, 32.45f, 65.50f, 32.19f,
        66.39f, 32.19f, 66.57f, 31.93f, 67.72f, 31.92f,
    )

private val AN_LOWER_BOWL_POINTS =
    floatArrayOf(
        19.55f, 44.95f, 39.30f, 44.96f, 40.67f, 46.32f, 40.72f, 46.77f, 41.73f, 47.65f,
        41.78f, 48.10f, 43.06f, 49.24f, 43.11f, 49.69f, 44.39f, 50.84f, 44.44f, 51.29f,
        45.46f, 52.17f, 45.51f, 52.62f, 46.79f, 53.76f, 46.84f, 54.21f, 48.38f, 55.62f,
        48.43f, 56.07f, 48.93f, 56.47f, 48.65f, 57.14f, 47.63f, 58.02f, 47.58f, 58.46f,
        46.57f, 59.35f, 46.52f, 59.79f, 44.71f, 61.47f, 44.67f, 61.90f, 44.11f, 62.47f,
        43.66f, 62.52f, 41.98f, 64.33f, 41.54f, 64.38f, 40.92f, 65.13f, 40.47f, 65.18f,
        40.12f, 65.66f, 37.57f, 66.76f, 37.44f, 67.00f, 36.80f, 67.02f, 36.65f, 67.27f,
        36.33f, 67.28f, 36.09f, 67.54f, 35.18f, 67.56f, 35.03f, 67.81f, 34.11f, 67.82f,
        33.96f, 68.07f, 32.28f, 68.08f, 32.07f, 68.34f, 18.22f, 68.34f, 18.01f, 68.08f,
        16.59f, 68.07f, 16.44f, 67.82f, 15.80f, 67.81f, 15.65f, 67.56f, 15.00f, 67.54f,
        14.85f, 67.29f, 13.64f, 67.00f, 12.48f, 65.97f, 12.03f, 65.92f, 10.15f, 64.05f,
        10.11f, 63.62f, 9.62f, 63.25f, 8.79f, 61.23f, 8.54f, 61.10f, 8.53f, 60.45f,
        8.27f, 60.28f, 8.26f, 59.13f, 8.00f, 58.92f, 8.00f, 55.96f, 8.26f, 55.76f,
        8.27f, 54.61f, 8.53f, 54.43f, 8.54f, 53.78f, 8.79f, 53.66f, 8.81f, 52.99f,
        9.05f, 52.86f, 9.35f, 51.90f, 9.85f, 51.53f, 9.89f, 51.10f, 10.37f, 50.76f,
        10.42f, 50.31f, 13.09f, 47.63f, 13.52f, 47.60f, 13.89f, 47.10f, 16.44f, 46.00f,
        16.57f, 45.76f, 17.22f, 45.74f, 17.37f, 45.49f, 18.01f, 45.48f, 18.19f, 45.22f,
        19.34f, 45.21f,
    )

private val AN_INNER_HOLE_POINTS =
    floatArrayOf(
        22.50f, 51.86f, 22.27f, 52.12f, 21.35f, 52.14f, 21.23f, 52.38f, 19.74f, 52.95f,
        18.66f, 54.03f, 18.35f, 54.99f, 18.11f, 55.11f, 18.10f, 56.03f, 17.84f, 56.23f,
        18.11f, 57.89f, 18.35f, 58.04f, 18.39f, 58.46f, 19.49f, 59.56f, 19.90f, 59.58f,
        20.58f, 60.10f, 21.49f, 60.11f, 21.67f, 60.37f, 29.42f, 60.37f, 29.62f, 60.11f,
        30.77f, 60.10f, 30.92f, 59.85f, 32.39f, 59.56f, 32.52f, 59.32f, 32.93f, 59.29f,
        33.05f, 59.05f, 34.96f, 58.24f, 35.42f, 57.73f, 35.87f, 57.68f, 36.48f, 56.94f,
        36.93f, 56.89f, 37.81f, 55.87f, 38.26f, 55.82f, 40.94f, 53.15f, 40.99f, 52.70f,
        41.73f, 51.90f,
    )

private fun Path.addClosedContour(
    points: FloatArray,
    matrix: Matrix,
) {
    if (points.size < 2) return
    val contour =
        Path().apply {
            moveTo(points[0], points[1])
            var index = 2
            while (index + 1 < points.size) {
                lineTo(points[index], points[index + 1])
                index += 2
            }
            close()
            transform(matrix)
        }
    addPath(contour)
}

/**
 * Geometric interlocking "an" ligature emblem for Agniz on a normalized 100x100 grid.
 */
@Composable
fun AgnizLogoMark(
    modifier: Modifier = Modifier,
    primaryColor: Color = MaterialTheme.colorScheme.onSurface,
    accentColor: Color = DefaultThemeColor,
    strokeRatio: Float = 0.03f,
    contentDescription: String? = null,
) {
    AnimatedAgnizLogo(
        progress = 1f,
        modifier = modifier,
        primaryColor = primaryColor,
        accentColor = accentColor,
        strokeRatio = strokeRatio,
        contentDescription = contentDescription,
    )
}

/**
 * Smooth multi-stage reveal for the Agniz "an" ligature logo:
 * 1) Luminous outline trace around both interlocking glyphs
 * 2) Staggered Liquid Glass fill bloom ('a' swoosh & bowl -> 'n' arch)
 * 3) Crisp diagonal Liquid Glass specular sheen sweep across the settled mark
 */
@Composable
fun AnimatedAgnizLogo(
    progress: Float,
    modifier: Modifier = Modifier,
    primaryColor: Color = Color.White,
    accentColor: Color = DefaultThemeColor,
    strokeRatio: Float = 0.03f,
    showSoftGlow: Boolean = false,
    contentDescription: String? = null,
) {
    val clampedProgress = progress.coerceIn(0f, 1f)
    val semanticsModifier =
        if (contentDescription != null) {
            Modifier.semantics { this.contentDescription = contentDescription }
        } else {
            Modifier
        }

    Canvas(
        modifier =
            modifier
                .then(semanticsModifier)
                .drawWithCache {
                    val scale = minOf(size.width, size.height) / 100f
                    val offsetX = (size.width - 100f * scale) * 0.5f
                    val offsetY = (size.height - 100f * scale) * 0.5f
                    val outlinePx = (minOf(size.width, size.height) * strokeRatio).coerceIn(1.5f, 4.5f)

                    val matrix =
                        Matrix().apply {
                            translate(offsetX, offsetY)
                            scale(scale, scale)
                        }

                    val aPath =
                        Path().apply {
                            fillType = PathFillType.EvenOdd
                            addClosedContour(AN_UPPER_SWOOSH_POINTS, matrix)
                            addClosedContour(AN_LOWER_BOWL_POINTS, matrix)
                            addClosedContour(AN_INNER_HOLE_POINTS, matrix)
                        }
                    val nPath =
                        Path().apply {
                            fillType = PathFillType.EvenOdd
                            addClosedContour(AN_RIGHT_ARCH_POINTS, matrix)
                        }
                    val combinedPath =
                        Path().apply {
                            fillType = PathFillType.EvenOdd
                            addPath(aPath)
                            addPath(nPath)
                        }

                    val swooshOutline = Path().apply { addClosedContour(AN_UPPER_SWOOSH_POINTS, matrix) }
                    val bowlOutline = Path().apply { addClosedContour(AN_LOWER_BOWL_POINTS, matrix) }
                    val nOutline = Path().apply { addClosedContour(AN_RIGHT_ARCH_POINTS, matrix) }

                    val swooshMeasure = PathMeasure().apply { setPath(swooshOutline, true) }
                    val bowlMeasure = PathMeasure().apply { setPath(bowlOutline, true) }
                    val nMeasure = PathMeasure().apply { setPath(nOutline, true) }

                    val drawnSwoosh = Path()
                    val drawnBowl = Path()
                    val drawnN = Path()
                    val outlineStroke = Stroke(width = outlinePx, cap = StrokeCap.Round, join = StrokeJoin.Round)

                    val glowRadius = (minOf(size.width, size.height) * 0.56f).coerceAtLeast(1f)
                    val glowBrush =
                        Brush.radialGradient(
                            colors = listOf(accentColor.copy(alpha = 0.30f), Color.Transparent),
                            center = Offset(size.width * 0.5f, size.height * 0.5f),
                            radius = glowRadius,
                        )

                    onDrawBehind {
                        if (showSoftGlow && clampedProgress > 0.12f) {
                            val glowAlpha = ((clampedProgress - 0.12f) / 0.88f).coerceIn(0f, 1f)
                            drawCircle(
                                brush = glowBrush,
                                radius = glowRadius,
                                alpha = glowAlpha,
                            )
                        }

                        // Fast path when fully settled
                        if (clampedProgress >= 0.999f) {
                            drawPath(path = combinedPath, color = primaryColor)
                            return@onDrawBehind
                        }

                        // Stage 1: luminous vector edge trace
                        val traceFraction = (clampedProgress / 0.55f).coerceIn(0f, 1f)
                        val traceFade = (1f - ((clampedProgress - 0.50f) / 0.38f).coerceIn(0f, 1f))
                        if (traceFraction > 0f && traceFade > 0.01f) {
                            val swooshLen = swooshMeasure.length
                            val bowlLen = bowlMeasure.length
                            val nLen = nMeasure.length
                            if (swooshLen > 0f) {
                                drawnSwoosh.rewind()
                                swooshMeasure.getSegment(0f, swooshLen * traceFraction, drawnSwoosh, true)
                                drawPath(
                                    path = drawnSwoosh,
                                    color = accentColor.copy(alpha = 0.85f * traceFade),
                                    style = outlineStroke,
                                )
                            }
                            if (bowlLen > 0f) {
                                drawnBowl.rewind()
                                bowlMeasure.getSegment(0f, bowlLen * traceFraction, drawnBowl, true)
                                drawPath(
                                    path = drawnBowl,
                                    color = primaryColor.copy(alpha = 0.80f * traceFade),
                                    style = outlineStroke,
                                )
                            }
                            val nTraceFraction = ((traceFraction - 0.18f) / 0.82f).coerceIn(0f, 1f)
                            if (nTraceFraction > 0f && nLen > 0f) {
                                drawnN.rewind()
                                nMeasure.getSegment(0f, nLen * nTraceFraction, drawnN, true)
                                drawPath(
                                    path = drawnN,
                                    color = accentColor.copy(alpha = 0.90f * traceFade),
                                    style = outlineStroke,
                                )
                            }
                        }

                        // Stage 2: Staggered liquid wipe fill ('a' then 'n')
                        val aReveal = ((clampedProgress - 0.22f) / 0.46f).coerceIn(0f, 1f)
                        if (aReveal > 0f) {
                            val aMaxX = size.width * (0.10f + 0.68f * aReveal)
                            clipRect(left = 0f, top = 0f, right = aMaxX, bottom = size.height) {
                                drawPath(
                                    path = aPath,
                                    color = primaryColor.copy(alpha = (0.35f + 0.65f * aReveal).coerceIn(0f, 1f)),
                                )
                            }
                        }

                        val nReveal = ((clampedProgress - 0.38f) / 0.46f).coerceIn(0f, 1f)
                        if (nReveal > 0f) {
                            val nMinX = size.width * 0.50f
                            val nMaxX = nMinX + (size.width - nMinX) * nReveal
                            clipRect(left = nMinX, top = 0f, right = nMaxX, bottom = size.height) {
                                drawPath(
                                    path = nPath,
                                    color = primaryColor.copy(alpha = (0.35f + 0.65f * nReveal).coerceIn(0f, 1f)),
                                )
                            }
                        }

                        // Stage 3: Traveling diagonal Liquid Glass shimmer across settled mark
                        val sheenProgress = ((clampedProgress - 0.54f) / 0.44f).coerceIn(0f, 1f)
                        if (sheenProgress in 0.01f..0.99f) {
                            val sweepX = size.width * (-0.25f + 1.50f * sheenProgress)
                            val sheenWidth = size.width * 0.32f
                            clipPath(combinedPath) {
                                drawRect(
                                    brush =
                                        Brush.linearGradient(
                                            colors =
                                                listOf(
                                                    Color.Transparent,
                                                    accentColor.copy(alpha = 0.52f),
                                                    Color.White.copy(alpha = 0.72f),
                                                    Color.Transparent,
                                                ),
                                            start = Offset(sweepX - sheenWidth, 0f),
                                            end = Offset(sweepX + sheenWidth, size.height),
                                        ),
                                    topLeft = Offset.Zero,
                                    size = size,
                                    blendMode = BlendMode.SrcOver,
                                )
                            }
                        }
                    }
                },
    ) {
        // Drawing handled in drawWithCache for smooth 60fps performance.
    }
}

/**
 * Self-contained Liquid Glass emblem holding the animated Agniz "an" logo,
 * intended for Setup/Onboarding and Splash headers.
 */
@Composable
fun AgnizAnimatedLogoBadge(
    modifier: Modifier = Modifier,
    size: Dp = 88.dp,
    shape: Shape = RoundedCornerShape(26.dp),
    animateOnMount: Boolean = true,
    replayKey: Any? = Unit,
    animationDurationMs: Int = 820,
    primaryColor: Color = Color.White,
    accentColor: Color = DefaultThemeColor,
    containerColor: Color = Color(0xFF141416),
    contentDescription: String? = "Agniz",
) {
    val progress = remember { Animatable(if (animateOnMount) 0f else 1f) }
    LaunchedEffect(animateOnMount, replayKey) {
        if (animateOnMount) {
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = animationDurationMs, easing = FastOutSlowInEasing),
            )
        } else {
            progress.snapTo(1f)
        }
    }

    val glassTokens = rememberAgnizGlassTokens(tintColor = containerColor, elevated = true)
    val t = progress.value
    val settleScale = if (animateOnMount) 0.90f + 0.10f * t else 1f

    Surface(
        modifier =
            modifier
                .size(size)
                .graphicsLayer {
                    scaleX = settleScale
                    scaleY = settleScale
                },
        shape = shape,
        color = if (glassTokens.enabled) containerColor.copy(alpha = 0.90f) else containerColor,
        border =
            if (glassTokens.enabled) {
                BorderStroke(
                    width = 1.25.dp,
                    brush =
                        Brush.linearGradient(
                            colors =
                                listOf(
                                    Color.White.copy(alpha = 0.50f),
                                    accentColor.copy(alpha = 0.45f),
                                    Color.White.copy(alpha = 0.14f),
                                ),
                        ),
                )
            } else {
                BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
            },
        shadowElevation = if (glassTokens.enabled) 8.dp else 4.dp,
    ) {
        Box(
            modifier = Modifier.fillMaxSize().padding(size * 0.12f),
            contentAlignment = Alignment.Center,
        ) {
            AnimatedAgnizLogo(
                progress = t,
                modifier = Modifier.fillMaxSize(),
                primaryColor = primaryColor,
                accentColor = accentColor,
                showSoftGlow = true,
                contentDescription = contentDescription,
            )
        }
    }
}
