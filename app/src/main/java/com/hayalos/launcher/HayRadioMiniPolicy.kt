package com.hayalos.launcher

import java.text.Normalizer
import java.util.Locale

internal enum class HayRadioMiniLayout { HORIZONTAL_WIDE, HORIZONTAL_COMPACT, SIDE_PANEL }

internal object HayRadioMiniPolicy {
    fun layout(placement: String, widthDp: Int, heightDp: Int): HayRadioMiniLayout =
        when {
            placement in setOf("left", "right") && widthDp >= 300 && heightDp >= 360 -> HayRadioMiniLayout.SIDE_PANEL
            placement in setOf("top", "bottom") && widthDp >= 900 -> HayRadioMiniLayout.HORIZONTAL_WIDE
            else -> HayRadioMiniLayout.HORIZONTAL_COMPACT
        }

    fun sideWidth(viewportWidthDp:Int):Int = (viewportWidthDp*.24f).toInt().coerceIn(252,300)

    fun canAutoCollapse(enabled: Boolean, playing: Boolean, focused: Boolean,
                        settings: Boolean, microphone: Boolean, collapsed: Boolean) =
        enabled && playing && !focused && !settings && !microphone && !collapsed

    fun statusLabel(playing: Boolean, requested: Boolean, status: String): String = when {
        playing -> "Canlı • Radyo"
        requested -> status.ifBlank { "Bağlanıyor" }
        status.isNotBlank() && status != "Bağlanıyor" -> status
        else -> "Duraklatıldı"
    }

    fun preferredPosition(stored: String?, themeId: String): String =
        stored?.takeIf { it in setOf("top","bottom","left","right") }
            ?: when(themeId) {
                "skin-gold-aurora", "skin-aurora-tv", "skin-web-aurora-experience", "skin-solar-luxe" -> "top"
                "skin-gold-vista", "skin-web-signature-studio", "skin-nova-command" -> "right"
                "skin-ivory-lounge" -> "left"
                else -> "bottom"
            }

    fun position(value: String?) = value?.takeIf { it in setOf("top","bottom","left","right") } ?: "bottom"
    fun effectiveVolume(volume: Float, muted: Boolean, night: Boolean, gain: Float) =
        if (muted) 0f else volume.coerceIn(0f, if (night) .25f else 1f) * gain.coerceIn(0f,1f)

    fun nextAlarm(now:Long,hour:Int,minute:Int):Long {
        require(hour in 0..23 && minute in 0..59)
        return java.util.Calendar.getInstance().apply {
            timeInMillis=now;set(java.util.Calendar.HOUR_OF_DAY,hour);set(java.util.Calendar.MINUTE,minute)
            set(java.util.Calendar.SECOND,0);set(java.util.Calendar.MILLISECOND,0)
            if(timeInMillis<=now)add(java.util.Calendar.DAY_OF_YEAR,1)
        }.timeInMillis
    }

    fun step(index: Int, delta: Int, size: Int): Int = if (size <= 0) -1 else Math.floorMod(index + delta, size)
    fun command(action: String): String? = when (action) {
        "media_toggle", "play_pause" -> "toggle"
        "media_play" -> "play"
        "media_pause" -> "pause"
        "media_stop", "stop" -> "stop"
        "media_next", "next", "item_next", "channel_next" -> "next"
        "media_previous", "prev", "item_prev", "channel_prev" -> "previous"
        "volume_up", "vol_up" -> "volume_up"
        "volume_down", "vol_down" -> "volume_down"
        "mute" -> "mute"
        "favorite_toggle" -> "favorite"
        else -> null
    }
    fun turkishCommand(raw: String): String? {
        val text = Normalizer.normalize(raw.lowercase(Locale("tr","TR")).replace('ı','i'), Normalizer.Form.NFD)
            .replace(Regex("\\p{M}+"), "").replace(Regex("[^a-z0-9 ]"), " ").replace(Regex("\\s+"), " ").trim()
        return when (text) {
            "radyoyu baslat", "radyoyu oynat", "radyo devam et" -> "play"
            "radyoyu duraklat", "radyo duraklat" -> "pause"
            "radyoyu durdur", "radyo durdur", "radyoyu kapat" -> "stop"
            "sonraki istasyon", "sonraki radyo" -> "next"
            "onceki istasyon", "onceki radyo" -> "previous"
            "radyo sesini ac", "radyoyu yukselt" -> "volume_up"
            "radyo sesini kis", "radyoyu kis" -> "volume_down"
            "radyoyu sessize al" -> "mute"
            "radyoyu favorilere ekle" -> "favorite"
            else -> null
        }
    }
}
