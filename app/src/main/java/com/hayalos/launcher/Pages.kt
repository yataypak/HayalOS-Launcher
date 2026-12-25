@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
package com.hayalos.launcher

import android.app.Activity
import android.app.ActivityManager
import android.graphics.BitmapFactory
import android.content.Context
import android.content.Intent
import android.content.ContextWrapper
import android.media.AudioManager
import android.os.Build
import android.provider.Settings
import android.view.KeyEvent as AndroidKeyEvent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SmartDisplay
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.draw.clip
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.nativeKeyCode
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.hayalos.launcher.service.HayalNotificationListener
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

val TrLocale = Locale("tr")

fun orderApps(list: List<TvApp>, cfg: Cfg, store: Store): List<TvApp> {
    val sorted = when (cfg.sort.intValue.coerceIn(0, 6)) {
        1 -> list.sortedWith(compareByDescending<TvApp> { store.counts[it.pkg] ?: 0 }.thenBy { it.label.lowercase(TrLocale) })
        2 -> list.sortedWith(compareByDescending<TvApp> { store.last[it.pkg] ?: 0L }.thenBy { it.label.lowercase(TrLocale) })
        3 -> list.sortedWith(compareByDescending<TvApp> { it.label.lowercase(TrLocale) }.thenBy { it.pkg })
        4 -> list.sortedWith(compareByDescending<TvApp> { it.installed }.thenBy { it.label.lowercase(TrLocale) })
        5 -> list.sortedWith(compareBy<TvApp> { it.installed }.thenBy { it.label.lowercase(TrLocale) })
        6 -> list.sortedWith(compareBy<TvApp> { store.counts[it.pkg] ?: 0 }.thenBy { it.label.lowercase(TrLocale) })
        else -> list.sortedBy { it.label.lowercase(TrLocale) }
    }
    return if (cfg.favFirst.value) sorted.sortedByDescending { it.pkg in store.favorites } else sorted
}

// ───────────────────────── Açılış animasyonu ─────────────────────────
private val bootParticles: List<FloatArray> by lazy {
    val r = kotlin.random.Random(5)
    List(90) { floatArrayOf(r.nextFloat() * 6.2832f, 0.35f + r.nextFloat() * 0.65f, 0.8f + r.nextFloat() * 2f) }
}

@Composable
fun BootScreen() {
    val h = LocalTheme.current.hues
    val p = remember { Animatable(0f) }
    LaunchedEffect(Unit) { p.animateTo(1f, tween(1800, easing = LinearEasing)) }
    Box(Modifier.fillMaxSize().background(themeColor(Color(0xFF050609), LocalTheme.current))) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width; val hh = size.height
            val cx = w / 2; val cy = hh / 2
            val v = p.value
            val conv = (v / 0.5f).coerceIn(0f, 1f)
            val ease = 1f - (1f - conv) * (1f - conv)
            val maxR = maxOf(w, hh) * 0.55f
            drawCircle(Brush.radialGradient(listOf(h.a.copy(alpha = 0.22f * (1f - v * 0.35f)), Color.Transparent), Offset(cx, cy), maxR * 0.34f), maxR * 0.34f, Offset(cx, cy))
            drawCircle(h.a.copy(alpha = 0.16f + 0.18f * ease), maxR * (0.13f + 0.06f * ease), Offset(cx, cy), style = androidx.compose.ui.graphics.drawscope.Stroke(2.2.dp.toPx()))
            drawCircle(h.b.copy(alpha = 0.12f + 0.18f * ease), maxR * (0.19f + 0.05f * ease), Offset(cx, cy), style = androidx.compose.ui.graphics.drawscope.Stroke(1.4.dp.toPx()))
            bootParticles.forEach { s ->
                val d = s[1] * maxR * (1f - ease)
                val col = if (s[2] > 1.6f) h.a else h.b
                drawCircle(col.copy(alpha = 0.9f * (1f - 0.6f * ease)), s[2].dp.toPx(), Offset(cx + cos(s[0]) * d, cy + sin(s[0]) * d))
            }
            if (v > 0.55f) {
                val k = (v - 0.55f) / 0.45f
                val r = k * maxR * 1.4f
                drawCircle(h.a.copy(alpha = (1f - k).coerceIn(0f, 1f)), r, Offset(cx, cy), style = androidx.compose.ui.graphics.drawscope.Stroke(3.dp.toPx()))
                drawCircle(h.b.copy(alpha = (0.7f - k).coerceIn(0f, 1f)), r * 0.7f, Offset(cx, cy), style = androidx.compose.ui.graphics.drawscope.Stroke(2.dp.toPx()))
            }
        }
        Column(
            Modifier.align(Alignment.Center).graphicsLayer {
                val reveal = ((p.value - 0.34f) / 0.34f).coerceIn(0f, 1f)
                alpha = reveal
                scaleX = 0.82f + 0.18f * reveal
                scaleY = 0.82f + 0.18f * reveal
            },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            HLogo(120.dp)
            Spacer(Modifier.height(10.dp))
            Text(LocalBrandName.current, color = Ink.text, fontSize = 26.sp, letterSpacing = 4.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(LocalBrandTagline.current, color = h.a, fontSize = 10.sp, letterSpacing = 3.sp, maxLines = 1)
        }
    }
}

// ───────────────────────── Ortak parçalar ─────────────────────────
@Composable
fun PageHeader(title: String, subtitle: String, onBack: () -> Unit, right: @Composable () -> Unit = {}) {
    Row(Modifier.fillMaxWidth().padding(bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        HLogo(36.dp)
        Spacer(Modifier.width(8.dp))
        Column {
            Text(title, color = homeInk(LocalTheme.current), fontSize = 24.sp, fontFamily = artTitleFont(LocalTheme.current), fontWeight = if (LocalTheme.current.isArtReferenceTheme()) FontWeight.Normal else FontWeight.Bold)
            Text(subtitle, color = homeMuted(LocalTheme.current), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Spacer(Modifier.weight(1f))
        right()
        Spacer(Modifier.width(8.dp))
        GlassButton("Ana ekran", Icons.Rounded.Home, onClick = onBack)
    }
}

data class SRow(val title: String, val desc: String, val value: String, val onClick: () -> Unit)

private fun settingsRowIcon(title: String): androidx.compose.ui.graphics.vector.ImageVector {
    val key = title.lowercase(java.util.Locale.forLanguageTag("tr"))
    return when {
        listOf("renk","tema","görünüm","arka plan","palet","çerçeve","ikon","yazı").any { it in key } -> Icons.Rounded.Palette
        listOf("kumanda","odak","tuş","hareket").any { it in key } -> Icons.Rounded.Tune
        listOf("güncelle","sürüm","yenile").any { it in key } -> Icons.Rounded.Refresh
        listOf("depolama","yedek","dosya","kayıt","önbellek").any { it in key } -> Icons.Rounded.Storage
        listOf("bildirim","uyarı").any { it in key } -> Icons.Rounded.Notifications
        listOf("oynat","ses","fragman","video","hayplayer").any { it in key } -> Icons.Rounded.PlayArrow
        listOf("widget","saat","hava","raf","kart").any { it in key } -> Icons.Rounded.Dashboard
        listOf("uygulama","dock").any { it in key } -> Icons.Rounded.Apps
        listOf("gizlilik","güvenlik","izin").any { it in key } -> Icons.Rounded.Info
        else -> Icons.Rounded.Tune
    }
}

object SettingsPresentationPrefs {
    private const val FILE_NAME = "hayalos_settings_ui"

    fun compactCards(context: Context): Boolean =
        context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE).getBoolean("compact_cards", false)

    fun showDescriptions(context: Context): Boolean =
        context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE).getBoolean("show_descriptions", true)

    fun setCompactCards(context: Context, enabled: Boolean) {
        context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE).edit().putBoolean("compact_cards", enabled).apply()
    }

    fun setShowDescriptions(context: Context, enabled: Boolean) {
        context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE).edit().putBoolean("show_descriptions", enabled).apply()
    }

    fun reset(context: Context) {
        context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE).edit().clear().apply()
    }
}

@Composable
fun SettingsList(
    rows: List<SRow>,
    modifier: Modifier = Modifier,
    compactCards: Boolean = false,
    showDescriptions: Boolean = true,
    firstFocus:FocusRequester?=null,
    jumpTitle: String? = null,
    onJumpHandled: () -> Unit = {}
) {
    val theme = LocalTheme.current
    val h = theme.hues
    val settingsSection = "settings_list_${LocalFocusSection.current}"
    val context = LocalContext.current
    val touchDevice = remember(context) {
        context.packageManager.hasSystemFeature(android.content.pm.PackageManager.FEATURE_TOUCHSCREEN) &&
            !context.packageManager.hasSystemFeature(android.content.pm.PackageManager.FEATURE_LEANBACK)
    }
    val listState = rememberHayalLazyListState(settingsSection, itemCount = rows.size, itemIds = rows.map { it.title })
    // Search navigates to a row without activating its potentially destructive action.
    val jumpIndex = if (jumpTitle == null) -1 else rows.indexOfFirst { it.title == jumpTitle }
    val jumpFocus = remember { FocusRequester() }
    LaunchedEffect(jumpTitle, jumpIndex) {
        if (jumpTitle != null) {
            if (jumpIndex >= 0) {
                listState.scrollToItem(jumpIndex)
                androidx.compose.runtime.withFrameNanos { }
                jumpFocus.safeRequest()
            }
            onJumpHandled()
        }
    }
    // A restored lazy list may no longer have row zero in composition.
    var lastFocusedTitle by rememberSaveable(settingsSection) { mutableStateOf("") }
    val entryIndex by remember(listState, rows, lastFocusedTitle) {
        androidx.compose.runtime.derivedStateOf {
            val visible = listState.layoutInfo.visibleItemsInfo
            visible.firstOrNull { rows.getOrNull(it.index)?.title == lastFocusedTitle }?.index
                ?: visible.firstOrNull { it.offset >= 0 }?.index
                ?: listState.firstVisibleItemIndex
        }
    }
    LazyColumn(
        modifier = modifier.focusGroup(),
        state = listState,
        verticalArrangement = Arrangement.spacedBy(if (compactCards) 3.dp else 6.dp),
        contentPadding = PaddingValues(vertical = 4.dp)
    ) {
        items(rows.size, key = { i -> i.toString() + "|" + rows[i].title }) { i ->
            val r = rows[i]
            FocusBox(
                Modifier.fillMaxWidth().heightIn(min = LauncherHomePolicy.settingsRowMinimumDp(touchDevice).dp).testTag("settings-row-$i")
                    .then(if (i == jumpIndex) Modifier.focusRequester(jumpFocus) else Modifier)
                    .then(if (i == entryIndex && firstFocus != null) Modifier.focusRequester(firstFocus) else Modifier)
                    .onFocusChanged { if (it.hasFocus) lastFocusedTitle = r.title }
                    .semantics { if (r.value == "Açık" || r.value == "Kapalı") stateDescription = r.value },
                premiumControlShape(theme,if (compactCards) 13.dp else 16.dp),
                scaleOnFocus = false,
                focusKey = "setting_row",
                contentId = r.title,
                focusIndex = i,
                onClick = r.onClick
            ) { f ->
                Row(
                    Modifier.fillMaxWidth()
                        .padding(horizontal = if (compactCards) 9.dp else 12.dp, vertical = if (compactCards) 3.dp else 5.dp)
                        .clip(premiumControlShape(theme,if (compactCards) 10.dp else 12.dp))
                        .background(if (theme.isArtReferenceTheme() || theme.isSignatureTheme()) hayalSurfaceBrush(theme, f) else Brush.horizontalGradient(listOf(
                            h.a.copy(alpha = if (f) .16f else .075f),
                            Color.White.copy(alpha = if (f) .065f else .025f),
                            Color.Transparent
                        )))
                        .artFrame(theme, f).padding(horizontal = 10.dp, vertical = if (compactCards) 5.dp else 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(if (compactCards) 26.dp else 32.dp).clip(premiumControlShape(theme,10.dp))
                            .background(h.a.copy(alpha = if (f) .25f else .13f))
                            .border(1.dp, h.a.copy(alpha = if (f) .48f else .20f), premiumControlShape(theme,10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(settingsRowIcon(r.title), null, tint = if (f) homeFocus(theme) else homeMuted(theme), modifier = Modifier.size(if (compactCards) 15.dp else 18.dp))
                    }
                    Spacer(Modifier.width(11.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(r.title, color = homeInk(LocalTheme.current), fontSize = if (compactCards) 12.sp else 13.sp, fontWeight = FontWeight.SemiBold,
                            maxLines = if (touchDevice) 2 else 1, overflow = TextOverflow.Ellipsis)
                        if (showDescriptions && r.desc.isNotBlank()) {
                            Text(r.desc, color = homeMuted(LocalTheme.current), fontSize = 9.sp, maxLines = if (compactCards) 1 else 2, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    if (r.value == "Açık" || r.value == "Kapalı") {
                        val enabled = r.value == "Açık"
                        Box(
                            Modifier.width(38.dp).height(21.dp).clip(CircleShape)
                                .background(if (enabled) h.a.copy(alpha = 0.92f) else Ink.line.copy(alpha = 0.9f)),
                            contentAlignment = if (enabled) Alignment.CenterEnd else Alignment.CenterStart
                        ) {
                            Box(Modifier.padding(3.dp).size(15.dp).clip(CircleShape).background(Color.White))
                        }
                    } else {
                        Box(Modifier.widthIn(max = 132.dp).clip(RoundedCornerShape(8.dp))
                            .background(h.a.copy(alpha = if (f) .20f else .10f))
                            .padding(horizontal = 8.dp, vertical = 5.dp)) {
                            Text(r.value, color = if (f) h.a else homeMuted(theme), fontSize = 10.sp, fontWeight = FontWeight.Bold,
                                maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    Text("›", color = if (f) h.a else homeMuted(theme), fontSize = 22.sp, fontWeight = FontWeight.Light)
                }
            }
        }
    }
}

fun onOff(b: Boolean) = if (b) "Açık" else "Kapalı"

// ───────────────────────── Uygulama menüsü ─────────────────────────
@Composable
fun AppSheet(
    app: TvApp, store: Store, onDismiss: () -> Unit, onOpen: () -> Unit, onRename: () -> Unit,
    onInfo: () -> Unit, onRemove: () -> Unit, onAppearance: () -> Unit
) {
    val fr = remember { FocusRequester() }
    HayalDialogFocusGuard("app_sheet_${app.pkg}", firstFocusRequester = fr)
    var folderDialog by rememberSaveable { mutableStateOf(false) }
    var folderName by rememberSaveable(app.pkg) { mutableStateOf(store.appFolders[app.pkg].orEmpty()) }
    var editingWholeFolder by rememberSaveable { mutableStateOf(false) }
    var customGroupDialog by rememberSaveable { mutableStateOf(false) }
    var customGroupName by rememberSaveable(app.pkg) { mutableStateOf(store.appGroups[app.pkg].orEmpty()) }
    var editingWholeGroup by rememberSaveable { mutableStateOf(false) }
    val fav = app.pkg in store.favorites
    val inDock = app.pkg in store.dock
    val inAppWidgets = app.pkg in store.appWidgets
    val hidden = app.pkg in store.hidden
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            Modifier.fillMaxWidth(0.92f).widthIn(max = 330.dp).heightIn(max = 470.dp).clip(RoundedCornerShape(22.dp)).background(themeColor(Color(0xF2101828), LocalTheme.current))
                .padding(18.dp).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Image(app.icon, null, Modifier.size(56.dp))
            Text(app.label, color = Ink.text, fontSize = 17.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(app.pkg, color = Ink.muted, fontSize = 8.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            GlassButton("Aç", Icons.Rounded.PlayArrow, Modifier.fillMaxWidth().focusRequester(fr), onClick = onOpen)
            GlassButton(if (fav) "Favorilerden çıkar" else "Favorilere ekle", if (fav) Icons.Rounded.Star else Icons.Rounded.StarBorder, Modifier.fillMaxWidth()) { store.toggleFav(app.pkg); onDismiss() }
            GlassButton(if (inDock) "Dock'tan çıkar" else "Dock'a ekle", Icons.Rounded.Apps, Modifier.fillMaxWidth()) { store.toggleDock(app.pkg); onDismiss() }
            GlassButton(if (inAppWidgets) "Uygulama kartını kaldır" else "Uygulama kartı oluştur", Icons.Rounded.Dashboard, Modifier.fillMaxWidth()) { store.toggleAppWidget(app.pkg); onDismiss() }
            if (inDock) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                GlassButton("← Sola taşı", Icons.Rounded.Apps, Modifier.weight(1f)) { store.moveDock(app.pkg, -1) }
                GlassButton("Sağa taşı →", Icons.Rounded.Apps, Modifier.weight(1f)) { store.moveDock(app.pkg, 1) }
            }
            GlassButton("Görünümü özelleştir", Icons.Rounded.Edit, Modifier.fillMaxWidth(), onClick = onAppearance)
            Text("UYGULAMA GRUBU", color = Ink.muted, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 6.dp))
            listOf("Sosyal", "Medya", "Oyunlar", "Araçlar", "Eğitim", "Diğer").chunked(2).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    row.forEach { group -> GlassButton(if (store.appGroups[app.pkg] == group) "✓ $group" else group, Icons.Rounded.Apps, Modifier.weight(1f)) { store.assignAppGroup(app.pkg, group); onDismiss() } }
                }
            }
            if (app.pkg in store.appGroups) GlassButton("Grubu kaldır", Icons.Rounded.Delete, Modifier.fillMaxWidth()) { store.assignAppGroup(app.pkg, ""); onDismiss() }
            GlassButton("Özel grup oluştur / ata", Icons.Rounded.Apps, Modifier.fillMaxWidth()) { customGroupDialog = true }
            if (!store.appGroups[app.pkg].isNullOrBlank()) GlassButton("Grubun adını değiştir", Icons.Rounded.Edit, Modifier.fillMaxWidth()) {
                customGroupName = store.appGroups[app.pkg].orEmpty()
                editingWholeGroup = true
                customGroupDialog = true
            }
            GlassButton(if (store.appFolders[app.pkg].isNullOrBlank()) "Klasör oluştur / ata" else "Klasörü değiştir", Icons.Rounded.Apps, Modifier.fillMaxWidth()) { folderDialog = true }
            if (!store.appFolders[app.pkg].isNullOrBlank()) GlassButton("Klasörün adını değiştir", Icons.Rounded.Edit, Modifier.fillMaxWidth()) {
                folderName = store.appFolders[app.pkg].orEmpty()
                editingWholeFolder = true
                folderDialog = true
            }
            if (!store.appFolders[app.pkg].isNullOrBlank()) GlassButton("Klasörü tüm uygulamalardan kaldır", Icons.Rounded.Delete, Modifier.fillMaxWidth()) {
                store.removeAppFolder(store.appFolders[app.pkg].orEmpty())
                onDismiss()
            }
            if (app.pkg in store.appFolders) GlassButton("Klasörden çıkar", Icons.Rounded.Delete, Modifier.fillMaxWidth()) { store.assignAppFolder(app.pkg, ""); onDismiss() }
            GlassButton("Yeniden adlandır", Icons.Rounded.Edit, Modifier.fillMaxWidth(), onClick = onRename)
            GlassButton(if (hidden) "Göster" else "Gizle", if (hidden) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff, Modifier.fillMaxWidth()) { store.toggleHidden(app.pkg); onDismiss() }
            GlassButton("Uygulama bilgisi", Icons.Rounded.Info, Modifier.fillMaxWidth(), onClick = onInfo)
            GlassButton("Kaldır (sistem ekranı)", Icons.Rounded.Delete, Modifier.fillMaxWidth(), onClick = onRemove)
        }
    }
    if (customGroupDialog) {
        HayalDialogFocusGuard("app_sheet_group_${app.pkg}")
        AlertDialog(
            onDismissRequest = { customGroupDialog = false; editingWholeGroup = false },
            title = { Text("Özel uygulama grubu") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Uygulamayı kendi oluşturduğun kategoriye ekle. Aynı adı kullanan uygulamalar aynı grupta görünür.")
                    val (groupEditing, groupKeyboardGate) = rememberTvKeyboardGate()
                    OutlinedTextField(value = customGroupName, onValueChange = { customGroupName = it.take(28) }, readOnly = !groupEditing, modifier = Modifier.fillMaxWidth().then(groupKeyboardGate), singleLine = true, label = { Text("Grup adı") })
                    TvTextEditActions(customGroupName, onValueChange = { customGroupName = it.take(28) })
                     if (!editingWholeGroup) store.appGroups.values.distinct().sorted().forEach { existing ->
                         GlassButton(existing, Icons.Rounded.Apps, Modifier.fillMaxWidth(), selected = store.appGroups[app.pkg] == existing) {
                             store.assignAppGroup(app.pkg, existing); customGroupDialog = false; onDismiss()
                         }
                     }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (editingWholeGroup) store.renameAppGroup(store.appGroups[app.pkg].orEmpty(), customGroupName)
                    else store.assignAppGroup(app.pkg, customGroupName)
                    editingWholeGroup = false
                    customGroupDialog = false
                    onDismiss()
                }, enabled = customGroupName.isNotBlank()) { Text("Kaydet") }
            },
            dismissButton = { TextButton(onClick = { customGroupDialog = false; editingWholeGroup = false }) { Text("Vazgeç") } }
        )
    }
    if (folderDialog) {
        HayalDialogFocusGuard("app_sheet_folder_${app.pkg}")
        AlertDialog(
            onDismissRequest = { folderDialog = false; editingWholeFolder = false },
            title = { Text("Uygulama klasörü") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Yeni bir klasör adı yaz veya mevcut klasör adını gir. Aynı adı kullanan uygulamalar aynı klasörde listelenir.")
                    val (folderEditing, folderKeyboardGate) = rememberTvKeyboardGate()
                    OutlinedTextField(value = folderName, onValueChange = { folderName = it.take(32) }, readOnly = !folderEditing, modifier = Modifier.fillMaxWidth().then(folderKeyboardGate), singleLine = true, label = { Text("Klasör adı") })
                    TvTextEditActions(folderName, onValueChange = { folderName = it.take(32) })
                    (store.appFolderNames + store.appFolders.values).distinct().sorted().forEach { existingFolder ->
                        GlassButton(existingFolder, Icons.Rounded.Dashboard, Modifier.fillMaxWidth(), selected = store.appFolders[app.pkg] == existingFolder) {
                            store.assignAppFolder(app.pkg, existingFolder)
                            folderDialog = false
                            onDismiss()
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (editingWholeFolder) store.renameAppFolder(store.appFolders[app.pkg].orEmpty(), folderName)
                    else store.assignAppFolder(app.pkg, folderName)
                    editingWholeFolder = false
                    folderDialog = false
                    onDismiss()
                }, enabled = folderName.isNotBlank()) { Text("Kaydet") }
            },
            dismissButton = { TextButton(onClick = { folderDialog = false; editingWholeFolder = false }) { Text("Vazgeç") } }
        )
    }
}

@Composable
fun RenameDialog(app: TvApp, store: Store, original: String, onDismiss: () -> Unit) {
    val h = LocalTheme.current.hues
    var text by remember { mutableStateOf(store.names[app.pkg] ?: original) }
    HayalDialogFocusGuard("rename_dialog_${app.pkg}")
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(Modifier.fillMaxWidth(0.92f).widthIn(max = 360.dp).clip(RoundedCornerShape(22.dp)).background(themeColor(Color(0xF2101828), LocalTheme.current)).padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Uygulama adı", color = Ink.text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text("Yalnızca HayalOS içinde görünür. Orijinal uygulama değişmez.", color = Ink.muted, fontSize = 10.sp)
            val (editing, keyboardGate) = rememberTvKeyboardGate()
            OutlinedTextField(
                value = text, onValueChange = { text = it }, singleLine = true, readOnly = !editing,
                modifier = Modifier.fillMaxWidth().then(keyboardGate),
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Ink.text, unfocusedTextColor = Ink.text, focusedBorderColor = h.a, unfocusedBorderColor = Ink.line, cursorColor = h.a)
            )
            TvTextEditActions(text, onValueChange = { text = it })
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassButton("Kaydet", Icons.Rounded.Edit) { store.rename(app.pkg, text); onDismiss() }
                GlassButton("Varsayılan ad", Icons.Rounded.Home) { store.rename(app.pkg, ""); onDismiss() }
            }
        }
    }
}

// ───────────────────────── Uygulama merkezi ─────────────────────────
val AppTabs = listOf("Tümü", "Film & Dizi", "TV & Canlı", "Oyun", "Müzik", "Sosyal", "Araçlar", "Sistem", "Video", "Haber", "Fotoğraf", "Harita", "Favoriler", "Medya", "Kullanıcı", "Son kullanılan", "Son yüklenen", "Gizli")

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun AppsPage(ui: UiCtx, all: List<TvApp>, initialTab: String, onBack: () -> Unit) {
    val cfg = ui.cfg; val store = ui.store
    val configuration = androidx.compose.ui.platform.LocalConfiguration.current
    val compactLayout = configuration.screenWidthDp < 760 || configuration.screenHeightDp < 400
    val shortLayout = configuration.screenHeightDp < 420
    val layoutPrefs = LocalContext.current.getSharedPreferences("hayalos_app_center_layout", Context.MODE_PRIVATE)
    val iconSizes = listOf(36, 44, 52, 60)
    val gridSizes = listOf(100, 116, 132, 148)
    val appIconDp = iconSizes[cfg.appIconSize.intValue.coerceIn(0, iconSizes.lastIndex)].dp
    val appGridDp = gridSizes[cfg.appGridSize.intValue.coerceIn(0, gridSizes.lastIndex)].dp
    var tab by rememberSaveable(initialTab) { mutableStateOf(if (initialTab in AppTabs || initialTab.startsWith("Klasör:") || initialTab.startsWith("Grup:")) initialTab else "Tümü") }
    var appQuery by rememberSaveable { mutableStateOf("") }
    var showAppSearch by rememberSaveable { mutableStateOf(false) }
    var listMode by rememberSaveable { mutableStateOf(layoutPrefs.getBoolean("list_mode", false)) }
    var showGroupShelf by rememberSaveable { mutableStateOf(layoutPrefs.getBoolean("groups_visible", !shortLayout)) }
    var groupPicker by rememberSaveable { mutableStateOf(false) }
    var groupEditor by rememberSaveable { mutableStateOf(false) }
    var editTab by rememberSaveable { mutableStateOf("") }
    var groupDraft by rememberSaveable { mutableStateOf("") }
    var memberQuery by rememberSaveable { mutableStateOf("") }
    var selectedMembers by rememberSaveable(stateSaver = androidx.compose.runtime.saveable.listSaver(save = { it }, restore = { it.toList() })) { mutableStateOf<List<String>>(emptyList()) }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    val folders = (store.appFolderNames + store.appFolders.values).distinct().sorted()
    val groups = store.appGroups.values.distinct().sorted()
    val customTabs = groups.map { "Grup:$it" } + folders.map { "Klasör:$it" }
    val categoryChoices = AppTabs + customTabs
    fun openGroupEditor(choice: String = "") {
        editTab = choice
        groupDraft = choice.substringAfter(":", "")
        memberQuery = ""
        selectedMembers = when {
            choice.startsWith("Grup:") -> store.appGroups.filterValues { it == groupDraft }.keys.toList()
            choice.startsWith("Klasör:") -> store.appFolders.filterValues { it == groupDraft }.keys.toList()
            else -> emptyList()
        }
        groupPicker = false
        groupEditor = true
    }
    val appContext = LocalContext.current
    val androidCategories = remember(appContext, all.map { it.pkg }) {
        all.associate { app -> app.pkg to runCatching { appContext.packageManager.getApplicationInfo(app.pkg, 0).category }.getOrDefault(-1) }
    }
    val sortNames = listOf("A–Z", "En çok kullanılan", "Son kullanılan", "Z–A", "Yeni yüklenen", "Eski yüklenen", "En az kullanılan")
    val visible = all.filter { app ->
        app.pkg !in store.hidden && !(tab == "Tümü" && cfg.appHideSystemApps.value && app.system)
    }
    fun matchesProvider(app: TvApp, names: List<String>): Boolean {
        val identity = app.pkg.lowercase(java.util.Locale.ROOT) + " " + app.label.lowercase(java.util.Locale.ROOT)
        return names.any { identity.contains(it) }
    }
    val categoryApps = when (tab) {
        "Film & Dizi" -> orderApps(visible.filter { matchesProvider(it, listOf("netflix", "disney", "amazonvideo", "prime video", "primevideo", "stremio", "exxen", "appletv", "apple tv", "blutv", "max.com", "hbo")) }, cfg, store)
        "TV & Canlı" -> orderApps(visible.filter { matchesProvider(it, listOf("iptv", "tivimate", "tvmate", "inattv", "inat tv", "belestv", "beleştv", "beleş tv", "haytv", "hayplayer", "televip")) }, cfg, store)
        "Kullanıcı" -> orderApps(visible.filter { !it.system }, cfg, store)
        "Sistem" -> orderApps(visible.filter { it.system }, cfg, store)
        "Oyun" -> orderApps(visible.filter { it.kind == Kind.GAME || androidCategories[it.pkg] == 0 }, cfg, store)
        "Medya" -> orderApps(visible.filter { it.kind == Kind.VIDEO || it.kind == Kind.MUSIC || androidCategories[it.pkg] in listOf(1, 2) }, cfg, store)
        "Video" -> orderApps(visible.filter { it.kind == Kind.VIDEO || androidCategories[it.pkg] == 2 }, cfg, store)
        "Müzik" -> orderApps(visible.filter { it.kind == Kind.MUSIC || androidCategories[it.pkg] == 1 }, cfg, store)
        "Sosyal" -> orderApps(visible.filter { androidCategories[it.pkg] == 4 }, cfg, store)
        "Haber" -> orderApps(visible.filter { androidCategories[it.pkg] == 5 }, cfg, store)
        "Araçlar" -> orderApps(visible.filter { androidCategories[it.pkg] == 7 }, cfg, store)
        "Fotoğraf" -> orderApps(visible.filter { androidCategories[it.pkg] == 3 }, cfg, store)
        "Harita" -> orderApps(visible.filter { androidCategories[it.pkg] == 6 }, cfg, store)
        "Favoriler" -> orderApps(visible.filter { it.pkg in store.favorites }, cfg, store)
        "Son kullanılan" -> visible.filter { (store.last[it.pkg] ?: 0L) > 0L }.sortedByDescending { store.last[it.pkg] ?: 0L }
        "Son yüklenen" -> visible.sortedByDescending { it.installed }
        "Gizli" -> orderApps(all.filter { it.pkg in store.hidden }, cfg, store)
        else -> when {
            tab.startsWith("Grup:") -> orderApps(visible.filter { store.appGroups[it.pkg] == tab.removePrefix("Grup:") }, cfg, store)
            tab.startsWith("Klasör:") -> orderApps(visible.filter { store.appFolders[it.pkg] == tab.removePrefix("Klasör:") }, cfg, store)
            else -> orderApps(visible, cfg, store)
        }
    }
    val query = appQuery.trim()
    val list = categoryApps.filter { query.isEmpty() || it.label.contains(query, ignoreCase = true) || it.pkg.contains(query, ignoreCase = true) }
    val shortcuts=listOf("Sistem ayarları" to Icons.Rounded.Settings,"Tema ayarları" to Icons.Rounded.Palette).filter{(label,_)->tab in setOf("Tümü","Sistem")&&(query.isBlank()||label.contains(query,true))}
    val h = LocalTheme.current.hues
    // Kategori seçildiğinde kaydırma konumu kendi bölüm anahtarıyla hatırlanır ve geçerli öğe sayısına göre sınırlanır.
    val gridSection = "apps_grid_${tab}"
    val gridState = rememberHayalLazyGridState(gridSection, itemCount = shortcuts.size + list.size, itemIds = shortcuts.map { "sc_${it.first}" } + list.map { it.pkg })
    CompositionLocalProvider(LocalFocusSection provides gridSection) {
    Column(Modifier.fillMaxSize().padding(horizontal = if (compactLayout) 7.dp else 18.dp, vertical = 4.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = if (compactLayout) 2.dp else 10.dp, vertical = 3.dp)
                .clip(RoundedCornerShape(if (compactLayout) 16.dp else 22.dp))
                .background(hayalSurfaceBrush(LocalTheme.current))
                .border(.8.dp, hayalOutline(LocalTheme.current), RoundedCornerShape(if (compactLayout) 16.dp else 22.dp))
                .padding(horizontal = if (compactLayout) 9.dp else 17.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val pageTheme = LocalTheme.current
            val headerTint = homeInk(pageTheme)
            val iconChipTint = if (pageTheme.light) Color.Black.copy(alpha = .07f) else Color.White.copy(alpha = .07f)
            Box(
                Modifier.size(30.dp).clip(RoundedCornerShape(14.dp))
                    .background(Brush.linearGradient(listOf(h.a.copy(alpha = .42f), h.b.copy(alpha = .22f))))
                    .border(1.dp, (if (pageTheme.light) Color.Black else Color.White).copy(alpha = .16f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Rounded.Apps, null, tint = headerTint, modifier = Modifier.size(if (compactLayout) 18.dp else 25.dp)) }
            Spacer(Modifier.width(if (compactLayout) 8.dp else 13.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("Uygulamalar", color = homeInk(pageTheme), fontSize = if (compactLayout) 12.sp else 16.sp, fontWeight = FontWeight.Black, letterSpacing = if (compactLayout) .7.sp else 1.7.sp, maxLines = 1)
                Text("${list.size} uygulama  ·  ${tab.substringAfter(":").uppercase(TrLocale)}", color = homeMuted(pageTheme), fontSize = if (compactLayout) 7.sp else 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (!compactLayout) {
                val (editing, gate) = rememberTvKeyboardGate()
                OutlinedTextField(appQuery, { appQuery = it }, readOnly = !editing, singleLine = true,
                    modifier = Modifier.width(146.dp).height(40.dp).then(gate), placeholder = { Text("Uygulama ara",fontSize=11.sp) }, textStyle=androidx.compose.ui.text.TextStyle(fontSize=11.sp),
                    leadingIcon = { Icon(Icons.Rounded.Search, null) })
            }
            Row(horizontalArrangement = Arrangement.spacedBy(if (compactLayout) 5.dp else 8.dp), verticalAlignment = Alignment.CenterVertically) {
                FocusBox(Modifier.minimumInteractiveComponentSize().size(30.dp), RoundedCornerShape(12.dp), onClick = { groupPicker = true }) { focused ->
                    Box(Modifier.fillMaxSize().background(if (focused) h.a.copy(alpha = .42f) else iconChipTint, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Dashboard, "Grupları yönet", tint = headerTint, modifier = Modifier.size(if (compactLayout) 14.dp else 18.dp))
                    }
                }
                if (compactLayout) FocusBox(Modifier.minimumInteractiveComponentSize().size(30.dp), RoundedCornerShape(12.dp), onClick = { showAppSearch = !showAppSearch; if (!showAppSearch) appQuery = "" }) { focused ->
                    Box(Modifier.fillMaxSize().background(if (focused) h.a.copy(alpha = .42f) else iconChipTint, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Search, "Uygulama ara", tint = headerTint, modifier = Modifier.size(if (compactLayout) 15.dp else 19.dp))
                    }
                }
                FocusBox(Modifier.minimumInteractiveComponentSize().width(if (compactLayout) 66.dp else 80.dp).height(30.dp), RoundedCornerShape(12.dp), onClick = { cfg.cycle("sort", cfg.sort, 7) }) { focused ->
                    Row(Modifier.fillMaxSize().background(if (focused) h.a.copy(alpha = .35f) else iconChipTint, RoundedCornerShape(12.dp)).padding(horizontal = 7.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                        Icon(Icons.Rounded.SwapVert, null, tint = headerTint, modifier = Modifier.size(if (compactLayout) 11.dp else 15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(sortNames[cfg.sort.intValue.coerceIn(0, sortNames.lastIndex)], color = headerTint, fontSize = if (compactLayout) 8.sp else 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                FocusBox(Modifier.minimumInteractiveComponentSize().size(30.dp), RoundedCornerShape(12.dp), onClick = onBack) { focused ->
                    Box(Modifier.fillMaxSize().background(if (focused) h.a.copy(alpha = .42f) else iconChipTint, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Close, "Kapat", tint = headerTint, modifier = Modifier.size(if (compactLayout) 15.dp else 19.dp))
                    }
                }
            }
        }
        if (showAppSearch && compactLayout) {
            val (editing, keyboardGate) = rememberTvKeyboardGate()
            OutlinedTextField(value = appQuery, onValueChange = { appQuery = it }, singleLine = true,
                readOnly = !editing, modifier = Modifier.fillMaxWidth().then(keyboardGate),
                label = { Text("Bu kategoride uygulama ara") })
            TvTextEditActions(appQuery, onValueChange = { appQuery = it })
        }
        Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        if (!compactLayout) {
            Column(Modifier.width(154.dp).fillMaxHeight().clip(RoundedCornerShape(12.dp))
                .background(hayalSurfaceBrush(LocalTheme.current)).border(1.dp, hayalOutline(LocalTheme.current), RoundedCornerShape(12.dp))
                .padding(7.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                GlassButton("Tüm uygulamalar", Icons.Rounded.Apps, Modifier.fillMaxWidth(), selected = tab == "Tümü") { tab = "Tümü" }
                GlassButton("Favoriler", Icons.Rounded.Star, Modifier.fillMaxWidth(), selected = tab == "Favoriler") { tab = "Favoriler" }
                GlassButton("Gruplarım", Icons.Rounded.Dashboard, Modifier.fillMaxWidth(), selected = tab in customTabs) { groupPicker = true }
                GlassButton("Yeni grup", Icons.Rounded.Add, Modifier.fillMaxWidth()) { openGroupEditor() }
                GlassButton("Son kullanılan", Icons.Rounded.Apps, Modifier.fillMaxWidth(), selected = tab == "Son kullanılan") { tab = "Son kullanılan" }
                GlassButton("Son yüklenen", Icons.Rounded.Storage, Modifier.fillMaxWidth(), selected = tab == "Son yüklenen") { tab = "Son yüklenen" }
                GlassButton("Gizli uygulamalar", Icons.Rounded.VisibilityOff, Modifier.fillMaxWidth(), selected = tab == "Gizli") { tab = "Gizli" }
            }
        }
        Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        LazyRow(Modifier.fillMaxWidth().focusGroup(), horizontalArrangement = Arrangement.spacedBy(5.dp), contentPadding = PaddingValues(vertical = 4.dp)) {
            items(categoryChoices, key = { it }) { choice ->
                val shape = RoundedCornerShape(8.dp)
                FocusBox(Modifier.height(if (compactLayout) 30.dp else 36.dp), shape,
                    onClick = { tab = choice }, onLongClick = { if (choice in customTabs) openGroupEditor(choice) }) { focused ->
                    val active = tab == choice
                    Box(Modifier.fillMaxHeight().clip(shape)
                        .background(hayalSurfaceBrush(LocalTheme.current, focused || active))
                        .border(if (active || focused) 1.5.dp else .7.dp, if (active) homeFocus(LocalTheme.current) else hayalOutline(LocalTheme.current, focused), shape)
                        .padding(horizontal = if (compactLayout) 10.dp else 14.dp), contentAlignment = Alignment.Center) {
                        Text(choice.substringAfter(":"), color = homeInk(LocalTheme.current), fontSize = if (compactLayout) 11.sp else 13.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium, maxLines = 1)
                    }
                }
            }
        }
        if (tab == "Tümü" && query.isBlank()) {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(hayalSurfaceBrush(LocalTheme.current))
                .border(1.dp, hayalOutline(LocalTheme.current), RoundedCornerShape(12.dp)).padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.Dashboard, null, tint = homeInk(LocalTheme.current), modifier = Modifier.size(16.dp))
                    Text("Gruplarım / Klasörler", color = homeInk(LocalTheme.current), fontSize = if (compactLayout) 12.sp else 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), maxLines = 1)
                    GlassButton(if (showGroupShelf) "Gizle" else "Göster", Icons.Rounded.Visibility) { showGroupShelf = !showGroupShelf; layoutPrefs.edit().putBoolean("groups_visible", showGroupShelf).apply() }
                    if (customTabs.isNotEmpty()) GlassButton("Düzenle", Icons.Rounded.Edit) { groupPicker = true }
                    GlassButton("Yeni grup", Icons.Rounded.Add) { openGroupEditor() }
                }
                if (showGroupShelf && customTabs.isNotEmpty()) LazyRow(Modifier.fillMaxWidth().focusGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(customTabs, key = { it }) { choice ->
                        val members = all.filter { app -> app.pkg !in store.hidden && (if (choice.startsWith("Grup:")) store.appGroups[app.pkg] else store.appFolders[app.pkg]) == choice.substringAfter(":") }
                        val shape = RoundedCornerShape(12.dp)
                        FocusBox(Modifier.width(if (compactLayout) 134.dp else 174.dp).height(if (compactLayout) 76.dp else 96.dp), shape, onClick = { tab = choice }, onLongClick = { openGroupEditor(choice) }) { focused ->
                            Column(Modifier.fillMaxSize().clip(shape).background(hayalSurfaceBrush(LocalTheme.current, focused)).border(if (focused) 2.dp else 1.dp, hayalOutline(LocalTheme.current, focused), shape).padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                    if (members.isEmpty()) Icon(Icons.Rounded.Dashboard, null, tint = h.a, modifier = Modifier.size(24.dp))
                                    else members.take(3).forEach { Image(it.icon, null, Modifier.size(if (compactLayout) 24.dp else 32.dp).clip(RoundedCornerShape(6.dp))) }
                                }
                                Text(choice.substringAfter(":"), color = homeInk(LocalTheme.current), fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${members.size} uygulama", color = homeMuted(LocalTheme.current), fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        }
        if (tab.startsWith("Klasör:") || tab.startsWith("Grup:")) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                GlassButton("Grubu düzenle", Icons.Rounded.Edit) { openGroupEditor(tab) }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("${if (tab == "Tümü") "Tüm uygulamalar" else tab.substringAfter(":")} (${list.size})", color = homeInk(LocalTheme.current), fontSize = if (compactLayout) 12.sp else 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), maxLines = 1)
            GlassButton(if (listMode) "Liste" else "Izgara", Icons.Rounded.Apps, selected = listMode) { listMode = !listMode; layoutPrefs.edit().putBoolean("list_mode", listMode).apply() }
        }
        if (list.isEmpty() && shortcuts.isEmpty()) {
            val emptyTitle = when {
                query.isNotEmpty() -> "Aramana uygun uygulama bulunamadı"
                tab == "Favoriler" -> "Favori uygulama bulunmuyor"
                tab == "Son kullanılan" -> "Henüz uygulama açılmadı"
                tab == "Gizli" -> "Gizli uygulama bulunmuyor"
                tab.startsWith("Grup:") -> "Bu grup henüz boş"
                tab.startsWith("Klasör:") -> "Bu klasör henüz boş"
                else -> "Bu kategoride uygulama yok"
            }
            val emptyHint = when {
                query.isNotEmpty() -> "Arama metnini değiştir veya başka kategori seç."
                tab == "Favoriler" -> "Uygulama kartına basılı tutarak favorilerine ekleyebilirsin."
                tab == "Son kullanılan" -> "Bir uygulama açtığında burada son kullanılanlar listelenecek."
                tab == "Gizli" -> "Gizlediğin uygulamalar bu alanda listelenir."
                tab.startsWith("Grup:") || tab.startsWith("Klasör:") -> "Uygulamaları düzenleyerek bu alana ekleyebilirsin."
                all.isEmpty() -> "Cihaza yüklenmiş uygulamalar taranıyor olabilir. Biraz sonra yeniden dene."
                else -> "Başka bir kategoriye geçerek yüklü uygulamalarına göz at."
            }
            Box(Modifier.fillMaxWidth().weight(1f).padding(horizontal = if (compactLayout) 4.dp else 18.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center) {
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(if (compactLayout) 18.dp else 26.dp))
                        .background(hayalSurfaceBrush(LocalTheme.current))
                        .border(1.dp, hayalOutline(LocalTheme.current), RoundedCornerShape(if (compactLayout) 18.dp else 26.dp))
                        .padding(if (compactLayout) 16.dp else 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(if (compactLayout) 7.dp else 11.dp)
                ) {
                    Box(Modifier.size(if (compactLayout) 42.dp else 58.dp).clip(RoundedCornerShape(18.dp))
                        .background(h.a.copy(alpha = .18f)).border(1.dp, h.a.copy(alpha = .34f), RoundedCornerShape(18.dp)),
                        contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Apps, null, tint = h.a, modifier = Modifier.size(if (compactLayout) 22.dp else 30.dp))
                    }
                    Text(emptyTitle, color = homeInk(LocalTheme.current), fontSize = if (compactLayout) 11.sp else 16.sp,
                        fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    Text(emptyHint, color = homeMuted(LocalTheme.current), fontSize = if (compactLayout) 8.sp else 10.sp,
                        textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    if (tab != "Tümü") {
                        FocusBox(Modifier.minimumInteractiveComponentSize().height(if (compactLayout) 30.dp else 38.dp), RoundedCornerShape(11.dp),
                            onClick = { tab = "Tümü" }) { focused ->
                            Row(Modifier.clip(RoundedCornerShape(11.dp))
                                .background(if (focused) h.a.copy(alpha = .42f) else h.a.copy(alpha = .20f))
                                .border(1.dp, h.a.copy(alpha = .55f), RoundedCornerShape(11.dp))
                                .padding(horizontal = if (compactLayout) 12.dp else 18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.Apps, null, tint = homeInk(LocalTheme.current), modifier = Modifier.size(14.dp))
                                Text("Tüm uygulamaları göster", color = homeInk(LocalTheme.current), fontSize = if (compactLayout) 8.sp else 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
        if (list.isNotEmpty() || shortcuts.isNotEmpty()) LazyVerticalGrid(
            columns = if (listMode) GridCells.Fixed(1) else GridCells.Adaptive(appGridDp + if (compactLayout) 12.dp else 38.dp), state = gridState, modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(if (compactLayout) 6.dp else 10.dp), verticalArrangement = Arrangement.spacedBy(if (compactLayout) 6.dp else 10.dp),
            contentPadding = PaddingValues(if (compactLayout) 2.dp else 5.dp)
        ) {
            shortcuts.forEachIndexed{i,(label,icon)->
                item(key="hayal_settings_shortcut_"+i){
                    FocusBox(Modifier.fillMaxWidth().height(maxOf(if(compactLayout)50.dp else 58.dp,appIconDp+12.dp)),RoundedCornerShape(10.dp),scaleOnFocus=false,onClick={if(label=="Sistem ayarları")ui.system(Settings.ACTION_SETTINGS) else ui.go("theme_settings")}){focused->
                        Row(Modifier.fillMaxSize().clip(RoundedCornerShape(10.dp)).background(hayalSurfaceBrush(LocalTheme.current,focused)).border(if(focused)2.dp else 1.dp,hayalOutline(LocalTheme.current,focused),RoundedCornerShape(10.dp)).padding(8.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
                            Box(Modifier.size(appIconDp).clip(RoundedCornerShape(8.dp)).background(h.a.copy(alpha=.19f)),contentAlignment=Alignment.Center){Icon(icon,label,tint=homeInk(LocalTheme.current),modifier=Modifier.size(24.dp))}
                            Text(label,color=homeInk(LocalTheme.current),fontSize=12.sp,fontWeight=FontWeight.SemiBold,maxLines=2)
                        }
                    }
                }
            }
            items(list.size, key = { list[it].pkg }) { appIdx ->
                val app = list[appIdx]
                val appearanceContext = LocalContext.current
                val appearanceTheme = LocalTheme.current
                val appAppearance = ThemeElementAppearancePrefs.get(
                    appearanceContext, appearanceTheme.id, "app.${app.pkg}", defaultRadius = 4
                )
                val appCustomized = ThemeElementAppearancePrefs.isCustomized(
                    appearanceContext, appearanceTheme.id, "app.${app.pkg}"
                )
                val appShape = if (appCustomized) RoundedCornerShape((appAppearance.radius.coerceIn(0, 5) * 4).dp)
                    else RoundedCornerShape(10.dp)
                val appScale = if (appCustomized) themeElementSizeScale(appAppearance).then(themeElementMotion(appAppearance)) else Modifier
                FocusBox(
                    Modifier.fillMaxWidth().height(maxOf(if (compactLayout) 50.dp else 58.dp, appIconDp + 12.dp)).then(appScale),
                    appShape,
                    focusSection = gridSection,
                    focusKey = "app_card",
                    contentId = app.pkg,
                    focusIndex = shortcuts.size + appIdx,
                    onLongClick = { ui.sheet(app) }, onClick = { ui.open(app) }
                ) { f ->
                    Box(Modifier.fillMaxSize().clip(appShape)
                        .background(
                            if (appCustomized) themeElementBackgroundBrush(appAppearance, Color(appAppearance.background), h.a)
                            else hayalSurfaceBrush(LocalTheme.current, f)
                        )
                        .border(
                            if (appCustomized) (1 + appAppearance.glow.coerceIn(0, 3) * .5f).dp else if (f) 1.8.dp else 1.dp,
                            if (appCustomized) Color(appAppearance.border) else hayalOutline(LocalTheme.current, f),
                            appShape
                        )
                    ) {
                        Row(Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Image(app.icon, app.label, Modifier.size(appIconDp).clip(RoundedCornerShape(8.dp)))
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                if (cfg.appShowLabels.value) Text(app.label, color = if (appCustomized) Color(appAppearance.foreground) else homeInk(LocalTheme.current),
                                    fontSize = if (compactLayout) 11.sp else 13.sp, fontWeight = FontWeight.Bold,
                                    fontFamily = if (appCustomized) themeElementFontFamily(appAppearance) else androidx.compose.ui.text.font.FontFamily.Default,
                                    maxLines = 2, overflow = TextOverflow.Ellipsis)
                                if (cfg.appShowUsageCount.value) Text("${store.counts[app.pkg] ?: 0} kez açıldı", color = homeMuted(LocalTheme.current), fontSize = 9.sp, maxLines = 1)
                            }
                            if (cfg.appShowFavoriteMarks.value && app.pkg in store.favorites) Icon(Icons.Rounded.Star, "Favori", tint = h.a, modifier = Modifier.size(13.dp))
                        }
                    }
                    if (cfg.appShowNewBadge.value && app.installed > 0L && System.currentTimeMillis() - app.installed in 0L..604_800_000L) {
                        Text("YENİ", color = h.a, fontSize = 8.sp, modifier = Modifier.align(Alignment.TopStart).padding(6.dp))
                    }
                }
            }
        }
        }
        }
        if (!compactLayout) Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("OK: Aç  •  Uzun bas: Düzenle / gruba ekle", color = homeMuted(LocalTheme.current), fontSize = 11.sp)
            Text("Yön tuşları: Gezin  •  Geri: Ana ekran", color = homeMuted(LocalTheme.current), fontSize = 11.sp)
        }
    }
    if (groupPicker) {
        HayalDialogFocusGuard("apps_group_picker")
        AlertDialog(onDismissRequest = { groupPicker = false }, title = { Text("Uygulama grupları") },
            text = {
                Column(Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    GlassButton("Yeni grup oluştur", Icons.Rounded.Add, Modifier.fillMaxWidth()) { openGroupEditor() }
                    customTabs.forEach { choice ->
                        GlassButton(choice.substringAfter(":"), Icons.Rounded.Edit, Modifier.fillMaxWidth()) { openGroupEditor(choice) }
                    }
                }
            }, confirmButton = { TextButton(onClick = { groupPicker = false }) { Text("Kapat") } })
    }
    if (groupEditor) {
        val (nameEditing, nameGate) = rememberTvKeyboardGate()
        val (queryEditing, queryGate) = rememberTvKeyboardGate()
        val isLegacyGroup = editTab.startsWith("Grup:")
        val oldName = editTab.substringAfter(":", "")
        val name = groupDraft.trim().take(if (isLegacyGroup) 28 else 32)
        val duplicate = !name.equals(oldName, ignoreCase = true) && (customTabs.any { it != editTab && it.substringAfter(":").equals(name, ignoreCase = true) } || AppTabs.any { it.equals(name, ignoreCase = true) })
        val candidates = all.filter { it.pkg !in store.hidden && (memberQuery.isBlank() || it.label.contains(memberQuery, true) || it.pkg.contains(memberQuery, true)) }
        HayalDialogFocusGuard("apps_group_editor_${editTab.ifBlank { "new" }}")
        AlertDialog(onDismissRequest = { groupEditor = false }, title = { Text(if (editTab.isBlank()) "Yeni grup oluştur" else "Grubu düzenle") }, text = {
            Column(Modifier.heightIn(max = 380.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(groupDraft, { groupDraft = it.take(32) }, readOnly = !nameEditing, modifier = Modifier.fillMaxWidth().then(nameGate), singleLine = true, label = { Text("Grup adı") })
                TvTextEditActions(groupDraft, onValueChange = { groupDraft = it.take(32) })
                OutlinedTextField(memberQuery, { memberQuery = it }, readOnly = !queryEditing, modifier = Modifier.fillMaxWidth().then(queryGate), singleLine = true, label = { Text("Uygulama ara") })
                TvTextEditActions(memberQuery, onValueChange = { memberQuery = it })
                Text(if (duplicate) "Bu ad zaten kullanılıyor." else "${selectedMembers.size} seçili • OK ile seç. Uygulama aynı türdeki eski grubundan taşınır.", color = homeMuted(LocalTheme.current), fontSize = 12.sp)
                LazyColumn(Modifier.weight(1f, fill = false), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    items(candidates, key = { it.pkg }) { app ->
                        val checked = app.pkg in selectedMembers
                        GlassButton((if (checked) "✓ " else "") + app.label, Icons.Rounded.Apps, Modifier.fillMaxWidth(), selected = checked) {
                            selectedMembers = if (checked) selectedMembers - app.pkg else selectedMembers + app.pkg
                        }
                    }
                }
            }
        }, confirmButton = {
            TextButton(enabled = name.isNotBlank() && !duplicate, onClick = {
                if (isLegacyGroup) {
                    if (name != oldName) store.renameAppGroup(oldName, name)
                    store.appGroups.filterValues { it == name }.keys.toList().filterNot { it in selectedMembers }.forEach { store.assignAppGroup(it, "") }
                    selectedMembers.forEach { store.assignAppGroup(it, name) }
                    tab = if (selectedMembers.isEmpty()) "Tümü" else "Grup:$name"
                } else {
                    if (editTab.isBlank()) store.createAppFolder(name)
                    else if (name != oldName) store.renameAppFolder(oldName, name)
                    store.appFolders.filterValues { it == name }.keys.toList().filterNot { it in selectedMembers }.forEach { store.assignAppFolder(it, "") }
                    selectedMembers.forEach { store.assignAppFolder(it, name) }
                    tab = "Klasör:$name"
                }
                appQuery = ""
                groupEditor = false
            }) { Text("Kaydet") }
        }, dismissButton = {
            Row {
                if (editTab.isNotBlank()) TextButton(onClick = { confirmDelete = true }) { Text("Sil") }
                TextButton(onClick = { groupEditor = false }) { Text("Vazgeç") }
            }
        })
    }
    if (confirmDelete) {
        HayalDialogFocusGuard("apps_group_delete_${editTab}")
        AlertDialog(onDismissRequest = { confirmDelete = false }, title = { Text("Grubu sil?") },
            text = { Text("Yalnızca grup kaldırılır. Cihazdaki uygulamalar silinmez.") },
            confirmButton = { TextButton(onClick = {
                val name = editTab.substringAfter(":")
                if (editTab.startsWith("Grup:")) store.appGroups.filterValues { it == name }.keys.toList().forEach { store.assignAppGroup(it, "") }
                else store.removeAppFolder(name)
                if (tab == editTab) tab = "Tümü"
                confirmDelete = false; groupEditor = false
            }) { Text("Sil") } },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Vazgeç") } })
    }
    }
}

// ───────────────────────── Son uygulamalar değiştiricisi ─────────────────────────
@Composable
fun RecentAppsPage(ui: UiCtx, onBack: () -> Unit) {
    androidx.activity.compose.BackHandler(onBack = onBack)
    val ctx=LocalContext.current
    val theme=LocalTheme.current
    val store=ui.store
    val advanced = AdvancedPrefs.get(ctx)
    val managementAllowed = RecentAppPolicy.canManage(advanced.profile == HayalProfile.MAIN, store.guestMode)
    fun managementNow() = RecentAppPolicy.canManage(advanced.profile == HayalProfile.MAIN, store.guestMode)
    val scope=rememberCoroutineScope()
    val lifecycle=androidx.lifecycle.compose.LocalLifecycleOwner.current
    var revision by remember { mutableIntStateOf(0) }
    var hidden by remember { mutableStateOf(setOf<String>()) }
    var stoppedPackages by remember { mutableStateOf<Set<String>?>(null) }
    var stoppedFlags by remember { mutableStateOf<Map<String,Boolean>>(emptyMap()) }
    var disabledApps by remember { mutableStateOf<List<TvApp>>(emptyList()) }
    val managedApps=(ui.apps+disabledApps).distinctBy{it.pkg}
    val packageKeys=managedApps.map{it.pkg}.distinct().sorted()
    var usage by remember { mutableStateOf<Map<String,Long>>(emptyMap()) }
    var access by remember { mutableStateOf(false) }
    var closeTarget by remember { mutableStateOf<TvApp?>(null) }
    var toolsTarget by remember { mutableStateOf<TvApp?>(null) }
    var restartTarget by remember { mutableStateOf<TvApp?>(null) }
    var exportTarget by remember { mutableStateOf<Pair<String,Boolean>?>(null) }
    var exporting by remember { mutableStateOf(false) }
    var preparedPackage by remember { mutableStateOf<HayalPreparedPackage?>(null) }
    var packageBusy by remember { mutableStateOf(false) }
    var packageStatus by remember { mutableStateOf("") }
    var bridgeHelp by remember { mutableStateOf(false) }
    var searchOpen by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    var sort by rememberSaveable { mutableStateOf(RecentAppPolicy.Sort.LAST_USED.name) }
    var toolsExpanded by rememberSaveable { mutableStateOf(false) }
    var operationBusy by remember { mutableStateOf(false) }
    var lastOperation by remember { mutableStateOf("") }
    var pendingManualTarget by remember { mutableStateOf<Pair<String,String>?>(null) }
    androidx.compose.runtime.DisposableEffect(Unit){onDispose{preparedPackage?.folder?.deleteRecursively()}}
    val packagePicker=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()){uri->
        if(uri!=null&&managementNow()&&!packageBusy){
            preparedPackage?.folder?.deleteRecursively();preparedPackage=null
            packageBusy=true;packageStatus="Paket okunuyor ve imzası doğrulanıyor…"
            scope.launch{
                try{preparedPackage=HayalPackageInstall.prepare(ctx,uri);packageStatus="Paket hazır."}
                catch(cancel:kotlinx.coroutines.CancellationException){throw cancel}
                catch(error:Exception){packageStatus=error.message?.take(180)?:"Paket okunamadı."}
                finally{packageBusy=false}
            }
        }
    }
    val apkExport=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/vnd.android.package-archive")){uri->
        val target=exportTarget;exportTarget=null
        if(uri!=null&&target!=null&&managementNow()){exporting=true;scope.launch{
            val result=runCatching{HayalAppTools.export(ctx,target.first,uri,false)}
            exporting=false;Toast.makeText(ctx,if(result.isSuccess)"APK dışa aktarıldı." else "APK dışa aktarılamadı.",Toast.LENGTH_LONG).show()
        }}
    }
    val splitsExport=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")){uri->
        val target=exportTarget;exportTarget=null
        if(uri!=null&&target!=null&&managementNow()){exporting=true;scope.launch{
            val result=runCatching{HayalAppTools.export(ctx,target.first,uri,true)}
            exporting=false;Toast.makeText(ctx,if(result.isSuccess)"İmzalı APK parçaları ZIP olarak dışa aktarıldı." else "Paket dışa aktarılamadı.",Toast.LENGTH_LONG).show()
        }}
    }
    LaunchedEffect(revision,managementAllowed){
        disabledApps=if(!managementAllowed)emptyList() else withContext(Dispatchers.IO){HayalAppTools.disabledLauncherApps(ctx)}
    }
    var grid by rememberSaveable { mutableStateOf(true) }
    var multiSelect by remember { mutableStateOf(false) }
    var selectedPackages by remember { mutableStateOf(setOf<String>()) }
    var usageDuration by remember { mutableStateOf<Map<String, Long>>(emptyMap()) }
    var protectedPackages by remember { mutableStateOf<Set<String>>(emptySet()) }
    val escapePrefs=remember(ctx){ctx.getSharedPreferences("hayalos_remote_escape",Context.MODE_PRIVATE)}
    var longBackHome by remember{mutableStateOf(escapePrefs.getBoolean("longBackHome",true))}
    androidx.compose.runtime.DisposableEffect(lifecycle){
        val observer=androidx.lifecycle.LifecycleEventObserver{_,event->if(event==androidx.lifecycle.Lifecycle.Event.ON_RESUME)revision++}
        lifecycle.lifecycle.addObserver(observer)
        onDispose{lifecycle.lifecycle.removeObserver(observer)}
    }
    LaunchedEffect(revision,managementAllowed){
        if(!managementAllowed){usage=emptyMap();usageDuration=emptyMap();access=false}
        else {
            val result=kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO){
                runCatching{
                    val ops=ctx.getSystemService(Context.APP_OPS_SERVICE) as android.app.AppOpsManager
                    val allowed=ops.checkOpNoThrow(android.app.AppOpsManager.OPSTR_GET_USAGE_STATS,android.os.Process.myUid(),ctx.packageName)==android.app.AppOpsManager.MODE_ALLOWED
                    val now=System.currentTimeMillis()
                    val rows=if(allowed)(ctx.getSystemService(Context.USAGE_STATS_SERVICE) as android.app.usage.UsageStatsManager).queryUsageStats(android.app.usage.UsageStatsManager.INTERVAL_DAILY,now-7L*86400000L,now).orEmpty() else emptyList()
                    val lastUsed = rows.groupBy{it.packageName}.mapValues{(_,items)->items.maxOf{it.lastTimeUsed}}
                    val totalFg = rows.groupBy{it.packageName}.mapValues{(_,items)->items.sumOf{it.totalTimeInForeground}}
                    Triple(allowed, lastUsed, totalFg)
                }.getOrDefault(Triple(false, emptyMap(), emptyMap()))
            }
            access=result.first;usage=result.second;usageDuration=result.third
        }
    }
    var runningPackages by remember { mutableStateOf<Set<String>>(emptySet()) }
    var privilegedPids by remember { mutableStateOf<Map<String,Set<Int>>?>(null) }
    var bridgeStats by remember { mutableStateOf(Stats()) }
    var bridgeReady by remember { mutableStateOf(HayalShizukuAccess.permissionGranted()) }
    var externalKeys by remember { mutableStateOf(HayalShizukuAccess.externalKeysEnabled(ctx)) }
    var freezeTarget by remember { mutableStateOf<Pair<TvApp,Boolean>?>(null) }
    var appStates by remember { mutableStateOf<Map<String,Boolean>>(emptyMap()) }
    var notifActivePackages by remember { mutableStateOf<Set<String>>(emptySet()) }
    var activeTab by rememberSaveable { mutableStateOf("running") }
    var closeAllDialog by remember { mutableStateOf(false) }
    var batchSnapshot by remember { mutableStateOf<List<String>>(emptyList()) }
    LaunchedEffect(managementAllowed) {
        if (!managementAllowed) {
            closeTarget=null;toolsTarget=null;restartTarget=null;freezeTarget=null;closeAllDialog=false
            multiSelect=false;selectedPackages=emptySet();batchSnapshot=emptyList();exportTarget=null;bridgeHelp=false
            pendingManualTarget=null;lastOperation="";preparedPackage?.folder?.deleteRecursively();preparedPackage=null
        }
    }

    LaunchedEffect(revision, managementAllowed, packageKeys) {
        if (!managementAllowed) {
            stoppedPackages = emptySet(); stoppedFlags = emptyMap()
            protectedPackages = emptySet()
            runningPackages = emptySet();privilegedPids=null;appStates=emptyMap()
            notifActivePackages = emptySet()
            return@LaunchedEffect
        }
        protectedPackages = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            packageKeys.filterTo(mutableSetOf()) { pkg -> isProtectedSystemApp(ctx, pkg) }
        }
        while (true) {
            val privileged = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { HayalShizukuAccess.runningPids(ctx) }
            bridgeReady=HayalShizukuAccess.permissionGranted()
            privilegedPids=privileged
            bridgeStats=withContext(Dispatchers.IO){readStats(ctx)}
            val res = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                val packages = packageKeys.mapNotNull { pkg -> runCatching {
                    val info = ctx.packageManager.getApplicationInfo(pkg, 0)
                    pkg to ((info.flags and android.content.pm.ApplicationInfo.FLAG_STOPPED != 0) to info.enabled)
                }.getOrNull() }.toMap()
                val running = privileged?.keys?.toMutableSet() ?: mutableSetOf<String>()
                if(privileged==null)runCatching {
                    val am = ctx.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
                    am?.runningAppProcesses?.forEach { p ->
                        p.pkgList?.forEach { running.add(it) }
                        // Process name alone is not package ownership evidence.
                    }
                }
                val notifPkgs = if (com.hayalos.launcher.service.HayalNotificationListener.connected) {
                    com.hayalos.launcher.service.HayalNotificationListener.items
                        .map { it.packageName }
                        .filterTo(mutableSetOf()) { it.isNotBlank() && it != ctx.packageName }
                } else emptySet()
                Triple(packages, running, notifPkgs)
            }
            stoppedFlags = res.first.mapValues { it.value.first }
            stoppedPackages = stoppedFlags.filterValues { it }.keys
            runningPackages = res.second
            notifActivePackages = res.third
            appStates = res.first.mapValues { it.value.second }
            kotlinx.coroutines.delay(if(privileged!=null)3500 else 1800)
        }
    }

    val allCandidateApps = if (!managementAllowed || stoppedPackages == null) emptyList() else managedApps.filter {
        it.pkg != ctx.packageName && it.pkg !in hidden
    }
    val evidenceMap = allCandidateApps.associate { app ->
        app.pkg to classifyAppRuntimeEvidence(
            isProtected = app.pkg in protectedPackages || app.pkg == ctx.packageName,
            inRunningProcesses = app.pkg in runningPackages,
            hasActiveNotificationOrMedia = app.pkg in notifActivePackages,
            isFlagStopped = stoppedFlags[app.pkg], isEnabled = appStates[app.pkg]
        )
    }

    // Only real process evidence, never notifications, belongs in the process list.
    fun lastUsed(pkg: String) = maxOf(store.last[pkg] ?: 0L, usage[pkg] ?: 0L)
    val runningApps = allCandidateApps.filter {
        it.pkg !in stoppedPackages.orEmpty() && evidenceMap[it.pkg] == AppRuntimeEvidence.PROCESS_ACTIVE
    }.sortedByDescending { lastUsed(it.pkg) }
    val notificationApps = allCandidateApps.filter { it.pkg in notifActivePackages && evidenceMap[it.pkg] != AppRuntimeEvidence.STOPPED && evidenceMap[it.pkg] != AppRuntimeEvidence.DISABLED }
    val stoppedApps = allCandidateApps.filter { it.pkg in stoppedPackages.orEmpty() || appStates[it.pkg] == false }
    val unknownApps = allCandidateApps.filter { evidenceMap[it.pkg] in setOf(AppRuntimeEvidence.NOT_STOPPED_UNCONFIRMED, AppRuntimeEvidence.UNKNOWN) }
    val recentApps = allCandidateApps.filter { lastUsed(it.pkg) > 0L }.sortedByDescending { lastUsed(it.pkg) }
    val tabApps = when (activeTab) {
        "running" -> runningApps
        "notification" -> notificationApps
        "stopped" -> stoppedApps
        "unknown" -> unknownApps
        "all" -> allCandidateApps
        else -> recentApps
    }
    val filteredApps = tabApps.filter { RecentAppPolicy.matches(it.label, it.pkg, query) }
    val displayList = when (sort) {
        RecentAppPolicy.Sort.NAME.name -> filteredApps.sortedBy { it.label.lowercase(TrLocale) }
        RecentAppPolicy.Sort.USAGE.name -> filteredApps.sortedWith(compareByDescending<TvApp> { usageDuration[it.pkg] ?: 0L }.thenBy { it.label.lowercase(TrLocale) })
        else -> filteredApps.sortedWith(compareByDescending<TvApp> { lastUsed(it.pkg) }.thenBy { it.label.lowercase(TrLocale) })
    }
    val visibleProcessIds = runningApps.filter { RecentAppPolicy.matches(it.label, it.pkg, query) }.map { it.pkg }
    val eligibleBatch = RecentAppPolicy.batchTargets(visibleProcessIds, evidenceMap)
    val unconfirmedCount = unknownApps.size
    LaunchedEffect(displayList, evidenceMap) {
        selectedPackages = selectedPackages.intersect(displayList.map { it.pkg }.toSet()).intersect(eligibleBatch.toSet())
    }
    LaunchedEffect(stoppedFlags, pendingManualTarget) {
        pendingManualTarget?.let { (pkg, label) ->
            if (stoppedFlags[pkg] == true) {
                lastOperation = "$label • Android durdurulduğunu doğruladı."
                pendingManualTarget = null
            }
        }
    }

    val date = remember { SimpleDateFormat("dd MMM • HH:mm", TrLocale) }

    fun openPermissionSettings(accessibility: Boolean) {
        if (!managementNow()) return
        val action = if (accessibility) Settings.ACTION_ACCESSIBILITY_SETTINGS else Settings.ACTION_USAGE_ACCESS_SETTINGS
        val help = if (accessibility) "Android Ayarları > Erişilebilirlik > HayalOS hizmetini etkinleştir." else "Android Ayarları > Uygulamalar > Özel uygulama erişimi > Kullanım erişimi > HayalOS."
        val opened = openSystemSettingsSafe(
            ctx,
            primaryAction = action,
            extraActions = if (accessibility) listOf("com.amazon.device.settings.action.ACCESSIBILITY_SETTINGS") else emptyList(),
            helpOnFailure = "Bu cihaz izin ekranını sunmuyor. " + help
        )
        if (opened) Toast.makeText(ctx, help, Toast.LENGTH_LONG).show()
    }

    fun systemRecents() {
        if (!managementNow()) return
        if (com.hayalos.launcher.service.HayalRemoteAccessibilityService.connected) {
            ctx.sendBroadcast(Intent(com.hayalos.launcher.service.HayalRemoteAccessibilityService.ACTION_OPEN_RECENTS).setPackage(ctx.packageName))
        } else {
            Toast.makeText(ctx, "Gerçek pencere listesi için HayalOS erişilebilirlik hizmetini etkinleştir.", Toast.LENGTH_LONG).show()
            openPermissionSettings(true)
        }
    }

    fun openAppInfo(pkg: String): Boolean {
        if (!managementNow()) return false
        val opened = safeStartIntentCandidates(
            ctx,
            listOf(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, android.net.Uri.parse("package:$pkg")))
        )
        if (!opened) Toast.makeText(ctx, "Uygulama ayarları açılamadı.", Toast.LENGTH_SHORT).show()
        return opened
    }

    fun mayStop(app: TvApp): Boolean = managementNow() && !operationBusy &&
        RecentAppPolicy.canStopSingle(evidenceMap[app.pkg] ?: AppRuntimeEvidence.UNKNOWN) &&
        !isProtectedSystemApp(ctx,app.pkg)

    fun appDetails(app: TvApp) {
        if (!mayStop(app)) {
            lastOperation = "Uygulama korumalı, devre dışı, durdurulmuş veya durumu doğrulanamıyor."
            return
        }
        if (HayalShizukuAccess.permissionGranted()) {
            operationBusy = true
            lastOperation = "${app.label} • Durdurma doğrulanıyor…"
            scope.launch {
                try {
                    val stopped = withContext(Dispatchers.IO) { HayalShizukuAccess.forceStop(ctx, app.pkg) }
                    lastOperation = if (stopped) "${app.label} • Shizuku ile durduruldu ve doğrulandı."
                        else "${app.label} • Durdurma doğrulanamadı; Android uygulama bilgilerini elle açabilirsin."
                } finally { operationBusy = false; revision++ }
            }
        } else if (openAppInfo(app.pkg)) {
            pendingManualTarget = app.pkg to app.label
            lastOperation = "${app.label} • Android ayarları açıldı. Zorla durdur ve onayla; sonuç dönünce kontrol edilir."
        }
    }

    CompositionLocalProvider(LocalFocusSection provides "recent") {
        Column(Modifier.fillMaxSize().background(homeBackgroundBrush(theme)).padding(horizontal = 18.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            PageHeader("Açık pencereler ve uygulamalar", if (!managementAllowed) "Kişisel geçmiş ve yönetim korumalı" else "${runningApps.size} süreç görüldü • ${recentApps.size} son kullanım", onBack)

            if (managementAllowed) {
                val tabs = listOf(
                    Triple("running", "Süreçler (${runningApps.size})", Icons.Rounded.Dashboard),
                    Triple("recent", "Son kullanım (${recentApps.size})", Icons.Rounded.Apps),
                    Triple("notification", "Bildirim (${notificationApps.size})", Icons.Rounded.Notifications),
                    Triple("stopped", "Durdurulan (${stoppedApps.size})", Icons.Rounded.Stop),
                    Triple("unknown", "Belirsiz (${unknownApps.size})", Icons.Rounded.Info),
                    Triple("all", "Tümü (${allCandidateApps.size})", Icons.Rounded.Apps)
                )
                LazyRow(Modifier.fillMaxWidth().focusGroup().testTag("recent-tabs"), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(tabs, key = { it.first }) { (id, label, icon) ->
                        GlassButton(label, icon, Modifier.heightIn(min=44.dp), selected = activeTab == id, focusKey = "tab_$id", enabled = !operationBusy) { activeTab = id }
                    }
                }
                LazyRow(Modifier.fillMaxWidth().focusGroup(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item { GlassButton("Sistem pencereleri", Icons.Rounded.Dashboard, enabled = !operationBusy) { systemRecents() } }
                    item { GlassButton("Ara", Icons.Rounded.Search, selected = searchOpen, enabled = !operationBusy) { searchOpen = !searchOpen;if(searchOpen)toolsExpanded=false else query="" } }
                    item { GlassButton("Sırala • "+(RecentAppPolicy.Sort.entries.firstOrNull { it.name==sort }?:RecentAppPolicy.Sort.LAST_USED).label, Icons.Rounded.SwapVert, enabled = !operationBusy) {
                        val index=RecentAppPolicy.Sort.entries.indexOfFirst { it.name==sort }.coerceAtLeast(0)
                        sort=RecentAppPolicy.Sort.entries[(index+1)%RecentAppPolicy.Sort.entries.size].name
                    } }
                    item { GlassButton(if (grid) "Liste" else "Izgara", Icons.Rounded.Apps, enabled = !operationBusy) { grid = !grid } }
                    item { GlassButton(if(multiSelect)"Seçimi bitir" else "Çoklu seç",Icons.Rounded.Check,selected=multiSelect,enabled=!operationBusy&&eligibleBatch.isNotEmpty()) { multiSelect=!multiSelect;if(!multiSelect)selectedPackages=emptySet() } }
                    item { GlassButton(if(selectedPackages.isEmpty())"Süreçleri durdur (${eligibleBatch.size})" else "Seçileni durdur (${selectedPackages.size})", Icons.Rounded.Stop,
                        enabled = eligibleBatch.isNotEmpty()&&!operationBusy) {
                        batchSnapshot = RecentAppPolicy.batchTargets(visibleProcessIds,evidenceMap,selectedPackages)
                        closeAllDialog = true
                    } }
                    item { GlassButton("Yenile", Icons.Rounded.Refresh, enabled = !operationBusy) { hidden=emptySet();revision++ } }
                    item { GlassButton("Araçlar", Icons.Rounded.Settings, selected = toolsExpanded, enabled = !operationBusy) { toolsExpanded=!toolsExpanded;if(toolsExpanded)searchOpen=false } }
                }
                if (searchOpen) {
                    val (editing,gate) = rememberTvKeyboardGate()
                    OutlinedTextField(query,{ query=it.take(100) },readOnly=!editing,singleLine=true,modifier=Modifier.fillMaxWidth().then(gate).testTag("recent-search"),
                        leadingIcon={Icon(Icons.Rounded.Search,null)},placeholder={Text("Uygulama adı veya paket adı")})
                    TvTextEditActions(query,onValueChange={ query=it.take(100) })
                }
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(hayalSurfaceBrush(theme))
                    .border(1.dp,hayalOutline(theme),RoundedCornerShape(10.dp)).padding(horizontal=8.dp,vertical=5.dp),verticalArrangement=Arrangement.spacedBy(2.dp)) {
                    Text("${if(privilegedPids!=null)"Shizuku UID doğrulamalı süreç görünümü" else "Sınırlı Android süreç görünümü"} • ${if(access)"Kullanım erişimi açık" else "Kullanım erişimi kapalı"}",color=homeInk(theme),fontSize=11.sp,fontWeight=FontWeight.SemiBold)
                    Text("RAM %"+bridgeStats.ramPct+" • "+bridgeStats.ramText+" | "+bridgeStats.storageText+" | "+bridgeStats.net,color=homeMuted(theme),fontSize=10.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
                    if(lastOperation.isNotBlank()) Text(lastOperation,color=homeInk(theme),fontSize=11.sp,maxLines=3,overflow=TextOverflow.Ellipsis)
                }
            }
            if (managementAllowed && toolsExpanded) {
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp)){
                    GlassButton(if(bridgeReady)"Sistem köprüsü bağlı" else "Shizuku yetkilendir",Icons.Rounded.Security,Modifier.weight(1f)){
                        if(!bridgeReady){
                            if(!HayalShizukuAccess.requestPermission()){
                                val launch=ctx.packageManager.getLaunchIntentForPackage("moe.shizuku.privileged.api")
                                if(launch!=null)runCatching{ctx.startActivity(launch)} else Toast.makeText(ctx,"Shizuku kurulu değil. Kur ve servisi başlat; sonra izin ver.",Toast.LENGTH_LONG).show()
                            }
                        }
                        revision++
                    }
                    GlassButton(if(externalKeys)"Harici tuşlar açık" else "Harici tuşlar kapalı",Icons.Rounded.Settings,Modifier.weight(1f)){
                        if(bridgeReady||externalKeys){externalKeys=!externalKeys;HayalShizukuAccess.setExternalKeysEnabled(ctx,externalKeys)}
                        else Toast.makeText(ctx,"Önce Shizuku izni ver.",Toast.LENGTH_SHORT).show()
                    }
                }
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp)){
                    GlassButton(if(packageBusy)"Paket hazırlanıyor…" else "APK / APK arşivi yükle",Icons.Rounded.Add,Modifier.weight(1f)){
                        if(!packageBusy){
                            if(!ctx.packageManager.canRequestPackageInstalls())openSystemSettingsSafe(ctx,primaryAction=Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,packageUri=true,helpOnFailure="HayalOS için bilinmeyen kaynak yükleme iznini aç.")
                            else runCatching{packagePicker.launch(arrayOf("*/*"))}.onFailure{packageStatus="Dosya seçici açılamadı."}
                        }
                    }
                    GlassButton("Yetkilendirme rehberi",Icons.Rounded.Info,Modifier.weight(1f)){bridgeHelp=true}
                }
                if(packageStatus.isNotBlank())Text(packageStatus,color=homeMuted(theme),fontSize=11.sp)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    GlassButton("Kullanım erişimi", Icons.Rounded.Info, Modifier.weight(1f)) { openPermissionSettings(false) }
                    GlassButton("Pencere erişimi", Icons.Rounded.Security, Modifier.weight(1f)) { openPermissionSettings(true) }
                }
                Text("Yalnız izinli Shizuku ile otomatik toplu durdurma. Sistem pencereleri Android'e aittir; süreç ve bildirim listeleri açık pencere kanıtı değildir.",color=homeMuted(theme),fontSize=10.sp)
            }
            if (managementAllowed) Text("Bir uygulamayı son kullanılanlarda görmek çalıştığı anlamına gelmez. $unconfirmedCount belirsiz kayıt • ${displayList.size} görünür sonuç.",color=homeMuted(theme),fontSize=10.sp,maxLines=2,overflow=TextOverflow.Ellipsis)

            if (displayList.isEmpty()) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            when {
                                !managementAllowed -> "Çocuk ve misafir profilinde geçmiş ve yönetim gizlidir. Ana kullanıcıya geçerek açabilirsin."
                                stoppedPackages == null -> "Uygulama durumları kontrol ediliyor…"
                                query.isNotBlank() -> "Aramana uygun uygulama bulunamadı."
                                activeTab == "running" -> "Görülebilen süreç bulunamadı. Bu, diğer uygulamaların kapalı olduğunun kanıtı değildir."
                                else -> "Bu kategoride gösterilecek uygulama yok."
                            },
                            color = homeMuted(theme)
                        )
                        if (managementAllowed && stoppedPackages != null && activeTab == "running" && recentApps.isNotEmpty()) {
                            GlassButton("Son Kullanılanları Göster (${recentApps.size})", Icons.Rounded.Apps) { activeTab = "recent" }
                        }
                    }
                }
            } else BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                val columns = if (!grid || maxWidth < 420.dp) 1 else if (maxWidth >= 900.dp) 4 else if (maxWidth >= 620.dp) 3 else 2
                val recentGridState = rememberHayalLazyGridState("recent_grid_${grid}_$activeTab", displayList.size, displayList.map { it.pkg })
                LazyVerticalGrid(GridCells.Fixed(columns), state = recentGridState, modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(4.dp)) {
                    items(displayList.size, key = { displayList[it].pkg }) { idx ->
                        val app = displayList[idx]
                        val evidence = evidenceMap[app.pkg] ?: AppRuntimeEvidence.UNKNOWN
                        val isProtected = evidence == AppRuntimeEvidence.PROTECTED
                        val isConfirmedActive = evidence == AppRuntimeEvidence.PROCESS_ACTIVE
                        val stopAvailable = RecentAppPolicy.canStopSingle(evidence) && !operationBusy
                        val lastTs = maxOf(store.last[app.pkg] ?: 0L, usage[app.pkg] ?: 0L)
                        val durationMs = usageDuration[app.pkg] ?: 0L
                        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(hayalSurfaceBrush(theme)).border(1.dp, hayalOutline(theme), RoundedCornerShape(12.dp)).padding(7.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            FocusBox(Modifier.fillMaxWidth().height(if (grid) 86.dp else 62.dp), RoundedCornerShape(8.dp), bareSurface = true, scaleOnFocus = false, focusKey = "recent_app", contentId = app.pkg, focusIndex = idx, onLongClick = { if(managementNow()&&!operationBusy) toolsTarget=app }, onClick = {
                                if(!managementNow()||operationBusy)return@FocusBox
                                if(multiSelect){if(isConfirmedActive)selectedPackages=if(app.pkg in selectedPackages)selectedPackages-app.pkg else selectedPackages+app.pkg}else if(appStates[app.pkg]!=false)ui.open(app)
                            }) {
                                Row(Modifier.fillMaxSize().padding(6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Image(app.icon, app.label, Modifier.size(44.dp))
                                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text((if(app.pkg in selectedPackages)"✓ " else "")+app.label, color = homeInk(theme), fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                        privilegedPids?.get(app.pkg)?.takeIf{it.isNotEmpty()}?.let{Text("PID: "+it.sorted().take(4).joinToString(),color=homeMuted(theme),fontSize=9.sp,maxLines=1)}
                                        if(appStates[app.pkg]==false)Text("Donduruldu / devre dışı",color=homeMuted(theme),fontSize=9.sp)
                                        Text(
                                            when {
                                                isProtected -> evidence.label
                                                isConfirmedActive -> evidence.label
                                                lastTs > 0L -> "Son kullanım: ${date.format(Date(lastTs))} • ${evidence.label}"
                                                else -> evidence.label
                                            },
                                            color = if (isConfirmedActive) LocalTheme.current.hues.a else homeMuted(theme), fontSize = 10.sp, maxLines = 2, overflow = TextOverflow.Ellipsis
                                        )
                                        if (durationMs > 0L) {
                                            Text("7 gün: ${formatUsageDurationTurkish(durationMs)}", color = homeMuted(theme), fontSize = 9.sp, maxLines = 1)
                                        }
                                    }
                                }
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                GlassButton("Aç", Icons.Rounded.PlayArrow, Modifier.weight(1f), focusKey = "recent_open", contentId = "${app.pkg}_open", focusIndex = idx, enabled=appStates[app.pkg]!=false&&!operationBusy) { if(managementNow())ui.open(app) }
                                GlassButton("Bilgi", Icons.Rounded.Info, Modifier.weight(0.9f), focusKey = "recent_info", contentId = "${app.pkg}_info", focusIndex = idx, enabled=!operationBusy) { if(managementNow())toolsTarget=app }
                                if (stopAvailable) GlassButton(if(bridgeReady)"Durdur" else "Durdurma ayarı", Icons.Rounded.Stop, Modifier.weight(1f), focusKey = "recent_close", contentId = "${app.pkg}_close", focusIndex = idx) { if(managementNow())closeTarget = app }
                                if(!isProtected&&bridgeReady&&appStates[app.pkg]!=null&&!operationBusy)GlassButton(if(appStates[app.pkg]==false)"Etkinleştir" else "Dondur",Icons.Rounded.Settings,Modifier.weight(1f)){freezeTarget=app to (appStates[app.pkg]==false)}
                            }
                        }
                    }
                }
            }
        }
        closeTarget?.let { app ->
            HayalDialogFocusGuard("recent_close_${app.pkg}")
            AlertDialog(
                onDismissRequest = { closeTarget = null },
                title = { Text(app.label) },
                text = { Text(if(bridgeReady)"Zorla durdurma kaydedilmemiş verileri kaybettirebilir. Shizuku ile işlem yapılıp Android durumu doğrulanacak." else "Otomatik durdurma yetkisi yok. Android Uygulama Bilgileri açılır; Zorla Durdur tuşunu ve sistem onayını sen kullanırsın.") },
                confirmButton = {
                    TextButton(onClick = {
                        val target = app
                        closeTarget = null
                        appDetails(target)
                        revision++
                    }) { Text(if(bridgeReady)"Onayla ve durdur" else "Android ayarını aç") }
                },
                dismissButton = {
                    Row {
                        TextButton(onClick = { hidden = hidden + app.pkg; closeTarget = null }) { Text("Listeden gizle") }
                        TextButton(onClick = { closeTarget = null }) { Text("Vazgeç") }
                    }
                }
            )
        }
        if(bridgeHelp && managementAllowed)AlertDialog(onDismissRequest={bridgeHelp=false},title={Text("Sistem köprüsü • yetkilendirme")},text={
            Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(8.dp)){
                Text(HayalBridgeGuide.deviceInstructions())
                Text("1. Shizuku uygulamasını güvenilir kaynaktan kur. 2. Cihazında desteklenen yöntemle servisi başlat. 3. HayalOS için kullanıcı iznini ver. 4. Harici tuşları yalnızca kullanacaksan aç.")
                Text("Root gerekmez. ADB ayarının açık olması tek başına HayalOS'a shell yetkisi vermez. Bağımsız ADB istemcisi henüz yok.",fontSize=12.sp)
                TextButton(onClick={openSystemSettingsSafe(ctx,primaryAction=Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS,helpOnFailure="Geliştirici seçeneklerini cihaz ayarlarından aç.")}){Text("Geliştirici seçenekleri")}
                TextButton(onClick={if(!HayalShizukuAccess.requestPermission()){if(!launchPkg(ctx,"moe.shizuku.privileged.api"))Toast.makeText(ctx,"Önce Shizuku kur ve servisi başlat.",Toast.LENGTH_LONG).show()};revision++}){Text("Shizuku aç / izin ver")}
            }
        },confirmButton={TextButton(onClick={bridgeHelp=false}){Text("Tamam")}})
        preparedPackage?.takeIf { managementAllowed }?.let{pkg->
            AlertDialog(onDismissRequest={preparedPackage=null;pkg.folder.deleteRecursively()},title={Text("Paket kurulumu")},text={
                Column(verticalArrangement=Arrangement.spacedBy(4.dp)){
                    Text(pkg.label);Text(pkg.packageName);Text("Sürüm: "+pkg.version+" • "+pkg.apks.size+" APK")
                    Text("İmzalar doğrulandı. Android paket, sürüm ve cihaz uyumluluğunu ayrıca denetleyecek. Yalnız güvendiğin kaynaktan gelen uygulamayı kur.")
                }
            },confirmButton={TextButton(onClick={
                if(!managementNow())return@TextButton
                preparedPackage=null;packageBusy=true;packageStatus="Android kurulum onayı hazırlanıyor…"
                scope.launch{
                    try{HayalPackageInstall.install(ctx,pkg);packageStatus="Paket Android yükleyicisine gönderildi; sonuç sistem onayına bağlı."}
                    catch(cancel:kotlinx.coroutines.CancellationException){throw cancel}
                    catch(error:Exception){packageStatus=error.message?.take(180)?:"Kurulum başlatılamadı.";pkg.folder.deleteRecursively()}
                    finally{packageBusy=false}
                }
            }){Text("Kurulumu başlat")}},dismissButton={TextButton(onClick={preparedPackage=null;pkg.folder.deleteRecursively()}){Text("Vazgeç")}})
        }
        toolsTarget?.takeIf { managementAllowed }?.let{app->
            HayalDialogFocusGuard("recent_tools_"+app.pkg)
            val packageInfo=remember(app.pkg,revision){runCatching{ctx.packageManager.getPackageInfo(app.pkg,0)}.getOrNull()}
            val files=remember(app.pkg,revision){runCatching{HayalAppTools.apkFiles(ctx,app.pkg)}.getOrDefault(emptyList())}
            AlertDialog(onDismissRequest={toolsTarget=null},title={Text(app.label)},text={
                Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(5.dp)){
                    Text(app.pkg,maxLines=2,overflow=TextOverflow.Ellipsis)
                    Text("Sürüm: "+packageInfo?.versionName.orEmpty())
                    Text("APK boyutu: "+android.text.format.Formatter.formatFileSize(ctx,files.sumOf{it.length()}))
                    Text("Uygulama bilgileri ekranından izinleri, önbelleği ve depolamayı Android'in izin verdiği ölçüde yönetebilirsin.",fontSize=12.sp)
                    TextButton(onClick={toolsTarget=null;openAppInfo(app.pkg)}){Text("İzinler / depolama / önbellek")}
                    if(bridgeReady&&RecentAppPolicy.canStopSingle(evidenceMap[app.pkg]?:AppRuntimeEvidence.UNKNOWN)&&!operationBusy)TextButton(onClick={toolsTarget=null;restartTarget=app}){Text("Uygulamayı yeniden başlat")}
                    TextButton(enabled=files.isNotEmpty()&&!exporting,onClick={
                        val split=files.size>1;exportTarget=app.pkg to split;toolsTarget=null
                        runCatching{if(split)splitsExport.launch(app.pkg+".zip")else apkExport.launch(app.pkg+".apk")}.onFailure{exportTarget=null;Toast.makeText(ctx,"Dosya seçici açılamadı.",Toast.LENGTH_SHORT).show()}
                    }){Text(if(files.size>1)"APK parçalarını dışa aktar (ZIP)" else "APK dışa aktar")}
                    if(app.pkg !in protectedPackages&&!app.system)TextButton(onClick={
                        toolsTarget=null
                        runCatching{ctx.startActivity(Intent(Intent.ACTION_DELETE,android.net.Uri.parse("package:"+app.pkg)))}.onFailure{openAppInfo(app.pkg)}
                    }){Text("Android ile kaldır")}
                }
            },confirmButton={TextButton(onClick={toolsTarget=null}){Text("Kapat")}})
        }
        restartTarget?.takeIf { managementAllowed }?.let{app->
            AlertDialog(onDismissRequest={restartTarget=null},title={Text("Yeniden başlat")},text={Text(app.label+" önce zorla durdurulacak, ardından yeniden açılacak. Kaydedilmemiş veriler kaybolabilir.")},
                confirmButton={TextButton(onClick={restartTarget=null;if(!mayStop(app)||!HayalShizukuAccess.permissionGranted())return@TextButton;operationBusy=true;scope.launch{
                    try {
                        val stopped=withContext(Dispatchers.IO){HayalShizukuAccess.forceStop(ctx,app.pkg)}
                        if(stopped && managementNow()){if(!launchPkg(ctx,app.pkg))Toast.makeText(ctx,"Durduruldu ancak uygulama yeniden açılamadı.",Toast.LENGTH_LONG).show()}
                        else Toast.makeText(ctx,"Durdurma doğrulanmadı veya profil değişti; yeniden başlatılmadı.",Toast.LENGTH_LONG).show()
                    } finally {operationBusy=false;revision++}
                }}){Text("Yeniden başlat")}},dismissButton={TextButton(onClick={restartTarget=null}){Text("Vazgeç")}})
        }
        freezeTarget?.takeIf { managementAllowed }?.let{(app,enable)->
            AlertDialog(onDismissRequest={freezeTarget=null},title={Text(if(enable)"Uygulamayı etkinleştir" else "Uygulamayı dondur")},text={Text(app.label+" • "+(if(enable)"Uygulama tekrar açılabilir." else "Uygulama devre dışı kalır; veri silinmez. Tümü sekmesinden tekrar etkinleştirilebilir."))},confirmButton={TextButton(onClick={freezeTarget=null;if(!managementNow()||operationBusy||isProtectedSystemApp(ctx,app.pkg)||!HayalShizukuAccess.permissionGranted())return@TextButton;operationBusy=true;scope.launch{val ok=kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO){HayalShizukuAccess.setPackageEnabled(ctx,app.pkg,enable)};Toast.makeText(ctx,if(ok)"İşlem doğrulandı." else "İşlem başarısız veya sistem tarafından engellendi.",Toast.LENGTH_LONG).show();operationBusy=false;revision++}}){Text("Onayla")}},dismissButton={TextButton(onClick={freezeTarget=null}){Text("Vazgeç")}})
        }
        if (closeAllDialog && managementAllowed) {
            val ids = RecentAppPolicy.batchTargets(batchSnapshot,evidenceMap)
            val closable = ids.mapNotNull { pkg -> allCandidateApps.firstOrNull { it.pkg==pkg } }
            val shizukuReady = HayalShizukuAccess.permissionGranted()
            HayalDialogFocusGuard("close_all_dialog")
            AlertDialog(
                onDismissRequest = { closeAllDialog=false;batchSnapshot=emptyList() },
                title = { Text("Doğrulanmış süreçleri durdur") },
                text = {
                    Column(Modifier.heightIn(max=360.dp).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(6.dp)) {
                        Text(when {
                            closable.isEmpty() -> "Durdurulabilecek süreç kalmadı."
                            shizukuReady -> "${closable.size} uygulama için zorla durdurma onayı. Kaydedilmemiş veriler kaybolabilir; korumalı hedefler işlem sırasında tekrar denetlenir."
                            else -> "Otomatik toplu durdurma yalnız yetkili Shizuku ile yapılır. İstersen ilk hedefin Android ayarını açıp sistemden elle durdur."
                        })
                        closable.forEach { Text("• "+it.label,fontSize=12.sp) }
                    }
                },
                confirmButton = { TextButton(enabled=closable.isNotEmpty()&&!operationBusy,onClick={
                    closeAllDialog=false;batchSnapshot=emptyList()
                    if(!managementNow())return@TextButton
                    val targets=closable.filter { !isProtectedSystemApp(ctx,it.pkg) && evidenceMap[it.pkg]==AppRuntimeEvidence.PROCESS_ACTIVE }
                    if(targets.isEmpty()){lastOperation="Durdurulabilecek süreç kalmadı.";return@TextButton}
                    if(shizukuReady&&HayalShizukuAccess.permissionGranted()) {
                        operationBusy=true
                        lastOperation="${targets.size} uygulama için durum doğrulanıyor…"
                        scope.launch {
                            try {
                                val results=withContext(Dispatchers.IO){HayalShizukuAccess.forceStopBatch(ctx,targets.map{it.pkg})}
                                val stopped=results.values.count{it}
                                lastOperation="$stopped/${targets.size} durduruldu ve doğrulandı • ${targets.size-stopped} doğrulanmadı."
                                selectedPackages=emptySet()
                            } finally {operationBusy=false;revision++}
                        }
                    } else {
                        val first=targets.first()
                        if(openAppInfo(first.pkg)){pendingManualTarget=first.pkg to first.label;lastOperation="${first.label} • Android ayarını açtın; elle durdur. Toplu işlem yapılmadı."}
                    }
                }) { Text(if(shizukuReady)"Onayla ve sırayla durdur" else "İlkini Android'de aç") } },
                dismissButton = { TextButton(onClick={closeAllDialog=false;batchSnapshot=emptyList()}) { Text("Vazgeç") } }
            )
        }
    }
}

// ───────────────────────── Arama ─────────────────────────
@Composable
fun SearchPage(ui: UiCtx, apps: List<TvApp>, onBack: () -> Unit) {
    val h = LocalTheme.current.hues
    var q by rememberSaveable { mutableStateOf("") }
    val (inputEnabled, keyboardGate) = rememberTvKeyboardGate()
    val normalizedQuery = q.trim()
    val results = remember(apps, normalizedQuery) {
        if (normalizedQuery.isBlank()) apps.distinctBy { it.pkg }
        else apps.distinctBy { it.pkg }
            .filter { it.label.contains(normalizedQuery, ignoreCase = true) }
            .sortedWith(compareBy<TvApp> { if (it.label.startsWith(normalizedQuery, ignoreCase = true)) 0 else 1 }.thenBy { it.label.lowercase(TrLocale) })
    }
    Column(Modifier.fillMaxSize().padding(horizontal = 30.dp, vertical = 18.dp)) {
        PageHeader("Ara", "Uygulama adını yaz", onBack)
        OutlinedTextField(
            value = q, onValueChange = { q = it }, singleLine = true,
            readOnly = !inputEnabled,
            modifier = Modifier.fillMaxWidth(0.6f).then(keyboardGate),
            placeholder = { Text("Uygulama ara…") },
            leadingIcon = { Icon(Icons.Rounded.Search, null) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = homeInk(LocalTheme.current), unfocusedTextColor = homeInk(LocalTheme.current),
                focusedBorderColor = h.a, unfocusedBorderColor = hayalOutline(LocalTheme.current), cursorColor = h.a,
                focusedPlaceholderColor = homeMuted(LocalTheme.current), unfocusedPlaceholderColor = homeMuted(LocalTheme.current),
                focusedLeadingIconColor = h.a, unfocusedLeadingIconColor = homeMuted(LocalTheme.current)
            )
        )
        TvTextEditActions(q, onValueChange = { q = it })
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(0.6f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text(if (normalizedQuery.isBlank()) "${results.size} uygulama" else "${results.size} sonuç", color = homeMuted(LocalTheme.current), fontSize = 10.sp)
            if (q.isNotEmpty()) GlassButton("Temizle", Icons.Rounded.Delete) { q = "" }
        }
        Spacer(Modifier.height(6.dp))
        if (results.isEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("“$normalizedQuery” için sonuç bulunamadı.", color = homeMuted(LocalTheme.current), fontSize = 12.sp)
                Text("Uygulama adının bir bölümünü deneyebilirsin.", color = homeMuted(LocalTheme.current), fontSize = 10.sp)
            }
        } else LazyVerticalGrid(
            columns = GridCells.Adaptive(120.dp), modifier = Modifier, horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(5.dp)
        ) {
            items(results, key = { it.pkg }) { app ->
                val appearanceContext = LocalContext.current
                val appearanceTheme = LocalTheme.current
                val appAppearance = ThemeElementAppearancePrefs.get(
                    appearanceContext, appearanceTheme.id, "app.${app.pkg}", defaultRadius = 4
                )
                val appCustomized = ThemeElementAppearancePrefs.isCustomized(
                    appearanceContext, appearanceTheme.id, "app.${app.pkg}"
                )
                val appShape = if (appCustomized) RoundedCornerShape((appAppearance.radius.coerceIn(0, 5) * 4).dp)
                    else appearanceTheme.shape(-6.dp)
                val appScale = if (appCustomized) themeElementSizeScale(appAppearance).then(themeElementMotion(appAppearance)) else Modifier
                FocusBox(Modifier.fillMaxWidth().aspectRatio(1.05f).then(appScale), appShape,
                    onLongClick = { ui.sheet(app) }, onClick = { ui.open(app) }) { focused ->
                    Column(Modifier.fillMaxSize().clip(appShape)
                        .background(if (appCustomized) themeElementBackgroundBrush(appAppearance, Color(appAppearance.background), appearanceTheme.hues.a)
                            else if (focused) SolidColor(appearanceTheme.hues.a.copy(alpha = .12f)) else SolidColor(Color.Transparent))
                        .border(if (appCustomized) (1 + appAppearance.glow.coerceIn(0, 3) * .5f).dp else 0.dp,
                            if (appCustomized) Color(appAppearance.border) else Color.Transparent, appShape)
                        .padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Image(app.icon, null, Modifier.size(50.dp))
                        Spacer(Modifier.height(6.dp))
                        Text(app.label, color = if (appCustomized) Color(appAppearance.foreground) else if (focused) Ink.text else Ink.muted,
                            fontFamily = if (appCustomized) themeElementFontFamily(appAppearance) else androidx.compose.ui.text.font.FontFamily.Default,
                            fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

// ───────────────────────── Bildirimler ─────────────────────────
@Composable
fun NotifPage(ui: UiCtx, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val theme = LocalTheme.current
    val h = theme.hues
    var list by remember { mutableStateOf(HayalNotificationListener.items.toList().distinctBy { it.key }.sortedByDescending { it.time }) }
    var listenerConnected by remember { mutableStateOf(HayalNotificationListener.connected) }
    var listenerAllowed by remember { mutableStateOf(HayalNotificationListener.accessAllowed(ctx)) }
    var selectedPkg by remember { mutableStateOf<String?>(null) }
    var stateVersion by remember { mutableStateOf(0) }
    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    var appNotificationsAllowed by remember {
        mutableStateOf(Build.VERSION.SDK_INT < 33 || ctx.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) == android.content.pm.PackageManager.PERMISSION_GRANTED)
    }
    LaunchedEffect(Unit) {
        HayalNotificationListener.restore(ctx)
        HayalNotificationListener.rebindIfAllowed(ctx)
        while (true) {
            list = HayalNotificationListener.items.toList().distinctBy { it.key }.sortedByDescending { it.time }
            listenerConnected = HayalNotificationListener.connected
            listenerAllowed = HayalNotificationListener.accessAllowed(ctx)
            appNotificationsAllowed = Build.VERSION.SDK_INT < 33 || ctx.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) == android.content.pm.PackageManager.PERMISSION_GRANTED
            stateVersion++
            delay(800)
        }
    }
    val packages = remember(list) { list.map { it.packageName }.distinct() }
    LaunchedEffect(packages, selectedPkg) {
        if (selectedPkg != null && selectedPkg !in packages) selectedPkg = null
    }
    val visibleList = remember(list, selectedPkg) {
        if (selectedPkg == null) list else list.filter { it.packageName == selectedPkg }
    }
    val unreadCount = remember(list, stateVersion) { HayalNotificationListener.unreadCount() }
    val fmt = remember { SimpleDateFormat("HH:mm", Locale.US) }
    val notifActionsState = rememberHayalLazyListState("notif_actions")
    val notifPkgsState = rememberHayalLazyListState("notif_pkgs", packages.size, packages)
    val notifListState = rememberHayalLazyListState("notif_list", visibleList.size, visibleList.map { it.key })
    CompositionLocalProvider(LocalFocusSection provides "notif") {
    Column(Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 8.dp)) {
        PageHeader("Bildirim merkezi", "${list.size} bildirim • $unreadCount okunmadı • ${if (listenerConnected) "canlı bağlantı" else "bildirim erişimi bekleniyor"}", onBack)
        LazyRow(state = notifActionsState, modifier = Modifier.fillMaxWidth().focusGroup(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            item { GlassButton("Tümünü okundu say", Icons.Rounded.DoneAll) { HayalNotificationListener.markAllRead(); stateVersion++ } }
            item { GlassButton("Temizle", Icons.Rounded.Delete) { HayalNotificationListener.clearAll(); list = emptyList(); stateVersion++ } }
            item { GlassButton("Uygulama bildirimi", Icons.Rounded.Notifications) {
                if (Build.VERSION.SDK_INT >= 26) {
                    openSystemSettingsSafe(
                        ctx,
                        primaryAction = Settings.ACTION_APP_NOTIFICATION_SETTINGS,
                        helpOnFailure = "Uygulama bildirim ayarları bu cihazda açılamadı."
                    )
                } else {
                    openSystemSettingsSafe(
                        ctx,
                        primaryAction = Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        packageUri = true,
                        helpOnFailure = "Uygulama bildirim ayarları bu cihazda açılamadı."
                    )
                }
            } }
            item { GlassButton("Bildirim erişimi", Icons.Rounded.Notifications) {
                openSystemSettingsSafe(
                    ctx,
                    primaryAction = Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS,
                    extraActions = listOf("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"),
                    helpOnFailure = "Bildirim erişimi ayarları bu cihazda bulunamadı."
                )
            } }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GlassButton("Bildirim testi", Icons.Rounded.Notifications) { HayalNotificationListener.testInApp(ctx); list = HayalNotificationListener.items.toList(); stateVersion++ }
            GlassButton("Yeniden bağlan", Icons.Rounded.Refresh) { HayalNotificationListener.rebindIfAllowed(ctx) }
        }
        if (packages.isNotEmpty()) {
            LazyRow(state = notifPkgsState, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).focusGroup(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    val label = if (selectedPkg == null) "Tümü (${list.size})" else "Tümü"
                    GlassButton(label, Icons.Rounded.Notifications, focusKey = "notif_pkg_all", contentId = "notif_pkg_all") { selectedPkg = null }
                }
                items(packages.size, key = { packages[it] }) { pkgIdx ->
                    val pkg = packages[pkgIdx]
                    val appLabel = ui.apps.firstOrNull { it.pkg == pkg }?.label ?: pkg.substringAfterLast('.')
                    val count = list.count { it.packageName == pkg }
                    val muted = remember(pkg, stateVersion) { HayalNotificationListener.isMuted(pkg) }
                    GlassButton(
                        "${if (muted) "Sessiz • " else ""}$appLabel ($count)",
                        if (muted) Icons.Rounded.NotificationsOff else Icons.Rounded.Apps,
                        focusKey = "notif_pkg",
                        contentId = pkg,
                        focusIndex = pkgIdx + 1
                    ) { selectedPkg = if (selectedPkg == pkg) null else pkg }
                }
            }
        }
        selectedPkg?.let { pkg ->
            val appLabel = ui.apps.firstOrNull { it.pkg == pkg }?.label ?: pkg
            val muted = remember(pkg, stateVersion) { HayalNotificationListener.isMuted(pkg) }
            Row(Modifier.fillMaxWidth().padding(bottom = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(if (muted) "$appLabel için açılır bildirimler sessizde." else "$appLabel filtreli gösteriliyor.", color = homeMuted(theme), fontSize = 11.sp, modifier = Modifier.weight(1f))
                GlassButton(if (muted) "Sesi aç" else "Sessize al", if (muted) Icons.Rounded.Notifications else Icons.Rounded.NotificationsOff) {
                    HayalNotificationListener.toggleMute(pkg)
                    stateVersion++
                }
            }
        }
        if (!appNotificationsAllowed || !listenerConnected) Panel(Modifier.fillMaxWidth()) {
            if (!appNotificationsAllowed) {
                Text("HayalOS'un kendi güncelleme ve durum bildirimleri için Android uygulama bildirim izni kapalı.", color = homeMuted(theme), fontSize = 11.sp)
                GlassButton("Android bildirim iznini aç", Icons.Rounded.Notifications) {
                    if (Build.VERSION.SDK_INT >= 33 && ctx.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                        runCatching { notificationPermission.launch(android.Manifest.permission.POST_NOTIFICATIONS) }
                            .onFailure { openSystemSettingsSafe(ctx, Settings.ACTION_APP_NOTIFICATION_SETTINGS) }
                    } else {
                        openSystemSettingsSafe(
                            ctx,
                            primaryAction = Settings.ACTION_APP_NOTIFICATION_SETTINGS,
                            helpOnFailure = "Uygulama bildirim ayarları bu cihazda açılamadı."
                        )
                    }
                }
            }
            if (!listenerConnected) {
                Text(if (listenerAllowed) "Bildirim erişimi açık; Android servis bağlantısı bekleniyor. Yeniden bağlanmayı dene." else "Diğer uygulamaların bildirimlerini göstermek için 'HayalOS Bildirim Köprüsü' erişimini ayrıca etkinleştir.", color = homeMuted(theme), fontSize = 11.sp)
                GlassButton("Bildirim erişimini aç", Icons.Rounded.Notifications) {
                    openSystemSettingsSafe(
                        ctx,
                        primaryAction = Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS,
                        extraActions = listOf("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"),
                        helpOnFailure = "Bildirim erişimi ayarları bu cihazda bulunamadı."
                    )
                }
            }
        }
        if (visibleList.isEmpty()) Text("Henüz bildirim alınmadı. Bazı Android TV cihazları uygulama bildirimlerini sistem genelinde göstermeyebilir.", color = homeMuted(theme), fontSize = 12.sp)
        LazyColumn(state = notifListState, modifier = Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(visibleList.size, key = { visibleList[it].key }) { nIdx ->
                val n = visibleList[nIdx]
                val app = ui.apps.firstOrNull { it.pkg == n.packageName }
                val isRead = remember(n.key, stateVersion) { HayalNotificationListener.isRead(n.key) }
                val isMuted = remember(n.packageName, stateVersion) { HayalNotificationListener.isMuted(n.packageName) }
                Panel(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (!isRead) {
                            Box(Modifier.size(8.dp).clip(CircleShape).background(h.a))
                            Spacer(Modifier.width(6.dp))
                        }
                        when {
                            n.image != null -> {
                                Image(n.image.asImageBitmap(), null, Modifier.size(62.dp).clip(RoundedCornerShape(10.dp)))
                                Spacer(Modifier.width(10.dp))
                            }
                            app != null -> { Image(app.icon, null, Modifier.size(30.dp)); Spacer(Modifier.width(10.dp)) }
                        }
                        Column(Modifier.weight(1f)) {
                            Text(n.title, color = if (isRead) homeMuted(theme) else homeInk(theme), fontWeight = if (isRead) FontWeight.Medium else FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(n.body, color = homeMuted(theme), fontSize = 11.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text((app?.label ?: n.packageName) + (if (isMuted) " • sessiz" else ""), color = h.a, fontSize = 9.sp)
                        }
                        Text(fmt.format(Date(n.time)), color = homeMuted(theme), fontSize = 10.sp)
                        FocusBox(Modifier.minimumInteractiveComponentSize().size(28.dp), CircleShape, focusKey = "notif_dismiss", contentId = "${n.key}_dismiss", focusIndex = nIdx, onClick = {
                            HayalNotificationListener.markRead(n.key)
                            HayalNotificationListener.dismiss(n.key)
                            list = list.filterNot { it.key == n.key }
                            stateVersion++
                        }) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Close, "Bildirimi sil", tint = h.a, modifier = Modifier.size(15.dp))
                            }
                        }
                        GlassButton("Aç", Icons.Rounded.PlayArrow, focusKey = "notif_open", contentId = "${n.key}_open", focusIndex = nIdx) {
                            HayalNotificationListener.markRead(n.key)
                            stateVersion++
                            val opened = HayalNotificationListener.openNotification(n.key)
                            if (!opened) runCatching {
                                ctx.packageManager.getLaunchIntentForPackage(n.packageName)?.let { ctx.startActivity(it) }
                            }
                        }
                    }
                }
            }
        }
    }
    }
}

// ───────────────────────── Kontrol merkezi ─────────────────────────
@Composable
private fun CCTile(title: String, sub: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier, index: Int = -1, onClick: () -> Unit) {
    val ccTheme = LocalTheme.current
    val h = ccTheme.hues
    FocusBox(modifier, ccTheme.shape(-4.dp), focusKey = "cc_tile", contentId = title, focusIndex = index, onClick = onClick) { f ->
        Column(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Icon(icon, null, tint = if (f) h.a else homeInk(ccTheme), modifier = Modifier.size(24.dp))
            Column {
                Text(title, color = homeInk(ccTheme), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text(sub, color = homeMuted(ccTheme), fontSize = 9.sp, maxLines = 1)
            }
        }
    }
}

@Composable
fun ControlCenterPage(ui: UiCtx, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val s = ui.live.stats
    CompositionLocalProvider(LocalFocusSection provides "control") {
    Column(Modifier.fillMaxSize().padding(horizontal = 30.dp, vertical = 18.dp).verticalScroll(rememberHayalScrollState("control_scroll"))) {
        PageHeader("Kontrol merkezi", "Menü tuşu ile her yerden açılır • işlemler cihaz yetkilerine göre çalışır", onBack)
        val tiles = listOf<Triple<String, String, Pair<androidx.compose.ui.graphics.vector.ImageVector, () -> Unit>>>(
            Triple("Uygulama yönetimi", "Android uygulamaları", Icons.Rounded.Apps to { ui.system(Settings.ACTION_MANAGE_ALL_APPLICATIONS_SETTINGS) }),
            Triple("Depolama", s.storageText, Icons.Rounded.Storage to { ui.system(Settings.ACTION_INTERNAL_STORAGE_SETTINGS) }),
            Triple("Ekran koruyucu", "Sistem ayarı", Icons.Rounded.Dashboard to { ui.system("android.settings.DREAM_SETTINGS") }),
            Triple("Açık uygulamalar", "Son kullanılanları yönet", Icons.Rounded.Apps to { ui.go("recent") }),
            Triple("Rahatsız Etmeyin", "Bildirim sessizliği ayarları", Icons.Rounded.Notifications to { ui.system(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS) }),
            Triple("RAM ve performans", s.ramText, Icons.Rounded.Storage to { ui.go("perf") }),
            Triple("TV girişleri", "HDMI ve TV kaynakları", Icons.Rounded.Tune to { runCatching { ctx.startActivity(Intent(ctx, TvInputActivity::class.java)) }.onFailure { ui.system("android.settings.TV_SETTINGS") } }),
            Triple("Kumanda eşleme", "Kısa / uzun / çoklu basış", Icons.Rounded.Tune to { ui.go("advanced_remote") }),
            Triple("Cihaz güvenliği", "PIN ve Secure ADB", Icons.Rounded.Settings to { ui.go("advanced_security") }),
            Triple("Android ayarları", "Tüm sistem ayarları", Icons.Rounded.Settings to { ui.system(Settings.ACTION_SETTINGS) })
        )
        tiles.chunked(4).forEachIndexed { rIdx, row ->
            Row(Modifier.fillMaxWidth().height(84.dp).padding(bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEachIndexed { cIdx, (t, sub, ic) -> CCTile(t, sub, ic.first, Modifier.weight(1f).fillMaxHeight(), index = rIdx * 4 + cIdx, ic.second) }
            }
        }
        Panel(Modifier.fillMaxWidth(), "Sistem bilgisi") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                MiniRing(s.ramPct, "RAM", 64.dp)
                MiniRing(s.storagePct, "Depolama", 64.dp)
                ui.live.battery?.let { MiniRing(it, "Pil", 64.dp) }
                Column {
                    Text(deviceName(), color = homeInk(LocalTheme.current), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text("Android " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")", color = homeMuted(LocalTheme.current), fontSize = 10.sp)
                    Text("Bellek: " + s.ramText, color = homeMuted(LocalTheme.current), fontSize = 10.sp)
                    Text("USB aygıt: " + ui.live.usb, color = homeMuted(LocalTheme.current), fontSize = 10.sp)
                    Text("HayalOS " + BuildConfig.VERSION_NAME, color = homeMuted(LocalTheme.current), fontSize = 10.sp)
                }
            }
        }
    }
    }
}




// ───────────────────────── Yedekleme ─────────────────────────
private fun backupJson(ctx: Context): String {
    val options = ctx.getSharedPreferences("hayalos_backup_options", Context.MODE_PRIVATE)
    return HayalBackup.create(
        ctx,
        includeWidgets = options.getBoolean("include_widgets", true),
        includePrayer = options.getBoolean("include_prayer", true),
        includeUpdates = options.getBoolean("include_updates", true),
        includeDockAppearance = options.getBoolean("include_dock", true),
        includeIcons = options.getBoolean("include_icons", true),
        includeContinueMedia = options.getBoolean("include_continue", true),
        includeContentUpdates = options.getBoolean("include_content_updates", true)
    )
}

fun exportBackup(ctx: Context): String? = try {
    val file = File(ctx.getExternalFilesDir(null) ?: ctx.filesDir, "hayalos-backup.json")
    file.writeText(backupJson(ctx))
    file.absolutePath
} catch (_: Exception) { null }

/** Yeni tam yedek biçimini kullanır; eski v3 yedeklerini de içe aktarabilir. */
fun restoreBackupJson(ctx: Context, json: String): Boolean {
    return try {
        require(json.isNotBlank() && json.length <= 5 * 1024 * 1024) { "Yedek dosyası boş veya 5 MB sınırını aşıyor." }
        val root = JSONObject(json)
        val restored = if (root.optString("application") == "com.hayalos.launcher") {
            HayalBackup.restore(ctx, root.toString())
        } else {
            if (root.optString("app") != "HayalOS") return false
            val prefs = root.getJSONObject("prefs")
            val values = mutableMapOf<String, Any>()
            prefs.keys().forEach { key ->
                val item = prefs.getJSONObject(key)
                when (item.getString("t")) {
                    "i" -> values[key] = item.getInt("v")
                    "l" -> values[key] = item.getLong("v")
                    "b" -> values[key] = item.getBoolean("v")
                    "s" -> values[key] = item.getString("v")
                    "set" -> {
                        val array = item.getJSONArray("v")
                        values[key] = (0 until array.length()).map { array.getString(it) }.toSet()
                    }
                }
            }
            val editor = ctx.getSharedPreferences("hayalos_v2", Context.MODE_PRIVATE).edit().clear()
            values.forEach { (key, value) ->
                when (value) {
                    is Int -> editor.putInt(key, value)
                    is Long -> editor.putLong(key, value)
                    is Boolean -> editor.putBoolean(key, value)
                    is String -> editor.putString(key, value)
                    is Set<*> -> editor.putStringSet(key, value.filterIsInstance<String>().toSet())
                }
            }
            editor.commit() && runCatching {
                kotlinx.coroutines.runBlocking(kotlinx.coroutines.Dispatchers.IO) {
                    HayalSettingsRepository(ctx).restoreConfigValues(values)
                    HayalBackup.syncLibrary(ctx, values)
                }
            }.isSuccess
        }
        if (restored) {
            FocusAppearanceState.reload(ctx)
            TopIconAppearancePrefs.clearCache()
            TopMenuFramePrefs.clearCache()
            ShelfTitleAppearancePrefs.clearCache()
            ThemeElementAppearancePrefs.clearCache()
        }
        restored
    } catch (_: Exception) { false }
}

/** Keep a private, atomic safety copy before any settings replacement. */
private fun restoreBackupWithSafety(ctx:Context,json:String):Boolean {
    val snapshot=runCatching{HayalBackup.create(ctx)}.getOrNull()?:return false
    val file=android.util.AtomicFile(File(ctx.filesDir,"hayalos-before-restore.json"))
    val saved=runCatching{val out=file.startWrite();try{out.write(snapshot.toByteArray(Charsets.UTF_8));file.finishWrite(out)}catch(e:Exception){file.failWrite(out);throw e}}.isSuccess
    if(!saved)return false
    val restored=restoreBackupJson(ctx,json)
    if(!restored)runCatching{restoreBackupJson(ctx,snapshot)}
    return restored
}
fun importBackup(ctx: Context): Boolean {
    return runCatching {
        val file = File(ctx.getExternalFilesDir(null) ?: ctx.filesDir, "hayalos-backup.json")
        if (!file.exists()) false else restoreBackupJson(ctx, file.readText())
    }.getOrDefault(false)
}

private fun Context.findActivity(): Activity? {
    var c = this
    while (c is ContextWrapper) { if (c is Activity) return c; c = c.baseContext }
    return null
}

// ───────────────────────── Tuş test ekranı ─────────────────────────
@Composable
fun KeyTestPage(onBack: () -> Unit) {
    val ctx=LocalContext.current
    val log=remember{mutableStateListOf<String>()}
    val fr=remember{FocusRequester()}
    var target by remember{mutableStateOf("")}
    var message by remember{mutableStateOf("")}
    LaunchedEffect(Unit){androidx.compose.runtime.withFrameNanos{};runCatching{fr.requestFocus()}}
    Column(Modifier.fillMaxSize().padding(horizontal=24.dp,vertical=14.dp).onPreviewKeyEvent{e->
        val n=e.nativeKeyEvent
        if(target.isNotBlank()){
            if(e.type==KeyEventType.KeyDown&&n.repeatCount==0){
                if(HayalPhysicalKeys.save(ctx,target,n)){message="Tuş kaydedildi: "+AndroidKeyEvent.keyCodeToString(n.keyCode)+" / "+n.scanCode;target=""}
                else message="Bu tuş atanamaz veya başka göreve kayıtlı. Başka tuşa bas."
            }
            true
        }else{
            if(e.type==KeyEventType.KeyDown){
                log.add(0,AndroidKeyEvent.keyCodeToString(n.keyCode)+" ("+n.keyCode+") • scan "+n.scanCode+" • "+n.device?.name.orEmpty())
                while(log.size>8)log.removeAt(log.lastIndex)
            }
            // Test records keys but normal navigation stays usable for the buttons below.
            false
        }
    }.focusRequester(fr).focusGroup(),verticalArrangement=Arrangement.spacedBy(8.dp)){
        PageHeader("Tuş testi ve kalibrasyon","Menü ve Geri tuşunu cihazından öğren",onBack)
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(5.dp)){
            GlassButton("Menü tuşunu öğren",Icons.Rounded.Tune,Modifier.weight(1f)){target="menu";message="Şimdi fiziksel MENÜ tuşuna bas."}
            GlassButton("Geri tuşunu öğren",Icons.Rounded.Tune,Modifier.weight(1f)){target="back";message="Şimdi fiziksel GERİ tuşuna bas."}
            GlassButton("Sıfırla",Icons.Rounded.Refresh,Modifier.weight(.6f)){HayalPhysicalKeys.clear(ctx);message="Özel eşlemeler sıfırlandı."}
        }
        LaunchedEffect(target){if(target.isNotBlank()){delay(12000);target="";message="Tuş gelmedi. Üretici veya başka bir tuş eşleme hizmeti olayı engelliyor olabilir."}}
        if(message.isNotBlank())Text(message,color=homeInk(LocalTheme.current),fontSize=13.sp)
        Text("Tuş olayları",color=Ink.muted,fontSize=12.sp)
        log.forEachIndexed{i,line->Text(line,color=if(i==0)LocalTheme.current.hues.a else Ink.muted,fontSize=12.sp)}
    }
}

// ───────────────────────── Varsayılan ana ekran ─────────────────────────
private fun isHayalOsDefaultHome(context: Context): Boolean {
    if (Build.VERSION.SDK_INT >= 29) {
        val manager = context.getSystemService(android.app.role.RoleManager::class.java)
        if (manager?.isRoleAvailable(android.app.role.RoleManager.ROLE_HOME) == true) {
            return manager.isRoleHeld(android.app.role.RoleManager.ROLE_HOME)
        }
    }
    val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
    val resolved = context.packageManager.resolveActivity(homeIntent, 0)
    return resolved?.activityInfo?.packageName == context.packageName
}

fun requestHayalOsHomeRole(context: Context) {
    if (Build.VERSION.SDK_INT >= 29) {
        val manager = runCatching { context.getSystemService(android.app.role.RoleManager::class.java) }.getOrNull()
        if (manager != null && manager.isRoleAvailable(android.app.role.RoleManager.ROLE_HOME)) {
            if (manager.isRoleHeld(android.app.role.RoleManager.ROLE_HOME)) {
                Toast.makeText(context, "HayalOS zaten varsayılan ana ekran.", Toast.LENGTH_SHORT).show()
                return
            }
            val started = runCatching {
                context.startActivity(manager.createRequestRoleIntent(android.app.role.RoleManager.ROLE_HOME).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                true
            }.getOrDefault(false)
            if (started) return
        }
    }
    openSystemSettingsSafe(
        context,
        primaryAction = Settings.ACTION_HOME_SETTINGS,
        extraActions = listOf(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS),
        helpOnFailure = "Varsayılan ana ekran ayarları bu cihazda açılamadı. Cihaz ayarlarından HayalOS'u seç."
    )
}

private fun isAmazonFireDevice(): Boolean {
    return Build.MANUFACTURER.equals("Amazon", ignoreCase = true) ||
        Build.BRAND.equals("Amazon", ignoreCase = true) ||
        Build.DEVICE.startsWith("aft", ignoreCase = true)
}

// ───────────────────────── Ayarlar ─────────────────────────
@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun SettingsCategoryItem(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val theme = LocalTheme.current
    val hues = theme.hues
    val categoryName = label.substringBeforeLast(" (")
    val count = label.substringAfterLast(" (", "").removeSuffix(")")
    val categoryIcon = when (categoryName) {
        "Görünüm", "Görünüm ve kişiselleştirme" -> Icons.Rounded.Palette
        "Ana ekran" -> Icons.Rounded.Home
        "Widget'ler" -> Icons.Rounded.Dashboard
        "Uygulamalar", "Uygulama yönetimi" -> Icons.Rounded.Apps
        "Dock" -> Icons.Rounded.Storage
        "Akıllı sahneler" -> Icons.Rounded.Star
        "Profiller ve güvenlik", "Güvenlik ve gizlilik" -> Icons.Rounded.Info
        "Kumanda", "Kumanda ve medya" -> Icons.Rounded.Tune
        "HayPlayer", "HayPlayer ve oynatma" -> Icons.Rounded.SmartDisplay
        "Ses ve medya" -> Icons.Rounded.PlayArrow
        "Bildirim ve izin merkezi" -> Icons.Rounded.Notifications
        "Güncellemeler" -> Icons.Rounded.Refresh
        "Yedekleme" -> Icons.Rounded.Storage
        "Sistem", "Sistem ve bakım" -> Icons.Rounded.Settings
        "Oyunlar" -> Icons.Rounded.StarBorder
        else -> Icons.Rounded.Tune
    }
    val shape = premiumControlShape(theme,13.dp)
    val categorySelected = selected
    FocusBox(modifier.semantics { this.selected = categorySelected }, shape, selected = false,scaleOnFocus=false,onClick = onClick) { focused ->
        val active = selected || focused
        Row(
            Modifier.fillMaxSize().clip(shape)
                .background(hayalSurfaceBrush(theme, active))
                .border(if(focused)2.dp else 1.dp, hayalOutline(theme, focused), shape)
                .artFrame(theme, active).padding(horizontal = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(29.dp).clip(RoundedCornerShape(9.dp))
                    .background(hues.a.copy(alpha = if (active) .27f else .09f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(categoryIcon, null, tint = if (active) hues.a else homeMuted(theme), modifier = Modifier.size(16.dp))
            }
            Spacer(Modifier.width(9.dp))
            Text(categoryName, modifier = Modifier.weight(1f), color = if (active) homeInk(theme) else homeMuted(theme),
                fontSize = 11.sp, fontFamily = artTitleFont(theme), fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (count.isNotEmpty()) {
                Text(count, color = if (active) homeInk(theme) else homeMuted(theme), fontSize = 10.sp,
                    modifier = Modifier.background(hues.a.copy(alpha = .12f), RoundedCornerShape(6.dp)).padding(horizontal = 5.dp, vertical = 2.dp))
                Spacer(Modifier.width(5.dp))
            }
            if (selected) Box(Modifier.width(3.dp).height(19.dp).clip(CircleShape).background(hues.a.copy(alpha=if(focused)1f else .45f)))
        }
    }
}

internal val HAYALOS_SETTINGS_GROUPS = listOf(
    "Görünüm ve kişiselleştirme" to listOf(1, 2, 19, 20, 3, 5, 6),
    "HayPlayer" to listOf(21),
    "Uygulama yönetimi" to listOf(4),
    "Kumanda ve medya" to listOf(8, 9),
    "Güvenlik ve gizlilik" to listOf(7, 10),
    "Bağlantı ve aksesuarlar" to listOf(16),
    "Sistem ve bakım" to listOf(12, 13, 14),
    "Cihaz bağlantısı" to listOf(18)
)

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun SettingsPage(ui: UiCtx, all: List<TvApp>, initialAppearance:Boolean=false, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val c = ui.cfg
    val store = ui.store
    val advanced = remember { AdvancedPrefs.get(ctx) }
    val settingsRepository = remember { HayalSettingsRepository(ctx) }
    val scope = rememberCoroutineScope()
    // Kimlikler eski ayar kayıtlarıyla uyumlu tutulur; kaldırılan kategoriler listelenmez.
    val visibleTabs = listOf(
        1 to "Görünüm", 2 to "Ana ekran", 19 to "Üst menü ve ikonlar", 20 to "Raflar ve kartlar",
        3 to "Widget'ler", 4 to "Uygulamalar",
        5 to "Dock", 6 to "Akıllı sahneler", 7 to "Profiller ve güvenlik",
        8 to "Kumanda", 9 to "Ses ve medya", 21 to "HayPlayer ve oynatma",
        10 to "Bildirim ve izin merkezi",
        12 to "Güncellemeler", 13 to "Yedekleme", 14 to "Sistem", 16 to "Aksesuarlar",
        18 to "HayCast • Sistem Bağlantıları"
    )
    // Her alt kategori yalnızca tek bir ana gruba bağlıdır; aynı ayar farklı menülerde tekrarlanmaz.
    val settingsGroups = HAYALOS_SETTINGS_GROUPS
    val firstSettingsFocus=remember{FocusRequester()}
    var mainGroup by rememberSaveable { mutableIntStateOf(0) }
    var tab by rememberSaveable { mutableIntStateOf(1) }
    var groupTabMemory by rememberSaveable { mutableStateOf(listOf(1, 21, 4, 8, 7, 16, 12, 18)) }
    fun openSettingsGroup(index: Int) {
        mainGroup = index
        val ids = settingsGroups.getOrNull(index)?.second.orEmpty()
        val remembered = groupTabMemory.getOrNull(index)
        tab = remembered?.takeIf { it in ids } ?: ids.firstOrNull() ?: 1
    }
    LaunchedEffect(initialAppearance) {
        if(initialAppearance){mainGroup=0;tab=1;return@LaunchedEffect}
        // Eski sürümden geri yüklenen rememberSaveable sekme kimliği artık görünür değilse
        // boş "Ayarlar" sayfasında kalma; ilk geçerli kategoriye güvenli şekilde dön.
        tab = when {
            visibleTabs.any { it.first == tab } -> tab
            tab == 11 -> 10
            tab == 15 -> 16
            tab == 17 -> 7
            else -> visibleTabs.firstOrNull()?.first ?: 1
        }
    }
    var jumpTitle by remember { mutableStateOf<String?>(null) }
    var settingQuery by rememberSaveable { mutableStateOf("") }
    var appearanceEditorTarget by rememberSaveable { mutableStateOf<Pair<String, String>?>(null) }
    var settingsViewMode by remember { mutableStateOf(SettingsCenterStore.viewMode(ctx)) }
    var favoriteSettingTabs by remember { mutableStateOf(SettingsCenterStore.favoriteTabs(ctx)) }
    var recentSettingTabs by remember { mutableStateOf(SettingsCenterStore.recentTabs(ctx)) }
    var settingsQuickFilter by rememberSaveable { mutableStateOf("all") }
    // The detail filter narrows existing rows only; global search always examines all rows.
    var settingsAreaScope by rememberSaveable(tab) { mutableStateOf(SettingsAppearanceScopes.ALL) }
    val undoStack = remember { SettingsUndoStack() }
    var undoRevision by remember { mutableIntStateOf(0) }
    var catalogRevision19 by remember { mutableIntStateOf(0) }
    var catalogRevision20 by remember { mutableIntStateOf(0) }
    var catalogRevision21 by remember { mutableIntStateOf(0) }
    val activeTheme = Themes[c.theme.intValue.coerceIn(0, Themes.size - 1)]
    val playerVisualKey = HayTvApprovedPlayerPolicy.preferenceKey(activeTheme.id)
    val playerDefaultStyle = HayTvApprovedPlayerPolicy.defaultStyle(activeTheme.id)
    val hayTvPlayerPrefs = remember(ctx) { ctx.getSharedPreferences("haytv_player", Context.MODE_PRIVATE) }
    var playerVisualStyle by remember(ctx, playerVisualKey) {
        mutableStateOf(HayTvApprovedPlayerPolicy.normalize(activeTheme.id, hayTvPlayerPrefs.getString(playerVisualKey, playerDefaultStyle)))
    }
    var activeUndoToast by remember { mutableStateOf<Toast?>(null) }
    androidx.compose.runtime.DisposableEffect(hayTvPlayerPrefs, playerVisualKey) {
        val listener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { prefs, _ ->
            playerVisualStyle = HayTvApprovedPlayerPolicy.normalize(activeTheme.id, prefs.getString(playerVisualKey, playerDefaultStyle))
            catalogRevision21++
        }
        hayTvPlayerPrefs.registerOnSharedPreferenceChangeListener(listener)
        onDispose {
            hayTvPlayerPrefs.unregisterOnSharedPreferenceChangeListener(listener)
            activeUndoToast?.cancel()
        }
    }
    // Kategori değişince aramayı temizle ve son kullanılan alt menüyü hatırla.
    LaunchedEffect(tab) {
        settingQuery = ""
        recentSettingTabs = SettingsCenterStore.recordRecentTab(ctx, tab)
        val matchingGroup = settingsGroups.indexOfFirst { tab in it.second }
        if (matchingGroup >= 0) {
            if (mainGroup != matchingGroup) mainGroup = matchingGroup
            if (groupTabMemory.getOrNull(matchingGroup) != tab) {
                groupTabMemory = groupTabMemory.toMutableList().also { it[matchingGroup] = tab }
            }
        }
    }
    var showMediaFeedAppPicker by rememberSaveable { mutableStateOf(false) }
    val mediaFeedApps = remember(ctx) { MediaCardFeedPreferences.installedApps(ctx) }
    var mediaFeedSelection by remember { mutableStateOf<Set<String>?>(MediaCardFeedPreferences.selectedPackages(ctx)) }
    var showCustomShelfDialog by rememberSaveable { mutableStateOf(false) }
    var customShelfCards by remember { mutableStateOf(CustomHomeShelfPreferences.load(ctx)) }
    var customShelfTitle by rememberSaveable { mutableStateOf("") }
    var customShelfPoster by rememberSaveable { mutableStateOf("") }
    var customShelfUrl by rememberSaveable { mutableStateOf("") }
    var customShelfKind by rememberSaveable { mutableStateOf("movie") }
    val glassNames = listOf("Düşük", "Orta", "Yüksek")
    val sizeNames = listOf("Küçük", "Orta", "Büyük")
    val settingsUiContext = ctx
    var settingsUiRevision by remember { mutableIntStateOf(0) }
    val compactSettingCards = remember(settingsUiRevision) { SettingsPresentationPrefs.compactCards(settingsUiContext) }
    val showSettingDescriptions = remember(settingsUiRevision) { SettingsPresentationPrefs.showDescriptions(settingsUiContext) }
    fun toggleSettingsUi(key: String, current: Boolean) {
        if (key == "compact_cards") SettingsPresentationPrefs.setCompactCards(settingsUiContext, !current)
        else SettingsPresentationPrefs.setShowDescriptions(settingsUiContext, !current)
        settingsUiRevision++
    }
    LaunchedEffect(activeTheme.id) {
        WidgetLayoutState.load(ctx, activeTheme.id, defaultWidgetsForTheme(activeTheme.id))
    }
    var widgetScaleRevision by remember { mutableIntStateOf(0) }
    val widgetScalePercent = remember(widgetScaleRevision, activeTheme.id) {
        ((HayalWidgetKeys.sumOf { WidgetLayoutState.contentScale(it).toDouble() } / HayalWidgetKeys.size.coerceAtLeast(1)) * 100.0)
            .toInt()
            .coerceIn(70, 150)
    }
    var automaticUpdateCheck by remember {
        mutableStateOf(ctx.getSharedPreferences("hayalos_update", Context.MODE_PRIVATE).getBoolean("auto_check", true))
    }
    var updateSettingsRevision by remember { mutableIntStateOf(0) }
    val updateCheckInterval = remember(updateSettingsRevision) { HayalUpdateManager.checkIntervalMinutes(ctx) }
    val updateWifiOnly = remember(updateSettingsRevision) { HayalUpdateManager.wifiOnly(ctx) }
    val updateNotifications = remember(updateSettingsRevision) { HayalUpdateManager.notificationsEnabled(ctx) }
    val updateCheckOnStartup = remember(updateSettingsRevision) { HayalUpdateManager.checkOnStartup(ctx) }
    val notificationPrefs = remember(ctx) { ctx.getSharedPreferences("hayalos_notifications", Context.MODE_PRIVATE) }
    var notificationSettingsRevision by remember { mutableIntStateOf(0) }
    val headsUpEnabled = remember(notificationSettingsRevision) { notificationPrefs.getBoolean("heads_up_enabled", true) }
    val notificationDuration = remember(notificationSettingsRevision) { notificationPrefs.getInt("duration_seconds", 6).coerceIn(3, 15) }
    val notificationIconVisible = remember(notificationSettingsRevision) { notificationPrefs.getBoolean("show_app_icon", true) }
    val notificationBodyVisible = remember(notificationSettingsRevision) { notificationPrefs.getBoolean("show_body_preview", true) }
    val notificationBodyMaxLines = remember(notificationSettingsRevision) { notificationPrefs.getInt("body_max_lines", 2).coerceIn(1, 4) }
    val notificationCardOpacity = remember(notificationSettingsRevision) { notificationPrefs.getInt("card_opacity", 95).coerceIn(65, 100) }
    val notificationCardPosition = remember(notificationSettingsRevision) { notificationPrefs.getString("card_position", "top_end") ?: "top_end" }
    val backupOptions = remember(ctx) { ctx.getSharedPreferences("hayalos_backup_options", Context.MODE_PRIVATE) }
    var backupSettingsRevision by remember { mutableIntStateOf(0) }
    var pendingBackupRestore by remember { mutableStateOf<String?>(null) }
    var cloudFolder by remember { mutableStateOf<android.net.Uri?>(null) }
    var cloudEncryptedImport by remember { mutableStateOf<String?>(null) }
    var cloudPassword by remember { mutableStateOf("") }
    var cloudBusy by remember { mutableStateOf(false) }
    var cloudHistory by remember { mutableStateOf(false) }
    var cloudStatus by remember { mutableStateOf(HayalCloudBackup.status(ctx)) }
    var driveAccessToken by remember { mutableStateOf<String?>(null) }
    var driveFiles by remember { mutableStateOf<List<DriveBackupFile>>(emptyList()) }
    var driveStatus by remember { mutableStateOf(if (BuildConfig.GOOGLE_DRIVE_OAUTH_CLIENT_ID.isBlank()) DriveAuthState.NOT_CONFIGURED.label else DriveAuthState.NEEDS_SIGN_IN.label) }
    var drivePendingAction by remember { mutableStateOf("NONE") }
    var driveUploadRequested by remember { mutableStateOf(false) }
    var driveRestoreFile by remember { mutableStateOf<DriveBackupFile?>(null) }
    val driveClient = remember { HayalDriveClient(DriveApiConfig(BuildConfig.GOOGLE_DRIVE_OAUTH_CLIENT_ID)) }
    fun loadDriveBackups(token: String) {
        scope.launch {
            driveStatus = "Google Drive yedekleri alınıyor…"
            val result = withContext(Dispatchers.IO) { driveClient.listBackups(token) }
            result.onSuccess { files -> driveFiles = files; driveStatus = "${files.size} şifreli yedek bulundu" }
                .onFailure { error ->
                    if (error.message.orEmpty().contains("süresi doldu", ignoreCase = true)) driveAccessToken = null
                    driveStatus = error.message ?: "Drive listeleme başarısız"
                    Toast.makeText(ctx, driveStatus, Toast.LENGTH_LONG).show()
                }
        }
    }
    fun acceptDriveToken(token: String) {
        driveAccessToken = token
        driveStatus = "Drive bağlantısı hazır (kısa ömürlü token yalnız bellekte)"
        when (val action = drivePendingAction) {
            "LIST" -> loadDriveBackups(token)
            "UPLOAD" -> { driveUploadRequested = true; cloudPassword = "" }
            else -> if (action.startsWith("RESTORE:")) {
                val id = action.substringAfter(':')
                driveFiles.firstOrNull { it.id == id }?.let { driveRestoreFile = it; cloudPassword = "" }
            }
        }
        drivePendingAction = "NONE"
    }
    val driveAuthorizationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { activityResult ->
        if (activityResult.resultCode == Activity.RESULT_OK) {
            runCatching {
                val result = com.google.android.gms.auth.api.identity.Identity.getAuthorizationClient(ctx)
                    .getAuthorizationResultFromIntent(activityResult.data)
                result.accessToken?.takeIf { it.isNotBlank() } ?: error("Google kısa ömürlü erişim token'ı döndürmedi.")
            }.onSuccess(::acceptDriveToken).onFailure {
                drivePendingAction = "NONE"
                driveStatus = "Drive yetkilendirmesi başarısız"
                Toast.makeText(ctx, it.message ?: driveStatus, Toast.LENGTH_LONG).show()
            }
        } else {
            drivePendingAction = "NONE"
            driveStatus = "Google Drive izni verilmedi"
        }
    }
    fun requestDriveAccess(action: String) {
        if (BuildConfig.GOOGLE_DRIVE_OAUTH_CLIENT_ID.isBlank()) {
            driveStatus = "Google Cloud OAuth yapılandırması gerekli"
            Toast.makeText(ctx, "Google Cloud'da Drive API'yi etkinleştir. Android OAuth istemcisine com.hayalos.launcher paket adını ve imzalama sertifikasının SHA-1 parmak izini ekle; HAYALOS_GOOGLE_DRIVE_OAUTH_CLIENT_ID yapılandırmasını tanımla. Şifreli SAF yedekleme kullanılabilir.", Toast.LENGTH_LONG).show()
            return
        }
        val activity = ctx.findActivity()
        if (activity == null) {
            Toast.makeText(ctx, "Google hesabı yetkilendirmesi başlatılamadı.", Toast.LENGTH_LONG).show()
            return
        }
        drivePendingAction = action
        val request = com.google.android.gms.auth.api.identity.AuthorizationRequest.builder()
            .setRequestedScopes(listOf(com.google.android.gms.common.api.Scope("https://www.googleapis.com/auth/drive.appdata")))
            .build()
        com.google.android.gms.auth.api.identity.Identity.getAuthorizationClient(activity)
            .authorize(request)
            .addOnSuccessListener { result ->
                if (result.hasResolution()) {
                    val pendingIntent = result.pendingIntent
                    if (pendingIntent == null) {
                        drivePendingAction = "NONE"
                        Toast.makeText(ctx, "Google izin onayı ekranı başlatılamadı.", Toast.LENGTH_LONG).show()
                    } else {
                        driveAuthorizationLauncher.launch(androidx.activity.result.IntentSenderRequest.Builder(pendingIntent.intentSender).build())
                    }
                } else {
                    val token = result.accessToken?.takeIf { it.isNotBlank() }
                    if (token == null) {
                        drivePendingAction = "NONE"
                        Toast.makeText(ctx, "Google kısa ömürlü token döndürmedi.", Toast.LENGTH_LONG).show()
                    } else acceptDriveToken(token)
                }
            }
            .addOnFailureListener { error ->
                drivePendingAction = "NONE"
                driveStatus = "Drive yetkilendirmesi başlatılamadı"
                Toast.makeText(ctx, error.message ?: driveStatus, Toast.LENGTH_LONG).show()
            }
    }
    LaunchedEffect(tab){
        while(tab==13){cloudStatus=HayalCloudBackup.status(ctx);kotlinx.coroutines.delay(3000L)}
    }
    val cloudFolderPicker=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()){uri->
        if(uri!=null){cloudPassword="";cloudFolder=uri}
    }
    var showSettingsResetConfirm by rememberSaveable { mutableStateOf(false) }
    var showUsageClearConfirm by rememberSaveable { mutableStateOf(false) }
    var showFavoritesClearConfirm by rememberSaveable { mutableStateOf(false) }
    var showNamesResetConfirm by rememberSaveable { mutableStateOf(false) }
    var showDockResetConfirm by rememberSaveable { mutableStateOf(false) }
    val backupWidgets = remember(backupSettingsRevision) { backupOptions.getBoolean("include_widgets", true) }
    val backupPrayer = remember(backupSettingsRevision) { backupOptions.getBoolean("include_prayer", true) }
    val backupUpdates = remember(backupSettingsRevision) { backupOptions.getBoolean("include_updates", true) }
    val backupDock = remember(backupSettingsRevision) { backupOptions.getBoolean("include_dock", true) }
    val backupIcons = remember(backupSettingsRevision) { backupOptions.getBoolean("include_icons", true) }
    val backupContinue = remember(backupSettingsRevision) { backupOptions.getBoolean("include_continue", true) }
    val backupContentUpdates = remember(backupSettingsRevision) { backupOptions.getBoolean("include_content_updates", true) }
    fun toggleBackupOption(key: String, current: Boolean) {
        backupOptions.edit().putBoolean(key, !current).apply()
        backupSettingsRevision++
    }
    val backupExportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            val saved = runCatching {
                ctx.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(backupJson(ctx)) }
                    ?: error("Dosya oluşturulamadı")
            }.isSuccess
            Toast.makeText(ctx, if (saved) "HayalOS yedeği seçtiğin konuma kaydedildi." else "Yedek dosyası kaydedilemedi.", Toast.LENGTH_LONG).show()
        }
    }
    val backupImportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                val data=withContext(Dispatchers.IO){runCatching{HayalCloudBackup.readBounded(ctx,uri)}.getOrNull()}
                if(data==null)Toast.makeText(ctx,"Yedek dosyası okunamadı.",Toast.LENGTH_LONG).show()
                else if(HayalCloudBackup.encrypted(data)){cloudPassword="";cloudEncryptedImport=data}
                else pendingBackupRestore=data
            }
        }
    }
    var soundSettingsRevision by remember { mutableIntStateOf(0) }
    val soundStandardLevel = remember(soundSettingsRevision) { advanced.soundLevel("standard") }
    val soundCinemaLevel = remember(soundSettingsRevision) { advanced.soundLevel("cinema") }
    val soundNightLevel = remember(soundSettingsRevision) { advanced.soundLevel("night") }
    val soundDialogueLevel = remember(soundSettingsRevision) { advanced.soundLevel("dialogue") }
    val soundMusicLevel = remember(soundSettingsRevision) { advanced.soundLevel("music") }
    val focusAppearancePrefs = remember(ctx) { ctx.getSharedPreferences("hayalos_remote_focus", Context.MODE_PRIVATE) }
    var focusSettingsRevision by remember { mutableIntStateOf(0) }
    val focusStyle = remember(focusSettingsRevision) { focusAppearancePrefs.getInt("style", 0).coerceIn(0, 2) }
    val focusIntensity = remember(focusSettingsRevision) { focusAppearancePrefs.getInt("intensity", 1).coerceIn(0, 2) }
    val focusScale = remember(focusSettingsRevision) { focusAppearancePrefs.getInt("scale", 1).coerceIn(0, 2) }
    val focusSpeed = remember(focusSettingsRevision) { focusAppearancePrefs.getInt("speed", 1).coerceIn(0, 2) }
    val focusSurface = remember(focusSettingsRevision) { focusAppearancePrefs.getInt("surface", 0).coerceIn(0, 2) }
    val focusColor = remember(focusSettingsRevision) { focusAppearancePrefs.getInt("color", 0).coerceIn(0, 5) }
    val focusBorderThickness = remember(focusSettingsRevision) { focusAppearancePrefs.getInt("borderThickness", 1).coerceIn(0, 2) }
    val focusStyleNames = listOf("İnce çerçeve", "Yumuşak dolgu", "Alt vurgu")
    val focusIntensityNames = listOf("Hafif", "Dengeli", "Belirgin")
    val focusScaleNames = listOf("Büyüme yok", "Çok hafif", "Hafif")
    val focusSpeedNames = listOf("Hızlı", "Dengeli", "Yumuşak")
    val focusSurfaceNames = listOf("Tema camı", "Şeffaf", "Dolu kart")
    val focusColorNames = listOf("Tema rengi", "Beyaz", "Buz mavisi", "Altın", "Mor", "Yeşil")
    val focusBorderThicknessNames = listOf("İnce", "Normal", "Kalın")
    fun cycleFocusPreference(key: String, current: Int) {
        val optionCount = if (key == "color") 6 else 3
        FocusAppearanceState.set(ctx, key, (current + 1) % optionCount)
        focusSettingsRevision++
    }
    val dockAppearancePrefs = remember(ctx) { ctx.getSharedPreferences("hayalos_dock_appearance", Context.MODE_PRIVATE) }
    var dockSettingsRevision by remember { mutableIntStateOf(0) }
    val dockSource = remember(dockSettingsRevision) { dockAppearancePrefs.getString("source", "smart") ?: "smart" }
    val dockMaxItems = remember(dockSettingsRevision) { dockAppearancePrefs.getInt("maxItems", 9).coerceIn(4, 16) }
    val dockSourceLabel = when (dockSource) {
        "favorites" -> "Yalnızca favoriler"
        "recent" -> "Son kullanılanlar"
        "popular" -> "En çok açılanlar"
        "all" -> "Tüm uygulamalar"
        else -> "Akıllı öneriler"
    }
    // Android'in resmi Settings intent'leri: üretici/Android sürümünde bulunmayanlar güvenli uyarı verir.
    val tabCatalog19 = remember(catalogRevision19) {
        HayalSettingsCatalog.topMenuAndIconRows(ctx) { label, undo ->
            undoStack.push(label) { undo(); catalogRevision19++ }; undoRevision++
        }
    }
    val tabCatalog20 = remember(catalogRevision20, activeTheme.id) {
        HayalSettingsCatalog.shelvesAndCardRows(ctx, activeTheme.id) { label, undo ->
            undoStack.push(label) { undo(); catalogRevision20++ }; undoRevision++
        }
    }
    val tabCatalog21 = remember(catalogRevision21, activeTheme.id) {
        HayalSettingsCatalog.hayPlayerRows(ctx, activeTheme.id) { label, undo ->
            undoStack.push(label) { undo(); catalogRevision21++ }; undoRevision++
        }
    }
    fun rowsForTab(targetTab: Int): List<SRow> = when (targetTab) {
        0 -> emptyList()
        1 -> listOf(
            SRow("Kişiselleştirme merkezi", "Tema, widget yerleşimi, özel simgeler ve duvar kâğıdı tek merkezde", activeTheme.title) { ui.go("theme_install") },
            SRow("Panel şeffaflığı", "Cam yüzey yoğunluğu", glassNames[c.glass.intValue.coerceIn(0, 2)]) {
                val prev = c.glass.intValue
                undoStack.push("Panel şeffaflığı") { c.setInt("glass", c.glass, prev) }; undoRevision++
                c.cycle("glass", c.glass, 3)
            },
            SRow("Arayüz yoğunluğu", "Menü, kart ve boşlukların genel boyutunu kompakt veya geniş yapar", listOf("Kompakt", "Dengeli", "Geniş")[c.interfaceScale.intValue.coerceIn(0, 2)]) {
                val prev = c.interfaceScale.intValue
                undoStack.push("Arayüz yoğunluğu") { c.setInt("interfaceScale", c.interfaceScale, prev) }; undoRevision++
                c.cycle("interfaceScale", c.interfaceScale, 3)
            },
            SRow("Kompakt ayar kartları", "Ayar satırlarının yüksekliğini ve aralıklarını azaltır", onOff(compactSettingCards)) { toggleSettingsUi("compact_cards", compactSettingCards) },
            SRow("Ayar açıklamalarını göster", "Ayar satırlarının altındaki açıklamaları gösterir veya gizler", onOff(showSettingDescriptions)) { toggleSettingsUi("show_descriptions", showSettingDescriptions) },
            SRow("Arka plan hareket hızı", "Canlı tema ışıklarının hareket temposunu ayarlar", listOf("Yavaş", "Dengeli", "Canlı")[c.motionSpeed.intValue.coerceIn(0, 2)]) {
                val prev = c.motionSpeed.intValue
                undoStack.push("Hareket hızı") { c.setInt("motionSpeed", c.motionSpeed, prev) }; undoRevision++
                c.cycle("motionSpeed", c.motionSpeed, 3)
            },
            SRow("Yazı boyutu", "Arayüz metin ölçeği", if (c.bigText.value) "Büyük" else "Standart") {
                val prev = c.bigText.value
                undoStack.push("Yazı boyutu") { c.setBool("bigText", c.bigText, prev) }; undoRevision++
                c.flip("bigText", c.bigText)
            },
            SRow("Animasyonlar", "Arka plan ve ekran geçişleri", onOff(c.anim.value)) {
                val prev = c.anim.value
                undoStack.push("Animasyonlar") { c.setBool("anim", c.anim, prev) }; undoRevision++
                c.flip("anim", c.anim)
            },
            SRow("Ana ekran arka planı • Gelişmiş görünüm", "Arka planın renk, çerçeve, boyut ve efekt ayarlarını düzenle", "Düzenle") { appearanceEditorTarget = "background.main" to "Ana sayfa arka planı" },
            SRow("Dock menüsü • Genel görünüm", "Dock çerçevesi, zemin, boyut ve efektlerini seçili temaya özel düzenle", "Düzenle") { appearanceEditorTarget = "dock.container" to "Dock menüsü" },
            SRow("Üst menü saati • Görünüm", "Saat bileşeninin renk, yazı tipi, boyut ve animasyon ayarlarını düzenle", "Düzenle") { appearanceEditorTarget = "top.clock" to "Üst menü saati" },
            SRow("Dock ana ekran düğmesi • Görünüm", "Ana ekran düğmesinin rengini, çerçevesini, boyutunu ve efektlerini düzenle", "Düzenle") { appearanceEditorTarget = "dock.home" to "Dock ana ekran düğmesi" },
        )
        2 -> listOf(
            SRow("Saat biçimi", "Ana ekrandaki saat için 24 veya 12 saat gösterimi", if (c.clock24.value) "24 saat" else "12 saat") { c.flip("clock24", c.clock24) },
            SRow("Tarih gösterimi", "Ana ekrandaki saat alanında tarihi göster veya gizle", onOff(c.showDate.value)) { c.flip("showDate", c.showDate) },
            SRow("Hava durumu şehri", "Hava durumu widget'ının veri aldığı şehri sırayla değiştirir", ui.city.name) { c.cycle("city", c.city, Cities.size) },
            SRow("Ana ekran önizlemesi", "Seçili tema, widget yerleşimi ve dock görünümünü ana ekranda görüntüle", "Ana ekran") { onBack() },
            SRow("Kart içerik akışı", "Yüklü ve Android medya bilgisi paylaşan uygulamalardan ana ekran içerik kartlarını otomatik toplar", if (mediaFeedSelection == null) "Tüm uyumlu uygulamalar" else "${mediaFeedSelection!!.size} uygulama seçili") { showMediaFeedAppPicker = true },
            SRow("Kişisel raf kartları", "Film, dizi veya kanal rafına kendi afişini ve açılış bağlantını ekle; kartı seçince verdiğin bağlantı açılır", "${customShelfCards.size} özel kart") { showCustomShelfDialog = true },
            SRow("Ana ekranı yeniden yükle", "Uygulama simgesi önbelleğini temizler ve uygulama listesini yeniden tarar", "Yenile") { ui.reload() }
        )
        3 -> listOf(
            SRow("Sistem durumu ayrıntıları", "Sistem Durumu kartında RAM, depolama ve pil göstergelerini göster veya sade ağ görünümüne geç", onOff(c.showStats.value)) { c.flip("showStats", c.showStats) },
            SRow("Namaz ve ezan ayarları", "Şehir, müezzin sesi ve vakit bildirimlerini düzenler", "Ayarla") { ui.go("prayer_settings") }
        ) + listOf(
            SRow("Widget Stüdyosu", "Widget ekle, gizle, boyutlandır, sırala ve görünümünü düzenle", "Aç") { ui.go("studio") },
            SRow("Tüm widget içeriklerini büyüt", "${HayalWidgetKeys.size} widget'ın içerik ölçeğini birlikte %10 artırır; her kartın sınırları korunur", "Büyüt (%$widgetScalePercent)") {
                WidgetLayoutState.adjustAllContentScales(ctx, activeTheme.id, 0.1f)
                widgetScaleRevision++
            },
            SRow("Tüm widget içeriklerini küçült", "${HayalWidgetKeys.size} widget'ın içerik ölçeğini birlikte %10 azaltır; alt sınır %70'tir", "Küçült (%$widgetScalePercent)") {
                WidgetLayoutState.adjustAllContentScales(ctx, activeTheme.id, -0.1f)
                widgetScaleRevision++
            }
        ) + HayalWidgetKeys.map { key ->
            val enabled = widgetEnabled(c, key)
            val placed = WidgetLayoutState.isVisible(key)
            val status = when {
                !enabled -> "Kapalı"
                placed -> "Ana ekranda"
                else -> "Yerleşime ekle"
            }
            SRow(
                widgetTitle(key),
                "Seçili tema için bu widget kartını yönet; kartı dokunarak veya kumandada OK ile düzenle.",
                status
            ) {
                if (!enabled) {
                    c.setWidgetEnabled(key, true)
                    WidgetLayoutState.setVisibility(ctx, activeTheme.id, key, true)
                } else if (placed) {
                    c.setWidgetEnabled(key, false)
                    WidgetLayoutState.setVisibility(ctx, activeTheme.id, key, false)
                } else {
                    WidgetLayoutState.setVisibility(ctx, activeTheme.id, key, true)
                }
            }
        }
        4 -> {
            val hidden = all.filter { it.pkg in store.hidden }
            listOf(
                SRow("Uygulama merkezi", "Yüklü uygulamalar ve kategoriler", "Aç") { ui.goApps("Tümü") },
                SRow("Uygulama sıralaması", "A–Z, Z–A, en çok/az kullanılan, son kullanılan veya yüklenme tarihine göre sırala", listOf("A–Z", "En çok kullanılan", "Son kullanılan", "Z–A", "Yeni yüklenen", "Eski yüklenen", "En az kullanılan")[c.sort.intValue.coerceIn(0, 6)]) { c.cycle("sort", c.sort, 7) },
                SRow("Uygulama simge boyutu", "Uygulama Merkezi kartlarındaki simgeyi küçükten büyüğe değiştir", listOf("36 dp", "44 dp", "52 dp", "60 dp")[c.appIconSize.intValue.coerceIn(0, 3)]) { c.cycle("appIconSize", c.appIconSize, 4) },
                SRow("Uygulama kartı yoğunluğu", "Ekrana sığan kart sayısını dört kademede ayarlar", listOf("Çok sık", "Sık", "Dengeli", "Geniş")[c.appGridSize.intValue.coerceIn(0, 3)]) { c.cycle("appGridSize", c.appGridSize, 4) },
                SRow("Uygulama adlarını göster", "Uygulama simgelerinin altında adlarını göster veya gizle", onOff(c.appShowLabels.value)) { c.setGlobalBool("appShowLabels", c.appShowLabels, !c.appShowLabels.value) },
                SRow("Favori yıldızlarını göster", "Favori uygulama kartlarının köşesindeki yıldız işaretini yönet", onOff(c.appShowFavoriteMarks.value)) { c.setGlobalBool("appShowFavoriteMarks", c.appShowFavoriteMarks, !c.appShowFavoriteMarks.value) },
                SRow("Sistem uygulamalarını gizle", "Yalnızca Tümü sekmesinden ön yüklü sistem uygulamalarını kaldırır; Sistem sekmesini etkilemez", onOff(c.appHideSystemApps.value)) { c.setGlobalBool("appHideSystemApps", c.appHideSystemApps, !c.appHideSystemApps.value) },
                SRow("Yeni uygulama işareti", "Son 7 gün içinde yüklenen uygulama kartlarında YENİ etiketi gösterir", onOff(c.appShowNewBadge.value)) { c.setGlobalBool("appShowNewBadge", c.appShowNewBadge, !c.appShowNewBadge.value) },
                SRow("Kullanım sayacını göster", "Uygulama kartında HayalOS üzerinden kaç kez açıldığını gösterir", onOff(c.appShowUsageCount.value)) { c.setGlobalBool("appShowUsageCount", c.appShowUsageCount, !c.appShowUsageCount.value) },
                SRow("Favorileri öne al", "Uygulama listelerinde favori önceliği", onOff(c.favFirst.value)) { c.flip("favFirst", c.favFirst) },
                SRow("Favorileri yönet", "${store.favorites.size} uygulama", "Aç") { ui.goApps("Favoriler") },
                SRow("Açık / son uygulamaları yönet", "Son kullanılan uygulamalar ve sistemden durdurma", "Aç") { ui.go("recent") },
                SRow("Kullanım geçmişini temizle", "HayalOS sayaçlarını sıfırlar", "Temizle") { showUsageClearConfirm = true },
                SRow("Favorileri temizle", "Favori listesini sıfırlar", "Temizle") { showFavoritesClearConfirm = true },
                SRow("Özel adları sıfırla", "${store.names.size} özel ad", "Sıfırla") { showNamesResetConfirm = true },
                SRow("Icon Studio", "Uygulama simgelerine özel görsel ata", "Aç") { ui.go("icons") },
            ) + hidden.map { app -> SRow(app.label, app.pkg, "Gizliden çıkar") { store.toggleHidden(app.pkg) } }
        }
        5 -> listOf(
            SRow("Dock görünüm stili", "Tema, cam, neon, minimal, macOS, Aurora, Gece ve Kontur görünümleri arasında geçiş yapar", listOf("Tema varsayılanı", "Cam", "Neon", "Minimal", "macOS Dock", "Aurora", "Gece", "Kontur", "Prizma", "Gece Camı", "Titanyum")[dockAppearancePrefs.getInt("visualStyle", 0).coerceIn(0, 10)]) {
                dockAppearancePrefs.edit().putInt("visualStyle", (dockAppearancePrefs.getInt("visualStyle", 0) + 1) % 11).apply()
                dockSettingsRevision++
            },
            SRow("Dock Tümü kısayolu", "Dock üzerindeki tüm uygulamalar düğmesini gösterir veya gizler", if (dockAppearancePrefs.getBoolean("showAllButton", true)) "Açık" else "Kapalı") {
                dockAppearancePrefs.edit().putBoolean("showAllButton", !dockAppearancePrefs.getBoolean("showAllButton", true)).apply()
                dockSettingsRevision++
            },
            SRow("Dikey dock logosu", "Dikey dock'un üst kısmındaki HayalOS logosunu gösterir veya gizler", if (dockAppearancePrefs.getBoolean("showBrandMark", true)) "Açık" else "Kapalı") {
                dockAppearancePrefs.edit().putBoolean("showBrandMark", !dockAppearancePrefs.getBoolean("showBrandMark", true)).apply()
                dockSettingsRevision++
            },
            SRow("Dock ikon çerçevesi ve zemini", "Açıkken simge çevresinde dekoratif halka ve kart zemini gösterilir; kapalıyken ikonu sade, çerçevesiz biçimde gösterir", if (dockAppearancePrefs.getBoolean("showIconRing", true)) "Açık" else "Kapalı") {
                dockAppearancePrefs.edit().putBoolean("showIconRing", !dockAppearancePrefs.getBoolean("showIconRing", true)).apply()
                dockSettingsRevision++
            },
            SRow("Dock uygulama simge şekli", "Dock içindeki uygulama simgelerini yuvarlak, kare, kesik köşe veya yumuşak köşeli yap", listOf("Varsayılan", "Daire", "Kesik köşe", "Kare", "Yumuşak kare")[dockAppearancePrefs.getInt("iconShape", 0).coerceIn(0, 4)]) {
                val p = ctx.getSharedPreferences("hayalos_dock_appearance", android.content.Context.MODE_PRIVATE)
                p.edit().putInt("iconShape", (p.getInt("iconShape", 0) + 1) % 5).apply(); dockSettingsRevision++
            },
            SRow("Dock simge boyutu", "Dock uygulama simgelerini büyüt veya küçült", "${(ctx.getSharedPreferences("hayalos_dock_appearance", android.content.Context.MODE_PRIVATE).getFloat("iconScale", 1f) * 100).toInt()}%") {
                val p = ctx.getSharedPreferences("hayalos_dock_appearance", android.content.Context.MODE_PRIVATE)
                val v = p.getFloat("iconScale", 1f); p.edit().putFloat("iconScale", if (v >= 1.95f) .65f else (v + .15f).coerceAtMost(2f)).apply(); dockSettingsRevision++
            },
            SRow("Dock simge aralığı", "Uygulama simgeleri arasındaki boşluk", "${ctx.getSharedPreferences("hayalos_dock_appearance", android.content.Context.MODE_PRIVATE).getInt("itemGap", 4)} dp") {
                val p = ctx.getSharedPreferences("hayalos_dock_appearance", android.content.Context.MODE_PRIVATE)
                val v = p.getInt("itemGap", 4); p.edit().putInt("itemGap", if (v >= 16) 0 else v + 4).apply(); dockSettingsRevision++
            },
            SRow("Dock uygulama adları", "Simge altında uygulama adlarını göster", if (dockAppearancePrefs.getBoolean("showLabels", false)) "Açık" else "Kapalı") {
                dockAppearancePrefs.edit().putBoolean("showLabels", !dockAppearancePrefs.getBoolean("showLabels", false)).apply(); dockSettingsRevision++
            },
            SRow("Dock arka plan saydamlığı", "Dock zeminini tamamen kaldırabilir veya saydamlaştırabilirsin", "${(dockAppearancePrefs.getFloat("backgroundAlpha", .72f) * 100).toInt()}%") {
                val v = dockAppearancePrefs.getFloat("backgroundAlpha", .72f)
                dockAppearancePrefs.edit().putFloat("backgroundAlpha", if (v >= .95f) 0f else (v + .2f).coerceAtMost(1f)).apply(); dockSettingsRevision++
            },
            SRow("Dock uygulama kaynağı", "Akıllı öneri, favori, son kullanılan, en çok açılan veya tüm uygulama listesini kullanır", dockSourceLabel) {
                val modes = listOf("smart", "favorites", "recent", "popular", "all")
                val next = modes[(modes.indexOf(dockSource).coerceAtLeast(0) + 1) % modes.size]
                dockAppearancePrefs.edit().putString("source", next).apply()
                dockSettingsRevision++
            },
            SRow("Dock uygulama sınırı", "Dock'ta gösterilecek en fazla uygulama sayısını belirler", "$dockMaxItems uygulama") {
                val limits = listOf(4, 6, 8, 9, 10, 12, 16)
                val index = limits.indexOf(dockMaxItems).coerceAtLeast(0)
                dockAppearancePrefs.edit().putInt("maxItems", limits[(index + 1) % limits.size]).apply()
                dockSettingsRevision++
            },
            SRow("Seçili tema Dock satır sayısı", "Şu anki temanın yatay Dock alanını 1, 2 veya 3 satır olarak düzenler", "${advanced.dockRowsFor(activeTheme.id)} satır") {
                val nextRows = advanced.dockRowsFor(activeTheme.id) % 3 + 1
                advanced.changeDockRows(activeTheme.id, nextRows)
                dockSettingsRevision++
            },
            SRow("Dock odak büyümesi", "Kumandayla seçilen simgenin büyüme oranını yatay ve dikey dock'ta ayarlar", "${(dockAppearancePrefs.getFloat("focusScale", 1.10f) * 100).toInt()}%") {
                val options = listOf(1.00f, 1.05f, 1.10f, 1.15f, 1.20f, 1.25f, 1.30f)
                val current = dockAppearancePrefs.getFloat("focusScale", 1.10f)
                val index = options.indexOfFirst { kotlin.math.abs(it - current) < 0.01f }.coerceAtLeast(0)
                dockAppearancePrefs.edit().putFloat("focusScale", options[(index + 1) % options.size]).apply()
                dockSettingsRevision++
            },
            SRow("Dock kenarlığı", "Dock yüzeyinin çevresindeki çerçeveyi gösterir veya gizler", onOff(dockAppearancePrefs.getBoolean("showBorder", true))) {
                dockAppearancePrefs.edit().putBoolean("showBorder", !dockAppearancePrefs.getBoolean("showBorder", true)).apply()
                dockSettingsRevision++
            },
            SRow("Dock köşe yuvarlaklığı", "Dock köşe biçimini otomatik veya 8–44 dp aralığında ayarlar", when (val radius = dockAppearancePrefs.getInt("roundness", -1)) {
                -1 -> "Otomatik"
                else -> "${radius.coerceIn(0, 44)} dp"
            }) {
                val options = listOf(-1, 8, 14, 20, 28, 36, 44)
                val current = dockAppearancePrefs.getInt("roundness", -1)
                val index = options.indexOf(current).coerceAtLeast(0)
                dockAppearancePrefs.edit().putInt("roundness", options[(index + 1) % options.size]).apply()
                dockSettingsRevision++
            },
            SRow("Dock iç boşluğu", "Dock kartının kenar içi boşluğunu ayarlar; otomatik mod tema ölçülerini kullanır", when (val padding = dockAppearancePrefs.getInt("dockPadding", -1)) {
                -1 -> "Otomatik"
                else -> "${padding.coerceIn(0, 32)} dp"
            }) {
                val options = listOf(-1, 4, 8, 12, 16, 20, 24, 28, 32)
                val current = dockAppearancePrefs.getInt("dockPadding", -1)
                val index = options.indexOf(current).coerceAtLeast(0)
                val next = options[(index + 1) % options.size]
                dockAppearancePrefs.edit().putInt("dockPadding", next).putInt("railPadding", if (next < 0) 6 else next).apply()
                dockSettingsRevision++
            },
            SRow("Dock uygulamalarını yönet", "${store.dock.size} özel uygulama • ana ekranda uzun basarak sırala", "Uygulamalar") { ui.goApps("Tümü") },
            SRow("Dock'u varsayılana döndür", "Özel dock sırasını temizle", "Sıfırla") { showDockResetConfirm = true }
        ) + HayalSettingsCatalog.dockDetailedRows(ctx) { label, revert ->
            undoStack.push(label) { revert(); dockSettingsRevision++ }
            undoRevision++
        }.map { row ->
            SRow(row.title, row.desc, row.value) { row.onClick(); dockSettingsRevision++ }
        }
        6 -> listOf(
            SRow("Sinema sahnesi", "Kızıl tema ve sade widget düzeni uygular", "Uygula") { c.applyPreset("cinema") },
            SRow("Oyun sahnesi", "Cyber tema ve belirgin kumanda odağı uygular", "Uygula") { c.applyPreset("game") },
            SRow("Gece sahnesi", "Koyu görünüm ve azaltılmış hareket uygular", "Uygula") { c.applyPreset("night") },
            SRow("Minimal sahne", "Sade ana ekran widget düzeni uygular", "Uygula") { c.applyPreset("minimal") },
            SRow("Tasarruf sahnesi", "Animasyon, açılış efekti ve görsel yükü azaltır", "Uygula") { c.applyPreset("saver") },
            SRow("Varsayılan sahne", "Tema ve temel görünüm tercihlerini varsayılana döndürür", "Uygula") { c.applyPreset("default") },
            SRow("Çalışma sahnesi", "Saat, takvim, favoriler ve temel kısayolları öne çıkarır; eğlence akışlarını gizler", "Uygula") { c.applyPreset("work") },
            SRow("Aile sahnesi", "Hava durumu, takvim, namaz vakitleri ve Kur’an kartlarını birlikte açar", "Uygula") { c.applyPreset("family") },
            SRow("Müzik sahnesi", "Şu an çalıyor ve kaldığın yerden devam et kartlarını öne çıkarır", "Uygula") { c.applyPreset("music") },
            SRow("Seyahat sahnesi", "Hava durumu ve takvim kartlarını öne çıkarır", "Uygula") { c.applyPreset("travel") },
            SRow("Odak sahnesi", "Hareketi ve dikkat dağıtan kartları azaltır; sade ana ekran bırakır", "Uygula") { c.applyPreset("focus") },
            SRow("Okuma sahnesi", "Kur’an, takvim ve saat kartlarını birlikte gösterir", "Uygula") { c.applyPreset("reading") },
            SRow("Sunum sahnesi", "Büyük yazı, yüksek kontrastlı panel ve temiz ana ekran düzeni uygular", "Uygula") { c.applyPreset("presentation") },
        )
        7 -> (listOf(
            SRow("Profiller ve ebeveyn PIN'i", "Ana kullanıcı, çocuk, misafir ve izinli uygulamalar", "Yönet") { ui.go("advanced") },
            SRow("Cihaz güvenliği", "Secure ADB ve HDMI/TV girişlerini cihaz desteğine göre yönet", "Yönet") { ui.go("advanced_security") }
        ) + listOf(
            Triple("video", "Çocuk: video ve yayın uygulamalarını engelle", "YouTube, Netflix ve bilinen video oynatıcı paketlerini çocuk profilinde kapatır"),
            Triple("browser", "Çocuk: web tarayıcılarını engelle", "Chrome, Firefox, Brave ve bilinen tarayıcı paketlerini çocuk profilinde kapatır"),
            Triple("social", "Çocuk: sosyal ağları engelle", "Bilinen sosyal ağ uygulamalarının çocuk profilinde açılmasını engeller"),
            Triple("stores", "Çocuk: uygulama mağazalarını engelle", "Play Store ve bilinen üretici mağazalarını çocuk profilinde kapatır"),
            Triple("settings", "Çocuk: sistem ayarlarını engelle", "Android ve Android TV sistem ayarları uygulamalarını çocuk profilinde kapatır"),
            Triple("messaging", "Çocuk: mesajlaşma uygulamalarını engelle", "Bilinen mesajlaşma uygulamalarını çocuk profilinde kapatır"),
            Triple("files", "Çocuk: dosya yöneticilerini engelle", "Bilinen dosya yöneticilerinin çocuk profilinde açılmasını engeller"),
            Triple("vpn", "Çocuk: VPN uygulamalarını engelle", "Bilinen VPN uygulamalarının çocuk profilinde açılmasını engeller"),
            Triple("shopping", "Çocuk: alışveriş uygulamalarını engelle", "Bilinen alışveriş ve pazar yeri uygulamalarının açılmasını engeller"),
            Triple("games", "Çocuk: oyun uygulamalarını engelle", "Bilinen mobil oyunların çocuk profilinde açılmasını engeller"),
            Triple("music", "Çocuk: müzik uygulamalarını engelle", "Bilinen müzik ve ses akışı uygulamalarını kapatır"),
            Triple("finance", "Çocuk: finans uygulamalarını engelle", "Bilinen ödeme, yatırım ve kripto uygulamalarını kapatır")
        ).map { (key, title, description) ->
            SRow(title, description, onOff(advanced.childCategoryBlocked(key))) {
                advanced.toggleChildCategory(key)
            }
        })
        8 -> listOf(
            SRow("Kumanda tuş eşleme", "Desteklenen özel tuşlara kısa, uzun ve çoklu basış eylemi ata", "Yönet") { ui.go("advanced_remote") },
            SRow("Tuş test ekranı", "Tuş kodu ve scancode değerlerini görüntüleyerek kumanda tuşlarını sınar", "Test et") { ui.go("keytest") },
            SRow("Odak görünümü", "Launcher genelinde kumanda ile seçilen öğenin vurgulama biçimi", focusStyleNames[focusStyle]) { cycleFocusPreference("style", focusStyle) },
            SRow("Odak rengi", "Seçili öğenin çerçeve, dolgu ve alt vurgu rengini belirler", focusColorNames[focusColor]) { cycleFocusPreference("color", focusColor) },
            SRow("Odak çerçeve kalınlığı", "Kumanda odağı çerçevesinin görünür kalınlığını ayarlar", focusBorderThicknessNames[focusBorderThickness]) { cycleFocusPreference("borderThickness", focusBorderThickness) },
            SRow("Buton arka planı", "Ana ekran ve menü butonlarının normal durumdaki zemin stilini belirler", focusSurfaceNames[focusSurface]) { cycleFocusPreference("surface", focusSurface) },
            SRow("Odak belirginliği", "Odak rengi ve dolgu yoğunluğunu tüm ekranlarda ayarlar", focusIntensityNames[focusIntensity]) { cycleFocusPreference("intensity", focusIntensity) },
            SRow("Odak büyümesi", "Seçilen öğenin odaklandığında ne kadar büyüyeceğini belirler", focusScaleNames[focusScale]) { cycleFocusPreference("scale", focusScale) },
            SRow("Odak geçiş hızı", "Kumanda odağının yeni öğeye geçerken ne kadar hızlı yumuşayacağını ayarlar", focusSpeedNames[focusSpeed]) { cycleFocusPreference("speed", focusSpeed) },
            SRow("Odak varsayılanları", "İnce çerçeve, dengeli vurgu, çok hafif büyüme, tema rengi ve dengeli geçiş ayarlarını uygular", "Sıfırla") {
                FocusAppearanceState.reset(ctx)
                focusSettingsRevision++
            }
        )
        9 -> listOf(
            SRow("Medya ses seviyesi profili", "Standart, sinema, gece, diyalog veya müzik için sistem medya ses düzeyini seçer; ekolayzır değildir", advanced.soundProfile) { val choices = listOf("standard", "cinema", "night", "dialogue", "music"); val next = choices[(choices.indexOf(advanced.soundProfile) + 1).mod(choices.size)]; advanced.setSoundProfile(ctx, next) },
            SRow("Standart profil ses seviyesi", "Standart ses profili etkin olduğunda cihaz medya sesini bu yüzdeye ayarlar", "$soundStandardLevel%") {
                advanced.setSoundLevel(ctx, "standard", if (soundStandardLevel >= 100) 10 else soundStandardLevel + 10); soundSettingsRevision++
            },
            SRow("Sinema profil ses seviyesi", "Sinema profili etkin olduğunda cihaz medya sesini bu yüzdeye ayarlar", "$soundCinemaLevel%") {
                advanced.setSoundLevel(ctx, "cinema", if (soundCinemaLevel >= 100) 10 else soundCinemaLevel + 10); soundSettingsRevision++
            },
            SRow("Gece profil ses seviyesi", "Gece profili için düşük ses sınırını belirler", "$soundNightLevel%") {
                advanced.setSoundLevel(ctx, "night", if (soundNightLevel >= 100) 10 else soundNightLevel + 10); soundSettingsRevision++
            },
            SRow("Diyalog profil ses seviyesi", "Konuşma odaklı profil etkin olduğunda kullanılacak medya sesini ayarlar", "$soundDialogueLevel%") {
                advanced.setSoundLevel(ctx, "dialogue", if (soundDialogueLevel >= 100) 10 else soundDialogueLevel + 10); soundSettingsRevision++
            },
            SRow("Müzik profil ses seviyesi", "Müzik profili etkin olduğunda kullanılacak medya sesini ayarlar", "$soundMusicLevel%") {
                advanced.setSoundLevel(ctx, "music", if (soundMusicLevel >= 100) 10 else soundMusicLevel + 10); soundSettingsRevision++
            },
            SRow("Açılış sesi", "HayalOS açılırken kısa ses efektini çalar veya susturur", onOff(advanced.bootSound)) { advanced.changeBootSound(!advanced.bootSound) },
            SRow("Açılış animasyonu", "İsteğe bağlı kısa HayalOS animasyonu; kapalıyken ana ekran gecikmeden açılır", onOff(advanced.bootAnimation)) { advanced.changeBootAnimation(!advanced.bootAnimation) },
        )
        10 -> listOf(
            SRow("İlk kurulum rehberi", "HayalOS kurulum adımlarını, bileşenleri ve izinleri yeniden gözden geçir.", "Aç") { ui.go("setup") },
            SRow("İzin ve erişim merkezi", "Mikrofon, bildirim, konum, medya ve özel sistem izinlerini tek yerden görüntüle ve yönet", "Yönet") { ui.go("permissions") },
            SRow("Bildirim merkezi", "${HayalNotificationListener.items.size} bildirimi HayalOS içinde görüntüler", "Aç") { ui.go("notif") },
            SRow("Ekran üstü bildirim kartı", "Yeni bildirim geldiğinde TV ve mobil ekranda kısa önizleme gösterir", onOff(headsUpEnabled)) {
                notificationPrefs.edit().putBoolean("heads_up_enabled", !headsUpEnabled).apply()
                notificationSettingsRevision++
            },
            SRow("Bildirim kartı süresi", "Ekran üstü bildirim kartının açık kalacağı süre", "$notificationDuration saniye") {
                val options = listOf(3, 5, 6, 8, 10, 12, 15)
                val index = options.indexOf(notificationDuration).coerceAtLeast(0)
                notificationPrefs.edit().putInt("duration_seconds", options[(index + 1) % options.size]).apply()
                notificationSettingsRevision++
            },
            SRow("Bildirim uygulama simgesi", "Ekran üstü kartında uygulama simgesini veya bildirim görselini gösterir", onOff(notificationIconVisible)) {
                notificationPrefs.edit().putBoolean("show_app_icon", !notificationIconVisible).apply()
                notificationSettingsRevision++
            },
            SRow("Bildirim metin önizlemesi", "Ekran üstü kartında bildirim gövdesini gösterir veya gizler", onOff(notificationBodyVisible)) {
                notificationPrefs.edit().putBoolean("show_body_preview", !notificationBodyVisible).apply()
                notificationSettingsRevision++
            },
            SRow("Bildirim kartı konumu", "Ekran üstü bildirim kartının ekranda açılacağı köşeyi seçer", when (notificationCardPosition) {
                "top_start" -> "Sol üst"
                "bottom_start" -> "Sol alt"
                "bottom_end" -> "Sağ alt"
                else -> "Sağ üst"
            }) {
                val positions = listOf("top_end", "top_start", "bottom_end", "bottom_start")
                val index = positions.indexOf(notificationCardPosition).coerceAtLeast(0)
                notificationPrefs.edit().putString("card_position", positions[(index + 1) % positions.size]).apply()
                notificationSettingsRevision++
            },
            SRow("Bildirim kartı saydamlığı", "Kart zeminini %65 ile %100 arasında ayarlar", "$notificationCardOpacity%") {
                val values = listOf(65, 75, 85, 95, 100)
                val index = values.indexOf(notificationCardOpacity).coerceAtLeast(0)
                notificationPrefs.edit().putInt("card_opacity", values[(index + 1) % values.size]).apply()
                notificationSettingsRevision++
            },
            SRow("Bildirim metin satır sınırı", "Önizlemede gösterilecek en fazla bildirim gövdesi satırını belirler", "$notificationBodyMaxLines satır") {
                val next = if (notificationBodyMaxLines >= 4) 1 else notificationBodyMaxLines + 1
                notificationPrefs.edit().putInt("body_max_lines", next).apply()
                notificationSettingsRevision++
            },
            SRow("Uygulama bildirim kanalları", "HayalOS bildirim kategorilerini ve uygulama bildirim iznini Android üzerinden yönet", "Yönet") {
                openSystemSettingsSafe(
                    ctx,
                    primaryAction = Settings.ACTION_APP_NOTIFICATION_SETTINGS,
                    helpOnFailure = "Uygulama bildirim kanalları ekranı açılamadı."
                )
            },
            SRow("Cihazın tüm bildirim ayarları", "TV'deki diğer uygulamaların bildirim davranışlarını Android üzerinden yönetir", "Android ayarları") {
                openSystemSettingsSafe(
                    ctx,
                    primaryAction = "android.settings.NOTIFICATION_SETTINGS",
                    extraActions = listOf(Settings.ACTION_APP_NOTIFICATION_SETTINGS),
                    helpOnFailure = "Cihaz bildirim ayarları ekranı bulunamadı."
                )
            }
        )
        11 -> emptyList()
        12 -> listOf(
            SRow("Güncelleme Merkezi", "Yeni sürümleri uygulama içinden kontrol et, yenilikleri incele ve güvenli biçimde güncelle", "Aç") { ui.go("update") },
            SRow("Otomatik güncelleme kontrolü", "İnternet varken yeni HayalOS yayınlarını arka planda kontrol eder", onOff(automaticUpdateCheck)) {
                automaticUpdateCheck = !automaticUpdateCheck
                HayalUpdateManager.setAutomaticCheck(ctx, automaticUpdateCheck)
            },
            SRow("Güncelleme kontrol sıklığı", "Yeni sürüm kontrolünü WorkManager ile seçilen aralıkta planlar", "$updateCheckInterval dakika") {
                val options = listOf(15, 30, 60, 180, 360, 720, 1440)
                val index = options.indexOf(updateCheckInterval).coerceAtLeast(0)
                HayalUpdateManager.setCheckIntervalMinutes(ctx, options[(index + 1) % options.size])
                updateSettingsRevision++
            },
            SRow("Yalnızca Wi-Fi ile denetle", "Etkinse güncelleme kontrolü ölçülü/mobil bağlantıda çalışmaz", onOff(updateWifiOnly)) {
                HayalUpdateManager.setWifiOnly(ctx, !updateWifiOnly)
                updateSettingsRevision++
            },
            SRow("Yeni sürüm bildirimi", "Yeni HayalOS sürümü bulunduğunda bildirim gösterir", onOff(updateNotifications)) {
                HayalUpdateManager.setNotificationsEnabled(ctx, !updateNotifications)
                updateSettingsRevision++
            },
            SRow("Uygulama açılışında kontrol", "Otomatik kontrol açıkken launcher başlarken bir kez sürüm arar", onOff(updateCheckOnStartup)) {
                HayalUpdateManager.setCheckOnStartup(ctx, !updateCheckOnStartup)
                updateSettingsRevision++
            },
        )
        13 -> listOf(
            SRow("Otomatik şifreli yedekleme","Bulut eşitlemesi destekleyen belge sağlayıcısı veya yerel klasör seç; parola yalnız cihazda şifreli saklanır",if(HayalCloudBackup.enabled(ctx))"Klasörü değiştir" else "Kur"){cloudFolderPicker.launch(null)},
            SRow("Yedekleme sıklığı","Otomatik yedek internet bağlantısı varken planlanır",if(HayalCloudBackup.interval(ctx)==1L)"Günlük" else "Haftalık"){HayalCloudBackup.setInterval(ctx);backupSettingsRevision++},
            SRow("Şimdi yedekle",cloudStatus,"Başlat"){if(HayalCloudBackup.enabled(ctx)){HayalCloudBackup.now(ctx);cloudStatus="Yedekleme sırada"}else cloudFolderPicker.launch(null)},
            SRow("Yedek geçmişi","Bu cihazın doğruladığı son 20 dosya","Göster"){cloudHistory=true},
            SRow("Otomatik yedeklemeyi kapat","Oluşturulan yedek dosyaları silinmez","Kapat"){HayalCloudBackup.disable(ctx);backupSettingsRevision++;cloudStatus=HayalCloudBackup.status(ctx)},
            SRow("Google Drive appData bağlantısı", driveStatus, if(driveAccessToken==null)"Bağlan" else "Yeniden bağlan") { requestDriveAccess("NONE") },
            SRow("Drive yedeklerini listele", "Yalnızca uygulamanın gizli appDataFolder alanı okunur", "${driveFiles.size} yedek") {
                val token=driveAccessToken
                if(token!=null)loadDriveBackups(token) else requestDriveAccess("LIST")
            },
            SRow("Drive’a şifreli yedek yükle", "AES-256-GCM/PBKDF2 şifreli HayalOS yedeği; parola Google’a gönderilmez", "Yükle") {
                if(driveAccessToken!=null){driveUploadRequested=true;cloudPassword=""}else requestDriveAccess("UPLOAD")
            },
            SRow("Ayarları dışa aktar", "Seçtiğin kategorileri JSON dosyası olarak cihazında istediğin konuma kaydet", "Dosya oluştur") { backupExportLauncher.launch("HayalOS-Yedek.json") },
            SRow("Widget yerleşimini yedekle", "Widget boyutu, sırası, görünürlüğü ve tema yerleşimini yedeğe ekler", onOff(backupWidgets)) { toggleBackupOption("include_widgets", backupWidgets) },
            SRow("Namaz ve Kur'an ayarlarını yedekle", "Şehir, vakit ve ilgili tercihleri yedeğe ekler", onOff(backupPrayer)) { toggleBackupOption("include_prayer", backupPrayer) },
            SRow("Güncelleme tercihlerini yedekle", "Otomatik kontrol ve güncelleme tercihlerini yedeğe ekler", onOff(backupUpdates)) { toggleBackupOption("include_updates", backupUpdates) },
            SRow("Ana ekran ve kişiselleştirme ayarlarını yedekle", "Dock, raflar, üst menü, simge halkaları, kumanda odağı, bildirim görünümü ve HayTv Player tercihlerini yedeğe ekler", onOff(backupDock)) { toggleBackupOption("include_dock", backupDock) },
            SRow("Özel simgeleri yedekle", "Icon Studio ile kaydedilen simge görsellerini ve eşleştirmelerini yedeğe ekler", onOff(backupIcons)) { toggleBackupOption("include_icons", backupIcons) },
            SRow("Devam et medya tercihlerini yedekle", "Kaldığın yerden devam et kartının desteklenen kayıtlarını yedeğe ekler", onOff(backupContinue)) { toggleBackupOption("include_continue", backupContinue) },
            SRow("İçerik güncelleme tercihlerini yedekle", "Akış kataloglarının yerel kontrol tercihlerini yedeğe ekler; indirilen medya dosyaları eklenmez", onOff(backupContentUpdates)) { toggleBackupOption("include_content_updates", backupContentUpdates) },
            SRow("Yedekten geri yükle", "Dosyalar, USB bellek veya bulut depolamadan HayalOS JSON yedeğini seç", "Dosya seç") { backupImportLauncher.launch(arrayOf("application/json", "text/*", "application/octet-stream")) },
        ) + driveFiles.map { file ->
            SRow("Drive yedeği: ${file.name}", "${file.sizeBytes} bayt • ${file.modifiedTime}", "Geri yükle") {
                if(driveAccessToken!=null){driveRestoreFile=file;cloudPassword=""}else requestDriveAccess("RESTORE:${file.id}")
            }
        }
        15 -> emptyList()
        16 -> listOf(
            SRow("Bluetooth aksesuar ve kulaklık eşleme", "Bluetooth kumanda, kulaklık, hoparlör ve gamepad cihazlarını Android ayarlarında yönet", "Bluetooth") { ui.system(Settings.ACTION_BLUETOOTH_SETTINGS) },
            SRow("Fiziksel klavye ve harici giriş düzeni", "Bağlı USB veya Bluetooth klavye düzeni ve yardımcı tuş tercihlerini aç", "Klavye") { ui.system(Settings.ACTION_HARD_KEYBOARD_SETTINGS) },
            SRow("Harici bellek ve USB depolama", "Takılı USB disk ve bellek kartı birimlerini Android depolama yöneticisinde gör", "USB / Kart") { ui.system(Settings.ACTION_MEMORY_CARD_SETTINGS) },
            SRow("HDMI ve TV giriş kaynakları", "TV/HDMI giriş listesini ve güvenli cihaz erişimini aç", "HDMI / TV") { ui.go("advanced_security") },
            SRow("Altyazı ve sistem erişilebilirlik tercihleri", "Android TV genel altyazı stili ve yardımcı aksesuar erişimini aç", "Altyazı") { ui.system(Settings.ACTION_CAPTIONING_SETTINGS) }
        )
        14 -> listOf(
            SRow(
                "Varsayılan ana ekran uygulaması",
                if (isHayalOsDefaultHome(ctx)) "HayalOS şu anda varsayılan HOME uygulaması." else "Home tuşu ve cihaz açılışında HayalOS'u kullan.",
                if (isHayalOsDefaultHome(ctx)) "Etkin" else "Seç"
            ) { requestHayalOsHomeRole(ctx) },
            SRow("Modül ve bileşen merkezi", "Modülleri aç/kapat; ses, PDF, çeviri ve OCR bileşenlerini yönet", "Yönet") { ui.go("modules") },
            SRow("Android görüntü ayarları", "Ekran çözünürlüğü, yazı ölçeği ve görüntü davranışını açar", "Aç") { ui.system(Settings.ACTION_DISPLAY_SETTINGS) },
            SRow("Android ağ ayarları", "Wi‑Fi, Ethernet ve bağlantı durumunu Android ayarlarında yönetir", "Aç") { ui.system(Settings.ACTION_WIFI_SETTINGS) },
            SRow("Tarih ve saat", "Sistem saati, tarih, saat dilimi ve otomatik zaman ayarlarını açar", "Aç") { ui.system(Settings.ACTION_DATE_SETTINGS) },
            SRow("Dil ve bölge", "Sistem dili ve bölgesel tercihleri Android ayarlarında yönetir", "Aç") { ui.system(Settings.ACTION_LOCALE_SETTINGS) },
            SRow("Klavye ve giriş yöntemleri", "TV klavyesi, ekran klavyesi ve giriş yöntemlerini yönetir", "Aç") { ui.system(Settings.ACTION_INPUT_METHOD_SETTINGS) },
            SRow("Pil tasarrufu", "Desteklenen cihazlarda enerji tasarrufu ve pil kullanım ayarlarını açar", "Aç") { ui.system(Settings.ACTION_BATTERY_SAVER_SETTINGS) },
            SRow("Güvenlik ve ekran kilidi", "Cihaz güvenliği, kilit ve güvenilirlik ayarlarını Android'de açar", "Aç") { ui.system(Settings.ACTION_SECURITY_SETTINGS) },
            SRow("Depolama yönetimi", "Dahili depolama alanı ve kullanılan alan ayrıntılarını gösterir", "Aç") { ui.system(Settings.ACTION_INTERNAL_STORAGE_SETTINGS) },
            SRow("Geliştirici seçenekleri", "Yalnızca geliştirici araçlarını destekleyen cihazlarda açılır", "Aç") { ui.system(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS) },
            SRow("Cihaz hakkında", "Android sürümü, model ve cihaz yazılımı bilgilerini açar", "Aç") { ui.system(Settings.ACTION_DEVICE_INFO_SETTINGS) },
            SRow("Varsayılan uygulamalar", "Varsayılan açıcı, tarayıcı ve desteklenen sistem uygulamalarını yönetir", "Aç") { ui.system(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS) },
            SRow("Hesap eşitleme", "Cihazda kayıtlı hesapların senkronizasyon ayarlarını açar", "Aç") { ui.system(Settings.ACTION_SYNC_SETTINGS) },
            SRow("Kablosuz ekran ve yayın", "Desteklenen Android cihazlarda kablosuz ekran ve yayın bağlantılarını yönetir", "Yayın ayarları") { ui.system(Settings.ACTION_CAST_SETTINGS) },
            SRow("Gizlilik ve izin denetimi", "Android gizlilik paneli ve uygulama veri erişimi kontrollerini açar", "Gizlilik") {
                ui.system(if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) Settings.ACTION_PRIVACY_SETTINGS else Settings.ACTION_SECURITY_SETTINGS)
            },
            SRow("Veri kullanımı", "Desteklenen cihazlarda mobil ağ ve veri kullanım ayrıntılarını görüntüler", "Veri kullanımı") {
                ui.system(if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) Settings.ACTION_DATA_USAGE_SETTINGS else Settings.ACTION_WIRELESS_SETTINGS)
            },
            SRow("Ekran koruyucu ayarları", "Android TV'nin uyku ve ekran koruyucu seçeneklerini açar", "Aç") { ui.system(Settings.ACTION_DREAM_SETTINGS) },
            SRow(
                "Çökme ve tanılama raporu",
                if (HayalDiagnostics.hasCrashReport(ctx)) "Son uygulama kapanmalarının nedeni ve hata kaydını paylaş. Rapor yalnızca sen dokunduğunda paylaşılır." else "Henüz kayıtlı çökme raporu yok. Canlı TV kapanırsa HayalOS'u yeniden açıp bu raporu paylaş.",
                if (HayalDiagnostics.hasCrashReport(ctx)) "Raporu paylaş" else "Kayıt yok"
            ) {
                if (HayalDiagnostics.hasCrashReport(ctx)) {
                    runCatching {
                        HayalDiagnostics.setShareConsent(ctx, true)
                        ctx.startActivity(HayalDiagnostics.createShareIntent(ctx))
                    }.onFailure {
                        Toast.makeText(ctx, "Tanılama raporu paylaşılamadı: ${it.message.orEmpty()}", Toast.LENGTH_LONG).show()
                    }
                } else {
                    Toast.makeText(ctx, "Önce uygulamayı yeniden aç; kapanma kaydı burada oluşacak.", Toast.LENGTH_LONG).show()
                }
            },
            SRow("İlk kurulum sihirbazı", "10 adımlı animasyonlu kurulum, donanım tanıma, izinler ve bileşen yöneticisini yeniden aç", "Başlat") { ui.go("setup") },
            SRow("İzinler ve sistem erişimleri", "Tüm Android izinlerini, destek durumlarını ve gizlilik açıklamalarını denetle", "Yönet") { ui.go("permissions") },
            SRow("Performance Lab ve sistem durumu", "RAM, açılış süresi, performans profili ve cihaz tanılama", "Aç") { ui.go("perf") },
            SRow("HayalOS kullanım kılavuzu", "Tüm özellikler, ayarlar ve kumanda kullanımı adım adım", "Aç") { ui.go("guide") },
            SRow("Hakkımızda, iletişim ve geri bildirim", deviceName() + " • Android " + Build.VERSION.RELEASE + " • Sürüm, hata bildirimi ve bağlantılar", "Aç") { ui.go("about") },
            SRow("Görünüm ve launcher ayarlarını sıfırla", "Tema, widget görünümü, Dock görünümü, raf, üst menü, odak ve ayar ekranı tercihlerini varsayılana döndürür. Favoriler, uygulama sırası, kişisel kaynaklar ve PIN korunur.", "Sıfırla") { showSettingsResetConfirm = true }
        )
        18 -> listOf(
            SRow("HayCast • Telefon bağlantısı", "QR kodla telefonu HayCast'a bağla; kumanda, TV ekranı, uygulamalar, Player ve medya aktarımı izinlerini yönet.", "Bağlan") { ui.go("phone_edit") },
            SRow("HayCast • Bağlantı güvenliği", "Eşleştirme isteğini TV'de onayla, izinleri ayrı ayrı seç, QR anahtarını yenile veya aktif oturumu kapat.", "Güvenlik") { ui.go("phone_edit") }
        )
        19 -> tabCatalog19.map { row -> SRow(row.title, row.desc, row.value) { row.onClick(); catalogRevision19++ } }
        20 -> tabCatalog20.map { row -> SRow(row.title, row.desc, row.value) { row.onClick(); catalogRevision20++ } }
        21 -> tabCatalog21.map { row -> SRow(row.title, row.desc, row.value) { row.onClick(); catalogRevision21++ } }
        else -> emptyList()
    }
    val rows = rowsForTab(tab)
    val tabCountMap = remember(tabCatalog19.size, tabCatalog20.size, tabCatalog21.size, all.size, store.hidden.size, driveFiles.size) {
        mapOf(
            1 to 12, 2 to 7, 19 to tabCatalog19.size, 20 to tabCatalog20.size,
            3 to 5 + HayalWidgetKeys.size, 4 to 16 + all.count { it.pkg in store.hidden },
            5 to 24, 6 to 13, 7 to 14, 8 to 10, 9 to 8, 21 to tabCatalog21.size,
            10 to 12, 12 to 6, 13 to 17 + driveFiles.size, 14 to 25, 16 to 5, 18 to 2
        )
    }
    val totalIndexedCount = remember(tabCountMap) { tabCountMap.values.sum() }

    CompositionLocalProvider(LocalFocusSection provides if (settingQuery.isBlank()) "settings_$tab" else "settings_search") {
    BoxWithConstraints(Modifier.fillMaxSize().background(homeBackgroundBrush(activeTheme))) {
        if (activeTheme.isArtReferenceTheme() || activeTheme.id in SignatureSkins) UnifiedHomeBackdrop(activeTheme)
        val compact = maxWidth < 720.dp
        val shortLandscape = maxHeight < 390.dp
        val artSettingsSidebar = maxWidth >= 720.dp || (shortLandscape && maxWidth >= 610.dp)
        val portrait = maxHeight > maxWidth && compact
        var showCategories by rememberSaveable { mutableStateOf(true) }
        val categoriesOnly = portrait && showCategories && settingQuery.isBlank()
        fun goBack() {
            when {
                settingQuery.isNotBlank() -> settingQuery = ""
                portrait && !showCategories -> showCategories = true
                else -> onBack()
            }
        }
        androidx.activity.compose.BackHandler(enabled = portrait && !showCategories) { goBack() }
        val scaleSpec = LocalDisplayScale.current
        val horizontalPadding = if (shortLandscape) 8.dp else if (compact) 12.dp else (scaleSpec.safeHorizontalPaddingDp / 2 + 10).coerceIn(18, 34).dp
        val activeSubcategories = settingsGroups.getOrNull(mainGroup)?.second.orEmpty()
            .mapNotNull { id -> visibleTabs.firstOrNull { it.first == id } }
        val query = settingQuery.trim()
        androidx.activity.compose.BackHandler(enabled = query.isNotEmpty()) { settingQuery = "" }
        val filteredRows = if (query.isNotEmpty()) {
            val globalIndex = visibleTabs.flatMap { (tabId, tabLabel) ->
                rowsForTab(tabId).map { row ->
                    IndexedSettingRow(tabId, tabLabel, row.title, row.desc, row.value) {
                        // Do not persist a different view mode just to reveal an advanced result.
                        if (SettingsCenterStore.isAdvancedOnlyRow(row.title)) {
                            settingsViewMode = SettingsViewMode.ADVANCED
                        }
                        settingsQuickFilter = "all"
                        settingsAreaScope = SettingsAppearanceScopes.ALL
                        showCategories = false
                        settingQuery = ""
                        tab = tabId
                        jumpTitle = row.title
                    }
                }
            }
            SettingsCenterStore.filterRows(globalIndex, query, settingsViewMode).map { r ->
                val prefix = if (r.tabId != tab) "[${r.tabLabel}] " else ""
                SRow(prefix + r.title, r.desc, "Ayara git", r.onClick)
            }
        } else {
            rows.filter { row ->
                SettingsAppearanceScopes.matches(tab, settingsAreaScope, row.title) &&
                    (settingsViewMode == SettingsViewMode.ADVANCED || !SettingsCenterStore.isAdvancedOnlyRow(row.title))
            }
        }
        val activeTabTitle = if (settingQuery.trim().isNotEmpty()) "Tüm ayarlarda ara: \"${settingQuery.trim()}\""
            else visibleTabs.firstOrNull { it.first == tab }?.second ?: "Ayarlar"
        val isTabFavorite = tab in favoriteSettingTabs
        val lastUndoLabel = remember(undoRevision) { undoStack.peekLabel() }

        Column(
            Modifier.fillMaxSize().padding(horizontal = horizontalPadding, vertical = if (shortLandscape) 3.dp else 14.dp),
            verticalArrangement = Arrangement.spacedBy(if (shortLandscape) 4.dp else 9.dp)
        ) {
            Row(
                Modifier.fillMaxWidth().height(if(shortLandscape)42.dp else 46.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
                    Text("Ayarlar", color = homeInk(activeTheme), fontFamily = artTitleFont(activeTheme),
                        fontSize = if (shortLandscape) 13.sp else 19.sp,
                        fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (!shortLandscape) Text("${android.os.Build.MODEL}  ·  Android ${android.os.Build.VERSION.RELEASE}  ·  $totalIndexedCount ayar",
                        color = homeMuted(activeTheme), fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                FocusBox(Modifier.height(42.dp).width(54.dp), RoundedCornerShape(12.dp), onClick = { goBack() }) { focused ->
                    Text("Geri", color = if (focused) homeFocus(activeTheme) else homeInk(activeTheme), fontSize = 12.sp)
                }
                val (settingsSearchEditing, settingsKeyboardGate) = rememberTvKeyboardGate()
                OutlinedTextField(value=settingQuery,onValueChange={settingQuery=it},readOnly=!settingsSearchEditing,
                    modifier=Modifier.width(if(compact)120.dp else 200.dp).height(40.dp).testTag("settings-search").then(settingsKeyboardGate),
                    singleLine=true,placeholder={Text("Ayar ara",color=homeMuted(activeTheme),fontSize=11.sp)},
                    textStyle=androidx.compose.ui.text.TextStyle(fontSize=11.sp),
                    colors=OutlinedTextFieldDefaults.colors(focusedTextColor=homeInk(activeTheme),unfocusedTextColor=homeInk(activeTheme),focusedBorderColor=LocalTheme.current.hues.a,unfocusedBorderColor=hayalOutline(activeTheme)))
                if(settingQuery.isNotBlank())FocusBox(Modifier.minimumInteractiveComponentSize().size(34.dp),RoundedCornerShape(7.dp),onClick={settingQuery=""}){Icon(Icons.Rounded.Close,"Aramayı temizle",tint=homeInk(activeTheme),modifier=Modifier.size(16.dp))}
            }

            // Undo and view-mode controls must remain reachable on short landscape screens.
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().height(if (shortLandscape) 31.dp else 34.dp)
            ) {
                if (lastUndoLabel != null) {
                    item {
                        FocusBox(Modifier.height(30.dp), RoundedCornerShape(8.dp), onClick = {
                            val undone = undoStack.popAndUndo()
                            undoRevision++
                            if (undone != null) {
                                activeUndoToast?.cancel()
                                activeUndoToast = Toast.makeText(ctx, "Geri alındı: $undone", Toast.LENGTH_SHORT).also { it.show() }
                            }
                        }) { focused ->
                            Row(Modifier.fillMaxHeight().background(activeTheme.hues.a.copy(alpha = if (focused) .34f else .18f)).border(1.dp, activeTheme.hues.a, RoundedCornerShape(8.dp)).padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Rounded.Refresh, null, tint = homeInk(activeTheme), modifier = Modifier.size(14.dp))
                                Text("Geri al: $lastUndoLabel", color = homeInk(activeTheme), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                item {
                    FocusBox(Modifier.height(30.dp), RoundedCornerShape(8.dp), onClick = {
                        val next = if (settingsViewMode == SettingsViewMode.ADVANCED) SettingsViewMode.BASIC else SettingsViewMode.ADVANCED
                        settingsViewMode = next
                        SettingsCenterStore.setViewMode(ctx, next)
                    }) { focused ->
                        Row(Modifier.fillMaxHeight().background(hayalSurfaceBrush(activeTheme, focused)).border(1.dp, hayalOutline(activeTheme, focused), RoundedCornerShape(8.dp)).padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Rounded.Tune, null, tint = activeTheme.hues.a, modifier = Modifier.size(14.dp))
                            Text("Görünüm: ${settingsViewMode.label}", color = homeInk(activeTheme), fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                item {
                    FocusBox(Modifier.height(30.dp), RoundedCornerShape(8.dp), onClick = {
                        favoriteSettingTabs = SettingsCenterStore.toggleFavoriteTab(ctx, tab)
                    }) { focused ->
                        Row(Modifier.fillMaxHeight().background(hayalSurfaceBrush(activeTheme, focused || isTabFavorite)).border(1.dp, hayalOutline(activeTheme, focused || isTabFavorite), RoundedCornerShape(8.dp)).padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(if (isTabFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder, null, tint = if (isTabFavorite) Color(0xFFFFD166) else homeMuted(activeTheme), modifier = Modifier.size(14.dp))
                            Text(if (isTabFavorite) "Favoride" else "Favoriye ekle", color = homeInk(activeTheme), fontSize = 10.sp)
                        }
                    }
                }
                if (favoriteSettingTabs.isNotEmpty()) {
                    item {
                        FocusBox(Modifier.height(30.dp), RoundedCornerShape(8.dp), onClick = {
                            settingsQuickFilter = if (settingsQuickFilter == "fav") "all" else "fav"
                        }) { focused ->
                            Row(Modifier.fillMaxHeight().background(hayalSurfaceBrush(activeTheme, focused || settingsQuickFilter == "fav")).border(1.dp, hayalOutline(activeTheme, focused || settingsQuickFilter == "fav"), RoundedCornerShape(8.dp)).padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("Favoriler (${favoriteSettingTabs.size})", color = homeInk(activeTheme), fontSize = 10.sp)
                            }
                        }
                    }
                }
                if (recentSettingTabs.isNotEmpty()) {
                    item {
                        FocusBox(Modifier.height(30.dp), RoundedCornerShape(8.dp), onClick = {
                            settingsQuickFilter = if (settingsQuickFilter == "recent") "all" else "recent"
                        }) { focused ->
                            Row(Modifier.fillMaxHeight().background(hayalSurfaceBrush(activeTheme, focused || settingsQuickFilter == "recent")).border(1.dp, hayalOutline(activeTheme, focused || settingsQuickFilter == "recent"), RoundedCornerShape(8.dp)).padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("Son kullanılanlar", color = homeInk(activeTheme), fontSize = 10.sp)
                            }
                        }
                    }
                }
                item {
                    FocusBox(Modifier.height(30.dp), RoundedCornerShape(8.dp), onClick = { ui.go("guide") }) { focused ->
                        Row(Modifier.fillMaxHeight().background(hayalSurfaceBrush(activeTheme, focused)).border(1.dp, hayalOutline(activeTheme, focused), RoundedCornerShape(8.dp)).padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Rounded.Info, null, tint = activeTheme.hues.a, modifier = Modifier.size(14.dp))
                            Text("Yardım", color = homeInk(activeTheme), fontSize = 10.sp)
                        }
                    }
                }
            }

            if (categoriesOnly) {
                LazyColumn(Modifier.weight(1f).fillMaxWidth().testTag("settings-groups"), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(settingsGroups.size) { index ->
                        val group = settingsGroups[index]
                        val count = group.second.sumOf { tabCountMap[it] ?: 0 }
                        SettingsCategoryItem("${group.first} ($count)", mainGroup == index,
                            Modifier.fillMaxWidth().height(54.dp).testTag("settings-group-$index")) {
                            settingsQuickFilter = "all"
                            openSettingsGroup(index)
                            showCategories = false
                        }
                    }
                }
            }
            if (!artSettingsSidebar && !portrait) LazyRow(
                horizontalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 9.dp),
                contentPadding = PaddingValues(end = 4.dp),
                modifier = Modifier.fillMaxWidth().height(if (shortLandscape) 31.dp else if (compact) 48.dp else 56.dp).testTag("settings-groups")
                    .focusGroup()
            ) {
                items(settingsGroups.size) { index ->
                    val grpCount = settingsGroups[index].second.sumOf { tabCountMap[it] ?: 0 }
                    SettingsCategoryItem("${settingsGroups[index].first} ($grpCount)", mainGroup == index,
                        Modifier.testTag("settings-group-$index").width(if (compact) 176.dp else 218.dp)
                            .height(if (shortLandscape) 29.dp else if (compact) 44.dp else 52.dp)) {
                        settingsQuickFilter = "all"
                        openSettingsGroup(index)
                    }
                }
            }

            if (!categoriesOnly) Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (artSettingsSidebar) {
                val railShape = RoundedCornerShape(if (activeTheme.isParchmentTheme()) 10.dp else 14.dp)
                Column(Modifier.width(if (compact) 160.dp else 204.dp).fillMaxHeight().clip(railShape)
                    .background(hayalSurfaceBrush(activeTheme)).artFrame(activeTheme).padding(7.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("KATEGORİLER", color = homeMuted(activeTheme), fontSize = 11.sp, letterSpacing = 1.sp, modifier = Modifier.padding(6.dp))
                    ReferenceArtUnderline(activeTheme, Modifier.fillMaxWidth(.72f).height(6.dp))
                    LazyColumn(Modifier.weight(1f).testTag("settings-groups").focusGroup(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        items(settingsGroups.size) { index ->
                            val grpCount = settingsGroups[index].second.sumOf { tabCountMap[it] ?: 0 }
                            SettingsCategoryItem("${settingsGroups[index].first} ($grpCount)", mainGroup == index, Modifier.testTag("settings-group-$index").fillMaxWidth().height(43.dp)) {
                                settingsQuickFilter = "all"
                                openSettingsGroup(index)
                            }
                        }
                    }
                }
            }
            Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            val displayedSubcategories = when (settingsQuickFilter) {
                "fav" -> favoriteSettingTabs.mapNotNull { id -> visibleTabs.firstOrNull { it.first == id } }.ifEmpty { activeSubcategories }
                "recent" -> recentSettingTabs.mapNotNull { id -> visibleTabs.firstOrNull { it.first == id } }.ifEmpty { activeSubcategories }
                else -> activeSubcategories
            }
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(end = 4.dp),
                modifier = Modifier.fillMaxWidth().height(if (shortLandscape) 29.dp else if (compact) 43.dp else 48.dp).testTag("settings-tabs")
                    .focusGroup()
            ) {
                items(displayedSubcategories.size) { index ->
                    val (targetTab, title) = displayedSubcategories[index]
                    val tCount = tabCountMap[targetTab] ?: 0
                    SettingsCategoryItem("$title ($tCount)", tab == targetTab,
                        Modifier.testTag("settings-category-$targetTab").then(if (filteredRows.isEmpty()) Modifier else Modifier.focusProperties{down=firstSettingsFocus}).width(if (compact) 152.dp else 188.dp)
                            .height(if (shortLandscape) 27.dp else if (compact) 39.dp else 44.dp)) {
                        tab = targetTab
                    }
                }
            }

            Column(
                Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(if (compact) 14.dp else 20.dp))
                    .background(if (activeTheme.isArtReferenceTheme()) hayalSurfaceBrush(activeTheme) else Brush.verticalGradient(listOf(Color.White.copy(alpha=.035f), Color.White.copy(alpha=.035f))))
                    .border(1.dp, if (activeTheme.isArtReferenceTheme()) hayalOutline(activeTheme) else Color.White.copy(alpha=.09f), RoundedCornerShape(if (compact) 14.dp else 20.dp)).artFrame(activeTheme)
                    .padding(if (shortLandscape) 6.dp else if (compact) 9.dp else 14.dp),
                verticalArrangement = Arrangement.spacedBy(if (shortLandscape) 3.dp else 7.dp)
            ) {
                Row(Modifier.fillMaxWidth().height(if (shortLandscape) 22.dp else 34.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
                        Text(activeTabTitle, color = homeInk(activeTheme),
                            fontSize = if (shortLandscape) 12.sp else 16.sp, fontFamily = artTitleFont(activeTheme), fontWeight = FontWeight.Bold, maxLines = 1)
                        if (!shortLandscape) Text("${filteredRows.size} ayar seçeneği • ${settingsViewMode.label} görünüm", color = homeMuted(activeTheme), fontSize = 9.sp)
                    }
                    if (!shortLandscape) {
                        val hues = LocalTheme.current.hues
                        Box(Modifier.width(54.dp).height(3.dp).clip(CircleShape)
                            .background(Brush.horizontalGradient(listOf(hues.a, hues.b))))
                    }
                }


                val appearanceScopes = SettingsAppearanceScopes.options(tab)
                if (query.isEmpty() && appearanceScopes.isNotEmpty()) {
                    LazyRow(
                        modifier = Modifier.fillMaxWidth().height(if (shortLandscape) 30.dp else 39.dp)
                            .testTag("settings-area-scopes").focusGroup(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(appearanceScopes.size) { index ->
                            val area = appearanceScopes[index]
                            val count = rows.count { SettingsAppearanceScopes.matches(tab, area.id, it.title) }
                            SettingsCategoryItem("${area.label} ($count)", settingsAreaScope == area.id,
                                Modifier.width(if (compact) 136.dp else 170.dp)
                                    .height(if (shortLandscape) 29.dp else 37.dp)
                                    .testTag("settings-area-${area.id}")
                                    .then(if (filteredRows.isEmpty()) Modifier else Modifier.focusProperties { down = firstSettingsFocus })) {
                                settingsAreaScope = area.id
                            }
                        }
                    }
                }

                if (tab == HayalSettingsCatalog.TAB_PLAYER_MEDIA && query.isEmpty() && !shortLandscape) {
                    HayPlayerVisualStylePicker(
                        activeStyle = playerVisualStyle,
                        theme = activeTheme,
                        compact = compact,
                        onSelect = { nextStyle ->
                            if (nextStyle != playerVisualStyle) {
                                val prevStyle = playerVisualStyle
                                undoStack.push("HayPlayer arayüz tasarımı") {
                                    hayTvPlayerPrefs.edit().putString(playerVisualKey, prevStyle).apply()
                                    playerVisualStyle = prevStyle
                                    catalogRevision21++
                                }
                                undoRevision++
                                hayTvPlayerPrefs.edit().putString(playerVisualKey, nextStyle).apply()
                                playerVisualStyle = nextStyle
                                catalogRevision21++
                            }
                        }
                    )
                }

                if (filteredRows.isEmpty()) {
                    Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text(if (rows.isEmpty()) "Bu alt kategoride henüz ayar bulunmuyor."
                            else "Aramanla eşleşen ayar bulunamadı.", color = homeMuted(activeTheme), fontSize = 11.sp)
                    }
                } else {
                    androidx.compose.runtime.key(tab, settingsViewMode, query.isNotEmpty(), settingsAreaScope){SettingsList(filteredRows, Modifier.weight(1f).fillMaxWidth().testTag("settings-tab-$tab"),
                        compactCards = compactSettingCards || shortLandscape,
                        showDescriptions = showSettingDescriptions && !shortLandscape, firstFocus = firstSettingsFocus,
                        jumpTitle = jumpTitle, onJumpHandled = { jumpTitle = null })}
                }
            }
            }
            }
        }
    }
    appearanceEditorTarget?.let { target ->
        ThemeElementAppearanceDialog(
            themeId = activeTheme.id,
            elementId = target.first,
            title = target.second,
            onDismiss = { appearanceEditorTarget = null }
        )
    }
    if (showUsageClearConfirm) {
        HayalDialogFocusGuard("settings_usage_clear")
        AlertDialog(
            onDismissRequest = { showUsageClearConfirm = false },
            title = { Text("Kullanım geçmişi temizlensin mi?") },
            text = { Text("HayalOS uygulama açılış sayaçları sıfırlanacak. Uygulamalar ve favoriler etkilenmeyecek.") },
            confirmButton = { TextButton(onClick = { store.clearUsage(); showUsageClearConfirm = false }) { Text("Temizle") } },
            dismissButton = { TextButton(onClick = { showUsageClearConfirm = false }) { Text("Vazgeç") } }
        )
    }
    if (showFavoritesClearConfirm) {
        HayalDialogFocusGuard("settings_fav_clear")
        AlertDialog(
            onDismissRequest = { showFavoritesClearConfirm = false },
            title = { Text("Tüm favoriler kaldırılsın mı?") },
            text = { Text("Favori uygulama listen temizlenecek. Yüklü uygulamalar silinmeyecek.") },
            confirmButton = { TextButton(onClick = { store.clearFavorites(); showFavoritesClearConfirm = false }) { Text("Favorileri temizle") } },
            dismissButton = { TextButton(onClick = { showFavoritesClearConfirm = false }) { Text("Vazgeç") } }
        )
    }
    if (showNamesResetConfirm) {
        HayalDialogFocusGuard("settings_names_reset")
        AlertDialog(
            onDismissRequest = { showNamesResetConfirm = false },
            title = { Text("Özel uygulama adları sıfırlansın mı?") },
            text = { Text("Uygulamalara verdiğin özel adlar kaldırılacak; uygulamaların kendisi etkilenmeyecek.") },
            confirmButton = {
                TextButton(onClick = {
                    store.names.keys.toList().forEach { store.rename(it, "") }
                    showNamesResetConfirm = false
                }) { Text("Adları sıfırla") }
            },
            dismissButton = { TextButton(onClick = { showNamesResetConfirm = false }) { Text("Vazgeç") } }
        )
    }
    if (showDockResetConfirm) {
        HayalDialogFocusGuard("settings_dock_reset")
        AlertDialog(
            onDismissRequest = { showDockResetConfirm = false },
            title = { Text("Dock sırası varsayılana dönsün mü?") },
            text = { Text("Dock için özel uygulama sırası temizlenecek. Yüklü uygulamalar ve favoriler silinmeyecek.") },
            confirmButton = { TextButton(onClick = { store.clearDock(); showDockResetConfirm = false }) { Text("Dock'u sıfırla") } },
            dismissButton = { TextButton(onClick = { showDockResetConfirm = false }) { Text("Vazgeç") } }
        )
    }
    if (showSettingsResetConfirm) {
        HayalDialogFocusGuard("settings_all_reset")
        AlertDialog(
            onDismissRequest = { showSettingsResetConfirm = false },
            title = { Text("Launcher ayarları sıfırlansın mı?") },
            text = { Text("Tema, widget görünümü, Dock görünümü, raf, üst menü, odak ve ayar ekranı tercihleri varsayılana döner. Favoriler, uygulama sırası, kişisel IPTV kaynakları ve ebeveyn PIN'i korunur.") },
            confirmButton = {
                TextButton(onClick = {
                    c.reset()
                    SettingsPresentationPrefs.reset(ctx)
                    FocusAppearanceState.reset(ctx)
                    WeatherAppearancePrefs.reset(ctx)
                    ClockAppearancePrefs.reset(ctx)
                    UnifiedHomeSections(ctx, activeTheme.id).reset()
                    TopNavButtonPrefs.keys.forEach { TopNavButtonPrefs.setVisible(ctx, it, true) }
                    TopMenuButtonPrefs.keys.forEach { TopMenuButtonPrefs.setVisible(ctx, it, true) }
                    listOf(
                        "hayalos_dock_appearance",
                        "hayalos_top_icon_appearance",
                        "hayalos_top_menu_frame",
                        "hayalos_shelf_title_appearance",
                        "hayalos_shelf_category_labels",
                        "hayalos_theme_element_appearance",
                        "hayalos_unified_home_sections"
                    ).forEach { ctx.getSharedPreferences(it, Context.MODE_PRIVATE).edit().clear().commit() }
                    TopIconAppearancePrefs.clearCache()
                    TopMenuFramePrefs.clearCache()
                    ShelfTitleAppearancePrefs.clearCache()
                    ThemeElementAppearancePrefs.clearCache()
                    showSettingsResetConfirm = false
                    Toast.makeText(ctx, "Görünüm ayarları sıfırlandı. HayalOS yenileniyor.", Toast.LENGTH_LONG).show()
                    ctx.findActivity()?.recreate()
                }) { Text("Sıfırla") }
            },
            dismissButton = { TextButton(onClick = { showSettingsResetConfirm = false }) { Text("Vazgeç") } }
        )
    }
    if(cloudFolder!=null||cloudEncryptedImport!=null||driveUploadRequested||driveRestoreFile!=null){
        val importing=cloudEncryptedImport!=null||driveRestoreFile!=null
        val uploadingToDrive=driveUploadRequested
        HayalDialogFocusGuard("settings_cloud_backup_pass")
        AlertDialog(onDismissRequest={if(!cloudBusy){cloudFolder=null;cloudEncryptedImport=null;driveUploadRequested=false;driveRestoreFile=null;cloudPassword=""}},
            title={Text(if(importing)"Şifreli yedeği aç" else if(uploadingToDrive)"Drive’a şifreli yedek yükle" else "Otomatik yedek parolası")},
            text={Column(verticalArrangement=Arrangement.spacedBy(8.dp)){
                Text(when { importing -> "Yedek oluşturulurken belirlenen parolayı gir. Drive dosyası indirilip yerel olarak çözülecek."; uploadingToDrive -> "En az 10 karakterli bir yedek parolası gir. Yedek Google’a gönderilmeden önce cihazda AES-256-GCM ile şifrelenir; parolayı kaydetmez ve unutursan geri yüklenemez."; else -> "En az 10 karakterli parola belirle ve güvenli yerde sakla. Başka cihazda geri yüklemek için gerekir. Bulut eşitlemesini seçilen depolama sağlayıcısı yapar." })
                OutlinedTextField(value=cloudPassword,onValueChange={cloudPassword=it},singleLine=true,label={Text("Yedek parolası")},visualTransformation=androidx.compose.ui.text.input.PasswordVisualTransformation(),enabled=!cloudBusy)
            }},
            confirmButton={TextButton(enabled=!cloudBusy&&cloudPassword.length>=10,onClick={
                val folder=cloudFolder;val input=cloudEncryptedImport;val restoreFile=driveRestoreFile;val uploadDrive=driveUploadRequested;val password=cloudPassword;val token=driveAccessToken
                cloudBusy=true
                scope.launch{
                    val result=withContext(Dispatchers.IO){runCatching{
                        when {
                            input!=null -> HayalCloudBackup.decrypt(input,password)
                            restoreFile!=null -> HayalCloudBackup.decrypt(driveClient.downloadBackup(requireNotNull(token),restoreFile.id).getOrThrow(),password)
                            uploadDrive -> {
                                val encrypted=HayalCloudBackup.createEncryptedBackup(ctx,password)
                                val name="HayalOS-${java.text.SimpleDateFormat("yyyyMMdd-HHmmss",java.util.Locale.ROOT).format(java.util.Date())}.json"
                                driveClient.uploadEncryptedBackup(requireNotNull(token),name,encrypted).getOrThrow()
                                "__DRIVE_UPLOAD_SUCCESS__"
                            }
                            else -> {HayalCloudBackup.configure(ctx,requireNotNull(folder),password);""}
                        }
                    }}
                    cloudBusy=false
                    result.onSuccess{decoded->
                        cloudFolder=null;cloudEncryptedImport=null;driveUploadRequested=false;driveRestoreFile=null;cloudPassword=""
                        when {
                            input!=null||restoreFile!=null -> pendingBackupRestore=decoded
                            uploadDrive -> { driveStatus="Şifreli yedek Drive appDataFolder’a yüklendi";Toast.makeText(ctx,"Yedek şifrelendi ve Google Drive’a yüklendi.",Toast.LENGTH_LONG).show();driveAccessToken?.let(::loadDriveBackups) }
                            else -> {backupSettingsRevision++;cloudStatus=HayalCloudBackup.status(ctx)}
                        }
                    }.onFailure{error->
                        if(error.message.orEmpty().contains("süresi doldu",ignoreCase=true))driveAccessToken=null
                        Toast.makeText(ctx,when { restoreFile!=null -> "Drive’dan indirme/parola doğrulama başarısız. Parolayı, bağlantıyı ve Drive erişimini kontrol et.";uploadDrive -> "Drive yedeği yüklenemedi: ${error.message.orEmpty()}";importing -> "Parola yanlış veya yedek bozuk.";else -> "Yedekleme kurulamadı. Yazılabilir bir klasör seç." },Toast.LENGTH_LONG).show()
                    }
                }
            }){Text(if(cloudBusy)"İşleniyor…" else if(importing)"İndir ve aç" else if(uploadingToDrive)"Şifrele ve yükle" else "Etkinleştir")}},
            dismissButton={TextButton(enabled=!cloudBusy,onClick={cloudFolder=null;cloudEncryptedImport=null;driveUploadRequested=false;driveRestoreFile=null;cloudPassword=""}){Text("Vazgeç")}})
    }
    if(cloudHistory){
        HayalDialogFocusGuard("settings_cloud_history")
        AlertDialog(onDismissRequest={cloudHistory=false},title={Text("Yedek geçmişi")},
            text={Column(Modifier.heightIn(max=300.dp).verticalScroll(rememberScrollState())){val files=HayalCloudBackup.history(ctx);if(files.isEmpty())Text("Henüz doğrulanmış yedek yok.")else files.forEach{Text(it)}}},
            confirmButton={TextButton(onClick={cloudHistory=false}){Text("Kapat")}})
    }
    pendingBackupRestore?.let { backupJsonText ->
        HayalDialogFocusGuard("settings_backup_restore")
        AlertDialog(
            onDismissRequest = { pendingBackupRestore = null },
            title = { Text("Yedek geri yüklensin mi?") },
            text = { Text("Seçilen dosyadaki HayalOS ayarları ve yedek kapsamındaki tercihler mevcut ayarların üzerine uygulanacak. Bu işlemden sonra ana ekran yenilenecek.") },
            confirmButton = {
                TextButton(onClick = {
                    val restored = restoreBackupWithSafety(ctx, backupJsonText)
                    pendingBackupRestore = null
                    if (restored) {
                        Toast.makeText(ctx, "Yedek geri yüklendi. HayalOS yeniden açılıyor.", Toast.LENGTH_LONG).show()
                        ctx.findActivity()?.recreate()
                    } else {
                        Toast.makeText(ctx, "Yedek dosyası geçersiz veya geri yüklenemedi.", Toast.LENGTH_LONG).show()
                    }
                }) { Text("Geri yükle") }
            },
            dismissButton = { TextButton(onClick = { pendingBackupRestore = null }) { Text("Vazgeç") } }
        )
    }
    if (showCustomShelfDialog) {
        HayalDialogFocusGuard("settings_custom_shelf")
        Dialog(onDismissRequest = { showCustomShelfDialog = false }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            val dlgTheme = LocalTheme.current
            val hues = dlgTheme.hues
            val dlgInk = homeInk(dlgTheme)
            val dlgMuted = homeMuted(dlgTheme)
            val dlgFill = if (dlgTheme.light) Color.Black else Color.White
            Column(
                Modifier.fillMaxWidth(.84f).heightIn(max = 680.dp).clip(RoundedCornerShape(18.dp))
                    .background(themeColor(Color(0xFF111D2D), dlgTheme))
                    .border(1.dp, hues.a.copy(alpha = .55f), RoundedCornerShape(18.dp)).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Kişisel raf kartları", color = dlgInk, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text("Başlık, afiş görseli ve açılacak HTTP(S) bağlantısını ekle. Kaynak bağlantısı bir medya uygulamasıysa ilgili uygulamanın bağlantı yönlendirmesine göre açılır.", color = dlgMuted, fontSize = 9.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("movie" to "FİLM", "series" to "DİZİ", "live" to "KANAL").forEach { (kind, label) ->
                        FocusBox(Modifier.weight(1f).height(32.dp), RoundedCornerShape(8.dp), onClick = { customShelfKind = kind }) { focused ->
                            Box(Modifier.fillMaxSize().clip(RoundedCornerShape(8.dp))
                                .background(if (customShelfKind == kind || focused) hues.a.copy(alpha = .26f) else dlgFill.copy(alpha = .06f)),
                                contentAlignment = Alignment.Center) {
                                Text(label, color = dlgInk, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                val (shelfTitleEditing, shelfTitleGate) = rememberTvKeyboardGate()
                OutlinedTextField(value = customShelfTitle, onValueChange = { customShelfTitle = it }, readOnly = !shelfTitleEditing, modifier = Modifier.fillMaxWidth().then(shelfTitleGate),
                    singleLine = true, label = { Text("Kart başlığı") })
                TvTextEditActions(customShelfTitle, onValueChange = { customShelfTitle = it })
                val (shelfPosterEditing, shelfPosterGate) = rememberTvKeyboardGate()
                OutlinedTextField(value = customShelfPoster, onValueChange = { customShelfPoster = it }, readOnly = !shelfPosterEditing, modifier = Modifier.fillMaxWidth().then(shelfPosterGate),
                    singleLine = true, label = { Text("Afiş / logo HTTPS bağlantısı") })
                TvTextEditActions(customShelfPoster, onValueChange = { customShelfPoster = it })
                val (shelfUrlEditing, shelfUrlGate) = rememberTvKeyboardGate()
                OutlinedTextField(value = customShelfUrl, onValueChange = { customShelfUrl = it }, readOnly = !shelfUrlEditing, modifier = Modifier.fillMaxWidth().then(shelfUrlGate),
                    singleLine = true, label = { Text("Açılacak içerik bağlantısı") })
                TvTextEditActions(customShelfUrl, onValueChange = { customShelfUrl = it })
                FocusBox(Modifier.fillMaxWidth().height(38.dp), RoundedCornerShape(9.dp), onClick = {
                    val validUrl = customShelfUrl.trim().startsWith("https://", true) || customShelfUrl.trim().startsWith("http://", true)
                    if (customShelfTitle.isNotBlank() && validUrl) {
                        val next = customShelfCards + CustomHomeShelfCard(
                            id = "user-" + System.currentTimeMillis(), title = customShelfTitle.trim(),
                            kind = customShelfKind, posterUrl = customShelfPoster.trim(),
                            targetUrl = customShelfUrl.trim()
                        )
                        customShelfCards = next
                        CustomHomeShelfPreferences.save(ctx, next)
                        customShelfTitle = ""; customShelfPoster = ""; customShelfUrl = ""
                    } else {
                        Toast.makeText(ctx, "Başlık ve geçerli HTTP(S) bağlantısı gerekli.", Toast.LENGTH_SHORT).show()
                    }
                }) { focused ->
                    Box(Modifier.fillMaxSize().clip(RoundedCornerShape(9.dp)).background(if (focused) hues.a.copy(alpha = .25f) else dlgFill.copy(alpha = .07f)), contentAlignment = Alignment.Center) {
                        Text("Rafa ekle", color = dlgInk, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
                if (customShelfCards.isNotEmpty()) {
                    Text("Eklenen kartlar", color = hues.a, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    LazyColumn(Modifier.weight(1f, fill = false).heightIn(max = 230.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        items(customShelfCards, key = { it.id }) { card ->
                            Row(Modifier.fillMaxWidth().height(38.dp).clip(RoundedCornerShape(8.dp)).background(dlgFill.copy(alpha = .045f)).padding(horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically) {
                                Text(card.title, color = dlgInk, fontSize = 9.sp, modifier = Modifier.weight(1f), maxLines = 1)
                                Text(card.kind.uppercase(), color = hues.a, fontSize = 8.sp)
                                FocusBox(Modifier.minimumInteractiveComponentSize().size(30.dp), RoundedCornerShape(7.dp), onClick = {
                                    val next = customShelfCards.filterNot { it.id == card.id }
                                    customShelfCards = next
                                    CustomHomeShelfPreferences.save(ctx, next)
                                }) { focused -> Icon(Icons.Rounded.Delete, "Kartı sil", tint = if (focused) dlgInk else Color(0xFFB3261E).let { if (dlgTheme.light) it else Color(0xFFFF8B8B) }, modifier = Modifier.padding(5.dp)) }
                            }
                        }
                    }
                }
                FocusBox(Modifier.fillMaxWidth().height(36.dp), RoundedCornerShape(9.dp), onClick = { showCustomShelfDialog = false }) { focused ->
                    Box(Modifier.fillMaxSize().clip(RoundedCornerShape(9.dp)).background(if (focused) hues.a.copy(alpha = .22f) else dlgFill.copy(alpha = .07f)), contentAlignment = Alignment.Center) {
                        Text("Tamam", color = dlgInk, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showMediaFeedAppPicker) {
        HayalDialogFocusGuard("settings_media_feed_picker")
        Dialog(onDismissRequest = { showMediaFeedAppPicker = false }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            val feedTheme = LocalTheme.current
            val hues = feedTheme.hues
            val feedInk = homeInk(feedTheme)
            val feedMuted = homeMuted(feedTheme)
            val feedFill = if (feedTheme.light) Color.Black else Color.White
            Column(
                Modifier.fillMaxWidth(.78f).heightIn(max = 620.dp).clip(RoundedCornerShape(18.dp))
                    .background(themeColor(Color(0xFF111D2D), feedTheme)).border(1.dp, hues.a.copy(alpha = .55f), RoundedCornerShape(18.dp)).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Text("Kart içerik akışı", color = feedInk, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text("Varsayılan olarak tüm uyumlu uygulamalar taranır. Seçim yaptığında yalnızca işaretlediğin uygulamaların Android'e yayınladığı medya bilgileri ana ekrana alınır.", color = feedMuted, fontSize = 10.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FocusBox(Modifier.weight(1f).height(36.dp), RoundedCornerShape(9.dp), onClick = {
                        mediaFeedSelection = null; MediaCardFeedPreferences.useAllApps(ctx)
                    }) { focused ->
                        Box(Modifier.fillMaxSize().clip(RoundedCornerShape(9.dp)).background(if (focused) hues.a.copy(alpha = .22f) else feedFill.copy(alpha = .06f)), contentAlignment = Alignment.Center) {
                            Text("Tüm uygulamalar", color = feedInk, fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    FocusBox(Modifier.weight(1f).height(36.dp), RoundedCornerShape(9.dp), onClick = {
                        val all = mediaFeedApps.map { it.packageName }.toSet()
                        mediaFeedSelection = all; MediaCardFeedPreferences.setSelectedPackages(ctx, all)
                    }) { focused ->
                        Box(Modifier.fillMaxSize().clip(RoundedCornerShape(9.dp)).background(if (focused) hues.a.copy(alpha = .22f) else feedFill.copy(alpha = .06f)), contentAlignment = Alignment.Center) {
                            Text("Hepsini seç", color = feedInk, fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                Text(if (mediaFeedSelection == null) "Otomatik seçim: tüm uygulamalar" else "${mediaFeedSelection!!.size} uygulama seçildi", color = hues.a, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                if (mediaFeedApps.isEmpty()) {
                    Text("Başlatılabilir uygulama bulunamadı.", color = feedMuted, fontSize = 10.sp)
                } else {
                    LazyColumn(Modifier.weight(1f, fill = false).heightIn(max = 390.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        items(mediaFeedApps, key = { it.packageName }) { app ->
                            val checked = mediaFeedSelection == null || app.packageName in mediaFeedSelection.orEmpty()
                            FocusBox(Modifier.fillMaxWidth().height(42.dp), RoundedCornerShape(9.dp), onClick = {
                                val current = mediaFeedSelection ?: mediaFeedApps.map { it.packageName }.toSet()
                                val next = if (app.packageName in current) current - app.packageName else current + app.packageName
                                mediaFeedSelection = next; MediaCardFeedPreferences.setSelectedPackages(ctx, next)
                            }) { focused ->
                                Row(Modifier.fillMaxSize().clip(RoundedCornerShape(9.dp))
                                    .background(if (focused) hues.a.copy(alpha = .16f) else feedFill.copy(alpha = .035f))
                                    .padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(if (checked) Icons.Rounded.Check else Icons.Rounded.Close, null, tint = if (checked) hues.a else feedMuted, modifier = Modifier.size(17.dp))
                                    Column(Modifier.weight(1f).padding(start = 9.dp)) {
                                        Text(app.label, color = feedInk, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(app.packageName, color = feedMuted, fontSize = 7.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    Text(if (checked) "Dahil" else "Hariç", color = if (checked) hues.a else feedMuted, fontSize = 8.sp)
                                }
                            }
                        }
                    }
                }
                Text("Not: Uygulama katalog veya izleme bilgisini Android'e paylaşmıyorsa o uygulama için içerik kartı üretilemez.", color = feedMuted, fontSize = 8.sp)
                FocusBox(Modifier.fillMaxWidth().height(38.dp), RoundedCornerShape(9.dp), onClick = { showMediaFeedAppPicker = false }) { focused ->
                    Box(Modifier.fillMaxSize().clip(RoundedCornerShape(9.dp)).background(if (focused) hues.a.copy(alpha = .22f) else feedFill.copy(alpha = .07f)), contentAlignment = Alignment.Center) {
                        Text("Tamam", color = feedInk, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
    }

}



@Composable
private fun GuideScreenshotCard(
    modifier: Modifier = Modifier,
    title: String,
    caption: String,
    assetName: String,
    imageHeight: androidx.compose.ui.unit.Dp
) {
    val context = LocalContext.current
    val screenshot = remember(assetName) {
        runCatching {
            context.assets.open("guide/$assetName").use { stream ->
                BitmapFactory.decodeStream(stream)?.asImageBitmap()
            }
        }.getOrNull()
    }
    var zoomed by remember(assetName) { mutableStateOf(false) }
    Panel(modifier, title) {
        if (screenshot != null) {
            FocusBox(Modifier.fillMaxWidth().height(imageHeight), RoundedCornerShape(10.dp), onClick = { zoomed = true }) { focused ->
                Image(
                    bitmap = screenshot,
                    contentDescription = "$caption (büyütmek için seçin)",
                    modifier = Modifier.fillMaxSize()
                        .clip(RoundedCornerShape(10.dp))
                        .background(themeColor(Color(0xFF0C1420), LocalTheme.current))
                        .border(if (focused) 2.dp else 0.dp, LocalTheme.current.hues.a, RoundedCornerShape(10.dp)),
                    contentScale = ContentScale.Fit
                )
            }
        } else {
            Text("Ekran görüntüsü henüz yüklenemedi.", color = Ink.muted, fontSize = 10.sp)
        }
        Text("$caption • Büyütmek için OK veya dokunun.", color = Ink.muted, fontSize = 10.sp)
    }
    if (zoomed && screenshot != null) {
        Dialog(onDismissRequest = { zoomed = false }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            HayalDialogFocusGuard("guide_zoom_$assetName")
            Column(
                Modifier.fillMaxSize(.96f).clip(RoundedCornerShape(16.dp))
                    .background(Color(0xF50B1421)).border(1.dp, LocalTheme.current.hues.a, RoundedCornerShape(16.dp)).padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    GlassButton("Kapat", Icons.Rounded.Close) { zoomed = false }
                }
                Image(
                    bitmap = screenshot,
                    contentDescription = caption,
                    modifier = Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Color.Black),
                    contentScale = ContentScale.Fit
                )
                Text(caption, color = Ink.muted, fontSize = 11.sp)
            }
        }
    }
}

@Composable
fun HayalGuidePage(ui: UiCtx, onBack: () -> Unit) {
    val context = LocalContext.current
    val sections = listOf(
        "İlk kurulum ve gezinme" to listOf(
            "HayalOS Launcher • https://hayalos.tech • info@hayalos.tech",
            "Dikey ekranda Ayarlar bölümünden bir kategori seç. Geri ile kategori listesine dön. Arama sırasında Geri önce sorguyu temizler.",
            "HayCast kumandasında üstteki cihaz adına dokunarak TV değiştir. Üstteki çıkış düğmesi yerel oturumu kapatır. TV üzerindeki yetkiyi kaldırmak için eşleştirilmiş cihazları kullan.",
            "İlk açılışta 10 aşamalı kurulum sihirbazı cihaz donanımını tanır, isteğe bağlı bileşenleri ve izinleri yapılandırır. İhtiyaç halinde Ayarlar → Sistem → İlk kurulum sihirbazı yolundan yeniden açabilirsin.",
            "HayalOS'u Ayarlar → Sistem → Varsayılan ana ekran uygulaması bölümünden HOME uygulaması olarak seç.",
            "Kumandada HOME ana ekrana, OK/Enter seçime, BACK geri dönüşe gider. Ana ekranda Menü tuşu uygulamaları açar.",
            "Hızlı Ayarlar paneli, etkinse genişletilmiş hava durumu kartını da gösterir. Kontrol Merkezi; Wi‑Fi, Bluetooth, ses, ekran, depolama, bildirimler, Rahatsız Etmeyin, RAM ve performans, TV girişleri ve kumanda ayarlarına hızlı erişim sağlar. Bazı işlemler Android sistem ayarlarına yönlendirir.",
            "Ayarlar kategorilere ayrılmıştır. Satır sayısı cihazına ve etkin özelliklere göre değişir. Bir ayarı değiştirdiğinde ekrandaki yönergeyi izle; desteklenen tercihler otomatik kaydedilir ve geri alınabilir."
        ),
        "Ana ekran, büyük afiş ve raflarda gezinme" to listOf(
            "Ana ekrandaki büyük afiş, öne çıkan medya veya uygulamayı gösterir. Afişin üzerine kumandayla geldiğinde Sol ve Sağ yön tuşları önceki/sonraki afişe geçer; OK/Enter seçili içeriği açar.",
            "Afişin sağ ve sol kenarındaki oklar aynı geçişi yapar. Alt bölümdeki küçük göstergeler seçili afişin sırasını belirtir.",
            "Ana ekran raflarında Sol/Sağ ile aynı rafın kartları arasında, Yukarı/Aşağı ile raflar ve üst menü arasında gezin. Odak çerçevesi hangi kartın seçili olduğunu gösterir.",
            "Bir uygulama kartında OK/Enter ile aç; desteklenen kartlarda uzun basma veya MENU tuşuyla favori, Dock, gizleme ve 14 kategorili görsel özelleştiriciyi aç.",
            "Üst gezinme alanındaki Ana, HayPlayer, HayBook, HayCast ve Ara kısayolları ilgili bölümlere geçiş sağlar. Menü ve odak davranışı cihaz kumandasına göre farklılık gösterebilir."
        ),
        "HayBook kitaplık, okuma ve sınavlar" to listOf(
            "Üst menüdeki HayBook sekmesinden kişisel e-kitap kitaplığına, okuma geçmişine, sesli okumaya ve çeviri/sözlük araçlarına ulaş.",
            "İsteğe bağlı ses tanıma, PDF, çeviri ve OCR bileşenleri Ayarlar üzerinden kurulabilir."
        ),
        "HayCast PWA telefon kumandası" to listOf(
            "HayCast ile telefon tarayıcısından QR kodu okutarak tam ekran dokunmatik kumanda, klavye, touchpad, gamepad ve medya aktarımını kullanabilirsin.",
            "Yerel ağ HTTP bağlantısının yanında HTTPS rölesi üzerinden uzaktan bağlantı ve TV ekran görüntüsü denetimi desteklenir."
        ),
        "Ayarlar kategorileri ve kullanım" to listOf(
            "Ayarlar ekranında TV kumandasıyla kategori listesine ilerle; OK/Enter seçer, BACK önceki ekrana döner. Dar ekranda kategori başlıkları yatay kaydırma şeridinde görünür.",
            "Görünüm: tema, panel/cam yoğunluğu, odak büyümesi, yazı ölçeği ve animasyon tercihlerini değiştir.",
            "Ana ekran: saat, tarih ve ana ekran görünümüne ait seçenekleri yönet.",
            "Widget'ler: Ana ekrandaki widget kartları, Namaz ve Kur'an kartları ile ilgili ayarları aç.",
            "Uygulamalar: Uygulama Merkezi'ne, kategori filtrelerine ve uygulama yönetimine geç.",
            "Dock: yatay/dikey yön, 1–3 satır, simge boyutu, etiket ve arka plan görünümünü ayarla.",
            "Akıllı sahneler: Sinema, Oyun, Gece, Minimal, Tasarruf, Çalışma, Aile, Haber ve finans, Spor, Müzik, Seyahat, Odak, Okuma, Sunum veya Varsayılan düzenlerinden birini uygula.",
            "Profiller ve güvenlik: Ana kullanıcı, Çocuk/Misafir profilleri, ebeveyn PIN'i ve cihaz güvenliği ayarlarını yönet.",
            "Kumanda: kumanda profili, özel tuş eşleme ve tuş test ekranını kullan.",
            "Ses ve medya: desteklenen ses profillerini, açılış sesini ve HayPlayer oynatma tercihlerini yönet.",
            "Bildirimler ve İzinler: HayalOS bildirimlerini incele; Android bildirim, konum, medya, kesin alarm ve erişim ayarlarına yönlendir.",
            "Aksesuarlar: Bluetooth cihazları, fiziksel klavye düzeni, USB depolama, HDMI girişleri ve altyazı ayarlarını aç.",
            "Güncellemeler: Update Center ile sürüm kontrolü ve APK indirme akışını aç.",
            "Yedekleme: desteklenen tercihleri JSON olarak dışa aktar, şifreli Drive/SAF yedeği al veya geri yükle.",
            "Sistem: varsayılan HOME, modüler özellikler, kurulum sihirbazı, Performance Lab ve kullanım kılavuzuna ulaş.",
            "Bazı seçenekler Android sistem ayarlarına yönlendirir; izinler kullanıcı tarafından verilir ve üretici/Android sürümüne göre değişebilir."
        ),
        "Temalar, görünüm ve kişiselleştirme" to listOf(
            "Ayarlar → Görünüm bölümündeki Tema galerisi üzerinden temaları önizleyip seçebilirsin.",
            "Desteklenen görünüm seçeneklerinden cam yoğunluğu, odak büyümesi, yazı boyutu ve animasyonları cihazına göre ayarla.",
            "Dock ayarlarında yatay görünüm için tek, iki veya üç satırlı düzen seçebilirsin. Üç satırda simgeler ekran alanına uyacak şekilde küçültülür; dock yönü dikey seçildiğinde dikey raf kullanılır.",
            "Wallpaper Center ile duvar kâğıdını değiştir; Icon Studio üzerinden desteklenen uygulama simgelerini kişiselleştir.",
            "Bütün temalarda ana ekran yerleşimi, raflar ve Dock ortaktır.",
            "Widget görünürlüğü, boyutları, sırası, kartlar ve Dock düzeni kişiselleştirilebilir."
        ),
        "Uygulamalar, favoriler ve kullanım geçmişi" to listOf(
            "Uygulamalar ekranında Favoriler, Son kullanılanlar, Medya, Cihaz Oyunları ve Sistem gibi sekmeleri kullan.",
            "Bir uygulamanın menüsünden veya uzun basma işleminden favoriye ekleme, gizleme, yeniden adlandırma ve uygulama bilgisi seçeneklerine ulaş.",
            "Hızlı Ayarlar veya Kontrol Merkezi içindeki Son uygulamalar kısayolu, en son açtığın uygulamaları zaman bilgisi ve açılış sayısıyla listeler. Uygulamayı seçerek yeniden açabilir, uzun basarak seçeneklerine ulaşabilirsin.",
            "Son uygulamalar ekranındaki Geçmişi temizle işlemi HayalOS kullanım sayaçlarını ve son açılış zamanlarını sıfırlar.",
            "Misafir oturumunda kişisel medya geçmişi ve son kullanılan uygulama geçmişi gösterilmez; misafir kullanımı için geçmiş kaydedilmez."
        ),
        "Widget ve ana ekran kartları" to listOf(
            "Ana ekrandaki widget kartına dokun veya kumandada basılı tut; açılan pencereden görünüm, ölçü ve içerik ayarlarını düzenle.",
            "Saat, hava durumu, namaz, Kur'an, medya, devam, haber, spor ve döviz gibi kartlar cihazda ve sürümde desteklenen içerikleri gösterir.",
            "Kart üzerinde uzun basarak sunulan düzenleme seçeneklerini aç. Desteklenen kartlarda boyut, görünüm ve yerleşim ayarlarını kullan; sürükleme davranışı kart ve cihaz arayüzüne göre değişebilir.",
            "Bir kartın gösterdiği içerik ilgili uygulamanın paylaştığı veriye, internet bağlantısına ve Android izinlerine bağlı olabilir."
        ),
        "Haber, spor ve bilgi akışları" to listOf(
            "Haber ve spor kartlarını ana ekranda kullan; genişletilmiş akış görünümünde mevcut haber ve karşılaşma listelerini incele.",
            "Desteklenen haber ve spor kayıtlarında kaynak tarafından sağlanan küçük resimler gösterilir. Görsel yoksa kart metin veya yer tutucu ile görüntülenebilir.",
            "Döviz ve diğer çevrimiçi bilgi kartları güncel veriyi internet üzerinden alır. Bağlantı yoksa son veri görünmeyebilir veya yenilenmeyebilir."
        ),
        "Namaz vakitleri, ezan ve Kur'an" to listOf(
            "Namaz ayarlarından şehrini seç. Widget'ın desteklediği günlük, haftalık veya aylık görünüm seçeneklerini kullan.",
            "Ezan için müezzin sesini seçip test et. Zamanında bildirim ve ses için bildirim ve kesin alarm izinlerini Android ayarlarından da etkinleştir.",
            "Cihaz yeniden başladığında veya saat ve saat dilimi değiştiğinde namaz bildirimleri yeniden planlanır; yine de cihazın pil ve arka plan kısıtlamaları çalışmayı etkileyebilir.",
            "Kur'an bölümünden sûre seç; Arapça metin ve Türkçe meal görünümünü kullan. Desteklenen widget görünümünde ayetler sırayla kayabilir; sesli okuma için internet ve ses akışı gerekebilir."
        ),
        "Kumanda, tuş eşleme ve kısayollar" to listOf(
            "Ayarlar → Kumanda bölümünden cihazına uygun kumanda profilini seç veya özel tuş eşlemesi oluştur.",
            "Tuş yakalama ekranında kumandadaki tuşa bas. Desteklenen tuşlarda kısa, uzun, çift ve üç kez basma için ayrı eylemler belirle. Üçlü basış, tek ve çift basışla çakışmaması için kısa bir algılama aralığı kullanır.",
            "OK/Enter ile seç, BACK ile geri dön. Tuş kodları ve renkli tuşların davranışı TV üreticisine ve kumanda modeline göre değişebilir."
        ),
        "Çocuk ve misafir profilleri, PIN ve gizlilik" to listOf(
            "Profil bölümünden ana kullanıcı, Çocuk veya Misafir kullanımına geçiş yap.",
            "Çocuk profilinde izin verilen uygulamaları belirle; izin listesinde olmayan uygulamalar çocuk görünümünde gösterilmez.",
            "PIN korumasını etkinleştir. Art arda hatalı PIN denemelerinde güvenlik için geçici bekleme uygulanabilir.",
            "Misafir profilinde kişisel medya geçmişi yüklenmez ve misafir oturumu medya geçmişini kalıcı olarak kaydetmez. Profil değiştirirken kişisel içeriklerin gizliliği için oturumu kapat."
        ),
        "Ses profilleri" to listOf(
            "Ses profillerinden Standart, Sinema, Gece, Diyalog veya Müzik seçeneklerini cihazının desteklediği biçimde kullan.",
            "Açılış sesi seçeneği kısa açılış efektini kontrol eder. Ses ve medya davranışı TV üreticisinin ses altyapısına bağlı olabilir."
        ),
        "Performans ve sistem araçları" to listOf(
            "Performance Lab ekranında RAM, uygulama belleği ve açılış süresi gibi mevcut tanılama bilgilerini incele.",
            "Normal veya Performans Tasarrufu profilini cihazının hız ve kaynak ihtiyacına göre seç. Ölçümler cihazın Android sürümüne göre değişebilir.",
            "İzin ve Erişim Merkezi'nden bildirim, konum, medya, dosya ve kesin alarm izinlerinin durumunu kontrol et.",
            "HDMI girişleri, güvenli ADB ve gelişmiş kumanda araçları yalnızca cihazın ve Android sürümünün desteklediği yeteneklerle çalışır."
        ),
        "Yedekleme ve geri yükleme" to listOf(
            "Ayarlar → Yedekleme bölümünden desteklenen tercihlerini JSON dosyasına aktar veya doğrulanmış bir yedeği geri yükle.",
            "Yedek; tema ve widget yerleşimleri, desteklenen kişiselleştirme ve uygulama tercihlerini içerebilir. Güvenlik nedeniyle ebeveyn PIN özeti yedeğe eklenmez.",
            "Özel simgeler ve duvar kâğıtları gibi bazı dosya izinleri başka cihaza geçişte yeniden istenebilir. Geri yükleme sonrasında uygulamayı yeniden başlatman gerekebilir."
        ),
        "Güncelleme Merkezi ve sürüm notları" to listOf(
            "Ayarlar → Güncellemeler bölümünden cihazın sürüm kanalına uygun imzalı HayalOS yayınlarını kontrol et.",
            "Güncelleme Merkezi'nde yeni özellikler, hata düzeltmeleri, performans ve tasarım değişiklikleri Türkçe açıklamalarla listelenir.",
            "Otomatik kontrol açıksa yeni uygun sürüm yayımlandığında bildirim alabilirsin. Bildirim izni kapalıysa Android bildirimi göstermeyebilir.",
            "APK kurulumu Android'in güvenli paket yükleyicisine gönderilir ve kullanıcı onayı gerektirir. Debug ve normal yayın kanalları birbirinin yerine kullanılamayabilir."
        ),
        "Canlı TV oynatıcısı ve kumanda kullanımı" to listOf(
            "Kanalı veya filmi seçerek oynatıcıyı aç. Mobilde video alanına dokunmak, TV'de OK/Enter veya yön tuşları oynatıcı panelini açıp kapatır.",
            "Panel açıkken Canlı TV, Filmler, Diziler ve Bölümler arasında geçiş yapabilir; yatay kanal şeridinden başka bir yayın seçebilirsin.",
            "Mobilde video üzerinde sola/sağa kaydırma kanal veya listedeki içerik arasında geçiş yapar. Panel açıkken yatay kanal listesiyle de seçim yapılabilir.",
            "Ses artırma/azaltma, sessize alma, altyazı ve ses dili seçimleri oynatıcı panelindedir. Kalite seçenekleri yalnızca yayın ayrı görüntü izleri sunuyorsa kullanılabilir.",
            "YouTube watch, youtu.be, live, shorts ve embed video adresleri YouTube'un gömülü oynatıcısında açılır. Bu oynatma YouTube'un kendi IFrame API'sine, internet erişimine, bölge ve içerik izinlerine bağlıdır.",
            "Uzantısız Worker adreslerinde sunucu HLS veya DASH manifesti döndürürse akış türü MIME başlığı ve içerik başlangıcından algılanır. Worker HTML hata sayfası döndürürse liste biçimi hatası gösterilir.",
            "Oynatma başlamazsa önce aynı bağlantının cihazın tarayıcısında açılıp açılmadığını, kaynak User-Agent/Referer gerektirip gerektirmediğini ve URL'nin gerçek yayın adresi olup olmadığını kontrol et. YouTube sayfa URL'si doğrudan HLS akış URL'si değildir.",
            "Mevcut IPTV oynatıcı canlı yayın, VOD ve bölüm izlemeye odaklıdır; kendi DVR kayıt motoru, zaman kaydırmalı TV kaydı veya yayın sağlayıcısı sunmaz."
        ),
        "Sorun giderme ve geri bildirim" to listOf(
            "Bir widget boşsa internet bağlantısını, ilgili widget'ın etkin olduğunu ve gereken Android izinlerini kontrol et.",
            "Namaz bildirimi gelmiyorsa şehir, bildirim izni, kesin alarm izni ve cihazın pil tasarrufu kısıtlamalarını kontrol et.",
            "Görseller yüklenmiyorsa internet bağlantısını kontrol et; içerik kaynağında görsel bulunmayan kayıtlar metin olarak gösterilebilir.",
            "Sorun devam ederse İletişim ve Geri Bildirim bölümünden cihaz modelini, Android sürümünü, izlediğin adımları ve hata ekranını ilet."
        )
    )
    var guideQuery by rememberSaveable { mutableStateOf("") }
    var guideCategory by rememberSaveable { mutableStateOf("Tümü") }
    val guideCategories = listOf("Tümü", "Başlangıç", "Ana ekran", "Ayarlar", "Kumanda", "Medya", "İzinler", "Sorun giderme")
    val filteredSections = remember(guideQuery, guideCategory) {
        val q = guideQuery.trim()
        sections.filter { (title, items) ->
            val catOk = when (guideCategory) {
                "Tümü" -> true
                "Başlangıç" -> title.contains("kurulum", true)
                "Ana ekran" -> title.contains("ana ekran", true) || title.contains("Tema", true) || title.contains("Widget", true)
                "Ayarlar" -> title.contains("Ayarlar", true) || title.contains("Yedekleme", true) || title.contains("Güncelleme", true)
                "Kumanda" -> title.contains("Kumanda", true)
                "Medya" -> title.contains("TV", true) || title.contains("Ses", true) || title.contains("Haber", true) || title.contains("Namaz", true)
                "İzinler" -> title.contains("Çocuk", true) || title.contains("Performans", true) || title.contains("kurulum", true)
                "Sorun giderme" -> title.contains("Sorun", true)
                else -> true
            }
            val qOk = q.isEmpty() || title.contains(q, true) || items.any { it.contains(q, true) }
            catOk && qOk
        }
    }
    Column(Modifier.fillMaxSize().padding(horizontal = 28.dp, vertical = 16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        PageHeader("HAYALOS • KULLANIM KILAVUZU", "Çevrimdışı arama, resimli anlatım ve doğrudan ayar bağlantıları", onBack)
        Panel(Modifier.fillMaxWidth(), "Rehberde ara ve hızlı git") {
            val (guideSearchEditing, guideKeyboardGate) = rememberTvKeyboardGate()
            OutlinedTextField(
                value = guideQuery,
                onValueChange = { guideQuery = it },
                readOnly = !guideSearchEditing,
                modifier = Modifier.fillMaxWidth().then(guideKeyboardGate),
                singleLine = true,
                placeholder = { Text("Konu, tuş, izin veya ayar ara (çevrimdışı çalışır)…", color = Ink.muted, fontSize = 11.sp) }
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(guideCategories.size) { i ->
                    val cat = guideCategories[i]
                    val selected = guideCategory == cat
                    FocusBox(Modifier.height(34.dp), RoundedCornerShape(9.dp), selected = selected, onClick = { guideCategory = cat }) { focused ->
                        Box(
                            Modifier.fillMaxHeight().clip(RoundedCornerShape(9.dp))
                                .background(LocalTheme.current.hues.a.copy(alpha = if (focused) .34f else if (selected) .22f else .08f))
                                .border(1.dp, LocalTheme.current.hues.a.copy(alpha = if (selected || focused) .9f else .35f), RoundedCornerShape(9.dp))
                                .padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(cat, color = Ink.text, fontSize = 11.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
                        }
                    }
                }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item { GlassButton("Kurulum sihirbazı", Icons.Rounded.PlayArrow) { ui.go("setup") } }
                item { GlassButton("Ayarlar Merkezi", Icons.Rounded.Settings) { ui.go("settings") } }
                item { GlassButton("İzin merkezi", Icons.Rounded.Info) { ui.go("permissions") } }
                item { GlassButton("Modüller", Icons.Rounded.Apps) { ui.go("modules") } }
                item { GlassButton("Kumanda testi", Icons.Rounded.Tune) { ui.go("keytest") } }
                item { GlassButton("Güncellemeler", Icons.Rounded.Refresh) { ui.go("update") } }
                item { GlassButton("Performans", Icons.Rounded.Settings) { ui.go("perf") } }
                item { GlassButton("Hakkımızda", Icons.Rounded.Info) { ui.go("about") } }
            }
        }
        Panel(Modifier.fillMaxWidth(), "HayalOS'u keşfet") {
            Text("HayalOS; ana ekran raflarını, uygulama merkezini, medya ve Canlı TV alanlarını, widget kartlarını ve cihaz araçlarını tek bir kumanda odaklı arayüzde birleştirir. Bu rehberde gerçek uygulama ekranlarını inceleyebilir ve her özelliğin nereden açıldığını öğrenebilirsin.", color = Ink.text, fontSize = 12.sp)
            Text("HIZLI BAŞLANGIÇ", color = LocalTheme.current.hues.a, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            listOf(
                "01  Ana ekranda rafları ve büyük afişi yön tuşlarıyla keşfet.",
                "02  Ayarlar → Görünüm bölümünden tema ve ana ekran karakterini seç.",
                "03  Ayarlar → Widget'ler, Dock ve Kumanda bölümlerinden kullanımını kişiselleştir."
            ).forEach { step ->
                Text(step, color = Ink.text, fontSize = 10.sp, modifier = Modifier.padding(vertical = 2.dp))
            }
            Text("KUMANDA: OK/Enter seçer • Sol/Sağ yatay gezinir • Yukarı/Aşağı raflar arasında ilerler • BACK geri döner • HOME ana ekrana gider.", color = LocalTheme.current.hues.a, fontSize = 10.sp)
        }
        val captures = remember(context) {
            runCatching {
                val data = context.assets.open("guide/captures/index.json").bufferedReader().use { it.readText() }
                val rows = org.json.JSONArray(data)
                List(rows.length()) { rows.getJSONObject(it) }
            }.getOrDefault(emptyList())
        }
        Text("UYGULAMA EKRANLARI", color = LocalTheme.current.hues.a, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        if (captures.isEmpty()) {
            Text("Güncel imzalı sürümün ekran görüntüleri henüz doğrulanmadı.", color = Ink.muted, fontSize = 11.sp)
        } else {
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val width = minOf(maxWidth, 500.dp)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(captures.size) { index ->
                        val row = captures[index]
                        val profile = if (row.getString("device") == "tv") "TV" else "Telefon"
                        GuideScreenshotCard(
                            modifier = Modifier.width(width),
                            title = "$profile • " + row.getString("note"),
                            caption = listOf(row.getString("version"), row.getString("commit").take(8),
                                row.getString("captured_at").take(10)).joinToString(" • "),
                            assetName = "captures/" + row.getString("file"),
                            imageHeight = 220.dp
                        )
                    }
                }
            }
        }
        Panel(Modifier.fillMaxWidth(), "Tam çevrim içi kılavuz") {
            Text("Bu bölüm uygulama içindeki hızlı başvuru alanıdır. Kurulumdan her menüye, ayar ekranlarına ve IPTV kullanımına kadar tam açıklama ve gerçek uygulama ekranları için kapsamlı GitHub el kitabını aç.", color = Ink.muted, fontSize = 10.sp)
            GlassButton("GitHub'da tam uygulama el kitabını aç", Icons.Rounded.OpenInNew) {
                runCatching {
                    context.startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://github.com/yataypak/HayalOS-Launcher/blob/main/docs/HAYALOS-TAM-UYGULAMA-REHBERI.md")))
                }.onFailure {
                    Toast.makeText(context, "Bağlantı açılamadı.", Toast.LENGTH_SHORT).show()
                }
            }
        }
        if (filteredSections.isEmpty()) {
            Panel(Modifier.fillMaxWidth(), "Sonuç bulunamadı") {
                Text("Aramanızla eşleşen rehber bölümü bulunamadı. Farklı bir kelime deneyin veya filtreyi 'Tümü' yapın.", color = Ink.muted, fontSize = 11.sp)
            }
        }
        filteredSections.forEachIndexed { index, section ->
            Panel(Modifier.fillMaxWidth(), "${index + 1}. ${section.first}") {
                section.second.forEachIndexed { itemIndex, instruction ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.Top) {
                        Text("${itemIndex + 1}.", color = LocalTheme.current.hues.a, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(24.dp))
                        Text(instruction, color = Ink.text, fontSize = 11.sp, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
        Panel(Modifier.fillMaxWidth(), "Uyumluluk notu") {
            Text("Bazı özellikler Android sürümüne, TV üreticisine, kumanda modeline, internet bağlantısına veya kullanıcı tarafından verilen sistem izinlerine bağlıdır. Desteklenmeyen cihazlarda ilgili seçenek görünmeyebilir ya da sınırlı çalışabilir.", color = Ink.muted, fontSize = 10.sp)
        }
    }
}

@Composable
fun HayalAboutPage(onBack: () -> Unit) {
    val context = LocalContext.current
    val primaryAbi = remember { Build.SUPPORTED_ABIS.firstOrNull().orEmpty().ifBlank { "Bilinmiyor" } }
    val hayBookCount = remember(context) { HayalComponentCatalog.hayBookEditionCount(context) }
    val activityManager = remember(context) { context.getSystemService(Context.ACTIVITY_SERVICE) as? android.app.ActivityManager }
    val ramSummary = remember(activityManager) {
        val mb = activityManager?.memoryClass ?: 0
        val low = activityManager?.isLowRamDevice == true
        if (low) "Düşük RAM modu ($mb MB sınıfı)" else "Standart ($mb MB sınıfı)"
    }
    Column(
        Modifier.fillMaxSize().padding(horizontal = 30.dp, vertical = 18.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PageHeader("HAKKIMIZDA", "HayalOS Launcher • Sürüm, bileşenler ve lisans bilgileri", onBack)

        Panel(Modifier.fillMaxWidth(), "HAYALOS LAUNCHER") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                HLogo(76.dp)
                Column(Modifier.padding(start = 14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("HayalOS Launcher", color = Ink.text, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("Sürüm ${BuildConfig.VERSION_NAME} (kod ${BuildConfig.VERSION_CODE})", color = LocalTheme.current.hues.a, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text("${BuildConfig.APPLICATION_ID} • Android TV / Google TV / Box / Telefon", color = Ink.muted, fontSize = 11.sp)
                }
            }
            Text(
                "HayalOS, televizyon kullanımını kumandayla daha kolay ve düzenli hâle getirmek için geliştirilen açık kaynaklı bir Android başlatıcı uygulamasıdır. Uygulamalarına, medya akışlarına, HayBook kütüphanesine, HayCast bağlantısına ve sistem kontrollerine tek bir ana ekrandan ulaşmanı sağlar.",
                color = Ink.text,
                fontSize = 12.sp
            )
        }

        Panel(Modifier.fillMaxWidth(), "CİHAZ VE MODÜLER BİLEŞEN DURUMU") {
            listOf(
                "Cihaz" to "${Build.MANUFACTURER} ${Build.MODEL}",
                "Android sürümü" to "${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
                "İşlemci mimarisi (ABI)" to primaryAbi,
                "Bellek profili" to ramSummary,
                "Ses tanıma bileşeni" to if (HayalComponents.isInstalled(context, HayalComponent.SPEECH)) "Kurulu" else "Kurulu değil (isteğe bağlı)",
                "Çeviri bileşeni" to if (HayalComponents.isInstalled(context, HayalComponent.TRANSLATION)) "Kurulu" else "Kurulu değil (isteğe bağlı)",
                "Metin tanıma (OCR)" to if (HayalComponents.isInstalled(context, HayalComponent.OCR)) "Kurulu" else "Kurulu değil (isteğe bağlı)",
                "PDF metin çıkarma (PDFBox)" to if (HayalComponents.isInstalled(context, HayalComponent.PDF)) "Kurulu" else "Kurulu değil (isteğe bağlı)",
                "HayBook isteğe bağlı baskılar" to "$hayBookCount kitap"
            ).forEach { (k, v) ->
                Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(k, color = Ink.muted, fontSize = 11.sp, modifier = Modifier.weight(1f))
                    Text(v, color = Ink.text, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Panel(Modifier.fillMaxWidth(), "UYGULAMADA NELER VAR?") {
            listOf(
                "TV kumandası, gamepad, fare ve dokunmatik uyumlu ana ekran ve odak yönetimi",
                "10 adımlı modüler ve animasyonlu ilk kurulum sihirbazı",
                "HayPlayer canlı TV / IPTV / film / dizi ve fragman detay merkezi",
                "HayBook kitaplık, sesli anlatım ve isteğe bağlı OCR / çeviri / ses modülleri",
                "HayCast QR bağlantılı yerel telefon kumandası ve medya paylaşımı",
                "Gelişmiş İzin ve Sistem Erişimleri Merkezi ile gizlilik odaklı erişim kontrolü"
            ).forEach { item ->
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text("•", color = LocalTheme.current.hues.a, fontSize = 15.sp, modifier = Modifier.padding(end = 9.dp))
                    Text(item, color = Ink.text, fontSize = 11.sp)
                }
            }
        }

        Panel(Modifier.fillMaxWidth(), "UYUMLULUK VE NOTLAR") {
            Text(
                "HayalOS, Android TV ve Google TV tabanlı cihazlar için tasarlanmıştır. Kullanılabilen işlevler cihazın Android sürümüne, üretici kısıtlamalarına ve verilen sistem izinlerine göre değişebilir. Bir özellik cihazında görünmüyorsa cihazın bu özelliği desteklememesi mümkün olabilir.",
                color = Ink.muted,
                fontSize = 11.sp
            )
        }

        Panel(Modifier.fillMaxWidth(), "TELİF, YAYIN HAKLARI VE KULLANIM KOŞULLARI") {
            Text("HayalOS bir başlatıcı ve medya oynatıcıdır. Üçüncü taraf yayınlar üzerinde mülkiyet veya dağıtım hakkı iddia etmez. Ücretsiz veya internette açıkça erişilebilir olmak telif izni anlamına gelmez.",color=Ink.text,fontSize=12.sp)
            Text("Kullanıcı eklediği kaynakların izleme, kayıt ve kullanım yetkisini kontrol etmekle; hizmet sağlayıcı koşullarına, bölge sınırlamalarına ve yürürlükteki mevzuata uymakla sorumludur. Kaynakların erişilebilir olması lisans doğrulaması değildir.",color=Ink.muted,fontSize=11.sp)
            Text("Hak sahipleri ilgili yayın bağlantısı ve hak sahipliği bilgisiyle İletişim bölümünden bildirimde bulunabilir. Bildirim incelenir ve gerekli durumlarda ilgili kaynak kaldırılır. Bu açıklama HayalOS'un kanunen doğabilecek sorumluluğunu ortadan kaldırmaz.",color=Ink.muted,fontSize=11.sp)
            Text("Açık lisanslı içerik: Big Buck Bunny ve Tears of Steel • © Blender Foundation • CC BY 3.0 • özgün jenerikler ve atıflar korunur.",color=Ink.text,fontSize=11.sp)
            val legalContext=LocalContext.current
            GlassButton("CC BY 3.0 lisansı",Icons.Rounded.Info,Modifier.fillMaxWidth()){runCatching{legalContext.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW,android.net.Uri.parse("https://creativecommons.org/licenses/by/3.0/")))}}
        }

        Panel(Modifier.fillMaxWidth(), "İLETİŞİM VE GERİ BİLDİRİM") {
            Text(
                "Bir hata bulduğunda cihaz modelini, Android sürümünü, hangi ekranda olduğunu ve tekrar etme adımlarını paylaş. Ekran görüntüsü eklemek sorunun daha hızlı çözülmesini sağlar.",
                color = Ink.text,
                fontSize = 11.sp
            )
            Text(
                "• Cihaz markası ve modeli\n• Android / Google TV sürümü\n• Sorunun görüldüğü tema veya ayar\n• Beklenen davranış ve gerçekleşen sonuç\n• Varsa hata mesajı ve ekran görüntüsü",
                color = Ink.muted,
                fontSize = 10.sp
            )
            fun visit(action: String, address: String) {
                runCatching { context.startActivity(Intent(action, android.net.Uri.parse(address))) }
                    .onFailure { android.widget.Toast.makeText(context, "Bağlantıyı açabilecek bir uygulama bulunamadı.", android.widget.Toast.LENGTH_SHORT).show() }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassButton("hayalos.tech", Icons.Rounded.OpenInNew, Modifier.weight(1f)) {
                    visit(Intent.ACTION_VIEW, "https://hayalos.tech")
                }
                GlassButton("info@hayalos.tech", Icons.Rounded.Info, Modifier.weight(1f)) {
                    visit(Intent.ACTION_SENDTO, "mailto:info@hayalos.tech")
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassButton("GitHub deposu", Icons.Rounded.Code, Modifier.weight(1f)) {
                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://github.com/yataypak/HayalOS-Launcher"))) }
                }
                GlassButton("Hata bildir / öneri", Icons.Rounded.OpenInNew, Modifier.weight(1f)) {
                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://github.com/yataypak/HayalOS-Launcher/issues/new"))) }
                }
            }
        }
    }
}

@Composable
fun HayalContactPage(onBack: () -> Unit) {
    HayalAboutPage(onBack = onBack)
}
