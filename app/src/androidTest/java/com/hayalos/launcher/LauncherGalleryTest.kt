package com.hayalos.launcher

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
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
        screen.setContent {
            val theme = Themes[ui.cfg.theme.intValue]
            CompositionLocalProvider(LocalTheme provides theme, LocalHues provides theme.hues) {
                Box(Modifier.fillMaxSize()) {
                    ThemeBackground(theme, false)
                    when (mode.intValue) {
                        0 -> ReferenceTvHome(ui, theme)
                        1 -> SettingsPage(ui, emptyList()) {}
                        2 -> HayBookPage {}
                        3 -> HayBookExamPage({}, {})
                    }
                }
            }
        }
        fun capture(index: Int, page: Int, name: String) {
            screen.runOnIdle { ui.cfg.theme.intValue = index; mode.intValue = page }
            screen.waitForIdle()
            val bitmap = screen.onRoot().captureToImage().asAndroidBitmap()
            assertTrue(bitmap.width > bitmap.height)
            File(folder, "$name.png").outputStream().use {
                assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
            }
        }
        Themes.forEachIndexed { i, t -> capture(i, 0, t.id) }
        Themes.forEachIndexed { i, t -> capture(i, 1, t.id + "-settings") }
        capture(0, 2, "haybook")
        capture(0, 3, "exam")
    }
}
