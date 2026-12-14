package com.cartube.model

enum class VideoSource { YouTube, Licensed }
data class VideoItem(val id: String, val source: VideoSource, val url: String, val title: String)
data class Bookmark(val url: String, val title: String, val createdAt: Long)
data class WatchHistory(val url: String, val title: String, val visitedAt: Long)
data class BrowserTab(val id: String, val url: String)
data class UserSettings(val language: String = "vi", val theme: String = "system")
data class YouTubeLink(val videoId: String?, val playlistId: String?) {
    val canonical: String get() = if (videoId != null) "https://www.youtube.com/watch?v=$videoId" +
        (playlistId?.let { "&list=$it" } ?: "") else "https://www.youtube.com/playlist?list=$playlistId"
}
