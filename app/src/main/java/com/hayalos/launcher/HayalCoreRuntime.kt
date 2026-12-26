package com.hayalos.launcher

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Build
import android.os.SystemClock
import android.speech.SpeechRecognizer
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.onFocusChanged
import coil.Coil
import coil.ImageLoader
import coil.disk.DiskCache
import coil.memory.MemoryCache
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch
import java.io.File
import java.lang.ref.WeakReference
import java.util.ArrayDeque
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.abs

/**
 * HayalOS merkezi performans profilleri.
 * Yalnızca ayar etiketi değildir: Coil önbelleğini, animasyon ölçeğini ve arka plan
 * yenileme aralıklarını doğrudan yönetir.
 */
enum class PerfProfile(val label: String) {
    LIGHT("Hafif"),
    BALANCED("Dengeli"),
    HIGH("Yüksek kalite")
}

data class PerfBudget(
    val profile: PerfProfile,
    val coilMemoryPercent: Double,
    val coilDiskCacheMb: Long,
    val animationScale: Float,
    val allowImageCrossfade: Boolean,
    val contentRefreshIntervalMs: Long,
    val maxFocusTransitions: Int
)

object HayalPerformancePolicy {
    private const val HOUR_MS = 3_600_000L

    fun resolveProfile(lite: Boolean, glass: Int, anim: Boolean, safeMode: Boolean): PerfProfile = when {
        safeMode || lite -> PerfProfile.LIGHT
        glass >= 2 && anim -> PerfProfile.HIGH
        else -> PerfProfile.BALANCED
    }

    fun budgetFor(
        profile: PerfProfile,
        isLowRamDevice: Boolean = false,
        safeMode: Boolean = false
    ): PerfBudget {
        if (safeMode) {
            return PerfBudget(
                profile = PerfProfile.LIGHT,
                coilMemoryPercent = 0.08,
                coilDiskCacheMb = 24L,
                animationScale = 0f,
                allowImageCrossfade = false,
                contentRefreshIntervalMs = 24L * HOUR_MS,
                maxFocusTransitions = 16
            )
        }
        val base = when (profile) {
            PerfProfile.LIGHT -> PerfBudget(
                profile = PerfProfile.LIGHT,
                coilMemoryPercent = 0.10,
                coilDiskCacheMb = 32L,
                animationScale = 0f,
                allowImageCrossfade = false,
                contentRefreshIntervalMs = 24L * HOUR_MS,
                maxFocusTransitions = 20
            )
            PerfProfile.BALANCED -> PerfBudget(
                profile = PerfProfile.BALANCED,
                coilMemoryPercent = 0.18,
                coilDiskCacheMb = 96L,
                animationScale = 0.85f,
                allowImageCrossfade = true,
                contentRefreshIntervalMs = 6L * HOUR_MS,
                maxFocusTransitions = 24
            )
            PerfProfile.HIGH -> PerfBudget(
                profile = PerfProfile.HIGH,
                coilMemoryPercent = 0.28,
                coilDiskCacheMb = 192L,
                animationScale = 1.0f,
                allowImageCrossfade = true,
                contentRefreshIntervalMs = 3L * HOUR_MS,
                maxFocusTransitions = 32
            )
        }
        return if (isLowRamDevice) {
            base.copy(
                coilMemoryPercent = (base.coilMemoryPercent * 0.6).coerceAtLeast(0.08),
                coilDiskCacheMb = (base.coilDiskCacheMb / 2L).coerceAtLeast(24L),
                allowImageCrossfade = false
            )
        } else {
            base
        }
    }

    /** Canlı/video kart önizlemelerini yalnızca Dengeli ve Yüksek kalite modlarında açar. */
    fun allowPreview(profile: PerfProfile, safeMode: Boolean = false, isLowRamDevice: Boolean = false): Boolean =
        !safeMode && !isLowRamDevice && profile != PerfProfile.LIGHT
}

/**
 * Merkezi Coil görsel önbellek yöneticisi.
 * Düşük RAM'li Mi Box / Mi Stick cihazlarda sınırsız bellek büyümesini önler ve
 * performans modu değiştiğinde gerçek önbellek sınırlarını günceller.
 */
internal object HayalImageCache {
    private const val DISK_DIR = "hayalos_image_cache"
    @Volatile var currentBudget: PerfBudget = HayalPerformancePolicy.budgetFor(PerfProfile.BALANCED)
        private set
    @Volatile private var loaderRef: ImageLoader? = null
    // Observable state: active card preview composables release their players when
    // the performance policy changes, without waiting for focus to move.
    private val previewAllowedState = mutableStateOf(false)
    val automaticPreviewsAllowed: Boolean get() = previewAllowedState.value

    @Synchronized
    fun apply(context: Context, profile: PerfProfile, safeMode: Boolean = false): PerfBudget {
        val app = context.applicationContext
        val am = app.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val lowRam = am?.isLowRamDevice == true
        val budget = HayalPerformancePolicy.budgetFor(profile, lowRam, safeMode)
        previewAllowedState.value = HayalPerformancePolicy.allowPreview(profile, safeMode, lowRam)
        if (loaderRef != null && currentBudget == budget) return budget
        val cacheDir = File(app.cacheDir, DISK_DIR)
        val loader = ImageLoader.Builder(app)
            .memoryCache {
                MemoryCache.Builder(app)
                    .maxSizePercent(budget.coilMemoryPercent)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir)
                    .maxSizeBytes(budget.coilDiskCacheMb * 1024L * 1024L)
                    .build()
            }
            .crossfade(budget.allowImageCrossfade)
            .allowHardware(!lowRam && !safeMode)
            .respectCacheHeaders(true)
            .build()
        loaderRef = loader
        currentBudget = budget
        Coil.setImageLoader(loader)
        return budget
    }

    fun memoryUsedBytes(): Long = loaderRef?.memoryCache?.size?.toLong() ?: 0L
    fun memoryMaxBytes(): Long = loaderRef?.memoryCache?.maxSize?.toLong() ?: 0L
    @OptIn(coil.annotation.ExperimentalCoilApi::class)
    fun diskUsedBytes(context: Context): Long =
        loaderRef?.diskCache?.size ?: directorySize(File(context.cacheDir, DISK_DIR))

    private fun directorySize(dir: File): Long = runCatching {
        if (!dir.exists()) return 0L
        dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }.getOrDefault(0L)

    fun clearMemory() {
        runCatching { loaderRef?.memoryCache?.clear() }
    }

    @OptIn(coil.annotation.ExperimentalCoilApi::class)
    fun clearAll(context: Context) {
        clearMemory()
        runCatching { loaderRef?.diskCache?.clear() }
        runCatching { File(context.cacheDir, DISK_DIR).deleteRecursively() }
    }
}

/**
 * Merkezi ekran sınıflandırma ve TV overscan güvenli boşluk politikası.
 */
enum class ScreenScaleClass(val label: String) {
    PHONE_COMPACT("Telefon (kompakt)"),
    TABLET("Tablet"),
    TV_720P("TV 720p"),
    TV_1080P("TV 1080p"),
    TV_1440P("TV 1440p"),
    TV_4K("TV 4K / UHD")
}

data class DisplayScaleSpec(
    val scaleClass: ScreenScaleClass,
    val safeHorizontalPaddingDp: Int,
    val safeVerticalPaddingDp: Int,
    val cardScale: Float,
    val dialogMaxWidthDp: Int = 560,
    val dockHeightDp: Int = 64,
    val shelfHeaderSp: Float = 16f
)

object DisplayScalePolicy {
    fun resolve(widthPx: Int, heightPx: Int, isTvDevice: Boolean): DisplayScaleSpec {
        val longEdge = maxOf(widthPx, heightPx)
        val shortEdge = minOf(widthPx, heightPx)
        return when {
            isTvDevice && (longEdge >= 3800 || shortEdge >= 2100) ->
                DisplayScaleSpec(ScreenScaleClass.TV_4K, 48, 28, 1.08f, dialogMaxWidthDp = 680, dockHeightDp = 76, shelfHeaderSp = 18f)
            isTvDevice && (longEdge >= 2500 || shortEdge >= 1400) ->
                DisplayScaleSpec(ScreenScaleClass.TV_1440P, 40, 24, 1.04f, dialogMaxWidthDp = 620, dockHeightDp = 70, shelfHeaderSp = 17f)
            isTvDevice && (longEdge >= 1900 || shortEdge >= 1000) ->
                DisplayScaleSpec(ScreenScaleClass.TV_1080P, 32, 20, 1.0f, dialogMaxWidthDp = 560, dockHeightDp = 64, shelfHeaderSp = 16f)
            isTvDevice ->
                DisplayScaleSpec(ScreenScaleClass.TV_720P, 24, 16, 0.92f, dialogMaxWidthDp = 480, dockHeightDp = 56, shelfHeaderSp = 14f)
            shortEdge >= 1200 ->
                DisplayScaleSpec(ScreenScaleClass.TABLET, 20, 14, 1.0f, dialogMaxWidthDp = 560, dockHeightDp = 64, shelfHeaderSp = 16f)
            else ->
                DisplayScaleSpec(ScreenScaleClass.PHONE_COMPACT, 12, 10, 0.94f, dialogMaxWidthDp = 420, dockHeightDp = 54, shelfHeaderSp = 14f)
        }
    }
}

internal val LocalDisplayScale = compositionLocalOf {
    DisplayScalePolicy.resolve(1920, 1080, isTvDevice = true)
}

/** Bulunulan ekran veya bölümün kararlı odak alanı kimliği. */
internal val LocalFocusSection = compositionLocalOf { "app" }

/** Liste kaydırma konumu (LazyRow / LazyColumn / LazyGrid). */
data class ScrollAnchor(val index: Int = 0, val offset: Int = 0)

/** İçerik sayısına göre kaydırma konumunu güvenli biçimde sınırlar. */
fun clampScrollAnchor(anchor: ScrollAnchor, itemCount: Int): ScrollAnchor = when {
    itemCount <= 0 -> ScrollAnchor(0, 0)
    anchor.index >= itemCount -> ScrollAnchor(itemCount - 1, 0)
    anchor.index < 0 -> ScrollAnchor(0, 0)
    else -> ScrollAnchor(anchor.index, anchor.offset.coerceAtLeast(0))
}

/** Gerçek veri/içerik kimliklerinden kararlı, bölümden ayrılmış odak anahtarı üretir. */
fun buildStableFocusKey(prefix: String, id: String, contentId: String = ""): String {
    val cleanPrefix = prefix.trim().lowercase().replace(Regex("[^a-z0-9_]+"), "_").ifBlank { "item" }
    val cleanId = id.trim().replace(Regex("[^A-Za-z0-9._-]+"), "_")
    val cleanContent = contentId.trim().replace(Regex("[^A-Za-z0-9._-]+"), "_")
    return when {
        cleanContent.isNotBlank() && cleanId.isNotBlank() && cleanId != cleanContent -> "$cleanPrefix:$cleanId:$cleanContent"
        cleanId.isNotBlank() -> "$cleanPrefix:$cleanId"
        cleanContent.isNotBlank() -> "$cleanPrefix:$cleanContent"
        else -> cleanPrefix
    }
}

/** Geri yükleme işlemi sonucu (geliştirici HUD ve test doğrulaması için). */
enum class FocusRestoreResult(val label: String) {
    OK("Geri yüklendi"),
    FALLBACK_NEAREST("En yakın öğeye dönüldü"),
    CANCELED_BY_USER("Kullanıcı hareketi nedeniyle iptal"),
    MISSING_REQUESTER("Hedef ağaçta yok"),
    HIDDEN("Hedef görünür değil"),
    DISABLED("Hedef devre dışı"),
    EMPTY_LIST("Liste boş")
}

/** İç içe açılan dialogların ayrı ayrı odak dönüş çerçevesi. */
data class FocusRestoreFrame(
    val dialogId: String,
    val openerSection: String,
    val openerKey: String,
    val openerContentId: String = ""
)

/**
 * Saf Kotlin odak hafızası ve kaydırma konumu deposu:
 * içerik kimliğini ve son indeksi ayrı takip eder; kaldırılan veya yeniden sıralanan
 * listede gerçek içerik kimliğine veya en yakın geçerli öğeye döner.
 */
class FocusMemoryStore {
    private val lastBySection = LinkedHashMap<String, String>()
    private val lastContentBySection = LinkedHashMap<String, String>()
    private val lastIndexBySection = LinkedHashMap<String, Int>()
    private val scrollBySection = LinkedHashMap<String, ScrollAnchor>()

    @Synchronized
    fun remember(section: String, key: String, index: Int = -1, contentId: String = "") {
        if (section.isBlank() || key.isBlank()) return
        lastBySection[section] = key
        if (contentId.isNotBlank()) lastContentBySection[section] = contentId
        if (index >= 0) lastIndexBySection[section] = index
    }

    @Synchronized
    fun lastKey(section: String): String? = lastBySection[section]

    @Synchronized
    fun lastContentId(section: String): String? = lastContentBySection[section]

    @Synchronized
    fun lastIndex(section: String): Int = lastIndexBySection[section] ?: -1

    @Synchronized
    fun resolveRestoreKey(section: String, validKeys: List<String>): String? {
        if (validKeys.isEmpty()) return null
        val savedKey = lastBySection[section]
        if (savedKey != null && savedKey in validKeys) return savedKey
        val savedContent = lastContentBySection[section]
        if (!savedContent.isNullOrBlank()) {
            val contentMatch = validKeys.firstOrNull { it == savedContent || it.endsWith(":$savedContent") }
            if (contentMatch != null) return contentMatch
        }
        val savedIdx = lastIndexBySection[section] ?: 0
        return validKeys[savedIdx.coerceIn(0, validKeys.lastIndex)]
    }

    @Synchronized
    fun rememberScroll(section: String, index: Int, offset: Int) {
        if (section.isBlank() || index < 0) return
        scrollBySection[section] = ScrollAnchor(index.coerceAtLeast(0), offset.coerceAtLeast(0))
    }

    @Synchronized
    fun restoreScroll(section: String, itemCount: Int = -1): ScrollAnchor {
        val raw = scrollBySection[section] ?: ScrollAnchor()
        return if (itemCount >= 0) clampScrollAnchor(raw, itemCount) else raw
    }

    @Synchronized
    fun clearSection(section: String) {
        lastBySection.remove(section)
        lastContentBySection.remove(section)
        lastIndexBySection.remove(section)
        scrollBySection.remove(section)
    }

    @Synchronized
    fun snapshot(): Map<String, String> = lastBySection.toMap()
}

/**
 * İç içe dialog odak yığını (saf Kotlin, birim test edilebilir).
 * - Normal LIFO kapanışta yalnızca tepe dialog kendi açanına döner.
 * - Sıra dışı kapanışta (arkadaki dialog üstteki açıkken kapanırsa) arka plana odak çalmaz,
 *   son üst dialog kapanıp yığın boşaldığında kök açana güvenle döner.
 */
class DialogFocusStack {
    private val stack = ArrayDeque<FocusRestoreFrame>()
    private var rootFrame: FocusRestoreFrame? = null

    @Synchronized
    fun push(dialogId: String, openerSection: String, openerKey: String, openerContentId: String = ""): FocusRestoreFrame {
        val frame = FocusRestoreFrame(dialogId, openerSection, openerKey, openerContentId)
        if (stack.isEmpty() && openerSection.isNotBlank() && openerKey.isNotBlank()) {
            rootFrame = frame
        }
        stack.removeAll { it.dialogId == dialogId }
        stack.addLast(frame)
        return frame
    }

    @Synchronized
    fun pop(dialogId: String): FocusRestoreFrame? {
        if (stack.isEmpty()) return null
        val target = stack.lastOrNull { it.dialogId == dialogId } ?: return null
        stack.remove(target)
        if (stack.isEmpty()) rootFrame = null
        return target
    }

    /**
     * Dialog kapanışında odağın geri yüklenip yüklenmeyeceğini belirler.
     * Üstte hâlâ başka bir modal açıksa (sıra dışı kapanış) null döner; arka plana odak çalmaz.
     */
    @Synchronized
    fun popForRestore(dialogId: String): FocusRestoreFrame? {
        if (stack.isEmpty()) return null
        val target = stack.lastOrNull { it.dialogId == dialogId } ?: return null
        val wasTop = stack.peekLast() === target
        val savedRoot = rootFrame
        stack.remove(target)
        if (stack.isEmpty()) {
            rootFrame = null
            return if (target.openerSection.isNotBlank() && target.openerKey.isNotBlank()) {
                target
            } else {
                savedRoot
            }
        }
        // Sıra dışı kapanış: alttaki dialog kapandı ama üstte başka dialog hâlâ açık.
        return if (wasTop) target else null
    }

    @Synchronized
    fun peekRootFallback(): FocusRestoreFrame? = rootFrame

    @Synchronized
    fun top(): FocusRestoreFrame? = stack.peekLast()

    @Synchronized
    fun depth(): Int = stack.size

    @Synchronized
    fun clear() {
        stack.clear()
        rootFrame = null
    }
}

/**
 * Bellek sızıntısız FocusRequester kayıt defteri (WeakReference + maxEntries + onDispose temizliği).
 */
class FocusRequesterRegistry<T : Any>(private val maxEntries: Int = 512) {
    class Entry<T : Any>(
        val section: String,
        val key: String,
        val contentId: String,
        val index: Int,
        val visible: Boolean,
        val enabled: Boolean,
        val ref: WeakReference<T>,
        val isFocusedProvider: (() -> Boolean)? = null
    )

    private val entries = LinkedHashMap<String, Entry<T>>()

    private fun composite(section: String, key: String) = "$section::$key"

    @Synchronized
    fun register(
        section: String,
        key: String,
        requester: T,
        contentId: String = "",
        index: Int = -1,
        visible: Boolean = true,
        enabled: Boolean = true,
        isFocusedProvider: (() -> Boolean)? = null
    ) {
        if (section.isBlank() || key.isBlank()) return
        pruneDeadLocked()
        val id = composite(section, key)
        entries.remove(id)
        entries[id] = Entry(section, key, contentId, index, visible, enabled, WeakReference(requester), isFocusedProvider)
        while (entries.size > maxEntries) {
            val firstKey = entries.entries.firstOrNull()?.key ?: break
            entries.remove(firstKey)
        }
    }

    @Synchronized
    fun unregister(section: String, key: String, requester: T? = null) {
        val id = composite(section, key)
        val existing = entries[id] ?: return
        val alive = existing.ref.get()
        if (requester == null || alive == null || alive === requester) {
            entries.remove(id)
        }
    }

    @Synchronized
    fun lookup(section: String, key: String): Entry<T>? {
        val id = composite(section, key)
        val entry = entries[id] ?: return null
        if (entry.ref.get() == null) {
            entries.remove(id)
            return null
        }
        return entry
    }

    @Synchronized
    fun findByContentId(section: String, contentId: String): Entry<T>? {
        if (section.isBlank() || contentId.isBlank()) return null
        pruneDeadLocked()
        return entries.values.firstOrNull {
            it.section == section && it.visible && it.enabled &&
                (it.contentId == contentId || it.key == contentId || it.key.endsWith(":$contentId"))
        }
    }

    /**
     * En yakın öğeyi kayıt sırasına (LinkedHashMap) göre değil, gerçek liste indeksine
     * ve içerik kimliğine göre seçer.
     */
    @Synchronized
    fun resolveNearestCandidate(
        section: String,
        preferredKey: String = "",
        preferredContentId: String = "",
        preferredIndex: Int = -1
    ): Entry<T>? {
        val candidates = sectionEntries(section).filter { it.visible && it.enabled }
        if (candidates.isEmpty()) return null
        if (preferredKey.isNotBlank()) {
            candidates.firstOrNull { it.key == preferredKey }?.let { return it }
        }
        if (preferredContentId.isNotBlank()) {
            candidates.firstOrNull {
                it.contentId == preferredContentId || it.key == preferredContentId || it.key.endsWith(":$preferredContentId")
            }?.let { return it }
        }
        val indexed = candidates.filter { it.index >= 0 }
        if (indexed.isNotEmpty()) {
            val targetIdx = preferredIndex.coerceAtLeast(0)
            return indexed.minWithOrNull(
                compareBy<Entry<T>> { abs(it.index - targetIdx) }.thenBy { it.index }
            )
        }
        return candidates.first()
    }

    @Synchronized
    fun sectionEntries(section: String): List<Entry<T>> {
        pruneDeadLocked()
        return entries.values.filter { it.section == section }
    }

    @Synchronized
    fun size(): Int {
        pruneDeadLocked()
        return entries.size
    }

    private fun pruneDeadLocked() {
        val it = entries.entries.iterator()
        while (it.hasNext()) {
            if (it.next().value.ref.get() == null) it.remove()
        }
    }

    @Synchronized
    fun clear() = entries.clear()
}

/**
 * Yalnızca tek seferlik/modal/aç-kapa eylemlerini dedup eder.
 * Hızlı yön, ses, kanal, sarma ve rakam basışları ASLA bastırılmaz.
 */
fun isDiscreteDeduplicatedAction(action: String): Boolean = action in setOf(
    "menu", "home", "back", "recent", "settings", "apps", "search",
    "quick_settings", "favorite_toggle", "play_pause", "mute",
    "open_haytv", "open_hayapps", "open_haygame", "open_haybook", "open_notifications"
)

/**
 * Çift/çoklu tuş tetiklemesini engelleyen zaman pencereli dedup sınıfı.
 * MainActivity, Erişilebilirlik Servisi ve HayCast arasındaki aynı anlık tekrarları bastırır.
 */
class FocusKeyDeduplicator(private val defaultWindowMs: Long = 80L) {
    private val lastSeenMs = HashMap<String, Long>()

    @Synchronized
    fun shouldAccept(signature: String, nowMs: Long, windowMs: Long = defaultWindowMs): Boolean {
        if (signature.isBlank()) return true
        val prev = lastSeenMs[signature]
        if (prev != null && abs(nowMs - prev) in 0L until windowMs) return false
        if (lastSeenMs.size > 64) lastSeenMs.clear()
        lastSeenMs[signature] = nowMs
        return true
    }

    @Synchronized
    fun reset() {
        lastSeenMs.clear()
    }
}

/** Ekran dışı öğeleri önce gerçek indeksine kaydırıp Compose yerleşiminden sonra odaklar. */
internal typealias SectionScrollNavigator = suspend (targetKey: String, targetContentId: String, targetIndex: Int) -> Int?

/**
 * HayalOS merkezi odak hafızası, güvenli FocusRequester ve geliştirici teşhis halkası.
 */
internal object HayalFocusHub {
    val memory = FocusMemoryStore()
    val dialogStack = DialogFocusStack()
    val requesters = FocusRequesterRegistry<FocusRequester>(maxEntries = 512)
    val keyDeduplicator = FocusKeyDeduplicator(defaultWindowMs = 80L)
    val debugOverlayEnabled = mutableStateOf(false)
    val lastFocusedLabel = mutableStateOf("Yok")
    val previousFocusedLabel = mutableStateOf("Yok")
    val lastDirectionKey = mutableStateOf("-")
    val lastCommandSource = mutableStateOf("-")
    val lastKeyCode = mutableIntStateOf(0)
    val lastTransitionMs = mutableLongStateOf(0L)
    val blockedDuplicateCount = mutableIntStateOf(0)
    val dialogDepth = mutableIntStateOf(0)
    val lastRestoreTarget = mutableStateOf("-")
    val lastRestoreResult = mutableStateOf("-")
    val lastScrollSummary = mutableStateOf("-")
    val lastVisibleState = mutableStateOf(true)
    val revision = mutableIntStateOf(0)
    private val navEpoch = AtomicLong(0L)
    private var lastFocusChangedAt = 0L
    private val transitions = ArrayDeque<String>(32)
    private val scrollNavigators = ConcurrentHashMap<String, SectionScrollNavigator>()
    private val pendingRestoreJobs = ConcurrentHashMap<String, Job>()
    private val restoreScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    @Volatile
    private var activeFocusComposite: String = ""

    fun userNavigationEpoch(): Long = navEpoch.get()

    fun markUserNavigation() {
        navEpoch.incrementAndGet()
        cancelAllPendingRestores()
    }

    fun registerScrollNavigator(section: String, navigator: SectionScrollNavigator) {
        if (section.isNotBlank()) scrollNavigators[section] = navigator
    }

    fun unregisterScrollNavigator(section: String, navigator: SectionScrollNavigator) {
        if (section.isNotBlank()) scrollNavigators.remove(section, navigator)
    }

    fun reportFocusLost(section: String, key: String) {
        if (activeFocusComposite == "$section:$key") {
            activeFocusComposite = ""
        }
    }

    fun isActuallyFocused(section: String, key: String, entry: FocusRequesterRegistry.Entry<FocusRequester>? = null): Boolean {
        val provider = entry?.isFocusedProvider
        if (provider != null) return provider()
        return activeFocusComposite == "$section:$key"
    }

    fun currentFocusPair(): Pair<String, String>? {
        val active = activeFocusComposite.ifBlank { lastFocusedLabel.value }
        val parts = active.split(':', limit = 2)
        return if (parts.size == 2 && parts[0].isNotBlank() && parts[1].isNotBlank() && active != "Yok") {
            parts[0] to parts[1]
        } else null
    }

    @Synchronized
    fun pushDialog(dialogId: String = "modal"): FocusRestoreFrame {
        cancelPendingRestore(dialogId)
        val pair = currentFocusPair() ?: ("" to "")
        val contentId = if (pair.first.isNotBlank()) memory.lastContentId(pair.first).orEmpty() else ""
        val frame = dialogStack.push(dialogId, pair.first, pair.second, contentId)
        dialogDepth.intValue = dialogStack.depth()
        return frame
    }

    @Synchronized
    fun popDialog(dialogId: String = "modal"): FocusRestoreFrame? {
        val frame = dialogStack.pop(dialogId)
        dialogDepth.intValue = dialogStack.depth()
        return frame
    }

    @Synchronized
    fun popDialogForRestore(dialogId: String = "modal"): FocusRestoreFrame? {
        val frame = dialogStack.popForRestore(dialogId)
        dialogDepth.intValue = dialogStack.depth()
        return frame
    }

    fun registerRequester(
        section: String,
        key: String,
        requester: FocusRequester,
        contentId: String = "",
        index: Int = -1,
        visible: Boolean = true,
        enabled: Boolean = true,
        isFocusedProvider: (() -> Boolean)? = null
    ) {
        requesters.register(section, key, requester, contentId, index, visible, enabled, isFocusedProvider)
    }

    fun unregisterRequester(section: String, key: String, requester: FocusRequester? = null) {
        requesters.unregister(section, key, requester)
    }

    fun cancelPendingRestore(token: String) {
        pendingRestoreJobs.remove(token)?.cancel()
    }

    fun cancelAllPendingRestores() {
        val keys = pendingRestoreJobs.keys.toList()
        keys.forEach { pendingRestoreJobs.remove(it)?.cancel() }
    }

    fun scheduleDialogRestore(
        dialogId: String,
        frame: FocusRestoreFrame,
        fallbackFrame: FocusRestoreFrame? = null,
        closeEpoch: Long = userNavigationEpoch(),
        expectedDepthAfterPop: Int = dialogStack.depth()
    ) {
        cancelPendingRestore(dialogId)
        val job = restoreScope.launch {
            delay(48L)
            if (userNavigationEpoch() != closeEpoch) {
                recordRestore("${frame.openerSection}:${frame.openerKey}", FocusRestoreResult.CANCELED_BY_USER)
                return@launch
            }
            if (dialogStack.depth() > expectedDepthAfterPop) {
                // Bu arada yeni bir modal açıldı; arka plana odak isteği gönderme.
                return@launch
            }
            var result = requestRestoreWithScroll(
                section = frame.openerSection,
                key = frame.openerKey,
                contentId = frame.openerContentId,
                expectedEpoch = closeEpoch,
                fallbackToNearest = true
            )
            if ((result == FocusRestoreResult.MISSING_REQUESTER || result == FocusRestoreResult.EMPTY_LIST) &&
                fallbackFrame != null && fallbackFrame.openerSection.isNotBlank() && fallbackFrame.openerKey.isNotBlank()
            ) {
                result = requestRestoreWithScroll(
                    section = fallbackFrame.openerSection,
                    key = fallbackFrame.openerKey,
                    contentId = fallbackFrame.openerContentId,
                    expectedEpoch = closeEpoch,
                    fallbackToNearest = true
                )
            }
        }
        pendingRestoreJobs[dialogId] = job
        job.invokeOnCompletion { pendingRestoreJobs.remove(dialogId, job) }
    }

    private fun tryRequestEntry(section: String, entry: FocusRequesterRegistry.Entry<FocusRequester>): Boolean {
        if (!entry.visible || !entry.enabled) return false
        val req = entry.ref.get() ?: return false
        val checker: (() -> Boolean)? = if (entry.isFocusedProvider != null) {
            { entry.isFocusedProvider.invoke() || activeFocusComposite == "$section:${entry.key}" }
        } else {
            null
        }
        return req.safeRequest(checker)
    }

    /**
     * Gerçek FocusRequester kullanarak odak geri yükler.
     * Kullanıcı yön tuşuyla hareket etmeye başladıysa (epoch değiştiyse) isteği iptal eder.
     */
    fun requestRestore(
        section: String,
        key: String,
        expectedEpoch: Long = userNavigationEpoch(),
        fallbackToNearest: Boolean = true
    ): FocusRestoreResult {
        if (section.isBlank() || key.isBlank()) return FocusRestoreResult.EMPTY_LIST
        if (userNavigationEpoch() != expectedEpoch) {
            return recordRestore("$section:$key", FocusRestoreResult.CANCELED_BY_USER)
        }
        val direct = requesters.lookup(section, key)
        if (direct != null) {
            if (!direct.visible) return recordRestore("$section:$key", FocusRestoreResult.HIDDEN)
            if (!direct.enabled) return recordRestore("$section:$key", FocusRestoreResult.DISABLED)
            if (tryRequestEntry(section, direct)) {
                return recordRestore("$section:$key", FocusRestoreResult.OK)
            }
        }
        val savedContent = memory.lastContentId(section).orEmpty()
        if (savedContent.isNotBlank()) {
            val contentMatch = requesters.findByContentId(section, savedContent)
            if (contentMatch != null && tryRequestEntry(section, contentMatch)) {
                return recordRestore("$section:${contentMatch.key}", FocusRestoreResult.OK)
            }
        }
        if (!fallbackToNearest) return recordRestore("$section:$key", FocusRestoreResult.MISSING_REQUESTER)
        val fallback = requesters.resolveNearestCandidate(
            section = section,
            preferredKey = key,
            preferredContentId = savedContent,
            preferredIndex = memory.lastIndex(section)
        ) ?: return recordRestore("$section:$key", FocusRestoreResult.MISSING_REQUESTER)
        return if (tryRequestEntry(section, fallback)) {
            recordRestore("$section:${fallback.key}", FocusRestoreResult.FALLBACK_NEAREST)
        } else {
            recordRestore("$section:$key", FocusRestoreResult.MISSING_REQUESTER)
        }
    }

    /**
     * Hedef öğe LazyRow / LazyGrid içinde ekran dışında olduğu için henüz oluşturulmamışsa
     * önce gerçek içerik kimliği veya indeksine göre listeyi kaydırır, bileşenin bağlanmasını bekler
     * ve ardından gerçek odak isteğini gönderir.
     */
    suspend fun requestRestoreWithScroll(
        section: String,
        key: String = "",
        contentId: String = "",
        expectedEpoch: Long = userNavigationEpoch(),
        fallbackToNearest: Boolean = true
    ): FocusRestoreResult {
        if (section.isBlank()) return FocusRestoreResult.EMPTY_LIST
        val resolvedKey = key.ifBlank { memory.lastKey(section).orEmpty() }
        val resolvedContent = contentId.ifBlank { memory.lastContentId(section).orEmpty() }
        val resolvedIndex = memory.lastIndex(section)
        if (resolvedKey.isBlank() && resolvedContent.isBlank() && resolvedIndex < 0) {
            return FocusRestoreResult.EMPTY_LIST
        }
        if (userNavigationEpoch() != expectedEpoch) {
            return recordRestore("$section:$resolvedKey", FocusRestoreResult.CANCELED_BY_USER)
        }
        if (resolvedKey.isNotBlank()) {
            val direct = requesters.lookup(section, resolvedKey)
            if (direct != null) {
                if (!direct.visible) return recordRestore("$section:$resolvedKey", FocusRestoreResult.HIDDEN)
                if (!direct.enabled) return recordRestore("$section:$resolvedKey", FocusRestoreResult.DISABLED)
                if (tryRequestEntry(section, direct)) {
                    return recordRestore("$section:$resolvedKey", FocusRestoreResult.OK)
                }
            }
        }
        if (resolvedContent.isNotBlank()) {
            val byContent = requesters.findByContentId(section, resolvedContent)
            if (byContent != null && tryRequestEntry(section, byContent)) {
                return recordRestore("$section:${byContent.key}", FocusRestoreResult.OK)
            }
        }

        val navigator = scrollNavigators[section]
        if (navigator != null) {
            val scrolledIdx = runCatching { navigator(resolvedKey, resolvedContent, resolvedIndex) }.getOrNull()
            if (scrolledIdx != null) {
                repeat(2) { withFrameNanos { } }
                if (userNavigationEpoch() != expectedEpoch) {
                    return recordRestore("$section:$resolvedKey", FocusRestoreResult.CANCELED_BY_USER)
                }
                if (resolvedKey.isNotBlank()) {
                    val afterDirect = requesters.lookup(section, resolvedKey)
                    if (afterDirect != null && afterDirect.visible && afterDirect.enabled && tryRequestEntry(section, afterDirect)) {
                        return recordRestore("$section:$resolvedKey", FocusRestoreResult.OK)
                    }
                }
                if (resolvedContent.isNotBlank()) {
                    val afterContent = requesters.findByContentId(section, resolvedContent)
                    if (afterContent != null && tryRequestEntry(section, afterContent)) {
                        return recordRestore("$section:${afterContent.key}", FocusRestoreResult.OK)
                    }
                }
            }
        }

        if (!fallbackToNearest) return recordRestore("$section:$resolvedKey", FocusRestoreResult.MISSING_REQUESTER)
        val fallback = requesters.resolveNearestCandidate(
            section = section,
            preferredKey = resolvedKey,
            preferredContentId = resolvedContent,
            preferredIndex = resolvedIndex
        ) ?: return recordRestore("$section:$resolvedKey", FocusRestoreResult.MISSING_REQUESTER)
        return if (tryRequestEntry(section, fallback)) {
            recordRestore("$section:${fallback.key}", FocusRestoreResult.FALLBACK_NEAREST)
        } else {
            recordRestore("$section:$resolvedKey", FocusRestoreResult.MISSING_REQUESTER)
        }
    }

    private fun recordRestore(target: String, result: FocusRestoreResult): FocusRestoreResult {
        if (debugOverlayEnabled.value) {
            lastRestoreTarget.value = target
            lastRestoreResult.value = result.label
        }
        return result
    }

    @Synchronized
    fun rememberItem(section: String, key: String, index: Int = -1, contentId: String = "", visible: Boolean = true) {
        val prev = memory.lastKey(section)
        val prevLabel = lastFocusedLabel.value
        memory.remember(section, key, index, contentId)
        val entry = "$section:$key"
        activeFocusComposite = entry
        val now = SystemClock.elapsedRealtime()
        if (entry != prevLabel) {
            previousFocusedLabel.value = prevLabel
            if (lastFocusChangedAt > 0L) lastTransitionMs.longValue = (now - lastFocusChangedAt).coerceAtLeast(0L)
            lastFocusChangedAt = now
        }
        lastFocusedLabel.value = entry
        if (debugOverlayEnabled.value) lastVisibleState.value = visible
        if (prev != key) {
            val max = HayalImageCache.currentBudget.maxFocusTransitions
            while (transitions.size >= max) transitions.removeFirst()
            transitions.addLast(entry)
            revision.intValue++
        }
    }

    fun recordKeyEvent(source: String, keyCode: Int, directionLabel: String? = null) {
        if (directionLabel != null && (directionLabel.contains("Yukarı") || directionLabel.contains("Aşağı") ||
                directionLabel.contains("Sağ") || directionLabel.contains("Sol") ||
                directionLabel.startsWith("dpad_") || directionLabel == "up" || directionLabel == "down" ||
                directionLabel == "left" || directionLabel == "right")
        ) {
            markUserNavigation()
        }
        if (!debugOverlayEnabled.value) return
        lastCommandSource.value = source
        lastKeyCode.intValue = keyCode
        if (!directionLabel.isNullOrBlank()) lastDirectionKey.value = directionLabel
    }

    fun recordScroll(section: String, index: Int, offset: Int) {
        memory.rememberScroll(section, index, offset)
        if (debugOverlayEnabled.value) {
            lastScrollSummary.value = "$section #$index (${offset}px)"
        }
    }

    fun recordBlockedDuplicate() {
        blockedDuplicateCount.intValue++
    }

    fun restoreOrNearest(section: String, validKeys: List<String>): String? =
        memory.resolveRestoreKey(section, validKeys)

    @Synchronized
    fun recentTransitions(): List<String> = transitions.toList().asReversed()

    fun shouldAcceptKey(signature: String, windowMs: Long = 80L): Boolean {
        val accepted = keyDeduplicator.shouldAccept(signature, SystemClock.elapsedRealtime(), windowMs)
        if (!accepted) recordBlockedDuplicate()
        return accepted
    }
}

/** Kayıtlı ve kaldırıldığında otomatik temizlenen FocusRequester oluşturur. */
@Composable
internal fun rememberHayalFocusRequester(
    section: String,
    key: String,
    contentId: String = "",
    index: Int = -1,
    visible: Boolean = true,
    enabled: Boolean = true,
    isFocusedProvider: (() -> Boolean)? = null
): FocusRequester {
    val requester = remember(section, key) { FocusRequester() }
    val latestIsFocused by rememberUpdatedState(isFocusedProvider)
    val wrapperProvider = remember(section, key) {
        if (isFocusedProvider != null) ({ latestIsFocused?.invoke() ?: false }) else null
    }
    DisposableEffect(section, key, contentId, index, visible, enabled, requester) {
        HayalFocusHub.registerRequester(section, key, requester, contentId, index, visible, enabled, wrapperProvider)
        onDispose { HayalFocusHub.unregisterRequester(section, key, requester) }
    }
    return requester
}

/**
 * Her dialog için bağımsız LIFO odak yığını ve gerçek geri yükleme koruması.
 * - Açılışta opsiyonel ilk öğeye odaklanır.
 * - Kapanışta üstte başka modal yoksa açan bileşene geri döner (ekran dışıysa kaydırıp odaklar).
 * - Yaşam döngüsü sonlandığında veya kullanıcı yön tuşuna bastığında bekleyen geri yüklemeyi iptal eder.
 */
@Composable
internal fun HayalDialogFocusGuard(
    dialogId: String,
    firstFocusRequester: FocusRequester? = null
) {
    DisposableEffect(dialogId) {
        HayalFocusHub.cancelPendingRestore(dialogId)
        val rootBeforePush = HayalFocusHub.dialogStack.peekRootFallback()
        val frame = HayalFocusHub.pushDialog(dialogId)
        onDispose {
            val fallbackRoot = rootBeforePush ?: HayalFocusHub.dialogStack.peekRootFallback()
            val popped = HayalFocusHub.popDialogForRestore(dialogId)
            val closeEpoch = HayalFocusHub.userNavigationEpoch()
            if (popped != null && popped.openerSection.isNotBlank() && popped.openerKey.isNotBlank()) {
                HayalFocusHub.scheduleDialogRestore(
                    dialogId = dialogId,
                    frame = popped,
                    fallbackFrame = fallbackRoot,
                    closeEpoch = closeEpoch,
                    expectedDepthAfterPop = HayalFocusHub.dialogStack.depth()
                )
            } else if (popped == null && HayalFocusHub.dialogStack.depth() == 0 && frame.openerSection.isNotBlank() && frame.openerKey.isNotBlank()) {
                HayalFocusHub.scheduleDialogRestore(
                    dialogId = dialogId,
                    frame = frame,
                    fallbackFrame = fallbackRoot,
                    closeEpoch = closeEpoch,
                    expectedDepthAfterPop = 0
                )
            }
        }
    }
    if (firstFocusRequester != null) {
        LaunchedEffect(dialogId, firstFocusRequester) {
            val epoch = HayalFocusHub.userNavigationEpoch()
            delay(80L)
            if (HayalFocusHub.userNavigationEpoch() == epoch) {
                firstFocusRequester.safeRequest()
            }
        }
    }
}

/**
 * ScrollAnchor destekli LazyListState:
 * - Bölüm/kategori kimliği değiştiğinde yeni bölümün kayıtlı konumunu gerçekten geri yükler.
 * - Ekran dışı hedef öğeler için indeks çözümleme ve otomatik kaydırma navigatörü kaydeder.
 */
@Composable
internal fun rememberHayalLazyListState(
    section: String,
    itemCount: Int = -1,
    itemIds: List<String> = emptyList()
): LazyListState {
    val initialAnchor = remember { HayalFocusHub.memory.restoreScroll(section, itemCount) }
    val state = rememberLazyListState(initialAnchor.index, initialAnchor.offset)
    val latestItemIds by rememberUpdatedState(itemIds)
    val latestItemCount by rememberUpdatedState(itemCount)
    val lastRestoredSection = remember(state) { arrayOf(section) }

    DisposableEffect(section, state) {
        val navigator: SectionScrollNavigator = { targetKey, targetContentId, targetIndex ->
            val ids = latestItemIds
            val count = if (latestItemCount >= 0) latestItemCount else ids.size
            val idx = when {
                targetContentId.isNotBlank() && ids.isNotEmpty() -> ids.indexOf(targetContentId)
                targetKey.contains(':') && ids.isNotEmpty() -> ids.indexOf(targetKey.substringAfterLast(':'))
                else -> -1
            }.let { found ->
                when {
                    found >= 0 -> found
                    targetIndex >= 0 && count > 0 -> targetIndex.coerceIn(0, count - 1)
                    else -> -1
                }
            }
            if (idx >= 0) {
                state.scrollToItem(idx, 0)
                idx
            } else null
        }
        HayalFocusHub.registerScrollNavigator(section, navigator)
        onDispose { HayalFocusHub.unregisterScrollNavigator(section, navigator) }
    }

    LaunchedEffect(section, state) {
        if (lastRestoredSection[0] != section) {
            val targetAnchor = HayalFocusHub.memory.restoreScroll(section, latestItemCount)
            state.scrollToItem(targetAnchor.index, targetAnchor.offset)
            lastRestoredSection[0] = section
        }
        snapshotFlow { state.isScrollInProgress to (state.firstVisibleItemIndex to state.firstVisibleItemScrollOffset) }
            .filter { !it.first }
            .distinctUntilChanged()
            .collect { (_, pos) ->
                HayalFocusHub.recordScroll(section, pos.first, pos.second)
            }
    }
    return state
}

/**
 * ScrollAnchor destekli LazyGridState:
 * - Bölüm kimliği değiştiğinde yeni bölümün ızgara kaydırma konumunu gerçekten geri yükler.
 * - Ekran dışı hedef öğeler için otomatik kaydırma navigatörü kaydeder.
 */
@Composable
internal fun rememberHayalLazyGridState(
    section: String,
    itemCount: Int = -1,
    itemIds: List<String> = emptyList()
): LazyGridState {
    val initialAnchor = remember { HayalFocusHub.memory.restoreScroll(section, itemCount) }
    val state = rememberLazyGridState(initialAnchor.index, initialAnchor.offset)
    val latestItemIds by rememberUpdatedState(itemIds)
    val latestItemCount by rememberUpdatedState(itemCount)
    val lastRestoredSection = remember(state) { arrayOf(section) }

    DisposableEffect(section, state) {
        val navigator: SectionScrollNavigator = { targetKey, targetContentId, targetIndex ->
            val ids = latestItemIds
            val count = if (latestItemCount >= 0) latestItemCount else ids.size
            val idx = when {
                targetContentId.isNotBlank() && ids.isNotEmpty() -> ids.indexOf(targetContentId)
                targetKey.contains(':') && ids.isNotEmpty() -> ids.indexOf(targetKey.substringAfterLast(':'))
                else -> -1
            }.let { found ->
                when {
                    found >= 0 -> found
                    targetIndex >= 0 && count > 0 -> targetIndex.coerceIn(0, count - 1)
                    else -> -1
                }
            }
            if (idx >= 0) {
                state.scrollToItem(idx, 0)
                idx
            } else null
        }
        HayalFocusHub.registerScrollNavigator(section, navigator)
        onDispose { HayalFocusHub.unregisterScrollNavigator(section, navigator) }
    }

    LaunchedEffect(section, state) {
        if (lastRestoredSection[0] != section) {
            val targetAnchor = HayalFocusHub.memory.restoreScroll(section, latestItemCount)
            state.scrollToItem(targetAnchor.index, targetAnchor.offset)
            lastRestoredSection[0] = section
        }
        snapshotFlow { state.isScrollInProgress to (state.firstVisibleItemIndex to state.firstVisibleItemScrollOffset) }
            .filter { !it.first }
            .distinctUntilChanged()
            .collect { (_, pos) ->
                HayalFocusHub.recordScroll(section, pos.first, pos.second)
            }
    }
    return state
}

/**
 * ScrollAnchor destekli klasik ScrollState:
 * bölüm kimliği değiştiğinde kayıtlı piksel konumuna gerçekten geri kaydırır.
 */
@Composable
internal fun rememberHayalScrollState(section: String): ScrollState {
    val savedOffset = remember { HayalFocusHub.memory.restoreScroll(section).offset }
    val state = rememberScrollState(savedOffset)
    val lastRestoredSection = remember(state) { arrayOf(section) }
    LaunchedEffect(section, state) {
        if (lastRestoredSection[0] != section) {
            val targetOffset = HayalFocusHub.memory.restoreScroll(section).offset
            state.scrollTo(targetOffset)
            lastRestoredSection[0] = section
        }
        snapshotFlow { state.isScrollInProgress to state.value }
            .filter { !it.first }
            .distinctUntilChanged()
            .collect { (_, pos) ->
                HayalFocusHub.recordScroll(section, 0, pos)
            }
    }
    return state
}

/**
 * FocusRequester bağlanmadan veya kaldırılan öğede çağrıldığında çökmez.
 * Opsiyonel doğrulayıcı verilirse odak gerçekten alınmadıkça false döner.
 */
internal fun FocusRequester.safeRequest(verifyFocus: (() -> Boolean)? = null): Boolean {
    val dispatched = runCatching {
        requestFocus()
        true
    }.getOrDefault(false)
    if (!dispatched) return false
    return verifyFocus?.invoke() ?: true
}

/** Merkezi odak hafızasına kayıt bırakan yardımcı Modifier. */
internal fun Modifier.hayalRememberFocus(
    section: String,
    key: String,
    index: Int = -1,
    contentId: String = ""
): Modifier = onFocusChanged {
    if (it.isFocused) {
        HayalFocusHub.rememberItem(section, key, index, contentId)
    } else {
        HayalFocusHub.reportFocusLost(section, key)
    }
}

/**
 * Merkezi ses odağı koordinatörü (API 26+ AudioFocusRequest).
 * HayPlayer, HayBook TTS ve ezan/önizleme servislerinin aynı anda çakışmasını önler.
 */
internal object HayalAudioFocusCoordinator {
    enum class Owner { PLAYER, RADIO_MINI, MULTIVIEW, HAYBOOK_TTS, HAYBOOK_AUDIO, QURAN_AUDIO, ADHAN, PREVIEW, HAYCAST }

    private var focusGeneration = 0L
    private var activeOwner: Owner? = null
    private var activeRequest: AudioFocusRequest? = null
    private var activePauseCallback: (() -> Unit)? = null
    private var activeDuckCallback: ((Float) -> Unit)? = null
    private var audioManager: AudioManager? = null

    @Synchronized
    fun request(
        context: Context,
        owner: Owner,
        transient: Boolean = false,
        onPause: () -> Unit,
        onDuck: (Float) -> Unit = {}
    ): Boolean {
        val am = context.applicationContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return false
        if (activeOwner != null) {
            if (activeOwner != owner) runCatching { activePauseCallback?.invoke() }
            abandonInternal(am)
        }
        val usage = when (owner) {
            Owner.HAYBOOK_TTS -> AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY
            Owner.ADHAN -> AudioAttributes.USAGE_ALARM
            else -> AudioAttributes.USAGE_MEDIA
        }
        val contentType = when (owner) {
            Owner.HAYBOOK_TTS -> AudioAttributes.CONTENT_TYPE_SPEECH
            else -> AudioAttributes.CONTENT_TYPE_MUSIC
        }
        val focusGain = if (transient) AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK else AudioManager.AUDIOFOCUS_GAIN
        val generation = ++focusGeneration
        val listener = AudioManager.OnAudioFocusChangeListener { change ->
            synchronized(this) {
                // Abandoned requests can still deliver queued callbacks. Never let an old
                // owner pause or duck the newly selected player.
                if (generation == focusGeneration && activeOwner == owner) {
                    when (change) {
                        AudioManager.AUDIOFOCUS_LOSS -> {
                            val pause = activePauseCallback
                            abandonInternal(am)
                            pause?.invoke()
                        }
                        AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> activePauseCallback?.invoke()
                        AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> activeDuckCallback?.invoke(0.25f)
                        AudioManager.AUDIOFOCUS_GAIN -> activeDuckCallback?.invoke(1.0f)
                    }
                }
            }
        }
        val req = AudioFocusRequest.Builder(focusGain)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(usage)
                    .setContentType(contentType)
                    .build()
            )
            .setOnAudioFocusChangeListener(listener)
            .setWillPauseWhenDucked(owner == Owner.HAYBOOK_TTS)
            .build()
        val granted = runCatching { am.requestAudioFocus(req) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED }.getOrDefault(false)
        if (granted) {
            audioManager = am
            activeOwner = owner
            activeRequest = req
            activePauseCallback = onPause
            activeDuckCallback = onDuck
        }
        return granted
    }

    @Synchronized
    fun release(owner: Owner) {
        if (activeOwner != owner) return
        audioManager?.let { abandonInternal(it) }
    }

    @Synchronized
    fun currentOwner(): Owner? = activeOwner

    private fun abandonInternal(am: AudioManager) {
        ++focusGeneration
        activeRequest?.let { runCatching { am.abandonAudioFocusRequest(it) } }
        activeOwner = null
        activeRequest = null
        activePauseCallback = null
        activeDuckCallback = null
    }
}

enum class TaskKind(val staleAfterMs: Long, val maxRetries: Int, val label: String) {
    REFRESH(10L * 60_000L, 2, "Yenileme"),
    BACKUP(20L * 60_000L, 3, "Yedekleme"),
    UPDATE(15L * 60_000L, 2, "Güncelleme"),
    DOWNLOAD(60L * 60_000L, 3, "İndirme"),
    RECORDING(Long.MAX_VALUE / 4L, 0, "Kayıt"),
    CLEANUP(5L * 60_000L, 1, "Temizlik")
}

data class ActiveTaskInfo(
    val taskId: String,
    val kind: TaskKind,
    val startedAtMs: Long,
    val cancelAction: (() -> Unit)? = null
)

/**
 * Merkezi arka plan görev koordinatörü: görev türüne göre eşzamanlılık ve bayat kilit süresi uygular.
 * Aktif kayıt (RECORDING) görevleri 15 dakikalık bayat kilit nedeniyle asla düşürülmez.
 */
object HayalBackgroundTasks {
    const val DEFAULT_STALE_AFTER_MS = 15L * 60_000L
    private val running = ConcurrentHashMap<String, ActiveTaskInfo>()
    private val initialized = AtomicBoolean(false)

    fun tryStart(
        taskId: String,
        nowMs: Long = System.currentTimeMillis(),
        staleAfterMs: Long = DEFAULT_STALE_AFTER_MS
    ): Boolean = tryStart(taskId, TaskKind.REFRESH, nowMs, staleAfterMs, null)

    fun tryStart(
        taskId: String,
        kind: TaskKind,
        nowMs: Long = System.currentTimeMillis(),
        staleAfterMs: Long = kind.staleAfterMs,
        onCancel: (() -> Unit)? = null
    ): Boolean {
        initialized.set(true)
        val existing = running[taskId]
        val effectiveStale = if (existing?.kind == TaskKind.RECORDING) TaskKind.RECORDING.staleAfterMs else staleAfterMs
        if (existing != null && nowMs - existing.startedAtMs >= effectiveStale) {
            running.remove(taskId, existing)
        }
        return running.putIfAbsent(taskId, ActiveTaskInfo(taskId, kind, nowMs, onCancel)) == null
    }

    fun finish(taskId: String) {
        running.remove(taskId)
    }

    fun cancel(taskId: String): Boolean {
        val removed = running.remove(taskId) ?: return false
        runCatching { removed.cancelAction?.invoke() }
        return true
    }

    fun isRunning(taskId: String): Boolean = running.containsKey(taskId)

    fun isStale(
        taskId: String,
        nowMs: Long = System.currentTimeMillis(),
        staleAfterMs: Long = DEFAULT_STALE_AFTER_MS
    ): Boolean {
        val entry = running[taskId] ?: return false
        if (entry.kind == TaskKind.RECORDING) return false
        val limit = if (staleAfterMs == DEFAULT_STALE_AFTER_MS) entry.kind.staleAfterMs else staleAfterMs
        return nowMs - entry.startedAtMs >= limit
    }

    fun activeTasks(): List<String> = running.keys.toList().sorted()

    fun activeTaskInfos(): List<ActiveTaskInfo> = running.values.sortedBy { it.taskId }

    fun clearAll() {
        running.clear()
    }
}

/**
 * Çökme döngüsü / Güvenli Başlangıç karar motoru (saf Kotlin, kullanıcı verisi silmez).
 */
object CrashLoopPolicy {
    const val MAX_CRASHES_IN_WINDOW = 3
    const val WINDOW_MS = 120_000L

    /** Android ApplicationExitInfo neden kodlarında yalnızca gerçek çökmeleri ayırır. */
    fun isRealCrashExitReason(reason: Int): Boolean = reason in setOf(4, 5, 6, 7)

    /** Güvenli modun kendi içinde tekrar çökme döngüsü açmasını engeller. */
    fun canEnterSafeMode(timestampsMs: List<Long>, nowMs: Long, alreadyInSafeMode: Boolean): Boolean =
        !alreadyInSafeMode && shouldEnterSafeMode(timestampsMs, nowMs)

    fun shouldEnterSafeMode(timestampsMs: List<Long>, nowMs: Long): Boolean {
        val recent = timestampsMs.filter { nowMs - it in 0L..WINDOW_MS }
        return recent.size >= MAX_CRASHES_IN_WINDOW
    }

    fun appendTimestamp(existingCsv: String, nowMs: Long, keepMax: Int = 6): List<Long> {
        val parsed = existingCsv.split(',')
            .mapNotNull { it.trim().toLongOrNull() }
            .filter { nowMs - it in 0L..(WINDOW_MS * 10L) }
        return (parsed + nowMs).takeLast(keepMax)
    }
}

/**
 * Gerçek Android API tabanlı dış entegrasyon ve bileşen yetenek özeti.
 * Yapılandırılmamış OAuth / Cast SDK için asla sahte bağlantı göstermez.
 */
data class ExternalIntegrationSnapshot(
    val playServicesInstalled: Boolean,
    val driveDirectOAuthConfigured: Boolean,
    val driveBackupSafEnabled: Boolean,
    val castSdkBundled: Boolean,
    val speechRecognitionAvailable: Boolean,
    val voskComponentInstalled: Boolean,
    val primaryAbi: String
)

internal fun readExternalIntegrations(context: Context): ExternalIntegrationSnapshot {
    val pm = context.packageManager
    val gmsInstalled = runCatching {
        pm.getPackageInfo("com.google.android.gms", 0)
        true
    }.getOrDefault(false)
    val speechAvailable = runCatching {
        SpeechRecognizer.isRecognitionAvailable(context)
    }.getOrDefault(false)
    val voskInstalled = runCatching {
        HayalComponents.isInstalled(context, HayalComponent.SPEECH)
    }.getOrDefault(false)
    val abi = Build.SUPPORTED_ABIS.firstOrNull().orEmpty().ifBlank { "bilinmiyor" }
    return ExternalIntegrationSnapshot(
        playServicesInstalled = gmsInstalled,
        driveDirectOAuthConfigured = BuildConfig.GOOGLE_DRIVE_OAUTH_CLIENT_ID.isNotBlank(),
        driveBackupSafEnabled = HayalCloudBackup.enabled(context),
        castSdkBundled = true,
        speechRecognitionAvailable = speechAvailable,
        voskComponentInstalled = voskInstalled,
        primaryAbi = abi
    )
}
