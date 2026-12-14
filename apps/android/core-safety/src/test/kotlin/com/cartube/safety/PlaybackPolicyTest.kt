package com.cartube.safety

import org.junit.Assert.*
import org.junit.Test

class PlaybackPolicyTest {
    private val ready = PlaybackContext(Surface.AAOS, Capability.Supported, Restriction.Permitted, true, true, true)
    @Test fun exhaustiveTruthTable() {
        for (surface in Surface.entries) for (cap in Capability.entries) for (restriction in Restriction.entries)
            for (provider in listOf(false, true)) for (visible in listOf(false, true)) for (route in listOf(false, true))
                for (carPhone in listOf(false, true)) {
                    val expected = surface != Surface.AndroidAuto && cap == Capability.Supported && restriction == Restriction.Permitted &&
                        provider && visible && route && !(surface == Surface.Phone && carPhone)
                    assertEquals(expected, PlaybackPolicy.evaluate(PlaybackContext(surface, cap, restriction, provider, visible, route, carPhone)).allowed)
                }
    }
    @Test fun bufferingRaceAndNoAutoResume() {
        val session = PlaybackSession(ready)
        val token = session.request()!!
        session.update(ready.copy(restriction = Restriction.Restricted))
        assertFalse(session.isCurrent(token)); assertNull(session.request())
        session.update(ready)
        assertFalse(session.isCurrent(token))
        assertTrue(session.isCurrent(session.request()!!))
    }
    @Test fun backgroundAndRouteLossInvalidate() {
        val session = PlaybackSession(ready); val token = session.request()!!
        session.revoke(); assertFalse(session.isCurrent(token))
        session.update(ready.copy(safeRoute = false)); assertNull(session.request())
    }
    @Test fun restartIsClosed() { assertNull(PlaybackSession(PlaybackContext(Surface.AAOS)).request()) }
}
