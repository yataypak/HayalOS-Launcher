package com.hayalos.launcher

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun openExternalSearch(context: Context, title: String) {
    runCatching {
        val query = "https://www.justwatch.com/tr/arama?q=" + Uri.encode(title)
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(query)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }.onFailure { Toast.makeText(context, "Bağlantı açılamadı", Toast.LENGTH_SHORT).show() }
}

@Composable
internal fun HayalMediaDetailDialog(
    media: MosaicMediaEntry,
    onDismiss: () -> Unit,
    onPlay: (MosaicMediaEntry) -> Unit
) {
    val ctx = LocalContext.current
    val theme = LocalTheme.current
    val accent = theme.hues.a

    var mediaStack by remember(media.id) { mutableStateOf(listOf(media)) }
    val activeMedia = mediaStack.last()
    val live = activeMedia.kind == "live"
    val isSeries = activeMedia.kind == "series"

    val mainFocus = remember(activeMedia.id) { FocusRequester() }
    val headerFocus = remember(activeMedia.id) { FocusRequester() }
    val guideFocus = remember(activeMedia.id) { FocusRequester() }
    val trailerFocus = remember(activeMedia.id) { FocusRequester() }

    val prefs = remember(ctx) { ctx.getSharedPreferences("hayal_media_detail_lists", Context.MODE_PRIVATE) }
    var token by remember { mutableStateOf(HayalMediaDetailMetadata.token(ctx)) }
    var tokenDialog by remember { mutableStateOf(false) }
    var metadata by remember(activeMedia.id) { mutableStateOf<DetailMetadata?>(null) }
    var lookupDone by remember(activeMedia.id) { mutableStateOf(false) }
    var extraActors by remember(activeMedia.id) { mutableStateOf<List<DetailActor>>(emptyList()) }
    var extraProviders by remember(activeMedia.id) { mutableStateOf<List<DetailProvider>>(emptyList()) }
    var actorImagesLoading by remember(activeMedia.id) { mutableStateOf(false) }

    var trailerCandidates by remember(activeMedia.id) { mutableStateOf<List<TrailerCandidate>>(emptyList()) }
    var failedTrailerIds by remember(activeMedia.id) { mutableStateOf(HayalTrailerRepository.blockedVideoIds(ctx)) }
    var trailerId by remember(activeMedia.id) { mutableStateOf("") }
    var trailerLanguage by remember(activeMedia.id) { mutableStateOf("") }
    var trailerPlaying by remember(activeMedia.id) { mutableStateOf(false) }
    var trailerError by remember(activeMedia.id, trailerId) { mutableStateOf("") }
    var trailerReady by remember(activeMedia.id, trailerId) { mutableStateOf(false) }
    var trailerLoading by remember(activeMedia.id, trailerId) { mutableStateOf(false) }
    var trailerRetryNonce by remember(activeMedia.id, trailerId) { mutableIntStateOf(0) }
    var trailerFullscreen by remember(activeMedia.id) { mutableStateOf(false) }
    var trailerSecond by remember(activeMedia.id, trailerId) { mutableFloatStateOf(0f) }
    var trailerRunning by remember(activeMedia.id, trailerId) { mutableStateOf(false) }
    var trailerUserPaused by remember(activeMedia.id, trailerId) { mutableStateOf(false) }
    var trailerEverStarted by remember(activeMedia.id, trailerId) { mutableStateOf(false) }
    var trailerEnded by remember(activeMedia.id, trailerId) { mutableStateOf(false) }
    var trailerMuted by remember(activeMedia.id) { mutableStateOf(false) }
    var trailerPlayer by remember(activeMedia.id) { mutableStateOf<EmbeddedTrailerHandle?>(null) }
    var activeTrailerSurface by remember(activeMedia.id) { mutableStateOf<Any?>(null) }

    var translatedSynopsis by remember(activeMedia.id) { mutableStateOf("") }
    var synopsisRetry by remember(activeMedia.id){mutableIntStateOf(0)}
    var synopsisTranslating by remember(activeMedia.id){mutableStateOf(false)}
    var discoveredVideos by remember(activeMedia.id) { mutableStateOf<List<DetailYouTube>>(emptyList()) }
    var discoveryRevision by remember(activeMedia.id) { mutableIntStateOf(0) }
    var discoveryLoading by remember(activeMedia.id) { mutableStateOf(false) }
    var youtubeSettings by remember { mutableStateOf(false) }
    var youtubeKey by remember { mutableStateOf(HayalDetailDiscovery.apiKey(ctx)) }
    var youtubeChannels by remember { mutableStateOf(HayalDetailDiscovery.trustedChannels(ctx)) }

    var showEpisodes by remember(activeMedia.id) { mutableStateOf(false) }
    var season by remember(activeMedia.id) { mutableIntStateOf(1) }
    var highlightedEpisode by remember(activeMedia.id) { mutableIntStateOf(-1) }
    var showCast by remember(activeMedia.id) { mutableStateOf(false) }
    var synopsis by remember(activeMedia.id) { mutableStateOf(false) }
    var sources by remember(activeMedia.id) { mutableStateOf(listOf(activeMedia)) }
    var chosen by remember(activeMedia.id) { mutableStateOf(activeMedia) }
    var similarItems by remember(activeMedia.id) { mutableStateOf<List<MosaicMediaEntry>>(emptyList()) }

    var channel by remember(activeMedia.id) { mutableStateOf<IptvEntry?>(null) }
    var guide by remember(activeMedia.id) { mutableStateOf<List<IptvProgram>>(emptyList()) }
    var epgLoading by remember(activeMedia.id) { mutableStateOf(false) }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var day by remember(activeMedia.id) { mutableIntStateOf(0) }
    var program by remember(activeMedia.id) { mutableStateOf<IptvProgram?>(null) }
    var sourceDialog by remember(activeMedia.id) { mutableStateOf(false) }
    var infoDialog by remember(activeMedia.id) { mutableStateOf(false) }

    val listKey = activeMedia.kind + "|" + activeMedia.id
    val mediaFavoriteProfile = AdvancedPrefs.get(ctx).profile
    var favorite by remember(activeMedia.id, mediaFavoriteProfile) {
        mutableStateOf(
            if (live) IptvVault.isFavorite(IptvVault.favorites(ctx), activeMedia.sourceItemId.ifBlank { activeMedia.id }, activeMedia.sourceId)
            else prefs.getBoolean("fav.$listKey", false)
        )
    }
    var watchlist by remember(activeMedia.id) { mutableStateOf(prefs.getBoolean("watch.$listKey", false)) }

    val resumeEntry = remember(activeMedia.id, chosen.sourceId, chosen.sourceItemId) {
        if (live) null
        else HayTvWatchHistory.read(ctx).firstOrNull {
            chosen.sourceId.isNotBlank() && chosen.sourceItemId.isNotBlank() &&
                it.sourceId == chosen.sourceId && it.itemId == chosen.sourceItemId
        }?.takeIf { it.positionMs > 10_000L && it.durationMs > 30_000L }
    }

    fun releaseTrailerFocus() {
        HayalAudioFocusCoordinator.release(HayalAudioFocusCoordinator.Owner.PREVIEW)
    }

    fun requestTrailerFocus(force: Boolean = false): Boolean {
        if (!force && trailerMuted) return true
        // Avoid abandoning and reacquiring focus on every WebView callback.
        if (HayalAudioFocusCoordinator.currentOwner() == HayalAudioFocusCoordinator.Owner.PREVIEW) return true
        val granted = HayalAudioFocusCoordinator.request(
            context = ctx,
            owner = HayalAudioFocusCoordinator.Owner.PREVIEW,
            transient = false,
            onPause = {
                trailerUserPaused = true
                trailerRunning = false
                runCatching { trailerPlayer?.pause() }
            },
            onDuck = { gain ->
                trailerPlayer?.let { yt ->
                    runCatching { yt.setVolume((gain * 100f).toInt().coerceIn(0, 100)) }
                }
            }
        )
        if (!granted) {
            if(!force){
                trailerMuted=true
                runCatching{trailerPlayer?.mute()}
                Toast.makeText(ctx,"Ses odağı alınamadı; fragman sessiz oynatılıyor.",Toast.LENGTH_SHORT).show()
                return true
            }
            Toast.makeText(ctx, "Ses odağı alınamadı. Fragmanı sessiz oynatabilirsiniz.", Toast.LENGTH_SHORT).show()
        }
        return granted
    }

    fun toggleTrailerMute() {
        val nextMuted = !trailerMuted
        val needsFocus = !nextMuted && (trailerRunning || (trailerPlaying && !trailerEnded && !trailerUserPaused))
        if (needsFocus && !requestTrailerFocus(force = true)) {
            return
        }
        trailerMuted = nextMuted
        if (nextMuted) releaseTrailerFocus()
    }

    fun stopTrailer() {
        releaseTrailerFocus()
        runCatching { trailerPlayer?.pause() }
        trailerRunning = false
        trailerLoading = false
        trailerPlaying = false
        trailerUserPaused = false
        trailerEverStarted = false
        trailerEnded = false
        trailerFullscreen = false
        trailerSecond = 0f
    }

    fun mergeTrailerCandidates(incoming: List<TrailerCandidate>) {
        val merged = HayalTrailerSupport.rankCandidates(trailerCandidates + incoming)
        trailerCandidates = merged
        val currentPreferred = merged.firstOrNull { it.videoId == trailerId }
        val top = merged.firstOrNull { it.videoId !in failedTrailerIds }
        if (!trailerPlaying && top != null) {
            val shouldSwitch = trailerId.isBlank() || trailerId in failedTrailerIds ||
                (top.official && currentPreferred?.official != true) ||
                (top.language.startsWith("tr", true) && !trailerLanguage.startsWith("tr", true)) ||
                (currentPreferred == null)
            if (shouldSwitch) {
                trailerId = top.videoId
                trailerLanguage = top.language
                trailerError = ""
            }
        }
    }

    fun selectTrailerCandidate(candidate: TrailerCandidate, autoStart: Boolean = true) {
        if (!autoStart) releaseTrailerFocus()
        trailerError = ""
        trailerReady = false
        trailerLoading = autoStart
        trailerRunning = false
        trailerUserPaused = false
        trailerEverStarted = false
        trailerEnded = false
        trailerSecond = 0f
        trailerPlayer = null
        trailerId = candidate.videoId
        trailerLanguage = candidate.language
        trailerPlaying = autoStart
        trailerRetryNonce++
    }

    fun handleTrailerError(code: String) {
        releaseTrailerFocus()
        trailerLoading = false
        trailerReady = false
        trailerRunning = false
        trailerEnded = false
        val normalized = HayalTrailerSupport.normalizeErrorCode(code)
        // Reject callbacks from the outgoing surface before selecting an alternative.
        activeTrailerSurface = null
        if (HayalTrailerSupport.isRuntimeBlockableError(normalized) && trailerId.isNotBlank()) {
            HayalTrailerRepository.recordBlockedVideoId(ctx, trailerId)
        }
        failedTrailerIds = failedTrailerIds + trailerId
        if (trailerPlaying && HayalTrailerSupport.shouldTryNextCandidate(normalized)) {
            val fallback = HayalTrailerSupport.nextFallbackCandidate(trailerId, failedTrailerIds, trailerCandidates)
            if (fallback != null) {
                selectTrailerCandidate(fallback, autoStart = true)
                return
            }
        }
        trailerError = normalized
    }

    // Metadata/API discovery may complete after the first candidate has been rejected.
    // Resume the original play request only for a new, not-yet-tried candidate.
    LaunchedEffect(trailerCandidates, trailerError, trailerPlaying, trailerUserPaused, trailerEnded) {
        if (trailerPlaying && !trailerUserPaused && !trailerEnded && trailerError.isNotBlank() &&
            HayalTrailerSupport.shouldTryNextCandidate(trailerError)) {
            HayalTrailerSupport.nextFallbackCandidate(trailerId, failedTrailerIds, trailerCandidates)?.let {
                selectTrailerCandidate(it, autoStart = true)
            }
        }
    }

    var dmFallbackAttempted by remember(activeMedia.id) { mutableStateOf(false) }
    LaunchedEffect(activeMedia.id, trailerError, trailerPlaying, trailerUserPaused, trailerEnded, dmFallbackAttempted) {
        if (!live && !dmFallbackAttempted && trailerPlaying && !trailerUserPaused && !trailerEnded &&
            trailerError.isNotBlank() && HayalTrailerSupport.shouldTryNextCandidate(trailerError) &&
            HayalTrailerSupport.nextFallbackCandidate(trailerId, failedTrailerIds, trailerCandidates) == null
        ) {
            dmFallbackAttempted = true
            val dmCandidates = withContext(Dispatchers.IO) {
                runCatching {
                    HayalTrailerRepository.findDailymotionCandidates(
                        ctx,
                        metadata?.turkishTitle.orEmpty().ifBlank { activeMedia.title },
                        activeMedia.kind,
                        metadata?.year.orEmpty().ifBlank { activeMedia.releaseYear }
                    )
                }.getOrDefault(emptyList())
            }
            if (dmCandidates.isNotEmpty()) {
                mergeTrailerCandidates(dmCandidates)
                HayalTrailerSupport.nextFallbackCandidate(trailerId, failedTrailerIds, trailerCandidates)?.let {
                    selectTrailerCandidate(it, autoStart = true)
                }
            }
        }
    }

    fun toggleFavorite() {
        if (live) {
            if (mediaFavoriteProfile == HayalProfile.GUEST) {
                android.widget.Toast.makeText(ctx, "Misafir profilinde favoriler saklanmaz.", android.widget.Toast.LENGTH_SHORT).show()
                return
            }
            val itemId = activeMedia.sourceItemId.ifBlank { activeMedia.id }
            favorite = IptvVault.isFavorite(IptvVault.toggleFavorite(ctx, itemId, activeMedia.sourceId), itemId, activeMedia.sourceId)
        } else {
            favorite = !favorite
            prefs.edit().putBoolean("fav.$listKey", favorite).apply()
        }
    }

    fun dismissOrPop() {
        if (trailerFullscreen) {
            trailerFullscreen = false
        } else if (mediaStack.size > 1) {
            stopTrailer()
            mediaStack = mediaStack.dropLast(1)
        } else {
            stopTrailer()
            onDismiss()
        }
    }

    // Metadata + ranked official Turkish/original trailer lookup.
    LaunchedEffect(activeMedia.id, token) {
        if (!live && activeMedia.kind in setOf("movie", "series")) {
            lookupDone = false
            metadata = HayalMediaDetailMetadata.load(
                activeMedia.kind,
                activeMedia.title,
                activeMedia.releaseYear,
                activeMedia.imdbId.ifBlank { activeMedia.sourceItemId.ifBlank { activeMedia.id } },
                token
            )
            lookupDone = true
            val meta = metadata
            val metaCandidates = buildList {
                if (meta != null) {
                    addAll(meta.trailers)
                    if (meta.trailer.isNotBlank() && meta.trailers.none { it.videoId == meta.trailer }) {
                        add(TrailerCandidate(meta.trailer, meta.trailerLanguage, "Fragman", false, meta.attribution))
                    }
                }
            }
            if (metaCandidates.isNotEmpty()) mergeTrailerCandidates(metaCandidates)
            val fallbackCandidates = withContext(Dispatchers.IO) {
                runCatching {
                    HayalTrailerRepository.findTrailerCandidates(
                        ctx,
                        meta?.turkishTitle.orEmpty().ifBlank { activeMedia.title },
                        activeMedia.kind,
                        meta?.year.orEmpty().ifBlank { activeMedia.releaseYear }
                    )
                }.getOrDefault(emptyList())
            }
            if (fallbackCandidates.isNotEmpty()) mergeTrailerCandidates(fallbackCandidates)
            if (trailerId.isBlank()) {
                val latest = withContext(Dispatchers.IO) {
                    runCatching { HayalTrailerRepository.findLatestTrailer(ctx, activeMedia.title, activeMedia.kind) }.getOrNull()
                }.orEmpty()
                if (latest.isNotBlank()) {
                    mergeTrailerCandidates(listOf(TrailerCandidate(latest, "", "Fragman", false, "YouTube")))
                }
            }
            if (trailerId.isBlank() || trailerCandidates.none { it.videoId !in failedTrailerIds }) {
                val dmCandidates = withContext(Dispatchers.IO) {
                    runCatching {
                        HayalTrailerRepository.findDailymotionCandidates(
                            ctx,
                            meta?.turkishTitle.orEmpty().ifBlank { activeMedia.title },
                            activeMedia.kind,
                            meta?.year.orEmpty().ifBlank { activeMedia.releaseYear }
                        )
                    }.getOrDefault(emptyList())
                }
                if (dmCandidates.isNotEmpty()) mergeTrailerCandidates(dmCandidates)
            }
        }
    }

    LaunchedEffect(activeMedia.id, metadata?.imdb, metadata?.cast) {
        val details = metadata ?: return@LaunchedEffect
        actorImagesLoading = true
        try {
            extraActors = HayalMediaDetailMetadata.fillActorImages(details.imdb, details.cast)
        } finally {
            actorImagesLoading = false
        }
    }

    LaunchedEffect(activeMedia.id, metadata?.imdb) {
        val imdb = metadata?.imdb.orEmpty().ifBlank { HayalMediaDetailMetadata.imdbId(activeMedia.imdbId) }
        extraProviders = HayalMediaDetailMetadata.watchHub(activeMedia.kind, imdb)
    }

    val synopsisSource=metadata?.description.orEmpty().ifBlank{activeMedia.description.ifBlank{chosen.description}}
    val synopsisLanguage=metadata?.synopsisLanguage.orEmpty().ifBlank{"en"}
    LaunchedEffect(activeMedia.id,synopsisSource,synopsisLanguage,synopsisRetry) {
        translatedSynopsis=""
        synopsisTranslating=synopsisSource.isNotBlank()&&synopsisLanguage!="tr"
        try {
            if(synopsisSource.isNotBlank())translatedSynopsis=if(synopsisLanguage=="tr")synopsisSource else HayalDetailDiscovery.turkishSynopsis(ctx,synopsisSource,synopsisLanguage)
        } finally { synopsisTranslating=false }
    }

    LaunchedEffect(activeMedia.id, metadata?.imdb, metadata?.trailer, metadata?.originalTitle, metadata?.turkishTitle, discoveryRevision) {
        if (live) return@LaunchedEffect
        discoveryLoading = true
        try {
            val found = HayalDetailDiscovery.youtube(
                ctx,
                metadata?.turkishTitle.orEmpty().ifBlank { activeMedia.title },
                metadata?.originalTitle.orEmpty(),
                metadata?.year.orEmpty().ifBlank { activeMedia.releaseYear },
                activeMedia.kind
            )
            discoveredVideos = found
            val apiTrailers = found.filter { !it.fullMovie }.map {
                TrailerCandidate(it.id, it.language, it.title, official = it.trustedPublisher, source = "YouTube API")
            }
            if (apiTrailers.isNotEmpty()) mergeTrailerCandidates(apiTrailers)
        } finally {
            discoveryLoading = false
        }
    }

    // Real similar content from local HayTvHomeIndex (same kind, matching genre tokens, excluding current item).
    LaunchedEffect(activeMedia.id, metadata?.genres) {
        if (live) {
            similarItems = emptyList()
            return@LaunchedEffect
        }
        val genreTokens = (metadata?.genres.orEmpty().ifEmpty {
            activeMedia.genres.split(',').map { it.trim() }
        }).map { HayalMediaDetailMetadata.normalized(it) }.filter { it.length >= 3 }.toSet()
        similarItems = withContext(Dispatchers.IO) {
            runCatching {
                val index = HayTvHomeIndex.get(ctx)
                val targetKind = if (activeMedia.kind == "series") "series" else "movie"
                val pool = index.page(kind = targetKind, limit = 160)
                    .filter { !it.title.equals(activeMedia.title, ignoreCase = true) && it.id != activeMedia.id }
                    .distinctBy { HayalMediaDetailMetadata.normalized(it.title) }
                val scored = pool.map { item ->
                    val itemGenres = item.genre.split(',').map { HayalMediaDetailMetadata.normalized(it) }.toSet()
                    val overlap = if (genreTokens.isEmpty()) 0 else itemGenres.intersect(genreTokens).size
                    overlap to item
                }
                val best = if (genreTokens.isNotEmpty() && scored.any { it.first > 0 }) {
                    scored.filter { it.first > 0 }.sortedByDescending { it.first }.map { it.second }
                } else {
                    pool
                }
                best.take(12).map { item ->
                    MosaicMediaEntry(
                        id = item.id,
                        title = item.title,
                        subtitle = item.group,
                        artwork = item.logo,
                        packageName = "",
                        kind = targetKind,
                        timestamp = System.currentTimeMillis(),
                        sourceId = item.sourceId,
                        sourceItemId = item.id,
                        sourceName = item.sourceName,
                        description = item.description,
                        genres = item.genre,
                        rating = item.rating,
                        releaseYear = item.releaseYear,
                        imdbId = item.imdbId,
                        cast = item.cast
                    )
                }
            }.getOrDefault(emptyList())
        }
    }

    var catalogScanning by remember(activeMedia.id) { mutableStateOf(false) }
    var catalogScanRevision by remember(activeMedia.id) { mutableIntStateOf(0) }
    LaunchedEffect(activeMedia.id, metadata?.imdb, metadata?.originalTitle, metadata?.turkishTitle, catalogScanRevision) {
        val imdb = metadata?.imdb.orEmpty().ifBlank { HayalMediaDetailMetadata.imdbId(activeMedia.imdbId) }
        val titles = listOf(activeMedia.title, metadata?.originalTitle.orEmpty(), metadata?.turkishTitle.orEmpty()).filter { it.isNotBlank() }
        val year = metadata?.year.orEmpty().ifBlank { activeMedia.releaseYear }
        suspend fun scan() = withContext(Dispatchers.IO) {
            HayTvHomeIndex.get(ctx).matchDetails(activeMedia.kind, titles, year, imdb).filter { item ->
                HAYALOS_BUILTIN_IPTV_SOURCES.firstOrNull { it.id == item.sourceId }?.let {
                    HayTvSourceConsent.builtInAllowed(ctx, it)
                } ?: true
            }.map { item ->
                activeMedia.copy(
                    id = item.id, title = item.title, sourceId = item.sourceId, sourceItemId = item.id,
                    sourceName = item.sourceName, subtitle = item.group, artwork = item.logo,
                    description = item.description, genres = item.genre, rating = item.rating,
                    releaseYear = item.releaseYear, imdbId = item.imdbId, cast = item.cast,
                    packageName = "", intentUri = "", streamUrl = ""
                )
            }
        }
        val initial = if (activeMedia.sourceId.isNotBlank() && activeMedia.sourceId != "builtin-stremio-cinemeta" && activeMedia.sourceItemId.isNotBlank()) {
            listOf(activeMedia)
        } else if (activeMedia.intentUri.isNotBlank() || activeMedia.packageName.isNotBlank()) {
            listOf(activeMedia.copy(sourceId = "", sourceItemId = ""))
        } else emptyList()
        fun show(matches: List<MosaicMediaEntry>) {
            sources = (initial + matches).distinctBy(::detailSourceKey).ifEmpty { listOf(activeMedia) }
            if (sources.none { detailSourceKey(it) == detailSourceKey(chosen) }) chosen = sources.first()
        }
        val local = scan()
        show(local)
        if (!live && (local.isEmpty() || catalogScanRevision > 0)) {
            catalogScanning = true
            try {
                kotlinx.coroutines.withTimeoutOrNull(35000L) { IptvHomeContentRepository.refreshCatalogsIfStale(ctx) }
                show(scan())
            } finally {
                catalogScanning = false
            }
        }
    }

    LaunchedEffect(chosen.sourceId, chosen.sourceItemId, live) {
        channel = null
        guide = emptyList()
        if (!live || chosen.sourceId.isBlank()) return@LaunchedEffect
        epgLoading = true
        try {
            val loaded = withContext(Dispatchers.IO) {
                val source = (HAYALOS_BUILTIN_IPTV_SOURCES + IptvVault.load(ctx)).distinctBy { it.id }.firstOrNull { it.id == chosen.sourceId }
                    ?: return@withContext null
                val entry = runCatching { loadHayTvEntries(ctx, source, preferCache = true) }.getOrDefault(emptyList()).firstOrNull { it.id == chosen.sourceItemId }
                val data = runCatching { loadHayTvEpg(source) }.getOrDefault(emptyList())
                entry to data
            }
            channel = loaded?.first
            guide = loaded?.second.orEmpty()
        } finally {
            epgLoading = false
        }
    }

    LaunchedEffect(live) {
        if (live) while (true) {
            now = System.currentTimeMillis()
            delay(15000)
        }
    }

    LaunchedEffect(activeMedia.id) {
        withFrameNanos {}
        if (!mainFocus.safeRequest()) {
            runCatching { headerFocus.requestFocus() }
        }
    }

    val keys = listOf(channel?.epgId.orEmpty(), channel?.id.orEmpty(), chosen.sourceItemId, chosen.title)
        .filter { it.isNotBlank() }.map { HayalMediaDetailMetadata.normalized(it) }.toSet()
    val matched = guide.filter { HayalMediaDetailMetadata.normalized(it.channelId) in keys && (it.sourceId.isBlank() || it.sourceId == chosen.sourceId) }
        .sortedBy { it.startMillis }.distinctBy { it.startMillis to it.title }
    val current = matched.firstOrNull { it.startMillis <= now && it.endMillis > now }
    val next = matched.firstOrNull { it.startMillis > now }
    val timeFormat = remember { SimpleDateFormat("HH:mm", Locale("tr", "TR")) }
    val dateFormat = remember { SimpleDateFormat("dd MMM HH:mm", Locale("tr", "TR")) }

    var tracks by remember(chosen.sourceId, chosen.sourceItemId) {
        mutableStateOf(HayTvStreamLanguageCache.read(ctx, chosen.sourceId, chosen.sourceItemId.ifBlank{chosen.id}))
    }
    var trackChecking by remember(chosen.sourceId, chosen.sourceItemId) { mutableStateOf(false) }
    var trackAttempted by remember(chosen.sourceId, chosen.sourceItemId) { mutableStateOf(false) }
    LaunchedEffect(chosen.sourceId, chosen.sourceItemId) {
        if (!live && chosen.kind == "movie" && chosen.sourceId.isNotBlank() && chosen.sourceId != "builtin-stremio-cinemeta" && tracks == null) {
            trackChecking = true
            try {
                val found = HayalDetailDiscovery.probeTracks(ctx, chosen.sourceId, chosen.sourceItemId.ifBlank{chosen.id})
                if (found != null) tracks = found
            } catch (c: kotlinx.coroutines.CancellationException) {
                throw c
            } catch (_: Exception) {
            } finally {
                trackChecking = false
                trackAttempted = true
            }
        }
    }

    val title = activeMedia.title
    val poster = metadata?.poster.orEmpty().ifBlank { activeMedia.artwork.ifBlank { chosen.artwork } }
    val backdrop = metadata?.backdrop.orEmpty().ifBlank { poster }
    val actors = extraActors.ifEmpty { metadata?.cast.orEmpty() }
        .ifEmpty { activeMedia.cast.split(',').map { it.trim() }.filter { it.isNotBlank() }.map { DetailActor(it) } }
    val description = if(synopsisLanguage=="tr")synopsisSource else translatedSynopsis

    fun canOpen(item: MosaicMediaEntry): Boolean {
        val allowed = HAYALOS_BUILTIN_IPTV_SOURCES.firstOrNull { it.id == item.sourceId }?.let {
            HayTvSourceConsent.builtInAllowed(ctx, it)
        } ?: true
        return allowed && MediaDetailPresentation.canOpen(
            item.sourceId, item.sourceItemId, item.packageName, item.intentUri, item.streamUrl
        )
    }
    val canOpenChosen = canOpen(chosen)
    val canRecordChosen = live && chosen.sourceId.isNotBlank() && chosen.sourceItemId.isNotBlank() && canOpenChosen
    val playableSources = sources.filter(::canOpen)
    val primaryLabel = MediaDetailPresentation.playLabel(
        canOpenChosen, live, isSeries, resumeEntry != null,
        chosen.intentUri.startsWith("https://www.justwatch.com/")
    )

    fun play() {
        if (!canOpenChosen) {
            stopTrailer()
            if (live) infoDialog = true
            else openExternalSearch(ctx, title)
            return
        }
        stopTrailer()
        onDismiss()
        onPlay(chosen)
    }

    fun playYouTube(v: DetailYouTube) {
        stopTrailer()
        HayalDetailDiscovery.requestPlayback(v.id, v.title)
        onDismiss()
        onPlay(
            activeMedia.copy(
                sourceId = "",
                sourceItemId = "",
                streamUrl = "https://www.youtube.com/watch?v=${v.id}",
                packageName = "",
                intentUri = "",
                sourceName = "YouTube"
            )
        )
    }

    fun openUrl(url: String) {
        runCatching {
            ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }.onFailure {
            Toast.makeText(ctx, "Bağlantı açılamadı", Toast.LENGTH_SHORT).show()
        }
    }

    fun replayTrailer() {
        if (!requestTrailerFocus()) return
        trailerError = ""
        trailerEnded = false
        trailerUserPaused = false
        trailerEverStarted = false
        trailerSecond = 0f
        val active = trailerPlayer
        if (active != null && trailerPlaying) {
            trailerLoading = true
            runCatching {
                active.seekTo(0f)
                active.play()
            }.onFailure {
                trailerReady = false
                trailerRetryNonce++
            }
        } else {
            trailerReady = false
            trailerLoading = true
            trailerPlaying = true
            trailerRetryNonce++
        }
    }

    fun retryTrailer() {
        if (trailerError.isNotBlank() && !HayalTrailerSupport.canRetryInline(trailerError)) {
            val fallback = HayalTrailerSupport.nextFallbackCandidate(trailerId, failedTrailerIds, trailerCandidates)
            if (fallback != null) selectTrailerCandidate(fallback, autoStart = true)
            else {
                // Do not navigate away or retry a publisher-blocked video automatically.
                if (!discoveryLoading) discoveryRevision++
                Toast.makeText(ctx, "Uygun başka fragman aranıyor. Gömülü oynatma izni olmayan video yeniden açılmayacak.", Toast.LENGTH_SHORT).show()
            }
            return
        }
        if (!requestTrailerFocus()) return
        failedTrailerIds = failedTrailerIds - trailerId
        trailerError = ""
        trailerReady = false
        trailerLoading = true
        trailerUserPaused = false
        trailerEverStarted = false
        trailerEnded = false
        trailerSecond = 0f
        trailerPlaying = true
        trailerRetryNonce++
    }

    fun seekTrailerBy(deltaSec: Float) {
        val target = (trailerSecond + deltaSec).coerceAtLeast(0f)
        trailerSecond = target
        trailerEnded = false
        runCatching { trailerPlayer?.seekTo(target) }
    }

    fun toggleTrailerPlayback() {
        if (trailerError.isNotBlank()) {
            retryTrailer()
        } else if (trailerEnded) {
            replayTrailer()
        } else if (!trailerPlaying) {
            if (!requestTrailerFocus()) return
            trailerError = ""
            trailerReady = false
            trailerLoading = true
            trailerUserPaused = false
            trailerEverStarted = false
            trailerEnded = false
            trailerPlaying = true
        } else if (trailerRunning) {
            trailerUserPaused = true
            releaseTrailerFocus()
            runCatching { trailerPlayer?.pause() }
        } else {
            if (!requestTrailerFocus()) return
            trailerUserPaused = false
            runCatching { trailerPlayer?.play() }
        }
    }

    // Watch the initial start only; playback stalls are handled separately.
    var trailerRecoveryCount by remember(activeMedia.id,trailerId,trailerRetryNonce,trailerFullscreen){mutableIntStateOf(0)}
    LaunchedEffect(trailerPlaying, trailerId, trailerRetryNonce, trailerFullscreen, trailerUserPaused, trailerEnded) {
        if (!trailerPlaying || trailerId.isBlank() || trailerError.isNotBlank() || trailerUserPaused || trailerEnded) return@LaunchedEffect
        val activeCandidate = trailerCandidates.firstOrNull { it.videoId == trailerId }
        val validCurrent = if (activeCandidate != null) HayalTrailerSupport.isValidCandidate(activeCandidate)
        else HayalTrailerSupport.isValidVideoId(trailerId)
        if (!validCurrent) {
            handleTrailerError("INVALID_VIDEO_ID")
            return@LaunchedEffect
        }
        val started = android.os.SystemClock.elapsedRealtime()
        while (trailerPlaying && trailerError.isBlank() && !trailerEverStarted && !trailerRunning && !trailerUserPaused && !trailerEnded) {
            delay(500L)
            if (!trailerEverStarted && !trailerUserPaused && !trailerEnded && HayalTrailerSupport.shouldTimeout(trailerReady, trailerRunning, android.os.SystemClock.elapsedRealtime() - started)) {
                handleTrailerError("TIMEOUT")
                break
            }
        }
    }

    // PLAYING alone is not proof of video progress. Detect a stuck playing/buffering surface.
    LaunchedEffect(trailerPlaying, trailerId, trailerRetryNonce, trailerFullscreen, trailerUserPaused, trailerEnded, trailerEverStarted) {
        if (!trailerPlaying || !trailerEverStarted || trailerUserPaused || trailerEnded || trailerError.isNotBlank()) return@LaunchedEffect
        var observedSecond = trailerSecond
        var lastProgress = android.os.SystemClock.elapsedRealtime()
        while (trailerPlaying && !trailerUserPaused && !trailerEnded && trailerError.isBlank()) {
            delay(1000L)
            val sample = trailerSecond
            val nowMs = android.os.SystemClock.elapsedRealtime()
            if (HayalTrailerSupport.hasPositionChanged(observedSecond, sample)) {
                observedSecond = sample
                lastProgress = nowMs
            } else if (HayalTrailerSupport.hasPlaybackStalled(trailerReady, trailerRunning || trailerLoading, nowMs - lastProgress)) {
                handleTrailerError("TIMEOUT")
                break
            } else if (!trailerRunning && !trailerLoading) {
                // The separate bounded pause recovery owns non-buffering pauses.
                lastProgress = nowMs
            }
        }
    }

    // The embedded surface uses our transport controls; only recover an unsolicited
    // pause, never an explicit pause, loss of focus, ended video or closed dialog.
    LaunchedEffect(trailerPlaying,trailerReady,trailerRunning,trailerLoading,trailerUserPaused,trailerEnded,trailerId,trailerRetryNonce,trailerFullscreen){
        if(!trailerPlaying||!trailerReady||trailerRunning||trailerLoading||trailerUserPaused||trailerEnded||trailerError.isNotBlank())return@LaunchedEffect
        while(trailerPlaying&&trailerReady&&!trailerRunning&&!trailerLoading&&!trailerUserPaused&&!trailerEnded&&trailerError.isBlank()){
            delay(1200)
            if(!trailerPlaying||trailerRunning||trailerLoading||trailerUserPaused||trailerEnded)break
            if(trailerRecoveryCount>=2){
                handleTrailerError("TIMEOUT")
                break
            }
            val active=trailerPlayer?:break
            trailerRecoveryCount++
            if(requestTrailerFocus())runCatching{active.play()}
        }
    }

    DisposableEffect(activeMedia.id) {
        onDispose {
            releaseTrailerFocus()
            runCatching { trailerPlayer?.pause() }
            trailerPlayer = null
            trailerRunning = false
            trailerPlaying = false
            trailerLoading = false
            trailerUserPaused = false
            trailerEverStarted = false
            trailerEnded = false
            trailerFullscreen = false
        }
    }

    @Composable
    fun trailerSurface(modifier: Modifier, fullscreen: Boolean) {
        val initialSecond = remember(trailerId, fullscreen, trailerRetryNonce) { trailerSecond }
        val initialPlay = remember(trailerId, fullscreen, trailerRetryNonce) { !trailerUserPaused && !trailerEnded }
        val activeCandidate = remember(trailerId, trailerCandidates) {
            trailerCandidates.firstOrNull { it.videoId == trailerId }
        }
        val isDailymotion = activeCandidate?.provider.equals(HayalTrailerSupport.PROVIDER_DAILYMOTION, ignoreCase = true)
        val validId = remember(trailerId, activeCandidate) {
            if (activeCandidate != null) HayalTrailerSupport.isValidCandidate(activeCandidate)
            else HayalTrailerSupport.isValidVideoId(trailerId)
        }
        FocusBox(
            modifier = modifier,
            shape = RoundedCornerShape(14.dp),
            bareSurface = true,
            scaleOnFocus = false,
            focusKey = "trailer_surface_${trailerId}_$fullscreen",
            contentId = trailerId,
            onClick = {
                if (!validId) {
                    handleTrailerError("INVALID_VIDEO_ID")
                    return@FocusBox
                }
                if (trailerEnded) {
                    replayTrailer()
                } else if (!trailerPlaying) {
                    if (!requestTrailerFocus()) return@FocusBox
                    trailerPlaying = true
                    trailerLoading = true
                    trailerReady = false
                    trailerUserPaused = false
                    trailerEverStarted = false
                    trailerEnded = false
                    trailerError = ""
                } else if (trailerError.isNotBlank()) {
                    retryTrailer()
                } else if (trailerRunning) {
                    trailerUserPaused = true
                    releaseTrailerFocus()
                    trailerPlayer?.pause()
                } else {
                    if (!requestTrailerFocus()) return@FocusBox
                    trailerUserPaused = false
                    trailerPlayer?.play()
                }
            },
            onLongClick = { if (trailerPlaying && trailerError.isBlank()) trailerFullscreen = !fullscreen }
        ) { focused ->
            Box(
                Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.Black)
                    .border(if (focused) 2.dp else 1.dp, if (focused) accent else Color.White.copy(alpha = 0.14f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (trailerPlaying && trailerError.isBlank() && validId) {
                    key(trailerId, fullscreen, trailerRetryNonce) {
                        var surfacePlayer by remember { mutableStateOf<EmbeddedTrailerHandle?>(null) }
                        val surfaceToken = remember { Any() }
                        DisposableEffect(surfaceToken) {
                            activeTrailerSurface = surfaceToken
                            onDispose {
                                if (activeTrailerSurface === surfaceToken) activeTrailerSurface = null
                            }
                        }
                        if (isDailymotion) {
                            DailymotionEmbedSurface(
                                videoId = trailerId,
                                muted = trailerMuted,
                                autoPlay = initialPlay,
                                startSecond = initialSecond,
                                embeddedTrailer = true,
                                modifier = Modifier.fillMaxSize(),
                                onPlayerReady = { handle ->
                                    if (activeTrailerSurface !== surfaceToken) return@DailymotionEmbedSurface
                                    surfacePlayer = handle
                                    trailerPlayer = handle
                                    if (trailerMuted) handle.mute() else handle.unMute()
                                    if (initialPlay && (!trailerPlaying || trailerUserPaused || trailerEnded || !requestTrailerFocus())) {
                                        handle.pause()
                                    }
                                },
                                onReady = {
                                    if (activeTrailerSurface === surfaceToken) {
                                        trailerReady = true
                                        trailerLoading = false
                                    }
                                },
                                onPlaying = {
                                    if (activeTrailerSurface === surfaceToken) {
                                        trailerRunning = true
                                        trailerEverStarted = true
                                        trailerLoading = false
                                        trailerError = ""
                                    }
                                },
                                onPlayingChanged = { playing ->
                                    if (activeTrailerSurface === surfaceToken && (trailerPlayer == null || trailerPlayer == surfacePlayer)) {
                                        if (playing && (trailerUserPaused || trailerEnded || !trailerPlaying)) {
                                            trailerRunning = false
                                            runCatching { surfacePlayer?.pause() }
                                        } else if (playing && !trailerMuted &&
                                            HayalAudioFocusCoordinator.currentOwner() != HayalAudioFocusCoordinator.Owner.PREVIEW &&
                                            !requestTrailerFocus()
                                        ) {
                                            trailerUserPaused = true
                                            trailerRunning = false
                                            runCatching { surfacePlayer?.pause() }
                                        } else {
                                            trailerRunning = playing
                                            if (playing) {
                                                trailerEverStarted = true
                                                trailerUserPaused = false
                                                trailerEnded = false
                                                trailerLoading = false
                                                trailerError = ""
                                            }
                                        }
                                    }
                                },
                                onLoadingChanged = { loading ->
                                    if (activeTrailerSurface === surfaceToken && (trailerPlayer == null || trailerPlayer == surfacePlayer)) {
                                        trailerLoading = loading
                                    }
                                },
                                onEnded = {
                                    if (activeTrailerSurface === surfaceToken && (trailerPlayer == null || trailerPlayer == surfacePlayer)) {
                                        trailerRunning = false
                                        trailerLoading = false
                                        trailerEnded = true
                                        trailerUserPaused = false
                                        releaseTrailerFocus()
                                    }
                                },
                                onPlayerReleased = {
                                    if (surfacePlayer != null && trailerPlayer == surfacePlayer) {
                                        trailerPlayer = null
                                        trailerReady = false
                                        trailerRunning = false
                                    }
                                    surfacePlayer = null
                                },
                                onError = { err ->
                                    if (activeTrailerSurface === surfaceToken) handleTrailerError(err)
                                },
                                onCurrentSecond = { sec ->
                                    if (activeTrailerSurface === surfaceToken && (trailerPlayer == null || trailerPlayer == surfacePlayer)) {
                                        trailerSecond = sec
                                    }
                                }
                            )
                        } else YouTubeStreamSurface(
                            videoId = trailerId,
                            autoPlay = initialPlay,
                            onPlayerReady = ready@{
                                if (activeTrailerSurface !== surfaceToken) return@ready
                                val handle = it.asTrailerHandle()
                                surfacePlayer = handle
                                trailerReady = true
                                trailerPlayer = handle
                                if (trailerMuted) handle.mute() else handle.unMute()

                            },
                            beforeAutoPlay = { active ->
                                val allowed=activeTrailerSurface === surfaceToken && trailerPlaying&&!trailerUserPaused&&!trailerEnded&&requestTrailerFocus()
                                if(trailerMuted)active.mute()
                                allowed
                            },
                            onPlayerError = { if (activeTrailerSurface === surfaceToken) handleTrailerError(it) },
                            onTap = {},
                            onPlayingChanged = { playing ->
                                if (activeTrailerSurface === surfaceToken && (trailerPlayer == null || trailerPlayer == surfacePlayer)) {
                                    if(playing && (trailerUserPaused || trailerEnded || !trailerPlaying)) {
                                        trailerRunning=false
                                        runCatching{surfacePlayer?.pause()}
                                    } else if (playing && !trailerMuted &&
                                        HayalAudioFocusCoordinator.currentOwner() != HayalAudioFocusCoordinator.Owner.PREVIEW &&
                                        !requestTrailerFocus()
                                    ) {
                                        trailerUserPaused = true
                                        trailerRunning = false
                                        runCatching { surfacePlayer?.pause() }
                                    } else {
                                        trailerRunning = playing
                                        if (playing) {
                                            trailerEverStarted = true
                                            trailerUserPaused = false
                                            trailerEnded = false
                                            trailerLoading = false
                                            trailerError = ""
                                        } // Buffering and transient player pauses are not user pause requests.
                                    }
                                }
                            },
                            onCurrentSecond = {
                                if (activeTrailerSurface === surfaceToken && (trailerPlayer == null || trailerPlayer == surfacePlayer)) {
                                    trailerSecond = it
                                }
                            },
                            embeddedTrailer=true,
                            startSecond=initialSecond,
                            onFullscreenRequest = { trailerFullscreen = !fullscreen },
                            onLoadingChanged = {
                                if (activeTrailerSurface === surfaceToken && (trailerPlayer == null || trailerPlayer == surfacePlayer)) {
                                    trailerLoading = it
                                }
                            },
                            onPlayerReleased = {
                                if (surfacePlayer != null && trailerPlayer == surfacePlayer) {
                                    trailerPlayer = null
                                    trailerReady = false
                                    trailerRunning = false
                                }
                                surfacePlayer = null
                            },
                            muted = trailerMuted,
                            onEnded = {
                                if (activeTrailerSurface === surfaceToken && (trailerPlayer == null || trailerPlayer === surfacePlayer)) {
                                    trailerRunning = false
                                    trailerLoading = false
                                    trailerEnded = true
                                    trailerUserPaused = false
                                    releaseTrailerFocus()
                                }
                            }
                        )
                    }
                    if (trailerEnded) {
                        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.62f)), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Box(
                                    Modifier.size(54.dp).clip(RoundedCornerShape(27.dp)).background(accent.copy(alpha = 0.92f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.Replay, "Tekrar oynat", tint = Color(0xFF0A0D12), modifier = Modifier.size(30.dp))
                                }
                                Text("Tekrar oynat", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    if (!trailerReady && trailerLoading && !trailerRunning && !trailerUserPaused) {
                        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.64f)), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                CircularProgressIndicator(color = accent, modifier = Modifier.size(30.dp), strokeWidth = 2.5.dp)
                                Text("Fragman yükleniyor…", color = Color.White, fontSize = 11.sp)
                            }
                        }
                    } else if (trailerReady && trailerLoading && !trailerRunning && !trailerUserPaused) {
                        Row(
                            Modifier
                                .align(Alignment.TopStart)
                                .padding(10.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color.Black.copy(alpha = 0.72f))
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            CircularProgressIndicator(color = accent, modifier = Modifier.size(13.dp), strokeWidth = 2.dp)
                            Text("Yükleniyor…", color = Color.White, fontSize = 10.sp)
                        }
                    }
                } else {
                    val previewThumb = activeCandidate?.thumbnailUrl?.takeIf { it.isNotBlank() }
                        ?: if (isDailymotion) "" else "https://i.ytimg.com/vi/$trailerId/hqdefault.jpg"
                    if (previewThumb.isNotBlank()) {
                        AsyncImage(
                            previewThumb,
                            "Fragman",
                            Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.42f)), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(
                                Modifier
                                    .size(54.dp)
                                    .clip(RoundedCornerShape(27.dp))
                                    .background(accent.copy(alpha = 0.90f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    if (trailerError.isBlank()) Icons.Rounded.PlayArrow else Icons.Rounded.Refresh,
                                    "Fragmanı oynat",
                                    tint = Color(0xFF0A0D12),
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                            if (trailerError.isNotBlank()) {
                                Text(
                                    if (HayalTrailerSupport.canRetryInline(trailerError)) "Tekrar dene" else "Başka fragman ara",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    val detailSectionId = "media_detail_${activeMedia.id}"
    val dialogShape = RoundedCornerShape(MediaDetailPresentation.layout(theme.id, 0f, 0f).radius.dp)
    Dialog(
        onDismissRequest = { dismissOrPop() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BackHandler(enabled = trailerFullscreen || mediaStack.size > 1) { dismissOrPop() }
        HayalDialogFocusGuard(dialogId = detailSectionId, firstFocusRequester = mainFocus)
        CompositionLocalProvider(LocalFocusSection provides detailSectionId) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize(0.96f)
                    .clip(dialogShape)
                    .background(homeBackgroundBrush(theme))
                    .border(1.dp, (if (theme.light) Color.Black else Color.White).copy(alpha = 0.14f), dialogShape)
            ) {
                val detailLayout = MediaDetailPresentation.layout(theme.id, maxWidth.value, maxHeight.value)
                val wide = detailLayout.wide
                val posterWidth = (maxWidth * detailLayout.posterFraction).coerceIn(112.dp, if(detailLayout.landscapeArtwork) 340.dp else 218.dp)
                val heroHeight = if (wide) (maxHeight * 0.54f).coerceIn(170.dp, 380.dp) else 250.dp

                if (!live) {
                    DetailGradientSurface(backdropUrl = backdrop, height = heroHeight)
                } else {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .background(
                                Brush.verticalGradient(
                                    listOf(accent.copy(alpha = 0.24f), Color.Transparent)
                                )
                            )
                    )
                }

                Column(modifier = Modifier.fillMaxSize()) {
                    // Minimal floating top bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (mediaStack.size > 1) {
                            DetailIconCircle(
                                icon = Icons.Rounded.ArrowBack,
                                contentDescription = "Önceki içerik",
                                focusKey = "detail_back_stack"
                            ) { dismissOrPop() }
                        }
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = "HayalOS  •  " + if (live) "Canlı TV" else if (isSeries) "Dizi" else "Film",
                                color = homeInk(theme).copy(alpha = 0.80f),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                        DetailIconCircle(
                            icon = if (favorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = if (favorite) "Favoriden çıkar" else "Favoriye ekle",
                            selected = favorite,
                            modifier = Modifier.focusRequester(headerFocus),
                            focusKey = "detail_favorite",
                            contentId = activeMedia.id
                        ) { toggleFavorite() }
                        if (!live) {
                            DetailIconCircle(
                                icon = if (watchlist) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = if (watchlist) "İzleme listesinden çıkar" else "İzleme listesine ekle",
                                selected = watchlist,
                                focusKey = "detail_watchlist",
                                contentId = activeMedia.id
                            ) {
                                watchlist = !watchlist
                                prefs.edit().putBoolean("watch.$listKey", watchlist).apply()
                            }
                        }
                        DetailIconCircle(
                            icon = Icons.Rounded.Info,
                            contentDescription = "İçerik bilgisi",
                            focusKey = "detail_info",
                            contentId = activeMedia.id
                        ) { infoDialog = true }
                        DetailIconCircle(
                            icon = Icons.Rounded.Close,
                            contentDescription = "Kapat",
                            focusKey = "detail_close",
                            contentId = activeMedia.id
                        ) {
                            stopTrailer()
                            onDismiss()
                        }
                    }

                    if (live) {
                        // Upgraded Live TV Detail Layout
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .padding(bottom = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(if (wide) 76.dp else 60.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color.Black.copy(alpha = 0.45f))
                                        .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(14.dp))
                                        .padding(6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (poster.isNotBlank()) AsyncImage(poster, title, Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
                                    else Icon(Icons.Rounded.LiveTv, null, tint = accent, modifier = Modifier.size(30.dp))
                                }
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(title, color = homeInk(theme), fontSize = if (wide) 24.sp else 19.sp, fontWeight = FontWeight.Black, maxLines = 2)
                                    Text(chosen.sourceName.ifBlank { chosen.subtitle }, color = homeMuted(theme), fontSize = 12.sp, maxLines = 1)
                                }
                            }
                            Row(
                                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).focusGroup(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                DetailButton("Yayın akışı", Icons.Rounded.DateRange, Modifier.widthIn(min = 124.dp), focusKey = "detail_epg_jump") { guideFocus.safeRequest() }
                                if (playableSources.isNotEmpty()) {
                                    DetailButton("Kaynak", Icons.Rounded.SwapHoriz, Modifier.widthIn(min = 114.dp), focusKey = "detail_live_source") { sourceDialog = true }
                                }
                                if (canRecordChosen) {
                                    DetailButton("Kaydet", Icons.Rounded.FiberManualRecord, Modifier.widthIn(min = 110.dp), focusKey = "detail_live_record") {
                                        ctx.getSharedPreferences("hayal_detail_record", Context.MODE_PRIVATE).edit()
                                            .putString("source", chosen.sourceId)
                                            .putString("item", chosen.sourceItemId)
                                            .putLong("at", System.currentTimeMillis()).apply()
                                        play()
                                    }
                                }
                            }

                            @Composable
                            fun currentPanel(mod: Modifier) {
                                Column(
                                    mod
                                        .clip(RoundedCornerShape(16.dp))
                                        .background((if (theme.light) Color.Black else Color.White).copy(alpha = 0.06f))
                                        .border(1.dp, (if (theme.light) Color.Black else Color.White).copy(alpha = 0.12f), RoundedCornerShape(16.dp))
                                        .padding(14.dp)
                                        .verticalScroll(rememberScrollState()),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    DetailTag(if (current != null) "● Şimdi yayında" else "Yayın bilgisi", gold = current != null)
                                    Text(current?.title ?: "Şu an için EPG kaydı yok", color = homeInk(theme), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                    current?.let { p ->
                                        val progress = ((now - p.startMillis).toFloat() / (p.endMillis - p.startMillis).coerceAtLeast(1)).coerceIn(0f, 1f)
                                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text(timeFormat.format(Date(p.startMillis)), fontSize = 11.sp, color = homeInk(theme))
                                            LinearProgressIndicator(progress = { progress }, modifier = Modifier.weight(1f).clip(RoundedCornerShape(999.dp)), color = accent)
                                            Text(timeFormat.format(Date(p.endMillis)), fontSize = 11.sp, color = homeInk(theme))
                                        }
                                    }
                                    current?.category?.takeIf { it.isNotBlank() }?.let { DetailTag(it) }
                                    current?.description?.takeIf { it.isNotBlank() }?.let {
                                        Text(it, color = homeInk(theme).copy(alpha = 0.90f), fontSize = 13.sp, lineHeight = 19.sp)
                                    }
                                    Text("Sonraki: ${next?.title ?: "Bilinmiyor"}", color = homeMuted(theme), fontSize = 12.sp)
                                    DetailTrackLine("Ses", tracks?.audio, tracks?.checked == true)
                                    DetailTrackLine("Altyazı", tracks?.subtitles, tracks?.checked == true)
                                    DetailButton(primaryLabel, if(canOpenChosen) Icons.Rounded.PlayArrow else Icons.Rounded.Info, Modifier.fillMaxWidth().focusRequester(mainFocus), primary = true, focusKey = "detail_play") { play() }
                                }
                            }

                            @Composable
                            fun guidePanel(mod: Modifier) {
                                Column(
                                    mod
                                        .clip(RoundedCornerShape(16.dp))
                                        .background((if (theme.light) Color.Black else Color.White).copy(alpha = 0.05f))
                                        .border(1.dp, (if (theme.light) Color.Black else Color.White).copy(alpha = 0.10f), RoundedCornerShape(16.dp))
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("Yayın akışı (EPG)", color = homeInk(theme), fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                        DetailButton(if (day == 0) "Bugün" else "Yarın", Icons.Rounded.DateRange, Modifier.widthIn(min = 104.dp).focusRequester(guideFocus)) { day = 1 - day }
                                    }
                                    val cal = java.util.Calendar.getInstance().apply {
                                        timeInMillis = now
                                        set(java.util.Calendar.HOUR_OF_DAY, 0)
                                        set(java.util.Calendar.MINUTE, 0)
                                        set(java.util.Calendar.SECOND, 0)
                                        set(java.util.Calendar.MILLISECOND, 0)
                                        add(java.util.Calendar.DATE, day)
                                    }
                                    val from = cal.timeInMillis
                                    cal.add(java.util.Calendar.DATE, 1)
                                    val until = cal.timeInMillis
                                    val rows = matched.filter { it.endMillis > maxOf(from, now) && it.startMillis < until }
                                    if (epgLoading) Text("Yayın akışı yükleniyor…", color = homeMuted(theme), fontSize = 12.sp)
                                    else if (rows.isEmpty()) Text("Bu kaynakta bu gün için yayın akışı bulunamadı.", color = homeMuted(theme), fontSize = 12.sp)
                                    Column(
                                        Modifier.weight(1f, false).verticalScroll(rememberScrollState()).focusGroup(),
                                        verticalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        rows.take(100).forEachIndexed { epgIdx, p ->
                                            FocusBox(
                                                Modifier.fillMaxWidth().heightIn(min = 42.dp),
                                                RoundedCornerShape(10.dp),
                                                bareSurface = true,
                                                scaleOnFocus = false,
                                                focusKey = "detail_epg_${p.startMillis}",
                                                contentId = "${p.startMillis}|${p.title}",
                                                focusIndex = epgIdx,
                                                onClick = { program = p }
                                            ) { focused ->
                                                Row(
                                                    Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .background(
                                                            when {
                                                                focused -> accent.copy(alpha = 0.30f)
                                                                p == current -> accent.copy(alpha = 0.16f)
                                                                else -> (if (theme.light) Color.Black else Color.White).copy(alpha = 0.04f)
                                                            }
                                                        )
                                                        .border(if (focused) 2.dp else 0.dp, accent, RoundedCornerShape(10.dp))
                                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Text("${timeFormat.format(Date(p.startMillis))} – ${timeFormat.format(Date(p.endMillis))}", color = homeMuted(theme), fontSize = 11.sp, modifier = Modifier.width(88.dp))
                                                    if (p == current || p == next) DetailTag(if (p == current) "Şimdi" else "Sonraki", gold = p == current)
                                                    Text(p.title, color = homeInk(theme), fontSize = 12.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f), maxLines = 2)
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            if (!detailLayout.stackedGuide) {
                                Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(detailLayout.spacing.dp)) {
                                    if (detailLayout.guideFirst) {
                                        guidePanel(Modifier.weight(1.12f).fillMaxHeight())
                                        currentPanel(Modifier.weight(0.88f).fillMaxHeight())
                                    } else {
                                        currentPanel(Modifier.weight(0.95f).fillMaxHeight())
                                        guidePanel(Modifier.weight(1.05f).fillMaxHeight())
                                    }
                                }
                            } else {
                                Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    currentPanel(Modifier.fillMaxWidth().heightIn(max = 340.dp))
                                    guidePanel(Modifier.fillMaxWidth().height(340.dp))
                                }
                            }
                        }
                    } else {
                        // Netflix / Apple TV Quality Movie & Series Detail Layout
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = detailLayout.horizontalPadding.dp)
                                .padding(bottom = 22.dp),
                            verticalArrangement = Arrangement.spacedBy(detailLayout.spacing.dp)
                        ) {
                            // The same real content and actions, with distinct theme geometry.
                            @Composable
                            fun heroPoster(pictureModifier: Modifier) {
                                Box(
                                    modifier = pictureModifier
                                        .then(if (detailLayout.landscapeArtwork) Modifier.aspectRatio(16f/9f) else Modifier.aspectRatio(2f/3f))
                                        .clip(RoundedCornerShape(detailLayout.radius.dp))
                                        .background(Color.Black.copy(alpha = 0.55f))
                                         .border(1.dp, (if(theme.light) Color.Black else Color.White).copy(alpha = 0.16f), RoundedCornerShape(detailLayout.radius.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    val artwork = if (detailLayout.landscapeArtwork) backdrop else poster
                                    if (artwork.isNotBlank()) {
                                        AsyncImage(artwork, title, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                                    } else {
                                        Icon(if (isSeries) Icons.Rounded.Tv else Icons.Rounded.Movie, null, tint = accent, modifier = Modifier.size(38.dp))
                                    }
                                }
                            }

                            @Composable
                            fun heroInformation(informationModifier: Modifier) {
                                Column(
                                    modifier = informationModifier,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = title,
                                        color = homeInk(theme),
                                        fontSize = if (wide) 30.sp else 21.sp,
                                        fontWeight = FontWeight.Black,
                                        lineHeight = if (wide) 34.sp else 25.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val originalTitle = metadata?.originalTitle.orEmpty()
                                    if (originalTitle.isNotBlank() && HayalMediaDetailMetadata.normalized(originalTitle) != HayalMediaDetailMetadata.normalized(title)) {
                                        Text(
                                            originalTitle,
                                            color = homeMuted(theme),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        val rating = metadata?.rating.orEmpty()
                                        if (rating.isNotBlank()) DetailTag("IMDb $rating", gold = true)
                                        else if (activeMedia.rating.isNotBlank()) DetailTag(activeMedia.rating, gold = true)
                                        listOf(
                                            metadata?.year.orEmpty().ifBlank { activeMedia.releaseYear },
                                            metadata?.runtime.orEmpty()
                                        ).filter { it.isNotBlank() }.forEach { DetailTag(detailTurkishLabel(it)) }
                                        if (isSeries) {
                                            val eps = metadata?.episodes.orEmpty()
                                            val sc = eps.map { it.season }.filter { it > 0 }.distinct().size
                                            if (sc > 0) DetailTag("$sc Sezon • ${eps.size} Bölüm")
                                        }
                                        metadata?.genres.orEmpty()
                                            .ifEmpty { activeMedia.genres.split(',').filter { it.isNotBlank() } }
                                            .take(4)
                                            .forEach { DetailTag(detailTurkishLabel(it)) }
                                    }
                                    Text(
                                        when {
                                            !canOpenChosen -> "Yerel oynatılabilir kaynak yok"
                                            chosen.intentUri.startsWith("https://www.justwatch.com/") -> "Yayın platformu araması"
                                            chosen.sourceName.isNotBlank() -> "Seçili kaynak: ${chosen.sourceName}"
                                            else -> "Kaynak: ${chosen.subtitle.ifBlank { "Seçili içerik" }}"
                                        },
                                        color = homeMuted(theme), fontSize = 12.sp,
                                        maxLines = 2, overflow = TextOverflow.Ellipsis
                                    )
                                    if (!isSeries && metadata?.collectionFilms.orEmpty().isNotEmpty()) {
                                        Text(
                                            "${metadata?.collectionName.orEmpty()} • ${metadata?.collectionFilms.orEmpty().size} film",
                                            color = accent,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    Text(
                                        description.ifBlank { if(synopsisTranslating) "Türkçe açıklama hazırlanıyor…" else if (lookupDone && synopsisSource.isNotBlank()) "Türkçe konu bilgisi henüz alınamadı. Çeviri bileşenini ve ağ bağlantısını kontrol et." else if(lookupDone) "Konu bilgisi bulunamadı." else "Türkçe içerik bilgileri yükleniyor…" },
                                        color = homeInk(theme).copy(alpha = 0.88f),
                                        fontSize = 13.sp,
                                        lineHeight = 19.sp,
                                        maxLines = if (wide) 3 else 4,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if(description.isBlank()&&synopsisSource.isNotBlank()&&lookupDone&&!synopsisTranslating){
                                        DetailButton("Türkçe açıklamayı yeniden al",Icons.Rounded.Refresh,Modifier.fillMaxWidth(),focusKey="detail_synopsis_retry"){
                                            if(!HayalComponents.isInstalled(ctx,HayalComponent.TRANSLATION))HayalComponents.openInstaller(ctx,HayalComponent.TRANSLATION) else synopsisRetry++
                                        }
                                    }
                                    if (description.length > 170) {
                                        FocusBox(
                                            modifier = Modifier.widthIn(min = 120.dp),
                                            shape = RoundedCornerShape(8.dp),
                                            bareSurface = true,
                                            scaleOnFocus = false,
                                            focusKey = "detail_synopsis_more",
                                            onClick = { synopsis = true }
                                        ) {
                                            Text(
                                                "Devamını oku →",
                                                color = accent,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.padding(vertical = 4.dp)
                                            )
                                        }
                                    }
                                    resumeEntry?.let { entry ->
                                        val frac = (entry.positionMs.toFloat() / entry.durationMs.coerceAtLeast(1L)).coerceIn(0f, 1f)
                                        Row(
                                            Modifier.fillMaxWidth(if (wide) 0.65f else 1f),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            LinearProgressIndicator(
                                                progress = { frac },
                                                modifier = Modifier.weight(1f).height(4.dp).clip(RoundedCornerShape(999.dp)),
                                                color = accent,
                                                trackColor = (if (theme.light) Color.Black else Color.White).copy(alpha = 0.16f)
                                            )
                                            Text(
                                                "%${(frac * 100).toInt()} izlendi",
                                                color = homeMuted(theme),
                                                fontSize = 10.sp
                                            )
                                        }
                                    }
                                    if (wide) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            DetailButton(
                                                label = primaryLabel,
                                                icon = if (canOpenChosen) Icons.Rounded.PlayArrow else Icons.Rounded.Search,
                                                modifier = Modifier.widthIn(min = 152.dp).focusRequester(mainFocus),
                                                primary = true,
                                                focusKey = "detail_play",
                                                contentId = activeMedia.id
                                            ) { play() }
                                            if (trailerId.isNotBlank()) {
                                                DetailButton(
                                                    label = if (trailerPlaying) "Fragmanı kapat" else "Fragman",
                                                    icon = if (trailerPlaying) Icons.Rounded.Stop else Icons.Rounded.SmartDisplay,
                                                    modifier = Modifier.widthIn(min = 132.dp),
                                                    selected = trailerPlaying,
                                                    focusKey = "detail_trailer_play",
                                                    contentId = trailerId
                                                ) {
                                                    if (trailerPlaying) stopTrailer()
                                                    else {
                                                        toggleTrailerPlayback()
                                                        trailerFocus.safeRequest()
                                                    }
                                                }
                                            }
                                            if (isSeries) {
                                                DetailButton(
                                                    label = "Bölümler",
                                                    icon = Icons.Rounded.List,
                                                    modifier = Modifier.widthIn(min = 118.dp),
                                                    focusKey = "detail_episodes",
                                                    contentId = activeMedia.id
                                                ) { showEpisodes = true }
                                            }
                                            if (playableSources.isNotEmpty()) {
                                                DetailButton(
                                                    label = "Kaynaklar (${playableSources.size})",
                                                    icon = Icons.Rounded.SwapHoriz,
                                                    modifier = Modifier.widthIn(min = 110.dp),
                                                    focusKey = "detail_source_btn"
                                                ) { sourceDialog = true }
                                            }
                                        }
                                    }
                                }
                            }

                            if (detailLayout.heroStacked) {
                                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    heroPoster(Modifier.fillMaxWidth())
                                    heroInformation(Modifier.fillMaxWidth())
                                }
                            } else {
                                Row(
                                    Modifier.fillMaxWidth().padding(top = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(detailLayout.spacing.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (detailLayout.posterOnRight) {
                                        heroInformation(Modifier.weight(1f))
                                        heroPoster(Modifier.width(posterWidth))
                                    } else {
                                        heroPoster(Modifier.width(posterWidth))
                                        heroInformation(Modifier.weight(1f))
                                    }
                                }
                            }

                            // Compact mobile CTA strip
                            if (!wide) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    DetailButton(
                                        label = primaryLabel,
                                        icon = if (canOpenChosen) Icons.Rounded.PlayArrow else Icons.Rounded.Search,
                                        modifier = Modifier.fillMaxWidth().focusRequester(mainFocus),
                                        primary = true,
                                        focusKey = "detail_play",
                                        contentId = activeMedia.id
                                    ) { play() }
                                    Row(
                                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        if (trailerId.isNotBlank()) {
                                            DetailButton(
                                                label = if (trailerPlaying) "Fragmanı kapat" else "Fragman",
                                                icon = if (trailerPlaying) Icons.Rounded.Stop else Icons.Rounded.SmartDisplay,
                                                modifier = Modifier.widthIn(min = 128.dp),
                                                selected = trailerPlaying,
                                                focusKey = "detail_trailer_play",
                                                contentId = trailerId
                                            ) {
                                                if (trailerPlaying) stopTrailer()
                                                else {
                                                    toggleTrailerPlayback()
                                                    trailerFocus.safeRequest()
                                                }
                                            }
                                        }
                                        if (isSeries) {
                                            DetailButton("Bölümler", Icons.Rounded.List, Modifier.widthIn(min = 116.dp), focusKey = "detail_episodes", contentId = activeMedia.id) {
                                                showEpisodes = true
                                            }
                                        }
                                        if (playableSources.isNotEmpty()) {
                                            DetailButton("Kaynaklar (${playableSources.size})", Icons.Rounded.SwapHoriz, Modifier.widthIn(min = 132.dp), focusKey = "detail_source_btn") {
                                                sourceDialog = true
                                            }
                                        }
                                    }
                                }
                            }

                            // Cinematic Trailer Section with full controls & official fallback chips
                            if (trailerId.isNotBlank()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background((if (theme.light) Color.Black else Color.White).copy(alpha = 0.05f))
                                        .border(1.dp, (if (theme.light) Color.Black else Color.White).copy(alpha = 0.10f), RoundedCornerShape(16.dp))
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        DetailSection("Fragman", HayalTrailerSupport.languageDisplayTurkish(trailerLanguage), Modifier.weight(1f).padding(end = 8.dp))
                                        val currentCandidate = trailerCandidates.firstOrNull { it.videoId == trailerId }
                                        DetailButton(
                                            HayalTrailerSupport.openLabelFor(currentCandidate),
                                            Icons.Rounded.OpenInNew,
                                            Modifier.widthIn(min = 148.dp),
                                            focusKey = "detail_trailer_open_yt",
                                            contentId = trailerId
                                        ) { HayalTrailerSupport.watchUrlFor(currentCandidate)?.let(::openUrl) }
                                    }

                                    if (trailerCandidates.size > 1) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            trailerCandidates.forEachIndexed { idx, candidate ->
                                                val active = candidate.videoId == trailerId
                                                val langText = HayalTrailerSupport.languageDisplayTurkish(candidate.language)
                                                val providerSuffix = if (candidate.provider.equals(HayalTrailerSupport.PROVIDER_DAILYMOTION, true)) " • DM" else ""
                                                val badge = (if (candidate.official) "$langText • Resmi" else langText) + providerSuffix
                                                DetailButton(
                                                    label = badge + if (candidate.isTeaser) " (Tanıtım)" else "",
                                                    icon = if (active) Icons.Rounded.CheckCircle else Icons.Rounded.SmartDisplay,
                                                    selected = active,
                                                    modifier = Modifier.widthIn(min = 128.dp),
                                                    focusKey = "detail_trailer_cand_$idx",
                                                    contentId = candidate.videoId,
                                                    focusIndex = idx
                                                ) { selectTrailerCandidate(candidate, autoStart = trailerPlaying) }
                                            }
                                        }
                                    }

                                    if (wide) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            if (!trailerFullscreen) {
                                                trailerSurface(
                                                    Modifier
                                                        .width(340.dp)
                                                        .aspectRatio(16f / 9f)
                                                        .focusRequester(trailerFocus),
                                                    false
                                                )
                                            } else {
                                                Box(
                                                    Modifier.width(340.dp).aspectRatio(16f / 9f).clip(RoundedCornerShape(14.dp)).background(Color.Black),
                                                    contentAlignment = Alignment.Center
                                                ) { Text("Tam ekranda oynatılıyor", color = Color.White, fontSize = 12.sp) }
                                            }
                                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                if (trailerError.isNotBlank()) {
                                                    Text(HayalTrailerSupport.mapErrorTurkish(trailerError), color = Color(0xFFFFC982), fontSize = 12.sp, lineHeight = 17.sp)
                                                    DetailButton(if (HayalTrailerSupport.canRetryInline(trailerError)) "Tekrar dene" else "Başka fragman ara", Icons.Rounded.Refresh, Modifier.widthIn(min = 136.dp), focusKey = "detail_trailer_retry", contentId = trailerId) {
                                                        retryTrailer()
                                                    }
                                                } else {
                                                    Text(
                                                        when {
                                                            trailerEnded -> "Fragman bitti • Tekrar oynatabilirsiniz"
                                                            trailerRunning -> "Oynatılıyor • ${HayalTrailerSupport.formatSeconds(trailerSecond)}"
                                                            trailerLoading -> "Fragman yükleniyor…"
                                                            trailerUserPaused -> "Duraklatıldı • ${HayalTrailerSupport.formatSeconds(trailerSecond)}"
                                                            trailerPlaying -> "Oynatma bekleniyor…"
                                                            else -> "Önce resmi Türkçe fragman, yoksa orijinal fragman yüklenir."
                                                        },
                                                        color = homeMuted(theme),
                                                        fontSize = 12.sp
                                                    )
                                                }
                                                Row(
                                                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    DetailTransportButton(Icons.Rounded.Replay10, "10 saniye geri", "detail_trailer_rew") { seekTrailerBy(-10f) }
                                                    DetailTransportButton(
                                                        when {
                                                            trailerEnded -> Icons.Rounded.Replay
                                                            trailerRunning -> Icons.Rounded.Pause
                                                            else -> Icons.Rounded.PlayArrow
                                                        },
                                                        when {
                                                            trailerEnded -> "Tekrar oynat"
                                                            trailerRunning -> "Fragmanı duraklat"
                                                            else -> "Fragmanı sürdür"
                                                        },
                                                        "detail_trailer_toggle"
                                                    ) { toggleTrailerPlayback() }
                                                    DetailTransportButton(Icons.Rounded.Forward10, "10 saniye ileri", "detail_trailer_fwd") { seekTrailerBy(10f) }
                                                    DetailTransportButton(
                                                        if (trailerMuted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                                                        if (trailerMuted) "Sesi aç" else "Sessiz",
                                                        "detail_trailer_mute"
                                                    ) { toggleTrailerMute() }
                                                    DetailTransportButton(Icons.Rounded.Fullscreen, "Tam ekran", "detail_trailer_fs") {
                                                        if (!trailerPlaying) {
                                                            if (!requestTrailerFocus()) return@DetailTransportButton
                                                            trailerError = ""; trailerReady = false; trailerLoading = true; trailerUserPaused = false; trailerEverStarted = false; trailerEnded = false; trailerPlaying = true
                                                        }
                                                        trailerFullscreen = true
                                                    }
                                                    if (trailerPlaying) {
                                                        DetailTransportButton(Icons.Rounded.Close, "Fragmanı durdur", "detail_trailer_stop") { stopTrailer() }
                                                    }
                                                }
                                            }
                                        }
                                    } else {
                                        if (!trailerFullscreen) {
                                            trailerSurface(Modifier.fillMaxWidth().aspectRatio(16f / 9f).focusRequester(trailerFocus), false)
                                        } else {
                                            Box(
                                                Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(RoundedCornerShape(14.dp)).background(Color.Black),
                                                contentAlignment = Alignment.Center
                                            ) { Text("Tam ekranda oynatılıyor", color = Color.White, fontSize = 12.sp) }
                                        }
                                        if (trailerError.isNotBlank()) {
                                            Text(HayalTrailerSupport.mapErrorTurkish(trailerError), color = Color(0xFFFFC982), fontSize = 11.sp, lineHeight = 16.sp)
                                            DetailButton(if (HayalTrailerSupport.canRetryInline(trailerError)) "Tekrar dene" else "Başka fragman ara", Icons.Rounded.Refresh, Modifier.widthIn(min = 136.dp), focusKey = "detail_trailer_retry", contentId = trailerId) {
                                                retryTrailer()
                                            }
                                        } else {
                                            Text(
                                                when {
                                                    trailerEnded -> "Fragman bitti • Tekrar oynatabilirsiniz"
                                                    trailerRunning -> "Oynatılıyor • ${HayalTrailerSupport.formatSeconds(trailerSecond)}"
                                                            trailerLoading -> "Fragman yükleniyor…"
                                                            trailerUserPaused -> "Duraklatıldı • ${HayalTrailerSupport.formatSeconds(trailerSecond)}"
                                                            trailerPlaying -> "Oynatma bekleniyor…"
                                                    else -> "Önce resmi Türkçe fragman, yoksa orijinal fragman yüklenir."
                                                },
                                                color = homeMuted(theme),
                                                fontSize = 11.sp
                                            )
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            DetailTransportButton(Icons.Rounded.Replay10, "10 saniye geri", "detail_trailer_rew") { seekTrailerBy(-10f) }
                                            DetailTransportButton(
                                                when {
                                                    trailerEnded -> Icons.Rounded.Replay
                                                    trailerRunning -> Icons.Rounded.Pause
                                                    else -> Icons.Rounded.PlayArrow
                                                },
                                                when {
                                                    trailerEnded -> "Tekrar oynat"
                                                    trailerRunning -> "Fragmanı duraklat"
                                                    else -> "Fragmanı sürdür"
                                                },
                                                "detail_trailer_toggle"
                                            ) { toggleTrailerPlayback() }
                                            DetailTransportButton(Icons.Rounded.Forward10, "10 saniye ileri", "detail_trailer_fwd") { seekTrailerBy(10f) }
                                            DetailTransportButton(
                                                if (trailerMuted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                                                if (trailerMuted) "Sesi aç" else "Sessiz",
                                                "detail_trailer_mute"
                                            ) { toggleTrailerMute() }
                                            DetailTransportButton(Icons.Rounded.Fullscreen, "Tam ekran", "detail_trailer_fs") {
                                                if (!trailerPlaying) {
                                                    if (!requestTrailerFocus()) return@DetailTransportButton
                                                    trailerError = ""; trailerReady = false; trailerLoading = true; trailerUserPaused = false; trailerEverStarted = false; trailerEnded = false; trailerPlaying = true
                                                }
                                                trailerFullscreen = true
                                            }
                                            if (trailerPlaying) {
                                                DetailTransportButton(Icons.Rounded.Close, "Fragmanı durdur", "detail_trailer_stop") { stopTrailer() }
                                            }
                                        }
                                    }
                                }
                            } else if (!lookupDone || discoveryLoading) {
                                Text("Fragman aranıyor…", fontSize = 12.sp, color = homeMuted(theme))
                            } else if (!live) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background((if (theme.light) Color.Black else Color.White).copy(alpha = 0.05f))
                                        .border(1.dp, (if (theme.light) Color.Black else Color.White).copy(alpha = 0.10f), RoundedCornerShape(14.dp))
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(Icons.Rounded.SmartDisplay, null, tint = homeMuted(theme), modifier = Modifier.size(26.dp))
                                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text("Fragman bulunamadı", color = homeInk(theme), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        Text(
                                            "Bu içerik için gömülü oynatmaya izinli resmi fragman şu an kullanılamıyor.",
                                            color = homeMuted(theme),
                                            fontSize = 11.sp,
                                            lineHeight = 15.sp
                                        )
                                    }
                                    DetailButton(
                                        label = "Tekrar ara",
                                        icon = Icons.Rounded.Refresh,
                                        modifier = Modifier.widthIn(min = 120.dp),
                                        focusKey = "detail_trailer_search_again"
                                    ) { discoveryRevision++ }
                                }
                            }

                            // Audio & Subtitle tracks
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background((if (theme.light) Color.Black else Color.White).copy(alpha = 0.05f))
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                DetailTrackLine("Ses / Dil", tracks?.audio, tracks?.checked == true)
                                DetailTrackLine("Altyazı", tracks?.subtitles, tracks?.checked == true)
                                if (trackChecking) Text("Seçili kaynağın ses ve altyazı izleri denetleniyor…", fontSize = 10.sp, color = homeMuted(theme))
                                else if (trackAttempted && tracks == null) Text("Bu kaynakta dil izleri önceden okunamadı; oynatıcıda kontrol edilecek.", fontSize = 10.sp, color = homeMuted(theme))
                            }

                            // Watch sources rail
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    DetailSection("İzleme kaynakları", "${playableSources.size}", Modifier.weight(1f).padding(end = 8.dp))
                                    if (!live) {
                                        DetailButton(
                                            label = if (catalogScanning) "Taranıyor…" else "Yeniden tara",
                                            icon = Icons.Rounded.Refresh,
                                            modifier = Modifier.widthIn(min = 136.dp),
                                            focusKey = "detail_rescan"
                                        ) {
                                            if (!catalogScanning) catalogScanRevision++
                                        }
                                    }
                                }
                                if (playableSources.isEmpty()) {
                                    Text("Oynatılabilir yerel kaynak bulunamadı. Yayın yerini arayabilir veya yeniden tarayabilirsiniz.", color = homeMuted(theme), fontSize = 12.sp)
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState())
                                        .focusGroup(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    sources.forEachIndexed { srcIdx, item ->
                                        if (!canOpen(item)) return@forEachIndexed
                                        val active = detailSourceKey(item) == detailSourceKey(chosen)
                                        DetailButton(
                                            label = detailTurkishLabel(item.sourceName.ifBlank { item.subtitle.ifBlank { "Kaynak" } }),
                                            icon = if (active) Icons.Rounded.CheckCircle else Icons.Rounded.PlayArrow,
                                            modifier = Modifier.widthIn(min = 140.dp),
                                            selected = active,
                                            focusKey = "detail_source_$srcIdx",
                                            contentId = detailSourceKey(item),
                                            focusIndex = srcIdx
                                        ) { chosen = item }
                                    }
                                }
                            }

                            // Inline Series Seasons & Episodes shelf
                            if (isSeries && metadata?.episodes.orEmpty().isNotEmpty()) {
                                val episodes = metadata!!.episodes
                                val seasons = episodes.map { it.season }.distinct().sorted()
                                val currentSeason = MediaDetailPresentation.selectedSeason(seasons, season)
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        DetailSection("Bölümler", "${seasons.size} sezon", Modifier.weight(1f).padding(end = 8.dp))
                                        DetailButton("Tümünü aç", Icons.Rounded.List, Modifier.widthIn(min = 122.dp), focusKey = "detail_eps_all") {
                                            showEpisodes = true
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        seasons.forEach { n ->
                                            DetailButton(
                                                "Sezon $n",
                                                Icons.Rounded.List,
                                                Modifier.widthIn(min = 102.dp),
                                                selected = currentSeason == n,
                                                focusKey = "detail_inline_season_$n",
                                                contentId = "$n"
                                            ) { season = n }
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).focusGroup(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        episodes.filter { it.season == currentSeason }.take(24).forEachIndexed { idx, ep ->
                                            DetailEpisodeCard(ep, idx) {
                                                season = ep.season
                                                highlightedEpisode = ep.number
                                                showEpisodes = true
                                            }
                                        }
                                    }
                                }
                            }

                            // Cast & Crew portrait rail
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    DetailSection("Oyuncular", if (actors.isNotEmpty()) "${actors.size}" else "", Modifier.weight(1f).padding(end = 8.dp))
                                    if (actors.isNotEmpty()) {
                                        DetailButton("Tüm kadro", Icons.Rounded.People, Modifier.widthIn(min = 122.dp), focusKey = "detail_all_cast") {
                                            showCast = true
                                        }
                                    }
                                }
                                if (actors.isEmpty()) {
                                    Text("Oyuncu bilgisi bulunamadı.", fontSize = 12.sp, color = homeMuted(theme))
                                } else {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).focusGroup(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        actors.take(16).forEachIndexed { actorIdx, actor ->
                                            DetailActorPortraitCard(actor, actorIdx) { showCast = true }
                                        }
                                    }
                                }
                                if (actorImagesLoading) {
                                    Text("Eksik oyuncu görselleri Wikimedia üzerinden aranıyor…", fontSize = 10.sp, color = homeMuted(theme))
                                }
                            }

                            // Movie collection films
                            if (!isSeries && metadata?.collectionFilms.orEmpty().isNotEmpty()) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    DetailSection("Film serisi", metadata?.collectionName.orEmpty())
                                    metadata?.collectionFilms.orEmpty().forEachIndexed { index, name ->
                                        Text("${index + 1}. $name", color = homeInk(theme).copy(alpha = 0.88f), fontSize = 12.sp)
                                    }
                                }
                            }

                            // Real Similar Content shelf from local HayTvHomeIndex
                            if (similarItems.isNotEmpty()) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    DetailSection("Benzer içerikler", "${similarItems.size}")
                                    Row(
                                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).focusGroup(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        similarItems.forEachIndexed { idx, sim ->
                                            DetailSimilarCard(sim, idx) {
                                                stopTrailer()
                                                mediaStack = mediaStack + sim
                                            }
                                        }
                                    }
                                }
                            }

                            // Watch providers
                            val providers = (metadata?.providers.orEmpty() + extraProviders)
                                .groupBy { HayalMediaDetailMetadata.normalized(it.name) + "|" + it.access }
                                .values.map { group ->
                                    val local = group.firstOrNull { it.regionVerified } ?: group.first()
                                    local.copy(url = local.url.ifBlank { group.firstOrNull { it.url.isNotBlank() }?.url.orEmpty() })
                                }
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                DetailSection("Nerede izlenir?")
                                if (providers.isNotEmpty()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).focusGroup(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        providers.forEachIndexed { provIdx, provider ->
                                            val uri = provider.url.ifBlank { metadata?.providerLink.orEmpty() }
                                            DetailButton(
                                                provider.name + " • " + detailTurkishLabel(provider.access) + if (provider.regionVerified) " • TR" else "",
                                                Icons.Rounded.PlayArrow,
                                                Modifier.widthIn(min = 160.dp),
                                                focusKey = "detail_provider_$provIdx",
                                                contentId = "${provider.name}|${provider.access}",
                                                focusIndex = provIdx
                                            ) { openUrl(uri.ifBlank { "https://www.justwatch.com/tr/arama?q=${Uri.encode(title)}" }) }
                                        }
                                    }
                                    Text(
                                        "TMDB / JustWatch: TR işaretli sonuçlar Türkiye kataloğuna aittir. WatchHub bağlantılarında ülke ve bölüm erişimi ayrıca kontrol edilir.",
                                        fontSize = 10.sp,
                                        color = homeMuted(theme)
                                    )
                                } else {
                                    Text("Platform bilgisi henüz doğrulanamadı.", color = homeMuted(theme), fontSize = 11.sp)
                                }
                                val searchTitle = metadata?.turkishTitle.orEmpty().ifBlank { title }
                                DetailButton("Türkiye platformlarında ara", Icons.Rounded.Search, Modifier.fillMaxWidth(), focusKey = "detail_justwatch_search", contentId = activeMedia.id) {
                                    openUrl("https://www.justwatch.com/tr/arama?q=${Uri.encode(searchTitle)}")
                                }
                            }

                            // Cinema & showtimes for movies
                            if (!isSeries) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    DetailSection("Sinema ve seanslar")
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        DetailButton("Güncel vizyon", Icons.Rounded.Movie, Modifier.weight(1f), focusKey = "detail_cinema_biletinial") {
                                            openUrl("https://biletinial.com/tr-tr/sinema/")
                                        }
                                        DetailButton("Sinema seansları", Icons.Rounded.DateRange, Modifier.weight(1f), focusKey = "detail_cinema_beyazperde") {
                                            openUrl("https://www.beyazperde.com/sinemalar/")
                                        }
                                    }
                                    Text("Salon ve seans bilgisi canlı bilet sağlayıcısından kontrol edilir; film vizyonda varsayılmaz.", color = homeMuted(theme), fontSize = 10.sp)
                                }
                            }

                            // YouTube full movie options (trusted channels only)
                            val fullMovies = discoveredVideos.filter { it.fullMovie }
                            if (fullMovies.isNotEmpty()) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    DetailSection("YouTube • Tam film seçenekleri")
                                    fullMovies.forEachIndexed { vIdx, v ->
                                        DetailButton("${v.title} • ${v.channel}", Icons.Rounded.PlayArrow, Modifier.fillMaxWidth(), focusKey = "detail_yt_full_$vIdx", contentId = v.id, focusIndex = vIdx) {
                                            playYouTube(v)
                                        }
                                    }
                                }
                            }

                            if (translatedSynopsis.isNotBlank()) {
                                Text("Konu: otomatik Türkçe çeviri", fontSize = 10.sp, color = homeMuted(theme))
                            }
                            if (metadata?.attribution?.isNotBlank() == true) {
                                Text("Bilgi: ${metadata?.attribution}", fontSize = 10.sp, color = homeMuted(theme))
                            }
                        }
                    }
                }
            }
        }
    }

    if (trailerFullscreen) {
        DetailFullscreenTrailerDialog(
            mediaId = activeMedia.id,
            trailerId = trailerId,
            trailerError = trailerError,
            trailerRunning = trailerRunning,
            trailerEnded = trailerEnded,
            trailerMuted = trailerMuted,
            trailerSecond = trailerSecond,
            candidates = trailerCandidates,
            onSelectCandidate = { selectTrailerCandidate(it, autoStart = true) },
            onRetry = { retryTrailer() },
            onTogglePlay = { toggleTrailerPlayback() },
            onSeekBy = { seekTrailerBy(it) },
            onToggleMute = { toggleTrailerMute() },
            onOpenYouTube = { HayalTrailerSupport.watchUrlFor(trailerCandidates.firstOrNull { it.videoId == trailerId })?.let(::openUrl) },
            onExitFullscreen = { trailerFullscreen = false },
            surface = { mod, fs -> trailerSurface(mod, fs) }
        )
    }

    LaunchedEffect(trailerFullscreen) {
        if (!trailerFullscreen && trailerPlaying) {
            withFrameNanos {}
            trailerFocus.safeRequest()
        }
    }

    if (sourceDialog) {
        DetailSourcePickerDialog(
            mediaId = activeMedia.id,
            sources = playableSources,
            chosen = chosen,
            onSelect = { chosen = it },
            onDismiss = { sourceDialog = false }
        )
    }
    program?.let { p ->
        DetailProgramDialog(activeMedia.id, p, dateFormat) { program = null }
    }
    if (synopsis) {
        DetailSynopsisDialog(activeMedia.id, title, description) { synopsis = false }
    }
    if (showCast) {
        DetailCastDialog(activeMedia.id, actors) { showCast = false }
    }
    if (showEpisodes) {
        DetailEpisodesDialog(
            mediaId = activeMedia.id,
            episodes = metadata?.episodes.orEmpty(),
            selectedSeason = season,
            onSelectSeason = { season = it; highlightedEpisode = -1 },
            highlightedEpisode = highlightedEpisode,
            canOpenPlayer = canOpenChosen && chosen.sourceId.isNotBlank() && chosen.sourceItemId.isNotBlank() && chosen.sourceId != "builtin-stremio-cinemeta",
            onPlayInPlayer = { play() },
            onDismiss = { showEpisodes = false }
        )
    }
    if (infoDialog) {
        DetailInfoDialog(
            mediaId = activeMedia.id,
            live = live,
            imdb = metadata?.imdb.orEmpty().ifBlank { HayalMediaDetailMetadata.imdbId(activeMedia.imdbId) },
            attribution = metadata?.attribution.orEmpty(),
            onOpenUrl = ::openUrl,
            onOpenTmdb = { infoDialog = false; tokenDialog = true },
            onOpenYouTubeSettings = { infoDialog = false; youtubeSettings = true },
            onDismiss = { infoDialog = false }
        )
    }
    if (tokenDialog) {
        DetailTmdbTokenDialog(
            mediaId = activeMedia.id,
            initialToken = token,
            onSave = { newToken ->
                HayalMediaDetailMetadata.saveToken(ctx, newToken)
                token = newToken
                tokenDialog = false
            },
            onDismiss = { tokenDialog = false }
        )
    }
    if (youtubeSettings) {
        DetailYouTubeSettingsDialog(
            mediaId = activeMedia.id,
            initialKey = youtubeKey,
            initialChannels = youtubeChannels,
            onSave = { key, channels ->
                youtubeKey = key
                youtubeChannels = channels
                HayalDetailDiscovery.save(ctx, key, channels)
                youtubeSettings = false
                discoveryRevision++
            },
            onDismiss = { youtubeSettings = false }
        )
    }
}
