package com.vyro.android.playback

import com.vyro.shared.model.SongItem
import com.vyro.shared.playback.PlaybackErrorContext
import com.vyro.shared.youtube.playback.PlaybackResource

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
