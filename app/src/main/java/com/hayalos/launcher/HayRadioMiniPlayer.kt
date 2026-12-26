@file:androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
package com.hayalos.launcher

import android.content.Context
import android.media.MediaMetadata
import android.media.session.MediaSession
import android.media.session.PlaybackState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.*
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.extractor.metadata.icy.IcyInfo
import androidx.media3.common.Metadata
import coil.compose.AsyncImage
import kotlinx.coroutines.delay

/** In-process session: plays across HayalOS sections, never outside the visible launcher.
 * Source credentials stay in memory and are never sent to a remote status or MediaSession. */
internal object HayRadioMini {
    private const val FILE = "haytv_radio_mini"
    private var ctx: Context? = null
    private var player: ExoPlayer? = null
    private var session: MediaSession? = null
    private var playlist = emptyList<IptvEntry>()
    private var sources = emptyMap<String,IptvSource>()
    var entry by mutableStateOf<IptvEntry?>(null)
        private set
    var nowPlaying by mutableStateOf("")
        private set
    var status by mutableStateOf("")
        private set
    var playing by mutableStateOf(false)
        private set
    var requested by mutableStateOf(false)
        private set
    var volume by mutableFloatStateOf(1f)
        private set
    var muted by mutableStateOf(false)
        private set
    var night by mutableStateOf(false)
        private set
    var placement by mutableStateOf("bottom")
        private set
    var collapsed by mutableStateOf(false)
        private set
    var autoCollapse by mutableStateOf(false)
        private set
    var favorite by mutableStateOf(false)
        private set
    private var gain = 1f
    private var placementThemeId = "midnight"
    var audioSessionId by mutableIntStateOf(0)
        private set
    var sleepUntil by mutableLongStateOf(0L)
        private set

    private fun prefs(context:Context) = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
    private fun permitted(context: Context, item: IptvEntry, source: IptvSource?, savedSources:List<IptvSource> = IptvVault.load(context)): Boolean {
        if (!HayalSections.enabled(context,"player") || AdvancedPrefs.get(context).profile != HayalProfile.MAIN) return false
        if (!hayRadioKind(item.kind,item.group,item.sourceId,url=item.streamUrl) || source == null) return false
        if (source.type in setOf("stalker","stremio") || !item.sourceCommand.isBlank()) return false
        if (item.sourceId + "|" + item.id in context.getSharedPreferences("haytv_player", Context.MODE_PRIVATE)
                .getStringSet("locked_channels", emptySet()).orEmpty()) return false
        val builtIn = HAYALOS_BUILTIN_IPTV_SOURCES.firstOrNull { it.id == source.id }
        if (builtIn != null) { if (!HayTvSourceConsent.builtInAllowed(context,builtIn)) return false }
        else if (savedSources.none { it == source }) return false
        val uri = runCatching { java.net.URI(item.streamUrl) }.getOrNull() ?: return false
        return uri.scheme?.lowercase() in setOf("http","https") && !uri.host.isNullOrBlank()
    }

    fun eligible(context: Context, item: IptvEntry, source: IptvSource?) = permitted(context,item,source)

    /** The full Player is paused and audio focus released BEFORE starting this session. */
    fun open(context: Context, selected: IptvEntry, entries: List<IptvEntry>, sourceList: List<IptvSource>, level: Float, isMuted:Boolean): Boolean {
        val mapping=sourceList.associateBy { it.id }
        if (!permitted(context,selected,mapping[selected.sourceId])) return false
        close()
        ctx=context.applicationContext
        sources=mapping
        val saved=IptvVault.load(context)
        playlist=(entries+selected).distinctBy { it.sourceId+"|"+it.id }.filter { permitted(context,it,mapping[it.sourceId],saved) }
        placement=HayRadioMiniPolicy.position(prefs(context).getString("placement","bottom"))
        night=prefs(context).getBoolean("night",false)
        autoCollapse=prefs(context).getBoolean("auto_collapse",false)
        collapsed=false
        volume=level.coerceIn(0f,1f);muted=isMuted
        select(selected,true)
        return entry != null
    }

    private fun activeAllowed(): Boolean {
        val context=ctx ?: return false
        val item=entry ?: return false
        return permitted(context,item,sources[item.sourceId])
    }

    private fun select(item: IptvEntry, autoPlay:Boolean) {
        val context=ctx ?: return
        val source=sources[item.sourceId] ?: return
        if (!permitted(context,item,source)) { close(); return }
        releasePlayer()
        entry=item; nowPlaying=""; status="Bağlanıyor"; playing=false;requested=autoPlay
        favorite=IptvVault.isFavorite(IptvVault.favorites(context),item.id,item.sourceId)
        val timeout=source.timeoutSeconds.coerceIn(5,60)*1000
        val http=DefaultHttpDataSource.Factory()
            .setUserAgent(source.userAgent.ifBlank{"HayalOS/4.4.0 (Android TV)"})
            .setConnectTimeoutMs(timeout).setReadTimeoutMs(timeout)
            .setDefaultRequestProperties(IptvRepository.requestHeaders(source))
        val exo=runCatching {
            ExoPlayer.Builder(context)
                .setMediaSourceFactory(DefaultMediaSourceFactory(DefaultDataSource.Factory(context,http)))
                .setAudioAttributes(AudioAttributes.Builder().setUsage(C.USAGE_MEDIA).setContentType(C.AUDIO_CONTENT_TYPE_MUSIC).build(),false)
                .setHandleAudioBecomingNoisy(true).build()
        }.getOrElse { status="Radyo oluşturulamadı"; requested=false;publish();return }
        player=exo
        audioSessionId=exo.audioSessionId
        exo.addListener(object:Player.Listener {
            override fun onAudioSessionIdChanged(audioSessionId:Int){if(player===exo)HayRadioMini.audioSessionId=audioSessionId}
            override fun onIsPlayingChanged(isPlaying:Boolean) { if(player===exo){playing=isPlaying;publish()} }
            override fun onPlaybackStateChanged(playbackState:Int) {
                if(player!==exo)return
                status=when(playbackState){Player.STATE_BUFFERING->"Bağlanıyor";Player.STATE_READY->"";Player.STATE_ENDED->"Yayın bitti";else->status}
                if(playbackState==Player.STATE_ENDED) { requested=false;pause() }
                publish()
            }
            override fun onPlayerError(error:PlaybackException){if(player===exo){pause();status="Radyo oynatılamadı • yeniden dene";publish()}}
            override fun onPlayWhenReadyChanged(playWhenReady:Boolean, reason:Int){if(player===exo){requested=playWhenReady;publish()}}
            override fun onMetadata(metadata:Metadata) {
                if(player!==exo)return
                for(i in 0 until metadata.length()) {
                    val title=(metadata.get(i) as? IcyInfo)?.title?.trim()?.take(160).orEmpty()
                    if(title.isNotBlank()){nowPlaying=title;publish();break}
                }
            }
        })
        val path=item.streamUrl.substringBefore('?').lowercase()
        val media=MediaItem.Builder().setUri(item.streamUrl).setMediaId(item.sourceId+"|"+item.id).apply {
            if(path.endsWith(".m3u8")||source.type=="hls")setMimeType(MimeTypes.APPLICATION_M3U8)
            else if(path.endsWith(".mpd")||source.type=="dash")setMimeType(MimeTypes.APPLICATION_MPD)
        }.build()
        val prepared=runCatching { exo.setMediaItem(media);exo.prepare();applyVolume() }.isSuccess
        if(!prepared){releasePlayer();requested=false;status="Radyo hazırlanamadı";publish();return}
        if(autoPlay)play() else publish()
    }

    fun play() {
        val context=ctx ?: return
        if(!activeAllowed()){close();return}
        val selected=entry ?: return
        val exo=player ?: run { select(selected,true);return }
        gain=1f
        val granted=HayalAudioFocusCoordinator.request(context,HayalAudioFocusCoordinator.Owner.RADIO_MINI,
            onPause={requested=false;player?.pause();publish()},onDuck={gain=it;applyVolume()})
        if(!granted){status="Ses odağı alınamadı";requested=false;publish();return}
        requested=true
        if(exo.playbackState==Player.STATE_IDLE||exo.playbackState==Player.STATE_ENDED)exo.prepare()
        applyVolume();exo.play();publish()
    }
    fun pause(){requested=false;player?.pause();HayalAudioFocusCoordinator.release(HayalAudioFocusCoordinator.Owner.RADIO_MINI);publish()}
    fun toggle(){if(requested)pause() else play()}
    fun step(delta:Int){
        val context=ctx ?: return
        val current=entry ?: return
        val saved=IptvVault.load(context)
        val allowed=playlist.filter { permitted(context,it,sources[it.sourceId],saved) }
        val index=allowed.indexOfFirst{it.id==current.id&&it.sourceId==current.sourceId}
        val next=HayRadioMiniPolicy.step(index,delta,allowed.size)
        if(next>=0)select(allowed[next],true) else close()
    }
    fun changeVolume(value:Float){volume=value.coerceIn(0f,1f);muted=false;applyVolume();publish()}
    fun adjust(delta:Float)=changeVolume(volume+delta)
    fun changeCollapsed(value:Boolean){collapsed=value}
    fun changeAutoCollapse(value:Boolean){autoCollapse=value;ctx?.let{prefs(it).edit().putBoolean("auto_collapse",value).apply()}}
    fun toggleMute(){muted=!muted;applyVolume();publish()}
    fun changeNightMode(value:Boolean){night=value;ctx?.let{prefs(it).edit().putBoolean("night",value).apply()};applyVolume();publish()}
    private fun applyVolume(){player?.volume=HayRadioMiniPolicy.effectiveVolume(volume,muted,night,gain)}
    fun move(value:String){placement=HayRadioMiniPolicy.position(value);ctx?.let{prefs(it).edit().putString("placement.$placementThemeId",placement).apply()}}
    fun applyThemePlacement(themeId:String){
        val context=ctx?:return
        placementThemeId=themeId
        val p=prefs(context)
        val key="placement.$themeId"
        val migrated="$key.migrated"
        if(!p.getBoolean(migrated,false)){
            val editor=p.edit().putBoolean(migrated,true)
            if(themeId !in setOf("skin-web-aurora-experience","skin-web-signature-studio") && !p.contains(key))
                p.getString("placement",null)?.let{editor.putString(key,it)}
            editor.apply()
        }
        placement=HayRadioMiniPolicy.preferredPosition(p.getString(key,null),themeId)
    }
    fun resetPlacement(themeId:String){ctx?.let{prefs(it).edit().remove("placement.$themeId").putBoolean("placement.$themeId.migrated",true).apply()};applyThemePlacement(themeId)}
    fun toggleFavorite(){val context=ctx?:return;val item=entry?:return;if(!activeAllowed()){close();return};favorite=IptvVault.isFavorite(IptvVault.toggleFavorite(context,item.id,item.sourceId),item.id,item.sourceId)}
    fun timer(minutes:Int){sleepUntil=if(minutes>0)android.os.SystemClock.elapsedRealtime()+minutes*60_000L else 0}
    fun tick(){if(entry!=null&&!activeAllowed())close();if(sleepUntil>0&&android.os.SystemClock.elapsedRealtime()>=sleepUntil){sleepUntil=0;close()}}
    fun returnToPlayer(context:Context):Boolean {
        val selected=entry?:return false
        if(!activeAllowed()){close();return false}
        IptvHomeContentRepository.requestOpen(context,selected.sourceId,selected.id)
        close();return true
    }
    fun command(action:String):Boolean = HayRadioMiniPolicy.command(action)?.let(::execute) ?: false
    fun execute(action:String):Boolean {
        if(entry==null||!activeAllowed())return false
        when(action){"play"->play();"pause"->pause();"toggle"->toggle();"stop"->close();"previous"->step(-1);"next"->step(1);"volume_up"->adjust(.05f);"volume_down"->adjust(-.05f);"mute"->toggleMute();"favorite"->toggleFavorite();else->return false}
        return true
    }
    private fun releasePlayer(){val previous=player;player=null;audioSessionId=0;runCatching{previous?.release()};HayalAudioFocusCoordinator.release(HayalAudioFocusCoordinator.Owner.RADIO_MINI)}
    fun close(){
        releasePlayer();session?.release();session=null
        if(entry!=null)HayTvPhoneRemote.updatePlayerStatus("","","",false)
        entry=null;playlist=emptyList();sources=emptyMap();nowPlaying="";playing=false;requested=false;sleepUntil=0;collapsed=false;ctx=null
    }
    private fun publish(){
        val context=ctx ?: return
        val item=entry ?: return
        val media=session ?: runCatching { MediaSession(context,"HayRadioMini").apply {
            setCallback(object:MediaSession.Callback(){
                override fun onPlay(){play()};override fun onPause(){pause()};override fun onStop(){close()}
                override fun onSkipToNext(){step(1)};override fun onSkipToPrevious(){step(-1)}
            })
            isActive=true
        }}.getOrNull()?.also{session=it}
        if(media!=null)runCatching{
            media.setMetadata(MediaMetadata.Builder().putString(MediaMetadata.METADATA_KEY_TITLE,item.name.take(120)).putString(MediaMetadata.METADATA_KEY_ARTIST,nowPlaying).build())
            media.setPlaybackState(PlaybackState.Builder().setActions(PlaybackState.ACTION_PLAY or PlaybackState.ACTION_PAUSE or PlaybackState.ACTION_PLAY_PAUSE or PlaybackState.ACTION_STOP or PlaybackState.ACTION_SKIP_TO_NEXT or PlaybackState.ACTION_SKIP_TO_PREVIOUS)
                .setState(if(playing)PlaybackState.STATE_PLAYING else if(requested)PlaybackState.STATE_BUFFERING else PlaybackState.STATE_PAUSED,PlaybackState.PLAYBACK_POSITION_UNKNOWN,if(playing)1f else 0f).build())
        }
        HayTvPhoneRemote.updatePlayerStatus(item.name,"radio",nowPlaying,playing,(volume*100).toInt(),muted,false)
    }
}

@Composable internal fun HayRadioMiniLifecycle(allowed:Boolean,playerPage:Boolean) {
    val owner=LocalLifecycleOwner.current
    LaunchedEffect(allowed,playerPage){if(!allowed||playerPage)HayRadioMini.close()}
    DisposableEffect(owner){
        val observer=LifecycleEventObserver{_,event->if(event==Lifecycle.Event.ON_STOP)HayRadioMini.close()}
        owner.lifecycle.addObserver(observer)
        onDispose{owner.lifecycle.removeObserver(observer);HayRadioMini.close()}
    }
    LaunchedEffect(Unit){while(true){delay(1000L);HayRadioMini.tick()}}
}

@Composable internal fun HayRadioMiniBar(onExpand:()->Unit, modifier:Modifier=Modifier,
    viewportWidthDp:Int?=null, viewportHeightDp:Int?=null, forceHorizontal:Boolean=false){
    val item=HayRadioMini.entry?:return
    val context=LocalContext.current
    val theme=LocalTheme.current
    val accent=theme.hues.a
    val ink=if(theme.light)Color(0xFF18222C) else Color.White
    val mutedInk=ink.copy(alpha=.78f)
    val screen=LocalConfiguration.current
    val presentationPlacement=if(forceHorizontal)"top" else HayRadioMini.placement
    val side=presentationPlacement in setOf("left","right")
    val layout=HayRadioMiniPolicy.layout(presentationPlacement,viewportWidthDp?:screen.screenWidthDp,viewportHeightDp?:screen.screenHeightDp)
    val collapsed=HayRadioMini.collapsed
    val collapseFocus=remember{FocusRequester()}
    var focused by remember{mutableStateOf(false)}
    var restoreToggleFocus by remember{mutableStateOf(false)}
    fun toggleCollapsed(){
        restoreToggleFocus=true
        HayRadioMini.changeCollapsed(!HayRadioMini.collapsed)
    }
    LaunchedEffect(collapsed,restoreToggleFocus){
        if(restoreToggleFocus){
            // Focus only after explicit user activation; auto-collapse never steals focus.
            withFrameNanos{}
            runCatching{collapseFocus.requestFocus()}
            restoreToggleFocus=false
        }
    }
    var settings by remember{mutableStateOf(false)}
    var alarmStatus by remember { mutableStateOf(HayRadioAlarm.description(context)) }
    var alarmPicker by remember { mutableStateOf(false) }
    var showMeter by remember { mutableStateOf(false) }
    var measuredLevel by remember { mutableFloatStateOf(-1f) }
    val meterPermission=androidx.activity.compose.rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.RequestPermission()){showMeter=it}
    LaunchedEffect(showMeter,HayRadioMini.audioSessionId,HayRadioMini.playing,HayRadioMini.night,collapsed){
        measuredLevel=-1f
        if(collapsed||!showMeter||!HayRadioMini.playing||HayRadioMini.night||HayRadioMini.audioSessionId<=0)return@LaunchedEffect
        if(context.checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)!=android.content.pm.PackageManager.PERMISSION_GRANTED)return@LaunchedEffect
        val visualizer=runCatching{android.media.audiofx.Visualizer(HayRadioMini.audioSessionId)}.getOrNull()?:return@LaunchedEffect
        try {
            val waveform=ByteArray(android.media.audiofx.Visualizer.getCaptureSizeRange().first())
            if(visualizer.setCaptureSize(waveform.size)!=android.media.audiofx.Visualizer.SUCCESS)return@LaunchedEffect
            if(visualizer.setEnabled(true)!=android.media.audiofx.Visualizer.SUCCESS)return@LaunchedEffect
            while(true){
                if(visualizer.getWaveForm(waveform)==android.media.audiofx.Visualizer.SUCCESS){
                    measuredLevel=(kotlin.math.sqrt(waveform.sumOf { sample->
                        val scaled=((sample.toInt() and 255)-128)/128.0
                        scaled*scaled
                    }/waveform.size)*2).toFloat().coerceIn(0f,1f)
                }else measuredLevel=-1f
                delay(250L)
            }
        }catch(cancel:kotlinx.coroutines.CancellationException){throw cancel}
        catch(_:Exception){measuredLevel=-1f}
        finally{runCatching{visualizer.setEnabled(false)};runCatching{visualizer.release()}}
    }
    val alarmPermission=androidx.activity.compose.rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.RequestPermission()){ granted ->
        if(granted)alarmPicker=true else alarmStatus="Bildirim izni gerekli"
    }
    if(alarmPicker){
        DisposableEffect(Unit){
            val current=java.util.Calendar.getInstance()
            val dialog=android.app.TimePickerDialog(context,{_,hour,minute->
                alarmStatus=HayRadioAlarm.set(context,item,hour,minute);alarmPicker=false
            },current.get(java.util.Calendar.HOUR_OF_DAY),current.get(java.util.Calendar.MINUTE),true)
            dialog.setOnDismissListener{alarmPicker=false};dialog.show()
            onDispose{dialog.dismiss()}
        }
    }
    val (voice,toggleVoice)=rememberHayVoice(allowed=settings,paused=false){options ->
        options.firstNotNullOfOrNull(HayRadioMiniPolicy::turkishCommand)?.let(HayRadioMini::execute)?:false
    }
    // The radio mic is enabled only while its settings sheet is open, after explicit opt-in.
    LaunchedEffect(settings){if(!settings&&voice.enabled)toggleVoice()}
    val canAutoCollapse=HayRadioMiniPolicy.canAutoCollapse(HayRadioMini.autoCollapse,HayRadioMini.playing,
        focused,settings,voice.enabled,collapsed)
    LaunchedEffect(canAutoCollapse){
        if(canAutoCollapse){
            delay(12_000L)
            if(HayRadioMiniPolicy.canAutoCollapse(HayRadioMini.autoCollapse,HayRadioMini.playing,
                focused,settings,voice.enabled,HayRadioMini.collapsed))HayRadioMini.changeCollapsed(true)
        }
    }
    val micAction:()->Unit={settings=true;if(!voice.enabled)toggleVoice()}
    val expandAction:()->Unit={if(HayRadioMini.returnToPlayer(context))onExpand()}
    val shape=theme.shape(if(side)14.dp else 11.dp)
    val base=theme.panelFill.copy(alpha=.96f)
    val panelModifier=modifier.onFocusChanged{focused=it.hasFocus}.focusGroup()
    val panelWidth=when{
        collapsed&&side->Modifier.width(58.dp)
        collapsed->Modifier.widthIn(max=340.dp).fillMaxWidth(.84f)
        layout==HayRadioMiniLayout.SIDE_PANEL->Modifier.width(HayRadioMiniPolicy.sideWidth(viewportWidthDp?:screen.screenWidthDp).dp)
        layout==HayRadioMiniLayout.HORIZONTAL_WIDE->Modifier.widthIn(max=1140.dp).fillMaxWidth(.91f)
        else->Modifier.widthIn(max=620.dp).fillMaxWidth(.96f)
    }
    Surface(panelModifier.then(panelWidth),shape=shape,color=base,tonalElevation=3.dp,shadowElevation=6.dp,
        border=androidx.compose.foundation.BorderStroke(1.dp,theme.border1.copy(alpha=.86f))){
        Box(Modifier.background(Brush.verticalGradient(listOf(accent.copy(alpha=.10f),Color.Transparent)))){
            if(collapsed){
                if(side)Column(Modifier.padding(vertical=6.dp),horizontalAlignment=Alignment.CenterHorizontally){
                    RadioStationLogo(item,accent,32.dp)
                    RadioIcon(if(HayRadioMini.requested)Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        if(HayRadioMini.requested)"Duraklat" else "Oynat",ink,accent,selected=true,onClick=HayRadioMini::toggle)
                    RadioIcon(if(HayRadioMini.placement=="right")Icons.Rounded.ChevronLeft else Icons.Rounded.ChevronRight,
                        "Radyo çubuğunu aç",ink,accent,modifier=Modifier.focusRequester(collapseFocus),onClick=::toggleCollapsed)
                }else Row(Modifier.padding(horizontal=10.dp,vertical=4.dp),verticalAlignment=Alignment.CenterVertically){
                    RadioStationLogo(item,accent,34.dp)
                    RadioStationText(item,ink,mutedInk,accent,Modifier.weight(1f).padding(start=8.dp),metadata=false)
                    RadioIcon(if(HayRadioMini.requested)Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        if(HayRadioMini.requested)"Duraklat" else "Oynat",ink,accent,selected=true,onClick=HayRadioMini::toggle)
                    RadioIcon(Icons.Rounded.ExpandMore,"Radyo çubuğunu aç",ink,accent,
                        modifier=Modifier.focusRequester(collapseFocus),onClick=::toggleCollapsed)
                }
            }else when(layout){
                HayRadioMiniLayout.HORIZONTAL_WIDE -> Row(Modifier.padding(horizontal=12.dp,vertical=8.dp),
                    verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(3.dp)){
                    RadioStationLogo(item,accent,44.dp)
                    RadioStationText(item,ink,mutedInk,accent,Modifier.weight(1.4f).padding(horizontal=6.dp))
                    RadioDivider(theme.border1)
                    RadioActivityIndicator(HayRadioMini.playing&&!HayRadioMini.night,measuredLevel,accent,Modifier.width(64.dp).height(32.dp))
                    RadioDivider(theme.border1)
                    RadioTransport(ink,accent,small=true)
                    RadioIcon(if(HayRadioMini.favorite)Icons.Rounded.Star else Icons.Rounded.StarBorder,"Favori",ink,accent,
                        selected=HayRadioMini.favorite,small=true,onClick=HayRadioMini::toggleFavorite)
                    RadioDivider(theme.border1)
                    RadioVolume(ink,accent,Modifier.weight(1f),small=true)
                    RadioIcon(Icons.Rounded.Mic,"Sesli komut",ink,accent,small=true,onClick=micAction)
                    RadioIcon(Icons.Rounded.Settings,"Radyo ayarları",ink,accent,small=true,onClick={settings=true})
                    RadioIcon(Icons.Rounded.OpenInFull,"Player'ı aç",ink,accent,small=true,onClick=expandAction)
                    RadioIcon(if(HayRadioMini.placement=="top")Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                        "Radyo çubuğunu küçült",ink,accent,small=true,modifier=Modifier.focusRequester(collapseFocus),onClick=::toggleCollapsed)
                }
                HayRadioMiniLayout.SIDE_PANEL -> Column(Modifier.verticalScroll(rememberScrollState()).padding(13.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
                    Row(verticalAlignment=Alignment.CenterVertically){
                        RadioStationLogo(item,accent,56.dp)
                        RadioStationText(item,ink,mutedInk,accent,Modifier.weight(1f).padding(start=10.dp),metadata=false)
                        RadioIcon(Icons.Rounded.Settings,"Radyo ayarları",ink,accent,onClick={settings=true},small=true)
                    }
                    RadioActivityIndicator(HayRadioMini.playing&&!HayRadioMini.night,measuredLevel,accent,
                        Modifier.fillMaxWidth().height(57.dp))
                    if(HayRadioMini.nowPlaying.isNotBlank()){
                        Text(HayRadioMini.nowPlaying,color=ink,maxLines=2,overflow=TextOverflow.Ellipsis,fontWeight=FontWeight.SemiBold,fontSize=13.sp)
                    }else Text("Yayın bilgisi bulunmuyor",color=mutedInk,fontSize=12.sp)
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceEvenly,verticalAlignment=Alignment.CenterVertically){
                        RadioIcon(Icons.Rounded.SkipPrevious,"Önceki istasyon",ink,accent,onClick={HayRadioMini.step(-1)})
                        RadioIcon(if(HayRadioMini.requested)Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            if(HayRadioMini.requested)"Duraklat" else "Oynat",ink,accent,selected=true,large=true,onClick=HayRadioMini::toggle)
                        RadioIcon(Icons.Rounded.SkipNext,"Sonraki istasyon",ink,accent,onClick={HayRadioMini.step(1)})
                    }
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){
                        RadioIcon(Icons.Rounded.Stop,"Durdur",ink,accent,small=true,onClick=HayRadioMini::close)
                        RadioIcon(if(HayRadioMini.favorite)Icons.Rounded.Star else Icons.Rounded.StarBorder,"Favori",ink,accent,
                            selected=HayRadioMini.favorite,small=true,onClick=HayRadioMini::toggleFavorite)
                        RadioIcon(Icons.Rounded.Mic,"Sesli komut",ink,accent,small=true,onClick=micAction)
                        RadioIcon(Icons.Rounded.OpenInFull,"Player'ı aç",ink,accent,small=true,onClick=expandAction)
                        RadioIcon(if(HayRadioMini.placement=="right")Icons.Rounded.ChevronRight else Icons.Rounded.ChevronLeft,
                            "Radyo çubuğunu küçült",ink,accent,small=true,modifier=Modifier.focusRequester(collapseFocus),onClick=::toggleCollapsed)
                    }
                    RadioVolume(ink,accent,Modifier.fillMaxWidth())
                    if(HayRadioMini.night)Text("Gece modu • en fazla %25",color=mutedInk,fontSize=11.sp)
                }
                HayRadioMiniLayout.HORIZONTAL_COMPACT -> Column(Modifier.padding(8.dp),verticalArrangement=Arrangement.spacedBy(3.dp)){
                    Row(verticalAlignment=Alignment.CenterVertically){
                        RadioStationLogo(item,accent,40.dp)
                        RadioStationText(item,ink,mutedInk,accent,Modifier.weight(1f).padding(horizontal=6.dp))
                        RadioIcon(Icons.Rounded.Settings,"Radyo ayarları",ink,accent,small=true,onClick={settings=true})
                        RadioIcon(Icons.Rounded.ExpandLess,"Radyo çubuğunu küçült",ink,accent,small=true,
                            modifier=Modifier.focusRequester(collapseFocus),onClick=::toggleCollapsed)
                    }
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceEvenly,verticalAlignment=Alignment.CenterVertically){
                        RadioTransport(ink,accent,small=true)
                        RadioIcon(if(HayRadioMini.favorite)Icons.Rounded.Star else Icons.Rounded.StarBorder,"Favori",ink,accent,
                            selected=HayRadioMini.favorite,small=true,onClick=HayRadioMini::toggleFavorite)
                    }
                    Row(verticalAlignment=Alignment.CenterVertically){
                        RadioVolume(ink,accent,Modifier.weight(1f),small=true)
                        RadioIcon(Icons.Rounded.Mic,"Sesli komut",ink,accent,small=true,onClick=micAction)
                        RadioIcon(Icons.Rounded.OpenInFull,"Player'ı aç",ink,accent,small=true,onClick=expandAction)
                    }
                }
            }
        }
    }
    if(settings) HayTvAlertDialog(onDismissRequest={settings=false},title={Text("HayRadio • mini oynatıcı")},
        dialogId="hayradio_mini_settings",text={Column(Modifier.heightIn(max=480.dp).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(8.dp)){
            Text("Yerleşim")
            HayTvTextButton(onClick={HayRadioMini.resetPlacement(theme.id)}){Text("Tema varsayılanını kullan")}
            Row{listOf("top" to "Üst","bottom" to "Alt","left" to "Sol","right" to "Sağ").forEach{(key,label)->HayTvTextButton(onClick={HayRadioMini.move(key)},modifier=Modifier.weight(1f)){Text(if(HayRadioMini.placement==key)"✓ $label" else label)}}}
            Row(verticalAlignment=Alignment.CenterVertically){
                Column(Modifier.weight(1f)){Text("Otomatik küçült");Text("12 sn odak dışında ve yayın oynarken",fontSize=11.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)}
                Switch(checked=HayRadioMini.autoCollapse,onCheckedChange=HayRadioMini::changeAutoCollapse,modifier=Modifier.hayTvFocusOutline())
            }
            Text("Ses • %${(HayRadioMini.volume*100).toInt()}")
            Row{HayTvTextButton(onClick={HayRadioMini.adjust(-.05f)}){Text("Azalt")};HayTvTextButton(onClick={HayRadioMini.adjust(.05f)}){Text("Artır")}}
            Row(verticalAlignment=Alignment.CenterVertically){Text("Gece modu",Modifier.weight(1f));Switch(checked=HayRadioMini.night,onCheckedChange=HayRadioMini::changeNightMode,modifier=Modifier.hayTvFocusOutline())}
            Row(verticalAlignment=Alignment.CenterVertically){
                Text(if(showMeter&&measuredLevel<0f)"Ses ölçer • cihaz desteği aranıyor" else "Gerçek ses ölçer",Modifier.weight(1f),fontSize=12.sp)
                Switch(checked=showMeter,onCheckedChange={enabled->
                    if(!enabled)showMeter=false
                    else if(context.checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)==android.content.pm.PackageManager.PERMISSION_GRANTED)showMeter=true
                    else meterPermission.launch(android.Manifest.permission.RECORD_AUDIO)
                },modifier=Modifier.hayTvFocusOutline())
            }
            Text("Uyku zamanlayıcısı • radyo otomatik kapanır")
            Row{listOf(0,15,30,60).forEach{mins->HayTvTextButton(onClick={HayRadioMini.timer(mins)}){Text(if(mins==0)"Kapalı" else "$mins dk")}}}
            Text(if(HayRadioMini.sleepUntil>0)"Zamanlayıcı etkin" else "Zamanlayıcı kapalı")
            Text(alarmStatus,fontSize=12.sp)
            Row {
                HayTvTextButton(onClick={
                    if(android.os.Build.VERSION.SDK_INT>=33 && context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=android.content.pm.PackageManager.PERMISSION_GRANTED)
                        alarmPermission.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                    else alarmPicker=true
                }){Text("Günlük radyo alarmı")}
                HayTvTextButton(onClick={HayRadioAlarm.cancel(context);alarmStatus=HayRadioAlarm.description(context)}){Text("Alarmı kaldır")}
            }
            HayTvTextButton(onClick=toggleVoice){Text(if(voice.enabled)"Mikrofonu kapat" else "Türkçe sesli komutları aç")}
            Text(voice.status+" • Örn. Sonraki istasyon / radyoyu duraklat",fontSize=12.sp)
        }},
        confirmButton={HayTvTextButton(onClick={settings=false}){Text("Tamam")}})
}

@Composable private fun RadioStationLogo(item:IptvEntry,accent:Color,size:Dp){
    val shape=RoundedCornerShape(10.dp)
    Box(Modifier.size(size).clip(shape).background(accent.copy(alpha=.17f)).border(1.dp,accent.copy(alpha=.32f),shape),
        contentAlignment=Alignment.Center){
        Icon(Icons.Rounded.Radio,null,tint=accent,modifier=Modifier.size(size*.56f))
        val logo=hayChannelLogoUrl(item)
        if(logo.isNotBlank())AsyncImage(model=logo,contentDescription=null,modifier=Modifier.fillMaxSize().padding(3.dp),
            contentScale=ContentScale.Fit)
    }
}

@Composable private fun RadioStationText(item:IptvEntry,ink:Color,mutedInk:Color,accent:Color,
                                          modifier:Modifier=Modifier,metadata:Boolean=true){
    Column(modifier){
        Text(item.name,maxLines=1,overflow=TextOverflow.Ellipsis,color=ink,fontWeight=FontWeight.Bold,fontSize=15.sp)
        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(5.dp)){
            Box(Modifier.size(7.dp).background(if(HayRadioMini.playing)accent else mutedInk,RoundedCornerShape(50)))
            Text(HayRadioMiniPolicy.statusLabel(HayRadioMini.playing,HayRadioMini.requested,HayRadioMini.status),
                maxLines=1,overflow=TextOverflow.Ellipsis,color=mutedInk,fontSize=11.sp)
        }
        if(metadata&&HayRadioMini.nowPlaying.isNotBlank())Text(HayRadioMini.nowPlaying,maxLines=1,
            overflow=TextOverflow.Ellipsis,color=mutedInk,fontSize=11.sp)
    }
}

@Composable private fun RadioIcon(icon:ImageVector,label:String,ink:Color,accent:Color,selected:Boolean=false,
                                   small:Boolean=false,large:Boolean=false,modifier:Modifier=Modifier,onClick:()->Unit){
    var focused by remember{mutableStateOf(false)}
    val shape=RoundedCornerShape(if(large||selected)50 else 30)
    val size=if(large)60.dp else if(small)44.dp else 48.dp
    val border=when{focused->accent;selected->accent.copy(alpha=.95f);else->ink.copy(alpha=.10f)}
    IconButton(onClick=onClick,modifier=modifier.size(size)
        .onFocusChanged{focused=it.isFocused}
        .padding(2.dp).clip(shape).background(if(focused||selected)accent.copy(alpha=.18f)else ink.copy(alpha=.045f))
        .border(if(focused||selected)2.dp else 1.dp,border,shape)){
        Icon(icon,label,tint=if(selected||focused)accent else ink,modifier=Modifier.size(if(large)32.dp else if(small)20.dp else 23.dp))
    }
}

@Composable private fun RadioDivider(ink:Color){
    Box(Modifier.padding(horizontal=2.dp).width(1.dp).height(30.dp).background(ink.copy(alpha=.45f)))
}

@Composable private fun RadioTransport(ink:Color,accent:Color,small:Boolean=false){
    RadioIcon(Icons.Rounded.SkipPrevious,"Önceki istasyon",ink,accent,small=small,onClick={HayRadioMini.step(-1)})
    RadioIcon(if(HayRadioMini.requested)Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
        if(HayRadioMini.requested)"Duraklat" else "Oynat",ink,accent,selected=true,small=small,onClick=HayRadioMini::toggle)
    RadioIcon(Icons.Rounded.Stop,"Durdur",ink,accent,small=small,onClick=HayRadioMini::close)
    RadioIcon(Icons.Rounded.SkipNext,"Sonraki istasyon",ink,accent,small=small,onClick={HayRadioMini.step(1)})
}

@Composable private fun RadioVolume(ink:Color,accent:Color,modifier:Modifier=Modifier,small:Boolean=false){
    Column(modifier){
        Row(verticalAlignment=Alignment.CenterVertically){
            RadioIcon(if(HayRadioMini.muted)Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                if(HayRadioMini.muted)"Sesi aç" else "Sessize al",ink,accent,selected=HayRadioMini.muted,
                small=small,onClick=HayRadioMini::toggleMute)
            val output=HayRadioMiniPolicy.effectiveVolume(HayRadioMini.volume,HayRadioMini.muted,HayRadioMini.night,1f)
            HayTvSlider(value=HayRadioMini.volume,onValueChange={HayRadioMini.changeVolume(it)},modifier=Modifier.weight(1f).semantics{contentDescription="Radyo ses düzeyi"},
                colors=SliderDefaults.colors(thumbColor=accent,activeTrackColor=accent,inactiveTrackColor=ink.copy(alpha=.20f)))
            if(!small)Text("%${(output*100).toInt()}",color=ink,fontSize=11.sp)
        }
        if(small&&HayRadioMini.night)Text("Gece • ≤ %25",color=ink,fontSize=10.sp,maxLines=1)
    }
}

/** Measured session-local amplitude after opt-in; otherwise a static decorative playback indicator. */
@Composable private fun RadioActivityIndicator(active:Boolean,measuredLevel:Float,accent:Color,modifier:Modifier=Modifier){
    val measured=measuredLevel>=0f&&active
    val amount=if(active){if(measured)measuredLevel else .48f}else 0f
    Column(modifier,horizontalAlignment=Alignment.CenterHorizontally){
        Canvas(Modifier.weight(1f).fillMaxWidth()){
            val count=27
            val spacing=size.width/count
            for(i in 0 until count){
                val envelope=.23f+.77f*(1f-kotlin.math.abs(i-count/2f)/(count/2f))
                val pattern=.4f+.6f*((i*7)%11)/10f
                val height=(size.height*(.12f+amount*.84f*envelope*pattern)).coerceAtLeast(2.dp.toPx())
                val width=(spacing*.52f).coerceAtLeast(1f)
                drawRoundRect(accent.copy(alpha=if(active).75f+.25f*pattern else .30f),
                    topLeft=Offset(spacing*i+(spacing-width)/2f,(size.height-height)/2f),
                    size=Size(width,height),cornerRadius=CornerRadius(width/2f,width/2f))
            }
        }
        if(measured)Text("Ses düzeyi",color=accent,fontSize=9.sp,maxLines=1)
    }
}
