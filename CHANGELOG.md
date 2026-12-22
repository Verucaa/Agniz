# Changelog

All notable changes to **Agniz** are documented in this file.
Agniz is built upon the open-source [Metrolist](https://github.com/MetrolistGroup/Metrolist) codebase under the GNU General Public License v3.0 (GPL-3.0).

## [14.1.0-agniz.1] — Initial Agniz Rebrand & Liquid Glass UI

### Added
- **Liquid Glass Design System (`com.agniz.shared.ui.theme.LiquidGlass`)**:
  - Added `AgnizGlassTokens`, `rememberAgnizGlassTokens`, `Modifier.agnizLiquidGlass`, and `AgnizAmbientAuraBackdrop` using pure Compose Multiplatform drawing primitives (`drawWithCache` / `drawBehind`).
  - Added `LiquidGlassEnabledKey` (`liquidGlassEnabled`, enabled by default) with a toggle under **Settings → Appearance → Theme** (`settings_liquid_glass`) and backup/restore preservation.
- **Agniz Identity & Brand System**:
  - Adaptive launcher icons, monochrome attribution drawable, and splash theme (`Theme.Agniz.Starting`).
  - Bundled typography (`Space Grotesk`, `Plus Jakarta Sans`, `JetBrains Mono`) and Sky Cyan default palette (`#38BDF8` / `#0EA5E9`).
  - Explicit GPL-3.0 attribution card for MetrolistGroup/Metrolist in `AboutScreen`.
- **Automated Verification & Release Pipeline**:
  - Added KMP tests (`LiquidGlassSettingsTest`) and Robolectric branding/theme verification (`AgnizBrandingAndThemeTest`).
  - Added GitHub Actions Android CI workflow (`.github/workflows/android.yml`) and release documentation (`RELEASE_GUIDE.md`).

### Changed
- Renamed application packages and brand references from `com.metrolist.music` / `com.metrolist.shared` to `com.agniz.android` / `com.agniz.shared` with application ID `com.aistudio.agniz.krmvqx`.
- Enabled floating navigation bar (`floatingNavBar`) and floating top bar (`floatingTopBar`) by default for the Liquid Glass spatial aesthetic.
- Applied Liquid Glass frosted fills, specular gradient rim borders, and ambient aura backdrops across floating bars, mini players, player controls, lyrics overlay controls, Home, Search, Library, Playlist/Album headers, Settings, and About screens.
- Updated `BottomSheet` mini-player container morph interpolation so translucent glass colors transition smoothly without snapping to opaque alpha at rest.
