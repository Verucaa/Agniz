/*
 * Agniz Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.agniz.shared.ui.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.agniz.shared.ui.haptics.HapticEvent
import com.agniz.shared.ui.haptics.AgnizHaptics
import com.agniz.shared.ui.haptics.rememberAgnizHaptics
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sign
import kotlin.math.sqrt

@Immutable
data class BubbleJiggleTransform(
    val scaleX: Float,
    val scaleY: Float,
    val tiltDegrees: Float,
)

/**
 * Computes area-preserving squash-and-stretch and tilt for the interactive Liquid Glass
 * navigation bubble when dragged or oscillated across tabs.
 */
fun computeBubbleJiggleTransform(
    velocityPxPerSec: Float,
    wobble: Float,
): BubbleJiggleTransform {
    val speedRatio = (abs(velocityPxPerSec) / 2200f).coerceIn(0f, 1f)
    val stretchFromVelocity = speedRatio * 0.22f
    val rawScaleX = (1f + stretchFromVelocity + wobble * 0.14f).coerceIn(0.82f, 1.30f)
    val volumePreservedScaleY = (1f / sqrt(rawScaleX)) - wobble * 0.09f
    val rawScaleY = volumePreservedScaleY.coerceIn(0.78f, 1.28f)
    val tilt = (velocityPxPerSec / 1800f).coerceIn(-1f, 1f) * 6.5f + wobble * 2.5f
    return BubbleJiggleTransform(
        scaleX = rawScaleX,
        scaleY = rawScaleY,
        tiltDegrees = tilt.coerceIn(-10f, 10f),
    )
}

/**
 * Resolves the index of the tab whose horizontal center is closest to [pointerX].
 * Returns -1 when [tabCentersX] is empty.
 */
fun resolveHoveredTabIndex(
    pointerX: Float,
    tabCentersX: List<Float>,
): Int {
    if (tabCentersX.isEmpty()) return -1
    var bestIndex = 0
    var bestDistance = abs(pointerX - tabCentersX[0])
    for (i in 1 until tabCentersX.size) {
        val distance = abs(pointerX - tabCentersX[i])
        if (distance < bestDistance) {
            bestDistance = distance
            bestIndex = i
        }
    }
    return bestIndex
}

@Immutable
internal data class NavTabBounds(
    val centerX: Float,
    val centerY: Float,
    val widthPx: Float,
    val heightPx: Float,
)

@Stable
internal class LiquidGlassBubbleState<T>(
    private val scope: CoroutineScope,
    private val haptics: AgnizHaptics,
) {
    val tabBounds = mutableStateMapOf<T, NavTabBounds>()

    var containerSize by mutableStateOf(Size.Zero)
    var rootCoordinates by mutableStateOf<LayoutCoordinates?>(null)

    var isActive by mutableStateOf(false)
        private set

    var hoveredKey by mutableStateOf<T?>(null)
        private set

    var isDismissing by mutableStateOf(false)
        private set

    val bubbleX = Animatable(0f)
    val bubbleY = Animatable(0f)
    val appearScale = Animatable(0f)
    val wobble = Animatable(0f)
    var currentVelocityX by mutableFloatStateOf(0f)
        private set
    private var lastVelocitySign = 0f

    fun registerTabBounds(
        key: T,
        coordinates: LayoutCoordinates,
    ) {
        val root = rootCoordinates
        val offset =
            if (root != null && root.isAttached && coordinates.isAttached) {
                root.localPositionOf(coordinates, Offset.Zero)
            } else {
                coordinates.positionInParent()
            }
        val size = coordinates.size
        tabBounds[key] =
            NavTabBounds(
                centerX = offset.x + size.width * 0.5f,
                centerY = offset.y + size.height * 0.5f,
                widthPx = size.width.toFloat(),
                heightPx = size.height.toFloat(),
            )
    }

    fun startAt(
        initialKey: T,
        pointerX: Float,
    ) {
        val bounds = tabBounds[initialKey] ?: return
        isDismissing = false
        isActive = true
        hoveredKey = initialKey
        currentVelocityX = 0f
        lastVelocitySign = 0f
        haptics.perform(HapticEvent.LONG_PRESS)
        scope.launch {
            val startX = (bounds.centerX * 0.7f + pointerX * 0.3f)
            bubbleX.snapTo(startX)
            bubbleY.snapTo(bounds.centerY)
            appearScale.snapTo(0.58f)
            wobble.snapTo(0.55f)
            launch {
                bubbleX.animateTo(
                    targetValue = bounds.centerX,
                    animationSpec = spring(dampingRatio = 0.55f, stiffness = 560f),
                )
            }
            launch {
                appearScale.animateTo(
                    targetValue = 1.06f,
                    animationSpec = spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMedium),
                )
            }
            launch {
                wobble.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(dampingRatio = 0.28f, stiffness = 360f),
                )
            }
        }
    }

    fun updateDrag(
        orderedKeys: List<T>,
        pointerX: Float,
        pointerY: Float,
        velocityX: Float,
    ) {
        if (!isActive || orderedKeys.isEmpty()) return
        val centers = orderedKeys.mapNotNull { tabBounds[it]?.centerX }
        if (centers.size != orderedKeys.size) return

        val firstBounds = tabBounds[orderedKeys.first()] ?: return
        val lastBounds = tabBounds[orderedKeys.last()] ?: return
        val minX = firstBounds.centerX - firstBounds.widthPx * 0.12f
        val maxX = lastBounds.centerX + lastBounds.widthPx * 0.12f
        val clampedX = pointerX.coerceIn(minX, maxX)

        val nearestIdx = resolveHoveredTabIndex(clampedX, centers)
        val newHovered = orderedKeys.getOrNull(nearestIdx)
        val tabChanged = newHovered != null && newHovered != hoveredKey
        if (tabChanged) {
            hoveredKey = newHovered
            haptics.perform(HapticEvent.DRAG_SNAP)
        }

        val velocitySign = if (abs(velocityX) > 220f) sign(velocityX) else 0f
        val directionFlipped = velocitySign != 0f && lastVelocitySign != 0f && velocitySign != lastVelocitySign
        if (velocitySign != 0f) {
            lastVelocitySign = velocitySign
        }
        currentVelocityX = velocityX

        val targetBounds = (newHovered ?: hoveredKey)?.let { tabBounds[it] } ?: firstBounds
        val deltaY = (pointerY - targetBounds.centerY).coerceIn(-48f, 48f) * 0.22f

        scope.launch {
            bubbleX.animateTo(
                targetValue = clampedX,
                animationSpec = spring(dampingRatio = 0.48f, stiffness = 620f),
            )
        }
        scope.launch {
            bubbleY.animateTo(
                targetValue = targetBounds.centerY + deltaY,
                animationSpec = spring(dampingRatio = 0.44f, stiffness = 520f),
            )
        }
        if (tabChanged || directionFlipped) {
            val impulse = if (tabChanged) 0.72f else 0.52f
            scope.launch {
                wobble.snapTo(if (velocitySign != 0f) impulse * velocitySign else impulse)
                wobble.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(dampingRatio = 0.26f, stiffness = 340f),
                )
            }
        }
    }

    fun finish(
        commitSelection: Boolean,
        onSelect: (T) -> Unit,
    ) {
        if (!isActive) return
        val selected = hoveredKey
        currentVelocityX = 0f
        isDismissing = true
        if (commitSelection && selected != null) {
            onSelect(selected)
        }
        scope.launch {
            launch {
                wobble.snapTo(0.45f)
                wobble.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(dampingRatio = 0.30f, stiffness = 420f),
                )
            }
            appearScale.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 160),
            )
            isActive = false
            isDismissing = false
            hoveredKey = null
        }
    }
}

@Composable
internal fun <T> rememberLiquidGlassBubbleState(): LiquidGlassBubbleState<T> {
    val scope = rememberCoroutineScope()
    val haptics = rememberAgnizHaptics()
    return remember(scope, haptics) {
        LiquidGlassBubbleState(scope = scope, haptics = haptics)
    }
}

internal fun <T> Modifier.trackBubbleTabBounds(
    key: T,
    state: LiquidGlassBubbleState<T>,
): Modifier =
    onGloballyPositioned { coordinates ->
        state.registerTabBounds(key, coordinates)
    }

@Composable
internal fun <T> Modifier.liquidGlassNavBubbleGesture(
    state: LiquidGlassBubbleState<T>,
    items: List<AdaptiveNavigationItem<T>>,
    onSelect: (T) -> Unit,
    excludedKeys: Set<T> = emptySet(),
): Modifier {
    val latestItems by rememberUpdatedState(items)
    val latestOnSelect by rememberUpdatedState(onSelect)
    val latestExcluded by rememberUpdatedState(excludedKeys)

    return this
        .onGloballyPositioned { coordinates ->
            state.rootCoordinates = coordinates
            state.containerSize = Size(coordinates.size.width.toFloat(), coordinates.size.height.toFloat())
        }.pointerInput(state) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                val currentItems = latestItems
                if (currentItems.isEmpty()) return@awaitEachGesture

                val orderedKeys = currentItems.map { it.key }
                val startKey =
                    orderedKeys.minByOrNull { key ->
                        val bounds = state.tabBounds[key] ?: return@minByOrNull Float.MAX_VALUE
                        abs(down.position.x - bounds.centerX)
                    } ?: return@awaitEachGesture

                if (startKey in latestExcluded) {
                    val excludedBounds = state.tabBounds[startKey]
                    if (excludedBounds != null &&
                        abs(down.position.x - excludedBounds.centerX) <= excludedBounds.widthPx * 0.55f
                    ) {
                        return@awaitEachGesture
                    }
                }

                val longPressTimeout = viewConfiguration.longPressTimeoutMillis
                val touchSlop = viewConfiguration.touchSlop
                var downPosition = down.position
                var activated = false
                var abortedBeforeLongPress = false

                withTimeoutOrNull(longPressTimeout) {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val change = event.changes.firstOrNull { it.id == down.id } ?: event.changes.firstOrNull()
                        if (change == null || !change.pressed) {
                            abortedBeforeLongPress = true
                            break
                        }
                        downPosition = change.position
                        val delta = downPosition - down.position
                        if (delta.getDistance() > touchSlop) {
                            abortedBeforeLongPress = true
                            break
                        }
                    }
                } ?: run {
                    activated = !abortedBeforeLongPress
                }

                if (!activated) return@awaitEachGesture

                state.startAt(initialKey = startKey, pointerX = downPosition.x)
                val velocityTracker = VelocityTracker()
                velocityTracker.addPosition(down.uptimeMillis, downPosition)

                var committed = true
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    val change = event.changes.firstOrNull { it.id == down.id } ?: event.changes.firstOrNull()
                    if (change == null) {
                        committed = false
                        break
                    }
                    if (!change.pressed) {
                        change.consume()
                        break
                    }
                    velocityTracker.addPosition(change.uptimeMillis, change.position)
                    val velocityX = velocityTracker.calculateVelocity().x
                    if (change.positionChange() != Offset.Zero || abs(velocityX) > 10f) {
                        state.updateDrag(
                            orderedKeys = orderedKeys,
                            pointerX = change.position.x,
                            pointerY = change.position.y,
                            velocityX = velocityX,
                        )
                    }
                    change.consume()
                }
                state.finish(commitSelection = committed, onSelect = latestOnSelect)
            }
        }
}

@Composable
internal fun <T> LiquidGlassBubbleOverlay(
    state: LiquidGlassBubbleState<T>,
    items: List<AdaptiveNavigationItem<T>>,
    showLabel: Boolean = true,
    bubbleHeight: Dp = 54.dp,
    modifier: Modifier = Modifier,
) {
    val activeKey = state.hoveredKey
    val activeItem = items.firstOrNull { it.key == activeKey }
    if (!state.isActive || activeItem == null) return

    val density = LocalDensity.current
    val bounds = state.tabBounds[activeItem.key]
    val targetBubbleWidthDp =
        with(density) {
            val measuredW = bounds?.widthPx ?: 84.dp.toPx()
            val minWidth = if (showLabel) 104.dp else 72.dp
            val maxWidth = if (showLabel) 148.dp else 88.dp
            (measuredW + 18.dp.toPx()).toDp().coerceIn(minWidth, maxWidth)
        }
    val bubbleWidthDp by animateDpAsState(
        targetValue = targetBubbleWidthDp,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 520f),
        label = "liquidGlassBubbleWidth",
    )
    val bubbleWidthPx = with(density) { bubbleWidthDp.toPx() }
    val bubbleHeightPx = with(density) { bubbleHeight.toPx() }

    val jiggle =
        computeBubbleJiggleTransform(
            velocityPxPerSec = state.currentVelocityX,
            wobble = state.wobble.value,
        )
    val scale = state.appearScale.value.coerceAtLeast(0.01f)
    val primaryColor = MaterialTheme.colorScheme.primary

    Box(
        modifier =
            modifier
                .zIndex(12f)
                .offset {
                    IntOffset(
                        x = (state.bubbleX.value - bubbleWidthPx * 0.5f).roundToInt(),
                        y = (state.bubbleY.value - bubbleHeightPx * 0.5f - 6.dp.toPx()).roundToInt(),
                    )
                }.size(width = bubbleWidthDp, height = bubbleHeight)
                .graphicsLayer {
                    scaleX = scale * jiggle.scaleX
                    scaleY = scale * jiggle.scaleY
                    rotationZ = jiggle.tiltDegrees
                    alpha = scale.coerceIn(0f, 1f)
                },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val corner = size.height * 0.5f
            val cornerRadius = CornerRadius(corner, corner)

            // Soft white liquid halo beneath the lens droplet
            drawRoundRect(
                brush =
                    Brush.radialGradient(
                        colors =
                            listOf(
                                Color.White.copy(alpha = 0.42f),
                                Color.White.copy(alpha = 0.16f),
                                Color.Transparent,
                            ),
                        center = Offset(size.width * 0.5f, size.height * 0.55f),
                        radius = size.width * 0.72f,
                    ),
                topLeft = Offset(-size.width * 0.08f, -size.height * 0.10f),
                size = Size(size.width * 1.16f, size.height * 1.24f),
                cornerRadius = CornerRadius(corner * 1.2f, corner * 1.2f),
            )

            // Frosted translucent white optical droplet body
            drawRoundRect(
                brush =
                    Brush.verticalGradient(
                        colors =
                            listOf(
                                Color.White.copy(alpha = 0.44f),
                                Color.White.copy(alpha = 0.24f),
                                Color(0xFF161618).copy(alpha = 0.46f),
                            ),
                    ),
                cornerRadius = cornerRadius,
            )

            // Upper specular meniscus lens glint
            drawRoundRect(
                brush =
                    Brush.verticalGradient(
                        colors =
                            listOf(
                                Color.White.copy(alpha = 0.72f),
                                Color.White.copy(alpha = 0.18f),
                                Color.Transparent,
                            ),
                        startY = 0f,
                        endY = size.height * 0.54f,
                    ),
                topLeft = Offset(3.dp.toPx(), 2.dp.toPx()),
                size = Size((size.width - 6.dp.toPx()).coerceAtLeast(1f), size.height * 0.48f),
                cornerRadius = CornerRadius(corner * 0.85f, corner * 0.85f),
            )

            // Crisp White Liquid Glass rim highlight
            drawRoundRect(
                brush =
                    Brush.linearGradient(
                        colors =
                            listOf(
                                Color.White.copy(alpha = 0.96f),
                                Color.White.copy(alpha = 0.68f),
                                Color.White.copy(alpha = 0.34f),
                                Color.White.copy(alpha = 0.84f),
                            ),
                    ),
                cornerRadius = cornerRadius,
                style = Stroke(width = 1.5.dp.toPx()),
            )
        }

        AnimatedContent(
            targetState = activeItem,
            transitionSpec = {
                (fadeIn(tween(110)) + scaleIn(initialScale = 0.86f, animationSpec = tween(130))) togetherWith
                    (fadeOut(tween(90)) + scaleOut(targetScale = 0.86f, animationSpec = tween(90)))
            },
            contentKey = { it.key },
            label = "liquidGlassBubbleContent",
            modifier = Modifier.clip(CircleShape).padding(horizontal = 12.dp),
        ) { item ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Icon(
                    imageVector = item.selectedIcon,
                    contentDescription = item.label,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp),
                )
                if (showLabel) {
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = item.label,
                        color = Color.White,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
