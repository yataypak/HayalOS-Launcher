package com.hayalos.launcher

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import org.junit.Test
import org.junit.runner.RunWith
import java.util.zip.ZipFile

@RunWith(AndroidJUnit4::class)
class HayalOptionalComponentsTest {
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test fun baseKeepsRequiredEnginesAndExcludesOptionalNativeLibraries() {
        val names = ZipFile(context.applicationInfo.sourceDir).use { zip ->
            zip.entries().asSequence().filter { it.name.startsWith("lib/") }
                .map { it.name.substringAfterLast('/') }.toSet()
        }
        for (name in listOf("libvosk.so", "libjnidispatch.so", "liblibretrodroid.so", "libopenvpn.so", "libovpnexec.so", "libovpnutil.so")) {
            assertFalse("Optional or removed library bundled: $name", name in names)
        }
        assertFalse("libtranslate_jni.so" in names)
        assertFalse("libmlkit_google_ocr_pipeline.so" in names)
        assertFalse("libquickjs.so" in names)
        assertFalse(context.assets.list("").orEmpty().contains("vosk-model-small-tr-0.3.zip"))
        assertTrue("HayCast must remain built in", "libjingle_peerconnection_so.so" in names)
    }

    private fun assertInstalled(component: HayalComponent) {
        val pm = context.packageManager
        val info = pm.getPackageInfo(component.pkg, 0)
        assertEquals(component.pkg, component.requiredVersion.toInt(), info.versionCode)
        assertEquals("${component.pkg} / ${context.packageName}", android.content.pm.PackageManager.SIGNATURE_MATCH,
            pm.checkSignatures(context.packageName, component.pkg))
        assertTrue(component.title, HayalComponents.isInstalled(context, component))
    }

    @Test fun installedSameSignerComponentsCanLoad() {
        assertInstalled(HayalComponent.SPEECH)
        val speech = HayalComponents.speech(context)
        assertEquals("com.hayalos.components.speech.VoskEngine", speech.javaClass.name)
        Class.forName("org.vosk.LibVosk", true, speech.javaClass.classLoader)
        speech.stop()
    }

    @Test fun allStarterTitlesRemainAvailableWithoutBundledBooks() {
        val plan = org.json.JSONArray(context.assets.open("haybook/starter_plan.json").bufferedReader().use { it.readText() })
        val catalog = HayBookDiscovery.bundled(context).associateBy { it.id }
        for (index in 0 until plan.length()) {
            val entry = plan.getJSONObject(index)
            assertEquals(entry.getString("title"), catalog[entry.getInt("id")]?.title)
        }
        assertTrue(context.assets.list("haybook/starter").isNullOrEmpty())
    }

    private fun verifyEngine(component: HayalComponent, library: String) {
        assertInstalled(component)
        val info = context.packageManager.getApplicationInfo(component.pkg, 0)
        ZipFile(info.sourceDir).use { apk ->
            assertTrue(library, apk.entries().asSequence().any { it.name.endsWith("/$library") })
        }
    }

    @Test fun quickJsExecutesOfflinePluginAcrossBinder() {
        val script = """module.exports.getStreams = async function(id, kind, season, episode) {
            return [{title: kind + "-" + (season * 100 + episode), url: "https://example.org/" + id + ".m3u8"}];
        };"""
        HayalBinding.quickJs(context).use { binding ->
            val result = org.json.JSONArray(binding.api.executePlugin(script, "314", "series", 2, 7, ""))
            assertEquals(1, result.length())
            assertEquals("series-207", result.getJSONObject(0).getString("title"))
            assertEquals("https://example.org/314.m3u8", result.getJSONObject(0).getString("url"))
        }
    }

    @Test fun pdfAndQuickJsAreSeparateSignedServices() {
        assertInstalled(HayalComponent.PDF)
        verifyEngine(HayalComponent.QUICKJS, "libquickjs.so")
        HayalBinding.quickJs(context).use { assertTrue(it.api.engineVersion().startsWith("quickjs-")) }
        val file = java.io.File.createTempFile("pdf-test-", ".pdf", context.cacheDir)
        try {
            val pdf = android.graphics.pdf.PdfDocument()
            try {
                val page = pdf.startPage(android.graphics.pdf.PdfDocument.PageInfo.Builder(300, 200, 1).create())
                page.canvas.drawText("HayalOS PDF", 20f, 60f, Paint().apply { textSize = 20f })
                pdf.finishPage(page)
                file.outputStream().use { pdf.writeTo(it) }
            } finally { pdf.close() }
            HayalBinding.pdfText(context).use { binding ->
                val session = android.os.ParcelFileDescriptor.open(file, android.os.ParcelFileDescriptor.MODE_READ_ONLY).use {
                    binding.api.openDocument(it)
                }
                try {
                    assertEquals(1, binding.api.pageCount(session))
                    assertTrue(binding.api.extractPage(session, 0).contains("HayalOS"))
                    assertTrue(binding.api.extractPage(session, 0).contains("HayalOS"))
                } finally { binding.api.closeDocument(session) }
                assertTrue(runCatching { binding.api.pageCount(session) }.isFailure)
            }
        } finally { file.delete() }
    }

    @Test fun translationServiceReportsSupportedLanguages() {
        verifyEngine(HayalComponent.TRANSLATION, "libtranslate_jni.so")
        HayalBinding.translation(context).use {
            assertTrue(it.api.languages().toSet().containsAll(setOf("tr", "en", "fr", "de")))
        }
    }

    @Test fun ocrReadsPageAcrossProcesses() {
        verifyEngine(HayalComponent.OCR, "libmlkit_google_ocr_pipeline.so")
        val page = Bitmap.createBitmap(960, 260, Bitmap.Config.ARGB_8888)
        try {
            page.eraseColor(Color.WHITE)
            Canvas(page).drawText("HELLO WORLD", 70f, 170f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.BLACK
                textSize = 100f
            })
            HayalBinding.ocr(context).use {
                val text = it.api.readPage(context, page)
                assertTrue(text, text.contains("HELLO", ignoreCase = true))
            }
        } finally {
            page.recycle()
        }
    }
}
