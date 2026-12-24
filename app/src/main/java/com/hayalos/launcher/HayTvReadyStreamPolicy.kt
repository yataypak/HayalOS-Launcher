package com.hayalos.launcher

import java.net.URI
import java.security.MessageDigest
import java.util.Locale

/** Public catalogue links only; this is a transport check, never a rights decision. */
internal object HayTvReadyStreamPolicy {
    const val SUCCESS_TTL_MS = 7L * 24 * 60 * 60 * 1000
    const val FAILURE_TTL_MS = 15L * 60 * 1000

    fun isUsableUrl(raw: String): Boolean = runCatching {
        if (raw.length !in 1..2048 || raw.any { it.isWhitespace() || it.isISOControl() }) return false
        val uri = URI(raw)
        val host = uri.host?.lowercase(Locale.ROOT)?.trimEnd('.') ?: return false
        if (uri.scheme?.lowercase(Locale.ROOT) !in setOf("https", "http") ||
            uri.userInfo != null || uri.fragment != null || (uri.port != -1 && uri.port !in 1..65535) ||
            !host.matches(Regex("[a-z0-9.-]+\\.[a-z]{2,63}")) ||
            host.endsWith(".local") || host.endsWith(".internal") || host.endsWith(".localhost") ||
            host.endsWith(".lan") || host.endsWith(".test") || host.endsWith(".invalid") ||
            host.endsWith(".home") || host.endsWith(".onion") ||
            host == "localhost" || host == "localtest.me" || host.endsWith(".localtest.me")) return false
        val temporaryKeys = setOf("token", "access_token", "auth", "password", "signature", "sig", "expires", "key", "session", "sid", "listenerid")
        uri.rawQuery.orEmpty().split('&').none {
            val key = java.net.URLDecoder.decode(it.substringBefore('='), "UTF-8").trim().lowercase(Locale.ROOT)
            key in temporaryKeys
        }
    }.getOrDefault(false)

    fun clean(urls: List<String>): List<String> = urls.map(String::trim).filter(::isUsableUrl).distinct()

    private fun digest(text: String): String = MessageDigest.getInstance("SHA-256")
        .digest(text.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }

    fun preferenceKey(entryKey: String) = "ready_stream_" + digest(entryKey)
    fun successRecord(url: String, now: Long) = "$now:" + digest(url)
    fun failureKey(entryKey: String) = "ready_stream_failed_" + digest(entryKey)
    fun failureRecord(url: String, now: Long) = "$now:" + digest(url)

    /** Reuse only a still-present URL that actually played, and forget old observations. */
    fun order(urls: List<String>, success: String?, now: Long, failure: String? = null): List<String> {
        val clean = clean(urls)
        fun match(record: String?, ttl: Long): String? {
            val at = record?.substringBefore(':')?.toLongOrNull() ?: return null
            if (at < 0 || at > now || now - at > ttl) return null
            val hash = record.substringAfter(':')
            return clean.firstOrNull { digest(it) == hash }
        }
        val preferred = match(success, SUCCESS_TTL_MS)
        val failed = match(failure, FAILURE_TTL_MS)
        val ranked = listOfNotNull(preferred) + clean.filterNot { it == preferred }
        // Never discard the only usable provider URL; defer a recent failure instead.
        return ranked.filterNot { it == failed } + ranked.filter { it == failed }
    }
}
