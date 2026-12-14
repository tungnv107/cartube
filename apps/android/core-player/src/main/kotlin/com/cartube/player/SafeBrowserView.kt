package com.cartube.player

import android.annotation.SuppressLint
import android.content.Context
import android.net.http.SslError
import android.webkit.*
import com.cartube.model.SafeUrl

/** Untrusted websites never get a JavaScript/native message bridge. */
@SuppressLint("SetJavaScriptEnabled")
class SafeBrowserView(context: Context, url: String, private val allowed: () -> Boolean,
    private val changed: (String, String, Boolean, Boolean) -> Unit, private val error: (String) -> Unit) : WebView(context) {
    private var disposed = false
    private val chrome = object : FullscreenChromeClient(context,allowed) {
        override fun onProgressChanged(view: WebView?, progress: Int) { if(progress == 100) notifyPage() }
    }
    init {
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.allowFileAccess = false
        settings.allowContentAccess = false
        settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
        settings.mediaPlaybackRequiresUserGesture = true
        settings.javaScriptCanOpenWindowsAutomatically = false
        settings.setSupportMultipleWindows(false)
        settings.safeBrowsingEnabled = true
        CookieManager.getInstance().setAcceptThirdPartyCookies(this,false)
        setDownloadListener { _,_,_,_,_ -> error("DownloadsDisabled") }
        webChromeClient = chrome
        webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest): Boolean {
                val block = !allowed() || SafeUrl.parse(request.url.toString()) == null
                if(block && request.isForMainFrame) error("BlockedNavigation")
                return block
            }
            override fun onPageFinished(view: WebView?, url: String?) { notifyPage() }
            override fun onReceivedSslError(view: WebView?, handler: SslErrorHandler, error: SslError?) { handler.cancel(); this@SafeBrowserView.error("TlsError") }
            override fun onReceivedError(view: WebView?, request: WebResourceRequest, failure: WebResourceError?) { if(request.isForMainFrame) error("NetworkError") }
        }
        navigate(url)
    }
    private fun notifyPage() { if(!disposed && allowed()) url?.takeIf { SafeUrl.parse(it)!=null }?.let { changed(it,title ?: it,canGoBack(),canGoForward()) } }
    fun navigate(value: String) { if(!disposed && allowed()) SafeUrl.parse(value)?.let { loadUrl(it.toASCIIString()) } ?: error("InvalidHttpsUrl") }
    fun release() { if(disposed)return; disposed=true; chrome.onHideCustomView(); stopLoading(); loadUrl("about:blank"); onPause(); removeAllViews(); destroy() }
}
