package com.cartube.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.cartube.model.*

class LibraryStore(context: Context, name: String = "cartube.db") : SQLiteOpenHelper(context, name, null, 2) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE bookmarks(url TEXT PRIMARY KEY, title TEXT NOT NULL, created_at INTEGER NOT NULL)")
        db.execSQL("CREATE TABLE history(url TEXT PRIMARY KEY, title TEXT NOT NULL, visited_at INTEGER NOT NULL)")
        createSettings(db)
    }
    private fun createSettings(db: SQLiteDatabase) { db.execSQL("CREATE TABLE IF NOT EXISTS settings(key TEXT PRIMARY KEY,value TEXT NOT NULL)") }
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) { if (oldVersion < 2) createSettings(db) }
    fun bookmarks(): List<Bookmark> = readableDatabase.rawQuery("SELECT url,title,created_at FROM bookmarks ORDER BY created_at DESC LIMIT 500", null).use { c ->
        buildList { while(c.moveToNext()) add(Bookmark(c.getString(0),c.getString(1),c.getLong(2))) }
    }
    fun history(): List<WatchHistory> {
        writableDatabase.delete("history", "visited_at < ?", arrayOf((System.currentTimeMillis()-30L*86400000).toString()))
        return readableDatabase.rawQuery("SELECT url,title,visited_at FROM history ORDER BY visited_at DESC LIMIT 100",null).use { c ->
            buildList { while(c.moveToNext()) add(WatchHistory(c.getString(0),c.getString(1),c.getLong(2))) }
        }
    }
    fun saveBookmark(url: String, title: String) { require(SafeUrl.parse(url) != null); upsert("bookmarks",url,title,"created_at") }
    fun visit(url: String, title: String) { require(SafeUrl.parse(url) != null); upsert("history",url,title,"visited_at") }
    private fun upsert(table: String, url: String, title: String, time: String) {
        val values = ContentValues().apply { put("url",url);put("title",title.take(256));put(time,System.currentTimeMillis()) }
        writableDatabase.insertWithOnConflict(table,null,values,SQLiteDatabase.CONFLICT_REPLACE)
    }
    fun removeBookmark(url: String) { writableDatabase.delete("bookmarks","url = ?",arrayOf(url)) }
    fun clearHistory() { writableDatabase.delete("history",null,null) }
    fun reset() { writableDatabase.beginTransaction(); try { for (table in listOf("history","bookmarks","settings")) writableDatabase.delete(table,null,null); writableDatabase.setTransactionSuccessful() } finally { writableDatabase.endTransaction() } }
    fun setting(key: String, fallback: String): String = readableDatabase.rawQuery("SELECT value FROM settings WHERE key = ?",arrayOf(key)).use { if(it.moveToFirst()) it.getString(0) else fallback }
    fun setSetting(key: String, value: String) { writableDatabase.insertWithOnConflict("settings",null,ContentValues().apply { put("key",key);put("value",value) },SQLiteDatabase.CONFLICT_REPLACE) }
}
