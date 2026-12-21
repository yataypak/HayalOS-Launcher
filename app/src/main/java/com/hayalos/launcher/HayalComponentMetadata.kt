package com.hayalos.launcher

import android.content.Context
import android.os.StatFs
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
    fun descriptor(component: HayalComponent): ComponentDescriptor = when (component) {
        HayalComponent.SPEECH -> ComponentDescriptor(
            component = component,
            description = "Çevrimdışı Türkçe ses tanıma (Vosk) motoru. Temel APK'yı küçük tutmak için ayrı imzalı modül olarak sunulur.",
            sections = "HayBook sesli sınav, sesli arama ve erişilebilir komutlar",
            requiredPermissions = "Mikrofon (yalnız kullanım anında)",
            privacyNote = "Ses kaydı cihazda yerel işlenir; sunucuya gönderilmez.",
            estimatedSizeLabel = "≈ 13–14 MB (model hariç)"
        )
        HayalComponent.TRANSLATION -> ComponentDescriptor(
            component = component,
            description = "Çevrimdışı metin çeviri motoru (ML Kit). İlk kullanımda gerekli dil paketlerini ayrı indirir.",
            sections = "HayBook kitap çevirisi, film/dizi konu özeti",
            requiredPermissions = "Ek Android izni gerektirmez",
            privacyNote = "Çeviriler cihaz içinde gerçekleştirilir.",
            estimatedSizeLabel = "Sürüme göre değişir"
        )
        HayalComponent.OCR -> ComponentDescriptor(
            component = component,
            description = "Taranmış PDF ve görsellerden metin okuma (OCR) motoru.",
            sections = "HayBook PDF okuyucu ve belge araçları",
            requiredPermissions = "Ek Android izni gerektirmez (yalnız seçilen dosya okunur)",
            privacyNote = "Görsel ve metin verileri cihaz dışına çıkmaz.",
            estimatedSizeLabel = "Sürüme göre değişir"
        )
    }

    fun all(): List<ComponentDescriptor> = HayalComponent.entries.map(::descriptor)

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
            .getStringSet("completed", emptySet()).orEmpty()

    fun clearQueueState(context: Context) {
        context.getSharedPreferences(QUEUE_PREFS, Context.MODE_PRIVATE).edit()
            .remove("completed").remove("selected").apply()
    }
}
