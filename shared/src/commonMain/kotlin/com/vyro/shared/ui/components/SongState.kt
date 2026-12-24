package com.vyro.shared.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import com.vyro.shared.model.SongItem
import com.vyro.shared.playlist.LibraryBookmarkMutations
import com.vyro.shared.state.SongLibraryState
import com.vyro.shared.state.SongLikeState
import com.vyro.shared.state.SongMetadataState

@Composable
fun SongLikeState.isLikedAsState(songId: String): Boolean {
    val ids = likedSongIds.collectAsState().value
    val preview = remotePreview.collectAsState().value
    return songId.isNotBlank() && (songId in ids || preview?.containsKey(songId) == true)
}

@Composable
fun SongLikeState.isDislikedAsState(songId: String): Boolean = songId.isNotBlank() && songId in dislikedSongIds.collectAsState().value

@Composable
fun SongLibraryState.isInLibraryAsState(song: SongItem): Boolean {
    val storedInLibrary = SongMetadataState.isInLibraryAsState(song)
    return LibraryBookmarkMutations.choice("song:${song.id}") ?: storedInLibrary
}
