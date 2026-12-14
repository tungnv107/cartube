package com.cartube.data
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
class LibraryStoreTest {
    @Test fun persistsDeletesAndMigratesV1() {
        val c = InstrumentationRegistry.getInstrumentation().targetContext
        c.deleteDatabase("test.db")
        c.openOrCreateDatabase("test.db",0,null).use { db ->
            db.execSQL("CREATE TABLE bookmarks(url TEXT PRIMARY KEY,title TEXT NOT NULL,created_at INTEGER NOT NULL)")
            db.execSQL("CREATE TABLE history(url TEXT PRIMARY KEY,title TEXT NOT NULL,visited_at INTEGER NOT NULL)")
            db.version = 1
        }
        LibraryStore(c,"test.db").use { it.saveBookmark("https://example.com","User title"); it.setSetting("language","en") }
        LibraryStore(c,"test.db").use { assertEquals(1,it.bookmarks().size);assertEquals("en",it.setting("language","vi"));it.visit("https://example.com","Page");it.clearHistory();assertTrue(it.history().isEmpty());it.reset();assertTrue(it.bookmarks().isEmpty()) }
        c.deleteDatabase("test.db")
    }
}
