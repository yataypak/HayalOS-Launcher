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
    GOLD_VISTA("skin-gold-vista", "premium-home-gold-vista", true),
    AURORA_GLASS("skin-aurora-glass", "premium-home-aurora-glass", true),
    OBSIDIAN_CINEMA("skin-obsidian-cinema", "premium-home-obsidian-cinema", true),
    SOLAR_LUXE("skin-solar-luxe", "premium-home-solar-luxe", true),
    WEB_AURORA("skin-web-aurora-experience", "premium-home-web-aurora", true),
    WEB_SIGNATURE("skin-web-signature-studio", "premium-home-web-signature", true),
    ECLIPSE("skin-eclipse-orbit", "premium-home-html-eclipse", true),
    TERRA("skin-terra-atelier", "premium-home-html-terra", true),
    GOLD_AURORA("skin-gold-aurora", "premium-home-html-gold-aurora", true),
    SKY("skin-sky-cloud", "premium-home-html-sky", true),
    NEON("skin-neon-circuit", "premium-home-html-neon", true),
    THEATER("skin-grand-theater", "premium-home-html-theater", true);

    val htmlReference: Boolean get() = this in setOf(ECLIPSE, TERRA, GOLD_AURORA, SKY, NEON, THEATER)
    val embeddedRadio: Boolean get() = this in setOf(ECLIPSE,TERRA,SKY,NEON,THEATER)
    val scenic: Boolean get() = this in setOf(AURORA_TV, GOLD_VISTA, GOLD_AURORA)
    val showcase: Boolean get() = this in setOf(AURORA_GLASS, OBSIDIAN_CINEMA, SOLAR_LUXE)
    val sideNavigation: Boolean get() = this == NOVA_COMMAND || this == WEB_SIGNATURE || this == TERRA
    fun referenceShortcutOrder():List<String> = when(this){
        WEB_AURORA -> listOf("apps","tv","cast","book","radio","settings")
        AURORA_GLASS,OBSIDIAN_CINEMA,SOLAR_LUXE -> listOf("tv","book","cast","settings")
        else -> listOf("tv","book")
    }
    fun doubleHeader():Boolean = showcase
    fun scenicBanner():Boolean = this==WEB_AURORA||this==WEB_SIGNATURE
    fun referencePosterAspectRatio():Float = if(scenicBanner())1.72f else .72f
    fun continueBeforeDock():Boolean = this!=WEB_SIGNATURE && this!=WEB_AURORA


    /** Home rail defaults follow the actual reference; optional extra rails stay editable. */
    fun referenceShelfDefault(key: String): Boolean = when (this) {
        CLASSIC -> key in setOf("movies", "series", "channels")
        GOLD_VISTA -> key in setOf("movies", "series", "channels")
        else -> false
    }

    /** Fraction of the actual available panel height, not of an assumed device dp size. */
    fun referenceHeightFraction(region: String): Float = when (this) {
        AURORA_GLASS -> when(region) {"stage" -> .49f; "continue" -> .30f; else -> 0f}
        OBSIDIAN_CINEMA -> when(region) {"stage" -> .50f; "continue" -> .29f; else -> 0f}
        SOLAR_LUXE -> when(region) {"stage" -> .49f; "continue" -> .30f; else -> 0f}
        NOVA_COMMAND -> when(region) {"stage" -> .43f; "recommendations" -> .18f; "continue" -> .23f; else -> 0f}
        MOSAIC_PRO -> if(region=="stage") .73f else 0f
        IVORY_LOUNGE -> if(region=="stage") .94f else 0f
        AURORA_TV -> when(region) {"stage" -> .46f; "continue" -> .22f; else -> 0f}
        WEB_AURORA -> when(region) {"stage" -> .29f; "poster" -> .15f; "modules" -> .13f; else -> 0f}
        WEB_SIGNATURE -> when(region) {"stage" -> .48f; "poster" -> .23f; else -> 0f}
        else -> 0f
    }
    val defaultContinueCount: Int get() = when(this) {
        MOSAIC_PRO, IVORY_LOUNGE -> 1
        NOVA_COMMAND -> 3
        else -> 4
    }
    val referenceQuickLinks: Boolean get() = showcase || this == MOSAIC_PRO || this == IVORY_LOUNGE
    val defaultVerticalDock: Boolean get() = this == NOVA_COMMAND

    companion object {
        fun forWindow(themeId: String, widthDp: Float, heightDp: Float): PremiumHomeLayout {
            if (!widthDp.isFinite() || !heightDp.isFinite() || heightDp <= 0f ||
                widthDp < 700f || widthDp / heightDp < 1.25f) return CLASSIC
            return entries.firstOrNull { it != CLASSIC && it.themeId == themeId } ?: CLASSIC
        }
    }
}
