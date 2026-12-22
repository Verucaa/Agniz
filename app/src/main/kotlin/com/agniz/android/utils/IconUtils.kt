/**
 * Agniz Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.agniz.android.utils

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import androidx.annotation.DrawableRes
import com.agniz.android.R
import com.agniz.shared.generated.resources.Res
import com.agniz.shared.generated.resources.app_icon_champagne_gold
import com.agniz.shared.generated.resources.app_icon_cobalt_blue
import com.agniz.shared.generated.resources.app_icon_crimson_velvet
import com.agniz.shared.generated.resources.app_icon_emerald_jade
import com.agniz.shared.generated.resources.app_icon_liquid_pearl
import com.agniz.shared.generated.resources.app_icon_obsidian_frost
import com.agniz.shared.generated.resources.app_icon_obsidian_outline
import com.agniz.shared.generated.resources.app_icon_olive_lime
import com.agniz.shared.generated.resources.app_icon_royal_amethyst
import com.agniz.shared.generated.resources.app_icon_silver_outline
import com.agniz.shared.generated.resources.app_icon_silver_titanium
import com.agniz.shared.generated.resources.app_icon_solar_amber
import com.agniz.shared.generated.resources.app_icon_white_outline
import com.agniz.shared.settings.Settings
import org.jetbrains.compose.resources.StringResource

private const val MANIFEST_PACKAGE = "com.agniz.android"

enum class AppIcon(
    val aliasName: String,
    val labelRes: StringResource,
    @DrawableRes val previewRes: Int,
    @DrawableRes val previewBackgroundRes: Int? = null,
    val enabledByDefault: Boolean = false,
) {
    LIQUID_PEARL(
        aliasName = "MainActivityOriginal",
        labelRes = Res.string.app_icon_liquid_pearl,
        previewRes = R.drawable.app_icon_liquid_pearl_glyph,
        previewBackgroundRes = R.drawable.app_icon_liquid_pearl_background,
        enabledByDefault = true,
    ),
    COBALT_BLUE(
        aliasName = "MainActivityCobaltBlue",
        labelRes = Res.string.app_icon_cobalt_blue,
        previewRes = R.drawable.app_icon_cobalt_blue_glyph,
        previewBackgroundRes = R.drawable.app_icon_cobalt_blue_background,
    ),
    SILVER_OUTLINE(
        aliasName = "MainActivitySilverOutline",
        labelRes = Res.string.app_icon_silver_outline,
        previewRes = R.drawable.app_icon_silver_outline_glyph,
        previewBackgroundRes = R.drawable.app_icon_silver_outline_background,
    ),
    OBSIDIAN_OUTLINE(
        aliasName = "MainActivityObsidianOutline",
        labelRes = Res.string.app_icon_obsidian_outline,
        previewRes = R.drawable.app_icon_obsidian_outline_glyph,
        previewBackgroundRes = R.drawable.app_icon_obsidian_outline_background,
    ),
    WHITE_OUTLINE(
        aliasName = "MainActivityWhiteOutline",
        labelRes = Res.string.app_icon_white_outline,
        previewRes = R.drawable.app_icon_white_outline_glyph,
        previewBackgroundRes = R.drawable.app_icon_white_outline_background,
    ),
    OLIVE_LIME(
        aliasName = "MainActivityOliveLime",
        labelRes = Res.string.app_icon_olive_lime,
        previewRes = R.drawable.app_icon_olive_lime_glyph,
        previewBackgroundRes = R.drawable.app_icon_olive_lime_background,
    ),
    OBSIDIAN_FROST(
        aliasName = "MainActivityObsidianFrost",
        labelRes = Res.string.app_icon_obsidian_frost,
        previewRes = R.drawable.app_icon_obsidian_frost_glyph,
        previewBackgroundRes = R.drawable.app_icon_obsidian_frost_background,
    ),
    CHAMPAGNE_GOLD(
        aliasName = "MainActivityChampagneGold",
        labelRes = Res.string.app_icon_champagne_gold,
        previewRes = R.drawable.app_icon_champagne_gold_glyph,
        previewBackgroundRes = R.drawable.app_icon_champagne_gold_background,
    ),
    CRIMSON_VELVET(
        aliasName = "MainActivityCrimsonVelvet",
        labelRes = Res.string.app_icon_crimson_velvet,
        previewRes = R.drawable.app_icon_crimson_velvet_glyph,
        previewBackgroundRes = R.drawable.app_icon_crimson_velvet_background,
    ),
    EMERALD_JADE(
        aliasName = "MainActivityEmeraldJade",
        labelRes = Res.string.app_icon_emerald_jade,
        previewRes = R.drawable.app_icon_emerald_jade_glyph,
        previewBackgroundRes = R.drawable.app_icon_emerald_jade_background,
    ),
    ROYAL_AMETHYST(
        aliasName = "MainActivityRoyalAmethyst",
        labelRes = Res.string.app_icon_royal_amethyst,
        previewRes = R.drawable.app_icon_royal_amethyst_glyph,
        previewBackgroundRes = R.drawable.app_icon_royal_amethyst_background,
    ),
    SOLAR_AMBER(
        aliasName = "MainActivitySolarAmber",
        labelRes = Res.string.app_icon_solar_amber,
        previewRes = R.drawable.app_icon_solar_amber_glyph,
        previewBackgroundRes = R.drawable.app_icon_solar_amber_background,
    ),
    SILVER_TITANIUM(
        aliasName = "MainActivitySilverTitanium",
        labelRes = Res.string.app_icon_silver_titanium,
        previewRes = R.drawable.app_icon_silver_titanium_glyph,
        previewBackgroundRes = R.drawable.app_icon_silver_titanium_background,
    ),
    ;

    companion object {
        fun fromPreference(value: String): AppIcon =
            entries.firstOrNull { it.name == value } ?: LIQUID_PEARL
    }
}

object IconUtils {
    @Synchronized
    fun syncWithPreference(context: Context) = setIcon(context, AppIcon.fromPreference(Settings.shared.appIcon))

    @Synchronized
    fun setIcon(
        context: Context,
        icon: AppIcon,
    ) {
        val pm = context.packageManager
        val selectedComponent = icon.componentName(context)

        if (!pm.isEnabled(selectedComponent, icon.enabledByDefault)) {
            pm.setComponentEnabledSetting(
                selectedComponent,
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP,
            )
        }

        AppIcon.entries.filterNot { it == icon }.forEach { other ->
            val component = other.componentName(context)
            if (pm.isEnabled(component, other.enabledByDefault)) {
                pm.setComponentEnabledSetting(
                    component,
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                    PackageManager.DONT_KILL_APP,
                )
            }
        }
    }

    private fun AppIcon.componentName(context: Context) = ComponentName(context, "$MANIFEST_PACKAGE.$aliasName")

    private fun PackageManager.isEnabled(
        component: ComponentName,
        enabledByDefault: Boolean,
    ): Boolean =
        when (getComponentEnabledSetting(component)) {
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED -> true
            PackageManager.COMPONENT_ENABLED_STATE_DEFAULT -> enabledByDefault
            else -> false
        }
}
