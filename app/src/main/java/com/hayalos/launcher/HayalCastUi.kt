package com.hayalos.launcher

import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.CastConnected
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.mediarouter.media.MediaRouteSelector
import androidx.mediarouter.media.MediaRouter
import com.google.android.gms.cast.CastMediaControlIntent
import com.google.android.gms.cast.MediaSeekOptions
import com.google.android.gms.cast.MediaStatus
import com.google.android.gms.cast.framework.CastSession
import com.google.android.gms.cast.framework.SessionManagerListener
import kotlinx.coroutines.delay

internal data class HayalCastRouteInfo(
    val id: String,
    val name: String,
    val description: String,
    val isSelected: Boolean,
    val isConnected: Boolean
)

internal data class HayalCastUiState(
    val gmsAvailable: Boolean = false,
    val receiverModeLabel: String = HayalCastSender.receiverModeLabel(),
    val discoveryActive: Boolean = false,
    val routes: List<HayalCastRouteInfo> = emptyList(),
    val connectedDeviceName: String = "",
    val isPlaying: Boolean = false,
    val isMuted: Boolean = false,
    val volumePercent: Int = 100,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val mediaTitle: String = "",
    val statusMessage: String = "",
    val isLoadingMedia: Boolean = false,
    val statusIsError: Boolean = false
) {
    val isConnected: Boolean get() = connectedDeviceName.isNotBlank()
}

/**
 * Manages real Google Cast receiver discovery, session connection, media loading,
 * and remote playback controls on top of Play Services Cast Framework + MediaRouter.
 */
internal class HayalCastController(private val context: Context) {
    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private val gmsAvailable = HayalCastSender.isPlayServicesAvailable(appContext)
    private val mediaRouter: MediaRouter? = if (gmsAvailable) {
        runCatching { MediaRouter.getInstance(appContext) }.getOrNull()
    } else null
    private val selector: MediaRouteSelector = MediaRouteSelector.Builder()
        .addControlCategory(
            CastMediaControlIntent.categoryForCast(HayalCastSender.effectiveReceiverAppId())
        )
        .build()

    var state by mutableStateOf(
        HayalCastUiState(
            gmsAvailable = gmsAvailable,
            receiverModeLabel = HayalCastSender.receiverModeLabel(),
            statusMessage = if (gmsAvailable) {
                "Google Cast alıcılarını aramak için Yenile’ye basın."
            } else {
                "Bu cihazda Google Play Services Cast kullanılamıyor; HayCast yerel/röle bağlantısını kullanabilirsiniz."
            }
        )
    )
        private set

    private var callbackRegistered = false
    private var sessionListenerRegistered = false

    private val routerCallback = object : MediaRouter.Callback() {
        override fun onRouteAdded(router: MediaRouter, route: MediaRouter.RouteInfo) = syncState()
        override fun onRouteRemoved(router: MediaRouter, route: MediaRouter.RouteInfo) = syncState()
        override fun onRouteChanged(router: MediaRouter, route: MediaRouter.RouteInfo) = syncState()
        override fun onRouteSelected(router: MediaRouter, route: MediaRouter.RouteInfo, reason: Int) = syncState()
        override fun onRouteUnselected(router: MediaRouter, route: MediaRouter.RouteInfo, reason: Int) = syncState()
    }

    private val sessionListener = object : SessionManagerListener<CastSession> {
        override fun onSessionStarting(session: CastSession) {
            updateStatus("Cast bağlantısı kuruluyor…")
        }

        override fun onSessionStarted(session: CastSession, sessionId: String) {
            syncState("Google Cast bağlandı: ${session.castDevice?.friendlyName.orEmpty()}")
        }

        override fun onSessionStartFailed(session: CastSession, error: Int) {
            syncState("Cast bağlantısı kurulamadı (kod: $error).")
        }

        override fun onSessionEnding(session: CastSession) {
            updateStatus("Cast bağlantısı kapatılıyor…")
        }

        override fun onSessionEnded(session: CastSession, error: Int) {
            syncState("Cast bağlantısı kapatıldı.")
        }

        override fun onSessionResuming(session: CastSession, sessionId: String) {
            updateStatus("Cast oturumu sürdürülüyor…")
        }

        override fun onSessionResumed(session: CastSession, wasSuspended: Boolean) {
            syncState("Cast oturumu yeniden bağlandı.")
        }

        override fun onSessionResumeFailed(session: CastSession, error: Int) {
            syncState("Cast oturumu geri yüklenemedi (kod: $error).")
        }

        override fun onSessionSuspended(session: CastSession, reason: Int) {
            syncState("Cast bağlantısı askıya alındı.")
        }
    }

    private fun updateStatus(message: String) {
        mainHandler.post { state = state.copy(statusMessage = message) }
    }

    private fun currentSession(): CastSession? =
        HayalCastSender.castContextOrNull(appContext)?.sessionManager?.currentCastSession

    fun startDiscovery() {
        mainHandler.post {
            val router = mediaRouter
            if (!gmsAvailable || router == null) {
                state = state.copy(
                    discoveryActive = false,
                    statusMessage = "Bu cihazda Google Play Services Cast kullanılamıyor; HayCast yerel/röle bağlantısını kullanabilirsiniz."
                )
                return@post
            }
            if (!callbackRegistered) {
                runCatching {
                    router.addCallback(
                        selector,
                        routerCallback,
                        MediaRouter.CALLBACK_FLAG_PERFORM_ACTIVE_SCAN or
                            MediaRouter.CALLBACK_FLAG_REQUEST_DISCOVERY
                    )
                    callbackRegistered = true
                }.onFailure { err ->
                    state = state.copy(statusMessage = "Cast taraması başlatılamadı: ${err.message ?: "bilinmeyen hata"}")
                    return@post
                }
            }
            if (!sessionListenerRegistered) {
                runCatching {
                    HayalCastSender.castContextOrNull(appContext)
                        ?.sessionManager
                        ?.addSessionManagerListener(sessionListener, CastSession::class.java)
                    sessionListenerRegistered = true
                }
            }
            syncState("Aynı ağdaki Google Cast cihazları aranıyor…")
        }
    }

    fun stopDiscovery() {
        mainHandler.post {
            val router = mediaRouter
            if (callbackRegistered && router != null) {
                runCatching { router.removeCallback(routerCallback) }
                callbackRegistered = false
            }
            if (sessionListenerRegistered) {
                runCatching {
                    HayalCastSender.castContextOrNull(appContext)
                        ?.sessionManager
                        ?.removeSessionManagerListener(sessionListener, CastSession::class.java)
                }
                sessionListenerRegistered = false
            }
            state = state.copy(discoveryActive = false)
        }
    }

    fun refresh() {
        stopDiscovery()
        startDiscovery()
    }

    fun connectRoute(routeId: String) {
        mainHandler.post {
            val router = mediaRouter ?: return@post
            val target = router.routes.firstOrNull { it.id == routeId }
            if (target == null) {
                updateStatus("Seçilen Cast cihazı artık ağda görünmüyor.")
                syncState()
                return@post
            }
            runCatching {
                router.selectRoute(target)
                updateStatus("${target.name} cihazına bağlanılıyor…")
            }.onFailure { err ->
                updateStatus("Cast seçimi başarısız: ${err.message ?: "bilinmeyen hata"}")
            }
        }
    }

    fun disconnect() {
        mainHandler.post {
            val ctx = HayalCastSender.castContextOrNull(appContext)
            if (ctx != null) {
                runCatching { ctx.sessionManager.endCurrentSession(true) }
            }
            mediaRouter?.let { router ->
                if (!router.selectedRoute.isDefault) {
                    runCatching { router.unselect(MediaRouter.UNSELECT_REASON_STOPPED) }
                }
            }
            syncState("Cast bağlantısı kapatıldı.")
        }
    }

    fun sendMedia(url: String, title: String, mimeType: String, artworkUrl: String? = null, isLive: Boolean = false) {
        HayalCastSender.castMediaUrl(
            context = appContext,
            url = url,
            title = title,
            mimeType = mimeType,
            artworkUrl = artworkUrl,
            isLive = isLive,
            onPending = { pendingMsg ->
                syncState(overrideMessage = pendingMsg, isLoading = true, isError = false)
            },
            onResult = { ok, msg ->
                syncState(overrideMessage = msg, isLoading = false, isError = !ok)
            }
        )
    }

    fun togglePlayPause() {
        mainHandler.post {
            val client = currentSession()?.remoteMediaClient ?: run {
                updateStatus("Aktif Cast medya oturumu yok.")
                return@post
            }
            runCatching { client.togglePlayback() }
                .onSuccess { syncState() }
                .onFailure { updateStatus("Oynat/duraklat gönderilemedi.") }
        }
    }

    fun seekBy(deltaMs: Long) {
        mainHandler.post {
            val client = currentSession()?.remoteMediaClient ?: return@post
            val target = (client.approximateStreamPosition + deltaMs).coerceAtLeast(0L)
            runCatching {
                client.seek(MediaSeekOptions.Builder().setPosition(target).build())
            }.onSuccess { syncState() }
        }
    }

    fun stopPlayback() {
        mainHandler.post {
            val client = currentSession()?.remoteMediaClient ?: return@post
            runCatching { client.stop() }
                .onSuccess { syncState("Cast oynatımı durduruldu.") }
        }
    }

    fun adjustVolume(delta: Double) {
        mainHandler.post {
            val session = currentSession() ?: return@post
            val next = (session.volume + delta).coerceIn(0.0, 1.0)
            runCatching { session.volume = next }
                .onSuccess { syncState() }
        }
    }

    fun toggleMute() {
        mainHandler.post {
            val session = currentSession() ?: return@post
            runCatching { session.isMute = !session.isMute }
                .onSuccess { syncState() }
        }
    }

    fun syncState(
        overrideMessage: String? = null,
        isLoading: Boolean = state.isLoadingMedia,
        isError: Boolean? = null
    ) {
        val router = mediaRouter
        val discovered = router?.routes.orEmpty()
            .filter { !it.isDefault && it.matchesSelector(selector) }
            .distinctBy { it.id }
            .map { route ->
                HayalCastRouteInfo(
                    id = route.id,
                    name = route.name.orEmpty().ifBlank { "Cast Cihazı" },
                    description = route.description.orEmpty(),
                    isSelected = route.isSelected,
                    isConnected = route.isSelected && currentSession()?.isConnected == true
                )
            }
        val session = currentSession()
        val remote = session?.remoteMediaClient
        val mediaStatus = remote?.mediaStatus
        val connectedName = session?.takeIf { it.isConnected }?.castDevice?.friendlyName.orEmpty()
        val isPlaying = mediaStatus?.playerState == MediaStatus.PLAYER_STATE_PLAYING ||
            mediaStatus?.playerState == MediaStatus.PLAYER_STATE_BUFFERING
        val mediaTitle = remote?.mediaInfo?.metadata?.getString(
            com.google.android.gms.cast.MediaMetadata.KEY_TITLE
        ).orEmpty()
        val volumePercent = session?.let { (it.volume * 100.0).toInt().coerceIn(0, 100) } ?: 100
        val keepStickyMessage = overrideMessage == null && (state.statusIsError || state.isLoadingMedia) && connectedName.isNotBlank()
        val nextMessage = when {
            overrideMessage != null -> overrideMessage
            keepStickyMessage -> state.statusMessage
            connectedName.isNotBlank() -> "Bağlı cihaz: $connectedName"
            discovered.isNotEmpty() -> "${discovered.size} Google Cast cihazı bulundu."
            gmsAvailable -> "Aynı ağda Cast cihazı bulunamadı."
            else -> state.statusMessage
        }
        val nextError = when {
            isError != null -> isError
            connectedName.isBlank() -> false
            keepStickyMessage -> state.statusIsError
            else -> false
        }
        val nextLoading = if (connectedName.isBlank()) false else isLoading
        state = HayalCastUiState(
            gmsAvailable = gmsAvailable,
            receiverModeLabel = HayalCastSender.receiverModeLabel(),
            discoveryActive = callbackRegistered,
            routes = discovered,
            connectedDeviceName = connectedName,
            isPlaying = isPlaying,
            isMuted = session?.isMute == true,
            volumePercent = volumePercent,
            positionMs = remote?.approximateStreamPosition?.coerceAtLeast(0L) ?: 0L,
            durationMs = remote?.streamDuration?.coerceAtLeast(0L) ?: 0L,
            mediaTitle = mediaTitle,
            statusMessage = nextMessage,
            isLoadingMedia = nextLoading,
            statusIsError = nextError
        )
    }
}

@Composable
internal fun rememberHayalCastController(): HayalCastController {
    val context = LocalContext.current
    val controller = remember(context.applicationContext) { HayalCastController(context) }
    DisposableEffect(controller) {
        controller.startDiscovery()
        onDispose { controller.stopDiscovery() }
    }
    LaunchedEffect(controller, controller.state.isConnected) {
        while (controller.state.isConnected) {
            controller.syncState()
            delay(1000L)
        }
    }
    return controller
}

internal fun inferCastMimeType(url: String, isLive: Boolean = false): String {
    val clean = url.substringBefore('?').lowercase()
    return when {
        clean.endsWith(".m3u8") -> "application/vnd.apple.mpegurl"
        clean.endsWith(".mpd") -> "application/dash+xml"
        clean.endsWith(".mp3") -> "audio/mpeg"
        clean.endsWith(".m4a") || clean.endsWith(".aac") -> "audio/mp4"
        clean.endsWith(".ogg") || clean.endsWith(".opus") -> "audio/ogg"
        isLive -> "application/vnd.apple.mpegurl"
        else -> "video/mp4"
    }
}

private fun formatCastTime(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val mins = totalSec / 60L
    val secs = totalSec % 60L
    return "%d:%02d".format(mins, secs)
}

@Composable
internal fun HayalCastPanel(
    controller: HayalCastController,
    theme: AppTheme,
    activeMediaUrl: String = "",
    activeMediaTitle: String = "",
    activeMediaMimeType: String = "",
    activeMediaIsLive: Boolean = false,
    darkDialog: Boolean = false,
    modifier: Modifier = Modifier
) {
    val state = controller.state
    val ink = if (darkDialog) Color.White else homeInk(theme)
    val muted = if (darkDialog) Color(0xFFB6C2D4) else homeMuted(theme)
    val accent = if (darkDialog) Color(0xFF9ED5E2) else homeCardOutline(theme)
    val panelMod = if (darkDialog) {
        modifier.fillMaxWidth()
    } else {
        modifier
            .fillMaxWidth()
            .background(hayalSurfaceBrush(theme), RoundedCornerShape(10.dp))
            .border(1.dp, hayalOutline(theme), RoundedCornerShape(10.dp))
            .artFrame(theme)
            .padding(16.dp)
    }

    Column(panelMod, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                if (state.isConnected) Icons.Rounded.CastConnected else Icons.Rounded.Cast,
                contentDescription = "Google Cast durumu",
                tint = if (state.isConnected) Color(0xFF7BE3A7) else accent,
                modifier = Modifier.size(20.dp)
            )
            Column(Modifier.weight(1f)) {
                Text(
                    "GOOGLE CAST / CHROMECAST",
                    color = accent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    state.receiverModeLabel,
                    color = muted,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = { controller.refresh() },
                modifier = Modifier.testTag("cast_discover_button")
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Cast cihazlarını yeniden ara", tint = ink)
            }
        }

        Text(
            state.statusMessage,
            color = when {
                state.statusIsError -> Color(0xFFFF9B9B)
                state.isLoadingMedia -> accent
                else -> ink
            },
            fontSize = 12.sp
        )

        if (!state.gmsAvailable) {
            Text(
                "Alternatif olarak yukarıdaki HayCast yerel ağ ve röle bağlantısı kullanılabilir.",
                color = muted,
                fontSize = 11.sp
            )
            return@Column
        }

        if (state.routes.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                state.routes.forEach { route ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .background(Color.White.copy(alpha = 0.06f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(route.name, color = ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            if (route.description.isNotBlank()) {
                                Text(route.description, color = muted, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        if (route.isConnected) {
                            OutlinedButton(
                                onClick = { controller.disconnect() },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("cast_disconnect_button")
                            ) {
                                Text("Kes")
                            }
                        } else {
                            Button(
                                onClick = { controller.connectRoute(route.id) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text(if (route.isSelected) "Bağlanıyor" else "Bağlan")
                            }
                        }
                    }
                }
            }
        }

        if (state.isConnected) {
            if (activeMediaUrl.startsWith("http://") || activeMediaUrl.startsWith("https://")) {
                Button(
                    onClick = {
                        controller.sendMedia(
                            url = activeMediaUrl,
                            title = activeMediaTitle.ifBlank { "HayalOS Medya" },
                            mimeType = activeMediaMimeType.ifBlank { inferCastMimeType(activeMediaUrl, activeMediaIsLive) },
                            isLive = activeMediaIsLive
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("cast_send_media_button")
                ) {
                    Icon(Icons.Rounded.Cast, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        if (activeMediaTitle.isNotBlank()) "Yayınla: $activeMediaTitle" else "Mevcut yayını gönder",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (state.mediaTitle.isNotBlank()) {
                Text("Cast ekranında: ${state.mediaTitle}", color = ink, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
            if (state.durationMs > 0L) {
                val progress = (state.positionMs.toFloat() / state.durationMs.toFloat()).coerceIn(0f, 1f)
                LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(formatCastTime(state.positionMs), color = muted, fontSize = 10.sp)
                    Text(formatCastTime(state.durationMs), color = muted, fontSize = 10.sp)
                }
            }
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { controller.seekBy(-15_000L) }) {
                    Icon(Icons.Rounded.Replay10, contentDescription = "15 saniye geri sar", tint = ink)
                }
                IconButton(
                    onClick = { controller.togglePlayPause() },
                    modifier = Modifier.testTag("cast_play_pause_button")
                ) {
                    Icon(
                        if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (state.isPlaying) "Cast duraklat" else "Cast oynat",
                        tint = ink
                    )
                }
                IconButton(onClick = { controller.seekBy(15_000L) }) {
                    Icon(Icons.Rounded.Forward10, contentDescription = "15 saniye ileri sar", tint = ink)
                }
                IconButton(
                    onClick = { controller.stopPlayback() },
                    modifier = Modifier.testTag("cast_stop_button")
                ) {
                    Icon(Icons.Rounded.Stop, contentDescription = "Cast oynatımını durdur", tint = ink)
                }
            }
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { controller.adjustVolume(-0.1) },
                    modifier = Modifier.testTag("cast_volume_down_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.VolumeDown, contentDescription = "Cast sesi azalt", tint = ink)
                }
                Text("Ses %${state.volumePercent}", color = muted, fontSize = 11.sp)
                IconButton(
                    onClick = { controller.adjustVolume(0.1) },
                    modifier = Modifier.testTag("cast_volume_up_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Cast sesi artır", tint = ink)
                }
                IconButton(
                    onClick = { controller.toggleMute() },
                    modifier = Modifier.testTag("cast_mute_button")
                ) {
                    Icon(
                        if (state.isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = if (state.isMuted) "Cast sesini aç" else "Cast sessize al",
                        tint = if (state.isMuted) Color(0xFFFF9B9B) else ink
                    )
                }
            }
        }
    }
}

@Composable
internal fun HayalCastPlayerDialog(
    streamUrl: String,
    title: String,
    isLive: Boolean,
    onOpenHayCast: (() -> Unit)?,
    onDismiss: () -> Unit
) {
    val controller = rememberHayalCastController()
    val theme = LocalTheme.current
    HayTvAlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF101928),
        title = { Text("Google Cast / Chromecast", color = Color.White) },
        text = {
            Column(
                Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HayalCastPanel(
                    controller = controller,
                    theme = theme,
                    activeMediaUrl = streamUrl,
                    activeMediaTitle = title,
                    activeMediaMimeType = inferCastMimeType(streamUrl, isLive),
                    activeMediaIsLive = isLive,
                    darkDialog = true
                )
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (onOpenHayCast != null) {
                    HayTvTextButton(onClick = {
                        onDismiss()
                        onOpenHayCast()
                    }) { Text("HayCast ekranı") }
                }
                HayTvTextButton(onClick = onDismiss) { Text("Kapat") }
            }
        }
    )
}
