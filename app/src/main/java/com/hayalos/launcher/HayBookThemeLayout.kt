package com.hayalos.launcher

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Layout choices are scoped to the approved themes; existing themes are unchanged. */
internal enum class HayBookLayout {
    LEGACY, NOVA, MOSAIC, IVORY, AURORA_TV, GOLD_VISTA;

    val topCategories: Boolean get() = this == MOSAIC || this == AURORA_TV
    val readingSidebar: Boolean get() = this == IVORY || this == GOLD_VISTA
    fun initialDrawer(wide: Boolean): Boolean = wide && (this == LEGACY || this == NOVA)
    fun gridColumns(wide: Boolean): Int = if (wide) 3 else 2

    companion object {
        fun forTheme(id: String): HayBookLayout = when (id) {
            "skin-nova-command" -> NOVA
            "skin-mosaic-pro" -> MOSAIC
            "skin-ivory-lounge" -> IVORY
            "skin-aurora-tv" -> AURORA_TV
            "skin-gold-vista" -> GOLD_VISTA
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
}

internal val LocalHayBookLayout = staticCompositionLocalOf { HayBookLayout.LEGACY }
internal val LocalHayBookPalette = staticCompositionLocalOf { HayBookLayout.LEGACY.palette() }
