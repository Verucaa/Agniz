# Project Overview — Agniz

## Summary
**Agniz** is an independent Android music streaming and local library player derived from the open-source [Metrolist](https://github.com/MetrolistGroup/Metrolist) Kotlin Multiplatform (KMP) codebase (`appVersion = 14.1.0`) under the **GNU General Public License v3.0 (GPL-3.0)**.

## Identity
- **Application Name:** Agniz
- **Android Application ID:** `com.aistudio.agniz.krmvqx`
- **Primary Packages:** `com.agniz.android` (`:app`), `com.agniz.shared` (`:shared`), `com.agniz.opus` (`:opusDecoder`), `com.agniz.listentogether`
- **Visual System:** Material 3 Expressive with **Liquid Glass** translucent surfaces, 1.dp specular gradient rim strokes, dynamic Sky Cyan (`#38BDF8`) / artwork seed theming, and Space Grotesk + Plus Jakarta Sans + JetBrains Mono bundled typography.

## Core Capabilities Preserved from Upstream
- Music catalog browsing, Home recommendations, Search, Library management, and Playlists via InnerTubeX.
- Background playback, MediaSession, Android Auto (`AgnizCarAppService`), and adaptive Home/Library/Player UI.
- Multi-provider synchronized lyrics (`LRCLIB`, `KuGou`, `BetterLyrics`, `Unison`, `PaxSenix`, etc.) and optional AI translation/romanization.
- Local offline persistence using Room (`MusicDatabase`) plus cross-platform key-value `Settings`.
- Audio caching, local media scanning, Equalizer (`MetroEq`), Listen Together protobuf real-time sessions, and backup/restore.
