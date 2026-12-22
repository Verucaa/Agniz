package com.agniz.android.playback

import com.agniz.shared.model.SongItem
import com.agniz.shared.playback.PlaybackErrorContext
import com.agniz.shared.youtube.playback.PlaybackResource

internal object PlaybackErrorReporter {
    fun setActivePlayback(
        song: SongItem,
        resource: PlaybackResource?,
    ) = Unit

    fun clearActivePlayback() = Unit

    fun report(
        error: Throwable,
        context: PlaybackErrorContext,
    ) = Unit
}
