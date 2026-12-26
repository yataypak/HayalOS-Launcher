package com.hayalos.launcher

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.SystemClock
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** Real PlayerView + Compose touch layer: no remote network media and no production account. */
class HayPlayerVodControlsInstrumentationTest{
    @get:Rule val screen=createComposeRule()
    @Test fun filmAndSeriesMenusReopenAfterTouchAndSettingsRemainReachable(){
        val ctx=InstrumentationRegistry.getInstrumentation().targetContext
        val prefs=ctx.getSharedPreferences("haytv_player",0)
        val before=prefs.all
        val theme=Themes.first{it.id=="skin-terra-atelier"}
        val image=File(ctx.cacheDir,"vod-control-fixture.png")
        BitmapFactory.decodeResource(ctx.resources,R.drawable.hayal_ref_aurora).let{b->image.outputStream().use{b.compress(Bitmap.CompressFormat.PNG,100,it)};b.recycle()}
        val video=File(ctx.cacheDir,"vod-controls-test-pattern.mp4")
        InstrumentationRegistry.getInstrumentation().context.assets.open("vod-controls-fixture.mp4").use{input->video.outputStream().use{input.copyTo(it)}}
        val url=Uri.fromFile(image).toString()
        val movieUrl=Uri.fromFile(video).toString()
        val src=IptvSource("vod-controls-fixture","Yerel kontrol testi","m3u",url)
        val tv=IptvEntry("vc-tv","Kontrol Test TV",url,"Ulusal",sourceId=src.id)
        val film=IptvEntry("vc-film","Kontrol Test Film",movieUrl,"Macera",kind="movie",sourceId=src.id)
        val series=IptvEntry("vc-series","Kontrol Test Dizi","","Dram",kind="series",seriesId="vc-series",sourceId=src.id)
        val ep=IptvEntry("vc-episode","Kontrol Test Bölüm",movieUrl,"Sezon 1",kind="episode",seriesId=series.seriesId,sourceId=src.id,seasonNumber=1,episodeNumber=1)
        prefs.edit().putString(HayTvApprovedPlayerPolicy.preferenceKey(theme.id),"html_right").putInt("controls_hide_seconds",1).apply()
        fun waitTag(tag:String){screen.waitUntil(12000){screen.onAllNodesWithTag(tag,useUnmergedTree=true).fetchSemanticsNodes().isNotEmpty()}}
        fun missing(tag:String){screen.waitUntil(12000){screen.onAllNodesWithTag(tag,useUnmergedTree=true).fetchSemanticsNodes().isEmpty()}}
        fun touchVideo(){waitTag("hayplayer-video-gesture-surface");screen.onNodeWithTag("hayplayer-video-gesture-surface",useUnmergedTree=true).performTouchInput{click(center)}}
        try{
            screen.setContent{CompositionLocalProvider(LocalTheme provides theme,LocalHues provides theme.hues){Box(Modifier.fillMaxSize()){
                HayTvPlayerPage(onBack={},initialEntry=tv,initialCatalog=listOf(tv,film,series,ep),initialSources=listOf(src),initialPrograms=emptyList())
            }}}
            waitTag("hayplayer_context_tv_controls")
            screen.onNodeWithContentDescription("Film").performClick()
            waitTag("hayplayer_context_film_controls")
            SystemClock.sleep(1400);screen.waitForIdle()
            screen.onNodeWithTag("hayplayer_context_film_controls").assertExists()
            // Disable timeout for the deterministic manual hide/reveal sequence.
            screen.runOnIdle{prefs.edit().putInt("controls_hide_seconds",0).apply()}
            touchVideo();missing("hayplayer_context_film_controls")
            touchVideo();waitTag("hayplayer_context_film_controls")
            screen.onNodeWithContentDescription("Dizi").performClick()
            waitTag("hayplayer_context_series_controls")
            SystemClock.sleep(1400);screen.waitForIdle()
            screen.onNodeWithTag("hayplayer_context_series_controls").assertExists()
            screen.onNodeWithTag("hayplayer_channel_vc-series",useUnmergedTree=true).performClick()
            waitTag("hayplayer_channel_vc-episode")
            // A selected series' real local episode is playable; return to the themed overlay.
            screen.onNodeWithTag("hayplayer_channel_vc-episode",useUnmergedTree=true).performClick()
            waitTag("hayplayer-video-gesture-surface")
            // Depending on initial selected episode, selection may already hide playback controls.
            if(screen.onAllNodesWithTag("hayplayer_context_series_controls",useUnmergedTree=true).fetchSemanticsNodes().isEmpty())touchVideo()
            waitTag("hayplayer_context_series_controls")
            screen.onNodeWithContentDescription("Player ayarları").performClick()
            waitTag("hayplayer-settings-center")
            screen.onNodeWithTag("hayplayer-setting-tab-appearance",useUnmergedTree=true).performClick()
            screen.onNodeWithText("Görüntü oranı").assertExists()
            screen.onNodeWithTag("hayplayer-setting-tab-general",useUnmergedTree=true).performClick()
            screen.onNodeWithText("Film/dizi kontrolleri açık kalsın").assertExists()
            assertTrue(screen.onAllNodesWithText("Oynatma tamponu").fetchSemanticsNodes().isEmpty())
        }finally{
            screen.runOnIdle{val e=prefs.edit().clear();before.forEach{(k,v)->when(v){is String->e.putString(k,v);is Int->e.putInt(k,v);is Long->e.putLong(k,v);is Float->e.putFloat(k,v);is Boolean->e.putBoolean(k,v);is Set<*>->e.putStringSet(k,v.filterIsInstance<String>().toSet())}};e.apply()}
            image.delete();video.delete()
        }
    }
}
