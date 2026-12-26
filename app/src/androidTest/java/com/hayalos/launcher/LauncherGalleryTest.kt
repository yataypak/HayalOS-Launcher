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
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.printToLog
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
        val playerPrefs=context.getSharedPreferences("haytv_player",0)
        val playerPrefKeys=Themes.map{HayTvApprovedPlayerPolicy.preferenceKey(it.id)}.toSet()+"controls_hide_seconds"
        val savedPlayerPrefs=playerPrefs.all.filterKeys{it in playerPrefKeys}
        playerPrefs.edit().apply{
            putInt("controls_hide_seconds",0)
            Themes.forEach{putString(HayTvApprovedPlayerPolicy.preferenceKey(it.id),HayTvApprovedPlayerPolicy.defaultStyle(it.id))}
        }.apply()
        val fixtureUrl=Uri.fromFile(originalArtwork.first()).toString()
        val fixtureSource=IptvSource("gallery-player-fixture","Yerel görsel test","m3u",fixtureUrl)
        val fixtureChannels=(1..10).map{i->IptvEntry("gallery-channel-$i","Örnek Kanal $i",fixtureUrl,group=listOf("Ulusal","Haber","Belgesel","Spor")[i%4],logo=fixtureUrl,sourceId=fixtureSource.id,epgId="gallery-channel-$i")}
        val fixtureNow=System.currentTimeMillis()
        val fixturePrograms=listOf(IptvProgram("gallery-channel-1","Örnek yayın",fixtureNow-600000,fixtureNow+600000,fixtureSource.id),
            IptvProgram("gallery-channel-1","Sonraki örnek yayın",fixtureNow+600000,fixtureNow+1200000,fixtureSource.id))
        val live=Live()
        val dockRepository=HayalSettingsRepository(context)
        val ui = UiCtx(Cfg(prefs), Store(prefs, context, db = null, migrateLegacy = false), live, loadApps(context), {}, {}, {}, {}, {}, {}, {})
        val mode = mutableIntStateOf(0)
        val savedSources=IptvVault.load(context)
        val radioPrefs=context.getSharedPreferences("haytv_radio_mini",0)
        val savedRadioPrefs=radioPrefs.all
        val radioFixture=File(context.cacheDir,"gallery-radio-silent.wav")
        val byteCount=16000*2*60
        val waveHeader=java.nio.ByteBuffer.allocate(44).order(java.nio.ByteOrder.LITTLE_ENDIAN)
        waveHeader.put("RIFF".toByteArray()).putInt(36+byteCount).put("WAVEfmt ".toByteArray()).putInt(16)
            .putShort(1.toShort()).putShort(1.toShort()).putInt(16000).putInt(32000).putShort(2.toShort()).putShort(16.toShort())
            .put("data".toByteArray()).putInt(byteCount)
        radioFixture.outputStream().use{it.write(waveHeader.array());it.write(ByteArray(byteCount))}
        val radioHttp=object:fi.iki.elonen.NanoHTTPD("127.0.0.1",0){
            override fun serve(session:fi.iki.elonen.NanoHTTPD.IHTTPSession):fi.iki.elonen.NanoHTTPD.Response {
                if(session.uri.startsWith("/art/")){
                    val n=session.uri.substringAfterLast('/').substringBefore('.').toIntOrNull()?:0
                    val artwork=originalArtwork[n.mod(originalArtwork.size)]
                    return newFixedLengthResponse(fi.iki.elonen.NanoHTTPD.Response.Status.OK,"image/png",artwork.inputStream(),artwork.length())
                }
                return newFixedLengthResponse(fi.iki.elonen.NanoHTTPD.Response.Status.OK,"audio/wav",radioFixture.inputStream(),radioFixture.length())
            }
        }
        radioHttp.start()
        val radioUrl="http://127.0.0.1:${radioHttp.listeningPort}/silent.wav"
        val radioSource=IptvSource("gallery-radio-fixture","Yerel sessiz radyo testi","m3u",radioUrl)
        val radioEntry=IptvEntry("gallery-radio-test","Örnek Radyo (sessiz test)",radioUrl,"Radyo",kind="radio",sourceId=radioSource.id)
        val baseUrl="http://127.0.0.1:${radioHttp.listeningPort}"
        val homeFixtureSource=IptvSource("gallery-home-fixture","Yerel katalog görsel testi","m3u",baseUrl+"/test.m3u")
        val homeFixtureItems=(1..7).map{i->IptvEntry("gallery-home-live-$i","Örnek TV $i","$baseUrl/art/$i.png",
            group=listOf("Ulusal","Haber","Belgesel","Spor","Çocuk")[i%5],logo="$baseUrl/art/$i.png",sourceId=homeFixtureSource.id)}+
            (1..8).map{i->IptvEntry("gallery-home-film-$i","Örnek Film $i","$baseUrl/art/$i.png",group="Macera",logo="$baseUrl/art/$i.png",kind="movie",sourceId=homeFixtureSource.id)}
        val savedWatchHistory=playerPrefs.getString("home_watch_history_v1",null)
        // Exercise the production catalogue index and watch-history APIs rather than drawing a mock UI.
        IptvVault.save(context,savedSources.filterNot{it.id==homeFixtureSource.id}+homeFixtureSource)
        IptvHomeContentRepository.save(context,homeFixtureSource,homeFixtureItems)
        val homeCachePrefs=context.getSharedPreferences("hayalos_iptv_home_cache",0)
        homeCachePrefs.edit().putLong("catalog_refreshed_at_v2_"+homeFixtureSource.id.hashCode(),System.currentTimeMillis())
            .putBoolean("catalog_refresh_success_v2_"+homeFixtureSource.id.hashCode(),true).apply()
        homeFixtureItems.filter{it.kind=="movie"}.take(4).forEachIndexed{i,item->HayTvWatchHistory.record(context,item,null,(i+1)*600000L,3600000L)}

        val automation = InstrumentationRegistry.getInstrumentation().uiAutomation
        val drawn = AtomicReference<Pair<Int, Int>?>(null)
        val captured = mutableSetOf<String>()
        val nativeGeometry=org.json.JSONObject()
        screen.setContent {
            val frame = ui.cfg.theme.intValue to mode.intValue
            val theme = Themes[frame.first]
            SideEffect { ThemeAppearanceScope.activate(theme.id) }
            CompositionLocalProvider(LocalTheme provides theme, LocalHues provides theme.hues, LocalUiCtx provides ui) {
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
                        5 -> HayTvPlayerPage(onBack={},initialEntry=fixtureChannels.first(),initialCatalog=fixtureChannels,
                            initialSources=listOf(fixtureSource),initialPrograms=fixturePrograms)
                        6 -> AppsPage(ui,ui.apps,"Tümü") {}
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
                if(Themes[index].id in setOf("midnight","skin-nature","skin-islamic","skin-space")){
                    // The approved classic references have three complete shelves above the dock.
                    screen.waitUntil(timeoutMillis=15000){screen.onAllNodesWithTag("home_shelf_catalog_live",useUnmergedTree=true).fetchSemanticsNodes().isNotEmpty()}
                    val categoryBounds=screen.onNodeWithTag("home_shelf_categories_live",useUnmergedTree=true).fetchSemanticsNode().boundsInRoot
                    val channelBounds=screen.onNodeWithTag("home_shelf_catalog_live",useUnmergedTree=true).fetchSemanticsNode().boundsInRoot
                    assertTrue("${Themes[index].id}: the live rail must have a usable visible card height",categoryBounds.height>0f && channelBounds.height>=categoryBounds.height*1.5f)
                }
            }
            if(page==5){
                val frameNode=screen.onNodeWithTag("gallery-frame-${Themes[index].id}-$page",useUnmergedTree=true)
                SystemClock.sleep(850);screen.waitForIdle()
                if(screen.onAllNodesWithText("Örnek Kanal",substring=true,useUnmergedTree=true).fetchSemanticsNodes().isEmpty()){
                    // Classic intentionally opens in full-screen playback; activate the real control overlay.
                    frameNode.performTouchInput{click(center)}
                }
                try{
                    screen.waitUntil(timeoutMillis=15_000){screen.onAllNodesWithText("Örnek Kanal",substring=true,useUnmergedTree=true).fetchSemanticsNodes().isNotEmpty()}
                }catch(e:Exception){
                    screen.onRoot(useUnmergedTree=true).printToLog("GalleryPlayerLayout")
                    automation.takeScreenshot()?.let{b->File(folder,"FAILED-$name.png").outputStream().use{b.compress(Bitmap.CompressFormat.PNG,100,it)};b.recycle()}
                    throw e
                }
                SystemClock.sleep(900);screen.waitForIdle()
            }
            val html=PremiumHomeLayout.forWindow(Themes[index].id,960f,540f)
            if(page==0&&html.htmlReference){
                screen.onNodeWithTag("html-native-"+Themes[index].id,useUnmergedTree=true).assertExists()
                val expected=when(html){PremiumHomeLayout.ECLIPSE->"stage";PremiumHomeLayout.TERRA->"atelier";PremiumHomeLayout.GOLD_AURORA->"stage";else->"hero"}
                screen.onNodeWithTag("html-home-"+expected,useUnmergedTree=true).assertExists()
                val ordered=when(html){
                    PremiumHomeLayout.ECLIPSE->listOf("stage","catalog","apps")
                    PremiumHomeLayout.TERRA->listOf("atelier","apps")
                    PremiumHomeLayout.GOLD_AURORA->listOf("stage","history","apps")
                    PremiumHomeLayout.SKY->listOf("hero","apps","history","catalog","radio")
                    PremiumHomeLayout.NEON->listOf("apps","hero","catalog","history","radio")
                    PremiumHomeLayout.THEATER->listOf("hero","catalog","apps","radio")
                    else->emptyList()
                }
                val rectangles=ordered.mapNotNull{tag->screen.onAllNodesWithTag("html-home-"+tag,useUnmergedTree=true).fetchSemanticsNodes().firstOrNull()?.boundsInRoot}
                assertTrue(rectangles.size>=2)
                rectangles.zipWithNext().forEach{(before,after)->
                    assertTrue("HTML reference regions are not allowed to overlap: ${Themes[index].id}",before.bottom<=after.top+1f)
                }
            }
            if(page==0&&html.htmlReference&&html !in setOf(PremiumHomeLayout.GOLD_AURORA,PremiumHomeLayout.TERRA)){
                val nav=screen.onNodeWithTag("html-home-header",useUnmergedTree=true).fetchSemanticsNode().boundsInRoot
                listOf("Ana Sayfa","HayPlayer","HayBook","HayCast","Uygulamalar","Ayarlar").forEach{label->
                    val key=screen.onNodeWithTag("html-nav-"+label,useUnmergedTree=true).fetchSemanticsNode().boundsInRoot
                    assertTrue("Visible nav button $label: $key",key.width>0f&&key.left>=nav.left-1f&&key.right<=nav.right+1f)
                }
            }
            if(page==5&&html==PremiumHomeLayout.THEATER){
                val cat=screen.onNodeWithTag("hayplayer_html_theater_categories",useUnmergedTree=true).fetchSemanticsNode().boundsInRoot
                val title=screen.onNodeWithTag("hayplayer_reference_video_title",useUnmergedTree=true).fetchSemanticsNode().boundsInRoot
                val rail=screen.onNodeWithTag("hayplayer_context_html_theater_rail",useUnmergedTree=true).fetchSemanticsNode().boundsInRoot
                assertTrue("Theater title must stay inside video column",title.left>=cat.right-1f&&title.right<=rail.left+1f)
            }
            if(page==1&&html.htmlReference)screen.onNodeWithTag("settings-reference-"+ReferenceSettingsLayout.forTheme(Themes[index].id,true).name.lowercase()).assertExists()
            if(page==1&&Themes[index].id=="skin-nova-command")screen.onNodeWithTag("settings-reference-nova").assertExists()
            if(page==1&&Themes[index].id=="skin-mosaic-pro")screen.onNodeWithTag("settings-reference-mosaic").assertExists()
            if(page==1&&Themes[index].id=="skin-ivory-lounge")screen.onNodeWithTag("settings-reference-ivory").assertExists()
            if(page==2&&Themes[index].id=="skin-mosaic-pro")screen.onNodeWithTag("haybook-mosaic-cover-grid").assertExists()
            val node=screen.onNodeWithTag("gallery-frame-${Themes[index].id}-$page",useUnmergedTree=true)
            node.assertExists().assertIsDisplayed()
            if(html.htmlReference){
                val root=node.fetchSemanticsNode().boundsInRoot
                val boxes=org.json.JSONArray()
                screen.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.TestTag),useUnmergedTree=true)
                    .fetchSemanticsNodes().forEach{item->
                        val tag=item.config[SemanticsProperties.TestTag]
                        val r=item.boundsInRoot
                        if(r.width>0&&r.height>0)boxes.put(org.json.JSONObject()
                            .put("tag",tag).put("x",(r.left-root.left)*1280/root.width)
                            .put("y",(r.top-root.top)*720/root.height)
                            .put("w",r.width*1280/root.width).put("h",r.height*720/root.height))
                    }
                nativeGeometry.put(name,boxes)
            }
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
            Themes.forEachIndexed { index,t ->
                capture(index,2,t.id+"-haybook")
                capture(index,4,t.id+"-haycast")
                capture(index,5,t.id+"-hayplayer")
                if(PremiumHomeLayout.forWindow(t.id,960f,540f).htmlReference)capture(index,6,t.id+"-apps")
            }
            // Use the real mini-radio engine and isolated localhost audio fixture.
            IptvVault.save(context,savedSources.filterNot{it.id in setOf(radioSource.id,homeFixtureSource.id)}+homeFixtureSource+radioSource)
            val aurora=Themes.indexOfFirst{it.id=="skin-aurora-tv"}
            val gold=Themes.indexOfFirst{it.id=="skin-gold-vista"}
            screen.runOnIdle {mode.intValue=0;ui.cfg.theme.intValue=aurora}
            screen.waitForIdle()
            screen.runOnIdle {
                assertTrue(HayRadioMini.open(context,radioEntry,listOf(radioEntry),listOf(radioSource),.5f,true))
                HayRadioMini.changeAutoCollapse(false);HayRadioMini.changeCollapsed(false)
                HayRadioMini.applyThemePlacement("skin-aurora-tv");HayRadioMini.move("top")
            }
            capture(aurora,0,"skin-aurora-tv-radio-active")
            screen.onNodeWithTag("home-radio-top").assertExists()
            screen.runOnIdle{HayRadioMini.applyThemePlacement("skin-gold-vista");HayRadioMini.move("right")}
            capture(gold,0,"skin-gold-vista-radio-active")
            screen.onNodeWithTag("home-radio-side").assertExists()
            // The six actual HTML designs contain different radio bar positions.
            // Check live (local silent WAV) controls and station title, not only their idle state.
            Themes.forEachIndexed{index,t->
                if(PremiumHomeLayout.forWindow(t.id,960f,540f).htmlReference){
                    screen.runOnIdle{HayRadioMini.applyThemePlacement(t.id);if(t.id=="skin-gold-aurora")HayRadioMini.move("top")}
                    capture(index,0,t.id+"-radio-active")
                    assertTrue(screen.onAllNodesWithText("Örnek Radyo (sessiz test)",useUnmergedTree=true).fetchSemanticsNodes().any{it.boundsInRoot.width>0})
                }
            }
            File(folder,"approved-native-geometry.json").writeText(nativeGeometry.toString(2)+"\n")
            assertTrue(captured.size == 5 * Themes.size + 4 + 12)
        } finally {
            screen.runOnIdle { HayRadioMini.close();ThemeAppearanceScope.activate("midnight") }
            IptvHomeContentRepository.removeSource(context,homeFixtureSource.id)
            IptvVault.save(context,savedSources)
            playerPrefs.edit().apply{if(savedWatchHistory==null)remove("home_watch_history_v1")else putString("home_watch_history_v1",savedWatchHistory)}.apply()
            radioPrefs.edit().clear().apply{savedRadioPrefs.forEach{(k,v)->when(v){is String->putString(k,v);is Boolean->putBoolean(k,v);is Int->putInt(k,v);is Long->putLong(k,v);is Float->putFloat(k,v);is Set<*>->putStringSet(k,v.filterIsInstance<String>().toSet())}}}.apply()
            radioHttp.stop();radioFixture.delete()
            playerPrefs.edit().apply{
                playerPrefKeys.forEach{remove(it)}
                savedPlayerPrefs.forEach{(k,v)->when(v){is String->putString(k,v);is Int->putInt(k,v);is Boolean->putBoolean(k,v)}}
            }.apply()
            CustomHomeShelfPreferences.save(context,originalCards)
            originalArtwork.forEach { it.delete() }
        }
    }
}
