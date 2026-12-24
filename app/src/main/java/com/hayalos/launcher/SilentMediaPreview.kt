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
    private val REJECT_PATTERNS = listOf(
        "reaction", "review", "recap", "parody", "fan made", "fan-made", "fanmade",
        "concept", "explained", "ending", "inceleme", "ozet", "teori", "tepki",
        "breakdown", "soundtrack", "ost", "full movie", "tam film", "tek parca"
    ).map { Regex("\\b${Regex.escape(it)}\\b") }

    private fun isTurkishTitle(rawTitle: String, normTitle: String): Boolean {
        val lower = rawTitle.lowercase(Locale.forLanguageTag("tr-TR"))
        return normTitle.contains("fragman") ||
            normTitle.contains("turkce") ||
            normTitle.contains("dublaj") ||
            normTitle.contains("altyazili") ||
            normTitle.contains("tanitim") ||
            normTitle.contains("resmi") ||
            lower.any { it in "çğıöşü" }
    }

    internal fun parseCandidates(html: String, title: String, preferredLang: String): List<TrailerCandidate> {
        val normTitle = HayalMediaDetailMetadata.normalized(title)
        val stopWords = setOf("the", "and", "for", "with", "from", "that", "this", "bir", "ile", "icin", "gibi", "daha", "cok", "ama", "der", "das", "die", "les", "des", "los", "las", "del", "una", "uno")
        val rawWords = normTitle.split(' ').filter { it.length >= 2 }
        val titleWords = rawWords.filterNot { it in stopWords }.ifEmpty { rawWords }
        val minMatches = if (titleWords.size >= 3) 2 else titleWords.size.coerceAtMost(1)
        val idPattern = Regex("\"videoId\"\\s*:\\s*\"([A-Za-z0-9_-]{11})\"")
        val titlePattern = Regex("\"title\"\\s*:\\s*\\{\\s*\"runs\"\\s*:\\s*\\[\\s*\\{\\s*\"text\"\\s*:\\s*\"([^\"]{2,160})\"")
        val found = mutableListOf<TrailerCandidate>()
        val seen = mutableSetOf<String>()
        val matches = idPattern.findAll(html).take(60).toList()
        for ((index, match) in matches.withIndex()) {
            val videoId = match.groupValues[1]
            if (!seen.add(videoId)) continue
            val nextStart = matches.getOrNull(index + 1)?.range?.first ?: html.length
            val afterEnd = minOf(match.range.last + 2200, nextStart, html.length)
            val afterWindow = html.substring(match.range.first, afterEnd)
            val beforeStart = (match.range.first - 600).coerceAtLeast(
                matches.getOrNull(index - 1)?.range?.last?.plus(1) ?: 0
            )
            val beforeWindow = html.substring(beforeStart, match.range.first)
            val rawVideoTitle = (titlePattern.find(afterWindow) ?: titlePattern.find(beforeWindow))
                ?.groupValues?.getOrNull(1).orEmpty()
                .replace("\\\"", "\"")
                .replace("\\u0026", "&")
                .replace("\\u0027", "'")
                .replace("\\/", "/")
            val normVideoTitle = HayalMediaDetailMetadata.normalized(rawVideoTitle.ifBlank { afterWindow.take(400) })
            val looksTrailer = normVideoTitle.contains("fragman") ||
                normVideoTitle.contains("trailer") ||
                normVideoTitle.contains("teaser") ||
                normVideoTitle.contains("tanitim")
            if (!looksTrailer) continue
            if (REJECT_PATTERNS.any { it.containsMatchIn(normVideoTitle) }) continue
            if (titleWords.isNotEmpty() && titleWords.count { normVideoTitle.contains(it) } < minMatches) continue
            val isTurkish = isTurkishTitle(rawVideoTitle, normVideoTitle)
            val isOfficial = normVideoTitle.contains("resmi") || normVideoTitle.contains("official")
            val isTeaser = (normVideoTitle.contains("teaser") || normVideoTitle.contains("tanitim")) &&
                !normVideoTitle.contains("fragman") && !normVideoTitle.contains("trailer")
            val resolvedLang = when {
                isTurkish -> "tr"
                normVideoTitle.contains("official") || normVideoTitle.contains("trailer") -> "en"
                else -> preferredLang.ifBlank { "en" }
            }
            found += TrailerCandidate(
                videoId = videoId,
                language = resolvedLang,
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
                parseCandidates(html, title, preferredLang)
            }
        } catch (_: Exception) {
            emptyList()
        } finally {
            connection.disconnect()
        }
    }

    private const val BLOCKED_PREFS = "hayalos_trailer_blocked_v1"
    private const val BLOCKED_TTL_MS = 24L * 60L * 60L * 1000L
    private const val MAX_BLOCKED_ENTRIES = 120

    internal fun pruneBlockedEntries(
        entries: Map<String, Long>,
        nowMs: Long,
        ttlMs: Long = BLOCKED_TTL_MS,
        maxEntries: Int = MAX_BLOCKED_ENTRIES
    ): Map<String, Long> = entries
        .filter { (id, savedAt) -> HayalTrailerSupport.isValidVideoId(id) && nowMs - savedAt in 0..ttlMs }
        .entries
        .sortedByDescending { it.value }
        .take(maxEntries)
        .associate { it.key to it.value }

    private fun readBlockedMap(context: Context, nowMs: Long): Map<String, Long> = runCatching {
        val prefs = context.applicationContext.getSharedPreferences(BLOCKED_PREFS, Context.MODE_PRIVATE)
        val raw = prefs.getString("entries", "").orEmpty()
        val parsed = buildMap<String, Long> {
            raw.lineSequence().forEach { line ->
                val parts = line.split('|', limit = 2)
                val id = parts.getOrNull(0).orEmpty()
                val ts = parts.getOrNull(1)?.toLongOrNull() ?: return@forEach
                put(id, ts)
            }
        }
        pruneBlockedEntries(parsed, nowMs)
    }.getOrDefault(emptyMap())

    fun blockedVideoIds(context: Context, nowMs: Long = System.currentTimeMillis()): Set<String> =
        readBlockedMap(context, nowMs).keys

    fun recordBlockedVideoId(context: Context, videoId: String, nowMs: Long = System.currentTimeMillis()) {
        val clean = HayalTrailerSupport.cleanVideoId(videoId) ?: return
        runCatching {
            val updated = pruneBlockedEntries(readBlockedMap(context, nowMs) + (clean to nowMs), nowMs)
            val encoded = updated.entries.joinToString("\n") { "${it.key}|${it.value}" }
            context.applicationContext.getSharedPreferences(BLOCKED_PREFS, Context.MODE_PRIVATE)
                .edit().putString("entries", encoded).apply()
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
        val runtimeBlocked = blockedVideoIds(context, now)
        val savedAt = prefs.getLong(key + "_at", 0L)
        val cached = prefs.getString(key, null)
        if (cached != null && now - savedAt in 0..(if (cached == "!") MISS_CACHE_MS else CACHE_MS)) {
            if (cached == "!") return emptyList()
            val decoded = cached.split('\n').mapNotNull { line ->
                val parts = line.split('|', limit = 5)
                val id = HayalTrailerSupport.cleanVideoId(parts.getOrNull(0).orEmpty()) ?: return@mapNotNull null
                val hasTeaserField = parts.size >= 5
                TrailerCandidate(
                    videoId = id,
                    language = parts.getOrNull(1).orEmpty(),
                    official = parts.getOrNull(2) == "1",
                    isTeaser = hasTeaserField && parts.getOrNull(3) == "1",
                    title = parts.getOrNull(if (hasTeaserField) 4 else 3).orEmpty(),
                    source = "YouTube"
                )
            }
            val viableCached = HayalTrailerSupport.filterBlockedIds(decoded, runtimeBlocked)
            if (viableCached.isNotEmpty()) return viableCached
        }

        val checkedRejects = runtimeBlocked.toMutableSet()
        fun filterPlayable(pool: List<TrailerCandidate>): List<TrailerCandidate> {
            val ranked = HayalTrailerSupport.rankCandidates(pool)
            return ranked.filter { candidate ->
                if (candidate.videoId in checkedRejects) false
                else if (isOEmbedAvailable(candidate.videoId)) true
                else {
                    checkedRejects += candidate.videoId
                    false
                }
            }
        }

        val trQuery = listOf(clean, yearToken, "resmi türkçe fragman").filter { it.isNotBlank() }.joinToString(" ")
        val candidates = mutableListOf<TrailerCandidate>()
        candidates += queryYouTube(trQuery, clean, "tr")
        if (candidates.none { it.language == "tr" && it.official && it.videoId !in runtimeBlocked }) {
            val enQuery = listOf(clean, yearToken, if (kind == "series") "official series trailer" else "official trailer")
                .filter { it.isNotBlank() }
                .joinToString(" ")
            candidates += queryYouTube(enQuery, clean, "en")
        }
        var filtered = filterPlayable(candidates).take(6)
        if (filtered.isEmpty()) {
            // Broader official-trailer query when primary results are all blocked or unavailable.
            val fallbackQuery = listOf(clean, if (kind == "series") "tv trailer" else "movie trailer")
                .filter { it.isNotBlank() }
                .joinToString(" ")
            val broader = queryYouTube(fallbackQuery, clean, "en")
            filtered = filterPlayable(broader).take(6)
        }
        runCatching {
            val encodedCache = if (filtered.isEmpty()) "!" else filtered.joinToString("\n") {
                "${it.videoId}|${it.language}|${if (it.official) "1" else "0"}|${if (it.isTeaser) "1" else "0"}|${it.title.replace('|', ' ').replace('\n', ' ').take(90)}"
            }
            prefs.edit().putString(key, encodedCache).putLong(key + "_at", now).apply()
        }
        return filtered
    }

    /** Official oEmbed check validating HTTP status AND non-empty iframe payload (fails open on transient errors). */
    internal fun isOEmbedAvailable(videoId: String): Boolean {
        val clean = HayalTrailerSupport.cleanVideoId(videoId) ?: return false
        val connection = runCatching {
            URL("https://www.youtube.com/oembed?url=https://www.youtube.com/watch?v=$clean&format=json").openConnection() as HttpURLConnection
        }.getOrNull() ?: return true
        return try {
            connection.connectTimeout = 2500
            connection.readTimeout = 2500
            connection.instanceFollowRedirects = false
            val code = connection.responseCode
            val body = if (code in 200..299) {
                runCatching {
                    connection.inputStream.bufferedReader(Charsets.UTF_8).use { reader ->
                        val buffer = CharArray(8192)
                        val out = StringBuilder()
                        var total = 0
                        while (total < 16384) {
                            val n = reader.read(buffer, 0, minOf(buffer.size, 16384 - total))
                            if (n < 0) break
                            out.append(buffer, 0, n)
                            total += n
                        }
                        out.toString()
                    }
                }.getOrDefault("")
            } else ""
            HayalTrailerSupport.isOEmbedPayloadValid(code, body)
        } catch (_: Exception) {
            true
        } finally {
            connection.disconnect()
        }
    }

    private fun parseTitleWords(title: String): List<String> {
        val normTitle = HayalMediaDetailMetadata.normalized(title)
        val stopWords = setOf("the", "and", "for", "with", "from", "that", "this", "bir", "ile", "icin", "gibi", "daha", "cok", "ama", "der", "das", "die", "les", "des", "los", "las", "del", "una", "uno")
        val rawWords = normTitle.split(' ').filter { it.length >= 2 }
        return rawWords.filterNot { it in stopWords }.ifEmpty { rawWords }
    }

    internal fun parseDailymotionCandidates(json: String, title: String, preferredLang: String): List<TrailerCandidate> =
        runCatching {
            val titleWords = parseTitleWords(title)
            val minMatches = if (titleWords.size >= 3) 2 else titleWords.size.coerceAtMost(1)
            val root = com.google.gson.JsonParser.parseString(json).asJsonObject
            val list = root.getAsJsonArray("list") ?: return emptyList()
            val found = mutableListOf<TrailerCandidate>()
            val seen = mutableSetOf<String>()
            for (i in 0 until minOf(list.size(), 15)) {
                val obj = list[i]?.takeIf { it.isJsonObject }?.asJsonObject ?: continue
                val allowEmbed = obj.get("allow_embed")?.takeIf { !it.isJsonNull }?.asBoolean ?: true
                if (!allowEmbed) continue
                val duration = obj.get("duration")?.takeIf { !it.isJsonNull }?.asInt ?: 0
                if (duration > 0 && duration !in 20..420) continue
                val id = HayalTrailerSupport.cleanDailymotionId(
                    obj.get("id")?.takeIf { !it.isJsonNull }?.asString.orEmpty()
                ) ?: continue
                if (!seen.add(id)) continue
                val rawVideoTitle = obj.get("title")?.takeIf { !it.isJsonNull }?.asString.orEmpty().trim()
                val normVideoTitle = HayalMediaDetailMetadata.normalized(rawVideoTitle)
                val looksTrailer = normVideoTitle.contains("fragman") ||
                    normVideoTitle.contains("trailer") ||
                    normVideoTitle.contains("teaser") ||
                    normVideoTitle.contains("tanitim")
                if (!looksTrailer) continue
                if (REJECT_PATTERNS.any { it.containsMatchIn(normVideoTitle) }) continue
                if (titleWords.isNotEmpty() && titleWords.count { normVideoTitle.contains(it) } < minMatches) continue
                val isTurkish = isTurkishTitle(rawVideoTitle, normVideoTitle)
                val verified = obj.get("verified")?.takeIf { !it.isJsonNull }?.asBoolean ?: false
                val isOfficial = verified ||
                    normVideoTitle.contains("resmi") || normVideoTitle.contains("official")
                val isTeaser = (normVideoTitle.contains("teaser") || normVideoTitle.contains("tanitim")) &&
                    !normVideoTitle.contains("fragman") && !normVideoTitle.contains("trailer")
                val resolvedLang = when {
                    isTurkish -> "tr"
                    normVideoTitle.contains("official") || normVideoTitle.contains("trailer") -> "en"
                    else -> preferredLang.ifBlank { "en" }
                }
                val thumb = obj.get("thumbnail_url")?.takeIf { !it.isJsonNull }?.asString.orEmpty().takeIf {
                    it.startsWith("https://", ignoreCase = true)
                }.orEmpty()
                found += TrailerCandidate(
                    videoId = id,
                    language = resolvedLang,
                    title = rawVideoTitle.ifBlank { if (isTurkish) "Türkçe Fragman" else "Official Trailer" },
                    official = isOfficial,
                    source = "Dailymotion",
                    isTeaser = isTeaser,
                    provider = HayalTrailerSupport.PROVIDER_DAILYMOTION,
                    embedUrl = HayalTrailerSupport.dailymotionEmbedUrl(id).orEmpty(),
                    thumbnailUrl = thumb
                )
                if (found.size >= 4) break
            }
            found
        }.getOrDefault(emptyList())

    private fun queryDailymotion(query: String, title: String, preferredLang: String): List<TrailerCandidate> {
        val encoded = URLEncoder.encode(query, Charsets.UTF_8.name())
        val endpoint = "https://api.dailymotion.com/videos?search=$encoded&fields=id,title,duration,thumbnail_url,verified,allow_embed&limit=8&no_live=1&family_filter=true"
        val connection = runCatching { URL(endpoint).openConnection() as HttpURLConnection }.getOrNull() ?: return emptyList()
        return try {
            connection.connectTimeout = 5000
            connection.readTimeout = 6000
            connection.instanceFollowRedirects = true
            connection.setRequestProperty("Accept", "application/json")
            if (connection.responseCode !in 200..299) emptyList()
            else {
                val body = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                parseDailymotionCandidates(body, title, preferredLang)
            }
        } catch (_: Exception) {
            emptyList()
        } finally {
            connection.disconnect()
        }
    }

    /** Official embeddable trailer fallback via Dailymotion public API (no API key, respects allow_embed). */
    fun findDailymotionCandidates(
        context: Context,
        title: String,
        kind: String,
        year: String = ""
    ): List<TrailerCandidate> {
        val clean = title.trim().take(120)
        if (clean.length < 2) return emptyList()
        val yearToken = Regex("(?:19|20)\\d{2}").find(year)?.value.orEmpty()
        val key = "dm_${kind}_${clean.lowercase(Locale.ROOT).hashCode()}_${yearToken}"
        val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val now = System.currentTimeMillis()
        val runtimeBlocked = blockedVideoIds(context, now)
        val savedAt = prefs.getLong(key + "_at", 0L)
        val cached = prefs.getString(key, null)
        if (cached != null && now - savedAt in 0..(if (cached == "!") MISS_CACHE_MS else CACHE_MS)) {
            if (cached == "!") return emptyList()
            val decoded = cached.split('\n').mapNotNull { line ->
                val parts = line.split('|', limit = 6)
                val id = HayalTrailerSupport.cleanDailymotionId(parts.getOrNull(0).orEmpty()) ?: return@mapNotNull null
                if (id in runtimeBlocked) return@mapNotNull null
                TrailerCandidate(
                    videoId = id,
                    language = parts.getOrNull(1).orEmpty(),
                    official = parts.getOrNull(2) == "1",
                    isTeaser = parts.getOrNull(3) == "1",
                    title = parts.getOrNull(4).orEmpty(),
                    source = "Dailymotion",
                    provider = HayalTrailerSupport.PROVIDER_DAILYMOTION,
                    embedUrl = HayalTrailerSupport.dailymotionEmbedUrl(id).orEmpty(),
                    thumbnailUrl = parts.getOrNull(5).orEmpty()
                )
            }
            if (decoded.isNotEmpty()) return decoded
        }
        val trQuery = listOf(clean, yearToken, "fragman").filter { it.isNotBlank() }.joinToString(" ")
        val candidates = mutableListOf<TrailerCandidate>()
        candidates += queryDailymotion(trQuery, clean, "tr")
        if (candidates.none { it.language == "tr" }) {
            val enQuery = listOf(clean, yearToken, if (kind == "series") "series trailer" else "official trailer")
                .filter { it.isNotBlank() }
                .joinToString(" ")
            candidates += queryDailymotion(enQuery, clean, "en")
        }
        val filtered = HayalTrailerSupport.rankCandidates(candidates)
            .filter { it.videoId !in runtimeBlocked }
            .take(4)
        runCatching {
            val encodedCache = if (filtered.isEmpty()) "!" else filtered.joinToString("\n") {
                "${it.videoId}|${it.language}|${if (it.official) "1" else "0"}|${if (it.isTeaser) "1" else "0"}|${it.title.replace('|', ' ').replace('\n', ' ').take(90)}|${it.thumbnailUrl.replace('|', ' ')}"
            }
            prefs.edit().putString(key, encodedCache).putLong(key + "_at", now).apply()
        }
        return filtered
    }

    fun findLatestTrailer(context: Context, title: String, kind: String): String? =
        findTrailerCandidates(context, title, kind).firstOrNull()?.videoId
}

/** Sandboxed WebView surface for official Dailymotion embed URLs (strict host allowlist, no local file access). */
@android.annotation.SuppressLint("SetJavaScriptEnabled")
@Composable
internal fun DailymotionEmbedSurface(
    videoId: String,
    muted: Boolean,
    modifier: Modifier = Modifier,
    onReady: () -> Unit = {},
    onPlaying: () -> Unit = {},
    onError: (String) -> Unit = {},
    onCurrentSecond: (Float) -> Unit = {}
) {
    val cleanId = remember(videoId) { HayalTrailerSupport.cleanDailymotionId(videoId) }
    val embedUrl = remember(cleanId, muted) {
        cleanId?.let { "https://www.dailymotion.com/embed/video/$it?autoplay=1&mute=${if (muted) 1 else 0}&ui-logo=0&queue-enable=false" }
    }
    if (embedUrl == null) {
        LaunchedEffect(videoId) { onError("INVALID_VIDEO_ID") }
        return
    }
    val webViewRef = remember(cleanId) { mutableStateOf<android.webkit.WebView?>(null) }
    val pageLoaded = remember(cleanId) { mutableStateOf(false) }
    val pageFailed = remember(cleanId) { mutableStateOf(false) }
    LaunchedEffect(cleanId, pageLoaded.value, pageFailed.value) {
        if (!pageLoaded.value || pageFailed.value) return@LaunchedEffect
        var sec = 0f
        while (!pageFailed.value) {
            kotlinx.coroutines.delay(1000L)
            sec += 1f
            onCurrentSecond(sec)
        }
    }
    DisposableEffect(cleanId) {
        onDispose {
            runCatching {
                webViewRef.value?.let { wv ->
                    wv.onPause()
                    wv.stopLoading()
                    wv.loadUrl("about:blank")
                    wv.destroy()
                }
            }
            webViewRef.value = null
        }
    }
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            android.webkit.WebView(ctx).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.mediaPlaybackRequiresUserGesture = false
                settings.allowFileAccess = false
                settings.allowContentAccess = false
                settings.setSupportMultipleWindows(false)
                setBackgroundColor(android.graphics.Color.BLACK)
                webViewClient = object : android.webkit.WebViewClient() {
                    override fun shouldOverrideUrlLoading(
                        view: android.webkit.WebView?,
                        request: android.webkit.WebResourceRequest?
                    ): Boolean {
                        val uri = request?.url ?: return true
                        val host = uri.host?.lowercase(Locale.ROOT).orEmpty()
                        return !(uri.scheme.equals("https", true) &&
                            (host == "dailymotion.com" || host.endsWith(".dailymotion.com")))
                    }

                    override fun onPageFinished(view: android.webkit.WebView?, url: String?) {
                        if (!pageFailed.value && url != null && url != "about:blank") {
                            pageLoaded.value = true
                            onReady()
                            onPlaying()
                        }
                    }

                    override fun onReceivedHttpError(
                        view: android.webkit.WebView?,
                        request: android.webkit.WebResourceRequest?,
                        errorResponse: android.webkit.WebResourceResponse?
                    ) {
                        if (request?.isForMainFrame == true && (errorResponse?.statusCode ?: 200) >= 400) {
                            pageFailed.value = true
                            onError("VIDEO_NOT_FOUND")
                        }
                    }

                    override fun onReceivedError(
                        view: android.webkit.WebView?,
                        request: android.webkit.WebResourceRequest?,
                        error: android.webkit.WebResourceError?
                    ) {
                        if (request?.isForMainFrame == true) {
                            pageFailed.value = true
                            onError("HTML_5_PLAYER")
                        }
                    }
                }
                webChromeClient = android.webkit.WebChromeClient()
                loadUrl(embedUrl)
                webViewRef.value = this
            }
        }
    )
}

/** Yalnızca kart odaktayken/üzerindeyken sessiz fragman oynatır; ayrılınca view serbest bırakılır. */
@Composable
internal fun SilentYouTubeTrailerPreview(videoId: String, modifier: Modifier = Modifier) {
    // A detail dialog or another app owns focus. Dispose the muted WebView as well.
    if (!androidx.compose.ui.platform.LocalWindowInfo.current.isWindowFocused) return
    val cleanId = remember(videoId) { HayalTrailerSupport.cleanVideoId(videoId) } ?: return
    val token = remember(cleanId) { Any() }
    androidx.compose.runtime.LaunchedEffect(token) { CardPreviewCoordinator.claim(token) }
    DisposableEffect(token) { onDispose { CardPreviewCoordinator.release(token) } }
    val failed = remember(cleanId) { mutableStateOf(false) }
    if (CardPreviewCoordinator.isActive(token) && !failed.value) {
        val started = remember(cleanId) { mutableStateOf(false) }
        androidx.compose.runtime.LaunchedEffect(cleanId) {
            kotlinx.coroutines.delay(HayalTrailerSupport.DEFAULT_TIMEOUT_MS)
            if (!started.value) failed.value = true
        }
        YouTubeStreamSurface(
            videoId = cleanId,
            autoPlay = true,
            embeddedTrailer = true,
            mutedPreview = true,
            surfaceModifier = modifier,
            onPlayerReady = {},
            onTap = {},
            onPlayerError = { failed.value = true },
            onCurrentSecond = { if (it > 0f) started.value = true }
        )
    }
}
