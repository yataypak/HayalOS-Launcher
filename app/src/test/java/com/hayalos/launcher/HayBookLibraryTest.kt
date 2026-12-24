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
}
