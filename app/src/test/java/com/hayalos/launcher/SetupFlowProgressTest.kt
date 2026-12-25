package com.hayalos.launcher

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SetupFlowProgressTest {
    @Test fun firstPageHasNotCompletedAnySteps() {
        assertEquals(0, SetupFlowProgress.percent(0, 10))
    }

    @Test fun returningToEarlierPageDoesNotEraseReviewedProgress() {
        assertEquals(7, SetupFlowProgress.advance(7, 2, 10))
    }

    @Test fun nextMarksOnlyCurrentChapterReviewed() {
        assertEquals(3, SetupFlowProgress.advance(2, 2, 10))
    }

    @Test fun progressIsBounded() {
        assertEquals(100, SetupFlowProgress.percent(100, 10))
        assertEquals(0, SetupFlowProgress.percent(-2, 10))
        assertEquals(0, SetupFlowProgress.percent(4, 0))
    }

    @Test fun downloadAndInstallationAreDifferent() {
        assertEquals(1, SetupFlowProgress.downloaded(setOf("A","B"), setOf("A","C")))
        assertEquals(1, SetupFlowProgress.installed(setOf("A","B"), setOf("B","C")))
    }

    @Test fun permissionStatusRequiresActualGrant() {
        assertTrue(SetupFlowProgress.isReady("Açık", "Verildi"))
        assertTrue(SetupFlowProgress.isReady("Kurulu", "Verildi"))
        assertFalse(SetupFlowProgress.isReady("Kısmi", "Verildi"))
        assertFalse(SetupFlowProgress.isReady("Daha sonra", "Verildi"))
        assertFalse(SetupFlowProgress.isReady("İndirildi", "Verildi"))
    }

    @Test fun inactiveDownloadShowsNoInventedProgress() {
        assertEquals(0f, SetupFlowProgress.downloadFraction(null), 0f)
        assertEquals(.5f, SetupFlowProgress.downloadFraction(50), 0f)
        assertEquals(1f, SetupFlowProgress.downloadFraction(140), 0f)
    }
}
