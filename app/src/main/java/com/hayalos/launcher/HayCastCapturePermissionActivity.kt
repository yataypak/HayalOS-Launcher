package com.hayalos.launcher

import android.app.Activity
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.os.Bundle
import android.os.SystemClock
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collect
import org.json.JSONObject

/**
 * Shows Android's mandatory MediaProjection consent prompt. One current request,
 * one user-approved system result; disconnect/revocation invalidates a pending request.
 */
internal class HayCastCapturePermissionActivity : ComponentActivity() {
    private val streamPhoneHash get() = intent.getStringExtra(EXTRA_STREAM_PHONE_HASH).orEmpty()
    private val streamRequestId get() = intent.getStringExtra(EXTRA_STREAM_REQUEST_ID).orEmpty()

    private val captureConsent = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val hash = streamPhoneHash
        val live = hash.isNotBlank()
        val authorized = !live || (isPending(hash, streamRequestId) && HayTvPhoneRemote.hasLiveScreenScope(hash))
        if (result.resultCode == Activity.RESULT_OK && result.data != null && authorized &&
            !HayCastWebRtcCaptureService.isStreaming(this) && !HayCastCaptureService.isRecording(this)) {
            runCatching {
                if (live) {
                    HayCastWebRtcCaptureService.start(this, result.resultCode, result.data!!, hash)
                } else {
                    val canCapturePlayback = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q &&
                        checkSelfPermission(android.Manifest.permission.RECORD_AUDIO) == android.content.pm.PackageManager.PERMISSION_GRANTED
                    HayCastCaptureService.start(this, result.resultCode, result.data!!, microphone = false, systemAudio = canCapturePlayback)
                }
            }.onSuccess {
                Toast.makeText(this, if (live) "Ekran izni alındı; canlı bağlantı kuruluyor." else "HayCast ekran kaydı başlatılıyor.", Toast.LENGTH_SHORT).show()
            }.onFailure {
                if (live && HayTvPhoneRemote.hasLiveScreenScope(hash)) signal(hash, "stream_error")
                Toast.makeText(this, "Ekran yakalama başlatılamadı.", Toast.LENGTH_LONG).show()
            }
        } else {
            if (live && authorized) signal(hash, "permission_denied")
            Toast.makeText(this, if (!authorized) "Ekran aktarım isteği sona erdi. Yeniden başlatın." else "Ekran yakalama başlatılmadı.", Toast.LENGTH_SHORT).show()
        }
        if (live) releasePending(hash, streamRequestId)
        finish()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val hash = streamPhoneHash
        val live = hash.isNotBlank()
        if ((live && (!hash.matches(Regex("[a-f0-9]{64}")) || !isPending(hash, streamRequestId) || !HayTvPhoneRemote.hasLiveScreenScope(hash))) ||
            HayCastCaptureService.isRecording(this) || HayCastWebRtcCaptureService.isStreaming(this)) {
            if (live && HayTvPhoneRemote.hasLiveScreenScope(hash)) signal(hash, "stream_busy")
            if (live) releasePending(hash, streamRequestId)
            Toast.makeText(this, "Ekran yakalama isteği geçersiz veya başka bir aktarım etkin.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        setContentView(TextView(this).apply {
            text = if (live) "HayCast canlı ekran aktarımı\nAndroid izin penceresini onaylayın. Ekran paylaşımı özel bilgileri gösterebilir."
                else "HayCast ekran kaydı\nAndroid izin penceresini onaylayın."
            textSize = 18f
            setPadding(32, 32, 32, 32)
            setTextColor(android.graphics.Color.WHITE)
            setBackgroundColor(android.graphics.Color.rgb(12, 20, 30))
        })
        if (live) {
            lifecycleScope.launch {
                HayTvPhoneRemote.relaySignals.collect { event ->
                    if (event.optString("phoneHash") == hash && event.optString("kind") == "ice" &&
                        event.optJSONObject("signal")?.optString("type") == "viewer_disconnected") {
                        releasePending(hash, streamRequestId); finish()
                    }
                }
            }
            lifecycleScope.launch {
                while (!isFinishing) {
                    delay(1000)
                    if (!isPending(hash, streamRequestId) || !HayTvPhoneRemote.hasLiveScreenScope(hash)) {
                        releasePending(hash, streamRequestId); finish(); break
                    }
                }
            }
        }
        // Android delivers a pending ActivityResult across Activity recreation; never open a second prompt.
        if (savedInstanceState == null) runCatching {
            val manager = getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
            captureConsent.launch(manager.createScreenCaptureIntent())
        }.onFailure {
            if (live && HayTvPhoneRemote.hasLiveScreenScope(hash)) signal(hash, "permission_prompt_unavailable")
            if (live) releasePending(hash, streamRequestId)
            finish()
        }
    }

    override fun onDestroy() {
        if (isFinishing && streamPhoneHash.isNotBlank()) releasePending(streamPhoneHash, streamRequestId)
        super.onDestroy()
    }

    companion object {
        private const val EXTRA_STREAM_PHONE_HASH = "haycast_stream_phone_hash"
        private const val EXTRA_STREAM_REQUEST_ID = "haycast_stream_request_id"
        private var pendingPhone = ""
        private var pendingRequest = ""
        private var pendingAt = 0L

        @Synchronized private fun isPending(hash: String, request: String): Boolean =
            request.isNotBlank() && pendingPhone == hash && pendingRequest == request &&
                HayCastScreenPolicy.consentPending(pendingAt, SystemClock.elapsedRealtime())

        @Synchronized private fun reservePending(hash: String): String? {
            if (pendingPhone.isNotBlank() && HayCastScreenPolicy.consentPending(pendingAt, SystemClock.elapsedRealtime())) return null
            pendingPhone = hash
            pendingRequest = java.util.UUID.randomUUID().toString()
            pendingAt = SystemClock.elapsedRealtime()
            return pendingRequest
        }

        @Synchronized private fun samePendingPhone(hash: String): Boolean =
            pendingPhone == hash && HayCastScreenPolicy.consentPending(pendingAt, SystemClock.elapsedRealtime())

        @Synchronized private fun releasePending(hash: String, request: String) {
            if (pendingPhone == hash && pendingRequest == request) { pendingPhone = ""; pendingRequest = ""; pendingAt = 0L }
        }

        private fun signal(hash: String, type: String) =
            HayCastRelayClient.sendWebRtcSignal(hash, "ice", JSONObject().put("type", type))

        fun requestLiveStreamConsent(context: android.content.Context, phoneHash: String) {
            if (!phoneHash.matches(Regex("[a-f0-9]{64}")) || !HayTvPhoneRemote.hasLiveScreenScope(phoneHash)) return
            if (HayCastWebRtcCaptureService.isStreaming(context) || HayCastCaptureService.isRecording(context)) {
                signal(phoneHash, "stream_busy"); return
            }
            val request = reservePending(phoneHash)
            if (request == null) {
                if (!samePendingPhone(phoneHash)) signal(phoneHash, "stream_busy")
                return
            }
            val intent = Intent(context, HayCastCapturePermissionActivity::class.java)
                .putExtra(EXTRA_STREAM_PHONE_HASH, phoneHash).putExtra(EXTRA_STREAM_REQUEST_ID, request)
            if (context !is Activity) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            try { context.startActivity(intent) }
            catch (error: Exception) { releasePending(phoneHash, request); throw error }
        }
    }
}
