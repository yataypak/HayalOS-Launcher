package com.hayalos.launcher

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.platform.testTag
import androidx.compose.runtime.key
import androidx.compose.runtime.SideEffect
import android.os.SystemClock
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import java.util.concurrent.atomic.AtomicReference
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class LauncherGalleryTest {
    @get:Rule val screen = createComposeRule()

    @Test fun captureActualHomeAndSettingsForEveryPalette() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val output = InstrumentationRegistry.getArguments().getString("additionalTestOutputDir")
        val folder = File(output ?: context.cacheDir.absolutePath, "gallery").apply { mkdirs() }
        val prefs = context.getSharedPreferences("gallery_test", 0)
        val ui = UiCtx(Cfg(prefs), Store(prefs, context), Live(), emptyList(), {}, {}, {}, {}, {}, {}, {})
        val mode = mutableIntStateOf(0)
        val automation = InstrumentationRegistry.getInstrumentation().uiAutomation
        val drawn = AtomicReference<Pair<Int, Int>?>(null)
        val captured = mutableSetOf<String>()
        screen.setContent {
            val frame = ui.cfg.theme.intValue to mode.intValue
            val theme = Themes[frame.first]
            SideEffect { ThemeAppearanceScope.activate(theme.id) }
            CompositionLocalProvider(LocalTheme provides theme, LocalHues provides theme.hues) {
                key(theme.id, frame.second) {
                Box(Modifier.fillMaxSize().testTag("gallery-frame-${theme.id}-${frame.second}").drawWithContent {
                    drawContent()
                    drawn.set(frame)
                }) {
                    ThemeBackground(theme, false)
                    when (frame.second) {
                        0 -> ReferenceTvHome(ui, theme)
                        1 -> SettingsPage(ui, emptyList()) {}
                        2 -> HayBookPage {}
                        3 -> HayBookExamPage({}, {})
                        4 -> PhoneEditCenterPage({})
                    }
                }
                }
            }
        }
        fun capture(index: Int, page: Int, name: String) {
            screen.runOnIdle { ui.cfg.theme.intValue = index; mode.intValue = page }
            // Wait for this exact theme and page to draw. Compose captureToImage forces
            // a second redraw that can time out during the library's asynchronous startup.
            screen.waitUntil(timeoutMillis = 10_000) { drawn.get() == (index to page) }
            screen.waitForIdle()
            screen.onNodeWithTag("gallery-frame-${Themes[index].id}-$page", useUnmergedTree = true).assertExists()
            // The Compose draw callback precedes Android SurfaceControl presentation.
            // Wait for the real visible compositor frame rather than labeling the old frame.
            InstrumentationRegistry.getInstrumentation().waitForIdleSync()
            SystemClock.sleep(600)
            val bitmap = checkNotNull(automation.takeScreenshot()) { "Ekran alınamadı • $name" }
            try {
                assertTrue(bitmap.width > bitmap.height)
                val samples = buildSet {
                    for(y in 1..9) for(x in 1..15) add(bitmap.getPixel(bitmap.width*x/16,bitmap.height*y/10))
                }
                assertTrue("Boş/karanlık çekim: $name", samples.size > 8)
                File(folder, "$name.png").outputStream().use {
                    assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
                }
                assertTrue(captured.add(name))
            } finally {
                bitmap.recycle()
            }
        }
        try {
            Themes.forEachIndexed { i, t -> capture(i, 0, t.id) }
            Themes.forEachIndexed { i, t -> capture(i, 1, t.id + "-settings") }
            capture(0, 2, "haybook")
            capture(0, 3, "exam")
            val detailedThemes = listOf("skin-nova-command","skin-mosaic-pro","skin-ivory-lounge",
                "skin-aurora-tv","skin-gold-vista","skin-web-aurora-experience","skin-web-signature-studio")
            detailedThemes.forEach { id ->
                val index=Themes.indexOfFirst { it.id == id }
                assertTrue(index>=0)
                capture(index,2,id+"-haybook")
                capture(index,4,id+"-haycast")
            }
            assertTrue(captured.size == 2 * Themes.size + 2 + detailedThemes.size*2)
        } finally { screen.runOnIdle { ThemeAppearanceScope.activate("midnight") } }
    }
}
