package com.hayalos.launcher

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TurkiyeCatalogTest {
    @Test
    fun bundledTvAndRadioOpenWithoutDownloadingADirectory() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        for (source in HAYALOS_BUILTIN_IPTV_SOURCES) {
            assertTrue(TurkiyeCatalog.includes(source))
            assertFalse(TurkiyeCatalog.includes(source.copy(address = "https://example.invalid")))
            val entries = IptvRepository.load(context, source)
            val radio = source.type == "radio-browser"
            assertTrue(entries.size >= if (radio) 600 else 120)
            assertEquals(entries.size, entries.distinctBy { it.id }.size)
            assertTrue(entries.all { item ->
                item.sourceId == source.id && item.name.isNotBlank() &&
                    item.kind == (if (radio) "radio" else "live") &&
                    item.streamUrl.startsWith("http") && item.streamUrl !in item.alternateUrls
            })
            if (!radio) {
                assertTrue(entries.any { it.group.startsWith("Ulusal") })
                assertTrue(entries.any { it.group.startsWith("Yerel") })
                assertTrue(entries.any { it.id == "TRT1.tr" && it.id == it.epgId })
            }
        }
    }

    @Test
    fun refreshKeepsFavoritesAndAddsFallbacks() {
        val entry = IptvEntry("id","Channel","https://example.org/main.m3u8")
        val update = entry.copy(streamUrl = "https://example.org/other.m3u8")
        val extra = entry.copy(id = "new", streamUrl = "https://example.org/new.m3u8")
        val result = TurkiyeCatalog.merge(listOf(entry), listOf(update, extra))
        assertEquals(listOf("id", "new"), result.map { it.id })
        assertEquals(entry.streamUrl, result.first().streamUrl)
        assertEquals(listOf(update.streamUrl), result.first().alternateUrls)
    }
}
