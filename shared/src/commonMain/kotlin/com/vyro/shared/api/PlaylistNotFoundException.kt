package com.vyro.shared.api

class PlaylistNotFoundException(
    val playlistId: String,
) : Exception()
