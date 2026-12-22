# Database Structure — Agniz

## Local Persistence Engine
Agniz uses **AndroidX Room 3 (`3.0.3`)** configured in `:shared` (`MusicDatabase`, schema directory `shared/schemas/com.agniz.shared.db.MusicDatabase`) alongside **Multiplatform Settings** (`Settings.kt`) for reactive user preferences.

## Core Database Entities (Room)
- **`song` / `SongEntity`**: Stores track metadata (`id`, `title`, `duration`, `thumbnailUrl`, `albumId`, `albumName`, `liked`, `likedDate`, `totalPlayTime`, `inLibrary`, `isLocal`, `dateDownload`, etc.).
- **`album` / `AlbumEntity` & `artist` / `ArtistEntity`**: Library-saved and cached album/artist metadata plus join maps (`song_artist_map`, `song_album_map`, `album_artist_map`).
- **`playlist` / `PlaylistEntity` & `playlist_song_map`**: User-created, synced, and auto playlists with ordered `position` mappings.
- **`event` / `EventEntity` & `play_count`**: Listening history events and aggregated play statistics for Quick Picks and stats screens.
- **`search_history`**: Local search query history with insertion timestamps.
- **`lyrics` / `LyricsEntity` & `format` / `FormatEntity`**: Cached synchronized lyrics payloads and audio stream format/codec metadata (`itag`, `mimeType`, `bitrate`, `loudnessDb`, `contentLength`).
- **`recognition_history`**: Saved song recognition matches.

## Schema Migrations & Compatibility
- Historical Room JSON schemas remain exported under `shared/schemas/com.agniz.shared.db.MusicDatabase/` for deterministic migration verification (`GenerateRoomMigrationTestSchemas`).
- Legacy Android preferences automatically migrate via `migrateLegacySettings(...)` in `:shared`, preserving backup portability (`PortableSettings`).
