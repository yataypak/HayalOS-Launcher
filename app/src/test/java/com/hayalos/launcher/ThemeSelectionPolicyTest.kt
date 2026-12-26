package com.hayalos.launcher

import org.junit.Assert.assertEquals
import org.junit.Test

class ThemeSelectionPolicyTest {
    private val active = listOf("midnight", "skin-nature", "skin-islamic", "skin-space",
        "skin-aurora-glass", "skin-obsidian-cinema", "skin-solar-luxe",
        "skin-nova-command", "skin-mosaic-pro", "skin-ivory-lounge", "skin-aurora-tv", "skin-gold-vista", "skin-web-aurora-experience", "skin-web-signature-studio")

    @Test fun previousOrdinalsMapToStableThemeNotNewPosition() {
        assertEquals(1, ThemeSelectionPolicy.resolve(null, 1, true, active))
        assertEquals(2, ThemeSelectionPolicy.resolve(null, 3, true, active))
        assertEquals(3, ThemeSelectionPolicy.resolve(null, 4, true, active))
        assertEquals(4, ThemeSelectionPolicy.resolve(null, 20, true, active))
        assertEquals(5, ThemeSelectionPolicy.resolve(null, 21, true, active))
        assertEquals(6, ThemeSelectionPolicy.resolve(null, 22, true, active))
        assertEquals(0, ThemeSelectionPolicy.resolve(null, 15, true, active))
        assertEquals(0, ThemeSelectionPolicy.resolve(null, 999, true, active))
        assertEquals(0, ThemeSelectionPolicy.resolve(null, 3, false, active))
    }

    @Test fun newSelectionTakesPriorityAndDowngradeOrdinalIsSafe() {
        assertEquals(9, ThemeSelectionPolicy.resolve("skin-ivory-lounge", 0, true, active))
        assertEquals(10, ThemeSelectionPolicy.resolve("skin-aurora-tv", 0, true, active))
        assertEquals(11, ThemeSelectionPolicy.resolve("skin-gold-vista", 0, true, active))
        assertEquals(12, ThemeSelectionPolicy.resolve("skin-web-aurora-experience", 0, true, active))
        assertEquals(13, ThemeSelectionPolicy.resolve("skin-web-signature-studio", 0, true, active))
        assertEquals(0, ThemeSelectionPolicy.resolve("skin-sea", 20, true, active))
        assertEquals(21, ThemeSelectionPolicy.legacyIndex("skin-obsidian-cinema"))
        assertEquals(0, ThemeSelectionPolicy.legacyIndex("skin-nova-command"))
    }
}
