package com.hayalos.launcher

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
        1 to 13, 2 to 7, 3 to 24, 4 to 16, 5 to 18, 6 to 15, 7 to 14, 8 to 10,
        9 to 8, 10 to 12, 12 to 6, 13 to 18, 14 to 32, 16 to 5, 18 to 2,
        19 to 179, 20 to 262, 21 to 14
    )

    private val routes = mapOf(
        "Tema galerisi" to "theme_install",
        "Duvar kâğıdı" to "wallpaper",
        "Namaz ve ezan ayarları" to "prayer_settings",
        "Widget Stüdyosu" to "studio",
        "Uygulama merkezi" to "apps/Tümü",
        "Favorileri yönet" to "apps/Favoriler",
        "Açık / son uygulamaları yönet" to "recent",
        "Icon Studio" to "icons",
        "Dock uygulamalarını yönet" to "apps/Tümü",
        "Profiller ve ebeveyn PIN'i" to "advanced",
        "Cihaz güvenliği" to "advanced_security",
        "Kumanda tuş eşleme" to "advanced_remote",
        "Tuş test ekranı" to "keytest",
        "İlk kurulum rehberi" to "setup",
        "İzin ve erişim merkezi" to "permissions",
        "Bildirim merkezi" to "notif",
        "Güncelleme Merkezi" to "update",
        "Bluetooth aksesuar ve kulaklık eşleme" to Settings.ACTION_BLUETOOTH_SETTINGS,
        "Fiziksel klavye ve harici giriş düzeni" to Settings.ACTION_HARD_KEYBOARD_SETTINGS,
        "Harici bellek ve USB depolama" to Settings.ACTION_MEMORY_CARD_SETTINGS,
        "HDMI ve TV giriş kaynakları" to "advanced_security",
        "Altyazı ve sistem erişilebilirlik tercihleri" to Settings.ACTION_CAPTIONING_SETTINGS,
        "Modüler özellik yönetimi" to "modules",
        "Android görüntü ayarları" to Settings.ACTION_DISPLAY_SETTINGS,
        "Android ağ ayarları" to Settings.ACTION_WIFI_SETTINGS,
        "Tarih ve saat" to Settings.ACTION_DATE_SETTINGS,
        "Dil ve bölge" to Settings.ACTION_LOCALE_SETTINGS,
        "Klavye ve giriş yöntemleri" to Settings.ACTION_INPUT_METHOD_SETTINGS,
        "Pil tasarrufu" to Settings.ACTION_BATTERY_SAVER_SETTINGS,
        "Güvenlik ve ekran kilidi" to Settings.ACTION_SECURITY_SETTINGS,
        "Depolama yönetimi" to Settings.ACTION_INTERNAL_STORAGE_SETTINGS,
        "Geliştirici seçenekleri" to Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS,
        "Cihaz hakkında" to Settings.ACTION_DEVICE_INFO_SETTINGS,
        "Varsayılan uygulamalar" to Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS,
        "Hesap eşitleme" to Settings.ACTION_SYNC_SETTINGS,
        "Kablosuz ekran ve yayın" to Settings.ACTION_CAST_SETTINGS,
        "Yazdırma hizmetleri" to Settings.ACTION_PRINT_SETTINGS,
        "Gizlilik ve izin denetimi" to Settings.ACTION_PRIVACY_SETTINGS,
        "Veri kullanımı" to Settings.ACTION_DATA_USAGE_SETTINGS,
        "Ekran koruyucu ayarları" to Settings.ACTION_DREAM_SETTINGS,
        "İlk kurulum sihirbazı" to "setup",
        "İzinler ve sistem erişimleri" to "permissions",
        "Performance Lab" to "perf",
        "HayalOS kullanım kılavuzu" to "guide",
        "Hakkımızda" to "about",
        "İletişim ve geri bildirim" to "contact",
        "Sistem durumu" to "about",
        "HayCast • Telefon bağlantısı" to "phone_edit",
        "HayCast • Bağlantı güvenliği" to "phone_edit",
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

    @Test fun settingsAcrossAllTabsRenderAndDispatch() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val prefs = context.getSharedPreferences("settings_ui_audit", Context.MODE_PRIVATE)
        val oldMode = SettingsCenterStore.viewMode(context)
        val descriptions = SettingsPresentationPrefs.showDescriptions(context)
        val actions = mutableListOf<String>()
        val ui = UiCtx(Cfg(prefs), Store(prefs, context), Live(), emptyList(),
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
                    repeat(count) { row ->
                        list.performScrollToIndex(row)
                        val node = screen.onNode(hasTestTag("settings-row-$row") and hasAnyAncestor(hasTestTag("settings-tab-$tab")))
                            .performScrollTo().assertIsDisplayed().assertIsEnabled().assertHasClickAction()
                        val text = node.fetchSemanticsNode().config[SemanticsProperties.Text]
                        assertTrue("Sekme $tab, satır $row", text.first().text.isNotBlank())
                        assertTrue(seen.add(tab to row))
                        val title = text.first().text
                        when {
                            title in routes -> {
                                val before = screen.runOnIdle { actions.size }
                                node.performClick()
                                screen.runOnIdle {
                                    assertEquals("Sekme $tab, satır $row, işlem: $title", before + 1, actions.size)
                                    assertEquals(title, routes.getValue(title), actions.last())
                                }
                            }
                            tab in 19..21 || (tab == 1 && row in listOf(1,2,5,6,7)) ->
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
            assertEquals(655, seen.size)
            screen.runOnIdle { assertEquals(routes.size, actions.size) }
        } finally {
            SettingsCenterStore.setViewMode(context, oldMode)
            SettingsPresentationPrefs.setShowDescriptions(context, descriptions)
        }
    }
}
