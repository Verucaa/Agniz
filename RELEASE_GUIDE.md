# Agniz Release Guide

## 1. Versioning & Build Metadata
- Version strings live in `gradle.properties` (`appVersion=14.1.0`) and `app/build.gradle.kts` (`versionCode = 156`, `applicationId = "com.aistudio.agniz.krmvqx"`).
- Before tagging a release, bump `versionCode` monotonically, update `appVersion` in `gradle.properties`, and document user-facing changes in `CHANGELOG.md`.

## 2. Signing Configuration
`app/build.gradle.kts` reads release signing credentials from environment variables so no secret key material is stored in Git:

| Variable | Description | Default Fallback |
| --- | --- | --- |
| `KEYSTORE_PATH` | Absolute path to `.jks` / `.keystore` upload key | `${rootDir}/my-upload-key.jks` |
| `STORE_PASSWORD` (or `KEYSTORE_PASSWORD`) | Keystore store password | — |
| `KEY_ALIAS` | Upload key alias inside keystore | `upload` |
| `KEY_PASSWORD` | Private key password | — |

Debug builds continue using the repository's `debugConfig` signing configuration (`debug.keystore`).

## 3. Building Release Artifacts Locally
1. Verify all unit and Robolectric tests pass:
   ```bash
   ./gradlew :app:testDebugUnitTest :shared:jvmSharedTest
   ```
2. Export signing environment variables (or configure secrets in CI / AI Studio Secrets panel), then build APK and Play-ready AAB:
   ```bash
   ./gradlew :app:assembleRelease :app:bundleRelease
   ```
3. Outputs are written to:
   - **APK**: `app/build/outputs/apk/release/`
   - **AAB**: `app/build/outputs/bundle/release/`
   - `verifyReleaseComposeResources` runs automatically after `assembleRelease` to validate bundled Compose Multiplatform string catalogs.

## 4. R8 / ProGuard Notes
- `release` enables `isMinifyEnabled = true` and `isShrinkResources = true` with `app/proguard-rules.pro`.
- Keep rules preserve `com.agniz.shared.scrobble.ScrobbleManager`, Shizuku reflection hooks, and readable crash stack frames (`-dontobfuscate`).

## 5. GPL-3.0 Compliance Checklist
- Retain `LICENSE` and upstream `Metrolist Project` copyright headers in source files.
- Keep the MetrolistGroup/Metrolist GPL-3.0 attribution visible in `AboutScreen`.
- Publish corresponding source code when distributing release APK/AAB binaries.
