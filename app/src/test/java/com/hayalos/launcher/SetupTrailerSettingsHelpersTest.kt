package com.hayalos.launcher

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SetupTrailerSettingsHelpersTest {

    @Test
    fun trailerVideoIdValidationAndWatchUrl() {
        assertTrue(HayalTrailerSupport.isValidVideoId("dQw4w9WgXcQ"))
        assertTrue(HayalTrailerSupport.isValidVideoId("AbC_123-xyZ"))
        assertFalse(HayalTrailerSupport.isValidVideoId(""))
        assertFalse(HayalTrailerSupport.isValidVideoId("short"))
        assertFalse(HayalTrailerSupport.isValidVideoId("too_long_video_id_123"))
        assertFalse(HayalTrailerSupport.isValidVideoId("bad!chars??"))
        assertEquals(
            "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
            HayalTrailerSupport.watchUrl(" dQw4w9WgXcQ ")
        )
        assertNull(HayalTrailerSupport.watchUrl("invalid"))
    }

    @Test
    fun trailerErrorMappingAndRetryEligibility() {
        assertFalse(HayalTrailerSupport.canRetryInline("VIDEO_NOT_PLAYABLE_IN_EMBEDDED_PLAYER"))
        assertFalse(HayalTrailerSupport.canRetryInline("VIDEO_NOT_FOUND"))
        assertFalse(HayalTrailerSupport.canRetryInline("INVALID_VIDEO_ID"))
        assertTrue(HayalTrailerSupport.canRetryInline("TIMEOUT"))
        assertTrue(HayalTrailerSupport.canRetryInline("HTML_5_PLAYER"))

        assertTrue(HayalTrailerSupport.mapErrorTurkish("VIDEO_NOT_PLAYABLE_IN_EMBEDDED_PLAYER").contains("gömülü oynatmaya kapalı"))
        assertTrue(HayalTrailerSupport.mapErrorTurkish("TIMEOUT").contains("zaman aşımı"))
        assertEquals("Türkçe", HayalTrailerSupport.languageDisplayTurkish("tr-TR"))
        assertEquals("İngilizce", HayalTrailerSupport.languageDisplayTurkish("en"))
        assertEquals("Dil doğrulanmadı", HayalTrailerSupport.languageDisplayTurkish(""))
    }

    @Test
    fun trailerTimeoutBoundary() {
        assertFalse(HayalTrailerSupport.shouldTimeout(ready = false, playing = false, elapsedMs = 5_000L))
        assertTrue(HayalTrailerSupport.shouldTimeout(ready = false, playing = false, elapsedMs = 12_000L))
        assertTrue(HayalTrailerSupport.shouldTimeout(ready = true, playing = false, elapsedMs = 12_500L))
        assertFalse(HayalTrailerSupport.shouldTimeout(ready = true, playing = true, elapsedMs = 20_000L))
    }

    @Test
    fun componentQueueFiltersCompletedAndFormatsTelemetry() {
        val selected = listOf(HayalComponent.SPEECH, HayalComponent.OCR, HayalComponent.SPEECH, HayalComponent.TRANSLATION)
        val pending = HayalComponentCatalog.filterPendingForQueue(selected, setOf(HayalComponent.SPEECH.name))
        assertEquals(listOf(HayalComponent.OCR, HayalComponent.TRANSLATION), pending)

        assertEquals(0L, HayalComponentCatalog.computeEtaSeconds(0L, 100_000L))
        assertNull(HayalComponentCatalog.computeEtaSeconds(10_000L, 500L))
        assertEquals(10L, HayalComponentCatalog.computeEtaSeconds(1_000_000L, 100_000L))

        assertEquals("500 B", HayalComponentCatalog.formatBytesTr(500L))
        assertEquals("2 KB", HayalComponentCatalog.formatBytesTr(2048L))
        assertEquals("10 sn", HayalComponentCatalog.formatEtaTr(10L))
        assertEquals("1 dk 5 sn", HayalComponentCatalog.formatEtaTr(65L))
        assertEquals(3, HayalComponentCatalog.all().size)
    }

    @Test
    fun settingsCenterRecentListSearchAndUndoStack() {
        val recents = SettingsCenterStore.pushRecentList(listOf(2, 3, 4), 3, limit = 3)
        assertEquals(listOf(3, 2, 4), recents)

        val rows = listOf(
            IndexedSettingRow(1, "Görünüm", "Tema galerisi", "Renk seç", "Koyu") {},
            IndexedSettingRow(14, "Sistem", "Geliştirici seçenekleri", "Android araçları", "Aç") {},
            IndexedSettingRow(14, "Sistem", "Modüler bileşen: Ses tanıma", "Vosk motoru", "Kur") {}
        )
        val basicRows = SettingsCenterStore.filterRows(rows, "", SettingsViewMode.BASIC)
        assertEquals(2, basicRows.size)

        val searchRows = SettingsCenterStore.filterRows(rows, "vosk", SettingsViewMode.BASIC)
        assertEquals(1, searchRows.size)
        assertEquals("Modüler bileşen: Ses tanıma", searchRows.first().title)

        var value = 10
        val undo = SettingsUndoStack(maxEntries = 2)
        undo.push("A") { value = 1 }
        undo.push("B") { value = 2 }
        undo.push("C") { value = 3 }
        assertEquals(2, undo.size)
        assertEquals("C", undo.popAndUndo())
        assertEquals(3, value)
        assertEquals("B", undo.popAndUndo())
        assertEquals(2, value)
        assertNull(undo.popAndUndo())
    }
}
