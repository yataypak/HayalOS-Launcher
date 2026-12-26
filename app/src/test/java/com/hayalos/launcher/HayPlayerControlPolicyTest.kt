package com.hayalos.launcher

import org.junit.Assert.*
import org.junit.Test

class HayPlayerControlPolicyTest {
    @Test fun emptyCatalogAndPausedOrBrowsingMediaNeverHide() {
        assertFalse(HayPlayerControlPolicy.canAutoHide(false,true,false,false,8))
        assertFalse(HayPlayerControlPolicy.canAutoHide(true,false,false,false,8))
        assertFalse(HayPlayerControlPolicy.canAutoHide(true,true,true,false,8))
        assertFalse(HayPlayerControlPolicy.canAutoHide(true,true,false,true,8))
        assertFalse(HayPlayerControlPolicy.canAutoHide(true,true,false,false,0))
        assertTrue(HayPlayerControlPolicy.canAutoHide(true,true,false,false,8))
    }
    @Test fun tapRevealsControlsAndEmptyCatalogStaysVisible() {
        assertTrue(HayPlayerControlPolicy.onVideoTap(false,false,true))
        assertFalse(HayPlayerControlPolicy.onVideoTap(true,false,true))
        assertTrue(HayPlayerControlPolicy.onVideoTap(true,false,false))
        assertTrue(HayPlayerControlPolicy.onVideoTap(false,true,true))
    }
}
