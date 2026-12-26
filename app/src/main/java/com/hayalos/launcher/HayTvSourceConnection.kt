package com.hayalos.launcher

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.InetSocketAddress
import java.net.Socket

/**
 * Explicit, lightweight TCP reachability check. It does not request playlists, send
 * account credentials, download media, authenticate against the provider, or claim
 * that a stream is playable. The user initiates it for an authorized configured source.
 */
internal suspend fun probeHayTvSource(address: String): SourceProbeResult = withContext(Dispatchers.IO) {
    val endpoint = HayTvSourceHealthPolicy.endpoint(address) ?: return@withContext SourceProbeResult.NotApplicable
    val start = android.os.SystemClock.elapsedRealtime()
    try {
        Socket().use { socket ->
            socket.connect(InetSocketAddress(endpoint.host, endpoint.port), 3_000)
        }
        SourceProbeResult.Reachable((android.os.SystemClock.elapsedRealtime() - start).coerceAtLeast(0))
    } catch (_: java.io.IOException) {
        SourceProbeResult.Unreachable
    } catch (_: SecurityException) {
        SourceProbeResult.Unreachable
    }
}
