package com.hayalos.launcher

/** Approved theme-dependent Player placements; they share the existing playback session. */
internal enum class HayTvApprovedPlayerLayout(val themeId: String, val title: String) {
    NOVA("skin-nova-command", "Nova Command"),
    MOSAIC("skin-mosaic-pro", "Mosaic Pro"),
    IVORY("skin-ivory-lounge", "Ivory Lounge")
}

internal object HayTvApprovedPlayerPolicy {
    const val THEME_AUTO = "theme_auto"
    private val manualStyles = setOf("classic", "cinema", "live_center")

    fun approvedLayout(themeId: String): HayTvApprovedPlayerLayout? =
        HayTvApprovedPlayerLayout.values().firstOrNull { it.themeId == themeId }

    fun preferenceKey(themeId: String): String =
        if (approvedLayout(themeId) == null) "player_visual_style" else "player_visual_style_$themeId"

    fun defaultStyle(themeId: String): String =
        if (approvedLayout(themeId) == null) "classic" else THEME_AUTO

    fun normalize(themeId: String, style: String?): String =
        if (style in manualStyles) style!! else defaultStyle(themeId)

    fun resolve(themeId: String, style: String?): HayTvApprovedPlayerLayout? =
        if (normalize(themeId, style) == THEME_AUTO) approvedLayout(themeId) else null

    /** Narrow/portrait, a modal browse tray, or control lock use the compact shared controls. */
    fun canUseWidePanels(widthDp: Float, heightDp: Float, trayClosed: Boolean, locked: Boolean): Boolean =
        widthDp >= 760f && heightDp >= 500f && widthDp >= heightDp * 1.35f && trayClosed && !locked
}
