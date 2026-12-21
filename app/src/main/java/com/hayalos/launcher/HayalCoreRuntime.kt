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
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.onFocusChanged
import coil.Coil
import coil.ImageLoader
import coil.disk.DiskCache
import coil.memory.MemoryCache
import java.io.File
import java.util.ArrayDeque
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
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
    fun allowPreview(profile: PerfProfile, safeMode: Boolean = false): Boolean =
        !safeMode && profile != PerfProfile.LIGHT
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

    @Synchronized
    fun apply(context: Context, profile: PerfProfile, safeMode: Boolean = false): PerfBudget {
        val app = context.applicationContext
        val am = app.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val lowRam = am?.isLowRamDevice == true
        val budget = HayalPerformancePolicy.budgetFor(profile, lowRam, safeMode)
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
    val cardScale: Float
)

object DisplayScalePolicy {
    fun resolve(widthPx: Int, heightPx: Int, isTvDevice: Boolean): DisplayScaleSpec {
        val longEdge = maxOf(widthPx, heightPx)
        val shortEdge = minOf(widthPx, heightPx)
        return when {
            isTvDevice && (longEdge >= 3800 || shortEdge >= 2100) ->
                DisplayScaleSpec(ScreenScaleClass.TV_4K, 48, 28, 1.08f)
            isTvDevice && (longEdge >= 2500 || shortEdge >= 1400) ->
                DisplayScaleSpec(ScreenScaleClass.TV_1440P, 40, 24, 1.04f)
            isTvDevice && (longEdge >= 1900 || shortEdge >= 1000) ->
                DisplayScaleSpec(ScreenScaleClass.TV_1080P, 32, 20, 1.0f)
            isTvDevice ->
                DisplayScaleSpec(ScreenScaleClass.TV_720P, 24, 16, 0.92f)
            shortEdge >= 1200 ->
                DisplayScaleSpec(ScreenScaleClass.TABLET, 20, 14, 1.0f)
            else ->
                DisplayScaleSpec(ScreenScaleClass.PHONE_COMPACT, 12, 10, 0.94f)
        }
    }
}

internal val LocalDisplayScale = compositionLocalOf {
    DisplayScalePolicy.resolve(1920, 1080, isTvDevice = true)
}

/** Liste kaydırma konumu (LazyRow / LazyColumn / LazyGrid). */
data class ScrollAnchor(val index: Int = 0, val offset: Int = 0)

/**
 * Saf Kotlin odak hafızası ve kaydırma konumu deposu:
 * kaldırılan öğe için en yakın geçerli öğeye döner.
 */
class FocusMemoryStore {
    private val lastBySection = LinkedHashMap<String, String>()
    private val lastIndexBySection = LinkedHashMap<String, Int>()
    private val scrollBySection = LinkedHashMap<String, ScrollAnchor>()

    @Synchronized
    fun remember(section: String, key: String, index: Int = -1) {
        if (section.isBlank() || key.isBlank()) return
        lastBySection[section] = key
        if (index >= 0) lastIndexBySection[section] = index
    }

    @Synchronized
    fun lastKey(section: String): String? = lastBySection[section]

    @Synchronized
    fun resolveRestoreKey(section: String, validKeys: List<String>): String? {
        if (validKeys.isEmpty()) return null
        val savedKey = lastBySection[section]
        if (savedKey != null && savedKey in validKeys) return savedKey
        val savedIdx = lastIndexBySection[section] ?: 0
        return validKeys[savedIdx.coerceIn(0, validKeys.lastIndex)]
    }

    @Synchronized
    fun rememberScroll(section: String, index: Int, offset: Int) {
        if (section.isBlank() || index < 0) return
        scrollBySection[section] = ScrollAnchor(index.coerceAtLeast(0), offset.coerceAtLeast(0))
    }

    @Synchronized
    fun restoreScroll(section: String): ScrollAnchor = scrollBySection[section] ?: ScrollAnchor()

    @Synchronized
    fun clearSection(section: String) {
        lastBySection.remove(section)
        lastIndexBySection.remove(section)
        scrollBySection.remove(section)
    }

    @Synchronized
    fun snapshot(): Map<String, String> = lastBySection.toMap()
}

/**
 * Yalnızca tek seferlik/modal/aç-kapa eylemlerini dedup eder.
 * Hızlı yön, ses, kanal, sarma ve rakam basışları ASLA bastırılmaz.
 */
fun isDiscreteDeduplicatedAction(action: String): Boolean = action in setOf(
    "menu", "home", "back", "recent", "settings", "apps", "search",
    "quick_settings", "favorite_toggle", "play_pause", "mute",
    "open_haytv", "open_hayapps", "open_haygame", "open_hayfeed", "open_haybook"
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

/**
 * HayalOS merkezi odak hafızası, güvenli FocusRequester ve geliştirici teşhis halkası.
 */
internal object HayalFocusHub {
    val memory = FocusMemoryStore()
    val keyDeduplicator = FocusKeyDeduplicator(defaultWindowMs = 80L)
    val debugOverlayEnabled = mutableStateOf(false)
    val lastFocusedLabel = mutableStateOf("Yok")
    val previousFocusedLabel = mutableStateOf("Yok")
    val lastDirectionKey = mutableStateOf("-")
    val lastCommandSource = mutableStateOf("-")
    val lastKeyCode = mutableIntStateOf(0)
    val lastTransitionMs = mutableLongStateOf(0L)
    val blockedDuplicateCount = mutableIntStateOf(0)
    val revision = mutableIntStateOf(0)
    private var lastFocusChangedAt = 0L
    private val transitions = ArrayDeque<String>(32)

    @Synchronized
    fun rememberItem(section: String, key: String, index: Int = -1) {
        val prev = memory.lastKey(section)
        val prevLabel = lastFocusedLabel.value
        memory.remember(section, key, index)
        val entry = "$section:$key"
        val now = SystemClock.elapsedRealtime()
        if (entry != prevLabel) {
            previousFocusedLabel.value = prevLabel
            if (lastFocusChangedAt > 0L) lastTransitionMs.longValue = (now - lastFocusChangedAt).coerceAtLeast(0L)
            lastFocusChangedAt = now
        }
        lastFocusedLabel.value = entry
        if (prev != key) {
            val max = HayalImageCache.currentBudget.maxFocusTransitions
            while (transitions.size >= max) transitions.removeFirst()
            transitions.addLast(entry)
            revision.intValue++
        }
    }

    fun recordKeyEvent(source: String, keyCode: Int, directionLabel: String? = null) {
        if (!debugOverlayEnabled.value) return
        lastCommandSource.value = source
        lastKeyCode.intValue = keyCode
        if (!directionLabel.isNullOrBlank()) lastDirectionKey.value = directionLabel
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

/** FocusRequester bağlanmadan veya kaldırılan öğede çağrıldığında çökmez. */
internal fun FocusRequester.safeRequest(): Boolean = runCatching {
    requestFocus()
    true
}.getOrDefault(false)

/** Merkezi odak hafızasına kayıt bırakan yardımcı Modifier. */
internal fun Modifier.hayalRememberFocus(section: String, key: String, index: Int = -1): Modifier =
    onFocusChanged { if (it.isFocused) HayalFocusHub.rememberItem(section, key, index) }

/**
 * Merkezi ses odağı koordinatörü (API 26+ AudioFocusRequest).
 * HayPlayer, HayBook TTS ve ezan/önizleme servislerinin aynı anda çakışmasını önler.
 */
internal object HayalAudioFocusCoordinator {
    enum class Owner { PLAYER, HAYBOOK_TTS, ADHAN, PREVIEW }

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
        if (activeOwner != null && activeOwner != owner) {
            runCatching { activePauseCallback?.invoke() }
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
        val listener = AudioManager.OnAudioFocusChangeListener { change ->
            when (change) {
                AudioManager.AUDIOFOCUS_LOSS, AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> onPause()
                AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> onDuck(0.25f)
                AudioManager.AUDIOFOCUS_GAIN -> onDuck(1.0f)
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
        activeRequest?.let { runCatching { am.abandonAudioFocusRequest(it) } }
        activeOwner = null
        activeRequest = null
        activePauseCallback = null
        activeDuckCallback = null
    }
}

/**
 * Merkezi arka plan görev koordinatörü: aynı işin eş zamanlı çift başlatılmasını önler.
 */
object HayalBackgroundTasks {
    const val DEFAULT_STALE_AFTER_MS = 15L * 60_000L
    private val running = ConcurrentHashMap<String, Long>()
    private val initialized = AtomicBoolean(false)

    fun tryStart(
        taskId: String,
        nowMs: Long = System.currentTimeMillis(),
        staleAfterMs: Long = DEFAULT_STALE_AFTER_MS
    ): Boolean {
        initialized.set(true)
        val existing = running[taskId]
        if (existing != null && nowMs - existing >= staleAfterMs) {
            running.remove(taskId, existing)
        }
        return running.putIfAbsent(taskId, nowMs) == null
    }

    fun finish(taskId: String) {
        running.remove(taskId)
    }

    fun cancel(taskId: String) {
        running.remove(taskId)
    }

    fun isRunning(taskId: String): Boolean = running.containsKey(taskId)

    fun isStale(
        taskId: String,
        nowMs: Long = System.currentTimeMillis(),
        staleAfterMs: Long = DEFAULT_STALE_AFTER_MS
    ): Boolean {
        val started = running[taskId] ?: return false
        return nowMs - started >= staleAfterMs
    }

    fun activeTasks(): List<String> = running.keys.toList().sorted()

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
        driveDirectOAuthConfigured = false, // Google Cloud OAuth istemci kimliği projede tanımlı değil.
        driveBackupSafEnabled = HayalCloudBackup.enabled(context),
        castSdkBundled = false, // Resmi Cast SDK + Receiver App ID bu yapıda gömülü değil; HayCast kullanılıyor.
        speechRecognitionAvailable = speechAvailable,
        voskComponentInstalled = voskInstalled,
        primaryAbi = abi
    )
}
