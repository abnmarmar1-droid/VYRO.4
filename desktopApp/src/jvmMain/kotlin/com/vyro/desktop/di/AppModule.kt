/**
 * Vyro Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.vyro.desktop.di

import com.vyro.desktop.state.playback.PlayerState
import com.vyro.desktop.storage.DownloadManager
import com.vyro.desktop.storage.SongCacheManager
import com.vyro.desktop.storage.desktopSongOfflineAvailability
import com.vyro.desktop.youtube.DesktopPageBoundTokenRuntime
import com.metrolist.innertubex.extraction.TokenProvider
import com.vyro.shared.db.MusicDatabase
import com.vyro.shared.db.OfflineSongAvailability
import com.vyro.shared.db.daos.DatabaseDao
import com.vyro.shared.db.getDatabaseBuilder
import com.vyro.shared.youtube.playback.DesktopTokenProvider
import com.vyro.shared.youtube.playback.LocalAudioSource
import org.koin.dsl.module

val composeStateModule =
    module {
        single<MusicDatabase> { getDatabaseBuilder().build() }
        single<LocalAudioSource> {
            LocalAudioSource { id, song ->
                DownloadManager.getLocalPlaybackResource(id, song) ?: SongCacheManager.getCachedPlaybackResource(id, song)
            }
        }
        single<DatabaseDao> { get<MusicDatabase>().dao() }
        single<OfflineSongAvailability> { desktopSongOfflineAvailability(get()) }
        single { DesktopPageBoundTokenRuntime() }
        single<TokenProvider> {
            DesktopTokenProvider(get<DesktopPageBoundTokenRuntime>()) {
                val queue = PlayerState.queue.snapshots.value
                queue.displayedItems
                    .asSequence()
                    .drop(queue.currentIndex + 1)
                    .take(2)
                    .map { it.id }
                    .toList()
            }
        }
    }
