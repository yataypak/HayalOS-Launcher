package com.hayalos.launcher

import java.util.Locale

internal data class TrailerCandidate(
    val videoId: String,
    val language: String = "",
    val title: String = "",
    val official: Boolean = false,
    val source: String = "",
    val isTeaser: Boolean = false,
    val provider: String = "youtube",
    val embedUrl: String = "",
    val thumbnailUrl: String = ""
)

internal interface EmbeddedTrailerHandle {
    fun play()
    fun pause()
    fun seekTo(seconds: Float)
    fun mute()
    fun unMute()
    fun setVolume(percent: Int)
}

internal object HayalTrailerSupport {
    const val DEFAULT_TIMEOUT_MS = 12_000L
    const val PROVIDER_YOUTUBE = "youtube"
    const val PROVIDER_DAILYMOTION = "dailymotion"
    private val STRICT_VIDEO_ID = Regex("^[A-Za-z0-9_-]{11}$")
    private val STRICT_DAILYMOTION_ID = Regex("^x[a-z0-9]{5,12}$", RegexOption.IGNORE_CASE)
    fun isValidVideoId(id: String): Boolean = STRICT_VIDEO_ID.matches(id.trim())

    fun cleanDailymotionId(raw: String): String? {
        val trimmed = raw.trim()
        if (STRICT_DAILYMOTION_ID.matches(trimmed)) return trimmed.lowercase(Locale.ROOT)
        return runCatching {
            val uri = java.net.URI(if (trimmed.contains("://")) trimmed else "https://$trimmed")
            if (uri.scheme.lowercase(Locale.ROOT) !in setOf("https", "http") || uri.userInfo != null) return@runCatching null
            val host = uri.host?.lowercase(Locale.ROOT) ?: return@runCatching null
            val parts = uri.path.orEmpty().split('/').filter { it.isNotEmpty() }
            val candidate = when {
                host == "dai.ly" -> parts.firstOrNull()
                (host == "dailymotion.com" || host.endsWith(".dailymotion.com")) &&
                    parts.firstOrNull() == "video" -> parts.getOrNull(1)
                (host == "dailymotion.com" || host.endsWith(".dailymotion.com")) &&
                    parts.size >= 3 && parts[0] == "embed" && parts[1] == "video" -> parts[2]
                else -> null
            }
            candidate?.takeIf { STRICT_DAILYMOTION_ID.matches(it) }?.lowercase(Locale.ROOT)
        }.getOrNull()
    }

    fun cleanAnyCandidateId(raw: String): String? = cleanVideoId(raw) ?: cleanDailymotionId(raw)

    fun dailymotionEmbedUrl(
        videoId: String,
        startSecond: Float = 0f,
        muted: Boolean = false,
        autoPlay: Boolean = true
    ): String? =
        cleanDailymotionId(videoId)?.let {
            val safeStart = startSecond.toInt().coerceAtLeast(0)
            val startParam = if (safeStart > 0) "&start=$safeStart" else ""
            "https://www.dailymotion.com/embed/video/$it?api=postMessage&autoplay=${if (autoPlay) 1 else 0}&mute=${if (muted) 1 else 0}$startParam&ui-logo=0&queue-enable=false"
        }

    fun dailymotionWatchUrl(videoId: String): String? =
        cleanDailymotionId(videoId)?.let { "https://www.dailymotion.com/video/$it" }

    fun isValidCandidate(candidate: TrailerCandidate): Boolean = when (candidate.provider.lowercase(Locale.ROOT)) {
        PROVIDER_DAILYMOTION -> cleanDailymotionId(candidate.videoId) != null
        else -> isValidVideoId(candidate.videoId)
    }

    fun cleanVideoId(raw: String): String? {
        val trimmed = raw.trim()
        if (STRICT_VIDEO_ID.matches(trimmed)) return trimmed
        // Do not silently truncate an invalid ID or accept v= from an unrelated site.
        return runCatching {
            val uri = java.net.URI(if (trimmed.contains("://")) trimmed else "https://$trimmed")
            if (uri.scheme.lowercase(Locale.ROOT) !in setOf("https", "http") || uri.userInfo != null) return@runCatching null
            val host = uri.host?.lowercase(Locale.ROOT) ?: return@runCatching null
            val parts = uri.path.orEmpty().split('/').filter { it.isNotEmpty() }
            val isYoutube = host == "youtube.com" || host.endsWith(".youtube.com") ||
                host == "youtube-nocookie.com" || host.endsWith(".youtube-nocookie.com")
            val candidate = when {
                host == "youtu.be" -> parts.firstOrNull()
                isYoutube && parts.firstOrNull() in setOf("embed", "shorts", "live", "v") -> parts.getOrNull(1)
                isYoutube && parts.firstOrNull() == "watch" -> uri.rawQuery.orEmpty().split('&')
                    .firstOrNull { it.startsWith("v=") }?.substringAfter('=')
                else -> null
            }
            candidate?.takeIf { STRICT_VIDEO_ID.matches(it) }
        }.getOrNull()
    }

    fun watchUrl(videoId: String): String? =
        cleanVideoId(videoId)?.let { "https://www.youtube.com/watch?v=$it" }

    fun watchUrlFor(candidate: TrailerCandidate?): String? {
        if (candidate == null) return null
        return when (candidate.provider.lowercase(Locale.ROOT)) {
            PROVIDER_DAILYMOTION -> dailymotionWatchUrl(candidate.videoId)
            else -> watchUrl(candidate.videoId)
        }
    }

    fun openLabelFor(candidate: TrailerCandidate?): String =
        if (candidate?.provider.equals(PROVIDER_DAILYMOTION, ignoreCase = true)) "Dailymotion'da aç"
        else "YouTube'da aç"

    fun referrerOrigin(packageName: String): String {
        val clean = packageName.trim()
            .removePrefix("https://")
            .removePrefix("http://")
            .trimEnd('/')
            .ifBlank { "com.hayalos.launcher" }
        return "https://$clean"
    }

    fun rankCandidates(candidates: List<TrailerCandidate>): List<TrailerCandidate> =
        candidates
            .mapNotNull { candidate ->
                val normalizedProvider = candidate.provider.lowercase(Locale.ROOT).ifBlank { PROVIDER_YOUTUBE }
                when (normalizedProvider) {
                    PROVIDER_DAILYMOTION -> {
                        val clean = cleanDailymotionId(candidate.videoId) ?: return@mapNotNull null
                        candidate.copy(
                            videoId = clean,
                            provider = PROVIDER_DAILYMOTION,
                            embedUrl = dailymotionEmbedUrl(clean).orEmpty()
                        )
                    }
                    else -> {
                        val clean = cleanVideoId(candidate.videoId) ?: return@mapNotNull null
                        candidate.copy(videoId = clean, provider = PROVIDER_YOUTUBE)
                    }
                }
            }
            .sortedWith(
                compareByDescending<TrailerCandidate> { it.provider == PROVIDER_YOUTUBE }
                    .thenByDescending { it.official }
                    .thenByDescending { it.source.equals("YouTube API", ignoreCase = true) }
                    .thenByDescending { it.language.startsWith("tr", ignoreCase = true) }
                    .thenByDescending { !it.isTeaser }
                    .thenByDescending { it.language.startsWith("en", ignoreCase = true) }
                    .thenByDescending { it.source.equals("TMDB", ignoreCase = true) }
            ).distinctBy { "${it.provider}:${it.videoId}" }

    fun nextFallbackCandidate(
        currentId: String,
        triedIds: Set<String>,
        candidates: List<TrailerCandidate>
    ): TrailerCandidate? {
        val cleanCurrent = cleanAnyCandidateId(currentId).orEmpty()
        val normalizedTried = triedIds.mapNotNull { cleanAnyCandidateId(it) }.toSet()
        val blocked = normalizedTried + setOfNotNull(cleanCurrent.takeIf { it.isNotBlank() })
        return rankCandidates(candidates).firstOrNull { it.videoId !in blocked }
    }

    fun normalizeErrorCode(raw: String): String = when (raw.trim().uppercase(Locale.ROOT)) {
        "2" -> "INVALID_PARAMETER_IN_REQUEST"
        "5" -> "HTML_5_PLAYER"
        "100" -> "VIDEO_NOT_FOUND"
        "101", "150" -> "VIDEO_NOT_PLAYABLE_IN_EMBEDDED_PLAYER"
        "153", "REQUEST_MISSING_HTTP_REFERER" -> "PLAYER_CONFIGURATION_153"
        else -> raw.trim().uppercase(Locale.ROOT)
    }

    fun shouldTryNextCandidate(errorCode: String): Boolean = when (normalizeErrorCode(errorCode)) {
        "INVALID_VIDEO_ID",
        "INVALID_PARAMETER_IN_REQUEST",
        "VIDEO_NOT_FOUND",
        "VIDEO_NOT_PLAYABLE_IN_EMBEDDED_PLAYER",
        "HTML_5_PLAYER",
        "PLAYER_CONFIGURATION_153",
        "TIMEOUT" -> true
        else -> false
    }

    fun mapErrorTurkish(errorCode: String): String = when (normalizeErrorCode(errorCode)) {
        "INVALID_VIDEO_ID", "INVALID_PARAMETER_IN_REQUEST" ->
            "Fragman kimliği geçersiz veya YouTube tarafından kabul edilmedi (Hata 2)."
        "HTML_5_PLAYER" ->
            "Cihazdaki gömülü oynatıcı bu fragmanı işleyemedi (Hata 5)."
        "VIDEO_NOT_FOUND" ->
            "Fragman YouTube'da kaldırılmış, gizli veya bulunamıyor (Hata 100)."
        "VIDEO_NOT_PLAYABLE_IN_EMBEDDED_PLAYER" ->
            "Bu fragman YouTube üzerinde gömülü oynatmaya kapalı (Hata 101/150). Başka bir fragman seçebilir veya YouTube’da açabilirsiniz."
        "PLAYER_CONFIGURATION_153" ->
            "YouTube istemci/yönlendirici (Referer/Origin) doğrulaması reddedildi (Hata 153). Cihaz WebView sürümünü güncelleyin veya resmi YouTube uygulamasında açın."
        "TIMEOUT" ->
            "Fragman oynatıcısı zaman aşımına uğradı. Ağ bağlantısını kontrol edip tekrar deneyin."
        "UNKNOWN" ->
            "YouTube oynatıcısı beklenmeyen bir hata bildirdi. Tekrar deneyin veya YouTube uygulamasında açın."
        else ->
            "Gömülü fragman oynatılamadı. Tekrar deneyin veya resmi YouTube uygulamasında açın."
    }

    fun canRetryInline(errorCode: String): Boolean = when (normalizeErrorCode(errorCode)) {
        "VIDEO_NOT_FOUND",
        "VIDEO_NOT_PLAYABLE_IN_EMBEDDED_PLAYER",
        "PLAYER_CONFIGURATION_153",
        "INVALID_VIDEO_ID" -> false
        else -> true
    }

    /** Errors returned by YouTube indicating this specific video ID cannot be embedded right now. */
    fun isRuntimeBlockableError(errorCode: String): Boolean = when (normalizeErrorCode(errorCode)) {
        "VIDEO_NOT_FOUND",
        "VIDEO_NOT_PLAYABLE_IN_EMBEDDED_PLAYER",
        "INVALID_VIDEO_ID" -> true
        else -> false
    }

    /** Validates an official YouTube oEmbed HTTP response without bypassing any embed restrictions. */
    fun isOEmbedPayloadValid(statusCode: Int, body: String): Boolean = when (statusCode) {
        401, 403, 404 -> false
        in 200..299 -> {
            val trimmed = body.trim()
            if (trimmed.isEmpty()) false
            else Regex(""""html"\s*:\s*"[^"]*<iframe[^"]*""", RegexOption.IGNORE_CASE)
                .containsMatchIn(trimmed.replace("\\/", "/").replace("\\u003c", "<").replace("\\u003e", ">"))
        }
        else -> true // Fail open on transient 429/5xx network responses.
    }

    fun filterBlockedIds(candidates: List<TrailerCandidate>, blockedIds: Set<String>): List<TrailerCandidate> {
        if (blockedIds.isEmpty()) return candidates
        val normalizedBlocked = blockedIds.mapNotNull { cleanAnyCandidateId(it) }.toSet()
        return candidates.filter { candidate ->
            val clean = cleanAnyCandidateId(candidate.videoId)
            clean != null && clean !in normalizedBlocked
        }
    }

    fun shouldTimeout(ready: Boolean, playing: Boolean, elapsedMs: Long, timeoutMs: Long = DEFAULT_TIMEOUT_MS): Boolean =
        elapsedMs >= timeoutMs && (!ready || !playing)

    fun hasPositionChanged(previous: Float, current: Float): Boolean =
        previous.isFinite() && current.isFinite() && kotlin.math.abs(current - previous) >= .25f

    fun hasPlaybackStalled(ready: Boolean, playingOrBuffering: Boolean, elapsedMs: Long, timeoutMs: Long = 20_000L): Boolean =
        ready && playingOrBuffering && elapsedMs >= timeoutMs

    fun languageDisplayTurkish(tag: String): String {
        val clean = tag.trim()
        if (clean.isBlank()) return "Dil doğrulanmadı"
        return when {
            clean.startsWith("tr", ignoreCase = true) -> "Türkçe"
            clean.startsWith("en", ignoreCase = true) -> "İngilizce"
            else -> runCatching {
                val tr = Locale.forLanguageTag("tr-TR")
                Locale.forLanguageTag(clean).getDisplayLanguage(tr)
                    .replaceFirstChar { it.titlecase(tr) }
            }.getOrDefault(clean.uppercase(Locale.ROOT))
        }
    }

    fun formatSeconds(seconds: Float): String {
        val total = seconds.toInt().coerceAtLeast(0)
        val mins = total / 60
        val secs = total % 60
        return String.format(Locale.ROOT, "%d:%02d", mins, secs)
    }
}
