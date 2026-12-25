package com.hayalos.launcher

import org.junit.Assert.*
import org.junit.Test

class HayTvApprovedPlayerPolicyTest {
    @Test fun approvedThemesChooseIndependentDefaultsAndPreferenceKeys() {
        val policy = HayTvApprovedPlayerPolicy
        assertEquals("theme_auto", policy.defaultStyle("skin-nova-command"))
        assertEquals(HayTvApprovedPlayerLayout.NOVA, policy.resolve("skin-nova-command", "theme_auto"))
        assertEquals(HayTvApprovedPlayerLayout.MOSAIC, policy.resolve("skin-mosaic-pro", "theme_auto"))
        assertEquals(HayTvApprovedPlayerLayout.IVORY, policy.resolve("skin-ivory-lounge", "theme_auto"))
        assertEquals(3, listOf("skin-nova-command", "skin-mosaic-pro", "skin-ivory-lounge").map(policy::preferenceKey).distinct().size)
        assertEquals("player_visual_style", policy.preferenceKey("legacy-theme"))
        assertEquals("classic", policy.defaultStyle("legacy-theme"))
    }

    @Test fun explicitExistingPlayerStylesAreAlwaysHonored() {
        val policy = HayTvApprovedPlayerPolicy
        for (style in listOf("classic", "cinema", "live_center")) {
            assertEquals(style, policy.normalize("skin-nova-command", style))
            assertNull(policy.resolve("skin-nova-command", style))
        }
        assertNull(policy.resolve("legacy-theme", "theme_auto"))
        assertEquals("theme_auto", policy.normalize("skin-nova-command", "obsolete"))
    }

    @Test fun tightOrPortraitLayoutsNeverRenderDesktopPanels() {
        val p = HayTvApprovedPlayerPolicy
        assertTrue(p.canUseWidePanels(960f, 540f, true, false))
        assertFalse(p.canUseWidePanels(760f, 480f, true, false))
        assertFalse(p.canUseWidePanels(400f, 800f, true, false))
        assertFalse(p.canUseWidePanels(960f, 540f, false, false))
        assertFalse(p.canUseWidePanels(960f, 540f, true, true))
    }
}
