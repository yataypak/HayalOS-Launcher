package com.hayalos.launcher

/** Pure presentation policy shared by the Player's three existing skins. */
internal object HayTvPlaybackPresentation {
    private const val MIB = 1024L * 1024L
    private const val RECORDING_RESERVE = 64L * MIB
    private const val RECORDING_LIMIT = 2048L * MIB

    /** An existing PIN must never be replaced by a new one without authentication. */
    fun pinChangeAllowed(configured: Boolean, current: String, verify: (String) -> Boolean): Boolean =
        !configured || (current.length in 4..8 && current.all(Char::isDigit) && verify(current))

    fun visibleUrl(url: String, permitted: Boolean): String = if (permitted) url else ""

    fun dimensions(width: Int, height: Int): String =
        if (width > 0 && height > 0) "$width × $height" else "Ölçülmedi"

    /** The embedded provider does not expose native decoder, format or buffering counters. */
    fun embeddedMetrics(playing: Boolean, seconds: Float, hasError: Boolean): String = buildString {
        append("Kaynak: YouTube (gömülü oynatıcı)")
        append("\nDurum: ").append(when {
            hasError -> "Oynatma hatası"
            playing -> "Oynatılıyor"
            else -> "Bekleniyor / duraklatıldı"
        })
        if (seconds.isFinite() && seconds >= 0f) append("\nKonum: ").append(seconds.toLong()).append(" sn")
        append("\nÇözünürlük, bitrate, codec, kare ve tampon: Ölçülemiyor (sağlayıcı yönetiyor).")
    }

    /** Available space is an upper estimate, not a reservation or download size guarantee. */
    fun recordingCapacity(usableBytes: Long): Long =
        (usableBytes.coerceAtLeast(0L) - RECORDING_RESERVE).coerceIn(0L, RECORDING_LIMIT)

    fun recordingCapacityLabel(usableBytes: Long): String =
        "Şu an yerel kayıt için yaklaşık ${recordingCapacity(usableBytes) / MIB} MB kullanılabilir (kayıt başına üst sınır 2048 MB)."
}
