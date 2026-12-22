package com.agniz.shared.ui.theme

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import com.agniz.shared.ui.haptics.AgnizHapticsProvider

private val LightColors =
    lightColorScheme(
        primary = Color(0xFF26282E),
        onPrimary = Color.White,
        primaryContainer = Color.White,
        onPrimaryContainer = Color(0xFF111216),
        secondary = Color(0xFF4A4D55),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFF8F9FA),
        onSecondaryContainer = Color(0xFF14161A),
        background = Color(0xFFECEEF1),
        onBackground = Color(0xFF121418),
        surface = Color(0xFFECEEF1),
        onSurface = Color(0xFF121418),
        surfaceContainerLow = Color(0xFFF6F7F9),
        surfaceContainer = Color.White,
        surfaceContainerHigh = Color.White,
        surfaceContainerHighest = Color(0xFFE4E6EB),
        error = Color(0xFFB00020),
        onError = Color.White,
    )

private val DarkColors =
    darkColorScheme(
        primary = Color.White,
        onPrimary = Color(0xFF0E0F12),
        primaryContainer = Color(0xFF2E3036),
        onPrimaryContainer = Color.White,
        secondary = Color(0xFFE6E8EC),
        onSecondary = Color(0xFF101114),
        secondaryContainer = Color(0xFF26282D),
        onSecondaryContainer = Color.White,
        background = Color(0xFF0B0C0E),
        onBackground = Color(0xFFF4F5F7),
        surface = Color(0xFF0F1013),
        onSurface = Color(0xFFF4F5F7),
        surfaceContainerLow = Color(0xFF141519),
        surfaceContainer = Color(0xFF191B20),
        surfaceContainerHigh = Color(0xFF222429),
        surfaceContainerHighest = Color(0xFF2C2E34),
        error = Color(0xFFCF6679),
        onError = Color.Black,
    )

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AgnizTheme(
    useDarkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colors = if (useDarkTheme) DarkColors else LightColors

    val motionScheme = remember { MotionScheme.expressive() }
    MaterialExpressiveTheme(
        colorScheme = animateColorScheme(colors, motionScheme),
        motionScheme = motionScheme,
        typography = Typography(),
        content = { AgnizHapticsProvider(content) },
    )
}
