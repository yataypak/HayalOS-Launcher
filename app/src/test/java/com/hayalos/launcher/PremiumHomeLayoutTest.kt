package com.hayalos.launcher

import org.junit.Assert.*
import org.junit.Test

class PremiumHomeLayoutTest {
    @Test fun approvedThemesChooseIndependentDashboardTopologiesOnTv() {
        assertEquals(PremiumHomeLayout.NOVA_COMMAND, PremiumHomeLayout.forWindow("skin-nova-command", 960f, 540f))
        assertEquals(PremiumHomeLayout.MOSAIC_PRO, PremiumHomeLayout.forWindow("skin-mosaic-pro", 960f, 540f))
        assertEquals(PremiumHomeLayout.IVORY_LOUNGE, PremiumHomeLayout.forWindow("skin-ivory-lounge", 1280f, 720f))
        assertFalse(PremiumHomeLayout.NOVA_COMMAND.inlineApps)
        assertTrue(PremiumHomeLayout.MOSAIC_PRO.inlineApps)
        assertTrue(PremiumHomeLayout.IVORY_LOUNGE.inlineApps)
        assertEquals(3, setOf(PremiumHomeLayout.NOVA_COMMAND.layoutTag, PremiumHomeLayout.MOSAIC_PRO.layoutTag, PremiumHomeLayout.IVORY_LOUNGE.layoutTag).size)
    }

    @Test fun newScenicThemesHaveDistinctRealHomeLayoutsAndSafeNarrowFallback() {
        assertEquals(PremiumHomeLayout.AURORA_TV, PremiumHomeLayout.forWindow("skin-aurora-tv", 960f, 540f))
        assertEquals(PremiumHomeLayout.GOLD_VISTA, PremiumHomeLayout.forWindow("skin-gold-vista", 1280f, 720f))
        assertTrue(PremiumHomeLayout.AURORA_TV.inlineApps)
        assertTrue(PremiumHomeLayout.GOLD_VISTA.inlineApps)
        assertNotEquals(PremiumHomeLayout.AURORA_TV.layoutTag, PremiumHomeLayout.GOLD_VISTA.layoutTag)
        listOf("skin-aurora-tv", "skin-gold-vista").forEach {
            assertEquals(PremiumHomeLayout.CLASSIC, PremiumHomeLayout.forWindow(it, 360f, 780f))
        }
    }

    @Test fun legacyThemesAndSmallOrInvalidWindowKeepTheSafeExistingLayout() {
        listOf("midnight", "skin-aurora-glass", "skin-obsidian-cinema", "skin-solar-luxe", "watercolor", "unknown").forEach {
            assertEquals(PremiumHomeLayout.CLASSIC, PremiumHomeLayout.forWindow(it, 960f, 540f))
        }
        listOf("skin-nova-command", "skin-mosaic-pro", "skin-ivory-lounge").forEach {
            assertEquals(PremiumHomeLayout.CLASSIC, PremiumHomeLayout.forWindow(it, 699f, 540f))
            assertEquals(PremiumHomeLayout.CLASSIC, PremiumHomeLayout.forWindow(it, 720f, 1280f))
            assertEquals(PremiumHomeLayout.CLASSIC, PremiumHomeLayout.forWindow(it, 960f, 0f))
            assertEquals(PremiumHomeLayout.CLASSIC, PremiumHomeLayout.forWindow(it, Float.NaN, 540f))
        }
    }
}
