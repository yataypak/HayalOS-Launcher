package com.hayalos.launcher

import androidx.compose.ui.platform.testTag
import android.content.Context
import android.provider.Settings
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class SettingsScreenAuditTest {
    @get:Rule val screen = createComposeRule()

    // Independent of the badges rendered by SettingsPage. Never invoke destructive
    // actions, Android permission dialogs, account or backup flows in a row sweep.
    private val counts = mapOf(
        1 to 12, 2 to 7, 3 to 19, 4 to 16, 5 to 24, 6 to 13, 7 to 14, 8 to 10,
        9 to 8, 10 to 12, 12 to 6, 13 to 17, 14 to 26, 16 to 5, 18 to 2,
        19 to 182, 20 to 226, 21 to 15
    )

    private val routes = mapOf(
        (1 to "Kişiselleştirme merkezi") to "theme_install",
        (3 to "Namaz ve ezan ayarları") to "prayer_settings",
        (3 to "Widget Stüdyosu") to "studio",
        (4 to "Uygulama merkezi") to "apps/Tümü",
        (4 to "Favorileri yönet") to "apps/Favoriler",
        (4 to "Açık / son uygulamaları yönet") to "recent",
        (4 to "Icon Studio") to "icons",
        (5 to "Dock uygulamalarını yönet") to "apps/Tümü",
        (7 to "Profiller ve ebeveyn PIN'i") to "advanced",
        (7 to "Cihaz güvenliği") to "advanced_security",
        (8 to "Kumanda tuş eşleme") to "advanced_remote",
        (8 to "Tuş test ekranı") to "keytest",
        (10 to "İlk kurulum rehberi") to "setup",
        (10 to "İzin ve erişim merkezi") to "permissions",
        (10 to "Bildirim merkezi") to "notif",
        (12 to "Güncelleme Merkezi") to "update",
        (16 to "Bluetooth aksesuar ve kulaklık eşleme") to Settings.ACTION_BLUETOOTH_SETTINGS,
        (16 to "Fiziksel klavye ve harici giriş düzeni") to Settings.ACTION_HARD_KEYBOARD_SETTINGS,
        (16 to "Harici bellek ve USB depolama") to Settings.ACTION_MEMORY_CARD_SETTINGS,
        (16 to "HDMI ve TV giriş kaynakları") to "advanced_security",
        (16 to "Altyazı ve sistem erişilebilirlik tercihleri") to Settings.ACTION_CAPTIONING_SETTINGS,
        (14 to "Modül ve bileşen merkezi") to "modules",
        (14 to "Android görüntü ayarları") to Settings.ACTION_DISPLAY_SETTINGS,
        (14 to "Android ağ ayarları") to Settings.ACTION_WIFI_SETTINGS,
        (14 to "Tarih ve saat") to Settings.ACTION_DATE_SETTINGS,
        (14 to "Dil ve bölge") to Settings.ACTION_LOCALE_SETTINGS,
        (14 to "Klavye ve giriş yöntemleri") to Settings.ACTION_INPUT_METHOD_SETTINGS,
        (14 to "Pil tasarrufu") to Settings.ACTION_BATTERY_SAVER_SETTINGS,
        (14 to "Güvenlik ve ekran kilidi") to Settings.ACTION_SECURITY_SETTINGS,
        (14 to "Depolama yönetimi") to Settings.ACTION_INTERNAL_STORAGE_SETTINGS,
        (14 to "Geliştirici seçenekleri") to Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS,
        (14 to "Cihaz hakkında") to Settings.ACTION_DEVICE_INFO_SETTINGS,
        (14 to "Varsayılan uygulamalar") to Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS,
        (14 to "Hesap eşitleme") to Settings.ACTION_SYNC_SETTINGS,
        (14 to "Kablosuz ekran ve yayın") to Settings.ACTION_CAST_SETTINGS,
        (14 to "Gizlilik ve izin denetimi") to Settings.ACTION_PRIVACY_SETTINGS,
        (14 to "Veri kullanımı") to Settings.ACTION_DATA_USAGE_SETTINGS,
        (14 to "Ekran koruyucu ayarları") to Settings.ACTION_DREAM_SETTINGS,
        (14 to "İlk kurulum sihirbazı") to "setup",
        (14 to "İzinler ve sistem erişimleri") to "permissions",
        (14 to "Sistem sağlık merkezi • Performance Lab") to "perf",
        (14 to "Hayal Galeri ve Uyku") to "ambient_gallery",
        (14 to "Çökme ve tanılama raporu") to "contact",
        (14 to "HayalOS kullanım kılavuzu") to "guide",
        (14 to "Hakkımızda, iletişim ve geri bildirim") to "about",
        (18 to "HayCast • Telefon bağlantısı") to "phone_edit",
        (18 to "HayCast • Bağlantı güvenliği") to "phone_edit",
    )

    private fun displayedValue(node: SemanticsNodeInteraction): String {
        val semantics = node.fetchSemanticsNode().config
        return semantics.getOrNull(SemanticsProperties.StateDescription)
            ?: semantics[SemanticsProperties.Text].joinToString("|") { it.text }
    }

    private fun verifyChangeAndUndo(node: SemanticsNodeInteraction, title: String) {
        val original = displayedValue(node)
        node.performClick()
        try {
            assertNotEquals("$title ekranda değişmedi", original, displayedValue(node))
        } finally {
            screen.onNodeWithText("Geri al:", substring = true)
                .assertIsDisplayed().performClick()
        }
        assertEquals("$title geri alınamadı", original, displayedValue(node))
    }

    @Test fun searchNavigatesToSettingBeforeExecutingAction() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val prefs = context.getSharedPreferences("search_navigation", Context.MODE_PRIVATE)
        val actions = mutableListOf<String>()
        val ui = UiCtx(Cfg(prefs), Store(prefs, context, db = null, migrateLegacy = false), Live(), emptyList(),
            {}, {}, { actions.add(it) }, { actions.add("apps/$it") }, { actions.add(it) }, {}, {})
        screen.setContent { SettingsPage(ui, emptyList()) {} }
        val field = screen.onNodeWithTag("settings-search")
        field.performTouchInput { click() }
        screen.waitForIdle()
        field.performTextInput("Depolama yönetimi")
        screen.onNode(hasText("Depolama yönetimi", substring = true) and hasTestTag("settings-row-0")).performClick()
        screen.waitForIdle()
        screen.runOnIdle { assertTrue(actions.isEmpty()) }
        val target = screen.onNode(hasText("Depolama yönetimi") and hasAnyAncestor(hasTestTag("settings-tab-14")))
        target.assertIsDisplayed().assertIsFocused().performClick()
        screen.runOnIdle { assertEquals(listOf(Settings.ACTION_INTERNAL_STORAGE_SETTINGS), actions) }
    }

    @Test fun appearanceAreaScopeDoesNotActivateOrHideSettingsPermanently() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val prefs = context.getSharedPreferences("settings_scope_audit", Context.MODE_PRIVATE)
        val oldMode = SettingsCenterStore.viewMode(context)
        val actions = mutableListOf<String>()
        val ui = UiCtx(Cfg(prefs), Store(prefs, context, db = null, migrateLegacy = false), Live(), emptyList(),
            {}, {}, { actions.add(it) }, { actions.add("apps/$it") }, { actions.add(it) }, {}, {})
        try {
            SettingsCenterStore.setViewMode(context, SettingsViewMode.ADVANCED)
            screen.setContent { SettingsPage(ui, emptyList()) {} }
            screen.onNodeWithTag("settings-dashboard-grid").assertIsDisplayed()
            screen.onNodeWithTag("settings-group-0").performClick()
            screen.onNodeWithTag("settings-tabs").performScrollToIndex(2)
            screen.onNodeWithTag("settings-category-19").performClick()
            screen.onNodeWithTag("settings-area-scopes").performScrollToIndex(3)
            screen.onNodeWithTag("settings-area-home").performClick()
            screen.onNodeWithTag("settings-tab-19").performScrollToIndex(13)
            screen.onNode(hasTestTag("settings-row-13") and hasAnyAncestor(hasTestTag("settings-tab-19"))).assertIsDisplayed()
            screen.onNodeWithTag("settings-row-14").assertDoesNotExist()
            screen.runOnIdle { assertTrue(actions.isEmpty()) }
            screen.onNodeWithTag("settings-area-scopes").performScrollToIndex(0)
            screen.onNodeWithTag("settings-area-all").performClick()
            screen.onNodeWithTag("settings-tab-19").performScrollToIndex(181)
            screen.onNodeWithTag("settings-row-181").assertIsDisplayed()
        } finally { SettingsCenterStore.setViewMode(context, oldMode) }
    }

    @Test fun focusEntersScrolledSettingsWithoutJumpingToStart() {
        val entry = androidx.compose.ui.focus.FocusRequester()
        val rows = List(100) { SRow("Ayar $it", "", "Açık") {} }
        screen.setContent {
            SettingsList(rows, androidx.compose.ui.Modifier.testTag("scrolled-settings"), firstFocus = entry)
        }
        screen.onNodeWithTag("scrolled-settings").performScrollToIndex(50)
        screen.waitForIdle()
        screen.runOnIdle { entry.requestFocus() }
        screen.onNodeWithTag("settings-row-50").assertIsFocused()
        screen.onNodeWithTag("settings-row-0").assertDoesNotExist()
    }

    @Test fun settingsAcrossAllTabsRenderAndDispatch() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val prefs = context.getSharedPreferences("settings_ui_audit", Context.MODE_PRIVATE)
        val oldMode = SettingsCenterStore.viewMode(context)
        val descriptions = SettingsPresentationPrefs.showDescriptions(context)
        val actions = mutableListOf<String>()
        val ui = UiCtx(Cfg(prefs), Store(prefs, context, db = null, migrateLegacy = false), Live(), emptyList(),
            {}, {}, { actions.add(it) }, { actions.add("apps/$it") }, { actions.add(it) }, {}, {})
        try {
            SettingsCenterStore.setViewMode(context, SettingsViewMode.ADVANCED)
            SettingsPresentationPrefs.setShowDescriptions(context, true)
            screen.setContent { SettingsPage(ui, emptyList()) {} }
            val seen = mutableSetOf<Pair<Int,Int>>()
            HAYALOS_SETTINGS_GROUPS.forEachIndexed { group, (_, tabs) ->
                screen.onNodeWithTag("settings-groups").performScrollToIndex(group)
                screen.onNodeWithTag("settings-group-$group").performClick()
                tabs.forEachIndexed { index, tab ->
                    screen.onNodeWithTag("settings-tabs").performScrollToIndex(index)
                    screen.onNodeWithTag("settings-category-$tab").performClick()
                    val list = screen.onNodeWithTag("settings-tab-$tab")
                    val count = counts.getValue(tab)
                    if (tab == 14) screen.onNodeWithTag("settings-category-14").assert(hasText("26"))
                    repeat(count) { row ->
                        list.performScrollToIndex(row)
                        val node = screen.onNode(hasTestTag("settings-row-$row") and hasAnyAncestor(hasTestTag("settings-tab-$tab")))
                            .performScrollTo().assertIsDisplayed().assertIsEnabled().assertHasClickAction()
                        val text = node.fetchSemanticsNode().config[SemanticsProperties.Text]
                        assertTrue("Sekme $tab, satır $row", text.first().text.isNotBlank())
                        assertTrue(seen.add(tab to row))
                        val title = text.first().text
                        val routeKey = tab to title
                        when {
                            routeKey in routes -> {
                                val before = screen.runOnIdle { actions.size }
                                node.performClick()
                                screen.runOnIdle {
                                    assertEquals("Sekme $tab, satır $row, işlem: $title", before + 1, actions.size)
                                    assertEquals(title, routes.getValue(routeKey), actions.last())
                                }
                            }
                            tab in 19..21 || (tab == 5 && row in 18..23) || (tab == 1 && row in listOf(1,2,5,6,7)) ->
                                verifyChangeAndUndo(node, title)
                            tab == 1 && row == 4 -> {
                                val label = "Ayar satırlarının altındaki açıklamaları gösterir veya gizler"
                                node.assert(hasText(label)).performClick()
                                node.assert(!hasText(label)).performClick()
                                node.assert(hasText(label))
                            }
                        }
                    }
                    screen.onNodeWithTag("settings-row-$count").assertDoesNotExist()
                }
            }
            assertEquals(counts.values.sum(), seen.size)
            screen.runOnIdle { assertEquals(routes.size, actions.size) }
        } finally {
            SettingsCenterStore.setViewMode(context, oldMode)
            SettingsPresentationPrefs.setShowDescriptions(context, descriptions)
        }
    }
}
