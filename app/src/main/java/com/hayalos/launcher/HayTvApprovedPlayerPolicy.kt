package com.hayalos.launcher

/** Approved theme-dependent Player placements; they share the existing playback session. */
internal enum class HayTvApprovedPlayerLayout(val themeId: String, val title: String) {
    NOVA("skin-nova-command", "Yıldız Komuta"),
    MOSAIC("skin-mosaic-pro", "Mozaik"),
    IVORY("skin-ivory-lounge", "Fildişi Salonu")
}

internal object HayTvApprovedPlayerPolicy {
    const val THEME_AUTO = "theme_auto"
    private val adaptiveThemeDefaults = mapOf(
        "skin-eclipse-orbit" to "atlas",
        "skin-terra-atelier" to "html_right",
        "skin-gold-aurora" to "atlas",
        "skin-sky-cloud" to "html_right",
        "skin-neon-circuit" to "prism",
        "skin-grand-theater" to "html_theater",
        "skin-nature" to "content_adaptive", "skin-islamic" to "signature", "skin-space" to "prism",
        "skin-aurora-glass" to "prism", "skin-obsidian-cinema" to "cinema", "skin-solar-luxe" to "live_center",
        "skin-aurora-tv" to "atlas", "skin-gold-vista" to "signature",
        "skin-web-aurora-experience" to "content_adaptive", "skin-web-signature-studio" to "atlas")
    val manualStyles = listOf("classic", "cinema", "live_center") + HayTvAdaptiveLayout.values().map { it.key }

    fun approvedLayout(themeId: String): HayTvApprovedPlayerLayout? =
        HayTvApprovedPlayerLayout.values().firstOrNull { it.themeId == themeId }

    fun preferenceKey(themeId: String): String =
        if (approvedLayout(themeId) == null && themeId !in adaptiveThemeDefaults) "player_visual_style" else "player_visual_style_$themeId"

    fun defaultStyle(themeId: String): String =
        adaptiveThemeDefaults[themeId] ?: if (approvedLayout(themeId) == null) "classic" else THEME_AUTO

    fun normalize(themeId: String, style: String?): String =
        if (style in manualStyles) style!! else defaultStyle(themeId)

    fun resolve(themeId: String, style: String?): HayTvApprovedPlayerLayout? =
        if (normalize(themeId, style) == THEME_AUTO) approvedLayout(themeId) else null

    /** Adaptive rails remain available on lower-dp landscape TV devices; fixed theme panels need more room. */
    fun canUseAdaptivePanels(widthDp: Float, heightDp: Float, trayClosed: Boolean, locked: Boolean): Boolean =
        widthDp >= 640f && heightDp >= 350f && widthDp >= heightDp * 1.35f && trayClosed && !locked

    /** Narrow/portrait, a modal browse tray, or control lock use the compact shared controls. */
    fun canUseWidePanels(widthDp: Float, heightDp: Float, trayClosed: Boolean, locked: Boolean): Boolean =
        widthDp >= 760f && heightDp >= 500f && widthDp >= heightDp * 1.35f && trayClosed && !locked
}
