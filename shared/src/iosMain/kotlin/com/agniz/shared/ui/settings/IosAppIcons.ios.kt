package com.agniz.shared.ui.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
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
import org.jetbrains.compose.resources.stringResource
import platform.Foundation.NSNotificationCenter
import platform.Foundation.NSOperationQueue
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationDidBecomeActiveNotification
import platform.UIKit.alternateIconName
import platform.UIKit.setAlternateIconName
import platform.UIKit.supportsAlternateIcons

private enum class IosAppIcon(
    val label: StringResource,
) {
    LIQUID_PEARL(Res.string.app_icon_liquid_pearl),
    COBALT_BLUE(Res.string.app_icon_cobalt_blue),
    SILVER_OUTLINE(Res.string.app_icon_silver_outline),
    OBSIDIAN_OUTLINE(Res.string.app_icon_obsidian_outline),
    WHITE_OUTLINE(Res.string.app_icon_white_outline),
    OLIVE_LIME(Res.string.app_icon_olive_lime),
    OBSIDIAN_FROST(Res.string.app_icon_obsidian_frost),
    CHAMPAGNE_GOLD(Res.string.app_icon_champagne_gold),
    CRIMSON_VELVET(Res.string.app_icon_crimson_velvet),
    EMERALD_JADE(Res.string.app_icon_emerald_jade),
    ROYAL_AMETHYST(Res.string.app_icon_royal_amethyst),
    SOLAR_AMBER(Res.string.app_icon_solar_amber),
    SILVER_TITANIUM(Res.string.app_icon_silver_titanium),
    ;

    val assetName: String? get() = name.takeUnless { this == LIQUID_PEARL }
}

private object IosAppIconSelection {
    private var changing = false

    fun sync() {
        val actualName = UIApplication.sharedApplication.alternateIconName
        IosAppIcon.entries.firstOrNull { it.assetName == actualName }?.let {
            Settings.shared.appIcon = it.name
        }
    }

    fun select(
        name: String,
        onError: () -> Unit,
    ) {
        val icon = IosAppIcon.entries.firstOrNull { it.name == name } ?: return
        val application = UIApplication.sharedApplication
        if (changing || !application.supportsAlternateIcons) return
        if (application.alternateIconName == icon.assetName) {
            sync()
            return
        }
        changing = true
        application.setAlternateIconName(icon.assetName) { error ->
            // UIKit may invoke completion away from the main thread.
            NSOperationQueue.mainQueue.addOperationWithBlock {
                changing = false
                sync()
                if (error != null) onError()
            }
        }
    }
}

@Composable
actual fun rememberIosAppIconActions(onError: () -> Unit): IosAppIconActions {
    val latestError = rememberUpdatedState(onError)
    val supported = remember { UIApplication.sharedApplication.supportsAlternateIcons }
    DisposableEffect(Unit) {
        IosAppIconSelection.sync()
        val observer =
            NSNotificationCenter.defaultCenter.addObserverForName(
                UIApplicationDidBecomeActiveNotification,
                null,
                NSOperationQueue.mainQueue,
            ) { IosAppIconSelection.sync() }
        onDispose { NSNotificationCenter.defaultCenter.removeObserver(observer) }
    }
    val choices =
        if (supported) {
            IosAppIcon.entries.map { SettingsChoice(it.name, stringResource(it.label)) }
        } else {
            emptyList()
        }
    return IosAppIconActions(choices) { IosAppIconSelection.select(it) { latestError.value() } }
}
