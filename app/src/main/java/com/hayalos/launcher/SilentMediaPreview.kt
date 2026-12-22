package com.hayalos.launcher

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier

internal object HayalTrailerRepository {
    suspend fun findLatestTrailer(context: Context, title: String, kind: String): String? {
        val metadata = HayalMediaDetailMetadata.load(
            kind, title, "", "", HayalMediaDetailMetadata.token(context)
        )
        return metadata?.trailer?.let(HayalTrailerSupport::cleanVideoId)
            ?: HayalDetailDiscovery.youtube(context, title, metadata?.originalTitle.orEmpty(),
                metadata?.year.orEmpty(), kind).firstOrNull { !it.fullMovie }?.id
    }
}

/** Yalnızca kart odaktayken/üzerindeyken sessiz fragman oynatır; ayrılınca view serbest bırakılır. */
@Composable
internal fun SilentYouTubeTrailerPreview(videoId: String, modifier: Modifier = Modifier) {
    // A detail dialog or another app owns focus. Dispose the muted WebView as well.
    if (!androidx.compose.ui.platform.LocalWindowInfo.current.isWindowFocused) return
    val cleanId = remember(videoId) { HayalTrailerSupport.cleanVideoId(videoId) } ?: return
    val token = remember(cleanId) { Any() }
    androidx.compose.runtime.LaunchedEffect(token) { CardPreviewCoordinator.claim(token) }
    DisposableEffect(token) { onDispose { CardPreviewCoordinator.release(token) } }
    val failed = remember(cleanId) { mutableStateOf(false) }
    if (CardPreviewCoordinator.isActive(token) && !failed.value) {
        val started = remember(cleanId) { mutableStateOf(false) }
        androidx.compose.runtime.LaunchedEffect(cleanId) {
            kotlinx.coroutines.delay(HayalTrailerSupport.DEFAULT_TIMEOUT_MS)
            if (!started.value) failed.value = true
        }
        YouTubeStreamSurface(
            videoId = cleanId,
            autoPlay = true,
            embeddedTrailer = true,
            mutedPreview = true,
            surfaceModifier = modifier,
            onPlayerReady = {},
            onTap = {},
            onPlayerError = { failed.value = true },
            onCurrentSecond = { if (it > 0f) started.value = true }
        )
    }
}
