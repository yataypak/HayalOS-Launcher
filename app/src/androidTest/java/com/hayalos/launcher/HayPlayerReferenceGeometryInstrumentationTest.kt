package com.hayalos.launcher

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.SystemClock
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** Actual Player UI, isolated local fixtures (no external streams or production history). */
class HayPlayerReferenceGeometryInstrumentationTest {
    @get:Rule val screen=createComposeRule()

    @Test fun playerReferenceScreensUseDistinctRealPanelBounds() {
        val inst=InstrumentationRegistry.getInstrumentation()
        val ctx=inst.targetContext
        val prefs=ctx.getSharedPreferences("haytv_player",0)
        val initialPrefs=prefs.all
        val theme=Themes.first()
        val styleKey=HayTvApprovedPlayerPolicy.preferenceKey(theme.id)
        val state=mutableStateOf("atlas" to "live")
        val folder=File(InstrumentationRegistry.getArguments().getString("additionalTestOutputDir") ?: ctx.cacheDir.absolutePath,"player-reference").apply { mkdirs() }
        val fixture=File(ctx.cacheDir,"reference-player-fixture.png")
        BitmapFactory.decodeResource(ctx.resources,R.drawable.hayal_ref_aurora).let{ b ->
            fixture.outputStream().use{ b.compress(Bitmap.CompressFormat.PNG,100,it) };b.recycle()
        }
        // A 30 second silent PCM stream for radio layout only, not a real station.
        val audio=File(ctx.cacheDir,"reference-radio-fixture.wav")
        val bytes=16000*2*30
        val hdr=ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN)
        hdr.put("RIFF".toByteArray()).putInt(36+bytes).put("WAVEfmt ".toByteArray()).putInt(16)
            .putShort(1.toShort()).putShort(1.toShort()).putInt(16000).putInt(32000).putShort(2.toShort()).putShort(16.toShort())
            .put("data".toByteArray()).putInt(bytes)
        audio.outputStream().use{it.write(hdr.array());it.write(ByteArray(bytes))}
        val url=Uri.fromFile(fixture).toString()
        val logoServer=object:fi.iki.elonen.NanoHTTPD("127.0.0.1",0){
            override fun serve(session:fi.iki.elonen.NanoHTTPD.IHTTPSession):fi.iki.elonen.NanoHTTPD.Response =
                newFixedLengthResponse(fi.iki.elonen.NanoHTTPD.Response.Status.OK,"image/png",fixture.inputStream(),fixture.length())
        }
        logoServer.start()
        val logoUrl="http://127.0.0.1:${logoServer.listeningPort}/fixture.png"
        val src=IptvSource("reference-geometry-fixture","Yerel test kaynağı","m3u",url)
        val entries= listOf(
            IptvEntry("ref-live-1","Test Kanalı 1",url,"Ulusal",logo=logoUrl,sourceId=src.id,epgId="ref-live-1"),
            IptvEntry("ref-live-2","Test Kanalı 2",url,"Ulusal • Belgesel",logo=logoUrl,sourceId=src.id,epgId="ref-live-2"),
            IptvEntry("ref-film","Test Film",url,"Macera",logo=logoUrl,kind="movie",sourceId=src.id),
            IptvEntry("ref-series","Test Dizi","","Dram",kind="series",seriesId="ref-series",sourceId=src.id),
            IptvEntry("ref-ep-1","Test Dizi S01E01",url,"Sezon 1",kind="episode",seriesId="ref-series",sourceId=src.id,seasonNumber=1,episodeNumber=1),
            IptvEntry("ref-ep-2","Test Dizi S01E02",url,"Sezon 1",kind="episode",seriesId="ref-series",sourceId=src.id,seasonNumber=1,episodeNumber=2),
            IptvEntry("ref-radio","Sessiz test istasyonu",Uri.fromFile(audio).toString(),"Radyo",kind="radio",sourceId=src.id)
        )+(3..12).map{i->IptvEntry("ref-live-$i","Test Kanalı $i",url,listOf("Ulusal","Haber","Belgesel","Spor","Çocuk")[i%5],logo=logoUrl,sourceId=src.id,epgId="ref-live-$i")}
        val now=System.currentTimeMillis()
        val programs=listOf(IptvProgram("ref-live-1","Test programı",now-900000,now+900000,src.id),
            IptvProgram("ref-live-1","Sonraki test programı",now+900000,now+1800000,src.id))+
            (2..5).map{i->IptvProgram("ref-live-1","Test programı ${i+1}",now+i*900000,now+(i+1)*900000,src.id)}
        fun selected(kind:String)=entries.first{it.kind==kind}
        prefs.edit().putString(styleKey,"atlas").putInt("controls_hide_seconds",0).apply()
        try {
            screen.setContent {
                val (style,kind)=state.value
                key(style,kind){
                    CompositionLocalProvider(LocalTheme provides theme,LocalHues provides theme.hues){
                        Box(Modifier.fillMaxSize()){
                            HayTvPlayerPage(onBack={},initialEntry=selected(kind),initialCatalog=entries,initialSources=listOf(src),initialPrograms=programs)
                        }
                    }
                }
            }
            fun await(tag:String){
                screen.waitUntil(timeoutMillis=15000){screen.onAllNodesWithTag(tag,useUnmergedTree=true).fetchSemanticsNodes().isNotEmpty()}
            }
            fun capture(style:String,kind:String,tag:String){
                screen.runOnIdle {prefs.edit().putString(styleKey,style).apply();state.value=style to kind}
                await(tag)
                screen.waitForIdle();inst.waitForIdleSync();SystemClock.sleep(600)
                val bitmap=checkNotNull(inst.uiAutomation.takeScreenshot())
                try{assertTrue(bitmap.width>bitmap.height)
                    File(folder,"fixture-${style}-${kind}.png").outputStream().use{assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG,100,it))}
                }finally{bitmap.recycle()}
            }
            fun assertInlineCatalog(placement:String,railTag:String){
                val rowTag="hayplayer_inline_categories_$placement"
                await(rowTag)
                await("hayplayer_channel_ref-live-1")
                val categories=screen.onNodeWithTag(rowTag,useUnmergedTree=true)
                val categoryBounds=categories.fetchSemanticsNode().boundsInRoot
                val railBounds=screen.onNodeWithTag(railTag,useUnmergedTree=true).fetchSemanticsNode().boundsInRoot
                if(placement=="prism") {
                    assertTrue("Prism categories must be immediately above the horizontal channel strip",categoryBounds.bottom<=railBounds.top+2f)
                    val modes=screen.onNodeWithTag("hayplayer_context_prism_modes",useUnmergedTree=true).fetchSemanticsNode().boundsInRoot
                    assertTrue("Prism mode panel must never cover the enlarged category rail",modes.bottom<=categoryBounds.top+2f)
                }
                else assertTrue("$placement categories belong to the channel panel",categoryBounds.left>=railBounds.left-2f&&categoryBounds.right<=railBounds.right+2f)
                val filter="hayplayer_inline_category_Belgesel"
                categories.performScrollToNode(hasTestTag(filter))
                screen.onNodeWithTag(filter,useUnmergedTree=true).performClick()
                screen.waitUntil(timeoutMillis=10000){
                    screen.onAllNodesWithTag("hayplayer_channel_ref-live-2",useUnmergedTree=true).fetchSemanticsNodes().isNotEmpty() &&
                    screen.onAllNodesWithTag("hayplayer_channel_ref-live-1",useUnmergedTree=true).fetchSemanticsNodes().isEmpty()
                }
                categories.performScrollToNode(hasTestTag("hayplayer_inline_category_Tümü"))
                screen.onNodeWithTag("hayplayer_inline_category_Tümü",useUnmergedTree=true).performClick()
                await("hayplayer_channel_ref-live-1")
            }
            capture("atlas","live","hayplayer_context_atlas_rail")
            assertInlineCatalog("atlas","hayplayer_context_atlas_rail")
            await("hayplayer_atlas_video")
            await("hayplayer_compact_live_guide")
            await("hayplayer_reference_tv_footer")
            capture("prism","live","hayplayer_context_prism_modes")
            await("hayplayer_prism_card")
            await("hayplayer_prism_transport")
            await("hayplayer_compact_live_guide")
            assertInlineCatalog("prism","hayplayer_context_prism_rail")
            capture("signature","live","hayplayer_context_signature_grid")
            await("hayplayer_signature_epg_column")
            assertInlineCatalog("signature","hayplayer_context_signature_rail")
            val grid=screen.onNodeWithTag("hayplayer_context_signature_grid",useUnmergedTree=true).fetchSemanticsNode().boundsInRoot
            val epg=screen.onNodeWithTag("hayplayer_context_tv_info",useUnmergedTree=true).fetchSemanticsNode().boundsInRoot
            assertTrue("Signature EPG must be right of its grid",grid.right<=epg.left+2f)
            capture("content_adaptive","live","hayplayer_content_tv_separate_categories")
            capture("content_adaptive","movie","hayplayer_content_film_categories")
            await("hayplayer_reference_vod_title")
            await("hayplayer_context_film_controls")
            await("hayplayer_reference_vod_timeline")
            await("hayplayer_reference_vod_transport")
            val timeline=screen.onNodeWithTag("hayplayer_reference_vod_timeline",useUnmergedTree=true).fetchSemanticsNode().boundsInRoot
            val transport=screen.onNodeWithTag("hayplayer_reference_vod_transport",useUnmergedTree=true).fetchSemanticsNode().boundsInRoot
            assertTrue("Content VOD timeline must be above the dedicated action strip",timeline.bottom<=transport.top+2f)
            capture("content_adaptive","episode","hayplayer_context_series_seasons")
            await("hayplayer_context_series_controls")
            await("hayplayer_reference_vod_timeline")
            await("hayplayer_reference_vod_transport")
            capture("content_adaptive","radio","hayradio-full-station-stage")
        }finally{
            // Restore only this isolated instrumentation application's Player preferences.
            screen.runOnIdle {
                val e=prefs.edit().clear()
                initialPrefs.forEach{(k,v)->when(v){
                    is String->e.putString(k,v)
                    is Int->e.putInt(k,v)
                    is Long->e.putLong(k,v)
                    is Float->e.putFloat(k,v)
                    is Boolean->e.putBoolean(k,v)
                    is Set<*>->e.putStringSet(k,v.filterIsInstance<String>().toSet())
                }}
                e.apply()
            }
            logoServer.stop();fixture.delete();audio.delete()
        }
    }
}
