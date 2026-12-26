package com.hayalos.launcher

/**
 * Dashboard topology is intentionally separate from color accents and persisted
 * section visibility/scale. A narrow or portrait window uses the existing
 * adaptive layout, avoiding overlapping side columns.
 */
internal enum class PremiumHomeLayout(val themeId: String, val layoutTag: String, val inlineApps: Boolean) {
    CLASSIC("", "home-classic", false),
    NOVA_COMMAND("skin-nova-command", "premium-home-nova", false),
    MOSAIC_PRO("skin-mosaic-pro", "premium-home-mosaic", true),
    IVORY_LOUNGE("skin-ivory-lounge", "premium-home-ivory", true),
    AURORA_TV("skin-aurora-tv", "premium-home-aurora-tv", true),
    GOLD_VISTA("skin-gold-vista", "premium-home-gold-vista", true);

    val scenic: Boolean get() = this == AURORA_TV || this == GOLD_VISTA

    companion object {
        fun forWindow(themeId: String, widthDp: Float, heightDp: Float): PremiumHomeLayout {
            if (!widthDp.isFinite() || !heightDp.isFinite() || heightDp <= 0f ||
                widthDp < 700f || widthDp / heightDp < 1.25f) return CLASSIC
            return entries.firstOrNull { it != CLASSIC && it.themeId == themeId } ?: CLASSIC
        }
    }
}
