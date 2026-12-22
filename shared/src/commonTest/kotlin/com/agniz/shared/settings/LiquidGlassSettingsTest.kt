package com.agniz.shared.settings

import androidx.compose.ui.graphics.Color
import com.agniz.shared.constants.LiquidGlassEnabledKey
import com.agniz.shared.ui.theme.ArtworkFallbackSeedColor
import com.agniz.shared.ui.theme.DefaultThemeColor
import com.agniz.shared.ui.theme.parseThemeSeedColor
import com.agniz.shared.ui.theme.resolveThemeSeedColor
import com.russhwolf.settings.MapSettings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LiquidGlassSettingsTest {
    @Test
    fun liquidGlassAndFloatingChromeAreEnabledByDefault() {
        val settings = Settings(MapSettings())

        assertEquals("liquidGlassEnabled", LiquidGlassEnabledKey)
        assertTrue(settings.liquidGlassEnabled)
        assertTrue(settings.floatingNavBar)
        assertTrue(settings.floatingTopBar)
    }

    @Test
    fun togglingLiquidGlassPersistsAcrossSettingsInstancesAndBackups() {
        val backing = MapSettings()
        val settings = Settings(backing)

        settings.liquidGlassEnabled = false
        assertFalse(Settings(backing).liquidGlassEnabled)
        assertFalse(backing.getBoolean(LiquidGlassEnabledKey, true))

        val backup = settings.exportBackupSettings()
        val restored = Settings(MapSettings())
        restored.importBackupSettings(backup)
        assertFalse(restored.liquidGlassEnabled)
    }

    @Test
    fun agnizThemeSeedDefaultsToWhiteLiquidGlass() {
        val expectedWhiteGlass = Color(0xFFFFFFFF)

        assertEquals(expectedWhiteGlass, DefaultThemeColor)
        assertEquals(expectedWhiteGlass, ArtworkFallbackSeedColor)
        assertEquals(expectedWhiteGlass, parseThemeSeedColor(0L))
        assertEquals(
            expectedWhiteGlass,
            resolveThemeSeedColor(
                materialYouEnabled = true,
                songArtworkColorsEnabled = true,
                selectedThemeColor = 0L,
                artworkSeedColor = null,
            ),
        )
    }
}
