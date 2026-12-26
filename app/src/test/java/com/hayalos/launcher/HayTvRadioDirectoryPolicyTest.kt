package com.hayalos.launcher

import org.junit.Assert.*
import org.junit.Test

class HayTvRadioDirectoryPolicyTest {
    @Test fun localStationDoesNotNeedDirectoryConsent() {
        assertFalse(HayTvRadioDirectoryPolicy.shouldLoad(null,"directory",true,false))
        assertFalse(HayTvRadioDirectoryPolicy.shouldLoad("imported","directory",true,false))
        assertTrue(HayTvRadioDirectoryPolicy.shouldLoad(null,"directory",false,false))
        assertTrue(HayTvRadioDirectoryPolicy.shouldLoad("directory","directory",true,false))
        assertTrue(HayTvRadioDirectoryPolicy.shouldLoad(null,"directory",true,true))
    }
}
