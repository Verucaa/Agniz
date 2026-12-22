# API & Integration Documentation — Agniz

## 1. Catalog & Streaming Client (`InnerTubeX`)
- **Artifact**: `com.github.MetrolistGroup.innertubex:innertubex` (JitPack dependency pinned in `gradle.properties` via `innerTubeXVersion`).
- **Role**: Provides browse feeds (Home, Moods, Charts), search queries/suggestions, artist/album/playlist metadata, continuation pagination, and stream endpoint resolution via Ktor/OkHttp.
- **Auth**: Optional cookie/session-based YouTube Music authentication (`innerTubeCookie`, `visitorData`, `dataSyncId`, `authUser`) with token parsing (`TokenLoginParsing.kt`).

## 2. Lyrics Providers
Configurable provider pipeline (`LyricsProvider` enum in `:shared`) orchestrated with user-configurable priority (`lyricsProviderOrder`, `lyricsEnabledProviders`):
- Synchronized & plain providers: **LRCLIB**, **KuGou**, **BetterLyrics**, **Lyprio**, **Unison**, **PaxSenix**, **LrcRed**, and YouTube Captions.
- Optional AI translation/romanization settings (`lyricsAiProvider`, `lyricsAiModel`, `lyricsAiTargetLanguage`) preserved cleanly from upstream.

## 3. Integrations & Protocols
- **Listen Together (`listenTogetherProto`)**: Binary protobuf WebSocket protocol for host/guest synchronized playback rooms.
- **Scrobbling (`ScrobbleManager`)**: Last.fm / ListenBrainz session and scrobble integration.
- **Media3 & System Surfaces**: `MediaSession`, `MediaArtworkProvider`, Android Auto (`AgnizCarAppService`), and App Widgets.
- **Networking**: Ktor Client (`OkHttp`/`CIO`/WebSockets) + `kotlinx.serialization` JSON + Coil 3 image loader.
