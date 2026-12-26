package com.hayalos.launcher

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HayCastApprovedLayoutTest {
    @Test fun themeMappingsAreDistinctAndUnknownThemeRetainsItsOldUrl() {
        assertEquals("nova-command", HayCastApprovedLayout.forTheme("skin-nova-command")?.pwaStyle)
        assertEquals("mosaic-pro", HayCastApprovedLayout.forTheme("skin-mosaic-pro")?.pwaStyle)
        assertEquals("ivory-lounge", HayCastApprovedLayout.forTheme("skin-ivory-lounge")?.pwaStyle)
        assertEquals("mosaic-pro", HayCastApprovedLayout.forTheme("skin-aurora-tv")?.pwaStyle)
        assertEquals("nova-command", HayCastApprovedLayout.forTheme("skin-gold-vista")?.pwaStyle)
        assertEquals("orbit", HayCastApprovedLayout.forTheme("skin-aurora-glass")?.pwaStyle)
        assertEquals("mosaic-pro", HayCastApprovedLayout.forTheme("skin-web-aurora-experience")?.pwaStyle)
        assertEquals("nova-command", HayCastApprovedLayout.forTheme("skin-web-signature-studio")?.pwaStyle)
        assertNull(HayCastApprovedLayout.forTheme("unknown"))
        assertEquals("http://192.168.1.7/pair#token=sample", HayCastApprovedLayout.pairingUrl("http://192.168.1.7/pair#token=sample", "other"))
    }

    @Test fun themeHintNeverMovesOrChangesThePairingCredentials() {
        assertEquals("http://192.168.1.7/pair?style=nova-command#token=sample", HayCastApprovedLayout.pairingUrl("http://192.168.1.7/pair#token=sample", "skin-nova-command"))
        assertEquals("https://relay.example/v1/id/?pairCode=example&style=mosaic-pro", HayCastApprovedLayout.pairingUrl("https://relay.example/v1/id/?pairCode=example", "skin-mosaic-pro"))
        assertEquals("https://relay.example/v1/id/?pairCode=example&style=ivory-lounge", HayCastApprovedLayout.pairingUrl("https://relay.example/v1/id/?pairCode=example&style=nova-command", "skin-ivory-lounge"))
        assertEquals("", HayCastApprovedLayout.pairingUrl("", "skin-nova-command"))
    }
}
