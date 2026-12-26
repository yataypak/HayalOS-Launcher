package com.hayalos.launcher

import android.content.Context
import android.content.ContextWrapper
import android.content.SharedPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Hayal650SettingsAuditTest {

    private class InMemorySharedPreferences : SharedPreferences {
        private val data = linkedMapOf<String, Any?>()

        fun snapshot(): Map<String, Any?> = LinkedHashMap(data)

        override fun getAll(): MutableMap<String, *> = LinkedHashMap(data)

        override fun getString(key: String?, defValue: String?): String? =
            (data[key] as? String) ?: defValue

        @Suppress("UNCHECKED_CAST")
        override fun getStringSet(key: String?, defValues: MutableSet<String>?): MutableSet<String>? =
            (data[key] as? Set<String>)?.toMutableSet() ?: defValues

        override fun getInt(key: String?, defValue: Int): Int =
            (data[key] as? Int) ?: defValue

        override fun getLong(key: String?, defValue: Long): Long =
            (data[key] as? Long) ?: defValue

        override fun getFloat(key: String?, defValue: Float): Float =
            (data[key] as? Float) ?: defValue

        override fun getBoolean(key: String?, defValue: Boolean): Boolean =
            (data[key] as? Boolean) ?: defValue

        override fun contains(key: String?): Boolean = data.containsKey(key)

        override fun edit(): SharedPreferences.Editor = object : SharedPreferences.Editor {
            private val pending = linkedMapOf<String, Any?>()
            private val removals = linkedSetOf<String>()
            private var clearAll = false

            override fun putString(key: String?, value: String?): SharedPreferences.Editor = apply {
                if (key != null) {
                    if (value == null) removals += key else pending[key] = value
                }
            }

            override fun putStringSet(key: String?, values: MutableSet<String>?): SharedPreferences.Editor = apply {
                if (key != null) {
                    if (values == null) removals += key else pending[key] = values.toSet()
                }
            }

            override fun putInt(key: String?, value: Int): SharedPreferences.Editor = apply {
                if (key != null) pending[key] = value
            }

            override fun putLong(key: String?, value: Long): SharedPreferences.Editor = apply {
                if (key != null) pending[key] = value
            }

            override fun putFloat(key: String?, value: Float): SharedPreferences.Editor = apply {
                if (key != null) pending[key] = value
            }

            override fun putBoolean(key: String?, value: Boolean): SharedPreferences.Editor = apply {
                if (key != null) pending[key] = value
            }

            override fun remove(key: String?): SharedPreferences.Editor = apply {
                if (key != null) {
                    pending.remove(key)
                    removals += key
                }
            }

            override fun clear(): SharedPreferences.Editor = apply {
                pending.clear()
                removals.clear()
                clearAll = true
            }

            override fun commit(): Boolean {
                apply()
                return true
            }

            override fun apply() {
                if (clearAll) data.clear()
                removals.forEach { data.remove(it) }
                pending.forEach { (k, v) -> data[k] = v }
            }
        }

        override fun registerOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit
        override fun unregisterOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit
    }

    private class InMemoryPrefsContext : ContextWrapper(null) {
        private val stores = linkedMapOf<String, InMemorySharedPreferences>()

        override fun getSharedPreferences(name: String?, mode: Int): SharedPreferences =
            stores.getOrPut(name ?: "default") { InMemorySharedPreferences() }

        override fun getApplicationContext(): Context = this
        override fun getPackageName(): String = "com.hayalos.launcher"

        fun snapshotAll(): Map<String, Map<String, Any?>> =
            stores.mapValues { (_, prefs) -> prefs.snapshot() }
    }

    private fun verifyCatalogRowsMutatePersistAndUndo(
        ctx: InMemoryPrefsContext,
        loader: (() -> Unit, (String, () -> Unit) -> Unit) -> List<IndexedSettingRow>,
        expectedCount: Int,
        expectedTabId: Int
    ) {
        val undoStack = SettingsUndoStack(maxEntries = 10)
        val initialRows = loader({}, { label, undo -> undoStack.push(label, undo) })
        assertEquals(expectedCount, initialRows.size)
        assertEquals(initialRows.size, initialRows.map { it.title }.toSet().size)
        assertTrue(initialRows.all { it.tabId == expectedTabId && it.desc.isNotBlank() && it.value.isNotBlank() })

        for (index in initialRows.indices) {
            val currentRows = loader({}, { label, undo -> undoStack.push(label, undo) })
            val before = currentRows[index]
            val beforeSnap = ctx.snapshotAll()

            before.onClick()
            val afterSnap = ctx.snapshotAll()
            val afterRows = loader({}, { _, _ -> })
            val after = afterRows[index]

            assertNotEquals(
                "Ayar degeri tiklamayla degismedi: ${before.title}",
                before.value,
                after.value
            )
            assertNotEquals(
                "Ayar SharedPreferences deposuna yazilmadi: ${before.title}",
                beforeSnap,
                afterSnap
            )

            val popped = undoStack.popAndUndo()
            assertFalse("Geri alma etiketi bos olmamali: ${before.title}", popped.isNullOrBlank())

            val restoredRows = loader({}, { _, _ -> })
            val restored = restoredRows[index]
            assertEquals(
                "Geri alma sonrasi ayar degeri eskiye donmedi: ${before.title}",
                before.value,
                restored.value
            )
        }
    }

    @Test
    fun all423CatalogRowsMutatePersistAndUndoCleanly() {
        val ctx = InMemoryPrefsContext()
        ContinueShelfPrefs.clearCache()

        verifyCatalogRowsMutatePersistAndUndo(
            ctx = ctx,
            loader = { _, onMutate -> HayalSettingsCatalog.topMenuAndIconRows(ctx, onMutate) },
            expectedCount = 182,
            expectedTabId = HayalSettingsCatalog.TAB_TOP_MENU_ICONS
        )
        verifyCatalogRowsMutatePersistAndUndo(
            ctx = ctx,
            loader = { _, onMutate -> HayalSettingsCatalog.shelvesAndCardRows(ctx, "midnight", onMutate) },
            expectedCount = 226,
            expectedTabId = HayalSettingsCatalog.TAB_SHELVES_CARDS
        )
        verifyCatalogRowsMutatePersistAndUndo(
            ctx = ctx,
            loader = { _, onMutate -> HayalSettingsCatalog.hayPlayerRows(ctx, onMutate) },
            expectedCount = 15,
            expectedTabId = HayalSettingsCatalog.TAB_PLAYER_MEDIA
        )
    }

    @Test
    fun appearanceScopesPartitionAllRealCatalogRows() {
        val ctx = InMemoryPrefsContext()
        ContinueShelfPrefs.clearCache()
        try {
            val top = HayalSettingsCatalog.topMenuAndIconRows(ctx) { _, _ -> }
            val shelves = HayalSettingsCatalog.shelvesAndCardRows(ctx, "midnight") { _, _ -> }
            for ((tab, rows) in listOf(19 to top, 20 to shelves)) {
                val scopes = SettingsAppearanceScopes.options(tab).filter { it.id != SettingsAppearanceScopes.ALL }
                assertTrue(scopes.all { scope -> rows.any { SettingsAppearanceScopes.matches(tab, scope.id, it.title) } })
                rows.forEach { row ->
                    assertEquals(row.title, 1, scopes.count { SettingsAppearanceScopes.matches(tab, it.id, row.title) })
                }
            }
            val continueRows = shelves.filter { SettingsAppearanceScopes.matches(20, "continue", it.title) }
            assertEquals(16, continueRows.size)
            assertTrue(continueRows.all { SettingsAppearanceScopes.editorTab(it.title) in setOf(1, 2, 3, 4, 6, 7) })
            assertEquals(14, top.count { SettingsAppearanceScopes.matches(19, "home", it.title) })
        } finally { ContinueShelfPrefs.clearCache() }
    }

    @Test
    fun sixAdditionalDockControlsPersistAndUndoThroughTheRealPreferences() {
        val ctx = InMemoryPrefsContext()
        verifyCatalogRowsMutatePersistAndUndo(
            ctx = ctx,
            loader = { _, onMutate -> HayalSettingsCatalog.dockDetailedRows(ctx, onMutate) },
            expectedCount = 6,
            expectedTabId = 5
        )
        val row = HayalSettingsCatalog.dockDetailedRows(ctx) { _, _ -> }.first { it.title == "Dock zemin rengi" }
        row.onClick()
        val p = ctx.getSharedPreferences("hayalos_dock_appearance", Context.MODE_PRIVATE)
        assertEquals(0, p.getInt("customBackgroundColor", -1))
        assertEquals(-1, p.getInt("customTileColor", -1))
    }

    @Test
    fun elementUndoRestoresInheritanceAndDoesNotTouchAnotherThemeOrElement() {
        val ctx = InMemoryPrefsContext()
        ThemeElementAppearancePrefs.clearCache()
        val theme = "skin-nova-command"
        val element = "dock.container"
        val other = "top.clock"
        try {
            val original = ThemeElementAppearancePrefs.snapshot(ctx, theme, element)
            assertTrue(original.isEmpty())
            val base = ThemeElementAppearancePrefs.get(ctx, theme, element, 4)
            ThemeElementAppearancePrefs.set(ctx, theme, other, base.copy(width = 4), explicitProperties = setOf("width"))
            ThemeElementAppearancePrefs.set(ctx, "skin-mosaic-pro", element, base.copy(height = 3), explicitProperties = setOf("height"))
            ThemeElementAppearancePrefs.set(ctx, theme, element, base.copy(radius = 5, width = 1),
                explicitRadius = true, explicitProperties = setOf("radius", "width"))
            assertTrue(ThemeElementAppearancePrefs.isPropertyCustomized(ctx, theme, element, "radius"))
            ThemeElementAppearancePrefs.restoreSnapshot(ctx, theme, element, original)
            assertEquals(4, ThemeElementAppearancePrefs.get(ctx, theme, element, 4).radius)
            assertFalse(ThemeElementAppearancePrefs.isPropertyCustomized(ctx, theme, element, "radius"))
            assertEquals(4, ThemeElementAppearancePrefs.get(ctx, theme, other).width)
            assertEquals(3, ThemeElementAppearancePrefs.get(ctx, "skin-mosaic-pro", element).height)
        } finally { ThemeElementAppearancePrefs.clearCache() }
    }

    @Test
    fun approvedPlayerStyleUsesThemeSpecificStorageAndUndo() {
        val ctx = InMemoryPrefsContext()
        val undo = SettingsUndoStack()
        val theme = "skin-nova-command"
        fun row() = HayalSettingsCatalog.hayPlayerRows(ctx, theme) { label, revert -> undo.push(label, revert) }
            .single { it.title == "HayPlayer arayüz tasarımı" }
        assertEquals("Yıldız Komuta • Tema düzeni", row().value)
        row().onClick()
        assertEquals("Klasik", row().value)
        val p = ctx.getSharedPreferences("haytv_player", Context.MODE_PRIVATE)
        assertEquals("classic", p.getString("player_visual_style_skin-nova-command", null))
        assertFalse(p.contains("player_visual_style"))
        undo.popAndUndo()
        assertFalse(p.contains("player_visual_style_skin-nova-command"))
        assertEquals("Yıldız Komuta • Tema düzeni", row().value)
    }

    @Test
    fun playerVisualStylePersistsAndCanBeUndone() {
        val ctx = InMemoryPrefsContext()
        val undo = SettingsUndoStack(maxEntries = 10)
        fun row() = HayalSettingsCatalog.hayPlayerRows(ctx) { label, revert -> undo.push(label, revert) }
            .single { it.title == "HayPlayer arayüz tasarımı" }
        assertEquals("Klasik", row().value)
        row().onClick()
        assertEquals("Sinema Camı", row().value)
        assertEquals("cinema", ctx.getSharedPreferences("haytv_player", Context.MODE_PRIVATE).getString("player_visual_style", null))
        assertFalse(undo.popAndUndo().isNullOrBlank())
        assertEquals("Klasik", row().value)
        row().onClick()
        row().onClick()
        assertEquals("Canlı Merkez", row().value)
        assertEquals("live_center", ctx.getSharedPreferences("haytv_player", Context.MODE_PRIVATE).getString("player_visual_style", null))
        for ((label, key) in listOf("Atlas" to "atlas", "Prizma" to "prism", "İmza" to "signature", "İçeriğe Özel" to "content_adaptive", "Sağ Kanal Listesi" to "html_right", "Üç Sütunlu Sinema" to "html_theater")) {
            row().onClick()
            assertEquals(label, row().value)
            assertEquals(key, ctx.getSharedPreferences("haytv_player", Context.MODE_PRIVATE).getString("player_visual_style", null))
        }
        row().onClick()
        assertEquals("Klasik", row().value)
        assertFalse(undo.popAndUndo().isNullOrBlank())
        assertEquals("Üç Sütunlu Sinema", row().value)
    }

    @Test
    fun infoPanelPositionCyclesPersistsAndCanBeUndone() {
        val ctx = InMemoryPrefsContext()
        val undo = SettingsUndoStack(maxEntries = 10)
        fun row() = HayalSettingsCatalog.hayPlayerRows(ctx) { label, revert -> undo.push(label, revert) }
            .single { it.title == "Bilgi paneli konumu" }
        val prefs = ctx.getSharedPreferences("haytv_player", Context.MODE_PRIVATE)
        assertEquals("Sol", row().value)
        row().onClick()
        assertEquals("Sağ", row().value)
        assertEquals("right", prefs.getString("info_panel_position", null))
        row().onClick()
        assertEquals("Alt", row().value)
        assertEquals("bottom", prefs.getString("info_panel_position", null))
        row().onClick()
        assertEquals("Sol", row().value)
        assertEquals("left", prefs.getString("info_panel_position", null))
        assertFalse(undo.popAndUndo().isNullOrBlank())
        assertEquals("Alt", row().value)
        assertEquals("bottom", prefs.getString("info_panel_position", null))
    }

    @Test
    fun cfgSettingsSmartScenesAndDefaultSceneResetAllPersistProperly() {
        val prefs = InMemorySharedPreferences()
        val cfg = Cfg(prefs)

        // Tum temel ayarlarin anlik mutasyonu ve SharedPreferences kaydi
        cfg.cycle("glass", cfg.glass, 3)
        cfg.cycle("interfaceScale", cfg.interfaceScale, 3)
        cfg.cycle("motionSpeed", cfg.motionSpeed, 3)
        cfg.flip("bigText", cfg.bigText)
        cfg.flip("anim", cfg.anim)
        cfg.flip("clock24", cfg.clock24)
        cfg.flip("showDate", cfg.showDate)
        cfg.flip("showStats", cfg.showStats)
        cfg.flip("favFirst", cfg.favFirst)
        cfg.setGlobalBool("appShowLabels", cfg.appShowLabels, false)
        cfg.setGlobalBool("appHideSystemApps", cfg.appHideSystemApps, true)
        cfg.setGlobalBool("appShowUsageCount", cfg.appShowUsageCount, true)
        cfg.setInt("feedRefreshMinutes", cfg.feedRefreshMinutes, 15)
        cfg.saveNote("Canli TV hatirlatma")
        cfg.saveBrandName("TESTTV")

        val reloaded = Cfg(prefs)
        assertEquals(cfg.glass.intValue, reloaded.glass.intValue)
        assertEquals(cfg.interfaceScale.intValue, reloaded.interfaceScale.intValue)
        assertEquals(cfg.motionSpeed.intValue, reloaded.motionSpeed.intValue)
        assertEquals(cfg.bigText.value, reloaded.bigText.value)
        assertEquals(cfg.anim.value, reloaded.anim.value)
        assertEquals(cfg.clock24.value, reloaded.clock24.value)
        assertEquals(cfg.appShowLabels.value, reloaded.appShowLabels.value)
        assertEquals(cfg.appHideSystemApps.value, reloaded.appHideSystemApps.value)
        assertEquals(15, reloaded.feedRefreshMinutes.intValue)
        assertEquals("Canli TV hatirlatma", reloaded.note.value)
        assertEquals("TESTTV", reloaded.brandName.value)

        // Aktif widget toggle'larinin tamami kalici olarak acilip kapanmali
        HayalWidgetKeys.forEach { key ->
            cfg.setWidgetEnabled(key, false)
            assertFalse("Widget kapatilamadi: $key", widgetEnabled(cfg, key))
            cfg.setWidgetEnabled(key, true)
            assertTrue("Widget acilamadi: $key", widgetEnabled(cfg, key))
        }

        // Tum akilli sahneler uygulanmali; ardından "default" sahnesi bigText ve aktif modulleri sifirlamali
        val scenes = listOf(
            "cinema", "game", "night", "minimal", "saver", "work", "family",
            "music", "travel", "focus", "reading", "presentation"
        )
        scenes.forEach { scene -> cfg.applyPreset(scene) }
        assertTrue(cfg.bigText.value)
        assertFalse(cfg.moduleMedia.value)

        cfg.applyPreset("default")
        assertFalse(cfg.bigText.value)
        assertTrue(cfg.moduleLifestyle.value)
        assertTrue(cfg.modulePrayer.value)
        assertTrue(cfg.moduleMedia.value)

        // Tam reset varsayilanlara dondurmeli
        cfg.reset()
        assertEquals(0, cfg.theme.intValue)
        assertEquals("HAYALOS", cfg.brandName.value)
        assertTrue(cfg.anim.value)
        assertFalse(cfg.bigText.value)
    }

    @Test
    fun widgetScaleFocusAppearancePresentationAndSearchWorkCrossCategory() {
        val ctx = InMemoryPrefsContext()

        WidgetLayoutState.load(ctx, "midnight", defaultWidgetsForTheme("midnight"))
        val initialScale = WidgetLayoutState.contentScale(HayalWidgetKeys.first())
        WidgetLayoutState.adjustAllContentScales(ctx, "midnight", 0.1f)
        assertEquals((initialScale + 0.1f).coerceIn(0.7f, 1.5f), WidgetLayoutState.contentScale(HayalWidgetKeys.first()), 0.001f)
        repeat(10) { WidgetLayoutState.adjustAllContentScales(ctx, "midnight", -0.1f) }
        assertEquals(0.7f, WidgetLayoutState.contentScale(HayalWidgetKeys.first()), 0.001f)

        FocusAppearanceState.set(ctx, "style", 2)
        FocusAppearanceState.set(ctx, "color", 4)
        assertEquals(2, FocusAppearanceState.style)
        assertEquals(4, FocusAppearanceState.color)

        SettingsPresentationPrefs.setCompactCards(ctx, true)
        SettingsPresentationPrefs.setShowDescriptions(ctx, false)
        assertTrue(SettingsPresentationPrefs.compactCards(ctx))
        assertFalse(SettingsPresentationPrefs.showDescriptions(ctx))

        // Tum katalog satirlari uzerinde kategoriler arasi genel arama
        val allCatalogRows = HayalSettingsCatalog.topMenuAndIconRows(ctx) { _, _ -> } +
            HayalSettingsCatalog.shelvesAndCardRows(ctx, "midnight") { _, _ -> } +
            HayalSettingsCatalog.hayPlayerRows(ctx) { _, _ -> }
        assertEquals(423, allCatalogRows.size)
        val subtitleHits = SettingsCenterStore.filterRows(allCatalogRows, "altyazi", SettingsViewMode.ADVANCED)
        assertTrue(subtitleHits.any { it.tabId == HayalSettingsCatalog.TAB_PLAYER_MEDIA })
        val shelfHits = SettingsCenterStore.filterRows(allCatalogRows, "Film İzle", SettingsViewMode.ADVANCED)
        assertTrue(shelfHits.size >= 30)
    }

    @Test
    fun continueShelfCatalogUsesTheActualRendererStore() {
        val ctx = InMemoryPrefsContext()
        ContinueShelfPrefs.clearCache()
        val prefs = ctx.getSharedPreferences("hayalos_continue_shelf", Context.MODE_PRIVATE)
        prefs.edit().putInt("count", 8).apply()
        var undo: (() -> Unit)? = null
        fun rows() = HayalSettingsCatalog.shelvesAndCardRows(ctx, "midnight") { _, action -> undo = action }
        try {
            assertEquals(16, rows().count { it.title.startsWith("İzlemeye Devam Et • ") })
            assertFalse(rows().any { it.title.startsWith("Widget Rafı • ") })
            val row = rows().single { it.title == "İzlemeye Devam Et • Kart sayısı" }
            assertEquals("8", row.value)
            row.onClick()
            assertEquals(9, ContinueShelfPrefs.count.intValue)
            assertEquals(9, prefs.getInt("count", 0))
            undo?.invoke()
            assertEquals(8, prefs.getInt("count", 0))
            ContinueShelfPrefs.clearCache()
            assertEquals("8", rows().single { it.title == row.title }.value)
            ContinueShelfPrefs.reset(ctx)
            assertEquals(4, prefs.getInt("count", 0))
            assertEquals(4, ContinueShelfPrefs.count.intValue)
        } finally {
            ContinueShelfPrefs.clearCache()
        }
    }

    @Test
    fun shelfCatalogAliasesShareRendererPrefsAndPreserveExistingValues() {
        val ctx = InMemoryPrefsContext()
        val prefs = ctx.getSharedPreferences("hayalos_shelf_title_appearance", Context.MODE_PRIVATE)
        ShelfTitleAppearancePrefs.clearCache()
        try {
            prefs.edit()
                .putInt("movies_cardWidth", 4)
                .putInt("movies_titleTextColor", 2)
                .putInt("movie_titleTextColor", 6)
                .putBoolean("channels_categoryOutline", false)
                .apply()
            assertEquals(4, ShelfTitleAppearancePrefs.get(ctx, "movie").cardWidth)
            assertEquals(6, ShelfTitleAppearancePrefs.get(ctx, "movies").titleTextColor)
            assertFalse(ShelfTitleAppearancePrefs.get(ctx, "live").categoryOutline)
            val film = ShelfTitleAppearancePrefs.get(ctx, "movies")
            ShelfTitleAppearancePrefs.set(ctx, "movies", film.copy(cardWidth = 1))
            assertEquals(1, ShelfTitleAppearancePrefs.get(ctx, "movie").cardWidth)
            val tv = ShelfTitleAppearancePrefs.get(ctx, "live")
            ShelfTitleAppearancePrefs.set(ctx, "live", tv.copy(categoryOutline = true))
            assertTrue(ShelfTitleAppearancePrefs.get(ctx, "channels").categoryOutline)
            ShelfTitleAppearancePrefs.clearCache()
            assertEquals(1, ShelfTitleAppearancePrefs.get(ctx, "movies").cardWidth)
            assertTrue(ShelfTitleAppearancePrefs.get(ctx, "channels").categoryOutline)
            assertEquals(4, prefs.getInt("movies_cardWidth", -1))
        } finally {
            ShelfTitleAppearancePrefs.clearCache()
        }
    }

    @Test
    fun topIconStyleAndShapeAndShelfCategoryOutlineWork() {
        val ctx = InMemoryPrefsContext()
        TopIconAppearancePrefs.clearCache()

        val key = "search"
        val scalesAndAlphas = (0..3).map { style ->
            TopIconAppearancePrefs.set(ctx, key, TopIconAppearance(size = 3, iconStyle = style))
            TopIconAppearancePrefs.styleScale(ctx, key) to TopIconAppearancePrefs.styleAlpha(ctx, key)
        }
        assertEquals(4, scalesAndAlphas.toSet().size)
        TopIconAppearancePrefs.set(ctx, key, TopIconAppearance(size = 3, iconStyle = 2))
        assertEquals(1.12f, TopIconAppearancePrefs.scale(ctx, key), 0.001f)
        TopIconAppearancePrefs.set(ctx, key, TopIconAppearance(size = 3, iconStyle = 1))
        assertEquals(0.88f, TopIconAppearancePrefs.scale(ctx, key), 0.001f)
        assertEquals(0.74f, TopIconAppearancePrefs.styleAlpha(ctx, key), 0.001f)

        TopIconAppearancePrefs.set(ctx, key, TopIconAppearance(shape = 0))
        val circleShape = TopIconAppearancePrefs.shape(ctx, key)
        TopIconAppearancePrefs.set(ctx, key, TopIconAppearance(shape = 5))
        val ovalShape = TopIconAppearancePrefs.shape(ctx, key)
        assertNotEquals("Daire ve Oval sekilleri birbirinden farkli olmali", circleShape, ovalShape)

        val shelfKey = "shelf_movie"
        ShelfTitleAppearancePrefs.clearCache()
        ShelfTitleAppearancePrefs.set(ctx, shelfKey, ShelfTitleAppearance(categoryOutline = false))
        assertFalse(ShelfTitleAppearancePrefs.get(ctx, shelfKey).categoryOutline)
        ShelfTitleAppearancePrefs.set(ctx, shelfKey, ShelfTitleAppearance(categoryOutline = true))
        assertTrue(ShelfTitleAppearancePrefs.get(ctx, shelfKey).categoryOutline)
        ShelfTitleAppearancePrefs.clearCache()
        assertTrue(ShelfTitleAppearancePrefs.get(ctx, shelfKey).categoryOutline)
    }
}
