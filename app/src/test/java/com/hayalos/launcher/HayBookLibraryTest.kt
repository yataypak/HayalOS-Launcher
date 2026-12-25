package com.hayalos.launcher
import org.junit.Assert.*
import org.junit.Test
class HayBookLibraryTest {
 @Test fun pagesPreserveWords(){val text=(1..200).joinToString(" "){"kelime$it"};val pages=HayBookLibrary.paginate(text,120);assertTrue(pages.size>1);assertEquals(text,pages.joinToString(" "));assertTrue(pages.all{it.length<=120})}
 @Test fun downloadsExcludePersonalFilesAndGeneratedText() {
    val book = HayBookRecord("42","Kitap","Yazar","txt","book.txt")
    for (origin in listOf("Gutenberg #42 • tr","Vikikaynak • Öykü","Kullanıcı HTTPS bağlantısı","Ehliyet kaynağı • https://example.org/"))
        assertTrue(HayBookLibrary.isDownloaded(book.copy(origin = origin)))
    for (origin in listOf("", "Kullanıcı dosyası", "HayBook çıkarılmış metin • 42", "HayBook otomatik Türkçe çeviri • 42"))
        assertFalse(HayBookLibrary.isDownloaded(book.copy(origin = origin)))
 }
 @Test fun emptyText(){assertTrue(HayBookLibrary.paginate("   ").isEmpty())}
 @Test fun examVoiceNavigationCommands() {
    assertTrue(hayExamPrev("Önceki soru"))
    assertTrue(hayExamPrev("onceki soru"))
    assertTrue(hayExamPrev("  ÖNCEKİ   SORU! "))
    assertFalse(hayExamPrev("Sonraki soru"))
    assertFalse(hayExamPrev("önceki"))
    assertTrue(hayExamNext("Sonraki soru"))
    assertFalse(hayExamNext("Önceki soru"))
 }
 @Test fun findInstalledMatchPreservesAlternateGutenbergEditions() {
    val canonical = HayBookCatalog(1342, "Pride and Prejudice", "Jane Austen", language = "en")
    val exact = HayBookRecord("uuid-exact", "Pride and Prejudice (İngilizce)", "Jane Austen", "txt", "a.txt", origin = "Gutenberg #1342 • en")
    val legacy = HayBookRecord("uuid-legacy", "Pride and Prejudice", "Jane Austen", "txt", "b.txt", origin = "Gutenberg #1342")
    val altDup = HayBookRecord("uuid-old-dup", "Pride and Prejudice (İngilizce)", "Jane Austen", "txt", "c.txt", origin = "Gutenberg #42671 • en")
    val otherLang = HayBookRecord("uuid-fr", "Pride and Prejudice (fr)", "Jane Austen", "txt", "d.txt", origin = "Gutenberg #42671 • fr")
    val personal = HayBookRecord("uuid-local", "Pride and Prejudice", "Jane Austen", "epub", "e.epub", origin = "Yerel dosya")
    assertEquals("uuid-exact", HayBookLibrary.findInstalledMatch(listOf(altDup, legacy, exact), canonical)?.id)
    assertEquals("uuid-legacy", HayBookLibrary.findInstalledMatch(listOf(altDup, legacy), canonical)?.id)
    assertEquals("uuid-old-dup", HayBookLibrary.findInstalledMatch(listOf(otherLang, personal, altDup), canonical)?.id)
    assertNull(HayBookLibrary.findInstalledMatch(listOf(otherLang, personal), canonical))
 }
    @Test
    fun builtInVisualQuestionsHaveUniqueIdsAndRecognizedScenes() {
        val questions = hayExamVisualQuestions()
        org.junit.Assert.assertEquals(10, questions.size)
        org.junit.Assert.assertEquals(questions.size, questions.map { it.id }.toSet().size)
        org.junit.Assert.assertEquals(hayExamStaticScenes + hayExamAnimatedScenes, questions.map { it.scene }.toSet())
        questions.forEach {
            org.junit.Assert.assertTrue(it.correct in it.options.indices)
            org.junit.Assert.assertEquals(it.scene, hayExamMediaScene(it.scene))
            org.junit.Assert.assertTrue(it.source.contains("özgün"))
        }
        org.junit.Assert.assertEquals("", hayExamMediaScene("unknown"))
        org.junit.Assert.assertEquals("yield", hayExamMediaScene(" yield "))
    }

    @Test fun catalogPaginationDoesNotHideDifferentAuthorsWithSameTitle() {
        val books = (1..73).map { HayBookCatalog(it, "Aynı başlık", "Yazar $it") }
        val duplicated = books + books.first()
        assertEquals(4, HayBookLibrary.catalogPageCount(duplicated,24))
        val all = (0..3).flatMap { HayBookLibrary.catalogPage(duplicated,it,24) }
        assertEquals(books, all)
        assertEquals(books.last(), HayBookLibrary.catalogPage(duplicated,99,24).last())
        assertEquals(books.first(), HayBookLibrary.catalogPage(duplicated,-1,24).first())
        assertTrue(HayBookLibrary.catalogPage(emptyList(),0,24).isEmpty())
    }


    @Test fun reviewIncludesUnansweredAndIncorrectButNotCorrect() {
        val keys = listOf(1, 0, 2, 1)
        assertEquals(listOf(1, 2, 3), hayExamReviewIndices(keys, listOf(1, 1, -1, 0)))
        assertEquals(emptyList<Int>(), hayExamReviewIndices(keys, keys))
        assertEquals(listOf(1, 2, 3), hayExamReviewIndices(keys, listOf(1)))
    }

    @Test fun oversizedHtmlIsRejectedBeforeParsing() {
        val file = java.io.File.createTempFile("haybook-large", ".html")
        try {
            java.io.RandomAccessFile(file, "rw").use { it.setLength(12L * 1024 * 1024 + 1) }
            val failure = runCatching { HayBookLibrary.htmlText(file) }.exceptionOrNull()
            assertTrue(failure is IllegalArgumentException)
            assertTrue(failure?.message.orEmpty().contains("Dosya boyutu"))
        } finally { file.delete() }
    }

    @Test fun htmlImportStripsExecutableMarkup() {
        val file = java.io.File.createTempFile("haybook-text", ".html")
        try {
            file.writeText("<html><body><p>Türkçe kitap</p><script>hidden()</script><iframe>bad</iframe></body></html>")
            assertEquals("Türkçe kitap", HayBookLibrary.htmlText(file))
        } finally { file.delete() }
    }
}
