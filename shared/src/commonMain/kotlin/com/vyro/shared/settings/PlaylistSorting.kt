package com.vyro.shared.settings

import com.vyro.shared.model.CollectionSort
import com.vyro.shared.model.PlaylistSongSort
import com.vyro.shared.model.SortDirection
import kotlinx.serialization.Serializable

@Serializable
data class SavedPlaylistSongSorting(
    val sort: PlaylistSongSort,
    val direction: SortDirection,
)

@Serializable
data class SavedPlaylistCollectionSorting(
    val sort: CollectionSort,
    val direction: SortDirection,
)
