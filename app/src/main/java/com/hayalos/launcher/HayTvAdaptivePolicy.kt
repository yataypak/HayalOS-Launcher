package com.hayalos.launcher

/** Visual arrangement only: the selected content and playback session remain unchanged. */
internal enum class HayTvAdaptiveLayout(val key: String, val label: String, val rail: String) {
    ATLAS("atlas", "Atlas", "left"),
    PRISM("prism", "Prizma", "bottom"),
    SIGNATURE("signature", "İmza", "right"),
    CONTENT("content_adaptive", "İçeriğe Özel", "auto"),
    HTML_RIGHT("html_right","Sağ Kanal Listesi","right"),
    HTML_THEATER("html_theater","Üç Sütunlu Sinema","right");

    fun railFor(kind: HayTvAdaptiveKind): String = if (this != CONTENT) rail else when (kind) {
        HayTvAdaptiveKind.TV -> "left"
        HayTvAdaptiveKind.FILM -> "bottom"
        HayTvAdaptiveKind.SERIES -> "right"
        HayTvAdaptiveKind.RADIO -> "bottom"
    }

    companion object {
        fun fromKey(key: String): HayTvAdaptiveLayout? = values().firstOrNull { it.key == key }
    }
}

internal enum class HayTvAdaptiveKind(val label: String, val itemLabel: String) {
    TV("Canlı TV", "kanal"), FILM("Film", "film"), SERIES("Dizi", "bölüm"), RADIO("Radyo", "istasyon")
}

internal object HayTvAdaptivePolicy {
    fun kind(mode: String, entryKind: String?, radio: Boolean, archive: Boolean): HayTvAdaptiveKind = when {
        archive -> HayTvAdaptiveKind.TV
        radio || entryKind == "radio" -> HayTvAdaptiveKind.RADIO
        entryKind == "movie" -> HayTvAdaptiveKind.FILM
        entryKind in setOf("series", "episode") -> HayTvAdaptiveKind.SERIES
        entryKind == "live" -> HayTvAdaptiveKind.TV
        mode == "movie" -> HayTvAdaptiveKind.FILM
        mode == "series" -> HayTvAdaptiveKind.SERIES
        mode == "radio" -> HayTvAdaptiveKind.RADIO
        else -> HayTvAdaptiveKind.TV
    }

    fun canSeek(kind: HayTvAdaptiveKind, seekable: Boolean, duration: Long, youtube: Boolean): Boolean =
        kind != HayTvAdaptiveKind.RADIO && (seekable && duration > 0L ||
            youtube && kind in setOf(HayTvAdaptiveKind.FILM, HayTvAdaptiveKind.SERIES))

    private val seasonGroup = Regex("""(?i)^\s*(?:sezon|season)\s*(\d+)\s*$""")
    private val seasonEpisode = Regex("""(?i)\bS(\d{1,3})\s*E(\d{1,4})(?!\d)""")
    private val episodeName = Regex("""(?i)\b(?:Bölüm|Episode)\s+(\d{1,4})(?!\d)""")
    private fun positive(value: String?): Int? = value?.toIntOrNull()?.takeIf { it > 0 }

    fun season(group: String, title: String): Int? =
        positive(seasonGroup.matchEntire(group)?.groupValues?.get(1))
            ?: positive(seasonEpisode.find(title)?.groupValues?.get(1))

    fun episode(providerNumber: String, title: String): Int? =
        positive(providerNumber.trim()) ?: positive(seasonEpisode.find(title)?.groupValues?.get(2))
            ?: positive(episodeName.find(title)?.groupValues?.get(1))

    fun nextEpisodeIndex(current: Int, size: Int): Int? =
        (current + 1).takeIf { current >= 0 && it in 0 until size }
}

/** Geometry taken from the reference screens, independent of colors and playback. */
internal enum class HayTvReferencePanelMode {
    STANDARD, ATLAS, PRISM, SIGNATURE_COLUMNS, HTML_RIGHT, HTML_THEATER, CONTENT_TV, CONTENT_FILM, CONTENT_SERIES, CONTENT_RADIO
}
internal data class HayTvReferenceGeometry(
    val mode: HayTvReferencePanelMode,
    val videoFraction: Float = 1f,
    val listFraction: Float = .28f,
    val infoFraction: Float = .30f,
    val categoryFraction: Float = 0f
) {
    companion object {
        fun resolve(layout: HayTvAdaptiveLayout?, kind: HayTvAdaptiveKind, widthDp: Float): HayTvReferenceGeometry =
            when {
                layout == HayTvAdaptiveLayout.HTML_RIGHT -> HayTvReferenceGeometry(HayTvReferencePanelMode.HTML_RIGHT,.77f,.225f,.33f)
                layout == HayTvAdaptiveLayout.HTML_THEATER -> HayTvReferenceGeometry(HayTvReferencePanelMode.HTML_THEATER,.642f,.207f,.33f,.128f)
                layout == HayTvAdaptiveLayout.SIGNATURE && kind == HayTvAdaptiveKind.TV && widthDp >= 760f ->
                    HayTvReferenceGeometry(HayTvReferencePanelMode.SIGNATURE_COLUMNS,.52f,.29f,.19f)
                layout == HayTvAdaptiveLayout.ATLAS -> HayTvReferenceGeometry(HayTvReferencePanelMode.ATLAS,listFraction=.22f,infoFraction=.26f)
                layout == HayTvAdaptiveLayout.PRISM -> HayTvReferenceGeometry(HayTvReferencePanelMode.PRISM)
                layout == HayTvAdaptiveLayout.CONTENT -> when(kind) {
                    HayTvAdaptiveKind.TV -> HayTvReferenceGeometry(HayTvReferencePanelMode.CONTENT_TV,listFraction=.23f,infoFraction=.27f,categoryFraction=.10f)
                    HayTvAdaptiveKind.FILM -> HayTvReferenceGeometry(HayTvReferencePanelMode.CONTENT_FILM,infoFraction=.27f)
                    HayTvAdaptiveKind.SERIES -> HayTvReferenceGeometry(HayTvReferencePanelMode.CONTENT_SERIES,listFraction=.31f,infoFraction=.32f)
                    HayTvAdaptiveKind.RADIO -> HayTvReferenceGeometry(HayTvReferencePanelMode.CONTENT_RADIO)
                }
                else -> HayTvReferenceGeometry(HayTvReferencePanelMode.STANDARD)
            }
    }
}
