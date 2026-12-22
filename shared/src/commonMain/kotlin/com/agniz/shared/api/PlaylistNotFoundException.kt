package com.agniz.shared.api

class PlaylistNotFoundException(
    val playlistId: String,
) : Exception()
