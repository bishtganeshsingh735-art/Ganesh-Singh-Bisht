package com.gblpahadimusic

import android.net.Uri

data class MusicPlatform(
    val name: String,
    val searchUrl: (String) -> String,
)

data class Release(
    val title: String,
    val detail: String,
    val artworkLabel: String,
    val platformUrls: Map<String, String>,
)

data class MusicVideo(
    val title: String,
    val youtubeUrl: String,
)

object ArtistCatalog {
    const val artistName = "GBL Ganesh Singh Bisht"
    const val youtubeChannelUrl: String? = null

    val platforms = listOf(
        MusicPlatform("YouTube", { query ->
            "https://www.youtube.com/results?search_query=${Uri.encode(query)}"
        }),
        MusicPlatform("Spotify", { query ->
            "https://open.spotify.com/search/${Uri.encode(query)}"
        }),
        MusicPlatform("JioSaavn", { query ->
            "https://www.jiosaavn.com/search/song/${Uri.encode(query)}"
        }),
        MusicPlatform("Apple Music", { query ->
            "https://music.apple.com/us/search?term=${Uri.encode(query)}"
        }),
        MusicPlatform("Amazon Music", { query ->
            "https://music.amazon.com/search/${Uri.encode(query)}"
        }),
    )

    // Add verified releases here. Each populated platform URL opens that exact release.
    val releases = emptyList<Release>()
    val videos = emptyList<MusicVideo>()

    fun artistSearchUrl(platform: MusicPlatform): String =
        platform.searchUrl(artistName)
}
