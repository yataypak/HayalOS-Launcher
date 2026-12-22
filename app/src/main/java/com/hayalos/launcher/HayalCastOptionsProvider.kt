package com.hayalos.launcher

import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import com.google.android.gms.cast.CastMediaControlIntent
import com.google.android.gms.cast.MediaInfo
import com.google.android.gms.cast.MediaLoadRequestData
import com.google.android.gms.cast.MediaMetadata
import com.google.android.gms.cast.framework.CastContext
import com.google.android.gms.cast.framework.CastOptions
import com.google.android.gms.cast.framework.OptionsProvider
import com.google.android.gms.cast.framework.SessionProvider
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.google.android.gms.common.images.WebImage

/**
 * Google Cast Framework [OptionsProvider].
 *
 * Uses `BuildConfig.GOOGLE_CAST_RECEIVER_ID` when a custom styled/web Receiver App ID is
 * configured via `HAYALOS_GOOGLE_CAST_RECEIVER_ID`; otherwise falls back to Google's built-in
 * official Default Media Receiver (`CC1AD845`).
 *
 * Instantiated by Google Play Services via reflection from AndroidManifest `<meta-data>`.
 */
class HayalCastOptionsProvider : OptionsProvider {
    override fun getCastOptions(context: Context): CastOptions {
        val receiverId = HayalCastSender.effectiveReceiverAppId()
        return CastOptions.Builder()
            .setReceiverApplicationId(receiverId)
            .setResumeSavedSession(true)
            .setStopReceiverApplicationWhenEndingSession(false)
            .build()
    }

    override fun getAdditionalSessionProviders(context: Context): List<SessionProvider>? = null
}

/**
 * Safe wrapper around the official Google Cast SDK so devices without Google Play Services
 * (e.g. AOSP TV boxes or Fire TV) never crash and fall back to HayCast local/relay transport.
 */
object HayalCastSender {
    const val DEFAULT_MEDIA_RECEIVER_ID: String =
        CastMediaControlIntent.DEFAULT_MEDIA_RECEIVER_APPLICATION_ID

    fun hasCustomReceiverId(): Boolean = BuildConfig.GOOGLE_CAST_RECEIVER_ID.isNotBlank()

    fun effectiveReceiverAppId(): String =
        BuildConfig.GOOGLE_CAST_RECEIVER_ID.trim().ifBlank { DEFAULT_MEDIA_RECEIVER_ID }

    fun receiverModeLabel(): String =
        if (hasCustomReceiverId()) {
            "Özel Alıcı (${effectiveReceiverAppId()})"
        } else {
            "Varsayılan Medya Alıcısı ($DEFAULT_MEDIA_RECEIVER_ID)"
        }

    fun isPlayServicesAvailable(context: Context): Boolean = runCatching {
        GoogleApiAvailability.getInstance()
            .isGooglePlayServicesAvailable(context.applicationContext) == ConnectionResult.SUCCESS
    }.getOrDefault(false)

    fun castContextOrNull(context: Context): CastContext? {
        if (!isPlayServicesAvailable(context)) return null
        return runCatching { CastContext.getSharedInstance(context.applicationContext) }.getOrNull()
    }

    /**
     * Loads a remote HTTP/HTTPS media stream onto the currently active Google Cast session.
     * Returns `true` when the load request was submitted to a connected Cast receiver.
     */
    fun castMediaUrl(
        context: Context,
        url: String,
        title: String,
        mimeType: String,
        artworkUrl: String? = null,
        isLive: Boolean = false,
        onResult: ((Boolean, String) -> Unit)? = null
    ) {
        val cleanUrl = url.trim()
        if (cleanUrl.isBlank() || (!cleanUrl.startsWith("http://") && !cleanUrl.startsWith("https://"))) {
            onResult?.invoke(false, "Google Cast için geçerli bir HTTP/HTTPS medya adresi gerekli.")
            return
        }
        val mainHandler = Handler(Looper.getMainLooper())
        mainHandler.post {
            val ctx = castContextOrNull(context)
            if (ctx == null) {
                onResult?.invoke(false, "Bu cihazda Google Play Services Cast kullanılamıyor; HayCast yerel/röle bağlantısını kullanın.")
                return@post
            }
            val session = runCatching { ctx.sessionManager.currentCastSession }.getOrNull()
            val remoteClient = session?.remoteMediaClient
            if (remoteClient == null) {
                onResult?.invoke(false, "Bağlı Google Cast alıcısı bulunamadı.")
                return@post
            }
            val safeMime = mimeType.trim().ifBlank { "video/mp4" }
            val mediaType = if (safeMime.startsWith("audio/")) {
                MediaMetadata.MEDIA_TYPE_MUSIC_TRACK
            } else {
                MediaMetadata.MEDIA_TYPE_MOVIE
            }
            val metadata = MediaMetadata(mediaType).apply {
                putString(MediaMetadata.KEY_TITLE, title.ifBlank { "HayalOS Medya" })
                artworkUrl?.trim()?.takeIf { it.startsWith("http://") || it.startsWith("https://") }?.let {
                    addImage(WebImage(Uri.parse(it)))
                }
            }
            val streamType = if (isLive) MediaInfo.STREAM_TYPE_LIVE else MediaInfo.STREAM_TYPE_BUFFERED
            val mediaInfo = MediaInfo.Builder(cleanUrl)
                .setStreamType(streamType)
                .setContentType(safeMime)
                .setMetadata(metadata)
                .build()
            val requestData = MediaLoadRequestData.Builder()
                .setMediaInfo(mediaInfo)
                .setAutoplay(true)
                .build()
            runCatching {
                remoteClient.load(requestData)
                onResult?.invoke(true, "Medya Google Cast oturumuna gönderildi.")
            }.onFailure { err ->
                onResult?.invoke(false, "Google Cast yükleme hatası: ${err.message ?: "bilinmeyen hata"}")
            }
        }
    }
}
