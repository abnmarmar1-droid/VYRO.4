package com.vyro.shared.db

fun interface OfflineSongAvailability {
    suspend fun songIds(): Set<String>
}
