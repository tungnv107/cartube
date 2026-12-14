package com.cartube.auto
import com.cartube.safety.Capability
import org.junit.Assert.*
import org.junit.Test
class AdapterTest { @Test fun neverAdvertisesVideo() { assertFalse(UnsupportedAndroidAuto.RELEASE_ENABLED); assertEquals(Capability.Unsupported, UnsupportedAndroidAuto.capability) } }
