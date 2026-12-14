package com.cartube.player

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.webkit.*
import android.widget.Button
import android.widget.FrameLayout

/** Official WebChromeClient fullscreen contract; teardown is owned by the visible WebView. */
open class FullscreenChromeClient(context: Context, private val permitted: () -> Boolean) : WebChromeClient() {
    private val activity = generateSequence(context) { (it as? ContextWrapper)?.baseContext }.filterIsInstance<Activity>().firstOrNull()
    private var overlay: FrameLayout? = null
    private var callback: CustomViewCallback? = null
    override fun onShowCustomView(view: View, callback: CustomViewCallback) {
        val host=activity?.window?.decorView as? ViewGroup
        if(host==null || !permitted() || overlay!=null) {callback.onCustomViewHidden();return}
        this.callback=callback
        overlay=FrameLayout(activity!!).apply {
            setBackgroundColor(Color.BLACK)
            val touchSize=(48*resources.displayMetrics.density).toInt()
            addView(view,FrameLayout.LayoutParams(-1,-1).apply {topMargin=touchSize})
            addView(Button(context).apply {text="✕";contentDescription="Exit fullscreen";setOnClickListener{onHideCustomView()}},FrameLayout.LayoutParams(touchSize,touchSize,Gravity.TOP or Gravity.END))
            host.addView(this,ViewGroup.LayoutParams(-1,-1))
        }
    }
    override fun onHideCustomView() {overlay?.let {(it.parent as? ViewGroup)?.removeView(it)};overlay=null;callback?.onCustomViewHidden();callback=null}
    override fun onPermissionRequest(request: PermissionRequest) {request.deny()}
    override fun onGeolocationPermissionsShowPrompt(origin: String?, callback: GeolocationPermissions.Callback) {callback.invoke(origin,false,false)}
}
