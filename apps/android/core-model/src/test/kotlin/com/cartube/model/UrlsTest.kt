package com.cartube.model

import org.junit.Assert.*
import org.junit.Test

class UrlsTest {
    @Test fun acceptsOfficialFormsAndDropsTracking() {
        listOf("https://youtube.com/watch?v=dQw4w9WgXcQ&si=tracking", "https://youtu.be/dQw4w9WgXcQ",
            "https://m.youtube.com/shorts/dQw4w9WgXcQ", "https://youtube.com/live/dQw4w9WgXcQ",
            "https://www.youtube.com/embed/dQw4w9WgXcQ").forEach {
            assertEquals("https://www.youtube.com/watch?v=dQw4w9WgXcQ", YouTubeUrls.parse(it)?.canonical)
        }
    }
    @Test fun rejectsSpoofedHostsAndAmbiguity() {
        listOf("https://youtube.com.evil.test/watch?v=dQw4w9WgXcQ", "https://youtube.com@evil.test/watch?v=dQw4w9WgXcQ",
            "https://youtube.com/watch?v=short", "https://youtube.com/watch?v=dQw4w9WgXcQ&v=aaaaaaaaaaa",
            "https://youtube.com/watch?v=%2Faaaaaaaaaa", "javascript:alert(1)", "https://youtube.com/watch",
            "https://youtube.com:444/watch?v=dQw4w9WgXcQ", "https://youtu.be/dQw4w9WgXcQ/extra").forEach { assertNull(it, YouTubeUrls.parse(it)) }
    }
    @Test fun playlistAndEncoding() {
        assertEquals("PL1234567890", YouTubeUrls.parse("https://youtube.com/playlist?list=PL1234567890")?.playlistId)
        assertEquals("dQw4w9WgXcQ", YouTubeUrls.parse("https://youtube.com/watch?v=%64Qw4w9WgXcQ")?.videoId)
    }
    @Test fun browserSecurity() {
        listOf("http://example.com", "file:///etc/passwd", "intent://example.com", "https://user:pass@example.com", "https://example.com\\@evil.test").forEach { assertNull(SafeUrl.parse(it)) }
        assertNotNull(SafeUrl.parse("example.com/path?q=hello"))
    }
    @Test fun errors() { assertEquals("MissingClientIdentity", PlaybackErrors.name(153)); assertEquals(PlaybackErrors.name(101), PlaybackErrors.name(150)) }
}
