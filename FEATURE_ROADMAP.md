# Feature Roadmap — Agniz

## Completed Milestones
- **Phase 1 — Codebase Audit**: Imported `MetrolistGroup/Metrolist` + submodules and audited modules, dependencies, Room schema, Media3 engine, and Compose navigation.
- **Phase 2 — Documentation**: Authored overview, architecture, codebase analysis, database, API, roadmap, and development documentation.
- **Phase 3 — Rebranding & Build Alignment**:
  - Migrated packages to `com.agniz.android` / `com.agniz.shared` / `com.agniz.opus` (`com.aistudio.agniz.krmvqx`).
  - Added custom adaptive launcher icon, splash palette (`#07131D`), bundled Google Fonts (`Space Grotesk`, `Plus Jakarta Sans`, `JetBrains Mono`), Sky Cyan (`#38BDF8`) seed colors, and GPL-3.0 upstream attribution in `AboutScreen`.
- **Phase 4 — Liquid Glass UI/UX**:
  - Built GPU-friendly KMP `AgnizGlassTokens`, `Modifier.agnizLiquidGlass`, and `AgnizAmbientAuraBackdrop`.
  - Applied across navigation bars/rails, floating top bar, mini players, full player controls, lyrics overlays, Home, Search, Library, Playlist/Album headers, Settings, and About screens, controlled by `Settings.shared.liquidGlassEnabled`.
- **Phase 5 & 6 — Stabilization & Verification**:
  - Verified clean compilation across `:shared` and `:app` and added KMP + Robolectric verification suites (`LiquidGlassSettingsTest`, `AgnizBrandingAndThemeTest`).
- **Phase 7 — Release Engineering**:
  - Added `CHANGELOG.md`, `.github/workflows/android.yml`, and `RELEASE_GUIDE.md`.

## Future Enhancements
- User-tunable glass opacity/frost intensity slider under **Appearance Settings**.
- Dynamic animated aurora shader backdrop option for API 33+ AGSL devices.
- Expanded Compose UI Robolectric CUJ test coverage across Library filtering and Playlist queue actions.
