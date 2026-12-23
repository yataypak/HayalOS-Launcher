package com.hayalos.launcher

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FeedReaderTest {
    private val base = "https://example.org/news/index"
    @Test fun rssAndAtom() {
        val rss = FeedReader.parse("<rss><channel><item><title>Gün</title><description><![CDATA[<b>Özet</b>]]></description><link>/1</link></item></channel></rss>", base)
        assertEquals(FeedStory("Gün", "Özet", "https://example.org/1", ""), rss.single())
        val atom = FeedReader.parse("""<feed xmlns="http://www.w3.org/2005/Atom"><entry><title>İzle</title><link href="post"/><link rel="enclosure" type="video/mp4" href="/clip.mp4"/></entry></feed>""", base)
        assertEquals("https://example.org/news/post", atom.single().link)
        assertEquals("https://example.org/clip.mp4", atom.single().video)
    }
    @Test fun jsonAndUnsafeInputs() {
        val feed = FeedReader.parse("""{"items":[{"title":"Bir","url":"javascript:test"},{"title":"Bir"}]}""", base)
        assertEquals("", feed.single().link)
        assertNull(FeedReader.address("file:///news.xml"))
        assertNull(FeedReader.address("https://user:pass@example.org/"))
        assertTrue(runCatching { FeedReader.parse("<!DOCTYPE rss><rss/>", base) }.isFailure)
    }
}
