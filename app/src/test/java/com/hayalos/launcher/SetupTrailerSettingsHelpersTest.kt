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
    fun trailerUrlRejectsWrongHostAndOverlongId() {
        val id = "dQw4w9WgXcQ"
        listOf(
            "https://youtu.be/$id?t=5",
            "https://www.youtube.com/watch?v=$id&list=test",
            "https://m.youtube.com/shorts/$id",
            "https://www.youtube-nocookie.com/embed/$id",
            "youtu.be/$id"
        ).forEach { assertEquals(id, HayalTrailerSupport.cleanVideoId(it)) }
        listOf(
            "https://example.org/watch?v=$id",
            "https://notyoutube.com/embed/$id",
            "https://youtube.com.example.org/watch?v=$id",
            "https://youtu.be/${id}A",
            "https://www.youtube.com/watch?v=${id}A",
            "https://www.youtube.com/playlist?list=$id",
            "https://youtube.com@example.org/watch?v=$id",
            "ftp://youtu.be/$id"
        ).forEach { assertNull(it, HayalTrailerSupport.cleanVideoId(it)) }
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
    fun rankedTrailersPreferVerifiedSourcesAndKeepBestDuplicate() {
        val tr = TrailerCandidate("12345678901", "tr", official = true, source = "TMDB")
        val en = TrailerCandidate("01234567890", "en", official = true)
        val unverified = tr.copy(official = false)
        assertEquals(listOf(tr, en), HayalTrailerSupport.rankCandidates(listOf(unverified, en, tr, tr.copy(videoId = "invalid"))))
        assertFalse(HayalTrailerSupport.canRetryInline("REQUEST_MISSING_HTTP_REFERER"))
        assertTrue(HayalTrailerSupport.mapErrorTurkish("REQUEST_MISSING_HTTP_REFERER").contains("153"))
    }

    @Test
    fun trailerFallbackUsesVerifiedEmbedsAndNeverRepeatsRejectedIds() {
        val blocked = TrailerCandidate("12345678901", "tr", official = true, source = "TMDB")
        val second = TrailerCandidate("01234567890", "tr", official = true, source = "TMDB")
        val verified = TrailerCandidate("AbC_123-xyZ", "en", official = true, source = "YouTube API")
        val unverified = verified.copy(official = false)
        assertEquals(blocked, HayalTrailerSupport.rankCandidates(listOf(unverified, blocked)).first())
        assertEquals(verified, HayalTrailerSupport.rankCandidates(listOf(blocked, second, verified)).first())
        assertEquals(verified, HayalTrailerSupport.nextFallbackCandidate(blocked.videoId, setOf(blocked.videoId), listOf(blocked, second, verified)))
        assertEquals(second, HayalTrailerSupport.nextFallbackCandidate(verified.videoId, setOf(blocked.videoId), listOf(blocked, second, verified)))
        assertNull(HayalTrailerSupport.nextFallbackCandidate(second.videoId, setOf(blocked.videoId, verified.videoId), listOf(blocked, second, verified)))
        assertTrue(HayalTrailerSupport.shouldTryNextCandidate("150"))
        assertTrue(HayalTrailerSupport.shouldTryNextCandidate("5"))
        assertTrue(HayalTrailerSupport.shouldTryNextCandidate("HTML_5_PLAYER"))
        assertFalse(HayalTrailerSupport.shouldTryNextCandidate("UNKNOWN"))
    }

    @Test
    fun trailerTimeoutBoundary() {
        assertFalse(HayalTrailerSupport.shouldTimeout(ready = false, playing = false, elapsedMs = 5_000L))
        assertTrue(HayalTrailerSupport.shouldTimeout(ready = false, playing = false, elapsedMs = 12_000L))
        assertTrue(HayalTrailerSupport.shouldTimeout(ready = true, playing = false, elapsedMs = 12_500L))
        assertFalse(HayalTrailerSupport.shouldTimeout(ready = true, playing = true, elapsedMs = 20_000L))
        assertTrue(HayalTrailerSupport.hasPositionChanged(1f, 1.5f))
        assertTrue(HayalTrailerSupport.hasPositionChanged(8f, 2f))
        assertFalse(HayalTrailerSupport.hasPositionChanged(1f, 1.1f))
        assertFalse(HayalTrailerSupport.hasPositionChanged(1f, Float.NaN))
        assertFalse(HayalTrailerSupport.hasPlaybackStalled(true,true,19_999L))
        assertTrue(HayalTrailerSupport.hasPlaybackStalled(true,true,20_000L))
        assertFalse(HayalTrailerSupport.hasPlaybackStalled(true,false,25_000L))
        assertFalse(HayalTrailerSupport.hasPlaybackStalled(false,true,25_000L))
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
        assertEquals(HayalComponent.entries.toSet(), HayalComponentCatalog.all().map { it.component }.toSet())
        assertFalse(HayalComponent.SPEECH.bundled)
        assertFalse(HayalComponent.PDF.bundled)
        assertEquals(listOf(HayalComponent.SPEECH, HayalComponent.PDF, HayalComponent.OCR), HayalComponentCatalog.filterPendingForQueue(
            listOf(HayalComponent.SPEECH, HayalComponent.PDF, HayalComponent.OCR), emptySet()
        ))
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

    @Test
    fun trailerNumericErrorCodesAndReferrerOrigin() {
        assertEquals("https://com.hayalos.launcher", HayalTrailerSupport.referrerOrigin("com.hayalos.launcher"))
        assertEquals("https://com.hayalos.launcher.debug", HayalTrailerSupport.referrerOrigin(" https://com.hayalos.launcher.debug/ "))

        assertFalse(HayalTrailerSupport.canRetryInline("153"))
        assertFalse(HayalTrailerSupport.canRetryInline("101"))
        assertFalse(HayalTrailerSupport.canRetryInline("150"))
        assertFalse(HayalTrailerSupport.canRetryInline("100"))
        assertTrue(HayalTrailerSupport.canRetryInline("2"))
        assertTrue(HayalTrailerSupport.canRetryInline("5"))

        assertTrue(HayalTrailerSupport.mapErrorTurkish("153").isNotBlank())
        assertTrue(HayalTrailerSupport.mapErrorTurkish("101").contains("gömülü oynatmaya kapalı"))
        assertTrue(HayalTrailerSupport.mapErrorTurkish("150").contains("gömülü oynatmaya kapalı"))
        assertTrue(HayalTrailerSupport.mapErrorTurkish("100").isNotBlank())
        assertTrue(HayalTrailerSupport.mapErrorTurkish("2").isNotBlank())
        assertTrue(HayalTrailerSupport.mapErrorTurkish("5").isNotBlank())
    }

    @Test
    fun componentContentRangeAndResumeValidation() {
        val parsed = HayalComponentCatalog.parseContentRange("bytes 100-999/2000")
        assertEquals(ParsedContentRange(100L, 999L, 2000L), parsed)
        assertNull(HayalComponentCatalog.parseContentRange("bytes 500-100/2000"))
        assertNull(HayalComponentCatalog.parseContentRange("bytes 0-2000/2000"))
        assertNull(HayalComponentCatalog.parseContentRange("invalid"))

        assertTrue(HayalComponentCatalog.validateResumeResponse(206, "bytes 100-999/2000", 100L, 2000L))
        assertFalse(HayalComponentCatalog.validateResumeResponse(206, "bytes 0-999/2000", 100L, 2000L))
        assertFalse(HayalComponentCatalog.validateResumeResponse(206, "bytes 100-999/3000", 100L, 2000L))
        assertFalse(HayalComponentCatalog.validateResumeResponse(200, "bytes 100-999/2000", 100L, 2000L))
        assertFalse(HayalComponentCatalog.validateResumeResponse(416, "bytes */2000", 100L, 2000L))

        val remote = mapOf(
            HayalComponent.SPEECH to RemoteComponentInfo(
                component = HayalComponent.SPEECH,
                tag = HayalComponentCatalog.COMPONENTS_RELEASE_TAG,
                sizeBytes = 10_000_000L,
                sha256 = "abc123",
                assetUrl = "https://example.invalid/speech.apk",
                updatedAt = "2026-12-21T00:00:00Z"
            ),
            HayalComponent.OCR to RemoteComponentInfo(
                component = HayalComponent.OCR,
                tag = HayalComponentCatalog.COMPONENTS_RELEASE_TAG,
                sizeBytes = 5_000_000L,
                sha256 = "def456",
                assetUrl = "https://example.invalid/ocr.apk",
                updatedAt = "2026-12-21T00:00:00Z"
            )
        )
        assertEquals(
            15_000_000L,
            HayalComponentCatalog.totalRequiredBytes(setOf(HayalComponent.SPEECH, HayalComponent.OCR), remote, includeMargin = false)
        )
        assertEquals(
            15_000_000L + HayalComponentCatalog.STORAGE_SAFETY_MARGIN_BYTES,
            HayalComponentCatalog.totalRequiredBytes(setOf(HayalComponent.SPEECH, HayalComponent.OCR), remote, includeMargin = true)
        )
        assertEquals(0L, HayalComponentCatalog.totalRequiredBytes(emptySet(), remote, includeMargin = true))
    }

    @Test
    fun setupMascotHasTenStagesAndEditorHasFourteenCategories() {
        assertEquals(10, HayalMascotMood.entries.size)
        assertEquals(14, editorAllTabs.size)
        assertEquals(12, editorComponentTargets.size)
        assertTrue(editorComponentTargets.all { it.supportedTabs.isNotEmpty() })
        assertTrue(editorComponentTargets.all { target -> target.supportedTabs.all { id -> id in 0..13 } })
    }

    @Test
    fun settingsGroupsContainAllVisibleCategoriesIncludingNineteenTwentyTwentyOne() {
        val categoryIds = HAYALOS_SETTINGS_GROUPS.flatMap { it.second }
        assertEquals(categoryIds.size, categoryIds.toSet().size)
        assertEquals(
            listOf(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 12, 13, 14, 16, 18, 19, 20, 21),
            categoryIds.sorted()
        )
        val groupNames = HAYALOS_SETTINGS_GROUPS.map { it.first }
        assertEquals(groupNames.size, groupNames.toSet().size)
        assertEquals(listOf(21), HAYALOS_SETTINGS_GROUPS.firstOrNull { it.first == "HayPlayer" }?.second)
        assertEquals("Almanca", HayalTrailerSupport.languageDisplayTurkish("de"))
    }

    @Test
    fun settingsSearchSupportsTurkishCaseFoldingForHayPlayerStyles() {
        val rows = listOf(
            IndexedSettingRow(21, "HayPlayer", "HayPlayer arayüz tasarımı", "Klasik, Cinema Glass veya Canlı Merkez düzenini seç", "Canlı Merkez") {},
            IndexedSettingRow(1, "Görünüm", "Tema galerisi", "Renk seç", "Koyu") {}
        )
        assertEquals(1, SettingsCenterStore.filterRows(rows, "canlı merkez", SettingsViewMode.BASIC).size)
        assertEquals(1, SettingsCenterStore.filterRows(rows, "canli merkez", SettingsViewMode.BASIC).size)
        assertEquals(1, SettingsCenterStore.filterRows(rows, "CANLI MERKEZ", SettingsViewMode.BASIC).size)
        assertEquals(1, SettingsCenterStore.filterRows(rows, "cinema glass", SettingsViewMode.BASIC).size)
        assertEquals(1, SettingsCenterStore.filterRows(rows, "hayplayer", SettingsViewMode.BASIC).size)
        assertEquals(1, SettingsCenterStore.filterRows(rows, "arayüz", SettingsViewMode.BASIC).size)
        assertEquals(1, SettingsCenterStore.filterRows(rows, "arayuz", SettingsViewMode.BASIC).size)
    }

    @Test
    fun trailerOEmbedValidationAndRuntimeBlockedCacheWorkSafely() {
        val validBody = """{"title":"Official Trailer","html":"<iframe width=\"560\" height=\"315\" src=\"https://www.youtube.com/embed/abc\"></iframe>"}"""
        assertTrue(HayalTrailerSupport.isOEmbedPayloadValid(200, validBody))
        assertFalse(HayalTrailerSupport.isOEmbedPayloadValid(200, """{"title":"No embed"}"""))
        assertFalse(HayalTrailerSupport.isOEmbedPayloadValid(200, ""))
        assertFalse(HayalTrailerSupport.isOEmbedPayloadValid(401, validBody))
        assertFalse(HayalTrailerSupport.isOEmbedPayloadValid(403, validBody))
        assertFalse(HayalTrailerSupport.isOEmbedPayloadValid(404, validBody))
        // Transient server/rate-limit codes should fail open rather than permanently dropping valid trailers
        assertTrue(HayalTrailerSupport.isOEmbedPayloadValid(429, ""))
        assertTrue(HayalTrailerSupport.isOEmbedPayloadValid(503, ""))

        assertTrue(HayalTrailerSupport.isRuntimeBlockableError("101"))
        assertTrue(HayalTrailerSupport.isRuntimeBlockableError("150"))
        assertFalse(HayalTrailerSupport.isRuntimeBlockableError("153"))
        assertTrue(HayalTrailerSupport.isRuntimeBlockableError("100"))
        assertFalse(HayalTrailerSupport.isRuntimeBlockableError("2"))
        assertFalse(HayalTrailerSupport.isRuntimeBlockableError("5"))

        val candidates = listOf(
            TrailerCandidate(videoId = "vidA1234567", language = "tr", title = "Title A", official = true, source = "YouTube", isTeaser = false),
            TrailerCandidate(videoId = "vidB1234567", language = "en", title = "Title B", official = true, source = "YouTube", isTeaser = false)
        )
        assertEquals(listOf("vidB1234567"), HayalTrailerSupport.filterBlockedIds(candidates, setOf("vidA1234567")).map { it.videoId })

        val now = 1_700_000_000_000L
        val entries = mapOf(
            "expired1234" to (now - 25L * 60 * 60 * 1000),
            "freshA12345" to (now - 1000L),
            "freshB12345" to (now - 500L)
        )
        val pruned = HayalTrailerRepository.pruneBlockedEntries(entries, nowMs = now, maxEntries = 2)
        assertEquals(setOf("freshA12345", "freshB12345"), pruned.keys)
    }

    @Test
    fun topIconAppearanceKeyMappingMatchesTvHomeKeys() {
        assertEquals("nav_ana", HayalSettingsCatalog.appearanceKeyForTopIcon("home"))
        assertEquals("nav_hayplayer", HayalSettingsCatalog.appearanceKeyForTopIcon("tv"))
        assertEquals("nav_haybook", HayalSettingsCatalog.appearanceKeyForTopIcon("haybook"))
        assertEquals("nav_haycast", HayalSettingsCatalog.appearanceKeyForTopIcon("haycast"))
        assertEquals("nav_uygulamalar", HayalSettingsCatalog.appearanceKeyForTopIcon("apps"))
        assertEquals("search", HayalSettingsCatalog.appearanceKeyForTopIcon("search"))
        assertEquals("weather", HayalSettingsCatalog.appearanceKeyForTopIcon("weather"))
        assertEquals("prayer", HayalSettingsCatalog.appearanceKeyForTopIcon("prayer"))
        assertEquals("adhan", HayalSettingsCatalog.appearanceKeyForTopIcon("adhan"))
        assertEquals("clock", HayalSettingsCatalog.appearanceKeyForTopIcon("clock"))
        assertEquals("qr", HayalSettingsCatalog.appearanceKeyForTopIcon("qr"))
    }

    @Test
    fun parseTrailerCandidatesDistinguishesLanguageAndRejectsUnrelatedVideos() {
        val sampleHtml = """
            {"videoId":"trOff123456","title":{"runs":[{"text":"The Lost World Resmi Türkçe Fragman"}]}}
            {"videoId":"enOff123456","title":{"runs":[{"text":"The Lost World Official Trailer"}]}}
            {"videoId":"badFan12345","title":{"runs":[{"text":"The Lost World Fan Made Trailer"}]}}
            {"videoId":"badStop1234","title":{"runs":[{"text":"The Secret Garden Official Trailer"}]}}
            {"videoId":"teasEn12345","title":{"runs":[{"text":"The Lost World Official Teaser"}]}}
        """.trimIndent()
        val parsed = HayalTrailerRepository.parseCandidates(sampleHtml, "The Lost World", "tr")
        assertEquals(listOf("trOff123456", "enOff123456", "teasEn12345"), parsed.map { it.videoId })
        assertEquals("tr", parsed[0].language)
        assertTrue(parsed[0].official)
        assertFalse(parsed[0].isTeaser)
        // English trailer returned under a Turkish query must NOT be mislabeled as Turkish
        assertEquals("en", parsed[1].language)
        assertTrue(parsed[1].official)
        assertFalse(parsed[1].isTeaser)
        assertEquals("en", parsed[2].language)
        assertTrue(parsed[2].isTeaser)
    }

    @Test
    fun posterTitleMatchRejectsShortSubstringsAndAcceptsCloseMatches() {
        assertEquals(100, HayalPosterRepository.titleMatchScore("matrix", "matrix"))
        assertEquals(0, HayalPosterRepository.titleMatchScore("up", "supernatural"))
        assertEquals(0, HayalPosterRepository.titleMatchScore("it", "titanic"))
        assertEquals(0, HayalPosterRepository.titleMatchScore("dark", "darker"))
        assertEquals(0, HayalPosterRepository.titleMatchScore("lost", "almostfamous"))
        assertEquals(0, HayalPosterRepository.titleMatchScore("matrix", "thematrixreloadedandmore"))
        assertTrue(HayalPosterRepository.titleMatchScore("matrix", "thematrix") >= 80)
        assertTrue(HayalPosterRepository.titleMatchScore("breakingbad", "breakingbadtr") >= 80)
    }

    @Test
    fun resolveMultiViewSlotsPreservesActiveSlotsAcrossRefreshes() {
        val available = listOf("s|1", "s|2", "s|3", "s|4", "s|5")
        val initial = resolveMultiViewSlots(
            currentSlots = emptyList(),
            availableOrderedKeys = available,
            savedKeys = listOf("s|4", "s|2"),
            initialKey = "s|3",
            alreadyRestored = false,
            initialKeyChanged = false
        )
        assertEquals(listOf("s|3", "s|4", "s|2", "s|1"), initial)

        // Routine list refresh (e.g. EPG/logo update) must keep user's chosen layout and intentional empty slot
        val userLayout = listOf("s|2", "", "s|5", "s|1")
        val afterRefresh = resolveMultiViewSlots(
            currentSlots = userLayout,
            availableOrderedKeys = available,
            savedKeys = listOf("s|4", "s|2"),
            initialKey = "s|3",
            alreadyRestored = true,
            initialKeyChanged = false
        )
        assertEquals(userLayout, afterRefresh)

        // Removed channel is cleared without disturbing other active slots
        val afterRemoval = resolveMultiViewSlots(
            currentSlots = userLayout,
            availableOrderedKeys = listOf("s|1", "s|2", "s|3"),
            savedKeys = emptyList(),
            initialKey = "s|3",
            alreadyRestored = true,
            initialKeyChanged = false
        )
        assertEquals(listOf("s|2", "", "", "s|1"), afterRemoval)
    }

    @Test
    fun dailymotionFallbackValidationParsingAndRankingWorkSafely() {
        assertEquals("x8abc12", HayalTrailerSupport.cleanDailymotionId("X8ABC12"))
        assertEquals("x8abc12", HayalTrailerSupport.cleanDailymotionId("https://www.dailymotion.com/video/x8abc12"))
        assertEquals("x8abc12", HayalTrailerSupport.cleanDailymotionId("https://www.dailymotion.com/embed/video/x8abc12"))
        assertEquals("x8abc12", HayalTrailerSupport.cleanDailymotionId("https://dai.ly/x8abc12"))
        assertNull(HayalTrailerSupport.cleanDailymotionId("https://evil.example/video/x8abc12"))
        assertNull(HayalTrailerSupport.cleanDailymotionId("not-an-id"))

        val sampleDmJson = """
            {
              "list": [
                {"id":"x8dmtr1","title":"Dune Çöl Gezegeni Resmi Türkçe Fragman","duration":145,"verified":true,"allow_embed":true,"thumbnail_url":"https://s1.dmcdn.net/v/1.jpg"},
                {"id":"x8noemb","title":"Dune Çöl Gezegeni Official Trailer","duration":140,"verified":true,"allow_embed":false,"thumbnail_url":"https://s1.dmcdn.net/v/2.jpg"},
                {"id":"x8fanmd","title":"Dune Çöl Gezegeni Fan Made Trailer","duration":120,"verified":false,"allow_embed":true},
                {"id":"x8other","title":"Totally Different Movie Official Trailer","duration":120,"verified":true,"allow_embed":true},
                {"id":"x8short","title":"Dune Çöl Gezegeni Fragman","duration":5,"verified":false,"allow_embed":true}
              ]
            }
        """.trimIndent()
        val parsed = HayalTrailerRepository.parseDailymotionCandidates(sampleDmJson, "Dune Çöl Gezegeni", "tr")
        assertEquals(1, parsed.size)
        val dm = parsed.first()
        assertEquals("x8dmtr1", dm.videoId)
        assertEquals("tr", dm.language)
        assertEquals(HayalTrailerSupport.PROVIDER_DAILYMOTION, dm.provider)
        assertTrue(dm.official)
        assertTrue(HayalTrailerSupport.isValidCandidate(dm))
        assertEquals("Dailymotion'da aç", HayalTrailerSupport.openLabelFor(dm))
        assertEquals("https://www.dailymotion.com/video/x8dmtr1", HayalTrailerSupport.watchUrlFor(dm))
        assertEquals(
            "https://www.dailymotion.com/embed/video/x8dmtr1?api=postMessage&autoplay=0&mute=1&start=15&ui-logo=0&queue-enable=false",
            HayalTrailerSupport.dailymotionEmbedUrl("x8dmtr1", startSecond = 15f, muted = true, autoPlay = false)
        )

        val yt = TrailerCandidate("ytVid123456", language = "en", title = "Dune Trailer", official = false, source = "YouTube")
        val ranked = HayalTrailerSupport.rankCandidates(listOf(dm, yt))
        assertEquals(listOf("ytVid123456", "x8dmtr1"), ranked.map { it.videoId })
        assertEquals("YouTube'da aç", HayalTrailerSupport.openLabelFor(yt))
        assertEquals(dm.videoId, HayalTrailerSupport.nextFallbackCandidate(yt.videoId, setOf(yt.videoId), ranked)?.videoId)

        assertEquals("x8dmtr1", HayalTrailerSupport.cleanAnyCandidateId("https://dai.ly/X8DMTR1"))
        assertEquals("ytVid123456", HayalTrailerSupport.cleanAnyCandidateId("https://youtu.be/ytVid123456"))
        assertEquals(listOf("x8dmtr1"), HayalTrailerSupport.filterBlockedIds(ranked, setOf("ytVid123456")).map { it.videoId })
        assertEquals(emptyList<String>(), HayalTrailerSupport.filterBlockedIds(ranked, setOf("ytVid123456", "x8dmtr1")).map { it.videoId })

        val now = 1_700_000_000_000L
        val dmPruned = HayalTrailerRepository.pruneBlockedEntries(
            mapOf("x8dmtr1" to now - 500L, "ytVid123456" to now - 1000L, "bad" to now - 100L),
            nowMs = now
        )
        assertEquals(setOf("x8dmtr1", "ytVid123456"), dmPruned.keys)
    }

    @Test
    fun driveResumableSessionValidationWorksSafely() {
        assertTrue(HayTvDriveRecording.isValidResumableUrl("https://www.googleapis.com/upload/drive/v3/files?upload_id=abc"))
        assertTrue(HayTvDriveRecording.isValidResumableUrl("https://upload.googleapis.com/upload/drive/v3/files?upload_id=xyz"))
        assertFalse(HayTvDriveRecording.isValidResumableUrl("http://www.googleapis.com/upload/drive/v3/files?upload_id=abc"))
        assertFalse(HayTvDriveRecording.isValidResumableUrl("https://evil.example/upload/drive/v3/files"))
        assertFalse(HayTvDriveRecording.isValidResumableUrl("https://user:pass@www.googleapis.com/upload/drive/v3/files"))

        assertTrue(HayTvDriveRecording.shouldClearResumableSession(200))
        assertTrue(HayTvDriveRecording.shouldClearResumableSession(201))
        assertTrue(HayTvDriveRecording.shouldClearResumableSession(404))
        assertTrue(HayTvDriveRecording.shouldClearResumableSession(410))
        assertFalse(HayTvDriveRecording.shouldClearResumableSession(308))
        assertFalse(HayTvDriveRecording.shouldClearResumableSession(401))
        assertFalse(HayTvDriveRecording.shouldClearResumableSession(429))
        assertFalse(HayTvDriveRecording.shouldClearResumableSession(503))
    }

    @Test
    fun trailerFiltersRejectUncertainEmbedPermissionsShortSubstringsAndNonTrailers() {
        val dmJson = """
            {
              "list": [
                {"id":"x8noflag","title":"Up Official Trailer","duration":120,"verified":true},
                {"id":"x8nullfl","title":"Up Official Trailer","duration":120,"verified":true,"allow_embed":null},
                {"id":"x8super1","title":"Super Movie Official Trailer","duration":120,"verified":true,"allow_embed":true},
                {"id":"x8ep1234","title":"Up Full Episode Trailer","duration":120,"verified":true,"allow_embed":true},
                {"id":"x8intvw1","title":"Up Director Interview Trailer","duration":120,"verified":true,"allow_embed":true},
                {"id":"x8upgood","title":"Up Resmi Türkçe Fragman","duration":135,"verified":true,"allow_embed":true}
              ]
            }
        """.trimIndent()
        val dmParsed = HayalTrailerRepository.parseDailymotionCandidates(dmJson, "Up", "tr")
        assertEquals(listOf("x8upgood"), dmParsed.map { it.videoId })

        val ytHtml = """
            {"videoId":"ytWrongSub1","title":{"runs":[{"text":"Setup Guide Official Trailer"}]}}
            {"videoId":"ytInterview","title":{"runs":[{"text":"Her Interview Teaser"}]}}
            {"videoId":"ytHeroWrong","title":{"runs":[{"text":"Super Hero Official Trailer"}]}}
            {"videoId":"ytGoodHer11","title":{"runs":[{"text":"Her Official Trailer"}]}}
        """.trimIndent()
        val ytHer = HayalTrailerRepository.parseCandidates(ytHtml, "Her", "en")
        assertEquals(listOf("ytGoodHer11"), ytHer.map { it.videoId })
    }

    @Test
    fun staleRecordingFolderRecoveryAndDriveAuthRefreshWorkSafely() {
        val tempRoot = java.nio.file.Files.createTempDirectory("haytv-rec-test").toFile()
        try {
            val staleFolder = java.io.File(tempRoot, "haytv-dvr-plan-1")
            staleFolder.mkdirs()
            java.io.File(staleFolder, "seg0.ts").writeText("partial")
            HayTvRecordings.prepareRecordingFolder(staleFolder)
            assertTrue(staleFolder.isDirectory)
            assertFalse(java.io.File(staleFolder, "seg0.ts").exists())

            val completedFolder = java.io.File(tempRoot, "haytv-dvr-plan-2")
            completedFolder.mkdirs()
            java.io.File(completedFolder, "title.txt").writeText("Haberler")
            java.io.File(completedFolder, "index.m3u8").writeText("#EXTM3U")
            HayTvRecordings.prepareRecordingFolder(completedFolder)
            assertTrue(java.io.File(completedFolder, "index.m3u8").isFile)
        } finally {
            tempRoot.deleteRecursively()
        }

        assertTrue(HayTvDriveRecording.shouldRefreshAuth(401, hasRefresher = true, alreadyRetried = false))
        assertFalse(HayTvDriveRecording.shouldRefreshAuth(401, hasRefresher = true, alreadyRetried = true))
        assertFalse(HayTvDriveRecording.shouldRefreshAuth(401, hasRefresher = false, alreadyRetried = false))
        assertFalse(HayTvDriveRecording.shouldRefreshAuth(503, hasRefresher = true, alreadyRetried = false))

        assertTrue(HayalUpdateManager.compareVersions("4.4.0-ci.22", "4.4.0-ci.21") > 0)
        assertTrue(HayalUpdateManager.compareVersions("4.4.0-ci.21", "4.4.0-ci.21") <= 0)
        assertTrue(HayalUpdateManager.compareVersions("4.4.0-ci.21", "4.4.0") > 0)
        assertTrue(HayalUpdateManager.compareVersions("4.4.1", "4.4.0-ci.21") > 0)
    }
}
