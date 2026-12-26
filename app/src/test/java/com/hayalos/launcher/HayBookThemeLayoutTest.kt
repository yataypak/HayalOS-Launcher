package com.hayalos.launcher

import org.junit.Assert.*
import org.junit.Test

class HayBookThemeLayoutTest {
    @Test fun mosaicCategoriesMatchLocalAndCatalogData(){
        assertTrue(HayBookLayout.matchesMosaicGenre("Tarih ve biyografi","Tarih"))
        assertTrue(HayBookLayout.matchesMosaicGenre("Tarih","Tarih"))
        assertTrue(HayBookLayout.matchesMosaicGenre("Bilim ve teknoloji","Bilim"))
        assertFalse(HayBookLayout.matchesMosaicGenre("Bilim kurgu","Bilim"))
        assertTrue(HayBookLayout.matchesMosaicGenre("Masal","Çocuk ve masal"))
        assertFalse(HayBookLayout.matchesMosaicGenre("Din ve düşünce","Roman"))
    }

    @Test fun approvedThemesHaveDistinctNavigation() {
        val nova = HayBookLayout.forTheme("skin-nova-command")
        val mosaic = HayBookLayout.forTheme("skin-mosaic-pro")
        val ivory = HayBookLayout.forTheme("skin-ivory-lounge")
        assertEquals(3, setOf(nova, mosaic, ivory).size)
        assertTrue(nova.initialDrawer(true))
        assertFalse(mosaic.initialDrawer(true))
        assertTrue(mosaic.topCategories)
        assertTrue(ivory.readingSidebar)
        assertFalse(ivory.initialDrawer(true))
        assertTrue(listOf(nova, mosaic, ivory).none { it.initialDrawer(false) })
        assertEquals(5, mosaic.gridColumns(true))
        assertEquals(2, mosaic.gridColumns(false))
    }

    @Test fun scenicThemesUseTheirOwnPaletteAndExistingLibraryActions() {
        val aurora = HayBookLayout.forTheme("skin-aurora-tv")
        val gold = HayBookLayout.forTheme("skin-gold-vista")
        assertNotEquals(aurora, gold)
        assertTrue(aurora.topCategories)
        assertTrue(gold.readingSidebar)
        assertFalse(aurora.initialDrawer(false))
        assertTrue(HayBookLayout.forTheme("skin-web-aurora-experience").topCategories)
        assertTrue(HayBookLayout.forTheme("skin-web-signature-studio").readingSidebar)
        assertTrue(HayBookLayout.forTheme("skin-aurora-glass").topCategories)
        assertTrue(HayBookLayout.forTheme("skin-obsidian-cinema").readingSidebar)
    }

    @Test fun posterThemesUseDifferentShelfGeometry() {
        val ivory=HayBookLayout.forTheme("skin-ivory-lounge")
        val solar=HayBookLayout.forTheme("skin-solar-luxe")
        val mosaic=HayBookLayout.forTheme("skin-mosaic-pro")
        assertTrue(ivory.posterShelf)
        assertEquals(4,ivory.gridColumns(true))
        assertEquals(5,solar.gridColumns(true))
        assertEquals(2,solar.gridColumns(false))
        assertTrue(mosaic.posterShelf)
        assertEquals(5,mosaic.gridColumns(true))
        assertFalse(mosaic.readingSidebar)
    }

    @Test fun oldAndUnknownThemesKeepLegacyNavigation() {
        for (id in listOf("default", "midnight", "unknown")) {
            val layout = HayBookLayout.forTheme(id)
            assertEquals(HayBookLayout.LEGACY, layout)
            assertTrue(layout.initialDrawer(true))
            assertFalse(layout.topCategories)
            assertFalse(layout.readingSidebar)
        }
    }
}
