package com.hayalos.launcher

import android.content.Context
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class HayalInformationScreenTest {
    @get:Rule val screen = createComposeRule()

    @Test fun guideQuickLinksNavigateThroughActualEntryPointWithoutOpeningExternalSite() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val prefs = context.getSharedPreferences("guide_navigation_test", Context.MODE_PRIVATE)
        val actions = mutableListOf<String>()
        val ui = UiCtx(Cfg(prefs), Store(prefs, context), Live(), emptyList(),
            {}, {}, { actions.add(it) }, { actions.add("apps/$it") }, { actions.add(it) }, {}, {})
        screen.setContent { HayalGuidePage(ui) {} }
        screen.onNodeWithText("HAYALOS • KULLANIM KILAVUZU").assertIsDisplayed()
        screen.onNodeWithTag("hayal-guide-quick-links").performScrollTo()
        screen.onNodeWithTag("hayal-guide-quick-links").performScrollToIndex(11)
        screen.onNodeWithText("İletişim", substring = false).performClick()
        screen.runOnIdle { assertEquals(listOf("contact"), actions) }
    }

    @Test fun aboutDisplaysInstalledVersionAndActualThemeCount() {
        screen.setContent { HayalAboutPage {} }
        screen.onNodeWithText("HAKKIMIZDA").assertIsDisplayed()
        screen.onNodeWithText(BuildConfig.VERSION_NAME, substring = true).assertExists()
        screen.onNodeWithText("Yüklü tema seçenekleri").assertExists()
        screen.onNodeWithText(Themes.size.toString(), substring = false).assertExists()
    }

    @Test fun contactShowsOfficialAddressesWithoutCallingNetwork() {
        screen.setContent { HayalContactPage {} }
        screen.onNodeWithText("İLETİŞİM VE DESTEK").assertIsDisplayed()
        screen.onNodeWithText(HayalInformationContent.EMAIL, substring = false).assertExists()
        screen.onNodeWithText("GitHub").assertExists()
        assertTrue(HayalInformationContent.WEBSITE.startsWith("https://"))
    }
}
