package com.hayalos.launcher

import org.junit.Assert.*
import org.junit.Test

class HayTvAdaptivePlayerPolicyTest {
    @Test fun stylesPreservePreviousPreferencesAndHaveDistinctPositions() {
        val policy = HayTvApprovedPlayerPolicy
        for (style in listOf("atlas", "prism", "signature", "content_adaptive")) {
            assertEquals(style, policy.normalize("skin-nova-command", style))
            assertNull(policy.resolve("skin-nova-command", style))
        }
        assertEquals(4, HayTvAdaptiveLayout.values().map { it.rail }.distinct().size)
        assertEquals("left", HayTvAdaptiveLayout.CONTENT.railFor(HayTvAdaptiveKind.TV))
        assertEquals("bottom", HayTvAdaptiveLayout.CONTENT.railFor(HayTvAdaptiveKind.FILM))
        assertEquals("right", HayTvAdaptiveLayout.CONTENT.railFor(HayTvAdaptiveKind.SERIES))
        assertEquals("atlas", policy.defaultStyle("skin-aurora-tv"))
        assertEquals("signature", policy.defaultStyle("skin-gold-vista"))
        assertEquals("player_visual_style_skin-aurora-tv", policy.preferenceKey("skin-aurora-tv"))
        assertEquals("prism", policy.normalize("skin-gold-vista", "prism"))
        assertEquals("content_adaptive", policy.defaultStyle("skin-web-aurora-experience"))
        assertEquals("atlas", policy.defaultStyle("skin-web-signature-studio"))
        assertTrue(policy.canUseAdaptivePanels(720f,405f,true,false))
        assertFalse(policy.canUseAdaptivePanels(360f,780f,true,false))
    }
    @Test fun activeContentDeterminesControls() {
        assertEquals(HayTvAdaptiveKind.TV, HayTvAdaptivePolicy.kind("movie","live",false,false))
        assertEquals(HayTvAdaptiveKind.FILM, HayTvAdaptivePolicy.kind("live","movie",false,false))
        assertEquals(HayTvAdaptiveKind.SERIES, HayTvAdaptivePolicy.kind("movie","episode",false,false))
        assertEquals(HayTvAdaptiveKind.RADIO, HayTvAdaptivePolicy.kind("live","live",true,false))
        assertEquals(HayTvAdaptiveKind.TV, HayTvAdaptivePolicy.kind("live","live",false,true))
        assertFalse(HayTvAdaptivePolicy.canSeek(HayTvAdaptiveKind.TV,false,1000,false))
        assertTrue(HayTvAdaptivePolicy.canSeek(HayTvAdaptiveKind.TV,true,1000,false))
        assertFalse(HayTvAdaptivePolicy.canSeek(HayTvAdaptiveKind.RADIO,true,1000,false))
        assertTrue(HayTvAdaptivePolicy.canSeek(HayTvAdaptiveKind.FILM,true,1000,false))
        assertFalse(HayTvAdaptivePolicy.canSeek(HayTvAdaptiveKind.SERIES,false,1000,false))
    }
    @Test fun metadataNeverGuessesSeasonOrEpisodeFromArbitraryNumbers() {
        assertEquals(3, HayTvAdaptivePolicy.season("Sezon 3","Pilot"))
        assertEquals(2, HayTvAdaptivePolicy.season("","S02E05 • Pilot"))
        assertEquals(5, HayTvAdaptivePolicy.episode("","S02E05 • Pilot"))
        assertEquals(7, HayTvAdaptivePolicy.episode("7","Pilot"))
        assertNull(HayTvAdaptivePolicy.season("2026 Dizileri","Episode 12"))
        assertNull(HayTvAdaptivePolicy.episode("","2026 Macera"))
        assertNull(HayTvAdaptivePolicy.season("Sezon 0","Pilot"))
        assertNull(HayTvAdaptivePolicy.nextEpisodeIndex(3,4))
        assertEquals(2, HayTvAdaptivePolicy.nextEpisodeIndex(1,4))
    }
}
