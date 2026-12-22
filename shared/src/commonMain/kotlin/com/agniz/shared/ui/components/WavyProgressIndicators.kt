/**
 * Agniz Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.agniz.shared.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.agniz.shared.generated.resources.Res
import com.agniz.shared.generated.resources.loading
import org.jetbrains.compose.resources.stringResource

@Composable
fun ContainedLoadingIndicator(
    modifier: Modifier = Modifier,
    containerColor: Color = Color.Unspecified,
    indicatorColor: Color = Color.Unspecified,
    label: String = stringResource(Res.string.loading),
) {
    AgnizOrbLoader(
        modifier = modifier,
        containerColor = containerColor,
        indicatorColor = indicatorColor,
        label = label,
    )
}

@Composable
fun ContainedLoadingIndicator(
    progress: () -> Float,
    modifier: Modifier = Modifier,
    containerColor: Color = Color.Unspecified,
    indicatorColor: Color = Color.Unspecified,
    label: String = stringResource(Res.string.loading),
) {
    AgnizOrbLoader(
        modifier = modifier,
        containerColor = containerColor,
        indicatorColor = indicatorColor,
        label = label,
        progress = progress(),
    )
}

@Composable
fun LoadingScreen(
    modifier: Modifier = Modifier,
    label: String = stringResource(Res.string.loading),
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        AgnizOrbLoader(label = label)
    }
}

@Composable
fun WavyCircularProgressIndicator(
    progress: () -> Float,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    trackColor: Color = Color.Unspecified,
    animate: Boolean = true,
) {
    AgnizProgressRing(
        progress = progress(),
        modifier = modifier,
        color = color,
        trackColor = trackColor,
        animate = animate,
    )
}

