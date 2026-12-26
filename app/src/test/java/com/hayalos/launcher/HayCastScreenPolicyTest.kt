package com.hayalos.launcher

import org.junit.Assert.*
import org.junit.Test

class HayCastScreenPolicyTest {
    @Test fun portraitLandscapeAndSmallSizesRetainAspectWithoutUpscale() {
        assertEquals(HayCastScreenPolicy.Size(1920, 1080), HayCastScreenPolicy.size(3840, 2160))
        assertEquals(HayCastScreenPolicy.Size(1080, 1920), HayCastScreenPolicy.size(2160, 3840))
        assertEquals(HayCastScreenPolicy.Size(640, 480), HayCastScreenPolicy.size(640, 480))
        assertEquals(HayCastScreenPolicy.Size(2, 2), HayCastScreenPolicy.size(0, 0))
    }

    @Test fun qualityProfilesBoundBitrateFrameRateAndScale() {
        assertEquals(15, HayCastScreenPolicy.profile("low").fps)
        assertEquals(450_000, HayCastScreenPolicy.profile("low").bitrate)
        assertEquals(2.0, HayCastScreenPolicy.profile("low").scale, 0.01)
        assertEquals(30, HayCastScreenPolicy.profile("high").fps)
        assertEquals(HayCastScreenPolicy.profile("auto"), HayCastScreenPolicy.profile("unsupported"))
    }

    @Test fun consentReservationAndDisconnectGraceHaveFiniteLimits() {
        assertTrue(HayCastScreenPolicy.consentPending(100L, 59_999L))
        assertFalse(HayCastScreenPolicy.consentPending(100L, 60_100L))
        assertFalse(HayCastScreenPolicy.consentPending(100L, 99L))
        assertFalse(HayCastScreenPolicy.disconnectExpired(100L, 12_099L))
        assertTrue(HayCastScreenPolicy.disconnectExpired(100L, 12_100L))
    }
}
