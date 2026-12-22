package com.hayalos.launcher

import android.content.Context
import android.os.ParcelFileDescriptor
import com.hayalos.components.api.IOcr
import com.hayalos.components.api.IPdfText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.coroutines.coroutineContext

/** Text extraction is opt-in: preserves the original PDF/CBZ and never uploads images. */
internal object HayBookTextExtraction {
    suspend fun pages(ctx: Context, book: HayBookRecord, allowLatinOcr: Boolean, onProgress: suspend (Int, Int) -> Unit): List<String> = withContext(Dispatchers.IO) {
        val original = HayBookLibrary.load(book)
        if (original.pages.isNotEmpty()) return@withContext original.pages
        require(book.format == "pdf" || book.format == "cbz") { "Bu dosyadan metin çıkarılamıyor." }
        val output = mutableListOf<String>()
        var recognized = 0
        var size = 0
        var recognizer: HayalBinding<IOcr>? = null
        var pdfExtractor: HayalBinding<IPdfText>? = null
        try {
            suspend fun append(index: Int, embedded: String) {
                coroutineContext.ensureActive()
                var text = embedded.trim()
                if (text.isBlank() && allowLatinOcr) {
                    if (!HayalComponents.isInstalled(ctx, HayalComponent.OCR)) {
                        withContext(Dispatchers.Main) { HayalComponents.openInstaller(ctx, HayalComponent.OCR) }
                        error("OCR bileşenini kurduktan sonra metin çıkarmayı yeniden başlat.")
                    }
                    val client = recognizer ?: HayalBinding.ocr(ctx).also { recognizer = it }
                    val bitmap = HayBookLibrary.image(book, original, index) ?: error("Sayfa açılamadı: " + (index + 1))
                    try {
                        text = client.api.readPage(ctx, bitmap).trim()
                    } finally {
                        bitmap.recycle()
                    }
                }
                if (text.isNotBlank()) recognized++
                size += text.toByteArray(Charsets.UTF_8).size
                require(size <= 10 * 1024 * 1024) { "Metin boyutu sınırı aşıldı; eksik kitap kaydedilmedi." }
                output += HayBookLibrary.paginate("Sayfa " + (index + 1) + "\n\n" + text.ifBlank { "[Bu sayfada metin tanınamadı.]" })
                coroutineContext.ensureActive()
                onProgress(index + 1, original.count)
            }
            if (book.format == "pdf") {
                if (!HayalComponents.isInstalled(ctx, HayalComponent.PDF)) {
                    withContext(Dispatchers.Main) { HayalComponents.openInstaller(ctx, HayalComponent.PDF) }
                    error("PDF metin çıkarma (PDFBox) bileşenini kurduktan sonra metin çıkarmayı yeniden başlat.")
                }
                val client = pdfExtractor ?: HayalBinding.pdfText(ctx).also { pdfExtractor = it }
                val pdfFile = File(book.file)
                require(pdfFile.isFile && pdfFile.length() <= 120L * 1024 * 1024) { "PDF dosyası okunamıyor veya boyut sınırı aşıldı." }
                val sessionId = ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY).use {
                    client.api.openDocument(it)
                }
                try {
                    val pageTotal = client.api.pageCount(sessionId)
                    for (i in 0 until pageTotal) {
                        coroutineContext.ensureActive()
                        val embedded = client.api.extractPage(sessionId, i)
                        append(i, embedded)
                    }
                } finally {
                    runCatching { client.api.closeDocument(sessionId) }
                }
            } else {
                require(allowLatinOcr) { "Görsel kitap için Latin alfabesi OCR seçilmelidir." }
                for (i in 0 until original.count) append(i, "")
            }
            require(recognized > 0) { "Okunabilir metin bulunamadı. Görselin kalitesini ve yazı dilini kontrol et." }
            output
        } finally {
            try { recognizer?.close() } finally { pdfExtractor?.close() }
        }
    }

    suspend fun createReadableCopy(ctx: Context, book: HayBookRecord, onProgress: suspend (Int, Int) -> Unit): HayBookRecord {
        val text = pages(ctx, book, true, onProgress).joinToString("\n\n")
        return withContext(Dispatchers.IO) { HayBookLibrary.saveExtracted(ctx, book, text) }
    }
}
