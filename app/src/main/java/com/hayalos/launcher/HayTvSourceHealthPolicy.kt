package com.hayalos.launcher

import java.net.URI
import java.util.Locale

/** No credentials, request paths, or live media bytes are retained in a connection report. */
internal data class SourceEndpoint(val host: String, val port: Int)

internal sealed interface SourceProbeResult {
    data class Reachable(val elapsedMs: Long) : SourceProbeResult
    data object Unreachable : SourceProbeResult
    data object NotApplicable : SourceProbeResult
}

internal object HayTvSourceHealthPolicy {
    fun endpoint(address: String): SourceEndpoint? = runCatching {
        val uri = URI(address.trim())
        val defaultPort = when (uri.scheme?.lowercase(Locale.ROOT)) {
            "https" -> 443
            "http" -> 80
            "rtsp" -> 554
            else -> return null
        }
        val host = uri.host?.takeIf { it.isNotBlank() } ?: return null
        val port = if (uri.port == -1) defaultPort else uri.port
        if (port !in 1..65535) return null
        SourceEndpoint(host, port)
    }.getOrNull()

    fun statusLabel(result: SourceProbeResult?): String = when(result) {
        null -> "Henüz kontrol edilmedi"
        is SourceProbeResult.Reachable -> "Sunucuya erişildi"
        SourceProbeResult.Unreachable -> "Sunucuya ulaşılamadı"
        SourceProbeResult.NotApplicable -> "Yerel / bağlantı testi uygulanmaz"
    }

    fun isReady(id: String, type: String): Boolean =
        id.startsWith("hayalos-builtin-") || type == "open-films"

    fun matches(name: String, type: String, query: String): Boolean =
        query.trim().let { it.isEmpty() || name.contains(it, ignoreCase = true) || type.contains(it, ignoreCase = true) }
}

internal data class HayTvSourceCatalogSummary(
    val tv: Long,
    val radio: Long,
    val movies: Long,
    val series: Long,
    val indexedAt: Long,
    val automaticCheckAt: Long,
    val automaticCheckSucceeded: Boolean
)
