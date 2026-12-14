package com.cartube.player

import android.annotation.SuppressLint
import android.content.Context
import android.net.http.SslError
import android.webkit.*
import android.view.ViewGroup
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import com.cartube.model.YouTubeLink
import org.json.JSONObject
import java.util.UUID

@SuppressLint("SetJavaScriptEnabled")
class YouTubeView(context: Context, link: YouTubeLink, language: String, private val permitted: () -> Boolean,
    private val event: (String, Int?) -> Unit) : WebView(context) {
    private val session = UUID.randomUUID().toString()
    private val origin = "https://${context.packageName.lowercase()}"
    private var disposed = false
    private val chrome = FullscreenChromeClient(context,permitted)
    init {
        layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.allowFileAccess = false
        settings.allowContentAccess = false
        settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
        settings.mediaPlaybackRequiresUserGesture = true
        settings.setSupportMultipleWindows(false)
        CookieManager.getInstance().setAcceptThirdPartyCookies(this, false)
        webChromeClient = chrome
        webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest): Boolean {
                // Player frames may navigate only within HTTPS YouTube. Top-level navigation is never trusted.
                return if (request.isForMainFrame) true else request.url.scheme != "https" ||
                    request.url.host !in setOf("www.youtube.com", "www.youtube-nocookie.com", "accounts.google.com")
            }
            override fun onReceivedSslError(view: WebView?, handler: SslErrorHandler, error: SslError?) { handler.cancel(); event("tlsError", null) }
            override fun onReceivedError(view: WebView?, request: WebResourceRequest, error: WebResourceError?) { if(request.isForMainFrame) event("networkError", null) }
        }
        if (WebViewFeature.isFeatureSupported(WebViewFeature.WEB_MESSAGE_LISTENER)) {
            WebViewCompat.addWebMessageListener(this, "CarTubeBridge", setOf(origin)) { _, message, sourceOrigin, mainFrame, _ ->
                val text = message.data ?: return@addWebMessageListener
                if (disposed || !mainFrame || sourceOrigin.toString().trimEnd('/') != origin || text.length > 2048) return@addWebMessageListener
                runCatching {
                    val data = JSONObject(text)
                    if(data.optInt("version") != 1 || data.optString("session") != session) return@runCatching
                    val type = data.optString("type")
                    if(type !in setOf("ready","state","error","autoplayBlocked","networkError")) return@runCatching
                    if (!permitted()) { release(); return@runCatching }
                    event(type, if(data.isNull("value")) null else data.getInt("value"))
                }
            }
            val config = JSONObject().put("session",session).put("origin",origin).put("language",language)
                .put("videoId",link.videoId ?: JSONObject.NULL).put("playlistId",link.playlistId ?: JSONObject.NULL)
            val html = context.assets.open("youtube-player.html").bufferedReader().use { it.readText() }
                .replace("__CONFIG__",config.toString()).replace("__NONCE__",session)
            if(permitted()) loadDataWithBaseURL("$origin/", html, "text/html", "UTF-8", null)
        } else event("unsupportedWebView", null)
    }
    fun release() {
        if (disposed) return
        disposed = true
        chrome.onHideCustomView()
        stopLoading()
        evaluateJavascript("window.CarTube && window.CarTube.stop()", null)
        loadUrl("about:blank")
        onPause()
        removeAllViews()
        destroy()
    }
}
