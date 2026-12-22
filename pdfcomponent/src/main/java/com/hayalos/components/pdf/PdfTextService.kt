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
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

class PdfTextService : Service() {
    private companion object {
        const val MAX_PDF_BYTES = 120L * 1024 * 1024
        const val MAX_OPEN_SESSIONS = 2
        const val SESSION_IDLE_MS = 10 * 60 * 1000L
    }

    private class PdfSession(
        val id: String,
        val callerUid: Int,
        val doc: PDDocument,
        val tempFile: File,
        @Volatile var lastUsedAt: Long = System.currentTimeMillis()
    ) {
        val lock = Any()
        @Volatile
        var closed = false

        fun close() {
            synchronized(lock) {
                if (closed) return
                closed = true
                runCatching { doc.close() }
                runCatching { tempFile.delete() }
            }
        }
    }

    private val sessions = ConcurrentHashMap<String, PdfSession>()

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

    private fun verifyCaller(): Int {
        val uid = Binder.getCallingUid()
        check(
            packageManager.checkSignatures(
                uid,
                applicationInfo.uid
            ) == PackageManager.SIGNATURE_MATCH
        ) { "İmza doğrulaması başarısız." }
        return uid
    }

    private fun pruneSessionsLocked() {
        val now = System.currentTimeMillis()
        val expired = sessions.values.filter { now - it.lastUsedAt > SESSION_IDLE_MS }
        expired.forEach { session ->
            sessions.remove(session.id)?.close()
        }
        check(sessions.size < MAX_OPEN_SESSIONS) { "En fazla iki PDF oturumu açılabilir. Önce açık oturumu kapatın." }
    }

    private fun requireSession(sessionId: String, callerUid: Int): PdfSession {
        require(sessionId.isNotBlank()) { "Geçersiz PDF oturum kimliği." }
        val session = sessions[sessionId] ?: error("PDF oturumu bulunamadı veya kapatıldı.")
        check(session.callerUid == callerUid) { "PDF oturum yetkisi geçersiz." }
        check(!session.closed) { "PDF oturumu kapatılmış." }
        if (System.currentTimeMillis() - session.lastUsedAt > SESSION_IDLE_MS) {
            sessions.remove(sessionId, session)
            session.close()
            error("PDF oturumunun süresi doldu.")
        }
        session.lastUsedAt = System.currentTimeMillis()
        return session
    }

    @Synchronized private fun openSession(pdf: ParcelFileDescriptor, callerUid: Int): String {
        ensureInitialized()
        synchronized(sessions) { pruneSessionsLocked() }
        val tempFile = File.createTempFile("hayal-pdf-", ".pdf", cacheDir)
        var doc: PDDocument? = null
        return try {
            run {
                FileInputStream(pdf.fileDescriptor).use { input ->
                    tempFile.outputStream().use { output ->
                        val buf = ByteArray(65536)
                        var total = 0L
                        while (true) {
                            val n = input.read(buf)
                            if (n < 0) break
                            total += n
                            require(total <= MAX_PDF_BYTES) { "PDF boyutu sınırı aşıldı." }
                            output.write(buf, 0, n)
                        }
                    }
                }
            }
            doc = PDDocument.load(tempFile, MemoryUsageSetting.setupTempFileOnly())
            val sessionId = UUID.randomUUID().toString()
            val session = PdfSession(sessionId, callerUid, doc!!, tempFile)
            sessions[sessionId] = session
            sessionId
        } catch (t: Throwable) {
            runCatching { doc?.close() }
            runCatching { tempFile.delete() }
            throw t
        }
    }

    private val api = object : IPdfText.Stub() {
        override fun openDocument(pdf: ParcelFileDescriptor): String {
            val uid = verifyCaller()
            return pdf.use { openSession(it, uid) }
        }

        override fun pageCount(sessionId: String): Int {
            val uid = verifyCaller()
            val session = requireSession(sessionId, uid)
            return synchronized(session.lock) {
                check(!session.closed) { "PDF oturumu kapatılmış." }
                session.doc.numberOfPages
            }
        }

        override fun extractPage(sessionId: String, pageIndex: Int): String {
            val uid = verifyCaller()
            val session = requireSession(sessionId, uid)
            return synchronized(session.lock) {
                check(!session.closed) { "PDF oturumu kapatılmış." }
                val totalPages = session.doc.numberOfPages
                require(pageIndex in 0 until totalPages) { "Geçersiz sayfa numarası." }
                val stripper = PDFTextStripper().apply {
                    sortByPosition = true
                    startPage = pageIndex + 1
                    endPage = pageIndex + 1
                }
                stripper.getText(session.doc).orEmpty().take(200_000)
            }
        }

        override fun closeDocument(sessionId: String) {
            val uid = verifyCaller()
            val session = sessions[sessionId] ?: return
            check(session.callerUid == uid) { "PDF oturum yetkisi geçersiz." }
            sessions.remove(sessionId)?.close()
        }
    }

    override fun onBind(intent: Intent) = api

    override fun onUnbind(intent: Intent?): Boolean {
        sessions.keys.toList().forEach { key -> sessions.remove(key)?.close() }
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        sessions.keys.toList().forEach { key -> sessions.remove(key)?.close() }
        super.onDestroy()
    }
}
