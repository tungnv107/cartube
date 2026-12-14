package com.cartube.mobile

import android.content.Intent
import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.*
import com.cartube.player.YouTubeView
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

@RunWith(AndroidJUnit4::class)
class MobileSmokeTest {
    private fun findWeb(v:View):WebView? {
        if(v is WebView)return v
        if(v is ViewGroup)for(i in 0 until v.childCount)findWeb(v.getChildAt(i))?.let{return it}
        return null
    }
    private fun share(value:String):Intent = Intent(InstrumentationRegistry.getInstrumentation().targetContext,MainActivity::class.java)
        .setAction(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,value)
    @Test fun shareYouTubeCreatesTrustedPlayerAndBackgroundDestroysWebView() {
        val device=UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
        ActivityScenario.launch<MainActivity>(share("https://youtu.be/M7lc1UVf-VE")).use {scenario ->
            assertTrue(device.wait(Until.hasObject(By.text("Mở")),15000))
            device.findObject(By.text("Mở")).click()
            assertTrue(device.wait(Until.hasObject(By.text("Lưu yêu thích")),15000))
            scenario.onActivity {assertTrue(findWeb(it.window.decorView) is YouTubeView)}
            // Read only our wrapper's iframe geometry, never inject into the YouTube document.
            var fillsViewport=false
            var geometry="not evaluated"
            val layoutDeadline=System.currentTimeMillis()+25000
            while(!fillsViewport && System.currentTimeMillis()<layoutDeadline) {
                val latch=CountDownLatch(1)
                scenario.onActivity {findWeb(it.window.decorView)?.evaluateJavascript("(() => { const f=document.querySelector('iframe'); const r=f?.getBoundingClientRect(); return JSON.stringify({found:!!f,id:f?.id,width:r?.width,height:r?.height,viewportWidth:innerWidth,viewportHeight:innerHeight,mode:document.compatMode,ok:!!r && r.height>=200 && r.width>=200 && Math.abs(r.height-innerHeight)<2 && Math.abs(r.width-innerWidth)<2}); })()") {value->geometry=value;fillsViewport=value.contains("\\\"ok\\\":true");latch.countDown()}}
                latch.await(2,TimeUnit.SECONDS)
                if(!fillsViewport)Thread.sleep(250)
            }
            assertTrue("Official iframe must fill its visible WebView viewport: $geometry",fillsViewport)
            device.findObject(By.text("Lưu yêu thích")).click()
            scenario.onActivity {assertTrue(it.store.bookmarks().any {b->b.url=="https://www.youtube.com/watch?v=M7lc1UVf-VE"})}
            scenario.moveToState(Lifecycle.State.CREATED);scenario.moveToState(Lifecycle.State.RESUMED)
            assertTrue(device.wait(Until.hasObject(By.text("Mở")),15000))
            scenario.onActivity {assertNull(findWeb(it.window.decorView))}
        }
    }
    @Test fun httpsBrowserLoadsActualPageAndTabSwitchDisposesPreviousWebView() {
        val device=UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
        ActivityScenario.launch<MainActivity>(share("https://www.youtube.com/t/terms")).use {scenario ->
            assertTrue(device.wait(Until.hasObject(By.text("Mở")),15000))
            device.findObject(By.text("Mở")).click()
            assertTrue(device.wait(Until.hasObject(By.text("+ Tab")),15000))
            var loaded=false
            val deadline=System.currentTimeMillis()+25000
            while(!loaded && System.currentTimeMillis()<deadline) {
                val latch=CountDownLatch(1)
                scenario.onActivity {findWeb(it.window.decorView)?.evaluateJavascript("document.body ? document.body.innerText : ''") {text->loaded=text.contains("YouTube") && text.length>500;latch.countDown()}}
                latch.await(2,TimeUnit.SECONDS)
                if(!loaded)Thread.sleep(250)
            }
            assertTrue("Actual HTTPS page did not load",loaded)
            var old:WebView?=null
            scenario.onActivity {old=findWeb(it.window.decorView)}
            device.findObject(By.text("+ Tab")).click()
            assertTrue(device.wait(Until.hasObject(By.text("Tab 2/2")),10000))
            scenario.onActivity {assertNotSame(old,findWeb(it.window.decorView))}
            device.findObject(By.text("Đóng tab")).click()
            assertTrue(device.wait(Until.hasObject(By.text("Tab 1/1")),10000))
        }
    }
}
