/*
 * Agniz Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.agniz.shared.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

private val AgnizBarWeights = floatArrayOf(0.56f, 0.88f, 1.0f, 0.88f, 0.56f)
private val AgnizBarPhaseOffsets = floatArrayOf(0.0f, 0.62f, 1.24f, 1.86f, 2.48f)

/**
 * Compact 5-bar symmetrical acoustic wave loader inspired by Agniz's splash waveform.
 * Suitable for inline buttons, mini players, and play/pause loading states.
 */
@Composable
fun AgnizWaveLoader(
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    animate: Boolean = true,
    contentDescriptionText: String? = null,
) {
    val isLightSurface = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val resolvedColor = if (color != Color.Unspecified) {
        color
    } else {
        if (isLightSurface) Color(0xFF14161C) else Color.White
    }

    val phase = if (animate) {
        val transition = rememberInfiniteTransition(label = "agniz_wave_loader")
        val value by transition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1050, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "agniz_wave_phase",
        )
        value
    } else {
        0.9f
    }

    val semanticsModifier = if (contentDescriptionText != null) {
        modifier.semantics {
            contentDescription = contentDescriptionText
            liveRegion = LiveRegionMode.Polite
        }
    } else {
        modifier
    }

    Canvas(modifier = semanticsModifier.size(24.dp)) {
        val count = AgnizBarWeights.size
        val barWidth = (size.width / (count * 2f - 0.8f)).coerceAtLeast(1.8.dp.toPx())
        val totalBarsWidth = count * barWidth
        val gap = if (count > 1) (size.width - totalBarsWidth) / (count - 1) else 0f
        val maxBarHeight = size.height * 0.86f
        val minBarHeight = (size.height * 0.24f).coerceAtLeast(barWidth)
        val centerY = size.height / 2f
        val corner = CornerRadius(barWidth / 2f, barWidth / 2f)

        for (i in 0 until count) {
            val wave = if (animate) {
                (sin(phase - AgnizBarPhaseOffsets[i]) + 1f) * 0.5f
            } else {
                0.7f
            }
            val height = (minBarHeight + (maxBarHeight - minBarHeight) * wave * AgnizBarWeights[i])
                .coerceIn(minBarHeight, maxBarHeight)
            val left = i * (barWidth + gap)
            val top = centerY - height / 2f
            val alpha = 0.58f + 0.42f * wave

            drawRoundRect(
                color = resolvedColor.copy(alpha = alpha * resolvedColor.alpha),
                topLeft = Offset(left, top),
                size = Size(barWidth, height),
                cornerRadius = corner,
            )
        }
    }
}

/**
 * Agniz's signature White Liquid Glass circular orb loader with rotating specular arc
 * and centered 5-bar harmonic acoustic wave. When [progress] is provided, displays a
 * crisp circular liquid-glass progress ring.
 */
@Composable
fun AgnizOrbLoader(
    modifier: Modifier = Modifier,
    containerColor: Color = Color.Unspecified,
    indicatorColor: Color = Color.Unspecified,
    label: String? = null,
    progress: Float? = null,
    animate: Boolean = true,
) {
    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f

    val hasCustomContainer = containerColor != Color.Unspecified
    val resolvedContainer = when {
        hasCustomContainer -> containerColor
        isLight -> Color(0xEBF7F8FB)
        else -> Color(0x22FFFFFF)
    }

    val resolvedIndicator = when {
        indicatorColor != Color.Unspecified -> indicatorColor
        hasCustomContainer -> if (containerColor.luminance() > 0.5f) Color(0xFF14161C) else Color.White
        isLight -> Color(0xFF14161C)
        else -> Color.White
    }

    val rimBrush = Brush.linearGradient(
        colors = if (isLight) {
            listOf(
                Color.White.copy(alpha = 0.95f),
                Color(0xFF14161C).copy(alpha = 0.14f),
                Color.White.copy(alpha = 0.80f),
            )
        } else {
            listOf(
                Color.White.copy(alpha = 0.52f),
                Color.White.copy(alpha = 0.10f),
                Color.White.copy(alpha = 0.34f),
            )
        },
    )

    val sheenBrush = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = if (isLight) 0.55f else 0.16f),
            Color.Transparent,
        ),
    )

    val rotationDeg = if (animate && progress == null) {
        val transition = rememberInfiniteTransition(label = "agniz_orb_rotation")
        val value by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1500, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "agniz_orb_angle",
        )
        value
    } else {
        -90f
    }

    val pulseScale = if (animate && progress == null) {
        val transition = rememberInfiniteTransition(label = "agniz_orb_pulse")
        val value by transition.animateFloat(
            initialValue = 0.97f,
            targetValue = 1.02f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "agniz_orb_scale",
        )
        value
    } else {
        1f
    }

    val semanticsModifier = if (label != null) {
        modifier.semantics {
            contentDescription = label
            liveRegion = LiveRegionMode.Polite
        }
    } else {
        modifier
    }

    BoxWithConstraints(
        modifier = semanticsModifier
            .size(48.dp)
            .graphicsLayer {
                scaleX = pulseScale
                scaleY = pulseScale
            }
            .shadow(
                elevation = if (isLight) 8.dp else 0.dp,
                shape = CircleShape,
                ambientColor = Color.Black.copy(alpha = 0.12f),
                spotColor = Color.Black.copy(alpha = 0.16f),
            )
            .clip(CircleShape)
            .background(resolvedContainer)
            .background(sheenBrush)
            .border(width = 1.dp, brush = rimBrush, shape = CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        val diameter = minOf(maxWidth, maxHeight)
        val innerPadding = (diameter * 0.065f).coerceAtLeast(1.5.dp)
        val waveSize = (diameter * 0.44f).coerceAtLeast(10.dp)
        val strokeScale = (diameter.value / 48f).coerceIn(0.45f, 1.35f)

        if (progress != null) {
            val clamped = progress.coerceIn(0f, 1f)
            Canvas(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                val strokeWidth = (2.6f * strokeScale).dp.toPx()
                val inset = strokeWidth / 2f
                val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                drawArc(
                    color = resolvedIndicator.copy(alpha = 0.16f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                )
                if (clamped > 0f) {
                    drawArc(
                        color = resolvedIndicator,
                        startAngle = -90f,
                        sweepAngle = 360f * clamped,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                    )
                }
            }
            AgnizWaveLoader(
                modifier = Modifier.size(waveSize * 0.9f),
                color = resolvedIndicator.copy(alpha = 0.88f),
                animate = animate && clamped < 1f,
            )
        } else {
            Canvas(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                val strokeWidth = (2.2f * strokeScale).dp.toPx()
                val inset = strokeWidth / 2f
                val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                // Soft static orbital track
                drawArc(
                    color = resolvedIndicator.copy(alpha = 0.12f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                )
                // Luminous orbiting arc
                drawArc(
                    color = resolvedIndicator.copy(alpha = 0.90f),
                    startAngle = rotationDeg,
                    sweepAngle = 104f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                )
                // Subtle counter-arc spark for liquid-glass motion depth
                drawArc(
                    color = resolvedIndicator.copy(alpha = 0.36f),
                    startAngle = rotationDeg + 180f,
                    sweepAngle = 36f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                )
            }
            AgnizWaveLoader(
                modifier = Modifier.size(waveSize),
                color = resolvedIndicator,
                animate = animate,
            )
        }
    }
}

/**
 * Sleek monochrome/liquid-glass precision ring replacing Material's wavy circular indicator.
 */
@Composable
fun AgnizProgressRing(
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    trackColor: Color = Color.Unspecified,
    strokeWidthDp: Float = 3f,
    animate: Boolean = true,
) {
    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val resolvedColor = if (color != Color.Unspecified) {
        color
    } else {
        if (isLight) Color(0xFF14161C) else Color.White
    }
    val resolvedTrack = if (trackColor != Color.Unspecified) {
        trackColor
    } else {
        resolvedColor.copy(alpha = 0.16f)
    }

    val clamped = progress.coerceIn(0f, 1f)
    val glowAlpha = if (animate && clamped in 0.01f..0.99f) {
        val transition = rememberInfiniteTransition(label = "agniz_ring_glow")
        val value by transition.animateFloat(
            initialValue = 0.82f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "agniz_ring_alpha",
        )
        value
    } else {
        1f
    }

    Canvas(modifier = modifier.size(36.dp)) {
        val stroke = strokeWidthDp.dp.toPx()
        val inset = stroke / 2f
        val arcSize = Size(size.width - stroke, size.height - stroke)
        drawArc(
            color = resolvedTrack,
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Round),
        )
        if (clamped > 0f) {
            drawArc(
                color = resolvedColor.copy(alpha = resolvedColor.alpha * glowAlpha),
                startAngle = -90f,
                sweepAngle = 360f * clamped,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
        }
    }
}

/**
 * Floating White Liquid Glass orb used by pull-to-refresh headers across Agniz.
 */
@Composable
fun AgnizRefreshOrb(
    distanceFraction: Float,
    isRefreshing: Boolean,
    modifier: Modifier = Modifier,
) {
    val clamped = distanceFraction.coerceIn(0f, 1.35f)
    val visible = isRefreshing || clamped > 0.05f
    if (!visible) return

    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val resolvedContainer = if (isLight) Color(0xF2FFFFFF) else Color(0x30FFFFFF)
    val resolvedIndicator = if (isLight) Color(0xFF14161C) else Color.White
    val displayScale = if (isRefreshing) 1f else (0.55f + 0.45f * clamped.coerceAtMost(1f))
    val displayAlpha = if (isRefreshing) 1f else (clamped * 1.4f).coerceIn(0f, 1f)
    val pullSweep = (clamped.coerceAtMost(1f) * 320f)
    val pullRotation = -90f + clamped * 160f

    val rimBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = if (isLight) 0.96f else 0.58f),
            resolvedIndicator.copy(alpha = if (isLight) 0.14f else 0.10f),
            Color.White.copy(alpha = if (isLight) 0.85f else 0.36f),
        ),
    )

    Box(
        modifier = modifier
            .padding(top = 12.dp)
            .size(44.dp)
            .graphicsLayer {
                scaleX = displayScale
                scaleY = displayScale
                alpha = displayAlpha
                translationY = if (isRefreshing) 8.dp.toPx() else (abs(clamped).coerceAtMost(1.2f) * 14.dp.toPx())
            }
            .shadow(
                elevation = if (isLight) 10.dp else 4.dp,
                shape = CircleShape,
                ambientColor = Color.Black.copy(alpha = 0.16f),
                spotColor = Color.Black.copy(alpha = 0.22f),
            )
            .clip(CircleShape)
            .background(resolvedContainer)
            .border(width = 1.dp, brush = rimBrush, shape = CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedContent(
            targetState = isRefreshing,
            transitionSpec = {
                (fadeIn(tween(180)) + scaleIn(tween(200), initialScale = 0.82f)) togetherWith
                    (fadeOut(tween(140)) + scaleOut(tween(140), targetScale = 0.82f))
            },
            label = "agniz_refresh_state",
        ) { refreshing ->
            if (refreshing) {
                AgnizOrbLoader(
                    modifier = Modifier.size(44.dp),
                    containerColor = Color.Transparent,
                    indicatorColor = resolvedIndicator,
                    label = "Refreshing",
                )
            } else {
                Canvas(modifier = Modifier.fillMaxSize().padding(5.dp)) {
                    val stroke = 2.4.dp.toPx()
                    val inset = stroke / 2f
                    val arcSize = Size(size.width - stroke, size.height - stroke)
                    drawArc(
                        color = resolvedIndicator.copy(alpha = 0.14f),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Round),
                    )
                    drawArc(
                        color = resolvedIndicator,
                        startAngle = pullRotation,
                        sweepAngle = pullSweep,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Round),
                    )
                }
            }
        }
    }
}
