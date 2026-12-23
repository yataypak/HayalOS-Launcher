package com.hayalos.launcher

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class UnifiedHomeThemeTest {
    @Test fun signatureSkinsPreserveGeometryAndOldIndices() {
        assertEquals(23, Themes.size)
        assertEquals("midnight", Themes.first().id)
        assertEquals("skin-sea", Themes[15].id)
        assertEquals(listOf("skin-polar", "skin-copper", "skin-pearl", "skin-mystic"), Themes.drop(16).take(4).map { it.id })
        assertEquals(4, Themes.drop(16).take(4).map { homeDockPalette(it) }.distinct().size)
        assertEquals(23, Themes.map { it.id }.toSet().size)
        assertEquals(2, Themes.count { it.light })
        assertEquals(listOf("skin-aurora-glass", "skin-obsidian-cinema", "skin-solar-luxe"), Themes.drop(20).map { it.id })
        assertEquals(3, Themes.drop(20).map { homeDockPalette(it) }.distinct().size)
        Themes.forEachIndexed { i, theme ->
            assertTrue(theme.isSignatureTheme())
            assertEquals(10, homePalette(theme).size)
            assertEquals(Themes.first().corner, theme.corner)
            assertEquals(Themes.first().dockStyle, theme.dockStyle)
            assertEquals("midnight", signatureLayoutId(theme.id))
            assertEquals(0, unifiedThemeIndex(i))
            assertEquals(i, unifiedThemeIndex(i,true))
        }
    }
    @Test fun premiumShapesAreDistinctAndOldDefaultsArePreserved() {
        assertEquals(15f, premiumControlRadius(Themes[20], androidx.compose.ui.unit.Dp(8f)).value)
        assertEquals(5f, premiumControlRadius(Themes[21], androidx.compose.ui.unit.Dp(8f)).value)
        assertEquals(21f, premiumControlRadius(Themes[22], androidx.compose.ui.unit.Dp(8f)).value)
        Themes.take(20).forEach { assertEquals(8f, premiumControlRadius(it, androidx.compose.ui.unit.Dp(8f)).value) }
    }

    @Test fun shelfOrderPersistsAndResetsWithoutDuplicates() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val sections = UnifiedHomeSections(context, "test_shelf_order")
        try {
            sections.reset()
            val original = sections.shelfOrder()
            assertEquals(listOf("movies", "series", "channels", "radio"), original.take(4))
            sections.moveShelf("channels", -1)
            assertEquals(listOf("movies", "channels", "series", "radio"), sections.shelfOrder().take(4))
            sections.moveShelf("favorite_radio", -1)
            val reordered = UnifiedHomeSections(context, "test_shelf_order").shelfOrder()
            assertEquals(original.indexOf("favorite_radio") - 1, reordered.indexOf("favorite_radio"))
            assertEquals(listOf("movies", "channels", "series", "radio"), reordered.take(4))
            assertEquals(original.toSet(), reordered.toSet())
            assertEquals(original.size, reordered.size)
            sections.setShelfOrder(listOf("radio", "unknown", "radio", "movies"))
            assertEquals(listOf("radio", "movies", "series", "channels"), sections.shelfOrder().take(4))
            assertEquals(original.toSet(), sections.shelfOrder().toSet())
            sections.setShelfOrder(reordered)
            assertEquals(reordered, sections.shelfOrder())
            sections.reset()
            assertEquals(original, sections.shelfOrder())
        } finally { sections.reset() }
    }
    @Test fun sectionSizeIsIndependentBoundedAndResettable() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val first = UnifiedHomeSections(context, "test_size_one")
        val other = UnifiedHomeSections(context, "test_size_two")
        try {
            first.reset(); other.reset()
            assertEquals(100, first.sizePercent("poster"))
            first.resize("poster", 10)
            assertEquals(110, UnifiedHomeSections(context, "test_size_one").sizePercent("poster"))
            assertEquals(100, first.sizePercent("continue"))
            assertEquals(100, other.sizePercent("poster"))
            first.resize("poster", 1000)
            assertEquals(120, first.sizePercent("poster"))
            first.resize("poster", -1000)
            assertEquals(80, first.sizePercent("poster"))
            first.set("poster", false)
            assertEquals(80, first.sizePercent("poster"))
            first.reset()
            assertEquals(100, first.sizePercent("poster"))
            assertTrue(first.visible("poster"))
        } finally { first.reset(); other.reset() }
    }
    @Test fun visibilityPersistsIndependentlyAndCanBeRestored() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val dark = UnifiedHomeSections(context, "test_unified_dark")
        val light = UnifiedHomeSections(context, "test_unified_light")
        try {
            dark.reset(); light.reset()
            assertTrue(dark.visible("poster"))
            dark.set("poster", false)
            assertFalse(UnifiedHomeSections(context, "test_unified_dark").visible("poster"))
            assertTrue(light.visible("poster"))
            assertTrue(dark.visible("radio"))
            dark.set("radio", false)
            assertFalse(UnifiedHomeSections(context, "test_unified_dark").visible("radio"))
            assertTrue(light.visible("radio"))
            assertFalse(dark.visible("widgets"))
            dark.set("widgets", true)
            assertTrue(dark.visible("widgets"))
            dark.reset()
            assertTrue(dark.visible("poster"))
            assertTrue(dark.visible("radio"))
            assertFalse(dark.visible("widgets"))
        } finally { dark.reset(); light.reset() }
    }
}
