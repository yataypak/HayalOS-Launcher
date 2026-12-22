package com.hayalos.launcher

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.PlayerConstants
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.options.IFramePlayerOptions
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale

/**
 * Resmi Türkçe fragmanları önceliklendiren, bulunamazsa orijinal fragmanlara düşen
 * ve kısa süreli önbellek kullanan YouTube fragman bulucusu.
 * YouTube güvenlik/gömme kısıtlamalarını atlatmaz.
 */
internal object HayalTrailerRepository {
    private const val PREFS = "hayalos_trailer_cache_v2"
    private const val CACHE_MS = 6L * 60L * 60L * 1000L
    private const val MISS_CACHE_MS = 30L * 60L * 1000L
    private val REJECT_TOKENS = listOf(
        "reaction", "review", "recap", "parody", "fan made", "fan-made", "fanmade",
        "concept", "explained", "ending", "inceleme", "ozet", "teori", "tepki",
        "breakdown", "soundtrack", "ost ", "full movie", "tam film", "tek parca"
    )

    private fun extractCandidates(html: String, title: String, preferredLang: String): List<TrailerCandidate> {
        val normTitle = HayalMediaDetailMetadata.normalized(title)
        val titleWords = normTitle.split(' ').filter { it.length >= 2 }
        val idPattern = Regex("\"videoId\"\\s*:\\s*\"([A-Za-z0-9_-]{11})\"")
        val titlePattern = Regex("\"title\"\\s*:\\s*\\{\\s*\"runs\"\\s*:\\s*\\[\\s*\\{\\s*\"text\"\\s*:\\s*\"([^\"]{2,160})\"")
        val found = mutableListOf<TrailerCandidate>()
        val seen = mutableSetOf<String>()
        for (match in idPattern.findAll(html).take(60)) {
            val videoId = match.groupValues[1]
            if (!seen.add(videoId)) continue
            val start = (match.range.first - 600).coerceAtLeast(0)
            val end = (match.range.last + 2200).coerceAtMost(html.length)
            val window = html.substring(start, end)
            val rawVideoTitle = titlePattern.find(window)?.groupValues?.getOrNull(1).orEmpty()
                .replace("\\\"", "\"")
                .replace("\\u0026", "&")
            val normVideoTitle = HayalMediaDetailMetadata.normalized(rawVideoTitle.ifBlank { window.take(400) })
            val looksTrailer = normVideoTitle.contains("fragman") ||
                normVideoTitle.contains("trailer") ||
                normVideoTitle.contains("teaser") ||
                normVideoTitle.contains("tanitim")
            if (!looksTrailer) continue
            if (REJECT_TOKENS.any { normVideoTitle.contains(it) }) continue
            if (titleWords.isNotEmpty() && titleWords.count { normVideoTitle.contains(it) } == 0) continue
            val isTurkish = preferredLang == "tr" ||
                normVideoTitle.contains("fragman") ||
                normVideoTitle.contains("turkce") ||
                normVideoTitle.contains("dublaj") ||
                normVideoTitle.contains("altyazili")
            val isOfficial = normVideoTitle.contains("resmi") || normVideoTitle.contains("official")
            val isTeaser = normVideoTitle.contains("teaser") && !normVideoTitle.contains("fragman") && !normVideoTitle.contains("trailer")
            found += TrailerCandidate(
                videoId = videoId,
                language = if (isTurkish) "tr" else preferredLang.ifBlank { "en" },
                title = rawVideoTitle.ifBlank { if (isTurkish) "Türkçe Fragman" else "Official Trailer" },
                official = isOfficial,
                source = "YouTube",
                isTeaser = isTeaser
            )
            if (found.size >= 6) break
        }
        return found
    }

    private fun queryYouTube(query: String, title: String, preferredLang: String): List<TrailerCandidate> {
        val encoded = URLEncoder.encode(query, Charsets.UTF_8.name())
        val connection = (URL("https://www.youtube.com/results?search_query=$encoded").openConnection() as HttpURLConnection)
        return try {
            connection.connectTimeout = 6000
            connection.readTimeout = 8000
            connection.instanceFollowRedirects = true
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 Chrome/126.0 Mobile Safari/537.36")
            connection.setRequestProperty("Accept-Language", if (preferredLang == "tr") "tr-TR,tr;q=0.9,en;q=0.6" else "en-US,en;q=0.9,tr;q=0.5")
            if (connection.responseCode !in 200..299) emptyList()
            else {
                val html = connection.inputStream.bufferedReader().use { it.readText() }
                extractCandidates(html, title, preferredLang)
            }
        } catch (_: Exception) {
            emptyList()
        } finally {
            connection.disconnect()
        }
    }

    fun findTrailerCandidates(
        context: Context,
        title: String,
        kind: String,
        year: String = ""
    ): List<TrailerCandidate> {
        val clean = title.trim().take(120)
        if (clean.length < 2) return emptyList()
        val yearToken = Regex("(?:19|20)\\d{2}").find(year)?.value.orEmpty()
        val key = "tc_${kind}_${clean.lowercase(Locale.ROOT).hashCode()}_${yearToken}"
        val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val now = System.currentTimeMillis()
        val savedAt = prefs.getLong(key + "_at", 0L)
        val cached = prefs.getString(key, null)
        if (cached != null && now - savedAt in 0..(if (cached == "!") MISS_CACHE_MS else CACHE_MS)) {
            if (cached == "!") return emptyList()
            return cached.split('\n').mapNotNull { line ->
                val parts = line.split('|', limit = 4)
                val id = HayalTrailerSupport.cleanVideoId(parts.getOrNull(0).orEmpty()) ?: return@mapNotNull null
                TrailerCandidate(
                    videoId = id,
                    language = parts.getOrNull(1).orEmpty(),
                    official = parts.getOrNull(2) == "1",
                    title = parts.getOrNull(3).orEmpty(),
                    source = "YouTube"
                )
            }
        }

        val trQuery = listOf(clean, yearToken, "resmi türkçe fragman").filter { it.isNotBlank() }.joinToString(" ")
        val candidates = mutableListOf<TrailerCandidate>()
        candidates += queryYouTube(trQuery, clean, "tr")
        if (candidates.none { it.language == "tr" && it.official }) {
            val enQuery = listOf(clean, yearToken, if (kind == "series") "official series trailer" else "official trailer")
                .filter { it.isNotBlank() }
                .joinToString(" ")
            candidates += queryYouTube(enQuery, clean, "en")
        }
        val ranked = HayalTrailerSupport.rankCandidates(candidates).take(6)
        runCatching {
            val encodedCache = if (ranked.isEmpty()) "!" else ranked.joinToString("\n") {
                "${it.videoId}|${it.language}|${if (it.official) "1" else "0"}|${it.title.replace('|', ' ').replace('\n', ' ').take(90)}"
            }
            prefs.edit().putString(key, encodedCache).putLong(key + "_at", now).apply()
        }
        return ranked
    }

    fun findLatestTrailer(context: Context, title: String, kind: String): String? =
        findTrailerCandidates(context, title, kind).firstOrNull()?.videoId
}

/** Yalnızca kart odaktayken/üzerindeyken sessiz fragman oynatır; ayrılınca view hemen serbest bırakılır. */
@Composable
internal fun SilentYouTubeTrailerPreview(videoId: String, modifier: Modifier = Modifier) {
    val cleanId = remember(videoId) { HayalTrailerSupport.cleanVideoId(videoId) } ?: return
    val token = remember(cleanId) { Any() }
    LaunchedEffect(token) { CardPreviewCoordinator.claim(token) }
    DisposableEffect(token) { onDispose { CardPreviewCoordinator.release(token) } }
    val failed = remember(cleanId) { mutableStateOf(false) }
    if (CardPreviewCoordinator.isActive(token) && !failed.value) {
        val lifecycleOwner = LocalLifecycleOwner.current
        val playerState = remember(cleanId) { mutableStateOf<YouTubePlayer?>(null) }
        val viewState = remember(cleanId) { mutableStateOf<YouTubePlayerView?>(null) }

        AndroidView(
            modifier = modifier,
            factory = { viewContext ->
                YouTubePlayerView(viewContext).apply {
                    enableAutomaticInitialization = false
                    isFocusable = false
                    isFocusableInTouchMode = false
                    keepScreenOn = false
                    lifecycleOwner.lifecycle.addObserver(this)
                    val options = IFramePlayerOptions.Builder(viewContext)
                        .controls(0)
                        .fullscreen(0)
                        .origin(HayalTrailerSupport.referrerOrigin(viewContext.packageName))
                        .rel(0)
                        .ivLoadPolicy(3)
                        .autoplay(1)
                        .build()
                    initialize(object : AbstractYouTubePlayerListener() {
                        override fun onReady(youTubePlayer: YouTubePlayer) {
                            playerState.value = youTubePlayer
                            youTubePlayer.mute()
                            youTubePlayer.loadVideo(cleanId, 0f)
                        }

                        override fun onError(youTubePlayer: YouTubePlayer, error: PlayerConstants.PlayerError) {
                            failed.value = true
                            runCatching { youTubePlayer.pause() }
                        }

                        override fun onStateChange(youTubePlayer: YouTubePlayer, state: PlayerConstants.PlayerState) {
                            if (state == PlayerConstants.PlayerState.PLAYING) {
                                youTubePlayer.mute()
                            } else if (state == PlayerConstants.PlayerState.ENDED) {
                                youTubePlayer.mute()
                                youTubePlayer.seekTo(0f)
                                youTubePlayer.play()
                            }
                        }
                    }, options)
                    viewState.value = this
                }
            },
            update = { view ->
                view.isFocusable = false
                view.isFocusableInTouchMode = false
            },
            onRelease = { view ->
                runCatching { playerState.value?.pause() }
                runCatching { lifecycleOwner.lifecycle.removeObserver(view) }
                runCatching { view.release() }
                playerState.value = null
                viewState.value = null
            }
        )
    }
}
