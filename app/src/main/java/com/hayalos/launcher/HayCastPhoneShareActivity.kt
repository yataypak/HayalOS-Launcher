package com.hayalos.launcher

import android.os.Bundle
import android.os.SystemClock
import android.view.Gravity
import android.view.WindowManager
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collect
import org.json.JSONObject
import org.webrtc.DefaultVideoDecoderFactory
import org.webrtc.DefaultVideoEncoderFactory
import org.webrtc.EglBase
import org.webrtc.IceCandidate
import org.webrtc.PeerConnection
import org.webrtc.PeerConnectionFactory
import org.webrtc.RendererCommon
import org.webrtc.SessionDescription
import org.webrtc.SurfaceViewRenderer
import org.webrtc.VideoTrack

/** Receives an explicitly shared phone screen and displays it on the TV, using an approved device scope. */
internal class HayCastPhoneShareActivity : ComponentActivity() {
    private var renderer: SurfaceViewRenderer? = null
    private var egl: EglBase? = null
    private var factory: PeerConnectionFactory? = null
    private var peer: PeerConnection? = null
    private var remoteTrack: VideoTrack? = null
    private var statusLabel: TextView? = null
    private var phoneHash = ""
    private val pendingCandidates = mutableListOf<IceCandidate>()
    private val localCandidates = mutableListOf<JSONObject>()
    @Volatile private var remoteDescriptionReady = false
    @Volatile private var closed = false
    @Volatile private var offerInProgress = false
    private var answerSent = false
    private var lastRemoteSdp = ""
    private var disconnectedAt = 0L
    private var firstFrame = false
    private var fill = false
    private val profiles = listOf("auto", "low", "medium", "high")
    private var qualityIndex = 0
    private var ending = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        phoneHash = intent.getStringExtra(EXTRA_PHONE_HASH).orEmpty()
        val offer = intent.getStringExtra(EXTRA_OFFER).orEmpty()
        if (!isActiveFor(phoneHash) || !authorized() || offer.isBlank() || offer.length > 240_000) {
            finish(); return
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        val root = FrameLayout(this).apply { setBackgroundColor(android.graphics.Color.BLACK) }
        val video = SurfaceViewRenderer(this)
        renderer = video
        val label = TextView(this).apply {
            text = "HayCast • Telefon ekranı bağlantısı kuruluyor…"
            textSize = 14f
            setTextColor(android.graphics.Color.WHITE)
            setPadding(18, 12, 18, 12)
            setBackgroundColor(0xCC000000.toInt())
            accessibilityLiveRegion = android.view.View.ACCESSIBILITY_LIVE_REGION_POLITE
        }
        statusLabel = label
        root.addView(video, FrameLayout.LayoutParams(-1, -1))
        root.addView(label, FrameLayout.LayoutParams(-2, -2, Gravity.TOP or Gravity.START))
        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(8, 8, 8, 8)
            setBackgroundColor(0xCC0C1520.toInt())
        }
        val scaleButton = Button(this).apply {
            text = "Sığdır"
            contentDescription = "Görüntü oranı: Sığdır / doldur"
            setOnClickListener {
                fill = !fill
                renderer?.setScalingType(if (fill) RendererCommon.ScalingType.SCALE_ASPECT_FILL else RendererCommon.ScalingType.SCALE_ASPECT_FIT)
                text = if (fill) "Doldur" else "Sığdır"
            }
        }
        val qualityButton = Button(this).apply {
            text = "Kalite: Oto"
            contentDescription = "Canlı görüntü kalite hedefi"
            setOnClickListener {
                qualityIndex = (qualityIndex + 1) % profiles.size
                val profile = profiles[qualityIndex]
                if (authorized() && HayCastRelayClient.sendWebRtcSignal(phoneHash, "ice", JSONObject().put("type", "quality").put("profile", profile))) {
                    text = "Kalite: " + listOf("Oto", "Düşük", "Orta", "Yüksek")[qualityIndex]
                    showStatus("Kalite hedefi telefona iletildi; gerçek hız ağa ve cihaza bağlı.")
                } else showStatus("Kalite isteği iletilemedi.")
            }
        }
        val stopButton = Button(this).apply {
            text = "Durdur"
            setOnClickListener { end("Telefon ekranı paylaşımı kapatıldı.") }
        }
        listOf(scaleButton, qualityButton, stopButton).forEach {
            it.isFocusable = true
            it.minHeight = (48 * resources.displayMetrics.density).toInt()
            controls.addView(it, LinearLayout.LayoutParams(0, -2, 1f))
        }
        root.addView(controls, FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM))
        setContentView(root)
        stopButton.requestFocus()

        try {
            egl = EglBase.create()
            video.init(egl!!.eglBaseContext, object : RendererCommon.RendererEvents {
                override fun onFirstFrameRendered() { runOnUiThread {
                    if (!closed) {
                        firstFrame = true
                        showStatus("HayCast • Telefon ekranı bağlı. Korumalı görüntüler siyah olabilir; canlı ekran sesi aktarılmaz.")
                    }
                } }
                override fun onFrameResolutionChanged(videoWidth: Int, videoHeight: Int, rotation: Int) { runOnUiThread {
                    if (!closed && videoWidth > 0 && videoHeight > 0)
                        showStatus("HayCast • Telefon ekranı · ${videoWidth}×${videoHeight} • Ses aktarılmaz")
                } }
            })
            video.setEnableHardwareScaler(true)
            video.setMirror(false)
            video.setScalingType(RendererCommon.ScalingType.SCALE_ASPECT_FIT)
            val startedAt = SystemClock.elapsedRealtime()
            lifecycleScope.launch {
                val config = if (HayTvPhoneRemote.localLive(phoneHash)) org.json.JSONArray()
                    else withContext(Dispatchers.IO) { HayCastRelayClient.getIceServers() }
                if (!isFinishing && !closed) try {
                    check(authorized())
                    createPeer(JSONObject(offer), config)
                } catch (_: Exception) {
                    end("Telefon ekranı bağlantısı kurulamadı.")
                }
            }
            lifecycleScope.launch {
                while (!closed && !isFinishing) {
                    delay(1000L)
                    val now = SystemClock.elapsedRealtime()
                    when {
                        !authorized() -> end("Ekran izni iptal edildi veya bağlantı kapandı.")
                        !firstFrame && now - startedAt >= HayCastScreenPolicy.HANDSHAKE_MS -> end("Telefondan görüntü alınamadı. Yeniden paylaşın.")
                        disconnectedAt > 0L && HayCastScreenPolicy.disconnectExpired(disconnectedAt, now) -> end("Telefon ekranı bağlantısı kesildi.")
                    }
                }
            }
        } catch (_: Exception) {
            end("Telefon ekranı görüntüleyici başlatılamadı.")
        }
    }

    private fun authorized(): Boolean = HayTvPhoneRemote.hasLiveScreenScope(phoneHash) &&
        (HayTvPhoneRemote.localLive(phoneHash) || HayCastRelayClient.isConnected())

    private fun showStatus(message: String) { if (!closed) statusLabel?.text = message }
    private fun end(message: String) {
        if (ending || closed) return
        ending = true
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
        finish()
    }

    private fun createPeer(offer: JSONObject, config: org.json.JSONArray) {
        synchronized(FACTORY_LOCK) {
            if (!factoryInitialized) {
                PeerConnectionFactory.initialize(PeerConnectionFactory.InitializationOptions.builder(applicationContext).createInitializationOptions())
                factoryInitialized = true
            }
        }
        val context = egl!!.eglBaseContext
        factory = PeerConnectionFactory.builder()
            .setVideoEncoderFactory(DefaultVideoEncoderFactory(context, true, false))
            .setVideoDecoderFactory(DefaultVideoDecoderFactory(context))
            .createPeerConnectionFactory()
        val iceServers = mutableListOf<PeerConnection.IceServer>()
        for (i in 0 until config.length()) {
            val entry = config.optJSONObject(i) ?: continue
            val urls = entry.optJSONArray("urls") ?: continue
            for (j in 0 until urls.length()) {
                val url = urls.optString(j).takeIf { it.startsWith("stun:") || it.startsWith("turn:") || it.startsWith("turns:") } ?: continue
                val builder = PeerConnection.IceServer.builder(url)
                val username = entry.optString("username")
                val credential = entry.optString("credential")
                if (username.isNotBlank()) builder.setUsername(username)
                if (credential.isNotBlank()) builder.setPassword(credential)
                iceServers += builder.createIceServer()
            }
        }
        if (iceServers.isEmpty() && !HayTvPhoneRemote.localLive(phoneHash))
            iceServers += PeerConnection.IceServer.builder("stun:stun.l.google.com:19302").createIceServer()
        val connection = factory!!.createPeerConnection(PeerConnection.RTCConfiguration(iceServers).apply {
            sdpSemantics = PeerConnection.SdpSemantics.UNIFIED_PLAN
        }, object : PeerConnection.Observer {
            override fun onSignalingChange(state: PeerConnection.SignalingState) = Unit
            override fun onIceConnectionChange(state: PeerConnection.IceConnectionState) {
                if (state == PeerConnection.IceConnectionState.CLOSED) runOnUiThread { end("Telefon ekranı bağlantısı kapandı.") }
            }
            override fun onIceConnectionReceivingChange(receiving: Boolean) = Unit
            override fun onConnectionChange(state: PeerConnection.PeerConnectionState) = runOnUiThread {
                if (closed || ending) return@runOnUiThread
                when (state) {
                    PeerConnection.PeerConnectionState.CONNECTED -> {
                        disconnectedAt = 0L
                        if (!firstFrame) showStatus("Bağlantı kuruldu; ilk görüntü bekleniyor.")
                    }
                    PeerConnection.PeerConnectionState.DISCONNECTED, PeerConnection.PeerConnectionState.FAILED -> {
                        if (disconnectedAt == 0L) disconnectedAt = SystemClock.elapsedRealtime()
                        showStatus("Bağlantı kesildi; kısa süreli yeniden bağlantı bekleniyor.")
                    }
                    PeerConnection.PeerConnectionState.CLOSED -> end("Telefon ekranı bağlantısı kapandı.")
                    else -> Unit
                }
            }
            override fun onIceGatheringChange(state: PeerConnection.IceGatheringState) = Unit
            override fun onIceCandidate(candidate: IceCandidate?) {
                candidate ?: return
                val signal = JSONObject().put("candidate", candidate.sdp).put("sdpMid", candidate.sdpMid).put("sdpMLineIndex", candidate.sdpMLineIndex)
                runOnUiThread {
                    if (closed || ending || !authorized()) return@runOnUiThread
                    if (answerSent) {
                        if (!HayCastRelayClient.sendWebRtcSignal(phoneHash, "ice", signal)) end("TV bağlantı sinyali iletilemedi.")
                    } else if (localCandidates.size < HayCastScreenPolicy.MAX_CANDIDATES) localCandidates.add(signal)
                }
            }
            override fun onIceCandidatesRemoved(candidates: Array<out IceCandidate>?) = Unit
            override fun onAddStream(stream: org.webrtc.MediaStream?) { stream?.videoTracks?.firstOrNull()?.let(::showTrack) }
            override fun onRemoveStream(stream: org.webrtc.MediaStream?) = Unit
            override fun onDataChannel(channel: org.webrtc.DataChannel?) = Unit
            override fun onRenegotiationNeeded() = Unit
            override fun onAddTrack(receiver: org.webrtc.RtpReceiver?, mediaStreams: Array<out org.webrtc.MediaStream>?) {
                (receiver?.track() as? VideoTrack)?.let(::showTrack)
            }
        }) ?: throw IllegalStateException("TV alıcı WebRTC bağlantısı kurulamadı.")
        peer = connection
        handlePhoneOffer(connection, offer)
        lifecycleScope.launch {
            relayEvents.collect { event ->
                if (event.optString("phoneHash") != phoneHash || closed || ending) return@collect
                val signal = event.optJSONObject("signal") ?: return@collect
                when {
                    event.optString("kind") == "offer" && signal.optString("type") == "offer" ->
                        handlePhoneOffer(connection, signal)
                    event.optString("kind") == "ice" && signal.has("candidate") -> {
                        val raw = signal.optString("candidate")
                        val line = signal.optInt("sdpMLineIndex", -1)
                        if (raw.isBlank() || raw.length > 8192 || line !in 0..127) return@collect
                        val candidate = IceCandidate(signal.optString("sdpMid"), line, raw)
                        if (remoteDescriptionReady) connection.addIceCandidate(candidate)
                        else if (pendingCandidates.size < HayCastScreenPolicy.MAX_CANDIDATES) pendingCandidates.add(candidate)
                    }
                    event.optString("kind") == "ice" && signal.optString("type") in setOf("phone_share_stopped", "viewer_disconnected", "stream_stopped") ->
                        end("Telefon ekranı paylaşımı durdu.")
                    event.optString("kind") == "ice" && signal.optString("type") == "stream_error" ->
                        end("Telefon ekranı aktarımı kesildi.")
                    event.optString("kind") == "ice" && signal.optString("type") == "quality_unavailable" ->
                        showStatus("Telefon seçilen kalite hedefini uygulayamadı.")
                }
            }
        }
    }

    private fun validPeer(connection: PeerConnection): Boolean =
        !closed && !ending && peer === connection && authorized()

    private fun handlePhoneOffer(connection: PeerConnection, offer: JSONObject) {
        val sdp = offer.optString("sdp")
        if (!validPeer(connection) || offerInProgress || sdp.isBlank() || sdp.length > 200_000 || sdp == lastRemoteSdp) return
        offerInProgress = true
        if (lastRemoteSdp.isNotBlank()) pendingCandidates.clear()
        lastRemoteSdp = sdp
        remoteDescriptionReady = false
        answerSent = false
        localCandidates.clear()
        val description = SessionDescription(SessionDescription.Type.OFFER, sdp)
        connection.setRemoteDescription(object : org.webrtc.SdpObserver {
            override fun onCreateSuccess(value: SessionDescription?) = Unit
            override fun onSetSuccess() = runOnUiThread {
                if (!validPeer(connection)) return@runOnUiThread
                remoteDescriptionReady = true
                pendingCandidates.forEach { connection.addIceCandidate(it) }
                pendingCandidates.clear()
                connection.createAnswer(object : org.webrtc.SdpObserver {
                    override fun onCreateSuccess(answer: SessionDescription?) = runOnUiThread {
                        if (!validPeer(connection)) return@runOnUiThread
                        if (answer == null) { end("Telefon ekranı yanıtı hazırlanamadı."); return@runOnUiThread }
                        connection.setLocalDescription(object : org.webrtc.SdpObserver {
                            override fun onCreateSuccess(value: SessionDescription?) = Unit
                            override fun onSetSuccess() = runOnUiThread {
                                if (!validPeer(connection)) return@runOnUiThread
                                offerInProgress = false
                                answerSent = HayCastRelayClient.sendWebRtcSignal(phoneHash, "answer", JSONObject().put("type", "answer").put("sdp", answer.description))
                                val sent = answerSent && localCandidates.all { HayCastRelayClient.sendWebRtcSignal(phoneHash, "ice", it) }
                                localCandidates.clear()
                                if (!sent) end("Telefon ekranı için TV yanıtı iletilemedi.")
                            }
                            override fun onCreateFailure(error: String?) = runOnUiThread { end("Telefon ekranı yanıtı hazırlanamadı.") }
                            override fun onSetFailure(error: String?) = runOnUiThread { end("Telefon ekranı yanıtı uygulanamadı.") }
                        }, answer)
                    }
                    override fun onSetSuccess() = Unit
                    override fun onCreateFailure(error: String?) = runOnUiThread { end("Telefon ekranı yanıtı oluşturulamadı.") }
                    override fun onSetFailure(error: String?) = runOnUiThread { end("Telefon ekranı yanıtı oluşturulamadı.") }
                }, org.webrtc.MediaConstraints())
            }
            override fun onCreateFailure(error: String?) = runOnUiThread { end("Telefon ekranı isteği geçersiz.") }
            override fun onSetFailure(error: String?) = runOnUiThread { end("Telefon ekranı isteği uygulanamadı.") }
        }, description)
    }

    private fun showTrack(track: VideoTrack) = runOnUiThread {
        if (closed || ending || !authorized()) return@runOnUiThread
        val target = renderer ?: return@runOnUiThread
        if (remoteTrack === track) return@runOnUiThread
        remoteTrack?.removeSink(target)
        remoteTrack = track
        track.addSink(target)
    }

    override fun onStop() {
        super.onStop()
        if (!isChangingConfigurations && !isFinishing) finish()
    }

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    override fun onDestroy() {
        closed = true
        synchronized(ACTIVE_LOCK) { if (activePhoneHash == phoneHash) {
            active = false; activePhoneHash = ""; relayEvents.resetReplayCache()
        } }
        if (phoneHash.matches(Regex("[a-f0-9]{64}")) && authorized())
            HayCastRelayClient.sendWebRtcSignal(phoneHash, "ice", JSONObject().put("type", "viewer_disconnected"))
        renderer?.let { view -> runCatching { remoteTrack?.removeSink(view) } }
        remoteTrack = null
        pendingCandidates.clear(); localCandidates.clear()
        runCatching { peer?.close() }; runCatching { peer?.dispose() }; peer = null
        runCatching { renderer?.release() }; renderer = null
        runCatching { factory?.dispose() }; factory = null
        runCatching { egl?.release() }; egl = null
        statusLabel = null
        super.onDestroy()
    }

    companion object {
        private const val EXTRA_PHONE_HASH = "phone_hash"
        private const val EXTRA_OFFER = "offer"
        private val FACTORY_LOCK = Any()
        private val ACTIVE_LOCK = Any()
        private val relayEvents = kotlinx.coroutines.flow.MutableSharedFlow<JSONObject>(replay = 64, extraBufferCapacity = 64)
        @Volatile private var active = false
        @Volatile private var activePhoneHash = ""
        @Volatile private var factoryInitialized = false
        fun isActive(): Boolean = active
        fun isActiveFor(phoneHash: String): Boolean = active && activePhoneHash == phoneHash
        fun deliverSignal(event: JSONObject) {
            if (!active || event.optString("phoneHash") != activePhoneHash) return
            relayEvents.tryEmit(JSONObject(event.toString()))
        }

        @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
        fun open(context: android.content.Context, phoneHash: String, offer: JSONObject) {
            val sdp = offer.optString("sdp")
            if (!phoneHash.matches(Regex("[a-f0-9]{64}")) || !HayTvPhoneRemote.hasLiveScreenScope(phoneHash) ||
                offer.optString("type") != "offer" || sdp.isBlank() || sdp.length > 200_000) return
            synchronized(ACTIVE_LOCK) {
                if (active) return
                relayEvents.resetReplayCache()
                activePhoneHash = phoneHash
                active = true
            }
            val intent = android.content.Intent(context, HayCastPhoneShareActivity::class.java)
                .putExtra(EXTRA_PHONE_HASH, phoneHash).putExtra(EXTRA_OFFER, offer.toString())
                .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
            try {
                context.startActivity(intent)
            } catch (error: Exception) {
                synchronized(ACTIVE_LOCK) { active = false; activePhoneHash = ""; relayEvents.resetReplayCache() }
                throw error
            }
        }
    }
}
