/*
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

@file:Suppress("FunctionName")

package com.agniz.shared.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import coil3.BitmapImage
import coil3.SingletonImageLoader
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamiccolor.ColorSpec
import com.materialkolor.hct.Hct
import com.materialkolor.material3.dynamicColorScheme
import com.materialkolor.score.Score
import com.agniz.shared.settings.Settings
import com.agniz.shared.settings.ThemePaletteStyle
import com.agniz.shared.ui.haptics.AgnizHapticsProvider
import com.agniz.shared.ui.settings.IosAppearanceProvider
import com.agniz.shared.utils.Logger
import com.agniz.shared.utils.artworkColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

val DefaultThemeColor = Color(0xFFFFFFFF)

val LocalPlayerDarkThemeColorScheme = staticCompositionLocalOf<ColorScheme?> { null }

val ArtworkFallbackSeedColor = Color(0xFFFFFFFF)

fun parseThemeSeedColor(value: Long): Color {
    if (value == 0L) return DefaultThemeColor
    val ulong = value.toULong()
    return try {
        val color =
            if (value in Int.MIN_VALUE.toLong()..Int.MAX_VALUE.toLong() || ulong <= 0xFFFFFFFFUL) {
                Color(color = 0xFF000000L or (value and 0xFFFFFFL))
            } else {
                val c = Color(value = ulong)
                if (c.red.isNaN() || c.green.isNaN() || c.blue.isNaN()) {
                    Color(color = 0xFF000000L or (value and 0xFFFFFFL))
                } else {
                    c
                }
            }
        if (color.red.isNaN() || color.green.isNaN() || color.blue.isNaN()) {
            DefaultThemeColor
        } else {
            color
        }
    } catch (_: Exception) {
        DefaultThemeColor
    }
}

fun resolveThemeSeedColor(
    materialYouEnabled: Boolean,
    songArtworkColorsEnabled: Boolean,
    selectedThemeColor: Long,
    artworkSeedColor: Color?,
): Color =
    when {
        !materialYouEnabled -> parseThemeSeedColor(selectedThemeColor)
        songArtworkColorsEnabled && artworkSeedColor != null -> artworkSeedColor
        else -> DefaultThemeColor
    }

fun harmonizeDynamicSeedColor(
    dynamicSeed: Color,
    originalSeed: Color = DefaultThemeColor,
    originalWeight: Float = 0.45f,
): Color {
    val weight = originalWeight.coerceIn(0f, 1f)
    return lerp(dynamicSeed, originalSeed, weight).copy(alpha = 1f)
}

fun ColorScheme.harmonizeWithOriginalTheme(
    originalScheme: ColorScheme,
    originalWeight: Float = 0.45f,
): ColorScheme {
    val weight = originalWeight.coerceIn(0f, 1f)
    return copy(
        primary = lerp(primary, originalScheme.primary, weight),
        onPrimary = lerp(onPrimary, originalScheme.onPrimary, weight),
        primaryContainer = lerp(primaryContainer, originalScheme.primaryContainer, weight),
        onPrimaryContainer = lerp(onPrimaryContainer, originalScheme.onPrimaryContainer, weight),
        inversePrimary = lerp(inversePrimary, originalScheme.inversePrimary, weight),
        secondary = lerp(secondary, originalScheme.secondary, weight * 0.85f),
        onSecondary = lerp(onSecondary, originalScheme.onSecondary, weight * 0.85f),
        secondaryContainer = lerp(secondaryContainer, originalScheme.secondaryContainer, weight * 0.85f),
        onSecondaryContainer = lerp(onSecondaryContainer, originalScheme.onSecondaryContainer, weight * 0.85f),
        tertiary = lerp(tertiary, originalScheme.tertiary, weight * 0.65f),
        tertiaryContainer = lerp(tertiaryContainer, originalScheme.tertiaryContainer, weight * 0.65f),
        surfaceTint = lerp(surfaceTint, originalScheme.surfaceTint, weight),
        outlineVariant = lerp(outlineVariant, originalScheme.outlineVariant, weight * 0.5f),
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AgnizTheme(
    seedColor: Color = DefaultThemeColor,
    darkTheme: Boolean = false,
    pureBlack: Boolean = false,
    seedFromArtwork: Boolean = false,
    colorScheme: ColorScheme? = null,
    playerDarkColorScheme: ColorScheme? = null,
    content: @Composable () -> Unit,
) {
    val baseColorScheme = colorScheme ?: rememberDynamicColorScheme(seedColor, darkTheme, seedFromArtwork)
    val baseDarkPlayerColorScheme = playerDarkColorScheme ?: rememberDynamicColorScheme(seedColor, true, seedFromArtwork)
    val darkPlayerColorScheme =
        remember(baseDarkPlayerColorScheme, pureBlack) {
            if (pureBlack) baseDarkPlayerColorScheme.pureBlack() else baseDarkPlayerColorScheme
        }

    val resolvedColorScheme =
        remember(baseColorScheme, pureBlack, darkTheme) {
            if (darkTheme && pureBlack) {
                baseColorScheme.pureBlack()
            } else {
                baseColorScheme
            }
        }

    val motionScheme = remember { MotionScheme.expressive() }
    val animatedColorScheme = animateColorScheme(resolvedColorScheme, motionScheme)

    CompositionLocalProvider(LocalPlayerDarkThemeColorScheme provides darkPlayerColorScheme) {
        IosAppearanceProvider {
            MaterialExpressiveTheme(
                colorScheme = animatedColorScheme,
                typography = AgnizTypography(),
                shapes = MetrolistShapes,
                motionScheme = motionScheme,
                content = { AgnizHapticsProvider(content) },
            )
        }
    }
}

@Composable
fun rememberDynamicColorScheme(
    seedColor: Color,
    isDark: Boolean,
    seedFromArtwork: Boolean = false,
): ColorScheme {
    val paletteStyle = Settings.shared.themePaletteStyle
    return remember(seedColor, isDark, paletteStyle, seedFromArtwork) {
        themeColorScheme(seedColor, isDark, paletteStyle, seedFromArtwork = seedFromArtwork)
    }
}

fun themeColorScheme(
    seedColor: Color,
    isDark: Boolean,
    paletteStyle: ThemePaletteStyle,
    contrastLevel: Double = 0.0,
    seedFromArtwork: Boolean = false,
): ColorScheme {
    val rawSeed = if (seedColor.isOpaqueAndFinite()) seedColor else seedColor.copy(alpha = 1f).takeIf { it.isOpaqueAndFinite() }
    val contrast = contrastLevel.takeIf { it.isFinite() }?.coerceIn(0.0, 1.0) ?: 0.0
    val effectiveSeed =
        if (seedFromArtwork && rawSeed != null && rawSeed != DefaultThemeColor) {
            harmonizeDynamicSeedColor(rawSeed)
        } else {
            rawSeed ?: DefaultThemeColor
        }
    val style = resolvePaletteStyle(paletteStyle, effectiveSeed, seedFromArtwork)
    val generated = generatedColorScheme(effectiveSeed, isDark, style, contrast)
    val scheme =
        when {
            effectiveSeed == DefaultThemeColor -> generated.withWhiteLiquidGlassDefaults(isDark)
            seedFromArtwork && rawSeed != null -> {
                val originalScheme = generatedColorScheme(DefaultThemeColor, isDark, style, contrast)
                generated.harmonizeWithOriginalTheme(originalScheme)
            }
            else -> generated
        }
    if (effectiveSeed == DefaultThemeColor || scheme.isLegible(isDark)) return scheme
    Logger.w("Theme", "Generated $paletteStyle palette is illegible; using the default seed")
    return generatedColorScheme(DefaultThemeColor, isDark, style, contrast).withWhiteLiquidGlassDefaults(isDark)
}

fun ColorScheme.withWhiteLiquidGlassDefaults(isDark: Boolean): ColorScheme =
    if (isDark) {
        copy(
            primary = Color(0xFFFFFFFF),
            onPrimary = Color(0xFF0E0F12),
            primaryContainer = Color(0xFF2E3036),
            onPrimaryContainer = Color(0xFFFFFFFF),
            inversePrimary = Color(0xFF2A2C32),
            secondary = Color(0xFFE6E8EC),
            onSecondary = Color(0xFF101114),
            secondaryContainer = Color(0xFF26282D),
            onSecondaryContainer = Color(0xFFFFFFFF),
            tertiary = Color(0xFFD5D7DD),
            onTertiary = Color(0xFF121316),
            tertiaryContainer = Color(0xFF222429),
            onTertiaryContainer = Color(0xFFF3F4F6),
            background = Color(0xFF0B0C0E),
            onBackground = Color(0xFFF4F5F7),
            surface = Color(0xFF0F1013),
            onSurface = Color(0xFFF4F5F7),
            surfaceVariant = Color(0xFF23252A),
            onSurfaceVariant = Color(0xFFC5C8D0),
            surfaceContainerLowest = Color(0xFF08090B),
            surfaceContainerLow = Color(0xFF141519),
            surfaceContainer = Color(0xFF191B20),
            surfaceContainerHigh = Color(0xFF222429),
            surfaceContainerHighest = Color(0xFF2C2E34),
            surfaceTint = Color.White,
            outline = Color(0xFF8C9098),
            outlineVariant = Color(0xFF34373D),
        )
    } else {
        copy(
            primary = Color(0xFF26282E),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFFFFFFF),
            onPrimaryContainer = Color(0xFF111216),
            inversePrimary = Color(0xFFFFFFFF),
            secondary = Color(0xFF4A4D55),
            onSecondary = Color(0xFFFFFFFF),
            secondaryContainer = Color(0xFFF8F9FA),
            onSecondaryContainer = Color(0xFF14161A),
            tertiary = Color(0xFF5D6068),
            onTertiary = Color(0xFFFFFFFF),
            tertiaryContainer = Color(0xFFF2F3F5),
            onTertiaryContainer = Color(0xFF16181D),
            background = Color(0xFFECEEF1),
            onBackground = Color(0xFF121418),
            surface = Color(0xFFECEEF1),
            onSurface = Color(0xFF121418),
            surfaceVariant = Color(0xFFE3E5EA),
            onSurfaceVariant = Color(0xFF484B53),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFF6F7F9),
            surfaceContainer = Color(0xFFFFFFFF),
            surfaceContainerHigh = Color(0xFFFFFFFF),
            surfaceContainerHighest = Color(0xFFE4E6EB),
            surfaceTint = Color.White,
            outline = Color(0xFF747780),
            outlineVariant = Color(0xFFD0D3DA),
        )
    }

fun resolvePaletteStyle(
    paletteStyle: ThemePaletteStyle,
    seedColor: Color,
    seedFromArtwork: Boolean,
): PaletteStyle =
    when (paletteStyle) {
        ThemePaletteStyle.TONAL_SPOT -> {
            PaletteStyle.TonalSpot
        }

        ThemePaletteStyle.VIBRANT -> {
            PaletteStyle.Vibrant
        }

        ThemePaletteStyle.EXPRESSIVE -> {
            PaletteStyle.Expressive
        }

        ThemePaletteStyle.RAINBOW -> {
            PaletteStyle.Rainbow
        }

        ThemePaletteStyle.FRUIT_SALAD -> {
            PaletteStyle.FruitSalad
        }

        ThemePaletteStyle.MONOCHROME -> {
            PaletteStyle.Monochrome
        }

        ThemePaletteStyle.NEUTRAL -> {
            PaletteStyle.Neutral
        }

        ThemePaletteStyle.CONTENT -> {
            PaletteStyle.Content
        }

        ThemePaletteStyle.DYNAMIC -> {
            if (seedFromArtwork) dynamicArtworkPaletteStyle(seedColor) else PaletteStyle.TonalSpot
        }
    }

private fun dynamicArtworkPaletteStyle(seedColor: Color): PaletteStyle {
    if (seedColor == ArtworkFallbackSeedColor) return PaletteStyle.Monochrome
    val chroma = Hct.fromInt(seedColor.toArgb()).chroma
    return when {
        chroma < 24.0 -> PaletteStyle.Neutral
        chroma < 48.0 -> PaletteStyle.TonalSpot
        else -> PaletteStyle.Vibrant
    }
}

fun shouldUseSystemDynamicColors(
    paletteStyle: ThemePaletteStyle,
    seedColor: Color,
): Boolean = resolvePaletteStyle(paletteStyle, seedColor, seedFromArtwork = false) == PaletteStyle.TonalSpot

private fun generatedColorScheme(
    seedColor: Color,
    isDark: Boolean,
    style: PaletteStyle,
    contrastLevel: Double,
): ColorScheme =
    dynamicColorScheme(
        seedColor = seedColor,
        isDark = isDark,
        style = style,
        contrastLevel = contrastLevel,
        specVersion = ColorSpec.SpecVersion.SPEC_2025,
    )

fun ColorScheme.pureBlack() =
    copy(
        surface = Color.Black,
        background = Color.Black,
        surfaceDim = Color.Black,
        surfaceBright = Color.Black,
        surfaceContainerLowest = Color.Black,
        surfaceContainerLow = Color.Black,
        surfaceContainer = Color.Black,
        surfaceContainerHigh = Color.Black,
        surfaceContainerHighest = Color.Black,
        surfaceVariant = Color.Black,
    )

expect class ThemeColorExtractor() {
    fun extractSeedColor(image: Any): Color

    fun isArtworkBright(image: Any): Boolean
}

fun Color.toHsv(): FloatArray {
    val r = red
    val g = green
    val b = blue
    val max = maxOf(r, maxOf(g, b))
    val min = minOf(r, minOf(g, b))
    val d = max - min
    val h =
        when (max) {
            min -> 0f
            r -> (g - b) / d + (if (g < b) 6 else 0)
            g -> (b - r) / d + 2
            else -> (r - g) / d + 4
        }
    val s = if (max == 0f) 0f else d / max

    val normalizedH = (h * 60f + 360f) % 360f
    return floatArrayOf(normalizedH, s, max)
}

fun selectArtworkSeedColor(
    width: Int,
    height: Int,
    pixelAt: (x: Int, y: Int) -> Int,
): Color {
    if (width <= 0 || height <= 0) return DefaultThemeColor
    val sampleWidth = minOf(width, 128)
    val sampleHeight = minOf(height, 128)
    val pixels =
        IntArray(sampleWidth * sampleHeight) { index ->
            pixelAt((index % sampleWidth) * width / sampleWidth, (index / sampleWidth) * height / sampleHeight)
        }.filter { it ushr 24 >= 128 }
    if (pixels.isEmpty()) return ArtworkFallbackSeedColor
    // The sample is bounded; keep its exact colors so sparse accents are not merged into neutrals.
    val colors = pixels.groupingBy { it or 0xFF000000.toInt() }.eachCount()
    return Color(Score.score(colors, fallbackColorArgb = ArtworkFallbackSeedColor.toArgb()).first())
}

internal fun isArtworkBright(argbPixels: List<Int>): Boolean {
    if (argbPixels.isEmpty()) return false
    val opaque = argbPixels.filter { it ushr 24 and 0xFF >= 128 }
    if (opaque.isEmpty()) return false
    return opaque
        .map { pixel ->
            val red = pixel ushr 16 and 0xFF
            val green = pixel ushr 8 and 0xFF
            val blue = pixel and 0xFF
            (red * 299 + green * 587 + blue * 114) / 1_000
        }.average() >= 160.0
}

fun getGradientColors(accentColor: Color): List<Color> {
    val hsv = accentColor.toHsv()
    val c1 = Color.hsv(hsv[0], hsv[1].coerceAtLeast(0.7f), 0.4f)
    val c2 = Color.hsv((hsv[0] + 30f) % 360f, hsv[1].coerceIn(0.4f, 0.6f), 0.2f)
    val c3 = Color.hsv((hsv[0] - 30f + 360f) % 360f, hsv[1].coerceIn(0.3f, 0.5f), 0.1f)
    return listOf(c1, c2, c3, Color.Black)
}

@Composable
fun rememberArtworkSeedColor(url: String?): Color? {
    val context = LocalPlatformContext.current
    var color by remember(url) { mutableStateOf<Color?>(null) }
    LaunchedEffect(url) {
        color =
            url?.let {
                runCatching {
                    val request =
                        ImageRequest
                            .Builder(context)
                            .artworkColors(it)
                            .build()
                    val result = SingletonImageLoader.get(context).execute(request) as? SuccessResult
                    val bitmap = (result?.image as? BitmapImage)?.bitmap
                    withContext(Dispatchers.Default) { bitmap?.let(ThemeColorExtractor()::extractSeedColor) }
                }.getOrNull()
            }
    }
    return color
}
