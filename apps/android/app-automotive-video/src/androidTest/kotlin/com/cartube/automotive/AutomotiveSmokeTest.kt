package com.cartube.automotive

import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.Lifecycle
import androidx.media3.ui.PlayerView
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import com.cartube.safety.Restriction
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.concurrent.atomic.AtomicReference

/** Actual emulator media integration, no fake vehicle signal or fake decoder. */
@RunWith(AndroidJUnit4::class)
class AutomotiveSmokeTest {
    private fun findPlayer(v: View): PlayerView? {
        if(v is PlayerView) return v
        if(v is ViewGroup) for(i in 0 until v.childCount) findPlayer(v.getChildAt(i))?.let {return it}
        return null
    }
    @Test fun authoredClipActuallyPlaysAndBackgroundDestroysIt() {
        val device=UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
        ActivityScenario.launch(AutomotiveActivity::class.java).use { scenario ->
            assertTrue("Home/permission not ready",device.wait(Until.hasObject(By.text("PoC video tự tạo · 8 giây")),20000))
            scenario.onActivity { assertEquals(Restriction.Permitted,it.restriction) }
            device.findObject(By.text("PoC video tự tạo · 8 giây")).click()
            assertTrue(device.wait(Until.hasObject(By.text("PoC — clip tự tạo, không phải YouTube")),10000))
            var player:androidx.media3.common.Player?=null
            val deadline=System.currentTimeMillis()+10000
            do {
                scenario.onActivity { activity ->
                    val view=findPlayer(activity.window.decorView)
                    player=view?.player
                    view?.findViewById<View>(androidx.media3.ui.R.id.exo_play_pause)?.performClick()
                }
                if(player==null) Thread.sleep(100)
            } while(player==null && System.currentTimeMillis()<deadline)
            assertNotNull("Native player missing",player)
            Thread.sleep(1500)
            scenario.onActivity {
                assertTrue("Actual decoder did not advance",player!!.currentPosition>200)
                assertTrue("Player not playing",player!!.isPlaying)
                assertTrue("Video track missing",player!!.videoSize.width>0)
            }
            val context=InstrumentationRegistry.getInstrumentation().targetContext
            device.takeScreenshot(File(context.getExternalFilesDir(null),"aaos-poc-playing.png"))
            scenario.moveToState(Lifecycle.State.CREATED)
            scenario.moveToState(Lifecycle.State.RESUMED)
            assertTrue("Must require a new user action",device.wait(Until.hasObject(By.text("PoC video tự tạo · 8 giây")),10000))
            scenario.onActivity { assertNull("Player must not auto-resume",findPlayer(it.window.decorView)) }
        }
    }

    @Test fun officialEmulatorDrivingRestrictionStopsPlaybackAndDoesNotResume() {
        val instrumentation=InstrumentationRegistry.getInstrumentation()
        val device=UiDevice.getInstance(instrumentation)
        assertEquals("Never send vehicle simulation commands to a physical device", "1",device.executeShellCommand("getprop ro.kernel.qemu").trim())
        val player=AtomicReference<androidx.media3.common.Player>()
        try {
            device.executeShellCommand("cmd car_service emulate-driving-state park")
            ActivityScenario.launch(AutomotiveActivity::class.java).use {scenario ->
                assertTrue(device.wait(Until.hasObject(By.text("PoC video tự tạo · 8 giây")),20000))
                device.findObject(By.text("PoC video tự tạo · 8 giây")).click()
                assertTrue(device.wait(Until.hasObject(By.text("PoC — clip tự tạo, không phải YouTube")),10000))
                scenario.onActivity { activity ->
                    val view=findPlayer(activity.window.decorView)!!
                    player.set(view.player)
                    view.findViewById<View>(androidx.media3.ui.R.id.exo_play_pause).performClick()
                }
                Thread.sleep(1000)
                instrumentation.runOnMainSync {assertTrue(player.get().isPlaying)}
                device.executeShellCommand("cmd car_service emulate-driving-state drive")
                assertTrue("OS must hide non-DO video activity",device.wait(Until.gone(By.text("PoC — clip tự tạo, không phải YouTube")),10000))
                Thread.sleep(300)
                instrumentation.runOnMainSync {assertFalse("Audio/video must stop",player.get().isPlaying)}
                device.takeScreenshot(File(instrumentation.targetContext.getExternalFilesDir(null),"aaos-restricted.png"))
                device.executeShellCommand("cmd car_service emulate-driving-state park")
                assertTrue("No automatic resume",device.wait(Until.hasObject(By.text("PoC video tự tạo · 8 giây")),15000))
                scenario.onActivity {assertNull(findPlayer(it.window.decorView))}
            }
        } finally { device.executeShellCommand("cmd car_service emulate-driving-state park") }
    }
}
