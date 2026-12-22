# Architecture — Agniz

## Multi-Module Structure
- **`:app` (`com.agniz.android`)**: Android application entry point (`MainActivity`, `App`, `AgnizApp`, `Navigation`, `AgnizCarAppService`, Media3 playback service, widgets, Android-specific screens/settings).
- **`:shared` (`com.agniz.shared`)**: Kotlin Multiplatform shared module holding models, Room database schema/DAOs (`MusicDatabase`), settings store (`Settings` + `PreferenceKeys`), playback/lyrics/sync domain logic, Compose Multiplatform resources, and shared Liquid Glass UI components (`LiquidGlass.kt`, `HomeContent`, `SearchScreen`, `LibraryContent`, `MiniPlayer`, `ExpressiveMiniPlayer`, `PlayerControls`, `LyricsView`, `SharedSettingsScreen`, `AboutScreen`).
- **`:opusDecoder` (`com.agniz.opus`)**: Vendored Media3 native `libopus` JNI decoder (`opusDecoder/src/main/jni/libopus` submodule) for low-overhead in-process Opus decoding.
- **`:listenTogetherProto` & `metroproto`**: Protobuf lite definitions compiled for real-time Listen Together room synchronization.

## Layered Flow
1. **UI Layer (Jetpack Compose / Compose Multiplatform)**: Consumes `AgnizTheme` (`MaterialExpressiveTheme`), `agnizLiquidGlass` modifiers, and `AgnizAmbientAuraBackdrop`. Uses `StateFlow` / Compose state snapshots (`collectAsStateWithLifecycle`) without blocking main-thread rendering.
2. **State & Service Layer**: Coordinates Media3 playback (`PlayerConnection`, `MusicService`), background downloads, scrobbling, and Listen Together WebSocket clients via Kotlin Coroutines and Koin DI.
3. **Data & API Layer**: Room (`MusicDatabase`) stores songs, albums, artists, playlists, history, lyrics, and format metadata; `Settings` (`multiplatform-settings`) manages typed reactive preferences; `InnerTubeX` and lyrics clients handle network fetches via Ktor/OkHttp.
