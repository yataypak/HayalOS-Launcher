package com.hayalos.launcher

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable private fun DetailButton(
    label:String,
    icon:ImageVector,
    modifier:Modifier=Modifier,
    selected:Boolean=false,
    primary:Boolean=false,
    focusKey:String="",
    contentId:String="",
    focusIndex:Int=-1,
    action:()->Unit
){
    val theme=LocalTheme.current;val accent=theme.hues.a
    val name = when (focusKey) {
        "trailer_rewind" -> "10 saniye geri"
        "trailer_forward" -> "10 saniye ileri"
        "trailer_stop" -> "Fragmanı kapat"
        "trailer_toggle" -> if (label == "Oynat") "Fragmanı sürdür" else "Fragmanı duraklat"
        else -> label.ifBlank {
            when (focusKey) {
                "detail_favorite" -> if (selected) "Favorilerden çıkar" else "Favorilere ekle"
                "detail_watchlist" -> if (selected) "Listeden çıkar" else "İzleme listesine ekle"
                "detail_close" -> "Kapat"
                "detail_info" -> "İçerik bilgisi"
                else -> if (icon == Icons.Rounded.SwapHoriz) "Kaynak seç" else "Kaydet"
            }
        }
    }
    val ink = if (primary && accent.luminance() > .37f) Color.Black else if (primary) Color.White else homeInk(theme)
    FocusBox(
        modifier.heightIn(min=40.dp).then(if (name != label) Modifier.semantics { contentDescription = name } else Modifier),
        RoundedCornerShape(9.dp),
        bareSurface=true,
        scaleOnFocus=false,
        focusKey=focusKey.ifBlank{buildStableFocusKey("detail_btn",label,contentId)},
        contentId=contentId,
        focusIndex=focusIndex,
        onClick=action
    ){focused->
        Row(Modifier.fillMaxWidth().heightIn(min=40.dp).clip(RoundedCornerShape(9.dp))
            .background(if (primary) accent else accent.copy(alpha=if (focused) .28f else if (selected) .2f else .09f))
            .border(if(focused)2.dp else 1.dp,if (focused) homeInk(theme) else accent.copy(alpha=if(selected)1f else .32f),RoundedCornerShape(9.dp)).padding(horizontal=8.dp,vertical=6.dp),
            horizontalArrangement=Arrangement.Center,verticalAlignment=Alignment.CenterVertically){
            Icon(icon,null,tint=ink,modifier=Modifier.size(16.dp))
            if(label.isNotBlank()){Spacer(Modifier.width(5.dp));Text(label,color=ink,fontSize=12.sp,fontWeight=FontWeight.SemiBold,maxLines=2,overflow=TextOverflow.Ellipsis)}
        }
    }
}
@Composable private fun DetailTag(label:String,gold:Boolean=false){
    val accent=if(gold)Color(0xFFFFD255) else LocalTheme.current.hues.a
    Text(label,color=if(gold)accent else homeInk(LocalTheme.current),fontSize=11.sp,fontWeight=FontWeight.SemiBold,
        modifier=Modifier.clip(RoundedCornerShape(5.dp)).background(accent.copy(alpha=.12f)).border(1.dp,accent.copy(alpha=.48f),RoundedCornerShape(5.dp)).padding(horizontal=7.dp,vertical=3.dp))
}
@Composable private fun DetailSection(title:String){
    Text(title,color=homeInk(LocalTheme.current),fontSize=14.sp,fontWeight=FontWeight.Bold)
}
@Composable private fun DetailTrackLine(title:String,values:List<String>?,checked:Boolean){
    val theme=LocalTheme.current
    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(7.dp)){
        Text(title,color=homeMuted(theme),fontSize=11.sp,modifier=Modifier.width(91.dp))
        Row(Modifier.weight(1f).horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(5.dp)){
            if(values.isNullOrEmpty())Text(if(checked)"Akışta bildirilmedi" else "Oynatma sırasında belirlenir",fontSize=11.sp,color=homeMuted(theme))
            else values.distinct().forEach{DetailTag(detailTurkishLabel(it))}
        }
    }
}
private fun detailTurkishLabel(value:String):String {
    val normalized=value.trim().lowercase(Locale.ROOT)
    return when(normalized){
        "action" -> "Aksiyon"; "adventure" -> "Macera"; "drama" -> "Dram"; "comedy" -> "Komedi"
        "science fiction","sci-fi","sci fi" -> "Bilim Kurgu"; "fantasy" -> "Fantastik"; "thriller" -> "Gerilim"
        "horror" -> "Korku"; "romance" -> "Romantik"; "crime" -> "Suç"; "mystery" -> "Gizem"
        "documentary" -> "Belgesel"; "animation" -> "Animasyon"; "family" -> "Aile"; "history" -> "Tarih"
        "war" -> "Savaş"; "western" -> "Vahşi Batı"; "biography" -> "Biyografi"; "music" -> "Müzik"
        "sport","sports" -> "Spor"; "reality" -> "Gerçek Yaşam"; "talk show" -> "Sohbet Programı"
        "prerelease" -> "Ön gösterim"; "subscription","flatrate" -> "Abonelik"; "rent" -> "Kiralama"; "buy" -> "Satın alma"; "free" -> "Ücretsiz"; "ads" -> "Reklamlı"
        else -> value.replace(Regex("""(?i)\bmin\b"""), "dk")
    }
}

private fun detailSourceKey(m:MosaicMediaEntry)=listOf(m.sourceId,m.sourceItemId.ifBlank{m.id},m.packageName,m.intentUri).joinToString("|")

@Composable internal fun HayalMediaDetailDialog(media:MosaicMediaEntry,onDismiss:()->Unit,onPlay:(MosaicMediaEntry)->Unit){
    val ctx=LocalContext.current;val theme=LocalTheme.current;val accent=theme.hues.a
    val live=media.kind=="live";val isSeries=media.kind=="series"
    val mainFocus=remember(media.id){FocusRequester()}
    val headerFocus=remember(media.id){FocusRequester()}
    val guideFocus=remember(media.id){FocusRequester()}
    val prefs=remember(ctx){ctx.getSharedPreferences("hayal_media_detail_lists",Context.MODE_PRIVATE)}
    var token by remember{mutableStateOf(HayalMediaDetailMetadata.token(ctx))}
    var tokenDialog by remember{mutableStateOf(false)}
    var tokenInput by remember{mutableStateOf("")}
    var metadata by remember(media.id){mutableStateOf<DetailMetadata?>(null)}
    var lookupDone by remember(media.id){mutableStateOf(false)}
    var extraActors by remember(media.id){mutableStateOf<List<DetailActor>>(emptyList())}
    var extraProviders by remember(media.id){mutableStateOf<List<DetailProvider>>(emptyList())}
    var actorImagesLoading by remember(media.id){mutableStateOf(false)}
    var trailerId by remember(media.id){mutableStateOf("")}
    var trailerLanguage by remember(media.id){mutableStateOf("")}
    var trailerPlaying by remember(media.id){mutableStateOf(false)}
    var trailerError by remember(media.id){mutableStateOf("")}
    var trailerReady by remember(media.id,trailerId){mutableStateOf(false)}
    var trailerLoading by remember(media.id,trailerId){mutableStateOf(false)}
    var trailerRetryNonce by remember(media.id,trailerId){mutableIntStateOf(0)}
    var trailerFullscreen by remember(media.id){mutableStateOf(false)}
    var trailerSecond by remember(media.id,trailerId){mutableFloatStateOf(0f)}
    var trailerMuted by remember(media.id){mutableStateOf(false)}
    var trailerRunning by remember(media.id,trailerId){mutableStateOf(false)}
    val trailerFocus=remember(media.id){FocusRequester()}
    var trailerPlayer by remember(media.id){mutableStateOf<com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer?>(null)}
    var translatedSynopsis by remember(media.id){mutableStateOf("")}
    var discoveredVideos by remember(media.id){mutableStateOf<List<DetailYouTube>>(emptyList())}
    var discoveryRevision by remember{mutableIntStateOf(0)}
    var discoveryLoading by remember(media.id){mutableStateOf(false)}
    var youtubeSettings by remember{mutableStateOf(false)}
    var youtubeKey by remember{mutableStateOf(HayalDetailDiscovery.apiKey(ctx))}
    var youtubeChannels by remember{mutableStateOf(HayalDetailDiscovery.trustedChannels(ctx))}
    var showEpisodes by remember(media.id){mutableStateOf(false)}
    var season by remember(media.id){mutableIntStateOf(1)}
    var showCast by remember(media.id){mutableStateOf(false)}
    var synopsis by remember(media.id){mutableStateOf(false)}
    var sources by remember(media.id){mutableStateOf(listOf(media))}
    var chosen by remember(media.id){mutableStateOf(media)}
    var channel by remember(media.id){mutableStateOf<IptvEntry?>(null)}
    var guide by remember(media.id){mutableStateOf<List<IptvProgram>>(emptyList())}
    var epgLoading by remember(media.id){mutableStateOf(false)}
    var now by remember{mutableLongStateOf(System.currentTimeMillis())}
    var day by remember(media.id){mutableIntStateOf(0)}
    var program by remember(media.id){mutableStateOf<IptvProgram?>(null)}
    var sourceDialog by remember{mutableStateOf(false)}
    var infoDialog by remember{mutableStateOf(false)}
    val listKey=media.kind+"|"+media.id
    var favorite by remember(media.id){mutableStateOf(if(live)IptvVault.isFavorite(IptvVault.favorites(ctx),media.sourceItemId.ifBlank{media.id},media.sourceId) else prefs.getBoolean("fav."+listKey,false))}
    var watchlist by remember(media.id){mutableStateOf(prefs.getBoolean("watch."+listKey,false))}
    fun toggleFavorite(){
        favorite=!favorite
        if(live)IptvVault.toggleFavorite(ctx,media.sourceItemId.ifBlank{media.id},media.sourceId)
        else prefs.edit().putBoolean("fav."+listKey,favorite).apply()
    }
    LaunchedEffect(media.id,token){
        if(!live&&media.kind in setOf("movie","series")){
            lookupDone=false
            metadata=HayalMediaDetailMetadata.load(media.kind,media.title,media.releaseYear,media.imdbId.ifBlank{media.sourceItemId.ifBlank{media.id}},token)
            lookupDone=true
            val preferred=metadata?.trailer.orEmpty()
            val preferredLanguage=metadata?.trailerLanguage.orEmpty()
            if (!trailerPlaying && preferred.isNotBlank()) {
                trailerId=preferred
                trailerLanguage=preferredLanguage
            }
        }
    }
    LaunchedEffect(media.id,metadata?.imdb,metadata?.cast){
        val details=metadata?:return@LaunchedEffect
        actorImagesLoading=true
        try{extraActors=HayalMediaDetailMetadata.fillActorImages(details.imdb,details.cast)}finally{actorImagesLoading=false}
    }
    LaunchedEffect(media.id,metadata?.imdb){
        val imdb=metadata?.imdb.orEmpty().ifBlank{HayalMediaDetailMetadata.imdbId(media.imdbId)}
        extraProviders=HayalMediaDetailMetadata.watchHub(media.kind,imdb)
    }
    LaunchedEffect(media.id,metadata?.description,metadata?.synopsisLanguage){
        translatedSynopsis=""
        val details=metadata?:return@LaunchedEffect
        if(details.synopsisLanguage!="tr"&&details.description.isNotBlank())translatedSynopsis=HayalDetailDiscovery.turkishSynopsis(ctx,details.description,details.synopsisLanguage)
    }
    LaunchedEffect(media.id,metadata?.imdb,metadata?.trailer,metadata?.originalTitle,metadata?.turkishTitle,lookupDone,discoveryRevision){
        if(live || !lookupDone)return@LaunchedEffect
        discoveryLoading=true
        try{
            val found=HayalDetailDiscovery.youtube(ctx,metadata?.turkishTitle.orEmpty().ifBlank{media.title},metadata?.originalTitle.orEmpty(),metadata?.year.orEmpty().ifBlank{media.releaseYear},media.kind)
            discoveredVideos=found
            val trailer=found.firstOrNull{!it.fullMovie&&it.language.startsWith("tr")}?:found.firstOrNull{!it.fullMovie}
            if(!trailerPlaying&&trailer!=null&&metadata?.officialTrailers.isNullOrEmpty()&&(trailerLanguage!="tr"||trailerId.isBlank())){trailerPlaying=false;trailerId=trailer.id;trailerLanguage=trailer.language}
        }finally{discoveryLoading=false}
    }
    var catalogScanning by remember(media.id){mutableStateOf(false)}
    var catalogScanRevision by remember(media.id){mutableIntStateOf(0)}
    LaunchedEffect(media.id,metadata?.imdb,metadata?.originalTitle,metadata?.turkishTitle,catalogScanRevision){
        val imdb=metadata?.imdb.orEmpty().ifBlank{HayalMediaDetailMetadata.imdbId(media.imdbId)}
        val titles=listOf(media.title,metadata?.originalTitle.orEmpty(),metadata?.turkishTitle.orEmpty()).filter{it.isNotBlank()}
        val year=metadata?.year.orEmpty().ifBlank{media.releaseYear}
        suspend fun scan()=withContext(Dispatchers.IO){
            HayTvHomeIndex.get(ctx).matchDetails(media.kind,titles,year,imdb).map{item->
                media.copy(id=item.id,title=item.title,sourceId=item.sourceId,sourceItemId=item.id,sourceName=item.sourceName,subtitle=item.group,artwork=item.logo,
                    description=item.description,genres=item.genre,rating=item.rating,releaseYear=item.releaseYear,imdbId=item.imdbId,cast=item.cast,
                    packageName="",intentUri="",streamUrl="")
            }
        }
        val initial=if(media.sourceId.isNotBlank()&&media.sourceId!="builtin-stremio-cinemeta"&&media.sourceItemId.isNotBlank())listOf(media)
            else if(media.intentUri.isNotBlank()||media.packageName.isNotBlank())listOf(media.copy(sourceId="",sourceItemId="")) else emptyList()
        fun show(matches:List<MosaicMediaEntry>){
            sources=(initial+matches).distinctBy(::detailSourceKey).ifEmpty{listOf(media)}
            if(sources.none{detailSourceKey(it)==detailSourceKey(chosen)})chosen=sources.first()
        }
        val local=scan();show(local)
        if(!live&&(local.isEmpty()||catalogScanRevision>0)){
            catalogScanning=true
            try{
                kotlinx.coroutines.withTimeoutOrNull(35000L){IptvHomeContentRepository.refreshCatalogsIfStale(ctx)}
                show(scan())
            }finally{catalogScanning=false}
        }
    }
    LaunchedEffect(chosen.sourceId,chosen.sourceItemId,live){
        channel=null;guide=emptyList()
        if(!live||chosen.sourceId.isBlank())return@LaunchedEffect
        epgLoading=true
        try{
            val loaded=withContext(Dispatchers.IO){
                val source=(HAYALOS_BUILTIN_IPTV_SOURCES+IptvVault.load(ctx)).distinctBy{it.id}.firstOrNull{it.id==chosen.sourceId}
                    ?:return@withContext null
                val entry=runCatching{loadHayTvEntries(ctx,source,preferCache=true)}.getOrDefault(emptyList()).firstOrNull{it.id==chosen.sourceItemId}
                val data=runCatching{loadHayTvEpg(source)}.getOrDefault(emptyList())
                entry to data
            }
            channel=loaded?.first;guide=loaded?.second.orEmpty()
        }finally{epgLoading=false}
    }
    LaunchedEffect(live){if(live)while(true){now=System.currentTimeMillis();delay(15000)}}
    LaunchedEffect(media.id){withFrameNanos{};runCatching{mainFocus.requestFocus()}}
    val keys=listOf(channel?.epgId.orEmpty(),channel?.id.orEmpty(),chosen.sourceItemId,chosen.title).filter{it.isNotBlank()}.map{HayalMediaDetailMetadata.normalized(it)}.toSet()
    val matched=guide.filter{HayalMediaDetailMetadata.normalized(it.channelId) in keys&&(it.sourceId.isBlank()||it.sourceId==chosen.sourceId)}.sortedBy{it.startMillis}.distinctBy{it.startMillis to it.title}
    val current=matched.firstOrNull{it.startMillis<=now&&it.endMillis>now}
    val next=matched.firstOrNull{it.startMillis>now}
    val timeFormat=remember{SimpleDateFormat("HH:mm",Locale("tr","TR"))}
    val dateFormat=remember{SimpleDateFormat("dd MMM HH:mm",Locale("tr","TR"))}
    var tracks by remember(chosen.sourceId,chosen.sourceItemId){mutableStateOf(HayTvStreamLanguageCache.read(ctx,chosen.sourceId,chosen.sourceItemId.ifBlank{chosen.id}))}
    var trackChecking by remember(chosen.sourceId,chosen.sourceItemId){mutableStateOf(false)}
    var trackAttempted by remember(chosen.sourceId,chosen.sourceItemId){mutableStateOf(false)}
    var trackRevision by remember(chosen.sourceId,chosen.sourceItemId){mutableIntStateOf(0)}
    LaunchedEffect(chosen.sourceId,chosen.sourceItemId,trackRevision){
        if(!live&&chosen.kind=="movie"&&chosen.sourceId.isNotBlank()&&chosen.sourceId!="builtin-stremio-cinemeta"&&(tracks==null||trackRevision>0)){
            trackChecking=true
            try{
                val found=HayalDetailDiscovery.probeTracks(ctx,chosen.sourceId,chosen.sourceItemId.ifBlank{chosen.id})
                if(found!=null)tracks=found
            }catch(c:kotlinx.coroutines.CancellationException){throw c}catch(_:Exception){}
            finally{trackChecking=false;trackAttempted=true}
        }
    }
    val title=media.title
    val poster=metadata?.poster.orEmpty().ifBlank{media.artwork.ifBlank{chosen.artwork}}
    val actors=extraActors.ifEmpty{metadata?.cast.orEmpty()}.ifEmpty{media.cast.split(',').map{it.trim()}.filter{it.isNotBlank()}.map{DetailActor(it)}}
    val description=translatedSynopsis.ifBlank{metadata?.description.orEmpty().ifBlank{media.description.ifBlank{chosen.description}}}
    fun play(){onDismiss();onPlay(chosen)}
    fun playYouTube(v:DetailYouTube){HayalDetailDiscovery.requestPlayback(v.id,v.title);onDismiss();onPlay(media.copy(sourceId="",sourceItemId="",streamUrl="https://www.youtube.com/watch?v="+v.id,packageName="",intentUri="",sourceName="YouTube"))}
    fun openUrl(url:String){runCatching{ctx.startActivity(Intent(Intent.ACTION_VIEW,Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))}.onFailure{android.widget.Toast.makeText(ctx,"Bağlantı açılamadı",android.widget.Toast.LENGTH_SHORT).show()}}
    // Watch every buffering interval, including stalls after a successful start.
    LaunchedEffect(trailerPlaying, trailerId, trailerRetryNonce, trailerFullscreen, trailerLoading, trailerRunning) {
        if (!trailerPlaying || trailerError.isNotBlank() || (!trailerLoading && trailerReady && !trailerRunning)) return@LaunchedEffect
        do {
            val before = trailerSecond
            delay(HayalTrailerSupport.DEFAULT_TIMEOUT_MS)
            if (trailerLoading || !trailerReady || (trailerRunning && trailerSecond == before)) {
                trailerLoading = false
                trailerError = "TIMEOUT"
                break
            }
        } while (trailerRunning)
    }
    fun stopTrailer() {
        trailerPlayer?.pause()
        trailerPlayer=null
        trailerPlaying=false
        trailerRunning=false
        trailerReady=false
        trailerLoading=false
        trailerFullscreen=false
        trailerSecond=0f
        trailerError=""
    }
    fun startTrailer() {
        if (trailerError.isNotBlank() && !HayalTrailerSupport.canRetryInline(trailerError)) {
            HayalTrailerSupport.watchUrl(trailerId)?.let(::openUrl)
            return
        }
        if (!trailerPlaying || trailerError.isNotBlank()) {
            trailerError=""
            trailerReady=false
            trailerLoading=true
            trailerRetryNonce++
            trailerPlaying=true
        } else trailerPlayer?.play()
        trailerFocus.safeRequest()
    }
    @Composable fun trailerControls(fullscreen: Boolean) {
        val player = trailerPlayer
        @OptIn(ExperimentalLayoutApi::class)
        FlowRow(Modifier.fillMaxWidth().focusGroup(),horizontalArrangement=Arrangement.spacedBy(6.dp),verticalArrangement=Arrangement.spacedBy(4.dp)) {
            if (player != null) {
                DetailButton(if(trailerRunning)"Duraklat" else "Oynat", if(trailerRunning)Icons.Rounded.Pause else Icons.Rounded.PlayArrow,Modifier.width(106.dp),focusKey="trailer_toggle") {
                    if(trailerRunning)player.pause() else player.play()
                }
                DetailButton("10 sn",Icons.Rounded.Replay10,Modifier.width(80.dp),focusKey="trailer_rewind") { player.seekTo((trailerSecond-10f).coerceAtLeast(0f)) }
                DetailButton("10 sn",Icons.Rounded.Forward10,Modifier.width(80.dp),focusKey="trailer_forward") { player.seekTo(trailerSecond+10f) }
                DetailButton(if(trailerMuted)"Sesi aç" else "Sessiz", if(trailerMuted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,Modifier.width(100.dp)) {
                    trailerMuted=!trailerMuted
                    if(trailerMuted)player.mute() else player.unMute()
                }
                if(!fullscreen)DetailButton("Tam ekran",Icons.Rounded.Fullscreen,Modifier.width(116.dp)){trailerFullscreen=true}
            }
            DetailButton("Kapat",Icons.Rounded.Close,Modifier.width(90.dp),focusKey="trailer_stop"){stopTrailer();mainFocus.safeRequest()}
        }
    }
    @Composable fun trailerSurface(modifier:Modifier,fullscreen:Boolean){
        val initialSecond=remember(trailerId,fullscreen,trailerRetryNonce){trailerSecond}
        val initialPlay=remember(trailerId,fullscreen,trailerRetryNonce){true}
        val validId=remember(trailerId){HayalTrailerSupport.isValidVideoId(trailerId)}
        FocusBox(modifier,RoundedCornerShape(9.dp),bareSurface=true,scaleOnFocus=false,focusKey="trailer_surface_${trailerId}_${fullscreen}",contentId=trailerId,onClick={
            if(!validId){trailerError="INVALID_VIDEO_ID";return@FocusBox}
            if(!trailerPlaying){trailerPlaying=true;trailerLoading=true;trailerReady=false;trailerError=""}
            else if(trailerError.isNotBlank()){
                if(HayalTrailerSupport.canRetryInline(trailerError)){trailerError="";trailerReady=false;trailerLoading=true;trailerRetryNonce++}
                else HayalTrailerSupport.watchUrl(trailerId)?.let(::openUrl)
            }
            else if(trailerRunning)trailerPlayer?.pause() else trailerPlayer?.play()
        },onLongClick={if(trailerPlaying&&trailerError.isBlank()){trailerFullscreen=!fullscreen}}){focused->
            Box(Modifier.fillMaxSize().clip(RoundedCornerShape(9.dp)).background(Color.Black).border(if(focused)2.dp else 1.dp,if(focused)accent else Color.Transparent,RoundedCornerShape(9.dp)),contentAlignment=Alignment.Center){
                if(trailerPlaying&&trailerError.isBlank()&&validId){
                    key(trailerId,fullscreen,trailerRetryNonce){
                        YouTubeStreamSurface(
                            videoId=trailerId,
                            autoPlay=initialPlay,
                            onPlayerReady={trailerReady=true;trailerPlayer=it;if(trailerMuted)it.mute()},
                            onPlayerError={trailerLoading=false;trailerReady=false;trailerError=it},
                            onTap={},
                            onPlayingChanged={playing->trailerRunning=playing;if(playing){trailerLoading=false;trailerError=""}},
                            onCurrentSecond={trailerSecond=it},
                            embeddedTrailer=true,
                            startSecond=initialSecond,
                            onFullscreenRequest={trailerFullscreen=!fullscreen},
                            onLoadingChanged={trailerLoading=it},
                            onPlayerReleased={if(fullscreen==trailerFullscreen){trailerPlayer=null;trailerReady=false;trailerRunning=false}}
                        )
                    }

                }else{
                    AsyncImage("https://i.ytimg.com/vi/"+trailerId+"/hqdefault.jpg","Fragman",Modifier.fillMaxSize(),contentScale=ContentScale.Fit)
                    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha=.38f)),contentAlignment=Alignment.Center){
                        Column(horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(4.dp)){
                            Icon(if(trailerError.isBlank())Icons.Rounded.PlayArrow else Icons.Rounded.Refresh,"Fragmanı oynat",tint=Color.White,modifier=Modifier.size(38.dp))
                            if(trailerError.isNotBlank())Text(if(HayalTrailerSupport.canRetryInline(trailerError))"Tekrar dene" else "YouTube'da aç",color=Color.White,fontSize=10.sp,fontWeight=FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
    @Composable fun sourceCards(){
        DetailSection("İzleme kaynakları ("+sources.size+")")
        if(!live)DetailButton(if(catalogScanning)"Kaynaklar taranıyor…" else "Kaynakları yeniden tara",Icons.Rounded.Refresh,Modifier.width(190.dp),focusKey="detail_rescan"){if(!catalogScanning)catalogScanRevision++}
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).focusGroup(),horizontalArrangement=Arrangement.spacedBy(8.dp)){
            sources.forEachIndexed{srcIdx,item->
                val active=detailSourceKey(item)==detailSourceKey(chosen)
                DetailButton(detailTurkishLabel(item.sourceName.ifBlank{item.subtitle.ifBlank{"Kaynak"}}),if(active)Icons.Rounded.CheckCircle else Icons.Rounded.PlayArrow,Modifier.width(156.dp),selected=active,focusKey="detail_source_${srcIdx}",contentId=detailSourceKey(item),focusIndex=srcIdx){chosen=item}
            }
        }
    }
    @Composable fun actorCards(all:Boolean){
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).focusGroup(),horizontalArrangement=Arrangement.spacedBy(8.dp)){
            actors.take(if(all)50 else 12).forEachIndexed{actorIdx,actor->
                FocusBox(Modifier.width(166.dp).height(66.dp),RoundedCornerShape(9.dp),bareSurface=true,scaleOnFocus=false,focusKey="detail_actor_${actorIdx}",contentId=actor.name,focusIndex=actorIdx,onClick={showCast=true}){focused->
                Row(Modifier.fillMaxSize().clip(RoundedCornerShape(9.dp)).background(accent.copy(alpha=if(focused).25f else .10f)).border(if(focused)2.dp else 1.dp,accent.copy(alpha=if(focused)1f else .25f),RoundedCornerShape(9.dp)).padding(5.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(7.dp)){
                    Box(Modifier.width(43.dp).fillMaxHeight().clip(RoundedCornerShape(6.dp)).background(Color.Black.copy(alpha=.35f)),contentAlignment=Alignment.Center){
                        if(actor.image.isNotBlank())AsyncImage(actor.image,actor.name,Modifier.fillMaxSize(),contentScale=ContentScale.Fit) else Icon(Icons.Rounded.Person,null,tint=homeMuted(theme))
                    }
                    Column(Modifier.weight(1f)){Text(actor.name,color=homeInk(theme),fontSize=12.sp,fontWeight=FontWeight.Bold,maxLines=2,overflow=TextOverflow.Ellipsis);if(actor.role.isNotBlank())Text(actor.role,color=homeMuted(theme),fontSize=10.sp,maxLines=2,overflow=TextOverflow.Ellipsis)}
                }
                }
            }
        }
    }
    val detailSectionId="media_detail_${media.id}"
    DisposableEffect(media.id){
        onDispose{
            runCatching{trailerPlayer?.pause()}
            trailerPlayer=null
            trailerRunning=false
            trailerPlaying=false
        }
    }
    Dialog(onDismissRequest={
        if(trailerFullscreen){trailerFullscreen=false}else{runCatching{trailerPlayer?.pause()};onDismiss()}
    },properties=DialogProperties(usePlatformDefaultWidth=false)){
        androidx.activity.compose.BackHandler(enabled=trailerFullscreen){trailerFullscreen=false}
        HayalDialogFocusGuard(dialogId=detailSectionId,firstFocusRequester=mainFocus)
        CompositionLocalProvider(LocalFocusSection provides detailSectionId){
        BoxWithConstraints(Modifier.widthIn(max=1120.dp).fillMaxWidth(.96f).fillMaxHeight(.94f).clip(RoundedCornerShape(18.dp)).background(homeBackgroundBrush(theme)).border(1.dp,accent.copy(alpha=.36f),RoundedCornerShape(18.dp))){
            val wide=maxWidth>=610.dp
            val posterWidth=if(wide) minOf(maxWidth*.22f,maxHeight*.38f).coerceIn(104.dp,182.dp) else (maxWidth*.26f).coerceIn(72.dp,116.dp)
            if(!live&&metadata?.backdrop?.isNotBlank()==true){
                AsyncImage(metadata?.backdrop,null,Modifier.fillMaxWidth().height(maxHeight*.46f),contentScale=ContentScale.Crop)
                val veil = if(theme.light)Color(0xFFF4F7FA) else Color(0xFF091524)
                Box(Modifier.fillMaxWidth().height(maxHeight*.47f).background(Brush.verticalGradient(listOf(veil.copy(.53f),veil.copy(.92f),veil))))
            }
            Column(Modifier.fillMaxSize().padding(horizontal=if(wide)20.dp else 12.dp,vertical=12.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(6.dp)){
                    Text(if(live)"CANLI TV" else if(isSeries)"DİZİ" else "FİLM",color=homeInk(theme),fontSize=14.sp,fontWeight=FontWeight.Bold,modifier=Modifier.weight(1f),maxLines=1)
                    DetailButton(if(!wide)"" else if(favorite)"Favoride" else "Favori",if(favorite)Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,Modifier.width(if(wide)96.dp else 38.dp).focusRequester(headerFocus),selected=favorite,focusKey="detail_favorite",contentId=media.id){toggleFavorite()}
                    if(!live)DetailButton(if(!wide)"" else if(watchlist)"Listede" else "İzleme listesi",Icons.Rounded.Bookmark,Modifier.width(if(wide)112.dp else 38.dp),selected=watchlist,focusKey="detail_watchlist",contentId=media.id){watchlist=!watchlist;prefs.edit().putBoolean("watch."+listKey,watchlist).apply()}
                    DetailButton("",Icons.Rounded.Info,Modifier.width(38.dp),focusKey="detail_info",contentId=media.id){infoDialog=true}
                    DetailButton("",Icons.Rounded.Close,Modifier.width(38.dp),focusKey="detail_close",contentId=media.id){onDismiss()}
                }
                if(live){
                    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
                        Box(Modifier.size(66.dp).clip(RoundedCornerShape(10.dp)).background(accent.copy(alpha=.12f)).border(1.dp,accent.copy(alpha=.6f),RoundedCornerShape(10.dp)).padding(5.dp),contentAlignment=Alignment.Center){
                            if(poster.isNotBlank())AsyncImage(poster,title,Modifier.fillMaxSize(),contentScale=ContentScale.Fit)else Icon(Icons.Rounded.LiveTv,null,tint=accent)
                        }
                        Column(Modifier.weight(1f)){Text(title,color=homeInk(theme),fontSize=20.sp,fontWeight=FontWeight.Black,maxLines=2);Text(chosen.sourceName.ifBlank{chosen.subtitle},color=homeMuted(theme),fontSize=12.sp,maxLines=1)}
                        if(wide)DetailButton("EPG",Icons.Rounded.DateRange,Modifier.width(68.dp),focusKey="detail_epg_jump"){guideFocus.safeRequest()}
                        DetailButton(if(wide)"Kaynak" else "",Icons.Rounded.SwapHoriz,Modifier.width(if(wide)94.dp else 37.dp)){sourceDialog=true}
                        DetailButton(if(wide)"Kaydet" else "",Icons.Rounded.FiberManualRecord,Modifier.width(if(wide)90.dp else 37.dp)){
                            if(chosen.sourceId.isNotBlank()&&chosen.sourceItemId.isNotBlank()){
                                ctx.getSharedPreferences("hayal_detail_record",Context.MODE_PRIVATE).edit().putString("source",chosen.sourceId).putString("item",chosen.sourceItemId).putLong("at",System.currentTimeMillis()).apply()
                                play()
                            }
                        }
                    }
                    @Composable fun currentPanel(mod:Modifier){
                        Column(mod.clip(RoundedCornerShape(12.dp)).background(accent.copy(alpha=.075f)).border(1.dp,accent.copy(alpha=.32f),RoundedCornerShape(12.dp)).padding(10.dp).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(9.dp)){
                            DetailTag(if(current!=null)"● Şimdi yayında" else "Yayın bilgisi")
                            Text(current?.title?:"Şu an için EPG kaydı yok",color=homeInk(theme),fontSize=20.sp,fontWeight=FontWeight.Bold)
                            current?.let{p->
                                val progress=((now-p.startMillis).toFloat()/(p.endMillis-p.startMillis).coerceAtLeast(1)).coerceIn(0f,1f)
                                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){Text(timeFormat.format(Date(p.startMillis)),fontSize=11.sp,color=homeInk(theme));LinearProgressIndicator(progress={progress},modifier=Modifier.weight(1f),color=accent);Text(timeFormat.format(Date(p.endMillis)),fontSize=11.sp,color=homeInk(theme))}
                            }
                            current?.category?.takeIf{it.isNotBlank()}?.let{DetailTag(it)}
                            current?.description?.takeIf{it.isNotBlank()}?.let{Text(it,color=homeInk(theme),fontSize=13.sp,lineHeight=18.sp)}
                            Text("Sonraki: "+(next?.title?:"Bilinmiyor"),color=homeMuted(theme),fontSize=12.sp)
                            DetailTrackLine("Ses",tracks?.audio,tracks?.checked==true)
                            DetailTrackLine("Altyazı",tracks?.subtitles,tracks?.checked==true)
                            Text("Kaynak: "+chosen.sourceName.ifBlank{chosen.subtitle},color=homeMuted(theme),fontSize=11.sp)
                            DetailButton("İzle",Icons.Rounded.PlayArrow,Modifier.fillMaxWidth().focusRequester(mainFocus),primary=true){play()}
                        }
                    }
                    @Composable fun guidePanel(mod:Modifier){
                        Column(mod.clip(RoundedCornerShape(12.dp)).background(accent.copy(alpha=.07f)).border(1.dp,accent.copy(alpha=.3f),RoundedCornerShape(12.dp)).padding(8.dp),verticalArrangement=Arrangement.spacedBy(5.dp)){
                            Row(verticalAlignment=Alignment.CenterVertically){Text("Yayın akışı (EPG)",color=homeInk(theme),fontSize=15.sp,fontWeight=FontWeight.Bold,modifier=Modifier.weight(1f));DetailButton(if(day==0)"Bugün" else "Yarın",Icons.Rounded.DateRange,Modifier.width(92.dp).focusRequester(guideFocus)){day=1-day}}
                            val cal=java.util.Calendar.getInstance().apply{timeInMillis=now;set(java.util.Calendar.HOUR_OF_DAY,0);set(java.util.Calendar.MINUTE,0);set(java.util.Calendar.SECOND,0);set(java.util.Calendar.MILLISECOND,0);add(java.util.Calendar.DATE,day)}
                            val from=cal.timeInMillis;cal.add(java.util.Calendar.DATE,1);val until=cal.timeInMillis
                            val rows=matched.filter{it.endMillis>maxOf(from,now)&&it.startMillis<until}
                            if(epgLoading)Text("Yayın akışı yükleniyor…",color=homeMuted(theme),fontSize=12.sp)
                            else if(rows.isEmpty())Text("Bu kaynakta bu gün için yayın akışı bulunamadı.",color=homeMuted(theme),fontSize=12.sp)
                            Column(Modifier.weight(1f,false).verticalScroll(rememberScrollState()).focusGroup(),verticalArrangement=Arrangement.spacedBy(4.dp)){
                                rows.take(100).forEachIndexed{epgIdx,p->
                                    FocusBox(Modifier.fillMaxWidth().heightIn(min=32.dp),RoundedCornerShape(6.dp),bareSurface=true,scaleOnFocus=false,focusKey="detail_epg_${p.startMillis}",contentId="${p.startMillis}|${p.title}",focusIndex=epgIdx,onClick={program=p}){focused->
                                        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)).background(accent.copy(alpha=if(focused).35f else if(p==current).2f else .04f)).border(if(focused)2.dp else 0.dp,accent,RoundedCornerShape(6.dp)).padding(7.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(7.dp)){
                                            Text(timeFormat.format(Date(p.startMillis))+" – "+timeFormat.format(Date(p.endMillis)),color=homeMuted(theme),fontSize=11.sp,modifier=Modifier.width(91.dp))
                                            if(p==current||p==next)DetailTag(if(p==current)"Şimdi" else "Sonraki")
                                            Text(p.title,color=homeInk(theme),fontSize=12.sp,modifier=Modifier.weight(1f),maxLines=2)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    if(wide)Row(Modifier.weight(1f).fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(10.dp)){currentPanel(Modifier.weight(.95f).fillMaxHeight());guidePanel(Modifier.weight(1.05f).fillMaxHeight())}
                    else Column(Modifier.weight(1f).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(7.dp)){currentPanel(Modifier.fillMaxWidth().heightIn(max=340.dp));guidePanel(Modifier.fillMaxWidth().height(340.dp))}
                }else{
                    Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(8.dp)){
                        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(12.dp),verticalAlignment=Alignment.Top){
                            Box(Modifier.width(posterWidth).aspectRatio(2f/3f).clip(RoundedCornerShape(12.dp)).background(Color.Black.copy(alpha=.45f)).border(1.dp,accent.copy(alpha=.65f),RoundedCornerShape(12.dp)),contentAlignment=Alignment.Center){
                                if(poster.isNotBlank())AsyncImage(poster,title,Modifier.fillMaxSize(),contentScale=ContentScale.Fit)else Icon(Icons.Rounded.Movie,null,tint=accent,modifier=Modifier.size(40.dp))
                            }
                            Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(7.dp)){
                                Text(title,color=homeInk(theme),fontSize=if(wide)26.sp else 19.sp,fontWeight=FontWeight.Black,maxLines=3)
                                val originalTitle=metadata?.originalTitle.orEmpty()
                                if(originalTitle.isNotBlank()&&HayalMediaDetailMetadata.normalized(originalTitle)!=HayalMediaDetailMetadata.normalized(title)){
                                    Text("Orijinal ad: $originalTitle",color=homeMuted(theme),fontSize=11.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
                                }
                                @OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
                                FlowRow(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.spacedBy(5.dp), verticalArrangement=Arrangement.spacedBy(5.dp)){
                                    val rating=metadata?.rating.orEmpty()
                                    if(rating.isNotBlank())DetailTag("IMDb "+rating+"/10",true)
                                    else if(media.rating.isNotBlank())DetailTag("Kaynak puanı "+media.rating)
                                    listOf(metadata?.year.orEmpty().ifBlank{media.releaseYear},metadata?.runtime.orEmpty()).filter{it.isNotBlank()}.forEach{DetailTag(it)}
                                    metadata?.genres.orEmpty().ifEmpty{media.genres.split(',').filter{it.isNotBlank()}}.forEach{DetailTag(detailTurkishLabel(it))}
                                }
                                if(!isSeries&&metadata?.collectionFilms.orEmpty().isNotEmpty()){
                                    Text(metadata?.collectionName.orEmpty()+" • "+metadata?.collectionFilms.orEmpty().size+" film",color=homeMuted(theme),fontSize=11.sp)
                                }
                                if(isSeries){
                                    val episodes = metadata?.episodes.orEmpty()
                                    val seasons = episodes.map{it.season}.filter{it>0}.distinct().size
                                    Text(if(episodes.isEmpty()) "Sezon ve bölüm sayısı doğrulanamadı" else "$seasons sezon • ${episodes.size} katalog bölümü",color=homeMuted(theme),fontSize=11.sp)
                                }
                                if(wide)DetailSynopsis(description,lookupDone){synopsis=true}
                            }
                        }
                        val resume = remember(chosen.sourceId,chosen.sourceItemId) {
                            ctx.getSharedPreferences("haytv_player", Context.MODE_PRIVATE)
                                .getLong("resume_${chosen.sourceId}_${chosen.sourceItemId.ifBlank{chosen.id}}",0L)
                        }
                        val action = when {
                            chosen.intentUri.startsWith("https://www.justwatch.com/") -> "Yayın yerini ara"
                            resume > 15_000L -> "Devam et"
                            else -> "Oynat"
                        }
                        Row(Modifier.fillMaxWidth().focusGroup(),horizontalArrangement=Arrangement.spacedBy(6.dp)){
                            DetailButton(action,Icons.Rounded.PlayArrow,Modifier.weight(1.2f).focusRequester(mainFocus),primary=true,focusKey="detail_play",contentId=media.id){play()}
                            if(trailerId.isNotBlank())DetailButton("Fragman",Icons.Rounded.SmartDisplay,Modifier.weight(1f),focusKey="detail_trailer_play",contentId=trailerId){startTrailer()}
                            DetailButton(if(wide)"Kaynak" else "",Icons.Rounded.SwapHoriz,if(wide)Modifier.weight(1f) else Modifier.width(44.dp)){sourceDialog=true}
                            if(wide&&isSeries)DetailButton("Bölümler",Icons.Rounded.List,Modifier.weight(1f),focusKey="detail_episodes",contentId=media.id){showEpisodes=true}
                        }
                        if(!wide)DetailSynopsis(description,lookupDone){synopsis=true}
                        if(!wide&&isSeries)DetailButton("Sezon ve bölümler",Icons.Rounded.List,Modifier.fillMaxWidth(),focusKey="detail_episodes",contentId=media.id){showEpisodes=true}
                        if(trailerId.isBlank())Text(if(lookupDone&&!discoveryLoading)"YouTube fragmanı bulunamadı" else "Fragman aranıyor…",color=homeMuted(theme),fontSize=11.sp)
                        if(trailerId.isNotBlank()){
                            Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(6.dp)){
                                    DetailSection("Fragman • "+HayalTrailerSupport.languageDisplayTurkish(trailerLanguage))
                                    Text("OK: oynat / duraklat • Uzun OK: tam ekran",color=homeMuted(theme),fontSize=11.sp)
                                    if(trailerError.isNotBlank()){
                                        Text(HayalTrailerSupport.mapErrorTurkish(trailerError),color=Color(0xFFFFC982),fontSize=11.sp,lineHeight=15.sp)
                                        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp)){
                                            if(HayalTrailerSupport.canRetryInline(trailerError)){
                                                DetailButton("Tekrar dene",Icons.Rounded.Refresh,Modifier.weight(1f),focusKey="detail_trailer_retry",contentId=trailerId){
                                                    trailerError="";trailerReady=false;trailerLoading=true;trailerPlaying=true;trailerRetryNonce++
                                                }
                                            }
                                            DetailButton("YouTube'da aç",Icons.Rounded.SmartDisplay,Modifier.weight(1f),focusKey="detail_trailer_open_yt",contentId=trailerId){
                                                HayalTrailerSupport.watchUrl(trailerId)?.let(::openUrl)
                                            }
                                        }
                                    } else {
                                        DetailButton("YouTube'da aç",Icons.Rounded.OpenInNew,Modifier.width(156.dp),focusKey="detail_trailer_open_yt",contentId=trailerId){
                                            HayalTrailerSupport.watchUrl(trailerId)?.let(::openUrl)
                                        }
                                    }
                                if(!trailerFullscreen){
                                    trailerSurface(Modifier.widthIn(max=if(trailerPlaying)680.dp else 360.dp).fillMaxWidth().aspectRatio(16f/9f).focusRequester(trailerFocus),false)
                                    if (trailerLoading && !trailerRunning) {
                                        LinearProgressIndicator(Modifier.fillMaxWidth(), color = accent)
                                    }
                                    if(trailerPlaying)trailerControls(false)
                                }
                            }
                        }
                        val alternatives = metadata?.officialTrailers.orEmpty().filterNot { it.site=="YouTube" && it.id==trailerId }
                        if(alternatives.isNotEmpty()){
                            DetailSection("Diğer resmî videolar")
                            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).focusGroup(), horizontalArrangement=Arrangement.spacedBy(6.dp)){
                                alternatives.forEachIndexed { index, item ->
                                    DetailButton(item.site+" • "+HayalTrailerSupport.languageDisplayTurkish(item.language), Icons.Rounded.SmartDisplay,Modifier.width(168.dp),focusKey="official_$index"){
                                        stopTrailer()
                                        if(item.site=="Vimeo")openUrl("https://vimeo.com/"+item.id)
                                        else { trailerId=item.id;trailerLanguage=item.language;startTrailer() }
                                    }
                                }
                            }
                        }
                        sourceCards()
                        DetailTrackLine("Dil / ses",tracks?.audio,tracks?.checked==true)
                        DetailTrackLine("Altyazı",tracks?.subtitles,tracks?.checked==true)
                        if(trackChecking)Text("Seçili kaynağın ses ve altyazı izleri denetleniyor…",fontSize=11.sp,color=homeMuted(theme))
                        else if(trackAttempted&&tracks==null)Text("Dil izleri oynatıcıda kontrol edilecek.",fontSize=11.sp,color=homeMuted(theme))
                        metadata?.similar?.takeIf{it.isNotEmpty()}?.let { titles ->
                            DetailSection("Benzer içerikler • TMDB")
                            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).focusGroup(),horizontalArrangement=Arrangement.spacedBy(6.dp)){
                                titles.forEach { (name,url) -> DetailButton(name,Icons.Rounded.OpenInNew,Modifier.width(160.dp),contentId=url){openUrl(url)} }
                            }
                        }
                        if(!isSeries&&metadata?.collectionFilms.orEmpty().isNotEmpty()){
                            DetailSection("Film serisi")
                            metadata?.collectionFilms.orEmpty().forEachIndexed{index,name->Text((index+1).toString()+". "+name,color=homeInk(theme),fontSize=12.sp)}
                        }
                        val providers=(metadata?.providers.orEmpty()+extraProviders).groupBy{HayalMediaDetailMetadata.normalized(it.name)+"|"+it.access}.values.map{group->
                            val local=group.firstOrNull{it.regionVerified}?:group.first()
                            local.copy(url=local.url.ifBlank{group.firstOrNull{it.url.isNotBlank()}?.url.orEmpty()})
                        }
                        DetailSection("Nerede izlenir?")
                        if(providers.isNotEmpty()){
                            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).focusGroup(),horizontalArrangement=Arrangement.spacedBy(7.dp)){
                                providers.forEachIndexed{provIdx,provider->
                                    val uri=provider.url.ifBlank{metadata?.providerLink.orEmpty()}
                                    DetailButton(provider.name+" • "+detailTurkishLabel(provider.access)+if(provider.regionVerified)" • TR" else "",Icons.Rounded.PlayArrow,Modifier.width(180.dp),focusKey="detail_provider_${provIdx}",contentId="${provider.name}|${provider.access}",focusIndex=provIdx){if(uri.isNotBlank())openUrl(uri)}
                                }
                            }
                            Text("TMDB / JustWatch: TR işaretli sonuçlar Türkiye kataloğuna aittir. WatchHub bağlantılarında ülke ve bölüm erişimi ayrıca kontrol edilir.",fontSize=10.sp,color=homeMuted(theme))
                        }else Text("Platform bilgisi henüz doğrulanamadı.",color=homeMuted(theme),fontSize=11.sp)
                        val searchTitle=metadata?.turkishTitle.orEmpty().ifBlank{title}
                        DetailButton("Türkiye platformlarında ara",Icons.Rounded.Search,Modifier.fillMaxWidth(),focusKey="detail_justwatch_search",contentId=media.id){openUrl("https://www.justwatch.com/tr/arama?q="+Uri.encode(searchTitle))}
                        if(!isSeries){
                            DetailSection("Sinema ve seanslar")
                            DetailButton("Güncel vizyon / şehir seç",Icons.Rounded.Movie,Modifier.fillMaxWidth(),focusKey="detail_cinema_biletinial"){openUrl("https://biletinial.com/tr-tr/sinema/")}
                            DetailButton("Film ve sinema seansları",Icons.Rounded.DateRange,Modifier.fillMaxWidth(),focusKey="detail_cinema_beyazperde"){openUrl("https://www.beyazperde.com/sinemalar/")}
                            Text("Salon ve seans bilgisi canlı bilet sağlayıcısından kontrol edilir; film vizyonda varsayılmaz.",color=homeMuted(theme),fontSize=10.sp)
                        }
                        val fullMovies=discoveredVideos.filter{it.fullMovie}
                        if(fullMovies.isNotEmpty()){
                            DetailSection("YouTube • Tam film seçenekleri")
                            fullMovies.forEachIndexed{vIdx,v->DetailButton(v.title+" • "+v.channel,Icons.Rounded.PlayArrow,Modifier.fillMaxWidth(),focusKey="detail_yt_full_${vIdx}",contentId=v.id,focusIndex=vIdx){playYouTube(v)}}
                        }
                        if(translatedSynopsis.isNotBlank())Text("Konu: otomatik Türkçe çeviri",fontSize=10.sp,color=homeMuted(theme))
                        Row(verticalAlignment=Alignment.CenterVertically){Text("Oyuncular",color=homeInk(theme),fontSize=15.sp,fontWeight=FontWeight.Bold,modifier=Modifier.weight(1f));if(actors.isNotEmpty())DetailButton("Tüm kadro",Icons.Rounded.People,Modifier.width(112.dp),focusKey="detail_all_cast"){showCast=true}}
                        if(actors.isEmpty())Text("Oyuncu bilgisi bulunamadı.",fontSize=12.sp,color=homeMuted(theme))else actorCards(false)
                        if(actorImagesLoading)Text("Eksik oyuncu görselleri Wikimedia üzerinden aranıyor…",fontSize=10.sp,color=homeMuted(theme)) else if(actors.any{it.image.isBlank()})Text("Bazı oyuncuların doğrulanmış fotoğrafı bulunamadı.",fontSize=10.sp,color=homeMuted(theme))
                        if(metadata?.attribution?.isNotBlank()==true)Text("Bilgi: "+metadata?.attribution,fontSize=10.sp,color=homeMuted(theme))
                    }
                }
            }
        }
        }
    }
    if(trailerFullscreen)Dialog(onDismissRequest={trailerFullscreen=false},properties=DialogProperties(usePlatformDefaultWidth=false)){
        val fullFocus=remember{FocusRequester()}
        androidx.activity.compose.BackHandler(enabled=true){trailerFullscreen=false}
        HayalDialogFocusGuard(dialogId="media_trailer_full_${media.id}",firstFocusRequester=fullFocus)
        LaunchedEffect(Unit){withFrameNanos{};fullFocus.safeRequest()}
        Column(Modifier.fillMaxSize().background(Color.Black),horizontalAlignment=Alignment.CenterHorizontally){
            Box(Modifier.weight(1f).fillMaxWidth(),contentAlignment=Alignment.Center) {
                trailerSurface(Modifier.aspectRatio(16f/9f).focusRequester(fullFocus),true)
            }
            if (trailerLoading && !trailerRunning) LinearProgressIndicator(Modifier.fillMaxWidth(), color = accent)
            trailerControls(true)
            Row(
                Modifier.horizontalScroll(rememberScrollState()).padding(8.dp)
                    .clip(RoundedCornerShape(12.dp)).background(Color.Black.copy(alpha=.72f)).padding(horizontal=10.dp,vertical=6.dp),
                horizontalArrangement=Arrangement.spacedBy(8.dp),
                verticalAlignment=Alignment.CenterVertically
            ){
                if(trailerError.isNotBlank()&&HayalTrailerSupport.canRetryInline(trailerError)){
                    DetailButton("Tekrar dene",Icons.Rounded.Refresh,Modifier.width(136.dp),focusKey="full_trailer_retry",contentId=trailerId){
                        trailerError="";trailerReady=false;trailerLoading=true;trailerPlaying=true;trailerRetryNonce++
                    }
                }
                DetailButton("YouTube'da aç",Icons.Rounded.SmartDisplay,Modifier.width(146.dp),focusKey="full_trailer_open_yt",contentId=trailerId){
                    HayalTrailerSupport.watchUrl(trailerId)?.let(::openUrl)
                }
                DetailButton("Tam ekrandan çık",Icons.Rounded.Close,Modifier.width(160.dp),focusKey="full_trailer_exit",contentId=trailerId){
                    trailerFullscreen=false
                }
            }
        }
    }
    LaunchedEffect(trailerFullscreen){if(!trailerFullscreen&&trailerPlaying){withFrameNanos{};trailerFocus.safeRequest()}}
    if(sourceDialog)AlertDialog(onDismissRequest={sourceDialog=false},title={HayalDialogFocusGuard("media_source_${media.id}");Text("Yayın kaynağı")},text={CompositionLocalProvider(LocalFocusSection provides "media_source_${media.id}"){Column(Modifier.heightIn(max=360.dp).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(6.dp)){sources.forEachIndexed{srcIdx,item->DetailButton(detailTurkishLabel(item.sourceName.ifBlank{item.subtitle.ifBlank{"Kaynak"}}),Icons.Rounded.PlayArrow,Modifier.fillMaxWidth(),selected=detailSourceKey(item)==detailSourceKey(chosen),focusKey="detail_src_dlg_${srcIdx}",contentId=detailSourceKey(item),focusIndex=srcIdx){chosen=item;sourceDialog=false}}}}},confirmButton={TextButton(onClick={sourceDialog=false}){Text("Kapat")}})
    program?.let{p->AlertDialog(onDismissRequest={program=null},title={HayalDialogFocusGuard("media_program_${media.id}_${p.startMillis}");Text(p.title)},text={Column(Modifier.heightIn(max=300.dp).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(7.dp)){Text(dateFormat.format(Date(p.startMillis))+" – "+dateFormat.format(Date(p.endMillis)));if(p.category.isNotBlank())Text(p.category);Text(p.description.ifBlank{"Program açıklaması kaynakta bulunmuyor."})}},confirmButton={TextButton(onClick={program=null}){Text("Kapat")}})}
    if(synopsis)AlertDialog(onDismissRequest={synopsis=false},title={HayalDialogFocusGuard("media_synopsis_${media.id}");Text(title)},text={Column(Modifier.heightIn(max=350.dp).verticalScroll(rememberScrollState())){Text(description)}},confirmButton={TextButton(onClick={synopsis=false}){Text("Kapat")}})
    if(showCast)AlertDialog(onDismissRequest={showCast=false},title={HayalDialogFocusGuard("media_cast_${media.id}");Text("Oyuncu kadrosu")},text={Column(Modifier.heightIn(max=360.dp).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(7.dp)){actors.chunked(2).forEach{row->Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){row.forEach{a->Row(Modifier.weight(1f),verticalAlignment=Alignment.CenterVertically){if(a.image.isNotBlank())AsyncImage(a.image,a.name,Modifier.size(48.dp),contentScale=ContentScale.Fit);Column{Text(a.name,fontWeight=FontWeight.Bold);Text(a.role,fontSize=11.sp)}}};if(row.size==1)Spacer(Modifier.weight(1f))}}}},confirmButton={TextButton(onClick={showCast=false}){Text("Kapat")}})
    LaunchedEffect(metadata?.episodes){season=metadata?.episodes?.firstOrNull{it.season>0}?.season?:metadata?.episodes?.firstOrNull()?.season?:1}
    if(showEpisodes)AlertDialog(onDismissRequest={showEpisodes=false},title={HayalDialogFocusGuard("media_episodes_${media.id}");Text("Sezon ve bölümler")},text={CompositionLocalProvider(LocalFocusSection provides "media_episodes_${media.id}"){Column(Modifier.heightIn(max=360.dp).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(6.dp)){
        val episodes=metadata?.episodes.orEmpty()
        if(episodes.isEmpty())Text("Bu katalogda bölüm bilgisi bulunamadı. Oynatıcıdaki kaynak bölüm listesini kullan.")
        else{
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(5.dp)){episodes.map{it.season}.distinct().forEach{n->DetailButton("Sezon "+n,Icons.Rounded.List,Modifier.width(100.dp),selected=season==n,focusKey="detail_season_${n}",contentId="$n"){season=n}}}
            episodes.filter{it.season==season}.forEach{e->Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(7.dp)){if(e.image.isNotBlank())AsyncImage(e.image,e.title,Modifier.width(84.dp).height(48.dp),contentScale=ContentScale.Fit);Column{Text(e.number.toString()+". "+e.title,fontWeight=FontWeight.Bold);if(e.description.isNotBlank())Text(e.description,maxLines=2,overflow=TextOverflow.Ellipsis,fontSize=11.sp)}}}
        }
    }}},confirmButton={TextButton(onClick={showEpisodes=false;play()}){Text("Oynatıcıda bölüm seç")}},dismissButton={TextButton(onClick={showEpisodes=false}){Text("Kapat")}})
    if(infoDialog)AlertDialog(onDismissRequest={infoDialog=false},title={HayalDialogFocusGuard("media_info_${media.id}");Text("İçerik bilgisi")},text={CompositionLocalProvider(LocalFocusSection provides "media_info_${media.id}"){Column(verticalArrangement=Arrangement.spacedBy(8.dp)){
        Text("Katalog ve EPG bilgileri seçilen kaynaktan alınır. Ses ve altyazı yalnızca oynatıcı tarafından doğrulanmışsa gösterilir.")
        if(metadata?.attribution?.contains("TVmaze")==true)DetailButton("TVmaze • CC BY-SA",Icons.Rounded.Info,Modifier.fillMaxWidth(),focusKey="detail_info_tvmaze"){openUrl("https://www.tvmaze.com/")}
        if(metadata?.attribution?.contains("TMDB")==true)Text("This product uses the TMDB API but is not endorsed or certified by TMDB.",fontSize=10.sp)
        if(!live){val id=metadata?.imdb.orEmpty().ifBlank{HayalMediaDetailMetadata.imdbId(media.imdbId)};if(id.isNotBlank())DetailButton("IMDb sayfası",Icons.Rounded.Info,Modifier.fillMaxWidth(),focusKey="detail_info_imdb"){openUrl("https://www.imdb.com/title/"+id+"/")};DetailButton("TMDB erişimini ayarla",Icons.Rounded.Settings,Modifier.fillMaxWidth(),focusKey="detail_info_tmdb"){infoDialog=false;tokenInput=token;tokenDialog=true};DetailButton("YouTube kaynak taramasını ayarla",Icons.Rounded.Settings,Modifier.fillMaxWidth(),focusKey="detail_info_yt"){infoDialog=false;youtubeSettings=true}}
    }}},confirmButton={TextButton(onClick={infoDialog=false}){Text("Kapat")}})
    if(tokenDialog)AlertDialog(onDismissRequest={tokenDialog=false},title={HayalDialogFocusGuard("media_tmdb_token_${media.id}");Text("TMDB • Türkçe bilgi ve oyuncu fotoğrafları")},text={Column(verticalArrangement=Arrangement.spacedBy(6.dp)){Text("Kendi TMDB API Read Access Token değerini gir. Anahtar yalnızca bu cihazda saklanır; Cinemeta anahtarsız çalışır.");HayalGatedTextField(tokenInput,{tokenInput=it.trim()},singleLine=true,visualTransformation=PasswordVisualTransformation(),label={Text("Read Access Token")})}},confirmButton={TextButton(onClick={HayalMediaDetailMetadata.saveToken(ctx,tokenInput);token=tokenInput;tokenDialog=false}){Text("Kaydet")}},dismissButton={TextButton(onClick={tokenDialog=false}){Text("Vazgeç")}})
    if(youtubeSettings)AlertDialog(onDismissRequest={youtubeSettings=false},title={HayalDialogFocusGuard("media_yt_settings_${media.id}");Text("YouTube kaynak taraması")},text={Column(Modifier.heightIn(max=350.dp).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(8.dp)){
        Text("YouTube Data API anahtarı ile gömülebilir Türkçe fragmanlar aranır. Tam film araması yalnız yayın hakkına sahip olduğunu doğruladığın kanal kimliklerinde yapılır.")
        HayalGatedTextField(youtubeKey,{youtubeKey=it.trim()},singleLine=true,visualTransformation=PasswordVisualTransformation(),label={Text("YouTube API anahtarı")})
        HayalGatedTextField(youtubeChannels,{youtubeChannels=it},label={Text("İzinli kanal kimlikleri (UC…)")},maxLines=3)
    }},confirmButton={TextButton(onClick={HayalDetailDiscovery.save(ctx,youtubeKey,youtubeChannels);youtubeSettings=false;discoveryRevision++}){Text("Kaydet ve tara")}},dismissButton={TextButton(onClick={youtubeSettings=false}){Text("Vazgeç")}})

}

@Composable
private fun DetailSynopsis(description: String, loaded: Boolean, expand: () -> Unit) {
    var clipped by remember(description) { mutableStateOf(false) }
    Text(description.ifBlank { if (loaded) "Konu bilgisi bulunamadı." else "İçerik bilgileri yükleniyor…" },
        color = homeInk(LocalTheme.current), fontSize = 13.sp, lineHeight = 19.sp, maxLines = 4,
        overflow = TextOverflow.Ellipsis, onTextLayout = { clipped = it.hasVisualOverflow })
    if (clipped) DetailButton("Konunun tamamı", Icons.Rounded.Info, Modifier.width(160.dp), action = expand)
}
