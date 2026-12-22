/*
 * Agniz Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.agniz.shared.ui.onboarding

import androidx.compose.animation.core.withInfiniteAnimationFrameNanos
import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class OnboardingBackgroundMotif {
    PEARL_ORBIT,
    DATA_STREAMS,
    CELEBRATION_BOKEH,
    SHIELD_RADAR,
    CHIME_RIPPLES,
    LYRIC_WAVES,
    EQUALIZER_PULSE,
    PRISM_HORIZON,
}

fun backgroundMotifForPage(page: OnboardingPage): OnboardingBackgroundMotif =
    when (page) {
        OnboardingPage.WELCOME -> OnboardingBackgroundMotif.PEARL_ORBIT
        OnboardingPage.MIGRATION -> OnboardingBackgroundMotif.DATA_STREAMS
        OnboardingPage.MIGRATION_COMPLETE -> OnboardingBackgroundMotif.CELEBRATION_BOKEH
        OnboardingPage.CRASH_REPORTS -> OnboardingBackgroundMotif.SHIELD_RADAR
        OnboardingPage.NOTIFICATIONS -> OnboardingBackgroundMotif.CHIME_RIPPLES
        OnboardingPage.LANGUAGE_LYRICS -> OnboardingBackgroundMotif.LYRIC_WAVES
        OnboardingPage.PLAYBACK -> OnboardingBackgroundMotif.EQUALIZER_PULSE
        OnboardingPage.FINISH -> OnboardingBackgroundMotif.PRISM_HORIZON
    }

@Composable
fun OnboardingSlideAnimatedBackground(
    page: OnboardingPage,
    paused: Boolean,
    modifier: Modifier = Modifier,
) {
    val motif = remember(page) { backgroundMotifForPage(page) }
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    var phaseSeconds by remember(page) { mutableFloatStateOf(0f) }

    LaunchedEffect(page, paused) {
        if (paused) return@LaunchedEffect
        var lastFrameNanos = 0L
        while (true) {
            withInfiniteAnimationFrameNanos { frameNanos ->
                if (lastFrameNanos != 0L) {
                    val deltaSeconds = ((frameNanos - lastFrameNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    phaseSeconds += deltaSeconds
                }
                lastFrameNanos = frameNanos
            }
        }
    }

    val wavePath = remember { Path() }
    val beamPath = remember { Path() }

    Canvas(modifier = modifier) {
        val t = phaseSeconds
        when (motif) {
            OnboardingBackgroundMotif.PEARL_ORBIT -> drawPearlOrbit(t, isDark)
            OnboardingBackgroundMotif.DATA_STREAMS -> drawDataStreams(t, isDark)
            OnboardingBackgroundMotif.CELEBRATION_BOKEH -> drawCelebrationBokeh(t, isDark)
            OnboardingBackgroundMotif.SHIELD_RADAR -> drawShieldRadar(t, isDark)
            OnboardingBackgroundMotif.CHIME_RIPPLES -> drawChimeRipples(t, isDark)
            OnboardingBackgroundMotif.LYRIC_WAVES -> drawLyricWaves(t, isDark, wavePath)
            OnboardingBackgroundMotif.EQUALIZER_PULSE -> drawEqualizerPulse(t, isDark)
            OnboardingBackgroundMotif.PRISM_HORIZON -> drawPrismHorizon(t, isDark, beamPath)
        }
    }
}

private fun DrawScope.drawPearlOrbit(
    t: Float,
    isDark: Boolean,
) {
    val primaryInk = if (isDark) Color(0xFFF6F7FA) else Color(0xFF1F232B)
    val warmSilver = if (isDark) Color(0xFFE8DFD1) else Color(0xFF7B7366)
    val center1 =
        Offset(
            x = size.width * (0.78f + 0.08f * cos(t * 0.45f)),
            y = size.height * (0.22f + 0.06f * sin(t * 0.38f)),
        )
    val radius1 = (maxOf(size.width, size.height) * 0.56f).coerceAtLeast(1f)
    drawCircle(
        brush =
            Brush.radialGradient(
                colors = listOf(primaryInk.copy(alpha = if (isDark) 0.16f else 0.09f), Color.Transparent),
                center = center1,
                radius = radius1,
            ),
        radius = radius1,
        center = center1,
    )

    val center2 =
        Offset(
            x = size.width * (0.18f + 0.09f * sin(t * 0.35f)),
            y = size.height * (0.78f + 0.07f * cos(t * 0.42f)),
        )
    val radius2 = (maxOf(size.width, size.height) * 0.48f).coerceAtLeast(1f)
    drawCircle(
        brush =
            Brush.radialGradient(
                colors = listOf(warmSilver.copy(alpha = if (isDark) 0.13f else 0.08f), Color.Transparent),
                center = center2,
                radius = radius2,
            ),
        radius = radius2,
        center = center2,
    )

    val orbitOrigin = Offset(size.width * 0.80f, size.height * 0.24f)
    val baseOrbit = minOf(size.width, size.height)
    val ringRadii = listOf(baseOrbit * 0.22f, baseOrbit * 0.36f, baseOrbit * 0.52f)
    ringRadii.forEachIndexed { idx, r ->
        val dashLen = (14f + idx * 8f).dp.toPx()
        val gapLen = (10f + idx * 6f).dp.toPx()
        rotate(degrees = t * (8f + idx * 4.5f) * if (idx % 2 == 0) 1f else -1f, pivot = orbitOrigin) {
            drawCircle(
                color = primaryInk.copy(alpha = if (isDark) 0.13f - idx * 0.025f else 0.09f - idx * 0.015f),
                radius = r,
                center = orbitOrigin,
                style =
                    Stroke(
                        width = (1.5f - idx * 0.2f).dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(dashLen, gapLen), 0f),
                    ),
            )
        }
        val angle = t * (0.55f + idx * 0.22f) * if (idx % 2 == 0) 1f else -1f
        val node =
            Offset(
                x = orbitOrigin.x + cos(angle) * r,
                y = orbitOrigin.y + sin(angle) * r,
            )
        drawCircle(
            color = primaryInk.copy(alpha = if (isDark) 0.38f else 0.24f),
            radius = (4.5f - idx * 0.8f).dp.toPx(),
            center = node,
        )
    }
}

private fun DrawScope.drawDataStreams(
    t: Float,
    isDark: Boolean,
) {
    val jade = if (isDark) Color(0xFF4ADE80) else Color(0xFF0E8F5B)
    val pearl = if (isDark) Color(0xFFF3F4F6) else Color(0xFF20242C)
    val glowCenter =
        Offset(
            x = size.width * (0.5f + 0.16f * sin(t * 0.5f)),
            y = size.height * (0.35f + 0.12f * cos(t * 0.4f)),
        )
    val glowR = (maxOf(size.width, size.height) * 0.62f).coerceAtLeast(1f)
    drawCircle(
        brush =
            Brush.radialGradient(
                colors = listOf(jade.copy(alpha = if (isDark) 0.14f else 0.09f), Color.Transparent),
                center = glowCenter,
                radius = glowR,
            ),
        radius = glowR,
        center = glowCenter,
    )

    // Diagonal upward streaming tracks & nodes
    for (i in 0 until 12) {
        val lane = i / 11f
        val speed = 0.14f + (i % 4) * 0.045f
        val progress = ((t * speed + lane * 1.37f) % 1.4f) - 0.2f
        val baseX = size.width * (0.06f + lane * 0.88f)
        val startY = size.height * (1.1f - progress)
        val endY = startY - size.height * 0.18f
        val endX = baseX + size.width * 0.09f
        val alphaFactor = sin((progress.coerceIn(0f, 1f)) * PI.toFloat()).coerceAtLeast(0f)
        val tint = if (i % 3 == 0) jade else pearl
        drawLine(
            brush =
                Brush.linearGradient(
                    colors = listOf(Color.Transparent, tint.copy(alpha = alphaFactor * if (isDark) 0.24f else 0.15f), Color.Transparent),
                    start = Offset(baseX, startY),
                    end = Offset(endX, endY),
                ),
            start = Offset(baseX, startY),
            end = Offset(endX, endY),
            strokeWidth = (1.6f + (i % 3) * 0.6f).dp.toPx(),
            cap = StrokeCap.Round,
        )
        drawCircle(
            color = tint.copy(alpha = alphaFactor * if (isDark) 0.34f else 0.22f),
            radius = (2.5f + (i % 3)).dp.toPx(),
            center = Offset(endX, endY),
        )
    }
}

private fun DrawScope.drawCelebrationBokeh(
    t: Float,
    isDark: Boolean,
) {
    val gold = if (isDark) Color(0xFFF6D57A) else Color(0xFFB57F16)
    val ivory = if (isDark) Color(0xFFFFF8E8) else Color(0xFF473E2E)
    val origin = Offset(size.width * 0.5f, size.height * 0.26f)
    val maxR = maxOf(size.width, size.height) * 0.55f

    drawCircle(
        brush =
            Brush.radialGradient(
                colors = listOf(gold.copy(alpha = if (isDark) 0.18f else 0.12f), Color.Transparent),
                center = origin,
                radius = maxR,
            ),
        radius = maxR,
        center = origin,
    )

    // Expanding celebration rings
    for (ring in 0 until 3) {
        val phase = ((t * 0.28f + ring / 3f) % 1f)
        val radius = maxR * (0.12f + phase * 0.85f)
        val alpha = (1f - phase) * if (isDark) 0.24f else 0.16f
        drawCircle(
            color = gold.copy(alpha = alpha),
            radius = radius,
            center = origin,
            style = Stroke(width = 1.6.dp.toPx()),
        )
    }

    // Floating rising champagne bokeh orbs
    for (i in 0 until 16) {
        val seed = i * 0.618f
        val yCycle = ((t * (0.07f + (i % 4) * 0.025f) + seed) % 1.2f)
        val y = size.height * (1.1f - yCycle)
        val baseX = size.width * ((0.11f + (i * 0.17f)) % 0.9f + 0.05f)
        val x = baseX + sin(t * (0.8f + (i % 3) * 0.3f) + i) * 18.dp.toPx()
        val r = (8f + (i % 5) * 6f).dp.toPx()
        val edgeFade = sin((yCycle / 1.2f) * PI.toFloat()).coerceAtLeast(0f)
        val tint = if (i % 2 == 0) gold else ivory
        drawCircle(
            color = tint.copy(alpha = edgeFade * if (isDark) 0.14f else 0.09f),
            radius = r,
            center = Offset(x, y),
        )
    }
}

private fun DrawScope.drawShieldRadar(
    t: Float,
    isDark: Boolean,
) {
    val tealNeutral = if (isDark) Color(0xFFD6ECE6) else Color(0xFF1F5D52)
    val pearl = if (isDark) Color(0xFFFFFFFF) else Color(0xFF232830)
    val radarCenter = Offset(size.width * 0.78f, size.height * 0.25f)
    val baseR = minOf(size.width, size.height)

    drawCircle(
        brush =
            Brush.radialGradient(
                colors = listOf(tealNeutral.copy(alpha = if (isDark) 0.15f else 0.10f), Color.Transparent),
                center = radarCenter,
                radius = baseR * 0.75f,
            ),
        radius = baseR * 0.75f,
        center = radarCenter,
    )

    // Subtle protective coordinate crosshairs
    val crossAlpha = if (isDark) 0.08f else 0.06f
    drawLine(
        color = pearl.copy(alpha = crossAlpha),
        start = Offset(radarCenter.x - baseR * 0.55f, radarCenter.y),
        end = Offset(radarCenter.x + baseR * 0.55f, radarCenter.y),
        strokeWidth = 1.dp.toPx(),
    )
    drawLine(
        color = pearl.copy(alpha = crossAlpha),
        start = Offset(radarCenter.x, radarCenter.y - baseR * 0.55f),
        end = Offset(radarCenter.x, radarCenter.y + baseR * 0.55f),
        strokeWidth = 1.dp.toPx(),
    )

    // Concentric breathing privacy rings
    val breath = 1f + 0.04f * sin(t * 1.4f)
    for (idx in 1..4) {
        val r = baseR * (0.14f * idx) * breath
        drawCircle(
            color = tealNeutral.copy(alpha = if (isDark) 0.16f - idx * 0.025f else 0.12f - idx * 0.02f),
            radius = r,
            center = radarCenter,
            style = Stroke(width = 1.25.dp.toPx()),
        )
    }

    // Sweeping translucent radar arc
    val sweepSize = baseR * 0.92f
    rotate(degrees = (t * 38f) % 360f, pivot = radarCenter) {
        drawArc(
            brush =
                Brush.sweepGradient(
                    0.0f to Color.Transparent,
                    0.22f to tealNeutral.copy(alpha = if (isDark) 0.16f else 0.11f),
                    0.25f to Color.Transparent,
                    center = radarCenter,
                ),
            startAngle = 0f,
            sweepAngle = 90f,
            useCenter = true,
            topLeft = Offset(radarCenter.x - sweepSize / 2f, radarCenter.y - sweepSize / 2f),
            size = Size(sweepSize, sweepSize),
        )
    }
}

private fun DrawScope.drawChimeRipples(
    t: Float,
    isDark: Boolean,
) {
    val rosePearl = if (isDark) Color(0xFFF9A8D4) else Color(0xFFB8326A)
    val warmWhite = if (isDark) Color(0xFFFFFFFF) else Color(0xFF282026)
    val origin =
        Offset(
            x = size.width * (0.76f + 0.04f * sin(t * 0.6f)),
            y = size.height * (0.20f + 0.03f * cos(t * 0.5f)),
        )
    val maxR = maxOf(size.width, size.height) * 0.78f

    drawCircle(
        brush =
            Brush.radialGradient(
                colors = listOf(rosePearl.copy(alpha = if (isDark) 0.17f else 0.10f), Color.Transparent),
                center = origin,
                radius = maxR * 0.68f,
            ),
        radius = maxR * 0.68f,
        center = origin,
    )

    for (i in 0 until 5) {
        val progress = (t * 0.32f + i * 0.2f) % 1f
        val r = maxR * (0.06f + progress * 0.92f)
        val fade = (1f - progress)
        val tint = if (i % 2 == 0) rosePearl else warmWhite
        drawCircle(
            color = tint.copy(alpha = fade * fade * if (isDark) 0.28f else 0.18f),
            radius = r,
            center = origin,
            style = Stroke(width = (2.4f - progress * 1.2f).coerceAtLeast(0.8f).dp.toPx()),
        )
    }

    val pulse = 1f + 0.15f * sin(t * 2.2f)
    drawCircle(
        color = rosePearl.copy(alpha = if (isDark) 0.28f else 0.18f),
        radius = 10.dp.toPx() * pulse,
        center = origin,
    )
}

private fun DrawScope.drawLyricWaves(
    t: Float,
    isDark: Boolean,
    wavePath: Path,
) {
    val amethyst = if (isDark) Color(0xFFC4B5FD) else Color(0xFF6D28D9)
    val pearl = if (isDark) Color(0xFFF5F3FF) else Color(0xFF272233)

    val auraCenter = Offset(size.width * 0.22f, size.height * (0.30f + 0.08f * sin(t * 0.4f)))
    val auraR = maxOf(size.width, size.height) * 0.58f
    drawCircle(
        brush =
            Brush.radialGradient(
                colors = listOf(amethyst.copy(alpha = if (isDark) 0.16f else 0.10f), Color.Transparent),
                center = auraCenter,
                radius = auraR,
            ),
        radius = auraR,
        center = auraCenter,
    )

    val ribbonConfigs =
        listOf(
            Triple(0.24f, 18.dp.toPx(), 1.15f),
            Triple(0.46f, 24.dp.toPx(), -0.85f),
            Triple(0.68f, 20.dp.toPx(), 1.40f),
            Triple(0.84f, 14.dp.toPx(), -1.10f),
        )
    val stepPx = 18f
    ribbonConfigs.forEachIndexed { idx, (yFraction, ampPx, speedMul) ->
        wavePath.reset()
        val baseY = size.height * yFraction
        val freq = (2f * PI.toFloat() / size.width.coerceAtLeast(1f)) * (1.3f + idx * 0.25f)
        var x = 0f
        var started = false
        while (x <= size.width + stepPx) {
            val y =
                baseY +
                    sin(x * freq + t * speedMul + idx * 1.1f) * ampPx +
                    cos(x * freq * 0.5f - t * speedMul * 0.7f) * (ampPx * 0.4f)
            if (!started) {
                wavePath.moveTo(x, y)
                started = true
            } else {
                wavePath.lineTo(x, y)
            }
            x += stepPx
        }
        val tint = if (idx % 2 == 0) amethyst else pearl
        drawPath(
            path = wavePath,
            color = tint.copy(alpha = if (isDark) 0.18f - idx * 0.02f else 0.12f - idx * 0.015f),
            style = Stroke(width = (2.2f - idx * 0.25f).dp.toPx(), cap = StrokeCap.Round),
        )
    }
}

private fun DrawScope.drawEqualizerPulse(
    t: Float,
    isDark: Boolean,
) {
    val amber = if (isDark) Color(0xFFFBBF24) else Color(0xFFC2640A)
    val pearl = if (isDark) Color(0xFFF8FAFC) else Color(0xFF1F2329)

    val auraCenter =
        Offset(
            x = size.width * (0.68f + 0.10f * cos(t * 0.5f)),
            y = size.height * 0.22f,
        )
    val auraR = maxOf(size.width, size.height) * 0.55f
    drawCircle(
        brush =
            Brush.radialGradient(
                colors = listOf(amber.copy(alpha = if (isDark) 0.16f else 0.10f), Color.Transparent),
                center = auraCenter,
                radius = auraR,
            ),
        radius = auraR,
        center = auraCenter,
    )

    val barCount = 18
    val slotWidth = size.width / barCount
    val barWidth = (slotWidth * 0.46f).coerceAtMost(14.dp.toPx())
    val maxBarHeight = size.height * 0.28f
    val cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)

    for (i in 0 until barCount) {
        val level =
            0.25f +
                0.38f * ((sin(t * 2.4f + i * 0.55f) + 1f) * 0.5f) +
                0.37f * ((cos(t * 1.65f - i * 0.9f) + 1f) * 0.5f)
        val barH = maxBarHeight * level.coerceIn(0.18f, 1f)
        val left = i * slotWidth + (slotWidth - barWidth) * 0.5f
        val top = size.height - barH
        val tint = if (i % 3 == 0) amber else pearl
        drawRoundRect(
            brush =
                Brush.verticalGradient(
                    colors = listOf(tint.copy(alpha = if (isDark) 0.20f else 0.13f), Color.Transparent),
                    startY = top,
                    endY = size.height,
                ),
            topLeft = Offset(left, top),
            size = Size(barWidth, barH),
            cornerRadius = cornerRadius,
        )
    }
}

private fun DrawScope.drawPrismHorizon(
    t: Float,
    isDark: Boolean,
    beamPath: Path,
) {
    val champagne = if (isDark) Color(0xFFF3E5C8) else Color(0xFF7D6B4A)
    val pureWhite = if (isDark) Color(0xFFFFFFFF) else Color(0xFF1E222A)

    // Diagonal sweeping prism light shafts
    for (i in 0 until 4) {
        val progress = ((t * (0.09f + i * 0.025f) + i * 0.27f) % 1.5f) - 0.25f
        val topX = size.width * (progress + 0.18f)
        val botX = size.width * (progress - 0.22f)
        val widthPx = size.width * (0.10f + i * 0.03f)
        val fade = sin((progress.coerceIn(0f, 1f)) * PI.toFloat()).coerceAtLeast(0f)
        beamPath.reset()
        beamPath.moveTo(topX, 0f)
        beamPath.lineTo(topX + widthPx, 0f)
        beamPath.lineTo(botX + widthPx, size.height)
        beamPath.lineTo(botX, size.height)
        beamPath.close()
        val tint = if (i % 2 == 0) pureWhite else champagne
        drawPath(
            path = beamPath,
            brush =
                Brush.verticalGradient(
                    colors =
                        listOf(
                            Color.Transparent,
                            tint.copy(alpha = fade * if (isDark) 0.09f else 0.06f),
                            Color.Transparent,
                        ),
                ),
        )
    }

    // Breathing horizon glow
    val pulse = 1f + 0.07f * sin(t * 1.1f)
    val horizonCenter = Offset(size.width * 0.5f, size.height * 0.94f)
    val horizonR = maxOf(size.width, size.height) * 0.58f * pulse
    drawCircle(
        brush =
            Brush.radialGradient(
                colors =
                    listOf(
                        pureWhite.copy(alpha = if (isDark) 0.18f else 0.10f),
                        champagne.copy(alpha = if (isDark) 0.08f else 0.05f),
                        Color.Transparent,
                    ),
                center = horizonCenter,
                radius = horizonR,
            ),
        radius = horizonR,
        center = horizonCenter,
    )
}
