package com.cartube.model

import java.net.URI
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

object SafeUrl {
    fun parse(input: String): URI? = runCatching {
        val text = input.trim()
        require(text.length in 1..4096 && text.none { it.isISOControl() } && !text.contains('\\'))
        val uri = URI(if (text.contains("://")) text else "https://$text")
        require(uri.scheme.equals("https", true) && uri.host != null && uri.rawUserInfo == null)
        require(uri.port == -1 || uri.port == 443)
        require(uri.host.contains('.') && !uri.host.endsWith('.'))
        uri
    }.getOrNull()
}

object YouTubeUrls {
    private val id = Regex("[A-Za-z0-9_-]{11}")
    private val playlist = Regex("[A-Za-z0-9_-]{10,128}")
    private val hosts = setOf("youtube.com", "www.youtube.com", "m.youtube.com", "music.youtube.com")
    fun parse(input: String): YouTubeLink? = runCatching {
        val uri = SafeUrl.parse(input) ?: return null
        val host = uri.host.lowercase()
        require(host in hosts || host == "youtu.be")
        val query = (uri.rawQuery ?: "").split('&').filter { it.isNotEmpty() }.map {
            val parts = it.split('=', limit = 2)
            URLDecoder.decode(parts[0], StandardCharsets.UTF_8) to
                URLDecoder.decode(parts.getOrElse(1) { "" }, StandardCharsets.UTF_8)
        }
        require(query.filter { it.first == "v" || it.first == "list" }.groupBy { it.first }.values.all { it.size == 1 })
        val params = query.toMap()
        val path = uri.path.trimEnd('/')
        val parts = path.split('/').filter { it.isNotEmpty() }
        val video = when {
            host == "youtu.be" && parts.size == 1 -> parts[0]
            host in hosts && path == "/watch" -> params["v"]
            host in hosts && parts.size == 2 && parts[0] in setOf("shorts", "live", "embed") -> parts[1]
            host in hosts && path == "/playlist" -> null
            else -> return null
        }
        val list = params["list"]
        require(video == null || id.matches(video))
        require(list == null || playlist.matches(list))
        require(video != null || (path == "/playlist" && list != null))
        YouTubeLink(video, list)
    }.getOrNull()
}

object PlaybackErrors {
    fun name(code: Int): String = when (code) {
        2 -> "InvalidParameter"
        5 -> "Html5Playback"
        100 -> "UnavailableOrPrivate"
        101, 150 -> "EmbeddingNotAllowed"
        153 -> "MissingClientIdentity"
        else -> "ProviderError"
    }
}
