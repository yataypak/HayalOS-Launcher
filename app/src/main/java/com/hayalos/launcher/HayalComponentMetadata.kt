package com.hayalos.launcher

import android.content.Context
import android.os.StatFs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

internal data class ComponentDescriptor(
    val component: HayalComponent,
    val description: String,
    val sections: String,
    val requiredPermissions: String,
    val privacyNote: String,
    val versionLabel: String = "v1 (ABI 1)",
    val estimatedSizeLabel: String
)

internal data class RemoteComponentInfo(
    val component: HayalComponent,
    val tag: String,
    val sizeBytes: Long,
    val sha256: String,
    val assetUrl: String,
    val updatedAt: String
)

internal data class ParsedContentRange(
    val start: Long,
    val end: Long,
    val total: Long?
)

internal data class ComponentDownloadProgress(
    val bytesRead: Long,
    val totalBytes: Long,
    val bytesPerSecond: Long,
    val etaSeconds: Long?
) {
    val percent: Int
        get() = if (totalBytes > 0L) ((bytesRead * 100L) / totalBytes).toInt().coerceIn(0, 100) else 0
    val remainingBytes: Long
        get() = if (totalBytes > bytesRead) totalBytes - bytesRead else 0L
}

internal object HayalComponentCatalog {
    const val COMPONENTS_RELEASE_TAG = "hayalos-components-v1"
    const val STORAGE_SAFETY_MARGIN_BYTES = 16L * 1024 * 1024

    fun descriptor(component: HayalComponent): ComponentDescriptor = when (component) {
        HayalComponent.SPEECH -> ComponentDescriptor(
            component = component,
            description = "Çevrimdışı Türkçe ses tanıma (Vosk) motoru. Temel APK'yı küçük tutmak için ayrı imzalı modül olarak sunulur.",
            sections = "HayBook sesli sınav, sesli arama ve erişilebilir komutlar",
            requiredPermissions = "Mikrofon (yalnız kullanım anında)",
            privacyNote = "Ses kaydı cihazda yerel işlenir; sunucuya gönderilmez.",
            estimatedSizeLabel = "Gerçek boyut GitHub Release üzerinden alınır"
        )
        HayalComponent.TRANSLATION -> ComponentDescriptor(
            component = component,
            description = "Çevrimdışı metin çeviri motoru (ML Kit). İlk kullanımda gerekli dil paketlerini ayrı indirir.",
            sections = "HayBook kitap çevirisi, film/dizi konu özeti",
            requiredPermissions = "Ek Android izni gerektirmez",
            privacyNote = "Çeviriler cihaz içinde gerçekleştirilir.",
            estimatedSizeLabel = "Gerçek boyut GitHub Release üzerinden alınır"
        )
        HayalComponent.OCR -> ComponentDescriptor(
            component = component,
            description = "Taranmış PDF ve görsellerden metin okuma (OCR) motoru.",
            sections = "HayBook PDF okuyucu ve belge araçları",
            requiredPermissions = "Ek Android izni gerektirmez (yalnız seçilen dosya okunur)",
            privacyNote = "Görsel ve metin verileri cihaz dışına çıkmaz.",
            estimatedSizeLabel = "Gerçek boyut GitHub Release üzerinden alınır"
        )
        HayalComponent.PDF -> ComponentDescriptor(
            component = component,
            description = "PDFBox ve JPEG2000 tabanlı gelişmiş PDF metin çıkarma motoru. Normal PDF görüntüleme yerleşik Android PdfRenderer ile ek kurulum olmadan çalışır.",
            sections = "HayBook PDF metin çıkarma ve sesli okuma dönüşümü",
            requiredPermissions = "Ek Android izni gerektirmez (yalnız seçilen PDF okunur)",
            privacyNote = "PDF dosyaları cihazda işlenir; sunucuya gönderilmez.",
            versionLabel = "v2 (PDF oturum protokolü)",
            estimatedSizeLabel = "Gerçek boyut GitHub Release üzerinden alınır"
        )
        HayalComponent.QUICKJS -> ComponentDescriptor(
            component = component,
            description = "Nuvio uyumlu JavaScript sağlayıcı eklentilerini çalıştırmak için isteğe bağlı QuickJS motoru.",
            sections = "HayPlayer Nuvio JS eklenti depoları",
            requiredPermissions = "İnternet (yalnız eklenti çalıştırıldığında)",
            privacyNote = "Aynı imzalı ayrı APK olarak yalnızca talep edildiğinde çalışır.",
            versionLabel = "v2 (güvenli ağ protokolü)",
            estimatedSizeLabel = "Gerçek boyut GitHub Release üzerinden alınır"
        )
    }

    fun all(): List<ComponentDescriptor> = HayalComponent.entries.map(::descriptor)

    /**
     * Fetches real APK size, SHA-256 digest, tag and timestamp from the official GitHub Release.
     * Never fabricates sizes when offline; returns an empty map on network errors.
     */
    suspend fun fetchRemoteCatalog(context: Context): Map<HayalComponent, RemoteComponentInfo> =
        withContext(Dispatchers.IO) {
            runCatching {
                val token = GeminiReleaseAccess(context).optionalToken()
                val release = HayalUpdateManager.fetchReleaseJson(COMPONENTS_RELEASE_TAG, token)
                if (release.optBoolean("draft", true) || release.optString("tag_name") != COMPONENTS_RELEASE_TAG) {
                    return@runCatching emptyMap()
                }
                val assets = release.optJSONArray("assets") ?: return@runCatching emptyMap()
                val map = mutableMapOf<HayalComponent, RemoteComponentInfo>()
                for (i in 0 until assets.length()) {
                    val obj = assets.optJSONObject(i) ?: continue
                    val name = obj.optString("name")
                    val state = obj.optString("state")
                    val comp = HayalComponent.entries.firstOrNull { it.asset == name } ?: continue
                    if (state != "uploaded") continue
                    val digest = obj.optString("digest").removePrefix("sha256:").lowercase(Locale.ROOT)
                    val size = obj.optLong("size", 0L)
                    if (size <= 0L) continue
                    map[comp] = RemoteComponentInfo(
                        component = comp,
                        tag = release.optString("tag_name", COMPONENTS_RELEASE_TAG),
                        sizeBytes = size,
                        sha256 = digest.takeIf { it.matches(Regex("[0-9a-f]{64}")) }.orEmpty(),
                        assetUrl = obj.optString("url"),
                        updatedAt = obj.optString("updated_at")
                    )
                }
                map
            }.getOrDefault(emptyMap())
        }

    fun totalRequiredBytes(
        selected: Set<HayalComponent>,
        remote: Map<HayalComponent, RemoteComponentInfo>,
        includeMargin: Boolean = false
    ): Long {
        val sum = selected.sumOf { comp -> remote[comp]?.sizeBytes ?: 0L }
        return if (includeMargin && sum > 0L) sum + STORAGE_SAFETY_MARGIN_BYTES else sum
    }

    fun parseContentRange(header: String?): ParsedContentRange? {
        if (header.isNullOrBlank()) return null
        val match = Regex("""^bytes\s+(\d+)-(\d+)/(\d+|\*)$""", RegexOption.IGNORE_CASE).matchEntire(header.trim())
            ?: return null
        val start = match.groupValues[1].toLongOrNull() ?: return null
        val end = match.groupValues[2].toLongOrNull() ?: return null
        val total = match.groupValues[3].takeIf { it != "*" }?.toLongOrNull()
        if (start > end) return null
        if (total != null && end >= total) return null
        return ParsedContentRange(start, end, total)
    }

    /**
     * Validates whether a server response can safely resume a partial download.
     * Returns true for safe HTTP 206 resume, false if the client must restart from byte 0.
     */
    fun validateResumeResponse(
        httpCode: Int,
        contentRangeHeader: String?,
        expectedStart: Long,
        expectedTotal: Long
    ): Boolean {
        if (httpCode != 206 || expectedStart <= 0L) return false
        val parsed = parseContentRange(contentRangeHeader) ?: return false
        if (parsed.start != expectedStart) return false
        if (parsed.total != null && expectedTotal > 0L && parsed.total != expectedTotal) return false
        return true
    }

    fun hayBookEditionCount(context: Context): Int = runCatching {
        context.assets.open("haybook/editions.json").bufferedReader().use { reader ->
            org.json.JSONObject(reader.readText()).length()
        }
    }.getOrDefault(0)

    fun freeStorageBytes(dir: File): Long = runCatching {
        val stat = StatFs(dir.absolutePath)
        stat.availableBlocksLong * stat.blockSizeLong
    }.getOrDefault(0L)

    fun filterPendingForQueue(
        selected: List<HayalComponent>,
        completed: Set<String>
    ): List<HayalComponent> = selected.distinct().filter { it.name !in completed }

    fun computeEtaSeconds(remainingBytes: Long, bytesPerSecond: Long): Long? {
        if (remainingBytes <= 0L) return 0L
        if (bytesPerSecond <= 1024L) return null
        return remainingBytes / bytesPerSecond
    }

    fun formatBytesTr(bytes: Long): String {
        val safe = bytes.coerceAtLeast(0L)
        return when {
            safe >= 1024L * 1024L * 1024L -> String.format(Locale("tr", "TR"), "%.1f GB", safe / (1024.0 * 1024.0 * 1024.0))
            safe >= 1024L * 1024L -> String.format(Locale("tr", "TR"), "%.1f MB", safe / (1024.0 * 1024.0))
            safe >= 1024L -> String.format(Locale("tr", "TR"), "%.0f KB", safe / 1024.0)
            else -> "$safe B"
        }
    }

    fun formatSpeedTr(bytesPerSecond: Long): String =
        if (bytesPerSecond <= 0L) "Ölçülüyor…" else "${formatBytesTr(bytesPerSecond)}/sn"

    fun formatEtaTr(etaSeconds: Long?): String = when {
        etaSeconds == null -> "Hesaplanıyor…"
        etaSeconds < 60L -> "$etaSeconds sn"
        else -> "${etaSeconds / 60L} dk ${etaSeconds % 60L} sn"
    }

    private const val QUEUE_PREFS = "hayal_component_queue"

    fun saveSelection(context: Context, selected: Set<HayalComponent>) {
        context.getSharedPreferences(QUEUE_PREFS, Context.MODE_PRIVATE).edit()
            .putStringSet("selected", selected.map { it.name }.toSet()).apply()
    }

    fun loadSelection(context: Context): Set<HayalComponent> {
        val saved = context.getSharedPreferences(QUEUE_PREFS, Context.MODE_PRIVATE)
            .getStringSet("selected", emptySet()).orEmpty()
        return saved.mapNotNull { name -> runCatching { HayalComponent.valueOf(name) }.getOrNull() }.toSet()
    }

    fun markCompleted(context: Context, component: HayalComponent) {
        val prefs = context.getSharedPreferences(QUEUE_PREFS, Context.MODE_PRIVATE)
        val current = prefs.getStringSet("completed", emptySet()).orEmpty().toMutableSet()
        current.add(component.name)
        prefs.edit().putStringSet("completed", current).apply()
    }

    fun completedSet(context: Context): Set<String> =
        context.getSharedPreferences(QUEUE_PREFS, Context.MODE_PRIVATE)
            .getStringSet("completed", emptySet()).orEmpty().filter { name ->
                val component = HayalComponent.entries.firstOrNull { it.name == name }
                component != null && File(context.cacheDir, "components/${component.asset}").let { it.isFile && it.length() > 0L }
            }.toSet()

    fun clearQueueState(context: Context) {
        context.getSharedPreferences(QUEUE_PREFS, Context.MODE_PRIVATE).edit()
            .remove("completed").remove("selected").apply()
    }
}
