@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
package com.hayalos.launcher

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.heading

private data class HayTvReadySource(
    val id: String, val title: String, val subtitle: String, val group: String,
    val url: String, val repository: String, val note: String,
    val type: String = "m3u", val icon: ImageVector = Icons.Rounded.LiveTv
)

private val hayTvReadySources = listOf(
    HayTvReadySource("blender-cc", "Blender • Açık lisanslı kısa filmler", "Big Buck Bunny ve Tears of Steel • CC BY 3.0", "Açık içerik", HAYALOS_OPEN_FILMS.address, "studio.blender.org/films/", "Blender Foundation yapımları; atıf, özgün jenerik ve lisans koşulları korunur. YouTube gömülü oynatıcı yayıncı izinlerine tabidir.", type="open-films", icon=Icons.Rounded.Movie),
    HayTvReadySource("tr-official-free", "Türkiye • Ulusal TV + EPG", "Üçüncü taraf Türkiye TV dizini • lisans doğrulaması gerekli", "Türkiye",
        "https://dearbulut.github.io/iptv/api/v1/by-country/tr.json", "github.com/dearbulut/iptv",
        "Kanal ve yayın adresleri M3U yerine JSON API üzerinden alınır. Rehber, kanal kimlikleriyle eşleşen XMLTV kaynağından yüklenir. Erişilebilirlik kontrolü telif izni değildir.", type = "nexus", icon = Icons.Rounded.Flag),
    HayTvReadySource("tr-language", "Türkçe yayınlar", "Türkçe dilindeki ulusal ve uluslararası kanallar", "Türkiye",
        "https://dearbulut.github.io/iptv/api/v1/by-language/tur.json", "github.com/dearbulut/iptv",
        "Türkçe yayınlar JSON API üzerinden alınır; ülke filtresi yerine yayın dili kullanılır. Rehber eşleşmesi bulunan kanallarda XMLTV program bilgisi gösterilir.", type = "nexus", icon = Icons.Rounded.Language),
    HayTvReadySource("tr-radio", "Türkiye • Radyo dizini", "Radio Browser topluluk dizini • yayıncı izinleri doğrulanmadı", "Türkiye",
        "https://de1.api.radio-browser.info/json/stations/search?countrycode=TR&limit=500&hidebroken=true&order=votes&reverse=true", "github.com/RadioBrowser",
        "İstasyonlar M3U yerine JSON dizininden keşfedilir. Dizin kaydı yayın lisansı değildir. Gerçek ses kalitesi oynatma sırasında ölçülür; istasyon metaverisi varsa gösterilir.", type = "radio-browser", icon = Icons.Rounded.Radio),
    HayTvReadySource("verified-world", "Nexus • Dünya kanal dizini", "Üçüncü taraf küresel TV dizini • telif onayı gerekli", "Uluslararası",
        "https://dearbulut.github.io/iptv/api/v1/channels.online.json", "github.com/dearbulut/iptv",
        "Kanal, logo, yayın adresi ve sağlık bilgileri JSON API üzerinden alınır. EPG eşleşmesi bulunan kanalların program rehberi ayrıca yüklenir.", type = "nexus", icon = Icons.Rounded.Verified),
    HayTvReadySource("open-movies", "Harici film dizini", "Üçüncü taraf VOD dizini • içerik lisansları doğrulanmadı", "Açık içerik",
        "https://nexonic-technologies.github.io/nexonic-iptv/playlists/vod/movies.m3u", "github.com/nexonic-technologies/nexonic-iptv",
        "Kataloğun açık lisans iddiası HayalOS tarafından tek tek doğrulanmış değildir. Her eserin lisansını ve bölgesel kullanım iznini kontrol et.", icon = Icons.Rounded.Movie),
    HayTvReadySource("open-series", "Harici dizi dizini", "Üçüncü taraf dizi dizini • içerik lisansları doğrulanmadı", "Açık içerik",
        "https://nexonic-technologies.github.io/nexonic-iptv/playlists/vod/series.m3u", "github.com/nexonic-technologies/nexonic-iptv",
        "Kataloğun açık lisans iddiası HayalOS tarafından tek tek doğrulanmış değildir. Her eserin lisansını ve bölgesel kullanım iznini kontrol et.", icon = Icons.Rounded.Theaters),
    HayTvReadySource("iptv-org-country", "Nexus • Türkiye kanalları", "Türkiye ulusal ve yerel TV kataloğu", "Türkiye",
        "https://dearbulut.github.io/iptv/api/v1/by-country/tr.json", "github.com/dearbulut/iptv",
        "Türkiye kanalları M3U yerine JSON API üzerinden çekilir; kanal kimliği XMLTV rehberiyle eşleştirilir.", type = "nexus", icon = Icons.Rounded.Flag),
    HayTvReadySource("iptv-org-language", "Nexus • Türkçe yayınlar", "Türkçe yayın yapan ulusal ve uluslararası kanallar", "Türkiye",
        "https://dearbulut.github.io/iptv/api/v1/by-language/tur.json", "github.com/dearbulut/iptv",
        "Türkçe yayın kataloğu JSON API üzerinden alınır. Rehber eşleşmesi bulunan kanallarda program bilgisi gösterilir.", type = "nexus", icon = Icons.Rounded.Language),
    HayTvReadySource("iptv-org-news", "Nexus • Haber kanalları", "Haber kategorisindeki ulusal ve uluslararası kanallar", "Uluslararası",
        "https://dearbulut.github.io/iptv/api/v1/by-category/news.json", "github.com/dearbulut/iptv",
        "Haber kanalları JSON API üzerinden alınır; akış sağlık bilgisi ve EPG eşleşmesi korunur.", type = "nexus", icon = Icons.Rounded.Newspaper),
    HayTvReadySource("iptv-org-sports", "Nexus • Spor kanalları", "Spor kategorisindeki kanallar", "Uluslararası",
        "https://dearbulut.github.io/iptv/api/v1/by-category/sports.json", "github.com/dearbulut/iptv",
        "Spor kanalları M3U olmadan JSON API üzerinden listelenir.", type = "nexus", icon = Icons.Rounded.Sports),
    HayTvReadySource("iptv-org-docs", "Nexus • Belgesel kanalları", "Belgesel yayınları", "Uluslararası",
        "https://dearbulut.github.io/iptv/api/v1/by-category/documentary.json", "github.com/dearbulut/iptv",
        "Belgesel kanalları JSON API üzerinden alınır.", type = "nexus", icon = Icons.Rounded.Explore),
    HayTvReadySource("iptv-org-kids", "Nexus • Çocuk kanalları", "Çocuk ve aile yayınları", "Uluslararası",
        "https://dearbulut.github.io/iptv/api/v1/by-category/kids.json", "github.com/dearbulut/iptv",
        "Çocuk kanalları JSON API üzerinden alınır; içerik sınıflandırması ebeveyn denetimi yerine geçmez.", type = "nexus", icon = Icons.Rounded.ChildCare),
    HayTvReadySource("iptv-org-music", "Nexus • Müzik kanalları", "Müzik yayınları", "Uluslararası",
        "https://dearbulut.github.io/iptv/api/v1/by-category/music.json", "github.com/dearbulut/iptv",
        "Müzik kanalları JSON API üzerinden alınır.", type = "nexus", icon = Icons.Rounded.MusicNote),
    HayTvReadySource("iptv-org-movies", "Nexus • Film kanalları", "Film kategorisindeki TV kanalları", "Uluslararası",
        "https://dearbulut.github.io/iptv/api/v1/by-category/movies.json", "github.com/dearbulut/iptv",
        "Film kanalları JSON API üzerinden alınır; bu seçenek isteğe bağlı M3U film/dizi listelerinden ayrıdır.", type = "nexus", icon = Icons.Rounded.Movie)
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun HayTvSourceCenter(
    onClose: () -> Unit,
    onImport: (String, String, String, String, String, String, HayTvPortalProfile) -> Unit,
    onPortalTest: (IptvSource) -> Unit,
    onPickFile: () -> Unit,
    selectedFileUri: String,
    savedSources: List<IptvSource>,
    activeSourceId: String,
    loading: Boolean,
    error: String,
    onSelectSource: (IptvSource) -> Unit,
    onEditSource: (IptvSource) -> Unit,
    onDeleteSource: (IptvSource) -> Unit,
    onRefreshSource: (IptvSource) -> Unit,
    onOpenBackup: () -> Unit,
    deletedSourceName: String,
    onUndoDelete: () -> Unit,
    initialSection: String = "Kaynaklar"
) {
    var section by remember { mutableStateOf(when (initialSection) { "Kaynak ekle" -> "M3U / URL"; "Kaynaklar", "Hazır kaynaklar", "Sağlık" -> initialSection; else -> "Kaynaklar" }) }
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val isTelevisionDevice = remember(context) { context.packageManager.hasSystemFeature(android.content.pm.PackageManager.FEATURE_LEANBACK) }
    val firstSectionFocusRequester = remember { FocusRequester() }
    var category by remember { mutableStateOf("Tümü") }
    var search by remember { mutableStateOf("") }
    var librarySearch by remember { mutableStateOf("") }
    var libraryFilter by remember { mutableStateOf("Tümü") }
    val scope = rememberCoroutineScope()
    var catalogSummary by remember { mutableStateOf<Map<String, HayTvSourceCatalogSummary>>(emptyMap()) }
    var reportSource by remember { mutableStateOf<IptvSource?>(null) }
    val probes = remember { mutableStateMapOf<IptvSource, Pair<SourceProbeResult, Long>>() }
    var probing by remember { mutableStateOf<IptvSource?>(null) }
    LaunchedEffect(savedSources, loading) {
        if (!loading) catalogSummary = withContext(Dispatchers.IO) {
            savedSources.mapNotNull { source ->
                if (source.id.startsWith("hayalos-builtin-") && !HayTvSourceConsent.builtInAllowed(context, source)) null
                else runCatching { source.id to IptvHomeContentRepository.sourceCatalogSummary(context, source) }.getOrNull()
            }.toMap()
        }
    }
    var sourceName by remember { mutableStateOf("Kişisel IPTV Kaynağım") }
    var address by remember { mutableStateOf("") }
    var customFormat by remember { mutableStateOf("m3u") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var epg by remember { mutableStateOf("") }
    var portalProfile by remember { mutableStateOf(HayTvPortalProfile()) }
    var pending by remember { mutableStateOf<HayTvReadySource?>(null) }
    var acceptedRights by remember(pending){mutableStateOf(false)}
    var customConsent by remember { mutableStateOf(false) }
    val uriHandler = LocalUriHandler.current
    var vaultReadError by remember { mutableStateOf("") }
    LaunchedEffect(savedSources) {
        vaultReadError = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            runCatching { IptvVault.loadForWrite(context) }.exceptionOrNull()?.message.orEmpty()
        }
    }
    val theme = LocalTheme.current
    // Keep high-contrast white controls on the video-style dark surface, even in light launcher themes.
    val muted = Color(0xFFCDD3DD)
    val accent = lerp(homeFocus(theme), Color.White, if (theme.light) .55f else .12f)
    val background = lerp(Color(0xFF080A12), theme.panelFill, .16f)
    val panel = lerp(background, theme.panelFill, .22f)
    val selection = lerp(panel, homeFocus(theme), .30f)
    val line = lerp(panel, accent, .22f)
    val iconPanel = lerp(panel, accent, .16f)
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color.White, unfocusedTextColor = Color.White,
        focusedBorderColor = accent, unfocusedBorderColor = line,
        focusedLabelColor = accent, unfocusedLabelColor = muted,
        focusedPlaceholderColor = muted, unfocusedPlaceholderColor = muted,
        cursorColor = accent
    )

    HayTvDialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        LaunchedEffect(Unit) { kotlinx.coroutines.delay(120); runCatching { firstSectionFocusRequester.requestFocus() } }
        Surface(Modifier.fillMaxSize(), color = background) {
            Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(selection, background, background)))) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(46.dp).clip(RoundedCornerShape(15.dp)).background(Brush.linearGradient(listOf(selection, panel))), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.PlaylistAdd, null, tint = Color.White, modifier = Modifier.size(25.dp))
                    }
                    Spacer(Modifier.width(13.dp))
                    Column(Modifier.weight(1f)) {
                        Text("HAYPLAYER • KAYNAK MERKEZİ", modifier = Modifier.semantics { heading() }, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Black, maxLines = 2)
                        Text("Kitaplık • Kaynak ekleme • Sağlık raporu", color = muted, fontSize = 11.sp)
                    }
                    HayTvIconButton(onClick = onClose) { Icon(Icons.Rounded.Close, "Kapat", tint = Color.White) }
                }
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp).clip(RoundedCornerShape(16.dp)).background(panel).border(1.dp, line, RoundedCornerShape(16.dp)).padding(5.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("Kaynaklar" to Icons.Rounded.Layers, "Hazır kaynaklar" to Icons.Rounded.AutoAwesome, "Kaynak ekle" to Icons.Rounded.Add, "Sağlık" to Icons.Rounded.Info).forEach { (label, icon) ->
                        val selected = section == label || (label == "Kaynak ekle" && section !in setOf("Kaynaklar", "Hazır kaynaklar", "Sağlık"))
                        var focused by remember(label) { mutableStateOf(false) }
                        Row(Modifier.then(if (label == "Kaynaklar") Modifier.focusRequester(firstSectionFocusRequester) else Modifier)
                            .onFocusChanged { focused = it.isFocused }
                            .clip(RoundedCornerShape(11.dp))
                            .background(if (selected) selection else if (focused) iconPanel else Color.Transparent)
                            .border(if (focused) 1.5.dp else if (selected) 1.dp else 1.dp, if (focused) Color.White.copy(.9f) else if (selected) accent else Color.Transparent, RoundedCornerShape(11.dp))
                            .clickable { section = if (label == "Kaynak ekle") "M3U / URL" else label }.padding(vertical = 12.dp, horizontal = 12.dp),
                            horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                            Icon(icon, null, tint = Color.White, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(label, color = Color.White, fontSize = 13.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, maxLines = 1)
                        }
                    }
                }
                Spacer(Modifier.height(5.dp))
                if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
                if (vaultReadError.isNotBlank() || error.isNotBlank()) {
                    Text(error.ifBlank { vaultReadError }, color = Color(0xFFFF9A9A), fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
                }
                when (section) {
                    "Kaynaklar", "Sağlık" -> {
                        val visibleSources = savedSources.filter { source ->
                            HayTvSourceHealthPolicy.matches(source.name, source.type, librarySearch) && when (libraryFilter) {
                                "Kişisel" -> !HayTvSourceHealthPolicy.isReady(source.id, source.type)
                                "Hazır" -> HayTvSourceHealthPolicy.isReady(source.id, source.type)
                                "Etkin" -> source.id == activeSourceId
                                else -> true
                            }
                        }
                        LazyColumn(Modifier.fillMaxSize().padding(horizontal = 20.dp).focusRestorer(),
                            verticalArrangement = Arrangement.spacedBy(9.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(if (section == "Sağlık") "Kaynak sağlık merkezi" else "Kaynak kitaplığın", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                                Text(if (section == "Sağlık") "Önbellek sayımları ve sunucu erişimi; yayın çalışırlığı kanıtı değildir." else "Kişisel ve hazır kaynakları ayrı filtrele; kaynakları yönet.", color = muted, fontSize = 11.sp)
                            }
                            Surface(shape = RoundedCornerShape(12.dp), color = Color(0xFF263D39)) {
                                Row(Modifier.padding(horizontal = 10.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Layers, null, tint = Color(0xFF69D6B3), modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text("${savedSources.size} KAYNAK", color = Color(0xFF8CE0C2), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            HayTvTextButton(onClick = { section = "M3U / URL" }, enabled = !loading) {
                                Icon(Icons.Rounded.Add, null); Spacer(Modifier.width(5.dp)); Text("Yeni kaynak")
                            }
                            HayTvTextButton(onClick = onOpenBackup, enabled = !loading) {
                                Icon(Icons.Rounded.Save, null); Spacer(Modifier.width(5.dp)); Text("Şifreli yedek")
                            }
                            if (deletedSourceName.isNotBlank()) HayTvTextButton(onClick = onUndoDelete, enabled = !loading) {
                                Text("Son silmeyi geri al")
                            }
                        }
                        if (deletedSourceName.isNotBlank()) Text("Geri alınabilir: $deletedSourceName", color = muted, fontSize = 11.sp)
                        val (libraryEditing, libraryGate) = rememberTvKeyboardGate()
                        OutlinedTextField(value = librarySearch, onValueChange = { librarySearch = it },
                            readOnly = !libraryEditing, modifier = Modifier.fillMaxWidth().then(libraryGate),
                            label = { Text("Ad veya kaynak türüne göre ara") },
                            leadingIcon = { Icon(Icons.Rounded.Search, null, tint = muted) },
                            singleLine = true, colors = fieldColors)
                        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Tümü", "Kişisel", "Hazır", "Etkin").forEach { filter ->
                                FilterChip(modifier = Modifier.hayTvFocusOutline(), selected = libraryFilter == filter,
                                    onClick = { libraryFilter = filter }, label = { Text(filter) })
                            }
                        }
                        Text("${visibleSources.size} kaynak • Katalog bilgileri", color = muted, fontSize = 11.sp)
                                }
                            }
                        if (visibleSources.isEmpty()) item {
                            Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(15.dp), color = panel) {
                                Column(Modifier.padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Rounded.PlaylistAdd, null, tint = accent, modifier = Modifier.size(30.dp))
                                    Spacer(Modifier.height(7.dp))
                                    Text(if (savedSources.isEmpty()) "Henüz kayıtlı kaynak yok" else "Eşleşen kaynak yok", color = Color.White, fontWeight = FontWeight.SemiBold)
                                    Text(if (savedSources.isEmpty()) "Yeni kaynak ekleyebilirsin." else "Arama veya kaynak filtresini değiştir.", color = muted, fontSize = 11.sp)
                                }
                            }
                        } else {
                                items(visibleSources, key = { it.id }) { item ->
                                    val candidate = item.id.startsWith("hayalos-builtin-") && !HayTvSourceConsent.builtInAllowed(context, item)
                                    val info = catalogSummary[item.id]
                                    val probe = probes[item]?.first
                                    val ready = HayTvSourceHealthPolicy.isReady(item.id, item.type)
                                    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(panel)
                                        .border(1.dp, line, RoundedCornerShape(18.dp)).padding(13.dp),
                                        verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(iconPanel), contentAlignment = Alignment.Center) {
                                                Icon(if (item.type == "radio-browser") Icons.Rounded.Radio else Icons.Rounded.LiveTv, null, tint = accent, modifier = Modifier.size(22.dp))
                                            }
                                            Spacer(Modifier.width(10.dp))
                                            Column(Modifier.weight(1f)) {
                                                Text(item.name, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                                Text(item.type.uppercase() + " • " + (if (ready) "HAZIR" else "KİŞİSEL") + when {
                                                    candidate -> " • ONAY GEREKLİ"
                                                    item.id == activeSourceId -> " • ETKİN"
                                                    else -> ""
                                                }, color = if (candidate) Color(0xFFFFC66D) else if (item.id == activeSourceId) Color(0xFF69D6B3) else muted, fontSize = 10.sp)
                                            }
                                        }
                                        if (!candidate && info != null) Text(
                                            "TV ${info.tv}  ·  Radyo ${info.radio}  ·  Film ${info.movies}  ·  Dizi ${info.series}" +
                                                (if (item.epgUrl.isNotBlank()) "  ·  EPG tanımlı" else ""),
                                            color = muted, fontSize = 11.sp
                                        )
                                        else Text(if (candidate) "Harici dizin • yayın hakkı belgelendirilmedi." else "Henüz katalog sayımı yok.", color = muted, fontSize = 11.sp)
                                        if (section == "Sağlık" && !candidate) Text(
                                            HayTvSourceHealthPolicy.statusLabel(probe) + (if (probe is SourceProbeResult.Reachable) " • ${probe.elapsedMs} ms" else ""),
                                            color = if (probe is SourceProbeResult.Reachable) Color(0xFF69D6B3) else muted, fontSize = 12.sp
                                        )
                                        FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            HayTvTextButton(onClick = {
                                                if (candidate) pending = HayTvReadySource(item.id,item.name,"Topluluk dizini • yayıncı izni belgelenmedi","Türkiye",item.address,"Yayın sağlayıcısı / katalog","Kullanım iznini kontrol et.",item.type)
                                                else onSelectSource(item)
                                            }, enabled = !loading) { Text(if (candidate) "İzni kontrol et" else if (item.id == activeSourceId) "Açık" else "Seç", color = accent) }
                                            HayTvTextButton(onClick = { reportSource = item }, enabled = !candidate) { Text("Rapor", color = accent) }
                                            HayTvIconButton(onClick = { onRefreshSource(item) }, enabled = !loading && !candidate) { Icon(Icons.Rounded.Refresh, "Kataloğu yenile", tint = accent) }
                                            if (item.type == "stalker") HayTvTextButton(onClick = { onPortalTest(item) }, enabled = !loading) { Text("Portal testi") }
                                            if (!ready) {
                                                HayTvIconButton(onClick = { onEditSource(item) }, enabled = !loading) { Icon(Icons.Rounded.Edit, "Düzenle", tint = muted) }
                                                HayTvIconButton(onClick = { onDeleteSource(item) }, enabled = !loading) { Icon(Icons.Rounded.DeleteOutline, "Sil", tint = Color(0xFFFF9292)) }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    "Hazır kaynaklar" -> Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 4.dp),verticalArrangement=Arrangement.spacedBy(5.dp)) {
                        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(5.dp)){
                            Column(Modifier.fillMaxWidth()){
                                Text("Yayın dizinleri ve kaynak adayları",color=Color.White,fontSize=16.sp,fontWeight=FontWeight.Bold,maxLines=1)
                                Text("Harici TV/radyo dizinleri doğrulanmış yayın değildir. Yalnız yetkili olduğun kaynakları ekle.",color=muted,fontSize=10.sp,maxLines=2)
                            }
                            val (sourceSearchEditing, sourceSearchGate) = rememberTvKeyboardGate()
                            OutlinedTextField(value=search,onValueChange={search=it},readOnly=!sourceSearchEditing,
                                modifier=Modifier.fillMaxWidth().then(sourceSearchGate),placeholder={Text("Kaynak ara…",color=muted,fontSize=11.sp)},
                                leadingIcon={Icon(Icons.Rounded.Search,null,tint=muted)},trailingIcon={
                                    if(search.isNotBlank())IconButton(onClick={search=""}){Icon(Icons.Rounded.Close,"Aramayı temizle",tint=muted)}
                                },singleLine=true,colors=fieldColors)
                        }
                        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(5.dp)){
                            listOf("Tümü","Türkiye","Uluslararası","Açık içerik").forEach{item->
                                FilterChip(modifier=Modifier.hayTvFocusOutline(),selected=category==item,onClick={category=item},label={Text(item,fontSize=10.sp)},
                                    colors=FilterChipDefaults.filterChipColors(selectedContainerColor=selection,selectedLabelColor=Color.White,labelColor=muted))
                            }
                        }
                        val visible = hayTvReadySources.distinctBy { it.url to it.type }.filter { (category == "Tümü" || it.group == category) && (search.isBlank() || it.title.contains(search, true) || it.subtitle.contains(search, true) || it.repository.contains(search, true)) }
                        LazyColumn(Modifier.weight(1f).fillMaxWidth().focusRestorer(), verticalArrangement = Arrangement.spacedBy(5.dp), contentPadding = PaddingValues(bottom = 8.dp)) {
                            items(visible, key = { it.id }) { item ->
                                var addFocused by remember(item.id) { mutableStateOf(false) }
                                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp))
                                    .background(if (addFocused) selection else panel)
                                    .border(if (addFocused) 2.dp else 1.dp, if (addFocused) accent else line, RoundedCornerShape(17.dp))
                                    .padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Box(Modifier.size(42.dp).clip(RoundedCornerShape(13.dp)).background(iconPanel), contentAlignment = Alignment.Center) {
                                        Icon(item.icon, null, tint = accent, modifier = Modifier.size(22.dp))
                                    }
                                    Spacer(Modifier.width(11.dp))
                                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(item.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(item.subtitle, color = muted, fontSize = 10.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                        Text(item.repository, color = accent, fontSize = 9.sp, maxLines = 1, modifier = Modifier.clickable { runCatching { uriHandler.openUri("https://" + item.repository) } })
                                        Text(if(item.type=="open-films")"CC BY 3.0 • ATIF GEREKLİ" else "HARİCİ DİZİN • İZİN KONTROLÜ", color = if(item.type=="open-films")Color(0xFF69D6B3)else Color(0xFFFFC66D), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(Modifier.width(7.dp))
                                    FilledIconButton(onClick = { pending = item }, enabled = !loading, modifier = Modifier.onFocusChanged { addFocused = it.isFocused }.hayTvFocusOutline(), colors = IconButtonDefaults.filledIconButtonColors(containerColor = selection, contentColor = Color.White)) {
                                        Icon(Icons.Rounded.Add, "Kaynağı ekle")
                                    }
                                }
                            }
                            if (visible.isEmpty()) item { Text("Bu bölümde eşleşen kaynak bulunamadı.", color = muted, modifier = Modifier.padding(16.dp)) }
                            if(category!="Açık içerik")item { Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(4.dp)){
                                listOf("TRT" to "https://www.trt.net.tr/","TRT Radyo" to "https://radyo.trt.net.tr/","NASA Live" to "https://www.nasa.gov/live/").forEach{(title,link)->HayTvTextButton(onClick={runCatching{uriHandler.openUri(link)}}){Text(title,color=accent,fontSize=11.sp)}}
                            }}
                        }
                    }
                    else -> {
                        val isXtream = section == "Xtream"
                        val isStalker = section == "Stalker / MAC"
                        val isFile = section == "Dosya"
                        val isEnigma2 = section == "Enigma2"
                        val isTvHeadend = section == "TVHeadend"
                        val isRepo = section == "GitHub / GitLab"
                        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                            Text("01  •  Kaynak türü", color = accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                listOf("M3U / URL", "Dosya", "GitHub / GitLab", "Xtream", "Stalker / MAC", "Enigma2", "TVHeadend").forEach { format ->
                                    FilterChip(modifier = Modifier.hayTvFocusOutline(), selected = section == format,
                                        onClick = { if (section != format) { section = format; username = ""; password = ""; address = "" } },
                                        enabled = !loading, label = { Text(format) })
                                }
                            }
                            HorizontalDivider(color = line)
                            Text("02  •  Bağlantı bilgileri", color = accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(when { isXtream -> "Xtream hesabını bağla"; isStalker -> "Stalker / MAG portalını bağla"; isEnigma2 -> "Enigma2 / OpenWebif alıcısını bağla"; isTvHeadend -> "TVHeadend sunucusunu bağla"; isFile -> "Cihazından liste dosyası ekle"; isRepo -> "GitHub / GitLab veya başka depo bağlantısı"; else -> "Kendi yayın adresini ekle" }, color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                            Text(when { isXtream -> "Servis sağlayıcının verdiği sunucu adresi ve hesap bilgilerini gir."; isStalker -> "Portal adresini ve sağlayıcının cihazına tanımladığı MAC adresini gir. Yalnızca yetkili olduğun portalı kullan."; isEnigma2 -> "Enigma2 alıcının OpenWebif adresini gir. Örnek: http://192.168.1.20. Gerekliyse Webif kullanıcı adı ve şifresini ekle. Alıcı aynı ağda ve erişilebilir olmalı."; isTvHeadend -> "TVHeadend sunucu adresini gir. HayTv /playlist/channels M3U listesini alır; gerekiyorsa HTTP kullanıcı adı ve şifresini ekle. Örnek: http://192.168.1.30:9981."; isFile -> "M3U, M3U8, JSON, TXT, ZIP veya Enigma2 .tv/.radio bouquet dosyanı seç."; isRepo -> "Depodaki dosyanın ham (raw) bağlantısını veya dosya sayfası adresini yapıştır."; else -> "M3U/M3U8 oynatma listesi, JSON/TXT katalogu veya tekil HLS (.m3u8) ve MPEG-DASH (.mpd) yayın bağlantısı ekleyebilirsin." }, color = muted, fontSize = 12.sp)
                            val (sourceNameEditing, sourceNameGate) = rememberTvKeyboardGate()
                            OutlinedTextField(value = sourceName, onValueChange = { sourceName = it }, readOnly = !sourceNameEditing, modifier = Modifier.fillMaxWidth().then(sourceNameGate), label = { Text("Kaynak adı") }, singleLine = true,
                                colors = fieldColors)
                            TvTextEditActions(sourceName, onValueChange = { sourceName = it })
                            if (section == "M3U / URL") {
                                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf(
                                        "m3u" to "M3U / M3U8",
                                        "url" to "Tekil yayın",
                                        "rtsp" to "RTSP",
                                        "hls" to "HLS",
                                        "dash" to "DASH",
                                        "json" to "JSON",
                                        "txt" to "TXT listesi",
                                        "archive" to "ZIP bağlantısı",
                                        "stremio" to "Stremio"
                                    ).forEach { (value, label) ->
                                        FilterChip(modifier = Modifier.hayTvFocusOutline(), selected = customFormat == value, onClick = { customFormat = value }, label = { Text(label, fontSize = 10.sp) })
                                    }
                                }
                                Text(
                                    when (customFormat) {
                                        "m3u" -> "M3U/M3U8: kanal listesi bağlantısı veya #EXTM3U ile başlayan liste metni."
                                        "url" -> "Tekil yayın: oynatılabilir doğrudan HTTP(S) adresi."
                                        "rtsp" -> "RTSP: Yetkili olduğun IP kamera, uydu alıcısı veya RTSP sunucusunun doğrudan rtsp:// adresi."
                                        "hls" -> "HLS: yayıncının verdiği .m3u8 akış adresini gir."
                                        "dash" -> "MPEG-DASH: yayıncının verdiği .mpd akış adresini gir."
                                        "json" -> "JSON: URL veya name/title ve url/stream_url/link alanları bulunan JSON içeriğini yapıştır."
                                        "txt" -> "TXT: her satıra bir URL veya Kanal Adı|URL yaz."
                                        "archive" -> "ZIP bağlantısı: içinde M3U/M3U8, JSON, TXT veya Enigma2 bouquet dosyası bulunan arşivin doğrudan indirme adresi."
                                        "stremio" -> "Stremio: eklentinin manifest.json adresini gir; katalog/akış desteği aranır."
                                        else -> ""
                                    },
                                    color = accent, fontSize = 10.sp
                                )
                            }
                            if (isFile) {
                                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(panel).border(1.dp, line, RoundedCornerShape(14.dp)).hayTvFocusOutline().clickable(onClick = onPickFile).padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.FolderOpen, null, tint = accent)
                                    Spacer(Modifier.width(12.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(if (selectedFileUri.isBlank()) "Dosya seç" else "Dosya seçildi", color = Color.White, fontWeight = FontWeight.SemiBold)
                                        Text(if (selectedFileUri.isBlank()) "Android dosya seçicisini aç" else selectedFileUri.substringAfterLast('/'), color = muted, fontSize = 10.sp, maxLines = 1)
                                    }
                                    Icon(Icons.Rounded.ChevronRight, null, tint = muted)
                                }
                            } else {
                                val (addressEditing, addressGate) = rememberTvKeyboardGate()
                                OutlinedTextField(value = address, onValueChange = { address = it }, readOnly = !addressEditing, modifier = Modifier.fillMaxWidth().heightIn(min = if (isRepo) 88.dp else 56.dp).then(addressGate),
                                    label = { Text(if (isRepo) "GitHub / GitLab raw URL veya dosya bağlantısı" else if (isXtream || isStalker || isEnigma2 || isTvHeadend) "Portal / Sunucu adresi" else "M3U / JSON / HLS URL") },
                                    minLines = if (isRepo || section == "M3U / URL" && customFormat in setOf("m3u", "json", "txt")) 2 else 1, maxLines = if (isRepo || section == "M3U / URL" && customFormat in setOf("m3u", "json", "txt")) 6 else 1,
                                    colors = fieldColors)
                                TvTextEditActions(address, onValueChange = { address = it })
                            }
                            if (isEnigma2 || isTvHeadend) {
                                val (receiverUserEditing, receiverUserGate) = rememberTvKeyboardGate()
                                OutlinedTextField(value = username, onValueChange = { username = it }, readOnly = !receiverUserEditing, modifier = Modifier.fillMaxWidth().then(receiverUserGate), label = { Text(if (isEnigma2) "OpenWebif kullanıcı adı (isteğe bağlı)" else "TVHeadend kullanıcı adı (isteğe bağlı)") }, singleLine = true, colors = fieldColors)
                                TvTextEditActions(username, onValueChange = { username = it })
                                val (receiverPasswordEditing, receiverPasswordGate) = rememberTvKeyboardGate()
                                OutlinedTextField(value = password, onValueChange = { password = it }, readOnly = !receiverPasswordEditing, modifier = Modifier.fillMaxWidth().then(receiverPasswordGate), label = { Text(if (isEnigma2) "OpenWebif şifresi (isteğe bağlı)" else "TVHeadend şifresi (isteğe bağlı)") }, singleLine = true, visualTransformation = PasswordVisualTransformation(), colors = fieldColors)
                                Text(if (isEnigma2) "Kanal listesi /web/getallservices XML servisinden alınır. Akışlar alıcının 8001 portundan açılır; Basic Auth yayın isteklerine de uygulanır. Güvenlik için yalnızca yerel ağ/VPN üzerinden eriş; OpenWebif'i internete doğrudan açma." else "Kanal listesi /playlist/channels uç noktasından alınır. XMLTV EPG adresini ayrıca ekleyebilirsin; Basic Auth yayın isteklerine de uygulanır. Kimlik bilgilerini yalnızca güvendiğin yerel ağ/VPN sunucusuna gönder.", color = accent, fontSize = 11.sp)
                            }
                            if (isXtream) {
                                val (xtreamUserEditing, xtreamUserGate) = rememberTvKeyboardGate()
                                OutlinedTextField(value = username, onValueChange = { username = it }, readOnly = !xtreamUserEditing, modifier = Modifier.fillMaxWidth().then(xtreamUserGate), label = { Text("Kullanıcı adı") }, singleLine = true, colors = fieldColors)
                                TvTextEditActions(username, onValueChange = { username = it })
                                val (xtreamPasswordEditing, xtreamPasswordGate) = rememberTvKeyboardGate()
                                OutlinedTextField(value = password, onValueChange = { password = it }, readOnly = !xtreamPasswordEditing, modifier = Modifier.fillMaxWidth().then(xtreamPasswordGate), label = { Text("Şifre") }, singleLine = true, visualTransformation = PasswordVisualTransformation(), colors = fieldColors)
                            }
                            if (isStalker) {
                                val (stalkerMacEditing, stalkerMacGate) = rememberTvKeyboardGate()
                                OutlinedTextField(value = username, onValueChange = { username = it.uppercase() }, readOnly = !stalkerMacEditing, modifier = Modifier.fillMaxWidth().then(stalkerMacGate), label = { Text("Cihaza tanımlı MAC adresi") }, placeholder = { Text("AA:BB:CC:DD:EE:FF") }, singleLine = true, colors = fieldColors)
                                TvTextEditActions(username, onValueChange = { username = it.uppercase() })
                                HayTvPortalProfileFields(portalProfile, { portalProfile = it }, isTelevisionDevice, keyboardController)
                                Text("Stalker / Ministra portal uyumluluğu sağlayıcı yetkisine bağlıdır. Yalnızca sağlayıcının verdiği cihaz bilgilerini gir.", color = accent, fontSize = 11.sp)
                                HayTvTextButton(onClick = { onPortalTest(IptvSource(id = "portal-test", name = sourceName, type = "stalker", address = address.trim(), username = username.trim(), epgUrl = epg.trim(), portalModel = portalProfile.model, portalSerial = portalProfile.serial, portalDeviceId = portalProfile.deviceId, portalTimeZone = portalProfile.zone)) }, enabled = !loading && address.isNotBlank() && username.isNotBlank()) { Text("Bağlantıyı test et") }
                            }
                            Text("03  •  Program rehberi (EPG)", color = accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            val (epgEditing, epgGate) = rememberTvKeyboardGate()
                            OutlinedTextField(value = epg, onValueChange = { epg = it }, readOnly = !epgEditing, modifier = Modifier.fillMaxWidth().then(epgGate), label = { Text("EPG / XMLTV adresi (isteğe bağlı)") }, singleLine = true, colors = fieldColors)
                            TvTextEditActions(epg, onValueChange = { epg = it })
                            if (isRepo) Text("GitHub blob/raw, GitLab -/blob/-/raw ve desteklenen kısa depo/dosya yolları içe aktarımda ham dosya adresine dönüştürülür. Depodaki M3U, M3U8, JSON veya TXT dosyasının doğrudan dosya bağlantısını kullan.", color = accent, fontSize = 11.sp)
                            Text("04  •  Kullanım hakkını doğrula ve içe aktar", color = accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(modifier = Modifier.hayTvFocusOutline(), onClick = { customConsent = true }, enabled = !loading && (if (isFile) selectedFileUri.startsWith("content://") else address.isNotBlank()) && (!isXtream || (username.isNotBlank() && password.isNotBlank())) && (!isStalker || username.isNotBlank()),
                                    colors = ButtonDefaults.buttonColors(containerColor = selection)) {
                                    Icon(Icons.Rounded.CloudDownload, null); Spacer(Modifier.width(7.dp)); Text("İçe aktar")
                                }
                                if (loading) CircularProgressIndicator(Modifier.size(22.dp), color = accent, strokeWidth = 2.dp)
                            }
                            Spacer(Modifier.height(24.dp))
                        }
                    }
                }
            }
        }
    }

    reportSource?.let { source ->
        val info = catalogSummary[source.id]
        val result = probes[source]
        HayTvAlertDialog(
            onDismissRequest = { reportSource = null },
            containerColor = panel,
            icon = { Icon(Icons.Rounded.Info, null, tint = accent) },
            title = { Text("Kaynak raporu", color = Color.White) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(source.name, color = Color.White, fontWeight = FontWeight.Bold)
                    Text("Tür: ${source.type.uppercase()} • ${if (source.epgUrl.isNotBlank()) "EPG tanımlı" else "Manuel EPG yok"}", color = muted)
                    if (info != null) {
                        Text("TV ${info.tv} · Radyo ${info.radio} · Film ${info.movies} · Dizi ${info.series}", color = Color.White)
                        Text("Son başarılı katalog kaydı: " + formatSourceDate(info.indexedAt), color = muted)
                        Text("Son otomatik kontrol: " + formatSourceDate(info.automaticCheckAt) +
                            (if (info.automaticCheckAt == 0L) "" else if (info.automaticCheckSucceeded) " • katalog mevcut" else " • katalog alınamadı / eksik"), color = muted)
                    } else Text("Katalog verisi henüz mevcut değil.", color = muted)
                    HorizontalDivider(color = line)
                    Text(if (probing == source) "Sunucu erişimi kontrol ediliyor…" else HayTvSourceHealthPolicy.statusLabel(result?.first), color = Color.White)
                    if (result != null) {
                        Text("Kontrol zamanı: " + formatSourceDate(result.second) +
                            ((result.first as? SourceProbeResult.Reachable)?.let { " • ${it.elapsedMs} ms" } ?: ""), color = muted)
                    }
                    Text("Yalnızca adresin ana makinesi ve portuna TCP bağlantısı denenir. Yayın veya hesap doğrulaması yapılmaz; yayın verisi veya kimlik bilgisi gönderilmez.", color = muted, fontSize = 12.sp)
                }
            },
            confirmButton = { HayTvTextButton(enabled = probing == null, onClick = {
                probing = source
                scope.launch {
                    try {
                        probes[source] = probeHayTvSource(source.address) to System.currentTimeMillis()
                    } finally { probing = null }
                }
            }) { Text("Bağlantı kontrolü", color = accent) } },
            dismissButton = { HayTvTextButton(onClick = { reportSource = null }) { Text("Kapat") } }
        )
    }

    pending?.let { item ->
        HayTvAlertDialog(onDismissRequest = { pending = null }, containerColor = panel,
            icon = { Icon(Icons.Rounded.GppMaybe, null, tint = Color(0xFFFFC66D)) },
            title = { Text("Kişisel kaynak ekleme ve kullanım izni", color = Color.White, fontWeight = FontWeight.Bold) },
            text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(item.title + " kaynağını HayTv Player'a eklemek üzeresin.", color = Color.White)
                Text(item.note, color = Color(0xFFD5D0E3), fontSize = 12.sp)
                Text("HayalOS yayınları barındırmaz veya yeniden yayımlamaz; bağlantıyı üçüncü taraf kaynaktan alır. Ücretsiz erişim, her kullanım veya yeniden dağıtım için otomatik telif izni anlamına gelmez. Yalnızca bulunduğun ülkede izleme ve kullanma hakkına sahip olduğun yayınları ekle. Yayın sahibi talebi, bölge kısıtı ve kullanım şartları geçerlidir.", color = Color(0xFFE8DDBF), fontSize = 11.sp)
                Text("Kaynak: " + item.repository, color = accent, fontSize = 10.sp)
                Text("Kayıt, kopyalama ve paylaşım ayrı izin gerektirebilir. Hak sahibi bildirimi halinde bağlantılar kaldırılabilir. Bu onay HayalOS’un kanuni yükümlülüklerini ortadan kaldırmaz.",color=muted,fontSize=11.sp)
                Row(verticalAlignment=Alignment.CenterVertically){Checkbox(checked=acceptedRights,onCheckedChange={acceptedRights=it});Text("Kullanım hakkını kontrol ettim ve koşulları kabul ediyorum.",color=Color.White,fontSize=12.sp)}
            } },
            confirmButton = { HayTvTextButton(enabled=acceptedRights,onClick = { HayTvSourceConsent.accept(context,item.url,item.type); HayTvSourceConsent.builtInForImport(item.url, item.type)?.let { HayTvSourceConsent.accept(context, it.address, it.type) }; pending = null; onImport(item.title, item.url, item.type, "", "", "", HayTvPortalProfile()) }) { Text("Anladım • Kaynağı ekle", color = accent) } },
            dismissButton = { HayTvTextButton(onClick = { pending = null }) { Text("Vazgeç", color = Color.White) } })
    }
    if (customConsent) {
        val type = when (section) {
            "Xtream" -> "xtream"
            "Stalker / MAC" -> "stalker"
            "Dosya" -> "file"
            "Enigma2" -> "enigma2"
            "TVHeadend" -> "tvheadend"
            "GitHub / GitLab" -> when {
                address.substringBefore("?").endsWith(".json", true) -> "json"
                address.substringBefore("?").endsWith(".zip", true) -> "archive"
                else -> "m3u"
            }
            else -> when (customFormat) {
                else -> customFormat
            }
        }
        val url = if (section == "Dosya") selectedFileUri else address.trim()
        HayTvAlertDialog(onDismissRequest = { customConsent = false }, containerColor = panel,
            icon = { Icon(Icons.Rounded.GppMaybe, null, tint = Color(0xFFFFC66D)) },
            title = { Text("Kaynak eklemeden önce", color = Color.White) },
            text = { Text("Bu kaynağın yayınlarını kullanma ve izleme hakkına sahip olduğunu onaylamalısın. Üçüncü taraf M3U/JSON dosyaları veya hesaplar telif ihlali içerebilir. HayalOS kaynak sağlayıcısı değildir; izinsiz yayınları doğrulayamaz. Kendi eklediğin kaynakları hukuka uygun kullanmakla sorumlusun; bu durum HayalOS’un kanuni yükümlülüklerini kaldırmaz. Yalnızca yetkili olduğun kaynaklarla devam et.", color = Color(0xFFD5D0E3), fontSize = 12.sp) },
            confirmButton = { HayTvTextButton(onClick = { HayTvSourceConsent.accept(context,url,type); HayTvSourceConsent.builtInForImport(url, type)?.let { HayTvSourceConsent.accept(context, it.address, it.type) }; customConsent = false; onImport(sourceName.ifBlank { "Kişisel IPTV Kaynağım" }, url, type, if (type in setOf("xtream", "stalker", "enigma2", "tvheadend")) username.trim() else "", if (type in setOf("xtream", "enigma2", "tvheadend")) password else "", epg.trim(), if (type == "stalker") portalProfile else HayTvPortalProfile()) }) { Text("Onaylıyorum • Devam et", color = accent) } },
            dismissButton = { HayTvTextButton(onClick = { customConsent = false }) { Text("Vazgeç", color = Color.White) } })
    }
}

private fun formatSourceDate(timestamp: Long): String = if (timestamp <= 0) "Henüz yok" else java.text.DateFormat.getDateTimeInstance(java.text.DateFormat.SHORT, java.text.DateFormat.SHORT).format(java.util.Date(timestamp))

internal data class HayTvPortalProfile(
    val model: String = "MAG250",
    val serial: String = "",
    val deviceId: String = "",
    val zone: String = "Europe/Istanbul"
)

@Composable
internal fun HayTvPortalProfileFields(
    profile: HayTvPortalProfile,
    onChange: (HayTvPortalProfile) -> Unit,
    television: Boolean,
    keyboard: androidx.compose.ui.platform.SoftwareKeyboardController?
) {
    Text("Yetkili cihaz profili", color = Color.White, fontSize = 12.sp)
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        listOf("MAG250", "MAG254", "MAG256", "MAG322", "MAG324", "MAG420", "MAG424").forEach { model ->
            FilterChip(modifier = Modifier.hayTvFocusOutline(), selected = profile.model == model, onClick = { onChange(profile.copy(model = model)) }, label = { Text(model) })
        }
    }
    HayalGatedTextField(value = profile.serial, onValueChange = { onChange(profile.copy(serial = it.trim().take(128))) },
        modifier = Modifier.fillMaxWidth(), singleLine = true,
        label = { Text("Sağlayıcının verdiği seri numarası (isteğe bağlı)") })
    HayalGatedTextField(value = profile.deviceId, onValueChange = { onChange(profile.copy(deviceId = it.trim().take(256))) },
        modifier = Modifier.fillMaxWidth(), singleLine = true,
        label = { Text("Yetkili cihaz kimliği (isteğe bağlı)") },
        visualTransformation = PasswordVisualTransformation())
    HayalGatedTextField(value = profile.zone, onValueChange = { onChange(profile.copy(zone = it.take(80))) },
        modifier = Modifier.fillMaxWidth(), singleLine = true,
        label = { Text("Portal saat dilimi (örn. Europe/Istanbul)") })
}
