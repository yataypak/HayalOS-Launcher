package com.hayalos.launcher

/** Pure detail-window policy. Presentation changes never change a playback entitlement. */
internal data class MediaDetailLayout(
    val wide: Boolean,
    val heroStacked: Boolean,
    val posterOnRight: Boolean,
    val landscapeArtwork: Boolean,
    val guideFirst: Boolean,
    val stackedGuide: Boolean,
    val radius: Int,
    val horizontalPadding: Int,
    val spacing: Int,
    val posterFraction: Float
)

internal object MediaDetailPresentation {
    fun layout(themeId: String, widthDp: Float, heightDp: Float): MediaDetailLayout {
        val wide = widthDp >= 620f
        val compact = !wide || heightDp < 300f
        return when (themeId) {
            "skin-nova-command" -> MediaDetailLayout(wide, !wide, false, !wide, false, compact, 12, if(wide) 24 else 14, 12, .24f)
            "skin-mosaic-pro" -> MediaDetailLayout(wide, !wide, false, true, false, true, 18, if(wide) 22 else 14, 12, .40f)
            "skin-ivory-lounge" -> MediaDetailLayout(wide, !wide, wide, !wide, true, compact, 10, if(wide) 24 else 14, 14, .22f)
            else -> MediaDetailLayout(wide, !wide, false, !wide, false, compact, 22, if(wide) 22 else 14, 14, .21f)
        }
    }

    fun canOpen(sourceId: String, sourceItemId: String, packageName: String, intentUri: String, streamUrl: String): Boolean =
        packageName.isNotBlank() || intentUri.isNotBlank() || streamUrl.isNotBlank() ||
            (sourceId.isNotBlank() && sourceId != "builtin-stremio-cinemeta" && sourceItemId.isNotBlank())

    fun playLabel(canOpen: Boolean, live: Boolean, series: Boolean, hasResume: Boolean, externalSearch: Boolean): String = when {
        !canOpen && live -> "Kaynak bilgisi"
        !canOpen || externalSearch -> "Yayın yerini ara"
        live -> "Canlı izle"
        hasResume -> "Devam et"
        series -> "Oynatıcıda bölüm seç"
        else -> "Oynat"
    }

    fun selectedSeason(seasons: List<Int>, requested: Int): Int =
        requested.takeIf { it in seasons } ?: seasons.sorted().firstOrNull() ?: requested
}
