package com.hayalos.launcher

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Layout choices are scoped to the approved themes; existing themes are unchanged. */
internal enum class HayBookLayout {
    LEGACY, NATURE, ISLAMIC, SPACE, AURORA_GLASS, OBSIDIAN, SOLAR, NOVA, MOSAIC, IVORY, AURORA_TV, GOLD_VISTA, WEB_AURORA, WEB_SIGNATURE, ECLIPSE, TERRA, GOLD_AURORA, SKY, NEON, THEATER;

    val htmlReference:Boolean get()=this in setOf(ECLIPSE,TERRA,GOLD_AURORA,SKY,NEON,THEATER)
    val topCategories: Boolean get() = this in setOf(NATURE, SPACE, AURORA_GLASS, SOLAR, MOSAIC, AURORA_TV, WEB_AURORA)
    val readingSidebar: Boolean get() = this in setOf(ISLAMIC, OBSIDIAN, IVORY, GOLD_VISTA, WEB_SIGNATURE, THEATER)
    fun initialDrawer(wide: Boolean): Boolean = wide && (this == LEGACY || this == NOVA)
    val posterShelf: Boolean get() = this in setOf(MOSAIC, IVORY, WEB_SIGNATURE, AURORA_TV, WEB_AURORA, SOLAR, ECLIPSE, TERRA, GOLD_AURORA, SKY, NEON, THEATER)
    fun gridColumns(wide: Boolean): Int = if (!wide) 2 else when (this) {
        IVORY, WEB_SIGNATURE, AURORA_TV, WEB_AURORA, TERRA -> 4
        NEON -> 6
        ECLIPSE, GOLD_AURORA, SKY, THEATER -> 5
        MOSAIC, SOLAR, NATURE -> 5
        else -> 3
    }

    companion object {
        fun matchesMosaicGenre(actual:String,selected:String):Boolean=when(selected){
            "Tümü"->true
            "Roman"->actual in setOf("Roman","Dünya klasikleri")
            "Tarih"->actual in setOf("Tarih","Tarih ve biyografi")
            "Bilim"->actual in setOf("Bilim","Bilim ve teknoloji")
            "Çocuk ve masal"->actual in setOf("Çocuk ve masal","Masal","Eğitici")
            "Din"->actual in setOf("Din","Din ve düşünce")
            else->actual==selected
        }
        fun forTheme(id: String): HayBookLayout = when (id) {
            "skin-nature" -> NATURE
            "skin-islamic" -> ISLAMIC
            "skin-space" -> SPACE
            "skin-aurora-glass" -> AURORA_GLASS
            "skin-obsidian-cinema" -> OBSIDIAN
            "skin-solar-luxe" -> SOLAR
            "skin-web-aurora-experience" -> WEB_AURORA
            "skin-web-signature-studio" -> WEB_SIGNATURE
            "skin-nova-command" -> NOVA
            "skin-mosaic-pro" -> MOSAIC
            "skin-ivory-lounge" -> IVORY
            "skin-aurora-tv" -> AURORA_TV
            "skin-gold-vista" -> GOLD_VISTA
                        "skin-eclipse-orbit" -> ECLIPSE
            "skin-terra-atelier" -> TERRA
            "skin-gold-aurora" -> GOLD_AURORA
            "skin-sky-cloud" -> SKY
            "skin-neon-circuit" -> NEON
            "skin-grand-theater" -> THEATER
            else -> LEGACY
        }
    }
}

internal data class HayBookPalette(
    val accent: Color, val ink: Color, val muted: Color,
    val surface: Color, val panel: Color, val edge: Color
)

internal fun HayBookLayout.palette(): HayBookPalette = when (this) {
    HayBookLayout.NOVA -> HayBookPalette(Color(0xFFF0C982), Color(0xFFF6F1E8), Color(0xFFB5C3D9), Color(0xFF0D1B30), Color(0xFF192B43), Color(0xFFBD945A))
    HayBookLayout.MOSAIC -> HayBookPalette(Color(0xFF8FF1C0), Color(0xFFE8FFF2), Color(0xFFAACFC1), Color(0xFF102820), Color(0xFF224737), Color(0xFF458A6B))
    HayBookLayout.IVORY -> HayBookPalette(Color(0xFF7A2C3C), Color(0xFF352A26), Color(0xFF74655C), Color(0xFFFBF3E7), Color(0xFFF0DDCA), Color(0xFFB58B72))
    HayBookLayout.AURORA_TV -> HayBookPalette(Color(0xFF28E4F1), Color(0xFFE9F9FF), Color(0xFF94C4CD), Color(0xFF031822), Color(0xFF123541), Color(0xFF4A8E9D))
    HayBookLayout.GOLD_VISTA -> HayBookPalette(Color(0xFFFFC95B), Color(0xFFFFF2D8), Color(0xFFD6BA91), Color(0xFF17130E), Color(0xFF2B241A), Color(0xFF947345))
    HayBookLayout.LEGACY -> HayBookPalette(Color(0xFFE9C17B), Color(0xFFF5E6D0), Color(0xFFBDAA90), Color(0xFF24201B), Color(0xFF38271C), Color(0xFF59402B))
    else -> {
        val theme = Themes.first { HayBookLayout.forTheme(it.id) == this }
        HayBookPalette(theme.hues.a, homeInk(theme), homeMuted(theme), tvThemeBackground(theme.id).base, theme.panelFill, theme.border1)
    }
}

internal val LocalHayBookLayout = staticCompositionLocalOf { HayBookLayout.LEGACY }
internal val LocalHayBookPalette = staticCompositionLocalOf { HayBookLayout.LEGACY.palette() }
