package com.hayalos.components.pdf

import android.app.Service
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Binder
import android.os.ParcelFileDescriptor
import com.hayalos.components.api.IPdfText
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.io.MemoryUsageSetting
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import java.io.File
import java.io.FileInputStream

class PdfTextService : Service() {
    @Volatile
    private var initialized = false

    private fun ensureInitialized() {
        if (!initialized) {
            synchronized(this) {
                if (!initialized) {
                    PDFBoxResourceLoader.init(applicationContext)
                    initialized = true
                }
            }
        }
    }

    private fun verifyCaller() {
        check(
            packageManager.checkSignatures(
                Binder.getCallingUid(),
                applicationInfo.uid
            ) == PackageManager.SIGNATURE_MATCH
        ) { "İmza doğrulaması başarısız." }
    }

    private fun <T> withTempPdf(pdf: ParcelFileDescriptor, block: (PDDocument) -> T): T {
        verifyCaller()
        ensureInitialized()
        val tempFile = File.createTempFile("hayal-pdf-", ".pdf", cacheDir)
        return try {
            pdf.use { pfd ->
                FileInputStream(pfd.fileDescriptor).use { input ->
                    tempFile.outputStream().use { output ->
                        val buf = ByteArray(65536)
                        var total = 0L
                        while (true) {
                            val n = input.read(buf)
                            if (n < 0) break
                            total += n
                            require(total <= 120L * 1024 * 1024) { "PDF boyutu sınırı aşıldı." }
                            output.write(buf, 0, n)
                        }
                    }
                }
            }
            PDDocument.load(tempFile, MemoryUsageSetting.setupTempFileOnly()).use(block)
        } finally {
            tempFile.delete()
        }
    }

    private val api = object : IPdfText.Stub() {
        override fun pageCount(pdf: ParcelFileDescriptor): Int =
            withTempPdf(pdf) { it.numberOfPages }

        override fun extractPage(pdf: ParcelFileDescriptor, pageIndex: Int): String =
            withTempPdf(pdf) { doc ->
                require(pageIndex in 0 until doc.numberOfPages) { "Geçersiz sayfa numarası." }
                val stripper = PDFTextStripper().apply {
                    sortByPosition = true
                    startPage = pageIndex + 1
                    endPage = pageIndex + 1
                }
                stripper.getText(doc).orEmpty().take(200_000)
            }
    }

    override fun onBind(intent: Intent) = api
}
