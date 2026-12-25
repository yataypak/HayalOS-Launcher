package com.hayalos.launcher

import android.app.Activity
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.os.Bundle
import android.widget.Toast
import android.os.Handler
import android.os.Looper
import java.util.concurrent.atomic.AtomicBoolean
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID
import java.util.concurrent.TimeUnit

/** Android browsers generally don't expose getDisplayMedia. Use a single-use
 * HayCast ticket, a visible destination check and the system capture prompt. */
internal class HayCastPhoneSenderActivity : ComponentActivity() {
    private var session: PhoneBroadcast? = null
    private val consent = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val link = session
        val data = result.data
        if (result.resultCode == Activity.RESULT_OK && data != null && link != null &&
            link.connected && !HayCastWebRtcCaptureService.isStreaming(this)) {
            runCatching {
                check(PhoneBroadcast.offerPending(link))
                HayCastWebRtcCaptureService.start(this, result.resultCode, data, link.id, phoneSender = true)
                session = null
            }.onFailure {
                PhoneBroadcast.discardPending(link)
                Toast.makeText(this, "Ekran aktarımı başlatılamadı.", Toast.LENGTH_LONG).show()
            }
        } else {
            Toast.makeText(this, "Ekran paylaşımı başlatılmadı. Yeni izin almak için HayCast'tan yeniden açın.", Toast.LENGTH_SHORT).show()
        }
        finish()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val uri = intent.data
        val parts = uri?.pathSegments.orEmpty()
        if (savedInstanceState != null || intent.action != Intent.ACTION_VIEW ||
            uri?.scheme != "haycast" || uri.authority != "share" || parts.size != 2 ||
            !parts[0].matches(Regex("[a-f0-9]{32}")) || !parts[1].matches(Regex("[a-f0-9]{64}")) ||
            PhoneBroadcast.pending != null || HayCastWebRtcCaptureService.isStreaming(this)) {
            finish()
            return
        }
        intent.data = null
        val room = parts[0]
        android.app.AlertDialog.Builder(this)
            .setTitle("Telefon ekranını TV’ye paylaş")
            .setMessage("TV kodu  ${room.takeLast(6)}\n\nHayCast kumandasındaki kodla eşleştiğini kontrol et. Ekrandaki bildirimler ve özel bilgiler de görülebilir. Ses aktarılmaz; korumalı içerik siyah görünebilir. Android bildirimiyle durdurabilirsin.")
            .setNegativeButton("Vazgeç") { _, _ -> finish() }
            .setOnCancelListener { finish() }
            .setPositiveButton("Kod eşleşiyor") { _, _ ->
                val link = PhoneBroadcast()
                session = link
                link.open(room, parts[1]) { ok ->
                    runOnUiThread {
                        if (isFinishing || isDestroyed || session !== link) return@runOnUiThread
                        if (ok) {
                            runCatching {
                                val manager = getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
                                consent.launch(manager.createScreenCaptureIntent())
                            }.onFailure { Toast.makeText(this, "Android ekran izni açılamadı.", Toast.LENGTH_LONG).show(); finish() }
                        } else {
                            Toast.makeText(this, "Bağlantı kapandı. HayCast kumandasından tekrar başlat.", Toast.LENGTH_LONG).show()
                            finish()
                        }
                    }
                }
            }.show()
    }

    override fun onDestroy() {
        session?.close()
        super.onDestroy()
    }
}

internal class PhoneBroadcast {
    val id = (UUID.randomUUID().toString() + UUID.randomUUID().toString()).replace("-", "")
    @Volatile var connected = false
    @Volatile var servers = JSONArray()
    @Volatile var onClosed: (() -> Unit)? = null
    @Volatile private var socket: WebSocket? = null
    private val closed = AtomicBoolean(false)
    private val deadline = Handler(Looper.getMainLooper())
    private val opened = AtomicBoolean(false)

    fun open(room: String, ticket: String, ready: (Boolean) -> Unit) {
        val request = Request.Builder()
            .url("wss://haycast-relay.hayalos-relay.workers.dev/v1/$room/?role=phone&ticket=$ticket").build()
        socket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                if (closed.get() || !opened.compareAndSet(false, true)) {
                    webSocket.close(1000, null); return
                }
                deadline.removeCallbacksAndMessages(null)
                connected = true
                ready(true)
            }
            override fun onMessage(webSocket: WebSocket, text: String) {
                if (closed.get() || text.length > 241000) return
                val message = runCatching { JSONObject(text) }.getOrNull() ?: return
                when (message.optString("type")) {
                    "ice_servers" -> servers = message.optJSONArray("iceServers") ?: JSONArray()
                    "webrtc_signal" -> if (message.optString("kind") in setOf("answer","ice")) {
                        HayTvPhoneRemote.publishRelaySignal(message.put("phoneHash", id))
                    }
                    "webrtc_signal_status" -> if (message.optString("status") == "tv_offline") lost()
                }
            }
            private fun lost() {
                if (!closed.compareAndSet(false, true)) return
                deadline.removeCallbacksAndMessages(null)
                connected = false
                discardPending(this@PhoneBroadcast)
                socket?.cancel()
                onClosed?.invoke() ?: ready(false)
            }
            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) = lost()
            override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                webSocket.close(1000, null)
                lost()
            }
            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) = lost()
        })
        deadline.postDelayed({
            if (!opened.get() && closed.compareAndSet(false, true)) {
                connected = false
                socket?.cancel()
                ready(false)
            }
        }, 12_000L)
    }

    fun send(kind: String, signal: JSONObject): Boolean {
        if (!connected || closed.get()) return false
        return socket?.send(JSONObject().put("type","webrtc_signal")
            .put("kind",kind).put("signal",signal).toString()) == true
    }

    fun close(notify: Boolean = true) {
        if (!closed.compareAndSet(false, true)) return
        deadline.removeCallbacksAndMessages(null)
        if (notify && connected) socket?.send(JSONObject().put("type", "webrtc_signal").put("kind", "ice")
            .put("signal", JSONObject().put("type", "phone_share_stopped")).toString())
        connected = false
        onClosed = null
        discardPending(this)
        socket?.close(1000, null)
        socket = null
    }

    companion object {
        @Volatile var pending: PhoneBroadcast? = null
            private set

        @Synchronized fun offerPending(link: PhoneBroadcast): Boolean {
            if (pending != null || !link.connected || link.closed.get()) return false
            pending = link
            // Release a claimed ticket if Android never starts the foreground service.
            link.deadline.postDelayed({
                if (discardPending(link)) link.close()
            }, 15_000L)
            return true
        }

        @Synchronized fun claimPending(id: String): PhoneBroadcast? {
            val link = pending?.takeIf { it.id == id } ?: return null
            pending = null
            link.deadline.removeCallbacksAndMessages(null)
            return link.takeIf { it.connected && !it.closed.get() }
        }

        @Synchronized fun discardPending(link: PhoneBroadcast): Boolean {
            if (pending !== link) return false
            pending = null
            return true
        }

        private val client = OkHttpClient.Builder().followRedirects(false).pingInterval(15, TimeUnit.SECONDS)
            .connectTimeout(12, TimeUnit.SECONDS).build()
    }
}
