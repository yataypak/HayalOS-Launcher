@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.hayalos.launcher

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.DateFormat
import java.util.Date

@Composable
internal fun HayTvFavoriteMosaic(
    entries: List<IptvEntry>,
    selected: IptvEntry?,
    onSelect: (IptvEntry) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val profile = AdvancedPrefs.get(context).profile
    var radio by remember { mutableStateOf(selected?.let { hayRadioKind(it.kind, it.group, it.sourceId, url = it.streamUrl) } == true) }
    var query by remember { mutableStateOf("") }
    val filtered = remember(entries, radio, query) {
        entries.filter { entry ->
            hayRadioKind(entry.kind, entry.group, entry.sourceId, url = entry.streamUrl) == radio &&
                entry.name.contains(query.trim(), ignoreCase = true)
        }
    }
    val focus = homeFocus(LocalTheme.current)
    val shape = RoundedCornerShape(14.dp)
    val closeFocus = remember { FocusRequester() }
    HayTvDialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false), dialogId = "hayplayer_favorite_mosaic") {
        BoxWithConstraints(Modifier.fillMaxSize().background(Color.Black.copy(alpha = .65f)).padding(16.dp), contentAlignment = Alignment.Center) {
            val wide = maxWidth > 680.dp
            Column(Modifier.widthIn(max = 1120.dp).fillMaxWidth().fillMaxHeight(.90f)
                .clip(shape).background(hayalSurface(LocalTheme.current, video = true))
                .border(1.dp, focus.copy(alpha = .6f), shape).padding(14.dp)
                .testTag("hayplayer_favorite_mosaic_panel"), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Favori kanal mozaiği", style = MaterialTheme.typography.titleLarge, color = Color.White)
                        Text("${profile.title} • Yalnız kendi favorilerin", color = focus, fontSize = 12.sp)
                    }
                    HayTvIconButton(onClick = onDismiss, modifier = Modifier.focusRequester(closeFocus)) { Icon(Icons.Rounded.Close, contentDescription = "Kapat", tint = Color.White) }
                    LaunchedEffect(Unit) { withFrameNanos { }; runCatching { closeFocus.requestFocus() } }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    HayTvTextButton(onClick = { radio = false }) { Text("TV", color = if (!radio) focus else Color.White) }
                    HayTvTextButton(onClick = { radio = true }) { Text("Radyo", color = if (radio) focus else Color.White) }
                    Text("${filtered.size} kanal", color = Color.White, modifier = Modifier.weight(1f))
                }
                HayalGatedTextField(query, { query = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("Favorilerde ara") })
                if (filtered.isEmpty()) {
                    Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text(if (profile == HayalProfile.GUEST) "Misafir profilinde favoriler saklanmaz."
                        else if (query.isBlank()) "Bu grupta favori yok. Yayın sırasında yıldız düğmesiyle ekle."
                        else "Aramana uyan favori bulunamadı.", color = Color.White)
                    }
                } else LazyVerticalGrid(
                    columns = GridCells.Fixed(if (wide) 4 else 2),
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filtered, key = { it.sourceId + "|" + it.id }) { entry ->
                        Surface(
                            onClick = { onSelect(entry) },
                            modifier = Modifier.fillMaxWidth().hayTvFocusOutline().testTag("hayplayer_favorite_mosaic_card"),
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected?.let { it.sourceId == entry.sourceId && it.id == entry.id } == true) focus.copy(.22f) else Color.White.copy(.06f)
                        ) {
                            Column(Modifier.padding(9.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(Modifier.fillMaxWidth().height(if (wide) 70.dp else 52.dp), contentAlignment = Alignment.Center) {
                                    val logo = hayChannelLogoUrl(entry)
                                    if (logo.isNotBlank()) AsyncImage(model = logo, contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize())
                                    else Icon(if (radio) Icons.Rounded.Radio else Icons.Rounded.Tv, null, tint = focus, modifier = Modifier.size(40.dp))
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(entry.name, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold)
                                Text(entry.group.ifBlank { if (radio) "Radyo" else "Canlı TV" }, color = Color.White.copy(.72f), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
                Text("Kartlar kanal logolarını gösterir. Seçtiğin yayın açılır; arka planda çoklu akış başlatılmaz.", fontSize = 11.sp, color = Color.White.copy(.7f))
            }
        }
    }
}

@Composable
internal fun HayTvReminderEditDialog(
    entry: IptvEntry,
    program: IptvProgram,
    onDismiss: () -> Unit,
    onSaved: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var lead by remember(entry.id, program.startMillis) { mutableIntStateOf(5) }
    var permissionRevision by remember { mutableIntStateOf(0) }
    var result by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    val allowed = remember(permissionRevision) { HayTvProgramReminders.notificationsAllowed(context) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { permissionRevision++ }
    val lifecycle = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(lifecycle) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) permissionRevision++
        }
        lifecycle.lifecycle.addObserver(observer)
        onDispose { lifecycle.lifecycle.removeObserver(observer) }
    }
    HayTvAlertDialog(onDismissRequest = { if (!busy) onDismiss() },
        dialogId = "hayplayer_epg_reminder_edit",
        title = { Text("Programı hatırlat") },
        text = {
            Column(Modifier.heightIn(max = 390.dp).verticalScroll(rememberScrollState()).testTag("hayplayer_epg_reminder_edit_body"),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(entry.name, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                Text(program.title, style = MaterialTheme.typography.titleMedium)
                Text(DateFormat.getDateTimeInstance().format(Date(program.startMillis)))
                Text("Ne zaman bildirim gelsin?")
                HayTvGuidePolicy.reminderLeads.chunked(2).forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        row.forEach { value ->
                            HayTvTextButton(modifier = Modifier.weight(1f), enabled = !busy, onClick = { lead = value }) {
                                Text((if (lead == value) "✓ " else "") + if (value == 0) "Başlarken" else "$value dk önce")
                            }
                        }
                    }
                }
                if (!allowed) {
                    Text("Bildirimler kapalı. Hatırlatmayı kaydetmeden önce izin ver.")
                    if (Build.VERSION.SDK_INT >= 33 && context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED)
                        HayTvTextButton(onClick = { permission.launch(Manifest.permission.POST_NOTIFICATIONS) }) { Text("Bildirim izni iste") }
                    HayTvTextButton(onClick = {
                        runCatching {
                            context.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName))
                        }.onFailure { result = "Android bildirim ayarları açılamadı." }
                    }) { Text("Android bildirim ayarları") }
                }
                Text("Program akışı sağlayıcıdan gelir; Android pil/uyku kısıtları bildirimi geciktirebilir. Program sona ererse bildirim gönderilmez.", fontSize = 12.sp)
                if (result.isNotBlank()) Text(result, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
            }
        },
        confirmButton = {
            HayTvTextButton(enabled = allowed && !busy, onClick = {
                busy = true
                scope.launch {
                    val error = withContext(Dispatchers.IO) {
                        runCatching { HayTvProgramReminders.schedule(context, entry, program, lead) }
                            .getOrElse { "Hatırlatıcı oluşturulamadı." }
                    }
                    busy = false
                    if (error == null) onSaved() else result = error
                }
            }) { Text(if (busy) "Planlanıyor…" else "Hatırlat") }
        },
        dismissButton = { HayTvTextButton(enabled = !busy, onClick = onDismiss) { Text("Vazgeç") } })
}

@Composable
internal fun HayTvReminderListDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    var plans by remember { mutableStateOf(emptyList<HayTvReminder>()) }
    val scope = rememberCoroutineScope()
    var message by remember { mutableStateOf("") }
    var busyKey by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(context) {
        while (true) {
            plans = withContext(Dispatchers.IO) { HayTvProgramReminders.list(context) }
            delay(2_000)
        }
    }
    HayTvAlertDialog(dialogId = "hayplayer_epg_reminders",
        onDismissRequest = onDismiss, title = { Text("Program hatırlatıcıları") },
        text = {
            Column(Modifier.testTag("hayplayer_epg_reminder_list"), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("${plans.count { it.pending }} etkin • Gelecekteki programları EPG'den seç.")
                if (plans.isEmpty()) Text("Henüz hatırlatıcı yok.") else LazyColumn(Modifier.heightIn(max = 350.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    items(plans, key = { it.key }) { reminder ->
                        Card {
                            Column(Modifier.fillMaxWidth().padding(9.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(reminder.title, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text("${reminder.channel} • ${DateFormat.getDateTimeInstance().format(Date(reminder.start))}", fontSize = 11.sp)
                                Text(reminder.status + if (reminder.pending) " • " + DateFormat.getDateTimeInstance().format(Date(reminder.at)) else "", fontSize = 11.sp)
                                if (reminder.pending) HayTvTextButton(enabled = busyKey == null, onClick = {
                                    busyKey = reminder.key
                                    scope.launch {
                                        val canceled = withContext(Dispatchers.IO) { HayTvProgramReminders.cancel(context, reminder.key) }
                                        plans = withContext(Dispatchers.IO) { HayTvProgramReminders.list(context) }
                                        busyKey = null
                                        message = if (canceled) "Hatırlatıcı iptal edildi." else "Hatırlatıcı iptal edilemedi."
                                    }
                                }) { Text("İptal et") }
                            }
                        }
                    }
                }
                if (message.isNotBlank()) Text(message, fontSize = 12.sp)
                Text("Hatırlatıcılar otomatik yayın başlatmaz ve kayıt yapmaz; kayıt için Player'ın zamanlı kayıt seçeneğini kullan.", fontSize = 11.sp)
            }
        }, confirmButton = { HayTvTextButton(onClick = onDismiss) { Text("Kapat") } })
}
