package com.hayalos.launcher

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class PremiumHomeDashboardTest {
    @get:Rule val screen = createComposeRule()

    @Test fun tvDashboardsRenderDistinctRealSlotsAndLaunchModuleRoutes() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val ids = listOf("skin-nova-command", "skin-mosaic-pro", "skin-ivory-lounge", "skin-aurora-tv", "skin-gold-vista", "skin-aurora-glass", "skin-obsidian-cinema", "skin-solar-luxe", "skin-web-aurora-experience", "skin-web-signature-studio")
        // A standalone feature branch can test topology before the palette registry lands.
        val themes = ids.map { id -> Themes.firstOrNull { it.id == id } ?: Themes.first().copy(id = id) }
        val sectionKeys = listOf("top", "poster", "continue", "dock", "channels")
        val sections = themes.map { UnifiedHomeSections(context, it.id) }
        val originals = sections.map { value -> sectionKeys.associateWith { value.visible(it) } }
        val originalPlayer = HayalSections.enabled(context, "player")
        val originalBook = HayalSections.enabled(context, "book")
        val originalTv = TopNavButtonPrefs.visible(context, "tv")
        val originalBookNav = TopNavButtonPrefs.visible(context, "haybook")
        val mode = mutableStateOf(themes.first())
        val prefs = context.getSharedPreferences("premium_home_dashboard_test", 0)
        val routes = mutableListOf<String>()
        val live = Live().apply { dockOrientation = DockOrientation.VERTICAL }
        val cfg = Cfg(prefs).apply { wDock.value = true; wContinue.value = true }
        val ui = UiCtx(cfg, Store(prefs, context, db = null, migrateLegacy = false), live, emptyList(), {}, {}, { routes.add(it) }, {}, {}, {}, {})
        fun assertReferenceOrder(first:String,second:String,horizontal:Boolean){
            val a=screen.onNodeWithTag(first,useUnmergedTree=true).fetchSemanticsNode().boundsInRoot
            val b=screen.onNodeWithTag(second,useUnmergedTree=true).fetchSemanticsNode().boundsInRoot
            assertTrue("$first must be before $second", if(horizontal)a.right<=b.left+2f else a.bottom<=b.top+2f)
        }
        try {
            sections.forEach { s -> sectionKeys.forEach { s.set(it, true) } }
            HayalSections.set(context, "player", true)
            HayalSections.set(context, "book", true)
            TopNavButtonPrefs.setVisible(context, "tv", true)
            TopNavButtonPrefs.setVisible(context, "haybook", true)
            screen.setContent {
                val theme = mode.value
                CompositionLocalProvider(LocalTheme provides theme, LocalHues provides theme.hues) {
                    Box(Modifier.requiredSize(960.dp, 540.dp)) { ReferenceTvHome(ui, theme) }
                }
            }
            screen.onNodeWithTag("premium-home-nova-nav", useUnmergedTree = true).assertExists()
            screen.onNodeWithTag("premium-home-nova-hero", useUnmergedTree = true).assertExists()
            screen.onNodeWithTag("premium-home-nova-apps", useUnmergedTree = true).assertExists()
            assertReferenceOrder("premium-home-nova-nav","premium-home-nova-hero",true)
            assertReferenceOrder("premium-home-nova-hero","premium-home-nova-apps",true)

            screen.runOnIdle { mode.value = themes[1]; live.dockOrientation = DockOrientation.HORIZONTAL }
            screen.onNodeWithTag("premium-home-mosaic-bento", useUnmergedTree = true).assertExists()
            screen.onNodeWithTag("premium-home-mosaic-apps", useUnmergedTree = true).assertExists()
            assertReferenceOrder("premium-home-mosaic-bento","premium-home-mosaic-apps",false)
            screen.onNodeWithTag("premium-home-nova-nav",useUnmergedTree=true).assertDoesNotExist()
            screen.onNodeWithTag("premium-shortcut-tv").performClick()
            screen.runOnIdle { assertEquals("haytv", routes.last()) }

            screen.runOnIdle { mode.value = themes[2] }
            screen.onNodeWithTag("premium-home-ivory-left", useUnmergedTree = true).assertExists()
            screen.onNodeWithTag("premium-home-ivory-right", useUnmergedTree = true).assertExists()
            screen.onNodeWithTag("premium-home-ivory-apps", useUnmergedTree = true).assertExists()
            assertReferenceOrder("premium-home-ivory-left","premium-home-ivory-right",true)
            screen.onNodeWithTag("premium-home-mosaic-bento",useUnmergedTree=true).assertDoesNotExist()
            screen.onNodeWithTag("premium-shortcut-book").performClick()
            screen.runOnIdle { assertEquals("haybook", routes.last()) }

            screen.runOnIdle { mode.value = themes[3] }
            screen.onNodeWithTag("premium-home-aurora-tv", useUnmergedTree = true).assertExists()
            screen.onNodeWithTag("premium-home-aurora-stage", useUnmergedTree = true).assertExists()
            screen.onNodeWithTag("premium-home-scenic-navigation", useUnmergedTree = true).assertExists()
            screen.onNodeWithTag("premium-home-scenic-status", useUnmergedTree = true).assertExists()

            screen.runOnIdle { mode.value = themes[4] }
            screen.onNodeWithTag("premium-home-gold-vista", useUnmergedTree = true).assertExists()
            screen.onNodeWithTag("premium-home-gold-shelves", useUnmergedTree = true).assertExists()
            screen.onNodeWithTag("premium-home-scenic-apps", useUnmergedTree = true).assertExists()
            for (index in 5..7) {
                screen.runOnIdle { mode.value = themes[index] }
                screen.onNodeWithTag("premium-home-showcase-stage", useUnmergedTree = true).assertExists()
                screen.onNodeWithTag("premium-home-showcase-shortcuts", useUnmergedTree = true).assertExists()
                assertReferenceOrder("premium-home-showcase-stage","premium-home-showcase-footer",false)
            }
            screen.runOnIdle { mode.value = themes[8] }
            screen.onNodeWithTag("premium-home-web-aurora-module-dock", useUnmergedTree = true).assertExists()
            screen.runOnIdle { mode.value = themes[9] }
            screen.onNodeWithTag("premium-home-web-signature-stage", useUnmergedTree = true).assertExists()
            screen.onNodeWithTag("premium-home-nova-nav", useUnmergedTree = true).assertExists()
        } finally {
            sections.zip(originals).forEach { (s, values) -> values.forEach { (name, enabled) -> s.set(name, enabled) } }
            HayalSections.set(context, "player", originalPlayer)
            HayalSections.set(context, "book", originalBook)
            TopNavButtonPrefs.setVisible(context, "tv", originalTv)
            TopNavButtonPrefs.setVisible(context, "haybook", originalBookNav)
        }
    }
}
