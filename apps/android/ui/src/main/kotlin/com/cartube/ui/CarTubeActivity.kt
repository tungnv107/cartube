package com.cartube.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import com.cartube.data.LibraryStore
import com.cartube.safety.*

abstract class CarTubeActivity : ComponentActivity() {
    abstract val surface: Surface
    var restriction by mutableStateOf(Restriction.Unknown); private set
    var foreground by mutableStateOf(false); private set
    var incoming by mutableStateOf<String?>(null); private set
    var stopPlayback: () -> Unit = {}
    lateinit var store: LibraryStore; private set
    val playback = PlaybackSession(PlaybackContext(Surface.Phone))
    private fun current() = PlaybackContext(surface, Capability.Supported, restriction, true, foreground, true)
    fun canPlay(): Boolean = PlaybackPolicy.evaluate(current()).allowed
    fun updateRestriction(value: Restriction) {
        if (value != restriction) { stopPlayback(); restriction = value; playback.update(current()) }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        store = LibraryStore(this)
        receive(intent)
        setContent { CarTubeApp(this) }
    }
    override fun onResume() { super.onResume(); foreground=true; playback.update(current()) }
    override fun onPause() {
        foreground=false; playback.revoke(); stopPlayback()
        super.onPause()
    }
    override fun onNewIntent(intent: Intent) { super.onNewIntent(intent); stopPlayback(); receive(intent) }
    private fun receive(intent: Intent?) { incoming = when(intent?.action) { Intent.ACTION_SEND -> intent.getStringExtra(Intent.EXTRA_TEXT); Intent.ACTION_VIEW -> intent.dataString; else -> null }?.take(4096) }
    fun consumedIncoming() { incoming = null }
    override fun onDestroy() { stopPlayback(); store.close(); super.onDestroy() }
}
