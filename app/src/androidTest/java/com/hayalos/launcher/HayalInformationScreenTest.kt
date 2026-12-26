package com.hayalos.launcher

import android.content.Context
import android.content.Intent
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
        val ui = UiCtx(Cfg(prefs), Store(prefs, context, db = null, migrateLegacy = false), Live(), emptyList(),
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

    @Test fun diagnosticChooserRequiresConsentAndContainsOnlyMaskedDraft() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val oldConsent = HayalDiagnostics.shareConsent(context)
        val raw = "Sürüm: 4.4.0-ci.101\nhttps://example.invalid/private?token=marker\npassword=private-marker"
        try {
            HayalDiagnostics.setShareConsent(context, false)
            assertTrue(runCatching { HayalDiagnostics.createShareIntent(context, raw) }.isFailure)
            HayalDiagnostics.setShareConsent(context, true)
            val chooser = HayalDiagnostics.createShareIntent(context, raw)
            @Suppress("DEPRECATION")
            val send = chooser.getParcelableExtra<Intent>(Intent.EXTRA_INTENT)
            assertEquals(Intent.ACTION_SEND, send?.action)
            val text = send?.getStringExtra(Intent.EXTRA_TEXT).orEmpty()
            assertTrue(text.contains("4.4.0-ci.101"))
            assertTrue(!text.contains("private-marker") && !text.contains("example.invalid"))
        } finally { HayalDiagnostics.setShareConsent(context, oldConsent) }
    }

    @Test fun contactShowsOfficialAddressesWithoutCallingNetwork() {
        screen.setContent { HayalContactPage {} }
        screen.onNodeWithText("İLETİŞİM VE DESTEK").assertIsDisplayed()
        screen.onNodeWithText(HayalInformationContent.EMAIL, substring = false).assertExists()
        screen.onNodeWithText("GitHub").assertExists()
        assertTrue(HayalInformationContent.WEBSITE.startsWith("https://"))
    }
}
