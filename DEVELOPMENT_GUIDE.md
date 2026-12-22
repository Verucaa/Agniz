# Development Guide — Agniz

## Prerequisites
- **JDK**: Java 25 (`ADOPTIUM` / Temurin), matching Gradle toolchains in `build.gradle.kts`, `app/build.gradle.kts`, and `shared/build.gradle.kts`.
- **Android SDK**: `compileSdk 36.1`, `targetSdk 36`, `minSdk 24`.

## Common Commands
- **Compile Android Debug**:
  ```bash
  ./gradlew :app:assembleDebug
  ```
- **Run Kotlin/Compose Verification Tests**:
  ```bash
  ./gradlew :app:testDebugUnitTest --tests "com.agniz.android.AgnizBrandingAndThemeTest"
  ./gradlew :shared:testAndroidHostTest --tests "com.agniz.shared.settings.LiquidGlassSettingsTest"
  ```
- **Ktlint Check**:
  ```bash
  ./gradlew ktlintCheck
  ```

## UI & KMP Conventions
- **Shared UI (`:shared/src/commonMain/`)**: Use pure Compose Multiplatform APIs (`drawWithCache`, `drawBehind`, `MaterialTheme`, `Brush`) without importing `android.*`.
- **Liquid Glass System (`LiquidGlass.kt`)**:
  - Use `rememberAgnizGlassTokens(...)` for `Surface`, `Card`, and button fills/borders.
  - Use `Modifier.agnizLiquidGlass(shape, drawFill = false)` for crisp 1.dp specular rims on scrollable list/grid items to avoid per-item offscreen blur overhead.
  - Honor `Settings.shared.liquidGlassEnabled` so users can toggle translucent glass effects anytime.
- **GPL-3.0 Compliance**: Preserve existing `Metrolist Project (C) 2026` headers and `LICENSE`.
