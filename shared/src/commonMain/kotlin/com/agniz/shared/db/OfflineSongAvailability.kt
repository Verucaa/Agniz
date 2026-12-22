package com.agniz.shared.db

fun interface OfflineSongAvailability {
    suspend fun songIds(): Set<String>
}
