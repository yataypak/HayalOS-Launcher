package com.hayalos.launcher

import org.junit.Assert.assertEquals
import org.junit.Test

class HayTvChannelNavigationTest {
    @Test fun pagesClampWithoutWrappingOrOverflow() {
        assertEquals(13, hayTvChannelPageIndex(3, 1, 100))
        assertEquals(90, hayTvChannelPageIndex(100, -1, 101))
        assertEquals(0, hayTvChannelPageIndex(3, Int.MIN_VALUE, 4))
        assertEquals(3, hayTvChannelPageIndex(0, Int.MAX_VALUE, 4))
        assertEquals(-1, hayTvChannelPageIndex(0, 1, 0))
    }

    @Test fun handlesFullCatalogAndWrapsAtEnds() {
        assertEquals(3, hayTvNextChannelIndex(2, 1, 100_001))
        assertEquals(100_000, hayTvNextChannelIndex(99_999, 1, 100_001))
        assertEquals(0, hayTvNextChannelIndex(100_000, 1, 100_001))
        assertEquals(100_000, hayTvNextChannelIndex(0, -1, 100_001))
        assertEquals(0, hayTvNextChannelIndex(-1, 1, 100_001))
        assertEquals(100_000, hayTvNextChannelIndex(-1, -1, 100_001))
        assertEquals(-1, hayTvNextChannelIndex(0, 1, 0))
        assertEquals(0, hayTvNextChannelIndex(0, 1, 1))
    }
}
