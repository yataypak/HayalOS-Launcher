package com.hayalos.launcher

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NuvioQuickJsAndPdfUnitTest {

    @Test
    fun resolveScraperScriptUrlHandlesRelativeAndRejectsInsecureSchemes() {
        val manifest = "https://raw.githubusercontent.com/org/repo/main/manifest.json"
        assertEquals(
            "https://raw.githubusercontent.com/org/repo/main/providers/tr.js",
            LiveTvPluginRepositories.resolveScraperScriptUrl(manifest, "providers/tr.js")
        )
        assertEquals(
            "https://raw.githubusercontent.com/org/repo/main/tr.js",
            LiveTvPluginRepositories.resolveScraperScriptUrl(manifest, "/tr.js")
        )
        assertEquals(
            "https://cdn.example.org/plugin.js",
            LiveTvPluginRepositories.resolveScraperScriptUrl(manifest, "https://cdn.example.org/plugin.js")
        )
        assertNull(LiveTvPluginRepositories.resolveScraperScriptUrl(manifest, "http://insecure.example.org/a.js"))
        assertNull(LiveTvPluginRepositories.resolveScraperScriptUrl(manifest, "file:///etc/passwd"))
        assertNull(LiveTvPluginRepositories.resolveScraperScriptUrl(manifest, "javascript:alert(1)"))
        assertNull(LiveTvPluginRepositories.resolveScraperScriptUrl(manifest, "   "))
    }

    @Test
    fun parseResolvedStreamsSupportsArraysAndWrappedObjectsAndFiltersBadUrls() {
        val rawArray = """
            [
              {
                "title": "Türkçe 1080p",
                "url": "https://cdn.example.org/stream.m3u8",
                "quality": "1080p",
                "language": "TR",
                "size": "1.4 GB",
                "headers": {"Referer": "https://ref.example.org/", "Empty": ""}
              },
              {
                "title": "Kötü Protokol",
                "url": "file:///data/local/tmp/video.mp4"
              },
              {
                "title": "Kısa URL",
                "url": "http://a"
              }
            ]
        """.trimIndent()
        val parsedArray = LiveTvPluginRepositories.parseResolvedStreams(rawArray, "TestSaglayici")
        assertEquals(1, parsedArray.size)
        val first = parsedArray.first()
        assertEquals("Türkçe 1080p", first.title)
        assertEquals("https://cdn.example.org/stream.m3u8", first.streamUrl)
        assertEquals("1080p", first.quality)
        assertEquals("TestSaglayici", first.provider)
        assertEquals("TR", first.language)
        assertEquals(mapOf("Referer" to "https://ref.example.org/"), first.headers)

        val wrapped = """
            {
              "streams": [
                {"name": "Bölüm Akışı", "url": "http://media.example.org/ep1.mp4", "provider": "AltSaglayici"}
              ]
            }
        """.trimIndent()
        val parsedWrapped = LiveTvPluginRepositories.parseResolvedStreams(wrapped, "Varsayilan")
        assertEquals(1, parsedWrapped.size)
        assertEquals("Bölüm Akışı", parsedWrapped.first().title)
        assertEquals("AltSaglayici", parsedWrapped.first().provider)

        assertTrue(LiveTvPluginRepositories.parseResolvedStreams("not-json", "P").isEmpty())
    }

    @Test
    fun toIptvEntryMapsMovieAndEpisodeFieldsCleanly() {
        val stream = LiveTvPluginRepositories.NuvioResolvedStream(
            title = "Kaynak 1",
            streamUrl = "https://cdn.example.org/video.mp4",
            quality = "4K",
            provider = "NuvioTR",
            language = "Türkçe",
            size = "2.1 GB"
        )
        val movieEntry = LiveTvPluginRepositories.toIptvEntry(
            stream = stream,
            mediaTitle = "Örnek Film",
            mediaType = "movie",
            itemId = "tt1234567",
            poster = "https://cdn.example.org/poster.jpg"
        )
        assertEquals("movie", movieEntry.kind)
        assertEquals("Örnek Film", movieEntry.name)
        assertEquals("tt1234567", movieEntry.imdbId)
        assertEquals("nuvio-js", movieEntry.sourceId)
        assertTrue(movieEntry.versionLabel.contains("NuvioTR"))
        assertTrue(movieEntry.versionLabel.contains("4K"))

        val episodeEntry = LiveTvPluginRepositories.toIptvEntry(
            stream = stream,
            mediaTitle = "Örnek Dizi",
            mediaType = "tv",
            itemId = "550"
        )
        assertEquals("episode", episodeEntry.kind)
        assertEquals("", episodeEntry.imdbId)
    }

    @Test
    fun pdfAndQuickJsComponentsAreRegisteredInCatalogAndMetadata() {
        val entries = HayalComponent.entries.toSet()
        assertTrue(HayalComponent.PDF in entries)
        assertTrue(HayalComponent.QUICKJS in entries)
        assertEquals("HayalOS-PDF.apk", HayalComponent.PDF.asset)
        assertEquals("HayalOS-QuickJS.apk", HayalComponent.QUICKJS.asset)
        assertEquals("com.hayalos.components.pdf.PdfTextService", HayalComponent.PDF.entry)
        assertEquals("com.hayalos.components.quickjs.QuickJsService", HayalComponent.QUICKJS.entry)

        val descriptors = HayalComponentCatalog.all().associateBy { it.component }
        assertTrue(descriptors.containsKey(HayalComponent.PDF))
        assertTrue(descriptors.containsKey(HayalComponent.QUICKJS))
        assertTrue(descriptors[HayalComponent.PDF]!!.description.contains("PDFBox"))
        assertTrue(descriptors[HayalComponent.QUICKJS]!!.description.contains("QuickJS"))
    }

    @Test
    fun castSenderDefaultsToOfficialDefaultReceiverWhenCustomIdUnset() {
        val effective = HayalCastSender.effectiveReceiverAppId()
        assertTrue(effective.isNotBlank())
        assertFalse(HayalCastSender.receiverModeLabel().isBlank())
        assertTrue(HayalCastProtocol.readiness(receiverAppId = effective, sdkBundled = true).ready)
    }
}
