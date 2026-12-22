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
import java.util.UUID

class PdfTextService : Service() {
    private data class Session(val uid: Int, val file: File, val document: PDDocument) {
        fun close() {
            try { document.close() } finally { file.delete() }
        }
    }
    private val lock = Any()
    private val sessions = mutableMapOf<String, Session>()

    override fun onCreate() {
        super.onCreate()
        PDFBoxResourceLoader.init(applicationContext)
        // Remove leftovers from a killed component process.
        cacheDir.listFiles()?.filter { it.name.startsWith("hayal-pdf-") }?.forEach { it.delete() }
    }

    private fun verifiedCaller(): Int {
        val uid = Binder.getCallingUid()
        check(packageManager.checkSignatures(uid, applicationInfo.uid) == PackageManager.SIGNATURE_MATCH) {
            "İmza doğrulaması başarısız."
        }
        return uid
    }

    private fun openPdf(pdf: ParcelFileDescriptor, uid: Int): Session {
        val temp = File.createTempFile("hayal-pdf-", ".pdf", cacheDir)
        try {
            ParcelFileDescriptor.AutoCloseInputStream(pdf).use { input ->
                temp.outputStream().use { output ->
                    val buffer = ByteArray(65536)
                    var total = 0L
                    while (true) {
                        val n = input.read(buffer)
                        if (n < 0) break
                        total += n
                        require(total <= 120L * 1024 * 1024) { "PDF boyutu sınırı aşıldı." }
                        output.write(buffer, 0, n)
                    }
                }
            }
            return Session(uid, temp, PDDocument.load(temp, MemoryUsageSetting.setupTempFileOnly()))
        } catch (error: Throwable) {
            temp.delete()
            throw error
        }
    }

    private fun text(doc: PDDocument, pageIndex: Int): String {
        require(pageIndex in 0 until doc.numberOfPages) { "Geçersiz sayfa numarası." }
        return PDFTextStripper().apply {
            sortByPosition = true
            startPage = pageIndex + 1
            endPage = pageIndex + 1
        }.getText(doc).orEmpty().take(200_000)
    }

    private fun session(id: String, uid: Int): Session =
        sessions[id]?.takeIf { it.uid == uid } ?: error("PDF oturumu kapalı veya bulunamadı.")

    private fun closeAll() = synchronized(lock) {
        sessions.values.forEach { runCatching { it.close() } }
        sessions.clear()
    }

    private val api = object : IPdfText.Stub() {
        override fun pageCount(pdf: ParcelFileDescriptor): Int = synchronized(lock) {
            val s = openPdf(pdf, verifiedCaller())
            try { s.document.numberOfPages } finally { s.close() }
        }

        override fun extractPage(pdf: ParcelFileDescriptor, pageIndex: Int): String = synchronized(lock) {
            val s = openPdf(pdf, verifiedCaller())
            try { text(s.document, pageIndex) } finally { s.close() }
        }

        override fun openDocument(pdf: ParcelFileDescriptor): String = synchronized(lock) {
            val uid = verifiedCaller()
            require(sessions.size < 4) { "Çok fazla açık PDF oturumu." }
            val id = UUID.randomUUID().toString()
            sessions[id] = openPdf(pdf, uid)
            id
        }

        override fun documentPageCount(sessionId: String): Int = synchronized(lock) {
            session(sessionId, verifiedCaller()).document.numberOfPages
        }

        override fun extractDocumentPage(sessionId: String, pageIndex: Int): String = synchronized(lock) {
            text(session(sessionId, verifiedCaller()).document, pageIndex)
        }

        override fun closeDocument(sessionId: String) {
            synchronized(lock) {
                val uid = verifiedCaller()
                val s = sessions[sessionId] ?: return@synchronized
                check(s.uid == uid) { "PDF oturumu bu istemciye ait değil." }
                sessions.remove(sessionId)
                s.close()
            }
        }
    }

    override fun onBind(intent: Intent) = api
    override fun onUnbind(intent: Intent): Boolean {
        closeAll()
        return super.onUnbind(intent)
    }
    override fun onDestroy() {
        closeAll()
        super.onDestroy()
    }
}
