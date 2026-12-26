package com.hayalos.launcher

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class UnifiedHomeThemeTest {
    @Test fun twentyThemesPreserveSelectedIdsAndNewIndependentLayouts() {
        val ids = listOf("midnight", "skin-nature", "skin-islamic", "skin-space",
            "skin-aurora-glass", "skin-obsidian-cinema", "skin-solar-luxe",
            "skin-nova-command", "skin-mosaic-pro", "skin-ivory-lounge", "skin-aurora-tv", "skin-gold-vista", "skin-web-aurora-experience", "skin-web-signature-studio",
            "skin-eclipse-orbit", "skin-terra-atelier", "skin-gold-aurora", "skin-sky-cloud", "skin-neon-circuit", "skin-grand-theater")
        assertEquals(ids, Themes.map { it.id })
        assertEquals(20, Themes.map { it.id }.toSet().size)
        assertEquals(4, Themes.count { it.light })
        Themes.forEachIndexed { i, theme ->
            assertTrue(theme.isSignatureTheme())
            assertEquals(10, homePalette(theme).size)
            assertEquals(theme.id, signatureLayoutId(theme.id))
            assertEquals(i, unifiedThemeIndex(0, stableId = theme.id))
        }
        assertEquals(4, unifiedThemeIndex(20, true))
        assertEquals(5, unifiedThemeIndex(21, true))
        assertEquals(6, unifiedThemeIndex(22, true))
        assertEquals(0, unifiedThemeIndex(15, true))
        assertEquals(0, unifiedThemeIndex(20, false))
        assertEquals(0, unifiedThemeIndex(20, true, "skin-sea"))
    }

    @Test fun premiumShapesAreDistinctAndExistingDefaultsArePreserved() {
        val expected = mapOf("skin-aurora-glass" to 15f, "skin-obsidian-cinema" to 5f,
            "skin-solar-luxe" to 21f, "skin-nova-command" to 11f,
            "skin-mosaic-pro" to 13f, "skin-ivory-lounge" to 16f, "skin-aurora-tv" to 14f, "skin-gold-vista" to 10f, "skin-web-aurora-experience" to 12f, "skin-web-signature-studio" to 8f, "skin-eclipse-orbit" to 12f, "skin-terra-atelier" to 12f, "skin-gold-aurora" to 8f, "skin-sky-cloud" to 19f, "skin-neon-circuit" to 6f, "skin-grand-theater" to 11f)
        Themes.forEach { theme ->
            assertEquals(expected[theme.id] ?: 8f, premiumControlRadius(theme, androidx.compose.ui.unit.Dp(8f)).value)
        }
        assertEquals(19, Themes.drop(1).map { homeDockPalette(it) }.distinct().size)
    }

    @Test fun oldThemeOrdinalAndStableIdSurviveCfgRecreation() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val prefs = context.getSharedPreferences("hayalos_test_theme_migration_v2", android.content.Context.MODE_PRIVATE)
        try {
            prefs.edit().clear().putInt("theme", 21).putBoolean("signatureSkinCatalogV1", true).commit()
            val cfg = Cfg(prefs)
            assertEquals("skin-obsidian-cinema", Themes[cfg.theme.intValue].id)
            cfg.setInt("theme", cfg.theme, 9)
            assertEquals("skin-ivory-lounge", prefs.getString(ThemeSelectionPolicy.KEY, null))
            assertEquals("skin-ivory-lounge", Themes[Cfg(prefs).theme.intValue].id)
            cfg.setInt("theme", cfg.theme, 10)
            assertEquals("skin-aurora-tv", prefs.getString(ThemeSelectionPolicy.KEY, null))
            assertEquals("skin-aurora-tv", Themes[Cfg(prefs).theme.intValue].id)
            cfg.setInt("theme", cfg.theme, 11)
            assertEquals("skin-gold-vista", Themes[Cfg(prefs).theme.intValue].id)
            cfg.setInt("theme",cfg.theme,19)
            assertEquals("skin-grand-theater",Themes[Cfg(prefs).theme.intValue].id)
            prefs.edit().remove(ThemeSelectionPolicy.KEY).putInt("theme", 15).commit()
            assertEquals("midnight", Themes[Cfg(prefs).theme.intValue].id)
        } finally { prefs.edit().clear().commit() }
    }

    @Test fun iconFrameAndShelfAppearanceDoNotLeakBetweenThemes() {
        val c=InstrumentationRegistry.getInstrumentation().targetContext
        val a="reference-test-a";val b="reference-test-b";val icon="reference-test-icon";val shelf="reference-test-shelf"
        try {
            ThemeAppearanceScope.activate(a)
            TopIconAppearancePrefs.set(c,icon,TopIconAppearancePrefs.get(c,icon).copy(customLabel="A",size=6))
            ShelfTitleAppearancePrefs.set(c,shelf,ShelfTitleAppearancePrefs.get(c,shelf).copy(cardWidth=4))
            TopMenuFramePrefs.set(c,TopMenuFrameAppearance(radius=3))
            ThemeAppearanceScope.activate(b)
            TopIconAppearancePrefs.set(c,icon,TopIconAppearancePrefs.get(c,icon).copy(customLabel="B",size=1))
            ShelfTitleAppearancePrefs.set(c,shelf,ShelfTitleAppearancePrefs.get(c,shelf).copy(cardWidth=0))
            TopMenuFramePrefs.set(c,TopMenuFrameAppearance(radius=1))
            ThemeAppearanceScope.activate(a)
            assertEquals("A",TopIconAppearancePrefs.get(c,icon).customLabel)
            assertEquals(4,ShelfTitleAppearancePrefs.get(c,shelf).cardWidth)
            assertEquals(3,TopMenuFramePrefs.get(c).radius)
            ThemeAppearanceScope.activate(b)
            assertEquals("B",TopIconAppearancePrefs.get(c,icon).customLabel)
            assertEquals(0,ShelfTitleAppearancePrefs.get(c,shelf).cardWidth)
            assertEquals(1,TopMenuFramePrefs.get(c).radius)
        } finally {
            ThemeAppearanceScope.activate("midnight")
            listOf("hayalos_top_icon_appearance","hayalos_top_menu_frame","hayalos_shelf_title_appearance").forEach { file ->
                val prefs=c.getSharedPreferences(file,0);val editor=prefs.edit()
                prefs.all.keys.filter{it.startsWith("theme.$a.")||it.startsWith("theme.$b.")}.forEach{editor.remove(it)}
                editor.commit()
            }
        }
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
