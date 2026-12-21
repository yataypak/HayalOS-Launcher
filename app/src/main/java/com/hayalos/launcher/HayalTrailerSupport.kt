package com.hayalos.launcher

import java.util.Locale

internal object HayalTrailerSupport {
    const val DEFAULT_TIMEOUT_MS = 12_000L
    private val STRICT_VIDEO_ID = Regex("^[A-Za-z0-9_-]{11}$")

    fun isValidVideoId(id: String): Boolean = STRICT_VIDEO_ID.matches(id.trim())

    fun cleanVideoId(raw: String): String? = raw.trim().takeIf { STRICT_VIDEO_ID.matches(it) }

    fun watchUrl(videoId: String): String? =
        cleanVideoId(videoId)?.let { "https://www.youtube.com/watch?v=$it" }

    fun mapErrorTurkish(errorCode: String): String = when (errorCode.trim().uppercase(Locale.ROOT)) {
        "INVALID_VIDEO_ID", "INVALID_PARAMETER_IN_REQUEST" ->
            "Fragman kimliği geçersiz veya YouTube tarafından kabul edilmedi."
        "HTML_5_PLAYER" ->
            "Cihazdaki gömülü oynatıcı bu fragmanı işleyemedi."
        "VIDEO_NOT_FOUND" ->
            "Fragman YouTube'da kaldırılmış, gizli veya bulunamıyor."
        "VIDEO_NOT_PLAYABLE_IN_EMBEDDED_PLAYER" ->
            "Bu fragman telif/yayıncı ayarları nedeniyle uygulama içinde gömülü oynatmaya kapalı. YouTube uygulamasında veya tarayıcıda açabilirsiniz."
        "TIMEOUT" ->
            "Fragman oynatıcısı zaman aşımına uğradı. Ağ bağlantısını kontrol edip tekrar deneyin."
        "UNKNOWN" ->
            "YouTube oynatıcısı beklenmeyen bir hata bildirdi."
        else ->
            "Gömülü fragman oynatılamadı. Tekrar deneyin veya YouTube uygulamasında açın."
    }

    fun canRetryInline(errorCode: String): Boolean = when (errorCode.trim().uppercase(Locale.ROOT)) {
        "VIDEO_NOT_FOUND",
        "VIDEO_NOT_PLAYABLE_IN_EMBEDDED_PLAYER",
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
                Locale.forLanguageTag(clean).getDisplayLanguage(Locale("tr", "TR"))
                    .replaceFirstChar { it.titlecase(Locale("tr", "TR")) }
            }.getOrDefault(clean.uppercase(Locale.ROOT))
        }
    }
}
