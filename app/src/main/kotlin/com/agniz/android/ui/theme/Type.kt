/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.agniz.android.ui.theme

import android.content.Context
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.agniz.android.R
import com.agniz.android.utils.AppFontManager
import com.agniz.android.utils.QuickFontManager
import com.agniz.shared.settings.FontOption
import com.agniz.shared.settings.Settings
import com.agniz.shared.ui.theme.AgnizTypography
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

val AgnizDisplayFontFamily =
    FontFamily(
        Font(R.font.space_grotesk, FontWeight.Normal),
        Font(R.font.space_grotesk, FontWeight.Medium),
        Font(R.font.space_grotesk, FontWeight.SemiBold),
        Font(R.font.space_grotesk, FontWeight.Bold),
    )

val AgnizBodyFontFamily =
    FontFamily(
        Font(R.font.plus_jakarta_sans, FontWeight.Normal),
        Font(R.font.plus_jakarta_sans, FontWeight.Medium),
        Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
        Font(R.font.plus_jakarta_sans, FontWeight.Bold),
    )

val AgnizMonoFontFamily =
    FontFamily(
        Font(R.font.jetbrains_mono, FontWeight.Normal),
        Font(R.font.jetbrains_mono, FontWeight.Medium),
    )

@Composable
fun getAppTypography(): Typography {
    val context = LocalContext.current
    val appFont = Settings.shared.appFont
    val customFontFile = Settings.shared.androidCustomFontFile
    val activeFontId = Settings.shared.androidActiveFontId
    val customFont by produceState<FontFamily?>(null, appFont, customFontFile, activeFontId) {
        value = withContext(Dispatchers.IO) { resolveFontFamily(context, appFont, customFontFile, activeFontId) }
    }
    val typography = AgnizTypography()
    val displayFont = customFont ?: AgnizDisplayFontFamily
    val bodyFont = customFont ?: AgnizBodyFontFamily

    return Typography(
        fontFamily = bodyFont,
        displayLarge = typography.displayLarge.copy(fontFamily = displayFont),
        displayMedium = typography.displayMedium.copy(fontFamily = displayFont),
        displaySmall = typography.displaySmall.copy(fontFamily = displayFont),
        headlineLarge = typography.headlineLarge.copy(fontFamily = displayFont),
        headlineMedium = typography.headlineMedium.copy(fontFamily = displayFont),
        headlineSmall = typography.headlineSmall.copy(fontFamily = displayFont),
        titleLarge = typography.titleLarge.copy(fontFamily = displayFont),
        titleMedium = typography.titleMedium.copy(fontFamily = displayFont),
        titleSmall = typography.titleSmall.copy(fontFamily = displayFont),
        bodyLarge = typography.bodyLarge.copy(fontFamily = bodyFont),
        bodyMedium = typography.bodyMedium.copy(fontFamily = bodyFont),
        bodySmall = typography.bodySmall.copy(fontFamily = bodyFont),
        labelLarge = typography.labelLarge.copy(fontFamily = bodyFont),
        labelMedium = typography.labelMedium.copy(fontFamily = bodyFont),
        labelSmall = typography.labelSmall.copy(fontFamily = bodyFont),
    )
}

private fun resolveFontFamily(
    context: Context,
    appFont: FontOption,
    customFontFile: String,
    activeFontId: String,
): FontFamily? {
    when (activeFontId) {
        QuickFontManager.SYSTEM_ID -> {
            return FontFamily.Default
        }

        QuickFontManager.CUSTOM_ID -> {
            return AppFontManager.loadFontFamily(context, customFontFile)
        }

        else -> {
            if (QuickFontManager.isSupportedId(activeFontId)) {
                return QuickFontManager.loadFontFamily(context, activeFontId)
            }
        }
    }

    if (activeFontId.isNotEmpty()) return null

    if (appFont == FontOption.GOOGLE_SANS) {
        return QuickFontManager.loadFontFamily(context, QuickFontManager.GOOGLE_SANS_ID)
    }

    if (customFontFile.isNotBlank()) {
        val customFont = AppFontManager.loadFontFamily(context, customFontFile)
        if (customFont != FontFamily.Default) return customFont
    }

    return null
}
