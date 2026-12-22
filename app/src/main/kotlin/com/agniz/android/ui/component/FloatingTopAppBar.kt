/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package com.agniz.android.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.captionBar
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.agniz.shared.ui.theme.rememberAgnizGlassTokens

private val FloatingBarElementSize = 48.dp
private val FloatingBarElementShadow = 2.dp

/** Modifier that makes any 48dp action (such as the account button) look like a floating circle. */
@Composable
fun Modifier.floatingBarCircle(): Modifier {
    val glassTokens = rememberAgnizGlassTokens(elevated = true)
    return this
        .size(FloatingBarElementSize)
        .shadow(if (glassTokens.enabled) 3.dp else FloatingBarElementShadow, CircleShape)
        .background(
            if (glassTokens.enabled) glassTokens.elevatedContainerColor else MaterialTheme.colorScheme.surfaceContainerHigh,
            CircleShape,
        ).then(
            if (glassTokens.enabled) {
                Modifier.border(1.dp, glassTokens.borderBrush, CircleShape)
            } else {
                Modifier
            },
        )
}

/**
 * Icon button used by the top bar. Renders as a plain [IconButton] or Liquid Glass white circle
 * in the pinned top bar, and as a separate floating circle in the floating top bar.
 */
@Composable
fun TopBarIconButton(
    onClick: () -> Unit,
    floating: Boolean,
    modifier: Modifier = Modifier,
    liquidGlassWhite: Boolean = false,
    content: @Composable () -> Unit,
) {
    if (floating) {
        val glassTokens = rememberAgnizGlassTokens(elevated = true)
        FilledTonalIconButton(
            onClick = onClick,
            modifier =
                modifier
                    .size(FloatingBarElementSize)
                    .shadow(if (glassTokens.enabled) 3.dp else FloatingBarElementShadow, CircleShape)
                    .then(
                        if (glassTokens.enabled) {
                            Modifier.border(1.dp, glassTokens.borderBrush, CircleShape)
                        } else {
                            Modifier
                        },
                    ),
            shape = CircleShape,
            colors =
                IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor =
                        if (glassTokens.enabled) {
                            glassTokens.elevatedContainerColor
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            content = content,
        )
    } else if (liquidGlassWhite) {
        IconButton(
            onClick = onClick,
            modifier = modifier,
            shapes = IconButtonDefaults.shapes(),
        ) {
            androidx.compose.foundation.layout.Box(
                modifier =
                    Modifier
                        .size(38.dp)
                        .background(
                            brush =
                                androidx.compose.ui.graphics.Brush.verticalGradient(
                                    colors =
                                        listOf(
                                            androidx.compose.ui.graphics.Color.White.copy(alpha = 0.22f),
                                            androidx.compose.ui.graphics.Color.White.copy(alpha = 0.10f),
                                        ),
                                ),
                            shape = CircleShape,
                        ).border(
                            width = 1.dp,
                            brush =
                                androidx.compose.ui.graphics.Brush.linearGradient(
                                    colors =
                                        listOf(
                                            androidx.compose.ui.graphics.Color.White.copy(alpha = 0.56f),
                                            androidx.compose.ui.graphics.Color.White.copy(alpha = 0.18f),
                                        ),
                                ),
                            shape = CircleShape,
                        ),
                contentAlignment = Alignment.Center,
            ) {
                CompositionLocalProvider(LocalContentColor provides androidx.compose.ui.graphics.Color.White) {
                    content()
                }
            }
        }
    } else {
        IconButton(
            onClick = onClick,
            modifier = modifier,
            shapes = IconButtonDefaults.shapes(),
            content = content,
        )
    }
}

/**
 * Floating top bar: a rounded title pill followed by separate circular action buttons,
 * all floating above the content.
 */
@Composable
fun FloatingTopAppBar(
    title: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit,
) {
    val glassTokens = rememberAgnizGlassTokens(elevated = true)
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .windowInsetsPadding(TopAppBarDefaults.windowInsets.exclude(WindowInsets.captionBar))
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp)
                .testTag("floating_top_bar"),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            modifier = Modifier.weight(1f).height(FloatingBarElementSize),
            shape = CircleShape,
            color = if (glassTokens.enabled) glassTokens.elevatedContainerColor else MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface,
            border = if (glassTokens.enabled) glassTokens.borderStroke else null,
            shadowElevation = if (glassTokens.enabled) 3.dp else FloatingBarElementShadow,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                title()
                CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurfaceVariant) {
                    // The pill has a fixed height, so the subtitle takes only the space left after the title.
                    Row(modifier = Modifier.weight(1f, fill = false).padding(start = 8.dp)) { subtitle() }
                }
            }
        }
        actions()
    }
}
