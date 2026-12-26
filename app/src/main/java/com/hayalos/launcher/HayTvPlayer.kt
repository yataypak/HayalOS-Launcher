@file:androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class, androidx.compose.ui.ExperimentalComposeUiApi::class)

package com.hayalos.launcher

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.app.PictureInPictureParams
import android.util.Rational
import android.util.TypedValue
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.foundation.focusGroup
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.Modifier
import androidx.compose.ui.zIndex
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.focusable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.key.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.SoftwareKeyboardController
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.core.content.ContextCompat
import androidx.activity.result.contract.ActivityResultContracts
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Metadata
import androidx.media3.extractor.metadata.icy.IcyInfo
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.CaptionStyleCompat
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.io.File
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer

// UI-only theme colors; video surface and playback state are independent.
private val HayPurple: Color
    @Composable get() = homeFocus(LocalTheme.current)
private val HayPurpleBright: Color
    @Composable get() = when (LocalTheme.current.id) { "gold-parchment" -> Color(0xFFEBC88B); "watercolor" -> Color(0xFFBDDDE8); else -> homeFocus(LocalTheme.current) }
private val HayPanel: Color
    @Composable get() = hayalSurface(LocalTheme.current, video = true)
private val HayLine: Color
    @Composable get() = hayalOutline(LocalTheme.current)
private val HayTextMuted = Color(0xFFD0D1DA)

internal fun Modifier.hideHayTvKeyboardOnFocus(isTelevision: Boolean, keyboardController: SoftwareKeyboardController?): Modifier =
    onFocusChanged { if (isTelevision && it.isFocused) keyboardController?.hide() }

private data class HayCategory(val title: String, val icon: ImageVector, val count: Int = 0, val accent: Color = Color(0xFF72C9FF), val filterKey: String = title)
private data class HayTvTrackChoice(val groupIndex: Int, val trackIndex: Int, val label: String, val mediaGroup: androidx.media3.common.TrackGroup? = null)

private fun hayTranslateCategoryTitle(raw: String): String {
    val key = raw.trim().lowercase(Locale("tr", "TR"))
    return when (key) {
        "all", "everything", "tümü" -> "Tümü"
        "favorites", "favourites", "favorite", "favoriler" -> "Favoriler"
        "news", "haber", "haberler" -> "Haber"
        "sports", "sport", "spor" -> "Spor"
        "movies", "movie", "film", "films", "cinema" -> "Film"
        "series", "tv series", "shows", "dizi" -> "Dizi"
        "documentary", "documentaries", "belgesel" -> "Belgesel"
        "kids", "children", "child", "çocuk" -> "Çocuk"
        "music", "müzik", "muzik" -> "Müzik"
        "local", "regional", "yerel" -> "Yerel"
        "economy", "business", "finance", "ekonomi" -> "Ekonomi"
        "world", "international", "dünya" -> "Dünya"
        "entertainment", "variety", "eğlence" -> "Eğlence"
        "radio", "radyo" -> "Radyo"
        "education", "educational", "eğitim" -> "Eğitim"
        "general", "national", "ulusal" -> "Ulusal"
        else -> raw.trim().replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale("tr", "TR")) else it.toString() }
    }
}

internal fun hayEpgChannelMatches(program: IptvProgram, entry: IptvEntry): Boolean {
    if (program.sourceId.isNotBlank() && entry.sourceId.isNotBlank() &&
        !program.sourceId.equals(entry.sourceId, true)) return false
    val programId = program.channelId.trim()
    if (programId.isBlank()) return false
    if (entry.epgId.isNotBlank() && programId.equals(entry.epgId.trim(), true)) return true
    if (programId.equals(entry.id.trim(), true)) return true
    fun normalize(value: String): String = value.lowercase(Locale.ROOT)
        .filter { it.isLetterOrDigit() }
    val normalizedProgram = normalize(programId)
    val normalizedName = normalize(entry.name)
    return normalizedProgram.isNotBlank() && normalizedProgram == normalizedName
}

private fun hayIsRadioEntry(entry: IptvEntry): Boolean = hayRadioKind(entry.kind,entry.group,entry.sourceId,url=entry.streamUrl)

private fun hayIsImageStream(context: android.content.Context, raw: String): Boolean {
    if (raw.isBlank()) return false
    val mime = runCatching { context.contentResolver.getType(android.net.Uri.parse(raw)) }.getOrNull().orEmpty()
    if (mime.startsWith("image/", true)) return true
    val path = runCatching { android.net.Uri.parse(raw).lastPathSegment.orEmpty().substringBefore('?').lowercase(Locale.ROOT) }.getOrDefault("")
    return listOf(".jpg", ".jpeg", ".png", ".webp", ".gif", ".bmp").any(path::endsWith)
}


private fun hayCategoryAccent(title: String): Color = when (title) {
    "Tümü" -> Color(0xFF42C7F5)
    "Favoriler", "Favori TV", "Favori Radyo" -> Color(0xFFFFC857)
    "Ulusal" -> Color(0xFF39D6A5)
    "Haber" -> Color(0xFFFF6B6B)
    "Spor" -> Color(0xFF58A6FF)
    "Film" -> Color(0xFFB58CFF)
    "Dizi" -> Color(0xFFFF8AC7)
    "Belgesel" -> Color(0xFF66D9C2)
    "Çocuk" -> Color(0xFFFFB86B)
    "Müzik" -> Color(0xFFD68CFF)
    "Yerel" -> Color(0xFF8BD17C)
    "Ekonomi" -> Color(0xFF7BC8FF)
    "Dünya" -> Color(0xFF80CBC4)
    "Eğlence" -> Color(0xFFFF9F68)
    "Radyo" -> Color(0xFFE0A8FF)
    "Eğitim" -> Color(0xFFA5D6A7)
    "Diğer" -> Color(0xFFB0BEC5)
    else -> Color(0xFFB7A0FF)
}

private fun hayCategoryIcon(title: String, mode: String): ImageVector {
    val key = title.lowercase(Locale("tr", "TR"))
    return when {
        key == "tümü" -> Icons.Rounded.GridView
        key == "favoriler" -> Icons.Rounded.Star
        key == "favori tv" -> Icons.Rounded.Tv
        key == "favori radyo" -> Icons.Rounded.Radio
        key == "ulusal" -> Icons.Rounded.Public
        key == "spor" -> Icons.Rounded.Sports
        key == "film" -> Icons.Rounded.Movie
        key == "dizi" -> Icons.Rounded.Theaters
        key == "belgesel" -> Icons.Rounded.Explore
        key == "haber" -> Icons.Rounded.Newspaper
        key == "ekonomi" -> Icons.Rounded.TrendingUp
        key == "dünya" || key == "dunya" -> Icons.Rounded.Public
        key == "eğlence" || key == "eglence" -> Icons.Rounded.EmojiEmotions
        key == "radyo" -> Icons.Rounded.Radio
        key == "eğitim" || key == "egitim" -> Icons.Rounded.School
        key == "diğer" -> Icons.Rounded.Category
        key == "çocuk" || key == "cocuk" -> Icons.Rounded.ChildCare
        key == "müzik" || key == "muzik" -> Icons.Rounded.MusicNote
        key == "yerel" -> Icons.Rounded.Place
        key.startsWith("sezon") -> Icons.Rounded.DateRange
        mode == "live" -> Icons.Rounded.LiveTv
        mode == "movie" -> Icons.Rounded.Movie
        else -> Icons.Rounded.Theaters
    }
}

object HayTvRemoteActionBus {
    @Volatile var capturingKey: Boolean = false
    private val actionFlow = kotlinx.coroutines.flow.MutableSharedFlow<String>(extraBufferCapacity = 16)
    val actions = actionFlow

    fun dispatch(action: String) {
        actionFlow.tryEmit(action)
    }
}

// One state holder per player composition. Keyed entry state stays in the
// composition so changing channels still resets recording, archive and subtitle state.
private class HayTvPlayerSession(
    val context: android.content.Context,
    initialCatalog: List<IptvEntry>?,
    initialSources: List<IptvSource>?
) {
    val playerRootFocusRequester = FocusRequester()

    val topSourceFocusRequester = FocusRequester()
    val epgCloseFocusRequester = FocusRequester()
    var remoteNavigationPulse by mutableIntStateOf(0)
    val consumedPlaybackKeys = mutableSetOf<Int>()
    val channelEntryFocusRequester = FocusRequester()
    val adaptiveBrowseFocus = FocusRequester()
    val adaptiveTrayHeaderFocus = FocusRequester()
    val adaptiveToolsFocus = FocusRequester()
    val toolsFirstFocusRequester = FocusRequester()
    val libraryFirstFocusRequester = FocusRequester()
    val sourceListFocusRequester = FocusRequester()
    val sourceFormFocusRequester = FocusRequester()
    val prefs = context.getSharedPreferences("haytv_player", android.content.Context.MODE_PRIVATE)
    var bufferProfile by mutableStateOf(IptvPreferences.bufferProfile(context))
    val initialBufferProfile = bufferProfile
    var autoRecover by mutableStateOf(IptvPreferences.autoReconnect(context))

    var allEntries by mutableStateOf(initialCatalog.orEmpty())
    var channels by mutableStateOf<List<IptvEntry>>(emptyList())
    var channelIndex by mutableIntStateOf(0)
    var remotePendingEntry by mutableStateOf<IptvEntry?>(null)
    var remotePendingEntryKey by mutableStateOf("")
    var mediaMode by mutableStateOf("live")
    var selectedSeries by mutableStateOf<IptvEntry?>(null)
    var category by mutableStateOf("Tümü")
    var favorites by mutableStateOf(IptvVault.favorites(context))
    var favoriteOrderKeys by mutableStateOf(IptvVault.favoriteOrder(context))
    var hiddenCategories by mutableStateOf(prefs.getStringSet("hidden_categories", emptySet()).orEmpty().toSet())
    var startWithFavorites by mutableStateOf(prefs.getBoolean("start_with_favorites", false))
    var sortCatalogAz by mutableStateOf(IptvPreferences.sortAz(context))
    var sleepTimerMinutes by mutableIntStateOf(0)
    var radioScreenOff by mutableStateOf(prefs.getBoolean("radio_screen_off", false))
    var sources by mutableStateOf(initialSources ?: (HAYALOS_BUILTIN_IPTV_SOURCES + HAYALOS_OPEN_FILMS + IptvVault.load(context)))

    var activeSourceId by mutableStateOf("")
    var epgSnapshot by mutableStateOf<Pair<IptvSource, List<IptvProgram>>?>(null)
    val epgCache = linkedMapOf<IptvSource, Pair<Long, List<IptvProgram>>>()
    var epgRefreshSignal by mutableIntStateOf(0)
    var epgLoading by mutableStateOf(false)
    var epgError by mutableStateOf("")
    var loading by mutableStateOf(false)
    var startupRemaining by mutableIntStateOf(0)
    var controlsHideSeconds by mutableIntStateOf(prefs.getInt("controls_hide_seconds", 8).coerceIn(0, 60))
    var manualSelectionGeneration by mutableIntStateOf(0)
    var browseFocusSignal by mutableIntStateOf(0)
    var categoryDialog by mutableStateOf(false)
    var sourceError by mutableStateOf("")
    var playbackError by mutableStateOf("")

    var playbackStatsDialog by mutableStateOf(false)
    var recordingsDialog by mutableStateOf(false)
    var recordVodDialog by mutableStateOf(false)
    var recordExportIds by mutableStateOf<Set<String>>(emptySet())
    var recordExportStatus by mutableStateOf("")
    var driveSelectionBusy by mutableStateOf(false)
    var driveUploadStatuses by mutableStateOf<Map<String,String>>(emptyMap())
    var recordPlanDialog by mutableStateOf(false)
    var backgroundRecordPlan by mutableStateOf(true)
    var scheduleRights by mutableStateOf(false)
    var scheduleStatus by mutableStateOf(HayTvScheduledRecording.status(context))
    var recordDuration by mutableIntStateOf(30)
    var recordDelay by mutableIntStateOf(0)
    var recordPlanMode by mutableStateOf("Hızlı")
    var recordTargetMode by mutableStateOf("Cihaz")
    var recordTargetUri by mutableStateOf("")
    var recordTargetError by mutableStateOf("")
    var recordPlanDate by mutableStateOf("")
    var recordPlans by mutableStateOf(HayTvScheduledRecording.plans(context))
    var recordStartText by mutableStateOf("")
    var recordEndText by mutableStateOf("")
    var recordTomorrow by mutableStateOf(false)
    var recordPlanProgram by mutableStateOf<IptvProgram?>(null)
    var recordPlanError by mutableStateOf("")
    val recordOverlayFocus = FocusRequester()
    val recordListFocus = FocusRequester()
    val recordDeleteFocus = FocusRequester()
    var recordFocusPulse by mutableIntStateOf(0)
    var recordings by mutableStateOf<List<HayTvRecording>>(emptyList())
    var recordingDelete by mutableStateOf<HayTvRecording?>(null)
    var recordingRevision by mutableIntStateOf(0)

    var playbackStats by mutableStateOf("")
    var playbackErrorCode by mutableStateOf("")
    var seekSeconds by mutableIntStateOf(prefs.getInt("seek_seconds", 10).coerceIn(5, 60))
    var trackDialogType by mutableIntStateOf(C.TRACK_TYPE_UNKNOWN)
    var trackDialogTitle by mutableStateOf("")
    var trackChoices by mutableStateOf<List<HayTvTrackChoice>>(emptyList())
    var highestVideoQuality by mutableStateOf(prefs.getBoolean("quality_highest",false))
    var reconnectAttempts by mutableIntStateOf(0)
    var reconnectJob by mutableStateOf<kotlinx.coroutines.Job?>(null)
    var autoPlayNewContent by mutableStateOf(IptvPreferences.autoPlay(context))
    var autoNextEpisode by mutableStateOf(IptvPreferences.autoNext(context))
    var resumeEnabled by mutableStateOf(prefs.getBoolean("resume_enabled",true))
    var playbackRequested by mutableStateOf(autoPlayNewContent)

    var sourceDialog by mutableStateOf(false)
    var sourceCenterVisible by mutableStateOf(false)
    var sourceCenterStartSection by mutableStateOf("Kaynaklar")

    var sourceCenterLoading by mutableStateOf(false)
    var sourceCenterError by mutableStateOf("")
    var editingSourceId by mutableStateOf("")
    var sourceName by mutableStateOf("HayTv Kaynağı")
    var deleteSourceId by mutableStateOf("")
    var lastDeletedSource by mutableStateOf<Pair<IptvSource, List<IptvEntry>>?>(null)
    var sourceListDialog by mutableStateOf(false)
    var searchDialog by mutableStateOf(false)
    var epgDialog by mutableStateOf(false)
    var fullGuideDialog by mutableStateOf(false)
    var favoriteMosaicDialog by mutableStateOf(false)
    var epgReminderListDialog by mutableStateOf(false)
    var epgReminderSelection by mutableStateOf<Pair<IptvEntry, IptvProgram>?>(null)
    var fullGuideSearch by mutableStateOf("")
    var guideDayOffset by mutableIntStateOf(0)
    var guideSearch by mutableStateOf("")
    var settingsDialog by mutableStateOf(false)
    var backupDialog by mutableStateOf(false)
    var multiViewDialog by mutableStateOf(false)
    var keyCaptureAction by mutableStateOf<String?>(null)
    var remotePressMode by mutableStateOf("short")

    var remoteProfile by mutableStateOf(prefs.getString("remote_active_profile", "tv").orEmpty().takeIf { it in listOf("tv", "box", "universal", "gamepad") } ?: "tv")
    var remoteLongMs by mutableStateOf(prefs.getInt("remote_long_ms", 550).coerceIn(350, 1200))
    var remoteDoubleMs by mutableStateOf(prefs.getInt("remote_double_ms", 300).coerceIn(200, 600))
    var remoteAutoDetect by mutableStateOf(prefs.getBoolean("remote_auto_detect", false))
    var remoteJoystickEnabled by mutableStateOf(prefs.getBoolean("remote_joystick_enabled", true))
    var remoteJoystickThreshold by mutableStateOf(prefs.getFloat("remote_joystick_threshold", .60f).coerceIn(.40f, .85f))
    var remoteBackupStatus by mutableStateOf("")
    var remoteResetConfirm by mutableStateOf(false)
    var remoteTestMode by mutableStateOf(false)
    var remoteTestResult by mutableStateOf("Henüz tuşa basılmadı.")
    val remotePendingTaps = mutableMapOf<Int, kotlinx.coroutines.Job>()
    val remoteHandledLong = mutableSetOf<Int>()
    val remoteActiveKeys = mutableSetOf<Int>()
    var capturedRemoteKeyCode by mutableIntStateOf(-1)
    var remoteKeyMappings by mutableStateOf<Map<String, Int>>(runCatching {
        prefs.getString("remote_key_mappings", "").orEmpty().split(";")
            .mapNotNull { part ->
                val pair = part.split(":", limit = 2)
                val action = pair.getOrNull(0)?.takeIf { it.isNotBlank() }
                val code = pair.getOrNull(1)?.toIntOrNull()
                if (action != null && code != null && code > 0) action to code else null
            }
            .distinctBy { (key, code) -> key.substringBefore("/", "short") to code }
            .toMap()
    }.getOrDefault(emptyMap()))

    var captionDialog by mutableStateOf(false)
    var castDialog by mutableStateOf(false)
    var captionEnabled by mutableStateOf(false)
    var captionPermissionGranted by mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED)
    var captionTarget by mutableStateOf("en")
    var captionStatus by mutableStateOf("")
    var captionPartial by mutableStateOf("")
    var captionOriginal by mutableStateOf("")
    var captionTranslated by mutableStateOf("")
    var resumeAfterMultiView by mutableStateOf(false)
    var backupPassphrase by mutableStateOf("")
    var backupStatus by mutableStateOf("")
    var infoDialog by mutableStateOf(false)
    var historyDialog by mutableStateOf(false)
    var libraryDialog by mutableStateOf(false)

    var receivedMediaFiles by mutableStateOf<List<File>>(emptyList())
    var receivedMediaFilter by mutableStateOf("Tümü")
    var receivedPreviewImage by mutableStateOf<File?>(null)
    var receivedDeleteCandidate by mutableStateOf<File?>(null)
    var toolsDrawer by mutableStateOf(false)
    var pinDialog by mutableStateOf(false)
    var pinSetupDialog by mutableStateOf(false)
    var pinInput by mutableStateOf("")
    var pinError by mutableStateOf("")
    var pendingLockedEntry by mutableStateOf<IptvEntry?>(null)
    var pendingUnlockKey by mutableStateOf("")
    var authorizedUnlockKey by mutableStateOf("")
    var lockedChannelKeys by mutableStateOf(prefs.getStringSet("locked_channels", emptySet()).orEmpty().toSet())
    var recentEntryKeys by mutableStateOf(prefs.getString("recent_entries_ordered", "").orEmpty().split("\n").filter { it.isNotBlank() })
    var sourceType by mutableStateOf("m3u")
    var sourcePortalProfile by mutableStateOf(HayTvPortalProfile())
    var portalTestReport by mutableStateOf<String?>(null)
    var sourceUrl by mutableStateOf("")
    var sourceUsername by mutableStateOf("")
    var sourcePassword by mutableStateOf("")
    var epgAddress by mutableStateOf("")
    var searchText by mutableStateOf("")

    var volume by mutableFloatStateOf(1f)
    var audioFocusGain by mutableFloatStateOf(1f)
    var aspect by mutableIntStateOf(prefs.getInt("player_aspect_mode", 0).coerceIn(0, 2))
    var muted by mutableStateOf(false)
    var playbackSpeed by mutableFloatStateOf(1f)
    var subtitleTextSize by mutableFloatStateOf(prefs.getFloat("subtitle_text_size", 18f).coerceIn(12f, 32f))
    var subtitleTextColor by mutableIntStateOf(prefs.getInt("subtitle_text_color", android.graphics.Color.WHITE))
    var infoPanelPosition by mutableStateOf(prefs.getString("info_panel_position", "left") ?: "left")
    var infoPanelScale by mutableFloatStateOf(prefs.getFloat("info_panel_scale", 1f).coerceIn(.8f, 1.2f))
    var playerControlsLocked by mutableStateOf(false)

    var controlsVisible by mutableStateOf(false)
    var browseModeHold by mutableStateOf(false)
    var touchGesturesEnabled by mutableStateOf(prefs.getBoolean("touch_gestures",true))
    var keepVodControls by mutableStateOf(prefs.getBoolean("keep_vod_controls",false))
    var adaptiveTray by mutableStateOf("none")
    var adaptiveToolsTab by mutableIntStateOf(0)
    var adaptiveSettingsSection by mutableStateOf("general")

    var browseChannelIndex by mutableIntStateOf(0)
    var isPlaying by mutableStateOf(false)
    var youtubePlayer by mutableStateOf<YouTubePlayer?>(null)
    var youtubeIsPlaying by mutableStateOf(false)
    var youtubeCurrentSecond by mutableFloatStateOf(0f)
    var youtubePlaybackError by mutableStateOf("")

    var position by mutableLongStateOf(0L)
    var duration by mutableLongStateOf(0L)
    var radioNowPlaying by mutableStateOf("")
    var clock by mutableStateOf("--:--")
    var lastResumeSavedBucket by mutableLongStateOf(-1L)
    var detailRecordHandled by mutableStateOf(false)
    var subtitlePickKey by mutableStateOf("")
    var unlockedPlaybackKey by mutableStateOf("")
    var selectedRadioSource by mutableStateOf<String?>(null)
    var radioReloadSignal by mutableIntStateOf(0)

    var remoteChannelDigits by mutableStateOf("")
    var remoteChannelNotice by mutableStateOf("")
    var playerClockText by mutableStateOf(SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()))

    fun applyPlayerVolume(player: ExoPlayer) {
        val effective = if (muted) 0f else (volume * audioFocusGain).coerceIn(0f, 1f)
        player.volume = effective
        youtubePlayer?.let { yt ->
            runCatching {
                if (muted || effective <= 0f) yt.mute() else yt.unMute()
                yt.setVolume((effective * 100f).toInt().coerceIn(0, 100))
            }
        }
    }

    internal fun syncPref(key: String?) {
        when (key) {
            "start_with_favorites" -> startWithFavorites = prefs.getBoolean("start_with_favorites", false)
            "radio_screen_off" -> radioScreenOff = prefs.getBoolean("radio_screen_off", false)
            "controls_hide_seconds" -> controlsHideSeconds = prefs.getInt("controls_hide_seconds", 8).coerceIn(0, 60)
            "seek_seconds" -> seekSeconds = prefs.getInt("seek_seconds", 10).coerceIn(5, 60)
            "player_aspect_mode" -> aspect = prefs.getInt("player_aspect_mode", 0).coerceIn(0, 2)
            "subtitle_text_size" -> subtitleTextSize = prefs.getFloat("subtitle_text_size", 18f).coerceIn(12f, 32f)
            "subtitle_text_color" -> subtitleTextColor = prefs.getInt("subtitle_text_color", android.graphics.Color.WHITE)
            "info_panel_position" -> infoPanelPosition = (prefs.getString("info_panel_position", "left") ?: "left")
                .takeIf { it in listOf("left", "right", "bottom") } ?: "left"
            "info_panel_scale" -> infoPanelScale = prefs.getFloat("info_panel_scale", 1f).coerceIn(.8f, 1.2f)
            "quality_highest" -> highestVideoQuality = prefs.getBoolean("quality_highest", false)
            "remote_active_profile" -> remoteProfile = prefs.getString("remote_active_profile", "tv").orEmpty()
                .takeIf { it in listOf("tv", "box", "universal", "gamepad") } ?: "tv"
            "remote_long_ms" -> remoteLongMs = prefs.getInt("remote_long_ms", 550).coerceIn(350, 1200)
            "remote_double_ms" -> remoteDoubleMs = prefs.getInt("remote_double_ms", 300).coerceIn(200, 600)
            "remote_auto_detect" -> remoteAutoDetect = prefs.getBoolean("remote_auto_detect", false)
            "remote_joystick_enabled" -> remoteJoystickEnabled = prefs.getBoolean("remote_joystick_enabled", true)
            "remote_joystick_threshold" -> remoteJoystickThreshold = prefs.getFloat("remote_joystick_threshold", .60f).coerceIn(.40f, .85f)
        }
    }

    fun updateAudioFocusGain(player: ExoPlayer, gain: Float) {
        audioFocusGain = gain.coerceIn(0f, 1f)
        runCatching { applyPlayerVolume(player) }
    }

    fun pauseForAudioFocus(player: ExoPlayer) {
        runCatching { player.playWhenReady = false; player.pause() }
        runCatching { youtubePlayer?.pause() }
        youtubeIsPlaying = false
        isPlaying = false
    }

    fun requestPlayerFocus(player: ExoPlayer, notifyOnDeny: Boolean = true): Boolean {
        updateAudioFocusGain(player, 1f)
        val granted = HayalAudioFocusCoordinator.request(
            context = context,
            owner = HayalAudioFocusCoordinator.Owner.PLAYER,
            transient = false,
            onPause = { pauseForAudioFocus(player) },
            onDuck = { gain -> updateAudioFocusGain(player, gain) }
        )
        if (!granted) {
            playbackRequested = false
            pauseForAudioFocus(player)
            if (notifyOnDeny) {
                playbackError = "Ses odağı alınamadı. Başka bir ses uygulaması etkin olabilir."
            }
        }
        return granted
    }
}

@Composable
private fun HayTvPlayerSession.PlayerAudioLifecycle(player: ExoPlayer) {
    val playerActivity = context as? Activity
    val originalScreenBrightness = remember(context) { playerActivity?.window?.attributes?.screenBrightness ?: -1f }
    val playerLifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(playerLifecycleOwner, player) {
        requestPlayerFocus(player, notifyOnDeny = false)
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    // HOME tuşu, uygulama değiştirme veya ekran kapanması durumunda sesi kes.
                    HayalAudioFocusCoordinator.release(HayalAudioFocusCoordinator.Owner.PLAYER)
                    pauseForAudioFocus(player)
                    updateAudioFocusGain(player, 1f)
                }
                Lifecycle.Event.ON_START -> {
                    if (playbackRequested && player.mediaItemCount > 0 && player.playbackState != Player.STATE_ENDED) {
                        if (requestPlayerFocus(player)) {
                            runCatching {
                                if (player.playbackState == Player.STATE_IDLE) player.prepare()
                                applyPlayerVolume(player)
                                player.playWhenReady = true
                            }
                        }
                    }
                }
                else -> Unit
            }
        }
        playerLifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            playerLifecycleOwner.lifecycle.removeObserver(observer)
            HayalAudioFocusCoordinator.release(HayalAudioFocusCoordinator.Owner.PLAYER)
            runCatching { youtubePlayer?.mute(); youtubePlayer?.pause() }
            youtubeIsPlaying = false
            runCatching { player.playWhenReady = false; player.pause(); player.stop(); player.clearMediaItems() }
            runCatching {
                playerActivity?.window?.let { window ->
                    val attributes = window.attributes
                    attributes.screenBrightness = originalScreenBrightness
                    window.attributes = attributes
                }
            }
        }
    }
}

@Composable
private fun HayTvPlayerSession.CaptionLifecycle() {
    val captionEngine = remember(context) { HayTvLiveCaptionEngine(context) }
    LaunchedEffect(captionEnabled, captionPermissionGranted, captionTarget) {
        if (captionEnabled && captionPermissionGranted) {
            captionEngine.start(
                targetLanguageTag = captionTarget,
                onPartial = { captionPartial = it },
                onCaption = { captionOriginal = it; captionPartial = "" },
                onTranslation = { captionTranslated = it },
                onStatus = { captionStatus = it },
                onError = { captionStatus = it; captionEnabled = false }
            )
        } else {
            captionEngine.stop()
            captionPartial = ""
        }
    }
    DisposableEffect(captionEngine) { onDispose { captionEngine.stop() } }
}

@Composable
private fun HayTvPlayerSession.PlayerSleepTimer(player: ExoPlayer) {
    LaunchedEffect(sleepTimerMinutes) {
        val minutes = sleepTimerMinutes
        if (minutes > 0) {
            delay(minutes * 60_000L)
            playbackRequested = false
            reconnectJob?.cancel(); reconnectJob = null
            player.pause()
            sleepTimerMinutes = 0
        }
    }
}

@Composable
private fun HayTvPlayerSession.PlayerClock() {
    LaunchedEffect(Unit) {
        while (true) {
            playerClockText = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            delay(30_000L)
        }
    }
}

@Composable
private fun HayTvPlayerSession.PlayerVisibility(playerPanelOpen: Boolean,hasPlayable:Boolean,isPlayingNow:Boolean) {
    LaunchedEffect(controlsVisible) {
        if (!controlsVisible) { toolsDrawer = false; libraryDialog = false; adaptiveTray = "none" }
    }
    LaunchedEffect(hasPlayable,playerPanelOpen,controlsVisible){
        if(!hasPlayable&&!playerPanelOpen&&!controlsVisible)controlsVisible=true
    }
    LaunchedEffect(controlsVisible, browseChannelIndex, remoteNavigationPulse, playerPanelOpen, controlsHideSeconds,hasPlayable,isPlayingNow,browseModeHold,keepVodControls,mediaMode) {
        if (controlsVisible&&HayPlayerControlPolicy.canAutoHide(hasPlayable,isPlayingNow,browseModeHold||(keepVodControls&&mediaMode in setOf("movie","series")),playerPanelOpen,controlsHideSeconds)) {
            delay(controlsHideSeconds * 1000L)
            controlsVisible = false
        }
    }
}

@Composable
private fun HayTvPlayerSession.PlayerFocusEffects(
    playerPanelOpen: Boolean,
    playerModalOpen: Boolean,
    shownChannels: List<IptvEntry>,
    selectedChannelPosition: Int,
    ensureRailItemVisible: suspend (Int) -> Unit,
    railLayoutKey: String,
    recordingActive: Boolean,
    recordScheduledAt: Long
) {
    // Drawer and modal changes are the only automatic focus resets. Ordinary D-pad
    // movement must not be overridden by recomposition or the channel index changing.
    LaunchedEffect(controlsVisible, playerPanelOpen, epgDialog, toolsDrawer, libraryDialog, playerModalOpen, adaptiveTray, playerControlsLocked, shownChannels.isEmpty(), railLayoutKey) {
        if (libraryDialog) receivedMediaFiles = HayTvPhoneRemote.receivedMediaFiles()
        if (!playerModalOpen) {
            withFrameNanos { }
            when {
                epgDialog -> runCatching { epgCloseFocusRequester.requestFocus() }
                toolsDrawer -> runCatching { toolsFirstFocusRequester.requestFocus() }
                libraryDialog -> runCatching { libraryFirstFocusRequester.requestFocus() }
                !controlsVisible -> runCatching { playerRootFocusRequester.requestFocus() }
                adaptiveTray == "channels" && shownChannels.isNotEmpty() -> {
                    val index = browseChannelIndex.coerceIn(0, shownChannels.lastIndex)
                    ensureRailItemVisible(index)
                    withFrameNanos { }
                    runCatching { channelEntryFocusRequester.requestFocus() }
                }
                adaptiveTray != "none" -> runCatching { adaptiveTrayHeaderFocus.requestFocus() }
                playerControlsLocked -> runCatching { adaptiveToolsFocus.requestFocus() }
                else -> {
                    if (shownChannels.isNotEmpty()) {
                        val index = selectedChannelPosition.coerceIn(0, shownChannels.lastIndex)
                        ensureRailItemVisible(index)
                    }
                    runCatching { adaptiveBrowseFocus.requestFocus() }
                }
            }
        }
    }
    LaunchedEffect(recordFocusPulse) {
        if(recordFocusPulse>0 && (recordingActive||recordScheduledAt>0L)){withFrameNanos{};delay(50L);runCatching{recordOverlayFocus.requestFocus()}}
    }
    LaunchedEffect(controlsVisible, browseFocusSignal, adaptiveTray, toolsDrawer, libraryDialog, epgDialog, playerModalOpen, railLayoutKey) {
        if (controlsVisible && adaptiveTray == "channels" && !toolsDrawer && !libraryDialog && !epgDialog && !playerModalOpen && shownChannels.isNotEmpty() && browseFocusSignal > 0) {
            val index = browseChannelIndex.coerceIn(0, shownChannels.lastIndex)
            ensureRailItemVisible(index)
            withFrameNanos { }
            runCatching { channelEntryFocusRequester.requestFocus() }
        }
    }

}

@Composable
private fun HayTvPlayerSession.RecordingListEffect() {
    LaunchedEffect(recordingsDialog, recordingRevision) {
        if (recordingsDialog) recordings = withContext(Dispatchers.IO) { HayTvRecordings.list(context).sortedWith(compareBy<HayTvRecording>({it.meta.kind},{it.meta.series},{it.meta.season.toIntOrNull()?:Int.MAX_VALUE},{it.meta.episode},{-it.created})) }
    }
}

@Composable
internal fun HayTvPlayerPage(
    onBack: () -> Unit,
    initialStreamUrl: String = "",
    onOpenApps: (() -> Unit)? = null,
    onOpenHayCast: (() -> Unit)? = null,
    initialEntry: IptvEntry? = null,
    initialCatalog: List<IptvEntry>? = null,
    initialSources: List<IptvSource>? = null,
    initialPrograms: List<IptvProgram>? = null
) {
    val context = LocalContext.current
    val session = remember(context) { HayTvPlayerSession(context, initialCatalog, initialSources) }
    val prefs = remember(context) {
        context.getSharedPreferences("haytv_player", android.content.Context.MODE_PRIVATE)
    }
    val themeId = LocalTheme.current.id
    val styleKey = HayTvApprovedPlayerPolicy.preferenceKey(themeId)
    val defaultStyle = HayTvApprovedPlayerPolicy.defaultStyle(themeId)
    var visualStyle by remember(prefs, themeId) {
        mutableStateOf(HayTvApprovedPlayerPolicy.normalize(themeId, prefs.getString(styleKey, defaultStyle)))
    }
    DisposableEffect(prefs, session, themeId) {
        val listener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { shared, key ->
            if (key == styleKey) {
                visualStyle = HayTvApprovedPlayerPolicy.normalize(themeId, shared.getString(styleKey, defaultStyle))
            } else {
                session.syncPref(key)
            }
        }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        onDispose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    LaunchedEffect(session, visualStyle) {
        // Opening or choosing a visual style must show it; OK/fullscreen and the configured timeout can hide it.
        if (visualStyle != "classic") session.controlsVisible = true
    }
    val premium = visualStyle == "cinema" || visualStyle == "live_center"
    CompositionLocalProvider(
        LocalPlayerCinema provides premium,
        LocalLiveCenter provides (visualStyle == "live_center"),
        LocalApprovedPlayerLayout provides HayTvApprovedPlayerPolicy.resolve(themeId, visualStyle),
        LocalPlayerVisualStyle provides visualStyle,
        LocalReferenceContentMode provides session.mediaMode
    ) {
        session.PlayerContent(onBack, initialStreamUrl, onOpenApps, onOpenHayCast, initialEntry,
            initialCatalog, initialSources, initialPrograms)
    }
}

@Composable
private fun HayTvPlayerSession.PlayerContent(
    onBack: () -> Unit,
    initialStreamUrl: String,
    onOpenApps: (() -> Unit)?,
    onOpenHayCast: (() -> Unit)?,
    initialEntry: IptvEntry?,
    initialCatalog: List<IptvEntry>?,
    initialSources: List<IptvSource>?,
    initialPrograms: List<IptvProgram>?
) {
    val detailPlayback=remember{HayalDetailDiscovery.consumePlayback()}
    val effectiveStreamUrl=detailPlayback?.first?:initialStreamUrl
    DisposableEffect(Unit) {
        onDispose { HayTvRemoteActionBus.capturingKey = false }
    }
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val isTelevisionDevice = remember(context) { context.packageManager.hasSystemFeature(PackageManager.FEATURE_LEANBACK) }
    val scope = rememberCoroutineScope()
    val engine=rememberPlayerEngine()
    val player=engine.player
    val playerLifecycleOwner = LocalLifecycleOwner.current
    PlayerAudioLifecycle(player)

    val recordingActions=rememberPlayerRecordingActions(scope)
    RecordingListEffect()
    val latestPlaybackRequested = rememberUpdatedState(playbackRequested)
    val remoteLongOnlyKeys = LocalRemoteLongPressKeys.current
    val receivedMediaBytes = remember(receivedMediaFiles) { receivedMediaFiles.sumOf { it.length() } }
    val filteredReceivedMediaFiles = remember(receivedMediaFiles, receivedMediaFilter) {
        receivedMediaFiles.filter { file ->
            val ext = file.extension.lowercase(Locale.ROOT)
            when (receivedMediaFilter) {
                "Video" -> ext in setOf("mp4", "m4v", "mkv", "webm", "mov", "avi", "ts", "mpeg", "mpg")
                "Ses" -> ext in setOf("mp3", "m4a", "aac", "ogg", "opus", "wav", "flac")
                "Görsel" -> ext in setOf("jpg", "jpeg", "png", "webp", "gif", "bmp")
                else -> true
            }
        }
    }
    fun testPortal(source: IptvSource) {
        scope.launch {
            portalTestReport = "Portal bağlantısı kontrol ediliyor…"
            portalTestReport = try { withContext(Dispatchers.IO) { IptvRepository.portalDiagnostics(source) } }
            catch (cancel: kotlinx.coroutines.CancellationException) { throw cancel }
            catch (_: Exception) { "Portal bağlantısı başarısız. Adresi, yetkili MAC/cihaz bilgilerini ve ağ bağlantısını kontrol edin." }
        }
    }
    LaunchedEffect(Unit) { prefs.edit().remove("source_url").apply() }
    val fileActions=rememberPlayerFileActions()
    CaptionLifecycle()

    LaunchedEffect(settingsDialog) { if (!settingsDialog) adaptiveSettingsSection = "general" }
    LaunchedEffect(sourceCenterVisible) { if (!sourceCenterVisible) sourceCenterStartSection = "Kaynaklar" }
    val favoriteProfile = AdvancedPrefs.get(context).profile
    val completionKey = "adaptive_completed_v1_" + favoriteProfile.name
    var completedEntries by remember(favoriteProfile) {
        mutableStateOf(if (favoriteProfile == HayalProfile.GUEST) emptySet<String>() else
            prefs.getStringSet(completionKey, emptySet()).orEmpty().toSet())
    }
    LaunchedEffect(favoriteProfile) {
        favorites = IptvVault.favorites(context)
        favoriteOrderKeys = IptvVault.favoriteOrder(context)
        if (favoriteProfile != HayalProfile.MAIN) {
            epgReminderSelection = null
            epgReminderListDialog = false
        }
    }
    val playerModalOpen = sourceCenterVisible || sourceListDialog || sourceDialog || searchDialog || settingsDialog ||
        pinDialog || pinSetupDialog || multiViewDialog || fullGuideDialog || favoriteMosaicDialog || epgReminderListDialog || epgReminderSelection != null || recordingsDialog || recordVodDialog || recordPlanDialog || infoDialog || historyDialog || categoryDialog || backupDialog || captionDialog || playbackStatsDialog ||
        trackDialogType != C.TRACK_TYPE_UNKNOWN || recordingDelete != null || receivedPreviewImage != null || receivedDeleteCandidate != null || remotePendingEntry != null || deleteSourceId.isNotBlank() || portalTestReport != null || remoteResetConfirm
    val playerPanelOpen = toolsDrawer || libraryDialog || epgDialog || playerModalOpen || adaptiveTray != "none"
    val pendingHomeOpen = remember(context) { IptvHomeContentRepository.consumePendingOpen(context) }
    val detailRecordRequest=remember(context,pendingHomeOpen){
        val request=context.getSharedPreferences("hayal_detail_record",android.content.Context.MODE_PRIVATE)
        val source=request.getString("source","").orEmpty();val item=request.getString("item","").orEmpty()
        val age=System.currentTimeMillis()-request.getLong("at",0)
        request.edit().clear().apply()
        (source to item).takeIf{age in 0L..120000L&&it==pendingHomeOpen}
    }

    val currentChannel = channels.getOrNull(channelIndex)
    val entryPlaybackKey = currentChannel?.let { "${it.sourceId}|${it.id}" }.orEmpty()
    LaunchedEffect(entryPlaybackKey) {
        if(recordPlanDialog){recordPlanDialog=false;recordPlanError=""}
        recordTargetMode="Cihaz";recordTargetUri="";recordTargetError=""
        scheduleRights=false
        recordPlanProgram=null
    }
    var externalSubtitle by remember(entryPlaybackKey) { mutableStateOf<Pair<android.net.Uri, String>?>(null) }
    var subtitleResumePosition by remember(entryPlaybackKey) { mutableStateOf<Long?>(null) }
    val latestSubtitleKey = rememberUpdatedState(entryPlaybackKey)
    val externalSubtitlePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null && subtitlePickKey == latestSubtitleKey.value) {
            val name = runCatching { context.contentResolver.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null } }.getOrNull().orEmpty()
            val mime = when (name.substringAfterLast(".").lowercase(Locale.ROOT)) {
                "srt" -> androidx.media3.common.MimeTypes.APPLICATION_SUBRIP
                "ass", "ssa" -> androidx.media3.common.MimeTypes.TEXT_SSA
                "vtt" -> androidx.media3.common.MimeTypes.TEXT_VTT
                "ttml", "dfxp" -> androidx.media3.common.MimeTypes.APPLICATION_TTML
                else -> context.contentResolver.getType(uri)?.takeIf { it in setOf(androidx.media3.common.MimeTypes.APPLICATION_SUBRIP, androidx.media3.common.MimeTypes.TEXT_SSA, androidx.media3.common.MimeTypes.TEXT_VTT, androidx.media3.common.MimeTypes.APPLICATION_TTML) }
            }
            if (mime == null) playbackError = "Desteklenen altyazılar: SRT, ASS, SSA, VTT, TTML."
            else {
                subtitleResumePosition = player.currentPosition.coerceAtLeast(0L)
                externalSubtitle = uri to mime
            }
        }
    }
    var archiveSelection by remember(entryPlaybackKey) { mutableStateOf<Pair<String, String>?>(null) }
    val selectedPortalSource = sources.firstOrNull { it.id == currentChannel?.sourceId }
    val needsPortalResolution = currentChannel != null && currentChannel.kind != "series" && selectedPortalSource?.type in setOf("stalker", "stremio")
    var resolvedPortalEntry by remember(entryPlaybackKey, selectedPortalSource) { mutableStateOf<IptvEntry?>(null) }
    var portalResolutionAttempt by remember(entryPlaybackKey) { mutableIntStateOf(0) }
    var portalAutoRefreshed by remember(entryPlaybackKey) { mutableStateOf(false) }
    var portalResolving by remember(entryPlaybackKey) { mutableStateOf(false) }
    val mayPlaySelectedEntry = entryPlaybackKey !in lockedChannelKeys || unlockedPlaybackKey == entryPlaybackKey
    LaunchedEffect(entryPlaybackKey, selectedPortalSource, portalResolutionAttempt, mayPlaySelectedEntry) {
        val item = currentChannel ?: return@LaunchedEffect
        val source = selectedPortalSource ?: return@LaunchedEffect
        if (!needsPortalResolution || !mayPlaySelectedEntry) return@LaunchedEffect
        resolvedPortalEntry = null
        portalResolving = true
        try { resolvedPortalEntry = resolveHayTvStream(source, item) }
        catch (cancel: kotlinx.coroutines.CancellationException) { throw cancel }
        catch (_: Exception) { sourceError = "Portal yayın bağlantısı alınamadı. Hesap yetkisini ve ağı kontrol edin." }
        finally { portalResolving = false }
    }
    val playableEntry = if (needsPortalResolution) resolvedPortalEntry else currentChannel
    val readyDirectoryEntry = playableEntry?.sourceId in setOf("hayalos-builtin-nexus-tr", "hayalos-builtin-radio-tr")
    val playbackUrls = remember(entryPlaybackKey, playableEntry?.streamUrl, playableEntry?.alternateUrls, readyDirectoryEntry) {
        val urls = (listOfNotNull(playableEntry?.streamUrl?.takeIf { it.isNotBlank() }) + playableEntry?.alternateUrls.orEmpty()).distinct()
        if (readyDirectoryEntry) HayTvReadyStreamPolicy.order(urls,
            prefs.getString(HayTvReadyStreamPolicy.preferenceKey(entryPlaybackKey), null), System.currentTimeMillis(),
            prefs.getString(HayTvReadyStreamPolicy.failureKey(entryPlaybackKey), null))
        else urls
    }
    var alternateIndex by remember(entryPlaybackKey, playbackUrls) { mutableIntStateOf(0) }
    var localTimeshiftEnabled by remember(entryPlaybackKey) { mutableStateOf(false) }
    var recordingActive by remember(entryPlaybackKey) { mutableStateOf(false) }
    var recordingPaused by remember(entryPlaybackKey) { mutableStateOf(false) }
    var recordingFinishing by remember(entryPlaybackKey) { mutableStateOf(false) }
    var recordingLimit by remember(entryPlaybackKey) { mutableIntStateOf(7200) }
    var recordingElapsed by remember(entryPlaybackKey) { mutableIntStateOf(0) }
    var recordScheduledAt by remember(entryPlaybackKey) { mutableLongStateOf(0L) }
    var recordWallEnd by remember(entryPlaybackKey){mutableLongStateOf(0L)}
    var scheduleRemaining by remember(entryPlaybackKey) { mutableIntStateOf(0) }
    val recordControl = remember(entryPlaybackKey) { HayTvRecordingControl() }
    var localTimeshiftUrl by remember(entryPlaybackKey) { mutableStateOf<String?>(null) }
    val providerPlaybackUrl = playbackUrls.getOrNull(alternateIndex).orEmpty()
    val activePlaybackUrl = localTimeshiftUrl ?: archiveSelection?.first ?: providerPlaybackUrl
    var firstProgressMs by remember(entryPlaybackKey, activePlaybackUrl) { mutableLongStateOf(-1L) }
    val localTimeshiftSource = sources.firstOrNull { it.id == currentChannel?.sourceId }
    val canLocalTimeshift = providerPlaybackUrl.isNotBlank() && currentChannel?.kind == "live" && currentChannel?.let(::hayIsRadioEntry) != true && archiveSelection == null &&
        (localTimeshiftSource?.type == "hls" || currentChannel?.versionLabel.equals("HLS", true) || providerPlaybackUrl.substringBefore('?').endsWith(".m3u8", true))
    val canVodRecord=currentChannel?.kind in setOf("movie","episode") && archiveSelection==null && providerPlaybackUrl.startsWith("https://") && (providerPlaybackUrl.substringBefore('?').endsWith(".m3u8",true)||HayTvRecordings.directExtension(providerPlaybackUrl)!=null)
    val canRecord=canLocalTimeshift||canVodRecord
    var recordingMeta by remember(entryPlaybackKey){mutableStateOf(HayRecordingMeta())}
    var localRecordId by remember(entryPlaybackKey){mutableStateOf("")}
    var localRecordTitle by remember(entryPlaybackKey){mutableStateOf("")}
    var localRecordTarget by remember(entryPlaybackKey){mutableStateOf("")}

    var recordSeason by remember(entryPlaybackKey){mutableStateOf(Regex("(?i)S([0-9]+)E").find(currentChannel?.name.orEmpty())?.groupValues?.get(1)?:Regex("[0-9]+").find(currentChannel?.group.orEmpty())?.value.orEmpty())}
    var recordEpisode by remember(entryPlaybackKey){mutableStateOf(currentChannel?.name.orEmpty())}
    var recordYear by remember(entryPlaybackKey){mutableStateOf(currentChannel?.releaseYear.orEmpty())}
    var recordDate by remember(entryPlaybackKey){mutableStateOf(currentChannel?.releaseDate.orEmpty())}
    var recordRights by remember(entryPlaybackKey){mutableStateOf(false)}
    fun beginRecording(seconds: Int) {
        if(recordingActive || !canRecord || !mayPlaySelectedEntry || entryPlaybackKey in lockedChannelKeys) return
        recordScheduledAt=0L; scheduleRemaining=0
        localTimeshiftEnabled=false;localTimeshiftUrl=null
        recordingLimit=seconds.coerceIn(60,7200);recordingElapsed=0
        localRecordId="haytv-dvr-"+java.util.UUID.randomUUID()
        recordControl.paused=false;recordControl.stopRequested=false
        recordingPaused=false;recordingFinishing=false;recordingActive=true
    }
    fun finishRecording(){
        if(recordingActive&&!recordingFinishing){
            recordingFinishing=true;recordControl.stopRequested=true
        }
    }
    fun toggleRecordingPause(){
        if(recordingActive&&!recordingFinishing){recordingPaused=!recordingPaused;recordControl.paused=recordingPaused}
    }
    LaunchedEffect(entryPlaybackKey,canRecord,mayPlaySelectedEntry,providerPlaybackUrl,loading){
        if(!detailRecordHandled&&detailRecordRequest!=null&&currentChannel?.sourceId==detailRecordRequest.first&&currentChannel?.id==detailRecordRequest.second&&mayPlaySelectedEntry&&providerPlaybackUrl.isNotBlank()&&!loading){
            detailRecordHandled=true
            if(canRecord&&entryPlaybackKey !in lockedChannelKeys){controlsVisible=true;recordPlanMode="Hızlı";recordPlanDialog=true}
            else android.widget.Toast.makeText(context,"Bu yayın için yerel HLS kayıt desteği bulunamadı.",android.widget.Toast.LENGTH_LONG).show()
        }
    }
    LaunchedEffect(recordScheduledAt,entryPlaybackKey,canLocalTimeshift,mayPlaySelectedEntry){
        val target=recordScheduledAt
        if(target>0L){
            while(android.os.SystemClock.elapsedRealtime()<target){
                scheduleRemaining=((target-android.os.SystemClock.elapsedRealtime()+999L)/1000L).toInt().coerceAtLeast(0)
                delay(500L)
            }
            recordScheduledAt=0L;scheduleRemaining=0
            if(canLocalTimeshift&&mayPlaySelectedEntry){
                val remaining=if(recordWallEnd>0L)((recordWallEnd-System.currentTimeMillis())/1000L).toInt() else recordingLimit
                if(remaining>=60)beginRecording(remaining)
            }
        }
    }
    LaunchedEffect(recordingActive,recordWallEnd){
        if(recordingActive&&recordWallEnd>0L){
            while(System.currentTimeMillis()<recordWallEnd)delay(500L)
            finishRecording()
        }
        if(!recordingActive&&recordScheduledAt==0L)recordWallEnd=0L
    }
    LaunchedEffect(recordingActive,recordingPaused,recordingFinishing){
        if(recordingActive&&!recordingPaused&&!recordingFinishing){
            while(recordingElapsed<recordingLimit){delay(1000L);recordingElapsed++}
            finishRecording()
        }
    }
    LaunchedEffect(recordingActive, entryPlaybackKey, providerPlaybackUrl, archiveSelection, mayPlaySelectedEntry, entryPlaybackKey in lockedChannelKeys) {
        if (!recordingActive) return@LaunchedEffect
        if (!canRecord || !mayPlaySelectedEntry || entryPlaybackKey in lockedChannelKeys || currentChannel == null) { recordingActive = false; return@LaunchedEffect }
        try {
            if(canVodRecord&&HayTvRecordings.directExtension(providerPlaybackUrl)!=null){
                HayTvRecordings.saveDirect(context,providerPlaybackUrl,localTimeshiftSource,localRecordTitle.ifBlank{currentChannel.name},recordingMeta,recordControl,localRecordId)
            }else HayTvLocalTimeshift(context, providerPlaybackUrl, localTimeshiftSource,
                maxWindowSeconds = recordingLimit, maxBytes = 2L * 1024 * 1024 * 1024, recordingTitle = localRecordTitle.ifBlank{currentChannel.name}, recordingControl = recordControl, recordingMeta=recordingMeta,vod=canVodRecord,recordingId=localRecordId).record { }
            if(localRecordTarget.startsWith(HayTvDriveRecording.PREFIX)){
                HayTvDriveRecording.enqueue(context,localRecordTarget.removePrefix(HayTvDriveRecording.PREFIX),localRecordId)
            }else if(localRecordTarget.isNotBlank()) HayTvRecordingStorage.copyToTree(context,localRecordTarget,localRecordId)
        } catch (cancel: kotlinx.coroutines.CancellationException) { throw cancel }
        catch (_: Exception) { android.widget.Toast.makeText(context, "Kayıt durdu. Varsa tamamlanan bölümler Kayıtlarım bölümünde saklandı.", android.widget.Toast.LENGTH_LONG).show() }
        finally { recordingActive = false; recordingPaused = false; recordingFinishing = false; recordingRevision += 1 }
    }
    LaunchedEffect(localTimeshiftEnabled, entryPlaybackKey, providerPlaybackUrl, archiveSelection, mayPlaySelectedEntry) {
        if (!localTimeshiftEnabled || !canLocalTimeshift || !mayPlaySelectedEntry) { localTimeshiftUrl = null; return@LaunchedEffect }
        try {
            HayTvLocalTimeshift(context, providerPlaybackUrl, localTimeshiftSource).record { url -> localTimeshiftUrl = url }
        } catch (cancel: kotlinx.coroutines.CancellationException) {
            throw cancel
        } catch (e: Exception) {
            localTimeshiftUrl = null
            localTimeshiftEnabled = false
            android.widget.Toast.makeText(context, "Yerel Timeshift başlatılamadı veya durdu: " + (e.message?.takeIf { !it.contains("://") } ?: "Yayın hatası"), android.widget.Toast.LENGTH_LONG).show()
        }
    }
    DisposableEffect(playerLifecycleOwner, entryPlaybackKey) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) { recordScheduledAt=0L;recordWallEnd=0L; recordingActive = false; localTimeshiftEnabled = false; localTimeshiftUrl = null }
        }
        playerLifecycleOwner.lifecycle.addObserver(observer)
        onDispose { playerLifecycleOwner.lifecycle.removeObserver(observer) }
    }
    val latestLocalTimeshiftFailure = rememberUpdatedState<() -> Boolean> {
        if (localTimeshiftUrl != null) {
            localTimeshiftUrl = null
            localTimeshiftEnabled = false
            true
        } else false
    }
    val latestAlternate = rememberUpdatedState<() -> Boolean> {
        if (archiveSelection == null && !localTimeshiftEnabled && alternateIndex + 1 < playbackUrls.size) {
            alternateIndex += 1
            true
        } else false
    }
    // The lock must gate every visual surface, not only the native ExoPlayer.
    val visiblePlaybackUrl = HayTvPlaybackPresentation.visibleUrl(activePlaybackUrl, mayPlaySelectedEntry)
    val hasPlayableContent=visiblePlaybackUrl.isNotBlank()&&currentChannel?.kind!="series"&&!portalResolving
    PlayerVisibility(playerPanelOpen,hasPlayableContent,isPlaying)
    val youtubeVideoId = remember(visiblePlaybackUrl) {
        extractYouTubeVideoId(visiblePlaybackUrl)
    }
    fun activePlayerIsPlaying(): Boolean = if (youtubeVideoId != null) youtubeIsPlaying else player.isPlaying
    fun playActivePlayer() {
        if (visiblePlaybackUrl.isBlank()) {
            playbackError = if (!mayPlaySelectedEntry) "Bu içerik PIN korumasında." else "Önce bir içerik seçin."
            return
        }
        if (HayalAudioFocusCoordinator.currentOwner() != HayalAudioFocusCoordinator.Owner.PLAYER) {
            if (!requestPlayerFocus(player)) return
        }
        playbackRequested = true
        playbackError = ""
        applyPlayerVolume(player)
        if (youtubeVideoId != null) youtubePlayer?.play() else player.play()
    }
    fun pauseActivePlayer() {
        playbackRequested = false
        reconnectJob?.cancel(); reconnectJob = null
        HayalAudioFocusCoordinator.release(HayalAudioFocusCoordinator.Owner.PLAYER)
        if (youtubeVideoId != null) { youtubePlayer?.pause(); youtubeIsPlaying = false } else player.pause()
        isPlaying = false
    }
    LaunchedEffect(allEntries) {
        HayTvPhoneRemote.updateContentCatalog(context,
            allEntries.asSequence()
                .filter { it.kind in setOf("live", "radio", "movie", "series", "episode") }
                .map { HayCastRemoteItem(it.sourceId, it.id, it.name, it.kind, it.group) }
                .toList()
        )
    }
    fun togglePlayback() { if (playbackRequested) pauseActivePlayer() else playActivePlayer() }
    val latestPlayerPosition = rememberUpdatedState(if (youtubeVideoId != null) (youtubeCurrentSecond * 1000f).toLong() else player.currentPosition.coerceAtLeast(0L))
    val latestYoutubeId = rememberUpdatedState(youtubeVideoId)
    val latestYoutubeSecond = rememberUpdatedState(youtubeCurrentSecond)
    val latestYoutubePlaying = rememberUpdatedState(youtubeIsPlaying)
    LaunchedEffect(currentChannel?.sourceId, currentChannel?.id) { radioNowPlaying = "" }
    fun openTrackPicker(type: Int, title: String) {
        if (youtubeVideoId != null) {
            android.widget.Toast.makeText(context, "YouTube akışının parça ve kalite seçimi YouTube tarafından yönetilir.", android.widget.Toast.LENGTH_LONG).show()
            return
        }
        val choices = buildList {
            add(HayTvTrackChoice(-1, -1, if(type==C.TRACK_TYPE_VIDEO)"Otomatik • ağ hızına göre" else "Otomatik"))
            if(type==C.TRACK_TYPE_VIDEO)add(HayTvTrackChoice(-3,-1,"En yüksek desteklenen kalite"))
            if (type == C.TRACK_TYPE_TEXT) add(HayTvTrackChoice(-2, -1, "Altyazıyı kapat"))
            player.currentTracks.groups.forEachIndexed { groupIndex, group ->
                if (group.type == type) {
                    for (trackIndex in 0 until group.length) {
                        if (!group.isTrackSupported(trackIndex)) continue
                        val format = group.getTrackFormat(trackIndex)
                        val label = when (type) {
                            C.TRACK_TYPE_AUDIO -> listOfNotNull(
                                format.language?.takeIf { it.isNotBlank() }?.uppercase(Locale.ROOT),
                                format.label?.takeIf { it.isNotBlank() }
                            ).joinToString(" • ").ifBlank { "Ses ${trackIndex + 1}" }
                            C.TRACK_TYPE_VIDEO -> buildString {
                                append(if (format.height > 0) "${format.height}p" else "Video ${trackIndex + 1}")
                                if (format.bitrate > 0) append(" • ${format.bitrate / 1000} kbps")
                            }
                            else -> format.label?.takeIf { it.isNotBlank() } ?: "Parça ${trackIndex + 1}"
                        }
                        add(HayTvTrackChoice(groupIndex, trackIndex, label, group.mediaTrackGroup))
                    }
                }
            }
        }
        if (choices.none { it.groupIndex >= 0 } && type != C.TRACK_TYPE_TEXT) {
            playbackError = if (type == C.TRACK_TYPE_AUDIO)
                "Bu yayında henüz seçilebilir bir ses parçası bulunamadı."
            else if (type == C.TRACK_TYPE_TEXT) "Bu yayında seçilebilir altyazı bulunamadı."
            else "Bu yayında henüz desteklenen görüntü parçası bulunamadı."
            return
        }
        trackChoices = if(type==C.TRACK_TYPE_VIDEO)choices.filter{it.groupIndex<0}+choices.filter{it.groupIndex>=0}.sortedWith(compareByDescending<HayTvTrackChoice>{player.currentTracks.groups[it.groupIndex].getTrackFormat(it.trackIndex).height}.thenByDescending{player.currentTracks.groups[it.groupIndex].getTrackFormat(it.trackIndex).bitrate}) else choices
        trackDialogTitle = title
        trackDialogType = type
    }
    val recentEntries = remember(allEntries, recentEntryKeys) {
        recentEntryKeys.mapNotNull { key ->
            val sourceId = key.substringBefore("|")
            val entryId = key.substringAfter("|", "")
            allEntries.firstOrNull { it.sourceId == sourceId && it.id == entryId }
        }.take(12)
    }
    fun isEntryLocked(entry: IptvEntry): Boolean = (entry.sourceId + "|" + entry.id) in lockedChannelKeys
    val currentChannelIdForRetry = rememberUpdatedState(currentChannel?.let { "${it.sourceId}|${it.id}|$activePlaybackUrl" })
    val currentChannelForTracks = rememberUpdatedState(currentChannel)
    LaunchedEffect(currentChannel?.sourceId, currentChannel?.id, activePlaybackUrl) {
        reconnectJob?.cancel()
        reconnectJob = null
        reconnectAttempts = 0
        trackDialogType = C.TRACK_TYPE_UNKNOWN
        trackChoices = emptyList()
    }
    val isLiveContent = currentChannel?.kind == "live" && currentChannel?.let(::hayIsRadioEntry) != true
    val guideSource = if (isLiveContent) sources.firstOrNull { it.id == currentChannel?.sourceId } else null
    val programs = epgSnapshot?.takeIf { it.first == guideSource }?.second ?: initialPrograms.orEmpty().filter { it.sourceId == guideSource?.id }
    LaunchedEffect(guideSource, epgRefreshSignal) {
        val source = guideSource
        epgLoading = false
        epgError = ""
        epgSnapshot = null
        if (source == null) return@LaunchedEffect
        while (true) {
            val cached = epgCache[source]
            val age = cached?.let { android.os.SystemClock.elapsedRealtime() - it.first } ?: Long.MAX_VALUE
            if (cached != null) epgSnapshot = source to cached.second
            if (age >= 15 * 60_000L) {
                epgLoading = true
                try {
                    val loaded = withContext(Dispatchers.IO) { loadHayTvEpg(source) }
                        .filter { it.endMillis > System.currentTimeMillis() - 7 * 24 * 60 * 60_000L && it.endMillis > it.startMillis }
                        .distinctBy { Triple(it.channelId, it.startMillis, it.endMillis) }
                    if (loaded.isNotEmpty()) {
                        epgCache.remove(source)
                        epgCache[source] = android.os.SystemClock.elapsedRealtime() to loaded
                        while (epgCache.size > 4) epgCache.remove(epgCache.keys.first())
                        epgSnapshot = source to loaded
                        epgError = ""
                    } else epgError = "Kaynak program bilgisi döndürmedi."
                } catch (cancel: kotlinx.coroutines.CancellationException) {
                    throw cancel
                } catch (_: Exception) {
                    epgError = "Program rehberi yüklenemedi."
                } finally {
                    epgLoading = false
                }
            }
            delay(if (epgError.isNotBlank()) 2 * 60_000L else 15 * 60_000L)
        }
    }
    val guide=rememberPlayerGuide(programs,currentChannel,guideSource)

    LaunchedEffect(currentChannel?.sourceId, currentChannel?.id, currentChannel?.name, currentChannel?.kind, guide.currentProgram?.title, isPlaying, volume, muted, playerControlsLocked) {
        if (HayRadioMini.entry != null) return@LaunchedEffect
        HayTvPhoneRemote.updatePlayerStatus(
            title = currentChannel?.name.orEmpty(),
            kind = currentChannel?.kind.orEmpty(),
            program = guide.currentProgram?.title.orEmpty(),
            playing = isPlaying,
            volumePercent = (volume * 100).toInt(),
            muted = muted,
            controlsLocked = playerControlsLocked
        )
    }

    val categoryItems = remember(mediaMode, channels, selectedSeries, favorites) {
        val counts = linkedMapOf<String, Int>()
        fun count(key: String) { if (key.isNotBlank()) counts[key] = (counts[key] ?: 0) + 1 }
        val liveOrder = HayTvLiveCategoryPolicy.order
        val liveMode = mediaMode == "live" || mediaMode == "radio"
        counts["Tümü"] = channels.size
        if (liveMode) { counts["Favori TV"] = 0; counts["Favori Radyo"] = 0 } else counts["Favoriler"] = 0
        channels.forEach { entry ->
            val keys = linkedSetOf<String>()
            if (IptvVault.isFavorite(favorites, entry.id, entry.sourceId)) {
                keys.add(if (!liveMode) "Favoriler" else if (hayIsRadioEntry(entry)) "Favori Radyo" else "Favori TV")
            }
            if (liveMode) {
                keys.addAll(HayTvLiveCategoryPolicy.catalogKeys(entry.group))
            } else {
                keys.add(entry.group.trim())
                if (selectedSeries == null) keys.addAll(entry.genre.split(",", "|", ";", "•").map { it.trim() })
            }
            keys.remove("Tümü")
            keys.forEach(::count)
        }
        val order = if (liveMode) (listOf("Tümü", "Favori TV", "Favori Radyo") + liveOrder.filter { it in counts } + counts.keys).distinct()
            else if (selectedSeries != null) listOf("Tümü", "Favoriler") + counts.keys.filterNot { it in setOf("Tümü", "Favoriler") }
                .sortedBy { Regex("\\d+").find(it)?.value?.toIntOrNull() ?: Int.MAX_VALUE }
            else counts.keys.toList()
        order.map { key ->
            val title = if (key in setOf("Tümü", "Favoriler", "Favori TV", "Favori Radyo")) key else hayTranslateCategoryTitle(key)
            HayCategory(title, hayCategoryIcon(title, mediaMode), counts[key] ?: 0, hayCategoryAccent(title), key)
        }
    }

    fun belongsToCategory(entry: IptvEntry, selected: String): Boolean {
        if (selected == "Tümü") return true
        if (selected == "Favoriler") return IptvVault.isFavorite(favorites, entry.id, entry.sourceId)
        if (selected == "Favori TV") return IptvVault.isFavorite(favorites, entry.id, entry.sourceId) && !hayIsRadioEntry(entry)
        if (selected == "Favori Radyo") return IptvVault.isFavorite(favorites, entry.id, entry.sourceId) && hayIsRadioEntry(entry)
        if (mediaMode == "live" || mediaMode == "radio") {
            return HayTvLiveCategoryPolicy.matches(entry.group,selected)
        }
        return entry.group.equals(selected, true) || entry.genre.split(",", "|", ";", "•").any { it.trim().equals(selected, true) }
    }

    val visibleCategoryItems = remember(categoryItems, hiddenCategories) { categoryItems.filter { it.title == "Tümü" || it.filterKey !in hiddenCategories } }
    val filteredChannels = remember(channels, category, favorites, mediaMode, selectedSeries, favoriteOrderKeys,sortCatalogAz) {
        val filtered = channels.filter { belongsToCategory(it, category) }
        if (category in setOf("Favoriler", "Favori TV", "Favori Radyo")) {
            val order = favoriteOrderKeys.withIndex().associate { it.value to it.index }
            filtered.sortedWith(compareBy<IptvEntry> { order[it.sourceId + "|" + it.id] ?: Int.MAX_VALUE }.thenBy { it.name.lowercase(Locale("tr", "TR")) })
        } else if(sortCatalogAz&&selectedSeries==null)filtered.sortedBy{it.name.lowercase(Locale.forLanguageTag("tr-TR"))} else filtered
    }
    val modeCounts = remember(allEntries, favorites) {
        val result = IntArray(6)
        allEntries.forEach { item ->
            when (item.kind) {
                "live", "radio" -> if (hayIsRadioEntry(item)) { result[3]++; if (IptvVault.isFavorite(favorites, item.id, item.sourceId)) result[5]++ }
                    else { result[0]++; if (IptvVault.isFavorite(favorites, item.id, item.sourceId)) result[4]++ }
                "movie" -> result[2]++
                "series", "episode" -> result[1]++
            }
        }
        result
    }
    val shownChannels = remember(filteredChannels, searchText) {
        if (searchText.isBlank()) filteredChannels else filteredChannels.filter {
            it.name.contains(searchText, true) || it.group.contains(searchText, true) ||
                it.genre.contains(searchText, true) || it.description.contains(searchText, true)
        }
    }
    val selectedChannelPosition = remember(shownChannels, currentChannel?.id, currentChannel?.sourceId) {
        shownChannels.indexOfFirst { it.id == currentChannel?.id && it.sourceId == currentChannel?.sourceId }.coerceAtLeast(0)
    }
    LaunchedEffect(shownChannels, currentChannel?.id, currentChannel?.sourceId) {
        browseChannelIndex = selectedChannelPosition
    }
    // Keep the complete channel sequence available to D-pad focus traversal.
    // The old fixed 6/8-item window caused focus to wrap back to the first items.
    val visibleChannels = shownChannels
    val channelRailItemIds = remember(visibleChannels) { visibleChannels.map { "${it.sourceId}|${it.id}" } }
    val channelRailSection = "hayplayer_rail_${mediaMode}_${category}"
    val channelRailState = rememberHayalLazyListState(channelRailSection, itemCount = visibleChannels.size, itemIds = channelRailItemIds)

    fun setMediaMode(mode: String, sourceId: String? = null) {
        manualSelectionGeneration += 1
        playbackRequested = autoPlayNewContent
        browseModeHold=mode in setOf("movie","series")
        adaptiveTray = "none";toolsDrawer=false;libraryDialog=false;epgDialog=false
        loading=false
        remoteNavigationPulse++
        browseFocusSignal += 1
        if (mode == "radio") { selectedRadioSource = sourceId; radioReloadSignal += 1 }
        mediaMode = mode
        selectedSeries = null
        category = "Tümü"
        val available = if (sourceId == null) allEntries else allEntries.filter { it.sourceId == sourceId }
        channels = when (mode) {
            "live" -> available.filter { it.kind == "live" && !hayIsRadioEntry(it) }
            "radio" -> available.filter { hayIsRadioEntry(it) }
            "movie" -> available.filter { it.kind == "movie" }
            else -> available.filter { it.kind == "series" }
        }
        channelIndex = 0
        if (mode == "live" && startWithFavorites) {
            val firstFavorite = channels.indexOfFirst { IptvVault.isFavorite(favorites, it.id, it.sourceId) }
            if (firstFavorite >= 0) {
                channelIndex = firstFavorite
                category = "Favori TV"
            }
        }
        controlsVisible = true
    }

    LaunchedEffect(mediaMode, selectedRadioSource, radioReloadSignal) {
        if (mediaMode == "radio") {
            val radioSource = sources.firstOrNull { it.type == "radio-browser" } ?: HAYALOS_BUILTIN_IPTV_SOURCES.last()
            // Opening a station from an imported source must never trigger the unrelated
            // built-in directory's consent screen or replace the currently selected station.
            if (!HayTvRadioDirectoryPolicy.shouldLoad(selectedRadioSource, radioSource.id,
                    channels.any { hayIsRadioEntry(it) }, pendingHomeOpen?.first == radioSource.id)) return@LaunchedEffect
            if(!HayTvSourceConsent.builtInAllowed(context,radioSource)){sourceError="Radyo dizinini kişisel kaynak olarak kullanmak için önce yayın hakkını kontrol edip onay ver.";sourceCenterVisible=true;return@LaunchedEffect}
            if (channels.any { it.sourceId == radioSource.id } && pendingHomeOpen?.first != radioSource.id) return@LaunchedEffect
            val generation=manualSelectionGeneration
            loading = true
            try {
                val directory = runCatching { loadHayTvEntries(context, radioSource, preferCache = true) }
                    .getOrDefault(emptyList())
                    .map { it.copy(sourceId = radioSource.id) }
                if (directory.isNotEmpty()) {
                    launch(Dispatchers.IO) { IptvHomeContentRepository.save(context, radioSource, directory) }
                    val merged = (allEntries.filterNot {
                        it.sourceId == "radio-browser" || it.sourceId == radioSource.id
                    } + directory).distinctBy { it.sourceId + "|" + it.id }
                    allEntries = merged
                    if(mediaMode!="radio"||manualSelectionGeneration!=generation)return@LaunchedEffect
                    activeSourceId = radioSource.id
                    sourceError = ""
                    channels = merged.filter { (selectedRadioSource == null || it.sourceId == radioSource.id) && hayIsRadioEntry(it) }
                    if (channels.isNotEmpty()) {
                        val requestedRadioId = pendingHomeOpen?.takeIf { it.first == radioSource.id }?.second
                        channelIndex = channels.indexOfFirst { it.id == requestedRadioId }.takeIf { it >= 0 } ?: 0
                    }
                } else {
                    sourceError = "Türkiye radyo kataloğu şu anda alınamadı. İnternet bağlantısını kontrol edip yeniden deneyin."
                }
            } finally {
                loading = false
            }
        }
    }

    fun importSourceFromCenter(name: String, address: String, type: String, username: String, password: String, epg: String, profile: HayTvPortalProfile) {
        scope.launch {
            sourceCenterLoading = true
            sourceCenterError = ""
            val builtIn = HayTvSourceConsent.builtInForImport(address, type)
            if (builtIn != null) {
                if (!HayTvSourceConsent.builtInAllowed(context, builtIn)) {
                    sourceCenterVisible = true
                    sourceCenterError = "Topluluk dizinini kişisel kaynak olarak eklemek için önce kullanım onayı ver."
                    sourceCenterLoading = false
                    return@launch
                }
                sourceCenterVisible = false
                activeSourceId = builtIn.id
                if (builtIn.type == "radio-browser") {
                    val refreshed = loadHayTvEntries(context, builtIn)
                    allEntries = allEntries.filterNot { it.sourceId == builtIn.id } + refreshed
                    launch(Dispatchers.IO) { IptvHomeContentRepository.save(context, builtIn, refreshed) }
                    setMediaMode("radio", builtIn.id)
                    sourceCenterLoading = false
                    return@launch
                }
                var builtInEntries = allEntries.filter { it.sourceId == builtIn.id }
                if (builtInEntries.isEmpty() || TurkiyeCatalog.includes(builtIn)) {
                    builtInEntries = runCatching {
                        loadHayTvEntries(context, builtIn).map { it.copy(sourceId = builtIn.id) }
                    }.getOrDefault(emptyList())
                    if (builtInEntries.isNotEmpty()) {
                        allEntries = allEntries.filterNot { it.sourceId == builtIn.id } + builtInEntries
                    }
                }
                if (builtInEntries.isNotEmpty()) { IptvHomeContentRepository.save(context,builtIn,builtInEntries);setMediaMode(if(builtIn.type=="open-films")"movie" else "live", builtIn.id); sourceCenterVisible = false }
                else { sourceCenterVisible = true; sourceCenterError = "Türkiye TV kataloğu şu anda alınamadı. Daha sonra yeniden deneyin." }
                sourceCenterLoading = false
                return@launch
            }
            val source = IptvSource(
                id = "haytv-" + (type+"|"+address+"|"+username).hashCode(),
                name = name.trim().ifBlank { "HayTv Kaynağı" },
                type = type,
                address = address.trim(),
                username = username,
                password = password,
                epgUrl = epg, portalModel = profile.model, portalSerial = profile.serial,
                portalDeviceId = profile.deviceId, portalTimeZone = profile.zone
            )
            runCatching {
                require(source.address.isNotBlank()) { "Kaynak adresi boş olamaz." }
                require(source.type != "xtream" || (source.username.isNotBlank() && source.password.isNotBlank())) {
                    "Xtream kullanıcı adı ve şifresi gerekli."
                }
                val entries = loadHayTvEntries(context, source)
                require(entries.any { it.kind in setOf("live", "radio", "movie", "series", "episode") }) {
                    "Kaynakta içe aktarılabilir TV, film veya dizi içeriği bulunamadı."
                }
                val taggedEntries = entries.map { it.copy(sourceId = source.id) }
                val saved = IptvVault.loadForWrite(context).filterNot { it.id == source.id } + source
                IptvVault.save(context, saved)
                IptvHomeContentRepository.save(context, source, taggedEntries)
                sources = HAYALOS_BUILTIN_IPTV_SOURCES + HAYALOS_OPEN_FILMS + saved
                activeSourceId = source.id
                allEntries = allEntries.filterNot { it.sourceId == source.id } + taggedEntries
                val initialMode = when {
                    taggedEntries.any { it.kind == "live" && !hayIsRadioEntry(it) } -> "live"
                    taggedEntries.any { hayIsRadioEntry(it) } -> "radio"
                    taggedEntries.any { it.kind == "movie" } -> "movie"
                    else -> "series"
                }
                setMediaMode(initialMode, source.id)
                sourceCenterVisible = false
            }.onFailure {
                sourceCenterError = "Kaynak içe aktarılamadı. Bağlantıyı ve formatı kontrol et; mevcut kayıtlar korundu."
            }
            sourceCenterLoading = false
        }
    }

    fun hasParentalPinConfigured(): Boolean {
        if (IptvPreferences.hasParentalPin(context)) return true
        val legacyPin = prefs.getString("parental_pin", "").orEmpty()
        if (legacyPin.isBlank()) return false
        IptvPreferences.setParentalPin(context, legacyPin)
        prefs.edit().remove("parental_pin").apply()
        return true
    }
    fun verifyParentalPin(input: String): Boolean {
        if (IptvPreferences.hasParentalPin(context)) return IptvPreferences.verifyParentalPin(context, input)
        val legacyPin = prefs.getString("parental_pin", "").orEmpty()
        if (legacyPin.isBlank() || legacyPin != input) return false
        IptvPreferences.setParentalPin(context, legacyPin)
        prefs.edit().remove("parental_pin").apply()
        return true
    }
    fun openEntry(entry: IptvEntry, resumeEpisodeId: String? = null) {
        manualSelectionGeneration += 1
        val entryKey = entry.sourceId + "|" + entry.id
        if (entryKey in lockedChannelKeys && authorizedUnlockKey != entryKey && unlockedPlaybackKey != entryKey) {
            pendingLockedEntry = entry
            pinInput = ""
            pinError = ""
            if (!hasParentalPinConfigured()) pinSetupDialog = true else pinDialog = true
            return
        }
        if (authorizedUnlockKey == entryKey) { unlockedPlaybackKey = entryKey; authorizedUnlockKey = "" } else if (unlockedPlaybackKey != entryKey) unlockedPlaybackKey = ""
        playbackRequested = true
        recentEntryKeys = (listOf(entryKey) + recentEntryKeys.filterNot { it == entryKey }).take(12)
        prefs.edit().putString("recent_entries_ordered", recentEntryKeys.joinToString("\n")).apply()
        val source = sources.firstOrNull { it.id == entry.sourceId }
        if (activeSourceId != entry.sourceId) activeSourceId = entry.sourceId
        if (entry.kind == "series") {
            browseModeHold=true
            channels=emptyList();channelIndex=0
            val selectionGeneration = manualSelectionGeneration
            val seriesId = entry.seriesId.ifBlank {
                entry.id.substringAfter("stremio:series:", "").ifBlank { entry.id }
            }
            mediaMode = "series"
            selectedSeries = entry
            category = "Tümü"
            adaptiveTray = "channels"
            controlsVisible = true
            loading = true
            scope.launch {
                sourceError = ""
                runCatching {
                    val loaded = when (source?.type) {
                        "xtream", "stalker" -> source?.let { loadHayTvEpisodes(it, entry) }.orEmpty()
                        "stremio" -> source?.let { loadHayTvStremioEpisodes(it, entry.copy(seriesId = seriesId)) }.orEmpty()
                        else -> allEntries.filter { it.kind == "episode" && it.seriesId == seriesId && it.sourceId == entry.sourceId }
                    }
                    loaded.map { it.copy(sourceId = entry.sourceId, seriesId = seriesId) }
                        .sortedWith(
                            compareBy<IptvEntry>(
                                { it.seasonNumber ?: HayTvAdaptivePolicy.season(it.group, it.name) ?: Int.MAX_VALUE },
                                { it.episodeNumber ?: HayTvAdaptivePolicy.episode("", it.name) ?: Int.MAX_VALUE },
                                { it.name.lowercase(Locale("tr", "TR")) }
                            )
                        )
                }.onSuccess { episodes ->
                    if (selectionGeneration != manualSelectionGeneration) return@onSuccess
                    if (episodes.isEmpty()) {
                        sourceError = "Bu dizi için sezon veya bölüm bulunamadı."
                        channels = emptyList()
                        channelIndex = 0
                    } else {
                        allEntries = allEntries.filterNot {
                            it.kind == "episode" && it.sourceId == entry.sourceId && it.seriesId == seriesId
                        } + episodes
                        channels = episodes
                        channelIndex = episodes.indexOfFirst { it.id == resumeEpisodeId }.coerceAtLeast(0)
                    }
                }.onFailure { if (selectionGeneration == manualSelectionGeneration) sourceError = "Dizi bölümleri yüklenemedi." }
                if(selectionGeneration==manualSelectionGeneration)loading = false
            }
            return
        }

        browseModeHold=false
        loading=false
        val targetMode = when {
            entry.kind == "movie" -> "movie"
            entry.kind == "episode" -> "series"
            hayIsRadioEntry(entry) -> "radio"
            else -> "live"
        }
        val keepCurrentList = mediaMode == targetMode && channels.any { it.id == entry.id && it.sourceId == entry.sourceId }
        mediaMode = targetMode
        if (!keepCurrentList) category = "Tümü"
        if (entry.kind == "episode") {
            if (selectedSeries?.sourceId != entry.sourceId || selectedSeries?.seriesId != entry.seriesId) {
                selectedSeries = if (entry.seriesId.isNotBlank()) allEntries.firstOrNull {
                    it.kind == "series" && it.sourceId == entry.sourceId && it.seriesId == entry.seriesId
                } else null
            }
            val episodeList = if (entry.seriesId.isBlank()) listOf(entry) else allEntries.filter {
                it.kind == "episode" && it.sourceId == entry.sourceId && it.seriesId == entry.seriesId
            }.sortedWith(compareBy<IptvEntry>(
                { it.seasonNumber ?: HayTvAdaptivePolicy.season(it.group, it.name) ?: Int.MAX_VALUE },
                { it.episodeNumber ?: HayTvAdaptivePolicy.episode("", it.name) ?: Int.MAX_VALUE },
                { it.name.lowercase(Locale("tr", "TR")) }))
            channels = episodeList.ifEmpty { listOf(entry) }
        } else {
            selectedSeries = null
            if (!keepCurrentList) channels = when (targetMode) {
                "movie" -> allEntries.filter { it.kind == "movie" }
                "radio" -> allEntries.filter { hayIsRadioEntry(it) }
                else -> allEntries.filter { it.kind == "live" && !hayIsRadioEntry(it) }
            }
        }

        val index = channels.indexOfFirst { it.id == entry.id && it.sourceId == entry.sourceId }
        if (source?.type in setOf("stremio", "stalker") || entry.streamUrl.isNotBlank()) {
            if (index >= 0) channelIndex = index
            else {
                channels = channels + entry
                channelIndex = channels.lastIndex
            }
            if (entryKey == entryPlaybackKey && needsPortalResolution && resolvedPortalEntry == null && !portalResolving) portalResolutionAttempt += 1
        } else {
            sourceError = "Bu içerik için oynatılabilir yayın adresi bulunamadı."
        }
    }

    fun selectChannel(index: Int) {
        if (shownChannels.isEmpty()) return
        val safeIndex = index.coerceIn(0, shownChannels.lastIndex)
        val target = shownChannels[safeIndex]
        val sameItem = target.id == currentChannel?.id && target.sourceId == currentChannel?.sourceId
        browseChannelIndex = safeIndex
        if (sameItem && mayPlaySelectedEntry && target.kind!="series" && (!needsPortalResolution || resolvedPortalEntry != null || portalResolving)) {
            browseModeHold=false;adaptiveTray="none"
            if(!playbackRequested||player.playbackState==Player.STATE_ENDED){
                if(player.playbackState==Player.STATE_ENDED)player.seekTo(0L)
                playActivePlayer();controlsVisible=true
            }else controlsVisible=false
        }
        else { if (target.kind != "series") adaptiveTray = "none"; openEntry(target) }
    }

    fun moveBrowseChannel(delta: Int) {
        if (shownChannels.isEmpty()) return
        browseChannelIndex = (browseChannelIndex + delta).coerceIn(0, shownChannels.lastIndex)
        browseFocusSignal += 1
        controlsVisible = true
    }

    fun stepChannel(delta: Int) {
        val active = channels.getOrNull(channelIndex) ?: currentChannel
        val episodes = active?.kind == "episode"
        val navigationItems = if (episodes && active != null) channels.filter {
            it.kind == "episode" && it.sourceId == active.sourceId && it.seriesId == active.seriesId
        } else shownChannels
        if (navigationItems.isEmpty()) return
        val currentPosition = navigationItems.indexOfFirst { it.id == active?.id && it.sourceId == active?.sourceId }
        val nextPosition = if (episodes && currentPosition >= 0) (currentPosition + delta).coerceIn(0, navigationItems.lastIndex)
            else hayTvNextChannelIndex(currentPosition, delta, navigationItems.size)
        val item = navigationItems[nextPosition]
        if (item.id != active?.id || item.sourceId != active?.sourceId) openEntry(item)
        // Playback navigation must not force the overlay/menu open.
    }

    fun stepChannelPage(delta: Int) {
        val navigationItems = if (mediaMode == "series" && selectedSeries != null) channels else shownChannels
        if (navigationItems.isEmpty()) return
        // Refreshes can change logos, stream addresses and EPG fields without changing the channel.
        val active = channels.getOrNull(channelIndex) ?: currentChannel
        val currentPosition = navigationItems.indexOfFirst { it.id == active?.id && it.sourceId == active?.sourceId }
        val item = navigationItems[hayTvChannelPageIndex(currentPosition, delta, navigationItems.size)]
        openEntry(item)
    }

    fun seekBy(delta: Long) {
        if (youtubeVideoId != null) { youtubePlayer?.seekTo((youtubeCurrentSecond + delta / 1000f).coerceAtLeast(0f)); return }
        val length = player.duration
        if (length > 0L && player.isCurrentMediaItemSeekable) {
            player.seekTo((player.currentPosition + delta).coerceIn(0L, length))
        } else if (mediaMode == "live") {
            playbackError = "Bu yayın geri/ileri sarmayı desteklemiyor."
        }
    }

    fun adjustVolume(delta: Float) {
        volume = (volume + delta).coerceIn(0f, 1f)
        muted = false
        applyPlayerVolume(player)
    }

    fun cycleAspectMode() {
        aspect = (aspect + 1) % 3
        prefs.edit().putInt("player_aspect_mode", aspect).apply()
    }

    fun toggleMute() {
        muted = !muted
        applyPlayerVolume(player)
    }

    fun minimizeRadioTo(onNavigate: () -> Unit): Boolean {
        val item = currentChannel ?: return false
        val source = sources.firstOrNull { it.id == item.sourceId }
        if (playerControlsLocked || isEntryLocked(item) || !playbackRequested ||
            !HayRadioMini.eligible(context,item,source)) return false
        // Never let both the full player and mini player own the audio output.
        pauseActivePlayer()
        runCatching { player.stop(); player.clearMediaItems() }
        HayalAudioFocusCoordinator.release(HayalAudioFocusCoordinator.Owner.PLAYER)
        val queue = shownChannels.filter { hayIsRadioEntry(it) && !isEntryLocked(it) }
        if (!HayRadioMini.open(context,item,queue,sources,volume,muted)) return false
        onNavigate()
        return true
    }

    fun exitPlayerPlayback() {
        if (minimizeRadioTo(onBack)) return
        pauseActivePlayer()
        runCatching { youtubePlayer?.mute(); youtubePlayer?.pause() }
        youtubeIsPlaying = false
        runCatching { player.playWhenReady = false; player.pause(); player.stop(); player.clearMediaItems() }
        onBack()
    }

    fun enterMiniPlayer() {
        if (currentChannel?.let(::hayIsRadioEntry) == true) {
            if (!minimizeRadioTo(onBack)) playbackError = "Bu radyo mini oynatıcıya aktarılamıyor. Kilit, kaynak izni veya yayın desteğini kontrol edin."
            return
        }
        if (android.os.Build.VERSION.SDK_INT < 26 || !context.packageManager.hasSystemFeature(android.content.pm.PackageManager.FEATURE_PICTURE_IN_PICTURE)) {
            playbackError = "Mini oynatıcı bu cihazda desteklenmiyor."
            return
        }
        val activity = context as? Activity
        val previousControls = controlsVisible
        controlsVisible = false
        val entered = runCatching {
            val pipBuilder = PictureInPictureParams.Builder().setAspectRatio(Rational(16, 9))
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                pipBuilder.setAutoEnterEnabled(false).setSeamlessResizeEnabled(true)
            }
            activity?.enterPictureInPictureMode(pipBuilder.build()) == true
        }.getOrDefault(false)
        if (!entered) {
            controlsVisible = previousControls
            playbackError = "Mini oynatıcı açılamadı. Cihazın PIP iznini kontrol edin."
        }
    }

    fun handlePlayerBack() {
        when {
            remoteTestMode -> remoteTestMode = false
            keyCaptureAction != null -> { keyCaptureAction = null; HayTvRemoteActionBus.capturingKey = false }
            remoteResetConfirm -> remoteResetConfirm = false
            receivedDeleteCandidate != null -> receivedDeleteCandidate = null
            receivedPreviewImage != null -> receivedPreviewImage = null
            deleteSourceId.isNotBlank() -> deleteSourceId = ""
            portalTestReport != null -> portalTestReport = null
            remotePendingEntry != null -> remotePendingEntry = null
            trackDialogType != C.TRACK_TYPE_UNKNOWN -> trackDialogType = C.TRACK_TYPE_UNKNOWN
            recordPlanDialog -> recordPlanDialog = false
            recordingDelete != null -> recordingDelete = null
            recordVodDialog -> recordVodDialog=false
            recordingsDialog -> recordingsDialog = false
            epgReminderSelection != null -> epgReminderSelection = null
            epgReminderListDialog -> epgReminderListDialog = false
            favoriteMosaicDialog -> favoriteMosaicDialog = false
            fullGuideDialog -> fullGuideDialog = false
            playbackStatsDialog -> playbackStatsDialog = false
            pinDialog -> { pinDialog = false; pendingLockedEntry = null; pendingUnlockKey = "" }
            pinSetupDialog -> { pinSetupDialog = false; pendingLockedEntry = null }
            settingsDialog -> settingsDialog = false
            multiViewDialog -> { multiViewDialog = false; if (resumeAfterMultiView) playActivePlayer(); resumeAfterMultiView = false }
            backupDialog -> backupDialog = false
            captionDialog -> captionDialog = false
            historyDialog -> historyDialog = false
            infoDialog -> infoDialog = false
            categoryDialog -> categoryDialog = false
            sourceCenterVisible -> sourceCenterVisible = false
            sourceListDialog -> sourceListDialog = false
            sourceDialog -> sourceDialog = false
            searchDialog -> searchDialog = false
            epgDialog -> epgDialog = false
            toolsDrawer -> toolsDrawer = false
            libraryDialog -> libraryDialog = false
            adaptiveTray == "modes" || adaptiveTray == "categories" -> adaptiveTray = "channels"
            adaptiveTray != "none" -> adaptiveTray = "none"
            controlsVisible -> controlsVisible = false
            selectedSeries != null -> {
                selectedSeries = null
                channels = allEntries.filter { it.kind == "series" }
                channelIndex = 0
                category = "Tümü"
                player.pause()
                controlsVisible = true
            }
            else -> {
                // Yalnızca açık radyo, yetkili kaynakla HayalOS mini oynatıcıya taşınabilir.
                exitPlayerPlayback()
            }
        }
    }

    if (effectiveStreamUrl.startsWith("content://")) {
        LocalPlaybackDiagnostics(player, effectiveStreamUrl)
    }
    LaunchedEffect(Unit) {
        clock = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        while (true) {
            clock = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            position = if (latestYoutubeId.value != null) (latestYoutubeSecond.value * 1000f).toLong() else player.currentPosition.coerceAtLeast(0L)
            duration = player.duration.takeIf { it > 0L } ?: 0L
            isPlaying = if (latestYoutubeId.value != null) latestYoutubePlaying.value else player.isPlaying
            delay(500L)
        }
    }
    LaunchedEffect(effectiveStreamUrl, initialEntry?.id, initialEntry?.sourceId, initialEntry?.streamUrl) {
        if (initialEntry != null && initialCatalog != null && initialSources != null) {
            sources = initialSources
            allEntries = (initialCatalog + initialEntry).distinctBy { it.sourceId + "|" + it.id }
            activeSourceId = initialEntry.sourceId
            sourceCenterVisible = false
            sourceError = ""
            playbackError = ""
            openEntry(initialEntry)
            loading = false
            return@LaunchedEffect
        }
        val savedSources = IptvVault.load(context)
        val allSources = (HAYALOS_BUILTIN_IPTV_SOURCES + HAYALOS_OPEN_FILMS + savedSources).distinctBy { it.id }
        val loadableSources = allSources.filter { it.type != "radio-browser" && (it.id !in HAYALOS_BUILTIN_IPTV_SOURCES.map{b->b.id} || HayTvSourceConsent.builtInAllowed(context,it)) }
        sources = allSources
        val requestedBrowseMode = pendingHomeOpen?.takeIf { it.first=="__browse_mode__" }?.second?.takeIf { it in setOf("live","movie","series") }
        val requestedSourceId = pendingHomeOpen?.first?.takeUnless{it=="__browse_mode__"}
        val lastKey = prefs.getString("last_successful_entry", null) ?: recentEntryKeys.firstOrNull()
        val preferredSource = loadableSources.firstOrNull { it.id == requestedSourceId }
            ?: loadableSources.firstOrNull { it.id == lastKey?.substringBefore("|") }
            ?: loadableSources.firstOrNull { !it.id.startsWith("hayalos-builtin-") && it.id != HAYALOS_OPEN_FILMS.id }
            ?: loadableSources.firstOrNull()
        // Harici uygulamadan paylaşılan video varsa IPTV kataloglarını bekletme;
        // doğrudan paylaşılan bağlantıyı aç ve kullanıcı isterse kaynaklara sonra döner.
        if (effectiveStreamUrl.isBlank() && loadableSources.isNotEmpty()) {
            loading = true
            val initialGeneration = manualSelectionGeneration
            val ordered = listOfNotNull(preferredSource) + loadableSources.filterNot { it.id == preferredSource?.id }
            val results = kotlinx.coroutines.channels.Channel<Pair<IptvSource, Result<List<IptvEntry>>>>(2)
            val failures = mutableListOf<String>()
            val radioSourceId = allSources.firstOrNull { it.type == "radio-browser" && HayTvSourceConsent.builtInAllowed(context,it) }?.id
            var initialOpened = false
            if (radioSourceId != null && (pendingHomeOpen?.first == radioSourceId || (pendingHomeOpen==null&&lastKey?.substringBefore("|")==radioSourceId))) {
                setMediaMode("radio", radioSourceId)
                category = "Tümü"
                initialOpened = true
                loading = false
            }
            startupRemaining = ordered.size
            coroutineScope {
                val queue = kotlinx.coroutines.channels.Channel<IptvSource>(ordered.size)
                ordered.forEach { queue.trySend(it) }
                queue.close()
                repeat(minOf(3, ordered.size)) {
                    launch(Dispatchers.IO) {
                        for (source in queue) {
                            val result = try {
                                val entries = loadHayTvEntries(context, source, preferCache = true).map { it.copy(sourceId = source.id) }
                                require(entries.isNotEmpty()) { "Kaynak boş içerik döndürdü." }
                                Result.success(entries)
                            } catch (cancel: kotlinx.coroutines.CancellationException) { throw cancel }
                            catch (e: Exception) { Result.failure<List<IptvEntry>>(e) }
                            results.send(source to result)
                        }
                    }
                }
                repeat(ordered.size) {
                    val (source, result) = results.receive()
                    startupRemaining -= 1
                    if (source !in sources) return@repeat
                    val entries = result.getOrNull()
                    if (entries == null) {
                        failures.add(source.name + ": Kaynak yüklenemedi.")
                    } else {
                        if (allEntries.none { it.sourceId == source.id }) {
                            allEntries = allEntries + entries
                            launch(Dispatchers.IO) { IptvHomeContentRepository.save(context, source, entries) }
                        }
                        if (requestedBrowseMode == null && !initialOpened && manualSelectionGeneration == initialGeneration &&
                            (source.id == preferredSource?.id || preferredSource == null || startupRemaining == 0)) {
                            val requested = pendingHomeOpen?.takeIf { it.first == source.id }?.second
                            val lastId = lastKey?.takeIf { it.substringBefore("|") == source.id }?.substringAfter("|")
                            val watchedEpisode = requested?.let { id -> HayTvWatchHistory.read(context).firstOrNull { it.sourceId==source.id && it.itemId==id && it.kind=="episode" } }
                            val selected = entries.firstOrNull { it.id == requested }
                                ?: watchedEpisode?.let { ep -> entries.firstOrNull { it.kind=="series" && it.seriesId==ep.seriesId } }
                                ?: entries.firstOrNull { it.id == lastId }
                            activeSourceId = source.id
                            if (selected != null) openEntry(selected, watchedEpisode?.itemId)
                            else {
                                val mode = when {
                                    entries.any { it.kind == "live" && !hayIsRadioEntry(it) } -> "live"
                                    entries.any { hayIsRadioEntry(it) } -> "radio"
                                    entries.any { it.kind == "movie" } -> "movie"
                                    else -> "series"
                                }
                                setMediaMode(mode, source.id)
                            }
                            initialOpened = true
                            loading = false
                        }
                    }
                }
            }
            results.close()
            if (requestedBrowseMode != null && manualSelectionGeneration == initialGeneration) {
                setMediaMode(requestedBrowseMode)
                playbackRequested=false
                adaptiveTray="channels"
                if(channels.isEmpty()) { sourceCenterVisible=true }
            } else if (!initialOpened && manualSelectionGeneration == initialGeneration && allEntries.isNotEmpty()) {
                val fallback = allEntries.firstOrNull { it.kind == "live" && !hayIsRadioEntry(it) } ?: allEntries.first()
                openEntry(fallback)
            }
            if (failures.isNotEmpty()) sourceError = failures.joinToString("\n")
            loading = false
        } else {
            if (requestedBrowseMode != null) {
                mediaMode=requestedBrowseMode
                playbackRequested=false
                sourceCenterVisible=true
            } else if (pendingHomeOpen != null) {
                sourceError = "İstenen içerik için kayıtlı kaynak bulunamadı. Önce kaynağı ekleyin."
            }
            if (effectiveStreamUrl.isBlank() && allEntries.isEmpty() && !prefs.getBoolean("source_center_welcome_shown", false)) {
                sourceCenterVisible = true
                prefs.edit().putBoolean("source_center_welcome_shown", true).apply()
            }
        }
        if (effectiveStreamUrl.startsWith("https://", true) || effectiveStreamUrl.startsWith("http://", true) || effectiveStreamUrl.startsWith("content://", true)) {
            val directSharedUrl = if(extractYouTubeVideoId(effectiveStreamUrl)!=null) effectiveStreamUrl else if (
                effectiveStreamUrl.startsWith("http://", true) || effectiveStreamUrl.startsWith("https://", true)
            ) {
                withContext(Dispatchers.IO) { HayCastMediaResolver.resolve(effectiveStreamUrl) }
            } else effectiveStreamUrl
            if (directSharedUrl.isNullOrBlank()) {
                val message = "Bu sayfada açık bir video veya ses akışı bulunamadı. DRM korumalı, oturum gerektiren ya da yalnızca uygulama içinde çalışan içerikler desteklenmez."
                sourceError = message
                playbackError = message
                channels = emptyList()
                channelIndex = 0
                allEntries = allEntries.filterNot { it.sourceId == "external-share" }
                sourceCenterVisible = true
                loading = false
                controlsVisible = true
                return@LaunchedEffect
            }
            val externalEntry = IptvEntry(
                id = "shared-" + directSharedUrl.hashCode().toUInt().toString(16),
                name = detailPlayback?.second ?: android.net.Uri.parse(directSharedUrl).lastPathSegment
                    ?.substringBefore('?')?.take(72)?.ifBlank { "Paylaşılan video" } ?: "Paylaşılan video",
                streamUrl = directSharedUrl,
                group = "Paylaşılan bağlantılar",
                kind = "movie",
                sourceId = "external-share"
            )
            allEntries = allEntries.filterNot { it.sourceId == "external-share" } + externalEntry
            activeSourceId = "external-share"
            playbackRequested = true
            selectedSeries = null
            channels = listOf(externalEntry)
            channelIndex = 0
            mediaMode = "movie"
            category = "Tümü"
            sourceCenterVisible = false
            sourceError = ""
            playbackError = ""
            controlsVisible = true
        }
    }
    LaunchedEffect(currentChannel?.id, activePlaybackUrl, currentChannel?.sourceId, mayPlaySelectedEntry, externalSubtitle) {
        val item = currentChannel ?: run {
            player.stop(); player.clearMediaItems()
            youtubePlayer = null; youtubeIsPlaying = false; isPlaying = false
            position = 0L; duration = 0L
            return@LaunchedEffect
        }
        reconnectAttempts = 0
        val stream = activePlaybackUrl
        if (stream.isBlank() || !mayPlaySelectedEntry) {
            player.stop()
            player.clearMediaItems()
            youtubePlayer = null
            youtubeIsPlaying = false
            return@LaunchedEffect
        }
        if (extractYouTubeVideoId(stream) != null) {
            player.stop(); player.clearMediaItems()
            youtubePlaybackError = ""; youtubeCurrentSecond = 0f
            return@LaunchedEffect
        }
        youtubePlayer = null; youtubeIsPlaying = false
        if (hayIsImageStream(context, stream)) {
            player.stop(); player.clearMediaItems(); playbackError = ""
            return@LaunchedEffect
        }
        playbackError = ""
        position = 0L
        duration = 0L
        val source = sources.firstOrNull { it.id == item.sourceId }
        val requestHeaders = linkedMapOf<String, String>()
        if (source != null) requestHeaders.putAll(IptvRepository.requestHeaders(source))
        val referer = source?.referer.orEmpty()
        if (referer.isNotBlank()) requestHeaders["Referer"] = referer
        source?.customHeaders?.lineSequence()?.forEach { line ->
            val separator = line.indexOf(':')
            if (separator > 0) {
                val headerName = line.substring(0, separator).trim()
                val headerValue = line.substring(separator + 1).trim()
                if (headerName.matches(Regex("[A-Za-z0-9-]{1,64}")) && headerValue.length <= 4096 &&
                    headerValue.none { it == 13.toChar() || it == 10.toChar() }) {
                    requestHeaders[headerName] = headerValue
                }
            }
        }
        engine.httpDataSourceFactory.setUserAgent(
            source?.userAgent?.takeIf { it.isNotBlank() } ?: "HayalOS/4.4.0 (Android TV)"
        )
        engine.httpDataSourceFactory.setDefaultRequestProperties(requestHeaders)
        val timeoutMs = (source?.timeoutSeconds ?: 20).coerceIn(5, 60) * 1000
        val packaged = source?.let(TurkiyeCatalog::includes) == true
        engine.httpDataSourceFactory.setConnectTimeoutMs(if (packaged) 5000 else timeoutMs)
            .setReadTimeoutMs(if (packaged) 10000 else timeoutMs)
        val lowerStream = stream.substringBefore('?').substringBefore('#').lowercase(Locale.ROOT)
        val explicitStreamMime = when {
            lowerStream.endsWith(".m3u8") -> androidx.media3.common.MimeTypes.APPLICATION_M3U8
            lowerStream.endsWith(".mpd") -> androidx.media3.common.MimeTypes.APPLICATION_MPD
            else -> null
        }
        val sharedMimeType = when {
            archiveSelection != null -> null
            localTimeshiftUrl != null || source?.type == "hls" || item.versionLabel.equals("HLS", true) -> androidx.media3.common.MimeTypes.APPLICATION_M3U8
            source?.type == "dash" -> androidx.media3.common.MimeTypes.APPLICATION_MPD
            stream.startsWith("content://", true) -> {
                val contentMime = runCatching { context.contentResolver.getType(android.net.Uri.parse(stream)) }.getOrNull()
                    .orEmpty().substringBefore(';').trim().lowercase(Locale.ROOT)
                when (contentMime) {
                    "application/vnd.apple.mpegurl", "application/x-mpegurl" -> androidx.media3.common.MimeTypes.APPLICATION_M3U8
                    "application/dash+xml" -> androidx.media3.common.MimeTypes.APPLICATION_MPD
                    else -> contentMime.takeIf { (it.startsWith("audio/") || it.startsWith("video/")) && !it.endsWith("/*") }
                }
            }
            explicitStreamMime != null -> explicitStreamMime
            packaged && hayIsRadioEntry(item) -> null
            runCatching { java.net.URI(lowerStream).path.orEmpty().substringAfterLast('/') }.getOrDefault("")
                .substringAfterLast('.', "").isBlank() &&
                (stream.startsWith("http://", true) || stream.startsWith("https://", true)) ->
                withContext(Dispatchers.IO) { detectIptvStreamMimeType(stream, source) }
            else -> null
        }
        val mediaItem = MediaItem.Builder().setUri(stream).setMediaId(entryPlaybackKey).apply {
            sharedMimeType?.let { setMimeType(it) }
            externalSubtitle?.let { (uri, mime) ->
                setSubtitleConfigurations(listOf(MediaItem.SubtitleConfiguration.Builder(uri).setMimeType(mime).setSelectionFlags(C.SELECTION_FLAG_DEFAULT).build()))
            }
        }.build()
        player.trackSelectionParameters = player.trackSelectionParameters.buildUpon()
            .clearOverridesOfType(C.TRACK_TYPE_AUDIO).clearOverridesOfType(C.TRACK_TYPE_VIDEO)
            .clearOverridesOfType(C.TRACK_TYPE_TEXT)
            .setMaxVideoSize(Int.MAX_VALUE,Int.MAX_VALUE)
            .setMaxVideoBitrate(Int.MAX_VALUE)
            .clearViewportSizeConstraints()
            .setForceLowestBitrate(false)
            .setForceHighestSupportedBitrate(highestVideoQuality)
            .setPreferredAudioLanguages(*IptvPreferences.preferredAudioLanguages(context).toTypedArray())
            .setPreferredTextLanguages(*IptvPreferences.preferredTextLanguages(context).toTypedArray())
            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
            .build()
        // The previous channel may have been playing. Do not inherit its playWhenReady
        // before the new media has passed lifecycle and audio-focus checks.
        player.playWhenReady = false
        player.setMediaItem(mediaItem)
        player.prepare()
        if (item.kind in setOf("movie", "episode") && archiveSelection == null) {
            val resumeAt = subtitleResumePosition ?: if(resumeEnabled)prefs.getLong("resume_${item.sourceId}_${item.id}", 0L)else 0L
            if (subtitleResumePosition != null || resumeAt > 15_000L) player.seekTo(resumeAt)
            subtitleResumePosition = null
        }
        player.setPlaybackSpeed(playbackSpeed)
        val shouldPlay = playbackRequested && playerLifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)
        val focusGranted = shouldPlay && (HayalAudioFocusCoordinator.currentOwner() == HayalAudioFocusCoordinator.Owner.PLAYER || requestPlayerFocus(player))
        player.playWhenReady = focusGranted
    }
    LaunchedEffect(entryPlaybackKey) { lastResumeSavedBucket = -1L }
    LaunchedEffect(entryPlaybackKey,position,duration,isPlaying) {
        val item=currentChannel ?: return@LaunchedEffect
        if(player.currentMediaItem?.mediaId != entryPlaybackKey || !mayPlaySelectedEntry || archiveSelection != null) return@LaunchedEffect
        val bucket=position/5_000L
        if(!isPlaying && lastResumeSavedBucket < 0L) return@LaunchedEffect
        if(bucket==lastResumeSavedBucket) return@LaunchedEffect
        if(item.kind in setOf("movie","episode") && position>0L && duration>0L) {
            if(position>=duration-minOf(30_000L,duration/20)) prefs.edit().remove("resume_${item.sourceId}_${item.id}").apply()
            else prefs.edit().putLong("resume_${item.sourceId}_${item.id}",position).apply()
        }
        HayTvWatchHistory.record(context,item,selectedSeries?.name,position,duration)
        lastResumeSavedBucket=bucket
    }

    // Menü modu kullanıcı tarafından OK/Back ile kapatılır; odak gezinirken otomatik kapanmaz.
    val onEpisodeEnded = rememberUpdatedState {
        val ended = currentChannel
        if (ended != null && ended.kind in setOf("movie", "episode") && mayPlaySelectedEntry &&
            archiveSelection == null && player.currentMediaItem?.mediaId == entryPlaybackKey && player.duration > 0L) {
            if (favoriteProfile != HayalProfile.GUEST && ended.sourceId !in setOf("external-share", "haytv-recording")) {
                completedEntries = (listOf(entryPlaybackKey) + completedEntries.filterNot { it == entryPlaybackKey }).take(500).toSet()
                prefs.edit().putStringSet(completionKey, completedEntries).apply()
            }
            if (autoNextEpisode && ended.kind == "episode" && ended.seriesId.isNotBlank()) {
                val episodes = channels.filter { it.kind == "episode" && it.sourceId == ended.sourceId && it.seriesId == ended.seriesId }
                val index = episodes.indexOfFirst { it.id == ended.id }
                val next=HayTvAdaptivePolicy.nextEpisodeIndex(index, episodes.size)
                if(next!=null)openEntry(episodes[next])else{controlsVisible=true;remoteNavigationPulse++}
            }else{controlsVisible=true;remoteNavigationPulse++}
        }
    }

    val latestNumberSelection = rememberUpdatedState<(String) -> Unit> { digits ->
        val index = (digits.toIntOrNull() ?: 0) - 1
        if (mediaMode == "live" || mediaMode == "radio") {
            val entry = shownChannels.getOrNull(index)
            if (entry != null) {
                selectChannel(index)
                remoteChannelNotice = "${index + 1}"
            } else remoteChannelNotice = "Kanal bulunamadı: $digits"
        }
    }
    LaunchedEffect(remoteChannelDigits, mediaMode) {
        if (remoteChannelDigits.isNotEmpty()) {
            val digits = remoteChannelDigits
            delay(900L)
            remoteChannelDigits = ""
            latestNumberSelection.value(digits)
        }
    }
    LaunchedEffect(remoteChannelNotice) {
        if (remoteChannelNotice.isNotEmpty()) {
            android.widget.Toast.makeText(context, remoteChannelNotice, android.widget.Toast.LENGTH_SHORT).show()
            delay(1800L)
            remoteChannelNotice = ""
        }
    }

    fun clearRemotePending() {
        remotePendingTaps.values.forEach { it.cancel() }
        remotePendingTaps.clear()
        remoteActiveKeys.clear()
        remoteHandledLong.clear()
    }

    fun changeRemoteProfile(profile: String) {
        if (profile == remoteProfile) return
        clearRemotePending()
        prefs.edit().putString("remote_profile_$remoteProfile", remoteKeyMappings.entries.joinToString(";") { "${it.key}:${it.value}" }).apply()
        remoteProfile = profile
        remoteKeyMappings = prefs.getString("remote_profile_$profile", "").orEmpty().split(";")
            .mapNotNull { part ->
                val pair = part.split(":", limit = 2)
                if (pair.size == 2) pair[1].toIntOrNull()?.let { pair[0] to it } else null
            }.toMap()
        prefs.edit().putString("remote_active_profile", profile)
            .putString("remote_key_mappings", remoteKeyMappings.entries.joinToString(";") { "${it.key}:${it.value}" }).apply()
        keyCaptureAction = null
    }

    val remoteExport = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            remoteBackupStatus = runCatching {
                val json = org.json.JSONObject()
                json.put("version", 1)
                json.put("active", remoteProfile)
                json.put("longMs", remoteLongMs)
                json.put("doubleMs", remoteDoubleMs)
                val profiles = org.json.JSONObject()
                listOf("tv", "box", "universal", "gamepad").forEach { profile ->
                    profiles.put(profile, if (profile == remoteProfile) remoteKeyMappings.entries.joinToString(";") { "${it.key}:${it.value}" }
                        else prefs.getString("remote_profile_$profile", "").orEmpty())
                }
                json.put("profiles", profiles)
                context.contentResolver.openOutputStream(uri, "wt")?.use { it.write(json.toString().toByteArray(Charsets.UTF_8)) }
                    ?: error("Dosya açılamadı")
                "Kumanda profilleri dışa aktarıldı."
            }.getOrElse { "Dışa aktarma başarısız: ${it.message}" }
        }
    }
    val remoteImport = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            remoteBackupStatus = runCatching {
                val bytes = context.contentResolver.openInputStream(uri)?.use { input ->
                    val output = java.io.ByteArrayOutputStream()
                    val buffer = ByteArray(4096)
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        require(output.size() + count <= 65536) { "Dosya çok büyük" }
                        output.write(buffer, 0, count)
                    }
                    output.toByteArray()
                } ?: error("Dosya açılamadı")
                val json = org.json.JSONObject(String(bytes, Charsets.UTF_8))
                require(json.getInt("version") == 1) { "Desteklenmeyen profil sürümü" }
                val names = listOf("tv", "box", "universal", "gamepad")
                val allowed = setOf("play_pause", "controls", "channel_prev", "channel_next", "volume_up", "volume_down", "tools", "library", "seek_back", "seek_forward", "mini_player", "last_channel", "epg", "search", "history", "back")
                val active = json.getString("active")
                require(active in names)
                val profiles = json.getJSONObject("profiles")
                val parsed = names.associateWith { profile ->
                    val used = mutableSetOf<Pair<String, Int>>()
                    val entries = profiles.getString(profile).split(";").filter { it.isNotBlank() }
                    val mapping = linkedMapOf<String, Int>()
                    entries.forEach { entry ->
                        val parts = entry.split(":", limit = 2)
                        require(parts.size == 2)
                        val key = parts[0]
                        val mode = key.substringBefore("/", "short")
                        require(mode in setOf("short", "long", "double") && key.substringAfter("/") in allowed)
                        val code = parts[1].toInt()
                        require(code in 1..android.view.KeyEvent.getMaxKeyCode())
                        require(used.add(mode to code) && key !in mapping)
                        mapping[key] = code
                    }
                    mapping.toMap()
                }
                val longMs = json.getInt("longMs").coerceIn(350, 1200)
                val doubleMs = json.getInt("doubleMs").coerceIn(200, 600)
                clearRemotePending()
                val editor = prefs.edit()
                parsed.forEach { (profile, mapping) -> editor.putString("remote_profile_$profile", mapping.entries.joinToString(";") { "${it.key}:${it.value}" }) }
                remoteProfile = active
                remoteKeyMappings = parsed.getValue(active)
                remoteLongMs = longMs
                remoteDoubleMs = doubleMs
                editor.putString("remote_active_profile", active)
                    .putString("remote_key_mappings", remoteKeyMappings.entries.joinToString(";") { "${it.key}:${it.value}" })
                    .putInt("remote_long_ms", longMs).putInt("remote_double_ms", doubleMs).apply()
                keyCaptureAction = null
                "Kumanda profilleri geri yüklendi."
            }.getOrElse { "İçe aktarma başarısız: ${it.message ?: "Geçersiz profil"}" }
        }
    }

    LaunchedEffect(settingsDialog) {
        if (!settingsDialog) {
            remoteTestMode = false
            keyCaptureAction = null
            HayTvRemoteActionBus.capturingKey = false
        } else clearRemotePending()
    }

    fun bindRemoteKey(action: String, code: Int) {
        if (!HayTvRemoteNavigation.canAssign(code)) {
            remoteBackupStatus = "Yön, OK, Geri ve sistem tuşları yeniden atanamaz. Başka tuş seçin."
            return
        }
        val mode = action.substringBefore("/", "short")
        remoteKeyMappings = remoteKeyMappings.filterNot { (key, value) ->
            value == code && key.substringBefore("/", "short") == mode
        } + (action to code)
        prefs.edit().putString("remote_key_mappings", remoteKeyMappings.entries.joinToString(";") { "${it.key}:${it.value}" }).apply()
        keyCaptureAction = null
        HayTvRemoteActionBus.capturingKey = false
        remoteBackupStatus = "Tuş ataması kaydedildi."
    }

    fun movePlayerFocus(direction: FocusDirection): Boolean {
        remoteNavigationPulse++
        // A failed movement is an edge, not permission to change channel or seek.
        // Compose will scroll the focused row into view.
        return runCatching { focusManager.moveFocus(direction) }.getOrDefault(false)
    }

    fun dispatchRemoteAction(action: String, steps: Int = 1): Boolean {
        if (playerModalOpen) {
            val keyCode = HayTvRemoteNavigation.keyCode(action)
            if (keyCode != null) {
                if (!HayTvRemoteDialogWindows.send(keyCode) && action in setOf("back", "b")) handlePlayerBack()
                return true
            }
            return false
        }
        if (playerControlsLocked && action !in setOf("lock_controls", "ok", "select", "a", "controls", "back", "b", "menu", "start", "tools", "home", "exit")) return true
        if (playerControlsLocked && !controlsVisible && action in setOf("ok", "select", "a", "controls", "back", "b")) { controlsVisible = true; return true }
        when (action) {
            "up" -> if (controlsVisible) movePlayerFocus(FocusDirection.Up) else stepChannel(-steps)
            "down" -> if (controlsVisible) movePlayerFocus(FocusDirection.Down) else stepChannel(steps)
            "left" -> if (controlsVisible) movePlayerFocus(FocusDirection.Left) else seekBy(-seekSeconds * 1000L)
            "right" -> if (controlsVisible) movePlayerFocus(FocusDirection.Right) else seekBy(seekSeconds * 1000L)
            "ok", "select", "a" -> {
                if (!controlsVisible) {
                    controlsVisible = true
                    browseChannelIndex = selectedChannelPosition
                    if(recordingActive || recordScheduledAt>0L)recordFocusPulse++
                } else {
                    remoteNavigationPulse++
                    dispatchPhoneRemoteKey(context, android.view.KeyEvent.KEYCODE_DPAD_CENTER)
                }
            }
            "controls" -> {
                controlsVisible = !controlsVisible
                if (controlsVisible) browseChannelIndex = selectedChannelPosition
            }
            "back", "b" -> handlePlayerBack()
            "menu", "start" -> { controlsVisible = true; adaptiveTray = "none"; toolsDrawer = !toolsDrawer; libraryDialog = false; epgDialog = false }
            "tools" -> { controlsVisible = true; adaptiveTray = "none"; toolsDrawer = !toolsDrawer; libraryDialog = false; epgDialog = false }
            "library" -> { controlsVisible = true; libraryDialog = !libraryDialog; toolsDrawer = false; epgDialog = false }
            "last_channel" -> {
                val currentKey = currentChannel?.let { it.sourceId + "|" + it.id }
                val previous = recentEntryKeys.asSequence().filter { it != currentKey }
                    .mapNotNull { key -> allEntries.firstOrNull { it.sourceId + "|" + it.id == key && it.kind == currentChannel?.kind } }
                    .firstOrNull()
                if (previous != null) openEntry(previous)
            }
            "epg" -> if (mediaMode == "live") { controlsVisible = true; epgDialog = !epgDialog; toolsDrawer = false; libraryDialog = false }
            "search" -> { controlsVisible = true; searchDialog = true }
            "history" -> { controlsVisible = true; historyDialog = true }
            "channel_prev" -> stepChannel(-steps)
            "channel_next" -> stepChannel(steps)
            "vol_up", "volume_up" -> adjustVolume(.05f)
            "vol_down", "volume_down" -> adjustVolume(-.05f)
            "seek_back" -> seekBy(-seekSeconds * 1000L)
            "seek_forward" -> seekBy(seekSeconds * 1000L)
            "play_pause", "media_toggle" -> togglePlayback()
            "mini_player" -> enterMiniPlayer()
            "home" -> exitPlayerPlayback()
            "apps" -> { val navigate = onOpenApps ?: onBack; if (!minimizeRadioTo(navigate)) { pauseActivePlayer(); navigate() } }
            "prev", "item_prev" -> stepChannel(-steps)
            "next", "item_next" -> stepChannel(steps)
            "media_play" -> playActivePlayer()
            "media_pause" -> pauseActivePlayer()
            "media_stop" -> { pauseActivePlayer(); if (youtubeVideoId == null) player.seekToDefaultPosition() else youtubePlayer?.seekTo(0f) }
            "media_rewind" -> seekBy(-30_000L)
            "media_fast_forward" -> seekBy(30_000L)
            "mute" -> toggleMute()
            "exit" -> exitPlayerPlayback()
            "info" -> { controlsVisible = true; infoDialog = true }
            "favorite_toggle" -> currentChannel?.let {
                if (favoriteProfile == HayalProfile.GUEST)
                    android.widget.Toast.makeText(context, "Misafir profilinde favoriler saklanmaz.", android.widget.Toast.LENGTH_SHORT).show()
                else favorites = IptvVault.toggleFavorite(context, it.id, it.sourceId)
            }
            "stop" -> { pauseActivePlayer(); if (youtubeVideoId == null) player.seekToDefaultPosition() else youtubePlayer?.seekTo(0f) }
            "page_next" -> stepChannelPage(1)
            "page_prev" -> stepChannelPage(-1)
            "subtitle_toggle" -> {
                val subtitleGroups = player.currentTracks.groups.filter { it.type == C.TRACK_TYPE_TEXT }
                val subtitleEnabled = subtitleGroups.any { group -> (0 until group.length).any { group.isTrackSelected(it) } }
                if (subtitleEnabled) {
                    player.trackSelectionParameters = player.trackSelectionParameters.buildUpon()
                        .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
                        .build()
                    android.widget.Toast.makeText(context, "Altyazı kapatıldı", android.widget.Toast.LENGTH_SHORT).show()
                } else {
                    val choice = subtitleGroups.firstNotNullOfOrNull { group ->
                        (0 until group.length).firstOrNull { group.isTrackSupported(it) }?.let { group to it }
                    }
                    if (choice != null) {
                        player.trackSelectionParameters = player.trackSelectionParameters.buildUpon()
                            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                            .clearOverridesOfType(C.TRACK_TYPE_TEXT)
                            .addOverride(TrackSelectionOverride(choice.first.mediaTrackGroup, listOf(choice.second)))
                            .build()
                        android.widget.Toast.makeText(context, "Altyazı açıldı", android.widget.Toast.LENGTH_SHORT).show()
                    } else {
                        openTrackPicker(C.TRACK_TYPE_TEXT, "Altyazı")
                    }
                }
            }
            "audio_track" -> openTrackPicker(C.TRACK_TYPE_AUDIO, "Ses dili")
            "sleep_timer" -> { sleepTimerMinutes = when (sleepTimerMinutes) { 0 -> 15; 15 -> 30; 30 -> 60; 60 -> 90; 90 -> 120; else -> 0 }; android.widget.Toast.makeText(context, if (sleepTimerMinutes == 0) "Uyku zamanlayıcısı kapatıldı" else "Uyku zamanlayıcısı: $sleepTimerMinutes dakika", android.widget.Toast.LENGTH_SHORT).show() }
            "color_red" -> { controlsVisible = true; sourceListDialog = true }
            "color_green" -> { controlsVisible = true; epgDialog = true }
            "color_yellow" -> { controlsVisible = true; searchDialog = true }
            "color_blue" -> { controlsVisible = true; settingsDialog = true }
            "aspect" -> cycleAspectMode()
            "speed" -> {
                playbackSpeed = when (playbackSpeed) { .5f -> .75f; .75f -> 1f; 1f -> 1.25f; 1.25f -> 1.5f; 1.5f -> 2f; 2f -> .5f; else -> 1f }
                player.setPlaybackSpeed(playbackSpeed)
                android.widget.Toast.makeText(context, "Oynatma hızı: ${playbackSpeed}x", android.widget.Toast.LENGTH_SHORT).show()
            }
            "quality" -> openTrackPicker(C.TRACK_TYPE_VIDEO, "Görüntü kalitesi")
            "lock_controls" -> { playerControlsLocked = !playerControlsLocked; android.widget.Toast.makeText(context, if (playerControlsLocked) "Oynatıcı kontrolleri kilitlendi" else "Oynatıcı kontrolleri açıldı", android.widget.Toast.LENGTH_SHORT).show() }
            "pip" -> enterMiniPlayer()
            "sources" -> { controlsVisible = true; sourceCenterError = ""; toolsDrawer = false; libraryDialog = false; sourceCenterVisible = true }
            "settings" -> settingsDialog = true
            "quick_settings" -> { controlsVisible = true; toolsDrawer = true; libraryDialog = false }
            else -> return false
        }
        return true
    }
    val latestRemoteAction = rememberUpdatedState<(String) -> Unit> { action -> dispatchRemoteAction(action) }
    val latestJoystickAction = rememberUpdatedState<(String) -> Boolean> { direction ->
        if (!remoteJoystickEnabled) false
        else if (playerModalOpen) HayTvRemoteNavigation.keyCode(direction)?.let(HayTvRemoteDialogWindows::send) ?: false
        else if (playerControlsLocked && !controlsVisible) true
        else {
            if (remoteAutoDetect) changeRemoteProfile("gamepad")
            if (controlsVisible) {
                val focusDirection = when (direction) {
                    "up" -> androidx.compose.ui.focus.FocusDirection.Up
                    "down" -> androidx.compose.ui.focus.FocusDirection.Down
                    "left" -> androidx.compose.ui.focus.FocusDirection.Left
                    else -> androidx.compose.ui.focus.FocusDirection.Right
                }
                movePlayerFocus(focusDirection)
            } else dispatchRemoteAction(direction)
            true
        }
    }
    val joystickEnabledState = rememberUpdatedState(remoteJoystickEnabled)
    val joystickThresholdState = rememberUpdatedState(remoteJoystickThreshold)
    DisposableEffect(context) {
        val activity = context as? MainActivity
        var latched = false
        var lastDeviceId = -1
        val handler: (android.view.MotionEvent) -> Boolean = handler@{ event ->
            if (!joystickEnabledState.value) {
                latched = false
                return@handler false
            }
            if (lastDeviceId != event.deviceId) {
                lastDeviceId = event.deviceId
                latched = false
            }
            // Ignore HAT axes: many controllers already expose those as D-pad key events.
            val x = event.getAxisValue(android.view.MotionEvent.AXIS_X)
            val y = event.getAxisValue(android.view.MotionEvent.AXIS_Y)
            val magnitude = maxOf(kotlin.math.abs(x), kotlin.math.abs(y))
            val threshold = joystickThresholdState.value
            if (magnitude <= threshold * .55f) latched = false
            if (magnitude < threshold || latched) return@handler false
            latched = true
            val direction = if (kotlin.math.abs(x) >= kotlin.math.abs(y)) {
                if (x < 0f) "left" else "right"
            } else {
                if (y < 0f) "up" else "down"
            }
            latestJoystickAction.value(direction)
        }
        activity?.hayTvJoystickHandler = handler
        onDispose {
            if (activity != null && activity.hayTvJoystickHandler === handler) activity.hayTvJoystickHandler = null
        }
    }
    val latestPhoneCommand = rememberUpdatedState<(String) -> Unit> { action ->
        remoteNavigationPulse++
        val keyCode = HayTvRemoteNavigation.keyCode(action)
        when {
            keyCode != null && HayTvRemoteDialogWindows.send(keyCode) -> Unit
            action == "back" || action == "b" -> handlePlayerBack()
            playerModalOpen -> {
                android.widget.Toast.makeText(context, "Önce açık pencereyi kapatın.", android.widget.Toast.LENGTH_SHORT).show()
            }
            action.startsWith("digit_") && !playerControlsLocked && mediaMode in setOf("live", "radio") -> {
                remoteChannelDigits = (remoteChannelDigits + action.last()).takeLast(9)
                android.widget.Toast.makeText(context, "Kanal: $remoteChannelDigits", android.widget.Toast.LENGTH_SHORT).show()
            }
            keyCode != null -> dispatchPhoneRemoteKey(context, keyCode)
            action == "x" || action == "y" -> dispatchPhoneRemoteKey(context, if (action == "x") android.view.KeyEvent.KEYCODE_BUTTON_X else android.view.KeyEvent.KEYCODE_BUTTON_Y)
            else -> if (!dispatchRemoteAction(action)) android.widget.Toast.makeText(context, "Bu komut Player tarafından desteklenmiyor.", android.widget.Toast.LENGTH_SHORT).show()
        }
    }
    LaunchedEffect(Unit) {
        HayTvPhoneRemote.playerCommands.collect { action -> latestPhoneCommand.value(action) }
    }
    LaunchedEffect(Unit) {
        HayTvPhoneRemote.contentRequests.collect { key ->
            remotePendingEntryKey = key
        }
    }
    LaunchedEffect(allEntries, remotePendingEntryKey) {
        if (remotePendingEntryKey.isNotBlank()) {
            val sourceId = remotePendingEntryKey.substringBefore("|")
            val entryId = remotePendingEntryKey.substringAfter("|", "")
            val entry = allEntries.firstOrNull { it.sourceId == sourceId && it.id == entryId }
            if (entry != null) {
                remotePendingEntry = entry
                remotePendingEntryKey = ""
            }
        }
    }
    DisposableEffect(Unit) { onDispose { if (HayRadioMini.entry == null) HayTvPhoneRemote.updatePlayerStatus("", "", "", false) } }

    LaunchedEffect(Unit) {
        HayTvRemoteActionBus.actions.collect { action ->
            val mapped = when (action) { "media_next" -> "next"; "media_previous" -> "prev"; else -> action }
            latestPhoneCommand.value(mapped)
        }
    }

    val latestRecoveryEnabled = rememberUpdatedState(autoRecover)
    fun recoverPlayback() {
        val itemKey = currentChannelIdForRetry.value ?: return
        if (!latestRecoveryEnabled.value || !latestPlaybackRequested.value || !playerLifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) return
        if (reconnectJob?.isActive == true) return
        if (currentChannelForTracks.value?.sourceId?.startsWith("hayalos-builtin-") == true) {
            if (readyDirectoryEntry && archiveSelection == null && !localTimeshiftEnabled && providerPlaybackUrl.isNotBlank()) {
                prefs.edit().putString(HayTvReadyStreamPolicy.failureKey(entryPlaybackKey),
                    HayTvReadyStreamPolicy.failureRecord(providerPlaybackUrl, System.currentTimeMillis())).apply()
            }
            if (latestAlternate.value()) return
        }
        if (reconnectAttempts >= 3) {
            if (latestAlternate.value()) return
            if (needsPortalResolution && !portalAutoRefreshed && archiveSelection == null && !localTimeshiftEnabled) {
                portalAutoRefreshed = true
                portalResolutionAttempt += 1
            } else playbackError = "Yayın kurtarılamadı. Kaynağı kontrol edin."
            return
        }
        reconnectAttempts += 1
        val attempt = reconnectAttempts
        val resumePosition = player.currentPosition.coerceAtLeast(0L)
        playbackError = "Yeniden bağlanılıyor ($attempt/3)…"
        reconnectJob = scope.launch {
            delay(attempt * 1500L)
            if (currentChannelIdForRetry.value == itemKey && latestPlaybackRequested.value && playerLifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED) &&
                (HayalAudioFocusCoordinator.currentOwner() == HayalAudioFocusCoordinator.Owner.PLAYER || requestPlayerFocus(player))) {
                if (player.isCurrentMediaItemLive) player.seekToDefaultPosition()
                else if (player.isCurrentMediaItemSeekable) player.seekTo(resumePosition)
                player.prepare()
                player.playWhenReady = true
            }
            reconnectJob = null
        }
    }
    LaunchedEffect(playbackStatsDialog, entryPlaybackKey, visiblePlaybackUrl, youtubeVideoId) {
        if (!playbackStatsDialog) return@LaunchedEffect
        while (true) {
            if (visiblePlaybackUrl.isBlank()) {
                playbackStats = "Oynatılabilir içerik seçilmedi veya erişim kilitli."
                delay(1000L)
                continue
            }
            if (hayIsImageStream(context, visiblePlaybackUrl)) {
                playbackStats = "Kaynak: Görsel\nVideo çözünürlüğü, codec ve tampon ölçümleri uygulanmaz."
                delay(1000L)
                continue
            }
            if (youtubeVideoId != null) {
                playbackStats = HayTvPlaybackPresentation.embeddedMetrics(
                    youtubeIsPlaying, youtubeCurrentSecond, youtubePlaybackError.isNotBlank()
                )
                delay(1000L)
                continue
            }
            val video = player.videoFormat
            val audio = player.audioFormat
            val counters = player.videoDecoderCounters
            counters?.ensureUpdated()
            playbackStats = buildString {
                append("Durum: ").append(when (player.playbackState) { Player.STATE_READY -> if (player.isPlaying) "Oynatılıyor" else "Hazır"; Player.STATE_BUFFERING -> "Tamponlanıyor"; Player.STATE_ENDED -> "Bitti"; else -> "Bekliyor" })
                append("\nGörüntü: ").append(video?.let { HayTvPlaybackPresentation.dimensions(it.width, it.height) } ?: "Ölçülmedi")
                append("\nVideo codec: ").append(video?.codecs ?: video?.sampleMimeType ?: "—")
                append("\nKare hızı: ").append(video?.frameRate?.takeIf { it > 0 }?.let { String.format(Locale.US, "%.2f FPS", it) } ?: "—")
                append("\nVideo bitrate: ").append(video?.bitrate?.takeIf { it > 0 }?.let { "${it / 1000} kbps" } ?: "—")
                append("\nSes: ").append(audio?.codecs ?: audio?.sampleMimeType ?: "—")
                append(" / ").append(audio?.channelCount?.takeIf { it > 0 } ?: "—").append(" kanal")
                append("\nTampon: ").append(player.totalBufferedDuration.coerceAtLeast(0L) / 1000).append(" sn")
                append("\nİlk ölçülen oynatma ilerlemesi: ").append(if (firstProgressMs >= 0) "$firstProgressMs ms" else "Ölçülmedi")
                append("\nAtlanan kare: ").append(counters?.droppedBufferCount ?: "Ölçülmedi")
                append("\nCanlı yayın: ").append(if (player.isCurrentMediaItemLive) "Evet" else "Hayır")
                append("\nSarılabilir: ").append(if (player.isCurrentMediaItemSeekable) "Evet" else "Hayır")
                val offset = player.currentLiveOffset
                if (offset != C.TIME_UNSET) append("\nCanlı yayın gecikmesi: ").append(offset / 1000).append(" sn")
                if (playbackErrorCode.isNotBlank()) append("\nSon hata: ").append(playbackErrorCode)
            }
            delay(1000L)
        }
    }
    val latestRecovery = rememberUpdatedState<() -> Unit> { recoverPlayback() }
    val latestReadyItem = rememberUpdatedState(currentChannel)
    val latestRadioMode = rememberUpdatedState(mediaMode == "radio" || currentChannel?.let(::hayIsRadioEntry) == true)
    val latestReadyPlaybackAllowed = rememberUpdatedState(mayPlaySelectedEntry)
    LaunchedEffect(player, activePlaybackUrl, entryPlaybackKey) {
        var bufferingSince = 0L
        var readySince = 0L
        val startedAt = android.os.SystemClock.elapsedRealtime()
        var initialPosition: Long? = null
        var lastObservedPosition: Long? = null
        var lastPositionChange = startedAt
        var successRecorded = false
        while (true) {
            delay(1000L)
            val now = android.os.SystemClock.elapsedRealtime()
            val active = playerLifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED) && player.playWhenReady
            if (active && player.playbackState == Player.STATE_BUFFERING) {
                readySince = 0L
                initialPosition = null
                lastObservedPosition = null
                lastPositionChange = now
                if (bufferingSince == 0L) bufferingSince = now
                if (now - bufferingSince >= 25_000L) {
                    latestRecovery.value()
                    bufferingSince = now
                }
            } else {
                bufferingSince = 0L
                if (active && player.isPlaying) {
                    if (readySince == 0L) readySince = now
                    if (now - readySince >= 30_000L) reconnectAttempts = 0
                    val item = player.currentMediaItem
                    if (item?.mediaId == entryPlaybackKey && item.localConfiguration?.uri?.toString() == activePlaybackUrl) {
                        val position = player.currentPosition
                        val previous = lastObservedPosition
                        if (previous == null || kotlin.math.abs(position - previous) >= 250L) {
                            lastObservedPosition = position
                            lastPositionChange = now
                        } else if (now - lastPositionChange >= 25_000L && archiveSelection == null && !localTimeshiftEnabled && !recordingActive) {
                            latestRecovery.value()
                            lastPositionChange = now
                        }
                        val initial = initialPosition
                        if (initial == null) initialPosition = position
                        else if (position - initial >= 1_000L) {
                            if (firstProgressMs < 0L) firstProgressMs = now - startedAt
                            if (!successRecorded && readyDirectoryEntry && activePlaybackUrl == providerPlaybackUrl &&
                                archiveSelection == null && !localTimeshiftEnabled && !recordingActive && now - readySince >= 3_000L) {
                                prefs.edit().putString(HayTvReadyStreamPolicy.preferenceKey(entryPlaybackKey),
                                    HayTvReadyStreamPolicy.successRecord(activePlaybackUrl, System.currentTimeMillis()))
                                    .remove(HayTvReadyStreamPolicy.failureKey(entryPlaybackKey)).apply()
                                successRecorded = true
                            }
                        }
                    }
                } else { readySince = 0L; initialPosition = null; lastObservedPosition = null; lastPositionChange = now }
            }
        }
    }
    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onPlayerError(error: PlaybackException) {
                playbackErrorCode = error.errorCodeName
                playbackError = when (error.errorCode) {
                    PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED, PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT -> "Ağ bağlantısı kurulamadı. İnternet ve kaynağı kontrol edin."
                    PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS -> "Yayın sunucusu isteği reddetti veya yayın bulunamadı."
                    PlaybackException.ERROR_CODE_DECODING_FAILED, PlaybackException.ERROR_CODE_DECODER_INIT_FAILED -> "Cihaz bu yayının görüntü veya ses kodlamasını çözemedi."
                    else -> "Yayın oynatılamadı. Kaynak adresini kontrol edin."
                }
                if (!latestLocalTimeshiftFailure.value()) latestRecovery.value()
            }
            override fun onTracksChanged(tracks: androidx.media3.common.Tracks) {
                val entry = currentChannelForTracks.value ?: return
                fun languageLabel(format: androidx.media3.common.Format, index: Int, typeLabel: String): String {
                    val raw = format.language?.takeIf { it.isNotBlank() && !it.equals("und", true) }
                    val language = raw?.let { Locale.forLanguageTag(it).getDisplayName(Locale("tr", "TR")) }
                        ?.takeIf { it.isNotBlank() && !it.equals("und", true) }
                    return language ?: format.label?.takeIf { it.isNotBlank() } ?: "$typeLabel ${index + 1}"
                }
                val audio = tracks.groups.filter { it.type == C.TRACK_TYPE_AUDIO }.flatMap { group ->
                    (0 until group.length).filter { group.isTrackSupported(it) }
                        .map { index -> languageLabel(group.getTrackFormat(index), index, "Ses") }
                }.distinct()
                val subtitles = tracks.groups.filter { it.type == C.TRACK_TYPE_TEXT }.flatMap { group ->
                    (0 until group.length).filter { group.isTrackSupported(it) }
                        .map { index -> languageLabel(group.getTrackFormat(index), index, "Altyazı") }
                }.distinct()
                HayTvStreamLanguageCache.save(context, entry.sourceId, entry.id, audio, subtitles)
            }
            @androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
            override fun onMetadata(metadata: Metadata) {
                for (index in 0 until metadata.length()) {
                    val icy = metadata.get(index) as? IcyInfo ?: continue
                    val title = icy.title?.trim().orEmpty()
                    if (title.isNotBlank() && latestRadioMode.value) {
                        radioNowPlaying = title
                        break
                    }
                }
            }
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_READY) {
                    playbackError = ""
                }
                if (playbackState == Player.STATE_READY && player.playWhenReady && latestReadyPlaybackAllowed.value) {
                    latestReadyItem.value?.takeIf { it.kind != "series" && it.sourceId !in setOf("external-share", "haytv-recording") }?.let { item ->
                        val key = item.sourceId + "|" + item.id
                        prefs.edit().putString("last_successful_entry", key).apply()
                    }
                }
                if (playbackState == Player.STATE_ENDED) onEpisodeEnded.value.invoke()
            }
        }
        player.addListener(listener)
        onDispose { reconnectJob?.cancel(); player.removeListener(listener); player.release() }
    }
    PlayerSleepTimer(player)
    BackHandler(onBack = ::handlePlayerBack)

    PlayerClock()

    val latestTouchStep = rememberUpdatedState<(Int) -> Unit> { stepChannel(it) }
    val latestTouchSeek = rememberUpdatedState<(Long) -> Unit> { seekBy(it) }
    val latestTouchVolume = rememberUpdatedState<(Float) -> Unit> { adjustVolume(it) }
    val latestTouchDuration = rememberUpdatedState(duration)
    val latestSeekInterval = rememberUpdatedState(seekSeconds * 1000L)

    BoxWithConstraints(
        Modifier.fillMaxSize().background(Color.Black)
            .focusRequester(playerRootFocusRequester)
            .onPreviewKeyEvent { event ->
                val pressedKeyCode = event.nativeKeyEvent.keyCode
                // A press which opened controls belongs to playback until its matching release.
                // Holding OK must not immediately activate a newly focused control.
                if (event.type == KeyEventType.KeyUp && consumedPlaybackKeys.remove(pressedKeyCode)) return@onPreviewKeyEvent true
                if (event.type == KeyEventType.KeyDown && event.nativeKeyEvent.repeatCount > 0 &&
                    pressedKeyCode in consumedPlaybackKeys && controlsVisible) return@onPreviewKeyEvent true
                if (event.type == KeyEventType.KeyDown && event.nativeKeyEvent.repeatCount == 0) consumedPlaybackKeys.remove(pressedKeyCode)
                if (event.type == KeyEventType.KeyDown && controlsVisible) remoteNavigationPulse++
                if (playerModalOpen) return@onPreviewKeyEvent false
                if (event.type == KeyEventType.KeyUp && pressedKeyCode == capturedRemoteKeyCode) {
                    capturedRemoteKeyCode = -1; HayTvRemoteActionBus.capturingKey = false
                    return@onPreviewKeyEvent true
                }
                if (event.type == KeyEventType.KeyDown && pressedKeyCode == capturedRemoteKeyCode) return@onPreviewKeyEvent true
                if (remoteAutoDetect && !controlsVisible && event.type == KeyEventType.KeyDown && event.nativeKeyEvent.repeatCount == 0) {
                    val source = event.nativeKeyEvent.source
                    val gamepadSource = android.view.InputDevice.SOURCE_GAMEPAD
                    if (source and gamepadSource == gamepadSource) changeRemoteProfile("gamepad")
                }
                val captureAction = keyCaptureAction
                if (captureAction != null && event.type == KeyEventType.KeyDown) {
                    val reservedCodes = setOf(android.view.KeyEvent.KEYCODE_DPAD_UP, android.view.KeyEvent.KEYCODE_DPAD_DOWN, android.view.KeyEvent.KEYCODE_DPAD_LEFT, android.view.KeyEvent.KEYCODE_DPAD_RIGHT, android.view.KeyEvent.KEYCODE_BACK, android.view.KeyEvent.KEYCODE_HOME, android.view.KeyEvent.KEYCODE_POWER, android.view.KeyEvent.KEYCODE_VOLUME_UP, android.view.KeyEvent.KEYCODE_VOLUME_DOWN, android.view.KeyEvent.KEYCODE_VOLUME_MUTE, android.view.KeyEvent.KEYCODE_MENU, android.view.KeyEvent.KEYCODE_APP_SWITCH, android.view.KeyEvent.KEYCODE_TV_POWER, android.view.KeyEvent.KEYCODE_SLEEP)
                    if (pressedKeyCode <= 0 || pressedKeyCode in reservedCodes) { playbackError = "Sistem tuşları yeniden atanamaz."; return@onPreviewKeyEvent true }
                    capturedRemoteKeyCode = pressedKeyCode
                    bindRemoteKey(captureAction, pressedKeyCode)
                    return@onPreviewKeyEvent true
                }
                if (playerControlsLocked && pressedKeyCode != remoteKeyMappings["lock_controls"] && !controlsVisible) {
                    remotePendingTaps.values.forEach { it.cancel() }
                    remotePendingTaps.clear()
                    remoteActiveKeys.clear()
                    remoteHandledLong.clear()
                    if (event.type == KeyEventType.KeyDown && (event.key == Key.Back || event.key == Key.Escape || event.key == Key.Enter || event.key == Key.DirectionCenter || pressedKeyCode == android.view.KeyEvent.KEYCODE_MENU)) {
                        consumedPlaybackKeys.add(pressedKeyCode)
                        controlsVisible = true
                    }
                    return@onPreviewKeyEvent true
                }
                // Core TV navigation must work regardless of imported custom profiles.
                // When controls are open Compose owns D-pad and OK; do not intercept child clicks.
                if (pressedKeyCode in setOf(android.view.KeyEvent.KEYCODE_DPAD_UP, android.view.KeyEvent.KEYCODE_DPAD_DOWN,
                    android.view.KeyEvent.KEYCODE_DPAD_LEFT, android.view.KeyEvent.KEYCODE_DPAD_RIGHT,
                    android.view.KeyEvent.KEYCODE_DPAD_CENTER, android.view.KeyEvent.KEYCODE_ENTER,
                    android.view.KeyEvent.KEYCODE_NUMPAD_ENTER)) {
                    if (controlsVisible || playerPanelOpen) return@onPreviewKeyEvent false
                    if (event.type == KeyEventType.KeyDown) {
                        consumedPlaybackKeys.add(pressedKeyCode)
                        val action = when (pressedKeyCode) {
                            android.view.KeyEvent.KEYCODE_DPAD_UP -> "up"
                            android.view.KeyEvent.KEYCODE_DPAD_DOWN -> "down"
                            android.view.KeyEvent.KEYCODE_DPAD_LEFT -> "left"
                            android.view.KeyEvent.KEYCODE_DPAD_RIGHT -> "right"
                            else -> "ok"
                        }
                        if (action != "ok" || event.nativeKeyEvent.repeatCount == 0) dispatchRemoteAction(action)
                    }
                    return@onPreviewKeyEvent true
                }
                if (controlsVisible && pressedKeyCode == android.view.KeyEvent.KEYCODE_BUTTON_A) {
                    if (event.type == KeyEventType.KeyDown && event.nativeKeyEvent.repeatCount == 0) {
                        dispatchPhoneRemoteKey(context, android.view.KeyEvent.KEYCODE_DPAD_CENTER)
                    }
                    return@onPreviewKeyEvent true
                }
                val shortAction = remoteKeyMappings.entries.firstOrNull { it.value == pressedKeyCode && !it.key.contains("/") }?.key
                val longAction = remoteKeyMappings.entries.firstOrNull { it.value == pressedKeyCode && it.key.startsWith("long/") }?.key?.substringAfter("/")
                val doubleAction = remoteKeyMappings.entries.firstOrNull { it.value == pressedKeyCode && it.key.startsWith("double/") }?.key?.substringAfter("/")
                if (longAction != null || doubleAction != null) {
                    if (event.type == KeyEventType.KeyDown) {
                        if (event.nativeKeyEvent.repeatCount == 0) {
                            remoteActiveKeys.add(pressedKeyCode)
                            remoteHandledLong.remove(pressedKeyCode)
                        } else if (longAction != null && pressedKeyCode in remoteActiveKeys &&
                            event.nativeKeyEvent.eventTime - event.nativeKeyEvent.downTime >= remoteLongMs.toLong() &&
                            remoteHandledLong.add(pressedKeyCode)) {
                            remotePendingTaps.remove(pressedKeyCode)?.cancel()
                            dispatchRemoteAction(longAction)
                        }
                    } else if (event.type == KeyEventType.KeyUp && remoteActiveKeys.remove(pressedKeyCode)) {
                        if (!remoteHandledLong.remove(pressedKeyCode)) {
                            if (longAction != null && event.nativeKeyEvent.eventTime - event.nativeKeyEvent.downTime >= remoteLongMs.toLong()) {
                                remotePendingTaps.remove(pressedKeyCode)?.cancel()
                                dispatchRemoteAction(longAction)
                            } else if (doubleAction != null) {
                                val previousTap = remotePendingTaps.remove(pressedKeyCode)
                                if (previousTap != null) {
                                    previousTap.cancel()
                                    dispatchRemoteAction(doubleAction)
                                } else {
                                    remotePendingTaps[pressedKeyCode] = scope.launch {
                                        delay(remoteDoubleMs.toLong())
                                        remotePendingTaps.remove(pressedKeyCode)
                                        shortAction?.let { latestRemoteAction.value(it) }
                                    }
                                }
                            } else shortAction?.let { dispatchRemoteAction(it) }
                        }
                    }
                    return@onPreviewKeyEvent true
                }
                if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                if (shortAction != null) {
                    if (event.nativeKeyEvent.repeatCount == 0) dispatchRemoteAction(shortAction)
                    return@onPreviewKeyEvent true
                }
                if (pressedKeyCode in remoteLongOnlyKeys && event.nativeKeyEvent.repeatCount > 0) return@onPreviewKeyEvent true
                val repeatStep = 1 + (event.nativeKeyEvent.repeatCount / 3).coerceIn(0, 6)
                if (!controlsVisible && (mediaMode == "live" || mediaMode == "radio") &&
                    pressedKeyCode in android.view.KeyEvent.KEYCODE_0..android.view.KeyEvent.KEYCODE_9) {
                    if (event.nativeKeyEvent.repeatCount == 0) {
                        remoteChannelDigits = (remoteChannelDigits + (pressedKeyCode - android.view.KeyEvent.KEYCODE_0)).takeLast(9)
                    }
                    return@onPreviewKeyEvent true
                }
                when (event.nativeKeyEvent.keyCode) {
                    android.view.KeyEvent.KEYCODE_BUTTON_A,
                    android.view.KeyEvent.KEYCODE_BUTTON_B,
                    android.view.KeyEvent.KEYCODE_BUTTON_X,
                    android.view.KeyEvent.KEYCODE_BUTTON_Y,
                    android.view.KeyEvent.KEYCODE_BUTTON_L1,
                    android.view.KeyEvent.KEYCODE_BUTTON_R1,
                    android.view.KeyEvent.KEYCODE_BUTTON_START,
                    android.view.KeyEvent.KEYCODE_BUTTON_SELECT -> {
                        if (event.nativeKeyEvent.repeatCount == 0) {
                            dispatchRemoteAction(when (pressedKeyCode) {
                                android.view.KeyEvent.KEYCODE_BUTTON_A -> "ok"
                                android.view.KeyEvent.KEYCODE_BUTTON_B -> "back"
                                android.view.KeyEvent.KEYCODE_BUTTON_X -> "play_pause"
                                android.view.KeyEvent.KEYCODE_BUTTON_Y -> "epg"
                                android.view.KeyEvent.KEYCODE_BUTTON_L1 -> "channel_prev"
                                android.view.KeyEvent.KEYCODE_BUTTON_R1 -> "channel_next"
                                android.view.KeyEvent.KEYCODE_BUTTON_START -> "menu"
                                else -> "controls"
                            })
                        }
                        return@onPreviewKeyEvent true
                    }
                    android.view.KeyEvent.KEYCODE_PROG_RED,
                    android.view.KeyEvent.KEYCODE_PROG_GREEN,
                    android.view.KeyEvent.KEYCODE_PROG_YELLOW,
                    android.view.KeyEvent.KEYCODE_PROG_BLUE,
                    android.view.KeyEvent.KEYCODE_LAST_CHANNEL,
                    android.view.KeyEvent.KEYCODE_GUIDE -> {
                        if (event.nativeKeyEvent.repeatCount == 0) {
                            dispatchRemoteAction(when (pressedKeyCode) {
                                android.view.KeyEvent.KEYCODE_PROG_RED, android.view.KeyEvent.KEYCODE_LAST_CHANNEL -> "last_channel"
                                android.view.KeyEvent.KEYCODE_PROG_GREEN, android.view.KeyEvent.KEYCODE_GUIDE -> "epg"
                                android.view.KeyEvent.KEYCODE_PROG_YELLOW -> "search"
                                else -> "history"
                            })
                        }
                        return@onPreviewKeyEvent true
                    }
                    android.view.KeyEvent.KEYCODE_MENU -> {
                        if(event.nativeKeyEvent.repeatCount==0&&!event.nativeKeyEvent.isCanceled)dispatchRemoteAction("menu")
                        return@onPreviewKeyEvent true
                    }
                    android.view.KeyEvent.KEYCODE_INFO -> {
                        controlsVisible = true
                        infoDialog = true
                        return@onPreviewKeyEvent true
                    }
                    android.view.KeyEvent.KEYCODE_CHANNEL_UP -> {
                        stepChannel(-repeatStep)
                        return@onPreviewKeyEvent true
                    }
                    android.view.KeyEvent.KEYCODE_CHANNEL_DOWN -> {
                        stepChannel(repeatStep)
                        return@onPreviewKeyEvent true
                    }
                }
                when (event.key) {
                    Key.DirectionLeft -> {
                        if (controlsVisible) false else dispatchRemoteAction("left", repeatStep)
                    }
                    Key.DirectionRight -> {
                        if (controlsVisible) false else dispatchRemoteAction("right", repeatStep)
                    }
                    Key.DirectionUp -> {
                        if (controlsVisible) false else dispatchRemoteAction("up", repeatStep)
                    }
                    Key.DirectionDown -> {
                        if (controlsVisible) false else dispatchRemoteAction("down", repeatStep)
                    }
                    Key.Enter, Key.DirectionCenter -> {
                        if (event.nativeKeyEvent.repeatCount > 0) true
                        else if (!controlsVisible) dispatchRemoteAction("ok") else false
                    }
                    Key.MediaNext -> { stepChannel(1); true }
                    Key.MediaPrevious -> { stepChannel(-1); true }
                    Key.MediaPlayPause -> { togglePlayback(); true }
                    Key.MediaPlay -> { playActivePlayer(); true }
                    Key.MediaPause -> { pauseActivePlayer(); true }
                    Key.MediaFastForward -> { if (mediaMode != "live" && mediaMode != "radio") seekBy(30_000L); true }
                    Key.MediaRewind -> { if (mediaMode != "live" && mediaMode != "radio") seekBy(-30_000L); true }
                    Key.Back, Key.Escape -> {
                        handlePlayerBack()
                        true
                    }
                    else -> false
                }
            }
            .focusable(enabled = !controlsVisible && !playerPanelOpen)
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        if (event.type == PointerEventType.Move && event.changes.any {
                                it.type == androidx.compose.ui.input.pointer.PointerType.Mouse && !it.pressed
                            }) { controlsVisible = true; remoteNavigationPulse++ }
                    }
                }
            }

    ) {
        val playerMaxWidth = maxWidth
        val playerMaxHeight = maxHeight
        val compactPortrait = maxHeight > maxWidth
        val uiScale = (minOf(maxWidth / 360.dp, maxHeight / 200.dp)).coerceIn(.55f, 1.15f)
        val wide = maxWidth >= 720.dp && !compactPortrait && maxWidth / maxHeight >= 1.35f
        val horizontal = maxWidth * (if(PremiumHomeLayout.forWindow(LocalTheme.current.id,maxWidth.value,maxHeight.value).htmlReference)34f/1280f else 0.02f)
        val topBarHeight = (maxHeight * 0.035f).coerceIn(25.dp, 34.dp) * uiScale
        val channelStripHeight = (maxHeight * 0.105f).coerceIn(55.dp, 80.dp) * uiScale
        val channelCardWidth = if (wide) ((maxWidth - horizontal * 2 - 60.dp) / 10f).coerceIn(72.dp, 108.dp) else (maxWidth * .18f).coerceIn(64.dp, 104.dp)
        val channelLogoSize = (channelStripHeight * .54f).coerceAtLeast(18.dp).coerceAtMost(42.dp)
        val imageStream = visiblePlaybackUrl.isNotBlank() && hayIsImageStream(context, visiblePlaybackUrl)
        val fixedApproved = LocalApprovedPlayerLayout.current
        val compactApprovedStyle = if (!HayTvApprovedPlayerPolicy.canUseWidePanels(maxWidth.value,maxHeight.value,true,false)) when(fixedApproved) {
            HayTvApprovedPlayerLayout.NOVA -> "atlas"
            HayTvApprovedPlayerLayout.MOSAIC -> "signature"
            HayTvApprovedPlayerLayout.IVORY -> "prism"
            null -> null
        } else null
        val contextLayout = HayTvAdaptiveLayout.fromKey(compactApprovedStyle ?: LocalPlayerVisualStyle.current)
        val contentKind = HayTvAdaptivePolicy.kind(mediaMode, currentChannel?.kind, currentChannel?.let(::hayIsRadioEntry) == true, archiveSelection != null)
        val contextWide = contextLayout != null && controlsVisible && !playerPanelOpen &&
            HayTvApprovedPlayerPolicy.canUseAdaptivePanels(maxWidth.value, maxHeight.value, adaptiveTray == "none", playerControlsLocked)
        val contextRail = contextLayout?.railFor(contentKind).orEmpty()
        val referenceGeometry=HayTvReferenceGeometry.resolve(contextLayout,contentKind,playerMaxWidth.value)
        val signatureColumns=contextWide&&referenceGeometry.mode==HayTvReferencePanelMode.SIGNATURE_COLUMNS
        val htmlRight=contextWide&&referenceGeometry.mode==HayTvReferencePanelMode.HTML_RIGHT
        val htmlTheater=contextWide&&referenceGeometry.mode==HayTvReferencePanelMode.HTML_THEATER
        val contentTv=contextWide&&referenceGeometry.mode==HayTvReferencePanelMode.CONTENT_TV
        val contentFilm=contextWide&&referenceGeometry.mode==HayTvReferencePanelMode.CONTENT_FILM
        val contentSeries=contextWide&&referenceGeometry.mode==HayTvReferencePanelMode.CONTENT_SERIES
        val approvedHtmlTheme=PremiumHomeLayout.forWindow(LocalTheme.current.id,maxWidth.value,maxHeight.value).htmlReference
        val htmlPrism=contextWide&&approvedHtmlTheme&&contextLayout==HayTvAdaptiveLayout.PRISM
        val referenceSingleHeader=contextWide&&(htmlRight||htmlTheater||htmlPrism||contentKind==HayTvAdaptiveKind.TV&&referenceGeometry.mode in setOf(HayTvReferencePanelMode.ATLAS,HayTvReferencePanelMode.SIGNATURE_COLUMNS))
        val referenceAtlas=referenceSingleHeader&&referenceGeometry.mode==HayTvReferencePanelMode.ATLAS
        val atlasRailWidth=(playerMaxWidth*referenceGeometry.listFraction).coerceIn(160.dp,340.dp)
        val referenceShellHeight=if(approvedHtmlTheme&&referenceSingleHeader)(playerMaxHeight*(79f/720f)).coerceIn(35.dp,70.dp)else 0.dp
        val referenceModeHeight=if(approvedHtmlTheme&&referenceSingleHeader)(playerMaxHeight*(40f/720f)).coerceIn(30.dp,44.dp)else (playerMaxHeight*.095f).coerceIn(43.dp,62.dp)
        val referenceHeaderHeight=if(referenceSingleHeader)referenceShellHeight+referenceModeHeight else 118.dp
        val referenceFooterHeight=(playerMaxHeight*.135f).coerceIn(58.dp,88.dp)
        val referenceWidth=(playerMaxWidth-horizontal*2-12.dp).coerceAtLeast(1.dp)
        val signatureListWidth=referenceWidth*referenceGeometry.listFraction
        val signatureInfoWidth=referenceWidth*referenceGeometry.infoFraction
        val theaterCategoryWidth=referenceWidth*referenceGeometry.categoryFraction
        // Signature is a true middle grid; narrower devices retain one safe vertical list.
        val contextualGrid = signatureColumns || contextWide && contextLayout == HayTvAdaptiveLayout.SIGNATURE && maxWidth >= 760.dp
        val contextGridSection = channelRailSection + "_signature"
        val gridState = if (contextualGrid) rememberHayalLazyGridState(contextGridSection, itemCount = visibleChannels.size, itemIds = channelRailItemIds) else null
        val activeRailSection = if (contextualGrid) contextGridSection else channelRailSection
        suspend fun ensureRailItemVisible(index: Int) {
            if (contextualGrid && gridState != null) {
                if (gridState.layoutInfo.visibleItemsInfo.none { it.index == index }) gridState.scrollToItem(index)
            } else if (channelRailState.layoutInfo.visibleItemsInfo.none { it.index == index }) channelRailState.scrollToItem(index)
        }
        PlayerFocusEffects(playerPanelOpen, playerModalOpen, shownChannels, selectedChannelPosition,
            { ensureRailItemVisible(it) }, if (contextualGrid) "signature_grid" else contextRail, recordingActive, recordScheduledAt)
        val frameLayout = LocalApprovedPlayerLayout.current
        val frameActive = frameLayout != null && controlsVisible && !epgDialog && !toolsDrawer &&
            !libraryDialog && !sourceCenterVisible && !playerModalOpen && HayTvApprovedPlayerPolicy.canUseWidePanels(
                maxWidth.value, maxHeight.value, adaptiveTray == "none", playerControlsLocked)
        val frameSideWidth = (maxWidth * .23f).coerceIn(150.dp, 230.dp)
        val frameSeekVisible = mediaMode !in setOf("live", "radio") && duration > 0L
        val frameTop = when (frameLayout) {
            HayTvApprovedPlayerLayout.NOVA -> 68.dp
            HayTvApprovedPlayerLayout.MOSAIC -> 138.dp
            HayTvApprovedPlayerLayout.IVORY -> if (frameSeekVisible) 219.dp else 188.dp
            null -> 154.dp
        }
        val frameBottom = when (frameLayout) {
            HayTvApprovedPlayerLayout.NOVA -> if (frameSeekVisible) 188.dp else 158.dp
            HayTvApprovedPlayerLayout.MOSAIC -> if (frameSeekVisible) 192.dp else 176.dp
            HayTvApprovedPlayerLayout.IVORY -> 72.dp
            null -> 0.dp
        }
        // Keep one live playback surface mounted. Only its available rectangle changes while
        // the theme's controls are visible; hiding controls restores edge-to-edge playback.
        val videoViewport = if(signatureColumns) Modifier.fillMaxSize().padding(
            start=horizontal,end=horizontal+signatureListWidth+signatureInfoWidth+12.dp,
            top=referenceHeaderHeight+4.dp,bottom=referenceFooterHeight+8.dp
        ).clip(RoundedCornerShape(10.dp))
        else if(htmlRight||htmlTheater) Modifier.fillMaxSize().padding(
            start=horizontal+if(htmlTheater)theaterCategoryWidth+6.dp else 0.dp,
            end=horizontal+signatureListWidth+6.dp,top=referenceHeaderHeight+4.dp,bottom=referenceFooterHeight+8.dp
        ).clip(RoundedCornerShape(10.dp))
        else if(referenceAtlas)Modifier.fillMaxSize().padding(start=horizontal+atlasRailWidth+6.dp,end=horizontal,top=referenceHeaderHeight+4.dp,bottom=referenceFooterHeight+8.dp)
            .clip(RoundedCornerShape(10.dp))
        else if(htmlPrism)Modifier.fillMaxSize().padding(start=horizontal,end=horizontal,top=referenceHeaderHeight+5.dp,bottom=HayTvPrismGeometry.bottomReserve(playerMaxHeight.value,contentKind in setOf(HayTvAdaptiveKind.FILM,HayTvAdaptiveKind.SERIES)).dp)
            .clip(RoundedCornerShape(10.dp))
        else if (frameActive) Modifier.fillMaxSize().padding(
            start = horizontal + if (frameLayout == HayTvApprovedPlayerLayout.IVORY) frameSideWidth + 8.dp else 0.dp,
            end = horizontal + frameSideWidth + 8.dp,
            top = frameTop, bottom = frameBottom
        ).clip(RoundedCornerShape(10.dp)) else Modifier.fillMaxSize()

        // Only the presentation layer carries the layout marker. Reusing a tagged
        // modifier would shadow the independent touch-target semantics on Compose.
        val videoFrameTag = when {
            signatureColumns -> "hayplayer_signature_video"
            htmlRight || htmlTheater || htmlPrism -> "hayplayer_html_video"
            referenceAtlas -> "hayplayer_atlas_video"
            else -> null
        }

        HayTvUiSection {
        if (frameActive) {
            val backdrop = when (frameLayout) {
                HayTvApprovedPlayerLayout.NOVA -> Brush.verticalGradient(listOf(Color(0xFF0D1727), Color(0xFF151E2D)))
                HayTvApprovedPlayerLayout.MOSAIC -> Brush.verticalGradient(listOf(Color(0xFF061C16), Color(0xFF0B281F)))
                HayTvApprovedPlayerLayout.IVORY -> Brush.verticalGradient(listOf(Color(0xFFFFF8EE), Color(0xFFEFE1CF)))
                null -> Brush.verticalGradient(listOf(Color.Black, Color.Black))
            }
            Box(Modifier.fillMaxSize().background(backdrop))
        }
        if (youtubeVideoId != null) {
            YouTubeStreamSurface(
                videoId = youtubeVideoId,
                autoPlay = playbackRequested,
                muted = muted,
                onPlayerReady = { active ->
                    youtubePlayer = active
                    applyPlayerVolume(player)
                    if (playbackRequested &&
                        HayalAudioFocusCoordinator.currentOwner() != HayalAudioFocusCoordinator.Owner.PLAYER &&
                        !requestPlayerFocus(player)
                    ) {
                        runCatching { active.pause() }
                    }
                },
                onPlayerError = { message -> youtubePlaybackError = "YouTube oynatma hatası: $message" },
                onTap = { remoteNavigationPulse++;controlsVisible=HayPlayerControlPolicy.onVideoTap(controlsVisible,playerControlsLocked,hasPlayableContent);if(!controlsVisible)browseModeHold=false },
                onPlayingChanged = { playing ->
                    if (playing && HayalAudioFocusCoordinator.currentOwner() != HayalAudioFocusCoordinator.Owner.PLAYER && !requestPlayerFocus(player)) {
                        runCatching { youtubePlayer?.pause() }
                        youtubeIsPlaying = false
                        isPlaying = false
                    } else {
                        youtubeIsPlaying = playing
                        isPlaying = playing
                        if (playing) applyPlayerVolume(player)
                    }
                },
                onCurrentSecond = { second -> youtubeCurrentSecond = second; position = (second * 1000f).toLong() },
                surfaceModifier = videoViewport
            )
            if (youtubePlaybackError.isNotBlank()) {
                Text(
                    youtubePlaybackError,
                    color = Color.White,
                    modifier = Modifier.align(Alignment.TopCenter).padding(14.dp)
                        .clip(RoundedCornerShape(9.dp)).background(Color(0xDD251C1C))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        } else {
        AndroidView(
            factory = { viewContext ->
                PlayerView(viewContext).apply {
                    this.player = player
                    useController = false
                    isFocusable = false
                    isFocusableInTouchMode = false
                    descendantFocusability = android.view.ViewGroup.FOCUS_BLOCK_DESCENDANTS
                    setShutterBackgroundColor(android.graphics.Color.TRANSPARENT)
                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                    setKeepContentOnPlayerReset(false)
                    setShowBuffering(PlayerView.SHOW_BUFFERING_WHEN_PLAYING)
                }
            },
            update = { view ->
                if (view.player !== player) view.player = player
                val desiredResize = when (aspect) {
                    1 -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                    2 -> AspectRatioFrameLayout.RESIZE_MODE_FILL
                    else -> AspectRatioFrameLayout.RESIZE_MODE_FIT
                }
                if (view.resizeMode != desiredResize) {
                    view.resizeMode = desiredResize
                    view.requestLayout()
                }
                view.subtitleView?.apply {
                    setApplyEmbeddedStyles(false)
                    setFixedTextSize(TypedValue.COMPLEX_UNIT_SP, subtitleTextSize)
                    setStyle(CaptionStyleCompat(
                        subtitleTextColor,
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT,
                        CaptionStyleCompat.EDGE_TYPE_OUTLINE,
                        android.graphics.Color.BLACK,
                        null
                    ))
                }
            },
            modifier = videoViewport.focusProperties { canFocus = false }.then(
                if (imageStream || contentKind == HayTvAdaptiveKind.RADIO) Modifier.alpha(0f) else Modifier
            )
        )
        }
        if (imageStream) {
            AsyncImage(
                model = visiblePlaybackUrl,
                contentDescription = currentChannel?.name ?: "Paylaşılan görsel",
                contentScale = ContentScale.Fit,
                modifier = videoViewport
            )
        }
        Box(videoViewport.then(videoFrameTag?.let { Modifier.testTag(it) } ?: Modifier).background(Brush.verticalGradient(
            0f to Color(0x99060910), .20f to Color.Transparent,
            .58f to Color.Transparent, .76f to Color(0x55060910), 1f to Color(0xE6090B10)
        )))
        Box(videoViewport.background(Brush.horizontalGradient(
            0f to Color(0x30000000), .35f to Color.Transparent, .85f to Color.Transparent, 1f to Color(0x44000000)
        )))

        // Compose owns gestures above the native PlayerView/WebView. Native surface touch
        // dispatch can consume taps before a parent recognizer; controls and dialogs drawn
        // later still receive their own input. Full-screen always has this hit target.
        if(!playerPanelOpen)Box(videoViewport.testTag("hayplayer-video-gesture-surface")
            .pointerInput(mediaMode, controlsVisible, playerControlsLocked,touchGesturesEnabled) {
                // Menüler açıkken raf ve düğmeler kendi dokunma hareketlerini yönetir.
                if (playerControlsLocked || controlsVisible || !touchGesturesEnabled) return@pointerInput
                var dragX = 0f
                var dragY = 0f
                var dragStartX = 0f
                detectDragGestures(
                    onDragStart = { start ->
                        dragX = 0f
                        dragY = 0f
                        dragStartX = start.x
                    },
                    onDrag = { change, amount ->
                        dragX += amount.x
                        dragY += amount.y
                        change.consume()
                    },
                    onDragEnd = {
                        val threshold = 36.dp.toPx()
                        if (maxOf(kotlin.math.abs(dragX), kotlin.math.abs(dragY)) <= threshold) return@detectDragGestures
                        if (kotlin.math.abs(dragX) > kotlin.math.abs(dragY)) {
                            if (mediaMode == "live" || mediaMode == "radio") {
                                latestTouchStep.value(if (dragX > 0f) -1 else 1)
                            } else {
                                val ratio = (kotlin.math.abs(dragX) / size.width.coerceAtLeast(1)).coerceIn(.03f, .35f)
                                val videoDuration = latestTouchDuration.value
                                val jump = if (videoDuration > 0L) (videoDuration * ratio).toLong() else 10_000L
                                latestTouchSeek.value(if (dragX > 0f) jump else -jump)
                            }
                        } else {
                            val fraction = dragStartX / size.width.coerceAtLeast(1)
                            when {
                                fraction < .33f -> {
                                    (context as? Activity)?.window?.let { window ->
                                        val current = window.attributes.screenBrightness.takeIf { it >= 0f } ?: .5f
                                        val attributes = window.attributes
                                        attributes.screenBrightness = (current - dragY / size.height.coerceAtLeast(1) * .8f).coerceIn(.05f, 1f)
                                        window.attributes = attributes
                                    }
                                }
                                fraction > .67f -> latestTouchVolume.value(-dragY / size.height.coerceAtLeast(1) * 1.2f)
                                else -> latestTouchStep.value(if (dragY < 0f) 1 else -1)
                            }
                        }
                    }
                )
            }
            .pointerInput(playerControlsLocked,hasPlayableContent,touchGesturesEnabled) {
                detectTapGestures(
                    onTap = { remoteNavigationPulse++;controlsVisible=HayPlayerControlPolicy.onVideoTap(controlsVisible,playerControlsLocked,hasPlayableContent);if(!controlsVisible)browseModeHold=false },
                    onDoubleTap = { offset ->
                        if (!playerControlsLocked&&touchGesturesEnabled) {
                            latestTouchSeek.value(if (offset.x < size.width / 2f) -latestSeekInterval.value else latestSeekInterval.value)
                            controlsVisible = true
                        }
                    },
                    onLongPress = { controlsVisible = true; if (!playerControlsLocked&&touchGesturesEnabled) { toolsDrawer = true; libraryDialog = false; epgDialog = false } }
                )
            }        )

        // Radio is audio, not an empty black video surface. Preserve the real ExoPlayer
        // session and render a theme-aware station stage with an explicit mini-player action.
        if (contentKind == HayTvAdaptiveKind.RADIO && currentChannel != null && !radioScreenOff &&
            !playerModalOpen && !toolsDrawer && !libraryDialog && !sourceCenterVisible && adaptiveTray == "none") {
            HayTvRadioStationStage(
                currentChannel?.name.orEmpty(),currentChannel?.let(::hayChannelLogoUrl).orEmpty(),
                isPlaying,playbackRequested,controlsVisible,contextWide,compactPortrait,playerMaxHeight,
                onMinimize={enterMiniPlayer()}
            )
        }
        if((recordingActive||recordScheduledAt>0L)&&!playerModalOpen&&!toolsDrawer&&!libraryDialog&&!epgDialog){
            Row(Modifier.align(Alignment.TopEnd).padding(end=8.dp,top=if(controlsVisible)topBarHeight+8.dp else 8.dp).zIndex(8f).clip(RoundedCornerShape(8.dp)).background(Color(0xE61A1111)).border(1.dp,Color(0xFFB65C4F),RoundedCornerShape(8.dp)).padding(4.dp),
                verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(4.dp)){
                val seconds=if(recordScheduledAt>0L)scheduleRemaining else recordingElapsed
                Text((if(recordScheduledAt>0L)"BAŞLANGIÇ " else if(recordingFinishing)"KAYDEDİLİYOR " else if(recordingPaused)"DURAKLATILDI " else "● KAYIT ")+String.format(Locale.ROOT,"%02d:%02d",seconds/60,seconds%60),color=Color(0xFFFFA498),fontSize=10.sp)
                if(recordScheduledAt>0L)HayPlayerKey(Icons.Rounded.Close,"İptal",26.dp,Modifier.focusRequester(recordOverlayFocus)){recordScheduledAt=0L;scheduleRemaining=0;recordWallEnd=0L}
                else{
                    HayPlayerKey(if(recordingPaused)Icons.Rounded.PlayArrow else Icons.Rounded.Pause,if(recordingPaused)"Devam et" else "Duraklat",26.dp,Modifier.focusRequester(recordOverlayFocus),enabled=!recordingFinishing){toggleRecordingPause()}
                    HayPlayerKey(Icons.Rounded.Stop,"Sonlandır",26.dp,enabled=!recordingFinishing){finishRecording()}
                }
            }
        }
        if (controlsVisible && playbackError.isNotBlank() && !toolsDrawer && !libraryDialog && !sourceCenterVisible) {
            Text(playbackError, color = Color(0xFFFFB4A9), fontSize = 11.sp,
                modifier = Modifier.align(Alignment.Center).clip(RoundedCornerShape(8.dp)).background(Color.Black.copy(.72f)).padding(8.dp))
        }
        if (currentChannel == null && !loading && startupRemaining == 0 && controlsVisible &&
            !toolsDrawer && !libraryDialog && !sourceCenterVisible && !playerModalOpen && adaptiveTray == "none") {
            Column(
                Modifier.align(Alignment.Center).fillMaxWidth(.84f).widthIn(max = 400.dp)
                    .clip(RoundedCornerShape(14.dp)).background(Color(0xDD101720)).padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("İçerik seçilmedi", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                Text("Bir yayın, film, dizi veya radyo seçin; kaynaklarınızı da buradan ekleyebilirsiniz.",
                    color = HayTextMuted, fontSize = 12.sp, textAlign = TextAlign.Center)
                HayPlayerKey(Icons.Rounded.GridView, "İçerikleri aç", 40.dp, Modifier.fillMaxWidth(),
                    focusIdentity = "empty_content_browse") { adaptiveTray = "channels" }
                HayPlayerKey(Icons.Rounded.PlaylistAdd, "Kaynak merkezi", 40.dp, Modifier.fillMaxWidth(),
                    focusIdentity = "empty_content_sources") { sourceCenterError = ""; sourceCenterVisible = true }
            }
        }
        if (startupRemaining > 0 && controlsVisible) Text("Kaynaklar yükleniyor: $startupRemaining", color = HayTextMuted, fontSize = 10.sp, modifier = Modifier.align(Alignment.TopCenter).padding(top = topBarHeight * 1.8f))
        }
        HayTvUiSection {
        if (controlsVisible && !epgDialog && !toolsDrawer && !libraryDialog && !playerModalOpen) {
            val modeLabel = when {
                category == "Favori TV" -> "Favori TV"
                category == "Favori Radyo" -> "Favori Radyo"
                mediaMode == "movie" -> "Film"
                mediaMode == "series" -> "Dizi"
                mediaMode == "radio" -> "Radyo"
                else -> "TV"
            }
            val compactControls = maxWidth < 760.dp
            val narrowCompactControls = maxWidth < 430.dp
            val keyHeight = if (wide) 40.dp else if (maxWidth < 380.dp) 28.dp else 32.dp
            val infoCardHeight = (if (wide) 39.dp else 40.dp) * infoPanelScale
            val infoCardWidth = if (wide) ((playerMaxWidth * .29f).coerceIn(220.dp, 390.dp) * 1.25f * infoPanelScale).coerceAtMost(playerMaxWidth * .56f) else minOf(playerMaxWidth * .55f, 240.dp * infoPanelScale)
            val useCenter = LocalLiveCenter.current
            val approvedLayout = LocalApprovedPlayerLayout.current
            val approvedWide = frameActive
            val novaPanel = approvedWide && approvedLayout == HayTvApprovedPlayerLayout.NOVA
            val mosaicPanel = approvedWide && approvedLayout == HayTvApprovedPlayerLayout.MOSAIC
            val ivoryPanel = approvedWide && approvedLayout == HayTvApprovedPlayerLayout.IVORY
            val expandedGuide = contextWide || approvedWide || (LocalPlayerCinema.current && wide && maxWidth >= 760.dp &&
                maxHeight >= 500.dp && adaptiveTray == "none" && !playerControlsLocked && (!useCenter || maxHeight >= 520.dp))
            val cinemaLayout = expandedGuide && !useCenter && !mosaicPanel && (!contextWide || contextRail != "bottom")
            val bottomInfo = !expandedGuide && infoPanelPosition == "bottom" && adaptiveTray == "none"
            // Reserve the bottom playback and seek controls, and keep the central video visible.
            val seekVisible = if (contextLayout != null) HayTvAdaptivePolicy.canSeek(contentKind,
                player.isCurrentMediaItemSeekable, duration, youtubeVideoId != null) && duration > 0L
                else mediaMode !in setOf("live", "radio") && duration > 0L
            val contextScale = if (contextWide) (playerMaxHeight / 540.dp).coerceIn(.70f, 1f) else 1f
            val atlasNavigation = contextWide && referenceGeometry.mode==HayTvReferencePanelMode.ATLAS && contentKind == HayTvAdaptiveKind.TV
            val contextRibbonTop = if(compactControls) 52.dp else 64.dp
            val cinemaPanelTop = when {
                referenceSingleHeader -> referenceHeaderHeight+4.dp
                contentSeries -> (playerMaxHeight*.15f).coerceIn(58.dp,95.dp)
                atlasNavigation || signatureColumns || contentTv || contentFilm -> contextRibbonTop+47.dp
                contextWide -> if(contextRail == "bottom" && contextLayout == HayTvAdaptiveLayout.PRISM) contextRibbonTop+8.dp else contextRibbonTop+78.dp
                approvedWide -> frameTop
                else -> 178.dp
            }
            val prismModePanel = contextWide && contextLayout==HayTvAdaptiveLayout.PRISM
            val prismVod = contentKind in setOf(HayTvAdaptiveKind.FILM,HayTvAdaptiveKind.SERIES)
            val prismModeHeight = HayTvPrismGeometry.sideHeight(playerMaxHeight.value,cinemaPanelTop.value,prismVod).dp
            val cinemaPanelBottom = when {
                prismModePanel -> HayTvPrismGeometry.bottomReserve(playerMaxHeight.value,prismVod).dp
                referenceSingleHeader || contentTv -> referenceFooterHeight+12.dp
                contentFilm -> (playerMaxHeight*.34f).coerceIn(145.dp,205.dp)+10.dp
                contentSeries -> (playerMaxHeight*.20f).coerceIn(90.dp,145.dp)+10.dp
                contextWide -> (if (contextRail == "bottom") if (contentKind == HayTvAdaptiveKind.FILM) 210.dp else 164.dp else if (seekVisible) 160.dp else 122.dp)*contextScale
                ivoryPanel -> 16.dp // sidebars extend beside the bottom center info card
                novaPanel || mosaicPanel -> frameBottom
                seekVisible -> 150.dp
                else -> 120.dp
            }
            val cinemaPanelHeight = if(prismModePanel) prismModeHeight else if(contentTv)(playerMaxHeight*.47f).coerceAtLeast(116.dp) else (playerMaxHeight - cinemaPanelTop - cinemaPanelBottom - (if (useCenter) 52.dp else 0.dp)).coerceAtLeast(100.dp)
            val cinemaPanelWidth = when {
                signatureColumns||htmlRight||htmlTheater -> signatureListWidth
                referenceAtlas -> atlasRailWidth
                contentTv -> (referenceWidth*(referenceGeometry.categoryFraction+referenceGeometry.listFraction)).coerceAtLeast(208.dp)
                contextWide -> (playerMaxWidth * referenceGeometry.listFraction).coerceIn(160.dp, if (contextualGrid) 470.dp else 340.dp)
                else -> (playerMaxWidth * .23f).coerceIn(150.dp, 230.dp)
            }
            val rightInfo = !expandedGuide && infoPanelPosition == "right"
            val actualEntryName = currentChannel?.takeIf { mayPlaySelectedEntry }?.name.orEmpty()
            val infoTitle = if (contextLayout != null) {
                actualEntryName.ifBlank { contentKind.label }
            } else (currentChannel?.name ?: "HayPlayer") + " · " + modeLabel
            val infoSubtitle = if (mediaMode == "live") "Şimdi: " + (guide.currentProgram?.title ?: "Program bilgisi yok") + " • Sonra: " + (guide.nextProgram?.title ?: "Program bilgisi yok") else "Seçili içerik"
            val infoLogo = currentChannel?.let(::hayChannelLogoUrl).orEmpty()
            HayTvUiSection { // Player navigation and information
            if(referenceSingleHeader){
                if(referenceShellHeight>0.dp)HtmlModuleHeader(LocalTheme.current,"haytv",Modifier.align(Alignment.TopCenter).height(referenceShellHeight),onBack)
                ReferencePlayerHeader(
                    Modifier.align(Alignment.TopCenter).padding(top=referenceShellHeight).testTag("hayplayer_layout_${contextLayout?.key}"),
                    contextLayout?.label.orEmpty(),mediaMode,category,referenceModeHeight,
                    onMode={target->if(mediaMode!=target || target=="series"&&selectedSeries!=null)setMediaMode(target);browseChannelIndex=0;browseFocusSignal++},
                    onFavorites={target->setMediaMode(target);category=if(target=="live")"Favori TV" else "Favori Radyo";browseChannelIndex=0;browseFocusSignal++},
                    onSources={sourceCenterError="";sourceCenterVisible=true},
                    onAdd={sourceUrl="";sourceCenterError="";sourceCenterStartSection="Kaynak ekle";sourceCenterVisible=true},
                    onSearch={searchDialog=true},onSettings={settingsDialog=true}
                )
                if(actualEntryName.isNotEmpty())ReferencePlayerVideoTitle(
                    Modifier.align(Alignment.TopStart).padding(start=horizontal+when{referenceAtlas->atlasRailWidth+15.dp;htmlTheater->theaterCategoryWidth+15.dp;else->8.dp},top=referenceHeaderHeight+12.dp)
                        .widthIn(max=(referenceWidth-(if(referenceAtlas)atlasRailWidth else signatureListWidth)-(if(htmlTheater)theaterCategoryWidth else 0.dp)-28.dp).coerceAtLeast(100.dp))
                        .testTag("hayplayer_reference_video_title"),
                    actualEntryName,guide.currentProgram?.title.orEmpty(),contentKind.label
                )
            }else Row(Modifier.align(Alignment.TopCenter).fillMaxWidth()
                .then(if (contextLayout != null) Modifier.testTag("hayplayer_layout_${contextLayout.key}") else Modifier)
                .padding(horizontal = horizontal, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                if (!expandedGuide && !bottomInfo && !rightInfo) {
                    PlayerInfoCard(infoTitle, infoSubtitle, infoLogo, wide, infoPanelScale, infoCardWidth, infoCardHeight) { infoDialog = true }
                }
                if(contentFilm || contentSeries){
                    Column(Modifier.weight(1f).testTag("hayplayer_reference_vod_title"),verticalArrangement=Arrangement.spacedBy(3.dp)) {
                        Text(if(contentSeries)"HayalOS  ›  HayPlayer · Dizi" else "HayalOS  ›  HayPlayer · Film",color=playerAccent(),fontSize=11.sp,fontWeight=FontWeight.Bold)
                        Text(infoTitle,color=Color.White,fontSize=22.sp,fontWeight=FontWeight.Black,maxLines=1,overflow=TextOverflow.Ellipsis)
                        val entry=currentChannel?.takeIf{mayPlaySelectedEntry}
                        val metadata=listOfNotNull(entry?.seasonNumber?.let{"Sezon $it"},entry?.episodeNumber?.let{"Bölüm $it"},entry?.releaseYear?.takeIf{it.isNotBlank()},entry?.imdbRating?.takeIf{it.isNotBlank()&&it!="null"}?.let{"IMDb $it"},duration.takeIf{it>0L}?.let{timeLabel(it)}).joinToString("  ·  ")
                        if(metadata.isNotBlank())Text(metadata,color=playerAccent(),fontSize=11.sp,maxLines=1)
                    }
                    HayPlayerKey(Icons.Rounded.GridView,"Tür",keyHeight,description="İçerik türü seç"){adaptiveTray="modes"}
                } else if (expandedGuide) {
                    Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(2.dp)) {
                        Text(if (contextWide) "HAYPLAYER  /  " + contextLayout?.label.orEmpty().uppercase(Locale.ROOT) + "  •  " + contentKind.label.uppercase(Locale.ROOT) else if (approvedWide) "HAYPLAYER  /  " + approvedLayout?.title.orEmpty().uppercase(Locale.ROOT) else if (useCenter) "HAYPLAYER  /  CANLI MERKEZ" else "HAYPLAYER  /  CINEMA",color=playerAccent(),fontSize=11.sp,fontWeight=FontWeight.Bold,letterSpacing=1.sp)
                        Text(infoTitle,color=if (ivoryPanel) playerPanelInk() else Color.White,fontSize=14.sp,fontWeight=FontWeight.SemiBold,maxLines=1,overflow=TextOverflow.Ellipsis)
                    }
                } else if (!rightInfo) Spacer(Modifier.weight(1f))
                HayPlayerKey(Icons.Rounded.PlaylistAdd, if (compactControls) "" else "Kaynaklar", keyHeight, Modifier.focusRequester(topSourceFocusRequester), description = "Kaynaklar") { sourceCenterError = ""; sourceCenterVisible = true }
                if (mediaMode == "live" && !approvedWide && !contextWide) HayPlayerKey(Icons.Rounded.CalendarMonth, "EPG", keyHeight) { epgDialog = true }
                if (contextWide) {
                    HayPlayerKey(Icons.Rounded.Add, "Ekle", keyHeight, description = "Kaynak ekle") {
                        sourceUrl = ""; sourceCenterError = ""; sourceCenterStartSection = "Kaynak ekle"; sourceCenterVisible = true
                    }
                    HayPlayerKey(Icons.Rounded.Search, "Ara", keyHeight, description = "İçerik ara") { searchDialog = true }
                }
                HayPlayerKey(Icons.Rounded.Tune, if(compactControls)"" else "Ayarlar", keyHeight, description = "Player ayarları") { settingsDialog = true }
                if(!contextWide)HayPlayerKey(Icons.Rounded.Fullscreen, "", keyHeight, enabled=hasPlayableContent, description = "Tam ekran / kontrolleri gizle") { browseModeHold=false;controlsVisible = false }
                if (rightInfo) {
                    Spacer(Modifier.weight(1f))
                    PlayerInfoCard(infoTitle, infoSubtitle, infoLogo, wide, infoPanelScale, infoCardWidth, infoCardHeight) { infoDialog = true }
                }
            }
            if (expandedGuide && !referenceSingleHeader && !ivoryPanel && !novaPanel && !contentFilm && !contentSeries && !(contextWide && contextLayout == HayTvAdaptiveLayout.PRISM)) {
                PremiumPlayerRibbon(
                    Modifier.align(Alignment.TopCenter).padding(start = horizontal, end = horizontal, top = if(contextWide) contextRibbonTop else 64.dp),
                    mediaMode, category, emptyList(),
                    onMode = { target ->
                        if (mediaMode != target) setMediaMode(target)
                        else if (target == "series" && selectedSeries != null) {
                            selectedSeries = null; channels = allEntries.filter { it.kind == "series" }
                            channelIndex = 0; category = "Tümü"; player.pause()
                        }
                        browseChannelIndex = 0; browseFocusSignal++
                    },
                    onCategory = { target ->
                        category = target; browseChannelIndex = 0; browseFocusSignal++
                    },
                    onBrowse = { browseChannelIndex = selectedChannelPosition; adaptiveTray = "channels"; browseFocusSignal++ },
                    onFavoriteMode = if (contextWide) { target: String ->
                        if (mediaMode != target) setMediaMode(target)
                        category = if (target == "live") "Favori TV" else "Favori Radyo"
                        browseChannelIndex = 0; browseFocusSignal++
                    } else null,
                    categoryHeading = if (contextWide && !atlasNavigation && !contentTv && !signatureColumns && !contentFilm) when (contentKind) {
                        HayTvAdaptiveKind.TV -> "TV kategorileri"
                        HayTvAdaptiveKind.FILM -> "Film kategorileri"
                        HayTvAdaptiveKind.SERIES -> if (currentChannel?.kind == "episode") "Sezonlar" else "Dizi kategorileri"
                        HayTvAdaptiveKind.RADIO -> "Radyo kategorileri"
                    } else ""
                )
            }
            if(contentSeries && visibleCategoryItems.isNotEmpty()) {
                Row(Modifier.align(Alignment.TopStart).padding(start=horizontal,top=cinemaPanelTop)
                    .width((playerMaxWidth*.69f).coerceAtLeast(280.dp)).horizontalScroll(rememberScrollState()).focusGroup(),
                    verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(4.dp)){
                    Text("Dizi Kategorileri",color=playerAccent(),fontSize=11.sp,fontWeight=FontWeight.Bold)
                    visibleCategoryItems.forEach{item->key(item.filterKey){HayPlayerKey(null,item.title,26.dp,selected=category==item.filterKey,focusIdentity="ref_series_category_${item.filterKey}"){category=item.filterKey;browseChannelIndex=0;browseFocusSignal++}}}
                }
            }
            if (!contextWide) Text(if (mediaMode == "live") "● CANLI" else if (mediaMode == "radio") "♫ RADYO" else "▶ MEDYA",
                color = Color.White, fontSize = 9.sp, modifier = Modifier.align(if (rightInfo) Alignment.TopEnd else Alignment.TopStart)
                    .padding(start = horizontal, end = horizontal, top = if (ivoryPanel) cinemaPanelTop - 22.dp else if (novaPanel) frameTop + 5.dp else if (approvedWide) frameTop else if (expandedGuide) 154.dp else if (bottomInfo) 16.dp else 14.dp + infoCardHeight)
                    .clip(RoundedCornerShape(5.dp)).background(Color(0x99101C2A)).padding(horizontal = 6.dp, vertical = 2.dp))
            // Exactly one list owns the shared rail state and durable focus keys.
            // Classic and expanded chooser remain horizontal; the wide Cinema overlay uses a vertical list.
            }
            val prismPosterRail=contextWide&&contextLayout==HayTvAdaptiveLayout.PRISM
            val vodPosterRail = contextWide && contextRail == "bottom" && contentKind == HayTvAdaptiveKind.FILM
            val slimHeight=if(prismPosterRail)HayTvPrismGeometry.railHeight(playerMaxHeight.value).dp else if(vodPosterRail)74.dp else if(wide)39.dp else 36.dp
            val slimCardWidth=if(prismPosterRail)(playerMaxWidth*.115f).coerceIn(82.dp,175.dp) else if(vodPosterRail)78.dp else if(wide)72.dp else 62.dp
            val slimLogoHeight = if (vodPosterRail) 42.dp else if (wide) 20.dp else 17.dp
            val channelCard: @Composable (Int, IptvEntry, Boolean, Boolean) -> Unit = { absoluteIndex, entry, slim, vertical ->
                    val selected = entry.id == currentChannel?.id && entry.sourceId == currentChannel?.sourceId
                    var remoteFocused by remember(entry.sourceId, entry.id) { mutableStateOf(false) }
                    val itemBringIntoView = remember(entry.sourceId, entry.id) { BringIntoViewRequester() }
                    val durableId = "${entry.sourceId}|${entry.id}"
                    val durableKey = buildStableFocusKey("ch", entry.id, durableId)
                    val cardRequester = rememberHayalFocusRequester(
                        section = activeRailSection,
                        key = durableKey,
                        contentId = durableId,
                        index = absoluteIndex,
                        enabled = !playerControlsLocked,
                        isFocusedProvider = { remoteFocused }
                    )
                    val cardShape = RoundedCornerShape(if (vertical) 10.dp else 7.dp)
                    val panelInk = playerPanelInk()
                    val panelMuted = playerPanelMuted()
                    val panelFocus = if (approvedLayout == HayTvApprovedPlayerLayout.IVORY) Color(0xFF780D2C) else Color.White
                    val cardModifier = Modifier.focusRequester(cardRequester)
                        .then(if (absoluteIndex == browseChannelIndex) Modifier.focusRequester(channelEntryFocusRequester) else Modifier)
                        .bringIntoViewRequester(itemBringIntoView)
                        .onFocusChanged { state ->
                            remoteFocused = state.isFocused
                            if (state.isFocused) {
                                browseChannelIndex = absoluteIndex
                                HayalFocusHub.rememberItem(activeRailSection, durableKey, absoluteIndex, durableId)
                                scope.launch { delay(60); runCatching { itemBringIntoView.bringIntoView() } }
                            } else {
                                HayalFocusHub.reportFocusLost(activeRailSection, durableKey)
                            }
                        }
                        .then(if (vertical) Modifier.fillMaxWidth().height(when { referenceAtlas -> (playerMaxHeight*.056f).coerceIn(27.dp,38.dp); contentTv -> (playerMaxHeight*.075f).coerceIn(34.dp,48.dp); contextWide -> 48.dp; else -> 44.dp })
                              else Modifier.width(if (slim) slimCardWidth else channelCardWidth).fillMaxHeight())
                        .clip(cardShape)
                        .background(if (slim || vertical) hayPlayerGlassBrush(selected || remoteFocused) else hayPlayerKeyBrush(selected || remoteFocused))
                        .border(if (remoteFocused) 2.dp else if (selected) 1.8.dp else 1.dp,
                            if (remoteFocused) panelFocus else if (selected) playerAccent() else Color(0x8053677C), cardShape)
                        .clickable(enabled = !playerControlsLocked) { selectChannel(absoluteIndex) }
                        .testTag("hayplayer_channel_${entry.id}")
                        .padding(if (contextualGrid && vertical) 3.dp else if (vertical) 5.dp else if (slim) 1.dp else 2.dp)
                    val logo: @Composable () -> Unit = {
                        Box(Modifier.width(if (contextualGrid && vertical) 28.dp else if (vertical) 34.dp else if (slim && vodPosterRail) 48.dp else if (slim) slimLogoHeight * 1.6f else channelLogoSize * .85f)
                            .height(if (contextualGrid && vertical) 22.dp else if (vertical) 25.dp else if (slim) slimLogoHeight else channelLogoSize * .85f)
                            .clip(RoundedCornerShape(4.dp)).background(Color.White.copy(.08f)), contentAlignment = Alignment.Center) {
                            if (hayChannelLogoUrl(entry).isNotBlank()) AsyncImage(model = hayChannelLogoUrl(entry), contentDescription = entry.name, contentScale = if (entry.kind == "live") ContentScale.Fit else ContentScale.Crop, modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(7.dp)).padding(2.dp))
                            else Text(entry.name.trim().take(2).uppercase(Locale("tr", "TR")), color = panelInk, fontSize = if (wide) 13.sp else 10.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center, maxLines = 1)
                        }
                    }
                    if(prismPosterRail&&slim&&!vertical){
                        Box(cardModifier){
                            Box(Modifier.fillMaxSize().testTag("hayplayer_prism_card")){
                                if(hayChannelLogoUrl(entry).isNotBlank())AsyncImage(hayChannelLogoUrl(entry),entry.name,Modifier.fillMaxWidth(.82f).fillMaxHeight(.68f).align(Alignment.TopCenter).padding(3.dp),contentScale=if(entry.kind=="live")ContentScale.Fit else ContentScale.Crop)
                                else Text(entry.name.take(2).uppercase(Locale.ROOT),color=panelInk,fontSize=23.sp,fontWeight=FontWeight.Bold,modifier=Modifier.align(Alignment.Center))
                                Text(entry.name,color=Color.White,fontSize=11.sp,fontWeight=FontWeight.Bold,maxLines=1,overflow=TextOverflow.Ellipsis,
                                    modifier=Modifier.align(Alignment.BottomStart).fillMaxWidth().background(Color(0xD9120A1D)).padding(4.dp))
                            }
                        }
                    }else if (vertical) {
                        val entryIsFav = IptvVault.isFavorite(favorites, entry.id, entry.sourceId)
                        Row(cardModifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            val episodeNumber = if (contextLayout != null && entry.kind == "episode") entry.episodeNumber ?: HayTvAdaptivePolicy.episode("", entry.name) else null
                            val rowNumber = if (contextLayout != null && entry.kind in setOf("episode","series","movie")) episodeNumber?.toString().orEmpty() else "${absoluteIndex + 1}"
                            if (rowNumber.isNotEmpty() && !contextualGrid) Text(rowNumber, color = if (selected || remoteFocused) playerAccent() else panelMuted,
                                fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.widthIn(min = 18.dp),
                                textAlign = TextAlign.End, maxLines = 1)
                            logo()
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                Text(entry.name, color = panelInk, fontSize = 11.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(when {
                                    contextLayout != null && entry.kind == "episode" && "${entry.sourceId}|${entry.id}" in completedEntries -> "✓ Tamamlandı"
                                    selected -> "Seçili"
                                    else -> entry.group.ifBlank { modeLabel }
                                }, color = if (selected) playerAccent() else panelMuted, fontSize = 8.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            if (!contextualGrid || entryIsFav) Icon(
                                if (entryIsFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = if (entryIsFav) "Favori" else null,
                                tint = if (entryIsFav) Color(0xFFFF6B9E) else panelMuted.copy(alpha = 0.75f),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    } else {
                        Column(cardModifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                            logo()
                            Text(entry.name, color = panelInk, fontSize = if (slim) 8.sp else if (wide) 10.sp else 8.sp, lineHeight = if (slim) 9.sp else 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                        }
                    }
            }
            val selectInlineCategory: (String) -> Unit = { target ->
                category = target; browseChannelIndex = 0; browseFocusSignal++
            }
            val channelRail: @Composable (Boolean) -> Unit = { slim ->
                val railHeight = if (slim) slimHeight else channelStripHeight
                CompositionLocalProvider(LocalFocusSection provides channelRailSection) {
                    LazyRow(Modifier.fillMaxWidth().height(railHeight).focusRestorer().focusGroup().padding(vertical = if (slim) 1.dp else 3.dp),
                        state = channelRailState, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        itemsIndexed(visibleChannels, key = { _, entry -> "${entry.sourceId}|${entry.id}" }) { absoluteIndex, entry ->
                            channelCard(absoluteIndex, entry, slim, false)
                        }
                    }
                }
            }
            val channelRailVertical: @Composable (Modifier) -> Unit = { modifier ->
                CompositionLocalProvider(LocalFocusSection provides channelRailSection) {
                    LazyColumn(modifier.focusRestorer().focusGroup(), state = channelRailState,
                        verticalArrangement = Arrangement.spacedBy(if(referenceAtlas)3.dp else 5.dp)) {
                        itemsIndexed(visibleChannels, key = { _, entry -> "${entry.sourceId}|${entry.id}" }) { absoluteIndex, entry ->
                            channelCard(absoluteIndex, entry, false, true)
                        }
                    }
                }
            }
            HayTvUiSection { // Player catalog and guide
            if (contextWide) {
                val shape = RoundedCornerShape(14.dp)
                val panelWidth = cinemaPanelWidth
                val panelShell = Modifier.clip(shape).background(hayPlayerPanelBrush())
                    .border(1.dp, playerAccent().copy(alpha = .65f), shape).padding(8.dp)
                val listSide = if (contextRail == "left") Alignment.TopStart else Alignment.TopEnd
                if(htmlTheater)Column(Modifier.align(Alignment.TopStart).padding(start=horizontal,top=cinemaPanelTop)
                    .width(theaterCategoryWidth).height(cinemaPanelHeight).then(panelShell).verticalScroll(rememberScrollState()).focusGroup()
                    .testTag("hayplayer_html_theater_categories"),verticalArrangement=Arrangement.spacedBy(4.dp)){
                    Text("KATEGORİLER",color=playerAccent(),fontSize=11.sp,fontWeight=FontWeight.Bold)
                    visibleCategoryItems.forEach{item->key(item.filterKey){
                        HayPlayerKey(null,item.title,30.dp,Modifier.fillMaxWidth().testTag("hayplayer_inline_category_${item.filterKey}"),selected=category==item.filterKey,focusIdentity="theater_category_${item.filterKey}"){selectInlineCategory(item.filterKey)}
                    }}
                }
                if (contextRail != "bottom") {
                    Column(Modifier.align(listSide).testTag("hayplayer_context_${contextLayout?.key}_rail")
                        .padding(start = if (contextRail == "left") horizontal else 0.dp, end = if(signatureColumns) horizontal+signatureInfoWidth+6.dp else if (contextRail == "right") horizontal else 0.dp, top = cinemaPanelTop)
                        .width(panelWidth).height(cinemaPanelHeight).then(panelShell),
                        verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        val heading = when (contentKind) {
                            HayTvAdaptiveKind.TV -> "KANALLAR"
                            HayTvAdaptiveKind.FILM -> "FİLMLER"
                            HayTvAdaptiveKind.SERIES -> if (currentChannel?.kind == "episode") "SEZON / BÖLÜM" else "DİZİLER"
                            HayTvAdaptiveKind.RADIO -> "İSTASYONLAR"
                        }
                        Text("$heading · ${visibleChannels.size}", color = playerAccent(), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        if(atlasNavigation || signatureColumns){
                            HayPlayerKey(Icons.Rounded.Search,"Kanal ara",26.dp,Modifier.fillMaxWidth(),description="Kanal ara",focusIdentity="atlas_channel_search"){searchDialog=true}
                        }
                        if(!contentTv && !htmlTheater && !(contentKind == HayTvAdaptiveKind.SERIES && currentChannel?.kind == "episode")) {
                            ReferenceInlineCategories(visibleCategoryItems,category,if(signatureColumns)"signature" else if(atlasNavigation)"atlas" else "side",selectInlineCategory)
                        }
                        if (contentKind == HayTvAdaptiveKind.SERIES && currentChannel?.kind == "episode") {
                            selectedSeries?.name?.let { Text(it, color = playerPanelInk(), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                            val seasonGroups = remember(channels, visibleCategoryItems) {
                                channels.filter { it.kind == "episode" && (it.seasonNumber ?: HayTvAdaptivePolicy.season(it.group, it.name)) != null }
                                    .map { it.group }.toSet()
                            }
                            val seasons = visibleCategoryItems.filter { it.filterKey in seasonGroups }
                            if (seasons.isNotEmpty()) Row(Modifier.fillMaxWidth().testTag("hayplayer_context_series_seasons")
                                .horizontalScroll(rememberScrollState()).focusGroup(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                HayPlayerKey(null, "Tümü", 28.dp, selected = category == "Tümü") { category = "Tümü"; browseChannelIndex = 0; browseFocusSignal++ }
                                seasons.forEach { item -> key(item.filterKey) {
                                    HayPlayerKey(null, item.title, 28.dp, selected = category == item.filterKey,
                                        focusIdentity = "adaptive_season_${item.filterKey}") { category = item.filterKey; browseChannelIndex = 0; browseFocusSignal++ }
                                } }
                            }
                        }
                        if(contentTv) {
                            Row(Modifier.weight(1f).fillMaxWidth().testTag("hayplayer_content_tv_separate_categories"),horizontalArrangement=Arrangement.spacedBy(6.dp)){
                                Column(Modifier.width((referenceWidth*referenceGeometry.categoryFraction).coerceIn(62.dp,105.dp)).fillMaxHeight().testTag("hayplayer_inline_categories_content_tv").verticalScroll(rememberScrollState()).focusGroup(),verticalArrangement=Arrangement.spacedBy(3.dp)){
                                    visibleCategoryItems.forEach{item -> key(item.filterKey){
                                        HayPlayerKey(null,item.title,30.dp,Modifier.fillMaxWidth().testTag("hayplayer_inline_category_${item.filterKey}"),selected=category==item.filterKey,focusIdentity="content_tv_category_${item.filterKey}"){selectInlineCategory(item.filterKey)}
                                    }}
                                }
                                if(visibleChannels.isEmpty())Text(if(loading)"Yükleniyor…" else "İçerik yok",Modifier.weight(1f),color=playerPanelMuted(),fontSize=11.sp)
                                else channelRailVertical(Modifier.weight(1f).fillMaxHeight())
                            }
                        } else if (visibleChannels.isEmpty()) Text(if (loading) "İçerikler yükleniyor…" else "Bu kategoride içerik yok.", color = playerPanelMuted(), fontSize = 11.sp)
                        else if (contextualGrid && gridState != null) CompositionLocalProvider(LocalFocusSection provides activeRailSection) {
                            LazyVerticalGrid(GridCells.Fixed(2), Modifier.weight(1f).fillMaxWidth().testTag("hayplayer_context_signature_grid").focusRestorer().focusGroup(),
                                state = gridState, horizontalArrangement = Arrangement.spacedBy(5.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                itemsIndexed(visibleChannels, key = { _, entry -> "${entry.sourceId}|${entry.id}" }) { index, entry ->
                                    channelCard(index, entry, false, true)
                                }
                            }
                        } else channelRailVertical(Modifier.weight(1f).fillMaxWidth())
                    }
                }
                if (contextRail == "bottom" && contextLayout == HayTvAdaptiveLayout.PRISM && !htmlPrism) {
                    Column(Modifier.align(Alignment.TopEnd).testTag("hayplayer_context_prism_modes").padding(top = cinemaPanelTop, end = horizontal)
                        .width((playerMaxWidth*.135f).coerceIn(120.dp,210.dp)).heightIn(max = prismModeHeight).then(panelShell).verticalScroll(rememberScrollState()).focusGroup(),
                        verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("İÇERİK TÜRÜ", color = playerAccent(), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        listOf("TV" to "live", "Film" to "movie", "Dizi" to "series", "Radyo" to "radio", "Favori TV" to "live", "Favori Radyo" to "radio").forEach { (label, target) ->
                            HayPlayerKey(null, label, 29.dp, Modifier.fillMaxWidth(), selected = label == modeLabel,
                                focusIdentity = "prism_mode_$label") {
                                if (mediaMode != target || target == "series" && selectedSeries != null) setMediaMode(target)
                                if (label.startsWith("Favori")) category = label
                                browseChannelIndex = 0; browseFocusSignal++
                            }
                        }
                        // Categories are inline directly above the Prism channel carousel.
                    }
                }
                val infoSide = when{
                    atlasNavigation||contentFilm -> Alignment.BottomEnd
                    htmlTheater||htmlPrism -> Alignment.BottomEnd
                    htmlRight -> Alignment.BottomStart
                    contentSeries -> Alignment.BottomStart
                    signatureColumns||contentTv||contextRail=="left" -> Alignment.TopEnd
                    else -> Alignment.TopStart
                }
                val metadataEntry = currentChannel?.takeIf { mayPlaySelectedEntry }
                val watchedMetadata = if (favoriteProfile == HayalProfile.MAIN && contentKind == HayTvAdaptiveKind.FILM)
                    remember(entryPlaybackKey) { HayTvWatchHistory.read(context) } else emptyList()
                val continueFilms = remember(watchedMetadata, allEntries, lockedChannelKeys) {
                    watchedMetadata.asSequence().filter { it.kind == "movie" && it.durationMs > 0L && it.positionMs in 1L until it.durationMs }
                        .mapNotNull { watched -> allEntries.firstOrNull { it.kind == "movie" && it.sourceId == watched.sourceId && it.id == watched.itemId && !isEntryLocked(it) }?.let { it to watched } }
                        .take(3).toList()
                }
                Column(Modifier.align(infoSide).testTag("hayplayer_context_${contentKind.name.lowercase()}_info")
                    .padding(start = if (infoSide == Alignment.TopStart || infoSide==Alignment.BottomStart) horizontal+if(htmlTheater)theaterCategoryWidth+6.dp else 0.dp else 0.dp, end = if (infoSide == Alignment.TopEnd || infoSide==Alignment.BottomEnd) horizontal+if(htmlTheater)signatureListWidth+8.dp else 0.dp else 0.dp, top = if(infoSide==Alignment.BottomStart||infoSide==Alignment.BottomEnd) 0.dp else cinemaPanelTop, bottom=if(infoSide==Alignment.BottomStart||infoSide==Alignment.BottomEnd)cinemaPanelBottom else 0.dp)
                    .width(if(signatureColumns)signatureInfoWidth else (playerMaxWidth * referenceGeometry.infoFraction).coerceIn(150.dp, 320.dp)).heightIn(max = cinemaPanelHeight).then(panelShell)
                    .verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    val compactGuide = contentKind==HayTvAdaptiveKind.TV && !signatureColumns
                    if(!compactGuide){
                        Text(contentKind.label.uppercase(Locale.ROOT), color = playerAccent(), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = .8.sp)
                        Text(metadataEntry?.name ?: "İçerik seçilmedi", color = playerPanelInk(), fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                    when (contentKind) {
                        HayTvAdaptiveKind.TV -> {
                            if(compactGuide){
                                ReferenceCompactLiveGuide(metadataEntry?.name.orEmpty(),guide.currentProgram,guide.nextProgram,guide.guideNow,
                                    archiveSelection?.second.orEmpty(),mayPlaySelectedEntry){epgDialog=true}
                            } else {
                            if(signatureColumns){
                                Text("PROGRAM REHBERİ",Modifier.testTag("hayplayer_signature_epg_column"),color=playerAccent(),fontSize=11.sp,fontWeight=FontWeight.Bold)
                                guide.channelPrograms.filter { mayPlaySelectedEntry && it.endMillis>guide.guideNow }.take(6).forEach { program ->
                                    val active=program.startMillis<=guide.guideNow&&program.endMillis>guide.guideNow
                                    Row(Modifier.fillMaxWidth().background(if(active) playerAccent().copy(alpha=.16f) else Color.Transparent,RoundedCornerShape(5.dp)).padding(4.dp),horizontalArrangement=Arrangement.spacedBy(5.dp)){
                                        Text(SimpleDateFormat("HH:mm",Locale.getDefault()).format(Date(program.startMillis)),color=playerAccent(),fontSize=10.sp)
                                        Text(program.title,Modifier.weight(1f),color=playerPanelInk(),fontSize=11.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
                                    }
                                }
                            }
                            val showProgram = mayPlaySelectedEntry
                            if (archiveSelection != null) Text("Arşiv • " + archiveSelection?.second.orEmpty(), color = playerPanelMuted(), fontSize = 11.sp)
                            else if (showProgram) Text("CANLI", color = playerAccent(), fontSize = 10.sp)
                            if (showProgram) listOf("ŞİMDİ" to guide.currentProgram, "SONRA" to guide.nextProgram).forEach { (label, program) ->
                                Text(label, color = playerAccent(), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Text(program?.title ?: "Program bilgisi yok", color = playerPanelInk(), fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                program?.let {
                                    Text(SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(it.startMillis)) + " – " + SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(it.endMillis)),
                                        color = playerPanelMuted(), fontSize = 10.sp)
                                    if (label == "ŞİMDİ") LinearProgressIndicator(progress = { ((guide.guideNow - it.startMillis).toDouble() / (it.endMillis - it.startMillis).coerceAtLeast(1L)).toFloat().coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(4.dp), color = playerAccent())
                                }
                            }
                            HayPlayerKey(Icons.Rounded.CalendarMonth, "Yayın akışı", 30.dp, Modifier.fillMaxWidth().testTag("hayplayer_context_tv_epg"), enabled = mayPlaySelectedEntry) { epgDialog = true }
                            }
                        }
                        HayTvAdaptiveKind.FILM, HayTvAdaptiveKind.SERIES -> {
                            metadataEntry?.let { entry ->
                                val season = entry.seasonNumber ?: HayTvAdaptivePolicy.season(entry.group, entry.name)
                                val episode = entry.episodeNumber ?: HayTvAdaptivePolicy.episode("", entry.name)
                                val episodeLabel = if (entry.kind == "episode") listOfNotNull(season?.let { "Sezon $it" }, episode?.let { "Bölüm $it" }).joinToString(" · ") else ""
                                val video = player.videoFormat?.height?.takeIf { it > 0 && player.currentMediaItem?.mediaId == entryPlaybackKey }?.let { "${it}p" }.orEmpty()
                                val tags = listOf(episodeLabel, entry.releaseYear, entry.genre.ifBlank { entry.group }, video,
                                    entry.imdbRating.takeIf { it.isNotBlank() && it != "null" }?.let { "IMDb $it" }.orEmpty()).filter { it.isNotBlank() }
                                if (tags.isNotEmpty()) Text(tags.joinToString(" · "), color = playerAccent(), fontSize = 10.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                if (entry.description.isNotBlank()) Text(entry.description, color = playerPanelMuted(), fontSize = 11.sp, maxLines = 4, overflow = TextOverflow.Ellipsis)
                                if (entry.kind == "episode" && entry.seriesId.isNotBlank()) {
                                    val episodes = channels.filter { it.kind == "episode" && it.sourceId == entry.sourceId && it.seriesId == entry.seriesId }
                                    val nextIndex = HayTvAdaptivePolicy.nextEpisodeIndex(episodes.indexOfFirst { it.id == entry.id }, episodes.size)
                                    nextIndex?.let { index ->
                                        val next = episodes[index]
                                        Text("Sonraki: ${next.name}",Modifier.fillMaxWidth().testTag("hayplayer_context_series_next"),color=playerPanelMuted(),fontSize=11.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
                                    }
                                    if (selectedSeries != null) HayPlayerKey(Icons.Rounded.Theaters, "Dizi kataloğu", 30.dp, Modifier.fillMaxWidth()) { setMediaMode("series"); adaptiveTray = "channels" }
                                }
                            }
                            if (continueFilms.isNotEmpty()) {
                                Text("İZLEMEYE DEVAM", modifier = Modifier.testTag("hayplayer_context_film_continue"), color = playerAccent(), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                continueFilms.forEach { (entry, watched) ->
                                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                        if (hayChannelLogoUrl(entry).isNotBlank()) AsyncImage(model = hayChannelLogoUrl(entry), contentDescription = null,
                                            contentScale = ContentScale.Crop, modifier = Modifier.width(36.dp).height(43.dp).clip(RoundedCornerShape(5.dp)))
                                        Column(Modifier.weight(1f)) {
                                            HayPlayerKey(Icons.Rounded.PlayArrow, entry.name, 30.dp, Modifier.fillMaxWidth(), description = "İzlemeye devam: ${entry.name}") { openEntry(entry) }
                                            LinearProgressIndicator(progress = { (watched.positionMs.toFloat() / watched.durationMs).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(3.dp), color = playerAccent())
                                        }
                                    }
                                }
                            }
                            HayPlayerKey(Icons.Rounded.Info, "İçerik bilgisi", 30.dp, Modifier.fillMaxWidth(), enabled = metadataEntry != null) { infoDialog = true }
                        }
                        HayTvAdaptiveKind.RADIO -> {
                            if (radioNowPlaying.isNotBlank()) Text(radioNowPlaying, color = playerPanelMuted(), fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text("Canlı radyo için istasyon seçin; geri sarma yalnızca desteklenen video yayınlarında kullanılır.", color = playerPanelMuted(), fontSize = 10.sp)
                        }
                    }
                }
                LaunchedEffect(browseFocusSignal, activeRailSection, visibleChannels.isEmpty()) {
                    if (browseFocusSignal > 0 && visibleChannels.isNotEmpty()) {
                        ensureRailItemVisible(browseChannelIndex.coerceIn(0, visibleChannels.lastIndex))
                        withFrameNanos { }
                        runCatching { channelEntryFocusRequester.requestFocus() }
                    }
                }
            } else if (expandedGuide) {
                val shape = RoundedCornerShape(13.dp)
                val panelModifier = Modifier.width(cinemaPanelWidth).height(cinemaPanelHeight)
                    .clip(shape).background(hayPlayerPanelBrush())
                    .border(1.dp, playerAccent().copy(alpha = .48f), shape).padding(7.dp)
                if (novaPanel || ivoryPanel) {
                    val side = if (novaPanel) Alignment.TopEnd else Alignment.TopStart
                    Column(Modifier.align(side).testTag(if (novaPanel) "hayplayer_nova_channels" else "hayplayer_ivory_channels")
                        .padding(start = if (ivoryPanel) horizontal else 0.dp,
                        end = if (novaPanel) horizontal else 0.dp, top = cinemaPanelTop).then(panelModifier),
                        verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        if (novaPanel) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                HayPlayerKey(Icons.Rounded.ExpandMore, modeLabel, 30.dp, Modifier.weight(1f),
                                    focusIdentity = "nova_modes") { adaptiveTray = "modes" }
                                HayPlayerKey(Icons.Rounded.Search, "", 30.dp, description = "Kanal ara",
                                    focusIdentity = "nova_search") { searchDialog = true }
                            }
                            ReferenceInlineCategories(visibleCategoryItems,category,"nova",selectInlineCategory)
                        }
                        if (ivoryPanel) {
                            Text("KATEGORİLER", color = playerAccent(), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            listOf(listOf("live" to "TV", "movie" to "Film"), listOf("series" to "Dizi", "radio" to "Radyo")).forEach { pair ->
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    pair.forEach { (target, label) ->
                                        HayPlayerKey(null, label, 30.dp, Modifier.weight(1f), selected = mediaMode == target,
                                            focusIdentity = "ivory_mode_$target") {
                                            if (mediaMode != target) setMediaMode(target)
                                            else if (target == "series" && selectedSeries != null) {
                                                selectedSeries = null; channels = allEntries.filter { it.kind == "series" }
                                                channelIndex = 0; category = "Tümü"; player.pause()
                                            }
                                            browseChannelIndex = 0; browseFocusSignal++
                                        }
                                    }
                                }
                            }
                            ReferenceInlineCategories(visibleCategoryItems,category,"ivory",selectInlineCategory)
                        }
                        Text("$modeLabel · ${visibleChannels.size} içerik", color = playerAccent(), fontSize = 11.sp, fontWeight = FontWeight.Bold,
                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (visibleChannels.isEmpty()) {
                            Text(if (loading) "İçerikler yükleniyor…" else "Bu kategoride içerik yok.", color = playerPanelMuted(), fontSize = 11.sp)
                        } else channelRailVertical(Modifier.weight(1f).fillMaxWidth())
                    }
                } else if (mosaicPanel) {
                    Column(Modifier.align(Alignment.TopEnd).testTag("hayplayer_mosaic_actions")
                        .padding(end = horizontal, top = cinemaPanelTop).then(panelModifier)
                        .verticalScroll(rememberScrollState()).focusGroup(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("YAYIN ARAÇLARI", color = playerAccent(), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        HayPlayerKey(Icons.Rounded.FiberManualRecord, if (recordingActive) "Kayıt" else "Kaydet", 36.dp, Modifier.fillMaxWidth(),
                            enabled = canRecord && entryPlaybackKey !in lockedChannelKeys && mayPlaySelectedEntry && !recordingActive,
                            focusIdentity = "mosaic_record") {
                            recordPlanMode = "Hızlı"; scheduleRights = false; recordTargetMode = "Cihaz"; recordTargetUri = ""; recordPlanDialog = true
                        }
                        HayPlayerKey(Icons.Rounded.CalendarMonth, "Yayın akışı", 36.dp, Modifier.fillMaxWidth(),
                            enabled = mediaMode == "live", focusIdentity = "mosaic_epg") { epgDialog = true }
                        HayPlayerKey(Icons.Rounded.PictureInPictureAlt, "Mini ekran", 36.dp, Modifier.fillMaxWidth(),
                            enabled = visiblePlaybackUrl.isNotBlank(), focusIdentity = "mosaic_pip") { dispatchRemoteAction("pip") }
                        HayPlayerKey(Icons.Rounded.HighQuality, "Kalite", 36.dp, Modifier.fillMaxWidth(),
                            enabled = visiblePlaybackUrl.isNotBlank(), focusIdentity = "mosaic_quality") { openTrackPicker(C.TRACK_TYPE_VIDEO, "Görüntü kalitesi") }
                        guide.currentProgram?.let { program ->
                            Text("ŞİMDİ", color = playerAccent(), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text(program.title, color = playerPanelInk(), fontSize = 11.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                    }
                } else if (useCenter) {
                    Column(Modifier.align(Alignment.TopStart).padding(start = horizontal, top = cinemaPanelTop)
                        .width(130.dp).height(cinemaPanelHeight).clip(shape).background(hayPlayerPanelBrush())
                        .verticalScroll(rememberScrollState()).padding(6.dp).focusGroup(),
                        verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        HayPlayerKey(Icons.Rounded.GridView, "İçerik", 32.dp, Modifier.fillMaxWidth()) {
                            browseChannelIndex = selectedChannelPosition
                            adaptiveTray = "channels"
                            browseFocusSignal++
                        }
                        HayPlayerKey(Icons.Rounded.Search, "Ara", 32.dp, Modifier.fillMaxWidth()) { searchDialog = true }
                        HayPlayerKey(Icons.Rounded.Settings, "Araçlar", 32.dp, Modifier.fillMaxWidth()) { adaptiveToolsTab = 0; toolsDrawer = true }
                        HayPlayerKey(Icons.Rounded.PlaylistAdd, "Kaynaklar", 32.dp, Modifier.fillMaxWidth()) { dispatchRemoteAction("sources") }
                        HayPlayerKey(Icons.Rounded.Fullscreen, "Tam ekran", 32.dp, Modifier.fillMaxWidth()) { controlsVisible = false }
                    }
                } else Column(Modifier.align(Alignment.TopStart).padding(start = horizontal, top = cinemaPanelTop).then(panelModifier),
                    verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("$modeLabel · ${visibleChannels.size} içerik", color = playerAccent(), fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    ReferenceInlineCategories(visibleCategoryItems,category,"side",selectInlineCategory)
                    if (visibleChannels.isEmpty()) {
                        Text(if (loading) "İçerikler yükleniyor…" else "Bu kategoride içerik yok.", color = HayTextMuted, fontSize = 11.sp)
                    } else {
                        channelRailVertical(Modifier.weight(1f).fillMaxWidth())
                    }
                }
                if (mediaMode == "live" && !novaPanel && !mosaicPanel) {
                    Column(Modifier.align(Alignment.TopEnd).then(if (ivoryPanel) Modifier.testTag("hayplayer_ivory_epg") else Modifier)
                        .padding(end = horizontal, top = cinemaPanelTop).then(panelModifier),
                        verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("YAYIN AKIŞI", color = playerAccent(), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = .8.sp)
                        if (guide.currentProgram == null && guide.nextProgram == null) {
                            Text(if (epgLoading) "Program rehberi yükleniyor…" else "Program bilgisi bulunamadı.", color = playerPanelMuted(), fontSize = 11.sp)
                        }
                        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            guide.currentProgram?.let { program ->
                                Text("ŞİMDİ", color = if (ivoryPanel) playerAccent() else Color(0xFF75DDBA), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                Text(program.title, color = playerPanelInk(), fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text(SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(program.startMillis)) + " – " + SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(program.endMillis)), color = playerPanelMuted(), fontSize = 10.sp)
                                val progress = ((guide.guideNow - program.startMillis).toDouble() / (program.endMillis - program.startMillis).coerceAtLeast(1L)).toFloat().coerceIn(0f, 1f)
                                LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(3.dp), color = playerAccent())
                            }
                            guide.nextProgram?.let { program ->
                                Divider(color = Color.White.copy(.12f))
                                Text("SONRA · " + SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(program.startMillis)), color = playerAccent(), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                Text(program.title, color = playerPanelInk(), fontSize = 11.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        if (!ivoryPanel && canRecord && entryPlaybackKey !in lockedChannelKeys && mayPlaySelectedEntry) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                HayPlayerKey(Icons.Rounded.CalendarMonth, "Akış", 28.dp, Modifier.weight(1f), focusIdentity = "cinema_epg") { epgDialog = true }
                                HayPlayerKey(Icons.Rounded.FiberManualRecord, "Kaydet", 28.dp, Modifier.weight(1f), selected = recordingActive, focusIdentity = "cinema_record") {
                                    recordPlanMode = "Hızlı"; scheduleRights = false; recordTargetMode = "Cihaz"; recordTargetUri = ""; recordPlanDialog = true
                                }
                            }
                        } else if (!ivoryPanel) {
                            HayPlayerKey(Icons.Rounded.CalendarMonth, "Tüm yayın akışı", 28.dp, Modifier.fillMaxWidth(), focusIdentity = "cinema_epg") { epgDialog = true }
                        }
                    }
                }
                LaunchedEffect(browseFocusSignal, channelRailSection, visibleChannels.isEmpty()) {
                    if (browseFocusSignal > 0 && visibleChannels.isNotEmpty()) {
                        val index = browseChannelIndex.coerceIn(0, visibleChannels.lastIndex)
                        if (channelRailState.layoutInfo.visibleItemsInfo.none { it.index == index }) channelRailState.scrollToItem(index)
                        withFrameNanos { }
                        runCatching { channelEntryFocusRequester.requestFocus() }
                    }
                }
            }
            }
            HayTvUiSection { // Player transport
            if (ivoryPanel) {
                Row(Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                    .padding(start = horizontal + frameSideWidth + 8.dp, end = horizontal + frameSideWidth + 8.dp, bottom = 16.dp)
                    .clip(RoundedCornerShape(10.dp)).background(hayPlayerPanelBrush())
                    .border(1.dp, playerAccent().copy(alpha = .45f), RoundedCornerShape(10.dp)).padding(7.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text(guide.currentProgram?.title ?: currentChannel?.name ?: "İçerik seçilmedi",
                            color = playerPanelInk(), fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(if (mediaMode == "live") currentChannel?.name.orEmpty() else modeLabel,
                            color = playerPanelMuted(), fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    if (mediaMode == "live") HayPlayerKey(Icons.Rounded.CalendarMonth, "EPG", 34.dp,
                        focusIdentity = "ivory_bottom_epg") { epgDialog = true }
                    HayPlayerKey(Icons.Rounded.FiberManualRecord, "Kayıtlar", 34.dp,
                        focusIdentity = "ivory_recordings") { recordingsDialog = true }
                }
            }
            if (adaptiveTray == "none") {
                val nowNextStrip: @Composable (Boolean) -> Unit = { nova ->
                        Row(Modifier.fillMaxWidth().testTag(if (nova) "hayplayer_nova_epg" else "hayplayer_mosaic_epg").clip(RoundedCornerShape(10.dp)).background(hayPlayerPanelBrush())
                            .border(1.dp, playerAccent().copy(alpha = .45f), RoundedCornerShape(10.dp)).padding(7.dp),
                            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Column(Modifier.weight(1f)) {
                                Text("ŞİMDİ" + (guide.currentProgram?.let { " · " + SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(it.startMillis)) } ?: ""),
                                    color = playerAccent(), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                Text(guide.currentProgram?.title ?: "Program bilgisi yok", color = playerPanelInk(), maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 12.sp)
                                guide.currentProgram?.let { p ->
                                    val progress = ((guide.guideNow - p.startMillis).toDouble() / (p.endMillis - p.startMillis).coerceAtLeast(1L)).toFloat().coerceIn(0f, 1f)
                                    LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(3.dp), color = playerAccent())
                                }
                            }
                            Column(Modifier.weight(1f)) {
                                Text("SONRA" + (guide.nextProgram?.let { " · " + SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(it.startMillis)) } ?: ""),
                                    color = playerAccent(), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                Text(guide.nextProgram?.title ?: "Program bilgisi yok", color = playerPanelInk(), maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 12.sp)
                            }
                            if (nova) HayPlayerKey(Icons.Rounded.CalendarMonth, "EPG", 34.dp, focusIdentity = "nova_bottom_epg") { epgDialog = true }
                            else HayPlayerKey(Icons.Rounded.Info, "Program bilgisi", 34.dp, focusIdentity = "mosaic_program_info") { infoDialog = true }
                            if (nova) HayPlayerKey(Icons.Rounded.FiberManualRecord, "Kaydet", 34.dp,
                                enabled = canRecord && mayPlaySelectedEntry && entryPlaybackKey !in lockedChannelKeys && !recordingActive,
                                focusIdentity = "nova_bottom_record") {
                                recordPlanMode = "Hızlı"; scheduleRights = false; recordTargetMode = "Cihaz"; recordTargetUri = ""; recordPlanDialog = true
                            }
                        }
                    }
                Column(Modifier.align(if (ivoryPanel) Alignment.TopCenter else Alignment.BottomCenter).fillMaxWidth()
                    .then(if (ivoryPanel) Modifier.testTag("hayplayer_ivory_top_controls") else Modifier)
                    .padding(start = horizontal, end = horizontal, top = if (ivoryPanel) 64.dp else 10.dp, bottom = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    if (mosaicPanel && mediaMode == "live") nowNextStrip(false)
                    if (bottomInfo) {
                        PlayerInfoCard(infoTitle, infoSubtitle, infoLogo, wide, infoPanelScale, infoCardWidth, infoCardHeight) { infoDialog = true }
                    }
                    if (!cinemaLayout && !playerControlsLocked) {
                        if(contentFilm) Box(Modifier.fillMaxWidth().testTag("hayplayer_content_film_categories")) {
                            ReferenceInlineCategories(visibleCategoryItems,category,"film",selectInlineCategory)
                        } else ReferenceInlineCategories(visibleCategoryItems,category,if(contextWide && contextLayout==HayTvAdaptiveLayout.PRISM) "prism" else if(mosaicPanel) "mosaic" else "bottom",selectInlineCategory)
                    }
                    if (!cinemaLayout && !playerControlsLocked && visibleChannels.isEmpty()) {
                        Text(if(loading) "İçerikler yükleniyor…" else "Bu kategoride içerik yok.", color=playerPanelMuted(),fontSize=11.sp,modifier=Modifier.padding(horizontal=6.dp))
                    }
                    if (!cinemaLayout && !playerControlsLocked && visibleChannels.isNotEmpty()) {
                        Box(Modifier.fillMaxWidth().then(if (contextWide) Modifier.testTag("hayplayer_context_${contextLayout?.key}_rail") else if (mosaicPanel) Modifier.testTag("hayplayer_mosaic_carousel") else Modifier)
                            .clip(RoundedCornerShape(8.dp)).background(hayPlayerGlassBrush())
                            .border(1.dp, Color(0x557E94A8), RoundedCornerShape(8.dp)).padding(horizontal = 4.dp, vertical = 2.dp)) {
                            channelRail(true)
                        }
                    }
                    if(contextWide&&contentKind==HayTvAdaptiveKind.TV){
                        val supportsMultiview=allEntries.asSequence().filter{it.kind=="live"&&!hayIsRadioEntry(it)&&it.streamUrl.isNotBlank()&&!isEntryLocked(it)}.take(2).count()>=2
                        val transportActions=listOf(
                            ReferencePlayerAction(Icons.Rounded.SkipPrevious,"Önceki"){stepChannel(-1)},
                            ReferencePlayerAction(if(isPlaying)Icons.Rounded.Pause else Icons.Rounded.PlayArrow,if(isPlaying)"Duraklat" else "Oynat",selected=true){togglePlayback()},
                            ReferencePlayerAction(Icons.Rounded.SkipNext,"Sonraki"){stepChannel(1)}
                        )
                        val utilityActions=listOf(
                            ReferencePlayerAction(Icons.Rounded.FiberManualRecord,"Kaydet",enabled=canRecord&&!recordingActive&&mayPlaySelectedEntry&&entryPlaybackKey !in lockedChannelKeys){recordPlanMode="Hızlı";scheduleRights=false;recordTargetMode="Cihaz";recordTargetUri="";recordPlanDialog=true},
                            ReferencePlayerAction(Icons.Rounded.Star,"Favori",selected=currentChannel?.let{IptvVault.isFavorite(favorites,it.id,it.sourceId)}==true){dispatchRemoteAction("favorite_toggle")},
                            ReferencePlayerAction(Icons.Rounded.PictureInPictureAlt,"PiP"){dispatchRemoteAction("pip")},
                            ReferencePlayerAction(Icons.Rounded.GridView,"Çoklu",enabled=supportsMultiview){resumeAfterMultiView=activePlayerIsPlaying();pauseActivePlayer();multiViewDialog=true}
                        )
                        val displayActions=listOf(
                            ReferencePlayerAction(Icons.Rounded.Tv,"Oran"){cycleAspectMode()},
                            ReferencePlayerAction(Icons.Rounded.Speed,"Hız"){dispatchRemoteAction("speed")},
                            ReferencePlayerAction(Icons.Rounded.HighQuality,"Kalite"){openTrackPicker(C.TRACK_TYPE_VIDEO,"Görüntü kalitesi")},
                            ReferencePlayerAction(Icons.Rounded.Audiotrack,"Ses"){openTrackPicker(C.TRACK_TYPE_AUDIO,"Ses dili")},
                            ReferencePlayerAction(Icons.Rounded.ClosedCaption,"Altyazı"){openTrackPicker(C.TRACK_TYPE_TEXT,"Altyazı")},
                            ReferencePlayerAction(if(muted)Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,"Sessiz",selected=muted){toggleMute()},
                            ReferencePlayerAction(Icons.Rounded.CalendarMonth,"EPG"){epgDialog=true},
                            ReferencePlayerAction(Icons.Rounded.Settings,"Araçlar"){adaptiveToolsTab=0;toolsDrawer=true;libraryDialog=false;epgDialog=false}
                        )
                        val timeShiftAction=if(canLocalTimeshift||localTimeshiftEnabled)listOf(ReferencePlayerAction(Icons.Rounded.History,"Zaman",selected=localTimeshiftEnabled,enabled=!recordingActive&&mayPlaySelectedEntry){if(localTimeshiftEnabled){localTimeshiftEnabled=false;localTimeshiftUrl=null}else localTimeshiftEnabled=true})else emptyList()
                        ReferencePlayerTvFooter(
                            (if(contextLayout==HayTvAdaptiveLayout.PRISM)utilityActions+transportActions else transportActions+utilityActions)+timeShiftAction+displayActions,
                            volume,muted,onVolume={adjustVolume(it-volume)},onFullscreen={if(hasPlayableContent){browseModeHold=false;controlsVisible=false}},layout=contextLayout
                        )
                    } else if(contextWide&&contentKind in setOf(HayTvAdaptiveKind.FILM,HayTvAdaptiveKind.SERIES)) {
                        val seriesFooter=contentKind==HayTvAdaptiveKind.SERIES
                        val episodeRange=if(seriesFooter&&currentChannel?.kind=="episode") {
                            channels.filter{it.kind=="episode"&&it.sourceId==currentChannel?.sourceId&&it.seriesId==currentChannel?.seriesId}
                        }else emptyList()
                        val episodeAt=episodeRange.indexOfFirst{it.id==currentChannel?.id}
                        val itemName=if(seriesFooter)"Bölüm" else "Film"
                        val canSeekHere=seekVisible
                        val lead=listOf(
                            ReferencePlayerAction(Icons.Rounded.Star,"Favori",selected=currentChannel?.let{IptvVault.isFavorite(favorites,it.id,it.sourceId)}==true){dispatchRemoteAction("favorite_toggle")},
                            ReferencePlayerAction(Icons.Rounded.Speed,"Hız"){dispatchRemoteAction("speed")},
                            ReferencePlayerAction(Icons.Rounded.ClosedCaption,"Altyazı"){openTrackPicker(C.TRACK_TYPE_TEXT,"Altyazı")},
                            ReferencePlayerAction(Icons.Rounded.Audiotrack,"Ses"){openTrackPicker(C.TRACK_TYPE_AUDIO,"Ses dili")},
                            ReferencePlayerAction(Icons.Rounded.HighQuality,"Görüntü"){openTrackPicker(C.TRACK_TYPE_VIDEO,"Görüntü kalitesi")}
                        )
                        val transport=listOf(
                            ReferencePlayerAction(Icons.Rounded.SkipPrevious,"Önceki $itemName",enabled=episodeRange.isEmpty()||episodeAt>0){stepChannel(-1)},
                            ReferencePlayerAction(Icons.Rounded.Replay10,"$seekSeconds sn geri",enabled=canSeekHere){seekBy(-seekSeconds*1000L)},
                            ReferencePlayerAction(if(isPlaying)Icons.Rounded.Pause else Icons.Rounded.PlayArrow,if(isPlaying)"Duraklat" else "Oynat",selected=true){togglePlayback()},
                            ReferencePlayerAction(Icons.Rounded.Forward10,"$seekSeconds sn ileri",enabled=canSeekHere){seekBy(seekSeconds*1000L)},
                            ReferencePlayerAction(Icons.Rounded.SkipNext,"Sonraki $itemName",enabled=episodeRange.isEmpty()||episodeAt in 0 until episodeRange.lastIndex){stepChannel(1)}
                        )
                        val following=listOf(
                            ReferencePlayerAction(Icons.Rounded.Tv,"Oran"){cycleAspectMode()},
                            ReferencePlayerAction(if(muted)Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,"Sessiz",selected=muted){toggleMute()},
                            ReferencePlayerAction(Icons.Rounded.PictureInPictureAlt,"PiP"){dispatchRemoteAction("pip")},
                            ReferencePlayerAction(Icons.Rounded.GridView,"İçerikler"){browseChannelIndex=selectedChannelPosition;adaptiveTray="channels"},
                            ReferencePlayerAction(Icons.Rounded.Lock,"Kilitle"){dispatchRemoteAction("lock_controls")},
                            ReferencePlayerAction(Icons.Rounded.Settings,"Araçlar"){adaptiveToolsTab=0;toolsDrawer=true;libraryDialog=false;epgDialog=false},
                            ReferencePlayerAction(Icons.Rounded.Fullscreen,"Tam ekran",enabled=hasPlayableContent){browseModeHold=false;controlsVisible=false}
                        )+(if(canVodRecord)listOf(ReferencePlayerAction(Icons.Rounded.FiberManualRecord,"Kaydet",enabled=canRecord&&!recordingActive&&mayPlaySelectedEntry&&entryPlaybackKey !in lockedChannelKeys){recordPlanMode="Hızlı";scheduleRights=false;recordTargetMode="Cihaz";recordTargetUri="";recordPlanDialog=true})else emptyList())
                        ReferenceVodFooter(seriesFooter,position,duration,canSeekHere,lead,transport,following,
                            volume,muted,{seekBy((duration*it).toLong()-position)},{adjustVolume(it-volume)})
                    }else Column(Modifier.fillMaxWidth().then(if (contextLayout != null) Modifier.testTag("hayplayer_context_${contentKind.name.lowercase()}_controls") else Modifier)
                        .shadow(5.dp, RoundedCornerShape(13.dp)).clip(RoundedCornerShape(13.dp)).background(hayPlayerPanelBrush())
                        .border(1.dp, Color(0xFF52677B), RoundedCornerShape(13.dp)).padding(if (wide) 10.dp else 6.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    if (seekVisible) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(timeLabel(position), color = playerPanelMuted(), fontSize = 10.sp)
                            HayTvSlider(value = (position.toFloat() / duration).coerceIn(0f, 1f), onValueChange = { seekBy((duration * it).toLong() - position) },
                                modifier = Modifier.weight(1f).height(26.dp).testTag("hayplayer_context_seek"), enabled = !playerControlsLocked,
                                colors = SliderDefaults.colors(thumbColor = playerAccent(), activeTrackColor = playerAccent(), inactiveTrackColor = Color(0xFF101923)))
                            Text(timeLabel(duration), color = playerPanelMuted(), fontSize = 10.sp)
                        }
                    }
                    val transport: @Composable () -> Unit = {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                            val itemLabel = if (contextLayout != null) contentKind.itemLabel else "içerik"
                            val episodePosition = if (contextLayout != null && currentChannel?.kind == "episode")
                                remember(channels, entryPlaybackKey) {
                                    val episodes = channels.filter { it.kind == "episode" && it.sourceId == currentChannel?.sourceId && it.seriesId == currentChannel?.seriesId }
                                    episodes.indexOfFirst { it.id == currentChannel?.id } to episodes.lastIndex
                                } else null
                            HayPlayerKey(Icons.Rounded.SkipPrevious, "", keyHeight, Modifier.testTag("hayplayer_context_previous"), enabled = !playerControlsLocked && (episodePosition == null || episodePosition.first > 0), description = "Önceki $itemLabel") { stepChannel(-1) }
                            if (contextLayout == null || HayTvAdaptivePolicy.canSeek(contentKind, player.isCurrentMediaItemSeekable, duration, youtubeVideoId != null))
                                HayPlayerKey(Icons.Rounded.Replay10, "", keyHeight, enabled = !playerControlsLocked, description = "$seekSeconds saniye geri") { seekBy(-seekSeconds * 1000L) }
                            HayPlayerKey(if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, "", keyHeight, selected = true, enabled = !playerControlsLocked, description = "Oynat / duraklat") { togglePlayback() }
                            if (contextLayout == null || HayTvAdaptivePolicy.canSeek(contentKind, player.isCurrentMediaItemSeekable, duration, youtubeVideoId != null))
                                HayPlayerKey(Icons.Rounded.Forward10, "", keyHeight, enabled = !playerControlsLocked, description = "$seekSeconds saniye ileri") { seekBy(seekSeconds * 1000L) }
                            HayPlayerKey(Icons.Rounded.SkipNext, "", keyHeight, Modifier.testTag("hayplayer_context_next"), enabled = !playerControlsLocked && (episodePosition == null || episodePosition.first in 0 until episodePosition.second), description = "Sonraki $itemLabel") { stepChannel(1) }
                        }
                    }
                    val sound: @Composable (Modifier) -> Unit = { modifier ->
                        Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            HayPlayerKey(if (muted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp, "", keyHeight, enabled = !playerControlsLocked, description = "Sessize al / sesi aç") { toggleMute() }
                            HayPlayerKey(Icons.Rounded.Remove, "", keyHeight, enabled = !playerControlsLocked, description = "Sesi azalt") { adjustVolume(-.05f) }
                            HayTvSlider(value = if (muted) 0f else volume.coerceIn(0f, 1f), onValueChange = { adjustVolume(it - volume) }, modifier = Modifier.weight(1f).height(28.dp),
                                enabled = !playerControlsLocked, colors = SliderDefaults.colors(thumbColor = playerAccent(), activeTrackColor = playerAccent(), inactiveTrackColor = Color(0xFF0B1420)))
                            HayPlayerKey(Icons.Rounded.Add, "", keyHeight, enabled = !playerControlsLocked, description = "Sesi artır") { adjustVolume(.05f) }
                            Text("${if (muted) 0 else (volume * 100).toInt()}%", color = playerAccent(), fontSize = 10.sp, modifier = Modifier.widthIn(min = 29.dp))
                        }
                    }
                    val browseKey: @Composable () -> Unit = {
                        HayPlayerKey(Icons.Rounded.GridView, if (compactControls) "İçerik" else "$modeLabel / İçerik", keyHeight, Modifier.focusRequester(adaptiveBrowseFocus),
                            selected = true, enabled = !playerControlsLocked, description = "İçerik seç") { browseChannelIndex = selectedChannelPosition; adaptiveTray = "channels" }
                    }
                    if (expandedGuide && !mosaicPanel && (!contextWide||contentKind==HayTvAdaptiveKind.RADIO)) {
                        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).focusGroup(),horizontalArrangement=Arrangement.spacedBy(5.dp)) {
                            if (ivoryPanel || contextWide && contentKind == HayTvAdaptiveKind.TV || contextWide && canVodRecord) HayPlayerKey(Icons.Rounded.FiberManualRecord, "Kaydet", 28.dp,
                                enabled = canRecord && entryPlaybackKey !in lockedChannelKeys && mayPlaySelectedEntry && !recordingActive,
                                focusIdentity = "ivory_top_record") {
                                recordPlanMode = "Hızlı"; scheduleRights = false; recordTargetMode = "Cihaz"; recordTargetUri = ""; recordPlanDialog = true
                            }
                            HayPlayerKey(null,"Bilgi",28.dp,focusIdentity="cinema_info") { infoDialog=true }
                            HayPlayerKey(Icons.Rounded.Star,"Favori",28.dp,selected=currentChannel?.let { IptvVault.isFavorite(favorites,it.id,it.sourceId) } == true) { dispatchRemoteAction("favorite_toggle") }
                            if (contextLayout == null || contentKind != HayTvAdaptiveKind.RADIO) HayPlayerKey(Icons.Rounded.ClosedCaption,"Altyazı",28.dp) { openTrackPicker(C.TRACK_TYPE_TEXT,"Altyazı") }
                            HayPlayerKey(Icons.Rounded.Audiotrack,"Ses dili",28.dp) { openTrackPicker(C.TRACK_TYPE_AUDIO,"Ses dili") }
                            if (contextLayout == null || contentKind != HayTvAdaptiveKind.RADIO) HayPlayerKey(Icons.Rounded.HighQuality,"Kalite",28.dp) { openTrackPicker(C.TRACK_TYPE_VIDEO,"Görüntü kalitesi") }
                            if (contextLayout == null || contentKind in setOf(HayTvAdaptiveKind.FILM, HayTvAdaptiveKind.SERIES)) HayPlayerKey(Icons.Rounded.Speed,"Hız",28.dp) { dispatchRemoteAction("speed") }
                            if (contextLayout == null || contentKind != HayTvAdaptiveKind.RADIO) HayPlayerKey(Icons.Rounded.Tv,"Oran",28.dp) { cycleAspectMode() }
                            HayPlayerKey(Icons.Rounded.PictureInPictureAlt, if (contentKind == HayTvAdaptiveKind.RADIO) "Mini radyo" else "PIP", 28.dp) { dispatchRemoteAction("pip") }
                            if (contextWide && contentKind == HayTvAdaptiveKind.TV) {
                                val supportsMultiview = remember(allEntries, lockedChannelKeys) {
                                    allEntries.asSequence().filter { it.kind == "live" && !hayIsRadioEntry(it) && it.streamUrl.isNotBlank() && !isEntryLocked(it) }.take(2).count() >= 2
                                }
                                HayPlayerKey(Icons.Rounded.GridView, "Çoklu ekran", 28.dp, enabled = supportsMultiview) {
                                    resumeAfterMultiView = activePlayerIsPlaying(); pauseActivePlayer(); multiViewDialog = true
                                }
                                if ((canLocalTimeshift || localTimeshiftEnabled) && !recordingActive)
                                    HayPlayerKey(Icons.Rounded.History, if (localTimeshiftEnabled) "Zaman kaydırmayı durdur" else "Zaman kaydır", 28.dp,
                                        enabled = mayPlaySelectedEntry) {
                                        if (localTimeshiftEnabled) { localTimeshiftUrl = null; localTimeshiftEnabled = false }
                                        else localTimeshiftEnabled = true
                                    }
                                if (archiveSelection != null || player.isCurrentMediaItemLive && player.isCurrentMediaItemSeekable)
                                    HayPlayerKey(Icons.Rounded.LiveTv, "Canlıya dön", 28.dp) {
                                        if (archiveSelection != null) archiveSelection = null else player.seekToDefaultPosition()
                                    }
                            }
                            HayPlayerKey(Icons.Rounded.Search,"Ara",28.dp) { searchDialog=true }
                            HayPlayerKey(Icons.Rounded.Lock,"Kilitle",28.dp) { dispatchRemoteAction("lock_controls") }
                        }
                    }
                    val toolsKey: @Composable () -> Unit = {
                        HayPlayerKey(if (playerControlsLocked) Icons.Rounded.Lock else Icons.Rounded.Settings, if (compactControls) "" else "Araçlar", keyHeight, Modifier.focusRequester(adaptiveToolsFocus), description = "Araçlar") {
                            adaptiveToolsTab = 0; toolsDrawer = true; libraryDialog = false; epgDialog = false
                        }
                    }
                    if (compactControls) {
                        if (narrowCompactControls) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) { browseKey(); toolsKey() }
                            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { transport() }
                        } else {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) { browseKey(); transport(); toolsKey() }
                        }
                        sound(Modifier.fillMaxWidth())
                    } else Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        browseKey(); Box(Modifier.width(1.dp).height(keyHeight).background(Color(0xFF415365))); transport()
                        Box(Modifier.width(1.dp).height(keyHeight).background(Color(0xFF415365))); sound(Modifier.weight(1f))
                        Box(Modifier.width(1.dp).height(keyHeight).background(Color(0xFF415365))); toolsKey()
                    }
                    }
                    if (novaPanel && mediaMode == "live") nowNextStrip(true)
                }
            } else {
                // Expanded chooser replaces either rail; never compose two lists with the same state.
                Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(horizontal = horizontal, vertical = 10.dp)
                    .shadow(5.dp, RoundedCornerShape(13.dp)).clip(RoundedCornerShape(13.dp)).background(hayPlayerPanelBrush())
                    .border(1.dp, Color(0xFF52677B), RoundedCornerShape(13.dp)).padding(if (wide) 10.dp else 6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        HayPlayerKey(Icons.Rounded.ExpandMore, modeLabel, keyHeight, Modifier.focusRequester(adaptiveTrayHeaderFocus), selected = adaptiveTray == "modes") { adaptiveTray = if (adaptiveTray == "modes") "channels" else "modes" }
                        HayPlayerKey(Icons.Rounded.ExpandMore, category.take(if (compactControls) 10 else 18), keyHeight, selected = adaptiveTray == "categories") { adaptiveTray = if (adaptiveTray == "categories") "channels" else "categories" }
                        Text(when (adaptiveTray) { "modes" -> "İÇERİK TÜRÜ"; "categories" -> "KATEGORİLER"; else -> "${shownChannels.size} İÇERİK" },
                            modifier = Modifier.weight(1f), color = playerAccent(), fontSize = if (wide) 12.sp else 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        HayPlayerKey(Icons.Rounded.Search, if (wide) "Ara" else "", keyHeight, description = "Ara") { searchDialog = true }
                        HayPlayerKey(Icons.Rounded.Close, "", keyHeight, description = "Listeyi kapat") { adaptiveTray = "none" }
                    }
                    when (adaptiveTray) {
                        "modes" -> {
                            val options = listOf("TV" to "live", "Film" to "movie", "Dizi" to "series", "Radyo" to "radio", "Favori TV" to "live", "Favori Radyo" to "radio")
                            val icons = listOf(Icons.Rounded.LiveTv, Icons.Rounded.Movie, Icons.Rounded.Theaters, Icons.Rounded.Radio, Icons.Rounded.Star, Icons.Rounded.Star)
                            val indices = listOf(0, 2, 1, 3, 4, 5)
                            options.indices.chunked(3).forEach { row ->
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    row.forEach { index ->
                                        val (label, target) = options[index]
                                        HayPlayerKey(icons[index], label + " · " + modeCounts[indices[index]], keyHeight, Modifier.weight(1f), selected = label.equals(modeLabel, true)) {
                                            if (target == "series" && selectedSeries != null) {
                                                channels = allEntries.filter { it.kind == "series" }; selectedSeries = null; channelIndex = 0; category = "Tümü"; player.pause()
                                            } else setMediaMode(target)
                                            if (index >= 4) category = label
                                            browseChannelIndex = 0; adaptiveTray = "channels"; browseFocusSignal++
                                        }
                                    }
                                }
                            }
                        }
                        "categories" -> LazyColumn(Modifier.fillMaxWidth().heightIn(max = playerMaxHeight * .24f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(visibleCategoryItems.chunked(3)) { row ->
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    row.forEach { item ->
                                        HayPlayerKey(item.icon, item.title + " · " + item.count, keyHeight, Modifier.weight(1f), selected = category == item.filterKey) {
                                            category = item.filterKey; browseChannelIndex = 0; adaptiveTray = "channels"; browseFocusSignal++
                                        }
                                    }
                                    repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                                }
                            }
                        }
                        else -> if (visibleChannels.isEmpty()) Text(if (loading) "İçerikler yükleniyor…" else "Bu kategoride içerik yok.", color = playerPanelMuted(), modifier = Modifier.padding(8.dp))
                        else channelRail(false)
                    }
                }
            }
            }
        }

        }

        HayTvUiSection {
        if (sourceListDialog) HayTvAlertDialog(
            onDismissRequest = { sourceListDialog = false }, containerColor = HayPanel,
            title = { Text("Kaynak seç", color = Color.White) },
            text = {
                LaunchedEffect(Unit) { withFrameNanos { }; runCatching { sourceListFocusRequester.requestFocus() } }
                Column(
                    modifier = Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (sources.isEmpty()) Text("Henüz kayıtlı kaynak yok.", color = HayTextMuted)
                    if (loading) CircularProgressIndicator(color = HayPurple)
                    if (sourceError.isNotBlank()) Text(sourceError, color = Color(0xFFFF9A9A))
                    sources.forEach { item ->
                        val isBuiltInSource = item.id.startsWith("hayalos-builtin-") || item.id==HAYALOS_OPEN_FILMS.id
                        var sourceRowFocused by remember(item.id) { mutableStateOf(false) }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                        HayTvTextButton(onClick = {
                            scope.launch {
                                loading = true; sourceError = ""
                                runCatching {
                                    val entries = loadHayTvEntries(context, item)
                                    launch(Dispatchers.IO) { IptvHomeContentRepository.save(context, item, entries) }
                                    val loaded = entries.map { it.copy(sourceId = item.id) }
                                    require(loaded.any { it.kind in setOf("live", "radio", "movie", "series", "episode") }) {
                                        "Bu kaynakta TV, film veya dizi içeriği bulunamadı."
                                    }
                                    allEntries = allEntries.filterNot { it.sourceId == item.id } + loaded
                                    activeSourceId = item.id
                                    val initialMode = when {
                                        loaded.all { hayIsRadioEntry(it) } -> "radio"
                                        loaded.any { it.kind == "live" && !hayIsRadioEntry(it) } -> "live"
                                        loaded.any { hayIsRadioEntry(it) } -> "radio"
                                        loaded.any { it.kind == "movie" } -> "movie"
                                        else -> "series"
                                    }
                                    setMediaMode(initialMode, item.id)
                                }.onFailure { sourceError = it.message ?: "Kaynak açılamadı." }
                                loading = false
                                if (sourceError.isBlank()) sourceListDialog = false
                            }
                        }, modifier = Modifier.weight(1f)
                            .then(if (item == sources.firstOrNull()) Modifier.focusRequester(sourceListFocusRequester) else Modifier)
                            .onFocusChanged { sourceRowFocused = it.isFocused }
                            .border(if (sourceRowFocused) 1.5.dp else 1.dp, if (sourceRowFocused) HayPurpleBright else Color.Transparent, RoundedCornerShape(9.dp)), enabled = !loading) {
                            Column(Modifier.fillMaxWidth()) {
                                Text(item.name + if (item.id == activeSourceId) " • ETKİN" else "", color = Color.White)
                                Text(when (item.type) { "nexus" -> "TV • JSON / XMLTV"; "radio-browser" -> "RADYO • API"; "xtream" -> "Xtream"; else -> item.type.uppercase() }, color = HayTextMuted, fontSize = 11.sp)
                            }
                        }
                        if (!isBuiltInSource) {
                        HayTvIconButton(onClick = {
                            editingSourceId = item.id
                            sourceName = item.name
                            sourceType = item.type
                            sourcePortalProfile = HayTvPortalProfile(item.portalModel, item.portalSerial, item.portalDeviceId, item.portalTimeZone)
                            sourceUrl = item.address
                            sourceUsername = item.username
                            sourcePassword = item.password
                            epgAddress = item.epgUrl
                            sourceError = ""
                            sourceListDialog = false
                            sourceDialog = true
                        }, enabled = !loading) {
                            Icon(Icons.Rounded.Settings, "Kaynağı düzenle", tint = HayTextMuted)
                        }
                        HayTvIconButton(onClick = { deleteSourceId = item.id }, enabled = !loading) {
                            Icon(Icons.Rounded.Delete, "Kaynağı sil", tint = Color(0xFFFF8A8A))
                        }
                        }
                        HayTvIconButton(onClick = {
                            scope.launch {
                                loading = true
                                sourceError = ""
                                runCatching {
                                    val entries = loadHayTvEntries(context, item)
                                    require(entries.isNotEmpty()) { "Kaynak boş içerik döndürdü." }
                                    launch(Dispatchers.IO) { IptvHomeContentRepository.save(context, item, entries) }
                                    allEntries = allEntries.filterNot { it.sourceId == item.id } +
                                        entries.map { it.copy(sourceId = item.id) }
                                    if (item.id == activeSourceId) setMediaMode(mediaMode)
                                }.onFailure { sourceError = item.name + ": " + (it.message ?: "Yenilenemedi.") }
                                loading = false
                            }
                        }, enabled = !loading) {
                            Icon(Icons.Rounded.Refresh, "Kaynağı yenile", tint = HayPurpleBright)
                        }
                        }
                    }
                }
            },
            confirmButton = { HayTvTextButton(onClick = {
                editingSourceId = ""
                sourceName = "HayTv Kaynağı"
                sourceType = "m3u"
                sourceUrl = ""
                sourceUsername = ""
                sourcePassword = ""
                epgAddress = ""
                sourceError = ""
                sourceListDialog = false
                sourceCenterError = ""
                sourceCenterVisible = true
            }, modifier = if (sources.isEmpty()) Modifier.focusRequester(sourceListFocusRequester) else Modifier) { Text("Kaynak ekle") } },
            dismissButton = { HayTvTextButton(onClick = { sourceListDialog = false }) { Text("Kapat") } }
        )
        if (sourceCenterVisible) {
            HayTvSourceCenter(
                onClose = { sourceCenterVisible = false },
                initialSection = sourceCenterStartSection,
                onImport = ::importSourceFromCenter,
                onPortalTest = ::testPortal,
                onPickFile = {
                    sourceUrl = ""
                    fileActions.choosePlaylist(arrayOf("application/*", "text/*", "application/zip"))
                },
                selectedFileUri = sourceUrl,
                savedSources = sources,
                activeSourceId = activeSourceId,
                loading = sourceCenterLoading,
                error = sourceCenterError,
                onSelectSource = { item ->
                    scope.launch {
                        sourceCenterLoading = true
                        sourceCenterError = ""
                        runCatching {
                            val entries = loadHayTvEntries(context, item)
                            launch(Dispatchers.IO) { IptvHomeContentRepository.save(context, item, entries) }
                            val loaded = entries.map { it.copy(sourceId = item.id) }
                            require(loaded.any { it.kind in setOf("live", "radio", "movie", "series", "episode") }) {
                                "Bu kaynakta TV, film veya dizi içeriği bulunamadı."
                            }
                            allEntries = allEntries.filterNot { it.sourceId == item.id } + loaded
                            activeSourceId = item.id
                            val initialMode = when {
                                loaded.any { it.kind == "live" && !hayIsRadioEntry(it) } -> "live"
                                loaded.any { hayIsRadioEntry(it) } -> "radio"
                                loaded.any { it.kind == "movie" } -> "movie"
                                else -> "series"
                            }
                            setMediaMode(initialMode, item.id)
                            sourceCenterVisible = false
                        }.onFailure { sourceCenterError = "Kaynak açılamadı. Bağlantı ve hesap bilgilerini kontrol et." }
                        sourceCenterLoading = false
                    }
                },
                onEditSource = { item ->
                    editingSourceId = item.id
                    sourceName = item.name
                    sourceType = item.type
                            sourcePortalProfile = HayTvPortalProfile(item.portalModel, item.portalSerial, item.portalDeviceId, item.portalTimeZone)
                    sourceUrl = item.address
                    sourceUsername = item.username
                    sourcePassword = item.password
                    epgAddress = item.epgUrl
                    sourceCenterVisible = false
                    sourceDialog = true
                },
                onDeleteSource = { item -> deleteSourceId = item.id },
                onRefreshSource = { item ->
                    scope.launch {
                        sourceCenterLoading = true
                        sourceCenterError = ""
                        try {
                            val entries = loadHayTvEntries(context, item, preferCache = false)
                            require(entries.isNotEmpty())
                            withContext(Dispatchers.IO) { IptvHomeContentRepository.save(context, item, entries) }
                            allEntries = allEntries.filterNot { it.sourceId == item.id } + entries.map { it.copy(sourceId = item.id) }
                            if (item.id == activeSourceId) setMediaMode(mediaMode)
                        } catch (cancel: kotlinx.coroutines.CancellationException) {
                            throw cancel
                        } catch (_: Exception) {
                            sourceCenterError = "Katalog yenilenemedi. Mevcut içerikler korundu."
                        } finally { sourceCenterLoading = false }
                    }
                },
                onOpenBackup = { sourceCenterVisible = false; backupStatus = ""; backupDialog = true },
                deletedSourceName = lastDeletedSource?.first?.name.orEmpty(),
                onUndoDelete = {
                    val removed = lastDeletedSource
                    if (removed != null) scope.launch {
                        sourceCenterLoading = true
                        sourceCenterError = ""
                        try {
                            val restored = withContext(Dispatchers.IO) {
                                IptvVault.restoreDeletedSource(context, removed.first).also {
                                    if (removed.second.isNotEmpty()) IptvHomeContentRepository.save(context, removed.first, removed.second)
                                }
                            }
                            sources = HAYALOS_BUILTIN_IPTV_SOURCES + HAYALOS_OPEN_FILMS + restored
                            allEntries = allEntries.filterNot { it.sourceId == removed.first.id } + removed.second
                            lastDeletedSource = null
                            if (activeSourceId.isBlank()) activeSourceId = removed.first.id
                        } catch (cancel: kotlinx.coroutines.CancellationException) {
                            throw cancel
                        } catch (_: Exception) {
                            sourceCenterError = "Kaynak geri alınamadı; mevcut kayıtlar korundu."
                        } finally { sourceCenterLoading = false }
                    }
                }
            )
        }
        portalTestReport?.let { report ->
            HayTvAlertDialog(onDismissRequest = { portalTestReport = null }, title = { Text("Portal bağlantı teşhisi") }, text = { Text(report) }, confirmButton = { HayTvTextButton(onClick = { portalTestReport = null }) { Text("Kapat") } })
        }
        if (sourceDialog) HayTvAlertDialog(
            onDismissRequest = { sourceDialog = false }, containerColor = HayPanel,
            modifier = Modifier.fillMaxWidth(.92f),
            title = { Text("Kaynak ekle", color = Color.White) },
            text = {
                LaunchedEffect(Unit) { withFrameNanos { }; runCatching { sourceFormFocusRequester.requestFocus() } }
                Column(
                    Modifier.fillMaxWidth().heightIn(max = 560.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Kaynağını tanımla ve bağlantı bilgilerini gir. Alanlar dar ekranda kesilmeden kaydırılabilir.", color = HayTextMuted, fontSize = 12.sp)
                    HayalGatedTextField(
                        value = sourceName, onValueChange = { sourceName = it },
                        modifier = Modifier.fillMaxWidth().focusRequester(sourceFormFocusRequester), label = { Text("Kaynak adı") }, singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedLabelColor = HayPurpleBright, unfocusedLabelColor = HayTextMuted, cursorColor = HayPurpleBright)
                    )
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("m3u" to "M3U", "xtream" to "Xtream", "url" to "Tekil URL", "hls" to "HLS", "dash" to "DASH", "rtsp" to "RTSP", "json" to "JSON", "txt" to "TXT", "archive" to "ZIP", "file" to "Dosya", "stremio" to "Stremio", "stalker" to "Stalker / MAC", "enigma2" to "Enigma2", "tvheadend" to "TVHeadend", "nexus" to "Nexus")
                            .forEach { (value, label) ->
                                FilterChip(modifier = Modifier.hayTvFocusOutline(), selected = sourceType == value, onClick = { sourceType = value; sourceError = "" }, label = { Text(label) })
                            }
                    }
                    if (sourceType == "file") {
                        HayTvTextButton(onClick = { fileActions.choosePlaylist(arrayOf("application/*", "text/*", "application/zip")) }) {
                            Text(if (sourceUrl.startsWith("content://")) "Dosya seçildi • Değiştir" else "M3U / JSON / TXT / ZIP dosyası seç")
                        }
                        if (sourceUrl.startsWith("content://")) Text(sourceUrl.substringAfterLast('/'), color = HayTextMuted, fontSize = 11.sp)
                    } else {
                        HayalGatedTextField(
                            value = sourceUrl,
                            modifier = Modifier.fillMaxWidth(),
                            onValueChange = { sourceUrl = it; sourceError = "" },
                            label = { Text(when (sourceType) {
                                "xtream" -> "Xtream sunucu adresi"
                                "url" -> "Yayın adresi"
                                "json" -> "JSON URL veya JSON içeriği"
                                "stremio" -> "Stremio manifest adresi"
                                else -> "M3U liste adresi"
                            }) },
                            minLines = if (sourceType in setOf("json", "m3u", "txt")) 3 else 1,
                            maxLines = if (sourceType in setOf("json", "m3u", "txt")) 8 else 1,
                            singleLine = sourceType !in setOf("json", "m3u", "txt"),
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedLabelColor = HayPurpleBright, unfocusedLabelColor = HayTextMuted, cursorColor = HayPurpleBright)
                        )
                    }
                    if (sourceType in setOf("xtream", "stalker", "enigma2", "tvheadend")) {
                        HayalGatedTextField(value = sourceUsername, onValueChange = { sourceUsername = it }, modifier = Modifier.fillMaxWidth(), label = { Text(if (sourceType == "stalker") "Yetkili MAC adresi" else "Kullanıcı adı") }, singleLine = true)
                        HayalGatedTextField(value = sourcePassword, onValueChange = { sourcePassword = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Şifre") }, singleLine = true, visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation())
                    }
                    if (sourceType == "stalker") {
                        HayTvPortalProfileFields(sourcePortalProfile, { sourcePortalProfile = it }, isTelevisionDevice, keyboardController)
                        HayTvTextButton(onClick = { testPortal(IptvSource(id = editingSourceId.ifBlank { "portal-test" }, name = sourceName, type = "stalker", address = sourceUrl.trim(), username = sourceUsername.trim(), epgUrl = epgAddress.trim(), portalModel = sourcePortalProfile.model, portalSerial = sourcePortalProfile.serial, portalDeviceId = sourcePortalProfile.deviceId, portalTimeZone = sourcePortalProfile.zone)) }, enabled = !loading && sourceUrl.isNotBlank() && sourceUsername.isNotBlank()) { Text("Portal bağlantısını test et") }
                    }
                    HayalGatedTextField(value = epgAddress, onValueChange = { epgAddress = it }, modifier = Modifier.fillMaxWidth(), label = { Text("EPG / XMLTV adresi (isteğe bağlı)") }, singleLine = true)
                    if (loading) CircularProgressIndicator(color = HayPurple)
                    if (sourceError.isNotBlank()) Text(sourceError, color = Color(0xFFFF9A9A), fontSize = 12.sp)
                }
            },
            confirmButton = {
                HayTvTextButton(onClick = {
                    val address = sourceUrl.trim()
                    val uri = runCatching { android.net.Uri.parse(address) }.getOrNull()
                    val isValidAddress = when (sourceType) {
                        "file" -> address.startsWith("content://")
                        "rtsp" -> uri?.scheme.equals("rtsp", true) && !uri?.host.isNullOrBlank()
                        "m3u", "txt" -> address.startsWith("#EXTM3U", true) || address.startsWith("#EXTINF", true) || (sourceType == "txt" && address.contains('\n')) || !address.isBlank()
                        "json" -> (address.startsWith("http://", true) || address.startsWith("https://", true) ||
                            address.trimStart().startsWith("{") || address.trimStart().startsWith("["))
                        else -> uri != null && uri.scheme in listOf("http", "https") && !uri.host.isNullOrBlank()
                    }
                    if (isValidAddress && !loading) {
                        scope.launch {
                            loading = true; sourceError = ""
                            val source = IptvSource(
                                id = editingSourceId.ifBlank { "haytv-" + (address + sourceUsername).hashCode() },
                                name = sourceName.trim().ifBlank { "HayTv Kaynağı" },
                                type = sourceType, address = address, username = sourceUsername.trim(),
                                password = sourcePassword, epgUrl = epgAddress.trim(),
                                userAgent = sources.firstOrNull { it.id == editingSourceId }?.userAgent.orEmpty(),
                                referer = sources.firstOrNull { it.id == editingSourceId }?.referer.orEmpty(),
                                customHeaders = sources.firstOrNull { it.id == editingSourceId }?.customHeaders.orEmpty(),
                                timeoutSeconds = sources.firstOrNull { it.id == editingSourceId }?.timeoutSeconds ?: 20,
                                portalModel = sourcePortalProfile.model, portalSerial = sourcePortalProfile.serial,
                                portalDeviceId = sourcePortalProfile.deviceId, portalTimeZone = sourcePortalProfile.zone
                            )
                            runCatching {
                                require(source.type != "xtream" || (source.username.isNotBlank() && source.password.isNotBlank())) { "Xtream kullanıcı adı ve şifresi gerekli." }
                                val entries = loadHayTvEntries(context, source)
                                require(entries.any { it.kind in setOf("live", "radio", "movie", "series", "episode") }) {
                                    "Kaynakta TV, film veya dizi içeriği bulunamadı."
                                }
                                val saved = IptvVault.loadForWrite(context).filterNot { it.id == source.id } + source
                                IptvVault.save(context, saved)
                                IptvHomeContentRepository.save(context, source, entries)
                                sources = HAYALOS_BUILTIN_IPTV_SOURCES + HAYALOS_OPEN_FILMS + saved; activeSourceId = source.id
                                editingSourceId = ""
                                allEntries = allEntries.filterNot { it.sourceId == source.id } +
                                    entries.map { it.copy(sourceId = source.id) }
                                val initialMode = when {
                                    entries.any { it.kind == "live" && !hayIsRadioEntry(it) } -> "live"
                                    entries.any { hayIsRadioEntry(it) } -> "radio"
                                    entries.any { it.kind == "movie" } -> "movie"
                                    else -> "series"
                                }
                                setMediaMode(initialMode, source.id)
                                sourceDialog = false
                            }.onFailure { sourceError = it.message ?: "Kaynak içe aktarılamadı." }
                            loading = false
                        }
                    } else if (!loading) sourceError = if (sourceType == "file") "Önce desteklenen bir liste dosyası seçin." else "Geçerli bir http:// veya https:// adresi ya da JSON içeriği girin."
                }) { Text(if (loading) "Yükleniyor…" else "Kaydet ve içe aktar") }
            },
            dismissButton = { HayTvTextButton(onClick = { sourceDialog = false }) { Text("Kapat") } }
        )
        if (deleteSourceId.isNotBlank()) {
            val target = sources.firstOrNull { it.id == deleteSourceId }
            HayTvAlertDialog(
                onDismissRequest = { deleteSourceId = "" },
                containerColor = HayPanel,
                title = { Text("Kaynağı sil?", color = Color.White) },
                text = { Text((target?.name ?: "Bu kaynak") + " ve ana ekran içerikleri kaldırılacak. Player açık kaldığı sürece son silinen kişisel kaynağı Kaynak Merkezi içinden geri alabilirsin; kalıcı yedek için şifreli yedeği kullan.", color = HayTextMuted) },
                confirmButton = {
                    HayTvTextButton(onClick = {
                        val remaining = sources.filterNot { it.id == deleteSourceId }
                        val removed = runCatching {
                            IptvVault.save(context, remaining)
                        }.onFailure {
                            sourceCenterError = it.message ?: "Kayıtlar korunuyor; kaynak silinemedi."
                            sourceCenterVisible = true
                        }.isSuccess
                        if (!removed) {
                            deleteSourceId = ""
                            return@HayTvTextButton
                        }
                        if (target != null && !HayTvSourceHealthPolicy.isReady(target.id, target.type)) {
                            lastDeletedSource = target to allEntries.filter { it.sourceId == target.id }
                        }
                        IptvHomeContentRepository.removeSource(context, deleteSourceId)
                        sources = remaining
                        allEntries = allEntries.filterNot { it.sourceId == deleteSourceId }
                        if (activeSourceId == deleteSourceId) {
                            val nextSource = remaining.firstOrNull()
                            activeSourceId = nextSource?.id.orEmpty()
                            if (allEntries.isNotEmpty()) setMediaMode(mediaMode)
                            else {
                                channels = emptyList()
                                player.stop()
                            }
                        }
                        deleteSourceId = ""
                    }) { Text("Sil", color = Color(0xFFFF8A8A)) }
                },
                dismissButton = { HayTvTextButton(onClick = { deleteSourceId = "" }) { Text("Vazgeç") } }
            )
        }

        }

        HayTvUiSection {
        if(recordVodDialog)HayTvAlertDialog(onDismissRequest={recordVodDialog=false},title={Text("Film / dizi kaydı")},text={
            Column(Modifier.heightIn(max=340.dp).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(6.dp)){
                Text(currentChannel?.name.orEmpty())
                if(currentChannel?.kind=="episode"){
                    Text("Dizi: "+selectedSeries?.name.orEmpty())
                    OutlinedTextField(recordSeason,{recordSeason=it.take(20)},label={Text("Sezon numarası")},singleLine=true)
                    OutlinedTextField(recordEpisode,{recordEpisode=it.take(160)},label={Text("Bölüm adı / numarası")},singleLine=true)
                }
                OutlinedTextField(recordYear,{recordYear=it.take(4)},label={Text("Yapım / sezon yılı")},singleLine=true)
                OutlinedTextField(recordDate,{recordDate=it.take(20)},label={Text("Yayın tarihi")},singleLine=true)
                Text("Yalnızca kayıt ve kopyalama iznin bulunan, şifresiz MPEG-TS HLS veya doğrudan HTTPS video dosyalarını kaydet. DRM, YouTube ve korumalı akışlar desteklenmez. En fazla 2 saat / 2 GB.",fontSize=11.sp,color=HayTextMuted)
                HayPlayerKey(null,if(recordRights)"✓ Kayıt hakkım var" else "Kayıt hakkım var",36.dp,Modifier.fillMaxWidth(),selected=recordRights){recordRights=!recordRights}
            }
        },confirmButton={HayTvTextButton(enabled=recordRights&&(currentChannel?.kind!="episode"||recordSeason.isNotBlank()&&recordEpisode.isNotBlank()),onClick={
            recordingMeta=HayRecordingMeta(currentChannel?.kind.orEmpty(),selectedSeries?.name.orEmpty(),recordSeason,recordEpisode,recordYear,recordDate)
            recordVodDialog=false;beginRecording(7200);recordFocusPulse++
        }){Text("Kaydet")}},dismissButton={HayTvTextButton(onClick={recordVodDialog=false}){Text("Vazgeç")}})
        if(recordPlanDialog)HayTvAlertDialog(onDismissRequest={recordPlanDialog=false;recordPlanError="";scheduleRights=false;recordPlanProgram=null},title={Text("Kayıt • "+(currentChannel?.name.orEmpty()))},text={
            LaunchedEffect(Unit){
                val fmt=SimpleDateFormat("HH:mm",Locale.getDefault())
                if(recordPlanDate.isBlank())recordPlanDate=SimpleDateFormat("yyyy-MM-dd",Locale.ROOT).format(Date())
                if(recordStartText.isBlank())recordStartText=fmt.format(Date(System.currentTimeMillis()+60000L))
                if(recordEndText.isBlank())recordEndText=fmt.format(Date(System.currentTimeMillis()+31*60000L))
            }
            Column(Modifier.heightIn(max=390.dp).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(7.dp)){
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(4.dp)){
                    (if(canLocalTimeshift)listOf("Hızlı","Saat","EPG")else listOf("Hızlı","Saat")).forEach{mode->HayPlayerKey(null,if(mode=="Hızlı")"Şimdi kaydet" else if(mode=="Saat")"Saat / tarih" else "EPG seç",32.dp,Modifier.weight(1f),selected=recordPlanMode==mode){recordPlanMode=mode;recordPlanError=""}}
                }
                when(recordPlanMode){
                    "Saat"->{
                        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(5.dp)){
                            HayPlayerKey(null,"Bugün",30.dp,Modifier.weight(1f),selected=!recordTomorrow){recordTomorrow=false;recordPlanDate=SimpleDateFormat("yyyy-MM-dd",Locale.ROOT).format(Date())}
                            HayPlayerKey(null,"Yarın",30.dp,Modifier.weight(1f),selected=recordTomorrow){recordTomorrow=true;recordPlanDate=SimpleDateFormat("yyyy-MM-dd",Locale.ROOT).format(Date(System.currentTimeMillis()+86400000L))}
                        }
                        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(5.dp)){
                            HayalGatedTextField(recordStartText,{recordStartText=it.filter{c->c.isDigit()||c==':'}.take(5)},modifier=Modifier.weight(1f),label={Text("Başlangıç HH:mm")},singleLine=true)
                            HayalGatedTextField(recordEndText,{recordEndText=it.filter{c->c.isDigit()||c==':'}.take(5)},modifier=Modifier.weight(1f),label={Text("Bitiş HH:mm")},singleLine=true)
                        }
                        HayalGatedTextField(recordPlanDate,{recordPlanDate=it.filter{c->c.isDigit()||c=='-'}.take(10)},modifier=Modifier.fillMaxWidth(),label={Text("Tarih YYYY-MM-DD")},singleLine=true)
                        Text("Bitiş saati başlangıçtan önceyse ertesi güne geçer.",color=HayTextMuted,fontSize=11.sp)
                    }
                    "EPG"->{
                        val available=guide.channelPrograms.filter{it.endMillis>System.currentTimeMillis()}.take(80)
                        if(available.isEmpty())Text("Bu kanalda kayıt planlanabilecek EPG programı yok.",color=HayTextMuted,fontSize=12.sp)
                        available.forEach{p->
                            val fmt=SimpleDateFormat("dd MMM HH:mm",Locale.getDefault())
                            HayPlayerKey(null,fmt.format(Date(p.startMillis))+" – "+fmt.format(Date(p.endMillis))+" • "+p.title,36.dp,Modifier.fillMaxWidth(),selected=recordPlanProgram==p){recordPlanProgram=p;recordPlanError=""}
                        }
                    }
                    else->{
                        Text("Şimdi başlat • kayıt süresi",color=HayTextMuted)
                        listOf(listOf(5,10,15,30),listOf(45,60,90,120)).forEach{row->Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(4.dp)){row.forEach{m->HayPlayerKey(null,"$m dk",32.dp,Modifier.weight(1f),selected=recordDuration==m){recordDuration=m}}}}
                    }
                }
                if(currentChannel?.kind=="episode"){
                    Text("Dizi: "+selectedSeries?.name.orEmpty(),color=HayTextMuted)
                    HayalGatedTextField(recordSeason,{recordSeason=it.take(20)},label={Text("Sezon")},singleLine=true,modifier=Modifier.fillMaxWidth())
                    HayalGatedTextField(recordEpisode,{recordEpisode=it.take(160)},label={Text("Bölüm adı / numarası")},singleLine=true,modifier=Modifier.fillMaxWidth())
                }
                Text("Kayıt yeri",color=HayTextMuted)
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(4.dp)){
                    listOf("Cihaz","USB","Bulut").forEach{target->
                        HayPlayerKey(null,target,34.dp,Modifier.weight(1f),selected=recordTargetMode==target){
                            recordTargetMode=target;recordTargetUri="";recordTargetError=""
                            if(target=="Bulut")recordingActions.chooseDrive() else if(target=="USB")runCatching{recordingActions.pickTarget()}.onFailure{recordTargetError="Android klasör seçici açılamadı."}
                        }
                    }
                }
                if(recordTargetMode!="Cihaz"){
                    HayPlayerKey(Icons.Rounded.FolderOpen,if(recordTargetMode=="Bulut"){if(recordTargetUri.isBlank())"Google Drive hesabı seç" else "Google Drive hesabı seçildi • değiştir"}else if(recordTargetUri.isBlank())"Hedef klasör seç" else "Hedef klasör seçildi • değiştir",36.dp,Modifier.fillMaxWidth()){
                        if(recordTargetMode=="Bulut")recordingActions.chooseDrive() else runCatching{recordingActions.pickTarget()}.onFailure{recordTargetError="Android klasör seçici açılamadı."}
                    }
                    if(recordTargetMode=="Bulut"&&recordTargetUri.startsWith(HayTvDriveRecording.PREFIX))Text("Hesap: "+recordTargetUri.removePrefix(HayTvDriveRecording.PREFIX),fontSize=11.sp,color=HayTextMuted)
                    Text("Kayıt cihazda hazırlanır; bitince USB klasörüne veya seçilen Google Drive hesabına aktarılır. Yerel kopya korunur.",fontSize=11.sp,color=HayTextMuted)
                }
                if(recordTargetError.isNotBlank())Text(recordTargetError,color=Color(0xFFFFA099),fontSize=11.sp)
                HayPlayerKey(null,if(backgroundRecordPlan)"Arka plan kaydı: Açık" else "Arka plan kaydı: Kapalı",36.dp,Modifier.fillMaxWidth(),selected=backgroundRecordPlan){backgroundRecordPlan=!backgroundRecordPlan}
                HayPlayerKey(null,if(scheduleRights)"Kayıt hakkım var ✓" else "Kayıt hakkım olduğunu onaylıyorum",36.dp,Modifier.fillMaxWidth(),selected=scheduleRights){scheduleRights=!scheduleRights}
                Text(if(backgroundRecordPlan)"En fazla 20 plan, aynı anda 4 arka plan kaydı. Android uyku, ağ ve pil kısıtları başlangıcı geciktirebilir." else "Bu seçenek yalnız Player açık ve aynı içerik seçiliyken çalışır.",fontSize=11.sp,color=HayTextMuted)
                Text("Yalnız kayıt izni bulunan şifresiz yayınlar. Kayıt başına sınır: 2 saat / 2048 MB.",fontSize=11.sp,color=HayTextMuted)
                Text(HayTvPlaybackPresentation.recordingCapacityLabel(context.filesDir.usableSpace),fontSize=11.sp,color=HayTextMuted)
                if (HayTvRecordings.directExtension(providerPlaybackUrl) != null)
                    Text("Doğrudan video dosyası, tamamen alınırsa kaydedilir; erken durdurulan veya eksik dosya saklanmaz.",fontSize=11.sp,color=HayTextMuted)
                if(recordPlanError.isNotBlank())Text(recordPlanError,color=Color(0xFFFFA099),fontSize=12.sp)
            }
        },confirmButton={HayTvTextButton(onClick={
            val now=System.currentTimeMillis()
            fun parseClock(text:String,dayOffset:Int):Long?{
                val parts=text.split(':');if(parts.size!=2)return null
                val hour=parts[0].toIntOrNull()?:return null;val minute=parts[1].toIntOrNull()?:return null
                if(hour !in 0..23||minute !in 0..59)return null
                if(!recordPlanDate.matches(Regex("[0-9]{4}-[0-9]{2}-[0-9]{2}")))return null
                val format=SimpleDateFormat("yyyy-MM-dd",Locale.ROOT).apply{isLenient=false}
                val date=runCatching{format.parse(recordPlanDate)}.getOrNull()?:return null
                return java.util.Calendar.getInstance().apply{timeInMillis=date.time;add(java.util.Calendar.DATE,dayOffset);set(java.util.Calendar.HOUR_OF_DAY,hour);set(java.util.Calendar.MINUTE,minute);set(java.util.Calendar.SECOND,0);set(java.util.Calendar.MILLISECOND,0)}.timeInMillis
            }
            val start:Long?;val end:Long?
            when(recordPlanMode){
                "EPG"->{val program=recordPlanProgram?.takeIf{it in guide.channelPrograms&&it.endMillis>now};start=program?.startMillis?.coerceAtLeast(now);end=program?.endMillis}
                "Saat"->{val offset=0;start=parseClock(recordStartText,offset);val sameDay=parseClock(recordEndText,offset);end=if(start!=null&&sameDay!=null&&sameDay<start)parseClock(recordEndText,offset+1)else sameDay}
                else->{start=now;end=start+recordDuration*60000L}
            }
            val actualStart=start?.coerceAtLeast(now)
            if(actualStart==null||end==null||start<now-60000L||end-actualStart !in 60000L..7200000L){recordPlanError="Geçerli bir başlangıç ve bitiş seç. Kayıt süresi 1–120 dakika olmalı."}
            else if(!scheduleRights){recordPlanError="Kayıt hakkını onaylamalısın."}
            else if(!canRecord||entryPlaybackKey in lockedChannelKeys||!mayPlaySelectedEntry){recordPlanError="Bu yayın kayıt için uygun değil."}
            else if(driveSelectionBusy){recordPlanError="Google hesap yetkilendirmesinin tamamlanmasını bekle."}
            else if(recordTargetMode!="Cihaz"&&recordTargetUri.isBlank()){recordPlanError="USB klasörünü veya Google Drive hesabını seç."}
            else if(currentChannel?.kind=="episode"&&(recordSeason.isBlank()||recordEpisode.isBlank())){recordPlanError="Sezon ve bölüm bilgisi gerekli."}
            else if(backgroundRecordPlan){
                val channel=currentChannel
                if(channel==null||localTimeshiftSource==null||localTimeshiftSource.type in setOf("stalker","stremio")||channel.sourceId in setOf("external-share","haycast-received","haytv-recording")||channel.sourceId.isBlank()){recordPlanError="Bu kaynak arka plan kaydı için uygun değil. Şimdi kaydet ve arka planı kapat seçeneğini kullan."}
                else if(HayTvScheduledRecording.schedule(context,channel.sourceId,channel.id,
                    if(recordPlanMode=="EPG")recordPlanProgram?.title?:channel.name else if(recordPlanMode=="Hızlı"&&channel.kind=="live")guide.currentProgram?.title?:channel.name else channel.name,actualStart,end,
                    HayRecordingMeta(channel.kind,selectedSeries?.name.orEmpty(),recordSeason,recordEpisode,recordYear,recordDate,channel.name),channel.seriesId,recordTargetUri,recordTargetMode)){
                    scheduleStatus=HayTvScheduledRecording.status(context);recordPlans=HayTvScheduledRecording.plans(context);recordPlanDialog=false;toolsDrawer=false;scheduleRights=false;recordPlanProgram=null
                    android.widget.Toast.makeText(context,"Arka plan kayıt planı kaydedildi.",android.widget.Toast.LENGTH_LONG).show()
                }else recordPlanError="Plan oluşturulamadı veya aynı program zaten planlandı. En fazla 20 plan ve aynı anda 4 kayıt desteklenir."
            }
            else if(recordingActive||recordScheduledAt>0L){recordPlanError="Mevcut yerel kayıt devam ediyor. Ek kayıt için arka plan kaydını seç."}
            else if(canVodRecord&&actualStart>now+1000L){recordPlanError="Film/dizi zamanlı kaydı için arka plan seçeneği gerekli."}
            else{
                localRecordTitle=if(recordPlanMode=="EPG")recordPlanProgram?.title.orEmpty() else if(recordPlanMode=="Hızlı"&&currentChannel?.kind=="live")guide.currentProgram?.title?:currentChannel?.name.orEmpty() else currentChannel?.name.orEmpty()
                recordingMeta=HayRecordingMeta(currentChannel?.kind.orEmpty(),selectedSeries?.name.orEmpty(),recordSeason,recordEpisode,recordYear,recordDate,currentChannel?.name.orEmpty())
                localRecordTarget=recordTargetUri
                recordPlanError="";recordPlanDialog=false;toolsDrawer=false;controlsVisible=true;scheduleRights=false;recordPlanProgram=null
                recordingLimit=((end-actualStart)/1000L).toInt()
                recordWallEnd=if(recordPlanMode=="Hızlı")0L else end
                if(actualStart<=now+1000L)beginRecording(recordingLimit)else{recordScheduledAt=android.os.SystemClock.elapsedRealtime()+(actualStart-now);scheduleRemaining=((actualStart-now+999L)/1000L).toInt()}
                recordFocusPulse++
            }
        }){Text("Kaydı planla")}},dismissButton={HayTvTextButton(onClick={recordPlanDialog=false;recordPlanError="";scheduleRights=false;recordPlanProgram=null}){Text("Vazgeç")}})
        if (recordingsDialog) HayTvAlertDialog(onDismissRequest = { recordingsDialog = false }, title = { Text("Kayıtlarım") }, text = {
            LaunchedEffect(recordings.size,recordingDelete){if(recordings.isNotEmpty()&&recordingDelete==null){withFrameNanos{};runCatching{recordListFocus.requestFocus()}}}
            LaunchedEffect(Unit){
                while(true){val next=HayTvScheduledRecording.status(context);val plans=HayTvScheduledRecording.plans(context);if(next!=scheduleStatus||plans!=recordPlans){scheduleStatus=next;recordPlans=plans;recordingRevision++};driveUploadStatuses=recordings.associate{it.id to HayTvDriveRecording.status(context,it.id)};delay(2000L)}
            }
            LazyColumn(Modifier.heightIn(max = 360.dp).focusGroup(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                item {
                    Text(scheduleStatus,fontSize=12.sp,color=HayTextMuted)
                    recordPlans.take(25).forEach{plan->
                        Text(plan.title+" • "+plan.status,color=HayTextMuted,fontSize=11.sp)
                        if(plan.active)HayPlayerKey(Icons.Rounded.Close,"Bu kaydı iptal et",34.dp,Modifier.fillMaxWidth()){HayTvScheduledRecording.cancel(context,plan.id);recordPlans=HayTvScheduledRecording.plans(context);scheduleStatus=HayTvScheduledRecording.status(context)}
                    }
                }
                item { Text("Kayıtları ZIP olarak yedekleyebilir veya Google Drive hesabına aktarabilirsin.",fontSize=11.sp);if(recordExportStatus.isNotBlank())Text(recordExportStatus,fontSize=11.sp);HayPlayerKey(Icons.Rounded.Storage,"Tüm kayıtları yedekle",36.dp,Modifier.fillMaxWidth(),enabled=recordings.isNotEmpty()){recordExportIds=recordings.map{it.id}.toSet();recordingActions.export("HayalOS-kayitlar.zip")} }
                if (recordings.isEmpty()) item { Text("Henüz tamamlanmış kayıt yok.") }
                itemsIndexed(recordings, key = { _,record -> record.id }) { index,record ->
                    if(index==0||recordings[index-1].meta.kind!=record.meta.kind||recordings[index-1].meta.series!=record.meta.series||recordings[index-1].meta.season!=record.meta.season)Text(when(record.meta.kind){"episode"->"Diziler / "+record.meta.series+" / Sezon "+record.meta.season;"movie"->"Filmler";else->"TV kayıtları"},color=HayPurpleBright,fontSize=12.sp,fontWeight=FontWeight.Bold)
                    Row(Modifier.fillMaxWidth().focusGroup(),verticalAlignment = Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                        HayPlayerKey(Icons.Rounded.PlayArrow,(if(record.meta.kind=="episode")record.meta.series+" • Sezon "+record.meta.season+" • "+record.meta.episode else record.title)+" • "+listOf(record.meta.year,record.meta.date).filter{it.isNotBlank()}.joinToString(" / ")+" • "+(record.bytes/1024/1024)+" MB",38.dp,Modifier.weight(1f).then(if(index==0)Modifier.focusRequester(recordListFocus)else Modifier)){
                            val entry = IptvEntry(id = record.id, name = record.title, streamUrl = record.uri, group = "Kayıtlarım", kind = "movie", sourceId = "haytv-recording", versionLabel = if(record.uri.endsWith(".m3u8"))"HLS" else record.uri.substringAfterLast('.').uppercase())
                            allEntries = allEntries.filterNot { it.sourceId == "haytv-recording" && it.id == record.id } + entry
                            recordingsDialog = false; openEntry(entry)
                        }
                        HayPlayerKey(Icons.Rounded.Storage,"Yedekle",38.dp,Modifier.widthIn(min=78.dp)){recordExportIds=setOf(record.id);recordingActions.export("HayalOS-"+record.id+".zip")}
                        HayPlayerKey(Icons.Rounded.Delete,"Sil",38.dp,Modifier.widthIn(min=74.dp)){recordingDelete=record}
                    }
                    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(6.dp)){
                        HayPlayerKey(Icons.Rounded.Storage,"Drive’a aktar / yeniden dene",32.dp,Modifier.weight(1f),enabled=!driveSelectionBusy){recordingActions.chooseDrive(record.id)}
                        Text(driveUploadStatuses[record.id].orEmpty(),fontSize=10.sp,color=HayTextMuted,modifier=Modifier.weight(1f))
                    }
                }
            }
        }, confirmButton = { HayTvTextButton(onClick = { recordingsDialog = false }) { Text("Kapat") } })
        recordingDelete?.let { record -> HayTvAlertDialog(onDismissRequest = { recordingDelete = null }, title = { Text("Kayıt silinsin mi?") }, text = { Text(record.title) }, confirmButton = {
            LaunchedEffect(record.id){withFrameNanos{};runCatching{recordDeleteFocus.requestFocus()}}
            HayTvTextButton(modifier=Modifier.focusRequester(recordDeleteFocus),onClick = {
                recordingDelete = null
                if(currentChannel?.sourceId=="haytv-recording"&&currentChannel?.id==record.id){playbackRequested=false;player.stop();player.clearMediaItems()}
                scope.launch{
                    val removed=withContext(Dispatchers.IO){HayTvRecordings.delete(context,record.id)}
                    if(removed){allEntries=allEntries.filterNot{it.sourceId=="haytv-recording"&&it.id==record.id};recordings=recordings.filterNot{it.id==record.id};recordingRevision++}
                    else android.widget.Toast.makeText(context,"Kayıt silinemedi.",android.widget.Toast.LENGTH_SHORT).show()
                }
            }) { Text("Sil") }
        }, dismissButton = { HayTvTextButton(onClick = { recordingDelete = null }) { Text("Vazgeç") } }) }
        if (favoriteMosaicDialog) {
            val candidates = allEntries.filter { entry ->
                entry.kind in setOf("live", "radio") && entry.streamUrl.isNotBlank() && !isEntryLocked(entry) &&
                    IptvVault.isFavorite(favorites, entry.id, entry.sourceId) &&
                    sources.firstOrNull { it.id == entry.sourceId }?.let { source ->
                        HAYALOS_BUILTIN_IPTV_SOURCES.none { it.id == source.id } || HayTvSourceConsent.builtInAllowed(context, source)
                    } == true
            }.sortedBy { it.name.lowercase(Locale("tr", "TR")) }
            val byKey = candidates.associateBy { it.sourceId + "|" + it.id }
            val ordered = HayTvGuidePolicy.orderFavoriteKeys(candidates.map { it.sourceId + "|" + it.id }, favoriteOrderKeys).mapNotNull(byKey::get)
            HayTvFavoriteMosaic(ordered, currentChannel, onSelect = { entry -> favoriteMosaicDialog = false; openEntry(entry) },
                onDismiss = { favoriteMosaicDialog = false })
        }
        if (epgReminderListDialog && favoriteProfile == HayalProfile.MAIN)
            HayTvReminderListDialog(onDismiss = { epgReminderListDialog = false })
        epgReminderSelection?.takeIf { favoriteProfile == HayalProfile.MAIN }?.let { (entry, program) ->
            HayTvReminderEditDialog(entry, program, onDismiss = { epgReminderSelection = null }, onSaved = {
                epgReminderSelection = null
                android.widget.Toast.makeText(context, "Program hatırlatıcısı planlandı.", android.widget.Toast.LENGTH_LONG).show()
            })
        }
        if (fullGuideDialog) HayTvAlertDialog(
            onDismissRequest = { fullGuideDialog = false }, title = { Text("Tüm kanal programları") },
            text = { Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    HayTvTextButton(onClick = { guideDayOffset = (guideDayOffset - 1).coerceAtLeast(-7) }) { Text("‹") }
                    Text(SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(guide.guideDayStart)), modifier = Modifier.weight(1f))
                    HayTvTextButton(onClick = { guideDayOffset = (guideDayOffset + 1).coerceAtMost(7) }) { Text("›") }
                }
                HayalGatedTextField(value = fullGuideSearch, onValueChange = { fullGuideSearch = it }, label = { Text("Kanal / program ara") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                if (guide.fullGuideEntries.isEmpty()) Text("Bu tarihte eşleşen program yok.")
                LazyColumn(Modifier.heightIn(max = 340.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    items(guide.fullGuideEntries) { (entry, schedule) ->
                        Column(Modifier.fillMaxWidth()) {
                            HayTvTextButton(onClick = { fullGuideDialog = false; epgDialog = true; openEntry(entry) }) { Text(entry.name, fontWeight = FontWeight.Bold) }
                            schedule.forEach { program ->
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Text(SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(program.startMillis)) + "  " + program.title, color = HayTextMuted, fontSize = 11.sp, modifier = Modifier.weight(1f).padding(start = 10.dp, bottom = 3.dp))
                                    if (favoriteProfile == HayalProfile.MAIN && !isEntryLocked(entry) &&
                                        program.startMillis > guide.guideNow && hayEpgChannelMatches(program, entry)) {
                                        HayTvTextButton(onClick = {
                                            fullGuideDialog = false
                                            epgReminderSelection = entry to program
                                        }) { Text("Hatırlat", fontSize = 11.sp) }
                                    }
                                }
                            }
                        }
                    }
                }
            } }, confirmButton = { HayTvTextButton(onClick = { fullGuideDialog = false }) { Text("Kapat") } }
        )
        if (playbackStatsDialog) HayTvAlertDialog(onDismissRequest = { playbackStatsDialog = false }, title = { Text("Yayın istatistikleri") }, text = { Text(playbackStats, modifier = Modifier.verticalScroll(rememberScrollState())) }, confirmButton = { HayTvTextButton(onClick = { playbackStatsDialog = false }) { Text("Kapat") } })
        if (categoryDialog) HayTvAlertDialog(
            onDismissRequest = { categoryDialog = false }, title = { Text("Kategoriler") },
            text = { LazyColumn(Modifier.heightIn(max = 360.dp)) {
                items(visibleCategoryItems) { item -> HayTvTextButton(onClick = { category = item.filterKey; categoryDialog = false; browseChannelIndex = 0; browseFocusSignal += 1 }, modifier = Modifier.fillMaxWidth()) { Text(item.title + " • " + item.count) } }
            } }, confirmButton = { HayTvTextButton(onClick = { categoryDialog = false }) { Text("Kapat") } }
        )
        if (searchDialog) HayTvAlertDialog(
            onDismissRequest = { searchDialog = false }, containerColor = HayPanel,
            title = { Text("İçerik ara", color = Color.White) },
            text = { HayalGatedTextField(value = searchText, onValueChange = { searchText = it }, modifier = Modifier, label = { Text("Kanal, film, dizi veya tür") }, singleLine = true) },
            confirmButton = { HayTvTextButton(onClick = { searchDialog = false }) { Text("Tamam") } }
        )
        if (epgDialog && mediaMode == "live") {
            Box(Modifier.fillMaxSize()) {
                Box(
                    Modifier.fillMaxSize()
                        .background(Color.Black.copy(alpha = .08f))
                        .focusProperties { canFocus = false }
                        .clickable { epgDialog = false }
                )
                Column(
                    Modifier.align(Alignment.CenterEnd)
                        .fillMaxHeight()
                        .width(if (wide) (playerMaxWidth * .30f).coerceIn(215.dp, 340.dp) else minOf(playerMaxWidth * .74f, 255.dp))
                        .padding(top = 5.dp, bottom = 5.dp)
                        .clip(RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp))
                        .background(if (LocalApprovedPlayerLayout.current == HayTvApprovedPlayerLayout.IVORY)
                            Brush.verticalGradient(listOf(Color(0xEC243141), Color(0xED111B28))) else hayPlayerGlassBrush())
                        .border(1.dp, Color(0x667E94A8), RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp))
                        .padding(horizontal = 9.dp, vertical = 7.dp)
                ) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("YAYIN AKIŞI", color = Color.White, fontSize = if (wide) 12.sp else 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                            Text(currentChannel?.name ?: "Kanal seçilmedi", color = HayPlayerGold, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        HayPlayerKey(Icons.Rounded.Close, "", 27.dp, Modifier.focusRequester(epgCloseFocusRequester), description = "EPG kapat") { epgDialog = false }
                    }
                    val upcomingPrograms = guide.selectedDayPrograms
                    LazyColumn(Modifier.weight(1f).fillMaxWidth().focusGroup(),
                        verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Divider(color = Color.White.copy(.16f))
                    Spacer(Modifier.height(4.dp))
                    if (guide.currentProgram != null) {
                        Text("ŞİMDİ YAYINDA", color = Color(0xFF75DDBA), fontSize = 9.sp, fontWeight = FontWeight.Black, letterSpacing = .8.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(guide.currentProgram.title, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text(
                            "${SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(guide.currentProgram.startMillis))} – ${SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(guide.currentProgram.endMillis))}",
                            color = HayTextMuted, fontSize = 10.sp
                        )
                        val progress = ((guide.guideNow - guide.currentProgram.startMillis).toDouble() / (guide.currentProgram.endMillis - guide.currentProgram.startMillis).coerceAtLeast(1L)).toFloat().coerceIn(0f, 1f)
                        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(3.dp), color = HayPlayerGold)
                    } else {
                        Text("Şu anda yayın bilgisi yok.", color = HayTextMuted, fontSize = 11.sp)
                    }
                    if (guide.nextProgram != null) {
                        Spacer(Modifier.height(4.dp))
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
                                .background(Color.White.copy(.06f)).padding(5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.SkipNext, null, tint = HayPlayerGold, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Column(Modifier.weight(1f)) {
                                Text("SIRADAKİ", color = HayPlayerGold, fontSize = 8.sp, fontWeight = FontWeight.Black)
                                Text(guide.nextProgram.title, color = Color.White, fontSize = 11.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                    Spacer(Modifier.height(5.dp))
                    Divider(color = Color.White.copy(.12f))
                    Spacer(Modifier.height(4.dp))
                    Text("PROGRAM AKIŞI", color = HayTextMuted, fontSize = 9.sp, fontWeight = FontWeight.Black, letterSpacing = .8.sp)
                    Spacer(Modifier.height(3.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        HayPlayerKey(Icons.Rounded.ChevronLeft, "", 25.dp, enabled = guideDayOffset > -7, description = "Önceki gün") { guideDayOffset = (guideDayOffset - 1).coerceAtLeast(-7) }
                        Text(SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(guide.guideDayStart)), color = Color.White, modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                        HayPlayerKey(Icons.Rounded.ChevronRight, "", 25.dp, enabled = guideDayOffset < 7, description = "Sonraki gün") { guideDayOffset = (guideDayOffset + 1).coerceAtMost(7) }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        HayPlayerKey(null, "Bugün", 25.dp) { guideDayOffset = 0; guideSearch = "" }
                        HayPlayerKey(null, "Tüm kanallar", 25.dp) { fullGuideDialog = true }
                        if (favoriteProfile == HayalProfile.MAIN)
                            HayPlayerKey(Icons.Rounded.Notifications, "", 25.dp, description = "Hatırlatıcılar") { epgReminderListDialog = true }
                    }
                    HayalGatedTextField(value = guideSearch, onValueChange = { guideSearch = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("Program ara", fontSize = 10.sp) })

                            }
                        }
                    if (upcomingPrograms.isEmpty()) item {
                        Text(if (epgLoading) "Program rehberi yükleniyor…" else epgError.ifBlank { "Bu kanal için EPG programı bulunamadı." }, color = HayTextMuted, fontSize = 11.sp)
                        if (!epgLoading) HayTvTextButton(onClick = { guideSource?.let { epgCache.remove(it) }; epgRefreshSignal += 1 }) { Text("EPG'yi yenile") }
                    } else {

                            items(upcomingPrograms) { program ->
                                val archiveUrl = currentChannel?.let { hayTvArchiveUrl(it, program, guide.guideNow, guideSource) }
                                var programFocused by remember(program.channelId, program.startMillis) { mutableStateOf(false) }
                                Row(
                                    Modifier.fillMaxWidth()
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(
                                            when {
                                                programFocused -> Color(0x556A573B)
                                                program == guide.currentProgram -> Color(0x222FBD91)
                                                else -> Color.Transparent
                                            }
                                        )
                                        .border(
                                            if (programFocused) 1.dp else 0.dp,
                                            if (programFocused) Color.White else Color.Transparent,
                                            RoundedCornerShape(9.dp)
                                        )
                                        .onFocusChanged { programFocused = it.isFocused }
                                        .then(if (archiveUrl != null) Modifier.clickable { recordingActive = false; localTimeshiftEnabled = false; localTimeshiftUrl = null; archiveSelection = archiveUrl to program.title; epgDialog = false; controlsVisible = false } else if(program.endMillis>System.currentTimeMillis()&&canLocalTimeshift)Modifier.clickable {recordPlanProgram=program;recordPlanMode="EPG";recordPlanError="";scheduleRights=false;recordTargetMode="Cihaz";recordTargetUri="";epgDialog=false;recordPlanDialog=true}else Modifier.focusable())
                                        .padding(horizontal = 5.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(program.startMillis)),
                                        color = if (program == guide.currentProgram) Color(0xFF75DDBA) else HayPlayerGold,
                                        fontSize = 10.sp, fontWeight = FontWeight.Bold,
                                        modifier = Modifier.width(36.dp)
                                    )
                                    Box(
                                        Modifier.width(2.dp).height(19.dp)
                                            .clip(RoundedCornerShape(2.dp))
                                            .background(if (program == guide.currentProgram) Color(0xFF75DDBA) else Color.White.copy(.14f))
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        program.title + if (archiveUrl != null) " • Arşiv" else if(program.endMillis>System.currentTimeMillis()&&canLocalTimeshift)" • Kayıt planla" else "",
                                        color = if (program == guide.currentProgram) Color.White else HayTextMuted,
                                        fontSize = 11.sp, fontWeight = if (program == guide.currentProgram) FontWeight.SemiBold else FontWeight.Normal,
                                        maxLines = 2, overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    val reminderEntry = currentChannel
                                    if (favoriteProfile == HayalProfile.MAIN && reminderEntry != null && !isEntryLocked(reminderEntry) &&
                                        program.startMillis > guide.guideNow && hayEpgChannelMatches(program, reminderEntry)) {
                                        HayTvIconButton(onClick = { epgReminderSelection = reminderEntry to program }, modifier = Modifier.size(32.dp)) {
                                            Icon(Icons.Rounded.Notifications, contentDescription = "Programı hatırlat: " + program.title, tint = HayPlayerGold, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                    }
                    }
                }
            }
        }

        }

        HayTvUiSection {
        if (controlsVisible && toolsDrawer) {
            Box(Modifier.fillMaxSize()) {
                Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = .40f)).focusProperties { canFocus = false }.clickable { toolsDrawer = false })
                Column(Modifier.align(Alignment.CenterEnd).fillMaxHeight().width(minOf(playerMaxWidth * .86f, if (wide) 410.dp else 345.dp))
                    .padding(7.dp).shadow(9.dp, RoundedCornerShape(13.dp)).clip(RoundedCornerShape(13.dp))
                    .background(if (LocalApprovedPlayerLayout.current == HayTvApprovedPlayerLayout.IVORY)
                        Brush.verticalGradient(listOf(Color(0xF5233345), Color(0xFA111B28))) else hayPlayerPanelBrush())
                    .border(1.dp, Color(0xFF64788D), RoundedCornerShape(13.dp)).padding(10.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text("Player araçları", modifier = Modifier.weight(1f), color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        HayPlayerKey(Icons.Rounded.Close, "", 32.dp, Modifier.focusRequester(toolsFirstFocusRequester), description = "Kapat") { toolsDrawer = false }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).focusGroup(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        listOf("Görüntü", "Yayın", "Kütüphane", "Sistem").forEachIndexed { index, title ->
                            HayPlayerKey(null, title, 30.dp, selected = adaptiveToolsTab == index) { adaptiveToolsTab = index }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    key(adaptiveToolsTab) {
                        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            val actions = mutableListOf<Triple<ImageVector, String, () -> Unit>>()
                            fun ToolAction(icon: ImageVector, title: String, subtitle: String = "", action: () -> Unit) {
                                actions.add(Triple(icon, title, action))
                            }
                            when (adaptiveToolsTab) {
                                0 -> {
                                    val visualTools = listOf<Triple<ImageVector, String, () -> Unit>>(
                                        Triple(Icons.Rounded.Star, if (currentChannel?.let { IptvVault.isFavorite(favorites, it.id, it.sourceId) } == true) "Favoriden çıkar" else "Favoriye ekle", { dispatchRemoteAction("favorite_toggle"); Unit }),
                                        Triple(Icons.Rounded.Tv, "Ekran oranı", { cycleAspectMode() }),
                                        Triple(Icons.Rounded.ClosedCaption, "Altyazı", { openTrackPicker(C.TRACK_TYPE_TEXT, "Altyazı") }),
                                        Triple(Icons.Rounded.Audiotrack, "Ses dili", { openTrackPicker(C.TRACK_TYPE_AUDIO, "Ses dili") }),
                                        Triple(Icons.Rounded.HighQuality, "Kalite", { openTrackPicker(C.TRACK_TYPE_VIDEO, "Görüntü kalitesi") }),
                                        Triple(Icons.Rounded.Speed, "${playbackSpeed}x Hız", { dispatchRemoteAction("speed"); Unit }),
                                        Triple(Icons.Rounded.PictureInPictureAlt, "Mini ekran", { dispatchRemoteAction("pip"); Unit }),
                                        Triple(Icons.Rounded.GridView, "Çoklu ekran", {
                                            val liveEntries = allEntries.filter { it.kind == "live" && !hayIsRadioEntry(it) && it.streamUrl.isNotBlank() && !isEntryLocked(it) }
                                            if (liveEntries.size >= 2) { resumeAfterMultiView = activePlayerIsPlaying(); pauseActivePlayer(); multiViewDialog = true }
                                            else playbackError = "Çoklu ekran için en az iki kilitsiz canlı kanal gerekli."
                                        }),
                                        Triple(if (playerControlsLocked) Icons.Rounded.LockOpen else Icons.Rounded.Lock, if (playerControlsLocked) "Kilidi aç" else "Kontrol kilidi", { dispatchRemoteAction("lock_controls"); Unit })
                                    )
                                    visualTools.chunked(3).forEach { row ->
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                            row.forEach { (icon, label, action) ->
                                                HayPlayerToolTile(icon, label, "", Modifier.weight(1f), enabled = !playerControlsLocked || label == "Kilidi aç") {
                                                    if (label == "Kilidi aç" || label == "Kontrol kilidi" || label.contains("Hız") || label == "Ekran oranı" || label.startsWith("Favori")) action()
                                                    else { toolsDrawer = false; action() }
                                                }
                                            }
                                        }
                                    }
                                }
                                1 -> if (playerControlsLocked) Text("Önce kontrol kilidini açın.", color = HayTextMuted) else {
                        if (needsPortalResolution) {
                            ToolAction(Icons.Rounded.Refresh, "Portal yayınını yenile", "Yetkili sağlayıcıdan yeni yayın bağlantısı al") { portalAutoRefreshed = false; portalResolutionAttempt += 1 }
                        }
                        if ((canRecord && entryPlaybackKey !in lockedChannelKeys) || recordingActive) {
                            ToolAction(Icons.Rounded.FiberManualRecord, if (recordingActive) "Kayıt kontrolleri" else "Yayını kaydet", "İzinli şifresiz HLS • 2 saat / 2 GB") {
                                if(!recordingActive){scheduleRights=false;recordPlanMode="Hızlı";recordTargetMode="Cihaz";recordTargetUri="";recordPlanDialog=true}
                                toolsDrawer=false;controlsVisible=true;recordFocusPulse++
                            }
                            if(canRecord)ToolAction(Icons.Rounded.Schedule,"Zamanlı / EPG kaydı","Başlangıç, bitiş ve hedef klasörü"){recordPlanMode="Saat";scheduleRights=false;recordTargetMode="Cihaz";recordTargetUri="";recordPlanDialog=true}
                            if(recordScheduledAt>0L)ToolAction(Icons.Rounded.Close,"Planlanan kaydı iptal et"){recordScheduledAt=0L;scheduleRemaining=0;recordWallEnd=0L}
                        }
                        if ((canLocalTimeshift || localTimeshiftEnabled) && !recordingActive) {
                            ToolAction(Icons.Rounded.History, if (localTimeshiftEnabled) "Yerel Timeshift durdur" else "Yerel Timeshift başlat", if (localTimeshiftEnabled && localTimeshiftUrl == null) "Tampon hazırlanıyor" else "Şifresiz HLS • En fazla 10 dakika / 128 MB") {
                                if (localTimeshiftEnabled) { localTimeshiftUrl = null; localTimeshiftEnabled = false } else localTimeshiftEnabled = true
                            }
                        }
                        if (archiveSelection != null || player.isCurrentMediaItemLive && player.isCurrentMediaItemSeekable) {
                            ToolAction(Icons.Rounded.LiveTv, "Canlı yayına dön", "Arşivden veya canlı yayın tamponundan çık") {
                                if (archiveSelection != null) archiveSelection = null else player.seekToDefaultPosition()
                            }
                        }
                        if (archiveSelection == null && !localTimeshiftEnabled && alternateIndex + 1 < playbackUrls.size) {
                            ToolAction(Icons.Rounded.PlayArrow, "Alternatif yayın", "Sağlayıcının sunduğu diğer akış") { latestAlternate.value() }
                        }
                        ToolAction(Icons.Rounded.Info, "Yayın istatistikleri", "Codec, çözünürlük, FPS, tampon ve hata kodu") { playbackStatsDialog = true }
                        if (currentChannel?.kind in setOf("movie", "episode")) {
                            ToolAction(Icons.Rounded.Subtitles, "Harici altyazı ekle", "SRT, ASS, SSA, VTT, TTML") { subtitlePickKey = entryPlaybackKey; externalSubtitlePicker.launch(arrayOf("*/*")) }
                            if (externalSubtitle != null) ToolAction(Icons.Rounded.Close, "Harici altyazıyı kaldır", "Mevcut konumu koru") { subtitleResumePosition = player.currentPosition.coerceAtLeast(0L); externalSubtitle = null }
                        }
                        ToolAction(Icons.Rounded.Subtitles, "Canlı altyazı ve çeviri", "İsteğe bağlı konuşma tanıma") { captionDialog = true }

                                }
                                2 -> if (playerControlsLocked) Text("Önce kontrol kilidini açın.", color = HayTextMuted) else {
                                    ToolAction(Icons.Rounded.List, "Kütüphanem", "Dosyalar, devam et, kataloglar, kaynaklar") { libraryDialog = true }
                                    ToolAction(Icons.Rounded.History, "İzleme geçmişi") { historyDialog = true }
                                    ToolAction(Icons.Rounded.Folder, "Kayıtlarım") { recordingsDialog = true }
                                    ToolAction(Icons.Rounded.GridView, "Favori mozaiği", "TV ve radyo logoları") { favoriteMosaicDialog = true }
                                    if (favoriteProfile == HayalProfile.MAIN)
                                        ToolAction(Icons.Rounded.Notifications, "Program hatırlatıcıları", "Planla ve iptal et") { epgReminderListDialog = true }
                                    ToolAction(Icons.Rounded.FileDownload, "Gelen dosyalar") { libraryDialog = true }
                                }
                                else -> if (playerControlsLocked) Text("Önce kontrol kilidini açın.", color = HayTextMuted) else {
                        ToolAction(Icons.Rounded.Save, "Kaynak ve favori yedekleme", "Şifreli dışa aktar / geri yükle") { backupStatus = ""; backupDialog = true }
                        ToolAction(Icons.Rounded.Cast, "Google Cast / Chromecast", "Cihaz seç ve yayını gönder") {
                            if (visiblePlaybackUrl.isNotBlank()) castDialog = true
                            else playbackError = "Önce erişim izni olan bir içerik seçin."
                        }
                        ToolAction(Icons.Rounded.Cast, "HayCast bağlantı ve izinleri", "Telefon ve tablet kontrolü") { val navigate=onOpenHayCast?:onBack; if(!minimizeRadioTo(navigate))navigate() }
                        ToolAction(Icons.Rounded.Settings, "Player ayarları", "Oynatma ve görünüm seçenekleri") { settingsDialog = true }
                                    ToolAction(Icons.Rounded.Settings, "Kumanda ayarları") { adaptiveSettingsSection = "remote"; settingsDialog = true }
                                    ToolAction(Icons.Rounded.Star, "Favori sırası") { adaptiveSettingsSection = "favorites"; settingsDialog = true }
                                    ToolAction(Icons.Rounded.Lock, "Ebeveyn PIN") { pinInput = ""; pinError = ""; pinSetupDialog = true }
                                    ToolAction(Icons.Rounded.Search, "Ara", "Kanal, film, dizi, radyo") { searchDialog = true }
                                    ToolAction(Icons.Rounded.Timer, "Uyku zamanlayıcısı", if (sleepTimerMinutes == 0) "Kapalı" else "$sleepTimerMinutes dakika") { adaptiveSettingsSection = "sleep"; settingsDialog = true }
                                }
                            }
                            actions.chunked(3).forEach { row ->
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                    row.forEach { (icon, label, action) -> HayPlayerToolTile(icon, label, "", Modifier.weight(1f)) { toolsDrawer = false; action() } }
                                    repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                                }
                            }
                        }
                    }
                }
            }
        }
        if (controlsVisible && libraryDialog) {
            Box(Modifier.fillMaxSize()) {
                Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.48f)).focusProperties { canFocus = false }.clickable { libraryDialog = false })
                Column(
                    Modifier.align(Alignment.CenterEnd).fillMaxHeight()
                        .width(minOf(playerMaxWidth * .90f, (if (wide) 390.dp else 310.dp) * uiScale))
                        .clip(RoundedCornerShape(topStart = 20.dp, bottomStart = 20.dp))
                        .background(Brush.linearGradient(listOf(Color(0xF02B1D45), Color(0xF00D1320), Color(0xF01B1630))))
                        .border(1.2.dp, HayPurpleBright.copy(.48f), RoundedCornerShape(topStart = 20.dp, bottomStart = 20.dp))
                        .shadow(18.dp, RoundedCornerShape(topStart = 20.dp, bottomStart = 20.dp))
                        .padding(horizontal = 15.dp, vertical = 14.dp)
                ) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("KÜTÜPHANEM", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black, letterSpacing = .8.sp)
                            Text("İçeriklerin ve kayıtlı kaynakların", color = HayTextMuted, fontSize = 10.sp)
                        }
                        HayTvIconButton(onClick = { libraryDialog = false }, modifier = Modifier.focusRequester(libraryFirstFocusRequester)) { Icon(Icons.Rounded.Close, "Kapat", tint = Color.White) }
                    }
                    Divider(color = Color.White.copy(.12f))
                    Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("HAYCAST İLE GELEN DOSYALAR", color = HayPurpleBright, fontSize = 10.sp, fontWeight = FontWeight.Black)
                        val storageLimit = HayCastFileTransferStore.MAX_STORED_BYTES.toFloat()
                        Text("Depolama  •  ${"%.1f".format(Locale.getDefault(), receivedMediaBytes / (1024f * 1024f))} MB / 1024 MB", color = HayTextMuted, fontSize = 10.sp)
                        Box(Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(8.dp)).background(Color.White.copy(.10f))) {
                            Box(Modifier.fillMaxWidth((receivedMediaBytes.toFloat() / storageLimit).coerceIn(0f, 1f)).fillMaxHeight()
                                .background(Brush.horizontalGradient(listOf(HayPurple, HayPurpleBright))))
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            listOf("Tümü", "Video", "Ses", "Görsel").forEach { filter ->
                                HayTvTextButton(
                                    onClick = { receivedMediaFilter = filter },
                                    contentPadding = PaddingValues(horizontal = 7.dp, vertical = 0.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(filter, color = if (receivedMediaFilter == filter) HayPurpleBright else HayTextMuted,
                                        fontSize = 9.sp, fontWeight = if (receivedMediaFilter == filter) FontWeight.Bold else FontWeight.Normal)
                                }
                            }
                        }
                        if (receivedMediaFiles.isEmpty()) {
                            Text("Telefonundan aktardığın medya dosyaları burada görünür.", color = HayTextMuted, fontSize = 11.sp)
                        } else if (filteredReceivedMediaFiles.isEmpty()) {
                            Text("Bu kategoride dosya yok.", color = HayTextMuted, fontSize = 11.sp)
                        } else {
                            filteredReceivedMediaFiles.forEach { file ->
                                val extension = file.extension.lowercase(Locale.ROOT)
                                val isImageFile = extension in setOf("jpg", "jpeg", "png", "webp", "gif", "bmp")
                                Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                                    if (isImageFile) {
                                        AsyncImage(
                                            model = file,
                                            contentDescription = file.name,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.size(width = 58.dp, height = 42.dp).clip(RoundedCornerShape(7.dp))
                                        )
                                     } else {
                                         val isAudioFile = extension in setOf("mp3", "m4a", "aac", "ogg", "opus", "wav", "flac")
                                         Box(Modifier.size(width = 58.dp, height = 42.dp).clip(RoundedCornerShape(7.dp))
                                             .background(Color.White.copy(.08f)), contentAlignment = Alignment.Center) {
                                             Text(if (isAudioFile) "♫" else "▶",
                                                 color = HayPurpleBright, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                         }
                                     }
                                     HayTvTextButton(
                                         onClick = {
                                             if (isImageFile) {
                                                 receivedPreviewImage = file
                                             } else {
                                                 val isAudioFile = extension in setOf("mp3", "m4a", "aac", "ogg", "opus", "wav", "flac")
                                                 libraryDialog = false
                                                 val displayTitle = file.name.substringAfter('-', file.name)
                                                 val localEntry = IptvEntry(
                                                     id = "haycast_file:${file.name}",
                                                     name = displayTitle,
                                                     streamUrl = android.net.Uri.fromFile(file).toString(),
                                                     group = "HayCast Gelenler",
                                                     kind = if (isAudioFile) "radio" else "movie",
                                                     sourceId = "haycast-received"
                                                 )
                                                 openEntry(localEntry)
                                                 controlsVisible = false
                                             }
                                         },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Column(Modifier.fillMaxWidth()) {
                                            Text(file.name.substringAfter('-', file.name), color = Color.White, maxLines = 1)
                                            Text("${(file.length() / (1024 * 1024)).coerceAtLeast(1)} MB • Oynatmak için seç", color = HayTextMuted, fontSize = 9.sp)
                                        }
                                    }
                                    HayTvTextButton(onClick = { receivedDeleteCandidate = file }) {
                                        Text("Sil", color = Color(0xFFFF9A9A), fontSize = 10.sp)
                                    }
                                }
                            }
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            Text("${filteredReceivedMediaFiles.size} dosya", color = HayTextMuted, fontSize = 9.sp,
                                modifier = Modifier.align(Alignment.CenterVertically))
                            HayTvTextButton(onClick = { receivedMediaFiles = HayTvPhoneRemote.receivedMediaFiles() }) {
                                Text("Listeyi yenile", color = HayPurpleBright, fontSize = 10.sp)
                            }
                        }
                        Divider(color = Color.White.copy(.12f))
                        HayTvTextButton(onClick = { libraryDialog = false; recordingsDialog = true }, modifier = Modifier.fillMaxWidth()) { Text("Kayıtlarım", color = HayPurpleBright) }
                        Text("İZLEMEYE DEVAM ET", color = HayPurpleBright, fontSize = 10.sp, fontWeight = FontWeight.Black)
                        val continueItems = recentEntries.filter { it.kind == "movie" || it.kind == "episode" }
                        if (continueItems.isEmpty()) Text("Henüz devam eden film veya dizi yok.", color = HayTextMuted, fontSize = 11.sp)
                        continueItems.forEach { entry ->
                            HayTvTextButton(onClick = { libraryDialog = false; openEntry(entry) }, modifier = Modifier.fillMaxWidth()) {
                                Text(entry.name + "  •  Devam et", color = Color.White, modifier = Modifier.fillMaxWidth(), maxLines = 1)
                            }
                        }
                        Divider(color = Color.White.copy(.12f))
                        Text("FİLM VE DİZİ KATALOGLARI", color = HayPurpleBright, fontSize = 10.sp, fontWeight = FontWeight.Black)
                        val catalogItems = remember(allEntries) { allEntries.filter { it.kind == "movie" || it.kind == "series" }.distinctBy { it.sourceId + "|" + it.id } }
                        if (catalogItems.isEmpty()) Text("Katalog içeriği bulunamadı. Kaynak ekleyin veya seçin.", color = HayTextMuted, fontSize = 11.sp)
                        val catalogPageSize = 100
                        var catalogPage by remember(catalogItems.size) { mutableIntStateOf(0) }
                        val catalogPages = ((catalogItems.size.toLong() + catalogPageSize - 1) / catalogPageSize).toInt().coerceAtLeast(1)
                        val safePage = catalogPage.coerceIn(0, catalogPages - 1)
                        Text("${catalogItems.size} içerik • Sayfa ${safePage + 1}/$catalogPages", color = HayTextMuted, fontSize = 11.sp)
                        Row {
                            HayTvTextButton(onClick = { catalogPage = (safePage - 1).coerceAtLeast(0) }, enabled = safePage > 0) { Text("Önceki") }
                            HayTvTextButton(onClick = { catalogPage = (safePage + 1).coerceAtMost(catalogPages - 1) }, enabled = safePage < catalogPages - 1) { Text("Sonraki") }
                        }
                        catalogItems.subList(safePage * catalogPageSize, minOf(catalogItems.size, (safePage + 1) * catalogPageSize)).forEach { entry ->
                            HayTvTextButton(onClick = { libraryDialog = false; openEntry(entry) }, modifier = Modifier.fillMaxWidth()) {
                                Text((if (entry.kind == "series") "Dizi • " else "Film • ") + entry.name, color = Color.White, modifier = Modifier.fillMaxWidth(), maxLines = 1)
                            }
                        }
                        Divider(color = Color.White.copy(.12f))
                        Text("KAYNAKLAR", color = HayPurpleBright, fontSize = 10.sp, fontWeight = FontWeight.Black)
                        if (sources.isEmpty()) Text("Henüz kayıtlı kaynak yok.", color = HayTextMuted, fontSize = 11.sp)
                        sources.forEach { source ->
                            HayTvTextButton(onClick = {
                                activeSourceId = source.id
                                channels = when (mediaMode) {
                                    "movie" -> allEntries.filter { it.sourceId == source.id && it.kind == "movie" }
                                    "series" -> allEntries.filter { it.sourceId == source.id && it.kind == "series" }
                                    "radio" -> allEntries.filter { it.sourceId == source.id && hayIsRadioEntry(it) }
                                    else -> allEntries.filter { it.sourceId == source.id && it.kind == "live" && !hayIsRadioEntry(it) }
                                }
                                category = "Tümü"
                                channelIndex = 0
                                libraryDialog = false
                            }, modifier = Modifier.fillMaxWidth()) {
                                Text(source.name + if (source.id == activeSourceId) "  •  Seçili" else "", color = Color.White, modifier = Modifier.fillMaxWidth(), maxLines = 1)
                            }
                        }
                    }
                    Divider(color = Color.White.copy(.12f))
                    HayTvTextButton(onClick = { libraryDialog = false; sourceListDialog = true }, modifier = Modifier.fillMaxWidth()) { Text("Kaynakları yönet", color = HayPurpleBright) }
                    HayTvTextButton(onClick = { libraryDialog = false; historyDialog = true }, modifier = Modifier.fillMaxWidth()) { Text("İzleme geçmişi", color = HayPurpleBright) }
                }
            }
        }

        }

        HayTvUiSection {
        receivedPreviewImage?.let { previewFile ->
            HayTvAlertDialog(
                onDismissRequest = { receivedPreviewImage = null },
                containerColor = HayPanel,
                title = { Text(previewFile.name.substringAfter('-', previewFile.name), color = Color.White, maxLines = 1) },
                text = {
                    AsyncImage(
                        model = previewFile,
                        contentDescription = previewFile.name,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp)
                    )
                },
                confirmButton = { HayTvTextButton(onClick = { receivedPreviewImage = null }) { Text("Kapat") } }
            )
        }
        receivedDeleteCandidate?.let { candidate ->
            HayTvAlertDialog(
                onDismissRequest = { receivedDeleteCandidate = null },
                containerColor = HayPanel,
                title = { Text("Dosya silinsin mi?", color = Color.White) },
                text = { Text(candidate.name.substringAfter('-', candidate.name), color = HayTextMuted) },
                confirmButton = {
                    HayTvTextButton(onClick = {
                        val storedName = candidate.name.substringAfter('-', candidate.name)
                        runCatching { HayTvPhoneRemote.deleteReceivedMediaFile(storedName) }
                        receivedMediaFiles = HayTvPhoneRemote.receivedMediaFiles()
                        receivedDeleteCandidate = null
                    }) { Text("Sil", color = Color(0xFFFF9A9A)) }
                },
                dismissButton = { HayTvTextButton(onClick = { receivedDeleteCandidate = null }) { Text("Vazgeç") } }
            )
        }
        if (historyDialog) HayTvAlertDialog(
            onDismissRequest = { historyDialog = false }, containerColor = HayPanel,
            title = { Text("Son izlenenler", color = Color.White) },
            text = { Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                if (recentEntries.isEmpty()) Text("Henüz izleme geçmişi yok.", color = HayTextMuted)
                recentEntries.forEachIndexed { index, entry ->
                    HayTvTextButton(onClick = { historyDialog = false; openEntry(entry) }) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text("${index + 1}.", color = HayPurpleBright, modifier = Modifier.width(28.dp))
                            Column(Modifier.weight(1f)) {
                                Text(entry.name, color = Color.White, maxLines = 1)
                                Text(entry.group.ifBlank { entry.kind.uppercase() }, color = HayTextMuted, fontSize = 10.sp)
                            }
                            if (entry.kind != "live") Text("Devam et", color = HayPurpleBright, fontSize = 10.sp)
                        }
                    }
                }
            } },
            confirmButton = { HayTvTextButton(onClick = { recentEntryKeys = emptyList(); HayTvWatchHistory.clear(context); prefs.edit().remove("recent_entries_ordered").apply() }) { Text("Geçmişi temizle") } },
            dismissButton = { HayTvTextButton(onClick = { historyDialog = false }) { Text("Kapat") } }
        )
        if (pinSetupDialog) {
            var currentPinInput by remember { mutableStateOf("") }
            val changeExistingPin = hasParentalPinConfigured()
            HayTvAlertDialog(
            onDismissRequest = { pinSetupDialog = false; pendingLockedEntry = null; pinInput = "" },
            containerColor = HayPanel,
            title = { Text(if (changeExistingPin) "Ebeveyn PIN'ini değiştir" else "Ebeveyn PIN'i oluştur", color = Color.White) },
            text = { Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text("Kilitli kanallar için 4-8 haneli PIN belirle.", color = HayTextMuted)
                if (changeExistingPin) HayalGatedTextField(
                    value = currentPinInput, onValueChange = { currentPinInput = it.filter(Char::isDigit).take(8) },
                    label = { Text("Mevcut PIN") }, singleLine = true,
                    visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.NumberPassword))
                HayalGatedTextField(value = pinInput, onValueChange = { pinInput = it.filter(Char::isDigit).take(8) }, modifier = Modifier, label = { Text("Yeni PIN") }, singleLine = true,
                    visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.NumberPassword))
                if (pinError.isNotBlank()) Text(pinError, color = Color(0xFFFF8A8A))
            } },
            confirmButton = { HayTvTextButton(onClick = {
                if (pinInput.length in 4..8) {
                    if (!HayTvPlaybackPresentation.pinChangeAllowed(hasParentalPinConfigured(), currentPinInput, ::verifyParentalPin)) {
                        currentPinInput = ""
                        pinError = "Mevcut PIN yanlış."
                        return@HayTvTextButton
                    }
                    IptvPreferences.setParentalPin(context, pinInput)
                    if (changeExistingPin) {
                        unlockedPlaybackKey = ""
                        authorizedUnlockKey = ""
                    }
                    prefs.edit().remove("parental_pin").apply()
                    pinSetupDialog = false
                    pinInput = ""
                    pendingLockedEntry?.let { pending ->
                        authorizedUnlockKey = pending.sourceId + "|" + pending.id
                        pendingLockedEntry = null
                        openEntry(pending)
                    }
                } else pinError = "PIN 4-8 haneli olmalı."
            }) { Text("Kaydet") } },
            dismissButton = { HayTvTextButton(onClick = { pinSetupDialog = false; pendingLockedEntry = null; pinInput = "" }) { Text("Vazgeç") } }
            )
        }
        if (pinDialog) HayTvAlertDialog(
            onDismissRequest = { pinDialog = false; pendingLockedEntry = null; pendingUnlockKey = ""; pinInput = "" },
            containerColor = HayPanel,
            title = { Text("Ebeveyn kilidi", color = Color.White) },
            text = { Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text("Bu kanal PIN korumasında.", color = HayTextMuted)
                HayalGatedTextField(value = pinInput, onValueChange = { pinInput = it.filter(Char::isDigit).take(8) }, modifier = Modifier, label = { Text("PIN") }, singleLine = true,
                    visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.NumberPassword))
                if (pinError.isNotBlank()) Text(pinError, color = Color(0xFFFF8A8A))
            } },
            confirmButton = { HayTvTextButton(onClick = {
                if (verifyParentalPin(pinInput)) {
                    pinDialog = false
                    if (pendingUnlockKey.isNotBlank()) {
                        lockedChannelKeys = lockedChannelKeys - pendingUnlockKey
                        prefs.edit().putStringSet("locked_channels", lockedChannelKeys).apply()
                        pendingUnlockKey = ""
                    }
                    pendingLockedEntry?.let { pending ->
                        authorizedUnlockKey = pending.sourceId + "|" + pending.id
                        pendingLockedEntry = null
                        openEntry(pending)
                    }
                    pinInput = ""
                } else pinError = "PIN yanlış."
            }) { Text("Aç") } },
            dismissButton = { HayTvTextButton(onClick = { pinDialog = false; pendingLockedEntry = null; pendingUnlockKey = ""; pinInput = "" }) { Text("Vazgeç") } }
        )
        if (trackDialogType != C.TRACK_TYPE_UNKNOWN) HayTvAlertDialog(
            onDismissRequest = { trackDialogType = C.TRACK_TYPE_UNKNOWN },
            containerColor = HayPanel,
            title = { Text(trackDialogTitle, color = Color.White) },
            text = {
                Column(
                    Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if(trackDialogType==C.TRACK_TYPE_VIDEO){
                        val format=player.videoFormat
                        Text(if(format!=null&&format.height>0)"Aktif: "+format.width+" × "+format.height+" • "+(if(format.bitrate>0)(format.bitrate/1000).toString()+" kbps" else "bitrate bilinmiyor") else "Aktif çözünürlük henüz ölçülemedi.",fontSize=12.sp,color=HayTextMuted)
                        Text("Yalnız kaynağın sunduğu ve cihazın desteklediği kaliteler. En yüksek seçim yavaş ağda takılabilir.",fontSize=11.sp,color=HayTextMuted)
                    }
                    trackChoices.forEach { choice ->
                        HayTvTextButton(
                            onClick = {
                                if (trackDialogType==C.TRACK_TYPE_VIDEO && choice.groupIndex<0) {
                                    highestVideoQuality=choice.groupIndex == -3
                                    prefs.edit().putBoolean("quality_highest",highestVideoQuality).apply()
                                    player.trackSelectionParameters=player.trackSelectionParameters.buildUpon().clearOverridesOfType(C.TRACK_TYPE_VIDEO)
                                        .clearViewportSizeConstraints().setMaxVideoSize(Int.MAX_VALUE,Int.MAX_VALUE).setMaxVideoBitrate(Int.MAX_VALUE)
                                        .setForceLowestBitrate(false).setForceHighestSupportedBitrate(highestVideoQuality).build()
                                } else if (choice.groupIndex == -2) {
                                    player.trackSelectionParameters = player.trackSelectionParameters.buildUpon().setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true).clearOverridesOfType(C.TRACK_TYPE_TEXT).build()
                                } else if (choice.groupIndex < 0) {
                                    player.trackSelectionParameters = player.trackSelectionParameters.buildUpon()
                                        .setTrackTypeDisabled(trackDialogType, false)
                                        .clearOverridesOfType(trackDialogType)
                                        .build()
                                } else {
                                    val group = player.currentTracks.groups.firstOrNull { it.mediaTrackGroup == choice.mediaGroup }
                                    if (group != null && group.type == trackDialogType && choice.trackIndex in 0 until group.length && group.isTrackSupported(choice.trackIndex)) {
                                        player.trackSelectionParameters = player.trackSelectionParameters.buildUpon()
                                            .setTrackTypeDisabled(trackDialogType, false)
                                            .clearOverridesOfType(trackDialogType)
                                            .addOverride(TrackSelectionOverride(group.mediaTrackGroup, choice.trackIndex))
                                            .build()
                                    } else {
                                        android.widget.Toast.makeText(context, "Yayın parçaları değişti. Kalite veya parça listesini yeniden açın.", android.widget.Toast.LENGTH_SHORT).show()
                                    }
                                }
                                trackDialogType = C.TRACK_TYPE_UNKNOWN
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val selected=if(trackDialogType==C.TRACK_TYPE_VIDEO&&choice.groupIndex<0)(choice.groupIndex == -3)==highestVideoQuality && !player.trackSelectionParameters.overrides.values.any{it.type==C.TRACK_TYPE_VIDEO} else if(choice.groupIndex>=0)player.currentTracks.groups.firstOrNull{it.mediaTrackGroup==choice.mediaGroup}?.let{choice.trackIndex in 0 until it.length && it.isTrackSelected(choice.trackIndex)}==true else false
                            Text((if(selected)"✓ " else "")+choice.label, color = Color.White, modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
            },
            confirmButton = {
                HayTvTextButton(onClick = { trackDialogType = C.TRACK_TYPE_UNKNOWN }) { Text("Kapat") }
            }
        )
        if (captionEnabled && captionOriginal.isNotBlank()) {
            Box(Modifier.fillMaxSize().padding(horizontal = 40.dp, vertical = 90.dp), contentAlignment = Alignment.BottomCenter) {
                Column(Modifier.fillMaxWidth(.82f).clip(RoundedCornerShape(14.dp)).background(Color(0xD9080A12)).padding(horizontal = 18.dp, vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(captionOriginal, color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                    if (captionTranslated.isNotBlank()) Text(captionTranslated, color = Color(0xFFD6C4FF), fontSize = 16.sp, textAlign = TextAlign.Center)
                }
            }
        }
        if (captionDialog) HayTvAlertDialog(
            onDismissRequest = { captionDialog = false },
            containerColor = HayPanel,
            title = { Text("Canlı altyazı ve çeviri", color = Color.White) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("Türkçe konuşmayı cihaz mikrofonundan algılar. TV hoparlörünün sesi duyulabilir olmalı; bu özellik korumalı uygulama sesini doğrudan yakalamaz. Ses tanıma bileşeni isteğe bağlı kurulur. İlk kullanımda çevrimdışı Türkçe model ve seçilen çeviri modeli indirilir.", color = HayTextMuted, fontSize = 12.sp)
                    Text("Çeviri dili", color = Color.White, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        listOf("en" to "İngilizce", "ar" to "Arapça", "de" to "Almanca", "fr" to "Fransızca", "es" to "İspanyolca").forEach { (code, label) ->
                            FilterChip(modifier = Modifier.hayTvFocusOutline(), selected = captionTarget == code, onClick = { captionTarget = code }, label = { Text(label, fontSize = 10.sp) })
                        }
                    }
                    if (captionPartial.isNotBlank()) Text("Dinleniyor: $captionPartial", color = Color(0xFFBDA4FF), fontSize = 12.sp)
                    if (captionOriginal.isNotBlank()) Text("Algılanan: $captionOriginal", color = Color.White, fontSize = 12.sp)
                    if (captionTranslated.isNotBlank()) Text("Çeviri: $captionTranslated", color = Color(0xFFD6C4FF), fontSize = 12.sp)
                    if (captionStatus.isNotBlank()) Text(captionStatus, color = Color(0xFFBDA4FF), fontSize = 11.sp)
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    HayTvTextButton(onClick = {
                        if (captionEnabled) { captionEnabled = false; captionStatus = "Canlı altyazı durduruldu." }
                        else if (!HayalComponents.isInstalled(context, HayalComponent.SPEECH)) {
                            captionStatus = "Ses tanıma bileşenini kurduktan sonra Başlat'a bas."
                            HayalComponents.openInstaller(context, HayalComponent.SPEECH)
                        } else if (!HayalComponents.isInstalled(context, HayalComponent.TRANSLATION)) {
                            captionStatus = "Çeviri bileşenini kurduktan sonra Başlat'a bas."
                            HayalComponents.openInstaller(context, HayalComponent.TRANSLATION)
                        } else if (captionPermissionGranted) captionEnabled = true
                        else fileActions.requestCaptionPermission(Manifest.permission.RECORD_AUDIO)
                    }) { Text(if (captionEnabled) "Durdur" else "Başlat") }
                    HayTvTextButton(onClick = { captionDialog = false }) { Text("Kapat") }
                }
            }
        )
        if (castDialog) HayalCastPlayerDialog(
            streamUrl = visiblePlaybackUrl,
            title = currentChannel?.name.orEmpty().ifBlank { "HayalOS Medya" },
            isLive = currentChannel?.kind == "live",
            onOpenHayCast = onOpenHayCast,
            onDismiss = { castDialog = false }
        )
        remotePendingEntry?.let { requestedEntry ->
            HayTvAlertDialog(
                onDismissRequest = { remotePendingEntry = null },
                title = { Text("Telefondan gelen içerik") },
                text = { Text("${requestedEntry.name}\n\nBu içeriği TV'de açmak mevcut oynatmayı değiştirebilir. Devam edilsin mi?") },
                confirmButton = {
                    HayTvTextButton(onClick = {
                        remotePendingEntry = null
                        openEntry(requestedEntry)
                    }) { Text("TV'de oynat") }
                },
                dismissButton = {
                    HayTvTextButton(onClick = { remotePendingEntry = null }) { Text("Vazgeç") }
                }
            )
        }
        if (multiViewDialog) HayTvMultiViewDialog(
            entries = allEntries.filter { it.kind == "live" && !hayIsRadioEntry(it) && it.streamUrl.isNotBlank() && !isEntryLocked(it) },
            favoriteEntries = allEntries.filter { it.kind == "live" && !hayIsRadioEntry(it) && it.streamUrl.isNotBlank() && !isEntryLocked(it) && IptvVault.isFavorite(favorites, it.id, it.sourceId) },
            initialEntry = currentChannel?.takeIf { it.kind == "live" && !hayIsRadioEntry(it) && !isEntryLocked(it) },
            sourceNames = sources.associate { it.id to it.name },
            onClose = {
                multiViewDialog = false
                if (resumeAfterMultiView) playActivePlayer()
                resumeAfterMultiView = false
            }
        )
        if (backupDialog) HayTvAlertDialog(
            onDismissRequest = { backupDialog = false; backupStatus = "" },
            containerColor = HayPanel,
            title = { Text("Şifreli kaynak yedeği", color = Color.White) },
            text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Xtream kullanıcı bilgileri dahil kaynaklar ve favoriler, yalnızca senin belirlediğin parola ile şifrelenir. Yedek parolasını unutma; başka cihazda geri yüklemek için aynı parola gerekir.", color = HayTextMuted, fontSize = 12.sp)
                HayalGatedTextField(value = backupPassphrase, onValueChange = { backupPassphrase = it.take(128) }, modifier = Modifier,
                    label = { Text("Yedek parolası (en az 8 karakter)") }, singleLine = true,
                    visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation())
                if (backupStatus.isNotBlank()) Text(backupStatus, color = if (backupStatus.contains("kaydedildi") || backupStatus.contains("geri yüklendi")) Color(0xFF75D6AD) else Color(0xFFFFA0A0), fontSize = 11.sp)
            } },
            confirmButton = { Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                HayTvTextButton(enabled = backupPassphrase.length >= 8, onClick = {
                    backupStatus = ""
                    fileActions.exportBackup("HayTv-Yedek-${System.currentTimeMillis()}.json")
                }) { Text("Dışa aktar") }
                HayTvTextButton(enabled = backupPassphrase.length >= 8, onClick = {
                    backupStatus = ""
                    fileActions.importBackup(arrayOf("application/json", "text/*", "application/octet-stream"))
                }) { Text("Geri yükle") }
            } },
            dismissButton = { HayTvTextButton(onClick = { backupDialog = false; backupStatus = "" }) { Text("Kapat") } }
        )
        if (remoteResetConfirm) HayTvAlertDialog(
            onDismissRequest = { remoteResetConfirm = false },
            title = { Text("Kumanda ayarları sıfırlansın mı?") },
            text = { Text("Dört profilin özel tuş atamaları ve kumanda süreleri varsayılana döner. Diğer oynatıcı ayarları korunur.") },
            confirmButton = { HayTvTextButton(onClick = {
                clearRemotePending()
                remoteKeyMappings = emptyMap()
                remoteProfile = "tv"
                remoteLongMs = 550
                remoteDoubleMs = 300
                remoteAutoDetect = false
                remoteJoystickEnabled = true
                remoteJoystickThreshold = .60f
                keyCaptureAction = null
                val editor = prefs.edit()
                listOf("tv", "box", "universal", "gamepad").forEach { editor.remove("remote_profile_$it") }
                editor.putString("remote_active_profile", "tv").remove("remote_key_mappings")
                    .putInt("remote_long_ms", 550).putInt("remote_double_ms", 300)
                    .putBoolean("remote_auto_detect", false)
                    .putBoolean("remote_joystick_enabled", true).putFloat("remote_joystick_threshold", .60f).apply()
                remoteResetConfirm = false
                remoteBackupStatus = "Kumanda ayarları sıfırlandı."
            }) { Text("Sıfırla") } },
            dismissButton = { HayTvTextButton(onClick = { remoteResetConfirm = false }) { Text("Vazgeç") } }
        )

        }

        HayTvUiSection {
        if (settingsDialog) HayTvDialog(
            onDismissRequest = {
                settingsDialog = false
                keyCaptureAction = null
                remoteTestMode=false
                HayTvRemoteActionBus.capturingKey = false
            },
            properties = DialogProperties(usePlatformDefaultWidth = false),dialogId="hayplayer_settings_center"
        ) {
            Column(
                Modifier.fillMaxWidth(.94f).fillMaxHeight(.92f).testTag("hayplayer-settings-center")
                    .clip(RoundedCornerShape(20.dp)).background(hayPlayerPanelBrush())
                    .border(1.dp,playerAccent().copy(alpha=.55f),RoundedCornerShape(20.dp))
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                val settingsFirstFocus = remember { FocusRequester() }
                val remoteSectionFocus = remember { FocusRequester() }
                val favoritesSectionFocus = remember { FocusRequester() }
                val sleepSectionFocus = remember { FocusRequester() }
                val navFocus=remember{FocusRequester()}
                val wideSettings=androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp>=700
                val changeSection:(String)->Unit={target->
                    adaptiveSettingsSection=target;keyCaptureAction=null;remoteTestMode=false;HayTvRemoteActionBus.capturingKey=false
                }
                LaunchedEffect(Unit){withFrameNanos{};runCatching{navFocus.requestFocus()}}
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("HayPlayer Ayarları", color = playerPanelInk(), fontSize = 22.sp, fontWeight = FontWeight.Black, letterSpacing = 1.2.sp)
                        Text("Oynatma • Kumanda • Görünüm • Kişiselleştirme", color = playerPanelMuted(), fontSize = 11.sp)
                    }
                    HayTvIconButton(onClick = {
                        settingsDialog = false
                        remoteTestMode=false
                        keyCaptureAction = null
                        HayTvRemoteActionBus.capturingKey = false
                    }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Ayarları kapat", tint = playerPanelInk())
                    }
                }
                Spacer(Modifier.height(12.dp))
                Box(Modifier.fillMaxWidth().height(1.dp).background(Brush.horizontalGradient(listOf(Color.Transparent, Color(0x667E9AB8), Color.Transparent))))
                Spacer(Modifier.height(12.dp))
                if(!wideSettings)HayPlayerSettingsNavigation(adaptiveSettingsSection,false,Modifier.fillMaxWidth(),navFocus,changeSection)
                Row(Modifier.weight(1f).fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(10.dp)){
                if(wideSettings)HayPlayerSettingsNavigation(adaptiveSettingsSection,true,Modifier.width(190.dp).fillMaxHeight(),navFocus,changeSection)
                key(adaptiveSettingsSection){Column(
                    Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(13.dp)).background(hayPlayerPanelBrush()).border(1.dp,playerAccent().copy(alpha=.35f),RoundedCornerShape(13.dp)).padding(12.dp).verticalScroll(rememberScrollState()).onPreviewKeyEvent { event ->
                    val captureAction = keyCaptureAction
                    val keyCode = event.nativeKeyEvent.keyCode
                    if (event.type == KeyEventType.KeyUp && keyCode == capturedRemoteKeyCode) {
                        capturedRemoteKeyCode = -1
                        return@onPreviewKeyEvent true
                    }
                    if (remoteTestMode) {
                        val native = event.nativeKeyEvent
                        if (event.type == KeyEventType.KeyDown && (event.key == Key.Back || event.key == Key.Escape)) {
                            remoteTestMode = false
                        } else {
                            val name = android.view.KeyEvent.keyCodeToString(native.keyCode).removePrefix("KEYCODE_")
                            val elapsed = (native.eventTime - native.downTime).coerceAtLeast(0L)
                            remoteTestResult = "$name • Kod: ${native.keyCode} • ${if (event.type == KeyEventType.KeyUp) "Bırakıldı" else "Basıldı"} • ${elapsed} ms • Tekrar: ${native.repeatCount}"
                        }
                        true
                    } else if (event.type == KeyEventType.KeyDown && captureAction != null) {
                        if (event.key == Key.Back || event.key == Key.Escape) { keyCaptureAction = null; HayTvRemoteActionBus.capturingKey = false }
                        else { capturedRemoteKeyCode = keyCode; bindRemoteKey(captureAction, keyCode) }
                        true
                    } else false
                },
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Text(HayPlayerSettingsCategory.label(adaptiveSettingsSection),color=playerAccent(),fontSize=21.sp,fontWeight=FontWeight.Bold)
                if(adaptiveSettingsSection == "appearance"){
                val playerThemeId = LocalTheme.current.id
                val activeVisualStyle = LocalPlayerVisualStyle.current
                val approvedThemeStyle = HayTvApprovedPlayerPolicy.approvedLayout(playerThemeId)
                Text("HayPlayer arayüz tasarımı", color = HayPurpleBright, fontWeight = FontWeight.Bold)
                Text("Tema düzeni, Klasik, Sinema Camı, Canlı Merkez, Atlas, Prizma, İmza, İçeriğe Özel, Sağ Kanal Listesi ve Üç Sütunlu Sinema. Yayın kesilmeden değişir.", color = playerPanelMuted(), fontSize = 11.sp)
                if (approvedThemeStyle != null) HayTvTextButton(
                    onClick = { prefs.edit().putString(HayTvApprovedPlayerPolicy.preferenceKey(playerThemeId), HayTvApprovedPlayerPolicy.THEME_AUTO).apply() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text((if (activeVisualStyle == HayTvApprovedPlayerPolicy.THEME_AUTO) "✓ " else "") + approvedThemeStyle.title + " • Tema düzeni", color = playerPanelInk())
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("classic" to "Klasik", "cinema" to "Sinema Camı", "live_center" to "Canlı Merkez").forEach { (key, label) ->
                        val selected = activeVisualStyle == key
                        HayTvTextButton(
                            onClick = { prefs.edit().putString(HayTvApprovedPlayerPolicy.preferenceKey(playerThemeId), key).apply() },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                (if (selected) "✓ " else "") + label,
                                color = if (selected) playerAccent() else playerPanelInk(),
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                maxLines = 1
                            )
                        }
                    }
                }
                HayTvAdaptiveLayout.values().toList().chunked(2).forEach { options ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        options.forEach { option ->
                            HayTvTextButton(onClick = { prefs.edit().putString(HayTvApprovedPlayerPolicy.preferenceKey(playerThemeId), option.key).apply() },
                                modifier = Modifier.weight(1f)) {
                                Text((if (activeVisualStyle == option.key) "✓ " else "") + option.label,
                                    color = if (activeVisualStyle == option.key) playerAccent() else playerPanelInk(), maxLines = 1)
                            }
                        }
                    }
                }
                Text("Görüntü oranı",color=playerAccent(),fontWeight=FontWeight.Bold)
                Row(Modifier.fillMaxWidth().focusGroup(),horizontalArrangement=Arrangement.spacedBy(6.dp)){
                    listOf("Sığdır","Yakınlaştır","Doldur").forEachIndexed{index,label->FilterChip(selected=aspect==index,onClick={aspect=index;prefs.edit().putInt("player_aspect_mode",aspect).apply()},label={Text(label)},modifier=Modifier.hayTvFocusOutline())}
                }
                }
                if(adaptiveSettingsSection == "general"){
                HayPlayerSettingSwitch("Yeni içerikleri otomatik oynat","Katalog açıldığında ilk oynatılabilir içerik",autoPlayNewContent){autoPlayNewContent=it;IptvPreferences.setAutoPlay(context,it)}
                HayPlayerSettingSwitch("Sonraki bölüme otomatik geç","Dizi sona erince sonraki bölüm",autoNextEpisode){autoNextEpisode=it;IptvPreferences.setAutoNext(context,it)}
                HayPlayerSettingSwitch("Kaldığım yerden başla","Film ve diziye son konumdan devam",resumeEnabled){resumeEnabled=it;prefs.edit().putBoolean("resume_enabled",it).apply()}
                HayPlayerSettingSwitch("Film/dizi kontrolleri açık kalsın","Otomatik gizleme yalnızca TV ve radyoda",keepVodControls){keepVodControls=it;prefs.edit().putBoolean("keep_vod_controls",it).apply()}
                HayPlayerSettingSwitch("Dokunma hareketleri","Çift dokunma, kaydırma, uzun basma; tek dokunma daima etkin",touchGesturesEnabled){touchGesturesEnabled=it;prefs.edit().putBoolean("touch_gestures",it).apply()}
                Text("Akıllı yön tuşları", color = HayPurpleBright, fontWeight = FontWeight.Bold)
                Text("Oynatmada ↑ / ↓ önceki veya sonraki içerik, ← / → desteklenen yayında 10 saniye sarma. OK menüyü açar. Menüde yön tuşları odaklar arasında gezinir. TV/Radyo modunda sayı tuşları liste sırasına göre kanal seçer. Kırmızı: son kanal, yeşil: EPG, sarı: arama, mavi: geçmiş.", color = playerPanelMuted(), fontSize = 11.sp)
                Text("Kontrolleri otomatik gizleme: " + if (controlsHideSeconds == 0) "Kapalı" else "$controlsHideSeconds sn", color = playerPanelInk())
                HayTvSlider(value = controlsHideSeconds.toFloat(), modifier = Modifier.focusRequester(settingsFirstFocus), onValueChange = { controlsHideSeconds = it.toInt(); prefs.edit().putInt("controls_hide_seconds", controlsHideSeconds).apply() }, valueRange = 0f..60f, steps = 59)
                Text("İleri / geri sarma: $seekSeconds saniye", color = playerPanelInk())
                HayTvSlider(value = seekSeconds.toFloat(), onValueChange = { seekSeconds = it.toInt(); prefs.edit().putInt("seek_seconds", seekSeconds).apply() }, valueRange = 5f..60f, steps = 10)
                }
                if(adaptiveSettingsSection == "network"){
                Text("Etkin kaynak: "+(sources.firstOrNull{it.id==activeSourceId}?.name?:"Yok"),color=playerPanelMuted())
                Text("Oynatma tamponu", color = HayPurpleBright, fontWeight = FontWeight.Bold)
                listOf("fast" to "Hızlı", "balanced" to "Dengeli", "stable" to "Kararlı").forEach { (key, label) ->
                    HayTvTextButton(onClick = { bufferProfile = key; IptvPreferences.setBufferProfile(context, key) }) {
                        Text((if (bufferProfile == key) "✓ " else "") + label)
                    }
                }
                if (bufferProfile != initialBufferProfile) Text("Yeni tampon profili oynatıcı yeniden açıldığında uygulanır.", color = playerPanelMuted(), fontSize = 11.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Otomatik yayın kurtarma", color = playerPanelInk(), modifier = Modifier.weight(1f))
                    Switch(modifier = Modifier.hayTvFocusOutline(), checked = autoRecover, onCheckedChange = { autoRecover = it; IptvPreferences.setAutoReconnect(context, it) })
                }
                HayTvTextButton(onClick={settingsDialog=false;playbackStatsDialog=true}){Text("Bağlantı ve oynatma istatistikleri")}
                }
                if(adaptiveSettingsSection == "remote"){
                Text("Kumanda profili", color = HayPurpleBright, fontWeight = FontWeight.Bold)
                listOf("tv" to "Android TV", "box" to "TV Box", "universal" to "Evrensel", "gamepad" to "Gamepad").forEach { (profile, label) ->
                    HayTvTextButton(onClick = { changeRemoteProfile(profile) }, modifier = if (profile == "tv") Modifier.focusRequester(remoteSectionFocus) else Modifier) {
                        Text((if (remoteProfile == profile) "✓ " else "") + label, color = if (remoteProfile == profile) HayPurpleBright else playerPanelMuted())
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Gamepad otomatik tanıma", color = playerPanelInk(), modifier = Modifier.weight(1f))
                    Switch(modifier = Modifier.hayTvFocusOutline(), checked = remoteAutoDetect, onCheckedChange = {
                        remoteAutoDetect = it
                        prefs.edit().putBoolean("remote_auto_detect", it).apply()
                    })
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Analog joystick", color = playerPanelInk(), modifier = Modifier.weight(1f))
                    Switch(modifier = Modifier.hayTvFocusOutline(), checked = remoteJoystickEnabled, onCheckedChange = {
                        remoteJoystickEnabled = it
                        prefs.edit().putBoolean("remote_joystick_enabled", it).apply()
                    })
                }
                Text("Joystick eşiği: ${(remoteJoystickThreshold * 100).toInt()}%", color = playerPanelInk())
                HayTvSlider(value = remoteJoystickThreshold, onValueChange = {
                    remoteJoystickThreshold = it
                    prefs.edit().putFloat("remote_joystick_threshold", it).apply()
                }, valueRange = 0.40f..0.85f, steps = 8)
                HayTvTextButton(onClick = { remoteExport.launch("HayTv-kumanda-profilleri.json") }) { Text("Profilleri dışa aktar") }
                HayTvTextButton(onClick = { remoteImport.launch(arrayOf("application/json", "text/plain")) }) { Text("Profilleri içe aktar") }
                HayTvTextButton(onClick = { remoteResetConfirm = true }) { Text("Kumanda ayarlarını sıfırla") }
                if (remoteBackupStatus.isNotBlank()) Text(remoteBackupStatus, color = playerPanelMuted(), fontSize = 11.sp)
                Text("Uzun basma: $remoteLongMs ms", color = playerPanelInk())
                HayTvSlider(value = remoteLongMs.toFloat(), onValueChange = {
                    remoteLongMs = it.toInt()
                    prefs.edit().putInt("remote_long_ms", remoteLongMs).apply()
                }, valueRange = 350f..1200f, steps = 16)
                Text("Çift basma aralığı: $remoteDoubleMs ms", color = playerPanelInk())
                HayTvSlider(value = remoteDoubleMs.toFloat(), onValueChange = {
                    remoteDoubleMs = it.toInt()
                    prefs.edit().putInt("remote_double_ms", remoteDoubleMs).apply()
                }, valueRange = 200f..600f, steps = 7)
                HayTvTextButton(onClick = {
                    keyCaptureAction = null
                    remoteTestResult = "Kumandada bir tuşa basın."
                    remoteTestMode = true
                }) { Text("Kumanda tuş testi") }
                if (remoteTestMode) {
                    Text("Test açık • Çıkmak için Geri tuşuna basın.", color = HayPurpleBright, fontSize = 11.sp)
                    Text(remoteTestResult, color = playerPanelInk(), fontSize = 12.sp)
                    HayTvTextButton(onClick = { remoteTestMode = false }) { Text("Testi kapat") }
                }
                Text("Kumanda eşlemesi", color = HayPurpleBright, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("short" to "Kısa", "long" to "Uzun", "double" to "Çift").forEach { (mode, label) ->
                        HayTvTextButton(onClick = { remotePressMode = mode; keyCaptureAction = null }) {
                            Text(label, color = if (remotePressMode == mode) HayPurpleBright else playerPanelMuted())
                        }
                    }
                }
                Text("Uzun: $remoteLongMs ms • Çift: $remoteDoubleMs ms. Uzun/çift atanan tuşun kısa işlevini de ayrıca atayın.", color = playerPanelMuted(), fontSize = 11.sp)
                Text(
                    if (keyCaptureAction == null) "Bir işlev için 'Tuş ata' seçip kumandada kullanmak istediğin tuşa bas." else "Şimdi kumandada bir tuşa bas: " + when (keyCaptureAction?.substringAfter("/")) {
                        "play_pause" -> "Oynat / Duraklat"
                        "controls" -> "Kontrolleri göster / gizle"
                        "channel_prev" -> "Önceki kanal / içerik"
                        "channel_next" -> "Sonraki kanal / içerik"
                        "volume_up" -> "Sesi artır"
                        "volume_down" -> "Sesi azalt"
                        "tools" -> "Araçlar menüsü"
                        "library" -> "Kütüphanem"
                        "seek_back" -> "$seekSeconds saniye geri sar"
                        "seek_forward" -> "$seekSeconds saniye ileri sar"
                        "mini_player" -> "Mini oynatıcı"
                        "last_channel" -> "Son izlenen kanal"
                        "epg" -> "Program rehberi"
                        "search" -> "Ara"
                        "history" -> "İzleme geçmişi"
                        else -> "Geri"
                    },
                    color = if (keyCaptureAction == null) playerPanelMuted() else HayPurpleBright,
                    fontSize = 11.sp
                )
                listOf(
                    "play_pause" to "Oynat / Duraklat",
                    "controls" to "Kontrolleri göster / gizle",
                    "channel_prev" to "Önceki kanal / içerik",
                    "channel_next" to "Sonraki kanal / içerik",
                    "volume_up" to "Sesi artır",
                    "volume_down" to "Sesi azalt",
                    "tools" to "Araçlar menüsü",
                    "library" to "Kütüphanem",
                    "seek_back" to "$seekSeconds saniye geri sar",
                    "seek_forward" to "$seekSeconds saniye ileri sar",
                    "mini_player" to "Mini oynatıcı",
                    "last_channel" to "Son izlenen kanal",
                    "epg" to "Program rehberi",
                    "search" to "Ara",
                    "history" to "İzleme geçmişi",
                    "back" to "Geri"
                ).forEach { (action, label) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(label, color = playerPanelInk(), modifier = Modifier.weight(1f), fontSize = 12.sp)
                        val mappingKey = if (remotePressMode == "short") action else "$remotePressMode/$action"
                        val assignedCode = remoteKeyMappings[mappingKey]
                        Text(
                            assignedCode?.let { android.view.KeyEvent.keyCodeToString(it).removePrefix("KEYCODE_") } ?: "Varsayılan",
                            color = playerPanelMuted(),
                            fontSize = 10.sp
                        )
                        HayTvTextButton(onClick = { keyCaptureAction = mappingKey; HayTvRemoteActionBus.capturingKey = true }) { Text("Tuş ata") }
                        if (assignedCode != null) {
                            HayTvTextButton(onClick = {
                                remoteKeyMappings = remoteKeyMappings - mappingKey
                                prefs.edit().putString("remote_key_mappings", remoteKeyMappings.entries.joinToString(";") { "${it.key}:${it.value}" }).apply()
                            }) { Text("Sıfırla") }
                        }
                    }
                }
                }
                if(adaptiveSettingsSection == "appearance"){
                Text("Bilgi kartı", color = HayPurpleBright, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val panelPosLabel = when (infoPanelPosition) { "right" -> "Sağ"; "bottom" -> "Alt"; else -> "Sol" }
                    Text("Bilgi paneli konumu: $panelPosLabel", color = playerPanelInk(), modifier = Modifier.weight(1f), fontSize = 12.sp)
                    HayTvTextButton(onClick = {
                        val opts = listOf("left", "right", "bottom")
                        val next = opts[(opts.indexOf(infoPanelPosition).coerceAtLeast(0) + 1) % opts.size]
                        infoPanelPosition = next
                        prefs.edit().putString("info_panel_position", next).apply()
                    }) { Text("Değiştir") }
                }
                Text("Bilgi paneli boyutu: ${(infoPanelScale * 100).toInt()}%", color = playerPanelInk())
                HayTvSlider(value = infoPanelScale, onValueChange = {
                    infoPanelScale = it.coerceIn(.8f, 1.2f)
                    prefs.edit().putFloat("info_panel_scale", infoPanelScale).apply()
                }, valueRange = .8f..1.2f)
                }
                if(adaptiveSettingsSection == "favorites"){
                Text("Kilitli kanal: ${lockedChannelKeys.size} • İzleme geçmişi: ${recentEntryKeys.size}", color = playerPanelMuted())
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Favorilerle başlat", color = playerPanelInk(), modifier = Modifier.weight(1f))
                    Switch(modifier = Modifier.hayTvFocusOutline(), checked = startWithFavorites, onCheckedChange = { enabled ->
                        startWithFavorites = enabled
                        prefs.edit().putBoolean("start_with_favorites", enabled).apply()
                        if (enabled && channels.any { IptvVault.isFavorite(favorites, it.id, it.sourceId) }) category = when(mediaMode){"live"->"Favori TV";"radio"->"Favori Radyo";else->"Favoriler"}
                    })
                }
                }
                if(adaptiveSettingsSection == "audio"){
                Text("Ses seviyesi: ${(volume*100).toInt()}%",color=playerPanelInk())
                HayTvSlider(value=volume,onValueChange={adjustVolume(it-volume)},valueRange=0f..1f)
                HayPlayerSettingSwitch("Sessize al","Sesi aç veya kapat",muted){if(muted!=it)toggleMute()}
                HayPlayerSettingSwitch("En yüksek görüntü kalitesini tercih et","Otomatik seçimin üst kaliteye öncelik vermesi",highestVideoQuality){highestVideoQuality=it;prefs.edit().putBoolean("quality_highest",it).apply();player.trackSelectionParameters=player.trackSelectionParameters.buildUpon().clearOverridesOfType(C.TRACK_TYPE_VIDEO).setForceHighestSupportedBitrate(it).build()}
                Text("Oynatma hızı",color=playerAccent(),fontWeight=FontWeight.Bold)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).focusGroup(),horizontalArrangement=Arrangement.spacedBy(5.dp)){
                    listOf(.5f,.75f,1f,1.25f,1.5f,2f).forEach{speed->FilterChip(selected=playbackSpeed==speed,onClick={playbackSpeed=speed;player.setPlaybackSpeed(speed)},label={Text("${speed}x")},modifier=Modifier.hayTvFocusOutline())}
                }
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp)){
                    HayTvTextButton(modifier=Modifier.weight(1f),onClick={settingsDialog=false;openTrackPicker(C.TRACK_TYPE_AUDIO,"Ses dili")}){Text("Ses dili seç")}
                    HayTvTextButton(modifier=Modifier.weight(1f),onClick={settingsDialog=false;openTrackPicker(C.TRACK_TYPE_TEXT,"Altyazı")}){Text("Altyazı seç")}
                }
                Text("Altyazı boyutu: ${subtitleTextSize.toInt()} sp", color = playerPanelInk())
                HayTvSlider(value = subtitleTextSize, onValueChange = {
                    subtitleTextSize = it
                    prefs.edit().putFloat("subtitle_text_size", it).apply()
                }, valueRange = 12f..32f)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Radyo ekranını karart", color = playerPanelInk(), modifier = Modifier.weight(1f))
                    Switch(modifier = Modifier.hayTvFocusOutline(), checked = radioScreenOff, onCheckedChange = {
                        radioScreenOff = it
                        prefs.edit().putBoolean("radio_screen_off", it).apply()
                    })
                }
                Text("Altyazı rengi", color = playerPanelInk())
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        "Beyaz" to android.graphics.Color.WHITE,
                        "Sarı" to android.graphics.Color.YELLOW,
                        "Camgöbeği" to android.graphics.Color.CYAN
                    ).forEach { (label, colorValue) ->
                        FilterChip(modifier = Modifier.hayTvFocusOutline(), selected = subtitleTextColor == colorValue, onClick = {
                            subtitleTextColor = colorValue
                            prefs.edit().putInt("subtitle_text_color", colorValue).apply()
                        }, label = { Text(label) })
                    }
                }
                }
                if(adaptiveSettingsSection == "favorites"){
                HayPlayerSettingSwitch("A-Z katalog sırası","Favori sırası ve dizi bölümlerinin kronolojisi korunur",sortCatalogAz){sortCatalogAz=it;IptvPreferences.setSortAz(context,it)}
                Text("Kategori görünürlüğü", color = HayPurpleBright, fontWeight = FontWeight.Bold)
                categoryItems.filter { it.title !in setOf("Tümü", "Favoriler") }.forEach { item ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(item.title, color = playerPanelInk(), modifier = Modifier.weight(1f))
                        Checkbox(modifier = Modifier.hayTvFocusOutline(), checked = item.filterKey !in hiddenCategories, onCheckedChange = { visible ->
                            hiddenCategories = if (visible) hiddenCategories - item.filterKey else hiddenCategories + item.filterKey
                            prefs.edit().putStringSet("hidden_categories", hiddenCategories).apply()
                            if (!visible && category == item.filterKey) category = "Tümü"
                        })
                    }
                }
                Text("Favori kanal sıralaması", color = HayPurpleBright, fontWeight = FontWeight.Bold)
                val favoriteSettingsEntries = channels.filter { IptvVault.isFavorite(favorites, it.id, it.sourceId) }
                    .sortedWith(compareBy<IptvEntry> {
                        val key = it.sourceId + "|" + it.id
                        favoriteOrderKeys.indexOf(key).let { index -> if (index < 0) Int.MAX_VALUE else index }
                    }.thenBy { it.name.lowercase(Locale("tr", "TR")) })
                if (favoriteSettingsEntries.isEmpty()) {
                    Text("Bu kategoride henüz favori kanal yok.", color = playerPanelMuted(), fontSize = 11.sp)
                }
                favoriteSettingsEntries.forEachIndexed { favoriteIndex, entry ->
                    val key = entry.sourceId + "|" + entry.id
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(entry.name, color = playerPanelInk(), modifier = Modifier.weight(1f), maxLines = 1)
                        HayTvIconButton(modifier = if (favoriteIndex == 0) Modifier.focusRequester(favoritesSectionFocus) else Modifier, onClick = {
                            val order = favoriteSettingsEntries.map { it.sourceId + "|" + it.id }.toMutableList()
                            val index = order.indexOf(key)
                            if (index > 0) {
                                val previous = order[index - 1]
                                order[index - 1] = order[index]
                                order[index] = previous
                                favoriteOrderKeys = order
                                IptvVault.setFavoriteOrder(context, order)
                            }
                        }) { Icon(Icons.Rounded.ArrowUpward, "Yukarı taşı", tint = playerPanelInk()) }
                        HayTvIconButton(onClick = {
                            val order = favoriteSettingsEntries.map { it.sourceId + "|" + it.id }.toMutableList()
                            val index = order.indexOf(key)
                            if (index >= 0 && index < order.lastIndex) {
                                val next = order[index + 1]
                                order[index + 1] = order[index]
                                order[index] = next
                                favoriteOrderKeys = order
                                IptvVault.setFavoriteOrder(context, order)
                            }
                        }) { Icon(Icons.Rounded.ArrowDownward, "Aşağı taşı", tint = playerPanelInk()) }
                    }
                }
                }
                if(adaptiveSettingsSection == "sleep"){
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(if (sleepTimerMinutes == 0) "Uyku zamanlayıcısı: Kapalı" else "Uyku zamanlayıcısı: ${sleepTimerMinutes} dk", color = playerPanelInk(), modifier = Modifier.weight(1f))
                    listOf(0, 15, 30, 60, 90).forEach { minutes ->
                        HayTvTextButton(modifier = if (minutes == 0) Modifier.focusRequester(sleepSectionFocus) else Modifier, onClick = { sleepTimerMinutes = minutes }) { Text(if (minutes == 0) "Kapat" else minutes.toString(), color = if (sleepTimerMinutes == minutes) HayPurpleBright else playerPanelInk()) }
                    }
                }
                HayTvTextButton(onClick = { settingsDialog=false;pinInput = ""; pinError = ""; pinSetupDialog = true }) { Text("Ebeveyn PIN'ini ayarla / değiştir") }
                }
                }} // section content
                } // responsive settings split
                Spacer(Modifier.height(10.dp))
                Box(Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(alpha = .10f)))
                Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Değişiklikler otomatik kaydedilir", color = playerPanelMuted(), fontSize = 10.sp, modifier = Modifier.weight(1f))
                    HayTvTextButton(onClick = { settingsDialog = false; keyCaptureAction = null; remoteTestMode = false; HayTvRemoteActionBus.capturingKey = false }) { Text("TAMAM", color = playerAccent(), fontWeight = FontWeight.Bold) }
                }
            }
        }

        }

        HayTvUiSection {
        if (infoDialog) HayTvAlertDialog(
            onDismissRequest = { infoDialog = false }, containerColor = HayPanel,
            title = { Text(
                when {
                    isLiveContent -> "Kanal bilgisi"
                    currentChannel?.kind == "episode" -> "Dizi ve bölüm bilgisi"
                    else -> "Film bilgisi"
                }, color = Color.White
            ) },
            text = { Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(currentChannel?.name ?: "İçerik seçilmedi", color = Color.White)
                if (selectedSeries != null) Text("Dizi: ${selectedSeries?.name}", color = HayTextMuted)
                Text(currentChannel?.group ?: "Kategori bilgisi yok", color = HayTextMuted)
                Text(guide.currentProgram?.title ?: currentChannel?.description ?: "Program bilgisi bulunamadı", color = HayTextMuted)
                if (currentChannel?.genre?.isNotBlank() == true) Text("Tür: ${currentChannel?.genre}", color = HayTextMuted)
                if (currentChannel?.releaseYear?.isNotBlank() == true) Text("Yıl: ${currentChannel?.releaseYear}", color = HayTextMuted)
                if (playbackError.isNotBlank()) Text(playbackError, color = Color(0xFFFF9A9A))
            } },
            confirmButton = {
                Row {
                    currentChannel?.let { item ->
                        HayTvTextButton(onClick = {
                            val key = item.sourceId + "|" + item.id
                            if (key in lockedChannelKeys) {
                                if (!hasParentalPinConfigured()) {
                                    pinError = "Kilidi kaldırmak için önce ebeveyn PIN'i oluştur."
                                    pinInput = ""
                                    pinSetupDialog = true
                                } else {
                                    pendingUnlockKey = key
                                    pinInput = ""
                                    pinError = ""
                                    pinDialog = true
                                }
                            } else {
                                lockedChannelKeys = lockedChannelKeys + key
                                prefs.edit().putStringSet("locked_channels", lockedChannelKeys).apply()
                                if (!hasParentalPinConfigured()) {
                                    pinInput = ""
                                    pinError = ""
                                    pinSetupDialog = true
                                }
                            }
                        }) { Text(if (currentChannel?.let { isEntryLocked(it) } == true) "Kilidi kaldır" else "Kanalı kilitle") }
                    }
                    HayTvTextButton(onClick = { infoDialog = false }) { Text("Kapat") }
                }
            }
        )
        }

    }
}


// Keep ActivityResult registration and the per-request state outside PlayerContent's
// large method. ART has rejected register types in the old monolithic DEX method.
private class PlayerRecordingActions(private val choose:(String)->Unit,val pickTarget:()->Unit,val export:(String)->Unit){
    fun chooseDrive(retryId:String="")=choose(retryId)
}
@Composable
private fun HayTvPlayerSession.rememberPlayerRecordingActions(scope:kotlinx.coroutines.CoroutineScope):PlayerRecordingActions {
    var driveRecordAccount by remember { mutableStateOf("") }
    var driveRetryId by remember { mutableStateOf("") }
    fun driveSelectionError(message:String){
        if(driveRetryId.isNotBlank())recordExportStatus=message
        else if(recordPlanDialog&&recordTargetMode=="Bulut"){recordTargetUri="";recordTargetError=message}
        driveRetryId="";driveSelectionBusy=false;driveRecordAccount=""
    }
    fun finishDriveSelection(account:String){
        if(driveRetryId.isNotBlank()){
            val id=driveRetryId
            runCatching{HayTvDriveRecording.enqueue(context,account,id)}
                .onSuccess{recordExportStatus="Google Drive aktarımı sıraya alındı.";driveUploadStatuses=driveUploadStatuses+(id to HayTvDriveRecording.status(context,id))}
                .onFailure{recordExportStatus="Google Drive aktarımı başlatılamadı."}
            driveRetryId=""
        }else if(recordPlanDialog&&recordTargetMode=="Bulut"){
            recordTargetUri=HayTvDriveRecording.PREFIX+account;recordTargetError=""
        }
        driveSelectionBusy=false
    }
    val recordDriveConsent=rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()){result->
        if(result.resultCode==android.app.Activity.RESULT_OK&&driveRecordAccount.isNotBlank()){
            val auth=runCatching{com.google.android.gms.auth.api.identity.Identity.getAuthorizationClient(context).getAuthorizationResultFromIntent(result.data)}.getOrNull()
            if(auth!=null&&HayTvDriveRecording.granted(auth))finishDriveSelection(driveRecordAccount)
            else driveSelectionError("Google Drive dosya izni doğrulanamadı.")
        }else driveSelectionError("Google Drive izni verilmedi.")
    }
    val recordDrivePicker=rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()){result->
        val name=result.data?.getStringExtra(android.accounts.AccountManager.KEY_ACCOUNT_NAME).orEmpty()
        val type=result.data?.getStringExtra(android.accounts.AccountManager.KEY_ACCOUNT_TYPE).orEmpty()
        if(result.resultCode==android.app.Activity.RESULT_OK&&type=="com.google"&&name.isNotBlank()&&(driveRetryId.isNotBlank()||recordPlanDialog&&recordTargetMode=="Bulut")){
            driveRecordAccount=name
            com.google.android.gms.auth.api.identity.Identity.getAuthorizationClient(context).authorize(HayTvDriveRecording.authorization(name))
                .addOnSuccessListener{auth->
                    if(driveSelectionBusy&&driveRecordAccount==name){
                        if(auth.hasResolution()){
                            val pending=auth.pendingIntent
                            if(pending!=null)runCatching{recordDriveConsent.launch(androidx.activity.result.IntentSenderRequest.Builder(pending.intentSender).build())}.onFailure{driveSelectionError("Google izin ekranı açılamadı.")}
                            else driveSelectionError("Google izin ekranı bulunamadı.")
                        }else if(HayTvDriveRecording.granted(auth))finishDriveSelection(name)
                        else driveSelectionError("Google Drive dosya izni alınamadı.")
                    }
                }.addOnFailureListener{if(driveSelectionBusy&&driveRecordAccount==name)driveSelectionError("Google Drive yetkilendirmesi başarısız. Google Play Hizmetleri ve OAuth yapılandırmasını kontrol et.")}
        }else driveSelectionError("Google hesabı seçilmedi.")
    }
    fun chooseRecordingDrive(retryId:String=""){
        if(driveSelectionBusy)return
        driveRetryId=retryId
        driveRecordAccount=""
        if(retryId.isBlank()){recordTargetUri="";recordTargetError=""}
        driveSelectionBusy=true
        runCatching{
            recordDrivePicker.launch(android.accounts.AccountManager.newChooseAccountIntent(null,null,arrayOf("com.google"),null,null,null,null))
        }.onFailure{driveSelectionError("Google hesap seçici bu cihazda açılamadı.")}
    }
    val recordTargetPicker=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()){uri->
        if(uri!=null){
            val result=runCatching{context.contentResolver.takePersistableUriPermission(uri,android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION)}
            if(result.isSuccess){recordTargetUri=uri.toString();recordTargetError=""}
            else{recordTargetUri="";recordTargetError="Klasör için kalıcı yazma izni alınamadı."}
        }
    }
    val recordExportFile=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")){uri->
        if(uri!=null)scope.launch{
            recordExportStatus="Yedekleniyor…"
            val result=runCatching{HayTvRecordings.export(context,uri,recordExportIds)}
            recordExportStatus=result.fold({"$it kayıt yedeklendi."},{"Yedekleme başarısız: "+it.message.orEmpty()})
            android.widget.Toast.makeText(context,recordExportStatus,android.widget.Toast.LENGTH_LONG).show()
        }
    }
    return PlayerRecordingActions({chooseRecordingDrive(it)},{recordTargetPicker.launch(null)},{recordExportFile.launch(it)})
}

private class PlayerFileActions(val requestCaptionPermission:(String)->Unit,val exportBackup:(String)->Unit,
    val importBackup:(Array<String>)->Unit,val choosePlaylist:(Array<String>)->Unit)
@Composable
private fun HayTvPlayerSession.rememberPlayerFileActions():PlayerFileActions {
    val captionPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        captionPermissionGranted = granted
        if (granted) captionEnabled = true else captionStatus = "Canlı altyazı için mikrofon izni gerekli."
    }

    val exportBackupFile = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            backupStatus = runCatching {
                val data = IptvVault.exportBackup(context, backupPassphrase)
                context.contentResolver.openOutputStream(uri)?.bufferedWriter(Charsets.UTF_8)?.use { it.write(data) }
                    ?: error("Yedek dosyası oluşturulamadı.")
                "Kaynak ve favori yedeği güvenli biçimde kaydedildi."
            }.getOrElse { it.message ?: "Yedek oluşturulamadı." }
        }
    }
    val importBackupFile = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            backupStatus = runCatching {
                val data = context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                    ?: error("Yedek dosyası okunamadı.")
                val count = IptvVault.importBackup(context, data, backupPassphrase)
                sources = IptvVault.load(context)
                favorites = IptvVault.favorites(context)
                favoriteOrderKeys = IptvVault.favoriteOrder(context)
                startWithFavorites = prefs.getBoolean("start_with_favorites", false)
                "$count kaynak ve favoriler geri yüklendi."
            }.getOrElse { it.message ?: "Yedek geri yüklenemedi." }
        }
    }
    val choosePlaylistFile = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching { context.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            sourceUrl = uri.toString()
            sourceError = ""
        }
    }
    return PlayerFileActions({captionPermissionLauncher.launch(it)},{exportBackupFile.launch(it)},{importBackupFile.launch(it)},{choosePlaylistFile.launch(it)})
}
private data class PlayerEngine(val player:ExoPlayer,val httpDataSourceFactory:DefaultHttpDataSource.Factory)
@Composable
private fun HayTvPlayerSession.rememberPlayerEngine():PlayerEngine {
    val httpDataSourceFactory = remember(context) {
        DefaultHttpDataSource.Factory()
            .setUserAgent("HayalOS/4.4.0 (Android TV)")
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(8_000)
            .setReadTimeoutMs(10_000)
    }
    val player = remember(context) {
        val buffer = when (initialBufferProfile) {
            "fast" -> intArrayOf(2_000, 12_000, 350, 1_100)
            "stable" -> intArrayOf(30_000, 90_000, 2_500, 5_000)
            else -> intArrayOf(15_000, 50_000, 650, 1_800)
        }
        val backBufferMs = if (initialBufferProfile == "fast") 5_000 else 12_000
        ExoPlayer.Builder(context)
            .setBandwidthMeter(androidx.media3.exoplayer.upstream.DefaultBandwidthMeter.Builder(context)
                .setInitialBitrateEstimate(7_000_000L).build())
            .setRenderersFactory(androidx.media3.exoplayer.DefaultRenderersFactory(context).setEnableDecoderFallback(true))
            .setLoadControl(androidx.media3.exoplayer.DefaultLoadControl.Builder()
                .setBufferDurationsMs(buffer[0], buffer[1], buffer[2], buffer[3])
                .setPrioritizeTimeOverSizeThresholds(true)
                .setBackBuffer(backBufferMs, true)
                .build())
            .setMediaSourceFactory(DefaultMediaSourceFactory(DefaultDataSource.Factory(context, httpDataSourceFactory)))
            // Audio focus is owned by HayalAudioFocusCoordinator in PlayerAudioLifecycle;
            // letting ExoPlayer also request AUDIOFOCUS_GAIN causes self-inflicted AUDIOFOCUS_LOSS.
            .setAudioAttributes(androidx.media3.common.AudioAttributes.Builder().setUsage(C.USAGE_MEDIA).setContentType(C.AUDIO_CONTENT_TYPE_MOVIE).build(), false)
            .setHandleAudioBecomingNoisy(true)
            .build()
    }
    return PlayerEngine(player,httpDataSourceFactory)
}
private data class PlayerGuideSnapshot(val channelPrograms:List<IptvProgram>,val guideNow:Long,val currentProgram:IptvProgram?,
    val nextProgram:IptvProgram?,val guideDayStart:Long,val selectedDayPrograms:List<IptvProgram>,val fullGuideEntries:List<Pair<IptvEntry,List<IptvProgram>>>)
@Composable
private fun HayTvPlayerSession.rememberPlayerGuide(programs:List<IptvProgram>,currentChannel:IptvEntry?,guideSource:IptvSource?):PlayerGuideSnapshot {
    val epgIndex = remember(programs) { programs.groupBy { it.channelId.trim().lowercase(Locale.ROOT) } }
    val epgNameIndex = remember(epgIndex) { epgIndex.keys.groupBy { key -> key.filter(Char::isLetterOrDigit) } }
    val channelPrograms = remember(epgIndex, currentChannel?.sourceId, currentChannel?.id, currentChannel?.epgId, currentChannel?.name) {
        val entry = currentChannel
        if (entry == null) emptyList() else {
            val exact = listOf(entry.epgId, entry.id).filter { it.isNotBlank() }.distinct().flatMap { epgIndex[it.trim().lowercase(Locale.ROOT)].orEmpty() }
            val matched = if (exact.isNotEmpty()) exact else epgNameIndex[entry.name.lowercase(Locale.ROOT).filter(Char::isLetterOrDigit)].orEmpty().flatMap { epgIndex[it].orEmpty() }
            matched.distinctBy { Triple(it.channelId, it.startMillis, it.endMillis) }.sortedBy { it.startMillis }
        }
    }
    val guideNow = System.currentTimeMillis()
    val currentProgram = channelPrograms.firstOrNull { it.startMillis <= guideNow && it.endMillis > guideNow }
    val nextProgram = channelPrograms.firstOrNull { it.startMillis > guideNow }
    val guideDayStart = remember(guideDayOffset, clock.substringBefore(":")) {
        java.util.Calendar.getInstance().apply { set(java.util.Calendar.HOUR_OF_DAY, 0); set(java.util.Calendar.MINUTE, 0); set(java.util.Calendar.SECOND, 0); set(java.util.Calendar.MILLISECOND, 0); add(java.util.Calendar.DAY_OF_YEAR, guideDayOffset) }.timeInMillis
    }
    val guideDayEnd = remember(guideDayStart) { java.util.Calendar.getInstance().apply { timeInMillis = guideDayStart; add(java.util.Calendar.DAY_OF_YEAR, 1) }.timeInMillis }
    val selectedDayPrograms = remember(channelPrograms, guideDayStart, guideDayEnd, guideSearch) {
        channelPrograms.filter { it.startMillis < guideDayEnd && it.endMillis > guideDayStart && it.title.contains(guideSearch.trim(), true) }
    }
    val fullGuideEntries = remember(channels, guideSource, epgIndex, epgNameIndex, fullGuideSearch, guideDayStart, guideDayEnd, fullGuideDialog) {
        if (!fullGuideDialog) emptyList() else channels.asSequence().filter { it.sourceId == guideSource?.id && it.kind == "live" && !hayIsRadioEntry(it) }
            .map { entry ->
                val exact = listOf(entry.epgId, entry.id).filter { it.isNotBlank() }.distinct().flatMap { epgIndex[it.trim().lowercase(Locale.ROOT)].orEmpty() }
                val available = if (exact.isNotEmpty()) exact else epgNameIndex[entry.name.lowercase(Locale.ROOT).filter(Char::isLetterOrDigit)].orEmpty().flatMap { epgIndex[it].orEmpty() }
                entry to available.filter { it.startMillis < guideDayEnd && it.endMillis > guideDayStart && (entry.name.contains(fullGuideSearch.trim(), true) || it.title.contains(fullGuideSearch.trim(), true)) }.sortedBy { it.startMillis }
            }.filter { it.second.isNotEmpty() }.toList()
    }

    return PlayerGuideSnapshot(channelPrograms,guideNow,currentProgram,nextProgram,guideDayStart,selectedDayPrograms,fullGuideEntries)
}

@Composable
private fun HayTvRadioStationStage(
    title:String,logo:String,playing:Boolean,requested:Boolean,controls:Boolean,contextWide:Boolean,
    compactPortrait:Boolean,playerMaxHeight:androidx.compose.ui.unit.Dp,onMinimize:()->Unit
) {
    val radioTheme=LocalTheme.current
    val stageWidth=if(controls && contextWide) .40f else .66f
    val logoSize=(playerMaxHeight*.16f).coerceIn(36.dp,92.dp)
    Box(Modifier.fillMaxSize().background(Brush.radialGradient(listOf(radioTheme.hues.a.copy(alpha=.22f),radioTheme.hues.b,Color.Black)))) {
        Column(Modifier.align(Alignment.Center).fillMaxWidth(stageWidth).widthIn(max=520.dp)
            .clip(premiumControlShape(radioTheme,16.dp)).background(hayalSurfaceBrush(radioTheme,video=true))
            .border(1.dp,radioTheme.hues.a.copy(alpha=.66f),premiumControlShape(radioTheme,16.dp))
            .padding(if(compactPortrait)14.dp else 18.dp).testTag("hayradio-full-station-stage"),
            horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(7.dp)){
            if(logo.isNotBlank()) AsyncImage(model=logo,contentDescription="Radyo istasyonu logosu",modifier=Modifier.size(logoSize),contentScale=ContentScale.Fit)
            else Icon(Icons.Rounded.Radio,null,tint=radioTheme.hues.a,modifier=Modifier.size(logoSize))
            Text(title,color=Color.White,fontSize=if(compactPortrait)18.sp else 25.sp,fontWeight=FontWeight.Bold,maxLines=2,overflow=TextOverflow.Ellipsis,textAlign=TextAlign.Center)
            Text(if(playing)"● CANLI • RADYO" else if(requested)"RADYO • BAĞLANIYOR / BEKLİYOR" else "RADYO • DURAKLATILDI",
                color=radioTheme.hues.a,fontSize=12.sp,fontWeight=FontWeight.SemiBold)
            if(controls)HayPlayerKey(Icons.Rounded.PictureInPictureAlt,"Ana ekranda dinle",34.dp,Modifier.fillMaxWidth(),focusIdentity="radio_full_minimize",onClick=onMinimize)
        }
    }
}

/** Separate composable bytecode boundaries keep the full player below JVM method-size limits. */
@Composable
private fun HayTvUiSection(content: @Composable () -> Unit) {
    content()
}

@Composable
private fun MediaModePill(
    title: String, icon: ImageVector, count: Int,
    selected: Boolean, enabled: Boolean, wide: Boolean, scale: Float = 1f, modifier: Modifier = Modifier, onClick: () -> Unit
) {
    var remoteFocused by remember { mutableStateOf(false) }
    val palette = homePalette(LocalTheme.current)
    val tone = palette[when (title) { "TV" -> 0; "DİZİ" -> 2; "FİLM" -> 1; "RADYO" -> 3; "FAVORİ TV" -> 4; else -> 5 }]
    Row(
        modifier.then(Modifier.onFocusChanged { remoteFocused = it.isFocused })
            .clip(RoundedCornerShape(14.dp))
            .background(hayalRibbonBrush(LocalTheme.current, tone, selected || remoteFocused, video = true))
            .border(if (remoteFocused) 2.dp else if (selected) 1.4.dp else .7.dp,
                if (remoteFocused) Color.White else if (selected) tone else tone.copy(alpha = .42f), RoundedCornerShape(14.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = (if (wide) 10.8.dp else 7.2.dp) * scale * 0.5f, vertical = 4.5.dp * scale),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (wide) 4.dp else 3.dp)
    ) {
        Icon(icon, null, tint = if (enabled) Color.White else HayTextMuted.copy(.35f), modifier = Modifier.size((if (wide) 13.2.dp else 10.8.dp) * scale))
        Text(title, color = if (enabled) Color.White else HayTextMuted.copy(.35f),
            fontSize = (if (wide) 9.sp else 7.2.sp) * scale, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
        Text(count.toString(), color = if (enabled) Color.White.copy(.80f) else HayTextMuted.copy(.30f),
            fontSize = (if (wide) 6.6.sp else 5.4.sp) * scale, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun TopPill(icon: androidx.compose.ui.graphics.vector.ImageVector?, label: String, wide: Boolean, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    Row(
        Modifier.onFocusChanged { focused = it.isFocused }
            .clip(CircleShape).background(if (focused) HayPurple.copy(alpha = .36f) else HayPanel)
            .border(if (focused) 2.dp else 1.dp, if (focused) Color.White else Color.White.copy(.13f), CircleShape)
            .clickable(onClick = onClick).padding(horizontal = if (wide) 16.dp else 9.dp, vertical = if (wide) 10.dp else 7.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        if (icon != null) Icon(icon, null, tint = Color.White, modifier = Modifier.size(if (wide) 19.dp else 14.dp))
        Text(label, color = Color.White, fontSize = if (wide) 14.sp else 9.sp, fontWeight = FontWeight.Medium, maxLines = 1)
    }
}

@Composable
private fun TopCircle(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, wide: Boolean, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    Box(
        Modifier.size(if (wide) 48.dp else 34.dp).onFocusChanged { focused = it.isFocused }
            .clip(CircleShape).background(if (focused) HayPurple.copy(alpha = .36f) else HayPanel)
            .border(if (focused) 2.dp else 1.dp, if (focused) Color.White else Color.White.copy(.13f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Icon(icon, label, tint = Color.White, modifier = Modifier.size(if (wide) 22.dp else 16.dp)) }
}

@Composable
private fun PlayerTopAction(
    icon: ImageVector,
    label: String,
    wide: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    val artTheme = LocalTheme.current
    val shape = if(artTheme.isArtReferenceTheme()) RoundedCornerShape(50) else RoundedCornerShape(10.dp)
    Row(
        modifier.height(if (wide) 34.dp else 27.dp).onFocusChanged { focused = it.isFocused }
            .clip(shape)
            .background(if (focused) HayPurple.copy(alpha = .42f) else HayPanel)
            .border(if (focused) 1.5.dp else .8.dp,
                if (focused) Color.White else HayPurpleBright.copy(alpha = .42f), shape)
            .artFrame(artTheme,focused).clickable(onClick = onClick)
            .padding(horizontal = if (wide) 11.dp else 7.dp),
        horizontalArrangement = Arrangement.spacedBy(if (wide) 6.dp else 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, label, tint = HayPurpleBright,
            modifier = Modifier.size(if (wide) 17.dp else 14.dp))
        Text(label, color = Color.White, fontSize = if (wide) 11.sp else 8.sp,
            fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

private val HayPlayerGold = Color(0xFFE7C58E)
private val LocalLiveCenter = compositionLocalOf { false }
private val LocalPlayerCinema = compositionLocalOf { false }
private val LocalApprovedPlayerLayout = compositionLocalOf<HayTvApprovedPlayerLayout?> { null }
private val LocalPlayerVisualStyle = compositionLocalOf { "classic" }
private val LocalReferenceContentMode = compositionLocalOf { "live" }
@Composable private fun htmlPlayerTheme():Boolean=PremiumHomeLayout.forWindow(LocalTheme.current.id,1280f,720f).htmlReference
@Composable private fun playerAccent(): Color = if(htmlPlayerTheme())LocalTheme.current.hues.a else when (LocalApprovedPlayerLayout.current) {
    HayTvApprovedPlayerLayout.NOVA -> Color(0xFFEBC58C)
    HayTvApprovedPlayerLayout.MOSAIC -> Color(0xFF9CED42)
    HayTvApprovedPlayerLayout.IVORY -> Color(0xFF780D2C)
    null -> when(HayTvAdaptiveLayout.fromKey(LocalPlayerVisualStyle.current)){
        HayTvAdaptiveLayout.ATLAS -> Color(0xFF26E3F0)
        HayTvAdaptiveLayout.CONTENT -> when(LocalReferenceContentMode.current){
            "movie" -> Color(0xFFF1C77B)
            "series" -> Color(0xFFC69BFF)
            else -> Color(0xFF26E3F0)
        }
        HayTvAdaptiveLayout.PRISM -> Color(0xFFFFC66B)
        HayTvAdaptiveLayout.SIGNATURE -> Color(0xFFE7C58E)
        HayTvAdaptiveLayout.HTML_RIGHT, HayTvAdaptiveLayout.HTML_THEATER -> Color(0xFFE7C58E)
        null -> if(LocalTheme.current.id!="midnight")LocalTheme.current.hues.a
            else if(LocalLiveCenter.current)Color(0xFF72ECDE) else if(LocalPlayerCinema.current)Color(0xFFD9B6FF) else HayPlayerGold
    }
}
@Composable private fun playerPanelInk(): Color =
    if(htmlPlayerTheme())homeInk(LocalTheme.current) else if (LocalApprovedPlayerLayout.current == HayTvApprovedPlayerLayout.IVORY) Color(0xFF2E261B) else Color.White
@Composable private fun playerPanelMuted(): Color =
    if(htmlPlayerTheme())homeMuted(LocalTheme.current) else if (LocalApprovedPlayerLayout.current == HayTvApprovedPlayerLayout.IVORY) Color(0xFF665A4D) else HayTextMuted
@Composable private fun hayPlayerGlassBrush(selected: Boolean = false): Brush = Brush.verticalGradient(
    if(htmlPlayerTheme()) listOf(if(selected)androidx.compose.ui.graphics.lerp(LocalTheme.current.panelFill,LocalTheme.current.hues.a,.24f) else LocalTheme.current.panelFill,LocalTheme.current.panelFill) else when (LocalApprovedPlayerLayout.current) {
        HayTvApprovedPlayerLayout.NOVA -> if (selected) listOf(Color(0xEF57472E), Color(0xEA2E2B28)) else listOf(Color(0xEC17293F), Color(0xEC0A1728))
        HayTvApprovedPlayerLayout.MOSAIC -> if (selected) listOf(Color(0xEF294C2C), Color(0xEF163620)) else listOf(Color(0xEC142E25), Color(0xEC0B2119))
        HayTvApprovedPlayerLayout.IVORY -> if (selected) listOf(Color(0xFFF5E1DD), Color(0xFFEBC9C2)) else listOf(Color(0xFFF8F1E5), Color(0xFFF0E5D4))
        null -> if (HayTvAdaptiveLayout.fromKey(LocalPlayerVisualStyle.current) != null) {
            val accent = playerAccent()
            if (selected) listOf(accent.copy(alpha = .43f), Color(0xE80B1220))
            else when(HayTvAdaptiveLayout.fromKey(LocalPlayerVisualStyle.current)){
                HayTvAdaptiveLayout.PRISM -> listOf(Color(0xE3431C4F),Color(0xE3160B29))
                HayTvAdaptiveLayout.SIGNATURE -> listOf(Color(0xEF292522),Color(0xEF161513))
                else -> listOf(Color(0xD91C2636),Color(0xD909101A))
            }
        } else if (LocalPlayerCinema.current) {
            if (selected) listOf(Color(0xDD6843AC), Color(0xD527194B)) else listOf(Color(0xD21D2B48), Color(0xB10B1125))
        } else if (selected) listOf(Color(0xBA786343), Color(0xB0392C1C)) else listOf(Color(0xA6263646), Color(0x990D1722))
    }
)
@Composable private fun hayPlayerPanelBrush(): Brush = Brush.linearGradient(
    if(htmlPlayerTheme()) listOf(LocalTheme.current.panelFill,LocalTheme.current.hues.b) else when (LocalApprovedPlayerLayout.current) {
        HayTvApprovedPlayerLayout.NOVA -> listOf(Color(0xF513263C), Color(0xFA080F1E))
        HayTvApprovedPlayerLayout.MOSAIC -> listOf(Color(0xF5182F24), Color(0xFA0B2017))
        HayTvApprovedPlayerLayout.IVORY -> listOf(Color(0xFBFFF8EC), Color(0xFBEDDFCA))
        null -> when (HayTvAdaptiveLayout.fromKey(LocalPlayerVisualStyle.current)) {
            HayTvAdaptiveLayout.ATLAS -> listOf(Color(0xDD142D42), Color(0xEF07141F))
            HayTvAdaptiveLayout.PRISM -> listOf(Color(0xDD25203B), Color(0xEF100A20))
            HayTvAdaptiveLayout.SIGNATURE,HayTvAdaptiveLayout.HTML_RIGHT,HayTvAdaptiveLayout.HTML_THEATER -> listOf(Color(0xEF252522), Color(0xFA10100F))
            HayTvAdaptiveLayout.CONTENT -> when(LocalReferenceContentMode.current){
                "movie" -> listOf(Color(0xEB30231F),Color(0xF2100C0B))
                "series" -> listOf(Color(0xEB31203F),Color(0xF2110B1C))
                else -> listOf(Color(0xE51B2535),Color(0xF2090D16))
            }
            null -> if (LocalPlayerCinema.current) listOf(Color(0xF51C2541), Color(0xFA0B1020)) else listOf(Color(0xF5263646), Color(0xFA0D1722))
        }
    }
)
@Composable private fun hayPlayerKeyBrush(selected: Boolean): Brush = Brush.verticalGradient(
    if(htmlPlayerTheme()) listOf(if(selected)androidx.compose.ui.graphics.lerp(LocalTheme.current.panelFill,LocalTheme.current.hues.a,.24f) else LocalTheme.current.panelFill,LocalTheme.current.panelFill) else when (LocalApprovedPlayerLayout.current) {
        HayTvApprovedPlayerLayout.NOVA -> if (selected) listOf(Color(0xFF594B32), Color(0xFF332B21)) else listOf(Color(0xFF23405D), Color(0xFF111E30))
        HayTvApprovedPlayerLayout.MOSAIC -> if (selected) listOf(Color(0xFF2C592D), Color(0xFF153D1F)) else listOf(Color(0xFF244339), Color(0xFF122B21))
        HayTvApprovedPlayerLayout.IVORY -> if (selected) listOf(Color(0xFFF2D9D7), Color(0xFFE7BBB9)) else listOf(Color(0xFFFDF7E9), Color(0xFFF0DFC4))
        null -> if (HayTvAdaptiveLayout.fromKey(LocalPlayerVisualStyle.current) != null) {
            if (selected) listOf(playerAccent().copy(alpha = .36f), Color(0xFF172332))
            else when(HayTvAdaptiveLayout.fromKey(LocalPlayerVisualStyle.current)){
                HayTvAdaptiveLayout.PRISM -> listOf(Color(0xFF482349),Color(0xFF24112F))
                HayTvAdaptiveLayout.SIGNATURE -> listOf(Color(0xFF35312A),Color(0xFF181716))
                else -> listOf(Color(0xFF273548),Color(0xFF131D29))
            }
        } else if (LocalPlayerCinema.current) {
            if (selected) listOf(Color(0xFF7040BA), Color(0xFF352064)) else listOf(Color(0xFF283550), Color(0xFF131D33))
        } else if (selected) listOf(Color(0xFF786343), Color(0xFF392C1C))
        else listOf(Color(0xFF43566A), Color(0xFF253443), Color(0xFF111C28))
    }
)

private data class ReferencePlayerAction(val icon:ImageVector,val title:String,val enabled:Boolean=true,val selected:Boolean=false,val run:()->Unit)

@Composable
private fun ReferencePlayerHeader(modifier:Modifier,style:String,mode:String,category:String,height:androidx.compose.ui.unit.Dp,
    onMode:(String)->Unit,onFavorites:(String)->Unit,onSources:()->Unit,onAdd:()->Unit,onSearch:()->Unit,onSettings:()->Unit){
    Row(modifier.fillMaxWidth().height(height).background(hayPlayerPanelBrush()).padding(horizontal=8.dp),
        verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(5.dp)){
        Text("HayPlayer",color=playerPanelInk(),fontSize=18.sp,fontWeight=FontWeight.Black,maxLines=1)
        Text(style,color=playerAccent(),fontSize=12.sp,fontWeight=FontWeight.Bold,maxLines=1)
        Box(Modifier.width(1.dp).height(23.dp).background(playerAccent().copy(alpha=.4f)))
        Row(Modifier.weight(1f).horizontalScroll(rememberScrollState()).focusGroup(),horizontalArrangement=Arrangement.spacedBy(5.dp)){
            listOf(Triple("TV","live",Icons.Rounded.LiveTv),Triple("Film","movie",Icons.Rounded.Movie),Triple("Dizi","series",Icons.Rounded.Theaters),Triple("Radyo","radio",Icons.Rounded.Radio)).forEach{(label,key,icon)->
                HayPlayerKey(icon,label,30.dp,selected=mode==key&&category !in setOf("Favori TV","Favori Radyo"),focusIdentity="ref_mode_$key"){onMode(key)}
            }
            HayPlayerKey(Icons.Rounded.Star,"Favori TV",30.dp,selected=category=="Favori TV",focusIdentity="ref_fav_tv"){onFavorites("live")}
            HayPlayerKey(Icons.Rounded.Star,"Favori Radyo",30.dp,selected=category=="Favori Radyo",focusIdentity="ref_fav_radio"){onFavorites("radio")}
        }
        HayPlayerKey(Icons.Rounded.PlaylistAdd,"",32.dp,description="Kaynaklar",onClick=onSources)
        HayPlayerKey(Icons.Rounded.Add,"",32.dp,description="Kaynak ekle",onClick=onAdd)
        HayPlayerKey(Icons.Rounded.Search,"",32.dp,description="Ara",onClick=onSearch)
        HayPlayerKey(Icons.Rounded.Settings,"",32.dp,description="Player ayarları",onClick=onSettings)
    }
}
@Composable private fun ReferencePlayerVideoTitle(modifier:Modifier,title:String,program:String,kindLabel:String){
    Column(modifier.clip(RoundedCornerShape(8.dp)).background(Color.Black.copy(alpha=.48f)).padding(8.dp),verticalArrangement=Arrangement.spacedBy(3.dp)){
        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(5.dp)){
            Text(kindLabel.uppercase(Locale.forLanguageTag("tr")),color=playerAccent(),fontSize=10.sp,fontWeight=FontWeight.Bold)
            Text(title,color=Color.White,fontSize=16.sp,fontWeight=FontWeight.Bold,maxLines=1,overflow=TextOverflow.Ellipsis)
        }
        if(program.isNotBlank())Text(program,color=Color.White,fontSize=12.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
    }
}
@Composable private fun ReferencePlayerTvFooter(actions:List<ReferencePlayerAction>,volume:Float,muted:Boolean,onVolume:(Float)->Unit,onFullscreen:()->Unit,layout:HayTvAdaptiveLayout?){
    Row(Modifier.fillMaxWidth().height(58.dp).testTag("hayplayer_context_tv_controls")
        .clip(RoundedCornerShape(13.dp)).background(hayPlayerPanelBrush()).border(1.dp,playerAccent().copy(alpha=.45f),RoundedCornerShape(13.dp)).padding(horizontal=5.dp,vertical=4.dp),
        verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(5.dp)){
        Row(Modifier.weight(1f).testTag("hayplayer_reference_tv_footer"),horizontalArrangement=Arrangement.spacedBy(3.dp),verticalAlignment=Alignment.CenterVertically){
            if(layout==HayTvAdaptiveLayout.PRISM){
                val transport=actions.filter{it.title in setOf("Önceki","Oynat","Duraklat","Sonraki")}
                val utilities=actions.filterNot{it in transport}
                Row(Modifier.weight(1f).horizontalScroll(rememberScrollState()).focusGroup(),horizontalArrangement=Arrangement.spacedBy(2.dp)){
                    utilities.take(4).forEach{ReferenceTvActionKey(it,false)}
                }
                Row(Modifier.testTag("hayplayer_prism_transport").focusGroup(),horizontalArrangement=Arrangement.spacedBy(3.dp),verticalAlignment=Alignment.CenterVertically){
                    transport.forEach{ReferenceTvActionKey(it,true)}
                }
                Row(Modifier.weight(1f).horizontalScroll(rememberScrollState()).focusGroup(),horizontalArrangement=Arrangement.spacedBy(2.dp)){
                    utilities.drop(4).forEach{ReferenceTvActionKey(it,false)}
                }
            }else Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).focusGroup(),horizontalArrangement=Arrangement.spacedBy(3.dp),verticalAlignment=Alignment.CenterVertically){
                actions.forEach{ReferenceTvActionKey(it,layout==HayTvAdaptiveLayout.SIGNATURE)}
            }
        }
        Box(Modifier.width(1.dp).height(32.dp).background(playerAccent().copy(.42f)))
        HayTvSlider(value=if(muted)0f else volume.coerceIn(0f,1f),onValueChange=onVolume,modifier=Modifier.width(104.dp).height(26.dp),
            colors=SliderDefaults.colors(thumbColor=playerAccent(),activeTrackColor=playerAccent(),inactiveTrackColor=Color(0xFF263244)))
        Text("${if(muted)0 else (volume*100).toInt()}",color=playerPanelInk(),fontSize=10.sp)
        Column(horizontalAlignment=Alignment.CenterHorizontally){
            HayPlayerKey(Icons.Rounded.Fullscreen,"",32.dp,description="Tam ekran",onClick=onFullscreen)
            Text("Tam ekran",color=playerPanelInk(),fontSize=9.sp)
        }
    }
}

/** Two concise real EPG entries keep the screen clear while live playback continues. */
@Composable
private fun ReferenceCompactLiveGuide(name:String,current:IptvProgram?,next:IptvProgram?,now:Long,archive:String,enabled:Boolean,onGuide:()->Unit){
    val accent=playerAccent()
    Column(Modifier.fillMaxWidth().testTag("hayplayer_compact_live_guide"),verticalArrangement=Arrangement.spacedBy(4.dp)){
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(5.dp)){
            Icon(Icons.Rounded.CalendarMonth,null,tint=accent,modifier=Modifier.size(15.dp))
            Text(name.ifBlank{"Yayın akışı (EPG)"},Modifier.weight(1f),color=playerPanelInk(),fontSize=12.sp,fontWeight=FontWeight.Bold,maxLines=1,overflow=TextOverflow.Ellipsis)
            HayPlayerKey(Icons.Rounded.ExpandMore,"",24.dp,Modifier.testTag("hayplayer_context_tv_epg"),enabled=enabled,description="Yayın akışı",onClick=onGuide)
        }
        if(archive.isNotBlank())Text("Arşiv · $archive",color=playerPanelMuted(),fontSize=10.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
        if(enabled)listOf("Şimdi" to current,"Sonra" to next).forEach{(label,program)->
            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(4.dp)){
                Text(label,color=accent,fontSize=10.sp,fontWeight=FontWeight.Bold,modifier=Modifier.width(34.dp),maxLines=1)
                Text(program?.title?:"Program bilgisi yok",Modifier.weight(1f),color=playerPanelInk(),fontSize=10.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
                if(program!=null)Text(SimpleDateFormat("HH:mm",Locale.getDefault()).format(Date(program.startMillis)),color=playerPanelMuted(),fontSize=9.sp,maxLines=1)
            }
            if(label=="Şimdi"&&program!=null)LinearProgressIndicator(progress={((now-program.startMillis).toDouble()/(program.endMillis-program.startMillis).coerceAtLeast(1L)).toFloat().coerceIn(0f,1f)},modifier=Modifier.fillMaxWidth().height(3.dp),color=accent)
        }
    }
}

@Composable
private fun ReferenceTvActionKey(action:ReferencePlayerAction,emphasizePlay:Boolean){
    val isPlay=action.title=="Oynat"||action.title=="Duraklat"
    val width=if(emphasizePlay&&isPlay)54.dp else 42.dp
    Column(Modifier.width(width),horizontalAlignment=Alignment.CenterHorizontally){
        HayPlayerKey(action.icon,"",if(emphasizePlay&&isPlay)36.dp else 32.dp,Modifier.width(width),selected=action.selected,enabled=action.enabled,
            description=action.title,focusIdentity="ref_footer_${action.title}",onClick=action.run)
        Text(action.title,color=playerPanelInk(),fontSize=9.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
    }
}

@Composable
private fun ReferenceVodFooter(series:Boolean,position:Long,duration:Long,seekable:Boolean,
    lead:List<ReferencePlayerAction>,transport:List<ReferencePlayerAction>,following:List<ReferencePlayerAction>,
    volume:Float,muted:Boolean,onSeek:(Float)->Unit,onVolume:(Float)->Unit) {
    val accent=playerAccent()
    Column(Modifier.fillMaxWidth().testTag(if(series)"hayplayer_context_series_controls" else "hayplayer_context_film_controls")
        .clip(RoundedCornerShape(12.dp)).background(hayPlayerPanelBrush()).border(1.dp,accent.copy(alpha=.45f),RoundedCornerShape(12.dp))
        .padding(horizontal=8.dp,vertical=5.dp),verticalArrangement=Arrangement.spacedBy(4.dp)){
        Row(Modifier.fillMaxWidth().testTag("hayplayer_reference_vod_timeline"),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
            Text(if(duration>0L)timeLabel(position) else "–:–",color=playerPanelInk(),fontSize=11.sp)
            HayTvSlider(value=if(duration>0L)(position.toFloat()/duration).coerceIn(0f,1f) else 0f,onValueChange=onSeek,
                modifier=Modifier.weight(1f).height(25.dp).testTag("hayplayer_context_seek"),enabled=seekable,
                colors=SliderDefaults.colors(thumbColor=accent,activeTrackColor=accent,inactiveTrackColor=Color(0xFF49444A),disabledInactiveTrackColor=Color(0xFF60595E),disabledActiveTrackColor=accent.copy(alpha=.45f)))
            Text(if(duration>0L)timeLabel(duration) else "Süre yok",color=playerPanelMuted(),fontSize=10.sp)
        }
        Row(Modifier.fillMaxWidth().testTag("hayplayer_reference_vod_transport"),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(5.dp)){
            Row(Modifier.weight(1f).horizontalScroll(rememberScrollState()).focusGroup(),horizontalArrangement=Arrangement.spacedBy(2.dp)){lead.forEach{ReferenceVodKey(it)}}
            Row(horizontalArrangement=Arrangement.spacedBy(4.dp),verticalAlignment=Alignment.CenterVertically){
                transport.forEachIndexed{index,action->ReferenceVodKey(action,if(index==2)46.dp else 30.dp,when(index){0->"hayplayer_context_previous";4->"hayplayer_context_next";else->""})}
            }
            Row(Modifier.weight(1f).horizontalScroll(rememberScrollState()).focusGroup(),horizontalArrangement=Arrangement.spacedBy(2.dp)){following.forEach{ReferenceVodKey(it)}
                HayTvSlider(value=if(muted)0f else volume.coerceIn(0f,1f),onValueChange=onVolume,modifier=Modifier.width(92.dp).height(25.dp),colors=SliderDefaults.colors(thumbColor=accent,activeTrackColor=accent,inactiveTrackColor=Color(0xFF49444A)))
            }
        }
    }
}
@Composable
private fun ReferenceVodKey(action:ReferencePlayerAction,height:androidx.compose.ui.unit.Dp=30.dp,tag:String=""){
    Column(Modifier.widthIn(min=45.dp,max=78.dp),horizontalAlignment=Alignment.CenterHorizontally){
        HayPlayerKey(action.icon,"",height,Modifier.width(height+8.dp).then(if(tag.isNotEmpty())Modifier.testTag(tag) else Modifier),
            selected=action.selected,enabled=action.enabled,description=action.title,focusIdentity="ref_vod_${action.title}",onClick=action.run)
        Text(action.title,color=playerPanelInk().copy(alpha=if(action.enabled)1f else .45f),fontSize=9.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
    }
}

/** Inline list is independent of the playback surface: selecting a category only filters the catalog. */
@Composable
private fun ReferenceInlineCategories(categories:List<HayCategory>, selected:String, placement:String, onSelect:(String)->Unit) {
    if(categories.isEmpty()) return
    val ordered=remember(categories){categories.sortedBy { if(it.filterKey=="Tümü") 0 else if(it.filterKey.startsWith("Favori")) 2 else 1 }}
    val state=rememberLazyListState()
    LazyRow(Modifier.fillMaxWidth().height(HayTvPrismGeometry.CATEGORY_HEIGHT.dp).testTag("hayplayer_inline_categories_$placement").focusGroup(),
        state=state,verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(3.dp),contentPadding=PaddingValues(horizontal=2.dp)) {
        items(ordered,key={it.filterKey}){ item ->
            HayPlayerKey(null,item.title,30.dp,Modifier.testTag("hayplayer_inline_category_${item.filterKey}"),
                selected=selected==item.filterKey,description="Kategori: ${item.title}",focusIdentity=if(placement=="atlas") "atlas_category_${item.filterKey}" else "inline_${placement}_${item.filterKey}"){onSelect(item.filterKey)}
        }
    }
}

@Composable private fun PremiumPlayerRibbon(modifier: Modifier, mode: String, category: String, categories: List<Pair<String, String>>, onMode: (String) -> Unit, onCategory: (String) -> Unit, onBrowse: () -> Unit,
    onFavoriteMode: ((String) -> Unit)? = null, categoryHeading: String = "") {
    Column(modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(hayPlayerPanelBrush()).border(1.dp, playerAccent().copy(alpha=.45f), RoundedCornerShape(14.dp)).padding(5.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(Modifier.fillMaxWidth().focusGroup(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            HayPlayerKey(Icons.Rounded.LiveTv, "TV", 30.dp, Modifier.weight(1f), selected = mode == "live", focusIdentity = "cinema_mode_live") { onMode("live") }
            HayPlayerKey(Icons.Rounded.Movie, "Film", 30.dp, Modifier.weight(1f), selected = mode == "movie", focusIdentity = "cinema_mode_movie") { onMode("movie") }
            HayPlayerKey(Icons.Rounded.Theaters, "Dizi", 30.dp, Modifier.weight(1f), selected = mode == "series", focusIdentity = "cinema_mode_series") { onMode("series") }
            HayPlayerKey(Icons.Rounded.Radio, "Radyo", 30.dp, Modifier.weight(1f), selected = mode == "radio", focusIdentity = "cinema_mode_radio") { onMode("radio") }
            if (onFavoriteMode != null) {
                HayPlayerKey(Icons.Rounded.Star, "Favori TV", 30.dp, Modifier.weight(1f), selected = category == "Favori TV", focusIdentity = "adaptive_fav_tv") { onFavoriteMode("live") }
                HayPlayerKey(Icons.Rounded.Star, "Favori Radyo", 30.dp, Modifier.weight(1f), selected = category == "Favori Radyo", focusIdentity = "adaptive_fav_radio") { onFavoriteMode("radio") }
            }
            HayPlayerKey(Icons.Rounded.GridView, "İçerikler", 30.dp, Modifier.weight(1f), focusIdentity = "cinema_browse") { onBrowse() }
        }
        if(categories.isNotEmpty())Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).focusGroup(), horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
            if (categoryHeading.isNotBlank()) Text(categoryHeading, modifier = Modifier.testTag("hayplayer_context_categories"), color = playerAccent(), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            categories.forEach { (label, key) ->
                androidx.compose.runtime.key(key) {
                    HayPlayerKey(null, label, 28.dp, selected = key == category, description = "Kategori: $label", focusIdentity = "cinema_category_$key") { onCategory(key) }
                }
            }
        }
    }
}

@Composable
private fun HayPlayerKey(icon: ImageVector?, label: String, height: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier, selected: Boolean = false, enabled: Boolean = true, description: String = label, focusIdentity: String = "", onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    val section = LocalFocusSection.current
    val keyId = remember(label, description, icon?.name, focusIdentity) { buildStableFocusKey("hp_key", focusIdentity.ifBlank { description.ifBlank { label.ifBlank { icon?.name.orEmpty() } } }) }
    val requester = rememberHayalFocusRequester(section, keyId, enabled = enabled, isFocusedProvider = { focused })
    val shape = premiumControlShape(LocalTheme.current, if (LocalPlayerCinema.current || LocalApprovedPlayerLayout.current != null || HayTvAdaptiveLayout.fromKey(LocalPlayerVisualStyle.current) != null) 13.dp else 8.dp)
    val accent = playerAccent()
    val ink = playerPanelInk()
    val mutedInk = playerPanelMuted()
    val focusStroke = if (LocalApprovedPlayerLayout.current == HayTvApprovedPlayerLayout.IVORY) accent else Color.White
    val keyBringIntoView = remember { BringIntoViewRequester() }
    LaunchedEffect(focused) { if(focused) runCatching { keyBringIntoView.bringIntoView() } }
    Row(modifier.focusRequester(requester).bringIntoViewRequester(keyBringIntoView).height(height).widthIn(min = height - 2.dp).onFocusChanged {
        focused = it.isFocused
        if (it.isFocused) HayalFocusHub.rememberItem(section, keyId) else HayalFocusHub.reportFocusLost(section, keyId)
    }
        .shadow(if (focused) 5.dp else 2.dp, shape).clip(shape).background(hayPlayerKeyBrush(selected || focused))
        .border(if (focused) 2.dp else 1.dp, if (focused) focusStroke else if (selected) accent else Color(0xFF53677C), shape)
        .clickable(enabled = enabled, role = androidx.compose.ui.semantics.Role.Button, onClick = onClick).padding(horizontal = if (label.isEmpty()) 4.dp else 7.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally)) {
        if (icon != null) Icon(icon, description.ifBlank { null }, tint = if (!enabled) mutedInk.copy(.4f) else if (selected || focused) accent else ink, modifier = Modifier.size(if (height > 34.dp) 20.dp else 16.dp))
        if (label.isNotEmpty()) Text(label, color = if (!enabled) mutedInk.copy(.4f) else if (selected || focused) accent else ink,
            fontSize = if (height > 34.dp) 12.sp else 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun HayPlayerToolTile(icon: ImageVector, title: String, subtitle: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    val section = LocalFocusSection.current
    val keyId = remember(title, icon.name) { buildStableFocusKey("hp_tool", title) }
    val requester = rememberHayalFocusRequester(section, keyId, contentId = title, enabled = enabled, isFocusedProvider = { focused })
    val shape = RoundedCornerShape(if(LocalPlayerCinema.current) 13.dp else 8.dp)
    val accent = playerAccent()
    val ink = playerPanelInk()
    val mutedInk = playerPanelMuted()
    val stroke = if (LocalApprovedPlayerLayout.current == HayTvApprovedPlayerLayout.IVORY) accent else Color.White
    Column(modifier.focusRequester(requester).heightIn(min = 58.dp).onFocusChanged {
        focused = it.isFocused
        if (it.isFocused) HayalFocusHub.rememberItem(section, keyId, contentId = title) else HayalFocusHub.reportFocusLost(section, keyId)
    }.shadow(2.dp, shape).clip(shape)
        .background(hayPlayerKeyBrush(focused)).border(if (focused) 2.dp else 1.dp, if (focused) stroke else Color(0xFF53677C), shape)
        .clickable(enabled = enabled, role = androidx.compose.ui.semantics.Role.Button, onClick = onClick).padding(7.dp), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically)) {
        Icon(icon, null, tint = if (enabled) accent else mutedInk.copy(.4f), modifier = Modifier.size(22.dp))
        Text(title, color = if (enabled) ink else mutedInk.copy(.4f), fontSize = 10.sp, textAlign = TextAlign.Center)
        if (subtitle.isNotBlank()) Text(subtitle, color = mutedInk, fontSize = 9.sp, textAlign = TextAlign.Center)
    }
}

@Composable
private fun PlayerTransportButton(
    icon: ImageVector,
    description: String,
    wide: Boolean,
    largeSize: androidx.compose.ui.unit.Dp,
    compactSize: androidx.compose.ui.unit.Dp,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    val section = LocalFocusSection.current
    val keyId = remember(description, icon.name) { buildStableFocusKey("hp_transport", description.ifBlank { icon.name }) }
    val requester = rememberHayalFocusRequester(section, keyId, enabled = enabled, isFocusedProvider = { focused })
    val artTheme = LocalTheme.current
    val size = if (wide) largeSize else compactSize
    val shape = if(artTheme.isParchmentTheme()) RoundedCornerShape(50) else RoundedCornerShape(8.dp)
    Box(
        Modifier.size(size)
            .focusRequester(requester)
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) HayalFocusHub.rememberItem(section, keyId) else HayalFocusHub.reportFocusLost(section, keyId)
            }
            .clip(shape)
            .background(if (focused) Brush.linearGradient(listOf(HayPurple, HayPanel))
                else if(artTheme.isArtReferenceTheme() || artTheme.isSignatureTheme()) hayalSurfaceBrush(artTheme,video=true) else Brush.linearGradient(listOf(Color(0x332C2340), Color(0x22101420))))
            .border(if (focused) 1.6.dp else .6.dp,
                if (focused) Color.White else Color.White.copy(.10f), shape)
            .artFrame(artTheme,focused).clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, description, tint = Color.White,
            modifier = Modifier.size(if (wide) 24.dp else 18.dp))
    }
}

@Composable
private fun PlayerMuteButton(muted: Boolean, wide: Boolean, onClick: () -> Unit, enabled: Boolean = true) {
    var focused by remember { mutableStateOf(false) }
    val section = LocalFocusSection.current
    val requester = rememberHayalFocusRequester(section, "hp_mute", enabled = enabled, isFocusedProvider = { focused })
    val artTheme = LocalTheme.current
    val shape = if(artTheme.isParchmentTheme()) RoundedCornerShape(50) else RoundedCornerShape(8.dp)
    Box(
        Modifier.size(if (wide) 30.dp else 24.dp)
            .focusRequester(requester)
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) HayalFocusHub.rememberItem(section, "hp_mute") else HayalFocusHub.reportFocusLost(section, "hp_mute")
            }
            .clip(shape)
            .background(if (focused) HayPurple.copy(alpha = .32f) else Color.Transparent)
            .border(if (focused) 1.4.dp else 0.dp, if (focused) Color.White else Color.Transparent, shape)
            .artFrame(artTheme,focused).clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(if (muted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
            if (muted) "Sesi aç" else "Sesi kapat", tint = Color.White,
            modifier = Modifier.size(if (wide) 21.dp else 17.dp))
    }
}

@Composable
private fun PlayerSpeedButton(speed: Float, wide: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    var focused by remember { mutableStateOf(false) }
    val section = LocalFocusSection.current
    val requester = rememberHayalFocusRequester(section, "hp_speed", enabled = enabled, isFocusedProvider = { focused })
    val artTheme = LocalTheme.current
    val size = if (wide) 34.dp else 27.dp
    val shape = if(artTheme.isArtReferenceTheme()) RoundedCornerShape(50) else RoundedCornerShape(10.dp)
    Row(
        modifier.focusRequester(requester).height(size).onFocusChanged {
            focused = it.isFocused
            if (it.isFocused) HayalFocusHub.rememberItem(section, "hp_speed") else HayalFocusHub.reportFocusLost(section, "hp_speed")
        }.clip(shape)
            .background(if (focused) HayPurple.copy(alpha = .36f) else Color.White.copy(alpha = .09f))
            .border(if (focused) 1.8.dp else 1.dp, if (focused) Color.White else Color.White.copy(alpha = .14f), shape)
            .artFrame(artTheme,focused).clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = if (wide) 7.dp else 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Icon(Icons.Rounded.Speed, "Oynatma hızı", tint = Color.White,
            modifier = Modifier.size(if (wide) 17.dp else 14.dp))
        Text(text = "Hız " + speed.toString() + "x", color = Color.White,
            fontSize = if (wide) 10.sp else 8.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

@Composable
private fun PlayerBottomIcon(
    icon: ImageVector,
    description: String,
    wide: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    var focused by remember { mutableStateOf(false) }
    val artTheme = LocalTheme.current
    val size = if (wide) 28.dp else 23.dp
    val shape = if(artTheme.isParchmentTheme()) RoundedCornerShape(50) else RoundedCornerShape(9.dp)
    Box(
        modifier.size(size)
            .onFocusChanged { focused = it.isFocused }
            .clip(shape)
            .background(Brush.linearGradient(if (focused) listOf(HayPurple, HayPanel) else listOf(Color.White.copy(.055f), Color.White.copy(.055f))))
            .border(if (focused) 1.3.dp else .6.dp,
                if (focused) Color.White else HayPurpleBright.copy(.18f), shape)
            .artFrame(artTheme,focused).clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, description, tint = Color.White,
            modifier = Modifier.size(if (wide) 18.dp else 14.dp))
    }
}

@Composable
private fun RailAction(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, wide: Boolean, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(11.dp)
    Column(
        Modifier.fillMaxWidth().height(if (wide) 48.dp else 42.dp)
            .onFocusChanged { focused = it.isFocused }
            .clip(shape)
            .background(if (focused) HayPurple.copy(alpha = .30f) else Color.White.copy(alpha = .035f))
            .border(
                if (focused) 1.4.dp else .7.dp,
                if (focused) HayPurpleBright else Color.White.copy(alpha = .12f),
                shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 2.dp, vertical = 3.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            Modifier.size(if (wide) 27.dp else 23.dp).clip(CircleShape)
                .background(if (focused) HayPurple.copy(alpha = .48f) else Color.White.copy(alpha = .075f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, label, tint = Color.White, modifier = Modifier.size(if (wide) 18.dp else 15.dp))
        }
        Text(
            label,
            color = if (focused) Color.White else HayTextMuted,
            fontSize = if (wide) 7.5.sp else 5.5.sp,
            fontWeight = if (focused) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun timeLabel(milliseconds: Long): String {
    val total = (milliseconds / 1000L).coerceAtLeast(0L)
    return String.format(Locale.getDefault(), "%02d:%02d", total / 60L, total % 60L)
}
 
internal fun resolveMultiViewSlots(
    currentSlots: List<String>,
    availableOrderedKeys: List<String>,
    savedKeys: List<String>,
    initialKey: String?,
    alreadyRestored: Boolean,
    initialKeyChanged: Boolean,
    maxSlots: Int = 4
): List<String> {
    val availableSet = availableOrderedKeys.toSet()
    val validInitial = initialKey?.takeIf { it.isNotBlank() && it in availableSet }
    val resolved = if (!alreadyRestored) {
        (listOfNotNull(validInitial) +
            savedKeys.filter { it.isNotBlank() && it in availableSet } +
            availableOrderedKeys.filter { it.isNotBlank() })
            .distinct()
            .take(maxSlots)
            .toMutableList()
    } else {
        val seen = mutableSetOf<String>()
        val kept = MutableList(maxSlots) { index ->
            val existing = currentSlots.getOrNull(index).orEmpty()
            if (existing.isNotBlank() && existing in availableSet && seen.add(existing)) existing else ""
        }
        if (initialKeyChanged && validInitial != null) {
            val existingIndex = kept.indexOf(validInitial)
            if (existingIndex > 0) {
                kept[existingIndex] = kept[0]
                kept[0] = validInitial
            } else if (existingIndex == -1) {
                kept[0] = validInitial
            }
        }
        kept
    }
    while (resolved.size < maxSlots) resolved.add("")
    return resolved.take(maxSlots)
}

@Composable
internal fun HayTvMultiViewDialog(
    entries: List<IptvEntry>,
    favoriteEntries: List<IptvEntry>,
    initialEntry: IptvEntry?,
    sourceNames: Map<String, String>,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var appInForeground by remember(lifecycleOwner) {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED))
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> appInForeground = true
                Lifecycle.Event.ON_STOP -> appInForeground = false
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            HayalAudioFocusCoordinator.release(HayalAudioFocusCoordinator.Owner.MULTIVIEW)
        }
    }
    val multiPrefs = remember(context) { context.getSharedPreferences("haytv_multiview", android.content.Context.MODE_PRIVATE) }
    var slotCount by remember { mutableIntStateOf(multiPrefs.getInt("slot_count", 2).coerceIn(2, 4)) }
    var maximizedSlot by remember { mutableIntStateOf(-1) }
    var focusedSlot by remember { mutableIntStateOf(0) }
    var refreshGeneration by remember { mutableIntStateOf(0) }
    val slotRefreshGenerations = remember { androidx.compose.runtime.mutableStateListOf(0, 0, 0, 0) }
    val slotFocusRequesters = remember { List(4) { FocusRequester() } }
    val selectedIds = remember { androidx.compose.runtime.mutableStateListOf<String>() }
    var channelsRestored by remember { mutableStateOf(false) }
    var allMuted by remember(multiPrefs) { mutableStateOf(multiPrefs.getBoolean("all_muted", false)) }
    val mutedSlots = remember(multiPrefs) {
        androidx.compose.runtime.mutableStateListOf(*((0..3).map { index ->
            multiPrefs.getBoolean("slot_muted_$index", false)
        }).toTypedArray())
    }
    val slotVolumes = remember(multiPrefs) {
        androidx.compose.runtime.mutableStateListOf(*((0..3).map { index ->
            multiPrefs.getFloat("slot_volume_$index", 1f).coerceIn(0f, 1f)
        }).toTypedArray())
    }
    val slotResizeModes = remember(multiPrefs) {
        androidx.compose.runtime.mutableStateListOf(*((0..3).map { index ->
            multiPrefs.getInt("slot_resize_$index", 0).coerceIn(0, 2)
        }).toTypedArray())
    }
    var lastInitialKey by remember { mutableStateOf<String?>(null) }
    fun entryKey(entry: IptvEntry): String = "${entry.sourceId}|${entry.id}"
    LaunchedEffect(entries, initialEntry?.sourceId, initialEntry?.id) {
        val availableKeys = entries.map(::entryKey)
        val initialKey = initialEntry?.let(::entryKey)
        val savedKeys = multiPrefs.getString("slot_channels", "").orEmpty().split("\n")
        val updated = resolveMultiViewSlots(
            currentSlots = selectedIds.toList(),
            availableOrderedKeys = availableKeys,
            savedKeys = savedKeys,
            initialKey = initialKey,
            alreadyRestored = channelsRestored,
            initialKeyChanged = channelsRestored && initialKey != lastInitialKey
        )
        if (selectedIds.size != updated.size || selectedIds.toList() != updated) {
            selectedIds.clear()
            selectedIds.addAll(updated)
        }
        lastInitialKey = initialKey
        channelsRestored = true
    }
    LaunchedEffect(selectedIds.toList(), channelsRestored) {
        if (channelsRestored) multiPrefs.edit().putString("slot_channels", selectedIds.joinToString("\n")).apply()
    }
    LaunchedEffect(slotCount) {
        multiPrefs.edit().putInt("slot_count", slotCount).apply()
    }
    LaunchedEffect(slotVolumes.toList()) {
        multiPrefs.edit().apply {
            slotVolumes.forEachIndexed { index, volume -> putFloat("slot_volume_$index", volume.coerceIn(0f, 1f)) }
        }.apply()
    }
    LaunchedEffect(mutedSlots.toList()) {
        multiPrefs.edit().apply {
            mutedSlots.forEachIndexed { index, muted -> putBoolean("slot_muted_$index", muted) }
        }.apply()
    }
    LaunchedEffect(slotResizeModes.toList()) {
        multiPrefs.edit().apply {
            slotResizeModes.forEachIndexed { index, mode -> putInt("slot_resize_$index", mode.coerceIn(0, 2)) }
        }.apply()
    }
    LaunchedEffect(allMuted) {
        multiPrefs.edit().putBoolean("all_muted", allMuted).apply()
    }
    LaunchedEffect(maximizedSlot, slotCount) {
        val targetSlot = (if (maximizedSlot >= 0) maximizedSlot else focusedSlot).coerceIn(0, slotCount - 1)
        delay(80)
        runCatching { slotFocusRequesters[targetSlot].requestFocus() }
    }
    HayTvDialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize(), color = Color(0xFF070910)) {
            Column(Modifier.fillMaxSize().padding(12.dp).focusGroup().onPreviewKeyEvent { event ->
                val key = event.nativeKeyEvent
                if (key.action == android.view.KeyEvent.ACTION_DOWN) {
                    val directSlot = when (key.keyCode) {
                        android.view.KeyEvent.KEYCODE_1 -> 0
                        android.view.KeyEvent.KEYCODE_2 -> 1
                        android.view.KeyEvent.KEYCODE_3 -> 2
                        android.view.KeyEvent.KEYCODE_4 -> 3
                        else -> -1
                    }
                    if (directSlot >= 0 && directSlot < slotCount) {
                        focusedSlot = directSlot
                        maximizedSlot = -1
                        slotFocusRequesters[directSlot].requestFocus()
                        true
                    } else false
                } else false
            }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("HAYTV • ÇOKLU EKRAN", color = Color.White, fontWeight = FontWeight.Black, fontSize = 18.sp)
                        Text("Pencereyi seç, kanal ata veya ekranları yer değiştir.", color = Color(0xFFB8BDCE), fontSize = 10.sp)
                    }
                    FilterChip(modifier = Modifier.hayTvFocusOutline(), selected = slotCount == 2, onClick = { slotCount = 2; maximizedSlot = -1 }, label = { Text("2 ekran") })
                    Spacer(Modifier.width(6.dp))
                    FilterChip(modifier = Modifier.hayTvFocusOutline(), selected = slotCount == 3, onClick = { slotCount = 3; maximizedSlot = -1 }, label = { Text("3 ekran") })
                    Spacer(Modifier.width(6.dp))
                    FilterChip(modifier = Modifier.hayTvFocusOutline(), selected = slotCount == 4, onClick = { slotCount = 4; maximizedSlot = -1 }, label = { Text("4 ekran") })
                    HayTvTextButton(onClick = { refreshGeneration++ }) {
                        Text("Yayınları yenile", color = Color.White, fontSize = 10.sp)
                    }
                    HayTvTextButton(onClick = { allMuted = !allMuted }) {
                        Text(if (allMuted) "Tüm sesi aç" else "Tüm sesi kapat", color = if (allMuted) HayPurpleBright else Color.White, fontSize = 10.sp)
                    }
                    HayTvIconButton(onClick = onClose) { Icon(Icons.Rounded.Close, "Kapat", tint = Color.White) }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Text("PENCEREYE GEÇ:", color = Color(0xFFB8BDCE), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    repeat(slotCount) { slot ->
                        FilterChip(
                            selected = focusedSlot == slot,
                            onClick = {
                                focusedSlot = slot
                                maximizedSlot = -1
                                slotFocusRequesters[slot].requestFocus()
                            },
                            label = { Text("Ekran ${slot + 1}", fontSize = 10.sp) }
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    Text("Kumandada 1–4 tuşlarıyla doğrudan geçiş", color = Color(0xFF9BA9BD), fontSize = 8.sp)
                }
                Spacer(Modifier.height(6.dp))
                val visibleSlots = if (maximizedSlot >= 0) listOf(maximizedSlot) else (0 until slotCount).toList()
                visibleSlots.chunked(2).forEach { rowSlots ->
                    Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        rowSlots.forEach { slotIndex ->
                            key(slotIndex) {
                                val selectedId = selectedIds.getOrNull(slotIndex).orEmpty()
                                val entry = entries.firstOrNull { entryKey(it) == selectedId }
                                var menuOpen by remember { mutableStateOf(false) }
                                var pickerSearch by remember { mutableStateOf("") }
                                var pickerFavoritesOnly by remember { mutableStateOf(false) }
                                var swapMenuOpen by remember { mutableStateOf(false) }
                                var slotFocused by remember { mutableStateOf(false) }
                                var tileError by remember(entry?.sourceId, entry?.id, entry?.streamUrl) { mutableStateOf(false) }
                                var tileErrorMessage by remember(entry?.sourceId, entry?.id, entry?.streamUrl) { mutableStateOf("") }
                                var tileBuffering by remember(entry?.sourceId, entry?.id, entry?.streamUrl) { mutableStateOf(entry != null) }
                                var tileRetryCount by remember(entry?.sourceId, entry?.id, entry?.streamUrl) { mutableIntStateOf(0) }
                                var lastPositionMs by remember(entry?.sourceId, entry?.id, entry?.streamUrl) { mutableLongStateOf(-1L) }
                                var stalledSamples by remember(entry?.sourceId, entry?.id, entry?.streamUrl) { mutableIntStateOf(0) }
                                var trackMenuType by remember { mutableIntStateOf(C.TRACK_TYPE_UNKNOWN) }
                                var swipeDistance by remember { mutableFloatStateOf(0f) }
                                Column(Modifier.weight(1f).fillMaxHeight().onFocusChanged { state -> if (state.hasFocus) focusedSlot = slotIndex }.focusGroup().clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF151927))
                                    .border(if (slotFocused) 2.dp else 1.dp, if (slotFocused) HayPurpleBright else Color.White.copy(.15f), RoundedCornerShape(12.dp))
                                    .padding(6.dp)) {
                                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                        Row(Modifier.weight(1f)
                                            .focusRequester(slotFocusRequesters[slotIndex])
                                            .onFocusChanged {
                                                slotFocused = it.isFocused
                                                if (it.isFocused) focusedSlot = slotIndex
                                            }
                                            .clickable { focusedSlot = slotIndex; menuOpen = true }
                                            .padding(5.dp),
                                            verticalAlignment = Alignment.CenterVertically) {
                                            Text("${slotIndex + 1}. " + (entry?.let { item ->
                                                val sourceLabel = sourceNames[item.sourceId].orEmpty()
                                                if (sourceLabel.isBlank()) item.name else item.name + " • " + sourceLabel
                                            } ?: "Boş pencere • Kanal seç"),
                                                color = Color.White, modifier = Modifier.weight(1f), maxLines = 1,
                                                overflow = TextOverflow.Ellipsis, fontSize = 11.sp)
                                            Icon(Icons.Rounded.ExpandMore, null, tint = Color.White)
                                        }
                                        HayTvTextButton(
                                            onClick = {
                                                focusedSlot = slotIndex
                                                maximizedSlot = if (maximizedSlot == slotIndex) -1 else slotIndex
                                                slotFocusRequesters[slotIndex].requestFocus()
                                            },
                                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                                        ) { Text(if (maximizedSlot == slotIndex) "Küçült" else "Büyüt", color = HayPurpleBright, fontSize = 9.sp) }
                                        Box {
                                            HayTvTextButton(
                                                onClick = { focusedSlot = slotIndex; swapMenuOpen = true },
                                                contentPadding = PaddingValues(horizontal = 3.dp, vertical = 0.dp)
                                            ) { Text("⇄", color = Color.White, fontSize = 15.sp) }
                                            HayTvDropdownMenu(expanded = swapMenuOpen, onDismissRequest = { swapMenuOpen = false; slotFocusRequesters[slotIndex].requestFocus() }) {
                                                (0 until slotCount).filter { it != slotIndex }.forEach { targetSlot ->
                                                    DropdownMenuItem(
                                                        text = { Text("${targetSlot + 1}. pencereyle değiştir") },
                                                        onClick = {
                                                            val current = selectedIds[slotIndex]
                                                            selectedIds[slotIndex] = selectedIds[targetSlot]
                                                            selectedIds[targetSlot] = current
                                                            focusedSlot = targetSlot
                                                            swapMenuOpen = false
                                                            slotFocusRequesters[targetSlot].requestFocus()
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                        Box {
                                            var resizeMenuOpen by remember { mutableStateOf(false) }
                                            HayTvTextButton(
                                                onClick = { focusedSlot = slotIndex; resizeMenuOpen = true },
                                                contentPadding = PaddingValues(horizontal = 3.dp, vertical = 0.dp)
                                            ) { Text("Görünüm", color = if (slotResizeModes[slotIndex] == 0) Color.White else HayPurpleBright, fontSize = 9.sp) }
                                            HayTvDropdownMenu(
                                                expanded = resizeMenuOpen,
                                                onDismissRequest = { resizeMenuOpen = false; slotFocusRequesters[slotIndex].requestFocus() }
                                            ) {
                                                listOf("Sığdır", "Doldur", "Yakınlaştır").forEachIndexed { mode, label ->
                                                    DropdownMenuItem(
                                                        text = { Text(if (slotResizeModes[slotIndex] == mode) "✓ $label" else label) },
                                                        onClick = {
                                                            slotResizeModes[slotIndex] = mode
                                                            focusedSlot = slotIndex
                                                            resizeMenuOpen = false
                                                            slotFocusRequesters[slotIndex].requestFocus()
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                        HayTvIconButton(
                                            onClick = {
                                                tileError = false
                                                tileErrorMessage = ""
                                                tileBuffering = entry != null
                                                tileRetryCount = 0
                                                stalledSamples = 0
                                                lastPositionMs = -1L
                                                slotRefreshGenerations[slotIndex]++
                                            }
                                        ) {
                                            Icon(Icons.Rounded.Refresh, "Bu pencerenin yayınını yenile", tint = HayPurpleBright, modifier = Modifier.size(17.dp))
                                        }
                                        HayTvIconButton(
                                            onClick = {
                                                focusedSlot = slotIndex
                                                mutedSlots[slotIndex] = !mutedSlots[slotIndex]
                                                slotFocusRequesters[slotIndex].requestFocus()
                                            }
                                        ) {
                                            Icon(
                                                if (mutedSlots[slotIndex]) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                                                "Pencere sesini aç/kapat",
                                                tint = if (mutedSlots[slotIndex]) Color(0xFFFFB86B) else Color.White,
                                                modifier = Modifier.size(17.dp)
                                            )
                                        }
                                        HayTvTextButton(
                                            onClick = {
                                                if (slotIndex < selectedIds.size) selectedIds[slotIndex] = ""
                                                if (maximizedSlot == slotIndex) maximizedSlot = -1
                                                focusedSlot = slotIndex
                                                slotFocusRequesters[slotIndex].requestFocus()
                                            },
                                            contentPadding = PaddingValues(horizontal = 3.dp, vertical = 0.dp)
                                        ) { Text("×", color = Color(0xFFFF8A8A), fontSize = 16.sp) }
                                    }
                                    HayTvDropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false; pickerSearch = ""; pickerFavoritesOnly = false; slotFocusRequesters[slotIndex].requestFocus() }) {
                                        HayalGatedTextField(
                                            value = pickerSearch,
                                            onValueChange = { pickerSearch = it },
                                            modifier = Modifier.width(260.dp).padding(horizontal = 10.dp),
                                            singleLine = true,
                                            placeholder = { Text("Kanal veya kaynak ara") }
                                        )
                                        FilterChip(
                                            selected = pickerFavoritesOnly,
                                            onClick = { pickerFavoritesOnly = !pickerFavoritesOnly },
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp).hayTvFocusOutline(),
                                            label = { Text("★ Favoriler (${favoriteEntries.size})") }
                                        )
                                        (if (pickerFavoritesOnly) favoriteEntries else entries).asSequence()
                                            .filter { candidate ->
                                                val candidateKey = entryKey(candidate)
                                                val available = candidateKey == selectedId || selectedIds.withIndex().none { (otherIndex, otherKey) ->
                                                    otherIndex != slotIndex && otherKey == candidateKey
                                                }
                                                val searchable = (candidate.name + " " + candidate.group + " " + sourceNames[candidate.sourceId].orEmpty())
                                                    .contains(pickerSearch.trim(), ignoreCase = true)
                                                available && searchable
                                            }
                                            .take(250)
                                            .forEach { candidate ->
                                                DropdownMenuItem(
                                                    text = {
                                                        Text(sourceNames[candidate.sourceId]?.let { candidate.name + " • " + it } ?: candidate.name,
                                                            maxLines = 1)
                                                    },
                                                    onClick = {
                                                        selectedIds[slotIndex] = entryKey(candidate)
                                                        focusedSlot = slotIndex
                                                        menuOpen = false
                                                        pickerSearch = ""
                                                        pickerFavoritesOnly = false
                                                        slotFocusRequesters[slotIndex].requestFocus()
                                                    }
                                                )
                                            }
                                    }
                                    Row(
                                        Modifier.fillMaxWidth().height(24.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text("SES", color = Color(0xFFB8BDCE), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                        HayTvSlider(
                                            value = slotVolumes[slotIndex],
                                            onValueChange = {
                                                focusedSlot = slotIndex
                                                slotVolumes[slotIndex] = it
                                            },
                                            modifier = Modifier.weight(1f).height(22.dp),
                                            enabled = focusedSlot == slotIndex
                                        )
                                        Text("${(slotVolumes[slotIndex] * 100).toInt()}%", color = Color.White,
                                            fontSize = 9.sp, modifier = Modifier.width(30.dp), textAlign = TextAlign.End)
                                    }
                                    val multiViewHttpFactory = remember(context) {
                                        DefaultHttpDataSource.Factory()
                                            .setUserAgent("HayalOS/4.4.0 (Android TV)")
                                            .setAllowCrossProtocolRedirects(true)
                                            .setConnectTimeoutMs(8_000)
                                            .setReadTimeoutMs(10_000)
                                    }
                                    val streamPlayer = remember(entry?.sourceId, entry?.id, entry?.streamUrl, slotIndex, refreshGeneration, slotRefreshGenerations[slotIndex]) {
                                        entry?.takeIf { it.streamUrl.isNotBlank() }?.let { safeEntry ->
                                            runCatching {
                                                val loadControl = androidx.media3.exoplayer.DefaultLoadControl.Builder()
                                                    .setBufferDurationsMs(3_000, 12_000, 600, 1_500)
                                                    .setPrioritizeTimeOverSizeThresholds(true)
                                                    .setBackBuffer(2_000, false)
                                                    .build()
                                                ExoPlayer.Builder(context)
                                                    .setRenderersFactory(androidx.media3.exoplayer.DefaultRenderersFactory(context).setEnableDecoderFallback(true))
                                                    .setLoadControl(loadControl)
                                                    .setMediaSourceFactory(DefaultMediaSourceFactory(DefaultDataSource.Factory(context, multiViewHttpFactory)))
                                                    .setAudioAttributes(
                                                        androidx.media3.common.AudioAttributes.Builder()
                                                            .setUsage(C.USAGE_MEDIA)
                                                            .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
                                                            .build(),
                                                        false
                                                    )
                                                    .build().apply {
                                                        volume = 0f // Wait for audio focus before the first decoded sample.
                                                        setMediaItem(MediaItem.fromUri(safeEntry.streamUrl))
                                                        playWhenReady = appInForeground
                                                        prepare()
                                                    }
                                            }.getOrNull()
                                        }
                                    }
                                    LaunchedEffect(entry?.sourceId, entry?.id, entry?.streamUrl, streamPlayer) {
                                        if (entry != null && streamPlayer == null) {
                                            tileError = true
                                            tileBuffering = false
                                            tileErrorMessage = "Bu pencere için oynatıcı başlatılamadı."
                                        }
                                    }
                                    LaunchedEffect(streamPlayer, focusedSlot, slotIndex, mutedSlots[slotIndex], slotVolumes[slotIndex], allMuted, appInForeground) {
                                        val audible = appInForeground && !allMuted && slotIndex == focusedSlot && !mutedSlots[slotIndex]
                                        if (streamPlayer != null && audible) {
                                            val granted = HayalAudioFocusCoordinator.request(
                                                context = context,
                                                owner = HayalAudioFocusCoordinator.Owner.MULTIVIEW,
                                                onPause = { streamPlayer.volume = 0f },
                                                onDuck = { scale -> streamPlayer.volume = (slotVolumes[slotIndex] * scale).coerceIn(0f, 1f) }
                                            )
                                            streamPlayer.volume = if (granted) slotVolumes[slotIndex] else 0f
                                        } else {
                                            streamPlayer?.volume = 0f
                                            if (slotIndex == focusedSlot) HayalAudioFocusCoordinator.release(HayalAudioFocusCoordinator.Owner.MULTIVIEW)
                                        }
                                    }
                                    LaunchedEffect(streamPlayer, appInForeground) {
                                        streamPlayer?.playWhenReady = appInForeground
                                    }
                                    LaunchedEffect(streamPlayer, tileError, tileRetryCount, appInForeground) {
                                        val retryUrl = entry?.streamUrl
                                        if (tileError && streamPlayer != null && retryUrl != null && tileRetryCount < 3 && appInForeground) {
                                            delay(1200L * (tileRetryCount + 1))
                                            if (appInForeground) {
                                                tileRetryCount += 1
                                                tileError = false
                                                tileErrorMessage = ""
                                                tileBuffering = true
                                                lastPositionMs = -1L
                                                stalledSamples = 0
                                                runCatching {
                                                    streamPlayer.setMediaItem(MediaItem.fromUri(retryUrl))
                                                    streamPlayer.playWhenReady = true
                                                    streamPlayer.prepare()
                                                }.onFailure {
                                                    tileError = true
                                                    tileBuffering = false
                                                    tileErrorMessage = "Yayın adresi açılamadı."
                                                }
                                            }
                                        }
                                    }
                                    LaunchedEffect(streamPlayer, appInForeground, tileBuffering) {
                                        if (streamPlayer != null && entry != null && appInForeground && tileBuffering) {
                                            delay(45_000L)
                                            if (appInForeground && tileBuffering &&
                                                streamPlayer.playbackState == Player.STATE_BUFFERING) {
                                                tileError = true
                                            }
                                        }
                                    }
                                    LaunchedEffect(streamPlayer) {
                                        while (streamPlayer != null) {
                                            delay(10_000L)
                                            val activePlayer = streamPlayer ?: break
                                            if (appInForeground && activePlayer.isPlaying && activePlayer.playbackState == Player.STATE_READY) {
                                                val position = activePlayer.currentPosition
                                                if (lastPositionMs >= 0L && position <= lastPositionMs) {
                                                    stalledSamples += 1
                                                } else {
                                                    stalledSamples = 0
                                                }
                                                lastPositionMs = position
                                                if (stalledSamples >= 3) {
                                                    stalledSamples = 0
                                                    tileError = true
                                                }
                                            } else {
                                                lastPositionMs = activePlayer.currentPosition
                                                stalledSamples = 0
                                            }
                                        }
                                    }
                                    DisposableEffect(streamPlayer) {
                                        val listener = object : Player.Listener {
                                            override fun onPlayerError(error: PlaybackException) {
                                                tileError = true
                                                val detail = error.message.orEmpty().lowercase(Locale.ROOT)
                                                tileErrorMessage = when {
                                                    detail.contains("behind live window") -> "Canlı yayın akışı yenilenmeli."
                                                    detail.contains("404") || detail.contains("403") || detail.contains("http") ->
                                                        "Yayın kaynağına erişilemiyor."
                                                    detail.contains("decoder") || detail.contains("decode") ->
                                                        "Bu yayın biçimi cihazda açılamıyor."
                                                    detail.contains("timeout") || detail.contains("timed out") ->
                                                        "Bağlantı zaman aşımına uğradı."
                                                    else -> "Yayın oynatılamadı. Kaynağı veya internet bağlantısını kontrol edin."
                                                }
                                                tileBuffering = false
                                            }
                                            override fun onPlaybackStateChanged(playbackState: Int) {
                                                when (playbackState) {
                                                    Player.STATE_BUFFERING -> { tileBuffering = true; tileError = false }
                                                    Player.STATE_READY -> { tileBuffering = false; tileError = false }
                                                    Player.STATE_ENDED -> {
                                                        tileBuffering = false
                                                        tileErrorMessage = "Canlı yayın sona erdi."
                                                        tileError = true
                                                    }
                                                    Player.STATE_IDLE -> tileBuffering = false
                                                }
                                            }
                                        }
                                        streamPlayer?.addListener(listener)
                                        onDispose {
                                            streamPlayer?.removeListener(listener)
                                            runCatching { streamPlayer?.stop(); streamPlayer?.clearMediaItems() }
                                            runCatching { streamPlayer?.release() }
                                        }
                                    }
                                    Box(Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(8.dp))
                                        .background(Color.Black)
                                        .pointerInput(slotIndex) {
                                            detectTapGestures(
                                                onTap = {
                                                    focusedSlot = slotIndex
                                                    slotFocusRequesters[slotIndex].requestFocus()
                                                },
                                                onDoubleTap = {
                                                    focusedSlot = slotIndex
                                                    maximizedSlot = if (maximizedSlot == slotIndex) -1 else slotIndex
                                                    slotFocusRequesters[slotIndex].requestFocus()
                                                }
                                            )
                                        }
                                        .pointerInput(slotIndex, entry?.sourceId, entry?.id, entries) {
                                            detectHorizontalDragGestures(
                                                onDragStart = { swipeDistance = 0f },
                                                onHorizontalDrag = { _, amount -> swipeDistance += amount },
                                                onDragEnd = {
                                                    if (kotlin.math.abs(swipeDistance) > 55f) {
                                                        val currentIndex = entries.indexOfFirst { entryKey(it) == selectedIds[slotIndex] }
                                                        val direction = if (swipeDistance < 0f) 1 else -1
                                                        val available = entries.withIndex().filter { (_, candidate) ->
                                                            selectedIds.withIndex().none { (otherIndex, key) ->
                                                                otherIndex != slotIndex && key == entryKey(candidate)
                                                            }
                                                        }
                                                        val directional = available.filter { (index, _) ->
                                                            currentIndex < 0 || if (direction > 0) index > currentIndex else index < currentIndex
                                                        }
                                                        // Channel swipe wraps at the end of the list instead of silently doing nothing.
                                                        val next = (if (direction > 0) directional.firstOrNull() else directional.lastOrNull())
                                                            ?: if (direction > 0) available.firstOrNull() else available.lastOrNull()
                                                        if (next != null && entryKey(next.value) != selectedIds[slotIndex]) {
                                                            selectedIds[slotIndex] = entryKey(next.value)
                                                            focusedSlot = slotIndex
                                                            slotFocusRequesters[slotIndex].requestFocus()
                                                        }
                                                    }
                                                    swipeDistance = 0f
                                                },
                                                onDragCancel = { swipeDistance = 0f }
                                            )
                                        }) {
                                        AndroidView(
                                            factory = { viewContext ->
                                                PlayerView(viewContext).apply {
                                                    this.player = streamPlayer
                                                    useController = false
                                                    resizeMode = when (slotResizeModes[slotIndex]) {
                                                        1 -> AspectRatioFrameLayout.RESIZE_MODE_FILL
                                                        2 -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                                                        else -> AspectRatioFrameLayout.RESIZE_MODE_FIT
                                                    }
                                                    setShutterBackgroundColor(android.graphics.Color.BLACK)
                                                }
                                            },
                                            update = {
                                                it.player = streamPlayer
                                                it.resizeMode = when (slotResizeModes[slotIndex]) {
                                                    1 -> AspectRatioFrameLayout.RESIZE_MODE_FILL
                                                    2 -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                                                    else -> AspectRatioFrameLayout.RESIZE_MODE_FIT
                                                }
                                            },
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        Row(
                                            modifier = Modifier.align(Alignment.TopStart).padding(6.dp)
                                                .background(Color(0xCC080B14), RoundedCornerShape(6.dp))
                                                .padding(horizontal = 7.dp, vertical = 3.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Box(Modifier.size(6.dp).background(
                                                when {
                                                    tileError -> Color(0xFFFF6262)
                                                    tileBuffering -> Color(0xFFFFC857)
                                                    entry == null -> Color.Gray
                                                    else -> Color(0xFF39D6A5)
                                                }, CircleShape
                                            ))
                                            Text(
                                                when {
                                                    tileError -> "Bağlantı hatası"
                                                    tileBuffering -> "Bağlanıyor"
                                                    entry == null -> "Boş"
                                                    else -> "Yayında"
                                                },
                                                color = Color.White, fontSize = 9.sp
                                            )
                                        }
                                        if (entry != null) {
                                            Text(
                                                when {
                                                    allMuted || mutedSlots[slotIndex] -> "SESSİZ"
                                                    focusedSlot == slotIndex -> "SES AKTİF"
                                                    else -> "SESSİZ"
                                                },
                                                modifier = Modifier.align(Alignment.TopEnd).padding(6.dp)
                                                    .background(Color(0xCC080B14), RoundedCornerShape(6.dp))
                                                    .padding(horizontal = 7.dp, vertical = 3.dp),
                                                color = if (!allMuted && !mutedSlots[slotIndex] && focusedSlot == slotIndex)
                                                    Color(0xFF39D6A5) else Color(0xFFFFB86B),
                                                fontSize = 9.sp, fontWeight = FontWeight.Bold
                                            )
                                        }
                                        if (entry != null && streamPlayer != null) {
                                        Row(
                                            modifier = Modifier.align(Alignment.BottomStart)
                                                .padding(6.dp)
                                                .background(Color(0xCC080B14), RoundedCornerShape(8.dp))
                                                .padding(horizontal = 4.dp, vertical = 2.dp),
                                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            listOf(
                                                Triple(C.TRACK_TYPE_AUDIO, "Ses", Icons.Rounded.VolumeUp),
                                                Triple(C.TRACK_TYPE_TEXT, "Altyazı", Icons.Rounded.Subtitles),
                                                Triple(C.TRACK_TYPE_VIDEO, "Kalite", Icons.Rounded.HighQuality)
                                            ).forEach { (type, label, icon) ->
                                                Box {
                                                    HayTvTextButton(
                                                        onClick = {
                                                            focusedSlot = slotIndex
                                                            trackMenuType = if (trackMenuType == type) C.TRACK_TYPE_UNKNOWN else type
                                                        },
                                                        contentPadding = PaddingValues(horizontal = 5.dp, vertical = 0.dp)
                                                    ) {
                                                        Icon(icon, null, tint = Color.White, modifier = Modifier.size(13.dp))
                                                        Spacer(Modifier.width(3.dp))
                                                        Text(label, color = Color.White, fontSize = 9.sp)
                                                    }
                                                    HayTvDropdownMenu(
                                                        expanded = trackMenuType == type,
                                                        onDismissRequest = { trackMenuType = C.TRACK_TYPE_UNKNOWN }
                                                    ) {
                                                        if (type == C.TRACK_TYPE_TEXT) {
                                                            DropdownMenuItem(
                                                                text = { Text("Altyazı kapalı") },
                                                                onClick = {
                                                                    streamPlayer?.let { active ->
                                                                        active.trackSelectionParameters = active.trackSelectionParameters
                                                                            .buildUpon().setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
                                                                            .clearOverridesOfType(C.TRACK_TYPE_TEXT).build()
                                                                    }
                                                                    trackMenuType = C.TRACK_TYPE_UNKNOWN
                                                                }
                                                            )
                                                        }
                                                        DropdownMenuItem(
                                                            text = { Text("Otomatik") },
                                                            onClick = {
                                                                streamPlayer?.let { active ->
                                                                    active.trackSelectionParameters = active.trackSelectionParameters.buildUpon()
                                                                        .setTrackTypeDisabled(type, false)
                                                                        .clearOverridesOfType(type).build()
                                                                }
                                                                trackMenuType = C.TRACK_TYPE_UNKNOWN
                                                            }
                                                        )
                                                        streamPlayer?.currentTracks?.groups?.forEach { group ->
                                                            if (group.type == type) {
                                                                for (trackIndex in 0 until group.length) {
                                                                    if (!group.isTrackSupported(trackIndex)) continue
                                                                    val format = group.getTrackFormat(trackIndex)
                                                                    val optionLabel = when (type) {
                                                                        C.TRACK_TYPE_VIDEO -> buildString {
                                                                            append(if (format.height > 0) "${format.height}p" else "Video")
                                                                            if (format.bitrate > 0) append(" • ${format.bitrate / 1000} kbps")
                                                                        }
                                                                        else -> listOfNotNull(
                                                                            format.language?.takeIf { it.isNotBlank() }?.uppercase(Locale.ROOT),
                                                                            format.label?.takeIf { it.isNotBlank() }
                                                                        ).joinToString(" • ").ifBlank { if (type == C.TRACK_TYPE_AUDIO) "Ses" else "Altyazı" }
                                                                    }
                                                                    DropdownMenuItem(
                                                                        text = { Text(optionLabel) },
                                                                        onClick = {
                                                                            streamPlayer?.let { active ->
                                                                                active.trackSelectionParameters = active.trackSelectionParameters.buildUpon()
                                                                                    .setTrackTypeDisabled(type, false)
                                                                                    .clearOverridesOfType(type)
                                                                                    .addOverride(TrackSelectionOverride(group.mediaTrackGroup, listOf(trackIndex)))
                                                                                    .build()
                                                                            }
                                                                            trackMenuType = C.TRACK_TYPE_UNKNOWN
                                                                        }
                                                                    )
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                        }
                                        if (tileError) {
                                            Column(
                                                modifier = Modifier.align(Alignment.Center)
                                                    .background(Color(0xE67A1824), RoundedCornerShape(8.dp))
                                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    if (tileRetryCount >= 3) "Yayın açılamadı • 3/3" else "Yeniden bağlanıyor • $tileRetryCount/3",
                                                    color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold
                                                )
                                                if (tileErrorMessage.isNotBlank()) {
                                                    Text(tileErrorMessage, color = Color.White.copy(.78f), fontSize = 9.sp,
                                                        maxLines = 2, overflow = TextOverflow.Ellipsis)
                                                }
                                                if (tileRetryCount >= 3) {
                                                    HayTvTextButton(
                                                        onClick = {
                                                            tileError = false
                                                            tileErrorMessage = ""
                                                            tileRetryCount = 0
                                                            tileBuffering = true
                                                            lastPositionMs = -1L
                                                            stalledSamples = 0
                                                            streamPlayer?.let { active ->
                                                                entry?.streamUrl?.let { url ->
                                                                    active.stop()
                                                                    active.setMediaItem(MediaItem.fromUri(url))
                                                                    active.prepare()
                                                                    active.playWhenReady = appInForeground
                                                                }
                                                            }
                                                        },
                                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                                                    ) { Text("Tekrar dene", color = Color.White, fontSize = 11.sp) }
                                                }
                                            }
                                        } else if (tileBuffering && entry != null) {
                                            Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                CircularProgressIndicator(Modifier.size(24.dp), color = HayPurpleBright, strokeWidth = 2.dp)
                                                Text("Yayın yükleniyor", color = Color.White.copy(.85f), fontSize = 10.sp)
                                            }
                                        } else if (entry == null) {
                                            Text("Kanal seçilmedi", color = Color.White.copy(.65f), fontSize = 11.sp,
                                                modifier = Modifier.align(Alignment.Center))
                                        }
                                    }
                                }
                            }
                        }
                        if (rowSlots.size == 1 && maximizedSlot < 0) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

// Only startup samples and numeric wait states per local item. No title, URI or other user data.
@Composable
private fun LocalPlaybackDiagnostics(player: androidx.media3.exoplayer.ExoPlayer, uri: String) {
    LaunchedEffect(player, uri) {
        var firstPosition = -1L
        repeat(100) { tick ->
            delay(500)
            val currentUri = player.currentMediaItem?.localConfiguration?.uri?.toString()
            if (currentUri != uri || !player.isPlaying) {
                if (tick == 10 || tick == 20 || tick == 40 || tick == 80) {
                    android.util.Log.i(
                        "HayPlayer",
                        "local=wait tick=$tick matched=${currentUri == uri} state=${player.playbackState} playWhenReady=${player.playWhenReady} isPlaying=${player.isPlaying} pos=${player.currentPosition} err=${player.playerError?.errorCodeName.orEmpty()} video=${player.videoSize.width}x${player.videoSize.height} audio=${player.audioFormat != null}"
                    )
                }
                return@repeat
            }
            val position = player.currentPosition
            if (position < 500 || (firstPosition >= 0 && position - firstPosition < 2000)) return@repeat
            val kind = when {
                player.videoSize.width > 0 && player.videoSize.height > 0 -> "video"
                player.audioFormat != null && player.videoFormat == null -> "audio"
                else -> return@repeat
            }
            android.util.Log.i("HayPlayer", "local=$kind playing positionMs=$position")
            if (firstPosition >= 0) return@LaunchedEffect
            firstPosition = position
        }
    }
}

@Composable
private fun PlayerInfoCard(
    title: String, subtitle: String, logo: String, wide: Boolean, infoPanelScale: Float,
    infoCardWidth: androidx.compose.ui.unit.Dp, infoCardHeight: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit
) {
    val topShape = RoundedCornerShape(9.dp)
    var infoFocused by remember { mutableStateOf(false) }
    Row(Modifier.width(infoCardWidth).height(infoCardHeight)
        .onFocusChanged { infoFocused = it.isFocused }.shadow(3.dp, topShape).clip(topShape)
        .background(hayPlayerGlassBrush()).border(if (infoFocused) 2.dp else 1.dp, if (infoFocused) playerAccent() else Color(0x887E94A8), topShape)
        .clickable { onClick() }.padding(horizontal = 6.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.width(if (wide) 48.dp * infoPanelScale else 34.dp).fillMaxHeight().clip(RoundedCornerShape(5.dp)).background(Color.White.copy(.12f)), contentAlignment = Alignment.Center) {
            if (logo.isNotBlank()) AsyncImage(model = logo, contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize().padding(2.dp))
            else Icon(Icons.Rounded.LiveTv, null, tint = playerAccent(), modifier = Modifier.size(19.dp))
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
            Text(title, color = playerPanelInk(), fontSize = (if (wide) 12.sp else 10.sp) * infoPanelScale, lineHeight = (if (wide) 14.sp else 12.sp) * infoPanelScale,
                fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle,
                color = playerPanelMuted(), fontSize = (if (wide) 9.sp else 8.sp) * infoPanelScale, lineHeight = 11.sp * infoPanelScale, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}


private enum class HayPlayerSettingsCategory(val key:String,val title:String,val icon:ImageVector){
    GENERAL("general","Oynatma",Icons.Rounded.PlayCircle),
    APPEARANCE("appearance","Görünüm",Icons.Rounded.Palette),
    AUDIO("audio","Ses ve altyazı",Icons.Rounded.Subtitles),
    NETWORK("network","Yayın ve bağlantı",Icons.Rounded.Wifi),
    REMOTE("remote","Kumanda ve hareket",Icons.Rounded.Gamepad),
    FAVORITES("favorites","Liste ve favoriler",Icons.Rounded.Star),
    SLEEP("sleep","Uyku ve güvenlik",Icons.Rounded.Timer);
    companion object{fun label(key:String)=entries.firstOrNull{it.key==key}?.title?:"Oynatma"}
}

@Composable private fun HayPlayerSettingsNavigation(selected:String,vertical:Boolean,modifier:Modifier,focus:FocusRequester,onChange:(String)->Unit){
    val tile:@Composable (HayPlayerSettingsCategory,Modifier)->Unit={item,m->
        FocusBox(m.testTag("hayplayer-setting-tab-"+item.key).then(if(selected==item.key)Modifier.focusRequester(focus)else Modifier),RoundedCornerShape(9.dp),selected=selected==item.key,scaleOnFocus=false,onClick={onChange(item.key)}){focused->
            Row(Modifier.fillMaxSize().background(playerAccent().copy(alpha=if(focused||selected==item.key).22f else .045f)).padding(horizontal=9.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(7.dp)){
                Icon(item.icon,null,tint=playerAccent(),modifier=Modifier.size(19.dp))
                Text(item.title,color=playerPanelInk(),fontSize=12.sp,fontWeight=if(selected==item.key)FontWeight.Bold else FontWeight.Medium,maxLines=1,overflow=TextOverflow.Ellipsis)
            }
        }
    }
    if(vertical)Column(modifier.testTag("hayplayer-settings-navigation").verticalScroll(rememberScrollState()).focusGroup(),verticalArrangement=Arrangement.spacedBy(6.dp)){
        HayPlayerSettingsCategory.entries.forEach{tile(it,Modifier.fillMaxWidth().height(42.dp))}
    }else Row(modifier.testTag("hayplayer-settings-navigation").horizontalScroll(rememberScrollState()).focusGroup(),horizontalArrangement=Arrangement.spacedBy(6.dp)){
        HayPlayerSettingsCategory.entries.forEach{tile(it,Modifier.width(145.dp).height(38.dp))}
    }
}

@Composable private fun HayPlayerSettingSwitch(title:String,description:String,checked:Boolean,onChange:(Boolean)->Unit){
    FocusBox(Modifier.fillMaxWidth().heightIn(min=48.dp),RoundedCornerShape(10.dp),scaleOnFocus=false,onClick={onChange(!checked)}){focused->
        Row(Modifier.fillMaxWidth().padding(horizontal=10.dp,vertical=5.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
            Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(2.dp)){
                Text(title,color=playerPanelInk(),fontSize=14.sp,fontWeight=FontWeight.Bold)
                Text(description,color=playerPanelMuted(),fontSize=11.sp,maxLines=2,overflow=TextOverflow.Ellipsis)
            }
            Switch(checked=checked,onCheckedChange=null,colors=SwitchDefaults.colors(checkedThumbColor=Color.White,checkedTrackColor=playerAccent(),checkedBorderColor=playerAccent(),uncheckedThumbColor=playerPanelMuted(),uncheckedTrackColor=playerPanelInk().copy(alpha=.08f)))
        }
    }
}
