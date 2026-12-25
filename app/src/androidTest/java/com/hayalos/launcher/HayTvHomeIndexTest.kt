package com.hayalos.launcher

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HayTvHomeIndexTest {
    @Test
    fun excludedSourcesAreFilteredBeforeCountAndPagination() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val index = HayTvHomeIndex.get(context)
        val hidden = "hidden-test-" + java.util.UUID.randomUUID()
        val visible = "visible-test-" + java.util.UUID.randomUUID()
        fun source(id: String) = IptvSource(id, "Test", "m3u", "https://example.invalid/list.m3u")
        fun item(id: String) = IptvEntry(id, id, "", group = "Test", kind = "live")
        try {
            index.replaceSource(source(hidden), sequenceOf(item("a"), item("b")))
            index.replaceSource(source(visible), sequenceOf(item("c")))
            val excluded = setOf(hidden)
            assertEquals(0L, index.count(hidden, "live", excludedSources = excluded))
            assertEquals(1L, index.count(visible, "live", excludedSources = excluded))
            assertTrue(index.page(hidden, "live", limit = 1, excludedSources = excluded).isEmpty())
            assertEquals(listOf("c"), index.page(visible, "live", limit = 1, excludedSources = excluded).map { it.id })
            assertEquals(index.count(kind = "live") - 2, index.count(kind = "live", excludedSources = excluded))
        } finally {
            index.removeSource(hidden)
            index.removeSource(visible)
        }
    }

    @Test
    fun largeCatalogKeepsEveryEntryAndSupportsLastPage() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val index = HayTvHomeIndex.get(context)
        val id = "catalog-test-" + java.util.UUID.randomUUID()
        val source = IptvSource(id = id, name = "Test", type = "m3u", address = "https://example.invalid/list.m3u")
        try {
            index.replaceSource(source, (0..100_000).asSequence().map { n ->
                IptvEntry(id = "item-$n", name = "Item $n", streamUrl = "", group = "Test", kind = "live")
            })
            assertEquals(100_001L, index.count(id))
            assertEquals(100_001L, index.count(id, "live"))
            val last = index.page(sourceId = id, offset = 100_000, limit = 100)
            assertEquals(listOf("item-100000"), last.map { it.id })
            assertTrue(index.page(sourceId = id, offset = 100_001).isEmpty())
            index.replaceSource(source, sequenceOf(IptvEntry(id = "replacement", name = "New", streamUrl = "", group = "Test", kind = "movie")))
            assertEquals(1L, index.count(id))
            assertEquals(0L, index.count(id, "live"))
            assertEquals("replacement", index.page(sourceId = id).single().id)
        } finally {
            index.removeSource(id)
        }
    }
}
