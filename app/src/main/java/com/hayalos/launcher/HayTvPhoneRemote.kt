package com.hayalos.launcher

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.graphics.Bitmap
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.MultiFormatWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import com.hayalos.launcher.service.HayalRemoteAccessibilityService
import fi.iki.elonen.NanoHTTPD
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.net.Inet4Address
import java.net.NetworkInterface
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.Collections
import java.util.UUID
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

/**
 * Short-lived, token-protected phone remote on the local network.
 * The server is started only after the user explicitly opens the pairing dialog.
 */
internal data class HayCastRemoteItem(val sourceId: String, val id: String, val title: String, val kind: String, val group: String)
internal data class HayCastPairingRequest(val id: String, val deviceName: String)
internal data class HayCastPairedDevice(val id: String, val deviceName: String, val scopes: Set<String>, val connectedAt: Long, val isRelay: Boolean)

internal object HayTvPhoneRemote {
    private val mutableCommands = MutableSharedFlow<String>(extraBufferCapacity = 32)
    val commands = mutableCommands.asSharedFlow()
    private val mutablePlayerCommands = MutableSharedFlow<String>(extraBufferCapacity = 32)
    val playerCommands = mutablePlayerCommands.asSharedFlow()
    internal fun forwardPlayerCommand(action: String): Boolean =
        mutablePlayerCommands.subscriptionCount.value > 0 && mutablePlayerCommands.tryEmit(action)
    private val mutableAppLaunchRequests = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val appLaunchRequests = mutableAppLaunchRequests.asSharedFlow()
    private val mutableCastRequests = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val castRequests = mutableCastRequests.asSharedFlow()
    private val mutableTextRequests = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val textRequests = mutableTextRequests.asSharedFlow()
    private val mutableContentRequests = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val contentRequests = mutableContentRequests.asSharedFlow()
    private val mutableScreenCaptureRequests = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val screenCaptureRequests = mutableScreenCaptureRequests.asSharedFlow()
    private val mutablePairingRequests = MutableSharedFlow<HayCastPairingRequest>(extraBufferCapacity = 8)
    private val mutableRelaySignals = MutableSharedFlow<JSONObject>(extraBufferCapacity = 128)
    val relaySignals = mutableRelaySignals.asSharedFlow()

    fun publishRelaySignal(message: JSONObject) {
        val phoneHash = message.optString("phoneHash")
        val kind = message.optString("kind")
        val signal = message.optJSONObject("signal") ?: return
        if (!phoneHash.matches(Regex("[a-f0-9]{64}")) || kind !in setOf("offer", "answer", "ice")) return
        mutableRelaySignals.tryEmit(JSONObject().put("phoneHash", phoneHash).put("kind", kind).put("signal", signal))
    }
    val pairingRequests = mutablePairingRequests.asSharedFlow()
    private val mutableTapRequests = MutableSharedFlow<String>(extraBufferCapacity = 8)
    private val mutablePowerRequests = MutableSharedFlow<Unit>(extraBufferCapacity = 2)
    val tapRequests = mutableTapRequests.asSharedFlow()
    val powerRequests = mutablePowerRequests.asSharedFlow()
    private val mutableSwipeRequests = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val swipeRequests = mutableSwipeRequests.asSharedFlow()
    @Volatile private var screenSnapshot: ByteArray? = null
    @Volatile private var screenCaptureLatch: CountDownLatch? = null
    @Volatile private var screenError: String = ""
    @Volatile private var contentCatalog: List<HayCastRemoteItem> = emptyList()
    private const val CONTENT_PREFS = "haycast_remote_content_catalog"
    private const val CONTENT_KEY = "items_v1"
    @Volatile private var transferStore: HayCastFileTransferStore? = null

    @Volatile private var server: NanoHTTPD? = null
    @Volatile private var serverHostAddress: String = ""
    @Volatile private var activeConnectionUrl: String = ""
    @Volatile private var relayStartGeneration: Long = 0L
    @Volatile private var relayEnabled: Boolean = false
    @Volatile private var relayStatusText: String = "İnternet rölesi başlatılmadı."
    @Volatile private var accessToken: String = ""
    @Volatile private var sessionExpiresAt: Long = 0L
    @Volatile private var pairingPin: String = ""
    @Volatile private var pinFailures = 0
    fun currentPairingPin(): String = if(System.currentTimeMillis() <= sessionExpiresAt && pinFailures < 8) pairingPin else ""
    private data class BrowserDeviceSession(val id: String, val deviceName: String, val cookie: String, val createdAt: Long, val isRelay: Boolean = false, @field:Volatile var approved: Boolean = false, @field:Volatile var scopes: Set<String> = emptySet(), @field:Volatile var relayTokenHash: String? = null, @field:Volatile var processing: Boolean = false, var lastRemoteCommandAt: Long = -1000L) {
        // Independent from the authentication cookie. Never forward local SDP to the relay.
        val liveId by lazy { "10ca1000" + java.util.UUID.randomUUID().toString().replace("-", "") +
            java.util.UUID.randomUUID().toString().replace("-", "").take(24) }
        val signals = java.util.concurrent.ArrayBlockingQueue<JSONObject>(128)
        fun closeLive() {
            if (isRelay) return
            signals.clear()
            publishRelaySignal(JSONObject().put("phoneHash", liveId).put("kind", "ice")
                .put("signal", JSONObject().put("type", "viewer_disconnected")))
        }
    }

    fun localLive(id: String) = id.startsWith("10ca1000")

    fun sendLocal(id: String, kind: String, signal: JSONObject): Boolean {
        val device = deviceSessions.values.firstOrNull {
            !it.isRelay && it.approved && SCOPE_SCREEN in it.scopes && it.liveId == id
        } ?: return false
        return device.signals.offer(JSONObject().put("kind", kind).put("signal", signal))
    }
    private val deviceSessions = java.util.concurrent.ConcurrentHashMap<String, BrowserDeviceSession>()
    @Volatile private var lastCommandAt: Long = 0L
    private data class HayCastPlayerStatus(val title: String = "", val kind: String = "", val program: String = "", val playing: Boolean = false, val volumePercent: Int = 100, val muted: Boolean = false, val controlsLocked: Boolean = false)
    private data class HayCastLauncherStatus(val page: String = "home", val themeId: String = "", val playerEnabled: Boolean = true, val bookEnabled: Boolean = true)
    @Volatile private var playerStatus = HayCastPlayerStatus()
    @Volatile private var launcherStatus = HayCastLauncherStatus()
    @Volatile private var focusedElement: String = ""
    private const val SESSION_TTL_MS = 10 * 60 * 1000L
    private const val PENDING_SESSION_TTL_MS = 2 * 60 * 1000L
    private const val MAX_BROWSER_SESSIONS = 8
    private const val MAX_REQUEST_BODY_BYTES = 800 * 1024L
    private const val MAX_TRANSFER_CHUNK_BYTES = 512 * 1024

    @Synchronized
    fun configureTransferStore(cacheDirectory: File) {
        val root = File(cacheDirectory, "haycast-transfers")
        if (transferStore == null) transferStore = HayCastFileTransferStore(root)
    }

    @Synchronized
    fun receivedMediaFiles(): List<File> = transferStore?.completedFiles().orEmpty().filter {
        it.extension.lowercase() in setOf("mp4","m4v","mkv","webm","mov","avi","ts","mpeg","mpg","mp3","m4a","aac","ogg","opus","wav","flac","jpg","jpeg","png","webp","gif","bmp")
    }

    fun transferFiles(): List<File> = transferStore?.completedFiles().orEmpty()

    fun hasLiveScreenScope(phoneHash: String): Boolean = phoneHash.isNotBlank() && deviceSessions.values.any {
        it.approved && SCOPE_SCREEN in it.scopes &&
            (if (it.isRelay) it.relayTokenHash == phoneHash else it.liveId == phoneHash &&
                System.currentTimeMillis() - it.createdAt < 24L * 60 * 60 * 1000)
    }

    private fun transferOwner(device: BrowserDeviceSession?): String =
        if (device?.approved == true && SCOPE_MEDIA in device.scopes) {
            if (device.isRelay) device.relayTokenHash.orEmpty() else device.id
        } else ""

    private fun transferOwner(session: NanoHTTPD.IHTTPSession): String = transferOwner(browserDeviceSession(session))

    fun shareFileWithPhone(deviceId: String, name: String, mime: String, size: Long,
                           source: java.io.InputStream, progress: (Long, Long) -> Unit): File {
        val device = deviceSessions[deviceId]
        val owner = transferOwner(device)
        require(owner.isNotBlank()) { "Hedef cihazda Medya izni gerekli." }
        val store = transferStore ?: error("HayCast bağlantısı önce açılmalıdır.")
        val item = store.begin(name, mime, size, owner = owner, outgoing = true)
        try {
            var offset = 0L
            val buffer = ByteArray(256 * 1024)
            while (true) {
                require(transferOwner(deviceSessions[deviceId]) == owner) { "Cihazın aktarım izni kaldırıldı." }
                progress(offset, size)
                val count = source.read(buffer)
                if (count < 0) break
                if (count == 0) continue
                offset = store.append(item.id, offset, buffer.copyOf(count)).receivedBytes
            }
            progress(offset, size)
            return store.complete(item.id)
        } catch (error: Throwable) {
            store.cancel(item.id)
            throw error
        }
    }

    fun shareLinkWithPhone(deviceId: String, raw: String): File {
        val url = java.net.URI(raw.trim())
        require(url.scheme.equals("https", true) || url.scheme.equals("http", true)) { "Yalnızca HTTP(S) bağlantıları paylaşılabilir." }
        require(url.host != null && url.userInfo == null && raw.length <= 2048) { "Geçersiz bağlantı." }
        val bytes = url.toASCIIString().toByteArray(Charsets.UTF_8)
        return bytes.inputStream().use { shareFileWithPhone(deviceId, "baglanti.url", "text/plain", bytes.size.toLong(), it) { _, _ -> } }
    }

    @Synchronized
    fun publishGeneratedMedia(file: File): File? =
        runCatching { transferStore?.importGeneratedFile(file) }.getOrNull()


    @Synchronized
    fun deleteReceivedMediaFile(fileName: String): Boolean =
        transferStore?.deleteCompletedFile(fileName) ?: false

    fun currentConnectionUrl(): String = activeConnectionUrl

    fun relayStatus(): String = relayStatusText

    fun currentBleConnectionUrl(): String = HayCastRelayClient.currentPairingUrl()

    @Synchronized
    fun start(context: Context? = null): Pair<String, String> {
        require(context==null||HayalSections.enabled(context,"cast")){"HayCast Ayarlar bölümünden kapatılmış."}
        stop()
        context?.applicationContext?.let { app ->
            configureTransferStore(app.getExternalFilesDir(android.os.Environment.DIRECTORY_DOWNLOADS) ?: app.cacheDir)
            restoreContentCatalog(app)
        }
        val bytes = ByteArray(24).also { SecureRandom().nextBytes(it) }
        accessToken = bytes.joinToString("") { "%02x".format(it) }
        deviceSessions.values.forEach { it.closeLive() }
        deviceSessions.clear()
        val token = accessToken
        sessionExpiresAt = System.currentTimeMillis() + SESSION_TTL_MS
        pairingPin = SecureRandom().nextInt(100_000_000).toString().padStart(8, '0')
        pinFailures = 0
        val instance = object : NanoHTTPD("0.0.0.0", 0) {
            override fun serve(session: IHTTPSession): Response {
                val path = session.uri ?: "/"
                pruneBrowserSessions()
                if (session.method == Method.POST) {
                    // NanoHTTPD parseBody buffers request data; require a declared bounded length
                    // so chunked/unknown-length bodies cannot bypass the limit.
                    val requestBytes = session.headers["content-length"]?.toLongOrNull()
                    if (requestBytes == null) {
                        return newFixedLengthResponse(
                            Response.Status.LENGTH_REQUIRED,
                            "application/json",
                            JSONObject().put("ok", false).put("error", "POST isteğinde Content-Length zorunludur.").toString()
                        )
                    }
                    if (requestBytes <= 0L) {
                        return newFixedLengthResponse(
                            Response.Status.BAD_REQUEST,
                            "application/json",
                            JSONObject().put("ok", false).put("error", "İstek gövdesi boş veya geçersiz.").toString()
                        )
                    }
                    if (requestBytes > MAX_REQUEST_BODY_BYTES) {
                        return newFixedLengthResponse(
                            Response.Status.PAYLOAD_TOO_LARGE,
                            "application/json",
                            JSONObject().put("ok", false).put("error", "İstek boyutu sınırı aşıldı.").toString()
                        )
                    }
                }
                return when {
                    path == "/pair" && session.method == Method.GET -> {
                        if (!isExpectedHost(session)) newFixedLengthResponse(Response.Status.FORBIDDEN, "text/plain", "Geçersiz bağlantı.")
                        else newFixedLengthResponse(Response.Status.OK, "text/html; charset=utf-8", pinPairingPage()).apply {
                            addHeader("Cache-Control", "no-store")
                            addHeader("Referrer-Policy", "no-referrer")
                            addHeader("X-Frame-Options", "DENY")
                            addHeader("Content-Security-Policy", "default-src 'none'; style-src 'unsafe-inline'; script-src 'unsafe-inline'; connect-src 'self'; frame-ancestors 'none'; base-uri 'none'")
                        }
                    }
                    path == "/pair" && session.method == Method.POST -> {
                        if (!isExpectedHost(session) || !isSameOrigin(session) || (session.headers["content-length"]?.toLongOrNull() ?: 0L) !in 1L..512L) newFixedLengthResponse(Response.Status.FORBIDDEN, "application/json", "{\"ok\":false}")
                        else try {
                            val fields=HashMap<String,String>();session.parseBody(fields)
                            val input = JSONObject(fields["postData"].orEmpty())
                            val qr = input.optString("qr")
                            val accepted = if (qr.isNotBlank()) isPairingTokenValid(accessToken, qr, sessionExpiresAt, System.currentTimeMillis()) else verifyPairingPin(input.optString("pin"))
                            if (!accepted) newFixedLengthResponse(Response.Status.FORBIDDEN, "application/json", JSONObject().put("ok", false).put("error", "Eşleştirme kodu yanlış, kilitli veya süresi doldu. TV ekranını kontrol edin.").toString())
                            else {
                                val device = getOrCreateLocalDevice(session, token)
                                if (device == null) newFixedLengthResponse(Response.Status.SERVICE_UNAVAILABLE, "application/json", JSONObject().put("ok", false).put("error", "TV cihaz sınırına ulaşıldı.").toString())
                                else newFixedLengthResponse(Response.Status.OK, "application/json", JSONObject().put("ok", true).put("path", "/haycast/?pair=1").toString()).apply {
                                    addHeader("Set-Cookie", localCookie(device.cookie))
                                    addHeader("Cache-Control", "no-store")
                                    addHeader("Referrer-Policy", "no-referrer")
                                }
                            }
                        }catch(_:Exception){newFixedLengthResponse(Response.Status.BAD_REQUEST,"application/json","{\"ok\":false}")}
                    }
                    path == "/haycast" || path == "/haycast/" || path == "/haycast/index.html" ||
                        path == "/haycast/manifest.webmanifest" || path == "/haycast/sw.js" || path == "/haycast/icon.svg" -> {
                        // Static shell contains no device data. Pending sessions must load the same PWA to request approval.
                        if (!isExpectedHost(session) || session.method != Method.GET) {
                            newFixedLengthResponse(Response.Status.FORBIDDEN, "text/plain; charset=utf-8", "HayCast PWA için önce TV ile eşleşin ve izin verin.")
                        } else {
                            val assetName = when (path) {
                                "/haycast/manifest.webmanifest" -> "haycast/manifest.webmanifest"
                                "/haycast/sw.js" -> "haycast/sw.js"
                                "/haycast/icon.svg" -> "haycast/icon.svg"
                                else -> "haycast/index.html"
                            }
                            val mime = when {
                                assetName.endsWith(".webmanifest") -> "application/manifest+json; charset=utf-8"
                                assetName.endsWith(".js") -> "application/javascript; charset=utf-8"
                                assetName.endsWith(".svg") -> "image/svg+xml"
                                else -> "text/html; charset=utf-8"
                            }
                            val stream = runCatching { context?.applicationContext?.assets?.open(assetName) }.getOrNull()
                            if (stream == null) {
                                newFixedLengthResponse(Response.Status.NOT_FOUND, "text/plain; charset=utf-8", "HayCast PWA dosyası bulunamadı.")
                            } else {
                                newChunkedResponse(Response.Status.OK, mime, stream).apply {
                                    addHeader("Cache-Control", "no-store")
                                    addHeader("Service-Worker-Allowed", "/haycast/")
                                    addHeader("Content-Security-Policy", "default-src 'self'; img-src 'self' data: blob:; style-src 'self' 'unsafe-inline'; script-src 'self' 'unsafe-inline'; connect-src 'self'; base-uri 'none'; frame-ancestors 'none'")
                                    addHeader("X-Content-Type-Options", "nosniff")
                                    addHeader("X-Frame-Options", "DENY")
                                    addHeader("Referrer-Policy", "no-referrer")
                                }
                            }
                        }
                    }
                    path == "/" || path == "/legacy" -> {
                        if (!isExpectedHost(session) || !isTokenValid(session)) {
                            newFixedLengthResponse(Response.Status.GONE, "text/plain; charset=utf-8", "Eşleştirme kodunun süresi doldu. TV ekranından yeni QR kod oluşturun.")
                        } else {
                            val device = getOrCreateLocalDevice(session, token) ?: return newFixedLengthResponse(
                                Response.Status.SERVICE_UNAVAILABLE, "text/plain; charset=utf-8",
                                "HayCast için izin verilen eşzamanlı telefon sayısına ulaşıldı."
                            )
                            // Legacy entry links retain pairing compatibility but always serve the shared PWA.
                            newFixedLengthResponse(Response.Status.REDIRECT, "text/plain; charset=utf-8", "HayCast tam ekran kumanda açılıyor.").apply {
                                addHeader("Location", "/haycast/?pair=1")
                                addHeader("Set-Cookie", localCookie(device.cookie))
                                addHeader("Cache-Control", "no-store")
                                addHeader("Referrer-Policy", "no-referrer")
                            }
                        }
                    }
                    path == "/installed-apps" && session.method == Method.GET -> {
                        if (!isExpectedHost(session) || !isAuthorized(session, SCOPE_APPS)) {
                            newFixedLengthResponse(Response.Status.FORBIDDEN, "application/json", "{\"ok\":false,\"error\":\"Uygulama listesi izni verilmedi.\"}")
                        } else {
                            val pm = context?.packageManager
                            if (pm == null) {
                                newFixedLengthResponse(Response.Status.SERVICE_UNAVAILABLE, "application/json", "{\"ok\":false,\"error\":\"Uygulama listesi alınamıyor.\"}")
                            } else {
                                val launchers = listOf(
                                    android.content.Intent(android.content.Intent.ACTION_MAIN).addCategory(android.content.Intent.CATEGORY_LAUNCHER),
                                    android.content.Intent(android.content.Intent.ACTION_MAIN).addCategory(android.content.Intent.CATEGORY_LEANBACK_LAUNCHER)
                                ).flatMap { intent -> pm.queryIntentActivities(intent, 0) }
                                    .mapNotNull { it.activityInfo?.applicationInfo }
                                    .filter { app -> app.packageName != context?.packageName && context?.let { AdvancedPrefs.get(it).canLaunch(app.packageName) } == true }
                                    .distinctBy { it.packageName }
                                    .map { app ->
                                        JSONObject()
                                            .put("packageName", app.packageName)
                                            .put("label", pm.getApplicationLabel(app).toString().take(80))
                                            .also { row -> hayCastRemoteAppIcon(pm, app)?.let { row.put("icon",it) } }
                                    }
                                    .sortedBy { it.optString("label").lowercase(java.util.Locale.ROOT) }
                                val items = JSONArray()
                                launchers.forEach { items.put(it) }
                                newFixedLengthResponse(Response.Status.OK, "application/json", JSONObject().put("ok", true).put("items", items).toString()).apply {
                                    addHeader("Cache-Control", "no-store")
                                }
                            }
                        }
                    }
                    path == "/launch-app" && session.method == Method.POST -> {
                        if (!isExpectedHost(session) || !isSameOrigin(session) || !isAuthorized(session, SCOPE_APPS)) {
                            newFixedLengthResponse(Response.Status.FORBIDDEN, "application/json", "{\"ok\":false,\"error\":\"Uygulama açma izni verilmedi.\"}")
                        } else if (!allowCommand()) {
                            newFixedLengthResponse(Response.Status.SERVICE_UNAVAILABLE, "application/json", "{\"ok\":false,\"error\":\"Çok hızlı komut gönderildi.\"}")
                        } else {
                            try {
                                val fields = HashMap<String, String>()
                                session.parseBody(fields)
                                val packageName = JSONObject(fields["postData"].orEmpty()).optString("packageName").trim()
                                val validPackage = packageName.matches(Regex("[A-Za-z0-9_]+(\\.[A-Za-z0-9_]+)+"))
                                val launchIntent = if (validPackage) context?.packageManager?.let { it.getLeanbackLaunchIntentForPackage(packageName) ?: it.getLaunchIntentForPackage(packageName) } else null
                                when {
                                    !validPackage -> newFixedLengthResponse(Response.Status.BAD_REQUEST, "application/json", "{\"ok\":false,\"error\":\"Geçersiz uygulama paketi.\"}")
                                    context?.let { AdvancedPrefs.get(it).canLaunch(packageName) } != true -> newFixedLengthResponse(Response.Status.FORBIDDEN, "application/json", "{\"ok\":false,\"error\":\"Bu uygulama mevcut profilde engellenmiş.\"}")
                                    launchIntent == null -> newFixedLengthResponse(Response.Status.NOT_FOUND, "application/json", "{\"ok\":false,\"error\":\"Bu uygulama TV’de yüklü veya başlatılabilir değil.\"}")
                                    (mutableAppLaunchRequests.subscriptionCount.value == 0 || !mutableAppLaunchRequests.tryEmit(packageName)) -> newFixedLengthResponse(Response.Status.SERVICE_UNAVAILABLE, "application/json", "{\"ok\":false,\"error\":\"TV şu anda meşgul.\"}")
                                    else -> newFixedLengthResponse(Response.Status.OK, "application/json", "{\"ok\":true,\"message\":\"Uygulama TV’ye iletildi.\"}")
                                }
                            } catch (_: Exception) {
                                newFixedLengthResponse(Response.Status.BAD_REQUEST, "application/json", "{\"ok\":false,\"error\":\"Uygulama isteği okunamadı.\"}")
                            }
                        }
                    }
                    path == "/cast" && session.method == Method.POST -> {
                        if (!isExpectedHost(session) || !isSameOrigin(session) || !isAuthorized(session, SCOPE_MEDIA)) {
                            newFixedLengthResponse(Response.Status.FORBIDDEN, "application/json", "{\"ok\":false,\"error\":\"Eşleştirme doğrulanamadı.\"}")
                        } else if (context != null && !HayalSections.enabled(context, "player")) {
                            newFixedLengthResponse(Response.Status.FORBIDDEN, "application/json", JSONObject().put("ok", false).put("error", "HayPlayer TV ayarlarında kapalı.").toString())
                        } else if (!allowCommand()) {
                            newFixedLengthResponse(Response.Status.SERVICE_UNAVAILABLE, "application/json", "{\"ok\":false,\"error\":\"Çok hızlı istek gönderildi.\"}")
                        } else {
                            try {
                                val files = HashMap<String, String>()
                                session.parseBody(files)
                                val raw = JSONObject(files["postData"].orEmpty()).optString("url").trim()
                                val parsed = android.net.Uri.parse(raw)
                                val valid = raw.length <= 4096 && parsed.scheme?.lowercase() in setOf("http", "https") && !parsed.host.isNullOrBlank() && parsed.userInfo == null
                                if (!valid) {
                                    newFixedLengthResponse(Response.Status.BAD_REQUEST, "application/json", "{\"ok\":false,\"error\":\"Geçerli bir http/https bağlantısı girin.\"}")
                                } else if (!mutableCastRequests.tryEmit(parsed.toString())) {
                                    newFixedLengthResponse(Response.Status.SERVICE_UNAVAILABLE, "application/json", "{\"ok\":false,\"error\":\"TV şu anda meşgul. Tekrar deneyin.\"}")
                                } else {
                                    newFixedLengthResponse(Response.Status.OK, "application/json", "{\"ok\":true,\"message\":\"Bağlantı HayTv Player’a gönderildi.\"}")
                                }
                            } catch (_: Exception) {
                                newFixedLengthResponse(Response.Status.BAD_REQUEST, "application/json", "{\"ok\":false,\"error\":\"Bağlantı okunamadı.\"}")
                            }
                        }
                    }
                    path == "/transfer/status" && session.method == Method.GET -> {
                        if (!isExpectedHost(session) || !isAuthorized(session, SCOPE_MEDIA)) newFixedLengthResponse(Response.Status.FORBIDDEN, "application/json", "{\"ok\":false}")
                        else {
                            val store = transferStore
                            if (store == null) newFixedLengthResponse(Response.Status.SERVICE_UNAVAILABLE, "application/json", "{\"ok\":false,\"error\":\"Dosya aktarım alanı hazır değil.\"}")
                            else {
                                val owner = transferOwner(session)
                                val active = org.json.JSONArray()
                                store.activeTransfers().filter { it.owner == owner && owner.isNotBlank() && !it.outgoing }.forEach { item -> active.put(JSONObject().put("id", item.id).put("name", item.fileName).put("total", item.totalBytes).put("received", item.receivedBytes)) }
                                val completed = org.json.JSONArray()
                                store.completedFiles().filter { store.ownedBy(it.name.substringBefore('-'), owner) }.forEach { file ->
                                    completed.put(JSONObject().put("id", file.name.substringBefore('-')).put("name", file.name.substringAfter('-')).put("bytes", file.length()).put("outgoing", store.isOutgoing(file.name.substringBefore('-'))).put("mime", store.mimeOf(file.name.substringBefore('-'))))
                                }
                                newFixedLengthResponse(Response.Status.OK, "application/json", JSONObject().put("ok", true).put("active", active).put("completed", completed).toString()).apply { addHeader("Cache-Control", "no-store") }
                            }
                        }
                    }
                    path == "/transfer/delete" && session.method == Method.POST -> {
                        if (!isExpectedHost(session) || !isSameOrigin(session) || !isAuthorized(session, SCOPE_MEDIA)) {
                            newFixedLengthResponse(Response.Status.FORBIDDEN, "application/json", JSONObject().put("ok", false).put("error", "Dosya silme izni verilmedi.").toString())
                        } else if (!allowCommand()) {
                            newFixedLengthResponse(Response.Status.SERVICE_UNAVAILABLE, "application/json", JSONObject().put("ok", false).put("error", "Çok hızlı istek gönderildi.").toString())
                        } else try {
                            val fields = HashMap<String, String>()
                            session.parseBody(fields)
                            val id = JSONObject(fields["postData"].orEmpty()).optString("id")
                            val store = transferStore ?: error("Dosya aktarım alanı hazır değil.")
                            require(store.ownedBy(id, transferOwner(session)) && !store.isOutgoing(id)) { "Dosya bu cihazın gönderimine ait değil." }
                            val removed = store.deleteCompletedFileById(id)
                            if (removed) newFixedLengthResponse(Response.Status.OK, "application/json", JSONObject().put("ok", true).put("deleted", true).toString())
                            else newFixedLengthResponse(Response.Status.NOT_FOUND, "application/json", JSONObject().put("ok", false).put("error", "Silinecek dosya bulunamadı.").toString())
                        } catch (error: Exception) {
                            newFixedLengthResponse(Response.Status.BAD_REQUEST, "application/json", JSONObject().put("ok", false).put("error", error.message ?: "Dosya silinemedi.").toString())
                        }
                    }
                    path == "/transfer/download" && session.method == Method.GET -> {
                        if (!isExpectedHost(session) || !isAuthorized(session, SCOPE_MEDIA)) {
                            newFixedLengthResponse(Response.Status.FORBIDDEN, "application/json", JSONObject().put("ok", false).put("error", "Dosya indirme izni verilmedi.").toString())
                        } else {
                            val id = session.parameters["id"]?.firstOrNull().orEmpty()
                            val store = transferStore
                            val file = store?.completedFileById(id)?.takeIf { store.ownedBy(id, transferOwner(session)) }
                            if (file == null) {
                                newFixedLengthResponse(Response.Status.NOT_FOUND, "application/json", JSONObject().put("ok", false).put("error", "İndirilecek dosya bulunamadı.").toString())
                            } else {
                                val encodedName = java.net.URLEncoder.encode(file.name.substringAfter('-'), Charsets.UTF_8.name()).replace("+", "%20")
                                val mime = "application/octet-stream"
                                val owner = transferOwner(session)
                                val authorizedStream = object : java.io.FilterInputStream(file.inputStream()) {
                                    private fun checkAccess() {
                                        if (!isAuthorized(session, SCOPE_MEDIA) || transferOwner(session) != owner || transferStore?.ownedBy(id, owner) != true)
                                            throw IOException("Dosya erişim izni sona erdi.")
                                    }
                                    override fun read(): Int { checkAccess(); return super.read() }
                                    override fun read(buffer: ByteArray, offset: Int, length: Int): Int {
                                        checkAccess()
                                        return super.read(buffer, offset, length)
                                    }
                                }
                                newFixedLengthResponse(Response.Status.OK, mime, authorizedStream, file.length()).apply {
                                    addHeader("Cache-Control", "no-store")
                                    addHeader("X-Content-Type-Options", "nosniff")
                                    addHeader("Content-Disposition", "attachment; filename=\"haycast-media\"; filename*=UTF-8''$encodedName")
                                }
                            }
                        }
                    }
                    path == "/transfer/read" && session.method == Method.GET -> {
                        if (!isExpectedHost(session) || !isAuthorized(session, SCOPE_MEDIA)) newFixedLengthResponse(Response.Status.FORBIDDEN, "application/json", "{\"ok\":false}")
                        else try {
                            val id = session.parameters["id"]?.firstOrNull().orEmpty()
                            val offset = session.parameters["offset"]?.firstOrNull()?.toLongOrNull() ?: -1L
                            val bytes = (transferStore ?: error("Dosya aktarım alanı hazır değil.")).readChunk(id, transferOwner(session), offset, 256 * 1024)
                            newFixedLengthResponse(Response.Status.OK, "application/octet-stream", bytes.inputStream(), bytes.size.toLong()).apply {
                                addHeader("Cache-Control", "no-store")
                                addHeader("X-Content-Type-Options", "nosniff")
                            }
                        } catch (_: Exception) { newFixedLengthResponse(Response.Status.NOT_FOUND, "application/json", "{\"ok\":false}") }
                    }
                    path == "/transfer/start" && session.method == Method.POST -> {
                        if (!isExpectedHost(session) || !isSameOrigin(session) || !isAuthorized(session, SCOPE_MEDIA)) newFixedLengthResponse(Response.Status.FORBIDDEN, "application/json", "{\"ok\":false}")
                        else if (!allowCommand()) newFixedLengthResponse(Response.Status.SERVICE_UNAVAILABLE, "application/json", "{\"ok\":false,\"error\":\"Çok hızlı istek gönderildi.\"}")
                        else try {
                            val fields = HashMap<String, String>(); session.parseBody(fields)
                            val body = JSONObject(fields["postData"].orEmpty())
                            val store = transferStore ?: throw IllegalStateException("Dosya aktarım alanı hazır değil.")
                            val name = body.optString("name")
                            val type = body.optString("type", "application/octet-stream")
                            val size = body.optLong("size", -1L)
                            val sha256 = body.optString("sha256")
                            val resumeId = body.optString("resumeId")
                            val owner = transferOwner(session)
                            require(owner.isNotBlank()) { "Geçerli cihaz oturumu bulunamadı." }
                            val transfer = if (resumeId.isNotBlank()) {
                                require(store.ownedBy(resumeId, owner) && !store.isOutgoing(resumeId)) { "Aktarım bu cihaz oturumuna ait değil." }
                                store.resumeById(resumeId, name, type, size, sha256) ?: throw IllegalArgumentException("Aktarım artık bulunamadı.")
                            } else {
                                store.findResumable(name, size, type, sha256, owner)
                                    ?: store.begin(name, type, size, sha256, owner)
                            }
                            newFixedLengthResponse(Response.Status.OK, "application/json", JSONObject().put("ok", true).put("id", transfer.id).put("offset", transfer.receivedBytes).put("integrity", transfer.sha256.isNotBlank()).toString())
                        } catch (error: Exception) { newFixedLengthResponse(Response.Status.BAD_REQUEST, "application/json", JSONObject().put("ok", false).put("error", error.message ?: "Aktarım başlatılamadı.").toString()) }
                    }
                    path == "/transfer/chunk" && session.method == Method.POST -> {
                        if (!isExpectedHost(session) || !isSameOrigin(session) || !isAuthorized(session, SCOPE_MEDIA)) newFixedLengthResponse(Response.Status.FORBIDDEN, "application/json", "{\"ok\":false}")
                        else if (!allowCommand()) newFixedLengthResponse(Response.Status.SERVICE_UNAVAILABLE, "application/json", "{\"ok\":false,\"error\":\"Çok hızlı istek gönderildi.\"}")
                        else try {
                            val fields = HashMap<String, String>(); session.parseBody(fields)
                            val body = JSONObject(fields["postData"].orEmpty())
                            val id = body.optString("id")
                            val owner = transferOwner(session)
                            require(transferStore?.ownedBy(id, owner) == true && transferStore?.isOutgoing(id) == false) { "Aktarım bu cihaz oturumuna ait değil." }
                            val encoded = body.optString("data")
                            require(encoded.length <= 700_000) { "Aktarım parçası çok büyük." }
                            val bytes = android.util.Base64.decode(encoded, android.util.Base64.DEFAULT)
                            require(bytes.size in 1..MAX_TRANSFER_CHUNK_BYTES) { "Aktarım parçası boyutu geçersiz." }
                            val transfer = (transferStore ?: throw IllegalStateException("Dosya aktarım alanı hazır değil.")).append(id, body.optLong("offset", -1L), bytes)
                            newFixedLengthResponse(Response.Status.OK, "application/json", JSONObject().put("ok", true).put("received", transfer.receivedBytes).put("total", transfer.totalBytes).toString())
                        } catch (error: Exception) { newFixedLengthResponse(Response.Status.BAD_REQUEST, "application/json", JSONObject().put("ok", false).put("error", error.message ?: "Aktarım parçası reddedildi.").toString()) }
                    }
                    path == "/transfer/complete" && session.method == Method.POST -> {
                        if (!isExpectedHost(session) || !isSameOrigin(session) || !isAuthorized(session, SCOPE_MEDIA)) newFixedLengthResponse(Response.Status.FORBIDDEN, "application/json", "{\"ok\":false}")
                        else try {
                            val fields = HashMap<String, String>(); session.parseBody(fields)
                            val id = JSONObject(fields["postData"].orEmpty()).optString("id")
                            val owner = transferOwner(session)
                            require(transferStore?.ownedBy(id, owner) == true && transferStore?.isOutgoing(id) == false) { "Aktarım bu cihaz oturumuna ait değil." }
                            val file = (transferStore ?: throw IllegalStateException("Dosya aktarım alanı hazır değil.")).complete(id)
                            newFixedLengthResponse(Response.Status.OK, "application/json", JSONObject().put("ok", true).put("name", file.name.substringAfter('-')).put("bytes", file.length()).toString())
                        } catch (error: Exception) { newFixedLengthResponse(Response.Status.BAD_REQUEST, "application/json", JSONObject().put("ok", false).put("error", error.message ?: "Dosya tamamlanamadı.").toString()) }
                    }
                    path == "/transfer/cancel" && session.method == Method.POST -> {
                        if (!isExpectedHost(session) || !isSameOrigin(session) || !isAuthorized(session, SCOPE_MEDIA)) newFixedLengthResponse(Response.Status.FORBIDDEN, "application/json", "{\"ok\":false}")
                        else try {
                            val fields = HashMap<String, String>(); session.parseBody(fields)
                            val id = JSONObject(fields["postData"].orEmpty()).optString("id")
                            val owner = transferOwner(session)
                            require(transferStore?.ownedBy(id, owner) == true && transferStore?.isOutgoing(id) == false) { "Aktarım bu cihaz oturumuna ait değil." }
                            val removed = (transferStore ?: throw IllegalStateException("Dosya aktarım alanı hazır değil.")).cancel(id)
                            newFixedLengthResponse(Response.Status.OK, "application/json", JSONObject().put("ok", true).put("cancelled", removed).toString())
                        } catch (error: Exception) { newFixedLengthResponse(Response.Status.BAD_REQUEST, "application/json", JSONObject().put("ok", false).put("error", error.message ?: "Aktarım iptal edilemedi.").toString()) }
                    }
                    path == "/capture/status" && session.method == Method.GET -> {
                        if (!isExpectedHost(session) || !isAuthorized(session, SCOPE_SCREEN)) {
                            newFixedLengthResponse(Response.Status.FORBIDDEN, "application/json", JSONObject().put("ok", false).toString())
                        } else {
                            val appContext = context?.applicationContext
                            if (appContext == null) {
                                newFixedLengthResponse(Response.Status.SERVICE_UNAVAILABLE, "application/json", JSONObject().put("ok", false).put("error", "TV bağlamı kullanılamıyor.").toString())
                            } else {
                                newFixedLengthResponse(
                                    Response.Status.OK,
                                    "application/json",
                                    JSONObject()
                                        .put("ok", true)
                                        .put("recording", HayCastCaptureService.isRecording(appContext))
                                        .put("lastRecording", HayCastCaptureService.lastRecording(appContext).isNotBlank())
                                        .toString()
                                ).apply { addHeader("Cache-Control", "no-store") }
                            }
                        }
                    }
                    path == "/capture/start" && session.method == Method.POST -> {
                        if (!isExpectedHost(session) || !isSameOrigin(session) || !isAuthorized(session, SCOPE_SCREEN)) {
                            newFixedLengthResponse(Response.Status.FORBIDDEN, "application/json", JSONObject().put("ok", false).put("error", "Ekran kaydı izni verilmedi.").toString())
                        } else if (!allowCommand()) {
                            newFixedLengthResponse(Response.Status.SERVICE_UNAVAILABLE, "application/json", JSONObject().put("ok", false).put("error", "Çok hızlı komut gönderildi.").toString())
                        } else {
                            val appContext = context?.applicationContext
                            if (appContext == null) {
                                newFixedLengthResponse(Response.Status.SERVICE_UNAVAILABLE, "application/json", JSONObject().put("ok", false).put("error", "TV uygulama bağlamı kullanılamıyor.").toString())
                            } else if (HayCastCaptureService.isRecording(appContext)) {
                                newFixedLengthResponse(Response.Status.OK, "application/json", JSONObject().put("ok", true).put("recording", true).put("message", "Ekran kaydı zaten çalışıyor.").toString())
                            } else {
                                runCatching {
                                    appContext.startActivity(
                                        android.content.Intent(appContext, HayCastCapturePermissionActivity::class.java)
                                            .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                                    )
                                }.fold(
                                    onSuccess = {
                                        newFixedLengthResponse(Response.Status.ACCEPTED, "application/json", JSONObject().put("ok", true).put("recording", false).put("consentRequired", true).put("message", "TV ekranında Android kayıt iznini onaylayın.").toString())
                                    },
                                    onFailure = { error ->
                                        newFixedLengthResponse(Response.Status.SERVICE_UNAVAILABLE, "application/json", JSONObject().put("ok", false).put("error", error.message ?: "TV kayıt izni ekranı açılamadı.").toString())
                                    }
                                )
                            }
                        }
                    }
                    path == "/capture/stop" && session.method == Method.POST -> {
                        if (!isExpectedHost(session) || !isSameOrigin(session) || !isAuthorized(session, SCOPE_SCREEN)) {
                            newFixedLengthResponse(Response.Status.FORBIDDEN, "application/json", JSONObject().put("ok", false).toString())
                        } else {
                            val appContext = context?.applicationContext
                            if (appContext == null) {
                                newFixedLengthResponse(Response.Status.SERVICE_UNAVAILABLE, "application/json", JSONObject().put("ok", false).put("error", "TV uygulama bağlamı kullanılamıyor.").toString())
                            } else {
                                HayCastCaptureService.stop(appContext)
                                newFixedLengthResponse(Response.Status.OK, "application/json", JSONObject().put("ok", true).put("message", "TV ekran kaydı durduruluyor. Kayıt dosyası aktarım listesine eklenecek.").toString())
                            }
                        }
                    }
                    path == "/live/signal" && session.method in setOf(Method.GET, Method.POST) -> {
                        val device = browserDeviceSession(session)
                        if (!isExpectedHost(session) || device == null || device.isRelay ||
                            !isAuthorized(session, SCOPE_SCREEN) || (session.method == Method.POST && !isSameOrigin(session))) {
                            newFixedLengthResponse(Response.Status.FORBIDDEN, "application/json", "{}")
                        } else if (session.method == Method.GET) {
                            val items = ArrayList<JSONObject>()
                            device.signals.drainTo(items)
                            newFixedLengthResponse(Response.Status.OK, "application/json", JSONArray(items).toString())
                                .apply { addHeader("Cache-Control", "no-store") }
                        } else {
                            val fields = HashMap<String,String>()
                            session.parseBody(fields)
                            val message = runCatching { JSONObject(fields["postData"].orEmpty()) }.getOrNull()
                            val kind = message?.optString("kind")
                            val signal = message?.optJSONObject("signal")
                            if (message == null || signal == null || kind !in setOf("answer","offer","ice") ||
                                signal.toString().length > (if (kind == "ice") 4096 else 240000)) {
                                newFixedLengthResponse(Response.Status.BAD_REQUEST, "application/json", "{}")
                            } else {
                                if (kind == "offer" || signal.optString("type") == "viewer_ready") device.signals.clear()
                                publishRelaySignal(message.put("phoneHash", device.liveId))
                                newFixedLengthResponse(Response.Status.OK, "application/json", "{}")
                            }
                        }
                    }
                    path == "/screen" && session.method == Method.GET -> {
                        val automatic = session.parameters["preview"]?.firstOrNull() == "1"
                        val settings = HayCastPreviewPrefs.read(context)
                        if (!isExpectedHost(session) || !isAuthorized(session, SCOPE_SCREEN)) {
                            newFixedLengthResponse(Response.Status.FORBIDDEN, "application/json", JSONObject().put("ok", false).toString())
                        } else if (automatic && !settings.enabled) {
                            newFixedLengthResponse(Response.Status.FORBIDDEN,"application/json",JSONObject().put("ok",false).put("error","TV ayarlarından otomatik ekran önizlemesi kapatıldı.").toString()).apply { addHeader("Cache-Control","no-store") }
                        } else if (mutableScreenCaptureRequests.subscriptionCount.value == 0) {
                            newFixedLengthResponse(Response.Status.SERVICE_UNAVAILABLE, "application/json", JSONObject().put("ok", false).put("error", "TV'de HayalOS Erişilebilirlik hizmetini etkinleştir.").toString())
                        } else {
                            val bytes = requestScreenSnapshot(timeoutMs = 2_200L)
                            if (bytes == null) {
                                newFixedLengthResponse(Response.Status.SERVICE_UNAVAILABLE, "application/json", JSONObject().put("ok", false).put("error", screenError.ifBlank { "TV ekran görüntüsü alınamadı. Erişilebilirlik hizmetini kontrol et." }).toString()).apply {
                                    addHeader("Cache-Control", "no-store")
                                }
                            } else {
                                newFixedLengthResponse(Response.Status.OK, "image/jpeg", bytes.inputStream(), bytes.size.toLong()).apply {
                                    addHeader("Cache-Control", "no-store, no-cache, must-revalidate")
                                    addHeader("X-HayCast-Preview-Interval",settings.intervalSeconds.toString())
                                }
                            }
                        }
                    }
                    path == "/content" && session.method == Method.GET -> {
                        if (!isExpectedHost(session) || !isAuthorized(session, SCOPE_CONTENT)) {
                            newFixedLengthResponse(Response.Status.FORBIDDEN, "application/json", JSONObject().put("ok", false).toString())
                        } else {
                            val items = org.json.JSONArray()
                            contentCatalog.forEach { item ->
                                items.put(JSONObject().put("sourceId", item.sourceId).put("id", item.id).put("title", item.title).put("kind", item.kind).put("group", item.group))
                            }
                            newFixedLengthResponse(Response.Status.OK, "application/json", JSONObject().put("items", items).toString()).apply {
                                addHeader("Cache-Control", "no-store")
                            }
                        }
                    }
                    path == "/swipe" && session.method == Method.POST -> {
                        if (!isExpectedHost(session) || !isSameOrigin(session) || !isAuthorized(session, SCOPE_REMOTE)) {
                            newFixedLengthResponse(Response.Status.FORBIDDEN, "application/json", JSONObject().put("ok", false).toString())
                        } else if (!allowCommand()) {
                            newFixedLengthResponse(Response.Status.SERVICE_UNAVAILABLE, "application/json", JSONObject().put("ok", false).put("error", "Çok hızlı istek gönderildi.").toString())
                        } else {
                            try {
                                val files = HashMap<String, String>()
                                session.parseBody(files)
                                val body = JSONObject(files["postData"].orEmpty())
                                val values = listOf("x1", "y1", "x2", "y2").map { body.optDouble(it, -1.0) }
                                val duration = body.optLong("duration", 280L).coerceIn(100L, 1_200L)
                                if (values.any { it !in 0.0..1.0 }) {
                                    newFixedLengthResponse(Response.Status.BAD_REQUEST, "application/json", JSONObject().put("ok", false).put("error", "Kaydırma koordinatı geçersiz.").toString())
                                } else if (mutableSwipeRequests.subscriptionCount.value == 0) {
                                    newFixedLengthResponse(Response.Status.SERVICE_UNAVAILABLE, "application/json", JSONObject().put("ok", false).put("error", "TV erişilebilirlik servisi bağlı değil.").toString())
                                } else if (!mutableSwipeRequests.tryEmit(values.joinToString(",") + ",$duration")) {
                                    newFixedLengthResponse(Response.Status.SERVICE_UNAVAILABLE, "application/json", JSONObject().put("ok", false).toString())
                                } else {
                                    newFixedLengthResponse(Response.Status.OK, "application/json", JSONObject().put("ok", true).toString())
                                }
                            } catch (_: Exception) {
                                newFixedLengthResponse(Response.Status.BAD_REQUEST, "application/json", JSONObject().put("ok", false).toString())
                            }
                        }
                    }
                    path == "/tap" && session.method == Method.POST -> {
                        if (!isExpectedHost(session) || !isSameOrigin(session) || !isAuthorized(session, SCOPE_REMOTE)) {
                            newFixedLengthResponse(Response.Status.FORBIDDEN, "application/json", JSONObject().put("ok", false).toString())
                        } else if (!allowCommand()) {
                            newFixedLengthResponse(Response.Status.SERVICE_UNAVAILABLE, "application/json", JSONObject().put("ok", false).put("error", "Çok hızlı istek gönderildi.").toString())
                        } else {
                            try {
                                val files = HashMap<String, String>()
                                session.parseBody(files)
                                val body = JSONObject(files["postData"].orEmpty())
                                val x = body.optDouble("x", -1.0)
                                val y = body.optDouble("y", -1.0)
                                val duration = body.optLong("duration", 90L).coerceIn(90L, 1_200L)
                                val gestureType = when {
                                    body.optBoolean("context", false) -> "context"
                                    body.optBoolean("double", false) -> "double"
                                    else -> "single"
                                }
                                if (x !in 0.0..1.0 || y !in 0.0..1.0) {
                                    newFixedLengthResponse(Response.Status.BAD_REQUEST, "application/json", JSONObject().put("ok", false).put("error", "Dokunma koordinatı geçersiz.").toString())
                                } else if (mutableTapRequests.subscriptionCount.value == 0) {
                                    newFixedLengthResponse(Response.Status.SERVICE_UNAVAILABLE, "application/json", JSONObject().put("ok", false).put("error", "TV erişilebilirlik servisi bağlı değil.").toString())
                                } else if (!mutableTapRequests.tryEmit("$x,$y,$duration,$gestureType")) {
                                    newFixedLengthResponse(Response.Status.SERVICE_UNAVAILABLE, "application/json", JSONObject().put("ok", false).put("error", "Dokunma komutu gönderilemedi.").toString())
                                } else {
                                    newFixedLengthResponse(Response.Status.OK, "application/json", JSONObject().put("ok", true).toString())
                                }
                            } catch (_: Exception) {
                                newFixedLengthResponse(Response.Status.BAD_REQUEST, "application/json", JSONObject().put("ok", false).toString())
                            }
                        }
                    }
                    path == "/play" && session.method == Method.POST -> {
                        if (!isExpectedHost(session) || !isSameOrigin(session) || !isAuthorized(session, SCOPE_CONTENT)) {
                            newFixedLengthResponse(Response.Status.FORBIDDEN, "application/json", JSONObject().put("ok", false).toString())
                        } else if (context != null && !HayalSections.enabled(context, "player")) {
                            newFixedLengthResponse(Response.Status.FORBIDDEN, "application/json", JSONObject().put("ok", false).put("error", "HayPlayer TV ayarlarında kapalı.").toString())
                        } else if (!allowCommand()) {
                            newFixedLengthResponse(Response.Status.SERVICE_UNAVAILABLE, "application/json", JSONObject().put("ok", false).put("error", "Çok hızlı istek gönderildi.").toString())
                        } else {
                            try {
                                val files = HashMap<String, String>()
                                session.parseBody(files)
                                val body = JSONObject(files["postData"].orEmpty())
                                val sourceId = body.optString("sourceId").take(180)
                                val entryId = body.optString("id").take(300)
                                val exists = contentCatalog.any { it.sourceId == sourceId && it.id == entryId }
                                if (!exists) {
                                    newFixedLengthResponse(Response.Status.NOT_FOUND, "application/json", JSONObject().put("ok", false).put("error", "İçerik artık TV'de bulunmuyor.").toString())
                                } else if (mutableContentRequests.subscriptionCount.value == 0 || !mutableContentRequests.tryEmit("$sourceId|$entryId")) {
                                    newFixedLengthResponse(Response.Status.SERVICE_UNAVAILABLE, "application/json", JSONObject().put("ok", false).put("error", "TV şu anda meşgul.").toString())
                                } else {
                                    newFixedLengthResponse(Response.Status.OK, "application/json", JSONObject().put("ok", true).put("message", "Oynatma onayı TV'ye gönderildi.").toString())
                                }
                            } catch (_: Exception) {
                                newFixedLengthResponse(Response.Status.BAD_REQUEST, "application/json", JSONObject().put("ok", false).toString())
                            }
                        }
                    }
                    path == "/pairing-status" && session.method == Method.GET -> {
                        val device = browserDeviceSession(session)
                        if (!isExpectedHost(session) || !isTokenValid(session) || device == null) {
                            newFixedLengthResponse(Response.Status.FORBIDDEN, "application/json", JSONObject().put("ok", false).toString())
                        } else {
                            newFixedLengthResponse(Response.Status.OK, "application/json", JSONObject()
                                .put("approved", device.approved).put("pending", !device.approved)
                                .put("auth", if (device.isRelay) "relay" else "cookie")
                                .put("deviceName", device.deviceName)
                                .put("tvName", android.os.Build.MODEL.take(80))
                                .put("connected", true)
                                .put("scopes", org.json.JSONArray().apply { device.scopes.sorted().forEach { put(it) } })
                                .toString()).apply { addHeader("Cache-Control", "no-store") }
                        }
                    }
                    path == "/status" && session.method == Method.GET -> {
                        val canViewPlayer = isAuthorized(session, SCOPE_PLAYER)
                        val canRemote = isAuthorized(session, SCOPE_REMOTE)
                        if (!isExpectedHost(session) || (!canViewPlayer && !canRemote)) {
                            newFixedLengthResponse(Response.Status.FORBIDDEN, "application/json", JSONObject().put("ok", false).toString())
                        } else {
                            val ui = launcherStatus
                            val snapshot = JSONObject()
                                .put("page", ui.page)
                                .put("themeId", ui.themeId)
                                .put("playerEnabled", ui.playerEnabled)
                                .put("bookEnabled", ui.bookEnabled)
                                .put("tvName", android.os.Build.MODEL.take(80))
                                .put("accessibilityConnected", HayalRemoteAccessibilityService.connected)
                                .put("serverTimeMs", System.currentTimeMillis())
                            if (canViewPlayer) {
                                val playback = playerStatus
                                snapshot.put("title", playback.title).put("kind", playback.kind)
                                    .put("program", playback.program).put("playing", playback.playing)
                                    .put("volumePercent", playback.volumePercent).put("muted", playback.muted).put("controlsLocked", playback.controlsLocked)
                            }
                            newFixedLengthResponse(Response.Status.OK, "application/json", snapshot.toString()).apply {
                                addHeader("Cache-Control", "no-store")
                            }
                        }
                    }
                    path == "/disconnect" && session.method == Method.POST -> {
                        if (!isExpectedHost(session) || !isSameOrigin(session) || !isAuthorized(session)) {
                            newFixedLengthResponse(Response.Status.FORBIDDEN, "application/json", JSONObject().put("ok", false).toString())
                        } else {
                            revokeBrowserSession(session)
                            newFixedLengthResponse(Response.Status.OK, "application/json", JSONObject().put("ok", true).put("message", "Bağlantı sonlandırıldı.").toString()).apply {
                                addHeader("Set-Cookie", "haycast_session=; HttpOnly; SameSite=Strict; Path=/; Max-Age=0")
                                addHeader("Cache-Control", "no-store")
                            }
                        }
                    }
                    path == "/text" && session.method == Method.POST -> {
                        if (!isExpectedHost(session) || !isSameOrigin(session) || !isAuthorized(session, SCOPE_REMOTE)) {
                            newFixedLengthResponse(Response.Status.FORBIDDEN, "application/json", JSONObject().put("ok", false).toString())
                        } else if (!allowCommand()) {
                            newFixedLengthResponse(Response.Status.SERVICE_UNAVAILABLE, "application/json", JSONObject().put("ok", false).put("error", "Çok hızlı istek gönderildi.").toString())
                        } else {
                            try {
                                val files = HashMap<String, String>()
                                session.parseBody(files)
                                val value = JSONObject(files["postData"].orEmpty()).optString("text").take(512)
                                if (value.isBlank() || value.any { it.code == 0 }) {
                                    newFixedLengthResponse(Response.Status.BAD_REQUEST, "application/json", JSONObject().put("ok", false).put("error", "Metin boş veya geçersiz.").toString())
                                } else if (mutableTextRequests.subscriptionCount.value == 0 || !mutableTextRequests.tryEmit(value)) {
                                    newFixedLengthResponse(Response.Status.SERVICE_UNAVAILABLE, "application/json", JSONObject().put("ok", false).put("error", "Metin gönderilemiyor.").toString())
                                } else {
                                    newFixedLengthResponse(Response.Status.OK, "application/json", JSONObject().put("ok", true).put("message", "Metin TV'ye iletildi.").toString())
                                }
                            } catch (_: Exception) {
                                newFixedLengthResponse(Response.Status.BAD_REQUEST, "application/json", JSONObject().put("ok", false).toString())
                            }
                        }
                    }
                    path == "/command" && session.method == Method.POST -> {
                        if (!isExpectedHost(session) || !isSameOrigin(session) || !isAuthorized(session)) {
                            newFixedLengthResponse(Response.Status.FORBIDDEN, "application/json", "{\"ok\":false,\"error\":\"TV eşleştirmesi veya izin geçersiz.\"}")
                        } else if (!allowRemoteCommand(session)) {
                            newFixedLengthResponse(Response.Status.SERVICE_UNAVAILABLE, "application/json", "{\"ok\":false,\"error\":\"Çok hızlı komut gönderildi.\"}")
                        } else {
                            try {
                                val files = HashMap<String, String>()
                                session.parseBody(files)
                                val body = files["postData"].orEmpty()
                                val action = JSONObject(body).optString("action")
                                val requiredScope = requiredScopeForAction(action)
                                if (!isAllowedRemoteAction(action)) {
                                    newFixedLengthResponse(Response.Status.BAD_REQUEST, "application/json", "{\"ok\":false}")
                                } else if (context != null && !HayalSections.enabled(context, "player") &&
                                    action in setOf("open_haytv", "epg", "pip", "sources", "channel_prev", "channel_next", "favorite_toggle", "lock_controls")) {
                                    newFixedLengthResponse(Response.Status.FORBIDDEN, "application/json", "{\"ok\":false,\"error\":\"HayPlayer TV ayarlarında kapalı.\"}")
                                } else if (context != null && !HayalSections.enabled(context, "book") &&
                                    (action == "open_haybook" || action.startsWith("book_"))) {
                                    newFixedLengthResponse(Response.Status.FORBIDDEN, "application/json", "{\"ok\":false,\"error\":\"HayBook TV ayarlarında kapalı.\"}")
                                } else if (!isAuthorized(session, requiredScope)) {
                                    newFixedLengthResponse(Response.Status.FORBIDDEN, "application/json", "{\"ok\":false,\"error\":\"Bu kumanda izni TV'de verilmedi.\"}")
                                } else if (action == "power" && mutablePowerRequests.subscriptionCount.value == 0) {
                                    newFixedLengthResponse(Response.Status.SERVICE_UNAVAILABLE, "application/json", "{\"ok\":false,\"error\":\"TV erişilebilirlik servisi bağlı değil.\"}")
                                } else if (action == "power" && !mutablePowerRequests.tryEmit(Unit)) {
                                    newFixedLengthResponse(Response.Status.SERVICE_UNAVAILABLE, "application/json", "{\"ok\":false}")
                                } else if (action != "power" && (mutableCommands.subscriptionCount.value == 0 || !mutableCommands.tryEmit(action))) {
                                    newFixedLengthResponse(Response.Status.SERVICE_UNAVAILABLE, "application/json", "{\"ok\":false,\"error\":\"TV komut kuyruğu şu anda meşgul.\"}")
                                } else {
                                    newFixedLengthResponse(Response.Status.OK, "application/json", "{\"ok\":true}")
                                }
                            } catch (_: Exception) {
                                newFixedLengthResponse(Response.Status.BAD_REQUEST, "application/json", "{\"ok\":false}")
                            }
                        }
                    }
                    else -> newFixedLengthResponse(Response.Status.NOT_FOUND, "text/plain", "Not found")
                }
            }
        }
        instance.start(5_000, false)
        server = instance
        val ip = localIpv4Address(context) ?: run {
            stop()
            error("Wi-Fi veya Ethernet ağının yerel IPv4 adresi bulunamadı. VPN bağlantısını kapatıp aynı ağa bağlı olduğunu kontrol et.")
        }
        serverHostAddress = ip
        activeConnectionUrl = "http://$ip:${instance.listeningPort}/pair#token=$token"
        context?.applicationContext?.let { HayCastDiscovery.advertise(it, instance.listeningPort) }
        return activeConnectionUrl to token
    }

    // Single owner for manual/automatic relay start, stop and reconnect.
    @Synchronized
    fun enableRelay(context: Context) {
        if (server == null || relayEnabled) return
        relayEnabled = true
        val relayContext = context.applicationContext
            val generation = ++relayStartGeneration
            Thread({
                var retryDelayMs = 1_500L
                while (relayEnabled && generation == relayStartGeneration) {
                    if (HayCastRelayClient.isConnected()) {
                        try {
                            Thread.sleep(2_000L)
                        } catch (_: InterruptedException) {
                            return@Thread
                        }
                        continue
                    }
                    try {
                        relayStatusText = "Güvenli internet rölesine bağlanılıyor…"
                        HayCastRelayClient.start(relayContext, ::registerRelayPairing, ::handleRelayRpc)
                        if (generation != relayStartGeneration) {
                            return@Thread
                        }
                        restoreRelayDevices()
                        relayStatusText = "Güvenli internet rölesi hazır."
                        retryDelayMs = 1_500L
                    } catch (error: Exception) {
                        if (generation != relayStartGeneration) return@Thread
                        relayStatusText = "İnternet rölesi yeniden bağlanacak: ${error.message ?: "bağlantı hatası"}"
                        try {
                            Thread.sleep(retryDelayMs)
                        } catch (_: InterruptedException) {
                            return@Thread
                        }
                        retryDelayMs = (retryDelayMs * 2L).coerceAtMost(30_000L)
                    }
                }
            }, "HayCast-Relay-Supervisor").apply { isDaemon = true; start() }

    }

    @Synchronized
    fun disableRelay() {
        relayEnabled = false
        relayStartGeneration += 1L
        HayCastRelayClient.stop()
        HayCastBleBridge.stop()
        relayStatusText = "İnternet rölesi kapalı."
    }

    @Synchronized
    fun stop() {
        HayCastDiscovery.stopAdvertising()
        pairingPin = ""
        pinFailures = 0
        disableRelay()
        runCatching { server?.stop() }
        server = null
        serverHostAddress = ""
        activeConnectionUrl = ""
        accessToken = ""
        sessionExpiresAt = 0L
        deviceSessions.values.forEach { it.closeLive() }
        deviceSessions.clear()
        lastCommandAt = 0L
        screenSnapshot = null
        screenError = ""
        focusedElement = ""
        // The remote server lifecycle is independent of the active Player composition.
        // Player disposal, not QR regeneration, clears its published playback state.
        contentCatalog = emptyList()
    }

    private fun requestScreenSnapshot(timeoutMs: Long): ByteArray? {
        if (mutableScreenCaptureRequests.subscriptionCount.value == 0) {
            screenError = "TV'de HayalOS Erişilebilirlik hizmetini etkinleştir."
            return null
        }
        val latch = CountDownLatch(1)
        screenCaptureLatch = latch
        screenSnapshot = null
        screenError = "TV ekran görüntüsü alınıyor…"
        if (!mutableScreenCaptureRequests.tryEmit(Unit)) {
            screenCaptureLatch = null
            screenError = "Ekran görüntüsü isteği kuyruğa alınamadı."
            return null
        }
        latch.await(timeoutMs, TimeUnit.MILLISECONDS)
        if (screenCaptureLatch === latch) screenCaptureLatch = null
        return screenSnapshot
    }

    fun publishScreenSnapshot(bytes: ByteArray) {
        if (bytes.isNotEmpty() && bytes.size <= 1_500_000) {
            screenSnapshot = bytes
            screenError = ""
        } else {
            screenError = "Ekran görüntüsü boyutu desteklenmiyor."
        }
        screenCaptureLatch?.countDown()
    }

    fun publishScreenError(message: String) {
        screenError = message.take(180)
        screenSnapshot = null
        screenCaptureLatch?.countDown()
    }

    fun updateContentCatalog(context: Context, items: List<HayCastRemoteItem>) {
        val normalized = items.asSequence()
            .filter { it.sourceId.isNotBlank() && it.id.isNotBlank() && it.title.isNotBlank() }
            .distinctBy { it.sourceId + "|" + it.id }
            .take(200)
            .toList()
        contentCatalog = normalized
        val json = JSONArray().apply {
            normalized.forEach { item ->
                put(JSONObject()
                    .put("sourceId", item.sourceId)
                    .put("id", item.id)
                    .put("title", item.title)
                    .put("kind", item.kind)
                    .put("group", item.group))
            }
        }
        context.applicationContext.getSharedPreferences(CONTENT_PREFS, Context.MODE_PRIVATE)
            .edit().putString(CONTENT_KEY, json.toString()).apply()
    }

    private fun restoreContentCatalog(context: Context) {
        val stored = runCatching {
            val raw = context.getSharedPreferences(CONTENT_PREFS, Context.MODE_PRIVATE)
                .getString(CONTENT_KEY, "[]") ?: "[]"
            val json = JSONArray(raw)
            buildList {
                for (index in 0 until json.length()) {
                    val item = json.optJSONObject(index) ?: continue
                    add(HayCastRemoteItem(
                        sourceId = item.optString("sourceId"),
                        id = item.optString("id"),
                        title = item.optString("title"),
                        kind = item.optString("kind"),
                        group = item.optString("group")
                    ))
                }
            }
        }.getOrDefault(emptyList())
        if (stored.isNotEmpty()) {
            contentCatalog = stored
            return
        }
        val cachedHomeItems = IptvHomeContentRepository.read(context).map {
            HayCastRemoteItem(it.sourceId, it.id, it.title, it.kind, it.group)
        }
        if (cachedHomeItems.isNotEmpty()) updateContentCatalog(context, cachedHomeItems)
    }

    fun updatePlayerStatus(title: String, kind: String, program: String, playing: Boolean, volumePercent: Int = 100, muted: Boolean = false, controlsLocked: Boolean = false) {
        playerStatus = HayCastPlayerStatus(title.take(180), kind.take(24), program.take(180), playing, volumePercent.coerceIn(0, 100), muted, controlsLocked)
    }

    fun updateLauncherStatus(page: String, themeId: String, playerEnabled: Boolean, bookEnabled: Boolean) {
        // Only coarse screen and public theme identifiers are exposed to paired remote users.
        val safePage = when (page) {
            "haytv", "haybook", "haycast", "apps", "settings", "home" -> page
            else -> "other"
        }
        launcherStatus = HayCastLauncherStatus(safePage, themeId.take(48), playerEnabled, bookEnabled)
    }

    fun publishRemoteFocus(label: String) {
        focusedElement = label.trim().take(100)
    }

    @Synchronized
    private fun revokeBrowserSession(session: NanoHTTPD.IHTTPSession) {
        browserDeviceSession(session)?.let { device ->
            deviceSessions.remove(device.id)?.closeLive()
            if (device.isRelay) device.relayTokenHash?.let { hash ->
                Thread({ HayCastRelayClient.revokeDevice(hash) }, "HayCast-Relay-Disconnect").start()
            }
        }
    }

    @Synchronized
    private fun revokeAllSessions() {
        deviceSessions.values.forEach { it.closeLive() }
        deviceSessions.clear()
    }

    @Synchronized
    private fun pruneBrowserSessions(now: Long = System.currentTimeMillis()) {
        deviceSessions.values
            .filter { device ->
                when {
                    device.approved && device.isRelay -> false
                    device.approved -> now - device.createdAt >= 24L * 60 * 60 * 1000
                    else -> isPendingSessionExpired(device.createdAt, now)
                }
            }
            .forEach { if (deviceSessions.remove(it.id, it)) it.closeLive() }
    }

    internal fun isPendingSessionExpired(createdAt: Long, now: Long): Boolean =
        now >= createdAt && now - createdAt >= PENDING_SESSION_TTL_MS

    internal fun isTransferOwnedBy(recordedOwner: String?, requesterOwner: String): Boolean =
        requesterOwner.isNotBlank() && recordedOwner == requesterOwner

    private fun isExpectedHost(session: NanoHTTPD.IHTTPSession): Boolean {
        val port = server?.listeningPort ?: return false
        val expected = "${serverHostAddress}:$port"
        return session.headers["host"]?.equals(expected, ignoreCase = true) == true
    }

    private fun isSameOrigin(session: NanoHTTPD.IHTTPSession): Boolean {
        val host = session.headers["host"] ?: return false
        val origin = session.headers["origin"] ?: return false
        return origin.trimEnd('/').equals("http://$host", ignoreCase = true)
    }

    @Synchronized
    private fun allowRemoteCommand(session: NanoHTTPD.IHTTPSession): Boolean {
        val device = browserDeviceSession(session) ?: return false
        return synchronized(device) {
            val now = android.os.SystemClock.elapsedRealtime()
            if (now - device.lastRemoteCommandAt < 45L) false else {
                device.lastRemoteCommandAt = now
                true
            }
        }
    }

    @Synchronized private fun allowCommand(): Boolean {
        val now = System.currentTimeMillis()
        if (now - lastCommandAt < 55L) return false
        lastCommandAt = now
        return true
    }

    // Fragment bootstrap prevents the shared pairing token appearing in the HTTP URL.
    // Runtime LAN authorization is bound to the random HttpOnly per-browser cookie.
    internal fun isPairingTokenValid(expected: String, supplied: String, expiresAt: Long, now: Long): Boolean =
        expected.isNotBlank() && supplied.isNotBlank() && now <= expiresAt &&
            MessageDigest.isEqual(supplied.toByteArray(Charsets.UTF_8), expected.toByteArray(Charsets.UTF_8))

    internal fun isLocalCookieValid(approved: Boolean, createdAt: Long, expiresAt: Long, now: Long): Boolean =
        now >= createdAt && if (approved) now - createdAt < 24L * 60 * 60 * 1000 else
            now <= expiresAt && !isPendingSessionExpired(createdAt, now)

    private fun isTokenValid(session: NanoHTTPD.IHTTPSession): Boolean {
        val expected = accessToken
        val supplied = session.parameters["token"]?.firstOrNull().orEmpty()
        val now = System.currentTimeMillis()
        val device = browserDeviceSession(session)
        if (expected.isBlank()) return false
        if (device != null && !device.isRelay) {
            return isLocalCookieValid(device.approved, device.createdAt, sessionExpiresAt, now) &&
                (supplied.isBlank() || MessageDigest.isEqual(supplied.toByteArray(Charsets.UTF_8), expected.toByteArray(Charsets.UTF_8)))
        }
        if (device?.isRelay == true && device.approved && !device.relayTokenHash.isNullOrBlank()) {
            return supplied.isNotBlank() && MessageDigest.isEqual(supplied.toByteArray(Charsets.UTF_8), expected.toByteArray(Charsets.UTF_8))
        }
        // Legacy QR bootstrap is accepted only while the original invitation is live.
        return isPairingTokenValid(expected, supplied, sessionExpiresAt, now)
    }

    private fun localCookie(cookie: String) = "haycast_session=$cookie; HttpOnly; SameSite=Strict; Path=/"

    @Synchronized
    private fun getOrCreateLocalDevice(session: NanoHTTPD.IHTTPSession, generationToken: String): BrowserDeviceSession? {
        if (accessToken.isBlank() || accessToken != generationToken) return null
        pruneBrowserSessions()
        browserDeviceSession(session)?.takeIf { !it.isRelay }?.let { return it }
        if (deviceSessions.size >= MAX_BROWSER_SESSIONS) return null
        val cookie = ByteArray(24).also { SecureRandom().nextBytes(it) }.joinToString("") { "%02x".format(it) }
        val name = session.headers["user-agent"].orEmpty().take(100).ifBlank { "Telefon / tarayıcı" }
        return BrowserDeviceSession(cookie, name, cookie, System.currentTimeMillis()).also {
            deviceSessions[cookie] = it
            mutablePairingRequests.tryEmit(HayCastPairingRequest(cookie, name))
        }
    }

    private fun browserSessionCookie(session: NanoHTTPD.IHTTPSession): String? = session.headers["cookie"].orEmpty()
        .split(';').map { it.trim() }.firstOrNull { it.startsWith("haycast_session=") }
        ?.substringAfter('=')?.takeIf { it.matches(Regex("[a-f0-9]{48}")) }

    private fun browserDeviceSession(session: NanoHTTPD.IHTTPSession): BrowserDeviceSession? {
        val cookie = browserSessionCookie(session) ?: return null
        return deviceSessions.values.firstOrNull { it.cookie == cookie }
    }

    private fun isAuthorized(session: NanoHTTPD.IHTTPSession, requiredScope: String? = null): Boolean {
        val device = browserDeviceSession(session) ?: return false
        return device.approved && isTokenValid(session) && (requiredScope == null || requiredScope in device.scopes)
    }

    internal fun isNativeGamepadAction(action: String): Boolean {
        if (action in NATIVE_GAMEPAD_ACTIONS) return true
        val parts = action.split('_')
        return parts.size == 4 && parts[0] == "axis" && parts[1] in setOf("l", "r") &&
            parts[2].toIntOrNull()?.let { it in -100..100 } == true &&
            parts[3].toIntOrNull()?.let { it in -100..100 } == true && action.length <= 20
    }

    internal fun isAllowedRemoteAction(action: String): Boolean = action in ALLOWED_ACTIONS ||
        (action.length == 7 && action.startsWith("digit_") && action.last() in '0'..'9') || isNativeGamepadAction(action)

    internal fun isPlayerRemoteAction(action: String): Boolean = action in PLAYER_ACTIONS

    internal fun requiredScopeForAction(action: String): String = when {
        action in PLAYER_ACTIONS -> SCOPE_PLAYER
        action in APP_ACTIONS -> SCOPE_APPS
        else -> SCOPE_REMOTE
    }

    internal fun sanitizeApprovedScopes(scopes: Set<String>): Set<String> = scopes.intersect(ALL_SCOPES)

    fun approvePairing(requestId: String, scopes: Set<String> = setOf(SCOPE_REMOTE)) {
        val device = deviceSessions[requestId] ?: return
        if (!device.approved && (device.isRelay || isLocalCookieValid(false, device.createdAt, sessionExpiresAt, System.currentTimeMillis()))) {
            device.scopes = sanitizeApprovedScopes(scopes)
            if (device.isRelay && device.scopes.isNotEmpty()) {
                device.processing = true
                Thread({
                    val tokenHash = HayCastRelayClient.approvePairing(requestId, device.scopes)
                    if (tokenHash.isNullOrBlank()) {
                        deviceSessions.remove(requestId)
                    } else {
                        device.relayTokenHash = tokenHash
                        device.approved = true
                    }
                    device.processing = false
                }, "HayCast-Relay-Approve").start()
            } else {
                device.approved = device.scopes.isNotEmpty()
            }
        }
    }

    fun rejectPairing(requestId: String) {
        val device = deviceSessions.remove(requestId)
        if (device?.isRelay == true) Thread({ HayCastRelayClient.rejectPairing(requestId) }, "HayCast-Relay-Reject").start()
    }

    fun registerRelayPairing(requestId: String, deviceName: String) {
        if (requestId.isBlank() || deviceSessions.containsKey(requestId)) return
        val bytes = ByteArray(24).also { SecureRandom().nextBytes(it) }
        val cookie = bytes.joinToString("") { "%02x".format(it) }
        val safeName = deviceName.trim().take(100).ifBlank { "Telefon / tablet" }
        deviceSessions[requestId] = BrowserDeviceSession(requestId, safeName, cookie, System.currentTimeMillis(), isRelay = true)
        mutablePairingRequests.tryEmit(HayCastPairingRequest(requestId, safeName))
    }

    fun pendingPairings(): List<HayCastPairingRequest> {
        val now = System.currentTimeMillis()
        return deviceSessions.values.filter { !it.approved && !it.processing && now - it.createdAt <= SESSION_TTL_MS }
            .sortedBy { it.createdAt }
            .map { HayCastPairingRequest(it.id, it.deviceName) }
    }

    fun pairedDevices(): List<HayCastPairedDevice> = deviceSessions.values
        .filter { it.approved && (it.isRelay || System.currentTimeMillis() - it.createdAt < 24L * 60 * 60 * 1000) }
        .sortedByDescending { it.createdAt }
        .map { HayCastPairedDevice(it.id, it.deviceName, it.scopes, it.createdAt, it.isRelay) }

    fun restoreRelayDevices() {
        val priorApproved = deviceSessions.values.filter { it.isRelay && it.approved }
        val devices = HayCastRelayClient.listDevices() ?: return
        val activeHashes = mutableSetOf<String>()
        val now = System.currentTimeMillis()
        for (index in 0 until devices.length()) {
            val item = devices.optJSONObject(index) ?: continue
            val id = item.optString("id")
            if (!id.matches(Regex("[a-f0-9]{64}")) || item.optBoolean("revoked") || item.optLong("expires", 0L) <= now) continue
            val scopesJson = item.optJSONArray("scopes") ?: JSONArray()
            val scopes = buildSet {
                for (scopeIndex in 0 until scopesJson.length()) {
                    scopesJson.optString(scopeIndex).takeIf { it in ALL_SCOPES }?.let { add(it) }
                }
            }
            if (scopes.isEmpty()) continue
            activeHashes.add(id)
            val existing = deviceSessions.values.firstOrNull { it.isRelay && it.relayTokenHash == id }
            if (existing != null) {
                val hadScreen = SCOPE_SCREEN in existing.scopes
                existing.scopes = scopes
                if (hadScreen && SCOPE_SCREEN !in scopes) {
                    publishRelaySignal(JSONObject().put("phoneHash", id).put("kind", "ice")
                        .put("signal", JSONObject().put("type", "viewer_disconnected")))
                }
                continue
            }
            deviceSessions.putIfAbsent(
                id,
                BrowserDeviceSession(
                    id = id,
                    deviceName = item.optString("name", "Telefon / tablet"),
                    cookie = ByteArray(24).also { SecureRandom().nextBytes(it) }.joinToString("") { "%02x".format(it) },
                    createdAt = item.optLong("created", now),
                    isRelay = true,
                    approved = true,
                    scopes = scopes,
                    relayTokenHash = id
                )
            )
        }
        // Reconcile only after a successful server response; never clear sessions upon an I/O failure.
        priorApproved.filter { it.relayTokenHash?.let { hash -> hash !in activeHashes } == true }
            .forEach { device -> device.relayTokenHash?.let(::removeRevokedRelayDevice) }
    }

    fun removeRevokedRelayDevice(hash: String) {
        if (!hash.matches(Regex("[a-f0-9]{64}"))) return
        deviceSessions.values.filter { it.isRelay && it.relayTokenHash == hash }
            .forEach { deviceSessions.remove(it.id, it) }
        // Authorization revocation also terminates an already-established peer-to-peer stream.
        publishRelaySignal(JSONObject().put("phoneHash", hash).put("kind", "ice")
            .put("signal", JSONObject().put("type", "viewer_disconnected")))
    }

    fun revokePairedDevice(deviceId: String): Boolean {
        val device = deviceSessions[deviceId] ?: return true
        if (device.isRelay) {
            val hash = device.relayTokenHash ?: return false
            if (!HayCastRelayClient.revokeDevice(hash)) return false
            removeRevokedRelayDevice(hash)
        }
        deviceSessions.remove(deviceId, device)
        device.closeLive()
        return true
    }

    fun updatePairedDeviceScopes(deviceId: String, scopes: Set<String>): Boolean {
        val device = deviceSessions[deviceId] ?: return false
        val cleanScopes = sanitizeApprovedScopes(scopes)
        if (cleanScopes.isEmpty()) return false
        if (device.isRelay) {
            val hash = device.relayTokenHash ?: device.id
            if (!HayCastRelayClient.updateDeviceScopes(hash, cleanScopes)) return false
        }
        val removedScreen = SCOPE_SCREEN in device.scopes && SCOPE_SCREEN !in cleanScopes
        device.scopes = cleanScopes
        if (removedScreen) {
            device.closeLive()
            if (device.isRelay) device.relayTokenHash?.let { hash ->
                publishRelaySignal(JSONObject().put("phoneHash", hash).put("kind", "ice")
                    .put("signal", JSONObject().put("type", "viewer_disconnected")))
            }
        }
        return true
    }

    fun handleRelayRpc(id: String, deviceHash: String, method: String, path: String, headers: JSONObject, body: String) {
        val device = deviceSessions.values.firstOrNull { it.isRelay && it.approved && it.relayTokenHash == deviceHash }
        val port = server?.listeningPort
        if (device == null || port == null || accessToken.isBlank()) {
            HayCastRelayClient.sendRpcResponse(JSONObject().put("type", "rpc_response").put("id", id).put("status", 403).put("body", "TV cihaz izni bulunamadı."))
            return
        }
        runCatching {
            val incoming = android.net.Uri.parse("http://127.0.0.1:$port$path")
            val query = incoming.buildUpon().clearQuery()
            incoming.queryParameterNames.filterNot { it == "token" }.forEach { key ->
                incoming.getQueryParameters(key).forEach { value -> query.appendQueryParameter(key, value) }
            }
            query.appendQueryParameter("token", accessToken)
            val localUrl = query.build().toString()
            val expectedHost = "$serverHostAddress:$port"
            val builder = Request.Builder().url(localUrl)
                .header("Host", expectedHost)
                .header("Origin", "http://$expectedHost")
                .header("Cookie", "haycast_session=${device.cookie}")
            if (method.equals("POST", true)) {
                val mediaType = headers.optString("content-type", "application/json").toMediaTypeOrNull()
                builder.post(body.toRequestBody(mediaType))
            } else builder.get()
            val client = OkHttpClient.Builder()
                .connectTimeout(12, TimeUnit.SECONDS)
                .readTimeout(0, TimeUnit.MILLISECONDS)
                .callTimeout(0, TimeUnit.MILLISECONDS)
                .build()
            client.newCall(builder.build()).execute().use { response ->
                val responseHeaders = JSONObject()
                    .put("content-type", response.header("Content-Type") ?: "application/octet-stream")
                response.header("Content-Disposition")?.let { responseHeaders.put("content-disposition", it) }
                response.header("Cache-Control")?.let { responseHeaders.put("cache-control", it) }
                response.header("Content-Range")?.let { responseHeaders.put("content-range", it) }
                response.header("X-HayCast-Preview-Interval")?.let { responseHeaders.put("x-haycast-preview-interval",it) }
                if (!HayCastRelayClient.sendRpcResponse(JSONObject().put("type", "rpc_response_start").put("id", id)
                        .put("status", response.code).put("headers", responseHeaders).put("encoding", "base64"))) {
                    throw IOException("Cloudflare yanıt akışı başlatılamadı.")
                }
                val source = response.body?.source()
                if (source != null) {
                    val buffer = ByteArray(192 * 1024)
                    while (true) {
                        val count = source.read(buffer, 0, buffer.size)
                        if (count < 0) break
                        if (count == 0) continue
                        val chunk = android.util.Base64.encodeToString(buffer.copyOf(count), android.util.Base64.NO_WRAP)
                        if (!HayCastRelayClient.sendRpcResponse(JSONObject().put("type", "rpc_response_chunk").put("id", id).put("body", chunk))) {
                            throw IOException("Cloudflare dosya aktarım bağlantısı kesildi.")
                        }
                        while (HayCastRelayClient.queuedBytes() > 2L * 1024L * 1024L) Thread.sleep(8)
                    }
                }
                HayCastRelayClient.sendRpcResponse(JSONObject().put("type", "rpc_response_end").put("id", id))
            }
        }.onFailure { error ->
            HayCastRelayClient.sendRpcResponse(JSONObject().put("type", "rpc_response").put("id", id)
                .put("status", 502).put("body", error.message ?: "TV iç API isteği başarısız."))
        }
    }

    fun qrCode(value: String, size: Int = 420): Bitmap {
        val hints = mapOf(
            EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
            EncodeHintType.MARGIN to 2
        )
        val matrix = MultiFormatWriter().encode(value, BarcodeFormat.QR_CODE, size, size, hints)
        return Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888).also { bitmap ->
            for (x in 0 until size) for (y in 0 until size) {
                bitmap.setPixel(x, y, if (matrix[x, y]) android.graphics.Color.BLACK else android.graphics.Color.WHITE)
            }
        }
    }

    private fun localIpv4Address(context: Context?): String? = runCatching {
        // Önce Android'in Wi-Fi/Ethernet ağlarını kullan; VPN arayüzünün adresini QR'a koyma.
        val connectivity = context?.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val networkAddress = connectivity?.allNetworks
            ?.asSequence()
            ?.mapNotNull { network ->
                val capabilities = connectivity.getNetworkCapabilities(network) ?: return@mapNotNull null
                val isLan = capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                    capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
                if (!isLan || capabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) return@mapNotNull null
                connectivity.getLinkProperties(network)?.linkAddresses
                    ?.mapNotNull { it.address as? Inet4Address }
                    ?.firstOrNull { it.isSiteLocalAddress && !it.isLoopbackAddress && !it.isLinkLocalAddress }
                    ?.hostAddress
            }
            ?.firstOrNull()
        if (!networkAddress.isNullOrBlank()) return@runCatching networkAddress

        // Bazı TV ROM'ları LinkProperties döndürmez; arayüz adını önceliklendirerek güvenli geri dönüş yap.
        Collections.list(NetworkInterface.getNetworkInterfaces())
            .asSequence()
            .filter { it.isUp && !it.isLoopback }
            .filter { network ->
                val name = network.name.lowercase()
                !listOf("tun", "tap", "ppp", "rmnet", "dummy", "veth", "lo").any(name::startsWith)
            }
            .sortedBy { network ->
                val name = network.name.lowercase()
                when {
                    name.startsWith("wlan") || name.startsWith("wifi") -> 0
                    name.startsWith("eth") || name.startsWith("en") -> 1
                    name.startsWith("br") || name.startsWith("ap") -> 2
                    else -> 3
                }
            }
            .flatMap { Collections.list(it.inetAddresses).asSequence() }
            .filterIsInstance<Inet4Address>()
            .firstOrNull { it.isSiteLocalAddress && !it.isLoopbackAddress && !it.isLinkLocalAddress }
            ?.hostAddress
    }.getOrNull()

    @Synchronized
    private fun verifyPairingPin(pin:String):Boolean {
        val expected=currentPairingPin()
        if(expected.isBlank() || pinFailures>=8 || accessToken.isBlank())return false
        if(pin.matches(Regex("[0-9]{8}")) && MessageDigest.isEqual(pin.toByteArray(Charsets.UTF_8),expected.toByteArray(Charsets.UTF_8))) {
            // Still requires the existing, separate TV approval and per-device scopes.
            return true
        }
        pinFailures++
        return false
    }

    private fun pinPairingPage():String = """
        <!doctype html><html lang="tr"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>HayCast • Eşleştirme</title>
        <style>body{background:#142536;color:#e8eef2;font:16px system-ui;margin:24px}main{max-width:420px;margin:8vh auto;background:#1b2b3b;padding:24px;border-radius:12px}input,button{box-sizing:border-box;width:100%;padding:14px;margin:8px 0;border-radius:8px;font:inherit}button{background:#91cddc;color:#142536;border:0}</style></head>
        <body><main><h1>HayCast</h1><p>TV ekranındaki 8 haneli PIN'i girin. Ardından TV'den bağlantıyı onaylayın.</p><p>Yerel HTTP şifrelenmez. Yalnızca güvendiğiniz özel ağda kullanın; ortak Wi-Fi için HTTPS rölesini tercih edin. TV'deki onay yine gereklidir.</p><form id="form"><input id="pin" type="text" inputmode="numeric" pattern="[0-9]{8}" maxlength="8" required autocomplete="off" placeholder="8 haneli PIN" aria-label="Eşleştirme PIN'i"><button id="submit">Eşleştir</button></form><p id="status" role="status"></p></main>
        <script>const b=document.getElementById('submit'),s=document.getElementById('status'),requestedStyle=new URLSearchParams(location.search).get('style'),style=['nova-command','mosaic-pro','ivory-lounge'].includes(requestedStyle)?requestedStyle:'';async function startPair(data){b.disabled=true;try{const r=await fetch('/pair',{method:'POST',credentials:'same-origin',headers:{'Content-Type':'application/json'},body:JSON.stringify(data)});const d=await r.json();if(!r.ok||!d.ok||d.path!=='/haycast/?pair=1')throw Error(d.error||'Eşleştirme reddedildi.');location.replace(d.path+(style?'&style='+encodeURIComponent(style):''))}catch(e){s.textContent=e.message||'Bağlantı kurulamadı.';b.disabled=false}}document.getElementById('form').addEventListener('submit',e=>{e.preventDefault();startPair({pin:document.getElementById('pin').value})});const qr=new URLSearchParams(location.hash.slice(1)).get('token');if(qr){history.replaceState(null,'',location.pathname);startPair({qr})}</script></body></html>
    """.trimIndent()

    private const val SCOPE_REMOTE = "remote"
    private const val SCOPE_SCREEN = "screen"
    private const val SCOPE_APPS = "apps"
    private const val SCOPE_PLAYER = "player"
    private const val SCOPE_CONTENT = "content"
    private const val SCOPE_MEDIA = "media"
    private val ALL_SCOPES = setOf(SCOPE_REMOTE, SCOPE_SCREEN, SCOPE_APPS, SCOPE_PLAYER, SCOPE_CONTENT, SCOPE_MEDIA)
    private val APP_ACTIONS = setOf("apps", "recent", "open_hayapps", "open_haygame")
    private val PLAYER_ACTIONS = setOf("epg", "pip", "sources", "tools", "library", "settings", "search", "mute", "play_pause", "prev", "next", "channel_prev", "channel_next", "item_prev", "item_next", "seek_back", "seek_forward", "aspect", "subtitle_toggle", "audio_track", "sleep_timer", "speed", "quality", "lock_controls", "info", "favorite_toggle", "stop", "page_next", "page_prev")
    private val NATIVE_GAMEPAD_ACTIONS = setOf("gamepad_a", "gamepad_b", "gamepad_x", "gamepad_y", "gamepad_l1", "gamepad_r1", "gamepad_l2", "gamepad_r2", "gamepad_l3", "gamepad_r3", "gamepad_start", "gamepad_select", "gamepad_up", "gamepad_down", "gamepad_left", "gamepad_right")
    private val ALLOWED_ACTIONS = setOf("open_notifications", "open_haybook", "book_read", "book_pause", "book_scroll_up", "book_scroll_down", "book_a", "book_b", "book_c", "book_d", "book_e", "book_next", "book_previous", "book_library", "up", "down", "left", "right", "ok", "back", "menu", "home", "device_home", "apps", "recent", "quick_settings", "power", "epg", "pip", "sources", "tools", "library", "settings", "search", "a", "b", "x", "y", "start", "select", "vol_up", "vol_down", "play_pause", "prev", "next", "channel_prev", "channel_next", "item_prev", "item_next", "seek_back", "seek_forward", "mute", "aspect", "subtitle_toggle", "audio_track", "sleep_timer", "speed", "quality", "lock_controls", "open_haytv", "open_hayapps", "open_haygame", "color_red", "color_green", "color_yellow", "color_blue", "exit", "info", "favorite_toggle", "stop", "page_next", "page_prev")
}


/** The existing apps permission also authorizes scaled icons of these installed apps.
 * No third-party image fetch, unbounded bitmap or icon lookup outside the filtered list. */
private fun hayCastRemoteAppIcon(pm:android.content.pm.PackageManager,app:android.content.pm.ApplicationInfo):String? =
    runCatching {
        val drawable=pm.getApplicationIcon(app)
        val bitmap=Bitmap.createBitmap(40,40,Bitmap.Config.ARGB_8888)
        try {
            drawable.setBounds(0,0,40,40)
            drawable.draw(android.graphics.Canvas(bitmap))
            val bytes=java.io.ByteArrayOutputStream()
            if(!bitmap.compress(Bitmap.CompressFormat.PNG,100,bytes))return@runCatching null
            val data=bytes.toByteArray()
            if(data.size>10000)null else "data:image/png;base64,"+android.util.Base64.encodeToString(data,android.util.Base64.NO_WRAP)
        } finally { bitmap.recycle() }
    }.getOrNull()
