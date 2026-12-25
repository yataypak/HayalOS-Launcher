package com.hayalos.launcher

import org.junit.Assert.*
import org.junit.Test

class HayTvPlaybackPresentationTest {
    @Test fun lockedMediaNeverReachesVisualSurface() {
        assertEquals("", HayTvPlaybackPresentation.visibleUrl("https://example.invalid/image.png", false))
        assertEquals("", HayTvPlaybackPresentation.visibleUrl("https://example.invalid/video", false))
        assertEquals("https://example.invalid/video", HayTvPlaybackPresentation.visibleUrl("https://example.invalid/video", true))
    }

    @Test fun unknownDimensionsAndEmbeddedStatusAreNotInvented() {
        assertEquals("Ölçülmedi", HayTvPlaybackPresentation.dimensions(-1, 1080))
        assertEquals("Ölçülmedi", HayTvPlaybackPresentation.dimensions(1920, 0))
        assertEquals("1920 × 1080", HayTvPlaybackPresentation.dimensions(1920, 1080))
        assertTrue(HayTvPlaybackPresentation.embeddedMetrics(false, 0f, false).contains("Bekleniyor"))
        assertTrue(HayTvPlaybackPresentation.embeddedMetrics(true, 12.5f, false).contains("Oynatılıyor"))
        assertTrue(HayTvPlaybackPresentation.embeddedMetrics(true, 12.5f, true).contains("Oynatma hatası"))
        assertTrue(HayTvPlaybackPresentation.embeddedMetrics(true, 12.5f, false).contains("Ölçülemiyor"))
    }

    @Test fun configuredParentalPinMustBeVerifiedBeforeReplacement() {
        assertTrue(HayTvPlaybackPresentation.pinChangeAllowed(false, "", { false }))
        assertFalse(HayTvPlaybackPresentation.pinChangeAllowed(true, "", { true }))
        assertFalse(HayTvPlaybackPresentation.pinChangeAllowed(true, "9999", { it == "1234" }))
        assertTrue(HayTvPlaybackPresentation.pinChangeAllowed(true, "1234", { it == "1234" }))
    }

    @Test fun recordingCapacityKeepsReserveAndEnforcesConfiguredCap() {
        val mib = 1024L * 1024L
        assertEquals(0L, HayTvPlaybackPresentation.recordingCapacity(63 * mib))
        assertEquals(64 * mib, HayTvPlaybackPresentation.recordingCapacity(128 * mib))
        assertEquals(2048 * mib, HayTvPlaybackPresentation.recordingCapacity(10 * 1024 * mib))
    }
}
