package com.hayalos.launcher

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import com.android.apksig.ApkVerifier
import com.hayalos.components.api.SpeechEngine
import dalvik.system.DexClassLoader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.security.MessageDigest
import kotlin.coroutines.coroutineContext

internal enum class HayalComponent(val pkg: String, val title: String, val asset: String, val entry: String) {
    OCR("com.hayalos.launcher.component.ocr", "Metin tanıma (OCR)", "HayalOS-OCR.apk", "com.hayalos.components.ocr.OcrService"),
    TRANSLATION("com.hayalos.launcher.component.translation", "Çeviri", "HayalOS-Ceviri.apk", "com.hayalos.components.translation.TranslationService"),
    SPEECH("com.hayalos.launcher.component.speech", "Ses tanıma", "HayalOS-Ses-Tanima-v2.apk", "com.hayalos.components.speech.VoskEngine"),
    PDF("com.hayalos.launcher.component.pdf", "PDF metin çıkarma (PDFBox)", "HayalOS-PDF.apk", "com.hayalos.components.pdf.PdfTextService");
    val requiredVersion: Long get() = if (this == PDF || this == SPEECH) 2L else 1L
    val bundled: Boolean get() = false
    companion object { val optional get() = entries.toList() }
}

internal object HayalComponents {
    private val loaders = mutableMapOf<String, ClassLoader>()
    private fun version(info: android.content.pm.PackageInfo): Long =
        if (Build.VERSION.SDK_INT >= 28) info.longVersionCode else info.versionCode.toLong()

    fun isInstalled(context: Context, component: HayalComponent): Boolean = runCatching {
        val info = context.packageManager.getPackageInfo(component.pkg, 0)
        version(info) == component.requiredVersion &&
            context.packageManager.checkSignatures(context.packageName, component.pkg) == PackageManager.SIGNATURE_MATCH
    }.getOrDefault(false)

    internal fun buildNativeLibrarySearchPath(
        sourceDir: String,
        splitSourceDirs: Array<String>?,
        nativeLibraryDir: String?,
        supportedAbis: Array<String>,
        is64Bit: Boolean
    ): String {
        val paths = linkedSetOf<String>()
        if (!nativeLibraryDir.isNullOrBlank()) {
            paths += nativeLibraryDir
        }
        val apks = buildList {
            if (sourceDir.isNotBlank()) add(sourceDir)
            splitSourceDirs?.filter { it.isNotBlank() }?.let(::addAll)
        }
        val allowedAbis = supportedAbis.filter { abi ->
            abi.contains("64") == is64Bit
        }.ifEmpty { supportedAbis.toList() }
        for (apk in apks) {
            val file = File(apk)
            if (!file.isFile) continue
            val apkAbis = runCatching {
                java.util.zip.ZipFile(file).use { zip ->
                    zip.entries().asSequence()
                        .map { it.name }
                        .filter { it.startsWith("lib/") && it.endsWith(".so") }
                        .map { it.removePrefix("lib/").substringBefore('/') }
                        .toSet()
                }
            }.getOrDefault(emptySet())
            for (abi in allowedAbis) {
                if (abi in apkAbis) {
                    paths += "$apk!/lib/$abi"
                }
            }
        }
        return paths.joinToString(File.pathSeparator)
    }

    @Synchronized private fun load(context: Context, component: HayalComponent): Any {
        check(isInstalled(context, component)) { "${component.title} bileşeni kurulu değil veya imzası uyumsuz." }
        val info = context.packageManager.getApplicationInfo(component.pkg, 0)
        val splitKey = info.splitSourceDirs?.joinToString(",").orEmpty()
        val key = "${component.pkg}:${info.sourceDir}:$splitKey"
        val loader = loaders.getOrPut(key) {
            val librarySearchPath = buildNativeLibrarySearchPath(
                sourceDir = info.sourceDir,
                splitSourceDirs = info.splitSourceDirs,
                nativeLibraryDir = info.nativeLibraryDir,
                supportedAbis = Build.SUPPORTED_ABIS,
                is64Bit = android.os.Process.is64Bit()
            )
            DexClassLoader(info.sourceDir, context.codeCacheDir.absolutePath, librarySearchPath, context.classLoader)
        }
        return Class.forName(component.entry, true, loader).getDeclaredConstructor().newInstance()
    }
    fun speech(context: Context): SpeechEngine = load(context, HayalComponent.SPEECH) as SpeechEngine

    fun openInstaller(context: Context, component: HayalComponent) {
        context.startActivity(Intent(context, ComponentInstallActivity::class.java)
            .putExtra("component", component.name).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    private fun toHex(bytes: ByteArray): String = bytes.joinToString("") { "%02x".format(it) }

    private fun fingerprint(bytes: ByteArray): String = toHex(MessageDigest.getInstance("SHA-256").digest(bytes))

    @Suppress("DEPRECATION")
    private fun signerFingerprints(context: Context): Set<String> {
        val pm = context.packageManager
        val signatures = if (Build.VERSION.SDK_INT >= 28) {
            pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
                .signingInfo?.apkContentsSigners
        } else pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNATURES).signatures
        return signatures.orEmpty().map { fingerprint(it.toByteArray()) }.toSet()
    }

    internal fun isAbiCompatible(apkFile: File): Boolean = runCatching {
        val deviceAbis = Build.SUPPORTED_ABIS.toSet()
        if (deviceAbis.isEmpty()) return true
        val apkAbis = java.util.zip.ZipFile(apkFile).use { zip ->
            val entries = zip.entries()
            val found = mutableSetOf<String>()
            while (entries.hasMoreElements()) {
                val name = entries.nextElement().name
                if (name.startsWith("lib/") && name.endsWith(".so")) {
                    val abi = name.removePrefix("lib/").substringBefore('/')
                    if (abi.isNotBlank()) found.add(abi)
                }
            }
            found
        }
        apkAbis.isEmpty() || apkAbis.any { it in deviceAbis }
    }.getOrDefault(false)

    internal fun verifySha256(file: File, expectedHex: String): Boolean {
        val normalized = expectedHex.trim().lowercase()
        if (!normalized.matches(Regex("[0-9a-f]{64}")) || !file.isFile) return false
        return runCatching {
            val md = MessageDigest.getInstance("SHA-256")
            file.inputStream().use { input ->
                val buf = ByteArray(65536)
                while (true) {
                    val n = input.read(buf)
                    if (n < 0) break
                    md.update(buf, 0, n)
                }
            }
            toHex(md.digest()) == normalized
        }.getOrDefault(false)
    }

    internal fun isApiCompatible(minApi: Int, maxApi: Int = Int.MAX_VALUE, sdkInt: Int = Build.VERSION.SDK_INT): Boolean =
        sdkInt in minApi..maxApi

    internal fun recordInstallHistory(context: Context, component: HayalComponent, outcome: String) {
        val prefs = context.getSharedPreferences("hayal_component_history", Context.MODE_PRIVATE)
        val entry = "${System.currentTimeMillis()}|${component.name}|${outcome.take(120)}"
        val existing = prefs.getString("entries", "").orEmpty().lines().filter { it.isNotBlank() }
        prefs.edit().putString("entries", (listOf(entry) + existing).take(20).joinToString("\n")).apply()
    }

    internal fun installHistory(context: Context): List<String> =
        context.getSharedPreferences("hayal_component_history", Context.MODE_PRIVATE)
            .getString("entries", "").orEmpty().lines().filter { it.isNotBlank() }

    internal fun openUninstaller(context: Context, component: HayalComponent): Boolean = runCatching {
        context.startActivity(
            Intent(Intent.ACTION_DELETE, Uri.parse("package:${component.pkg}"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
        true
    }.getOrDefault(false)

    private fun verifyComponentArchive(context: Context, component: HayalComponent, archive: File, digest: String, expectedSha256: String?) {
        check(verifySha256(archive, digest)) { "GitHub bileşen özeti eşleşmiyor." }
        if (!expectedSha256.isNullOrBlank()) {
            check(verifySha256(archive, expectedSha256)) { "Bileşen SHA-256 doğrulaması başarısız." }
        }
        val verified = ApkVerifier.Builder(archive).build().verify()
        val expected = signerFingerprints(context)
        check(verified.isVerified && expected.isNotEmpty() &&
            verified.signerCertificates.map { fingerprint(it.encoded) }.toSet() == expected) {
            "Bileşen HayalOS imzasıyla eşleşmiyor."
        }
        val info = context.packageManager.getPackageArchiveInfo(archive.absolutePath, 0)
            ?: error("Geçersiz bileşen APK'sı.")
        check(info.packageName == component.pkg && version(info) == component.requiredVersion) { "Bileşen paketi veya sürümü uyumsuz." }
        check(isAbiCompatible(archive)) { "Bileşen bu cihazın işlemci mimarisiyle (${Build.SUPPORTED_ABIS.firstOrNull().orEmpty()}) uyumlu değil." }
    }

    suspend fun download(
        context: Context,
        component: HayalComponent,
        expectedSha256: String? = null,
        minApi: Int = 26,
        maxApi: Int = Int.MAX_VALUE,
        onTelemetry: ((ComponentDownloadProgress) -> Unit)? = null,
        progress: (Long, Long) -> Unit
    ): File =
        withContext(Dispatchers.IO) {
            check(isApiCompatible(minApi, maxApi)) {
                "Bileşen Android ${Build.VERSION.SDK_INT} sürümüyle uyumlu değil (gerekli: $minApi–$maxApi)."
            }
            val taskId = "component_dl_${component.name}"
            check(HayalBackgroundTasks.tryStart(taskId, TaskKind.DOWNLOAD)) {
                "${component.title} indirmesi zaten sürüyor."
            }
            val tag = "hayalos-components-v1"
            val dir = File(context.cacheDir, "components").apply { mkdirs() }
            val file = File(dir, component.asset)
            val partial = File(dir, component.asset + ".part.apk")
            var keepPartialOnCancel = false
            try {
                val token = GeminiReleaseAccess(context).optionalToken()
                val release = HayalUpdateManager.fetchReleaseJson(tag, token)
                check(!release.optBoolean("draft", true) && release.optString("tag_name") == tag)
                val assets = release.getJSONArray("assets")
                val asset = (0 until assets.length()).map { assets.getJSONObject(it) }.single {
                    it.optString("name") == component.asset && it.optString("state") == "uploaded"
                }
                val url = asset.getString("url")
                val digest = asset.getString("digest").removePrefix("sha256:")
                val total = asset.getLong("size")
                check(GeminiRelease.isAssetApi(url) && digest.matches(Regex("[a-f0-9]{64}")))
                check(total in 1L..160L * 1024 * 1024)
                val partialDigestFile = File(dir, component.asset + ".part.sha256")
                if (file.isFile && file.length() == total && runCatching {
                        verifyComponentArchive(context, component, file, digest, expectedSha256)
                    }.isSuccess) {
                    coroutineContext.ensureActive()
                    HayalComponentCatalog.markCompleted(context, component)
                    progress(total, total)
                    onTelemetry?.invoke(ComponentDownloadProgress(total, total, 0L, 0L))
                    recordInstallHistory(context, component, "Önbellekteki APK yeniden doğrulandı")
                    return@withContext file
                }
                if (file.exists()) file.delete()
                val freeBytes = HayalComponentCatalog.freeStorageBytes(dir)
                check(freeBytes <= 0L || freeBytes > total + HayalComponentCatalog.STORAGE_SAFETY_MARGIN_BYTES) {
                    "Yetersiz depolama alanı. Gerekli: ${HayalComponentCatalog.formatBytesTr(total)}, boş: ${HayalComponentCatalog.formatBytesTr(freeBytes)}."
                }
                val savedDigest = runCatching { if (partialDigestFile.isFile) partialDigestFile.readText().trim() else "" }.getOrDefault("")
                val canTryResume = partial.isFile && partial.length() in 1L until total && savedDigest == digest
                if (!canTryResume) {
                    partial.delete()
                    partialDigestFile.delete()
                }
                val existingBytes = if (canTryResume) partial.length() else 0L
                val downloadUrl = if (token.isBlank()) GeminiRelease.publicAssetUrl(tag, component.asset) else url
                val rangeHeader = if (existingBytes > 0L) "bytes=$existingBytes-" else null
                var connection = HayalUpdateManager.openApkConnection(token, downloadUrl, rangeHeader)
                try {
                    var code = connection.responseCode
                    if (code == 416 && existingBytes > 0L) {
                        // Stale partial range: discard and restart cleanly from byte 0.
                        connection.disconnect()
                        partial.delete()
                        partialDigestFile.delete()
                        connection = HayalUpdateManager.openApkConnection(token, downloadUrl, null)
                        code = connection.responseCode
                    }
                    val contentRange = connection.getHeaderField("Content-Range")
                    val resuming = HayalComponentCatalog.validateResumeResponse(code, contentRange, existingBytes, total)
                    if (code == 206 && !resuming) {
                        // Server returned an unexpected Content-Range; restart safely from byte 0.
                        connection.disconnect()
                        partial.delete()
                        partialDigestFile.delete()
                        connection = HayalUpdateManager.openApkConnection(token, downloadUrl, null)
                        code = connection.responseCode
                        check(code == 200) { "Bileşen yeniden başlatılamadı (HTTP $code)." }
                    }
                    check(code == 200 || resuming) { "Bileşen indirilemedi (HTTP $code)." }
                    var bytes = if (resuming) existingBytes else 0L
                    if (!resuming) {
                        partial.delete()
                        runCatching { partialDigestFile.writeText(digest) }
                    }
                    val startedAt = System.currentTimeMillis()
                    var sessionBytes = 0L
                    connection.inputStream.use { input ->
                        java.io.FileOutputStream(partial, resuming).use { output ->
                            val buffer = ByteArray(65536)
                            var lastTelemetryAt = 0L
                            while (true) {
                                coroutineContext.ensureActive()
                                val count = input.read(buffer)
                                if (count < 0) break
                                bytes += count
                                sessionBytes += count
                                check(bytes <= 160L * 1024 * 1024) { "Bileşen boyutu sınırı aşıldı." }
                                output.write(buffer, 0, count)
                                progress(bytes, total)
                                val now = System.currentTimeMillis()
                                if (onTelemetry != null && (now - lastTelemetryAt >= 200L || bytes == total)) {
                                    lastTelemetryAt = now
                                    val elapsedMs = (now - startedAt).coerceAtLeast(1L)
                                    val speed = (sessionBytes * 1000L) / elapsedMs
                                    val eta = HayalComponentCatalog.computeEtaSeconds((total - bytes).coerceAtLeast(0L), speed)
                                    onTelemetry(ComponentDownloadProgress(bytes, total, speed, eta))
                                }
                            }
                        }
                    }
                    check(bytes == total) { "Bileşen eksik indirildi." }
                } finally {
                    connection.disconnect()
                }
                verifyComponentArchive(context, component, partial, digest, expectedSha256)
                file.delete()
                check(partial.renameTo(file)) { "Bileşen kaydedilemedi." }
                partialDigestFile.delete()
                HayalComponentCatalog.markCompleted(context, component)
                recordInstallHistory(context, component, "İndirildi ve doğrulandı")
                file
            } catch (e: kotlinx.coroutines.CancellationException) {
                keepPartialOnCancel = true
                recordInstallHistory(context, component, "İndirme duraklatıldı / iptal edildi")
                throw e
            } catch (e: Throwable) {
                recordInstallHistory(context, component, "Başarısız: ${e.message.orEmpty().take(80)}")
                throw e
            } finally {
                if (!keepPartialOnCancel) {
                    partial.delete()
                    File(dir, component.asset + ".part.sha256").delete()
                }
                HayalBackgroundTasks.finish(taskId)
            }
        }
}

/** Distinct provider class to avoid manifest merging with the updater's provider. */
class HayalComponentFileProvider : FileProvider()

class ComponentInstallActivity : ComponentActivity() {
    private lateinit var component: HayalComponent
    private lateinit var status: TextView
    private lateinit var install: Button
    private lateinit var pauseCancel: Button
    private lateinit var uninstall: Button
    private var downloading = false
    private var downloadJob: kotlinx.coroutines.Job? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        component = runCatching { HayalComponent.valueOf(intent.getStringExtra("component").orEmpty()) }
            .getOrElse { finish(); return }
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            val padding = (24 * resources.displayMetrics.density).toInt()
            setPadding(padding, padding, padding, padding)
            setBackgroundColor(0xFF07111F.toInt())
        }
        status = TextView(this).apply {
            textSize = 18f
            setTextColor(android.graphics.Color.WHITE)
            gravity = Gravity.CENTER
        }
        install = Button(this).apply {
            setOnClickListener { startInstall() }
        }
        pauseCancel = Button(this).apply {
            text = "Duraklat / İptal"
            visibility = android.view.View.GONE
            setOnClickListener {
                downloadJob?.cancel()
                status.text = "İndirme duraklatıldı. Tekrar dokunarak kaldığı yerden devam edebilirsin."
            }
        }
        uninstall = Button(this).apply {
            text = "Bileşeni kaldır"
            setOnClickListener {
                if (!HayalComponents.openUninstaller(this@ComponentInstallActivity, component)) {
                    status.text = "Android uygulama kaldırma ekranı açılamadı."
                } else {
                    HayalComponents.recordInstallHistory(this@ComponentInstallActivity, component, "Kaldırma istendi")
                }
            }
        }
        layout.addView(status)
        layout.addView(install)
        layout.addView(pauseCancel)
        layout.addView(uninstall)
        layout.addView(Button(this).apply { text = "Kapat"; setOnClickListener { finish() } })
        setContentView(layout)
        refresh()
    }
    override fun onResume() {
        super.onResume()
        if (::status.isInitialized && !downloading) refresh()
    }
    private fun refresh() {
        val installed = HayalComponents.isInstalled(this, component)
        val lastHistory = HayalComponents.installHistory(this)
            .firstOrNull { it.split('|').getOrNull(1) == component.name }
            ?.substringAfterLast('|')
        val partial = File(File(cacheDir, "components"), component.asset + ".part.apk")
        val hasPartial = !installed && partial.isFile && partial.length() > 0L
        val cached = !installed && component.name in HayalComponentCatalog.completedSet(this)
        status.text = buildString {
            append(
                if (installed) "${component.title} kurulu. Özelliğe geri dönebilirsin."
                else "${component.title} isteğe bağlıdır. İnternet üzerinden imzalı bileşen APK'sı indirilir ve Android kurulum onayı istenir."
            )
            if (cached) append("\nİndirilen APK bulundu. Kurulumdan önce güncel sürüm, SHA-256 ve imza tekrar doğrulanır.")
            if (hasPartial) append("\nYarım kalan indirme bulundu (${HayalComponentCatalog.formatBytesTr(partial.length())}).")
            if (!lastHistory.isNullOrBlank()) append("\nSon kayıt: $lastHistory")
        }
        install.text = when {
            installed -> "Tamam"
            !packageManager.canRequestPackageInstalls() -> "Kurulum izni ver"
            cached -> "Doğrula ve kur"
            hasPartial -> "Devam et ve kur"
            else -> "İndir ve kur"
        }
        install.isEnabled = true
        pauseCancel.visibility = if (downloading) android.view.View.VISIBLE else android.view.View.GONE
        uninstall.visibility = if (installed) android.view.View.VISIBLE else android.view.View.GONE
    }
    private fun startInstall() {
        if (HayalComponents.isInstalled(this, component)) { finish(); return }
        if (!packageManager.canRequestPackageInstalls()) {
            runCatching { startActivity(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:$packageName"))) }
                .onFailure { status.text = "Android ayarlarından HayalOS için uygulama yükleme izni ver." }
            return
        }
        downloading = true
        install.isEnabled = false
        pauseCancel.visibility = android.view.View.VISIBLE
        downloadJob = lifecycleScope.launch {
            try {
                var last = -1L
                val file = HayalComponents.download(this@ComponentInstallActivity, component) { bytes, total ->
                    val percent = if (total > 0) bytes * 100 / total else bytes / 1048576
                    if (percent != last) {
                        last = percent
                        runOnUiThread { status.text = if (total > 0) "İndiriliyor: %$percent" else "İndiriliyor: $percent MB" }
                    }
                }
                val uri = FileProvider.getUriForFile(this@ComponentInstallActivity, "$packageName.components", file)
                runCatching {
                    startActivity(Intent(Intent.ACTION_VIEW).setDataAndType(uri, "application/vnd.android.package-archive")
                        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION))
                    HayalComponents.recordInstallHistory(this@ComponentInstallActivity, component, "Kurulum onayına gönderildi")
                    status.text = "Android kurulum ekranında onayla."
                }.onFailure {
                    status.text = "Bu cihazda APK kurulum ekranı açılamadı."
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                HayalComponents.recordInstallHistory(this@ComponentInstallActivity, component, "İndirme duraklatıldı / iptal edildi")
                throw e
            } catch (e: Throwable) {
                status.text = e.message ?: "Bileşen kurulamadı."
            } finally {
                downloading = false
                downloadJob = null
                install.isEnabled = true
                pauseCancel.visibility = android.view.View.GONE
                val partial = File(File(cacheDir, "components"), component.asset + ".part.apk")
                if (!HayalComponents.isInstalled(this@ComponentInstallActivity, component) && partial.isFile && partial.length() > 0L) {
                    install.text = "Devam et ve kur"
                }
            }
        }
    }
}
