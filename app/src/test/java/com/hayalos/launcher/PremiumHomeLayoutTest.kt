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

    @Test fun approvedWebAndShowcaseLayoutsAreIndependentlySelectable() {
        val expected = mapOf("skin-aurora-glass" to "premium-home-aurora-glass",
            "skin-obsidian-cinema" to "premium-home-obsidian-cinema",
            "skin-solar-luxe" to "premium-home-solar-luxe",
            "skin-web-aurora-experience" to "premium-home-web-aurora",
            "skin-web-signature-studio" to "premium-home-web-signature")
        expected.forEach { (id, tag) ->
            assertEquals(tag, PremiumHomeLayout.forWindow(id, 960f, 540f).layoutTag)
            assertEquals(PremiumHomeLayout.CLASSIC, PremiumHomeLayout.forWindow(id, 360f, 780f))
        }
    }
    @Test fun legacyThemesAndSmallOrInvalidWindowKeepTheSafeExistingLayout() {
        listOf("midnight", "skin-nature", "skin-islamic", "skin-space", "watercolor", "unknown").forEach {
            assertEquals(PremiumHomeLayout.CLASSIC, PremiumHomeLayout.forWindow(it, 960f, 540f))
        }
        listOf("skin-nova-command", "skin-mosaic-pro", "skin-ivory-lounge").forEach {
            assertEquals(PremiumHomeLayout.CLASSIC, PremiumHomeLayout.forWindow(it, 699f, 540f))
            assertEquals(PremiumHomeLayout.CLASSIC, PremiumHomeLayout.forWindow(it, 720f, 1280f))
            assertEquals(PremiumHomeLayout.CLASSIC, PremiumHomeLayout.forWindow(it, 960f, 0f))
            assertEquals(PremiumHomeLayout.CLASSIC, PremiumHomeLayout.forWindow(it, Float.NaN, 540f))
        }
    }
    @Test fun referenceScreensDoNotAppendTheMainThemeByDefault() {
        val shelfKeys = listOf("movies","series","channels","radio","favorite_tv","favorite_radio","widgets")
        assertEquals(listOf("movies","series","channels"),shelfKeys.filter(PremiumHomeLayout.GOLD_VISTA::referenceShelfDefault))
        assertEquals(listOf("movies","series","channels"),shelfKeys.filter(PremiumHomeLayout.CLASSIC::referenceShelfDefault))
        PremiumHomeLayout.entries.filter { it !in setOf(PremiumHomeLayout.CLASSIC,PremiumHomeLayout.GOLD_VISTA) }
            .forEach { layout -> assertTrue(shelfKeys.none(layout::referenceShelfDefault)) }
        assertTrue(PremiumHomeLayout.NOVA_COMMAND.defaultVerticalDock)
        assertTrue(PremiumHomeLayout.SOLAR_LUXE.referenceQuickLinks)
        assertFalse(PremiumHomeLayout.WEB_SIGNATURE.referenceQuickLinks)
    }
    @Test fun referenceViewportBudgetsAndHistoryCardsAreDistinct() {
        assertEquals(.73f,PremiumHomeLayout.MOSAIC_PRO.referenceHeightFraction("stage"),.0001f)
        assertTrue(PremiumHomeLayout.IVORY_LOUNGE.referenceHeightFraction("stage") >
            PremiumHomeLayout.NOVA_COMMAND.referenceHeightFraction("stage"))
        assertTrue(PremiumHomeLayout.WEB_AURORA.referenceHeightFraction("modules")>0f)
        assertEquals(0f,PremiumHomeLayout.WEB_SIGNATURE.referenceHeightFraction("modules"),.001f)
        assertEquals(1,PremiumHomeLayout.IVORY_LOUNGE.defaultContinueCount)
        assertEquals(1,PremiumHomeLayout.MOSAIC_PRO.defaultContinueCount)
        assertEquals(3,PremiumHomeLayout.NOVA_COMMAND.defaultContinueCount)
        assertEquals(4,PremiumHomeLayout.CLASSIC.defaultContinueCount)
    }
}
