package com.agniz.android

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.agniz.android.utils.AppIcon
import com.agniz.shared.settings.Settings
import com.agniz.shared.settings.ThemeMode
import com.agniz.shared.settings.ThemePaletteStyle
import com.agniz.shared.ui.components.DayGreetingPeriod
import com.agniz.shared.ui.components.greetingPeriodForHour
import com.agniz.shared.ui.navigation.computeBubbleJiggleTransform
import com.agniz.shared.ui.navigation.resolveHoveredTabIndex
import com.agniz.shared.ui.screens.AboutContributors
import com.agniz.shared.ui.screens.aboutCommunityLinks
import com.agniz.shared.ui.screens.aboutLicenseLink
import com.agniz.shared.ui.screens.contributorInitials
import com.agniz.shared.ui.theme.DefaultThemeColor
import com.agniz.shared.ui.theme.computeAgnizGlassTokens
import com.agniz.shared.ui.theme.harmonizeDynamicSeedColor
import com.agniz.shared.ui.theme.pureBlack
import com.agniz.shared.ui.theme.themeColorScheme
import com.russhwolf.settings.MapSettings
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element

class AgnizBrandingAndThemeTest {
    @Test
    fun appLabelResourceMatchesAgnizBrand() {
        assertNotEquals(0, R.string.app_name)
        val generatedStrings = File("build/generated/androidStrings/res/values/strings.xml")
        assertTrue("Expected generated Android strings file at ${generatedStrings.path}", generatedStrings.isFile)
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(generatedStrings)
        val nodes = doc.getElementsByTagName("string")
        var appName: String? = null
        for (i in 0 until nodes.length) {
            val el = nodes.item(i) as? Element ?: continue
            if (el.getAttribute("name") == "app_name") {
                appName = el.textContent
                break
            }
        }
        assertEquals("Agniz", appName)
    }

    @Test
    fun agnizThemeSeedColorMatchesWhiteLiquidGlass() {
        assertEquals(0xFFFFFFFF.toInt(), DefaultThemeColor.toArgb())
    }

    @Test
    fun liquidGlassSettingDefaultsAndOverridesWorkWithSharedTestStore() {
        Settings.replaceSharedForTest(Settings(MapSettings()))
        try {
            assertTrue(Settings.shared.liquidGlassEnabled)
            assertTrue(Settings.shared.floatingNavBar)
            assertTrue(Settings.shared.floatingTopBar)

            Settings.shared.liquidGlassEnabled = false
            assertFalse(Settings.shared.liquidGlassEnabled)
        } finally {
            Settings.replaceSharedForTest(null)
        }
    }

    @Test
    fun discordDefaultsUseAgnizBranding() {
        Settings.replaceSharedForTest(Settings(MapSettings()))
        try {
            assertEquals("Visit Agniz", com.agniz.shared.discord.DiscordDefaults.BUTTON2_LABEL)
            assertEquals("Visit Agniz", Settings.shared.discordButton2Text)
        } finally {
            Settings.replaceSharedForTest(null)
        }
    }

    @Test
    fun accountMenuLicenseUsesAgnizBranding() {
        val sharedStrings = File("../shared/src/commonMain/composeResources/values/strings.xml")
        assertTrue("Expected shared strings file at ${sharedStrings.path}", sharedStrings.isFile)
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(sharedStrings)
        val nodes = doc.getElementsByTagName("string")
        var licenseValue: String? = null
        for (i in 0 until nodes.length) {
            val el = nodes.item(i) as? Element ?: continue
            if (el.getAttribute("name") == "account_menu_license") {
                licenseValue = el.textContent
                break
            }
        }
        assertEquals("GPL-3.0 Agniz", licenseValue)
    }

    @Test
    fun libraryTabStringsRenamedToCollection() {
        val sharedStrings = File("../shared/src/commonMain/composeResources/values/strings.xml")
        assertTrue("Expected shared strings file at ${sharedStrings.path}", sharedStrings.isFile)
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(sharedStrings)
        val nodes = doc.getElementsByTagName("string")
        val values = mutableMapOf<String, String>()
        for (i in 0 until nodes.length) {
            val el = nodes.item(i) as? Element ?: continue
            values[el.getAttribute("name")] = el.textContent
        }
        assertEquals("Collection", values["filter_library"])
        assertEquals("Collection", values["library"])
        assertEquals("Good morning", values["greeting_morning"])
    }

    @Test
    fun timeGreetingMapsHoursToExpectedPeriods() {
        assertEquals(DayGreetingPeriod.MORNING, greetingPeriodForHour(5))
        assertEquals(DayGreetingPeriod.MORNING, greetingPeriodForHour(11))
        assertEquals(DayGreetingPeriod.AFTERNOON, greetingPeriodForHour(12))
        assertEquals(DayGreetingPeriod.AFTERNOON, greetingPeriodForHour(16))
        assertEquals(DayGreetingPeriod.EVENING, greetingPeriodForHour(17))
        assertEquals(DayGreetingPeriod.EVENING, greetingPeriodForHour(20))
        assertEquals(DayGreetingPeriod.NIGHT, greetingPeriodForHour(21))
        assertEquals(DayGreetingPeriod.NIGHT, greetingPeriodForHour(2))
    }

    @Test
    fun dynamicThemePreservesWhiteLiquidGlassIdentity() {
        val warmArtworkSeed = Color(0xFFFF3B30)
        val blended = harmonizeDynamicSeedColor(warmArtworkSeed)
        assertTrue(
            "Expected blended seed to harmonize toward DefaultThemeColor (white)",
            blended.green > warmArtworkSeed.green + 0.25f && blended.blue > warmArtworkSeed.blue + 0.25f,
        )

        val originalDark = themeColorScheme(DefaultThemeColor, isDark = true, paletteStyle = ThemePaletteStyle.DYNAMIC)
        val dynamicDark =
            themeColorScheme(
                seedColor = warmArtworkSeed,
                isDark = true,
                paletteStyle = ThemePaletteStyle.DYNAMIC,
                seedFromArtwork = true,
            )
        assertTrue(
            "Expected dynamic dark primary to stay closer to White Liquid Glass than raw red seed",
            kotlin.math.abs(dynamicDark.primary.blue - originalDark.primary.blue) < 0.45f,
        )
    }

    @Test
    fun amoledDarkThemeIsEnabledByDefaultAndLiquidGlassRemainsVisibleOnPureBlack() {
        Settings.replaceSharedForTest(Settings(MapSettings()))
        try {
            assertEquals(ThemeMode.AUTO, Settings.shared.themeMode)
            assertTrue(Settings.shared.autoPureBlack)
            assertTrue(Settings.shared.isPureBlackTheme(darkTheme = true))
            assertFalse(Settings.shared.isPureBlackTheme(darkTheme = false))

            val amoledScheme =
                themeColorScheme(
                    seedColor = DefaultThemeColor,
                    isDark = true,
                    paletteStyle = ThemePaletteStyle.DYNAMIC,
                ).pureBlack()
            assertEquals(Color.Black, amoledScheme.surface)
            assertEquals(Color.Black, amoledScheme.background)

            val tokens = computeAgnizGlassTokens(enabled = true, elevated = true, colorScheme = amoledScheme)
            assertTrue(tokens.enabled)
            assertTrue(tokens.containerColor.alpha in 0.7f..0.85f)
            assertTrue(
                "Expected AMOLED glass fill to stay visually distinct from pure black",
                tokens.containerColor.blue > 0.05f && tokens.containerColor.green > 0.05f,
            )
            assertEquals(1.15f, tokens.borderWidth.value, 0.01f)
        } finally {
            Settings.replaceSharedForTest(null)
        }
    }

    @Test
    fun aboutContributorsAndCommunityLinksReflectVerucaaAndNafizRizky() {
        assertEquals("Verucaa", AboutContributors.lead.name)
        assertEquals("https://github.com/Verucaa", AboutContributors.lead.githubUrl)
        assertEquals("https://trakteer.id/VerucaaCH/tip?quantity=1", AboutContributors.lead.sponsorUrl)
        assertTrue(AboutContributors.leads.isEmpty())

        assertEquals(1, AboutContributors.collaborators.size)
        val collaborator = AboutContributors.collaborators.single()
        assertEquals("Nafiz Rizky", collaborator.name)
        assertNull(collaborator.avatarUrl)
        assertEquals("NR", contributorInitials(collaborator.name))

        val allUrls = (aboutCommunityLinks + aboutLicenseLink).map { it.url }
        assertTrue(allUrls.contains("https://github.com/Verucaa"))
        assertTrue(allUrls.contains("https://trakteer.id/VerucaaCH/tip?quantity=1"))
        assertTrue(allUrls.none { it.contains("metrolist", ignoreCase = true) })
    }

    @Test
    fun liquidGlassNavBubbleJigglePreservesVolumeAndSnapsToNearestTab() {
        val rest = computeBubbleJiggleTransform(velocityPxPerSec = 0f, wobble = 0f)
        assertEquals(1f, rest.scaleX, 0.001f)
        assertEquals(1f, rest.scaleY, 0.001f)
        assertEquals(0f, rest.tiltDegrees, 0.001f)

        val fastDragRight = computeBubbleJiggleTransform(velocityPxPerSec = 1800f, wobble = 0.25f)
        assertTrue(fastDragRight.scaleX > 1.05f && fastDragRight.scaleX <= 1.30f)
        assertTrue(fastDragRight.scaleY < 1.0f && fastDragRight.scaleY >= 0.78f)
        assertTrue(fastDragRight.tiltDegrees > 0f)

        val centers = listOf(100f, 300f, 520f)
        assertEquals(0, resolveHoveredTabIndex(90f, centers))
        assertEquals(1, resolveHoveredTabIndex(280f, centers))
        assertEquals(2, resolveHoveredTabIndex(490f, centers))
        assertEquals(-1, resolveHoveredTabIndex(100f, emptyList()))
    }

    @Test
    fun appIconsIncludeUploadedAgnizVariantsAndMatchManifestAliases() {
        Settings.replaceSharedForTest(Settings(MapSettings()))
        try {
            assertEquals("LIQUID_PEARL", Settings.shared.appIcon)
            assertEquals(13, AppIcon.entries.size)
            assertEquals(AppIcon.LIQUID_PEARL, AppIcon.fromPreference("LIQUID_PEARL"))
            assertEquals(AppIcon.LIQUID_PEARL, AppIcon.fromPreference("ORIGINAL"))
            assertTrue(AppIcon.entries.containsAll(listOf(
                AppIcon.COBALT_BLUE,
                AppIcon.SILVER_OUTLINE,
                AppIcon.OBSIDIAN_OUTLINE,
                AppIcon.WHITE_OUTLINE,
                AppIcon.OLIVE_LIME,
            )))
            assertTrue(AppIcon.LIQUID_PEARL.enabledByDefault)
            assertEquals(1, AppIcon.entries.count { it.enabledByDefault })

            val manifestFile = File("src/main/AndroidManifest.xml")
            assertTrue(manifestFile.isFile)
            val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(manifestFile)
            val aliases = doc.getElementsByTagName("activity-alias")
            val aliasNames =
                (0 until aliases.length).mapNotNull { idx ->
                    (aliases.item(idx) as? Element)?.getAttribute("android:name")?.removePrefix(".")
                }
            assertEquals(AppIcon.entries.map { it.aliasName }.toSet(), aliasNames.toSet())
        } finally {
            Settings.replaceSharedForTest(null)
        }
    }

    @Test
    fun notificationIconAndUpdaterUseAgnizBranding() {
        assertFalse(File("src/main/res/drawable/ic_notification.xml").exists())
        listOf("mdpi", "hdpi", "xhdpi", "xxhdpi", "xxxhdpi").forEach { density ->
            assertTrue(
                "Missing ic_notification.png for $density",
                File("src/main/res/drawable-$density/ic_notification.png").isFile,
            )
        }

        val updaterSource = File("src/main/kotlin/com/agniz/android/update/AppUpdateManager.kt").readText()
        assertFalse(updaterSource.contains("MetrolistGroup/Metrolist", ignoreCase = true))
        assertFalse(updaterSource.contains("metrolist", ignoreCase = true))
        assertTrue(updaterSource.contains("https://api.github.com/repos/Verucaa/Agniz/releases"))
    }

    @Test
    fun v31LauncherBackgroundDoesNotUseMaterialYouAndAboutScreenHidesDebugBadge() {
        val v31Colors = File("src/main/res/values-v31/colors.xml").readText()
        assertFalse(v31Colors.contains("widget_primary_container"))
        assertTrue(v31Colors.contains("ic_launcher_background"))

        val aboutScreen = File("../shared/src/commonMain/kotlin/com/agniz/shared/ui/screens/AboutScreen.kt").readText()
        assertFalse(aboutScreen.contains("build_type_debug"))
    }
}
