package com.hayalos.launcher

import android.app.Activity
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.content.res.Configuration
import android.media.projection.MediaProjection
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.DisplayMetrics
import android.view.WindowManager
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import org.json.JSONObject
import org.webrtc.DefaultVideoDecoderFactory
import org.webrtc.DefaultVideoEncoderFactory
import org.webrtc.EglBase
import org.webrtc.IceCandidate
import org.webrtc.MediaConstraints
import org.webrtc.PeerConnection
import org.webrtc.PeerConnectionFactory
import org.webrtc.RtpReceiver
import org.webrtc.RtpSender
import org.webrtc.ScreenCapturerAndroid
import org.webrtc.SdpObserver
import org.webrtc.SessionDescription
import org.webrtc.SurfaceTextureHelper
import org.webrtc.VideoSource
import org.webrtc.VideoTrack

/**
 * Consent-gated TV screen broadcaster for a single paired HayCast phone.
 * MediaProjection is created only from the fresh result returned by Android's
 * system capture consent Activity. DRM/FLAG_SECURE windows remain protected.
 */
internal class HayCastWebRtcCaptureService : Service() {
    private val mainHandler = Handler(Looper.getMainLooper())
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var phoneHash = ""
    private var phoneLink: PhoneBroadcast? = null
    private var egl: EglBase? = null
    private var factory: PeerConnectionFactory? = null
    private var source: VideoSource? = null
    private var track: VideoTrack? = null
    private var videoSender: RtpSender? = null
    private var capturer: ScreenCapturerAndroid? = null
    private var textureHelper: SurfaceTextureHelper? = null
    private var peer: PeerConnection? = null
    private val pendingRemoteCandidates = mutableListOf<IceCandidate>()
    private val pendingLocalSignals = mutableListOf<JSONObject>()
    private var offerSent = false
    @Volatile private var remoteDescriptionSet = false
    @Volatile private var stopped = false
    @Volatile private var startGeneration = 0
    private var captureSize = HayCastScreenPolicy.Size(2, 2)
    private var disconnectAt = 0L
    private var answerInProgress = false
    private var currentProfile = "auto"

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopStreaming()
            return START_NOT_STICKY
        }
        if (running || stopped) return START_NOT_STICKY
        val resultCode = intent?.getIntExtra(EXTRA_RESULT_CODE, 0) ?: 0
        val resultData = intent?.intentExtra(EXTRA_RESULT_DATA)
        phoneHash = intent?.getStringExtra(EXTRA_PHONE_HASH).orEmpty()
        if (intent?.action != ACTION_START || resultCode != Activity.RESULT_OK || resultData == null || !phoneHash.matches(Regex("[a-f0-9]{64}"))) {
            stopStreaming()
            return START_NOT_STICKY
        }
        try {
            if (intent?.getBooleanExtra("phone_sender", false) == true) {
                val link = PhoneBroadcast.claimPending(phoneHash)
                check(link != null)
                phoneLink = link
                link.onClosed = { mainHandler.post { stopStreaming("stream_stopped", false) } }
                check(link.connected)
            } else {
                check(HayTvPhoneRemote.hasLiveScreenScope(phoneHash))
                check(HayTvPhoneRemote.localLive(phoneHash) || HayCastRelayClient.isConnected())
            }
            val notification = buildNotification()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION)
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
            runningHash = phoneHash
            running = true
            stopped = false
            val generation = ++startGeneration
            Thread({
                val iceServers = loadIceServers()
                mainHandler.post {
                    if (generation != startGeneration || stopped) return@post
                    try {
                        check(streamAuthorized())
                        startBroadcaster(resultCode, resultData, iceServers)
                    } catch (_: Exception) {
                        android.util.Log.e(TAG, "Unable to start HayCast WebRTC broadcaster")
                        stopStreaming("stream_error")
                    }
                }
            }, "HayCast-ICE-Config").apply { isDaemon = true; start() }
        } catch (_: Exception) {
            android.util.Log.e(TAG, "Unable to start HayCast WebRTC broadcaster")
            stopStreaming("stream_error")
        }
        return START_NOT_STICKY
    }

    private fun loadIceServers(): List<PeerConnection.IceServer> {
        val result = mutableListOf<PeerConnection.IceServer>()
        val iceConfig = phoneLink?.servers ?: if (HayTvPhoneRemote.localLive(phoneHash)) org.json.JSONArray() else HayCastRelayClient.getIceServers()
        for (index in 0 until iceConfig.length()) {
            val entry = iceConfig.optJSONObject(index) ?: continue
            val urls = entry.optJSONArray("urls") ?: continue
            val username = entry.optString("username")
            val credential = entry.optString("credential")
            for (urlIndex in 0 until urls.length()) {
                val url = urls.optString(urlIndex).takeIf {
                    it.startsWith("stun:") || it.startsWith("turn:") || it.startsWith("turns:")
                } ?: continue
                val builder = PeerConnection.IceServer.builder(url)
                if (username.isNotBlank()) builder.setUsername(username)
                if (credential.isNotBlank()) builder.setPassword(credential)
                result.add(builder.createIceServer())
            }
        }
        // Local direct WebRTC does not send candidate-discovery traffic to a third party.
        if (result.isEmpty() && !HayTvPhoneRemote.localLive(phoneHash)) {
            result.add(PeerConnection.IceServer.builder("stun:stun.l.google.com:19302").createIceServer())
        }
        return result
    }

    private fun startBroadcaster(
        resultCode: Int,
        resultData: Intent,
        iceServers: List<PeerConnection.IceServer>
    ) {
        stopped = false
        synchronized(FACTORY_LOCK) {
            if (!factoryInitialized) {
                PeerConnectionFactory.initialize(
                    PeerConnectionFactory.InitializationOptions.builder(applicationContext)
                        .createInitializationOptions()
                )
                factoryInitialized = true
            }
        }
        egl = EglBase.create()
        val eglContext = egl!!.eglBaseContext
        factory = PeerConnectionFactory.builder()
            .setVideoEncoderFactory(DefaultVideoEncoderFactory(eglContext, true, false))
            .setVideoDecoderFactory(DefaultVideoDecoderFactory(eglContext))
            .createPeerConnectionFactory()

        captureSize = displayCaptureSize()

        source = factory!!.createVideoSource(true)
        textureHelper = SurfaceTextureHelper.create("HayCast-WebRTC-Capture", eglContext)
        capturer = ScreenCapturerAndroid(resultData, object : MediaProjection.Callback() {
            override fun onStop() {
                mainHandler.post { stopStreaming("stream_stopped") }
            }
            override fun onCapturedContentResize(width: Int, height: Int) {
                mainHandler.post { resizeCapture(HayCastScreenPolicy.size(width, height)) }
            }
        })
        capturer!!.initialize(textureHelper, this, source!!.capturerObserver)
        // Encoder profiles limit output below this capture ceiling; this is not a promised FPS.
        capturer!!.startCapture(captureSize.width, captureSize.height, 30)
        track = factory!!.createVideoTrack("haycast-screen", source)

        val config = PeerConnection.RTCConfiguration(iceServers).apply {
            sdpSemantics = PeerConnection.SdpSemantics.UNIFIED_PLAN
        }
        peer = factory!!.createPeerConnection(config, object : PeerConnection.Observer {
            override fun onSignalingChange(state: PeerConnection.SignalingState) = Unit
            override fun onIceConnectionChange(state: PeerConnection.IceConnectionState) {
                if (state == PeerConnection.IceConnectionState.FAILED || state == PeerConnection.IceConnectionState.CLOSED) {
                    mainHandler.post { if (!stopped) stopStreaming("stream_error") }
                }
            }
            override fun onIceConnectionReceivingChange(receiving: Boolean) = Unit
            override fun onConnectionChange(newState: PeerConnection.PeerConnectionState) {
                mainHandler.post {
                    if (stopped) return@post
                    when (newState) {
                        PeerConnection.PeerConnectionState.CONNECTED -> {
                            disconnectAt = 0L
                            applyVideoQuality(currentProfile)
                            getSystemService(NotificationManager::class.java).notify(NOTIFICATION_ID, buildNotification(connected = true))
                        }
                        PeerConnection.PeerConnectionState.FAILED, PeerConnection.PeerConnectionState.CLOSED ->
                            stopStreaming("stream_error")
                        PeerConnection.PeerConnectionState.DISCONNECTED -> {
                            disconnectAt = android.os.SystemClock.elapsedRealtime()
                            getSystemService(NotificationManager::class.java).notify(NOTIFICATION_ID, buildNotification())
                        }
                        else -> Unit
                    }
                }
            }
            override fun onIceGatheringChange(state: PeerConnection.IceGatheringState) = Unit
            override fun onIceCandidate(candidate: IceCandidate?) {
                candidate ?: return
                val signal = JSONObject().put("candidate", candidate.sdp)
                    .put("sdpMid", candidate.sdpMid).put("sdpMLineIndex", candidate.sdpMLineIndex)
                mainHandler.post {
                    if (stopped) return@post
                    if (offerSent) {
                        if (!sendSignal("ice", signal)) stopStreaming("stream_error")
                    } else if (pendingLocalSignals.size < HayCastScreenPolicy.MAX_CANDIDATES) pendingLocalSignals.add(signal)
                }
            }
            override fun onIceCandidatesRemoved(candidates: Array<out IceCandidate>?) = Unit
            override fun onAddStream(stream: org.webrtc.MediaStream?) = Unit
            override fun onRemoveStream(stream: org.webrtc.MediaStream?) = Unit
            override fun onDataChannel(channel: org.webrtc.DataChannel?) = Unit
            override fun onRenegotiationNeeded() = Unit
            override fun onAddTrack(receiver: RtpReceiver?, mediaStreams: Array<out org.webrtc.MediaStream>?) = Unit
        }) ?: throw IllegalStateException("WebRTC PeerConnection oluşturulamadı.")

        videoSender = peer!!.addTrack(track, listOf("haycast-screen-stream"))
        check(videoSender != null)
        applyVideoQuality(currentProfile)
        serviceScope.launch(start = kotlinx.coroutines.CoroutineStart.UNDISPATCHED) {
            HayTvPhoneRemote.relaySignals.collect { event ->
                if (stopped || event.optString("phoneHash") != phoneHash) return@collect
                val kind = event.optString("kind")
                val signal = event.optJSONObject("signal") ?: return@collect
                if (kind == "ice" && signal.optString("type") == "quality") {
                    mainHandler.post { if (!stopped && streamAuthorized()) applyVideoQuality(signal.optString("profile", "auto")) }
                } else if (kind == "ice" && signal.optString("type") in setOf("viewer_disconnected","phone_share_stopped","stream_stopped")) {
                    mainHandler.post { stopStreaming("stream_stopped", false) }
                } else if (kind == "answer" && signal.optString("type") == "answer") {
                    mainHandler.post {
                        if (stopped || answerInProgress || remoteDescriptionSet || !streamAuthorized()) return@post
                        val sdp = signal.optString("sdp")
                        if (sdp.isBlank() || sdp.length > 200_000) { stopStreaming("stream_error"); return@post }
                        answerInProgress = true
                        val description = SessionDescription(SessionDescription.Type.ANSWER, sdp)
                        peer?.setRemoteDescription(object : SdpObserver {
                            override fun onCreateSuccess(description: SessionDescription?) = Unit
                            override fun onSetSuccess() { mainHandler.post {
                                if (stopped) return@post
                                answerInProgress = false
                                remoteDescriptionSet = true
                                synchronized(pendingRemoteCandidates) {
                                    pendingRemoteCandidates.forEach { peer?.addIceCandidate(it) }
                                    pendingRemoteCandidates.clear()
                                }
                            } }
                            override fun onCreateFailure(error: String?) { mainHandler.post { stopStreaming("stream_error") } }
                            override fun onSetFailure(error: String?) { mainHandler.post { stopStreaming("stream_error") } }
                        }, description)
                    }
                } else if (kind == "ice" && signal.has("candidate")) {
                    mainHandler.post {
                        if (stopped || !streamAuthorized()) return@post
                        val raw = signal.optString("candidate")
                        val line = signal.optInt("sdpMLineIndex", -1)
                        if (raw.isBlank() || raw.length > 8_192 || line !in 0..127) return@post
                        val candidate = IceCandidate(signal.optString("sdpMid"), line, raw)
                        if (remoteDescriptionSet) {
                            peer?.addIceCandidate(candidate)
                        } else {
                            synchronized(pendingRemoteCandidates) { if (pendingRemoteCandidates.size < HayCastScreenPolicy.MAX_CANDIDATES) pendingRemoteCandidates.add(candidate) }
                        }
                    }
                }
            }
        }
        createOffer()
        val begunAt = android.os.SystemClock.elapsedRealtime()
        serviceScope.launch {
            while (!stopped) {
                kotlinx.coroutines.delay(1000L)
                mainHandler.post {
                    if (stopped) return@post
                    val now = android.os.SystemClock.elapsedRealtime()
                    when {
                        !streamAuthorized() -> stopStreaming("stream_stopped", false)
                        peer?.connectionState() != PeerConnection.PeerConnectionState.CONNECTED &&
                            disconnectAt == 0L && now - begunAt >= HayCastScreenPolicy.HANDSHAKE_MS -> stopStreaming("stream_error")
                        disconnectAt > 0L && HayCastScreenPolicy.disconnectExpired(disconnectAt, now) -> stopStreaming("stream_error")
                    }
                }
            }
        }
        getSharedPreferences(PREFS, MODE_PRIVATE).edit()
            .putBoolean(KEY_ACTIVE, true)
            .putString(KEY_PHONE_HASH, phoneHash)
            .apply()
    }

    private fun streamAuthorized(): Boolean = phoneLink?.connected
        ?: (HayTvPhoneRemote.hasLiveScreenScope(phoneHash) &&
            (HayTvPhoneRemote.localLive(phoneHash) || HayCastRelayClient.isConnected()))

    private fun displayCaptureSize(): HayCastScreenPolicy.Size {
        val metrics = DisplayMetrics()
        @Suppress("DEPRECATION")
        (getSystemService(Context.WINDOW_SERVICE) as WindowManager).defaultDisplay.getRealMetrics(metrics)
        return HayCastScreenPolicy.size(metrics.widthPixels, metrics.heightPixels)
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        // Android 14 reports the selected capture region through onCapturedContentResize.
        if (Build.VERSION.SDK_INT < 34) resizeCapture(displayCaptureSize())
    }

    private fun resizeCapture(next: HayCastScreenPolicy.Size) {
        if (stopped || capturer == null || next == captureSize || !streamAuthorized()) return
        try {
            // WebRTC resizes the active VirtualDisplay; never request/reuse a new consent token.
            capturer?.changeCaptureFormat(next.width, next.height, 30)
            captureSize = next
        } catch (_: Exception) {
            // Older device/library combinations may reject resize; stop and require fresh consent.
            stopStreaming("stream_error")
        }
    }

    private fun applyVideoQuality(profile: String) {
        val sender = videoSender ?: return
        currentProfile = profile.takeIf { it in setOf("auto", "low", "medium", "high") } ?: "auto"
        val limit = HayCastScreenPolicy.profile(currentProfile)
        val parameters = sender.parameters
        val encoding = parameters.encodings.firstOrNull() ?: return
        encoding.maxBitrateBps = limit.bitrate
        encoding.maxFramerate = limit.fps
        encoding.scaleResolutionDownBy = limit.scale
        if (!runCatching { sender.setParameters(parameters) }.getOrDefault(false)) {
            android.util.Log.w(TAG, "Video quality profile could not be applied")
            sendSignal("ice", JSONObject().put("type", "quality_unavailable"))
        }
    }

    private fun createOffer() {
        val connection = peer ?: return
        connection.createOffer(object : SdpObserver {
            override fun onCreateSuccess(description: SessionDescription?) {
                if (description == null) {
                    mainHandler.post { stopStreaming("stream_error") }
                    return
                }
                connection.setLocalDescription(object : SdpObserver {
                    override fun onCreateSuccess(value: SessionDescription?) = Unit
                    override fun onSetSuccess() { mainHandler.post {
                        if (stopped) return@post
                        if (!sendSignal("offer", JSONObject().put("type", "offer").put("sdp", description.description))) {
                            stopStreaming("stream_error")
                            return@post
                        }
                        offerSent = true
                        val delivered = pendingLocalSignals.all { sendSignal("ice", it) }
                        pendingLocalSignals.clear()
                        if (!delivered) stopStreaming("stream_error")
                    } }
                    override fun onCreateFailure(error: String?) { mainHandler.post { stopStreaming("stream_error") } }
                    override fun onSetFailure(error: String?) { mainHandler.post { stopStreaming("stream_error") } }
                }, description)
            }
            override fun onSetSuccess() = Unit
            override fun onCreateFailure(error: String?) {
                mainHandler.post { stopStreaming("stream_error") }
            }
            override fun onSetFailure(error: String?) = Unit
        }, MediaConstraints())
    }

    private fun sendSignal(kind: String, signal: JSONObject): Boolean {
        if (stopped || !streamAuthorized()) return false
        return phoneLink?.send(kind, signal) ?: HayCastRelayClient.sendWebRtcSignal(phoneHash, kind, signal)
    }

    private fun stopStreaming(reason: String = "stream_stopped", notifyPeer: Boolean = true) {
        if (stopped) return
        if (notifyPeer && phoneHash.isNotBlank() && streamAuthorized()) {
            sendSignal("ice", JSONObject().put("type", reason))
        }
        stopped = true
        startGeneration++
        mainHandler.removeCallbacksAndMessages(null)
        phoneLink?.close(notify = false)
        phoneLink = null
        runningHash = ""
        running = false
        getSharedPreferences(PREFS, MODE_PRIVATE).edit().putBoolean(KEY_ACTIVE, false).remove(KEY_PHONE_HASH).apply()
        runCatching { capturer?.stopCapture() }
        runCatching { capturer?.dispose() }
        capturer = null
        runCatching { peer?.close() }
        runCatching { peer?.dispose() }
        peer = null
        remoteDescriptionSet = false
        answerInProgress = false
        disconnectAt = 0L
        synchronized(pendingRemoteCandidates) { pendingRemoteCandidates.clear() }
        pendingLocalSignals.clear()
        offerSent = false
        runCatching { track?.dispose() }
        track = null
        videoSender = null
        runCatching { source?.dispose() }
        source = null
        runCatching { textureHelper?.dispose() }
        textureHelper = null
        runCatching { factory?.dispose() }
        factory = null
        runCatching { egl?.release() }
        egl = null
        serviceScope.cancel()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        stopStreaming()
        super.onDestroy()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, "HayCast canlı ekran aktarımı", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun buildNotification(connected: Boolean = false): Notification {
        val stop = Intent(this, HayCastWebRtcCaptureService::class.java).setAction(ACTION_STOP)
        val pending = PendingIntent.getService(
            this, 7312, stop,
            PendingIntent.FLAG_UPDATE_CURRENT or if (Build.VERSION.SDK_INT >= 23) PendingIntent.FLAG_IMMUTABLE else 0
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("HayCast canlı ekran aktarımı")
            .setContentText(if (!connected) "Ekran yakalama izni alındı • bağlantı kuruluyor" else if (phoneLink == null) "TV ekranı eşleştirilmiş telefona aktarılıyor" else "Telefon ekranı TV’ye aktarılıyor")
            .setOngoing(true)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .addAction(0, "Aktarımı durdur", pending)
            .build()
    }

    private fun Intent.intentExtra(name: String): Intent? =
        if (Build.VERSION.SDK_INT >= 33) getParcelableExtra(name, Intent::class.java) else {
            @Suppress("DEPRECATION")
            getParcelableExtra(name)
        }

    companion object {
        private const val TAG = "HayCastWebRTC"
        private const val PREFS = "haycast_webrtc_capture"
        private const val KEY_ACTIVE = "active"
        private const val KEY_PHONE_HASH = "phone_hash"
        private const val NOTIFICATION_ID = 7312
        private const val CHANNEL_ID = "haycast_webrtc_capture"
        private const val ACTION_START = "com.hayalos.launcher.HAYCAST_WEBRTC_START"
        private const val ACTION_STOP = "com.hayalos.launcher.HAYCAST_WEBRTC_STOP"
        private const val EXTRA_RESULT_CODE = "result_code"
        private const val EXTRA_RESULT_DATA = "result_data"
        private const val EXTRA_PHONE_HASH = "phone_hash"
        private val FACTORY_LOCK = Any()
        @Volatile private var factoryInitialized = false

        @Volatile private var runningHash = ""
        @Volatile private var running = false
        fun isStreaming(@Suppress("UNUSED_PARAMETER") context: Context): Boolean = running

        fun activePhoneHash(@Suppress("UNUSED_PARAMETER") context: Context): String = runningHash

        fun start(context: Context, resultCode: Int, resultData: Intent, phoneHash: String, phoneSender: Boolean = false) {
            val intent = Intent(context, HayCastWebRtcCaptureService::class.java)
                .setAction(ACTION_START)
                .putExtra(EXTRA_RESULT_CODE, resultCode)
                .putExtra(EXTRA_RESULT_DATA, resultData)
                .putExtra(EXTRA_PHONE_HASH, phoneHash)
                .putExtra("phone_sender", phoneSender)
            ContextCompat.startForegroundService(context, intent)
        }

        fun stop(context: Context) {
            if (!running) return
            context.startService(Intent(context, HayCastWebRtcCaptureService::class.java).setAction(ACTION_STOP))
        }
    }
}
