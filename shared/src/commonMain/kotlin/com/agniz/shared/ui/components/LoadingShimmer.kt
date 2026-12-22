/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.agniz.shared.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import com.agniz.shared.ui.navigation.LocalContentObscured
import com.agniz.shared.ui.navigation.LocalRootContentActive
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

private const val ENTRANCE_STAGGER_MS = 25L
private const val ENTRANCE_MAX_STAGGER_INDEX = 4

@Composable
fun Modifier.loadingShimmer(): Modifier {
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    val animate = lifecycleState == Lifecycle.State.RESUMED && LocalRootContentActive.current && !LocalContentObscured.current
    if (!animate) return this
    val transition = rememberInfiniteTransition(label = "loadingPulse")
    val pulseAlpha by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0.58f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "loadingPulseAlpha",
    )
    return graphicsLayer { alpha = pulseAlpha }
}

@Composable
fun Modifier.expressiveEntrance(index: Int = 0): Modifier {
    val progress = remember { Animatable(0f) }
    val entranceSpec = remember { tween<Float>(durationMillis = 180, easing = FastOutSlowInEasing) }
    LaunchedEffect(Unit) {
        val clampedIndex = index.coerceIn(0, ENTRANCE_MAX_STAGGER_INDEX)
        if (clampedIndex > 0) {
            delay((clampedIndex * ENTRANCE_STAGGER_MS).milliseconds)
        }
        progress.animateTo(1f, entranceSpec)
    }
    val rise = 10.dp
    return graphicsLayer {
        val value = progress.value
        alpha = value.coerceIn(0f, 1f)
        translationY = (1f - value) * rise.toPx()
    }
}
