package com.hayalos.launcher

import java.util.Locale

internal data class OfficialTrailer(val site: String, val id: String, val language: String, val type: String)

internal object HayalTrailerSupport {
    fun rankOfficial(items: List<OfficialTrailer>, original: String): List<OfficialTrailer> =
        items.filter { item ->
            item.type in setOf("Trailer", "Teaser") && when (item.site) {
                "YouTube" -> isValidVideoId(item.id)
                "Vimeo" -> item.id.matches(Regex("[0-9]{5,12}"))
                else -> false
            }
        }.sortedWith(compareBy<OfficialTrailer> { it.type != "Trailer" }.thenBy {
            when (it.language) {
                "tr" -> 0
                original -> 1
                "en" -> 2
                else -> 3
            }
        }).distinctBy { it.site to it.id }

    const val DEFAULT_TIMEOUT_MS = 12_000L
    private val STRICT_VIDEO_ID = Regex("^[A-Za-z0-9_-]{11}$")

    fun isValidVideoId(id: String): Boolean = STRICT_VIDEO_ID.matches(id.trim())

    fun cleanVideoId(raw: String): String? = raw.trim().takeIf { STRICT_VIDEO_ID.matches(it) }

    fun watchUrl(videoId: String): String? =
        cleanVideoId(videoId)?.let { "https://www.youtube.com/watch?v=$it" }

    fun referrerOrigin(packageName: String): String {
        val clean = packageName.trim()
            .removePrefix("https://")
            .removePrefix("http://")
            .trimEnd('/')
            .ifBlank { "com.hayalos.launcher" }
        return "https://$clean"
    }

    fun normalizeErrorCode(raw: String): String = when (raw.trim().uppercase(Locale.ROOT)) {
        "2" -> "INVALID_PARAMETER_IN_REQUEST"
        "5" -> "HTML_5_PLAYER"
        "100" -> "VIDEO_NOT_FOUND"
        "101", "150" -> "VIDEO_NOT_PLAYABLE_IN_EMBEDDED_PLAYER"
        "153", "REQUEST_MISSING_HTTP_REFERER" -> "PLAYER_CONFIGURATION_153"
        else -> raw.trim().uppercase(Locale.ROOT)
    }

    fun mapErrorTurkish(errorCode: String): String = when (normalizeErrorCode(errorCode)) {
        "INVALID_VIDEO_ID", "INVALID_PARAMETER_IN_REQUEST" ->
            "Fragman kimliği geçersiz veya YouTube tarafından kabul edilmedi (Hata 2)."
        "HTML_5_PLAYER" ->
            "Cihazdaki gömülü oynatıcı bu fragmanı işleyemedi (Hata 5)."
        "VIDEO_NOT_FOUND" ->
            "Fragman YouTube'da kaldırılmış, gizli veya bulunamıyor (Hata 100)."
        "VIDEO_NOT_PLAYABLE_IN_EMBEDDED_PLAYER" ->
            "Bu fragman yayıncı/telif ayarları nedeniyle gömülü oynatmaya kapalı (Hata 101/150). Resmi YouTube uygulamasında veya tarayıcıda açabilirsiniz."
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

    fun shouldTimeout(ready: Boolean, playing: Boolean, elapsedMs: Long, timeoutMs: Long = DEFAULT_TIMEOUT_MS): Boolean =
        elapsedMs >= timeoutMs && (!ready || !playing)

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
}
