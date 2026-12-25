package com.hayalos.launcher

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import java.text.SimpleDateFormat
import java.util.Date

@Composable
internal fun DetailFullscreenTrailerDialog(
    mediaId: String,
    trailerId: String,
    trailerError: String,
    trailerRunning: Boolean,
    trailerEnded: Boolean = false,
    trailerMuted: Boolean,
    trailerSecond: Float,
    candidates: List<TrailerCandidate>,
    onSelectCandidate: (TrailerCandidate) -> Unit,
    onRetry: () -> Unit,
    onTogglePlay: () -> Unit,
    onSeekBy: (Float) -> Unit,
    onToggleMute: () -> Unit,
    onOpenYouTube: () -> Unit,
    onExitFullscreen: () -> Unit,
    surface: @Composable (Modifier, Boolean) -> Unit
) {
    Dialog(
        onDismissRequest = onExitFullscreen,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        val fullFocus = remember { FocusRequester() }
        androidx.activity.compose.BackHandler(enabled = true) { onExitFullscreen() }
        HayalDialogFocusGuard(dialogId = "media_trailer_full_$mediaId", firstFocusRequester = fullFocus)
        LaunchedEffect(Unit) {
            withFrameNanos {}
            fullFocus.safeRequest()
        }
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            val aspect = 16f / 9f
            val availableWidth = maxWidth
            val availableHeight = maxHeight
            val fitsByHeight = availableWidth / availableHeight > aspect
            val videoModifier = if (fitsByHeight) {
                Modifier.fillMaxHeight().aspectRatio(aspect)
            } else {
                Modifier.fillMaxWidth().aspectRatio(aspect)
            }
            surface(
                videoModifier.focusRequester(fullFocus),
                true
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black.copy(alpha = 0.78f))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (candidates.size > 1) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        candidates.forEachIndexed { idx, candidate ->
                            val active = candidate.videoId == trailerId
                            DetailButton(
                                label = "${HayalTrailerSupport.languageDisplayTurkish(candidate.language)} ${idx + 1}",
                                icon = if (active) Icons.Rounded.CheckCircle else Icons.Rounded.SmartDisplay,
                                selected = active,
                                modifier = Modifier.widthIn(min = 110.dp),
                                focusKey = "full_trailer_cand_$idx",
                                contentId = candidate.videoId
                            ) { onSelectCandidate(candidate) }
                        }
                    }
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DetailTransportButton(Icons.Rounded.Replay10, "10 saniye geri", "full_trailer_rew", onDarkSurface = true) { onSeekBy(-10f) }
                    DetailTransportButton(
                        when {
                            trailerEnded -> Icons.Rounded.Replay
                            trailerRunning -> Icons.Rounded.Pause
                            else -> Icons.Rounded.PlayArrow
                        },
                        when {
                            trailerEnded -> "Tekrar oynat"
                            trailerRunning -> "Duraklat"
                            else -> "Oynat"
                        },
                        "full_trailer_toggle",
                        onDarkSurface = true
                    ) { onTogglePlay() }
                    DetailTransportButton(Icons.Rounded.Forward10, "10 saniye ileri", "full_trailer_fwd", onDarkSurface = true) { onSeekBy(10f) }
                    DetailTransportButton(
                        if (trailerMuted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                        if (trailerMuted) "Sesi aç" else "Sessize al",
                        "full_trailer_mute",
                        onDarkSurface = true
                    ) { onToggleMute() }
                    Text(
                        HayalTrailerSupport.formatSeconds(trailerSecond),
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 6.dp)
                    )
                    if (trailerError.isNotBlank()) {
                        DetailButton(
                            if (HayalTrailerSupport.canRetryInline(trailerError)) "Tekrar dene" else "Başka fragman ara",
                            Icons.Rounded.Refresh,
                            modifier = Modifier.widthIn(min = 148.dp),
                            focusKey = "full_trailer_retry",
                            contentId = trailerId
                        ) { onRetry() }
                    }
                    DetailButton(
                        HayalTrailerSupport.openLabelFor(candidates.firstOrNull { it.videoId == trailerId }),
                        Icons.Rounded.OpenInNew,
                        modifier = Modifier.widthIn(min = 148.dp),
                        focusKey = "full_trailer_open_yt",
                        contentId = trailerId
                    ) { onOpenYouTube() }
                    DetailTransportButton(Icons.Rounded.FullscreenExit, "Tam ekrandan çık", "full_trailer_exit", onDarkSurface = true) {
                        onExitFullscreen()
                    }
                }
            }
        }
    }
}

@Composable
internal fun DetailSourcePickerDialog(
    mediaId: String,
    sources: List<MosaicMediaEntry>,
    chosen: MosaicMediaEntry,
    onSelect: (MosaicMediaEntry) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            HayalDialogFocusGuard("media_source_$mediaId")
            Text("Yayın kaynağı")
        },
        text = {
            CompositionLocalProvider(LocalFocusSection provides "media_source_$mediaId") {
                Column(
                    Modifier
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    sources.forEachIndexed { srcIdx, item ->
                        DetailButton(
                            detailTurkishLabel(item.sourceName.ifBlank { item.subtitle.ifBlank { "Kaynak" } }),
                            if (detailSourceKey(item) == detailSourceKey(chosen)) Icons.Rounded.CheckCircle else Icons.Rounded.PlayArrow,
                            Modifier.fillMaxWidth(),
                            selected = detailSourceKey(item) == detailSourceKey(chosen),
                            focusKey = "detail_src_dlg_$srcIdx",
                            contentId = detailSourceKey(item),
                            focusIndex = srcIdx
                        ) {
                            onSelect(item)
                            onDismiss()
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Kapat") } }
    )
}

@Composable
internal fun DetailProgramDialog(
    mediaId: String,
    program: IptvProgram,
    dateFormat: SimpleDateFormat,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            HayalDialogFocusGuard("media_program_${mediaId}_${program.startMillis}")
            Text(program.title)
        },
        text = {
            Column(
                Modifier
                    .heightIn(max = 300.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Text("${dateFormat.format(Date(program.startMillis))} – ${dateFormat.format(Date(program.endMillis))}")
                if (program.category.isNotBlank()) DetailTag(program.category)
                Text(program.description.ifBlank { "Program açıklaması kaynakta bulunmuyor." })
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Kapat") } }
    )
}

@Composable
internal fun DetailSynopsisDialog(
    mediaId: String,
    title: String,
    description: String,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            HayalDialogFocusGuard("media_synopsis_$mediaId")
            Text(title)
        },
        text = {
            Column(Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState())) {
                Text(description, lineHeight = 20.sp)
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Kapat") } }
    )
}

@Composable
internal fun DetailCastDialog(
    mediaId: String,
    actors: List<DetailActor>,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            HayalDialogFocusGuard("media_cast_$mediaId")
            Text("Oyuncu kadrosu (${actors.size})")
        },
        text = {
            Column(
                Modifier
                    .heightIn(max = 380.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                actors.chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        row.forEach { a ->
                            Row(
                                Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (a.image.isNotBlank()) {
                                    AsyncImage(
                                        a.image,
                                        a.name,
                                        Modifier.size(46.dp).clip(RoundedCornerShape(23.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Icon(Icons.Rounded.Person, null, Modifier.size(32.dp))
                                }
                                Column {
                                    Text(a.name, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    if (a.role.isNotBlank()) Text(a.role, fontSize = 11.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Kapat") } }
    )
}

@Composable
internal fun DetailEpisodesDialog(
    mediaId: String,
    episodes: List<DetailEpisode>,
    selectedSeason: Int,
    onSelectSeason: (Int) -> Unit,
    highlightedEpisode: Int = -1,
    canOpenPlayer: Boolean = true,
    onPlayInPlayer: () -> Unit,
    onDismiss: () -> Unit
) {
    val theme = LocalTheme.current
    val season = MediaDetailPresentation.selectedSeason(episodes.map { it.season }.distinct(), selectedSeason)
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = theme.panelFill,
        titleContentColor = homeInk(theme),
        textContentColor = homeInk(theme),
        title = {
            HayalDialogFocusGuard("media_episodes_$mediaId")
            Text("Sezon ve bölümler", color = homeInk(theme), fontWeight = FontWeight.Bold)
        },
        text = {
            CompositionLocalProvider(LocalFocusSection provides "media_episodes_$mediaId") {
                Column(
                    Modifier
                        .heightIn(max = 380.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (episodes.isEmpty()) {
                        Text("Bu katalogda bölüm bilgisi bulunamadı. Oynatıcıdaki kaynak bölüm listesini kullan.")
                    } else {
                        Row(
                            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            episodes.map { it.season }.distinct().sorted().forEach { n ->
                                DetailButton(
                                    "Sezon $n",
                                    Icons.Rounded.List,
                                    Modifier.widthIn(min = 104.dp),
                                    selected = season == n,
                                    focusKey = "detail_season_$n",
                                    contentId = "$n"
                                ) { onSelectSeason(n) }
                            }
                        }
                        Text("Bölüm bilgileri katalogdan gelir. Oynatım, seçili gerçek kaynağın bölüm listesinde yapılır.", color = homeMuted(theme), fontSize = 12.sp)
                        episodes.filter { it.season == season }.sortedBy { it.number }.forEach { e ->
                            val highlighted = e.season == selectedSeason && e.number == highlightedEpisode
                            Row(
                                Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
                                    .background(theme.hues.a.copy(alpha = if (highlighted) 0.15f else 0.04f))
                                    .border(if (highlighted) 2.dp else 1.dp, theme.hues.a.copy(alpha = if (highlighted) 0.8f else 0.12f), RoundedCornerShape(10.dp))
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(9.dp)
                            ) {
                                if (e.image.isNotBlank()) {
                                    AsyncImage(
                                        e.image,
                                        e.title,
                                        Modifier.width(92.dp).height(52.dp).clip(RoundedCornerShape(8.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                                Column(Modifier.weight(1f)) {
                                    Text("${e.number}. ${e.title}", color = homeInk(theme), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    if (highlighted) Text("Seçili bölüm bilgisi", color = theme.hues.a, fontSize = 11.sp)
                                    if (e.description.isNotBlank()) {
                                        Text(e.description, color = homeMuted(theme), maxLines = if (highlighted) 6 else 2, overflow = TextOverflow.Ellipsis, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (canOpenPlayer) {
                DetailButton("Oynatıcıda bölüm seç", Icons.Rounded.PlayArrow, focusKey = "detail_eps_player", primary = true) {
                    onDismiss()
                    onPlayInPlayer()
                }
            } else {
                Text("Oynatılabilir kaynak bulunamadı.", color = homeMuted(theme), fontSize = 12.sp)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Kapat") } }
    )
}

@Composable
internal fun DetailInfoDialog(
    mediaId: String,
    live: Boolean,
    imdb: String,
    attribution: String,
    onOpenUrl: (String) -> Unit,
    onOpenTmdb: () -> Unit,
    onOpenYouTubeSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            HayalDialogFocusGuard("media_info_$mediaId")
            Text("İçerik bilgisi")
        },
        text = {
            CompositionLocalProvider(LocalFocusSection provides "media_info_$mediaId") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Katalog ve EPG bilgileri seçilen kaynaktan alınır. Ses ve altyazı yalnızca oynatıcı tarafından doğrulanmışsa gösterilir.")
                    if (attribution.contains("TVmaze")) {
                        DetailButton("TVmaze • CC BY-SA", Icons.Rounded.Info, Modifier.fillMaxWidth(), focusKey = "detail_info_tvmaze") {
                            onOpenUrl("https://www.tvmaze.com/")
                        }
                    }
                    if (attribution.contains("TMDB")) {
                        Text("This product uses the TMDB API but is not endorsed or certified by TMDB.", fontSize = 10.sp)
                    }
                    if (!live) {
                        if (imdb.isNotBlank()) {
                            DetailButton("IMDb sayfası", Icons.Rounded.Info, Modifier.fillMaxWidth(), focusKey = "detail_info_imdb") {
                                onOpenUrl("https://www.imdb.com/title/$imdb/")
                            }
                        }
                        DetailButton("TMDB erişimini ayarla", Icons.Rounded.Settings, Modifier.fillMaxWidth(), focusKey = "detail_info_tmdb") {
                            onOpenTmdb()
                        }
                        DetailButton("YouTube kaynak taramasını ayarla", Icons.Rounded.Settings, Modifier.fillMaxWidth(), focusKey = "detail_info_yt") {
                            onOpenYouTubeSettings()
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Kapat") } }
    )
}

@Composable
internal fun DetailTmdbTokenDialog(
    mediaId: String,
    initialToken: String,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var input by remember(initialToken) { mutableStateOf(initialToken) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            HayalDialogFocusGuard("media_tmdb_token_$mediaId")
            Text("TMDB • Türkçe bilgi ve fragmanlar")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Kendi TMDB API Read Access Token değerini gir. Anahtar yalnızca bu cihazda saklanır; Cinemeta anahtarsız çalışır.")
                HayalGatedTextField(
                    input,
                    { input = it.trim() },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    label = { Text("Read Access Token") }
                )
            }
        },
        confirmButton = { TextButton(onClick = { onSave(input) }) { Text("Kaydet") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Vazgeç") } }
    )
}

@Composable
internal fun DetailYouTubeSettingsDialog(
    mediaId: String,
    initialKey: String,
    initialChannels: String,
    onSave: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var keyInput by remember(initialKey) { mutableStateOf(initialKey) }
    var channelsInput by remember(initialChannels) { mutableStateOf(initialChannels) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            HayalDialogFocusGuard("media_yt_settings_$mediaId")
            Text("YouTube kaynak taraması")
        },
        text = {
            Column(
                Modifier
                    .heightIn(max = 350.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("YouTube Data API anahtarı ile gömülebilir Türkçe fragmanlar aranır. Tam film araması yalnız yayın hakkına sahip olduğunu doğruladığın kanal kimliklerinde yapılır.")
                HayalGatedTextField(
                    keyInput,
                    { keyInput = it.trim() },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    label = { Text("YouTube API anahtarı") }
                )
                HayalGatedTextField(
                    channelsInput,
                    { channelsInput = it },
                    label = { Text("İzinli kanal kimlikleri (UC…)") },
                    maxLines = 3
                )
            }
        },
        confirmButton = { TextButton(onClick = { onSave(keyInput, channelsInput) }) { Text("Kaydet ve tara") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Vazgeç") } }
    )
}
