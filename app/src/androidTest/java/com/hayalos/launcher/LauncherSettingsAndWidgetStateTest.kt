package com.hayalos.launcher

import android.content.Context
import androidx.compose.ui.graphics.asImageBitmap
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LauncherSettingsAndWidgetStateTest {

    @Test
    fun settingsSubpagesReturnToSettingsOnBack() {
        listOf(
            "keytest", "guide", "about", "contact", "update", "wallpaper", "icons",
            "advanced", "advanced_remote", "advanced_security", "setup",
            "modules", "phone_edit", "prayer_settings", "studio", "notif"
        ).forEach { page ->
            assertTrue("$page Ayarlar alt ekranı olarak tanınmadı", isSettingsSubpage(page))
        }
        assertTrue(!isSettingsSubpage("home"))
        assertTrue(!isSettingsSubpage("iptv"))
        assertTrue(!isSettingsSubpage("haybook"))
        assertTrue(!isSettingsSubpage("haycast"))
    }

    @Test
    fun everyVisibleSettingsCategoryBelongsToExactlyOneMainGroup() {
        val categoryIds = HAYALOS_SETTINGS_GROUPS.flatMap { it.second }
        assertEquals(categoryIds.size, categoryIds.toSet().size)
        assertEquals(
            listOf(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 12, 13, 14, 16, 18, 19, 20, 21),
            categoryIds.sorted()
        )
        val groupNames = HAYALOS_SETTINGS_GROUPS.map { it.first }
        assertEquals(groupNames.size, groupNames.toSet().size)
    }

    @Test
    fun everyWidgetCanBeShownHiddenResizedAndReordered() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val themeId = "android_test_widget_layout"
        val prefs = context.getSharedPreferences("hayalos_widget_layout", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()

        WidgetLayoutState.load(context, themeId, defaultWidgetsForTheme(themeId))
        WidgetLayoutState.reset(context, themeId, defaultWidgetsForTheme(themeId))

        assertEquals(HayalWidgetKeys.toSet(), WidgetLayoutState.order.toSet())

        HayalWidgetKeys.forEach { key ->
            val before = WidgetLayoutState.isVisible(key)
            WidgetLayoutState.toggleVisibility(context, themeId, key)
            assertEquals("Görünürlük değişmedi: $key", !before, WidgetLayoutState.isVisible(key))
            val savedVisible = prefs.getString("visible.$themeId", "").orEmpty().split(",").toSet()
            assertEquals("Görünürlük kaydedilmedi: $key", !before, key in savedVisible)
        }

        WidgetLayoutState.resize(context, themeId, "clock", width = 414, height = 222)
        assertEquals(414, WidgetLayoutState.width("clock"))
        assertEquals(222, WidgetLayoutState.height("clock"))
        assertEquals(414, prefs.getInt("width.$themeId.clock", -1))
        assertEquals(222, prefs.getInt("height.$themeId.clock", -1))

        val widthBeforeSizeAction = WidgetLayoutState.width("clock")
        val heightBeforeSizeAction = WidgetLayoutState.height("clock")
        WidgetLayoutState.cycleSize(context, themeId, "clock")
        assertTrue("Büyüt komutu gerçek genişliği değiştirmedi", WidgetLayoutState.width("clock") > widthBeforeSizeAction)
        assertTrue("Büyüt komutu gerçek yüksekliği değiştirmedi", WidgetLayoutState.height("clock") > heightBeforeSizeAction)

        val orderBefore = WidgetLayoutState.order.toList()
        val beforeIndex = WidgetLayoutState.order.indexOf("clock")
        val allVisible = HayalWidgetKeys.toSet()

        // Yatay oklar aynı satırda sağa/sola, dikey oklar bir satır yukarı/aşağı taşır.
        WidgetLayoutState.moveVisibleDirectional(context, themeId, "clock", 1, 0, 3, allVisible)
        assertEquals(beforeIndex + 1, WidgetLayoutState.order.indexOf("clock"))
        WidgetLayoutState.moveVisibleDirectional(context, themeId, "clock", -1, 0, 3, allVisible)
        assertEquals(orderBefore, WidgetLayoutState.order.toList())

        WidgetLayoutState.moveVisibleDirectional(context, themeId, "clock", 0, 1, 3, allVisible)
        assertEquals(beforeIndex + 3, WidgetLayoutState.order.indexOf("clock"))
        WidgetLayoutState.moveVisibleDirectional(context, themeId, "clock", 0, -1, 3, allVisible)
        assertEquals(orderBefore, WidgetLayoutState.order.toList())

        val savedOrder = prefs.getString("order.$themeId", "").orEmpty().split(",")
        assertEquals(WidgetLayoutState.order.toList(), savedOrder)
        val savedThemeOrder = WidgetLayoutState.order.toList()
        val savedClockWidth = WidgetLayoutState.width("clock")
        val savedClockVisible = WidgetLayoutState.isVisible("clock")
        val other="android_test_widget_layout_other"
        WidgetLayoutState.load(context, other)
        WidgetLayoutState.reset(context, other)
        assertNotEquals(savedClockWidth, WidgetLayoutState.width("clock"))
        WidgetLayoutState.resize(context, other, "clock",width=300)
        WidgetLayoutState.load(context, themeId)
        assertEquals(savedThemeOrder, WidgetLayoutState.order.toList())
        assertEquals(savedClockWidth, WidgetLayoutState.width("clock"))
        assertEquals(savedClockVisible, WidgetLayoutState.isVisible("clock"))
    }

    @Test
    fun advancedScenesApplyAndPersistTheirWidgetAndModuleSettings() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val prefs = context.getSharedPreferences("hayalos_android_test_scenes", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()

        val cfg = Cfg(prefs)
        cfg.applyPreset("work")
        assertEquals("skin-ivory-lounge", Themes[cfg.theme.intValue].id)
        assertEquals(cfg.theme.intValue, Cfg(prefs).theme.intValue)
        assertTrue(cfg.wClock.value)
        assertTrue(cfg.wCalendar.value)
        assertTrue(cfg.wFav.value)
        assertTrue(cfg.wQuick.value)
        assertFalse(cfg.wNote.value)
        assertTrue(cfg.wTimer.value)

        // Retired feed widgets must stay disabled even when an older backup requests them.
        cfg.restoreFromDataStore(mapOf(
            "wNews" to true, "wSports" to true, "wExchange" to true, "wNote" to true,
            "module.news" to true, "module.sports" to true, "module.finance" to true
        ))
        cfg.setWidgetEnabled("news", true)
        cfg.setWidgetEnabled("sports", true)
        cfg.setWidgetEnabled("exchange", true)
        assertFalse(cfg.wNews.value)
        assertFalse(cfg.wSports.value)
        assertFalse(cfg.wExchange.value)
        assertFalse(cfg.wNote.value)
        assertFalse(cfg.moduleNews.value)
        assertFalse(cfg.moduleSports.value)
        assertFalse(cfg.moduleFinance.value)

        cfg.applyPreset("focus")
        assertEquals(false, cfg.anim.value)
        assertEquals(false, cfg.boot.value)
        assertTrue(cfg.lite.value.not())
        assertEquals(false, cfg.moduleNews.value)
        assertEquals(false, cfg.wNews.value)
        assertEquals(false, prefs.getBoolean("wNews", false))

        cfg.applyPreset("family")
        assertEquals("skin-ivory-lounge", Themes[cfg.theme.intValue].id)
        assertEquals(cfg.theme.intValue, Cfg(prefs).theme.intValue)
        assertTrue(cfg.modulePrayer.value)
        assertTrue(cfg.wPrayer.value)
        assertTrue(cfg.wQuran.value)
    }

    @Test
    fun appSortingSupportsAlphabeticUsageAndInstallDateModes() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val prefs = context.getSharedPreferences("hayalos_android_test_sort", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        val cfg = Cfg(prefs)
        val store = Store(prefs, context, db = null, migrateLegacy = false)
        store.updateGuestMode(false)
        val icon = android.graphics.Bitmap.createBitmap(2, 2, android.graphics.Bitmap.Config.ARGB_8888).asImageBitmap()
        val apps = listOf(
            TvApp("Beta", "test.beta", icon, Kind.TOOLS, installed = 100L),
            TvApp("Alfa", "test.alfa", icon, Kind.TOOLS, installed = 300L),
            TvApp("Gamma", "test.gamma", icon, Kind.TOOLS, installed = 200L)
        )
        store.recordLaunch("test.beta")
        store.recordLaunch("test.beta")
        store.recordLaunch("test.gamma")
        store.recordLaunch("test.alfa")

        cfg.setInt("sort", cfg.sort, 0)
        assertEquals(listOf("Alfa", "Beta", "Gamma"), orderApps(apps, cfg, store).map { it.label })
        cfg.setInt("sort", cfg.sort, 3)
        assertEquals(listOf("Gamma", "Beta", "Alfa"), orderApps(apps, cfg, store).map { it.label })
        cfg.setInt("sort", cfg.sort, 1)
        assertEquals("Beta", orderApps(apps, cfg, store).first().label)
        cfg.setInt("sort", cfg.sort, 4)
        assertEquals(listOf("Alfa", "Gamma", "Beta"), orderApps(apps, cfg, store).map { it.label })
        cfg.setInt("sort", cfg.sort, 5)
        assertEquals(listOf("Beta", "Gamma", "Alfa"), orderApps(apps, cfg, store).map { it.label })
        cfg.setInt("sort", cfg.sort, 6)
        assertEquals("Alfa", orderApps(apps, cfg, store).first().label)
    }

    @Test
    fun staleRoomMirrorCannotEraseNewUsageOrResurrectClearedHistory() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val prefs = context.getSharedPreferences("hayalos_android_test_library_mirror", Context.MODE_PRIVATE)
        prefs.edit().clear().putInt("cnt.test.beta", 9).putLong("last.test.beta", 300L).commit()
        val database = androidx.room.Room.inMemoryDatabaseBuilder(context, HayalDatabase::class.java).build()
        val dao = database.appUsage()
        var store: Store? = null
        try {
            kotlinx.coroutines.runBlocking {
                dao.upsertAll(listOf(AppUsageEntity("test.beta", 1, 100L), AppUsageEntity("test.stale", 7, 200L)))
                val current = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                    Store(prefs, context, db = dao, migrateLegacy = false).also { it.updateGuestMode(false) }
                }
                store = current
                kotlinx.coroutines.withTimeout(8000) {
                    while (dao.all().singleOrNull()?.launchCount != 9) kotlinx.coroutines.delay(25)
                }
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                    assertEquals(9, current.counts["test.beta"])
                    assertFalse(current.counts.containsKey("test.stale"))
                    current.recordLaunch("test.beta")
                    current.recordLaunch("test.beta")
                    current.clearUsage()
                }
                kotlinx.coroutines.withTimeout(8000) {
                    while (dao.all().isNotEmpty()) kotlinx.coroutines.delay(25)
                }
                current.close()
                // Simulate old Room data surviving a failed mirror write before restart.
                dao.upsertAll(listOf(AppUsageEntity("test.beta", 44, 500L)))
                val restored = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) { Store(prefs, context, db = dao, migrateLegacy = false) }
                store = restored
                kotlinx.coroutines.withTimeout(8000) {
                    while (dao.all().isNotEmpty()) kotlinx.coroutines.delay(25)
                }
                assertTrue(restored.counts.isEmpty())
                assertTrue(restored.last.isEmpty())
            }
        } finally {
            store?.close()
            database.close()
            prefs.edit().clear().commit()
        }
    }

    @Test
    fun appCenterAppearanceSettingsPersistAndControlGridDensityAndLabels() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val prefs = context.getSharedPreferences("hayalos_android_test_app_appearance", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        val cfg = Cfg(prefs)

        cfg.setInt("appIconSize", cfg.appIconSize, 3)
        cfg.setInt("appGridSize", cfg.appGridSize, 2)
        cfg.setGlobalBool("appShowLabels", cfg.appShowLabels, false)
        cfg.setGlobalBool("appShowFavoriteMarks", cfg.appShowFavoriteMarks, false)
        cfg.setGlobalBool("appHideSystemApps", cfg.appHideSystemApps, true)
        cfg.setGlobalBool("appShowNewBadge", cfg.appShowNewBadge, false)
        cfg.setGlobalBool("appShowUsageCount", cfg.appShowUsageCount, true)

        assertEquals(3, cfg.appIconSize.intValue)
        assertEquals(2, cfg.appGridSize.intValue)
        assertEquals(false, cfg.appShowLabels.value)
        assertEquals(false, cfg.appShowFavoriteMarks.value)
        assertEquals(true, cfg.appHideSystemApps.value)
        assertEquals(false, cfg.appShowNewBadge.value)
        assertEquals(true, cfg.appShowUsageCount.value)
        assertEquals(3, prefs.getInt("appIconSize", -1))
        assertEquals(2, prefs.getInt("appGridSize", -1))
        assertEquals(false, prefs.getBoolean("appShowLabels", true))
        assertEquals(false, prefs.getBoolean("appShowFavoriteMarks", true))
        assertEquals(true, prefs.getBoolean("appHideSystemApps", false))
        assertEquals(false, prefs.getBoolean("appShowNewBadge", true))
        assertEquals(true, prefs.getBoolean("appShowUsageCount", false))
    }

    @Test
    fun settingsPresentationOptionsPersistAcrossPageRecreation() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        SettingsPresentationPrefs.reset(context)

        assertEquals(false, SettingsPresentationPrefs.compactCards(context))
        assertEquals(true, SettingsPresentationPrefs.showDescriptions(context))

        SettingsPresentationPrefs.setCompactCards(context, true)
        SettingsPresentationPrefs.setShowDescriptions(context, false)

        // Yeni bir okuma, ayar ekranı yeniden açıldığında alınacak değerleri temsil eder.
        assertEquals(true, SettingsPresentationPrefs.compactCards(context))
        assertEquals(false, SettingsPresentationPrefs.showDescriptions(context))

        SettingsPresentationPrefs.reset(context)
    }

    @Test
    fun settingsSurviveCfgRecreationAndRestoreThemeScopedWidgets() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val prefs = context.getSharedPreferences("hayalos_android_test_recreation", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()

        val first = Cfg(prefs)
        first.setInt("theme", first.theme, 1)
        first.setGlobalBool("appShowLabels", first.appShowLabels, false)
        first.setBool("wClock", first.wClock, false)
        first.setModuleEnabled("news", first.moduleNews, false)
        first.saveNote("Kalıcı not")

        val recreated = Cfg(prefs)
        assertEquals(1, recreated.theme.intValue)
        assertEquals(false, recreated.appShowLabels.value)
        assertEquals(false, recreated.moduleNews.value)
        assertEquals("Kalıcı not", recreated.note.value)

        // Tema kapsamındaki widget görünürlüğü DataStore'dan geri yüklenir.
        recreated.restoreFromDataStore(
            mapOf(
                "theme.aurora.wClock" to false,
                "theme.aurora.wWeather" to true
            )
        )
        assertEquals(false, recreated.wClock.value)
        assertEquals(true, recreated.wWeather.value)
    }

    @Test
    fun interfaceDensityPersistsAndResetsToBalanced() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val prefs = context.getSharedPreferences("hayalos_android_test_interface_scale", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        val cfg = Cfg(prefs)

        cfg.setInt("interfaceScale", cfg.interfaceScale, 0)
        assertEquals(0, cfg.interfaceScale.intValue)
        assertEquals(0, prefs.getInt("interfaceScale", -1))

        val recreated = Cfg(prefs)
        assertEquals(0, recreated.interfaceScale.intValue)
        recreated.setInt("interfaceScale", recreated.interfaceScale, 2)
        assertEquals(2, recreated.interfaceScale.intValue)
        recreated.setInt("motionSpeed", recreated.motionSpeed, 2)
        assertEquals(2, recreated.motionSpeed.intValue)
        val restored = Cfg(prefs)
        assertEquals(2, restored.motionSpeed.intValue)
        restored.reset()
        assertEquals(1, restored.interfaceScale.intValue)
        assertEquals(1, restored.motionSpeed.intValue)
    }

    @Test
    fun homeAndPerformanceSettingsPersistTheirValues() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val prefs = context.getSharedPreferences("hayalos_android_test_cfg", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()

        val cfg = Cfg(prefs)
        val originalAnimation = cfg.anim.value
        cfg.flip("anim", cfg.anim)
        assertEquals(!originalAnimation, cfg.anim.value)
        assertEquals(!originalAnimation, prefs.getBoolean("anim", originalAnimation))

        cfg.setInt("feedRefreshMinutes", cfg.feedRefreshMinutes, 15)
        assertEquals(15, cfg.feedRefreshMinutes.intValue)
        assertEquals(15, prefs.getInt("feedRefreshMinutes", -1))

        cfg.setBool("lite", cfg.lite, true)
        assertTrue(cfg.lite.value)
        assertTrue(prefs.getBoolean("lite", false))

        cfg.flip("showStats", cfg.showStats)
        assertEquals(false, cfg.showStats.value)
        assertEquals(false, prefs.getBoolean("showStats", true))
    }
}
