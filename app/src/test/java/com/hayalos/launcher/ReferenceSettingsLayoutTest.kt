package com.hayalos.launcher

import org.junit.Assert.assertEquals
import org.junit.Test

class ReferenceSettingsLayoutTest {
    @Test fun approvedSettingsLayoutsUseDifferentTopologies() {
        assertEquals(ReferenceSettingsLayout.NOVA,ReferenceSettingsLayout.forTheme("skin-nova-command",true))
        assertEquals(ReferenceSettingsLayout.MOSAIC,ReferenceSettingsLayout.forTheme("skin-mosaic-pro",true))
        assertEquals(ReferenceSettingsLayout.IVORY,ReferenceSettingsLayout.forTheme("skin-ivory-lounge",true))
        assertEquals(ReferenceSettingsLayout.CATALOG,ReferenceSettingsLayout.forTheme("midnight",true))
        assertEquals(ReferenceSettingsLayout.CATALOG,ReferenceSettingsLayout.forTheme("skin-mosaic-pro",false))
    }
}
