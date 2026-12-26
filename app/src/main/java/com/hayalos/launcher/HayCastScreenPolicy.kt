package com.hayalos.launcher

/** Pure limits shared by the two capture directions. No permission is granted by this policy. */
internal object HayCastScreenPolicy {
    const val CONSENT_MS = 60_000L
    const val DISCONNECT_MS = 12_000L
    const val HANDSHAKE_MS = 45_000L
    const val MAX_CANDIDATES = 128
    data class Size(val width: Int, val height: Int)
    data class Profile(val bitrate: Int, val fps: Int, val scale: Double)

    fun size(width: Int, height: Int): Size {
        if (width < 2 || height < 2) return Size(2, 2)
        val scale = minOf(1.0, 1920.0 / maxOf(width, height), 1080.0 / minOf(width, height))
        return Size(((width * scale).toInt() / 2 * 2).coerceAtLeast(2),
            ((height * scale).toInt() / 2 * 2).coerceAtLeast(2))
    }

    fun profile(key: String): Profile = when (key.lowercase(java.util.Locale.ROOT)) {
        "low" -> Profile(450_000, 15, 2.0)
        "medium" -> Profile(1_000_000, 24, 1.5)
        "high" -> Profile(2_500_000, 30, 1.0)
        else -> Profile(1_200_000, 24, 1.5)
    }

    fun consentPending(start: Long, now: Long): Boolean = now >= start && now - start < CONSENT_MS
    fun disconnectExpired(start: Long, now: Long): Boolean = now >= start && now - start >= DISCONNECT_MS
}
