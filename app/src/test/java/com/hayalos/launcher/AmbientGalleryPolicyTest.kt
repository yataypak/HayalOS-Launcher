package com.hayalos.launcher

import org.junit.Assert.*
import org.junit.Test

class AmbientGalleryPolicyTest {
    @Test fun slideshowWrapsAndAlternatesLocalArtWithEveryPhoto() {
        val count = AmbientGalleryPolicy.slideCount(GalleryMode.MIX, 3, GalleryArt.ALL)
        assertEquals(10, count)
        assertEquals(0, AmbientGalleryPolicy.slideIndex(600_000L, 60, count))
        assertNull(AmbientGalleryPolicy.photoIndex(GalleryMode.MIX, 0, 3))
        assertEquals(0, AmbientGalleryPolicy.photoIndex(GalleryMode.MIX, 1, 3))
        assertEquals(2, AmbientGalleryPolicy.photoIndex(GalleryMode.MIX, 5, 3))
        assertNull(AmbientGalleryPolicy.photoIndex(GalleryMode.PHOTOS, 0, 0))
    }

    @Test fun timersNeverFireWhenDisabledAndTriggerAtBoundary() {
        assertFalse(AmbientGalleryPolicy.elapsedMinutesReached(Long.MAX_VALUE, 0))
        assertFalse(AmbientGalleryPolicy.elapsedMinutesReached(299_999, 5))
        assertTrue(AmbientGalleryPolicy.elapsedMinutesReached(300_000, 5))
    }

    @Test fun decodeBoundsPreserveMemoryBudgetForVeryLargePhotos() {
        assertEquals(1, AmbientGalleryPolicy.sampleSize(1280, 720, 1280))
        assertEquals(8, AmbientGalleryPolicy.sampleSize(7000, 5000, 1280))
        assertEquals(16, AmbientGalleryPolicy.sampleSize(20000, 1, 1280))
    }

    @Test fun pixelShiftChangesAndAlwaysStaysInsideSafeMargin() {
        assertNotEquals(AmbientGalleryPolicy.shift(0), AmbientGalleryPolicy.shift(60_000))
        for (minute in 0..120) {
            val (x, y) = AmbientGalleryPolicy.shift(minute * 60_000L)
            assertTrue(kotlin.math.abs(x) <= 1f && kotlin.math.abs(y) <= 1f)
        }
    }

    @Test fun invalidPreferencesRestoreSafeDefaults() {
        val result = AmbientGalleryPolicy.normalize(GalleryOptions(slideSeconds = 0, blackoutMinutes = -1, exitMinutes = 100, brightness = 200))
        assertEquals(GalleryOptions(), result)
    }
}
