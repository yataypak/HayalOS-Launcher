package com.hayalos.launcher

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.graphics.asAndroidBitmap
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
        // Populate the real user-card workflow only in the isolated instrumentation process.
        // Every title is visibly identified as a gallery fixture; production data is not seeded.
        val originalCards = CustomHomeShelfPreferences.load(context)
        val originalArtwork = listOf(R.drawable.hayal_ref_aurora,R.drawable.hayal_ref_gold).mapIndexed { i,res ->
            File(context.cacheDir,"gallery-fixture-art-$i.png").also { f ->
                BitmapFactory.decodeResource(context.resources,res).let { bitmap ->
                    try { f.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG,100,it) } }
                    finally { bitmap.recycle() }
                }
            }
        }
        val galleryCards = (0..9).map { i ->
            val uri = Uri.fromFile(originalArtwork[i%originalArtwork.size]).toString()
            CustomHomeShelfCard("gallery-fixture-$i", "Örnek " + (if(i%2==0)"Film " else "Dizi ") + (i+1),
                if(i%2==0)"movie" else "series",uri,uri,"Yalnızca görsel test")
        }
        CustomHomeShelfPreferences.save(context,galleryCards)
        val live=Live()
        val dockRepository=HayalSettingsRepository(context)
        val ui = UiCtx(Cfg(prefs), Store(prefs, context), live, loadApps(context), {}, {}, {}, {}, {}, {}, {})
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
                        0 -> ReferenceTvHome(ui, theme, showRadio = true)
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
            val dock = runBlocking { dockRepository.dockOrientation(Themes[index].id).first() }
            screen.runOnIdle { live.dockOrientation=dock;ui.cfg.theme.intValue = index; mode.intValue = page }
            screen.waitUntil(timeoutMillis = 10_000) { drawn.get() == (index to page) }
            screen.waitForIdle()
            // A load-complete frame, not the immediate empty first composition.
            if (page==0) {
                screen.waitUntil(timeoutMillis=15_000) {
                    screen.onAllNodesWithText("Örnek ",substring=true,useUnmergedTree=true).fetchSemanticsNodes().isNotEmpty()
                }
                // Image loading is asynchronous even after a real catalogue row has appeared.
                SystemClock.sleep(850)
                screen.waitForIdle()
            }
            val node=screen.onNodeWithTag("gallery-frame-${Themes[index].id}-$page",useUnmergedTree=true)
            node.assertExists().assertIsDisplayed()
            // The draw callback alone cannot guarantee that SurfaceControl presented the frame.
            // Capture the Compose window itself for Home/Settings, rather than the potentially
            // stale device compositor used by the earlier gallery.
            fun varied(bitmap:Bitmap):Boolean {
                if(bitmap.width<=bitmap.height)return false
                // Small text/icons can lie between sparse sample points; use a dense
                // contrast map plus quantized colors. A blank/flat or smooth gradient
                // fails even if a clock or one corner changes.
                val w=160
                val h=90
                val scaled=Bitmap.createScaledBitmap(bitmap,w,h,true)
                val pixels=IntArray(w*h)
                try { scaled.getPixels(pixels,0,w,0,0,w,h) }
                finally { if(scaled!==bitmap)scaled.recycle() }
                val palette=HashSet<Int>()
                val regions=HashSet<Int>()
                var edges=0
                fun contrast(a:Int,b:Int):Int =
                    kotlin.math.abs((a shr 16 and 255)-(b shr 16 and 255))+
                    kotlin.math.abs((a shr 8 and 255)-(b shr 8 and 255))+
                    kotlin.math.abs((a and 255)-(b and 255))
                for(y in 1 until h)for(x in 1 until w){
                    val i=y*w+x
                    val p=pixels[i]
                    palette.add((p shr 20 and 15)*256+(p shr 12 and 15)*16+(p shr 4 and 15))
                    if(contrast(p,pixels[i-1])>54 || contrast(p,pixels[i-w])>54){
                        edges++;regions.add((y/15)*10+x/16)
                    }
                }
                return palette.size>=8 && edges>=65 && regions.size>=8
            }
            val diagnostics=File(folder,"failed").apply{mkdirs()}
            var result:Bitmap?=null
            for(attempt in 0..4){
                InstrumentationRegistry.getInstrumentation().waitForIdleSync()
                SystemClock.sleep(350L+attempt*250L)
                val bitmap=runCatching{node.captureToImage().asAndroidBitmap()}.getOrNull() ?: automation.takeScreenshot()
                if(bitmap!=null){
                    if(varied(bitmap)){result=bitmap;break}
                    File(diagnostics,"$name-$attempt.png").outputStream().use{bitmap.compress(Bitmap.CompressFormat.PNG,100,it)}
                    bitmap.recycle()
                }
            }
            // If the node path is unavailable, the real full-window capture is another valid
            // observation. It must still pass the same blank-frame criteria.
            if(result==null){
                val fallback=automation.takeScreenshot()
                if(fallback!=null && varied(fallback))result=fallback
                else fallback?.let{ b -> File(diagnostics,"$name-full.png").outputStream().use{b.compress(Bitmap.CompressFormat.PNG,100,it)};b.recycle() }
            }
            val bitmap=checkNotNull(result){"Boş/karanlık çekim: $name (tanılama kareleri saklandı)"}
            try {
                File(folder,"$name.png").outputStream().use{assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG,100,it))}
                assertTrue(captured.add(name))
            }finally{bitmap.recycle()}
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
        } finally {
            screen.runOnIdle { ThemeAppearanceScope.activate("midnight") }
            CustomHomeShelfPreferences.save(context,originalCards)
            originalArtwork.forEach { it.delete() }
        }
    }
}
