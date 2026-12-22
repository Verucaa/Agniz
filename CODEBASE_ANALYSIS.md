# Codebase Analysis — Agniz

## Upstream Audit Summary
Imported from `MetrolistGroup/Metrolist` (`main`) with two Git submodules (`metroproto` and `opusDecoder/src/main/jni/libopus`).

### Key Structural Adaptations for AI Studio Android
1. **Application Module Mapping**: Upstream `androidApp/` mapped to `:app/` (`settings.gradle.kts`) with `:desktopApp` omitted from Gradle evaluation for focused Android builds while leaving `:shared` KMP code intact and cross-platform compatible.
2. **SDK & Signing Alignment**:
   - `compileSdk` aligned to Android SDK `36.1` across `:app`, `:shared`, and `:opusDecoder`, with `targetSdk = 36` and `minSdk = 24`.
   - Retained `signingConfigs` (`release` driven by `KEYSTORE_PATH`/`STORE_PASSWORD`/`KEY_ALIAS`/`KEY_PASSWORD` env vars, and `debugConfig` using `debug.keystore`).
   - Added `check*AarMetadata` exclusion in `:app` for cross-module KMP/native dependency compatibility.
3. **Attribution & License Integrity**:
   - `LICENSE` (GNU GPL-3.0), upstream file copyright notices (`Metrolist Project (C) 2026`), third-party license bundles (`glyphmind`, `google-sans-flex`, `openscreens`), `com.metrolist.innertubex`, and `com.metrolist.music.listentogether.proto` remain preserved.

### Navigation & Playback Engines
- **Navigation**: `Navigation.kt` wraps Material 3 `AdaptiveNavigationScaffold` (`FloatingNavigationBar` on compact screens when `floatingNavBar = true`, adaptive `NavigationRail` on medium/expanded layouts) with Navigation 3 runtime/UI (`NavDisplay`).
- **Playback**: Media3 ExoPlayer (`libs.media3.exoplayer`) + `:opusDecoder` JNI + MediaSession + Android Auto (`AgnizCarAppService`).
