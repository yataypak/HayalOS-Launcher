package com.hayalos.launcher

import org.junit.Assert.*
import org.junit.Test

class MediaDetailPresentationTest {
    @Test fun approvedThemesUseDistinctWideLayouts() {
        val nova = MediaDetailPresentation.layout("skin-nova-command", 1000f, 540f)
        val mosaic = MediaDetailPresentation.layout("skin-mosaic-pro", 1000f, 540f)
        val ivory = MediaDetailPresentation.layout("skin-ivory-lounge", 1000f, 540f)
        assertTrue(nova.wide && !nova.heroStacked && !nova.landscapeArtwork && !nova.posterOnRight)
        assertTrue(mosaic.landscapeArtwork && mosaic.posterFraction > nova.posterFraction)
        assertTrue(ivory.posterOnRight && ivory.guideFirst)
        assertEquals(3, listOf(nova.radius, mosaic.radius, ivory.radius).distinct().size)
    }

    @Test fun compactAndShortWindowsNeverForceTwoScrollableColumns() {
        listOf("skin-nova-command", "skin-mosaic-pro", "skin-ivory-lounge", "midnight").forEach { id ->
            val phone = MediaDetailPresentation.layout(id, 360f, 640f)
            assertTrue(phone.heroStacked && phone.stackedGuide && !phone.posterOnRight)
            assertTrue(MediaDetailPresentation.layout(id, 740f, 260f).stackedGuide)
        }
    }

    @Test fun sourceMetadataAloneIsNotPlaybackAndLiveNeverPretends() {
        assertFalse(MediaDetailPresentation.canOpen("builtin-stremio-cinemeta", "tt123", "", "", ""))
        assertTrue(MediaDetailPresentation.canOpen("personal", "episode-1", "", "", ""))
        assertTrue(MediaDetailPresentation.canOpen("", "", "org.example.player", "", ""))
        assertEquals("Yayın yerini ara", MediaDetailPresentation.playLabel(false, false, false, false, false))
        assertEquals("Kaynak bilgisi", MediaDetailPresentation.playLabel(false, true, false, false, false))
        assertEquals("Oynatıcıda bölüm seç", MediaDetailPresentation.playLabel(true, false, true, false, false))
        assertEquals("Devam et", MediaDetailPresentation.playLabel(true, false, false, true, false))
        assertEquals("Yayın yerini ara", MediaDetailPresentation.playLabel(true, false, false, true, true))
    }

    @Test fun episodeDialogUsesAvailableSeason() {
        assertEquals(3, MediaDetailPresentation.selectedSeason(listOf(5, 3), 1))
        assertEquals(5, MediaDetailPresentation.selectedSeason(listOf(5, 3), 5))
        assertEquals(1, MediaDetailPresentation.selectedSeason(emptyList(), 1))
    }
}
