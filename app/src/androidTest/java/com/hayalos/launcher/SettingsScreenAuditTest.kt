package com.hayalos.launcher

import android.content.Context
import android.provider.Settings
import androidx.compose.ui.semantics.SemanticsProperties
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

    @Test fun settingsAcrossAllTabsRenderAndDispatch() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val prefs = context.getSharedPreferences("settings_ui_audit", Context.MODE_PRIVATE)
        val oldMode = SettingsCenterStore.viewMode(context)
        val descriptions = SettingsPresentationPrefs.showDescriptions(context)
        val actions = mutableListOf<String>()
        val ui = UiCtx(Cfg(prefs), Store(prefs, context), Live(), emptyList(),
            {}, {}, { actions.add(it) }, {}, { actions.add(it) }, {}, {})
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
                        val node = screen.onNodeWithTag("settings-row-$row")
                            .assertIsDisplayed().assertIsEnabled().assertHasClickAction()
                        val text = node.fetchSemanticsNode().config[SemanticsProperties.Text]
                        assertTrue("Sekme $tab, satır $row", text.first().text.isNotBlank())
                        assertTrue(seen.add(tab to row))
                        when (tab) {
                            1 -> when (row) {
                                0 -> { node.performClick(); assertEquals("theme_install", actions.last()) }
                                4 -> {
                                    val label = "Ayar satırlarının altındaki açıklamaları gösterir veya gizler"
                                    node.assert(hasText(label)).performClick()
                                    node.assert(!hasText(label)).performClick()
                                    node.assert(hasText(label))
                                }
                            }
                            16 -> {
                                node.performClick()
                                assertEquals(listOf(Settings.ACTION_BLUETOOTH_SETTINGS,
                                    Settings.ACTION_HARD_KEYBOARD_SETTINGS, Settings.ACTION_MEMORY_CARD_SETTINGS,
                                    "advanced_security", Settings.ACTION_CAPTIONING_SETTINGS)[row], actions.last())
                            }
                            18 -> { node.performClick(); assertEquals("phone_edit", actions.last()) }
                        }
                    }
                    screen.onNodeWithTag("settings-row-$count").assertDoesNotExist()
                }
            }
            assertEquals(655, seen.size)
            assertEquals(8, actions.size)
        } finally {
            SettingsCenterStore.setViewMode(context, oldMode)
            SettingsPresentationPrefs.setShowDescriptions(context, descriptions)
        }
    }
}
